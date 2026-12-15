# EcoGreen – Giai đoạn 6 (Kotlin + XML, ViewBinding)

Bản này mở rộng **giai đoạn 5**, giữ nguyên applicationId `com.example.ecogreen` và các khóa SharedPreferences `ecogreen_local`.

## Đã nâng cấp
- `ProductDetailFragment` + `fragment_product_detail.xml`: hình sản phẩm mẫu, thông tin xuất xứ, yêu thích, chọn số kg, truy xuất, đánh giá và thêm giỏ hàng.
- `CartFragment` + `CartAdapter` (`ListAdapter`, `DiffUtil`) + `fragment_cart.xml` + `item_cart.xml`: danh sách hàng, tăng/giảm/xóa, số lượng/tạm tính, giỏ trống.
- `CheckoutFragment` + `fragment_checkout.xml`: nhập người nhận, điện thoại, địa chỉ, ghi chú; kiểm tra đầu vào; hiển thị tóm tắt; tạo đơn cục bộ.
- Điều hướng qua `MainActivity` nhưng mỗi màn trên có XML riêng và ViewBinding. Dữ liệu sản phẩm tái sử dụng `SampleCatalog`.
- Mỗi đơn sau khi xác nhận vẫn lưu `orders` với `time`, `total`, `status`, `name`, `phone`, `address`, `note`, `items` như trước để các màn hình quản lý kho / giao hàng / đơn hàng cũ đọc được.

## Kiểm tra theo thứ tự
1. Mở project trong Android Studio → Gradle Sync → Run.
2. Trang chủ → nhấn vào Cà chua Đà Lạt → thêm 2 kg vào giỏ.
3. Giỏ hàng → thử +/− và xóa.
4. Nhấn Đặt hàng → bỏ trống số điện thoại để xem lỗi → điền đầy đủ rồi xác nhận.
5. Mục Đơn hàng → xem đơn mới → Tài khoản → Trung tâm vận hành → Kho / Giao hàng để kiểm tra trạng thái.
6. Thử đóng và mở lại ứng dụng, kiểm tra giỏ hàng, thông tin nhận hàng và lịch sử đơn vẫn còn.

## Giới hạn
- Không có thanh toán, xác thực nhân viên, định vị hay kết nối SQL thật.
- Sản phẩm và ảnh là dữ liệu minh họa; phí vận chuyển **không tính** trong bản demo.
- Tồn kho là thông tin minh họa riêng, chưa trừ theo đơn hàng.
- Các màn hình vận hành và đánh giá tiếp tục dùng giao diện cũ; sẽ nâng cấp ở các giai đoạn sau.
- **Chưa build Android thực tế trong môi trường tạo file** (không có Android SDK). Cần Sync/Run trong Android Studio để kiểm tra.
