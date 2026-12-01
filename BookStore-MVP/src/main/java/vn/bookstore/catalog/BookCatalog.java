package vn.bookstore.catalog;

import java.util.Optional;
import org.salespointframework.catalog.Catalog;
import org.springframework.data.util.Streamable;

/** Keep the framework's CRUD and category queries, add book-specific queries. */
public interface BookCatalog extends Catalog<Book> {
  Streamable<Book> findByNameContainingIgnoreCaseOrAuthorContainingIgnoreCase(
      String name, String author);

  Optional<Book> findByIsbn(String isbn);
}
