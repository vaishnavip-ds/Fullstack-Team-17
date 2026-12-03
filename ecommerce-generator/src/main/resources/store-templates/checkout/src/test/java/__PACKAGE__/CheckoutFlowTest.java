package @@PACKAGE@@;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.math.BigDecimal;
import java.util.*;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest(
    properties = {
      "spring.datasource.url=jdbc:h2:mem:checkout;DB_CLOSE_DELAY=-1",
      "spring.jpa.hibernate.ddl-auto=create-drop"
    })
@AutoConfigureMockMvc
class CheckoutFlowTest {
  @Autowired CheckoutService checkout;
  @Autowired ProductRepository products;
  @Autowired OrderRepository orders;
  @Autowired MockMvc mvc;
  Product p;

  @BeforeEach
  void setup() {
    p = products.save(new Product("Test item", "Test product", "12.50", 5, "box"));
  }

  @Test
  void approvedPaymentPersistsSnapshotsAndReplayDoesNotDeductAgain() {
    String token = UUID.randomUUID().toString();
    var o = checkout.pay("buyer", "123 Demo Street", "approve", token, Map.of(p.id, 2));
    assertEquals(new BigDecimal("25.00"), o.total);
    assertEquals(3, products.findById(p.id).orElseThrow().stock);
    assertEquals("PAID (MOCK)", o.status);
    assertEquals(
        o.id, checkout.pay("buyer", "123 Demo Street", "approve", token, Map.of(p.id, 2)).id);
    assertEquals(3, products.findById(p.id).orElseThrow().stock);
    p = products.findById(p.id).orElseThrow();
    p.price = new BigDecimal("99.00");
    products.save(p);
    assertEquals(
        new BigDecimal("12.50"), orders.findById(o.id).orElseThrow().lines.get(0).unitPrice);
  }

  @Test
  void declineAndInsufficientStockLeaveDatabaseUnchanged() {
    long count = orders.count();
    assertThrows(
        IllegalArgumentException.class,
        () ->
            checkout.pay(
                "buyer",
                "123 Demo Street",
                "decline",
                UUID.randomUUID().toString(),
                Map.of(p.id, 1)));
    assertThrows(
        IllegalArgumentException.class,
        () ->
            checkout.pay(
                "buyer",
                "123 Demo Street",
                "approve",
                UUID.randomUUID().toString(),
                Map.of(p.id, 6)));
    assertEquals(5, products.findById(p.id).orElseThrow().stock);
    assertEquals(count, orders.count());
  }

  @Test
  void rollbackRestoresEarlierProductWhenLaterProductHasInsufficientStock() {
    var second = products.save(new Product("Sold out", "Empty", "5.00", 0, "x"));
    assertThrows(
        IllegalArgumentException.class,
        () ->
            checkout.pay(
                "buyer",
                "123 Demo Street",
                "approve",
                UUID.randomUUID().toString(),
                Map.of(p.id, 1, second.id, 1)));
    assertEquals(5, products.findById(p.id).orElseThrow().stock);
  }

  @Test
  @WithMockUser(username = "buyer", roles = "CUSTOMER")
  void browserCheckoutAndReceipt() throws Exception {
    var session = new MockHttpSession();
    mvc.perform(get("/products").session(session)).andExpect(status().isOk());
    mvc.perform(get("/products/" + p.id).session(session)).andExpect(status().isOk());
    mvc.perform(
            post("/cart/add")
                .with(csrf())
                .session(session)
                .param("id", p.id.toString())
                .param("quantity", "2"))
        .andExpect(status().is3xxRedirection());
    mvc.perform(get("/cart").session(session)).andExpect(status().isOk());
    mvc.perform(get("/checkout").session(session)).andExpect(status().isOk());
    var token = (String) session.getAttribute("checkoutToken");
    var result =
        mvc.perform(
                post("/checkout")
                    .with(csrf())
                    .session(session)
                    .param("address", "123 Demo Street")
                    .param("payment", "approve")
                    .param("token", token))
            .andExpect(status().is3xxRedirection())
            .andReturn();
    mvc.perform(get(result.getResponse().getRedirectedUrl()).session(session))
        .andExpect(status().isOk())
        .andExpect(content().string(org.hamcrest.Matchers.containsString("PAID (MOCK)")));
    mvc.perform(get("/orders").session(session)).andExpect(status().isOk());
    assertNull(session.getAttribute("cart"));
  }

  @Test
  void unauthenticatedCheckoutRedirectsToLogin() throws Exception {
    mvc.perform(get("/checkout")).andExpect(status().is3xxRedirection());
  }

  @Test
  @WithMockUser(username = "buyer", roles = "CUSTOMER")
  void customerCannotReadAnotherOrder() throws Exception {
    var o =
        checkout.pay(
            "someone-else",
            "123 Demo Street",
            "approve",
            UUID.randomUUID().toString(),
            Map.of(p.id, 1));
    mvc.perform(get("/orders/" + o.id)).andExpect(status().isBadRequest());
  }
}
