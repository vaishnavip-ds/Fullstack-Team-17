package @@PACKAGE@@;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
public class Product {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  public Long id;

  public String name;

  @Column(length = 2000)
  public String description;

  public BigDecimal price;
  public int stock;
  public String icon;

  protected Product() {}

  public Product(String n, String d, String p, int s, String i) {
    name = n;
    description = d;
    price = new BigDecimal(p);
    stock = s;
    icon = i;
  }

  public Long getId() {
    return id;
  }

  public String getName() {
    return name;
  }

  public String getDescription() {
    return description;
  }

  public BigDecimal getPrice() {
    return price;
  }

  public int getStock() {
    return stock;
  }

  public String getIcon() {
    return icon;
  }
}
