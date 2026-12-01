package vn.bookstore.web;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
public class NavModel {
  @ModelAttribute("username")
  String username(Authentication a) {
    return a == null ? "" : a.getName();
  }

  @ModelAttribute("admin")
  boolean admin(Authentication a) {
    return has(a, "ROLE_ADMIN");
  }

  @ModelAttribute("customer")
  boolean customer(Authentication a) {
    return has(a, "ROLE_CUSTOMER");
  }

  private boolean has(Authentication a, String role) {
    return a != null && a.getAuthorities().stream().anyMatch(x -> x.getAuthority().equals(role));
  }
}
