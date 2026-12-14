# Checklist kiểm thử EcoGreen giai đoạn 10

Đánh dấu theo kết quả trên máy ảo Android Studio. **Không coi mục chưa thử là đã đạt.**

## A. Khởi chạy

- [ ] Mở thư mục `EcoGreen` không có dấu tiếng Việt trong đường dẫn.
- [ ] Gradle Sync thành công.
- [ ] `Build > Rebuild Project` cho kết quả `BUILD SUCCESSFUL`.
- [ ] `Run app` mở đúng logo/giao diện EcoGreen, không phải ứng dụng khác.
- [ ] Giao diện không nằm dưới status bar / navigation bar.
- [ ] Ứng dụng mở lại sau khi đóng không mất đơn/giỏ hàng.

## B. Mua sắm (vai trò Khách hàng)

- [ ] Trang chủ hiển thị 8 sản phẩm, lọc danh mục, tìm kiếm theo tên/vùng trồng.
- [ ] Chọn sản phẩm mở chi tiết; thêm/bỏ yêu thích; truy xuất nguồn gốc ghi rõ minh họa.
- [ ] Chọn số kg; tăng/giảm trong giỏ, xóa sản phẩm, tính tổng đúng.
- [ ] Không thể thêm quá tồn kho hoặc quá **100 kg/sản phẩm**.
- [ ] Đặt hàng khi thiếu tên, số điện thoại hoặc địa chỉ: báo lỗi, không tạo đơn.
- [ ] Xác nhận đơn: hộp thoại tóm tắt dữ liệu → chọn **Kiểm tra lại** không tạo đơn.
- [ ] Xác nhận đơn → đơn mới xuất hiện trong danh sách, giỏ hàng trống, tồn kho giảm.
- [ ] Đơn vừa tiếp nhận có thể hủy → trạng thái Đã hủy, tồn kho hoàn lại **một lần**.
- [ ] Đơn đã xử lý/đã giao không có nút hủy.
- [ ] Mua lại đơn cũ thêm được sản phẩm còn hàng; không vượt giới hạn giỏ.
- [ ] Đánh giá có tên/nội dung, lưu và hiển thị sau khi mở lại.

## C. Vai trò và vận hành

- [ ] Đổi sang Kho: Đã tiếp nhận → Đang chuẩn bị → Đang giao.
- [ ] Đổi sang Giao hàng: Đang giao → Đã giao.
- [ ] Kho không nhảy cóc trực tiếp từ Đã tiếp nhận sang Đã giao.
- [ ] Giao hàng không xử lý đơn Đã hủy.
- [ ] Quản trị xem được số đơn, đã giao, đã hủy và doanh thu **chỉ từ đơn đã giao**.
- [ ] Nhà cung cấp sửa tồn kho và dữ liệu giữ sau khi mở lại.
- [ ] Khách hàng không thể tự cập nhật tồn kho hoặc xử lý trạng thái theo vai trò quản trị.
- [ ] Tài khoản → Hướng dẫn demo hiển thị đầy đủ 4 bước.
- [ ] Đăng xuất về chọn vai trò nhưng **không xóa dữ liệu cục bộ**.

## D. Độ ổn định

- [ ] Xoay máy khi đang xem chi tiết sản phẩm: vẫn ở đúng sản phẩm và số kg đã chọn.
- [ ] Xoay máy tại Giỏ hàng/Đơn hàng/Trung tâm vận hành: không trở lại Trang chủ bất ngờ.
- [ ] Nhấn Back lần lượt từ Truy xuất → Chi tiết → Trang chủ.
- [ ] Dùng thử bàn phím mềm trên màn đặt hàng; nút xác nhận không bị che hoàn toàn.
- [ ] Chuyển hệ thống qua sáng/tối: các nhãn chính còn đọc được.
- [ ] Không có lỗi `FATAL EXCEPTION` trong Logcat khi kiểm tra các luồng trên.

## E. Unit test trên máy có Android SDK

Trong Android Studio mở cửa sổ Terminal tại thư mục `EcoGreen`:

Windows:

```powershell
.\gradlew.bat testDebugUnitTest
.\gradlew.bat assembleDebug
```

Kết quả mong đợi là `BUILD SUCCESSFUL`. Các phép kiểm đã biên dịch ngoài Android Studio **không thay thế** hai lệnh trên.

## Khi gặp lỗi

1. Lấy ảnh cửa sổ **Build Output** (không chỉ tab Problems).
2. Nếu ứng dụng chạy rồi bị đóng, lọc **Logcat** theo `com.example.ecogreen` và tìm `FATAL EXCEPTION`.
3. Gửi tên file, dòng lỗi đầu tiên cùng ảnh hiện trạng máy ảo.
4. Tránh **Clear storage** hoặc gỡ app nếu muốn giữ dữ liệu từ các giai đoạn trước.
