# Kiểm thử tuần 9 – NFR-07, dữ liệu demo, báo cáo

Kết quả các ca ở `ca_kiem_thu.md`, ghi theo từng lần chạy. Ca nào chưa chạy thì chưa có dòng ở đây.

## Các file

| File | Nội dung |
| --- | --- |
| `ca_kiem_thu.md` | Ca kiểm thử tuần 9: A (NFR-07, TC601–TC607), B (dữ liệu demo, TC611–TC618), C (kiểm thử cuối, TC621–TC624), D (báo cáo, TC631–TC635), E (đóng gói và deploy lên Heroku, TC641–TC649), F (lỗi tìm thấy khi chạy NFR-08, TC650) |
| `anh/` | Ảnh của TC650 |

## Nhóm A, B – NFR-07 và dữ liệu demo

| Ngày giờ | Việc | Kết quả |
| --- | --- | --- |
| 2026-12-09 16:41 | Lần chạy tự động của Bước 3 (b) | Không chạy: RAM trống 1,72 GB / 15,7 GB, dưới ngưỡng 3 GB. Chưa push, chưa clone, không tạo container hay volume |
| 2026-12-10 | TC607 (NFR-07 (a), deploy lên Heroku từ bản clone mới) | Push `main`; `git clone` từ GitHub vào `C:\nfr07\heroku`; trong bản clone làm theo README mục "Triển khai" tới khi deploy xong. Release v5 là "Deploy 596b3bbb", trùng `HEAD` lúc đó. **Một chỗ lệch:** tên `skill-exchange` đã có người dùng, nên dùng tên dự phòng `skill-exchange-app` (D142); README sửa theo tên thật ở `3044a26` (mục "Chỗ lệch README"). Ngày 2026-12-11 bản clone vẫn sạch (`git status` rỗng, ở `596b3bb`); **chưa xóa** (bước dọn của ca, người dùng tự xóa `C:\nfr07`). **Chưa đạt trọn:** ca đòi TC524–TC530 đạt, nhưng TC529 (phần đo từ mạng khác) còn chờ người dùng; TC528 đạt ngày 2026-12-11 (README kiểm thử tuần 8) |
| 2026-12-10 | TC618 (dữ liệu demo trên Heroku) | Nạp bằng `heroku run:detached` theo D145, với bản băm của mật khẩu riêng: có `COMMIT`, 6 tài khoản. An đăng nhập bằng mật khẩu riêng: 200; bằng `demo12345`: 401. Gợi ý của An: hai chiều có Bình (0.75) và Chi (0.552, qua kỹ năng liên quan); một chiều có Dũng (0.625); Giang và Hà không có. Khớp bảng 3.1. Mật khẩu riêng không có trong repo (TC635). **Đạt** |

Chạy thử `demo/du_lieu_demo.sql` trên DB tạm dựng từ V1, V2 (2026-12-09, chưa phải TC611–TC613): ghi ở quyết định tuần 9, D139.

## Chỗ lệch README

Theo D138: bước nào phải làm khác README thì sửa README và Phụ lục báo cáo tổng trong cùng commit, rồi chạy lại ca đó.

| Ngày | Chỗ | README trước | Sửa thành | Tìm ra khi | Ca chạy lại |
| --- | --- | --- | --- | --- | --- |
| 2026-12-09 | "Chạy trên máy", dòng yêu cầu | `Node.js 22+` | `Node.js 24` | D138 (chỉ kiểm được bản đang cài) | TC602 |
| 2026-12-09 | "Kiểm thử", dòng 3 | `cd frontend; npm run build; npm run lint` | `cd ..\frontend; npm run build; npm run lint` | Đối chiếu Phụ lục với README (TC634), **chưa chạy**: dòng 2 `cd backend; ...` để terminal ở `backend`, nên chạy liền dòng 3 sẽ tìm `backend\frontend` và lỗi | TC605 |
| 2026-12-10 | "Triển khai", tên app | `skill-exchange` | `skill-exchange-app` (tên dự phòng của D142), ở `3044a26` | TC607: `heroku create` báo tên đã có người dùng | TC607 (deploy tiếp bằng tên mới) |

## Nhóm D – Báo cáo tổng (phần 1, 2026-12-09 17:03)

File kiểm: `docs/tuan_9/Noi_dung_bao_cao_rut_gon.md` sau khi sửa 1.3, 3.3, 7.2, Phụ lục. "Phần thân" là từ `# TÓM TẮT` tới hết file (cũng là phần script dựng docx lấy), 1094 dòng.

| Mã | Lệnh | Kết quả | Kết luận |
| --- | --- | --- | --- |
| TC631 | `grep -n "Cần bổ sung"` trên phần thân | 0 dòng | Đạt |
| TC632 | `grep -n -i "chưa làm\|chưa deploy\|chưa triển khai"` trên phần thân | 1 dòng, mục 5.3: "xếp hạng vẫn dùng điểm **chưa làm tròn**" | **Chờ chốt.** Theo nguyên văn ca là không đạt (mong đợi 0 dòng). Dòng tìm được nói về số chưa làm tròn, không phải việc chưa làm (D141). Không sửa câu để né mẫu tìm. Hai cách: thu hẹp mẫu của ca (ví dụ bỏ các dòng có "chưa làm tròn"), hoặc viết lại câu |
| TC633 | `python doi_chieu_so.py docs/tuan_9/Noi_dung_bao_cao_rut_gon.md docs/ket_qua.md` (script ở thư mục tạm của phiên; so theo giá trị tuyệt đối, vì báo cáo có chỗ dùng dấu "−" Unicode hoặc ghi độ lớn của hiệu âm) | 334 số có từ 3 chữ số thập phân ở TÓM TẮT, 1.2, 6.3, 6.4, 7.1; 333 có nguyên văn trong `ket_qua.md`. Không tìm thấy: **0.964** (7.1, "NDCG@5 ≈ 0.964 (TC224)") | **Chờ chốt.** 0.964 là ví dụ tính tay của ca TC224 tuần 5 (≈ 0.9639), câu ghi rõ nguồn; không phải số thực nghiệm, cũng không tính từ số của `ket_qua.md`, nên nằm ngoài cả hai nhóm ca cho phép. Kết quả giống lượt chạy thử trên bản tuần 8 (333/334), tức các chỗ sửa tuần 9 không đổi số nào |
| TC634 | Script so dòng yêu cầu và từng lệnh (bỏ chú thích sau `#`) của Phụ lục với `README.md` | Dòng yêu cầu: cả hai ghi "Java 21, Node.js 24, Docker Desktop". Khối "Chạy trên máy": 4/4 lệnh có nguyên văn trong README. Khối bản thật: 4/4 | Đạt |

**Chạy lại 2026-12-11** sau phần 2a (5.4, Bảng 5.5, Phụ lục viết lại cho Heroku): TC631 0 dòng. TC632, TC633: xem đoạn "Chốt TC632, TC633" bên dưới. TC634: 25 dòng lệnh trong các khối của Phụ lục; 5 lệnh của khối triển khai Heroku mới đều có nguyên văn trong README. Các dòng không có trong README vẫn là những dòng ghi ở đoạn dưới. Phần thân không có mã D, R.

**Chốt TC632, TC633 (2026-12-11, người dùng chọn đúng gợi ý).** TC632 sửa mẫu: bỏ qua các dòng có "chưa làm tròn". TC633 thêm loại ngoại lệ thứ ba: ví dụ tính tay mà câu chứa nó ghi mã ca kiểm thử. Chạy lại trên bản sau phần 2a:
- TC632: 0 dòng. **Đạt.**
- TC633: 334 số; 333 có nguyên văn trong `ket_qua.md`; số còn lại là 0.964 ("NDCG@5 ≈ 0.964 (TC224)", 7.1), thuộc ngoại lệ mới. **Đạt.**

Ngoài phạm vi TC634, ghi để biết: khối kiểm thử của Phụ lục có thêm hai lệnh test nhanh (lõi matching, thực nghiệm) và khối thực nghiệm; README không có các lệnh này (chúng ở `CLAUDE.md` và README kiểm thử các tuần). Lệnh nạp dữ liệu demo trong Phụ lục ghi `<bản băm ghi ở README>` thay cho bản băm, để bản băm của `demo12345` chỉ nằm ở README (TC635).

TC635 chạy ngày 2026-12-10, ngay sau TC618, với bản băm của máy chủ lấy từ lệnh nạp: `git grep` bản băm này cho 0 chỗ; `git ls-files` không có `.env`, `.env.prod` hay file `.pem` nào. `docs/tuan_9/Báo cáo tổng.docx` lúc đó chưa có. **Đạt.** Chạy lại sau khi dựng docx (Bước 6 phần 2).

## Nhóm E, F – Đóng gói, deploy lên Heroku và sửa lỗi (phần tuần 8, D142–D147)

Kết quả TC524–TC534 (smoke test, NFR-08) ghi ở README kiểm thử tuần 8 (D146). Bản deploy: https://skill-exchange-app-0923e9022afc.herokuapp.com.

| Mã | Ngày | Cách chạy | Kết quả |
| --- | --- | --- | --- |
| TC641–TC644 | 2026-12-10 | Test viết trước code (`HerokuWebTest` 4 test, `HerokuHttpsRedirectTest` 1 test); thấy đỏ rồi mới viết code (`596b3bb`); sau đó chạy lại cả bộ theo nhóm lớp | Cả 5 test xanh. Cả bộ **953/953** (948 cũ cộng 5 mới), không sửa test cũ nào. Lúc đầu trang `/` phục vụ bằng một `@GetMapping`; TC506 báo đỏ vì đó là endpoint không có trong bảng 5.1. Đã chuyển sang `RouterFunction`, nằm chung chỗ với phần trả file tĩnh; không sửa bảng hay test. **Đạt** |
| TC645 | 2026-12-10 | `git ls-files --eol heroku-start.sh`; chạy script trong container không có `DATABASE_URL` | `i/lf`, `w/lf`. Script in lỗi tiếng Việt có chữ `DATABASE_URL`, thoát với mã khác 0, không in mật khẩu nào. **Đạt** |
| TC646 | 2026-12-10 | Lần deploy đầu: `git push heroku main`; `heroku logs`, `heroku ps`, `heroku pg:info` | Build xong. Log có Flyway chạy V1, V2; `AdminInitializer` tạo admin; "Started BackendApplication in 6.655 seconds"; không có R10. `web.1` `up`, loại Basic. `pg:info`: `PG Version` 17.10, gói `essential-0`. **Đạt** |
| TC647 | 2026-12-10, 2026-12-11 (lần giữa chừng) | `heroku logs -n 1500 -a skill-exchange-app`, tìm `R10`, `R14`, `R15`, `OutOfMemoryError` | 2026-12-10, sau khi nạp dữ liệu demo: 236 dòng, 0 dòng khớp. 2026-12-11, sau lượt Chrome và TC650: 723 dòng (log giữ từ lần deploy đầu), 0 dòng khớp. **Chạy lại lần chính thức** sau khi xong TC524–TC534 |
| TC648 | 2026-12-10 | Ba dyno tạm theo D145: `psql --version`, đếm `skills`, `ls -l /app/demo`; rồi `heroku ps` | `psql` 18.7; 26 kỹ năng (đúng số V2 tạo); có `du_lieu_demo.sql`. Cả ba dyno thoát `status 0`; `heroku ps` chỉ còn `web.1`. **Đạt** |
| TC649 | – | Xóa sạch DB Heroku, nạp lại dữ liệu demo | **Chưa chạy:** chờ xong TC524–TC534 và TC647 |
| TC650 | 2026-12-11 | Sau `677f247` (Heroku v7; bundle trùng bản build ở máy). Chrome en-US; người dùng đăng nhập An; S07 gửi cho Giang, điền 13/12/2026 09:00, không gửi | 360 × 720: ô ngày và ô giờ đều rộng 296 px, ô giờ nằm ở hàng riêng (y = 537, ô ngày ở y = 497); "09:00 AM" hiện đủ, biểu tượng đồng hồ không che chữ. 1280 × 720: hai ô cùng một hàng (y = 312), ô giờ rộng 160 px = 10rem. Ở cả hai độ rộng: `scrollWidth` bằng `clientWidth`, không phần tử nào tràn, Console không lỗi. Ảnh: `anh/TC650_S07_360_chrome.png`, `anh/TC650_S07_1280_chrome.png`. Trước khi deploy v7: `npx oxlint` thoát 0, `npm run build` thành công (chỉ còn cảnh báo gói lớn hơn 500 kB, có từ trước). **Đạt** |
