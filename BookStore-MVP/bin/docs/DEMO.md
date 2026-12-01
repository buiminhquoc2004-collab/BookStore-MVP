# Kịch bản trình diễn khoảng 5 phút

1. `java -version`, `./mvnw test`, `./mvnw spring-boot:run` (Windows: `mvnw.cmd`). Mở http://localhost:8080.
2. Khách chưa đăng nhập: xem 6 sách mẫu, tìm `Fowler`, mở chi tiết Refactoring.
3. Đăng nhập `customer / Customer123!`. Chọn Clean Code, số lượng 2, thêm giỏ. Tổng EUR 64.
4. Xác nhận mua. Lịch sử có đơn COMPLETED. Mở lại Clean Code: tồn 12 → 10 nếu dữ liệu mới.
5. Mở /admin bằng customer: nhận 403. Đăng xuất.
6. Đăng nhập `admin / Admin123!`, /admin: nhập thêm 3 Clean Code. Tồn 10 → 13.
7. Thêm sách ISBN mới, kiểm tra danh mục. Thử ISBN đã dùng: bị từ chối. /admin/orders: xem đơn vừa mua.
8. Dừng app và chạy lại: dữ liệu vẫn còn trong H2 file. Giỏ hàng session không được bảo toàn khi restart.

## Giải thích thiết kế khi vấn đáp
- Book kế thừa Product vì sách là một loại sản phẩm; không khai báo lại name/price/id.
- BookCatalog kế thừa Catalog<Book> và thêm truy vấn ISBN/tác giả.
- BookService điều phối catalog và inventory trong transaction.
- CheckoutService kiểm tra giỏ, tồn kho rồi gọi OrderManagement. Inventory listener tự trừ kho khi hoàn tất; không trừ lần thứ hai.
- OrderLine lưu tên/giá tại thời điểm mua; đơn không lấy lại giá mới để tính lịch sử.
- UI không quyết định quyền; SecurityFilterChain kiểm tra URL phía server. CSRF vẫn bật.
- H2 file đủ cho MVP một instance. Khi nhiều instance cần xem lại khóa tồn kho và quản lý session.

Giá là EUR do dùng mặc định tiền tệ SalesPoint. Thanh toán tiền mặt mô phỏng, không tích hợp cổng thanh toán hay giao hàng.
