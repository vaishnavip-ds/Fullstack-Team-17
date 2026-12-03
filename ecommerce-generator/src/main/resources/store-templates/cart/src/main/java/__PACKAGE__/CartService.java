package @@PACKAGE@@;

import jakarta.servlet.http.HttpSession;
import java.math.BigDecimal;
import java.util.*;
import org.springframework.stereotype.Service;

@Service
public class CartService {
  private final ProductService products;

  public CartService(ProductService p) {
    products = p;
  }

  @SuppressWarnings("unchecked")
  public Map<Long, Integer> quantities(HttpSession session) {
    synchronized (session) {
      var cart = (Map<Long, Integer>) session.getAttribute("cart");
      if (cart == null) {
        cart = new TreeMap<>();
        session.setAttribute("cart", cart);
      }
      return new TreeMap<>(cart);
    }
  }

  public record Line(Product product, int quantity, BigDecimal subtotal) {}

  public record Summary(List<Line> lines, BigDecimal total) {}

  public Summary summary(HttpSession session) {
    var lines = new ArrayList<Line>();
    var total = BigDecimal.ZERO;
    for (var e : quantities(session).entrySet()) {
      var p = products.get(e.getKey());
      var sum = p.price.multiply(BigDecimal.valueOf(e.getValue()));
      lines.add(new Line(p, e.getValue(), sum));
      total = total.add(sum);
    }
    return new Summary(lines, total);
  }

  public void set(HttpSession session, Long id, int quantity, boolean add) {
    synchronized (session) {
      var cart = quantities(session);
      int next = quantity + (add ? cart.getOrDefault(id, 0) : 0);
      var p = products.get(id);
      if (quantity < 0 || next < 0 || next > 99 || next > p.stock)
        throw new IllegalArgumentException(
            "Quantity must be 0–99 and cannot exceed available stock.");
      if (next == 0) cart.remove(id);
      else cart.put(id, next);
      session.setAttribute("cart", cart);
    }
  }

  public void clear(HttpSession s) {
    s.removeAttribute("cart");
  }
}
