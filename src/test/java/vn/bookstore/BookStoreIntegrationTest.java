package vn.bookstore;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;
import org.salespointframework.order.Cart;
import org.salespointframework.quantity.Quantity;
import org.salespointframework.useraccount.UserAccountManagement;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import vn.bookstore.catalog.BookCatalog;
import vn.bookstore.catalog.BookService;
import vn.bookstore.order.CheckoutService;

@SpringBootTest(
    properties = {
      "spring.datasource.url=jdbc:h2:mem:bookstoretest;DB_CLOSE_DELAY=-1",
      "spring.jpa.hibernate.ddl-auto=create-drop"
    })
class BookStoreIntegrationTest {
  @Autowired BookCatalog catalog;
  @Autowired BookService books;
  @Autowired CheckoutService checkout;
  @Autowired UserAccountManagement users;

  @Test
  void searchByAuthor() {
    assertFalse(books.search("Fowler", "").isEmpty());
  }

  @Test
  void checkoutDeductsStockAndCreatesHistory() {
    var b = catalog.findByIsbn("9780132350884").orElseThrow();
    int before = books.stock(b);
    var user = users.findByUsername("customer").orElseThrow();
    int count = checkout.history(user).size();
    var cart = new Cart();
    cart.addOrUpdateItem(b, Quantity.of(2));
    checkout.checkout(cart, user);
    assertEquals(before - 2, books.stock(b));
    assertEquals(count + 1, checkout.history(user).size());
  }

  @Test
  void rejectsInsufficientStock() {
    var b = catalog.findByIsbn("9780134757599").orElseThrow();
    int before = books.stock(b);
    var cart = new Cart();
    cart.addOrUpdateItem(b, Quantity.of(before + 1));
    var user = users.findByUsername("customer").orElseThrow();
    int count = checkout.history(user).size();
    assertThrows(IllegalArgumentException.class, () -> checkout.checkout(cart, user));
    assertEquals(before, books.stock(b));
    assertEquals(count, checkout.history(user).size());
  }

  @Test
  void rejectsEmptyCart() {
    assertThrows(
        IllegalArgumentException.class,
        () -> checkout.checkout(new Cart(), users.findByUsername("customer").orElseThrow()));
  }

  @Test
  void restockIncreasesQuantity() {
    var b = catalog.findByIsbn("9780134685991").orElseThrow();
    int before = books.stock(b);
    books.restock(b.getId().toString(), 3);
    assertEquals(before + 3, books.stock(b));
  }
}
