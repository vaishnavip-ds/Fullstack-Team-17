package com.storeforge;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.*;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
class SecurityConfig {
  @Bean
  UserDetailsService users(
      @Value("${app.admin.username}") String user,
      @Value("${app.admin.password}") String password) {
    return new InMemoryUserDetailsManager(
        User.withUsername(user)
            .password(new BCryptPasswordEncoder().encode(password))
            .roles("ADMIN")
            .build());
  }

  @Bean
  SecurityFilterChain filter(HttpSecurity http) throws Exception {
    return http.authorizeHttpRequests(
            a -> a.requestMatchers("/api/admin/**").hasRole("ADMIN").anyRequest().permitAll())
        .httpBasic(c -> {})
        .build();
  }
}
