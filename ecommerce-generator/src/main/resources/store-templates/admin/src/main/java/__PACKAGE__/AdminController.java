package @@PACKAGE@@;

import java.math.BigDecimal;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
class AdminController {
  final ProductRepository products;

  AdminController(ProductRepository p) {
    products = p;
  }

  @GetMapping("/admin")
  String home(Model m) {
    m.addAttribute("products", products.findAll());
    return "admin";
  }

  @PostMapping("/admin/products")
  @Transactional
  String update(@RequestParam Long id, @RequestParam BigDecimal price, @RequestParam int stock) {
    if (price.signum() < 0
        || price.compareTo(new BigDecimal("999999.99")) > 0
        || price.scale() > 2
        || stock < 0
        || stock > 100000)
      throw new IllegalArgumentException(
          "Use a nonnegative price up to 999999.99 with at most two decimals, and stock 0–100000.");
    var p =
        products.lockById(id).orElseThrow(() -> new IllegalArgumentException("Product not found"));
    p.price = price;
    p.stock = stock;
    products.save(p);
    return "redirect:/admin";
  }
}
