package vn.bookstore.web;

import java.math.BigDecimal;
import org.salespointframework.order.Cart;
import org.salespointframework.order.OrderCompletionFailure;
import org.salespointframework.quantity.Quantity;
import org.salespointframework.useraccount.UserAccount;
import org.salespointframework.useraccount.web.LoggedIn;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import vn.bookstore.catalog.BookService;
import vn.bookstore.order.CheckoutService;

@Controller
@SessionAttributes("cart")
public class ShopController {
  private final BookService books;
  private final CheckoutService checkout;
  // Single-instance demo: serialize stock writes and purchases through this controller.
  private final Object stockLock = new Object();

  public ShopController(BookService books, CheckoutService checkout) {
    this.books = books;
    this.checkout = checkout;
  }

  @ModelAttribute("cart")
  Cart cart() {
    return new Cart();
  }

  @GetMapping({"/", "/books"})
  String index(
      @RequestParam(defaultValue = "") String q,
      @RequestParam(defaultValue = "") String genre,
      Model m) {
    m.addAttribute("books", books.search(q.strip(), genre.strip()));
    m.addAttribute("q", q);
    m.addAttribute("genre", genre);
    return "index";
  }

  @GetMapping("/books/{id}")
  String detail(@PathVariable String id, Model m) {
    try {
      m.addAttribute("book", books.detail(id));
      return "detail";
    } catch (IllegalArgumentException ex) {
      throw new ResponseStatusException(HttpStatus.NOT_FOUND);
    }
  }

  @GetMapping("/cart")
  String basket(@ModelAttribute("cart") Cart cart, Model m) {
    synchronized (cart) {
      m.addAttribute("items", cart.stream().toList());
      m.addAttribute("total", cart.getPrice().toString());
    }
    return "cart";
  }

  @PostMapping("/cart/add")
  String add(
      @RequestParam String id,
      @RequestParam int amount,
      @ModelAttribute("cart") Cart cart,
      RedirectAttributes r) {
    try {
      synchronized (cart) {
        var b = books.required(id);
        int current = cart.getQuantity(b).getAmount().intValueExact();
        if (amount < 1
            || amount > 100
            || current + amount > 100
            || current + amount > books.stock(b))
          throw new IllegalArgumentException("Số lượng không hợp lệ hoặc vượt tồn kho.");
        cart.addOrUpdateItem(b, Quantity.of(amount));
      }
      r.addFlashAttribute("message", "Đã thêm sách vào giỏ.");
    } catch (IllegalArgumentException ex) {
      r.addFlashAttribute("error", ex.getMessage());
    }
    return "redirect:/cart";
  }

  @PostMapping("/cart/remove")
  String remove(@RequestParam String id, @ModelAttribute("cart") Cart cart) {
    synchronized (cart) {
      cart.removeItem(id);
    }
    return "redirect:/cart";
  }

  @PostMapping("/cart/clear")
  String clear(@ModelAttribute("cart") Cart cart) {
    synchronized (cart) {
      cart.clear();
    }
    return "redirect:/cart";
  }

  @PostMapping("/checkout")
  String purchase(
      @ModelAttribute("cart") Cart cart, @LoggedIn UserAccount user, RedirectAttributes r) {
    try {
      synchronized (stockLock) {
        synchronized (cart) {
          checkout.checkout(cart, user);
          cart.clear();
        }
      }
      r.addFlashAttribute("message", "Mua sách thành công (thanh toán tiền mặt mô phỏng).");
      return "redirect:/orders";
    } catch (OrderCompletionFailure | IllegalArgumentException | IllegalStateException ex) {
      r.addFlashAttribute("error", "Không thể mua sách: " + ex.getMessage());
      return "redirect:/cart";
    }
  }

  @GetMapping("/orders")
  String history(@LoggedIn UserAccount user, Model m) {
    m.addAttribute("orders", checkout.history(user));
    m.addAttribute("heading", "Đơn hàng của tôi");
    return "orders";
  }

  @GetMapping("/admin")
  String admin(Model m) {
    m.addAttribute("books", books.search("", ""));
    return "admin";
  }

  @PostMapping("/admin/books")
  String create(
      @RequestParam String name,
      @RequestParam String author,
      @RequestParam String isbn,
      @RequestParam String genre,
      @RequestParam String description,
      @RequestParam BigDecimal price,
      @RequestParam int quantity,
      RedirectAttributes r) {
    try {
      synchronized (stockLock) {
        books.create(name, author, isbn, genre, description, price, quantity);
      }
      r.addFlashAttribute("message", "Đã tạo sách.");
    } catch (IllegalArgumentException ex) {
      r.addFlashAttribute("error", ex.getMessage());
    }
    return "redirect:/admin";
  }

  @PostMapping("/admin/restock")
  String restock(@RequestParam String id, @RequestParam int amount, RedirectAttributes r) {
    try {
      synchronized (stockLock) {
        books.restock(id, amount);
      }
      r.addFlashAttribute("message", "Đã nhập kho.");
    } catch (IllegalArgumentException ex) {
      r.addFlashAttribute("error", ex.getMessage());
    }
    return "redirect:/admin";
  }

  @GetMapping("/admin/orders")
  String allOrders(Model m) {
    m.addAttribute("orders", checkout.all());
    m.addAttribute("heading", "Tất cả đơn hàng");
    return "orders";
  }
}
