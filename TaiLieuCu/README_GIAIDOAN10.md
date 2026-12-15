# EcoGreen — Giai đoạn 10 (bản demo cuối kỳ, offline)

**Phiên bản:** 1.10-demo (`versionCode = 10`)  
**Nền tảng:** Android Studio, Kotlin, XML, ViewBinding, Fragment, RecyclerView, ViewModel/LiveData  
**Nguồn dữ liệu:** 8 sản phẩm mẫu + `SharedPreferences` trên **một** thiết bị.

## Đã nâng cấp so với giai đoạn 9

1. **Giữ màn hình khi xoay thiết bị:** `MainActivity.onSaveInstanceState` lưu màn hình và trạng thái điều hướng cơ bản; Fragment được hệ thống Android khôi phục thay vì luôn quay về màn hình mặc định. Ở màn hình sản phẩm, số kg đã chọn cũng được lưu khi xoay.
2. **Giữ giao diện khỏi vùng hệ thống:** cập nhật insets cho Android 15+ để thanh công cụ và menu dưới không chồng lên thanh trạng thái hoặc thanh cử chỉ.
3. **Tăng an toàn giỏ hàng:** giới hạn **100 kg/sản phẩm** trong bản demo, kiểm tra tồn kho lúc thêm và đặt hàng, kiểm tra cả khi mua lại đơn cũ. Giới hạn chỉ để tránh số tiền minh họa bị tràn kiểu số nguyên, **không phải chính sách bán hàng thực**.
4. **Dữ liệu cục bộ bền hơn:** tránh crash khi JSON lưu trong giỏ hàng, yêu thích, đơn hàng hoặc đánh giá không hợp lệ; loại ID sản phẩm không có trong danh mục và bỏ số lượng âm/0 khi nạp giỏ.
5. **Xác nhận đặt hàng:** hộp thoại xác nhận tên, điện thoại, địa chỉ, tổng tiền trước khi tạo đơn. Không thu tiền thật.
6. **Đơn hàng theo vai trò:** chỉ vai trò Khách hàng hiển thị thao tác hủy/mua lại ở màn chi tiết; các kiểm tra nghiệp vụ cũ trong `MainActivity` vẫn giữ nguyên.
7. **Hướng dẫn trình diễn:** ở **Tài khoản → Hướng dẫn demo cuối kỳ** có sẵn thứ tự trình diễn khách hàng → kho → giao hàng → quản trị/nhà cung cấp.
8. **Bảo vệ dữ liệu demo:** tắt cơ chế sao lưu ứng dụng, loại SharedPreferences khỏi cấu hình sao lưu/di chuyển dữ liệu mẫu. Không cần khai báo quyền mạng.
9. **Bộ kiểm thử mới:** `DemoCartPolicyTest.kt` cho quy tắc số lượng; giữ các kiểm thử `DemoPolicyTest.kt` đã có.

## Cách mở

1. Giải nén file ZIP vào một đường dẫn **không dấu**, ví dụ `D:\AndroidProjects\EcoGreen10\`.
2. Vào Android Studio → **File > Open** → chọn thư mục **`EcoGreen`** nằm trong thư mục vừa giải nén.
3. Đồng bộ Gradle (**Sync Project with Gradle Files**). Nếu thư viện chưa được tải, cần kết nối Internet ở bước này.
4. Chọn máy ảo đã cấu hình, nhấn **Run app**.
5. Để giữ đơn hàng và giỏ hàng cũ, hãy **cài đè** cùng `applicationId = com.example.ecogreen` thay vì gỡ ứng dụng hoặc Clear storage. Cài đè chỉ giữ dữ liệu nếu bản trước dùng cùng chữ ký ứng dụng.

### Khi máy ảo Pixel 7 API 37.2 bị lag

- Mở **Device Manager → Stop → Cold Boot Now** máy ảo.
- Nếu vẫn chậm, dùng máy ảo Pixel 5/6 API 35 với cấu hình nhẹ hơn (nếu có); ứng dụng hỗ trợ `minSdk = 24`.
- Dòng **BUILD SUCCESSFUL** chỉ xác nhận build thành công. Phải mở đúng EcoGreen trên máy ảo và thử chức năng thực tế.

## Kịch bản demo khoảng 5–8 phút

1. Chọn vai trò **Khách hàng** (không cần mật khẩu, đây là phiên mô phỏng).
2. Trang chủ → tìm “cà chua” → chi tiết → truy xuất nguồn gốc → thêm 2 kg vào giỏ → điền **thông tin giả lập** → xác nhận đặt hàng.
3. Vào **Đơn hàng** → mở đơn vừa tạo; ghi nhận trạng thái **Đã tiếp nhận (mô phỏng)**.
4. Tài khoản → Đổi vai trò → **Nhân viên kho** → bắt đầu chuẩn bị → bàn giao.
5. Đổi vai trò → **Giao hàng** → xác nhận đã giao.
6. Đổi vai trò → **Quản trị viên** → xem thống kê; sang **Nhà cung cấp** để cập nhật tồn kho mẫu.
7. Trở lại **Khách hàng** → xem đơn đã giao và thử chức năng mua lại/đánh giá.

> Mọi mã lô sản xuất, trạng thái, giao nhận, tồn kho, người dùng và thanh toán đều là **mô phỏng**, không được xác thực độc lập. Không nhập thông tin cá nhân thật khi trình diễn.

## Kiểm thử / giới hạn

- **Đã kiểm tra ngoài Android Studio:** cú pháp 43 XML, đối chiếu tham chiếu ViewBinding với ID, không có ID trùng trong cùng layout, và 17 phép kiểm logic Kotlin biên dịch/chạy bằng `kotlinc` trên máy kiểm tra. File ZIP được kiểm tra độ toàn vẹn.
- **Chưa kiểm thử tại môi trường đóng gói:** `./gradlew assembleDebug`, `./gradlew testDebugUnitTest` và thao tác trực tiếp trên máy ảo; cần kiểm tra các bước này trong Android Studio của bạn. Tham khảo `KIEM_THU_GIAIDOAN10.md`.
- **Không có SQL Server/Firebase/backend, OTP, phân quyền bảo mật, thanh toán thật, hệ thống vận chuyển thật.** Dữ liệu giữa các máy không đồng bộ.
- Đây là **bản demo các luồng chính**, chưa phải bản triển khai đầy đủ cả hơn 100 màn hình Figma; màn hình đánh giá vẫn dùng một phần View tạo bằng Kotlin trong `MainActivity`.
