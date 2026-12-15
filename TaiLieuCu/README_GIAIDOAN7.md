# EcoGreen – Giai đoạn 7 (Kotlin + XML + dữ liệu cục bộ)

## Đã nâng cấp

- `OrdersFragment`: danh sách đơn hàng bằng RecyclerView + ListAdapter + DiffUtil; lọc Tất cả / Đang xử lý / Đang giao / Hoàn tất / Đã hủy.
- `OrderDetailFragment`: thông tin người nhận, sản phẩm, tổng tiền, tiến trình trạng thái; hủy đơn khi mới tiếp nhận; mua lại vào giỏ hàng.
- `ProfileFragment`: thông tin người nhận, sửa và lưu vào SharedPreferences; liên kết tới yêu thích, đơn hàng và trung tâm vận hành.
- `TraceFragment`: thông tin lô mô phỏng và 4 giai đoạn từ gieo trồng đến đóng gói, không đưa ra tuyên bố chứng nhận thật.
- `MainActivity`: điều hướng tới Fragment mới, giữ dữ liệu đơn hàng `orders` và các key `buyer_*`, `cart`, `favorites` cũ.
- Dùng lại màu sắc, thẻ bo góc và bố cục tham chiếu trong bộ Figma EcoGreen.

## Cách mở

1. Giải nén ZIP vào đường dẫn không dấu, ví dụ `D:\AndroidProjects\EcoGreen7\EcoGreen`.
2. Android Studio → File → Open → chọn thư mục `EcoGreen`.
3. Sync Gradle và Run trên máy ảo.
4. Không gỡ bản EcoGreen cũ nếu muốn giữ dữ liệu, dùng cùng applicationId `com.example.ecogreen` và versionCode đã tăng thành 7.

## Luồng kiểm thử thủ công

1. Trang chủ → chọn nông sản → chi tiết → Truy xuất nguồn gốc → quay lại.
2. Thêm nông sản vào giỏ → đặt hàng → tab Đơn hàng → lọc Đang xử lý → xem chi tiết → hủy (chỉ khi đã tiếp nhận).
3. Với một đơn chưa hủy: xem chi tiết → Mua lại → kiểm tra giỏ hàng.
4. Tab Tài khoản → nhập tên, điện thoại (10–11 chữ số), địa chỉ → Lưu → đóng ứng dụng → mở lại, kiểm tra dữ liệu.
5. Tài khoản → Trung tâm vận hành → kho → xác nhận chuẩn bị → bàn giao → giao hàng → xác nhận đã giao; vào tab Đơn hàng lọc Hoàn tất.

## Giới hạn

- Đây là phiên bản demo offline, không có xác thực người dùng, thanh toán, vận chuyển hay chứng nhận chất lượng thật.
- Vùng xử lý nhà cung cấp / kho / giao hàng / quản trị, và đánh giá sản phẩm vẫn dùng một số View tạo động từ MainActivity; dự kiến chuyển sang XML sau.
- Đã kiểm tra cú pháp XML, tham chiếu ViewBinding và cấu trúc ZIP; chưa chạy full Gradle build trên thiết bị Android do môi trường không có Android SDK.
