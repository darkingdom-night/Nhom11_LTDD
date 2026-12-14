# EcoGreen Giai đoạn 9 – Phiên người dùng và vai trò DEMO OFFLINE

Dự án là ứng dụng Android Studio **Kotlin + XML**, tiếp tục từ **Giai đoạn 8 (bản đã sửa RolesHubFragment)**.

## Chức năng bổ sung

1. **Màn hình chọn vai trò demo**: người dùng nhập tên hiển thị (2–60 ký tự), chọn Khách hàng, Nhà cung cấp, Quản trị viên, Nhân viên kho hoặc Giao hàng. Nút trải nghiệm nhanh là khách hàng demo. Đây **không phải** hệ thống đăng nhập thực tế; không có mật khẩu, OTP hay kiểm tra danh tính.
2. **Lưu phiên cục bộ** (`demo_name`, `demo_role`) trong SharedPreferences. Đóng/mở ứng dụng tiếp tục vào vai trò đã chọn.
3. **Đổi vai trò và kết thúc phiên** tại Tài khoản. Kết thúc phiên chỉ xóa 2 khóa phiên, giữ nguyên dữ liệu đơn hàng, giỏ hàng, yêu thích, tồn kho và hồ sơ nhận hàng. Trung tâm vận hành vẫn cho phép chuyển vai trò nhanh.
4. **Kiểm tra thao tác theo vai trò demo**: chỉ khách hàng mới đặt hàng; chỉ quản trị viên xem nút quản lý đơn và cập nhật tổng quát; kho xử lý nhận/chuẩn bị; giao hàng xác nhận đã giao; nhà cung cấp hoặc quản trị viên cập nhật tồn kho. Đây là kiểm tra nghiệp vụ trong giao diện, **không phải bảo mật/phân quyền thật**.
5. **Liên kết tồn kho**: đơn đặt mới ở giai đoạn 9 trừ tồn kho demo, đơn đặt mới hủy được trả kho một lần. Đơn cũ được giữ nguyên, không trừ kho lại. Không vượt tồn kho khi thêm giỏ và mua lại.

## Cách mở

1. Giải nén trong thư mục đường dẫn **không dấu**, ví dụ `D:\AndroidProjects\EcoGreen9`.
2. Android Studio > **Open** > chọn thư mục `EcoGreen`.
3. **Sync Project with Gradle Files**, sau đó **Run app** trên máy ảo Pixel 7.
4. Nếu cần giữ dữ liệu giai đoạn trước, cài đè bản mới lên cùng ứng dụng `com.example.ecogreen`; đừng gỡ ứng dụng hay Clear data.

## Kịch bản demo đề nghị

- Mở lần đầu: chọn `Khách hàng`, thêm sản phẩm, thanh toán COD mô phỏng, xem đơn hàng.
- Tài khoản > Đổi người dùng/vai trò > `Nhân viên kho`: chuẩn bị và bàn giao đơn.
- Tài khoản > Đổi người dùng/vai trò > `Nhân viên giao hàng`: đánh dấu đã giao.
- Đổi sang `Quản trị viên`: xem thống kê và trạng thái đơn.
- Đổi sang `Nhà cung cấp`: chỉnh tồn kho.
- Tài khoản > Kết thúc phiên: vào lại màn hình chọn vai trò; dữ liệu vẫn còn.

## Cảnh báo và giới hạn

- Mọi vai trò và đơn hàng đều được **mô phỏng trên một máy**, dùng chung một kho SharedPreferences; không có dữ liệu đồng bộ, máy chủ, SQL Server hay thanh toán thật.
- Thao tác chọn vai trò không phải cơ chế bảo vệ API hoặc dữ liệu. Không sử dụng cho sản phẩm thực tế.
- Giai đoạn 10 cần kiểm thử toàn bộ luồng chức năng, tối ưu giao diện, kiểm tra rotation/lifecycle và chuẩn bị demo nộp giảng viên.
