# Skill Exchange

Nền tảng ghép cặp trao đổi kỹ năng giữa sinh viên: mỗi người khai báo kỹ năng có thể dạy, kỹ năng muốn học, lịch rảnh và hình thức học; hệ thống gợi ý người phù hợp (hai chiều hoặc học một chiều). Đồ án cá nhân 9 tuần.

## Công nghệ

- **Backend:** Java 21, Spring Boot 4.1 (Web MVC, Security + JWT, Data JPA, Mail), Flyway, PostgreSQL 17
- **Frontend:** React 19, TypeScript, Vite, React Router, Tailwind CSS, shadcn/ui
- **Môi trường dev:** Docker Compose (PostgreSQL, Mailpit để bắt thư)
- **Bản prod:** Docker Compose (PostgreSQL, backend, Caddy trả trang React và tự lấy chứng chỉ HTTPS)

## Tiến độ

| Tuần | Nội dung | Trạng thái |
| --- | --- | --- |
| 1–2 | Phân tích yêu cầu, thiết kế CSDL / API | Xong |
| 3 | Đăng ký bằng email trường, xác thực email, đăng nhập JWT, hồ sơ, lịch rảnh, kỹ năng (màn hình S01–S04) | Xong |
| 4 | Thuật toán matching, tìm kiếm, hồ sơ công khai | Xong |
| 5 | Thực nghiệm đánh giá thuật toán, quản trị danh mục kỹ năng (A01) | Xong |
| 6 | Giao diện Tailwind CSS + shadcn/ui; yêu cầu trao đổi, phiên, báo cáo sự cố | Xong |
| 7 | Đánh giá sau phiên, quản trị viên xử lý báo cáo sự cố, khóa / mở khóa tài khoản | Xong |
| 8 | Kiểm thử phân quyền và riêng tư, kịch bản xuyên tuần, đo NFR-03 end-to-end, đóng gói và deploy | Đang làm |
| 9 | Dựng lại từ repo sạch theo README này (NFR-07), báo cáo tổng, demo | Chưa làm |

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
cd backend; .\mvnw.cmd test                                           # 948 test (macOS/Linux: ./mvnw test)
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

Bản prod: thêm `-f docker-compose.prod.yml` sau `docker compose`, đổi `-U`, `-d` theo `POSTGRES_USER`, `POSTGRES_DB` của `.env.prod`. Trên máy chủ, dùng một mật khẩu khác `demo12345` và không ghi nó vào repo. Sinh bản băm BCrypt cho mật khẩu đó bằng pgcrypto của container Postgres; extension chỉ tạo trong transaction rồi hủy nên DB không đổi (mật khẩu không chứa dấu nháy đơn):

```bash
docker compose -f docker-compose.prod.yml exec -T db psql -U <user> -d <db> -qtA -c "BEGIN" -c "CREATE EXTENSION IF NOT EXISTS pgcrypto" -c "SELECT crypt('<mật khẩu>', gen_salt('bf', 10))" -c "ROLLBACK"
```

## Triển khai (bản prod)

Bản prod gồm ba container trong `docker-compose.prod.yml`: `db` (PostgreSQL 17), `backend` (Spring Boot) và `web` (Caddy: trả trang React, chuyển `/api` sang backend, tự xin và gia hạn chứng chỉ HTTPS). Chỉ `web` mở cổng 80 và 443; từ ngoài máy không vào được 5432 và 8080. Mọi cấu hình đọc từ file `.env.prod` ở thư mục gốc; file compose không đọc `.env` của máy dev. Lý do của từng lựa chọn: quyết định tuần 8, D118–D122 và D133 (máy chủ trên AWS EC2).

### 1. Tạo `.env.prod`

Chép `.env.example` thành `.env.prod` rồi sửa các biến dưới đây. **Không commit `.env.prod`** (`.gitignore` đã chặn).

| Biến | Máy chủ | Chạy thử trên máy dev |
| --- | --- | --- |
| `POSTGRES_PASSWORD` | Mật khẩu mới, mạnh. Chỉ có tác dụng ở lần chạy đầu, khi volume DB còn rỗng | Như máy chủ |
| `JWT_SECRET` | Sinh mới, ít nhất 32 byte: `openssl rand -base64 48` | Như máy chủ |
| `ADMIN_EMAIL`, `ADMIN_PASSWORD` | Tài khoản admin đầu tiên; mật khẩu 8–72 ký tự, khác máy dev | Như máy chủ |
| `MAIL_HOST`, `MAIL_PORT` | `smtp.gmail.com`, `587` | Như máy chủ |
| `MAIL_USERNAME`, `MAIL_PASSWORD` | Địa chỉ Gmail riêng của dự án; App Password 16 ký tự (cần bật xác minh 2 bước) | Như máy chủ |
| `MAIL_SMTP_AUTH`, `MAIL_SMTP_STARTTLS` | `true`, `true` | Như máy chủ |
| `MAIL_FROM` | Trùng `MAIL_USERNAME` | Như máy chủ |
| `ALLOWED_EMAIL_DOMAINS` | Đuôi email trường thật, không có `@`; nhiều đuôi thì cách nhau bởi dấu phẩy | Như máy chủ |
| `FRONTEND_URL` | `https://<tên miền>` (link trong thư xác thực) | `http://localhost` |
| `SITE_ADDRESS` | `<tên miền>` (Caddy tự lấy HTTPS) | `:80` (chỉ HTTP) |

### 2. Chạy thử trên máy dev

Chạy trước khi lên máy chủ, kể cả gửi thư thật qua Gmail, để lỗi cấu hình lộ ra sớm (ca TC523). Compose prod có tên project riêng (`skillexchange-prod`) nên không đụng container và dữ liệu của compose dev.

```powershell
# Tắt backend dev (Ctrl+C ở cửa sổ đang chạy spring-boot:run) và compose dev
docker compose down
docker compose -f docker-compose.prod.yml up -d --build      # mở http://localhost
# Xong thì trả lại môi trường dev:
docker compose -f docker-compose.prod.yml down
docker compose up -d
```

### 3. Tạo máy chủ trên AWS EC2

Dùng một tài khoản AWS gói Free (D133). Gói Free gán tài khoản vào một vùng theo project; tài khoản của dự án được gán **Asia Pacific (Sydney) `ap-southeast-2`** (xem ở Console Home → **Manage projects**, phần **Region**). Mọi bước dưới đây làm trong vùng đó. Tài khoản mới phải chờ AWS xác minh, có thể tới 2 ngày; trong lúc chờ, trang EC2 báo "Unable to load content".

**a. Máy ảo.** Vào **EC2 → Instances → Launch instances**:
- **Name:** `skillexchange`.
- **Application and OS Images:** Quick Start → **Ubuntu**, chọn bản **Ubuntu Server LTS** mới nhất, kiến trúc **64-bit (x86)**.
- **Instance type:** `t3.small` (2 vCPU, 2 GiB RAM). Không chọn `t4g` (chip ARM, khác máy dev).
- **Key pair (login):** **Create new key pair**, kiểu **ED25519**, định dạng **.pem**. File khóa tự tải về máy. Giữ kỹ, không commit; mất file này thì không vào được máy.
- **Network settings:** tích **Allow SSH traffic from: Anywhere**, **Allow HTTPS traffic from the internet**, **Allow HTTP traffic from the internet**. Không mở thêm cổng nào, nhất là 5432 và 8080.
- **Configure storage:** đổi 8 GiB thành **20 GiB gp3**.
- Bấm **Launch instance**.

**b. IP cố định.** Vào **EC2 → Elastic IPs → Allocate Elastic IP address → Allocate**. Chọn IP vừa tạo, bấm **Actions → Associate Elastic IP address**, chọn máy `skillexchange`, bấm **Associate**. Không gắn Elastic IP thì IP đổi mỗi lần tắt và bật máy.

**c. Tên miền.** Let's Encrypt không cấp chứng chỉ cho tên mặc định `ec2-….compute.amazonaws.com`, nên dùng một tên miền con miễn phí của DuckDNS. Đăng nhập https://www.duckdns.org, thêm một tên (ví dụ `skillexchange`), điền Elastic IP vào ô **current ip** rồi bấm **update ip**. Tên miền của trang là `<tên>.duckdns.org`. Kiểm bằng `nslookup <tên>.duckdns.org`: kết quả phải là Elastic IP.

**d. Theo dõi credit.** Gói Free không tính tiền. Xem credit và số ngày còn lại ở Console Home → **Manage billing**. Hết credit hoặc hết hạn thì tài khoản bị đóng. Không bấm **Upgrade** hay **Activate advanced features**, vì hai nút này chuyển sang gói trả tiền.

Đăng nhập máy chủ từ PowerShell: `ssh -i <file .pem> ubuntu@<tên>.duckdns.org`. Nếu ssh báo file khóa "too open", chỉ để tài khoản Windows của bạn đọc được file này: `icacls <file .pem> /inheritance:r /grant:r "$($env:USERNAME):(R)"`.

### 4. Cài đặt trên máy ảo

```bash
# Swap 2 GB: máy 2 GiB RAM vừa chạy DB, backend, Caddy vừa build image (D119, D133)
sudo fallocate -l 2G /swapfile
sudo chmod 600 /swapfile
sudo mkswap /swapfile
sudo swapon /swapfile
echo '/swapfile none swap sw 0 0' | sudo tee -a /etc/fstab

# Docker Engine kèm plugin compose, bằng script cài đặt chính thức của Docker
curl -fsSL https://get.docker.com | sudo sh
sudo usermod -aG docker $USER        # thoát ssh rồi vào lại để dùng docker không cần sudo

# Mã nguồn và cấu hình
git clone https://github.com/world-ender1/skill-exchange.git
cd skill-exchange
cp .env.example .env.prod
nano .env.prod                       # sửa theo cột "Máy chủ" ở mục 1
```

### 5. Chạy

```bash
docker compose -f docker-compose.prod.yml up -d --build
docker compose -f docker-compose.prod.yml ps                 # ba container đều "Up"
docker compose -f docker-compose.prod.yml logs -f backend    # chờ dòng "Started BackendApplication"
docker compose -f docker-compose.prod.yml logs web           # Caddy báo đã lấy được chứng chỉ
```

Mở `https://<tên miền>`. Lần đầu, Flyway tạo bảng và danh mục kỹ năng, `AdminInitializer` tạo tài khoản admin. DB trên máy chủ bắt đầu rỗng; không chép dữ liệu của máy dev (D119).

**Nếu build trên máy ảo hết RAM** (Maven bị dừng giữa chừng): build image trên máy dev rồi chuyển sang. Hai máy cùng kiến trúc x86-64 nên image chạy được ngay. Lưu ra file rồi chép bằng `scp`, vì PowerShell 5.1 không chuyển được dữ liệu nhị phân qua dấu `|`.

```powershell
# Máy dev (PowerShell, thư mục gốc; cần có .env.prod)
docker compose -f docker-compose.prod.yml build
docker save -o skillexchange-images.tar skillexchange-prod-backend skillexchange-prod-web
scp -i <file .pem> skillexchange-images.tar ubuntu@<tên miền>:~
```

```bash
# Máy chủ
docker load -i ~/skillexchange-images.tar
cd ~/skill-exchange && docker compose -f docker-compose.prod.yml up -d --no-build
```

### 6. Cập nhật và kiểm tra

```bash
cd ~/skill-exchange && git pull
docker compose -f docker-compose.prod.yml up -d --build
# Chỉ sửa .env.prod: tạo lại container để đọc biến mới
docker compose -f docker-compose.prod.yml up -d --force-recreate
```

Sau lần deploy đầu và sau mỗi lần cập nhật, chạy smoke test thủ công TC524–TC530 (`docs/tuan_8/kiem_thu/ca_kiem_thu.md`, nhóm E): đăng ký bằng email trường thật và nhận thư, F5 ở các đường dẫn sâu, gửi và chấp nhận yêu cầu, admin vào A01–A03, chứng chỉ HTTPS hợp lệ, 5432 và 8080 đóng, `datctype` của DB là `en_US.utf8`.

Dữ liệu nằm trong volume `skillexchange-prod_pgdata`. `docker compose -f docker-compose.prod.yml down` giữ volume; thêm `-v` thì **xóa hết dữ liệu**.

### Phương án dự phòng: chạy trên laptop, mở ra ngoài bằng Cloudflare Quick Tunnel

Dùng khi chưa chạy được trên máy chủ (D118, D133). Địa chỉ trang đổi mỗi lần chạy tunnel, nên ghi vào phần hạn chế.

1. Trong `.env.prod` đặt `SITE_ADDRESS=:80`; Caddy chạy HTTP, tunnel lo phần HTTPS. Chạy bản prod như mục 2.
2. Cài `cloudflared` (`winget install --id Cloudflare.cloudflared`), rồi chạy `cloudflared tunnel --url http://localhost:80`. Lệnh in ra địa chỉ dạng `https://<ngẫu nhiên>.trycloudflare.com`.
3. Đặt `FRONTEND_URL` bằng địa chỉ đó, rồi `docker compose -f docker-compose.prod.yml up -d --force-recreate backend`. Mỗi lần chạy lại tunnel thì lặp lại bước này.

## Tài liệu

- Yêu cầu và thuật toán: `docs/tuan_1/Phan_tich_yeu_cau_Skill_Exchange_Tuan_1.md`
- Thiết kế CSDL, API, màn hình: `docs/tuan_2/Tuan_2_Thiet_ke.md`
- Quyết định triển khai và ca kiểm thử theo tuần: `docs/tuan_<n>/`
- Kết quả thực nghiệm và đo hiệu năng: `docs/ket_qua.md`
