package @@PACKAGE@@;

import java.math.BigDecimal;
import java.util.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CheckoutService {
  final ProductRepository products;
  final OrderRepository orders;

  public CheckoutService(ProductRepository p, OrderRepository o) {
    products = p;
    orders = o;
  }

  @Transactional
  public CustomerOrder pay(
      String username, String address, String payment, String token, Map<Long, Integer> cart) {
    var existing = orders.findByCheckoutToken(token);
    if (existing.isPresent()) {
      if (!existing.get().username.equals(username))
        throw new IllegalArgumentException("Invalid checkout token");
      return existing.get();
    }
    if (address == null || address.trim().length() < 8 || address.length() > 250)
      throw new IllegalArgumentException("Enter a shipping address between 8 and 250 characters.");
    if (!"approve".equals(payment))
      throw new IllegalArgumentException(
          "Mock payment declined. Cart and stock are unchanged; try again with Approve.");
    if (cart.isEmpty()) throw new IllegalArgumentException("Your cart is empty.");
    var order = new CustomerOrder();
    order.username = username;
    order.address = address.trim();
    order.checkoutToken = token;
    order.status = "PAID (MOCK)";
    order.total = BigDecimal.ZERO;
    // Always lock in ascending ID order to reduce deadlock risk across different carts.
    for (var e : new TreeMap<>(cart).entrySet()) {
      var p =
          products
              .lockById(e.getKey())
              .orElseThrow(() -> new IllegalArgumentException("A product no longer exists."));
      int qty = e.getValue();
      if (qty < 1 || qty > 99 || qty > p.stock)
        throw new IllegalArgumentException(
            "Insufficient stock for " + p.name + ". Update your cart.");
      var line = new OrderLine();
      line.productId = p.id;
      line.name = p.name;
      line.quantity = qty;
      line.unitPrice = p.price;
      order.lines.add(line);
      order.total = order.total.add(p.price.multiply(BigDecimal.valueOf(qty)));
      p.stock -= qty;
      products.save(p);
    }
    return orders.saveAndFlush(order);
  }
}
