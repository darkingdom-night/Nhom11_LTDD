# EcoGreen 1.11-demo • Nhóm 11

## Chạy trên Android Studio

1. Giải nén, mở **EcoGreen** (thư mục có settings.gradle.kts). Dùng cấu hình SDK 37 và Gradle Wrapper của dự án. Lần đầu Sync cần Internet nếu máy chưa có thư viện.
2. Nhấn Run trên máy ảo API 26 trở lên để tiện xem Database Inspector. App hỗ trợ từ API 24. SQLite có sẵn trên Android, không yêu cầu máy chủ.
3. Khi chạy lần đầu, EcoDatabase.kt tạo ecogreen.db từ app/src/main/assets/ecogreen.sql. Tệp CSDL/ecogreen.db là bản mẫu để nộp, không tự cập nhật theo máy ảo. Không cần nhập tệp này vào app.
4. Để giữ dữ liệu phiên bản trước, cập nhật trên cùng thiết bị bằng cùng applicationId và khóa ký. Không gỡ app hoặc xóa dữ liệu. Lần đầu tạo CSDL, dữ liệu hợp lệ trong ecogreen_local được nhập một lần. Giá từng dòng đơn cũ lấy từ danh mục ban đầu do bản cũ chỉ ghi tổng tiền. Dữ liệu JSON cũ được giữ nguyên, không tiếp tục đồng bộ. Tên và vai trò demo vẫn lưu qua SharedPreferences.

## Xem và chụp minh chứng

Mở View → Tool Windows → App Inspection → Database Inspector. Chọn tiến trình com.example.ecogreen đang chạy và mở ecogreen.db. Nếu chưa thấy dữ liệu mới, nhấn Refresh hoặc chạy lại truy vấn.

- Trên bản cài mới, chọn Khách hàng, thêm 2 kg cà chua CT01 vào giỏ. Trong cart có một dòng, tồn trong products vẫn là 30.
- Đặt hàng với dữ liệu giả lập. Kiểm tra orders có tổng 70000, order_items có 2 kg giá 35000, cart trống và products còn 28 kg.
- Hủy đơn vừa tiếp nhận, kiểm tra tồn về 30, stock_reserved bằng 0. Đơn đã chuyển sang chuẩn bị không được hủy.
- Thử đánh giá, thêm yêu thích và mở lại app để đối chiếu reviews, favorites, receiver.
- Chạy từng câu truy vấn trong CSDL/kiem_tra.sql. Xem sơ đồ tại CSDL/ERD.png.

## Kiểm thử

Trong Terminal tại EcoGreen với máy ảo đang chạy, dùng PowerShell trên Windows

    .\gradlew.bat testDebugUnitTest assembleDebug
    .\gradlew.bat connectedDebugAndroidTest

EcoDatabaseTest dùng tệp riêng test_eco.db để kiểm tra đặt/hủy, hoàn tác và chuyển dữ liệu cũ. Bộ kiểm tra độc lập bằng Python 3 chạy với lệnh python CSDL/test_sqlite.py và dùng SQLite trong RAM.

Các tài liệu trong TaiLieuCu mô tả phiên bản trước. Bản demo dùng chung dữ liệu giữa các vai trò và thao tác đồng bộ trên tập dữ liệu nhỏ. Không nhập dữ liệu cá nhân thật.
