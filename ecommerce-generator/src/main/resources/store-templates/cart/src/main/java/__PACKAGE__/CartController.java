package @@PACKAGE@@;

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
class CartController {
  final CartService cart;

  CartController(CartService c) {
    cart = c;
  }

  @GetMapping("/cart")
  String cart(HttpSession s, Model m) {
    m.addAttribute("cart", cart.summary(s));
    return "cart";
  }

  @PostMapping("/cart/add")
  String add(@RequestParam Long id, @RequestParam int quantity, HttpSession s) {
    if (quantity < 1) throw new IllegalArgumentException("Add at least one item.");
    cart.set(s, id, quantity, true);
    return "redirect:/cart";
  }

  @PostMapping("/cart/update")
  String update(@RequestParam Long id, @RequestParam int quantity, HttpSession s) {
    cart.set(s, id, quantity, false);
    return "redirect:/cart";
  }
}
