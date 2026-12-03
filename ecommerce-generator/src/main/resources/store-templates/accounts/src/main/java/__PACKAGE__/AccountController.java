package @@PACKAGE@@;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
class AccountController {
  @GetMapping("/login")
  String login() {
    return "login";
  }
}
