package @@PACKAGE@@;

import org.springframework.context.annotation.*;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
class OpenSecurity {
  @Bean
  SecurityFilterChain openFilter(HttpSecurity h) throws Exception {
    return h.authorizeHttpRequests(a -> a.anyRequest().permitAll()).build();
  }
}
