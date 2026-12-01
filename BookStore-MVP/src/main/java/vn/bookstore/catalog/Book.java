package vn.bookstore.catalog;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import org.javamoney.moneta.Money;
import org.salespointframework.catalog.Product;

/** Adapt the reusable Product aggregate to the bookstore domain. */
@Entity
public class Book extends Product {
  @Column(nullable = false)
  private String author;

  @Column(nullable = false, unique = true)
  private String isbn;

  @Column(nullable = false)
  private String genre;

  @Column(length = 1500)
  private String description;

  protected Book() {}

  public Book(
      String title, Money price, String author, String isbn, String genre, String description) {
    super(title, price);
    this.author = author;
    this.isbn = isbn;
    this.genre = genre;
    this.description = description;
    addCategory(genre);
  }

  public String getAuthor() {
    return author;
  }

  public String getIsbn() {
    return isbn;
  }

  public String getGenre() {
    return genre;
  }

  public String getDescription() {
    return description;
  }
}
