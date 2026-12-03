package @@PACKAGE@@;

import java.util.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderService {
  final OrderRepository orders;

  public OrderService(OrderRepository r) {
    orders = r;
  }

  @Transactional(readOnly = true)
  public List<CustomerOrder> list(String username) {
    return orders.findByUsernameOrderByCreatedAtDesc(username);
  }

  @Transactional(readOnly = true)
  public CustomerOrder get(Long id, String username) {
    return orders
        .findByIdAndUsername(id, username)
        .orElseThrow(() -> new IllegalArgumentException("Order not found"));
  }
}
