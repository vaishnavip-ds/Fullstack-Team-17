package @@PACKAGE@@;

import java.security.Principal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
class OrdersController {
  final OrderService orders;

  OrdersController(OrderService o) {
    orders = o;
  }

  @GetMapping("/orders")
  String list(Principal p, Model m) {
    m.addAttribute("orders", orders.list(p.getName()));
    return "orders";
  }

  @GetMapping("/orders/{id}")
  String get(@PathVariable Long id, Principal p, Model m) {
    m.addAttribute("order", orders.get(id, p.getName()));
    return "order";
  }
}
