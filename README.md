# Sổ Chi Tiêu Sinh Viên

Ứng dụng Android native giúp sinh viên ghi chép thu chi hằng ngày, theo dõi số dư còn lại trong tháng, phân tích chi tiêu theo danh mục và kiểm soát hạn mức chi tiêu an toàn — hoàn toàn offline.

## Ý tưởng

Nhiều sinh viên thường gặp khó khăn trong việc kiểm soát tiền sinh hoạt hằng tháng do các khoản chi nhỏ lẻ (ăn uống, gửi xe, tài liệu học tập…) không được ghi lại kịp thời. **Sổ Chi Tiêu Sinh Viên** ra đời như một cuốn sổ tay gọn nhẹ ngay trên điện thoại: mở lên là thấy ngay tổng thu, tổng chi, số dư hiện tại và cảnh báo hạn mức, giúp sinh viên chủ động cân đối tài chính mà không cần đăng nhập hay kết nối mạng.

## Chức năng chính

- **Màn hình chính (Trang chủ)**:
  - Hiển thị **Tổng thu**, **Tổng chi**, **Số dư** của tháng đang chọn.
  - Nút chuyển tháng trước / tháng sau và chạm tiêu đề để quay nhanh về tháng hiện tại.
  - Danh sách giao dịch sắp xếp mới nhất ở trên, nhóm theo ngày và lọc nhanh theo từng danh mục.
- **Thêm / sửa giao dịch**:
  - Chọn loại giao dịch: **Thu nhập** hoặc **Chi tiêu**.
  - Nhập số tiền (chỉ chấp nhận số nguyên dương `> 0`, có gợi ý nhanh và xem trước định dạng `1.000.000 ₫`).
  - Chọn danh mục theo loại:
    - **Chi tiêu**: **Ăn uống**, **Đi lại**, **Học tập**, **Nhà trọ**, **Giải trí**, **Khác**.
    - **Thu nhập**: **Gia đình gửi**, **Làm thêm**, **Học bổng**, **Khác**.
  - Chọn ngày bằng `DatePicker` Material 3 và ghi chú tuỳ chọn.
- **Xoá giao dịch**:
  - Hỗ trợ xoá trực tiếp trên từng dòng hoặc trong màn sửa giao dịch, luôn có **hộp thoại xác nhận** trước khi xoá.
- **Màn hình Thống kê**:
  - Biểu đồ vòng tổng quan, chi tiêu trung bình/ngày và danh mục chi nhiều nhất trong tháng.
  - Tổng chi theo từng danh mục hiển thị bằng **thanh ngang kèm phần trăm**.
- **Hạn mức chi tiêu tháng**:
  - Đặt, chỉnh sửa hoặc gỡ hạn mức chi tiêu cho từng tháng (hoặc áp dụng mặc định cho các tháng chưa đặt).
  - Cảnh báo trực quan **màu cam** khi đạt **≥ 80%** hạn mức và **màu đỏ** khi **vượt 100%**.
- **Giao diện & Lưu trữ**:
  - Giao diện hoàn toàn bằng **tiếng Việt**, thiết kế **Material Design 3**, font **Be Vietnam Pro**.
  - Hỗ trợ đầy đủ chế độ **Sáng / Tối** (có nút chuyển nhanh trên thanh tiêu đề).
  - Định dạng tiền tệ chuẩn Việt Nam (`1.000.000 ₫`).
  - Lưu trữ cục bộ bằng **Room Database**, không cần Internet, không đăng nhập, không gọi API ngoài.
  - Dữ liệu và tháng đang xem được giữ nguyên khi đóng ứng dụng hoặc xoay màn hình.

## Kiến trúc & Công nghệ

- **Ngôn ngữ**: Kotlin
- **Giao diện**: Jetpack Compose + Material 3 (hỗ trợ cả điện thoại và màn hình lớn / máy tính bảng)
- **Kiến trúc**: MVVM (`ViewModel`, `StateFlow`, `SavedStateHandle`, `Repository`, `Room DAO`)
- **Lưu trữ cục bộ**: Room (SQLite) + KSP
- **Min SDK**: 24 | **Target SDK**: 37

## Cách chạy

1. Mở thư mục dự án bằng **Android Studio** (bản mới nhất hỗ trợ AGP 9.x và Kotlin 2.x).
2. Chờ Gradle đồng bộ (Sync Project with Gradle Files).
3. Chọn máy ảo Android (API 24+) hoặc thiết bị thật đã bật gỡ lỗi USB.
4. Nhấn **Run** (▶) để biên dịch và cài đặt ứng dụng.

## Chạy kiểm thử đơn vị

```bash
./gradlew :app:testDebugUnitTest
```

## Tác giả

- **Họ tên**: Phạm Thanh Sơn
- **MSV**: K235480106099
- **Lớp**: K59KTP
