package vn.bookstore;

import org.salespointframework.EnableSalespoint;
import org.springframework.boot.SpringApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

@EnableSalespoint
public class BookStoreApplication {
  public static void main(String[] args) {
    SpringApplication.run(BookStoreApplication.class, args);
  }

  @Bean
  SecurityFilterChain bookstoreSecurity(HttpSecurity http) throws Exception {
    return http.authorizeHttpRequests(
            auth ->
                auth.requestMatchers("/", "/books/**", "/css/**", "/error")
                    .permitAll()
                    .requestMatchers("/admin/**")
                    .hasRole("ADMIN")
                    .requestMatchers("/cart/**", "/checkout", "/orders")
                    .hasRole("CUSTOMER")
                    .anyRequest()
                    .authenticated())
        .formLogin(Customizer.withDefaults())
        .logout(logout -> logout.logoutSuccessUrl("/"))
        .build(); // CSRF stays enabled; Thymeleaf POST forms include the token.
  }
}
