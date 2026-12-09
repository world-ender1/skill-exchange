# Ca kiểm thử tuần 9 – NFR-07, dữ liệu demo, kiểm thử cuối, báo cáo

Mục đích: liệt kê trước các ca kiểm thử cho tuần 9, viết **chỉ từ tài liệu**, trước khi làm: dựng lại hệ thống từ repo sạch (NFR-07), dữ liệu demo, kiểm thử cuối, kiểm báo cáo bằng lệnh. Tuần 9 không thêm chức năng; phần lớn ca là thủ công hoặc lệnh.

Viết ngày 2026-12-09, sau khi chốt D136–D141. Mã ca bắt đầu từ TC601, không trùng tuần 3 (TC01–TC93), tuần 4 (TC101–TC185), tuần 5 (TC201–TC264), tuần 6 (TC301–TC361), tuần 7 (TC401–TC445), tuần 8 (TC501–TC544).

Phần tuần 8 còn lại (TC524–TC534: deploy, smoke test, NFR-08) đang gác lại (D136). Các ca đó giữ nguyên mã và nội dung ở `docs/tuan_8/kiem_thu/ca_kiem_thu.md`; ở đây chỉ có TC607, TC618 phụ thuộc vào chúng.

## Nguồn

Khi các nguồn khác nhau, nguồn mới hơn đúng: quyết định tuần 9 > quyết định tuần 3–8 > thiết kế tuần 2 > spec tuần 1.

| Ký hiệu | Tài liệu |
| --- | --- |
| Spec 4.2–4.5, 7 (NFR-07, NFR-09), 9 | `docs/tuan_1/Phan_tich_yeu_cau_Skill_Exchange_Tuan_1.md` |
| TK 4.5 | `docs/tuan_2/Tuan_2_Thiet_ke.md`: response của `/api/matches` |
| D46, D49, D50 | Quyết định tuần 4: `youLearn`, `theyLearn`, điểm làm tròn 3 chữ số |
| D72, D89, D90, D93 | Quyết định tuần 5, 6: nguồn số thực nghiệm; quy tắc giờ hẹn, chấp nhận, bắt đầu phiên |
| D122, D127, D133 | Quyết định tuần 8: hướng dẫn deploy; chạy backend trên DB riêng bằng `POSTGRES_DB`; nơi chạy |
| D136–D141, mục 3.1 | `docs/tuan_9/Quyet_dinh_tuan_9.md` (3.1: sáu tài khoản demo và điểm mong đợi) |
| README | `README.md` ở thư mục gốc: "Chạy trên máy", "Kiểm thử", "Triển khai" |

## Tổng quan

| Nhóm | Ca | Bước | Loại |
| --- | --- | --- | --- |
| A. NFR-07, dựng lại từ repo sạch | TC601–TC607 | 3 | Lệnh; thủ công |
| B. Dữ liệu demo | TC611–TC618 | 4 | Lệnh; thủ công |
| C. Kiểm thử cuối | TC621–TC624 | 5 | Lệnh |
| D. Báo cáo | TC631–TC635 | 6, 7 | Lệnh (grep, script) |

## A. NFR-07, dựng lại từ repo sạch (bước 3; D137, D138)

Bản dev chạy ở `C:\nfr07\skill-exchange`. Mọi lệnh lấy nguyên văn từ README tại commit đã clone. Bước nào phải làm khác README thì ghi vào cột "Lệch" của README kiểm thử, sửa README (và Phụ lục báo cáo tổng) trong cùng commit, rồi chạy lại ca đó (D138).

| Mã | Nguồn | Đầu vào | Mong đợi | Loại |
| --- | --- | --- | --- | --- |
| TC601 | D137 (b) 1–3 | Push `main`; tắt backend dev; `docker compose down` ở `C:\DACN`; ghi `docker volume ls`; `git clone https://github.com/world-ender1/skill-exchange.git C:\nfr07\skill-exchange` | Clone thành công; `git -C C:\nfr07\skill-exchange log -1 --format=%H` trùng `git -C C:\DACN rev-parse HEAD`; `docker compose ls` không còn project nào chạy | Lệnh |
| TC602 | D138 (1), README "Chạy trên máy" | Trong bản clone, chạy lần lượt: `copy .env.example .env`; `docker compose up -d`; `cd backend; .\mvnw.cmd spring-boot:run`; ở terminal khác `cd frontend; npm install; npm run dev` | Không sửa dòng nào của `.env`. Có volume mới `skill-exchange_pgdata`. Backend in "Started BackendApplication"; log Flyway chạy V1, V2; `AdminInitializer` tạo admin. `http://localhost:5173` mở trang đăng nhập; `http://localhost:8025` mở Mailpit | Lệnh; thủ công |
| TC603 | D138 (2), FR-01–FR-04 | Đăng ký A `nfr07.a@student.example.edu.vn`, B `nfr07.b@student.example.edu.vn`; mở thư ở Mailpit, bấm link; đăng nhập. A: dạy Java (3), muốn học Tiếng Anh; B: dạy Tiếng Anh (3), muốn học Java; cả hai lịch thứ Hai buổi tối, hình thức `ANY`. A mở S05 | Hai thư tới Mailpit, link mở S02 báo xác thực thành công. Lưu được hồ sơ và kỹ năng. S05 của A có B trong nhóm hai chiều | Thủ công |
| TC604 | D138 (3) | Đăng nhập bằng tài khoản admin ghi trong README (`admin@student.example.edu.vn` / `change-me`) | Vào `/admin/skills` (A01); danh mục có 26 kỹ năng của `V2__seed_skills.sql` | Thủ công |
| TC605 | D138 (4), README "Kiểm thử" | Tắt `spring-boot:run` và `npm run dev` của bản clone. Chạy đúng ba dòng của README: `docker compose exec db createdb -U skillexchange skillexchange_test`; `cd backend; .\mvnw.cmd test`; `cd ..\frontend; npm run build; npm run lint` (sửa ngày 09/12 theo README: bản trước ghi `cd frontend`, chạy liền sau dòng thứ hai thì lỗi đường dẫn) | Tạo được DB test. `Tests run` tổng bằng số README ghi (948 nếu chưa đổi), `Failures: 0, Errors: 0`, `BUILD SUCCESS`. Build và lint không lỗi. Bị dừng vì thiếu RAM thì người học chạy lại đúng lệnh đó ở cửa sổ PowerShell riêng và ghi lại việc này | Lệnh |
| TC606 | D137 (b) 5 | `docker compose -p skill-exchange down -v`; `docker volume ls`; xóa `C:\nfr07`; `docker compose up -d` ở `C:\DACN`; đếm `SELECT count(*) FROM users` trong DB dev trước TC601 và sau ca này | Volume `skill-exchange_pgdata` không còn; `dacn_pgdata` và `skillexchange-prod_pgdata` còn nguyên. Số người dùng của DB dev không đổi | Lệnh |
| TC607 | D137 (a), D138 | Khi làm Bước 1 trên EC2 (phần tuần 8, D136): máy chủ clone mới từ GitHub, làm đúng README mục "Triển khai"; ghi mọi bước phải làm khác | TC524–TC530 đạt; mọi chỗ lệch đã sửa vào README trong cùng commit. Không có EC2 thì ca này ghi "không có phần (a)" và lý do (D137) | Thủ công; lệnh |

## B. Dữ liệu demo (bước 4; D139, D140)

Mật khẩu mẫu `demo12345`, bản băm sinh một lần lúc viết file và ghi trong README (D139). "DB demo" là DB tạm `skillexchange_demo` trong compose dev, tạo và chạy backend như cách D127 làm với DB đo hiệu năng; xóa sau TC615. Số mong đợi lấy từ mục 3.1 của quyết định tuần 9.

| Mã | Nguồn | Đầu vào | Mong đợi | Loại |
| --- | --- | --- | --- | --- |
| TC611 | D139 | `docker compose exec db createdb -U skillexchange skillexchange_demo`; chạy backend với `POSTGRES_DB=skillexchange_demo` tới khi in "Started"; nạp file bằng lệnh của D139 với bản băm của `demo12345` | psql chạy hết, `COMMIT`, không lỗi. `users`: 7 dòng (admin và 6 tài khoản demo); 6 tài khoản demo đều `STUDENT`, `ACTIVE`, có `email_verified_at`. Của 6 tài khoản demo: `user_teach_skills` 7 dòng, `user_learn_skills` 7 dòng, `user_availability` 13 dòng | Lệnh |
| TC612 | D139 | Nạp lại đúng lệnh của TC611 | psql báo lỗi trùng email, thoát với mã khác 0. Số dòng của `users`, `user_teach_skills`, `user_learn_skills`, `user_availability` giống hệt sau TC611 | Lệnh |
| TC613 | D139 (đếm lại cuối file) | Chép file ra thư mục tạm, đổi một tên kỹ năng thành `Javaa`, xóa 6 tài khoản demo khỏi DB demo, nạp bản chép | `RAISE EXCEPTION` báo sai số dòng; transaction hủy; DB demo không có tài khoản demo nào. Ca này là lần "làm hỏng" để chứng minh bước đếm lại bắt được lỗi; xong thì nạp lại file thật | Lệnh |
| TC614 | D139 | `POST /api/auth/login` cho 6 email ở mục 3.1 với `demo12345`; thêm một lần đăng nhập An với mật khẩu sai. `GET /api/me` bằng vé của An | 6 lần trả 200 kèm vé; mật khẩu sai trả 401. `/api/me` của An có hồ sơ, lịch rảnh (thứ Hai tối, thứ Tư tối, thứ Bảy sáng), hình thức `ONLINE`, số điện thoại `0900000001`, liên hệ `Zalo demo: An` | Lệnh |
| TC615 | D139, mục 3.1; spec 4.2–4.5; D46, D49, D50 | Bằng vé của An: `GET /api/matches?type=TWO_WAY` và `GET /api/matches?type=ONE_WAY` | TWO_WAY: đúng 2 mục, theo thứ tự Bình (`score` 0.75), Chi (`score` 0.552). Bình: `youLearn` có Tiếng Anh ← Tiếng Anh `EXACT`, `theyLearn` có Java ← Java `EXACT`. Chi: `youLearn` có Figma ← Canva `RELATED`, `theyLearn` có Kotlin ← Java `RELATED`. ONE_WAY: đúng 1 mục Dũng (`score` 0.625), không có key `theyLearn`. Giang, Hà không có ở danh sách nào. Xong thì tắt backend, `dropdb skillexchange_demo` | Lệnh |
| TC616 | D139, D140 | Bản prod trên laptop (`docker compose -f docker-compose.prod.yml`, đã có tài khoản thử của TC523): nạp file với bản băm của `demo12345`; An đăng nhập ở `http://localhost`, mở S05 | Nạp thành công. Nhóm hai chiều có Bình, Chi; nhóm một chiều có Dũng (có thể có thêm tài khoản thử, xếp theo điểm); không có Giang, Hà. S05 ghi "kỹ năng liên quan" ở thẻ của Chi (spec 4.5) | Lệnh; thủ công |
| TC617 | D140 | Tập kịch bản `docs/tuan_9/kich_ban_demo.md` hai lần trên bản prod ở laptop; bấm giờ | Đi trọn luồng của D140 không lỗi: An gửi yêu cầu cho Bình với giờ hẹn dưới 15 phút; Bình chấp nhận; S09 hai bên hiện liên hệ, địa điểm/link; bắt đầu, hai bên xác nhận hoàn thành, đánh giá nhau; điểm của Bình trong S05 của An đổi vì Reputation đổi; admin mở A01, A02, A03. Ghi thời lượng hai lần vào kịch bản | Thủ công |
| TC618 | D139, D140 | Khi có bản deploy (D136): nạp file lên máy chủ với bản băm của mật khẩu riêng; đăng nhập An bằng mật khẩu riêng và bằng `demo12345` | Như TC616 trên URL thật. Mật khẩu riêng: 200; `demo12345`: 401. Mật khẩu riêng không có trong repo | Lệnh; thủ công |

## C. Kiểm thử cuối (bước 5)

Chạy trên repo chính `C:\DACN`, sau mọi thay đổi của Bước 3, 4. Ghi commit đã kiểm vào README kiểm thử tuần 9.

| Mã | Nguồn | Đầu vào | Mong đợi | Loại |
| --- | --- | --- | --- | --- |
| TC621 | Spec 9 (kiểm thử cuối) | `.\mvnw.cmd test` theo nhóm lớp, ở tiền cảnh (máy dev thiếu RAM); cộng `Tests run` của các nhóm | Tổng bằng 948 cộng số test thêm ở tuần 9 (dự kiến 0); `Failures: 0, Errors: 0` ở mọi nhóm | Lệnh |
| TC622 | Spec 9 | `npm run build`; `npm run lint` | Không lỗi | Lệnh |
| TC623 | Spec 9; TK 3 | Bộ kiểm thử ràng buộc tuần 2, đúng các lệnh ở `docs/tuan_2/kiem_thu/README.md` | Mọi ca in PASS, số ca bằng `docs/tuan_2/kiem_thu/ket_qua.txt` | Lệnh |
| TC624 | D136 | `git diff --diff-filter=M 09913ee HEAD -- backend/src/test`; `git diff 76c935f HEAD -- backend/src/main frontend/src` (`76c935f` là commit cuối trước tuần 9) | Lệnh đầu rỗng (không sửa test cũ). Lệnh sau rỗng; nếu tuần 9 có commit `fix:` thì chỉ gồm các commit đó, và mỗi commit có ghi ở README kiểm thử | Lệnh |

## D. Báo cáo (bước 6, 7; D141)

"Phần thân" là từ dòng `# TÓM TẮT` tới hết file `docs/tuan_9/Noi_dung_bao_cao_rut_gon.md`; phần ghi chú làm việc ở đầu file không tính.

| Mã | Nguồn | Đầu vào | Mong đợi | Loại |
| --- | --- | --- | --- | --- |
| TC631 | Phụ lục báo cáo tổng | Tìm chuỗi `Cần bổ sung` trong phần thân | Không có dòng nào | Lệnh |
| TC632 | D141 | Tìm `chưa làm`, `chưa deploy`, `chưa triển khai` (không phân biệt hoa thường) trong phần thân | Không có dòng nào | Lệnh |
| TC633 | Spec 9 (tổng hợp kết quả thực nghiệm), D72 | Script ở thư mục tạm: lấy mọi số có từ 3 chữ số thập phân trở lên trong TÓM TẮT, 1.2, 6.3, 6.4, 7.1; tìm từng số trong `docs/ket_qua.md` | Mọi số có trong `ket_qua.md`, trừ số tính từ số của `ket_qua.md` mà câu chứa nó ghi cách tính (ví dụ hiệu `P` − `B1`). Danh sách số không tìm thấy ghi ở README kiểm thử, kèm lý do từng số | Lệnh |
| TC634 | D138 | So Phụ lục với README: dòng yêu cầu phần mềm; các lệnh của khối "Chạy trên máy" và khối chạy bản prod | Cùng ghi "Java 21, Node.js 24, Docker Desktop"; mỗi lệnh của hai khối trong Phụ lục có nguyên văn trong README | Lệnh |
| TC635 | D139; CLAUDE.md | `git ls-files` tìm `.env`, `.env.prod`, `.pem`, `docs/tuan_9/Báo cáo tổng.docx`; `git grep` bản băm của mật khẩu máy chủ (lấy từ lệnh nạp ở TC618) | Không có file nào trong danh sách; không thấy bản băm của máy chủ. Bản băm của `demo12345` chỉ có ở README | Lệnh |

## Truy vết quyết định → ca

| Quyết định | Ca |
| --- | --- |
| D136 (phạm vi, gác phần tuần 8, không đổi code) | TC624 |
| D137 (dựng ở đâu, lấy mã ở đâu) | TC601, TC606, TC607 |
| D138 (khi nào NFR-07 đạt, Node.js 24) | TC602–TC605, TC607, TC634 |
| D139 (dữ liệu demo) | TC611–TC616, TC618, TC635 |
| D140 (demo ở đâu, kịch bản) | TC616–TC618 |
| D141 (nhận xét tuần 8, báo cáo) | TC631, TC632 |
| Spec 9: kiểm thử cuối | TC621–TC624 |
| Spec 9: tổng hợp kết quả thực nghiệm | TC633 |
| NFR-07 | TC601–TC607 |
| NFR-09 (lý do phù hợp) | TC615, TC616 |

## Không kiểm ở tuần 9

- Lệnh macOS/Linux của README; Node.js 22; dựng trên máy chưa cài Java, Node (D137, ghi hạn chế).
- TC524–TC534: gác lại cùng phần tuần 8 (D136); khi quay lại thì chạy theo ca tuần 8.
- Slide bảo vệ: chưa biết có cần không (kế hoạch tuần 9, mục 1).
- FR-12, FR-13, FR-15, FR-16, FR-23, Playwright: không làm (D116).

## Những điểm tài liệu chưa quy định rõ (phát hiện khi viết ca)

| # | Chỗ chưa rõ | Ca liên quan | Cách xử lý |
| --- | --- | --- | --- |
| ⚠1 | Q4 ghi bản dev làm đúng mục "Kiểm thử" của README (cả bộ test), Q5 điều (4) ghi chỉ chạy test lõi và test thực nghiệm (lệnh không có trong README) | TC605 | **Người dùng chốt 2026-12-09, vào D138:** chạy đúng mục "Kiểm thử" của README |
| ⚠2 | "Clone repo sạch" không nói lấy từ GitHub hay từ thư mục trên máy | TC601 | **Người dùng chốt 2026-12-09, vào D137:** từ GitHub, push `main` trước |
| ⚠3 | Kế hoạch tuần 9 bản đầu ghi D134 trở đi, nhưng D134, D135 đã dùng ở mục 6 của quyết định tuần 8 | – | Đánh số từ D136; sửa kế hoạch tuần 9 |
| ⚠4 | README ghi Node.js 22+, Phụ lục ghi 24; chỉ kiểm được bản đang cài | TC602, TC634 | **Chốt vào D138:** README và Phụ lục ghi Node.js 24 |
| ⚠5 | `docker compose down -v` chạy nhầm ở `C:\DACN` sẽ xóa DB dev | TC606 | **Chốt vào D137:** dọn bằng `-p skill-exchange`; TC606 ghi `docker volume ls` trước và sau |
| ⚠6 | Kế hoạch ghi kiểm dữ liệu demo trên "DB vừa tạo (chỉ có admin)" mà không nói DB nào | TC611–TC615 | DB tạm `skillexchange_demo` trong compose dev, chạy backend bằng `POSTGRES_DB` như D127, xóa sau TC615 |
| ⚠7 | Máy chủ đặt `ALLOWED_EMAIL_DOMAINS` là đuôi trường thật; tài khoản demo dùng đuôi mẫu | TC618 | Backend chỉ kiểm đuôi lúc đăng ký (`AuthService.register`), không kiểm lúc đăng nhập; ghi vào D139. TC618 kiểm lại trên máy chủ |
| ⚠8 | Điểm của Chi theo hướng An học ($D = 0.4875$) nằm đúng mốc làm tròn 3 chữ số, nên số làm tròn có thể ra 0.487 hoặc 0.488 tùy sai số dấu phẩy động | TC615 | TC615 chỉ so `score` (MutualScore 0.552, Bình 0.75, Dũng 0.625), không so `forward.d` của Chi |
| ⚠9 | D140 cho tập trên chính bản sẽ dùng, nên sau TC617 bản prod ở laptop đã có phiên và đánh giá; nạp lại thì trùng email (TC612) | TC616, TC617 | Không làm lệnh đặt lại dữ liệu demo. TC616 chạy trước TC617. Buổi demo chạy tiếp trên dữ liệu đã qua các lần tập; kịch bản ghi rằng điểm ở S05 có thể khác 0.75 và 0.552 vì Reputation của Bình, An đã đổi |
