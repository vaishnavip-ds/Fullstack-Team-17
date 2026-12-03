package @@PACKAGE@@;

import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.*;

@Configuration
class ProductSeed {
  @Bean
  ApplicationRunner products(ProductRepository r) {
    return args -> {
      if (r.count() == 0)
        r.saveAll(
            java.util.List.of(
                new Product(
                    "Everyday Backpack",
                    "A durable canvas companion for work and weekends.",
                    "49.90",
                    20,
                    "🎒"),
                new Product(
                    "Studio Headphones",
                    "Comfortable over-ear headphones for your daily soundtrack.",
                    "89.00",
                    15,
                    "🎧"),
                new Product(
                    "Trail Bottle",
                    "An insulated steel bottle for everyday adventures.",
                    "24.50",
                    30,
                    "🧴")));
    };
  }
}
