# Kịch bản demo

Viết ngày 2026-12-09 theo quyết định tuần 9, D140. Dữ liệu: 6 tài khoản demo của D139 (bảng 3.1 của quyết định tuần 9), nạp theo README mục "Dữ liệu demo". Thời lượng ghi sau hai lần tập (TC617, cuối file).

**Chạy trên bản nào (D140):** có bản deploy thì demo trên bản deploy; dự phòng là bản prod ở laptop (`http://localhost`), nạp cùng dữ liệu; chuyển sang khi URL không mở được trong 1 phút. Chưa có bản deploy thì demo trên `http://localhost` của laptop.

## 1. Chuẩn bị

**Trước buổi demo:**
- Bản prod đang chạy, đã nạp dữ liệu demo (TC616; trên máy chủ thì TC618).
- Ba phiên đăng nhập riêng (vé đăng nhập lưu trong trình duyệt, nên mỗi tài khoản cần một nơi riêng):

  | Nơi | Tài khoản |
  | --- | --- |
  | Chrome, cửa sổ thường | An (`demo.an@student.example.edu.vn`) |
  | Chrome, cửa sổ ẩn danh | Bình (`demo.binh@student.example.edu.vn`); phần 7 đổi sang Chi |
  | Edge | Admin (`ADMIN_EMAIL` của `.env` hoặc `.env.prod`) |

  Mật khẩu demo: `demo12345` trên laptop; trên máy chủ là mật khẩu riêng (không ghi ở đây).
- Tắt thông báo của máy; phóng to trình duyệt cho người xem đọc được.

**10 phút trước khi bắt đầu:** đăng nhập đủ ba nơi. S05 của An: tab "Trao đổi hai chiều" có Bình, Chi; tab "Tìm người hướng dẫn" có Dũng.

Đã tập trên bản này thì điểm ở S05 không còn đúng như mục 3.1 (75%, 55.2%), vì sau lần tập Bình và An đã có đánh giá (⚠9 của ca kiểm thử tuần 9). Đọc điểm đang hiện, không đọc số trong kịch bản.

## 2. Luồng demo

### Phần 1 – Gợi ý ghép cặp (S05, An)

1. Mở "Gợi ý ghép cặp", tab **Trao đổi hai chiều**.
   - **Bình:** khớp thẳng. An học Tiếng Anh ← Tiếng Anh của Bình; Bình học Java ← Java của An. Khung chung: thứ Hai tối. Mức phù hợp 75% (dữ liệu mới nạp).
   - **Chi:** khớp qua **kỹ năng liên quan**. An muốn học Figma, Chi dạy Canva (cùng nhóm Thiết kế, admin đánh dấu liên quan); Chi muốn học Kotlin, An dạy Java. Mức phù hợp thấp hơn Bình (55.2%) vì kỹ năng liên quan chỉ tính nửa điểm.
2. Tab **Tìm người hướng dẫn**: **Dũng** dạy Figma, nhưng An không dạy thứ Dũng muốn học (Guitar), nên đây là gợi ý một chiều.
3. Nói về hai người **không** có ở đây:
   - **Giang** dạy Tiếng Anh giỏi hơn Bình (trình độ 4), nhưng lịch rảnh không trùng khung nào với An, nên bị loại ở bước lọc cứng.
   - **Hà** dạy Figma, lịch có trùng, nhưng chỉ học trực tiếp (`OFFLINE`), còn An chỉ học online, nên cũng bị loại.
   - Muốn cho thấy Giang có trong hệ thống: S10 tìm theo kỹ năng Tiếng Anh. (Ghi kết quả ở lần tập; nếu S10 không hiện Giang thì bỏ câu này.)

### Phần 2 – Hồ sơ công khai (S06)

4. Từ thẻ của Bình, mở hồ sơ công khai: có kỹ năng, lịch rảnh, đánh giá nhận được; **không** có số điện thoại, liên hệ hay email (riêng tư, NFR-02).

### Phần 3 – Gửi yêu cầu (S07, An)

5. Bấm **Gửi yêu cầu** ở thẻ của Bình.
   - Loại: trao đổi hai chiều. Bạn muốn học: Tiếng Anh. Bạn sẽ dạy: Java.
   - Thời điểm: hôm nay, **giờ hiện tại cộng 10 phút**.
   - Thời lượng: 60 phút. Hình thức: Online. Địa điểm hoặc link: `https://meet.example.com/demo`. Lời nhắn: một câu.
   - Vì sao 10 phút: giờ hẹn phải sau hiện tại; Bình phải chấp nhận trước giờ hẹn; phiên bắt đầu được từ 15 phút trước giờ hẹn. Đặt dưới 15 phút thì làm trọn luồng ngay trong buổi demo.

### Phần 4 – Nhận và chấp nhận (S08, Bình)

6. Cửa sổ ẩn danh, "Yêu cầu trao đổi", tab **Đã nhận**. Yêu cầu của An **chưa** hiện địa điểm/link: người nhận chỉ thấy khi đã chấp nhận.
7. Bấm **Chấp nhận**. Hệ thống tạo phiên.

### Phần 5 – Phiên học (S09, cả hai)

8. Mở chi tiết phiên ở cả hai cửa sổ: giờ đã hiện liên hệ của bên kia (điện thoại `090000000x`, `Zalo demo: …`) và địa điểm/link.
9. An bấm **Bắt đầu** → **Hoàn thành**. Bình bấm **Xác nhận hoàn thành**. Phiên sang "đã hoàn thành".
10. Mỗi người bấm **Đánh giá {tên bên kia}**, chọn 5 sao, viết một câu nhận xét.

### Phần 6 – Uy tín thay đổi (S05, An)

11. Quay lại S05 của An. Mức phù hợp của Bình tăng, vì giờ Bình và An đều có lịch sử: điểm 5 sao và 1/1 phiên hoàn thành, nên uy tín từ 0.5 (người mới) lên 1.0. Trên dữ liệu mới nạp: 75% → 77.5%, nếu hai bên cùng chấm 5 sao.

### Phần 7 – Báo cáo sự cố (bỏ nếu thiếu giờ)

12. An gửi yêu cầu cho **Chi**, giờ hẹn cộng 10 phút như bước 5. Cửa sổ ẩn danh đăng xuất Bình, đăng nhập Chi, **Chấp nhận**.
13. An **Bắt đầu** → **Hoàn thành**. Phiên đang chờ Chi xác nhận.
14. Chi bấm **Báo cáo sự cố**, ghi lý do (ví dụ "Buổi học kết thúc sớm, chưa học xong"). Lúc này Chi không xác nhận hoàn thành được nữa, cho tới khi admin chốt.

### Phần 8 – Quản trị (Edge, admin)

15. **A01 – Danh mục kỹ năng:** 6 nhóm, 26 kỹ năng; Figma–Canva, Java–Kotlin là cặp liên quan đã dùng ở phần 1.
16. **A02 – Báo cáo sự cố:** mở báo cáo của Chi (nếu làm phần 7). Admin thấy liên hệ và địa điểm/link ở đây để tra cứu vi phạm. Bấm **Chốt hoàn thành** hoặc **Chốt hủy phiên**, kèm ghi chú.
17. **A03 – Tài khoản:** tìm `demo.ha`, **Khóa** Hà (Hà không có phiên nào). Sau đó **Mở khóa**.

## 3. Khi có sự cố

| Sự cố | Làm gì |
| --- | --- |
| URL của bản deploy không mở trong 1 phút | Chuyển sang bản prod ở laptop (`http://localhost`), đăng nhập lại ba nơi (D140) |
| Bấm **Bắt đầu** bị báo chưa tới giờ | Giờ hẹn đặt xa hơn 15 phút: đợi tới giờ mở (S09 ghi "Mở lúc …"), hoặc làm lại bước 5 với giờ gần hơn |
| Bấm **Chấp nhận** bị báo quá giờ | Đã qua giờ hẹn: An gửi lại yêu cầu với giờ mới |
| Quên mật khẩu admin | Xem `ADMIN_PASSWORD` trong `.env.prod` của máy đang chạy |

## 4. Thời lượng (TC617)

| Lần tập | Ngày | Bản | Phần 1–6 | Phần 7–8 | Ghi chú |
| --- | --- | --- | --- | --- | --- |
| 1 | | | | | |
| 2 | | | | | |
