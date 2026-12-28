# Nhật ký thực hiện: Sổ Chi Tiêu Sinh Viên

Phạm Thanh Sơn - K235480106099 - K59KTP

## 1. Ý tưởng và yêu cầu
Sinh viên hay tiêu quá tay vì không ghi lại các khoản chi. Ứng dụng cần ghi thu chi, xem số dư tháng, thống kê theo danh mục, cảnh báo hạn mức và chạy không cần mạng.

## 2. Trao đổi với AI và prompt cuối cùng
Em gửi đề bài cho Claude. Claude đề xuất ý tưởng sổ chi tiêu và soạn prompt, em dùng prompt đó cho Google AI Studio.

<img width="665" height="806" alt="image" src="https://github.com/user-attachments/assets/5ffa5032-64b2-4e90-91b4-628bb16cc20b" />


Prompt:

> Hãy tạo một ứng dụng Android native bằng Kotlin và Jetpack Compose tên "Sổ Chi Tiêu Sinh Viên".
>
> Mục tiêu: giúp sinh viên ghi lại thu chi hằng ngày và biết mình còn bao nhiêu tiền trong tháng.
>
> Chức năng:
> 1. Màn hình chính: tổng thu, tổng chi, số dư của tháng đang chọn; nút chuyển tháng; danh sách giao dịch mới nhất ở trên.
> 2. Thêm/sửa giao dịch: loại (thu/chi), số tiền (chỉ nhận số nguyên > 0), danh mục (Ăn uống, Đi lại, Học tập, Nhà trọ, Giải trí, Khác), ngày, ghi chú.
> 3. Xoá giao dịch, có hộp thoại xác nhận.
> 4. Màn hình thống kê: tổng chi theo từng danh mục trong tháng, hiển thị bằng thanh ngang kèm phần trăm.
> 5. Đặt hạn mức chi tiêu tháng; cảnh báo màu cam khi đạt 80%, màu đỏ khi vượt.
>
> Yêu cầu kỹ thuật:
> - Lưu dữ liệu cục bộ bằng Room, chạy không cần mạng, không đăng nhập, không dùng API ngoài.
> - Kiến trúc MVVM.
> - Giao diện tiếng Việt, Material 3, hỗ trợ sáng/tối, tiền định dạng kiểu 1.000.000 ₫.
> - Dữ liệu không mất khi đóng ứng dụng hoặc xoay màn hình.
>
> Ngoài mã nguồn, tạo README.md gồm: tên ứng dụng, ý tưởng, chức năng chính, cách chạy, tác giả: Phạm Thanh Sơn, MSV K235480106099, lớp K59KTP.

## 3. Sinh mã bằng Google AI Studio
AI Studio sinh ứng dụng và README.md. Em chạy thử trên máy ảo trong trình duyệt: số dư tính đúng, cảnh báo cam ở mức 81%, cảnh báo đỏ ở mức 101%, màn hình thống kê hiển thị theo danh mục.

<img width="1919" height="1079" alt="image" src="https://github.com/user-attachments/assets/d5942018-4826-4f7d-85bf-1e7deb84376b" />

Vấn đề phát hiện: khoản thu nhập vẫn dùng danh mục chi tiêu. Yêu cầu sửa:

> Khi chọn "Thu nhập", dùng danh mục riêng: Gia đình gửi, Làm thêm, Học bổng, Khác. Các danh mục còn lại chỉ dùng cho "Chi tiêu". Giữ nguyên dữ liệu đã nhập.

## 4. Đẩy mã lên GitHub
Em kết nối AI Studio với tài khoản GitHub, tạo repo công khai `so-chi-tieu-sinh-vien` và đẩy mã nguồn lên.

<img width="1302" height="732" alt="image" src="https://github.com/user-attachments/assets/e8c7cd23-e5ce-4eb9-a9b9-8da94eb2b5fa" />

## 5. Clone và biên dịch bằng Android Studio

<img width="1919" height="1079" alt="Screenshot 2026-12-28 213904" src="https://github.com/user-attachments/assets/1a6fb7db-7556-4e3d-9d9e-923db3de9c0c" />


## 6. Chạy thử
Thiết bị: (Android studio)

<img width="1919" height="1079" alt="Screenshot 2026-12-28 214014" src="https://github.com/user-attachments/assets/80061dab-e490-42a4-8de9-06a0cc296ee8" />


## 7. Kết quả và hạn chế
(Chức năng nào chạy tốt, chức năng nào chưa.)
