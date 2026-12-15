# EcoGreen 1.12-demo • Nhóm 11

## Cài đặt

Giải nén rồi mở đúng thư mục EcoGreen chứa settings.gradle.kts trong Android Studio. Dùng JDK đi kèm Android Studio, SDK 37 và Gradle Wrapper. Sync cần Internet nếu máy chưa có thư viện. Chọn máy ảo từ API 26 để xem Database Inspector, nhấn Run. Ứng dụng hỗ trợ từ API 24, hoạt động ngoại tuyến. Màn hình quản trị nằm trong cùng ứng dụng.

## Tài khoản kiểm tra

| Tên đăng nhập | Mật khẩu thử nghiệm | Quyền chính |
|---|---|---|
| customer | Eco@123456 | Đặt, mua lại và hủy đơn mới |
| warehouse | Eco@123456 | Chuẩn bị và bàn giao |
| shipper | Eco@123456 | Xác nhận đã giao |
| admin | Eco@123456 | Thống kê, quản lý đơn và tồn kho |
| supplier | Eco@123456 | Kiểm tra và sửa tồn kho |

Tài khoản → Đổi tài khoản để đăng nhập lại. Tài khoản → Đăng xuất để xóa phiên. Lần mở tiếp theo, ứng dụng đọc tên đã đăng nhập trong SharedPreferences và tra vai trò từ SQLite. Phiên chọn vai trò của phiên bản trước không được tự động sử dụng.

Năm tài khoản chỉ dành cho trình diễn và dùng chung dữ liệu mua sắm trên một máy. Không dùng mật khẩu cá nhân hoặc dữ liệu thật. Mật khẩu mẫu công khai trong tài liệu. Bảng users lưu salt riêng và kết quả PBKDF2, không lưu chuỗi mật khẩu gốc.

## Tạo tệp AAB trên Windows

Sau Gradle Sync, nhấp đúp Tao_AAB.cmd trong thư mục EcoGreen. Tệp chạy :app:bundleDebug, kiểm tra thành phần gói rồi sao chép EcoGreen_1.12_debug.aab ra cùng thư mục và mở Explorer. Chỉ dùng tệp vừa tạo khi cửa sổ hiện AAB DEBUG. Nếu có lỗi, không nộp bản cũ. Có thể chạy trực tiếp trong Terminal PowerShell

    .\gradlew.bat :app:bundleDebug

Bản gốc tại app/build/outputs/bundle/debug/app-debug.aab. Nếu giảng viên yêu cầu release có ký, chọn Build → Generate Signed Bundle / APK → Android App Bundle → app, dùng keystore của nhóm và chọn release. Không đưa khóa ký vào ZIP. Dùng Run để thử trên máy ảo.

## CSDL và demo

Ứng dụng tạo ecogreen.db từ app/src/main/assets/ecogreen.sql. CSDL/ecogreen.db là bản mẫu độc lập, không cần nhập. Cài đè cùng applicationId và cùng khóa ký để nâng cấp từ 1.11. SQLiteOpenHelper tự bổ sung users khi nâng phiên bản CSDL từ 1 lên 2. Không chạy thủ công nang_cap_v1_v2.sql trên CSDL đã nâng cấp. Không gỡ app hoặc xóa dữ liệu nếu muốn giữ đơn cũ.

1. Đăng nhập customer, đặt 2 kg CT01 với thông tin giả lập. Nếu tồn ban đầu là 30 kg, đơn 70.000 đồng làm tồn còn 28 kg.
2. Đổi sang warehouse, chuẩn bị rồi bàn giao. Dùng shipper xác nhận giao, admin xem doanh thu, supplier kiểm tra tồn kho.
3. Mở View → Tool Windows → App Inspection → Database Inspector → com.example.ecogreen → ecogreen.db. Chạy từng câu trong CSDL/kiem_tra.sql.
4. Kiểm tra đăng xuất và mở lại. Nhập sai mật khẩu phải bị từ chối. Dùng customer mở khu vực quản trị phải đăng nhập lại.

## Kiểm thử

    python CSDL/test_sqlite.py
    .\gradlew.bat testDebugUnitTest
    .\gradlew.bat connectedDebugAndroidTest

Lệnh cuối cần thiết bị. EcoDatabaseTest dùng tệp thử riêng. TaiLieuCu chỉ mô tả các phiên bản trước.
