# Ca kiểm thử tuần 8 – Tích hợp, phân quyền và riêng tư, hiệu năng, deploy, trình duyệt

Mục đích: liệt kê trước các ca kiểm thử cho tuần 8, viết **chỉ từ tài liệu**, trước khi code: quét phân quyền và riêng tư (NFR-01, NFR-02), kịch bản xuyên tuần, NFR-03 end-to-end, smoke test sau deploy, NFR-08 trên ba trình duyệt, các điểm nhỏ giao diện còn lại. Phần lớn ca là **kiểm chứng** cho code đã có (D117): xanh ngay lần chạy đầu là bình thường, nhưng mỗi lớp test mới phải có ít nhất một lần làm hỏng code cho đỏ. Ca nào thấy sai thì sửa tài liệu trước rồi mới sửa ca, không sửa ca cho khớp code.

Viết ngày 2026-12-04, sau khi chốt D116–D132. Mã ca bắt đầu từ TC501, không trùng tuần 3 (TC01–TC93), tuần 4 (TC101–TC185), tuần 5 (TC201–TC264), tuần 6 (TC301–TC361), tuần 7 (TC401–TC445).

## Nguồn

Khi các nguồn khác nhau, nguồn mới hơn đúng: quyết định tuần 8 > quyết định tuần 3–7 > thiết kế tuần 2 > spec tuần 1.

| Ký hiệu | Tài liệu |
| --- | --- |
| Spec 4.3, 5.4, 6.2, 6.3, 7, 7.1 | `docs/tuan_1/Phan_tich_yeu_cau_Skill_Exchange_Tuan_1.md` |
| FR-01…FR-10, NFR-01, NFR-02, NFR-03, NFR-08 | Spec tuần 1, mục 3 và 7 |
| TK 4.1–4.10 | `docs/tuan_2/Tuan_2_Thiet_ke.md`: quy ước API, ký hiệu quyền, ma trận phân quyền rút gọn |
| D4, D9, D12–D14, D20, D24, D39, D44, D46, D61, D71–D74, D87–D94, D102–D113 | Quyết định tuần 3–7 |
| Bảng 2.3 tuần 6, bảng 5.3 tuần 7 | Bảng trạng thái × hành động |
| D116–D132, bảng 5.1 | `docs/tuan_8/Quyet_dinh_tuan_8.md` (5.1: bảng phân quyền dùng cho nhóm A) |
| R19, R37, R47–R50 | `docs/ra_soat/Bao_cao_ra_soat.md` |

**Loại:**
- **Tích hợp**: `@SpringBootTest` trên DB test `skillexchange_test` (D39), kế thừa `IntegrationTestBase`, giả giờ bằng `MutableClock`.
- **Unit**: JUnit thuần, không Spring, không DB.
- **Lệnh**: chạy lệnh rồi đọc kết quả (`mvnw`, `psql`, `Test-NetConnection`).
- **Thủ công**: kiểm bằng trình duyệt (DevTools) hoặc dòng lệnh trên bản prod.

**Quy ước:**
- "Không chứa X" nghĩa là body JSON thô (chuỗi nhận về) không có chuỗi con X, bất kể nằm dưới khóa nào (D124).
- "Dữ liệu không đổi" nghĩa là nội dung các bảng nghiệp vụ (mọi dòng, mọi cột, kể cả `version`) giống trước lệnh.
- Số thực so bằng dung sai $10^{-9}$ (D36); giá trị mong đợi ghi bằng biểu thức.
- Dựng yêu cầu, phiên, báo cáo, đánh giá đi qua API, như tuần 7. Vé chỉ có hạn 24 giờ theo đồng hồ giả, nên khi đồng hồ vượt 24 giờ thì đăng nhập lại (`ExchangeTestData.relogin`).
- Không sửa file test đã có (D117): hàm dựng dữ liệu mới đặt trong file mới.

## Dữ liệu mẫu dùng chung

**Người dùng, mốc giờ, yêu cầu, phiên:** như ca kiểm thử tuần 7 (dựng bằng `ExchangeTestData`). Tài khoản `ACTIVE` của dữ liệu mẫu coi như đã xác thực email: ca nào phụ thuộc `email_verified_at` (như mở khóa, D109, R06) thì đặt cột này cho các tài khoản đó khi dựng dữ liệu, như `AdminUserApiTest` của tuần 7 (⚠9).

| Tên | Dạy (trình độ) | Muốn học (mục tiêu) | Liên hệ |
| --- | --- | --- | --- |
| An | Tiếng Anh (3) | Java (3), Python (trống) | `phone` "0901000001", `contactInfo` "Zalo: An" |
| Bình | Kotlin (3) | Tiếng Anh (trống), Figma (trống) | `phone` NULL, `contactInfo` "Facebook: Bình" |
| Chi | Java (2) | Kotlin (trống) | trống |
| Giang | Java (4) | – | trống |
| Dung | – | – | `PENDING_VERIFICATION` |
| Em | Java (2) | – | `LOCKED`; có vé cấp trước khi bị khóa |
| Admin | – | – | `role = ADMIN` |

An–Bình ghép hai chiều (Java–Kotlin liên quan, $Sim$ = 0.5); Chi học Kotlin từ Bình là một chiều. T0 = `2026-11-18T08:00:00Z`, T1 = T0 + 1 giờ, S = `2026-11-20T12:00:00Z`. **R0**: An gửi Bình `ONE_WAY` Java, giờ hẹn S, 90 phút, `ONLINE`, `locationOrLink` "https://meet.google.com/abc-defg-hij". **Q0**: Chi gửi Bình `ONE_WAY` Kotlin, các trường khác như R0. **P**: phiên sinh ra khi Bình chấp nhận R0 lúc T1. **W**: P đi tới `WAITING_CONFIRMATION` (S − 15 phút Bình `start`; S + 90 phút An `complete`); **B1**: báo cáo của Bình trên W lúc S + 100 phút.

**Dấu hiệu riêng tư** (chỉ nhóm B; đặt bằng `PUT /api/me` sau khi dựng người, họ tên giữ nguyên):

| Người | `phone` | `contactInfo` | Email trường |
| --- | --- | --- | --- |
| An | "0911222333" | "RIENGTU-LIENHE-AN" | `an@student.example.edu.vn` |
| Bình | "0944555666" | "RIENGTU-LIENHE-BINH" | `binh@student.example.edu.vn` |

R0 của nhóm B dùng `locationOrLink` "https://meet.google.com/riengtu-r0". Trước khi quét, test kiểm mỗi chuỗi dấu hiệu không là chuỗi con của họ tên, email, tên kỹ năng nào khác trong bộ dữ liệu (D124).

## Tổng quan

| Nhóm | Bước | Số ca | Mã | Ý nghĩa |
| --- | --- | --- | --- | --- |
| A. Quét phân quyền | 3 | 7 | TC501–TC507 | 45 endpoint × 6 loại người gọi, đối chiếu bảng với ứng dụng, lệnh bị chặn không đổi dữ liệu (D123) |
| B. Quét riêng tư | 3 | 5 | TC508–TC512 | Người thứ ba, người nhận khi `PENDING`, đối chứng sau `ACCEPTED`, admin; hàng đợi báo cáo thôi đọc liên hệ (D124, D125) |
| C. Kịch bản xuyên tuần | 4 | 4 | TC513–TC516 | K1–K4 (D126) |
| D. NFR-03 end-to-end | 5 | 5 | TC517–TC521 | Công cụ nạp dữ liệu, p95, thư mục kết quả, lượt đo (D127) |
| E. Bản prod và smoke test | 1, 2 | 9 | TC522–TC530 | Cấu hình mặc định, bản prod trên máy dev, smoke test trên URL thật (D118–D122, D133; từ 10/12 URL thật là bản Heroku, quyết định tuần 9, D142–D145) |
| F. Trình duyệt, điểm nhỏ giao diện | 6, 7 | 14 | TC531–TC544 | NFR-08 trên Chrome, Edge, Firefox; thời gian tải trang đầu; 8 điểm của D129; 3 lỗi tìm ra khi kiểm tay (TC543, TC544, thêm ngày 2026-12-07) |
| **Tổng** | | **44** | | |

Bước 0 (tài liệu) không có ca.

## A. Quét phân quyền (bước 3, `PermissionMatrixTest`)

| Mã | Nguồn | Đầu vào | Mong đợi | Loại |
| --- | --- | --- | --- | --- |
| TC501 | D123, TK 4.2, D14, D24 | Dòng 1–4 của bảng 5.1 (nhóm Public). Mỗi endpoint gọi với body `{}` bởi 6 loại người gọi; loại có vé thì gửi kèm vé của mình | 24 lượt đều 400 dạng Problem Details; không lượt nào 401 hay 403 (API công khai bỏ qua vé) | Tích hợp |
| TC502 | D123, TK 4.3, 4.4, D12, D13 | Dòng 5–14 (nhóm User) × 6 loại người gọi, request thăm dò như bảng 5.1 | Khách: 401. `LOCKED` (Em): 403, `detail` "Tài khoản đã bị khóa". `PENDING_VERIFICATION` (Dung), chủ sở hữu (An), sinh viên khác (Chi), Admin: mã ở cột "Mã khi Có" (200). 60 lượt | Tích hợp |
| TC503 | D123, D44, TK 4.1, spec 6.3 | Dòng 15–21 (nhóm Active) × 6 loại người gọi | Khách: 401. Dung, Em, Admin: 403 (ở filter, D44). An và Chi: mã ở cột "Mã khi Có" (200; dòng 20: 201). 42 lượt | Tích hợp |
| TC504 | D123, D87, bảng 2.3 tuần 6, bảng 5.3 tuần 7 | Dòng 22–31 (nhóm Active, người tham gia) × 6 loại người gọi; tài nguyên dựng như cột "Request thăm dò" | Khách: 401. Dung, Em, Admin: 403. Chủ sở hữu ghi trong ngoặc: mã ở cột cuối. Chi (không tham gia, gửi cùng request hợp lệ với chủ sở hữu): 403. 60 lượt | Tích hợp |
| TC505 | D123, D73, D108–D110 | Dòng 32–45 (nhóm Admin) × 6 loại người gọi | Khách: 401. Dung, Em, An, Chi: 403. Admin: mã ở cột cuối. Sau test, danh mục kỹ năng (nhóm, kỹ năng, quan hệ) giống hệt trước test. 84 lượt | Tích hợp |
| TC506 | D123 | Đọc mọi endpoint của ứng dụng từ `RequestMappingHandlerMapping` (phương thức HTTP + mẫu đường dẫn), bỏ `/error`; so với 45 dòng của bảng 5.1 | Hai tập trùng nhau: không có endpoint nào trong ứng dụng mà thiếu trong bảng, không có dòng nào của bảng mà ứng dụng không có. Thông báo lỗi liệt kê endpoint lệch | Tích hợp |
| TC507 | D123, spec 7.1 nhóm 5 | Mọi lượt của TC502–TC505 là lệnh ghi (`POST`, `PUT`, `DELETE`) và nhận 401 hoặc 403. Chụp nội dung các bảng `users`, `user_availability`, `user_teach_skills`, `user_learn_skills`, `exchange_requests`, `exchange_sessions`, `incident_reports`, `reviews`, `skill_categories`, `skills`, `skill_relations` ngay trước và ngay sau lệnh | Dữ liệu không đổi ở mọi bảng | Tích hợp |

## B. Quét riêng tư (bước 3, `PrivacySweepTest`; D125 thủ công)

| Mã | Nguồn | Đầu vào | Mong đợi | Loại |
| --- | --- | --- | --- | --- |
| TC508 | D124 (a), NFR-02, D45, D46, D105 | Dữ liệu mẫu, dấu hiệu riêng tư. R0 (link dấu hiệu) → P hoàn thành qua API; An đánh giá Bình `{"rating": 5}`, Bình đánh giá An `{"rating": 4}`. Chi (người thứ ba) gọi: `GET /api/me`, `/api/me/availability`, `/api/me/teach-skills`, `/api/me/learn-skills`, `/api/skills`, `/api/skill-categories`, `/api/matches?type=TWO_WAY`, `/api/matches?type=ONE_WAY`, `/api/users/search?q=An`, `/api/users/search?q=Bình`, `/api/users/search?skillId=<Kotlin>`, `/api/users/{An}`, `/api/users/{Bình}`, `/api/users/{An}/reviews`, `/api/users/{Bình}/reviews`, `/api/requests?box=sent`, `/api/requests?box=received`, `/api/sessions` | Mọi lệnh 200. Không body nào chứa "0911222333", "0944555666", "RIENGTU-LIENHE-AN", "RIENGTU-LIENHE-BINH", `an@student.example.edu.vn`, `binh@student.example.edu.vn`, "riengtu-r0". **Đối chứng** (quét không trống): `/api/users/{An}`, `/api/users/{Bình}` có họ tên người đó; `/api/users/{Bình}/reviews` có tên An là người viết; `ONE_WAY` của Chi có thẻ Bình; tìm `skillId` Kotlin ra Bình | Tích hợp |
| TC509 | D124 (b), D91, NFR-02 | Dữ liệu mẫu, dấu hiệu riêng tư; An gửi R0 (link dấu hiệu), R0 còn `PENDING`; An và Bình chưa có phiên nào. Bình (người nhận) gọi: `GET /api/requests?box=received`, `/api/requests/{R0}`, `/api/matches?type=TWO_WAY`, `/api/users/{An}`, `/api/users/{An}/reviews`, `/api/users/search?q=An`, `/api/sessions`. An gọi `GET /api/requests/{R0}` | Mọi lệnh của Bình 200 và không chứa "riengtu-r0", "0911222333", "RIENGTU-LIENHE-AN", `an@student.example.edu.vn`. Đối chứng: `GET /api/requests/{R0}` của Bình có tên An và `locationOrLink` null; của An có "riengtu-r0" (người gửi xem lại nội dung mình nhập, D91) | Tích hợp |
| TC510 | D124 (c), D91, D92 | Như TC509, rồi Bình chấp nhận R0 lúc T1 → phiên P. Bình gọi `GET /api/requests/{R0}`, `/api/requests?box=received`, `/api/sessions`, `/api/sessions/{P}`. An gọi `GET /api/sessions`, `/api/sessions/{P}` | Bình: `/api/requests/{R0}` và `?box=received` có "riengtu-r0" nhưng không có "0911222333", "RIENGTU-LIENHE-AN", `an@student.example.edu.vn`; `/api/sessions` (danh sách) không có "riengtu-r0" và liên hệ (D92); `/api/sessions/{P}` có "0911222333", "RIENGTU-LIENHE-AN", "riengtu-r0" nhưng không có `an@student.example.edu.vn`. An: `/api/sessions/{P}` có "0944555666", "RIENGTU-LIENHE-BINH", không có `binh@student.example.edu.vn`; danh sách không có liên hệ, link | Tích hợp |
| TC511 | D124 (d), D108, D110 | Dữ liệu mẫu, dấu hiệu riêng tư; R0 (link dấu hiệu) → W → B1. Admin gọi: `GET /api/admin/reports`, `/api/admin/reports?status=OPEN`, `/api/admin/reports/{B1}`, `/api/admin/users`, `/api/admin/skills`, `/api/admin/skill-relations`, `/api/me`, `/api/skills` | `/api/admin/reports/{B1}` có cả "0911222333", "RIENGTU-LIENHE-AN", "0944555666", "RIENGTU-LIENHE-BINH", "riengtu-r0", nhưng không có email của An, Bình. `/api/admin/users` có `an@student.example.edu.vn`, `binh@student.example.edu.vn` (D110) nhưng không có số điện thoại, liên hệ, link. Các lệnh còn lại không chứa dấu hiệu nào | Tích hợp |
| TC512 | D125, D113 | Bật log SQL (`logging.level.org.hibernate.SQL=DEBUG`), chạy TC419 và TC420 của tuần 7 trước và sau khi sửa hàng đợi; chạy toàn bộ test | Trước khi sửa: câu danh sách của `GET /api/admin/reports` đọc `phone`, `contact_info` của hai người và `location_or_link`. Sau khi sửa: câu danh sách có `cast(null as varchar)` ở đúng 5 vị trí đó; câu chi tiết (TC420) vẫn đọc đủ. TC419, TC420 xanh, response không đổi; toàn bộ test xanh | Thủ công (log SQL) |

## C. Kịch bản xuyên tuần (bước 4, `ScenarioTest`)

| Mã | Nguồn | Đầu vào | Mong đợi | Loại |
| --- | --- | --- | --- | --- |
| TC513 | D126 (K1), FR-01–FR-07, spec 4.3, D105 | **K1.** Đồng hồ T0. An (`an@student.example.edu.vn`) và Bình (`binh@student.example.edu.vn`) đăng ký qua `POST /api/auth/register`, lấy mã trong thư (mock `JavaMailSender`), `verify-email`, `login`. An: `PUT /api/me` hình thức `ONLINE`; lịch `[{dayOfWeek: 2, period: EVENING}, {dayOfWeek: 4, period: EVENING}]` (tối thứ Ba, tối thứ Năm); dạy Tiếng Anh (3), học Java (3). Bình: `ONLINE`; lịch `[{dayOfWeek: 2, period: EVENING}, {dayOfWeek: 6, period: MORNING}]` (tối thứ Ba, sáng thứ Bảy); dạy Java (3), học Tiếng Anh (trống). (1) An `GET /api/matches?type=TWO_WAY`. (2) An gửi Bình `TWO_WAY` (An học Java, Bình học Tiếng Anh, giờ hẹn S); An gọi lại `/api/matches`. (3) Đồng hồ T1: Bình `accept`; An gọi lại `/api/matches`. (4) S − 15 phút An `start`; S + 90 phút An `complete`; S + 91 phút Bình `complete`. (5) S + 2 giờ: An đánh giá Bình `{"rating": 5}`, Bình đánh giá An `{"rating": 4}`. (6) An `GET /api/matches?type=TWO_WAY`, `GET /api/users/{Bình}/reviews`; Bình `GET /api/matches?type=TWO_WAY` | (1) Có đúng một thẻ: Bình, `type` `TWO_WAY`, `forward.reputation` 0.5, `ratingAverage` null, `reviewCount` 0, `hasPendingRequest` false, `commonSlots` = `[{dayOfWeek: 2, period: EVENING}]`. (2) 201; thẻ Bình `hasPendingRequest` true. (3) 200; `hasPendingRequest` false. (4) Phiên `COMPLETED`. (5) Hai lệnh 201. (6) Thẻ Bình phía An: `forward.reputation` = 0.7 × (5 − 1) / 4 + 0.3 × 1, `ratingAverage` 5.0, `reviewCount` 1; API đánh giá cho cùng `ratingAverage`, `reviewCount`. Thẻ An phía Bình: `forward.reputation` = 0.7 × (4 − 1) / 4 + 0.3 × 1, `ratingAverage` 4.0, `reviewCount` 1 | Tích hợp |
| TC514 | D126 (K2), D109, D93 (R37), D44 | **K2.** Dữ liệu mẫu; R0 → phiên P `SCHEDULED` (Bình chấp nhận lúc T1). (1) An `GET /api/matches?type=TWO_WAY`. (2) Đồng hồ T1 + 1 giờ: Admin `lock` Bình. (3) An `GET /api/matches?type=TWO_WAY`, `GET /api/users/search?q=Bình`. (4) Bình dùng vé cũ gọi `GET /api/me`, `GET /api/sessions/{P}`. (5) An `GET /api/sessions/{P}`. (6) Đồng hồ S − 15 phút (đăng nhập lại An): An `start` P. (7) Admin `unlock` Bình; Bình đăng nhập lại, `GET /api/sessions/{P}`; An `GET /api/matches?type=TWO_WAY` | (1) Có thẻ Bình (đối chứng). (2) 200, `status` `LOCKED`. (3) Không có thẻ Bình; tìm kiếm không có Bình. (4) Cả hai 403 "Tài khoản đã bị khóa". (5) 200: `status` `SCHEDULED`, `partner` là Bình kèm `contactInfo` "Facebook: Bình" (khóa không đổi dữ liệu phiên, D96). (6) 200, `IN_PROGRESS` (thao tác trên phiên không xét trạng thái tài khoản bên kia). (7) Mở khóa 200, `ACTIVE`; Bình thấy P `IN_PROGRESS`; An lại có thẻ Bình | Tích hợp |
| TC515 | D126 (K3), D107, D106, D115, spec 4.3 | **K3.** Dữ liệu mẫu; R0 → W → B1 (Bình báo cáo lúc S + 100 phút, `{"reason": "An chưa dạy xong"}`). (1) Bình `complete` W; An `cancel` W (lý do hợp lệ). (2) Admin `GET /api/admin/reports?status=OPEN`. (3) Đồng hồ TA = S + 1 ngày: Admin chốt B1 `{"resolution": "SESSION_CANCELLED", "note": "Buổi học không diễn ra"}`. (4) An, Bình `GET /api/sessions/{W}`; An gửi `{"rating": 5}` vào W. (5) An, Bình `GET /api/matches?type=TWO_WAY`. (6) TA + 1 giờ: An gửi R0' (như R0, giờ hẹn S2 = S + 3 ngày); Bình chấp nhận; S2 − 15 phút An `start`; S2 + 90 phút An `complete`; S2 + 91 phút Bình `complete`. (7) An, Bình `GET /api/matches?type=TWO_WAY` | (1) Cả hai 409 (có báo cáo `OPEN`; phiên chờ xác nhận không hủy được). (2) [B1]. (3) 200. (4) Cả hai thấy `status` `CANCELLED`, `cancelledBy` `ADMIN`, `resolution.result` `SESSION_CANCELLED`, `openReport` null; đánh giá: 409 "Chỉ đánh giá được phiên đã hoàn thành". (5) Thẻ Bình phía An và thẻ An phía Bình: `forward.reputation` = 0.7 × 0.5 + 0.3 × 0. (7) Cả hai thẻ: `forward.reputation` = 0.7 × 0.5 + 0.3 × (1 / 2) (phiên admin hủy sau khi đã bắt đầu vẫn nằm trong mẫu số của cả hai bên) | Tích hợp |
| TC516 | D126 (K4), D20, D75, D46 (c), D89, spec 4.1, spec 7.1 nhóm 1, R19 | **K4.** Dữ liệu mẫu. (1) Admin `PUT /api/admin/skills/{Kotlin}` với `{"name": "Kotlin", "categoryId": <nhóm của Kotlin>, "isActive": false}`. (2) An `GET /api/skills`; Bình `GET /api/me/teach-skills`; An `GET /api/users/{Bình}`. (3) An `GET /api/matches?type=TWO_WAY`; Chi `GET /api/matches?type=ONE_WAY`. (4) Bình `PUT /api/me/teach-skills` giữ `[Kotlin (3)]`; Chi `PUT /api/me/learn-skills` giữ `[Kotlin]`; Giang `PUT /api/me/teach-skills` `[Java (4), Kotlin (2)]`; An `PUT /api/me/learn-skills` thêm Kotlin vào danh sách cũ. (5) An gửi R0; Chi gửi Q0. (6) Admin hiện lại Kotlin; Giang gửi lại lệnh của (4) | (1) 200. (2) `/api/skills` không có Kotlin; Bình thấy Kotlin với `isActive` false; hồ sơ công khai của Bình vẫn có Kotlin. (3) Thẻ Bình có ở cả hai danh sách (người đang giữ kỹ năng ẩn vẫn được ghép). (4) Bình, Chi: 200, vẫn giữ Kotlin. Giang, An: 400 (kỹ năng ẩn không thêm mới được); danh sách của hai người không đổi. (5) Cả hai 201 (kỹ năng ẩn vẫn dùng được trong yêu cầu). (6) Giang 200. Cuối test danh mục kỹ năng giống hệt trước test | Tích hợp |

## D. NFR-03 end-to-end (bước 5, package `com.skillexchange.perf`)

| Mã | Nguồn | Đầu vào | Mong đợi | Loại |
| --- | --- | --- | --- | --- |
| TC517 | D127, NFR-06 | `PerfSeedWriter` sinh file SQL hai lần với cùng tham số: N 1000, seed 3, nhiễu mặc định | Hai file giống hệt từng byte | Unit |
| TC518 | D127, spec 5.4 | File SQL của TC517 | Đúng 1000 lệnh chèn `users`; mọi người `role` `STUDENT`, `status` `ACTIVE`, có `email_verified_at`, chung một `password_hash`; không trùng email. Với một người chọn sẵn, trình độ dạy, mục tiêu, lịch rảnh, hình thức học trong file bằng **giá trị tự khai** của `SimUser` tương ứng (không phải giá trị thật). Mọi tên kỹ năng trong file đều có trong `V2__seed_skills.sql`. Không có lệnh chèn yêu cầu, phiên, đánh giá | Unit |
| TC519 | D127, D61 | Hàm tính p95 và trung bình nhận thời gian đo (ns), trả ms: (a) 20 lần đo 1…20 ms, xếp lộn xộn; (b) một lần đo 7 ms; (c) 100 lần đo 1…100 ms; (d) không có lần đo nào | (a) p95 = 19 ms (phần tử thứ ⌈95 × 20 / 100⌉ = 19), trung bình = 21 / 2 ms. (b) p95 = trung bình = 7 ms. (c) p95 = 95 ms. (d) Báo lỗi, không trả 0 hay NaN | Unit |
| TC520 | D127, D72 | Trong thư mục tạm, tạo sẵn thư mục `<ngày>_nfr03_e2e`; chạy phần ghi kết quả của `PerfMain` với cùng tên | Dừng, báo thư mục đã có; không tạo hay sửa file nào; thư mục cũ giữ nguyên | Unit |
| TC521 | D127, NFR-03 | Tạo DB `skillexchange_perf`; chạy backend với `POSTGRES_DB=skillexchange_perf` cho Flyway tạo bảng; nạp file SQL; chạy `PerfMain` | Có thư mục mới `thuc_nghiem/ket_qua/<ngày>_nfr03_e2e/` gồm `README.md` (lệnh, seed, commit, CPU, RAM, phiên bản Java, PostgreSQL, thời gian chạy), `metrics.csv` (hai dòng `latency_tb_ms`, `latency_p95_ms`), `per_user.csv` (1000 dòng), `log.txt`. Mọi lời gọi trả 200 (lời gọi khác 200 thì công cụ dừng và ghi lỗi). Số được đưa vào `docs/ket_qua.md` cạnh bảng 7. Đạt NFR-03 khi p95 không quá 2 giây | Thủ công |

## E. Bản prod và smoke test (bước 1, 2)

| Mã | Nguồn | Đầu vào | Mong đợi | Loại |
| --- | --- | --- | --- | --- |
| TC522 | D121, D117 | Bước 1, sau khi sửa `application.yml`: chạy `.\mvnw.cmd test` khi `.env` của máy dev chưa có biến mới nào | Toàn bộ test xanh (557 test cũ, cộng test mới nếu có): giá trị mặc định giữ đúng hành vi cũ | Lệnh |
| TC523 | D120–D122, FR-01 | Bước 1, trên máy dev. Tắt backend dev và compose dev (`docker compose down`) để cổng 8080, 5432 trống. Đặt biến cho bản prod trong `.env.prod` (D121; Gmail, `SITE_ADDRESS=:80`, `FRONTEND_URL=http://localhost`, `ALLOWED_EMAIL_DOMAINS` có đuôi trường thật). `docker compose -f docker-compose.prod.yml up --build`. Mở `http://localhost`; đăng ký bằng email trường thật; bấm F5 ở `/matches` và `/sessions/1`; từ máy dev thử kết nối `localhost:8080`, `localhost:5432`. Xong thì `down` bản prod, `docker compose up -d` lại compose dev và kiểm DB dev còn nguyên dữ liệu | Trang mở. Thư xác thực tới hộp thư thật (ghi có vào spam không); link trong thư là `http://localhost/verify-email?token=...`, mở ra S02 và xác thực được. F5 ra trang của ứng dụng, không ra 404 của Caddy. 8080, 5432 từ chối kết nối. DB dev không bị đụng (container và volume của dev còn như trước) | Thủ công |
| TC524 | D121, D122, FR-01 | Bước 2, URL thật. Đăng ký bằng email trường thật của người làm, mở thư, bấm link | Thư tới trong vài phút (ghi thời gian, có vào spam không); link là `https://<tên miền>/verify-email?token=...`; S02 báo xác thực thành công; đăng nhập được | Thủ công |
| TC525 | D120, FR-02, FR-03; tuần 9: D147 | URL thật. Claude, tài khoản demo An (người dùng đăng nhập, D147). Khai hồ sơ, lịch rảnh, kỹ năng; bấm F5 ở `/profile`, `/skills`, `/matches`, `/requests`, `/sessions` | Lưu được; F5 ở mọi đường dẫn ra đúng trang | Thủ công |
| TC526 | D122, FR-04–FR-06, NFR-02; tuần 9: D147 | URL thật. Claude. A là An, B là Bình (tài khoản demo, ghép được hai chiều; người dùng đăng nhập; D147). Bản đầu: người làm và một bạn có email trường. A thấy B ở S05, gửi yêu cầu; B mở S08; B chấp nhận; cả hai mở S09 | Gửi, chấp nhận thành công. Trước khi chấp nhận, S08 của B không có địa điểm/link. S09 của mỗi người hiện liên hệ của bên kia và địa điểm/link | Thủ công |
| TC527 | D121, D4, D76; tuần 9: D144, D147 | URL thật. Người dùng đăng nhập admin bằng config var `ADMIN_EMAIL`, `ADMIN_PASSWORD` (D144; bản đầu: `.env.prod` của máy chủ); Claude mở A01, A02, A03 | Vào `/admin/skills`; ba trang mở được; A03 có 6 tài khoản demo | Thủ công |
| TC528 | D120; tuần 9: D142, D143, D147 | Mở `https://<tên miền>` và `http://<tên miền>/login`; xem chứng chỉ trong trình duyệt. Tên miền là địa chỉ herokuapp (D142). *Sửa 2026-12-11 (D147):* Claude kiểm chứng chỉ bằng `curl` (kết quả xác minh chuỗi) và `openssl s_client` (tên chứng chỉ, nơi cấp, hạn dùng), cộng với việc Chrome mở trang `https://` không hiện trang cảnh báo | Chứng chỉ hợp lệ (của Heroku, `*.herokuapp.com`), trình duyệt không cảnh báo; `http://` tự chuyển sang `https://` (Spring Security chuyển, D143) | Thủ công |
| TC529 | D120, D133; tuần 9: D142, D144 | Từ một máy ở mạng khác (ví dụ laptop dùng 4G của điện thoại): `Test-NetConnection <tên miền> -Port` 5432, 8080, 80, 443. Lấy host DB từ `heroku pg:credentials:url -a <app>`, chạy `Test-NetConnection <host DB> -Port 5432`; đối chứng bằng một máy chủ PostgreSQL công khai khác ở cổng 5432 (ví dụ `hh-pgsql-public.ebi.ac.uk`). Nếu cổng của host DB mở: `psql` (trong container DB của máy dev) tới host DB với tài khoản và mật khẩu bịa, một lần `sslmode=require`, một lần `sslmode=disable` (thêm 2026-12-13). Bản đầu có thêm "`ssh` vào máy chủ không dùng khóa"; bỏ vì Heroku không có SSH | Trên tên miền của app: 5432, 8080 không kết nối được; 80, 443 kết nối được. Host DB: hoặc cổng 5432 không kết nối được trong khi máy đối chứng kết nối được; hoặc kết nối được, nhưng mật khẩu sai bị từ chối và kết nối không TLS bị từ chối (D144, sửa 2026-12-13). Lịch sử: bản đầu ghi "kết nối được, mật khẩu sai bị từ chối" theo tài liệu Heroku; ngày 2026-12-10 sửa thành "không kết nối được" sau lần đo từ máy dev; ngày 2026-12-13 đo từ 4G thì kết nối được, nên nhận cả hai trường hợp, miễn DB không cho vào khi sai mật khẩu hay không mã hóa | Lệnh |
| TC530 | D119, D74; tuần 9: D144, D145 | Trong dyno tạm (D145; bản đầu chạy `psql` trong container `postgres:17` của máy dev, không dùng được vì mạng của máy dev không tới được DB Heroku, D144): `heroku run:detached --size=basic -a <app> 'psql $DATABASE_URL -tAc ''SELECT datctype FROM pg_database WHERE datname = current_database()'''`, đọc kết quả bằng `heroku logs --dyno <run.N> -a <app>`. Admin thêm kỹ năng "TIẾNG ANH" vào nhóm của "Tiếng Anh" ở A01 | Locale `en_US` UTF-8 (`en_US.UTF-8` hoặc `en_US.utf8`, hai cách viết tên cùng một locale của glibc), không phải `C`. Thêm "TIẾNG ANH": 409 trùng tên (so không phân biệt hoa thường với chữ có dấu chạy đúng trên Heroku Postgres), danh mục không đổi | Lệnh, thủ công |

## F. Trình duyệt và điểm nhỏ giao diện (bước 6, 7)

| Mã | Nguồn | Đầu vào | Mong đợi | Loại |
| --- | --- | --- | --- | --- |
| TC531 | D128, NFR-08; tuần 9: D147 | Bước 6, Chrome bản mới nhất, URL thật. Claude kiểm qua Claude in Chrome; người dùng bật thanh thiết bị của DevTools (360 px, 1280 px) và đăng nhập; chế độ tối do Claude bật bằng đổi điều kiện `prefers-color-scheme` của CSS; dữ liệu từ `du_lieu_nfr08.sql` (D147). Mỗi màn S01–S10, A01–A03 ở 1280 px và 360 px (DevTools giả lập thiết bị), chế độ sáng và tối: mở trang, làm thao tác chính (S01 đăng nhập, S03 lưu hồ sơ, S04 thêm kỹ năng, S05 đổi tab, S06 xem đánh giá, S07 gửi yêu cầu, S08 chấp nhận, S09 bấm một nút theo trạng thái, S10 tìm, A01 sửa kỹ năng, A02 mở chi tiết, A03 lọc) | 52/52 ô đạt theo tiêu chí D128: đủ nội dung, Console không lỗi; 360 px không cuộn ngang; chế độ tối đọc được mọi chữ; thao tác chính làm được. Ghi số phiên bản; ảnh S05, S09 ở 360 px tối | Thủ công |
| TC532 | D128, NFR-08; tuần 9: D147 | Người dùng. Như TC531, trên Edge, chỉ 13 ô: 13 màn ở 360 px chế độ tối (D147); giả lập 360 px bằng DevTools. *Sửa 2026-12-11 (D147):* Claude kiểm qua extension Claude cài trên Edge, cùng cách như TC531; người dùng bật thanh thiết bị của DevTools và tự đăng nhập | 13/13 ô đạt theo tiêu chí D128. Ghi số phiên bản; ảnh S05, S09 | Thủ công |
| TC533 | D128, NFR-08; tuần 9: D147 | Người dùng. Như TC532, trên Firefox: chỉ 13 ô, 13 màn ở 360 px chế độ tối (D147, sửa 2026-12-11; bản đầu: như TC531, đủ 52 ô); giả lập 360 px bằng Responsive Design Mode, chế độ tối bằng nút giả lập màu tối ở khung Rules của Inspector | 13/13 ô đạt theo tiêu chí D128. Ghi số phiên bản; ảnh S05, S09 | Thủ công |
| TC534 | D128 (Q8), D120; tuần 9: D147 | Người dùng (cần DevTools). Chrome, DevTools Network, bật "Disable cache", không giả lập mạng chậm; mở `https://<tên miền>/login` 3 lần. *Sửa 2026-12-11 (D147):* Claude đo qua extension, khi chưa đăng nhập: 3 lần tải lại bỏ qua cache (Ctrl+Shift+R). Mỗi lần đọc "Load" (`loadEventStart` của Navigation Timing) và "transferred" (tổng `transferSize` của trang và các tài nguyên), kèm điều kiện không tài nguyên nào có `transferSize` bằng 0. `Content-Encoding` đọc từ header của file JS chính | Ghi "Load" và "transferred" của 3 lần, báo cáo trung vị. File JavaScript chính được tải ở dạng nén: phản hồi có `Content-Encoding` (`zstd` hoặc `gzip`), dung lượng tải nhỏ hơn nhiều so với 564 kB | Thủ công |
| TC535 | D129 (1), README kiểm thử tuần 6 | Bước 7. DevTools Accessibility: S04, hai ô chọn kỹ năng để thêm; A01, các nút "Đổi tên nhóm" | Hai ô ở S04 có tên trợ năng khác nhau, nói rõ danh sách dạy hay muốn học. Mỗi nút "Đổi tên nhóm" ở A01 có tên trợ năng chứa tên nhóm của nó | Thủ công |
| TC536 | D129 (1) | Bước 7. An mở `/users/{Bình}/request?type=TWO_WAY`, rồi tới `/users/{Bình}/request?type=ONE_WAY` (cùng người nhận); bấm Back, Forward của trình duyệt | Loại đang chọn ở S07 đổi theo `?type` của địa chỉ sau mỗi lần Back, Forward | Thủ công |
| TC537 | D129 (1) | Bước 7. S08: Bình chấp nhận một yêu cầu ở tab "Đã nhận" (hiện thông báo thành công), rồi sang `box=sent` bằng menu "Yêu cầu" và bằng nút Back. DevTools giả mạng chậm: bấm nút ở hai thẻ liên tiếp. So "Bạn học/Bạn dạy" của một yêu cầu `TWO_WAY` ở S08 với S09 | Thông báo của tab cũ không còn sau khi đổi `box` bằng mọi cách. Thẻ đầu xong không mở khóa thẻ sau khi lệnh của thẻ sau chưa xong. "Bạn học/Bạn dạy" ở S08 trùng S09 ở cả hai tab | Thủ công |
| TC538 | D129 (2) | Bước 7. DevTools giả mạng chậm, mở một trang có `PageSkeleton`; xem cây Accessibility | Vùng đang tải có `role` và tên trợ năng được trình đọc màn hình đọc ra | Thủ công |
| TC539 | D129 (3) | Bước 7. Ở 1280 px bấm Ctrl+B; chỉ dùng chuột | Không lúc nào thanh bên bị ẩn mà màn hình không có nút để mở lại | Thủ công |
| TC540 | D129 (4) | Bước 7. Admin thêm kỹ năng có tên dài 100 ký tự; Giang khai dạy kỹ năng đó; Chi tìm ở S10 theo kỹ năng này, xem ở 360 px | Tên kỹ năng xuống dòng, đọc được hết, không bị cắt; trang không cuộn ngang | Thủ công |
| TC541 | D129 (5) | Bước 7. Đọc `frontend/src/index.css` | Không còn biến `--chart-*` mang màu xám mặc định do CLI sinh | Thủ công |
| TC542 | D129 (6) | Bước 7. `grep -rn "Close" frontend/src`; mở một hộp thoại có `DialogFooter` dùng nút đóng mặc định (nếu có) | Không còn chữ "Close" hiện cho người dùng; nút đóng mặc định ghi "Đóng" | Thủ công |
| TC543 | Lỗi 1 tìm ra khi chạy TC537 (2026-12-07) | Bước 7. S08, Bình đang ở tab "Đã nhận". (a) Bấm chuột vào tab "Đã gửi"; đếm `history.length` trước và sau; bấm Back một lần. (b) Bàn phím: đưa focus vào tab "Đã nhận", nhấn mũi tên phải, rồi nhấn Enter | (a) `history.length` tăng đúng 1; Back một lần về tab "Đã nhận". (b) Mũi tên chỉ chuyển focus sang tab "Đã gửi", địa chỉ và nội dung chưa đổi; Enter mới đổi tab và thêm đúng một mục lịch sử | Thủ công |
| TC544 | Lỗi 2, 3 tìm ra khi chạy TC540 (2026-12-07) | Bước 7. Dữ liệu như TC540. Chi mở S10 ở 360, 640, 1024 và 1280 px; mở ô "Kỹ năng người đó dạy", gõ "Kubernetes", chọn kỹ năng tên dài, bấm "Tìm". Làm lại bước mở và chọn với ô thêm kỹ năng dạy ở S04, không lưu | Trong danh sách để chọn, tên xuống dòng và đọc được hết. Sau khi chọn: tên trong ô lọc cắt bằng dấu "…" trong bề rộng của ô; ô "Tên" và nút "Tìm" rộng như khi chưa chọn; không phần nào của form vượt mép thẻ; trang không cuộn ngang ở cả bốn bề rộng | Thủ công |

---

## Truy vết quyết định → ca

| Quyết định | Ca |
| --- | --- |
| D116 (phạm vi) | Cả bộ ca; phần không làm ở mục "Không kiểm ở tuần 8" |
| D117 (quy ước kiểm thử) | TC522; mọi lớp test mới có ít nhất một lần làm hỏng code (README kiểm thử tuần 8) |
| D118, D133 (nơi chạy; từ 10/12 là D142 của tuần 9) | TC529 |
| D119 (DB, `LC_CTYPE`) | TC530 |
| D120 (đóng gói) | TC523, TC525, TC528, TC529, TC534 |
| D121 (cấu hình, bí mật) | TC522, TC523, TC524, TC527 |
| D122 (smoke test, hướng dẫn) | TC523–TC527 |
| D123 (quét phân quyền) | TC501–TC507 |
| D124 (quét riêng tư) | TC508–TC511 |
| D125 (hàng đợi báo cáo) | TC512 |
| D126 (kịch bản xuyên tuần) | TC513–TC516 |
| D127 (NFR-03) | TC517–TC521 |
| D128 (NFR-08, tải trang đầu) | TC531–TC534 |
| D129 (điểm nhỏ giao diện) | TC535–TC542; TC543, TC544 cho các lỗi tìm ra khi kiểm tay các điểm này |
| D130 (đồng thời D74) | Không có ca: giữ là hạn chế |
| D131 (đồng bộ tài liệu) | Không có ca TC: kiểm bằng grep khi đối chiếu cuối tuần |
| D132 (hạn chế) | TC521 (một seed, một máy), TC534 (gói không tách) |
| NFR-01 | TC501–TC507, TC514 |
| NFR-02 | TC508–TC512, TC526 |
| NFR-03 | TC517–TC521 |
| NFR-08 | TC531–TC533 |
| R47 | TC522–TC530 |
| R49 | TC513–TC516 (thay cho E2E qua giao diện), TC531–TC533 |

## Không kiểm ở tuần 8

- FR-12, FR-13, FR-15, FR-16 (khảo sát), FR-23: không làm (D116), ghi vào phần hạn chế.
- NFR-07 (dựng lại từ repo sạch theo README): tuần 9. Tuần 8 chỉ viết hướng dẫn deploy (D122).
- Kiểm thử giao diện tự động (Playwright): không làm (D116, Q5).
- Hai tình huống đồng thời của D74: giữ là hạn chế (D130).
- Tải đồng thời nhiều người dùng trên máy chủ: không đo (D132). NFR-03 chỉ đo đơn luồng trên máy dev (D127).
- Trình đọc màn hình thật: TC535, TC538 chỉ đọc cây Accessibility của DevTools, như tuần 6–7.

## Những điểm tài liệu chưa quy định rõ (phát hiện khi viết ca)

| # | Chỗ chưa rõ | Ca liên quan | Cách xử lý |
| --- | --- | --- | --- |
| ⚠1 | Kế hoạch bước 2 ghi kiểm `SHOW lc_ctype`, nhưng PostgreSQL 17 không còn tham số này | TC530 | **Đã chốt vào D119:** đọc `datctype` trong `pg_database`. Đã chạy thử trên máy dev ngày 2026-12-04: `en_US.utf8` |
| ⚠2 | `docker-compose.prod.yml` và `docker-compose.yml` cùng thư mục nên mặc định cùng tên project: chạy bản prod trên máy dev sẽ đè container `db` của dev | TC523 | **Đã chốt vào D120:** compose prod có tên project riêng (`name:`); TC523 kiểm DB dev còn nguyên |
| ⚠3 | Q8 dựa vào bản gzip 172 kB, nhưng Caddy không tự nén phản hồi | TC534 | **Đã chốt vào D120:** Caddyfile có `encode zstd gzip`; TC534 kiểm header `Content-Encoding` |
| ⚠4 | Kiểm "không vào được 5432, 8080" trên máy dev sẽ sai nếu compose dev hoặc backend dev đang chạy | TC523 | TC523 tắt hai thứ này trước khi kiểm, bật lại sau khi xong |
| ⚠5 | Đo NFR-03 gọi `GET /api/matches` với `type` và `limit` nào | TC521 | **Đã chốt vào D127:** `type=TWO_WAY&limit=5` |
| ⚠6 | Máy dev cần hai bộ biến (Mailpit cho dev, Gmail cho bản prod chạy thử) | TC523 | Chốt ở Bước 1 (D121), trước khi code bước đó |
| ⚠7 | Dữ liệu mẫu tuần 7 dùng liên hệ "0901000001", "Zalo: An", dễ trùng với dữ liệu khác khi so chuỗi con | TC508–TC511 | Nhóm B đặt dấu hiệu riêng bằng `PUT /api/me` (bảng "Dấu hiệu riêng tư"), không sửa `ExchangeTestData` (D117) |
| ⚠8 | Một số dòng của bảng phân quyền đổi danh mục kỹ năng, mà `TRUNCATE users` không xóa danh mục | TC505, TC516 | Test khôi phục danh mục sau khi chạy và kiểm danh mục giống hệt trước (D123) |
| ⚠9 | Phát hiện ở Bước 4 (2026-12-05), khi TC514 đỏ ở lần chạy đầu. `TestAccounts.activeStudent` chỉ đổi `status` sang `ACTIVE` bằng SQL, `email_verified_at` vẫn NULL, nên mở khóa Bình trả `PENDING_VERIFICATION`. Code đúng theo R06; dữ liệu mẫu lệch thực tế | TC514 | **Người dùng chốt 2026-12-05:** tài khoản `ACTIVE` của dữ liệu mẫu coi như đã xác thực email. TC514 đặt `email_verified_at` cho An và Bình khi dựng dữ liệu; assert giữ nguyên, `ExchangeTestData` không sửa (D117) |
