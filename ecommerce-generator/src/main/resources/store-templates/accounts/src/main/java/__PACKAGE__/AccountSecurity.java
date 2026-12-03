package @@PACKAGE@@;

import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.*;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
class AccountSecurity {
  @Bean
  BCryptPasswordEncoder encoder() {
    return new BCryptPasswordEncoder();
  }

  @Bean
  UserDetailsService users(AccountRepository r) {
    return name -> {
      var u =
          r.findByUsername(name)
              .orElseThrow(() -> new UsernameNotFoundException("Account not found"));
      return User.withUsername(u.username).password(u.password).roles(u.role).build();
    };
  }

  @Bean
  SecurityFilterChain filter(HttpSecurity h) throws Exception {
    return h.authorizeHttpRequests(
            a ->
                a.requestMatchers("/admin", "/admin/**")
                    .hasRole("ADMIN")
                    .requestMatchers("/orders", "/orders/**", "/checkout", "/checkout/**")
                    .authenticated()
                    .anyRequest()
                    .permitAll())
        .formLogin(f -> f.loginPage("/login").defaultSuccessUrl("/", false).permitAll())
        .logout(l -> l.logoutSuccessUrl("/"))
        .build();
  }

  @Bean
  ApplicationRunner accounts(AccountRepository r, BCryptPasswordEncoder encoder) {
    return args -> {
      if (r.findByUsername("buyer").isEmpty())
        r.save(new Account("buyer", encoder.encode("buyer-demo-123"), "CUSTOMER"));
      if (r.findByUsername("admin").isEmpty())
        r.save(new Account("admin", encoder.encode("admin-demo-123"), "ADMIN"));
    };
  }
}
