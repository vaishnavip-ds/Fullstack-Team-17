package @@PACKAGE@@;

import java.util.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

@Controller
public class HomeController {
  private final Set<String> modules;

  public HomeController(@Value("${store.modules}") String m) {
    modules = new HashSet<>(Arrays.asList(m.split(",")));
  }

  @ModelAttribute("features")
  public Set<String> features() {
    return modules;
  }

  @GetMapping("/")
  String home() {
    return "home";
  }
}

@ControllerAdvice
class FeatureAdvice {
  @Value("${store.modules}")
  String modules;

  @ModelAttribute("features")
  public Set<String> features() {
    return new HashSet<>(Arrays.asList(modules.split(",")));
  }

  @ExceptionHandler(IllegalArgumentException.class)
  public String error(
      IllegalArgumentException e,
      org.springframework.ui.Model model,
      jakarta.servlet.http.HttpServletResponse response) {
    response.setStatus(400);
    model.addAttribute("features", features());
    model.addAttribute("message", e.getMessage());
    return "error";
  }
}
