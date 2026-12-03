package @@PACKAGE@@;

import jakarta.servlet.http.HttpSession;
import java.security.Principal;
import java.util.UUID;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
class CheckoutController {
  final CartService cart;
  final CheckoutService checkout;

  CheckoutController(CartService c, CheckoutService x) {
    cart = c;
    checkout = x;
  }

  @GetMapping("/checkout")
  String view(HttpSession s, Model m) {
    synchronized (s) {
      if (s.getAttribute("checkoutToken") == null)
        s.setAttribute("checkoutToken", UUID.randomUUID().toString());
      m.addAttribute("token", s.getAttribute("checkoutToken"));
    }
    m.addAttribute("cart", cart.summary(s));
    return "checkout";
  }

  @PostMapping("/checkout")
  String pay(
      @RequestParam String address,
      @RequestParam String payment,
      @RequestParam String token,
      HttpSession s,
      Principal p) {
    synchronized (s) {
      if (!token.equals(s.getAttribute("checkoutToken")))
        throw new IllegalArgumentException("Checkout session expired. Open checkout again.");
      var order = checkout.pay(p.getName(), address, payment, token, cart.quantities(s));
      cart.clear(s);
      s.removeAttribute("checkoutToken");
      return "redirect:/orders/" + order.id;
    }
  }
}
