# BookStore MVP trên SalesPoint

Bài nộp OOSD: phân tích domain, thiết kế kiến trúc và xây dựng ứng dụng bán sách tối thiểu. Sử dụng SalesPoint framework thật; không mô phỏng lại thư viện.

## Mở và chạy nhanh

1. Cài **JDK 25**. Kiểm tra `java -version` và đặt `JAVA_HOME` trỏ tới JDK 25. Với IntelliJ: Project SDK, Maven importer và Maven runner đều chọn JDK 25.
2. Mở thư mục này (chứa `pom.xml`) trong IntelliJ, chọn Load Maven Project. Không cần cài SQL Server/MySQL.
3. Terminal Windows:
   ```powershell
   .\mvnw.cmd clean test
   .\mvnw.cmd spring-boot:run
   ```
   Linux/macOS:
   ```sh
   chmod +x mvnw
   ./mvnw clean test
   ./mvnw spring-boot:run
   ```
4. Mở **http://localhost:8080**. Lần đầu cần Internet để tải Maven 3.9.9 và dependency.
5. Dừng bằng Ctrl+C. Dữ liệu lưu tại `data/bookstore.mv.db`; lần chạy sau được giữ nguyên. Đừng mở hai instance cùng một file H2.

Có thể dùng `run.ps1` hoặc `run.sh` để khởi động. Nếu cổng 8080 bị chiếm:
```powershell
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.arguments=--server.port=8085"
```
Đóng ứng dụng trước khi reset: xóa thư mục `data/` (mất toàn bộ dữ liệu demo). Cài đặt không cần script SQL; Hibernate tạo schema từ entity. Database của test là in-memory riêng.

## Tài khoản demo

| Username | Password | Quyền |
|---|---|---|
| customer | Customer123! | CUSTOMER |
| admin | Admin123! | ADMIN |

Ứng dụng bind 127.0.0.1. Mật khẩu mẫu chỉ dùng học tập. Thanh toán là tiền mặt mô phỏng, không gửi tiền thật. Giá dùng EUR thống nhất với mặc định SalesPoint.

## Chức năng đã hiện thực

- Khách: xem danh mục/chi tiết, tìm tên hoặc tác giả, lọc thể loại.
- Customer: đăng nhập, thêm/xóa giỏ session, xác nhận mua, xem đơn của chính mình.
- Admin: thêm sách với ISBN duy nhất, nhập thêm tồn kho, xem tất cả đơn.
- Server kiểm tra số lượng, ISBN, giá, quyền URL và CSRF. Customer không được vào /admin; admin không được mua sách.
- Checkout chạy trong transaction, kiểm tra lại tồn kho. SalesPoint tự trừ tồn khi completeOrder, ứng dụng không trừ thủ công lần hai.
- Không có đăng ký, sửa/xóa sách, giao hàng, thanh toán online, báo cáo doanh thu. Giỏ không được lưu qua restart.

## Cấu trúc mã nguồn

| Đường dẫn | Vai trò |
|---|---|
| src/main/java/vn/bookstore/catalog/ | Book, BookCatalog, BookService |
| src/main/java/vn/bookstore/order/ | CheckoutService, DTO lịch sử đơn |
| src/main/java/vn/bookstore/web/ | ShopController, NavModel |
| BookStoreApplication.java | Spring Boot, SalesPoint, phân quyền URL |
| DemoData.java | Tạo 6 sách và 2 tài khoản mẫu khi khởi động |
| src/main/resources/templates/ | Giao diện Thymeleaf |
| src/test/java/ | 5 test tích hợp nghiệp vụ |
| docs/ | Domain model, kiến trúc, ảnh chạy thật, kịch bản demo, log kiểm chứng |

## Kiến trúc và domain

Client–server, modular monolith trong một tiến trình Spring Boot. Browser → SecurityFilterChain/ShopController → BookService/CheckoutService → SalesPoint/BookCatalog → JPA/H2.

Domain: Book, StockItem, CustomerAccount, Cart/CartItem, Order/OrderLine. Book là một đầu sách/mặt hàng; tồn kho lưu số bản còn lại. Một đơn có nhiều dòng; mỗi dòng giữ tên/giá lúc mua. StockItem được hiện thực bằng UniqueInventoryItem, CustomerAccount bằng UserAccount của framework. Giỏ nằm trong HTTP session, không phải bảng database.

- Tái sử dụng: Product, Catalog, UniqueInventory, Cart, Order, OrderManagement, UserAccountManagement, DataInitializer, listener Inventory và Accountancy.
- Mở rộng: Book extends Product; BookCatalog extends Catalog<Book> thêm ISBN/tác giả; BookService và CheckoutService phối hợp nghiệp vụ bằng DI.
- Không sửa mã nguồn SalesPoint và không cần áp dụng Adapter Pattern riêng cho kế thừa Book.

Sơ đồ PNG và nguồn Graphviz nằm trong `docs/domain-model.*` và `docs/architecture.*`. Báo cáo Word nằm ở thư mục gốc.

## Kiểm chứng

Đã build/package và chạy trên OpenJDK 25.0.5.1, Maven 3.9.9, SalesPoint 11.0.0, Spring Boot 4.1.1, H2 2.4.240. JUnit **5/5 đạt**: tìm tác giả, checkout trừ tồn/tạo lịch sử, thiếu hàng không tạo đơn, giỏ rỗng, nhập kho.

Các ảnh ở `docs/screenshots/` được chụp từ ứng dụng chạy trên trình duyệt. `browser-results.json` ghi lại assertion của trình duyệt; `docs/evidence/` lưu log package/test và kết quả kiểm tra lưu dữ liệu sau restart. Kịch bản trình diễn chi tiết: `docs/DEMO.md`.

## Giới hạn kỹ thuật

Khóa stockLock trong controller chỉ bảo vệ luồng demo chạy một instance. Không dùng thiết kế khóa này để khẳng định đã giải quyết đồng thời nhiều instance. Khi triển khai thực tế cần khóa/transaction database phù hợp, session bền vững, migration schema và cấu hình bảo mật production.

## Nguồn
- https://st.inf.tu-dresden.de/SalesPoint/salespoint-reference.html
- https://github.com/st-tu-dresden/salespoint/tree/11.0.0
- https://github.com/st-tu-dresden/videoshop
