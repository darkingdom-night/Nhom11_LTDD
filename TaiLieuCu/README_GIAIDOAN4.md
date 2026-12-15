# EcoGreen – Giai đoạn 4 (Kotlin + XML)

Tiếp nối giai đoạn 3. Mở thư mục EcoGreen trong Android Studio, Sync và Run.

## Chức năng bổ sung
- Tài khoản → Trung tâm vận hành: 4 vai trò mô phỏng.
- Nhà cung cấp: xem danh sách sản phẩm, cập nhật tồn kho cục bộ (SharedPreferences).
- Quản trị viên: thống kê tổng đơn, đơn đã giao/hủy, doanh thu mô phỏng.
- Kho: nhận đơn, chuẩn bị, bàn giao cho giao hàng.
- Giao hàng: xem thông tin nhận hàng và xác nhận đã giao.
- Đơn hàng của khách cập nhật trạng thái từ cùng một bộ dữ liệu.

## Cách thử
1. Trang chủ → thêm nông sản vào giỏ → đặt hàng, nhập tên, SĐT và địa chỉ.
2. Tài khoản → Trung tâm vận hành → Nhân viên kho → bắt đầu chuẩn bị → bàn giao.
3. Trung tâm vận hành → Nhân viên giao hàng → xác nhận đã giao.
4. Xem Đơn hàng → chi tiết để kiểm tra trạng thái, hoặc vào Quản trị viên xem thống kê.
5. Nhà cung cấp → cập nhật tồn kho; đóng và mở lại ứng dụng để xác nhận dữ liệu còn.

**Giới hạn:** Tất cả vai trò và thao tác là demo trên một thiết bị. Không có đăng nhập/phân quyền thật, không đồng bộ server, không có thanh toán hay giao hàng thực. Tồn kho minh họa chưa tự động trừ khi đặt hàng. UI vẫn là bản demo, chưa tái tạo 102 màn hình Figma hoặc kiến trúc Fragment/RecyclerView/MVVM.

Chưa xác minh Gradle build trong môi trường tạo file.
