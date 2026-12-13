# KẾ HOẠCH TUẦN 9

Lập ngày 2026-12-09. Áp dụng `docs/tuan_9/Quyet_dinh_tuan_9.md`: D136 trở đi (viết ở Bước 0 từ Q4–Q8 đã chốt; D134, D135 đã dùng ở tuần 8). Ca kiểm thử: `docs/tuan_9/kiem_thu/ca_kiem_thu.md` (TC601 trở đi, viết ở Bước 0).

**Lịch:** tuần 9 là 11/12–13/12 (tuần 8 kéo tới 10/12, D116). Bước 0 chỉ là tài liệu nên làm ngay ngày 09/12. Giả sử ngày bảo vệ sau 13/12.

**Phạm vi** (spec 9, dòng tuần 9; D116, D136): kiểm NFR-07 (dựng lại từ repo sạch theo README); kiểm thử cuối; tổng hợp kết quả thực nghiệm; hoàn thiện báo cáo tổng; chuẩn bị bảo vệ, demo (D140). **Phần tuần 8 còn lại gác lại** (người dùng chốt 2026-12-09, D136): deploy và smoke test (TC524–TC530), NFR-08 (TC531–TC534); Q1–Q3 chốt khi quay lại làm, chậm nhất trước khi nộp báo cáo tuần 9. **Ngày 10/12 quay lại phần deploy:** Q2 chốt là Heroku (D142–D145, mục 5 của quyết định tuần 9); Q1, Q3 chốt cùng ngày (D146, D147, mục 6).

**Không làm** (D116): FR-12, FR-13, FR-15, FR-23, khảo sát FR-16, Playwright. Không thêm chức năng, không thêm migration, không đổi lõi `matching/` và `evaluation/`. Ngoại lệ (D136): code đóng gói cho Heroku (D143); sửa lỗi tìm thấy khi chạy ca kiểm thử, mỗi lỗi một commit `fix:` có ca riêng (TC650: ô giờ ở S07).

**Thứ tự làm** (D136): Bước 0 → Bước 3 (b) → Bước 4 → Bước 6 (phần không cần bản deploy) → khi quay lại phần tuần 8: chốt Q1–Q3, Bước 1, Bước 2, Bước 3 (a) → Bước 5 → phần còn lại của Bước 6 → Bước 7.

**Ưu tiên khi thiếu giờ:** P1 là Bước 0, 1, 5, 6, 7. P2 là Bước 3, 4. P3 là Bước 2.

**Phụ thuộc:**
- Bước 1 cần tài khoản Heroku đã gắn thẻ và Heroku CLI đã đăng nhập (có từ 10/12, D142). Bản đầu ghi chờ AWS xác minh tài khoản; ngày 09/12 AWS vẫn chưa xác minh xong, nên bỏ EC2.
- Bước 2, Bước 3 (a) và TC618 cần URL của Bước 1.
- Bước 5 chạy sau mọi thay đổi của Bước 3, 4. Bước 6 (phần còn lại), Bước 7 cần kết quả của Bước 1–5.

Quy ước chung (giữ từ tuần 8):
- **Bước 0 là cổng:** chưa có D136 trở đi và ca kiểm thử thì không làm bước nào.
- Ca đỏ thì dừng và báo người học. Sai ở code thì sửa code (commit `fix:` riêng); sai ở tài liệu thì sửa tài liệu trước. Không sửa test để test xanh; `git diff --diff-filter=M 09913ee HEAD -- backend/src/test` vẫn phải rỗng.
- Repo chính chạy test theo nhóm lớp, ở tiền cảnh (máy dev thiếu RAM). Riêng TC605 chạy đúng một lệnh như README (D138).
- Không commit `.env`, `.env.prod`, App Password, file `.pem`, mật khẩu demo của máy chủ. `git add` theo đường dẫn cụ thể (các file `.docx` của tuần 6, 7 cố ý để ngoài git). `Báo cáo tổng.docx` không commit; `Báo cáo tuần 9.docx` thì commit.
- Báo cáo tổng không ghi việc chưa làm hay tình trạng tiến độ; việc chưa làm chỉ ghi ở báo cáo tuần 9 (D141).

## 1. Việc làm trước (không phải code, tự làm)

| Trước bước | Việc |
| --- | --- |
| 3 | Đóng backend dev, Vite và bớt ứng dụng nặng (Bước 3 chạy cả một bộ hệ thống thứ hai trên máy dev) |
| 4 | Hỏi giảng viên: ngày bảo vệ; thời lượng; demo trực tiếp hay quay video; có cần slide không; phòng có mạng không. **⚠ Chưa có trong kế hoạch:** nếu cần slide thì thêm một bước sau khi có câu trả lời |
| 1 | Cài Heroku CLI và đăng nhập (`heroku login`; xong ngày 10/12). Hẹn trước 1 bạn có email trường cho TC526 (từ tuần 8; không cần nữa từ 10/12: TC526 dùng hai tài khoản demo, D147). Bản đầu: theo dõi AWS, tạo tên miền DuckDNS (bỏ theo D142) |
| 2 | Cài Firefox (Edge có sẵn) |

## 2. Các bước

### Bước 0 – Chốt quyết định, viết ca kiểm thử (tài liệu, không code; 09/12)

**Trạng thái:** Q4–Q8 chốt ngày 2026-12-09: người dùng đồng ý theo gợi ý, kèm gợi ý mới của Q7. Hai chỗ còn hơn một cách làm (phần test của NFR-07 bản dev; nguồn clone) được hỏi riêng và chốt cùng ngày. Q1–Q3 hoãn (D136). **Xong ngày 2026-12-09:** `Quyet_dinh_tuan_9.md` (D136–D141, có bảng tài khoản demo 3.1), `kiem_thu/ca_kiem_thu.md` (TC601–TC635), sửa ngược theo D136.

- **Làm:**
  1. Chốt Q4–Q8 thành D136 trở đi trong `Quyet_dinh_tuan_9.md`.
  2. **Sửa ngược trong cùng commit** (D136): spec 7 và TK 7 (dòng NFR-07); quyết định tuần 8, D133 (ghi chú gác lại); kế hoạch tuần 8 (trạng thái Bước 2, Bước 6); CLAUDE.md (dòng tài liệu quyết định tuần 9). Phần lịch ở D116, D128, D133, spec 9 sửa khi chốt Q1–Q3. Không sửa proposal và các báo cáo tuần đã nộp.
  3. Viết `docs/tuan_9/kiem_thu/ca_kiem_thu.md` (TC601 trở đi), gồm bốn nhóm: A (NFR-07), B (dữ liệu demo), C (kiểm thử cuối), D (kiểm báo cáo bằng lệnh).

- **Câu hỏi:**

  | Mã | Nguồn | Câu hỏi | Chốt | Lý do |
  | --- | --- | --- | --- | --- |
  | Q1 | D116, CLAUDE.md "dời việc" | Phần tuần 8 còn lại tính vào tuần nào? | **Chốt 2026-12-10 theo gợi ý (D146).** Gợi ý: dời sang tuần 9 thành Bước 1, 2 ở đây; ca giữ mã TC524–TC534, kết quả ghi ở README kiểm thử tuần 8; sửa lịch ở D116, spec 9, TK 7, kế hoạch tuần 8 | Quy tắc dời việc: dời luôn mục phụ thuộc và sửa mọi chỗ ghi lịch |
  | Q2 | D133 | AWS hay dự phòng? | **Chốt 2026-12-10 (D142–D145):** không dùng cả hai; deploy lên Heroku, dyno Basic, Postgres Essential-0 bản 17, một app (Spring trả trang), Heroku build khi `git push`. Dự phòng giữ như D133, dùng khi tới lúc nộp báo cáo tuần 9 mà bản Heroku chưa qua TC524–TC530 | Người dùng chọn: tài khoản Heroku có sẵn, AWS chưa xác minh xong |
  | Q3 | D128 | NFR-08 có đủ giờ cho 156 ô không? | **Chốt 2026-12-10 theo gợi ý (D147).** Phần dữ liệu hỏi riêng, người dùng chọn: kiểm bằng tài khoản demo, xong thì xóa sạch DB Heroku và nạp lại. Claude không đăng nhập trên bản thật; người dùng đăng nhập khi cần. Gợi ý: Chrome đủ 52 ô (Claude kiểm qua Claude in Chrome), Firefox đủ 52 ô, Edge 13 ô ở 360 px chế độ tối; ghi hạn chế | Edge cùng nhân Chromium với Chrome |
  | Q4 | spec 7 | "Dựng lại trên một máy khác" là máy nào? | D137: (a) bản prod là lần deploy đầu lên Heroku nếu có, làm từ bản clone mới (D145; bản đầu ghi EC2); (b) bản dev clone **từ GitHub** vào `C:\nfr07\skill-exchange` trên máy dev, push `main` trước | Heroku build trên máy build sạch, từ mã đã push; bản dev không phụ thuộc lịch người khác |
  | Q5 | spec 7, báo cáo tổng 3.3 | Khi nào NFR-07 đạt? | D138: bốn điều; điều (4) **chạy đúng mục "Kiểm thử" của README** (cả bộ test, build, lint), thay cho "chỉ test nhanh" của gợi ý đầu | Gợi ý đầu mâu thuẫn với Q4; người dùng chọn đúng README |
  | Q6 | Phụ lục báo cáo tổng | Dữ liệu và tài khoản demo? | D139 và mục 3.1: `demo/du_lieu_demo.sql` ngoài Flyway, 6 sinh viên, mật khẩu truyền vào dưới dạng bản băm | Không có 6 email trường thật; không commit mật khẩu của máy chủ |
  | Q7 | spec 9 | Demo chạy ở đâu? | D140: bản deploy nếu có, dự phòng là bản prod ở laptop; chỉ có tunnel hoặc chưa deploy thì demo trên `http://localhost` của laptop | Mạng ở phòng bảo vệ chưa biết |
  | Q8 | Lệ các tuần trước | Nhận xét báo cáo tuần 8? | D141: nhận trước hết 12/12 thì sửa ở Bước 6; sau đó thì ngoài kế hoạch này | Ngày 13/12 dành cho dựng docx và nộp |

- **Commit:** `docs: add week-9 decisions (D136-D141)` (gồm kế hoạch và phần sửa ngược); `docs: add week-9 test cases`.

### Bước 1 – Deploy và smoke test (phần tuần 8 còn lại; khi quay lại)

**Trạng thái (2026-12-11):** đã deploy lên Heroku (v5 ngày 2026-12-10; nay là v7 `677f247`). Đạt: TC641–TC646, TC648; TC524–TC527, TC530 (README kiểm thử tuần 8); TC618. TC528 đạt ngày 2026-12-11. TC607 đạt ngày 2026-12-13, khi TC529 đo xong từ 4G. Lần đo này cho thấy CSDL Heroku nhận kết nối từ Internet (chặn mật khẩu sai và kết nối không TLS), trái với kết luận ngày 10/12; D144, TC529 và các tài liệu nhắc lại kết luận cũ sửa cùng ngày (người dùng chốt). TC647 chạy giữa chừng hai lần, đều sạch; lần chính thức chạy ở bước 9 của "Thứ tự chạy". Bản clone `C:\nfr07\heroku` chưa xóa (người dùng tự xóa).

Q1, Q2 đã chốt (D146, D142). Làm theo `README.md` mục "Triển khai" (viết lại cho Heroku theo D145):
1. Code đóng gói của D143, D144, theo TDD: TC641–TC644 viết trước, đỏ; sửa code tới khi xanh; chạy lại các nhóm test cũ theo nhóm lớp. Commit `feat(deploy): serve frontend from spring boot for heroku`.
2. Push `main` lên GitHub; lần deploy đầu từ bản clone mới `C:\nfr07\heroku`, làm đúng README; mọi chỗ phải làm khác ghi lại ngay (TC607, NFR-07 phần (a)).
3. TC645–TC648; smoke test TC524–TC530 trên địa chỉ herokuapp.

- **Ca:** TC641–TC648, TC524–TC530 (tuần 8), TC607. Kết quả ghi ở README kiểm thử tuần 8 (D146); trạng thái Bước 2 của kế hoạch tuần 8 cập nhật theo.
- **Commit:** `docs: record week-8 deploy and smoke test`; sửa README (nếu có) đi cùng commit đó.

### Bước 2 – NFR-08 trên URL thật (phần tuần 8 còn lại; khi quay lại)

**Trạng thái (2026-12-11):** bước 1–7 của "Thứ tự chạy" xong ngày 2026-12-10: Chrome 52/52 ô đạt (TC531). Lỗi ô giờ sửa ở `677f247`, TC650 đạt ngày 2026-12-11. Dữ liệu cho bước 8 đã nạp (`run.5677`, 2026-12-11 01:07); hạn chấp nhận các yêu cầu đang chờ là khoảng 9 giờ sáng 12/12. TC528, TC534 đạt ngày 2026-12-11 (Claude làm, D147). Còn lại: bước 8 (Edge: Claude làm, người dùng đăng nhập; Firefox và TC529: người dùng làm) và bước 9.

**Trạng thái (2026-12-13):** bước 8 xong, trừ TC529. Edge 159 (TC532) và Firefox 162 (TC533) đều 13/13 ô đạt; người dùng tự kiểm cả hai ngày 12/12 và 13/12, trên dữ liệu nạp lại lúc 09:17 ngày 12/12. Ảnh S05, S09 tối chụp lại ngày 13/12. Cách hiểu "Console không có lỗi" ở S02 (phản hồi 400 do ô cố ý gây ra) chốt vào D147. TC529 đạt cùng ngày (đo từ 4G, Bước 1). TC647 đạt cùng ngày. Bước 9 xong cùng ngày: TC649 đạt (DB Heroku xóa sạch và nạp lại dữ liệu demo, `7|0|0`, S05 của An khớp bảng 3.1); file tạm `ket_qua_chrome_nfr08_tam.md` chuyển ra khỏi repo (chưa từng commit; nội dung đã có trong README kiểm thử tuần 8). **Phần tuần 8 (TC524–TC534) xong.**

Q3 chốt ở D147. Làm theo Bước 6 của kế hoạch tuần 8, với phạm vi, người kiểm và dữ liệu của D147: trước mỗi lượt trình duyệt chạy `docs/tuan_8/kiem_thu/du_lieu_nfr08.sql`; xong TC524–TC534 và TC647 thì chạy TC649 (xóa sạch DB Heroku, nạp lại dữ liệu demo). Ảnh ở `docs/tuan_8/kiem_thu/anh/`, tên file bắt đầu bằng mã ca.

**Thứ tự chạy** (lập 2026-12-10, sau khi chốt D147). Phần giao diện của Bước 1 (TC525–TC527, TC530) chạy chung lượt Chrome với TC531, vì cùng cần người dùng đăng nhập. "Người dùng" làm trong tab Claude điều khiển; Claude bật hoặc tắt chế độ tối và đăng xuất giữa các lượt.

1. Claude chạy `du_lieu_nfr08.sql` cho lượt Chrome (đã chạy 10/12).
2. Người dùng mở DevTools, bật thanh thiết bị `Responsive` 1280 × 720, đăng nhập admin (ô S01 1280 sáng). Claude: A01–A03 ở 1280 sáng và tối; TC527; phần giao diện TC530; đăng xuất; S02 ở 1280 sáng và tối.
3. Người dùng đăng nhập An khi Claude đã bật chế độ tối (ô S01 1280 tối). Claude: S03–S10 ở 1280 sáng và tối; TC525; S07 gửi cho Bình là bước đầu của TC526.
4. Người dùng đổi sang 360 × 720. Claude: S03–S08, S10 của An ở 360 sáng và tối, trừ S08 360 sáng; ảnh S05 360 tối; đăng xuất.
5. Người dùng đăng nhập Bình (ô S01 360 sáng). Claude: TC526 phía Bình (S08 trước khi chấp nhận không có địa điểm/link; chấp nhận, tính là ô S08 360 sáng; S09); đăng xuất.
6. Người dùng đăng nhập An khi Claude đã bật chế độ tối (ô S01 360 tối). Claude: S09 360 sáng và tối, TC526 phía An; ảnh S09 360 tối; đăng xuất.
7. Người dùng đăng nhập admin (không tính ô). Claude: A01–A03 ở 360 sáng và tối; S02 ở 360 sáng và tối sau khi đăng xuất. Người dùng đóng DevTools.
8. Lượt của người dùng: Firefox 13 ô (TC533) và Edge 13 ô (TC532), cùng ở 360 px chế độ tối; Claude chạy `du_lieu_nfr08.sql` một lần trước cả hai (sửa 2026-12-11: máy chưa có Firefox, người dùng chọn cài Firefox và kiểm 13 ô thay vì 52, D147). Thao tác chính theo TC531; mỗi lượt dùng mục riêng của file. Firefox: S07 An gửi cho Dũng, S08 chấp nhận yêu cầu của Bình, S09 bấm Bắt đầu ở phiên với Dũng. Edge: S07 gửi cho Chi, S08 chấp nhận yêu cầu của Giang, S09 bấm Đánh giá ở phiên với Hà. Cả hai: S06 mở hồ sơ Bình (2 đánh giá); A02 mở báo cáo của Hà. TC528, TC529, TC534 làm lúc nào cũng được, trước bước 9. *Sửa 2026-12-11 (D147):* Claude làm TC528, TC534 (đã xong 2026-12-11) và Edge (qua extension Claude trên Edge; người dùng bật DevTools và đăng nhập); người dùng làm Firefox và TC529.
9. Claude: TC647; ghi kết quả (D146); TC649; commit và push.

- **Ca:** TC531–TC534 (tuần 8), TC649.
- **Commit:** `docs: add week-8 browser checks`.

### Bước 3 – NFR-07: dựng lại từ repo sạch (bản dev 10/12; bản prod cùng Bước 1)

**Trạng thái (2026-12-09 16:41, lần chạy tự động):** chưa chạy. RAM trống 1,72 GB / 15,7 GB, dưới ngưỡng 3 GB. Chưa push, chưa clone, không tạo container hay volume nào. Các cổng 5432, 1025, 8025, 8080, 5173, 80 đều trống.

**Trạng thái (2026-12-11):** TC601 đạt: đã push `main` (`5386599`) và clone vào `C:\nfr07\skill-exchange`, HEAD trùng; DB dev có 6 người dùng; đã gỡ `pgcrypto` còn sót. Dừng trước TC602 vì sau khi bật Docker, RAM trống chỉ còn 0,35–0,44 GB. Chạy tiếp từ TC602 khi người dùng đóng bớt ứng dụng. **Chạy tiếp cùng ngày (RAM trống 6,12 GB): TC602–TC606 đạt.** TC603, TC604 kiểm qua API vì extension Chrome không kết nối. Cả bộ 953/953 chạy một lượt trong bản clone. Không có chỗ nào phải làm khác README; dòng `cd ..\frontend` sửa ngày 09/12 chạy đúng. Còn thư mục `C:\nfr07\heroku` của TC607, người dùng tự xóa.

- **(b) Bản dev** (D137, D138):
  1. Push `main` lên GitHub.
  2. Tắt backend dev; `docker compose down` ở `C:\DACN`; ghi `docker volume ls` và số người dùng của DB dev.
  3. `git clone https://github.com/world-ender1/skill-exchange.git C:\nfr07\skill-exchange`.
  4. Làm đúng mục "Chạy trên máy" (TC602–TC604), rồi đúng mục "Kiểm thử" (TC605) của README.
  5. Dọn: `docker compose -p skill-exchange down -v`, xóa `C:\nfr07`, `docker compose up -d` ở `C:\DACN` (TC606).
- **(a) Bản prod:** cùng Bước 1 (TC607).
- Gặp bước nào phải làm khác README thì ghi lại, sửa README và Phụ lục báo cáo tổng trong cùng commit, rồi chạy lại ca đó. Sửa luôn phiên bản Node.js thành 24 ở README (D138).
- **Ca:** nhóm A (TC601–TC607).
- **Commit:** `docs: fix README after clean rebuild` (nếu có lệch; gồm Node.js 24); `docs: record NFR-07 rebuild`.

### Bước 4 – Dữ liệu demo, kịch bản demo (11/12)

**Trạng thái (2026-12-09):** làm trước Bước 3 vì máy dev còn 0,6 GB RAM, không đủ dựng bản clone; người dùng chọn làm phần không tốn RAM trước (đảo thứ tự của D136, các việc này không phụ thuộc kết quả NFR-07). **Đã viết** `demo/du_lieu_demo.sql`, mục "Dữ liệu demo" của README (bản băm của `demo12345`; cách sinh bản băm cho máy chủ), `docs/tuan_9/kich_ban_demo.md`. **Chạy thử** trên DB tạm dựng từ V1, V2: đạt sáu tình huống, ghi ở D139. **Chưa chạy** TC611–TC618 (cần backend: chờ đủ RAM); chưa tập demo. **Cập nhật 2026-12-11:** TC611–TC616 đạt (TC614–TC616 kiểm qua API, vì extension Chrome không kết nối); TC618 đạt ngày 2026-12-10 trên Heroku (README kiểm thử tuần 9). Còn TC617: người dùng tập demo hai lần, bấm giờ.

- **Tạo** `demo/du_lieu_demo.sql` theo D139 và mục 3.1 của quyết định tuần 9. Đọc lại `V1__init.sql` trước khi viết. Bản băm BCrypt cost 10 của `demo12345` sinh một lần, ghi trong README.
- **Kiểm** trên DB tạm `skillexchange_demo` (TC611–TC615), rồi nạp vào bản prod trên laptop (TC616). Máy chủ nạp khi có (TC618).
- **Kịch bản** `docs/tuan_9/kich_ban_demo.md` theo D140; tập hai lần trên bản prod ở laptop, bấm giờ (TC617).
- README thêm mục "Dữ liệu demo" (lệnh nạp, bản băm mẫu); CLAUDE.md thêm lệnh nạp vào "Lệnh thường dùng".
- **Ca:** nhóm B (TC611–TC618).
- **Commit:** `chore(demo): add demo data`; `docs: add demo script`.

### Bước 5 – Kiểm thử cuối (13/12 sáng)

**Trạng thái (2026-12-13):** TC621–TC624 đạt (README kiểm thử tuần 9, nhóm C): 953/953 test theo 5 nhóm lớp, build và lint không lỗi, 94/94 ca ràng buộc, không sửa test cũ và không đụng lõi. Bản đã kiểm: `464d833` (mã nguồn cuối ở `677f247`); frontend trên Heroku v7 trùng bản build. Người dùng chọn chạy **trước** lượt Edge, Firefox của Bước 2; lượt đó dẫn tới commit `fix:` thì chạy lại các ca bị ảnh hưởng và TC524–TC530 (D122).

Chạy sau mọi thay đổi của Bước 3, 4: TC621–TC624. Máy chủ có cập nhật trong tuần 9 thì chạy lại TC524–TC530 (D122). Ghi commit đã kiểm (bản dùng để demo) vào README kiểm thử tuần 9.

- **Commit:** `docs: add week-9 test report`.

### Bước 6 – Báo cáo tổng (11–13/12)

**Trạng thái (2026-12-09 17:03, lần chạy tự động, phần 1):** đã chép sang `docs/tuan_9/Noi_dung_bao_cao_rut_gon.md` và sửa 1.3, 3.3 (dòng NFR-07), 7.2, Phụ lục (Node.js 24; build, lint; tài khoản demo). README sửa hai chỗ theo D138 (Node.js 24; `cd ..\frontend` ở khối "Kiểm thử"), TC605 sửa câu trích lệnh theo. Chưa ghi kết quả NFR-07 (Bước 3 chưa chạy). Chưa có nhận xét báo cáo tuần 8. **Phần 2a (2026-12-11):** có bản Heroku nên sửa Bảng 5.1 (dòng triển khai), câu dẫn Bảng 5.2, 5.4, Bảng 5.5, Phụ lục (khối triển khai Heroku nguyên văn README; "bản thật" đổi thành "bản đóng gói trên máy"). Chạy lại TC631, TC634: vẫn đạt; 5 lệnh Heroku mới đều có nguyên văn trong README. Phần 2b (6.1–6.2, 7.1, 7.2, Bảng 5.3) chờ xong smoke test và NFR-08. **Phần 2b viết ngày 2026-12-11** theo yêu cầu của người dùng, với kết quả đã có: TÓM TẮT, Bảng 5.3 (dòng tuần 9, `76c935f...ab53769`), 6.1, 6.2 (953/953, Bảng 6.1 dòng tuần 9, kết quả Heroku trên Chrome, NFR-07, dữ liệu demo, Bảng 6.2 thêm TC531 và TC605, ba phát hiện, Hình 6.1 mới `docs/hinh/h6_7_test_tuan_9.png`), 7.1, 7.2. TC631–TC633 chạy lại: đạt. **Còn thêm khi có kết quả:** Edge, Firefox ở 6.1, 6.2 và hạn chế 39 ô mỗi trình duyệt ở 7.2 (D147); TC529 từ mạng khác nếu khác kết quả hiện có; kiểm thử cuối (Bước 5); commit cuối của dòng tuần 9 ở Bảng 5.3 (phải push trước khi nộp). TC632, TC633 chốt 2026-12-11 theo gợi ý (thu hẹp mẫu; thêm ngoại lệ ví dụ tính tay có mã ca), chạy lại: đạt. Ghi chú gốc ngày 09/12: Nhóm D: TC631 và TC634 đạt; **TC632 và TC633 chờ người dùng chốt**, mỗi ca có một dòng ngoài ý định của ca: "chưa làm tròn" và 0.964 của TC224 (chi tiết ở `kiem_thu/README.md`). Chưa dựng docx. **Phần 2c (2026-12-13):** thêm Edge, Firefox (6.1, 6.2, Bảng 7.1, hạn chế 39 ô mỗi trình duyệt ở 7.2), kiểm thử cuối (6.1, 6.2), TC649 (6.2); Bảng 5.3 dòng tuần 9 kết thúc ở `5997a74` (đã push). TC529 đã sửa 5.4, 6.1, 6.2, 7.2 ở `80bd048`. TC631–TC633 chạy lại: đạt; TC634 giữ kết quả (README không đổi lệnh).

- Chép `docs/tuan_8/Noi_dung_bao_cao_rut_gon.md` sang `docs/tuan_9/`, ghi "Cập nhật sau tuần 9" ở đầu file.
- **Phần làm được ngay** (không cần bản deploy):
  - 1.3, 3.3: cách kiểm NFR-07 khớp D137, D138;
  - Phụ lục: Node.js 24, tài khoản demo (D139), khớp README (TC634);
  - 7.2: hạn chế của NFR-07 (D137);
  - sửa theo nhận xét tuần 8 (D141);
  - **tổng hợp kết quả thực nghiệm** (spec 9): đối chiếu mọi số với `docs/ket_qua.md` (TC633). Lệch thì sửa báo cáo, không sửa `ket_qua.md`. **Chạy thử 2026-12-09** trên bản tuần 8 (`docs/tuan_8/Noi_dung_bao_cao_rut_gon.md`): 334 số có từ 3 chữ số thập phân; 333 có nguyên văn trong `ket_qua.md` (so theo giá trị tuyệt đối, vì báo cáo có chỗ dùng dấu "−" hoặc ghi độ lớn của hiệu âm); còn 0.964 ở 7.1 là NDCG@5 tính tay của TC224 tuần 5 (≈ 0.9639), không phải số thực nghiệm. Chạy lại trên bản tuần 9 sau khi sửa xong.
- **Phần chờ bản deploy:** 5.4 (nơi chạy), 6.1–6.2 (smoke test, NFR-08; Bảng 6.1–6.3), 7.1, 7.2 (theo D142, D147), Bảng 5.3 dòng tuần 9.
- Dựng docx: `python docs/cong_cu/dung_bao_cao_docx.py --nguon docs/tuan_9/Noi_dung_bao_cao_rut_gon.md --khuon "docs/tuan_8/Báo cáo tổng.docx" --ra "docs/tuan_9/Báo cáo tổng.docx"`; mở Word, Update Field cho Mục lục và Danh mục hình, bảng. Điền tay mật khẩu demo của máy chủ vào docx (nếu có).
- **Ca:** nhóm D (TC631–TC635).
- **Commit:** `docs: update main report after week 9` (chỉ file md).

### Bước 7 – Báo cáo tuần 9, README (13/12)

**Trạng thái (2026-12-11):** `Bao_cao_tuan_9.md` viết với kết quả tới 11/12 (commit `682658b`, khoảng 1.170 từ ngoài bảng commit); README mục "Tiến độ" sửa dòng tuần 8, tuần 9. Mục 6 "Phần chưa làm" liệt kê Edge, Firefox, TC529 từ mạng khác, kiểm thử cuối, TC649, TC617; xong việc nào thì chuyển sang mục 2 và sửa mục 3 (dòng NFR-08). Chưa dựng `Báo cáo tuần 9.docx` (dựng sau khi chốt nội dung). Link commit `ab53769`, `bfd0cc5` chưa push. **Cập nhật 2026-12-13:** Edge, Firefox, kiểm thử cuối, TC529, TC647, TC649 chuyển sang mục 1, 2; mục 3 dòng NFR-08 thành Đạt trong phạm vi thu hẹp; mục 6 chỉ còn TC617; báo cáo chốt ngày 13/12. README mục "Tiến độ": tuần 9 xong, còn tập demo. Mọi link commit đã push. **Cập nhật 2026-12-13 (tối):** người dùng chọn không nhắc tập demo (TC617) trong báo cáo: bỏ mục 6 "Phần chưa làm", mục "Hạn chế đã biết" thành mục 6, ở cả `Bao_cao_tuan_9.md` và `Báo cáo tuần 9.docx`; README mục "Tiến độ" bỏ "Còn tập demo".

- `docs/tuan_9/Bao_cao_tuan_9.md`, cùng dạng báo cáo tuần 8 (khoảng 3 trang): việc đã làm kèm link commit; kết quả chính; trạng thái yêu cầu; điều chỉnh so với mục "Kế hoạch tuần 9" của báo cáo tuần 8 (gác phần tuần 8; NFR-07 bản dev trên máy dev); khó khăn; phần chưa làm (nếu có); hạn chế đã biết. Kết quả deploy và NFR-08 ghi ở đây, vì báo cáo tuần 8 đã nộp.
- Dựng `Báo cáo tuần 9.docx` như báo cáo tuần 8.
- `README.md` mục "Tiến độ": ghi đúng trạng thái tuần 8, tuần 9.
- **Commit:** `docs: add week-9 report`; `docs: add week-9 report docx`.

## 3. Đối chiếu ca kiểm thử

| Bước | Ca | Loại | Quyết định |
| --- | --- | --- | --- |
| 0 | – (tài liệu) | – | D136 |
| 1 | TC641–TC648, TC524–TC530 (tuần 8), TC607 | Tự động; thủ công; lệnh | D119–D122, D137, D142–D146 |
| 2 | TC531–TC534 (tuần 8), TC649 | Thủ công; lệnh | D128, D147 |
| 3 | TC601–TC607 | Lệnh; thủ công | D137, D138 |
| 4 | TC611–TC618 | Lệnh; thủ công | D139, D140 |
| 5 | TC621–TC624 | Lệnh | D136 |
| 6 | TC631–TC635 | Lệnh (grep, script) | D138, D139, D141 |

## 4. Sau bước 7 – Kiểm tra cả tuần (13/12)

- Đối chiếu: D136 trở đi → file đã làm; TC → kết quả hoặc ảnh.
- `docs/tuan_9/kiem_thu/README.md`: cách chạy lại, kết quả, giới hạn; thêm `ket_qua.txt`.
- README kiểm thử tuần 8: không còn ca "chưa chạy", hoặc lý do ghi ở báo cáo tuần 9.
- `git status`: không có `.env.prod`, `.pem`, `Báo cáo tổng.docx` trong vùng chờ commit.
