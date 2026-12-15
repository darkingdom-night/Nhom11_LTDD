# EcoGreen – Giai đoạn 8 (Kotlin + XML + ViewBinding)

## Những phần đã nâng cấp

- `RolesHubFragment`: trung tâm vận hành với 4 vai trò mô phỏng, tình hình đơn hàng trên thiết bị.
- `SupplierFragment` + `SupplierStockAdapter`: danh mục nông sản và tồn kho bằng RecyclerView + ListAdapter/DiffUtil; chỉnh sửa kg bằng MaterialAlertDialog, lưu `stock_<id>` trong SharedPreferences.
- `AdminDashboardFragment`: tổng đơn, đang xử lý, hoàn tất, hủy và doanh thu demo (chỉ cộng đơn có trạng thái `Đã giao (mô phỏng)`).
- `OperationsFragment` + `OperationalOrderAdapter`: giao diện thống nhất cho kho, giao hàng và quản lý đơn; danh sách bằng RecyclerView, các bước xử lý được xác nhận trước khi thay đổi.
- `MainActivity`: thay phần vai trò dùng View sinh động bằng Fragment/XML; dùng lại key `orders` và các key cũ, nâng `versionCode` lên 8.

## Quy trình mô phỏng

1. Trang chủ → chọn nông sản → thêm giỏ → nhập thông tin → đặt hàng.
2. Tài khoản → Trung tâm vận hành → Nhân viên kho → **Bắt đầu chuẩn bị** → **Bàn giao cho giao hàng**.
3. Trung tâm vận hành → Nhân viên giao hàng → **Xác nhận đã giao**.
4. Tài khoản → Trung tâm vận hành → Quản trị viên → kiểm tra tổng đơn, doanh thu.
5. Nhà cung cấp → cập nhật số kg tồn kho → quay lại xem số mới.
6. Tab Đơn hàng → xem chi tiết và trạng thái mới nhất.

## Quy tắc dữ liệu

- Không thể bỏ qua trạng thái: `Đã tiếp nhận` → `Đang chuẩn bị` → `Đang giao` → `Đã giao` (đều có hậu tố `(mô phỏng)`).
- Đơn đã hủy hoặc đã giao không được chuyển trạng thái tiếp.
- Không trừ số kg tồn khi đặt hàng; tồn kho chỉ là số liệu demo độc lập.
- Dữ liệu vẫn nằm trong `SharedPreferences` của thiết bị, không có tài khoản thật, quyền truy cập thật, thanh toán hay dịch vụ giao hàng thật.
- Đơn hàng cũ từ các giai đoạn trước vẫn đọc qua key `orders` ở JSON cũ. Không gỡ ứng dụng khi nâng cấp nếu muốn giữ dữ liệu.

## Cách mở và chạy

1. Giải nén file ZIP vào `D:\AndroidProjects\EcoGreen8\` (không dùng dấu tiếng Việt trong đường dẫn).
2. Android Studio → File → Open → chọn thư mục `EcoGreen` bên trong.
3. Sync Gradle (cần Internet để tải dependencies nếu chưa cache).
4. Chọn máy ảo rồi Run.

## Trạng thái kiểm thử

Đã kiểm tra XML, tên ID của ViewBinding, kiểm tra cấu trúc mã/model và tính toàn vẹn ZIP.
Chưa xác thực build Android và thao tác máy ảo trong môi trường tạo file vì không có Android SDK. Nếu máy bạn báo `BUILD FAILED`, gửi phần lỗi đầu tiên trong tab Build để sửa đúng nguyên nhân.

## Hướng giai đoạn 9

Bổ sung chọn vai trò/đăng nhập mô phỏng, chuẩn hóa lưu trữ và đồng nhất giao diện phần còn lại; vẫn có thể tiếp tục offline hoặc chuyển sang backend riêng nếu thay đổi phạm vi.
