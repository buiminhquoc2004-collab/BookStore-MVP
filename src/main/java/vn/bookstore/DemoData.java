package vn.bookstore;

import java.math.BigDecimal;
import org.salespointframework.core.DataInitializer;
import org.salespointframework.useraccount.Password.UnencryptedPassword;
import org.salespointframework.useraccount.Role;
import org.salespointframework.useraccount.UserAccountManagement;
import org.springframework.stereotype.Component;
import vn.bookstore.catalog.BookCatalog;
import vn.bookstore.catalog.BookService;

@Component
public class DemoData implements DataInitializer {
  private final BookCatalog catalog;
  private final BookService books;
  private final UserAccountManagement users;

  public DemoData(BookCatalog catalog, BookService books, UserAccountManagement users) {
    this.catalog = catalog;
    this.books = books;
    this.users = users;
  }

  public void initialize() {
    if (users.findByUsername("admin").isEmpty())
      users.create("admin", UnencryptedPassword.of("Admin123!"), Role.of("ADMIN"));
    if (users.findByUsername("customer").isEmpty())
      users.create("customer", UnencryptedPassword.of("Customer123!"), Role.of("CUSTOMER"));
    if (catalog.findAll().iterator().hasNext()) return;
    seed(
        "Clean Code",
        "Robert C. Martin",
        "9780132350884",
        "Lập trình",
        "Nguyên tắc viết mã rõ ràng, dễ bảo trì.",
        32,
        12);
    seed(
        "Refactoring",
        "Martin Fowler",
        "9780134757599",
        "Lập trình",
        "Cải thiện thiết kế mã nguồn hiện có.",
        38,
        8);
    seed(
        "Design Patterns",
        "Erich Gamma và cộng sự",
        "9780201633610",
        "Thiết kế phần mềm",
        "Các mẫu thiết kế hướng đối tượng kinh điển.",
        42,
        10);
    seed(
        "Effective Java",
        "Joshua Bloch",
        "9780134685991",
        "Lập trình",
        "Các thực hành Java hiệu quả.",
        35,
        15);
    seed(
        "The Little Prince",
        "Antoine de Saint-Exupéry",
        "9780156012195",
        "Văn học",
        "Một câu chuyện về tình bạn và những điều quan trọng.",
        12,
        20);
    seed(
        "The Pragmatic Programmer",
        "David Thomas, Andrew Hunt",
        "9780135957059",
        "Thiết kế phần mềm",
        "Phát triển kỹ năng và tư duy lập trình.",
        36,
        9);
  }

  private void seed(String n, String a, String i, String g, String d, int price, int stock) {
    books.create(n, a, i, g, d, BigDecimal.valueOf(price), stock);
  }
}
