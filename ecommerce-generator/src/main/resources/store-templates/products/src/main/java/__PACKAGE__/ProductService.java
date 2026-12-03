package @@PACKAGE@@;

import java.util.*;
import org.springframework.stereotype.Service;

@Service
public class ProductService {
  final ProductRepository repository;

  public ProductService(ProductRepository r) {
    repository = r;
  }

  public List<Product> list() {
    return repository.findAll();
  }

  public Product get(Long id) {
    return repository
        .findById(id)
        .orElseThrow(() -> new IllegalArgumentException("Product not found"));
  }
}
