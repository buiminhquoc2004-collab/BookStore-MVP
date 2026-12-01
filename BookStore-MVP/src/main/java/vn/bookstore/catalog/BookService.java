package vn.bookstore.catalog;

import java.math.BigDecimal;
import java.util.List;
import org.javamoney.moneta.Money;
import org.salespointframework.catalog.Product.ProductIdentifier;
import org.salespointframework.inventory.UniqueInventory;
import org.salespointframework.inventory.UniqueInventoryItem;
import org.salespointframework.quantity.Quantity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BookService {
  private final BookCatalog catalog;
  private final UniqueInventory<UniqueInventoryItem> inventory;

  public BookService(BookCatalog catalog, UniqueInventory<UniqueInventoryItem> inventory) {
    this.catalog = catalog;
    this.inventory = inventory;
  }

  public record BookView(
      String id,
      String name,
      String author,
      String isbn,
      String genre,
      String description,
      String price,
      int stock) {}

  @Transactional(readOnly = true)
  public List<BookView> search(String q, String genre) {
    var books =
        q.isBlank()
            ? catalog.findAll()
            : catalog.findByNameContainingIgnoreCaseOrAuthorContainingIgnoreCase(q, q);
    return java.util.stream.StreamSupport.stream(books.spliterator(), false)
        .filter(b -> genre.isBlank() || b.getGenre().equalsIgnoreCase(genre))
        .map(this::view)
        .toList();
  }

  @Transactional(readOnly = true)
  public BookView detail(String id) {
    return view(required(id));
  }

  public Book required(String id) {
    return catalog
        .findById(ProductIdentifier.of(id))
        .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy sách."));
  }

  public int stock(Book b) {
    return inventory
        .findByProduct(b)
        .map(i -> i.getQuantity().getAmount().intValueExact())
        .orElse(0);
  }

  private BookView view(Book b) {
    return new BookView(
        b.getId().toString(),
        b.getName(),
        b.getAuthor(),
        b.getIsbn(),
        b.getGenre(),
        b.getDescription(),
        b.getPrice().toString(),
        stock(b));
  }

  @Transactional
  public Book create(
      String name,
      String author,
      String isbn,
      String genre,
      String description,
      BigDecimal price,
      int quantity) {
    name = clean(name, 150);
    author = clean(author, 150);
    isbn = clean(isbn, 30);
    genre = clean(genre, 80);
    if (description == null
        || description.length() > 1500
        || price == null
        || price.signum() <= 0
        || price.compareTo(new BigDecimal("100000")) > 0
        || price.stripTrailingZeros().scale() > 2
        || quantity < 0
        || quantity > 10000)
      throw new IllegalArgumentException("Giá, tồn kho hoặc mô tả không hợp lệ.");
    if (catalog.findByIsbn(isbn).isPresent())
      throw new IllegalArgumentException("ISBN đã tồn tại.");
    var b = catalog.save(new Book(name, Money.of(price, "EUR"), author, isbn, genre, description));
    inventory.save(new UniqueInventoryItem(b, Quantity.of(quantity)));
    return b;
  }

  @Transactional
  public void restock(String id, int amount) {
    if (amount < 1 || amount > 10000)
      throw new IllegalArgumentException("Số lượng nhập phải từ 1 đến 10000.");
    var b = required(id);
    var i =
        inventory
            .findByProduct(b)
            .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy kho sách."));
    inventory.save(i.increaseQuantity(Quantity.of(amount)));
  }

  private static String clean(String s, int max) {
    if (s == null || s.isBlank() || s.strip().length() > max)
      throw new IllegalArgumentException("Thông tin sách không hợp lệ.");
    return s.strip();
  }
}
