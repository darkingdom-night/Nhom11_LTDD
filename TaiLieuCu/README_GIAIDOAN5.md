# EcoGreen – Giai đoạn 5: Giao diện mua sắm Figma + Fragment/RecyclerView/MVVM

Tiếp nối bản giai đoạn 4, **giữ lại `SharedPreferences` và tất cả ID sản phẩm/đơn hàng hiện có**.

## Đã làm
- **Trang chủ / tìm kiếm / yêu thích** dùng `CatalogFragment` và `fragment_catalog.xml`.
- Danh sách 2 cột dùng `RecyclerView + ListAdapter + DiffUtil` (`ProductAdapter.kt` / `item_product.xml`).
- Lọc theo tên, vùng trồng, danh mục ngay khi nhập bằng `CatalogViewModel` + `LiveData`.
- `ViewBinding` trong Activity, Fragment và item của RecyclerView.
- Màu, bố cục thẻ, banner và phần ảnh minh họa lấy cảm hứng từ các màn hình Figma EcoGreen được gửi; chỉ **3 ảnh sản phẩm + một phần banner** được cắt từ chính ảnh thiết kế, không phải ảnh chứng nhận thực tế.
- Đưa model và danh sách sản phẩm mẫu ra `model/Product.kt`, `model/SampleCatalog.kt`.
- Giữ các màn hình đặt hàng, đơn hàng, đánh giá, kho, giao hàng và quản trị theo code cũ để tránh mất chức năng. Chúng **chưa** được chuyển sang Fragment.

## Mở project
1. Giải nén vào một đường dẫn **không dấu**, ví dụ `D:\AndroidProjects\EcoGreen5\EcoGreen`.
2. Android Studio -> **Open** thư mục `EcoGreen` -> **Sync Now**. Lần đầu cần mạng để tải `fragment-ktx`, `lifecycle-*`, `recyclerview`.
3. Chọn máy ảo -> **Run app** (không chỉ Sync).
4. Trong app: Tìm kiếm -> chọn sản phẩm -> thêm giỏ -> đặt hàng -> xem đơn. Vào tài khoản để thử các vai trò vận hành.
5. Kiểm tra yêu thích: bấm hình tim trên thẻ, vào **Tài khoản -> Sản phẩm yêu thích** rồi mở lại ứng dụng để kiểm tra dữ liệu còn.

## Trạng thái thực hiện
- Đã xác thực tệp XML và cấu trúc ZIP, **chưa thể chạy Gradle Android build** trong môi trường tạo gói (không có Android SDK).
- Phần đang dùng `SharedPreferences` là demo trên một thiết bị, **không phải SQL Server hay đồng bộ nhiều máy**.
- Vẫn chưa triển khai 102 màn hình Figma. Giai đoạn này ưu tiên tách và thiết kế lại trang mua sắm; các trang cũ sẽ được chuyển dần ở các giai đoạn tiếp theo.
