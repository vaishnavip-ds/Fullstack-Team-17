package @@PACKAGE@@;

import java.util.*;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderRepository extends JpaRepository<CustomerOrder, Long> {
  List<CustomerOrder> findByUsernameOrderByCreatedAtDesc(String username);

  Optional<CustomerOrder> findByIdAndUsername(Long id, String username);

  Optional<CustomerOrder> findByCheckoutToken(String token);
}
