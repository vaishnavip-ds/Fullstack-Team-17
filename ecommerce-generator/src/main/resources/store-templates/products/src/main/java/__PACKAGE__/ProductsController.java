package @@PACKAGE@@;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class ProductsController {
  final ProductService products;

  public ProductsController(ProductService p) {
    products = p;
  }

  @GetMapping("/products")
  String list(Model m) {
    m.addAttribute("products", products.list());
    return "products";
  }

  @GetMapping("/products/{id}")
  String detail(@PathVariable Long id, Model m) {
    m.addAttribute("product", products.get(id));
    return "product";
  }
}
