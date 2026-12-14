# EcoGreen - Giai đoạn 3 (Kotlin + XML)

Tiếp nối giai đoạn 2, giữ nguyên ViewBinding và SharedPreferences.

## Bổ sung
- Chi tiết đơn hàng: người nhận, số điện thoại, địa chỉ, sản phẩm, tổng tiền.
- Hủy đơn ở trạng thái mới tiếp nhận, có hộp thoại xác nhận.
- Mua lại đơn hàng: thêm các sản phẩm vào giỏ.
- Đánh giá sao và nhận xét từng sản phẩm, lưu trên máy.
- Màn hình quản lý đơn mô phỏng: tiếp nhận -> chuẩn bị -> đang giao -> đã giao.

## Thử nhanh
1. Mở project bằng Android Studio, Gradle Sync, Run.
2. Tạo đơn hàng từ giỏ, mở Đơn hàng > Xem chi tiết.
3. Thử hủy hoặc mua lại.
4. Vào Tài khoản > Quản lý đơn (demo) để chuyển trạng thái.
5. Vào Chi tiết sản phẩm > Đánh giá để gửi nhận xét.

## Giới hạn
- Chưa có backend, đăng nhập, phân quyền thật, thanh toán hoặc giao hàng thật.
- Dữ liệu mẫu, đánh giá và trạng thái đơn chỉ lưu trên thiết bị.
- Chưa tái tạo đầy đủ thiết kế Figma.
- Chưa được xác nhận build thành công trong môi trường tạo file; cần chạy thử trên Android Studio.
