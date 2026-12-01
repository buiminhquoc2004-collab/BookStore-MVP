package vn.bookstore.order;

import java.util.List;
import org.salespointframework.order.Cart;
import org.salespointframework.order.Order;
import org.salespointframework.order.OrderManagement;
import org.salespointframework.payment.Cash;
import org.salespointframework.useraccount.UserAccount;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.bookstore.catalog.BookService;

@Service
public class CheckoutService {
  private final OrderManagement<Order> orders;
  private final BookService books;

  public CheckoutService(OrderManagement<Order> orders, BookService books) {
    this.orders = orders;
    this.books = books;
  }

  @Transactional
  public void checkout(Cart cart, UserAccount user) {
    if (cart.isEmpty()) throw new IllegalArgumentException("Giỏ hàng đang trống.");
    var order = new Order(user.getId(), Cash.CASH);
    // Reload products and quantities from the database; never trust posted prices.
    for (var item : cart) {
      var book = books.required(item.getProduct().getId().toString());
      if (books.stock(book) < item.getQuantity().getAmount().intValueExact())
        throw new IllegalArgumentException("Không đủ tồn kho: " + book.getName());
      if (!book.getPrice().isEqualTo(item.getProduct().getPrice()))
        throw new IllegalArgumentException("Giá sách thay đổi; vui lòng thêm lại sách.");
      order.addOrderLine(book, item.getQuantity());
    }
    if (!orders.payOrder(order)) throw new IllegalStateException("Không thể ghi nhận thanh toán.");
    orders.completeOrder(order); // Salespoint publishes events to Inventory and Accountancy.
    // Caller clears cart only after the transaction returns successfully.
  }

  public record LineView(String name, String quantity, String price) {}

  public record OrderView(
      String id, String user, String date, String status, String total, List<LineView> lines) {}

  private OrderView view(Order o) {
    return new OrderView(
        o.getId().toString(),
        o.getUserAccountIdentifier().toString(),
        String.valueOf(o.getDateCreated()),
        o.getOrderStatus().name(),
        o.getTotal().toString(),
        o.getOrderLines().stream()
            .map(
                l ->
                    new LineView(
                        l.getProductName(),
                        l.getQuantity().getAmount().toPlainString(),
                        l.getPrice().toString()))
            .toList());
  }

  @Transactional(readOnly = true)
  public List<OrderView> history(UserAccount user) {
    return orders.findBy(user).stream().map(this::view).toList();
  }

  @Transactional(readOnly = true)
  public List<OrderView> all() {
    return orders.findAll(org.springframework.data.domain.Pageable.unpaged()).stream()
        .map(this::view)
        .toList();
  }
}
