# EcoGreen – Giai đoạn 2 (Kotlin + XML)

## Đã bổ sung
- Trang chủ 8 nông sản, tìm kiếm theo tên/vùng trồng, lọc danh mục.
- Chi tiết nông sản, truy xuất nguồn gốc mẫu (không phải chứng nhận thật).
- Sản phẩm yêu thích (lưu SharedPreferences).
- Giỏ hàng: thêm/bớt số lượng, tính tổng (lưu SharedPreferences).
- Đặt hàng: nhập người nhận, số điện thoại, địa chỉ, ghi chú; kiểm tra dữ liệu.
- Lịch sử đơn hàng kèm các sản phẩm và địa chỉ (lưu SharedPreferences).
- Hồ sơ người mua (lưu SharedPreferences).
- ViewBinding và xử lý nút Back bằng OnBackPressedDispatcher.

## Cách mở
1. Giải nén ở đường dẫn không dấu, ví dụ D:\\AndroidProjects\\EcoGreen.
2. Android Studio > Open > thư mục EcoGreen.
3. Sync Gradle, chọn máy ảo, Run.
4. Nếu máy ảo lag: Device Manager > Cold Boot Now.

## Giới hạn
- Chưa có backend, đăng nhập thật, thanh toán trực tuyến, dữ liệu kho/giao vận thật.
- Chưa triển khai đủ các vai trò và toàn bộ màn hình Figma.
- Chưa chạy được Android Gradle build trong môi trường tạo file; cần kiểm tra trên Android Studio của người dùng.
- Dữ liệu mẫu chỉ phục vụ demo; không dùng để khẳng định nguồn gốc/chứng nhận thực tế.
