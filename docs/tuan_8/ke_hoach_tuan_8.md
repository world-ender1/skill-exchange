# KẾ HOẠCH TUẦN 8

Lập ngày 2026-12-04. Áp dụng `docs/tuan_8/Quyet_dinh_tuan_8.md`: D116 trở đi (viết ở Bước 0 từ Q1–Q9 đã chốt). Ca kiểm thử: `docs/tuan_8/kiem_thu/ca_kiem_thu.md` (TC501 trở đi, viết ở Bước 0).

**Lịch:** tuần 8 theo lịch là 30/11–06/12, nhưng phần kỹ thuật bắt đầu từ 04/12, nên kế hoạch kéo đến 10/12. Tuần 9 (11/12–13/12): NFR-07 (dựng lại từ repo sạch), báo cáo tổng, tập demo. Giả sử ngày bảo vệ sau 13/12.

**Phạm vi** (spec 9, dòng tuần 8): tích hợp; kiểm thử phân quyền và bảo mật (NFR-01, NFR-02); sửa lỗi; đo hiệu năng end-to-end (NFR-03, D61). Thêm: deploy (R47, kéo lên từ tuần 9 để còn thời gian sửa lỗi môi trường), NFR-08 trên ba trình duyệt, các điểm nhỏ còn lại của D113. Đóng đợt 5 của rà soát (R47–R50).

**Không làm** (Q3, Q4): FR-12, FR-13, FR-15, FR-23, khảo sát FR-16. Tất cả ghi vào phần hạn chế.

**Ưu tiên khi thiếu giờ:** P1 là Bước 0, 1, 2, 3, 5. P2 là Bước 4, 6. P3 là Bước 7.

**Phụ thuộc:** Bước 2 cần tài khoản cloud: bản đầu là Azure for Students; từ 07/12 là tài khoản AWS người dùng đã có (D133); từ 10/12 là tài khoản Heroku người dùng đã có (quyết định tuần 9, D142). Bước 3–5 không cần Bước 2, nên làm trước được. Bước 6 cần URL thật của Bước 2.

Quy ước chung:
- **Bước 0 là cổng:** chưa có D116 trở đi và ca kiểm thử thì không code bước nào.
- Test tuần này phần lớn là **test kiểm chứng** cho code đã có, nên xanh ngay lần chạy đầu là bình thường. Mỗi lớp test mới phải có ít nhất một lần **làm hỏng code** cho đỏ rồi trả lại, để chứng minh test bắt được lỗi.
- Test đỏ ở lần chạy đầu thì dừng và báo người học. Nếu sai ở code thì sửa code (commit `fix:` riêng). Nếu sai ở tài liệu thì sửa tài liệu trước rồi mới sửa ca. Không sửa test để test xanh.
- Backend: test tích hợp kế thừa `IntegrationTestBase`, giả giờ bằng `MutableClock`; mỗi test có `@DisplayName("TCxxx ...")`.
- Sau mỗi bước backend: `.\mvnw.cmd test` xanh toàn bộ. `git diff --diff-filter=M 09913ee HEAD -- backend/src/test` rỗng (`09913ee` là commit cuối trước tuần 8). Không đổi logic của `matching/` và `evaluation/`.
- Sau mỗi bước frontend: `npm run build`, `npm run lint` không lỗi; xem ở 360 px và ở chế độ tối.
- Không commit `.env`, `.env.prod`, App Password của Gmail, khóa SSH.

## 1. Việc làm trước (không phải code, tự làm)

| Trước bước | Việc |
| --- | --- |
| 0 (ngày 04/12) | Đăng ký Azure for Students bằng email trường. Có thể phải chờ duyệt hoặc nộp giấy tờ chứng minh là sinh viên. **Đổi ngày 07/12 (D133):** dùng tài khoản AWS đã đăng ký, có 100 USD credit; tạo một tên miền con trên DuckDNS. **Đổi ngày 10/12 (quyết định tuần 9, D142):** dùng tài khoản Heroku có sẵn; không cần DuckDNS |
| 1 | Tạo một tài khoản Gmail riêng cho dự án, bật xác minh 2 bước, tạo App Password. Chỉ ghi vào `.env.prod`, không vào repo |
| 2 | Biết đuôi email trường thật. Nhờ 1–2 bạn có email trường để thử đăng ký thật. Kiểm tra `ssh` chạy được (Windows 11 có sẵn) |
| 3 | Tự điền bảng phân quyền (endpoint × 6 loại người gọi) ra giấy, theo quyết định tuần 7 bảng 5.3, tuần 6 mục 2.3 và spec 6.3, rồi mới xem ca |
| 6 | Cài Firefox (Edge có sẵn) |

## 2. Các bước

### Bước 0 – Truy vết, chốt quyết định, viết ca kiểm thử (tài liệu, không code; 04–05/12)

**Trạng thái:** Q1–Q9 đã chốt ngày 2026-12-04: người dùng đồng ý theo gợi ý. Ba mục còn mở (số người đo K, dữ liệu đo, loại máy ảo) đã được hỏi riêng và chốt như bảng dưới. **Xong ngày 2026-12-04:** `Quyet_dinh_tuan_8.md` (D116–D132, có bảng phân quyền 5.1), `kiem_thu/ca_kiem_thu.md` (TC501–TC542), `kiem_thu/README.md` (mốc và ma trận truy vết), sửa ngược theo D131.

- **Làm:**
  1. **Lấy mốc:** chạy `.\mvnw.cmd test`, `npm run build`, `npm run lint` và bộ kiểm thử ràng buộc tuần 2 (`docs/tuan_2/kiem_thu/`). Ghi số test và kết quả để so ở mục 4.
  2. **Ma trận truy vết:** viết một script ở thư mục tạm (không vào repo). Script đọc ca của `docs/tuan_3..7/kiem_thu/ca_kiem_thu.md` và mọi `@DisplayName` trong `backend/src/test`, rồi dựng bảng nối FR-01…FR-11, NFR-01…NFR-09 và từng gạch đầu dòng của spec 7.1 tới TC và tên test. Ô trống là đầu vào cho ca tuần 8. Bảng kết quả chép vào README kiểm thử tuần 8.
  3. Chốt Q1–Q9 thành D116 trở đi trong `Quyet_dinh_tuan_8.md`.
  4. **Sửa ngược trong cùng commit:**
     - spec mục 7: thêm cột "Cách kiểm tra" cho bảng NFR (R49);
     - spec mục 9: dòng tuần 8 và tuần 9 (deploy lên tuần 8; FR "Nên có" và khảo sát không làm);
     - spec 5.4: câu về khảo sát 15–20 sinh viên;
     - TK mục 7: các dòng FR-12, FR-13/15/16, FR-23, NFR-03, NFR-07, NFR-08, NFR-09;
     - `docs/To_chuc_ket_qua.md` mục 4 (khảo sát);
     - các câu "tuần 8 nếu kịp", "xem lại ở tuần 8", "kiểm lại ở môi trường deploy tuần 8" trong `ke_hoach_tuan_7.md`, ca kiểm thử tuần 7 và README kiểm thử tuần 5, 6, 7 (tìm bằng grep "tuần 8");
     - rà soát: trạng thái đợt 5, R47;
     - CLAUDE.md: thêm dòng tài liệu quyết định tuần 8.
     - Không sửa proposal và các báo cáo tuần đã nộp (như đợt 2 của rà soát). Báo cáo tuần 8 giải thích phần đổi so với mục "Kế hoạch tuần 8" của báo cáo tuần 7.
  5. Viết `docs/tuan_8/kiem_thu/ca_kiem_thu.md` (TC501 trở đi), gồm sáu nhóm:
     - A: quét phân quyền;
     - B: quét riêng tư;
     - C: kịch bản xuyên tuần;
     - D: NFR-03 end-to-end;
     - E: smoke test sau deploy (thủ công);
     - F: NFR-08 (thủ công).
  6. Điền dòng "Ca" của bước 1–7 và mục 3.

- **Câu hỏi đã chốt:**

  | Mã | Nguồn | Câu hỏi | Chốt | Lý do |
  | --- | --- | --- | --- | --- |
  | Q1 | R47 | Deploy ở đâu? | Azure for Students, một máy ảo B2ats v2 (x86) chạy Ubuntu và docker compose. Đến hết 06/12 mà Azure chưa duyệt thì dùng phương án dự phòng: laptop chạy bản prod, mở ra ngoài bằng Cloudflare Quick Tunnel, và ghi vào phần hạn chế. **Đổi ngày 07/12 (D133):** AWS EC2 `t3.small` (x86, 2 GiB RAM) ở Sydney (vùng gói Free gán cho tài khoản), tên miền DuckDNS; dự phòng giữ nguyên, dùng khi hết 10/12 mà chưa chạy được trên EC2. **Đổi ngày 10/12 (quyết định tuần 9, D142):** Heroku, một dyno Basic và Heroku Postgres 17; dự phòng giữ nguyên | Miễn phí, không cần thẻ, xác thực bằng email trường. Chạy giống máy dev (NFR-07). x86 cùng kiến trúc với máy dev. Bỏ: Render miễn phí (ngủ sau 15 phút, Postgres hết hạn sau 30 ngày, chặn SMTP 465/587, nên FR-01 hỏng); Oracle (cần thẻ, có thể thu hồi máy rảnh); Heroku (cần thẻ); B2pts v2 (ARM, khác máy dev); B1s (1 vCPU) |
  | Q2 | – | DB đặt ở đâu? | Container `postgres:17` trên cùng máy ảo, kèm swap 2 GB | Giống máy dev, `LC_CTYPE` giống máy dev (README kiểm thử tuần 5). Bỏ: dịch vụ PostgreSQL có sẵn của cloud (Azure PostgreSQL Flexible Server, Amazon RDS), vì khác môi trường dev |
  | Q3 | R48 | FR-12, FR-13, FR-15, FR-23? | Không làm, ghi hạn chế | Tuần 8 dành cho kiểm thử và deploy; còn khoảng 9 ngày tới hết tuần 9 |
  | Q4 | FR-16, spec 5.4 | Khảo sát 15–20 sinh viên? | Không làm, ghi hạn chế | Không đủ thời gian thu và xử lý kết quả; spec 5.4 ghi đây không phải điều kiện bắt buộc |
  | Q5 | R49 | Kiểm E2E bằng gì? | Kịch bản xuyên tuần viết bằng test tích hợp (Bước 4), cộng smoke test thủ công trên URL thật (Bước 2). Không thêm Playwright | Học một công cụ mới tốn ít nhất một ngày |
  | Q6 | D61, R30 | Đo NFR-03 end-to-end thế nào? | DB riêng `skillexchange_perf`. Dữ liệu giống D61: N = 1000, seed 3, nhiễu mặc định, không có lịch sử phiên hay đánh giá (Reputation = 0.5, spec 5.4); DB nhận giá trị tự khai. Đo **K = 1000**: một lượt làm nóng trên mọi người (không ghi), rồi đo từng người; ghi trung bình và p95 | Đặt được cạnh số đo trong bộ nhớ của D61, nên phần chênh lệch là chi phí HTTP, Spring và DB. Không làm bẩn DB dev. Bỏ: K = 100; sinh thêm lịch sử phiên và đánh giá (không so được với D61, tốn thêm khoảng nửa ngày) |
  | Q7 | D74 | "Rust" và "rust" thêm cùng lúc? | Giữ là hạn chế, không thêm migration | Hệ thống chỉ có một admin |
  | Q8 | README kiểm thử tuần 6, 7 | Gói JS 564 kB? | Không tách code theo trang; ghi thời gian tải trang đầu trên URL thật (Bước 6) vào báo cáo | Bản gzip chỉ 172 kB |
  | Q9 | D113 | Các điểm nhỏ giao diện còn lại? | Làm theo thứ tự danh sách D113 tới hết ngày 09/12, phần còn lại ghi hạn chế. Điểm backend (hàng đợi báo cáo) làm ở Bước 3 | Giới hạn thời gian cho ra đúng một cách làm; điểm backend liên quan riêng tư nên ưu tiên |

- **Chốt theo tiền lệ** (không hỏi lại):
  - R50 đã chốt ở rà soát: đăng ký trùng email vẫn trả 409, ghi vào phần hạn chế.
  - R49 đã duyệt: thêm cột "Cách kiểm tra" cho NFR; NFR-07 làm ở tuần 9.
  - Bảng phân quyền lấy bản mới nhất theo thứ bậc: quyết định tuần 7 bảng 5.3 > tuần 6 mục 2.3 > spec 6.3.
  - Số mong đợi trong test ghi bằng biểu thức, so số thực với dung sai 1e-9 (D36).
- **Commit:** `docs: add week-8 decisions (D116-D132)` (gồm phần sửa ngược); `docs: add week-8 test cases`.

### Bước 1 – Đóng gói để deploy, chạy thử trên máy (05/12)

**Trạng thái:** code xong ngày 2026-12-04 (`c3bb1a1`, `3a6df76`, `0e90b90`). TC522 đạt ngày 2026-12-07: 948/948 test xanh, `.env` của máy dev không có biến mới. TC523 (bản prod trên máy dev, gửi thư thật qua Gmail) đạt ngày 2026-12-07; thư tới hộp thư trường nhưng nằm trong mục Spam (README kiểm thử, mục "Kiểm thủ công" và "Giới hạn").

- **Tạo:**
  - `backend/Dockerfile`: build hai giai đoạn. Giai đoạn 1 build bằng Maven wrapper, bỏ qua test; giai đoạn 2 chạy bằng JRE 21, giới hạn heap bằng `-XX:MaxRAMPercentage` (D120).
  - `frontend/Dockerfile`: build hai giai đoạn. Giai đoạn 1 chạy `npm run build` trên Node; giai đoạn 2 dùng image Caddy, chứa `dist/` và `Caddyfile`.
  - `frontend/Caddyfile`, làm bốn việc: trả file tĩnh; mọi đường dẫn của React đều trả về `index.html`; chuyển `/api` sang `backend:8080`; nén phản hồi (`encode zstd gzip`). Địa chỉ trang lấy từ biến `SITE_ADDRESS`: trên máy chạy HTTP, trên máy chủ Caddy tự lấy chứng chỉ HTTPS (D120).
  - `docker-compose.prod.yml` có tên project riêng (`name:`) để không đụng container, volume của compose dev; gồm `db` (có volume), `backend`, `web`. Không có Mailpit. Chỉ `web` mở cổng 80 và 443; **không mở 5432, 8080**.
  - `.dockerignore` cho `backend/` và `frontend/`.
- **Sửa `application.yml`.** Mọi biến mới đều có giá trị mặc định giữ nguyên hành vi trên máy dev:
  - host DB đang ghi cứng `localhost` → `${POSTGRES_HOST:localhost}` (trong compose là `db`);
  - thêm `mail.smtp.auth`, `mail.smtp.starttls.enable` đọc từ biến môi trường, mặc định `false` (Mailpit không cần); Gmail cần `true`;
  - `app.mail.from` đọc từ `MAIL_FROM`, mặc định giữ `no-reply@skillexchange.local`. Với Gmail, đặt trùng địa chỉ tài khoản gửi;
  - `app.allowed-email-domains` đọc từ `ALLOWED_EMAIL_DOMAINS` (danh sách cách nhau bởi dấu phẩy), mặc định giữ `student.example.edu.vn`.
  - Cập nhật `.env.example`: thêm các biến mới kèm chú thích.
- **Chốt ở bước này** (trước khi code; D120, D121):
  - **Hai bộ biến (⚠6, người dùng duyệt 2026-12-04):** bản prod luôn đọc file `.env.prod` ở thư mục gốc, trên máy dev cũng như máy chủ. Mỗi service của `docker-compose.prod.yml` khai `env_file: .env.prod`; file compose không dùng `${...}`, nên `.env` của máy dev không bao giờ lọt vào bản prod, và thiếu `.env.prod` thì compose báo lỗi ngay. `.env` giữ nguyên cho `spring-boot:run` và compose dev. `.gitignore` chặn `.env.*`, trừ `.env.example`, vì dòng `.env` cũ không chặn `.env.prod`.
  - **Bộ nhớ backend** (đo 2026-12-04 trên bản prod ở máy dev, sau 20 lần đăng nhập và 300 lệnh GET): container `backend` có `mem_limit: 512m`, JVM chạy với `-XX:MaxRAMPercentage=60`, nên heap tối đa là 308 MB. Đo được: backend 323 MiB / 512 MiB, db 61 MiB, web 22 MiB; cộng lại khoảng 410 MiB, vừa máy 1 GiB có swap 2 GB. Phải có `mem_limit`: không có nó thì phần trăm tính trên RAM cả máy, nên heap đổi theo máy (máy dev: 25% mặc định của 7.6 GB là 1.952 MB), không tái lập được. 60% chứ không 75%: phần ngoài heap (metaspace, code cache, luồng) của Spring Boot cần khoảng 150–200 MB.
- **Test:** toàn bộ `.\mvnw.cmd test` vẫn xanh mà không đặt biến mới nào, chứng tỏ giá trị mặc định giữ đúng hành vi cũ.
- **Tự kiểm (trên máy dev):**
  1. Tắt backend dev và `docker compose down` (để cổng 8080, 5432 trống), rồi `docker compose -f docker-compose.prod.yml up --build`, mở `http://localhost`.
  2. Đăng ký và **gửi thư thật qua Gmail ngay từ máy dev**, để lỗi SMTP lộ ra trước khi lên cloud.
  3. Bấm F5 ở `/matches` và `/sessions/1`.
  4. Gọi `localhost:8080` và `localhost:5432` từ máy dev: không vào được.
  5. Tắt bản prod, `docker compose up -d` lại compose dev; DB dev còn nguyên dữ liệu.
- **Ca:** TC522 (test xanh với giá trị mặc định), TC523 (bản prod trên máy dev).
- CLAUDE.md: thêm lệnh chạy bản prod.
- **Commit:** `chore(config): read db host, smtp auth and email domains from env`; `chore(deploy): add production docker setup`.

### Bước 2 – Deploy lên AWS EC2 và smoke test (trước 10/12)

**Trạng thái (2026-12-07):** đổi nơi chạy từ Azure sang AWS EC2 (D133). Phần tạo máy trong `README.md` đã viết lại cho EC2, nhưng **chưa chạy thật**. Tài khoản AWS tạo ngày 07/12 đang chờ AWS xác minh (có thể tới 2 ngày); trong lúc chờ, trang EC2 không mở được nên chưa tạo được máy. Chưa deploy, chưa chạy TC524–TC530. Khi deploy thật, bước nào khác hướng dẫn thì sửa `README.md` trong cùng commit. **Gác lại (2026-12-09):** ngày 09/12 AWS vẫn chưa xác minh xong; người dùng gác bước này để làm việc tuần 9 trước (quyết định tuần 9, D136). Mốc 10/12 của dự phòng tạm không áp dụng; lịch và nơi chạy chốt ở Q1, Q2 của `docs/tuan_9/ke_hoach_tuan_9.md` (Bước 1 ở đó). **Đổi nơi chạy (2026-12-10):** Q2 chốt là Heroku (quyết định tuần 9, D142–D145). Các mục "Tạo máy" và "Trên máy ảo" dưới đây không còn dùng; làm theo Bước 1 của kế hoạch tuần 9 và `README.md` mục "Triển khai". Ca TC524–TC530 giữ mã, nội dung sửa theo Heroku. **Q1 chốt 2026-12-10 (quyết định tuần 9, D146):** bước này tính vào tuần 9; kết quả ghi ở README kiểm thử tuần 8. **Tiến độ (2026-12-11):** đã deploy lên Heroku ngày 2026-12-10. TC524, TC525, TC526, TC527, TC530 đạt. TC528 đạt ngày 2026-12-11 (Claude kiểm chứng chỉ bằng lệnh, D147). TC529 mới đo từ mạng của máy dev; còn chờ người dùng chuyển sang mạng khác.

- **Tạo máy (D133):**
  - EC2 `t3.small`, Ubuntu Server LTS bản x86, vùng `ap-southeast-2` (Sydney, vùng gói Free gán cho tài khoản), ổ gp3 20 GiB;
  - đăng nhập bằng key pair ED25519, người dùng `ubuntu`, không dùng mật khẩu;
  - Security Group chỉ mở cổng 22, 80, 443;
  - gắn Elastic IP; tên miền con DuckDNS trỏ về Elastic IP;
  - không tạo AWS Budget (gói Free không tính tiền); theo dõi credit ở trang Billing.
- **Trên máy ảo:**
  1. Thêm swap 2 GB, cài Docker, clone repo.
  2. Tạo `.env.prod` thật: `JWT_SECRET` sinh mới, `ADMIN_PASSWORD` mạnh, App Password của Gmail, `FRONTEND_URL=https://<tên miền>`, `SITE_ADDRESS`, `ALLOWED_EMAIL_DOMAINS` có đuôi email trường thật.
  3. Chạy `docker compose -f docker-compose.prod.yml up -d --build`. Nếu build trên máy ảo bị hết RAM thì build image trên máy dev rồi chuyển sang bằng `docker save`, `ssh`, `docker load`.
- **Dự phòng (Q1, D133):** đến hết 10/12 mà chưa chạy được trên EC2 thì chạy bản prod trên laptop, rồi chạy `cloudflared tunnel --url http://localhost:80`. Địa chỉ đổi mỗi lần chạy, nên mỗi lần phải sửa `FRONTEND_URL` theo.
- **Ca (nhóm E, smoke test thủ công; TC524–TC530):**
  1. TC524: đăng ký bằng email trường thật; thư đến nơi (ghi lại có rơi vào spam không); link xác thực mở đúng trang.
  2. TC525: đăng nhập; khai hồ sơ và kỹ năng; bấm F5 ở các đường dẫn sâu.
  3. TC526: hai tài khoản gửi và nhận yêu cầu.
  4. TC527: admin đăng nhập vào A01.
  5. TC528: chứng chỉ HTTPS hợp lệ.
  6. TC529: từ máy ngoài không vào được cổng 5432 và 8080.
  7. TC530: `datctype` của DB máy chủ trùng với máy dev (`SELECT datctype FROM pg_database WHERE datname = current_database()`; PostgreSQL 16 trở đi không còn `SHOW lc_ctype`, D119).
- Ghi cách deploy từng bước vào `README.md`, để tuần 9 làm NFR-07.
- **Commit:** `docs: add deployment guide`.

### Bước 3 – Quét phân quyền và riêng tư (07/12; NFR-01, NFR-02)

**Trạng thái:** **Xong ngày 2026-12-05.** TC501–TC511 xanh ngay lần chạy đầu (`PermissionMatrixTest` 368 lượt, `PrivacySweepTest` 4); TC512 đạt (log SQL ở README kiểm thử). Bốn lần làm hỏng code đều làm test đỏ, ghi ở README kiểm thử. Cả bộ test xanh: 55 lớp, 931 test (chạy theo nhóm lớp vì máy dev thiếu RAM khi chạy một lượt). Khác kế hoạch: `PermissionWorld` ghi tài khoản và hồ sơ bằng SQL, lấy vé từ `JwtTokenService` thay vì gọi API (dữ liệu giống `ExchangeTestData`; yêu cầu, phiên, báo cáo vẫn dựng qua API), để `PermissionMatrixTest` còn khoảng 80 giây thay vì 166 giây. `CatalogSnapshots` (file mới) mở `CatalogSnapshot` cho package `common`, vì D117 không cho sửa file test cũ.

- **Tạo** trong `backend/src/test/java/com/skillexchange/common/`:
  - `PermissionMatrixTest`: `@ParameterizedTest` chạy trên bảng endpoint × {khách, `PENDING_VERIFICATION`, `LOCKED`, chủ sở hữu, sinh viên khác, `ADMIN`} → mã HTTP mong đợi. Thêm một test đọc mọi endpoint từ `RequestMappingHandlerMapping` của Spring rồi so với bảng: endpoint nào không có trong bảng thì đỏ.
  - `PrivacySweepTest`: dữ liệu mẫu có giá trị dễ nhận ra (số điện thoại, liên hệ, email trường, địa điểm/link). Người thứ ba, và người nhận khi yêu cầu còn `PENDING`, gọi mọi API GET họ được phép gọi. Body JSON thô không được chứa các chuỗi đó. Admin chỉ thấy chúng ở `GET /api/admin/reports/{id}` (D108).
- **Làm hỏng code:**
  - bỏ một quy tắc trong `SecurityConfig` → `PermissionMatrixTest` đỏ;
  - cho `AccountStatusFilter` bỏ qua `LOCKED` → `PermissionMatrixTest` đỏ;
  - thêm `phone` vào DTO hồ sơ công khai → `PrivacySweepTest` đỏ.
- **D113, phần backend:** hàng đợi `GET /api/admin/reports` thôi đọc liên hệ và địa điểm/link, bằng cách tách phần SELECT như `findRowsOf` của tuần 7. Response không đổi, nên kiểm bằng log SQL và các test A02 cũ vẫn xanh.
- **Ca:** nhóm A (TC501–TC507), nhóm B (TC508–TC512). Bảng endpoint × người gọi ở mục 5.1 của quyết định tuần 8.
- **Commit:** `test: add permission and privacy sweeps`; `fix(admin): stop reading contact columns in report queue`.

### Bước 4 – Kịch bản xuyên tuần (08/12)

**Trạng thái:** **Xong ngày 2026-12-05.** `scenario/ScenarioTest`: TC513–TC516 xanh. Lần chạy đầu TC514 đỏ ở bước mở khóa (`PENDING_VERIFICATION` thay `ACTIVE`): code đúng theo R06, nhưng `TestAccounts.activeStudent` không đặt `email_verified_at`. Người dùng chốt ⚠9 của ca: tài khoản `ACTIVE` của dữ liệu mẫu coi như đã xác thực email; TC514 đặt cột này cho An và Bình, assert giữ nguyên. Làm hỏng `MatchingDataRepository` (bỏ đọc `reviews`) → TC513 đỏ, ghi ở README kiểm thử.

- **Tạo** `backend/src/test/java/com/skillexchange/scenario/ScenarioTest`. Mỗi kịch bản là một test dài, dựng dữ liệu qua API, giả giờ bằng `MutableClock`:

  | Mã | Kịch bản |
  | --- | --- |
  | K1 | Hai sinh viên mới khai kỹ năng, thấy nhau ở `/matches`, gửi và chấp nhận yêu cầu, hoàn thành phiên, đánh giá. Kiểm Reputation trong `/matches` đổi đúng công thức |
  | K2 | Admin khóa B khi B đang có phiên. B biến mất khỏi gợi ý và tìm kiếm; token của B nhận 403; A vẫn xem được chi tiết phiên |
  | K3 | Có báo cáo sự cố; admin chốt `CANCELLED` sau khi phiên đã bắt đầu. CompletionRate của cả hai bên tính phiên vào mẫu số (D115) |
  | K4 | Admin ẩn một kỹ năng. Người đang giữ kỹ năng đó vẫn được ghép; người khác không chọn mới được |

- **Làm hỏng code:** cho `MatchingDataRepository` bỏ đọc `reviews` → K1 đỏ.
- **Ca:** nhóm C, TC513–TC516 (K1–K4; dữ liệu, các bước và số mong đợi chốt trong ca).
- **Commit:** `test: add cross-feature scenarios`.

### Bước 5 – NFR-03 đo end-to-end (08–09/12; D61, Q6)

**Trạng thái:** **Xong ngày 2026-12-05.** TC517–TC520 xanh; ba lần làm hỏng code đều làm test đỏ (README kiểm thử). TC521: lượt đo `thuc_nghiem/ket_qua/2026-12-05_nfr03_e2e/`, trung bình 29.253 ms, p95 43.133 ms, đạt NFR-03. Số ở `docs/ket_qua.md` bảng 15.

- **Tạo** trong `backend/src/test/java/com/skillexchange/perf/`. Đặt ở thư mục test để công cụ không vào file jar của ứng dụng, và module `evaluation` vẫn không chạm DB hay mạng (D71).
  - `PerfSeedWriter`: gọi `SyntheticDataGenerator.generate(1000, 3, nhiễu mặc định)`, ghi ra file SQL nạp 1.000 sinh viên `ACTIVE` với giá trị tự khai. Kỹ năng ánh xạ theo **tên**, vì mã kỹ năng của `evaluation.SkillCatalog` không khớp id trong DB. Mọi người dùng chung một mật khẩu, chỉ dùng cho DB đo.
  - `PerfMain`:
    1. Đăng nhập từng người (không tính giờ).
    2. Một lượt làm nóng `GET /api/matches` trên mọi người (không ghi).
    3. Đo từng người bằng `System.nanoTime()` quanh lời gọi HTTP (`java.net.http.HttpClient`, đơn luồng).
    4. Ghi trung bình và p95, với p95 theo thứ hạng gần nhất, cùng định nghĩa với `ExperimentRunner.p95Ms` (D61).
    5. Ghi vào thư mục mới `thuc_nghiem/ket_qua/<ngày>_nfr03_e2e/`. Thư mục đã có thì dừng (D72).
  - Unit test cho hai phần:
    - `PerfSeedWriter`: cùng seed cho ra cùng file SQL (NFR-06); đúng 1.000 người; mọi tên kỹ năng đều có trong `V2__seed_skills.sql`;
    - hàm p95: so với ví dụ tính tay.
- **Chạy:**
  1. Tạo DB `skillexchange_perf` một lần (như D39), nạp file SQL.
  2. Chạy backend thật với `POSTGRES_DB=skillexchange_perf` (biến môi trường được ưu tiên hơn `.env`).
  3. Chạy `PerfMain`.
- **Ghi kết quả:**
  - README của thư mục kết quả ghi lệnh đã chạy, seed, commit, CPU, RAM, phiên bản Java và PostgreSQL;
  - đưa số vào `docs/ket_qua.md`, đặt cạnh số đo trong bộ nhớ của D61 (seed 3: trung bình 1.258 ms).
- **Lệnh đo** (D127): `GET /api/matches?type=TWO_WAY&limit=5`.
- **Ca:** nhóm D, TC517–TC521.
- **Commit:** `test(perf): add end-to-end matches latency tool`; `docs: add NFR-03 end-to-end results`.

### Bước 6 – NFR-08 trên URL thật (09/12)

**Trạng thái (2026-12-07):** chưa làm, chờ URL thật của Bước 2. **Gác lại (2026-12-09)** cùng Bước 2 (quyết định tuần 9, D136); phạm vi chốt ở Q3 của `docs/tuan_9/ke_hoach_tuan_9.md` (Bước 2 ở đó). **Chốt 2026-12-10:** tính vào tuần 9 (quyết định tuần 9, D146); phạm vi, người kiểm và dữ liệu theo D147: Chrome (Claude kiểm) đủ 52 ô, Firefox và Edge mỗi trình duyệt 13 ô (sửa 2026-12-11; bản đầu: Firefox đủ 52 ô); chạy `kiem_thu/du_lieu_nfr08.sql` trước lượt Chrome và một lần trước hai lượt Firefox, Edge; xong thì xóa sạch DB Heroku và nạp lại dữ liệu demo (TC649 của tuần 9). **Tiến độ (2026-12-11):** Chrome 52/52 ô đạt (TC531). Tìm ra một lỗi hiển thị (ô giờ ở S07 360 px), đã sửa ở `677f247`; TC650 của tuần 9 đạt. TC534 đạt ngày 2026-12-11 (trung vị 1.870 s; Claude đo, D147). Còn lại: Edge 13 ô (TC532; Claude làm qua extension trên Edge, người dùng đăng nhập) và Firefox 13 ô (TC533, người dùng làm).

- **Kiểm** trên Chrome, Edge, Firefox; ở 1280 px và 360 px; chế độ sáng và tối; đủ 13 màn hình (S01–S10, A01–A03).
- Ảnh lưu vào `docs/tuan_8/kiem_thu/anh/`, tên file bắt đầu bằng mã ca.
- Ghi thời gian tải trang đầu, đo bằng tab Network (Q8; cách đo ở D128).
- **Ca:** TC531–TC533 (ba trình duyệt), TC534 (tải trang đầu).
- **Commit:** `docs: add week-8 browser checks`.

### Bước 7 – Điểm nhỏ giao diện còn từ D113 (09/12, dừng khi hết ngày 09/12)

**Trạng thái:** **code xong ngày 2026-12-07**, đủ 6 mục của D129 (8 ca), mỗi ca một commit từ `477e5f1` tới `aace3ac`. Sau mỗi commit, `npm run build` và `npm run lint` đều không lỗi. TC541, TC542 đạt (grep). Lúc chạy TC542 tìm ra thêm chữ ẩn tiếng Anh ở menu trên điện thoại (nút "Close" của `Sheet`; tiêu đề "Sidebar" mà trình đọc màn hình đọc ra), sửa ở `ec49c56`. **Kiểm tay ngày 2026-12-07** trên Chrome: TC535–TC539 đạt. Lượt đầu TC540 không đạt vì form lọc của S10 vỡ khi chọn kỹ năng tên dài. Lúc kiểm tìm thêm hai lỗi: bấm tab ở S08 ghi hai mục lịch sử; danh sách của ô chọn kỹ năng cắt từ dài. Ba lỗi chốt cách sửa ở mục "Chốt thêm" dưới đây, viết thêm TC543, TC544, rồi sửa ở `681bf1d`, `ccf4c4a`, `838d5d0`. Chạy lại TC537 (a), TC540, TC543, TC544: đều đạt. **Bước 7 xong**, chi tiết ở README kiểm thử tuần 8, mục "Kiểm thủ công". Không còn điểm nào phải ghi vào hạn chế theo Q9.

- Làm theo thứ tự:
  1. S04, S07, S08, A01 (chi tiết ở README kiểm thử tuần 6, mục "Giới hạn");
  2. `PageSkeleton`;
  3. phím Ctrl+B của `Sidebar`;
  4. `whitespace-nowrap` của `Badge`;
  5. biến `--chart-*`;
  6. nút "Close" của `DialogFooter`.
- Hết ngày 09/12 mà còn điểm nào thì ghi vào phần hạn chế (Q9).
- **Chốt ở bước này** (2026-12-07, trước khi code; D129). Mỗi điểm một cách sửa, theo kết quả mong đợi của ca:

  | Ca | Điểm | Cách sửa |
  | --- | --- | --- |
  | TC535 | S04 hai combobox trùng tên; A01 các nút "Đổi tên nhóm" trùng tên | S04: `ariaLabel` của ô chọn ghép tiêu đề thẻ, thành "Chọn kỹ năng để thêm vào: Kỹ năng tôi có thể dạy" và "… Kỹ năng tôi muốn học". A01: nút có `aria-label` "Đổi tên nhóm <tên nhóm>", như các nút "Sửa <tên kỹ năng>" đã có. Chữ hiện trên nút giữ nguyên, nằm ở đầu tên trợ năng |
  | TC536 | S07 đọc `?type` một lần | `key` của form gồm cả người nhận và `?type`: địa chỉ đổi `?type` (kể cả Back, Forward) thì React tạo lại form với loại theo địa chỉ, như khi đổi người nhận. Ô đã nhập bị xóa, như khi đổi người nhận |
  | TC537 | S08: thông báo của tab cũ; một `busyId` cho cả danh sách; "Bạn học/Bạn dạy" tính lại | (a) Thông báo ghi kèm tab đã bấm và chỉ hiện ở tab đó; `box` đổi bằng mọi cách thì xóa thông báo ngay lúc vẽ (lưu `box` trước đó trong state, cách React khuyên cho "đổi state theo prop"; không dùng `useEffect` vì luật `set-state-in-effect`). (b) `busyId` thành tập id đang chạy: thẻ nào xong thì chỉ bỏ id của thẻ đó. (c) Dùng `viewerSkills` của `sessionView.ts`, như S09 |
  | TC538 | `PageSkeleton`: `aria-label` trên `div` không có `role` | Thêm `role="status"`, giữ `aria-busy` và `aria-label` |
  | TC539 | Ctrl+B ẩn thanh bên từ 768 px mà không có nút mở lại | Bỏ phím tắt Ctrl+B trong `ui/sidebar.tsx`. Không hiện nút mở menu ở màn rộng: giữ bố cục tuần 6 (thanh bên luôn hiện từ 768 px), và phím tắt này là mặc định của CLI, không có trong thiết kế |
  | TC540 | `Badge` có `whitespace-nowrap`, tên kỹ năng dài ở S10 bị cắt | Chỉ sửa badge tên kỹ năng ở S10, chỗ duy nhất `Badge` chứa chữ do người dùng nhập: thêm `h-auto whitespace-normal wrap-anywhere`. Badge trạng thái chữ ngắn, giữ một dòng |
  | TC541 | Biến `--chart-*` màu xám do CLI sinh, không dùng | Xóa 5 biến `--chart-*` và 5 dòng `--color-chart-*` trong `index.css` |
  | TC542 | Nút "Close" của `DialogFooter` | Đổi chữ thành "Đóng" |
- **Chốt thêm** (2026-12-07, sau khi kiểm tay TC535–TC540, trước khi sửa). Ba lỗi tìm ra lúc kiểm, chi tiết ở README kiểm thử tuần 8; người dùng chọn sửa cả ba, lỗi 1 theo cách (a):

  | Ca | Lỗi | Cách sửa |
  | --- | --- | --- |
  | TC543 | 1. S08: bấm tab ghi hai mục lịch sử (Radix gọi `onValueChange` ở cả `onFocus` lẫn `onMouseDown`) | (a) `Tabs` của S08 đặt `activationMode="manual"`: focus không đổi tab, chỉ bấm chuột hoặc Enter/Space mới đổi, mỗi lần một mục lịch sử. Mũi tên chỉ chuyển focus; mẫu tab của WAI-ARIA cho phép cả hai cách. Không chọn (b) đổi tab bằng `replace`, vì khi đó Back rời hẳn S08, mất cách về tab trước mà TC537 đã kiểm. Trang đăng nhập và S05 giữ tab trong `useState` nên không đổi |
  | TC544 | 2. S10: chọn tên kỹ năng dài làm vỡ form lọc | Form dùng `grid-cols-1` dưới 640 px và `sm:grid-cols-[minmax(0,1fr)_minmax(0,1fr)_auto]` từ 640 px. Cột có mức tối thiểu 0 nên không nới theo nội dung; tên dài cắt bằng "…" như ở S04 |
  | TC544 | 3. Danh sách của ô chọn kỹ năng cắt từ dài | Thêm `wrap-anywhere` cho tên kỹ năng trong dòng chọn của `SkillCombobox`, như badge kết quả S10 (TC540). Không sửa `ui/command.tsx`: `SkillCombobox` là chỗ duy nhất dùng `CommandItem` |
- **Ca:** TC535–TC544.
- **Commit:** `fix(ui): ...`, mỗi điểm một commit.

## 3. Đối chiếu ca kiểm thử

Ca ở `docs/tuan_8/kiem_thu/ca_kiem_thu.md`, viết ngày 2026-12-04 sau khi chốt D116–D132.

| Bước | Ca | Loại | Quyết định |
| --- | --- | --- | --- |
| 0 | – (tài liệu) | – | D116, D117, D131 |
| 1 | TC522, TC523 | Lệnh; thủ công | D120, D121, D122 |
| 2 | TC524–TC530 | Thủ công; lệnh | D118, D119, D120, D121, D122 |
| 3 | TC501–TC511 | Tích hợp | D123, D124 |
| 3 | TC512 | Thủ công (log SQL) | D125 |
| 4 | TC513–TC516 | Tích hợp | D126 |
| 5 | TC517–TC520 | Unit | D127 |
| 5 | TC521 | Thủ công (lượt đo) | D127 |
| 6 | TC531–TC534 | Thủ công | D128 |
| 7 | TC535–TC544 | Thủ công | D129 |

Không có ca: D130 (giữ là hạn chế), D132 (hạn chế ghi vào báo cáo). Ca có ⚠ ở cuối file ca kiểm thử đã được chốt vào quyết định, trừ ⚠6 chốt ở Bước 1.

## 4. Sau bước 7 – Kiểm tra cả tuần (10/12)

**Trạng thái:** lượt đầu chạy ngày 2026-12-07 cho mọi phần không cần máy chủ:
- 948/948 test xanh;
- build và lint đạt;
- các phép `git diff` đều rỗng;
- README kiểm thử có kết quả, truy vết, đối chiếu D116–D132 và giới hạn; có thêm `ket_qua.txt`;
- `Bao_cao_tuan_8.md` chốt và nộp ngày 07/12. Nó ghi TC523 (Bước 1) đã đạt; Bước 2 và Bước 6 là chưa làm, ở mục 6 của báo cáo. Phần kiểm tay của Bước 7 đã xong.

Xong Bước 1, Bước 2 và Bước 6 thì cập nhật README kiểm thử. Báo cáo tuần 8 đã nộp nên không sửa lại; kết quả ghi vào báo cáo tuần 9.

- Chạy `.\mvnw.cmd test` toàn bộ, `npm run build`, `npm run lint`. `git diff --diff-filter=M 09913ee HEAD -- backend/src/test` phải rỗng. So số test với mốc của Bước 0.
- Đối chiếu: D116 trở đi → file đã làm; TC → tên test hoặc ảnh.
- `docs/tuan_8/kiem_thu/README.md`: cách chạy lại, ma trận truy vết, bảng làm hỏng code, giới hạn. Thêm `ket_qua.txt`.
- `docs/tuan_8/Bao_cao_tuan_8.md`: giải thích phần đổi so với mục "Kế hoạch tuần 8" của báo cáo tuần 7 (bỏ FR-12, FR-13, FR-23 và khảo sát; thêm deploy).
- **Commit:** `docs: add week-8 test report`.
