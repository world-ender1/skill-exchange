# Skill Exchange

Nền tảng ghép cặp trao đổi kỹ năng giữa sinh viên: mỗi người khai báo kỹ năng có thể dạy, kỹ năng muốn học, lịch rảnh và hình thức học; hệ thống gợi ý người phù hợp (hai chiều hoặc học một chiều). Đồ án cá nhân 9 tuần.

## Công nghệ

- **Backend:** Java 21, Spring Boot 4.1 (Web MVC, Security + JWT, Data JPA, Mail), Flyway, PostgreSQL 17
- **Frontend:** React 19, TypeScript, Vite, React Router, Tailwind CSS, shadcn/ui
- **Môi trường dev:** Docker Compose (PostgreSQL, Mailpit để bắt thư)
- **Bản deploy:** Heroku: một image (Spring Boot trả cả trang React), Heroku Postgres 17
- **Bản prod trên máy:** Docker Compose (PostgreSQL, backend, Caddy trả trang React); dùng để chạy thử và làm dự phòng

## Tiến độ

| Tuần | Nội dung | Trạng thái |
| --- | --- | --- |
| 1–2 | Phân tích yêu cầu, thiết kế CSDL / API | Xong |
| 3 | Đăng ký bằng email trường, xác thực email, đăng nhập JWT, hồ sơ, lịch rảnh, kỹ năng (màn hình S01–S04) | Xong |
| 4 | Thuật toán matching, tìm kiếm, hồ sơ công khai | Xong |
| 5 | Thực nghiệm đánh giá thuật toán, quản trị danh mục kỹ năng (A01) | Xong |
| 6 | Giao diện Tailwind CSS + shadcn/ui; yêu cầu trao đổi, phiên, báo cáo sự cố | Xong |
| 7 | Đánh giá sau phiên, quản trị viên xử lý báo cáo sự cố, khóa / mở khóa tài khoản | Xong |
| 8 | Kiểm thử phân quyền và riêng tư, kịch bản xuyên tuần, đo NFR-03 end-to-end, đóng gói | Xong; deploy, smoke test và kiểm trên trình duyệt chuyển sang tuần 9 |
| 9 | Deploy lên Heroku, smoke test, kiểm giao diện trên trình duyệt (NFR-08); dựng lại từ repo sạch theo README này (NFR-07); dữ liệu và kịch bản demo; báo cáo tổng | Xong (13/12/2026): NFR-07, dữ liệu demo, NFR-08 (Chrome 52 ô; Edge, Firefox 13 ô mỗi trình duyệt), kiểm thử cuối; CSDL Heroku đã nạp lại dữ liệu demo sạch. Còn tập demo |

## Chạy trên máy

Yêu cầu: Java 21, Node.js 24, Docker Desktop. Giá trị mẫu trong `.env.example` chạy được ngay trên máy dev.

```powershell
# Windows (PowerShell), từ thư mục gốc
copy .env.example .env
docker compose up -d                        # PostgreSQL + Mailpit (http://localhost:8025)
cd backend; .\mvnw.cmd spring-boot:run      # API: http://localhost:8080 (lần đầu tải thư viện, mất vài phút)
cd frontend; npm install; npm run dev       # Giao diện: http://localhost:5173 (mở terminal khác)
```

```bash
# macOS / Linux
cp .env.example .env
docker compose up -d
cd backend && ./mvnw spring-boot:run
cd frontend && npm install && npm run dev
```

**Dùng thử:**
- Đăng ký bằng email có đuôi `@student.example.edu.vn`. Đuôi email trường đặt bằng biến `ALLOWED_EMAIL_DOMAINS`; không đặt thì dùng đuôi mẫu này. Thư xác thực không gửi ra ngoài mà nằm ở Mailpit: http://localhost:8025, bấm link trong thư để kích hoạt tài khoản.
- Tài khoản quản trị tạo sẵn lúc khởi động: `ADMIN_EMAIL` / `ADMIN_PASSWORD` trong `.env` (mẫu: `admin@student.example.edu.vn` / `change-me`).

## Kiểm thử

```powershell
docker compose exec db createdb -U skillexchange skillexchange_test   # tạo DB test một lần
cd backend; .\mvnw.cmd test                                           # 953 test (macOS/Linux: ./mvnw test)
cd ..\frontend; npm run build; npm run lint                          # sau dòng trên đang ở backend
```

Ca kiểm thử, cách chạy riêng từng nhóm test và kết quả từng tuần: `docs/tuan_<n>/kiem_thu/`.

## Dữ liệu demo

`demo/du_lieu_demo.sql` tạo 6 sinh viên đã xác thực, có hồ sơ, lịch rảnh và kỹ năng. Đăng nhập bằng `demo.an@student.example.edu.vn` sẽ thấy ngay gợi ý hai chiều (một người khớp thẳng, một người qua kỹ năng liên quan), gợi ý một chiều, và hai người bị loại vì lệch lịch hoặc khác hình thức học. Danh sách và điểm mong đợi: `docs/tuan_9/Quyet_dinh_tuan_9.md`, mục 3.1.

- Email: `demo.an`, `demo.binh`, `demo.chi`, `demo.dung`, `demo.giang`, `demo.ha`, cùng đuôi `@student.example.edu.vn`. Mật khẩu chung: `demo12345`.
- File nằm ngoài Flyway. Nạp tay một lần, sau khi backend đã chạy lần đầu (Flyway đã tạo bảng). File chạy trong một transaction: thiếu biến, bản băm sai dạng hoặc nạp lần hai (trùng email) thì báo lỗi và DB không đổi.

```powershell
# Máy dev (PowerShell, thư mục gốc). Bản băm của "demo12345" đặt trong nháy đơn: trong nháy kép PowerShell đọc $ thành biến.
docker compose cp demo/du_lieu_demo.sql db:/tmp/du_lieu_demo.sql
docker compose exec -T db psql -U skillexchange -d skillexchange -v mat_khau_bam='$2a$10$PTDkwtqZxQC5EM1.FtW5t.Bxr7EgaKTDl6Ss9Oc/WfLmhD7u6x3N.' -f /tmp/du_lieu_demo.sql
```

Bản prod trên máy: thêm `-f docker-compose.prod.yml` sau `docker compose`, đổi `-U`, `-d` theo `POSTGRES_USER`, `POSTGRES_DB` của `.env.prod`.

Trên Heroku (D145): dùng một mật khẩu khác `demo12345` và không ghi nó vào repo. Sinh bản băm BCrypt cho mật khẩu đó bằng pgcrypto của container DB trên máy dev; extension chỉ tạo trong transaction rồi hủy nên DB không đổi (mật khẩu không chứa dấu nháy đơn). DB của Heroku nhận kết nối từ Internet (phải đúng mật khẩu và có TLS), nhưng mạng của máy dev không tới được cổng 5432 của nó, nên nạp bằng `heroku run:detached`: Heroku bật một dyno tạm từ image của app (có sẵn `psql` và file `/app/demo/du_lieu_demo.sql`), chạy lệnh rồi tự tắt, tính tiền theo giây. Kết quả nằm trong log của dyno tạm.

```powershell
docker compose exec -T db psql -U skillexchange -d skillexchange -qtA -c "BEGIN" -c "CREATE EXTENSION IF NOT EXISTS pgcrypto" -c "SELECT crypt('<mật khẩu>', gen_salt('bf', 10))" -c "ROLLBACK"
heroku run:detached --size=basic -a skill-exchange-app 'psql $DATABASE_URL -v mat_khau_bam=''<bản băm>'' -f /app/demo/du_lieu_demo.sql'
# Lệnh trên in tên dyno tạm, ví dụ run.1234. Đợi khoảng 20 giây rồi xem log; đạt khi có COMMIT và "Process exited with status 0".
heroku logs -n 50 --dyno run.1234 -a skill-exchange-app
```

Cách viết lệnh cho dyno tạm (D145): Heroku tự thay `$DATABASE_URL`, tách từ theo nháy đơn rồi chạy thẳng `psql`, không qua shell. Vì vậy mỗi lần chỉ một lệnh (không `;`, `&&`, `||`). Cả lệnh là **một** chuỗi trong nháy đơn của PowerShell, nháy đơn bên trong viết thành hai nháy đơn (`''`); không dùng nháy kép, vì PowerShell 5.1 làm mất nháy kép khi truyền cho chương trình ngoài. Lệnh SQL khác trên DB Heroku chạy cùng cách, ví dụ `heroku run:detached --size=basic -a skill-exchange-app 'psql $DATABASE_URL -tAc ''SELECT count(*) FROM users'''`. Không dùng `heroku run` (có gắn terminal): nó nối qua một máy trung gian mà mạng của máy dev không tới được.

## Triển khai

Bản deploy chạy trên **Heroku** (quyết định tuần 9, D142–D145): một dyno `web` loại Basic chạy một image gồm backend Spring Boot và trang React đã build (Spring trả luôn trang); DB là add-on Heroku Postgres 17. Mỗi lần `git push heroku main`, Heroku build image theo `heroku.yml` và `Dockerfile.heroku` ở thư mục gốc, trên máy của Heroku. Chi phí tối đa khoảng 12 USD/tháng (dyno Basic 7 USD, Postgres Essential-0 5 USD), tính theo giờ; tài khoản Heroku phải gắn thẻ.

Bản prod trên máy (`docker-compose.prod.yml`: PostgreSQL, backend, Caddy) dùng để chạy thử với cấu hình prod và làm phương án dự phòng (cuối mục này).

### 1. Cài Heroku CLI và đăng nhập

```powershell
winget install --id Heroku.HerokuCLI -e
heroku --version     # báo không có lệnh: mở cửa sổ PowerShell mới; vẫn không có thì thêm C:\Program Files\heroku\bin vào PATH của tài khoản
heroku login         # bấm một phím, đăng nhập trên trình duyệt
```

### 2. Tạo app và DB (một lần)

```powershell
git clone https://github.com/world-ender1/skill-exchange.git
cd skill-exchange
heroku create skill-exchange-app --stack container --region us # thêm git remote "heroku"; tên đã có người dùng thì chọn tên khác
heroku addons:create heroku-postgresql:essential-0 -a skill-exchange-app --wait -- --version 17
heroku pg:info -a skill-exchange-app          # dòng "PG Version" phải là 17.x
heroku apps:info -a skill-exchange-app        # dòng "Web URL" là địa chỉ trang
```

App của dự án tên `skill-exchange-app` (tên `skill-exchange` đã có người dùng), địa chỉ https://skill-exchange-app-0923e9022afc.herokuapp.com. Các lệnh dưới đây ghi `-a skill-exchange-app`; dựng app mới với tên khác thì thay theo.

### 3. Đặt biến (config var)

Trên Heroku không có file `.env.prod`; biến đặt bằng `heroku config:set`. Giá trị lấy như `.env.prod` của bản prod trên máy, trừ `JWT_SECRET` (sinh mới) và `FRONTEND_URL`.

| Biến | Giá trị |
| --- | --- |
| `JWT_SECRET` | Sinh mới, ít nhất 32 byte (lệnh bên dưới) |
| `ADMIN_EMAIL`, `ADMIN_PASSWORD` | Tài khoản admin đầu tiên; mật khẩu 8–72 ký tự, khác máy dev |
| `MAIL_HOST`, `MAIL_PORT` | `smtp.gmail.com`, `587` |
| `MAIL_USERNAME`, `MAIL_PASSWORD` | Địa chỉ Gmail riêng của dự án; App Password 16 ký tự (cần bật xác minh 2 bước) |
| `MAIL_SMTP_AUTH`, `MAIL_SMTP_STARTTLS` | `true`, `true` |
| `MAIL_FROM` | Trùng `MAIL_USERNAME` |
| `ALLOWED_EMAIL_DOMAINS` | Đuôi email trường thật, không có `@`; nhiều đuôi thì cách nhau bởi dấu phẩy |
| `FRONTEND_URL` | "Web URL" ở bước 2, bỏ dấu `/` ở cuối (link trong thư xác thực) |

Không đặt `DATABASE_URL`, `PORT`: Heroku tự đặt, và `heroku-start.sh` đổi `DATABASE_URL` thành cấu hình DB của Spring mỗi lần dyno khởi động. Không đặt `POSTGRES_*`, `SITE_ADDRESS`.

```powershell
# Sinh JWT_SECRET: 48 byte ngẫu nhiên, mã base64
$b = New-Object byte[] 48; [Security.Cryptography.RandomNumberGenerator]::Create().GetBytes($b); [Convert]::ToBase64String($b)
# Giá trị có dấu cách thì đặt trong nháy đơn
heroku config:set -a skill-exchange-app JWT_SECRET=<chuỗi vừa sinh> ADMIN_EMAIL=<...> ADMIN_PASSWORD=<...> MAIL_HOST=smtp.gmail.com MAIL_PORT=587 MAIL_USERNAME=<...> MAIL_PASSWORD=<...> MAIL_SMTP_AUTH=true MAIL_SMTP_STARTTLS=true MAIL_FROM=<...> ALLOWED_EMAIL_DOMAINS=<...> FRONTEND_URL=<Web URL, bỏ / cuối>
heroku config -a skill-exchange-app           # xem lại (lệnh này in cả mật khẩu)
```

### 4. Deploy

```powershell
git push heroku main                         # Heroku build image (vài phút) rồi chạy
heroku ps:scale web=1:basic -a skill-exchange-app   # một dyno web loại Basic (luôn bật)
heroku ps -a skill-exchange-app                  # "web.1: up"
heroku logs --tail -a skill-exchange-app         # chờ "Started BackendApplication"; Ctrl+C để thoát
```

Mở "Web URL". Lần đầu, Flyway tạo bảng và danh mục kỹ năng, `AdminInitializer` tạo tài khoản admin. DB bắt đầu rỗng; không chép dữ liệu của máy dev.

Deploy từ một thư mục khác (ví dụ repo đang làm việc): nối thư mục đó với app bằng `heroku git:remote -a skill-exchange-app` rồi `git push heroku main`.

### 5. Cập nhật và kiểm tra

```powershell
git push heroku main                                       # mã mới: build lại, Flyway chạy migration mới nếu có
heroku config:set -a skill-exchange-app <TÊN_BIẾN>=<giá trị>    # đổi biến: dyno tự khởi động lại
heroku releases -a skill-exchange-app                           # lịch sử deploy, kèm commit đã build
```

Sau lần deploy đầu và sau mỗi lần cập nhật, chạy smoke test TC524–TC530 (`docs/tuan_8/kiem_thu/ca_kiem_thu.md`, nhóm E) và TC645–TC647 (`docs/tuan_9/kiem_thu/ca_kiem_thu.md`, nhóm E): đăng ký bằng email trường thật và nhận thư, F5 ở các đường dẫn sâu, gửi và chấp nhận yêu cầu, admin vào A01–A03, chứng chỉ HTTPS hợp lệ và `http://` chuyển sang `https://`, locale của DB, không có lỗi R10/R14 trong log.

**Dừng tính tiền:** `heroku ps:scale web=0 -a skill-exchange-app` dừng dyno (trang không mở được nữa). DB vẫn tính tiền tới khi xóa add-on hoặc xóa app (`heroku apps:destroy -a skill-exchange-app`, **xóa hết dữ liệu**).

### Bản prod trên máy (docker compose)

Ba container trong `docker-compose.prod.yml`: `db` (PostgreSQL 17), `backend` (Spring Boot) và `web` (Caddy: trả trang React, chuyển `/api` sang backend). Chỉ `web` mở cổng 80 và 443. Mọi cấu hình đọc từ `.env.prod` ở thư mục gốc; file compose không đọc `.env` của máy dev. Lý do của từng lựa chọn: quyết định tuần 8, D118–D122. Dùng để chạy thử cấu hình prod (kể cả gửi thư thật qua Gmail, ca TC523) và làm phương án dự phòng.

Chép `.env.example` thành `.env.prod` rồi sửa các biến dưới đây. **Không commit `.env.prod`** (`.gitignore` đã chặn).

| Biến | Giá trị |
| --- | --- |
| `POSTGRES_PASSWORD` | Mật khẩu mới, mạnh. Chỉ có tác dụng ở lần chạy đầu, khi volume DB còn rỗng |
| `JWT_SECRET` | Sinh mới, ít nhất 32 byte |
| `ADMIN_EMAIL`, `ADMIN_PASSWORD`, `MAIL_*`, `ALLOWED_EMAIL_DOMAINS` | Như bảng ở bước 3 |
| `FRONTEND_URL` | `http://localhost` (link trong thư xác thực) |
| `SITE_ADDRESS` | `:80` (Caddy chỉ chạy HTTP) |

```powershell
# Tắt backend dev (Ctrl+C ở cửa sổ đang chạy spring-boot:run) và compose dev
docker compose down
docker compose -f docker-compose.prod.yml up -d --build      # mở http://localhost
# Xong thì trả lại môi trường dev:
docker compose -f docker-compose.prod.yml down
docker compose up -d
```

Compose prod có tên project riêng (`skillexchange-prod`) nên không đụng container và dữ liệu của compose dev. Dữ liệu nằm trong volume `skillexchange-prod_pgdata`; `down` giữ volume, thêm `-v` thì **xóa hết dữ liệu**.

### Phương án dự phòng: chạy trên laptop, mở ra ngoài bằng Cloudflare Quick Tunnel

Dùng khi bản Heroku chưa chạy được (D142, D133). Địa chỉ trang đổi mỗi lần chạy tunnel, nên ghi vào phần hạn chế.

1. Trong `.env.prod` để `SITE_ADDRESS=:80`; Caddy chạy HTTP, tunnel lo phần HTTPS. Chạy bản prod trên máy như trên.
2. Cài `cloudflared` (`winget install --id Cloudflare.cloudflared`), rồi chạy `cloudflared tunnel --url http://localhost:80`. Lệnh in ra địa chỉ dạng `https://<ngẫu nhiên>.trycloudflare.com`.
3. Đặt `FRONTEND_URL` bằng địa chỉ đó, rồi `docker compose -f docker-compose.prod.yml up -d --force-recreate backend`. Mỗi lần chạy lại tunnel thì lặp lại bước này.

## Tài liệu

- Yêu cầu và thuật toán: `docs/tuan_1/Phan_tich_yeu_cau_Skill_Exchange_Tuan_1.md`
- Thiết kế CSDL, API, màn hình: `docs/tuan_2/Tuan_2_Thiet_ke.md`
- Quyết định triển khai và ca kiểm thử theo tuần: `docs/tuan_<n>/`
- Kết quả thực nghiệm và đo hiệu năng: `docs/ket_qua.md`
