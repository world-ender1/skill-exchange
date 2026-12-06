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

Yêu cầu: Java 21, Node.js 22+, Docker Desktop. Giá trị mẫu trong `.env.example` chạy được ngay trên máy dev.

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
cd frontend; npm run build; npm run lint
```

Ca kiểm thử, cách chạy riêng từng nhóm test và kết quả từng tuần: `docs/tuan_<n>/kiem_thu/`.

## Triển khai (bản prod)

Bản prod gồm ba container trong `docker-compose.prod.yml`: `db` (PostgreSQL 17), `backend` (Spring Boot) và `web` (Caddy: trả trang React, chuyển `/api` sang backend, tự xin và gia hạn chứng chỉ HTTPS). Chỉ `web` mở cổng 80 và 443; từ ngoài máy không vào được 5432 và 8080. Mọi cấu hình đọc từ file `.env.prod` ở thư mục gốc; file compose không đọc `.env` của máy dev. Lý do của từng lựa chọn: quyết định tuần 8, D118–D122.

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

### 3. Tạo máy ảo trên Azure

Dùng Azure for Students (đăng ký bằng email trường, không cần thẻ). Trong Azure Portal, vào **Virtual machines → Create**:
- **Image:** Ubuntu Server LTS mới nhất, x64.
- **Size:** B2ats v2 (2 vCPU, 1 GiB RAM).
- **Region:** vùng gần Việt Nam nhất trong các vùng tài khoản được phép tạo máy (ví dụ Southeast Asia).
- **Authentication type:** SSH public key. Không dùng mật khẩu.
- **Inbound ports:** chỉ SSH (22), HTTP (80), HTTPS (443). Không mở 5432, 8080.

Tạo xong, mở **Public IP address → Configuration**, đặt **DNS name label**. Tên miền của trang có dạng `<tên>.<vùng>.cloudapp.azure.com`. Đăng nhập: `ssh -i <file khóa> azureuser@<tên miền>`.

### 4. Cài đặt trên máy ảo

```bash
# Swap 2 GB: máy 1 GiB RAM chạy chung DB, backend và Caddy (D119)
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
scp -i <file khóa> skillexchange-images.tar azureuser@<tên miền>:~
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

Dùng khi chưa có máy ảo (D118). Địa chỉ trang đổi mỗi lần chạy tunnel, nên ghi vào phần hạn chế.

1. Trong `.env.prod` đặt `SITE_ADDRESS=:80`; Caddy chạy HTTP, tunnel lo phần HTTPS. Chạy bản prod như mục 2.
2. Cài `cloudflared` (`winget install --id Cloudflare.cloudflared`), rồi chạy `cloudflared tunnel --url http://localhost:80`. Lệnh in ra địa chỉ dạng `https://<ngẫu nhiên>.trycloudflare.com`.
3. Đặt `FRONTEND_URL` bằng địa chỉ đó, rồi `docker compose -f docker-compose.prod.yml up -d --force-recreate backend`. Mỗi lần chạy lại tunnel thì lặp lại bước này.

## Tài liệu

- Yêu cầu và thuật toán: `docs/tuan_1/Phan_tich_yeu_cau_Skill_Exchange_Tuan_1.md`
- Thiết kế CSDL, API, màn hình: `docs/tuan_2/Tuan_2_Thiet_ke.md`
- Quyết định triển khai và ca kiểm thử theo tuần: `docs/tuan_<n>/`
- Kết quả thực nghiệm và đo hiệu năng: `docs/ket_qua.md`
