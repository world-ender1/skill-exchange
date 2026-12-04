# Ca kiểm thử tuần 7 – Đánh giá, admin xử lý báo cáo sự cố, khóa tài khoản

Mục đích: liệt kê trước các ca kiểm thử cho chức năng tuần 7 (FR-07 đánh giá và Reputation từ dữ liệu thật, FR-09 phần quản trị, FR-08 phần tài khoản), viết **chỉ từ tài liệu**, trước khi có code. Code tuần 7 phải làm các ca này pass. Ca nào thấy sai thì sửa tài liệu trước rồi mới sửa ca, không sửa ca cho khớp code.

Viết ngày 2026-11-27, sau khi chốt D102–D115. Mã ca bắt đầu từ TC401 để không trùng tuần 3 (TC01–TC93), tuần 4 (TC101–TC185), tuần 5 (TC201–TC264) và tuần 6 (TC301–TC361).

## Nguồn

Khi các nguồn khác nhau, nguồn mới hơn đúng: quyết định tuần 7 > quyết định tuần 3–6 > thiết kế tuần 2 > spec tuần 1.

| Ký hiệu | Tài liệu |
| --- | --- |
| Spec 4.3, 6.2, 6.3, 7.1 | `docs/tuan_1/Phan_tich_yeu_cau_Skill_Exchange_Tuan_1.md`: Reputation, trạng thái, quy tắc đánh giá và phân quyền, unit test nhóm 5 |
| FR-07, FR-08, FR-09, NFR-02, NFR-08, NFR-09 | Spec tuần 1, mục 3 và 7 |
| TK 4.3, 4.5, 4.8–4.10, 5.2, 6.1 | `docs/tuan_2/Tuan_2_Thiet_ke.md`: API, sơ đồ trạng thái phiên, danh sách màn hình |
| D13, D18, D24, D37, D38, D44, D45, D76, D81 | Quyết định tuần 3–6 |
| D86–D96, bảng 2.1–2.3 | `docs/tuan_6/Quyet_dinh_tuan_6.md` |
| D102–D115, bảng 5.1–5.3 | `docs/tuan_7/Quyet_dinh_tuan_7.md` (5.1 câu báo lỗi, 5.2 dạng response, 5.3 bảng trạng thái × hành động bổ sung) |
| R06, R37, R40, R41, R44, R45, R52 | `docs/ra_soat/Bao_cao_ra_soat.md` |

**Loại:**
- **Tích hợp**: `@SpringBootTest` trên DB test `skillexchange_test` (D39), kế thừa `IntegrationTestBase`, giả giờ bằng `MutableClock`.
- **Thủ công**: kiểm bằng trình duyệt (DevTools) hoặc dòng lệnh.

**Quy ước:**
- "400 `errors` `x`" nghĩa là 400, `detail` "Dữ liệu không hợp lệ", `errors` có phần tử `field` = `x` với `message` đúng bảng 5.1. Ca chỉ ghi `detail` thì response không có `errors`.
- "Dữ liệu không đổi" nghĩa là các dòng liên quan trong DB (phiên: mọi cột kể cả `version`; báo cáo: mọi cột; tài khoản: `status`, `email_verified_at`) và số dòng `reviews`, `incident_reports` giống trước lệnh.
- Số thực so bằng dung sai $10^{-9}$ (D36); giá trị dùng trong test là biểu thức ghi kèm.
- Dựng yêu cầu, phiên, báo cáo, đánh giá cho một ca thì đi qua API (trừ khi ca ghi "bằng SQL"), để dữ liệu đúng như service tạo. Bước 3 khóa tài khoản bằng SQL vì API khóa có ở bước 5.

## Dữ liệu mẫu dùng chung

**Người dùng:** như ca kiểm thử tuần 6 (đều `STUDENT`, `ACTIVE` trừ khi ghi khác; chưa khai lịch rảnh, hình thức học):

| Tên | Dạy (trình độ) | Muốn học (mục tiêu) | Liên hệ |
| --- | --- | --- | --- |
| An | Tiếng Anh (3) | Java (3), Python (trống) | `phone` "0901000001", `contactInfo` "Zalo: An" |
| Bình | Kotlin (3) | Tiếng Anh (trống), Figma (trống) | `phone` NULL, `contactInfo` "Facebook: Bình" |
| Chi | Java (2) | Kotlin (trống) | trống |
| Giang | Java (4) | – | trống |
| Dung | Java (2) | – | `PENDING_VERIFICATION`, `email_verified_at` NULL |
| Em | Java (2) | – | `LOCKED`; có vé cấp trước khi bị khóa |
| Admin | – | – | `role = ADMIN` |

Theo V2: Java–Kotlin liên quan ($Sim$ = 0.5). Nên: An–Bình ghép hai chiều (An học Java từ Kotlin của Bình, Bình học Tiếng Anh từ An); Chi học Kotlin từ Bình là một chiều (Bình không học gì Chi dạy); An học Java từ Chi là một chiều (Chi không học gì An dạy).

**Mốc giờ:** T0 = `2026-11-18T08:00:00Z`, S = `2026-11-20T12:00:00Z` như tuần 6.

**Yêu cầu mẫu R0** (An gửi Bình, `ONE_WAY`, Java, giờ hẹn S, 90 phút, `ONLINE`, `locationOrLink` "https://meet.google.com/abc-defg-hij"): như tuần 6. **Q0** = Chi gửi Bình `ONE_WAY`, `senderLearnSkillId` = Kotlin, các trường khác như R0.

**Phiên mẫu:**
- **P**: phiên sinh ra khi Bình chấp nhận R0 lúc T1 = T0 + 1 giờ. An là người gửi, Bình là người nhận.
- **P hoàn thành**: P đi qua API: đồng hồ S − 15 phút Bình `start`; S + 90 phút An `complete`; S + 91 phút Bình `complete` → `COMPLETED`, `completed_at` = S + 91 phút.
- **W**: P đi qua API tới `WAITING_CONFIRMATION`: S − 15 phút Bình `start`; S + 90 phút An `complete` (`first_completed_by` = An); S + 100 phút Bình gửi báo cáo `{"reason": "An chưa dạy xong"}`. Báo cáo này là **B1**.
- **Phiên Q** của Chi–Bình: sinh từ Q0 như P sinh từ R0.
- Mốc đánh giá TR = S + 2 giờ; mốc admin chốt TA = S + 1 ngày.

## Tổng quan

| Nhóm | Bước | Số ca | Mã | Ý nghĩa |
| --- | --- | --- | --- | --- |
| A. Gửi đánh giá | 2 | 10 | TC401–TC410 | `POST /api/sessions/{id}/reviews`: dữ liệu, trạng thái phiên, quyền, một lần mỗi người (D103, D104) |
| B. Đánh giá nhận được, Reputation | 3 | 8 | TC411–TC418 | `GET /api/users/{id}/reviews`, làm tròn, riêng tư, Reputation qua `/api/matches` (D105, D106) |
| C. Admin xử lý báo cáo | 4 | 11 | TC419–TC429 | Hàng đợi, chi tiết kèm liên hệ, chốt hai hướng, khóa lạc quan (D107, D108) |
| D. Tài khoản | 5 | 9 | TC430–TC438 | Danh sách, khóa, mở khóa, hiệu lực ngay, ghi đè khi chạy chồng (D109, D110) |
| E. Giao diện | 7–10 | 7 | TC439–TC445 | S09, S06, A02, A03, menu admin (D111–D113) |
| **Tổng** | | **45** | | |

Bước 1 (Entity `Review`) không có ca TC: test riêng `ReviewMappingTest` của bước. Bước 6 (điểm nhỏ backend của D113) không có ca mới: toàn bộ test cũ xanh là đủ.

## A. Gửi đánh giá – `POST /api/sessions/{id}/reviews` (bước 2)

| Mã | Nguồn | Đầu vào | Mong đợi | Loại |
| --- | --- | --- | --- | --- |
| TC401 | D104, D103, D92 | P hoàn thành. Đồng hồ TR: An gửi `{"rating": 5, "comment": "  Bạn giảng dễ hiểu  "}`; An và Bình `GET /api/sessions/{P}`. Đồng hồ TR + 1 giờ: Bình gửi `{"rating": 4}`; Bình `GET` phiên | An: 201, không có header `Location`, body đúng 5 khóa `{id, sessionId, rating, comment, createdAt}` (bảng 5.2): `sessionId` = P, `rating` 5, `comment` "Bạn giảng dễ hiểu", `createdAt` = TR. DB: `reviewer_id` = An, `reviewee_id` = Bình, `created_at` = TR (từ `Clock`, không phải giờ máy). `version` của phiên không đổi. An thấy `myReviewed` true, Bình thấy false. Bình: 201, `comment` null; DB `reviewee_id` = An, `created_at` = TR + 1 giờ; Bình thấy `myReviewed` true | Tích hợp |
| TC402 | D104 (Q7, ⚠1), bảng 5.1 | P hoàn thành. An gửi lần lượt `rating`: 0, 6, -1, 4.5, `"4.5"` (chuỗi), `null`; rồi `{"rating": 4.0}`. Bình gửi `{"rating": "1"}` (chuỗi) | 0, 6, -1, 4.5, `"4.5"`: 400 `errors` `rating` "Số sao từ 1 đến 5". `null`: 400 `errors` `rating` "Chưa chọn số sao". Sáu lệnh này không tạo dòng nào. `4.0`: 201, `rating` 4, DB `rating` = 4. Bình: 201, `rating` 1 (chuỗi số được đọc như số) | Tích hợp |
| TC403 | D104, D103, D24 | P hoàn thành. An gửi: không có body; `{}`; `{"comment": "Tốt"}`; `{"rating": true}`; `{"rating": "abc"}`; `{"rating": 6, "comment": <1001 ký tự>}` | Không body: 400 "Nội dung JSON không đọc được", không có `errors`. `{}` và `{"comment": "Tốt"}`: 400 `errors` `rating` "Chưa chọn số sao". `true` và `"abc"`: 400 "Nội dung JSON không đọc được", không có `errors`. Lệnh cuối: 400, `errors` có cả `rating` lẫn `comment` (Bean Validation trả cùng lúc). Không có dòng `reviews` nào | Tích hợp |
| TC404 | D104, D103 (R45) | P hoàn thành. An gửi `rating` 5 với `comment` 1001 ký tự; An gửi `rating` 5 với `comment` = 1000 ký tự kèm hai dấu cách ở mỗi đầu. Bình gửi `{"rating": 3, "comment": "   "}` | 1001: 400 `errors` `comment` "Nhận xét dài tối đa 1000 ký tự", không có dòng mới. 1000 kèm dấu cách: 201, `comment` dài 1000 (đếm sau khi cắt). Bình: 201, `comment` null, DB `comment` NULL | Tích hợp |
| TC405 | D104, bảng 5.3, spec 6.3, spec 7.1 nhóm 5 | Sáu phiên An–Bình, mỗi phiên dựng riêng: `SCHEDULED`; `IN_PROGRESS`; `WAITING_CONFIRMATION` không có báo cáo; W (có báo cáo `OPEN`); `CANCELLED` từ `SCHEDULED`; `CANCELLED` từ `IN_PROGRESS`. Trên mỗi phiên: An và Bình gửi `{"rating": 5}` | Mọi lệnh 409 "Chỉ đánh giá được phiên đã hoàn thành". Không có dòng `reviews`; dữ liệu các phiên, báo cáo không đổi | Tích hợp |
| TC406 | D104, spec 6.3, spec 7.1 nhóm 5 | P hoàn thành. An gửi `{"rating": 5, "comment": "Lần đầu"}`; An gửi `{"rating": 1, "comment": "Lần hai"}`; Bình gửi `{"rating": 4}` | Lần đầu 201. Lần hai: 409 "Bạn đã đánh giá phiên này"; vẫn đúng một đánh giá của An cho phiên này, `rating` 5, `comment` "Lần đầu" (không sửa được, R45). Bình: 201 (mỗi bên độc lập) | Tích hợp |
| TC407 | D103, D104, D87, D38 | P hoàn thành; Chi gửi `{"rating": 5}` vào P. Phiên An–Bình `SCHEDULED`: Chi gửi `{"rating": 5}`. An gửi `{"rating": 5}` vào `{id}` 99999 và "abc". An gửi `{"rating": 0}` vào 99999. Chi gửi `{"rating": 0}` vào P | Chi vào P: 403 "Bạn không tham gia phiên này". Chi vào phiên `SCHEDULED`: 403 (403 trước 409). 99999: 404 "Không tìm thấy phiên". "abc": 400. `rating` 0 vào 99999: 400 (400 trước 404). Chi `rating` 0 vào P: 400 (400 trước 403). Không có dòng `reviews` nào | Tích hợp |
| TC408 | D103, D44, D13 | P hoàn thành. Gửi `{"rating": 5}` vào P: không có vé; vé Admin; vé Dung; vé Em | Không vé: 401. Admin, Dung, Em: 403 (ở filter). Không có dòng `reviews` nào | Tích hợp |
| TC409 | D104 (Q8, R37) | P hoàn thành; khóa Bình bằng SQL (`status = LOCKED`). An gửi `{"rating": 2}` vào P | 201; DB `reviewee_id` = Bình. Không xét trạng thái tài khoản bên kia | Tích hợp |
| TC410 | D104, D24 | P hoàn thành. Một kết nối JDBC riêng chèn đánh giá của An cho P (`reviewer_id` = An, `reviewee_id` = Bình, `rating` 3) nhưng **chưa commit**. An gửi `{"rating": 5}` vào P (lệnh chèn đứng chờ ở `UNIQUE (session_id, reviewer_id)`); đợi tới khi `pg_stat_activity` cho thấy lệnh của An đang chờ khóa; commit kết nối riêng (⚠2) | An: 409 "Dữ liệu xung đột với dữ liệu đã có" (lưới D24), không 500. Vẫn đúng một đánh giá của An cho P, `rating` 3 | Tích hợp |

## B. Đánh giá nhận được và Reputation (bước 3)

| Mã | Nguồn | Đầu vào | Mong đợi | Loại |
| --- | --- | --- | --- | --- |
| TC411 | D105 | Bình chưa có đánh giá nào. Chi gọi `GET /api/users/{Bình}/reviews` | 200, body đúng 3 khóa: `ratingAverage` null, `reviewCount` 0, `reviews` [] | Tích hợp |
| TC412 | D105, D103, NFR-02 | Ba phiên An–Bình `COMPLETED` (dựng nối tiếp qua API, mỗi lần An gửi R0 với giờ hẹn mới; đồng hồ đi tới sau phiên cuối). Đồng hồ TX: An đánh giá phiên 1 `{"rating": 5, "comment": "Tốt"}`. Đồng hồ TX + 1 giờ: An đánh giá phiên 2 `{"rating": 4}` rồi phiên 3 `{"rating": 4}`. Chi gọi `GET /api/users/{Bình}/reviews` | 200: `ratingAverage` 4.333 (13/3 làm tròn 3 chữ số), `reviewCount` 3. `reviews` theo thứ tự: đánh giá phiên 3, phiên 2 (cùng `createdAt` TX + 1 giờ nên `id` giảm dần), phiên 1. Mỗi phần tử đúng 5 khóa `{id, rating, comment, createdAt, reviewer}`; `reviewer` đúng 2 khóa `{id, fullName}` của An. Không có khóa `sessionId`, `email`, `phone`, `contactInfo`; body không chứa email của An, "0901000001", "Zalo: An" | Tích hợp |
| TC413 | D105 (TK 4.5) | (a) Hai phiên An–Bình `COMPLETED` và phiên Q `COMPLETED`: An đánh giá Bình 5 và 5, Chi đánh giá Bình 4. (b) Dữ liệu mới: hai phiên An–Bình `COMPLETED`, Bình đánh giá An 5 và 4. Chi gọi `GET /api/users/{Bình}/reviews` ở (a), `GET /api/users/{An}/reviews` ở (b) | (a) `ratingAverage` 4.667 (14/3 làm tròn lên), `reviewCount` 3. (b) `ratingAverage` 4.5, `reviewCount` 2 | Tích hợp |
| TC414 | D105, D103, D44, D38 | Chi gọi `GET /api/users/{x}/reviews` với `x` = 99999, Dung, Em, Admin, "abc". Bình gọi của chính mình. Admin, Dung gọi `/api/users/{Bình}/reviews`; gọi không có vé | 99999, Dung, Em, Admin: 404 "Không tìm thấy người dùng" (cùng câu). "abc": 400. Bình xem của mình: 200. Admin, Dung: 403 (ở filter). Không vé: 401 | Tích hợp |
| TC415 | D105 (Q8), D96, TK 4.5 | P hoàn thành và phiên Q `COMPLETED`. An đánh giá Bình `{"rating": 1}`; Chi đánh giá Bình `{"rating": 5}`. Khóa An bằng SQL. Chi gọi `GET /api/users/{Bình}/reviews` và `GET /api/matches?type=ONE_WAY` | Đánh giá: `reviewCount` 2, `ratingAverage` 3.0, `reviews` có cả đánh giá của An (người viết đã bị khóa vẫn hiện, vẫn tính). `/api/matches`: thẻ Bình có `ratingAverage` 3.0, `reviewCount` 2, bằng số ở API đánh giá | Tích hợp |
| TC416 | D105 (Q4), TC76 | Bình đã có một đánh giá (P hoàn thành, An đánh giá). Chi gọi `GET /api/users/{Bình}` | 200, body có đúng 7 khóa `id`, `fullName`, `bio`, `learningMode`, `teachSkills`, `learnSkills`, `availability` (không có `ratingAverage`, `reviewCount`) | Tích hợp |
| TC417 | D106, spec 4.3, D36 | (a) P hoàn thành; An đánh giá Bình `{"rating": 5}`; An gọi `GET /api/matches?type=TWO_WAY`. Cùng dữ liệu: Bình đánh giá An `{"rating": 3}`; Bình gọi `GET /api/matches?type=TWO_WAY`. (b) Dữ liệu mới: P hoàn thành; An đánh giá Bình `{"rating": 1}`; An gọi `GET /api/matches?type=TWO_WAY` | (a) Thẻ Bình phía An: `forward.reputation` = 0.7 × ((5 − 1) / 4) + 0.3 × 1, `ratingAverage` 5.0, `reviewCount` 1. Thẻ An phía Bình: `forward.reputation` = 0.7 × ((3 − 1) / 4) + 0.3 × 1. (b) Thẻ Bình: `forward.reputation` = 0.7 × ((1 − 1) / 4) + 0.3 × 1 | Tích hợp |
| TC418 | D106 (R44), spec 4.3 | Phiên Q `COMPLETED` (Chi học Kotlin từ Bình, một chiều). Bình (người dạy) đánh giá Chi `{"rating": 2}`. An gọi `GET /api/matches?type=ONE_WAY` | Thẻ Chi: `forward.reputation` = 0.7 × ((2 − 1) / 4) + 0.3 × 1, `ratingAverage` 2.0, `reviewCount` 1: điểm người học nhận trong phiên một chiều vẫn tính vào Reputation khi người đó là ứng viên dạy | Tích hợp |

## C. Admin xử lý báo cáo sự cố (bước 4)

| Mã | Nguồn | Đầu vào | Mong đợi | Loại |
| --- | --- | --- | --- | --- |
| TC419 | D108, D103, D38 | Có B1 (trên W). Phiên Q tới `WAITING_CONFIRMATION`, sau đó Chi gửi báo cáo **B2** (B2 tạo sau B1). Admin chốt B1 `{"resolution": "SESSION_COMPLETED", "note": "Đã học đủ"}`. Admin gọi `GET /api/admin/reports?status=OPEN`, `?status=RESOLVED`, không có `status`, `?status=`, `?status=FOO` | `OPEN`: [B2]. `RESOLVED`: [B1] với `resolution` `SESSION_COMPLETED`, `adminNote` "Đã học đủ", `resolvedAt` có giá trị. Không có `status` và `status=`: [B2, B1] (`created_at` giảm dần). `FOO`: 400 "Tham số status có giá trị không hợp lệ: FOO". Mỗi phần tử đúng 9 khóa của `AdminReportItem` (bảng 5.2); `session` đúng 6 khóa `{id, status, type, startAt, sender, receiver}`; `sender`, `receiver`, `reporter` chỉ `{id, fullName}`. Không có khóa `phone`, `contactInfo`, `locationOrLink`, `email` ở bất kỳ đâu | Tích hợp |
| TC420 | D108, NFR-02, D38 | Có B1. Admin gọi `GET /api/admin/reports/{B1}`, `/api/admin/reports/99999`, `/api/admin/reports/abc` | B1: 200, đúng 10 khóa của `AdminReportDetail`: `status` `OPEN`, `reason` "An chưa dạy xong", `reporter` = Bình, `resolution`, `adminNote`, `resolvedAt`, `resolvedBy` null. `session` đúng 18 khóa: `requestId` = R0, `status` `WAITING_CONFIRMATION`, `type` `ONE_WAY`, `startAt` = S, `sender` = {An, `phone` "0901000001", `contactInfo` "Zalo: An"}, `receiver` = {Bình, `phone` null, `contactInfo` "Facebook: Bình"}, `senderLearnSkill` = {Java}, `receiverLearnSkill` null, `durationMinutes` 90, `mode` `ONLINE`, `locationOrLink` "https://meet.google.com/abc-defg-hij", `startedAt` = S − 15 phút, `firstCompletedBy` = mã của An, `completedAt`, `cancelledBy`, `cancelReason`, `cancelledAt` null. Không có khóa `email`. 99999: 404 "Không tìm thấy báo cáo". "abc": 400 | Tích hợp |
| TC421 | D107, D92, D103 | Có B1. Đồng hồ TA: Admin chốt B1 `{"resolution": "SESSION_COMPLETED", "note": "  Hai bên đã học đủ buổi  "}`. An và Bình `GET /api/sessions/{W}` | 200 `AdminReportDetail`: `status` `RESOLVED`, `resolution` `SESSION_COMPLETED`, `adminNote` "Hai bên đã học đủ buổi", `resolvedAt` = TA, `resolvedBy` = {Admin}; `session.status` `COMPLETED`, `completedAt` = TA, `startedAt` và `firstCompletedBy` như trước, `cancelledBy`, `cancelReason`, `cancelledAt` null. DB: phiên `version` tăng 1; báo cáo `resolved_by` = Admin, `resolved_at` = TA. Cả hai người: `status` `COMPLETED`, `resolution` = {`result` `SESSION_COMPLETED`, `adminNote` "Hai bên đã học đủ buổi", `resolvedAt` TA}, `openReport` null, `cancelledBy` null | Tích hợp |
| TC422 | D107 (R40), D92, D94 | Có B1. Đồng hồ TA: Admin chốt B1 `{"resolution": "SESSION_CANCELLED", "note": "Buổi học không diễn ra"}`. An và Bình `GET /api/sessions/{W}`. An gửi báo cáo mới vào W `{"reason": "Báo lại"}` | 200: `session.status` `CANCELLED`, `cancelledBy` = mã Admin, `cancelReason` "Buổi học không diễn ra", `cancelledAt` = TA, `startedAt` và `firstCompletedBy` như trước, `completedAt` null; báo cáo `RESOLVED`, `resolution` `SESSION_CANCELLED`, `adminNote` "Buổi học không diễn ra". An và Bình: `cancelledBy` `ADMIN`, `cancelReason` "Buổi học không diễn ra", `resolution.result` `SESSION_CANCELLED`, `openReport` null. Báo cáo mới: 409 "Chỉ gửi được báo cáo khi phiên đang chờ xác nhận hoàn thành", không có báo cáo `OPEN` nào | Tích hợp |
| TC423 | D107 (Q1), D103, D24, bảng 5.1 | Có B1. Admin chốt B1 lần lượt với: không có body; `{}`; `{"note": "Ghi chú"}`; `{"resolution": "SESSION_COMPLETED"}`; `{"resolution": "SESSION_CANCELLED", "note": "   "}`; `{"resolution": "SESSION_COMPLETED", "note": <1001 ký tự>}`; `{"resolution": "FOO", "note": "x"}`. Chốt `{id}` 99999 với `{}`; 99999 với body hợp lệ; "abc" với body hợp lệ. Cuối cùng chốt B1 `{"resolution": "SESSION_COMPLETED", "note": <1000 ký tự kèm hai dấu cách mỗi đầu>}` | Không body và `FOO`: 400 "Nội dung JSON không đọc được". `{}`: 400, `errors` có cả `resolution` "Chưa chọn cách chốt phiên" lẫn `note` "Chưa nhập ghi chú". `{"note": ...}`: 400 `errors` `resolution`. Thiếu `note` và `note` "   ": 400 `errors` `note` "Chưa nhập ghi chú" (cả chốt hủy, D107). 1001 ký tự: 400 `errors` `note` "Ghi chú dài tối đa 1000 ký tự". Sau các lệnh trên dữ liệu không đổi (B1 `OPEN`, W `WAITING_CONFIRMATION`). 99999 với `{}`: 400 (400 trước 404); 99999 hợp lệ: 404 "Không tìm thấy báo cáo"; "abc": 400. Lệnh cuối: 200, `admin_note` dài 1000 | Tích hợp |
| TC424 | D107, bảng 5.3 | B1 đã được chốt `SESSION_COMPLETED`. Admin chốt B1 lần nữa với `SESSION_COMPLETED`, rồi với `SESSION_CANCELLED` (ghi chú hợp lệ) | Cả hai: 409 "Báo cáo đã được xử lý"; dữ liệu không đổi (phiên vẫn `COMPLETED`, `admin_note` cũ giữ nguyên) | Tích hợp |
| TC425 | D107 (nhánh phòng vệ), bảng 5.3 | Bằng SQL: chèn báo cáo `OPEN` cho một phiên An–Bình `IN_PROGRESS` và cho một phiên An–Bình `COMPLETED` (qua API không có dữ liệu này, D94). Admin chốt mỗi báo cáo `{"resolution": "SESSION_CANCELLED", "note": "x"}` | Cả hai: 409 "Phiên không còn chờ xác nhận"; báo cáo vẫn `OPEN`, dữ liệu phiên không đổi | Tích hợp |
| TC426 | D108, D103, D73, D87 | Có B1. Gọi `GET /api/admin/reports`, `GET /api/admin/reports/{B1}`, `POST /api/admin/reports/{B1}/resolve` (body hợp lệ): không có vé; vé An. Admin gọi `GET /api/sessions/{W}` | Không vé: 401 (ba lệnh). An: 403 (ba lệnh). Admin `GET /api/sessions/{W}`: 403 (admin chỉ xem phiên qua báo cáo; test D87 tuần 6 giữ nguyên). B1 vẫn `OPEN` | Tích hợp |
| TC427 | D104, D107 | Có B1; Admin chốt `SESSION_COMPLETED`. An gửi `{"rating": 5}` vào W; Bình gửi `{"rating": 4}` vào W; hai bên `GET` phiên | Cả hai 201; cả hai thấy `myReviewed` true (phiên do admin chốt hoàn thành đánh giá được) | Tích hợp |
| TC428 | D106, D107, spec 4.3, D36 | Hai bộ dữ liệu riêng, mỗi bộ chỉ có W là phiên của An–Bình, chưa có đánh giá: (a) Admin chốt B1 `SESSION_CANCELLED`; (b) Admin chốt B1 `SESSION_COMPLETED`. Mỗi bộ: An và Bình gọi `GET /api/matches?type=TWO_WAY` | (a) Thẻ Bình phía An và thẻ An phía Bình: `forward.reputation` = 0.7 × 0.5 + 0.3 × 0 (phiên đã bắt đầu rồi bị admin hủy được tính cho cả hai bên). (b) Cả hai thẻ: 0.7 × 0.5 + 0.3 × 1 | Tích hợp |
| TC429 | D107 (khóa lạc quan) | Có B1, `version` của W là v. Một kết nối JDBC riêng làm thay một lệnh chốt (phiên → `COMPLETED`, `completed_at`, `version` = v + 1; B1 → `RESOLVED`, `resolution` `SESSION_COMPLETED`, `admin_note` "Tab 1", `resolved_by` = Admin, `resolved_at`) nhưng **chưa commit**. Admin gọi chốt B1 `{"resolution": "SESSION_CANCELLED", "note": "Tab 2"}`; đợi tới khi `pg_stat_activity` cho thấy lệnh của admin đang chờ khóa; commit kết nối riêng (⚠2) | Admin: 409 "Dữ liệu vừa được thay đổi, hãy tải lại", không 500. Phiên `COMPLETED`, `version` = v + 1, `cancel_reason` NULL; B1 `RESOLVED` với `admin_note` "Tab 1" (không có ghi đè của lệnh thứ hai) | Tích hợp |

## D. Tài khoản – danh sách, khóa, mở khóa (bước 5)

| Mã | Nguồn | Đầu vào | Mong đợi | Loại |
| --- | --- | --- | --- | --- |
| TC430 | D110, D37, D38, D45 | Dữ liệu riêng của ca (không dùng dữ liệu mẫu chung, chỉ có Admin), tạo bằng SQL theo thứ tự, `created_at` tăng dần: S1 "Lê Thị Ánh", email `le.anh@<đuôi trường>`, `ACTIVE`; S2 "Nguyễn Văn Anh", `nguyen.vananh@<đuôi trường>`, `ACTIVE`; S3 "Trần 50%_Giảm", `tran.giam@<đuôi trường>`, `LOCKED`; S4 "Võ Bảo", `vo.bao@<đuôi trường>`, `PENDING_VERIFICATION`, `email_verified_at` NULL. Admin gọi `GET /api/admin/users` với: không tham số; `q=ÁNH`; `q=anh`; `q=NGUYEN.VAN`; `q=%`; `q=_`; `q=\`; `q=%20%20%20` (chỉ khoảng trắng); `q` = 255 chữ "x"; `q` = 256 chữ "x"; `status=LOCKED`; `q=anh&status=ACTIVE`; `status=FOO`; `status=` | Không tham số: [S4, S3, S2, S1] (`created_at` giảm dần), không có Admin; mỗi phần tử đúng 6 khóa `{id, email, fullName, status, emailVerifiedAt, createdAt}`, S4 có `emailVerifiedAt` null; không có khóa `phone`, `contactInfo`. `ÁNH`: [S1] (không phân biệt hoa thường, phân biệt dấu: "Anh" của S2 không khớp). `anh`: [S2, S1] (S1 khớp qua email). `NGUYEN.VAN`: [S2] (chỉ khớp qua email). `%`: [S3]. `_`: [S3]. `\`: []. Chỉ khoảng trắng: như không tham số. 255 ký tự: 200 []. 256 ký tự: 400 `errors` `q` "q dài tối đa 255 ký tự". `LOCKED`: [S3]. `anh` + `ACTIVE`: [S2, S1]. `FOO`: 400 "Tham số status có giá trị không hợp lệ: FOO". `status=`: như không tham số | Tích hợp |
| TC431 | D110 | Dữ liệu riêng: bằng SQL chèn 55 sinh viên `ACTIVE` với `created_at` cách nhau 1 phút. Admin gọi `GET /api/admin/users` | Đúng 50 phần tử: 50 tài khoản mới nhất, theo `created_at` giảm dần; 5 tài khoản cũ nhất không có. Mảng không bọc, không có khóa báo "còn nữa" | Tích hợp |
| TC432 | D109, D13 (nhận xét 4 của giảng viên) | Bình đăng nhập lấy vé V. Admin `POST /api/admin/users/{Bình}/lock`. Bình dùng vé V gọi `GET /api/me`, `GET /api/matches?type=TWO_WAY`. Bình đăng nhập với mật khẩu đúng, rồi mật khẩu sai | Khóa: 200 `AdminUserItem` của Bình, `status` `LOCKED`; DB `status` `LOCKED`. Vé V: 403 "Tài khoản đã bị khóa" ở cả hai lệnh (ngay request kế tiếp, không chờ vé hết hạn). Đăng nhập mật khẩu đúng: 403; sai: 401 | Tích hợp |
| TC433 | D109 (R06) | (a) Admin khóa Dung, rồi mở khóa Dung. (b) Bình đăng nhập lấy vé V; Admin khóa Bình, rồi mở khóa Bình; Bình dùng vé V gọi `GET /api/me`, `GET /api/matches?type=TWO_WAY` | (a) Khóa: 200, `status` `LOCKED`. Mở khóa: 200, `status` `PENDING_VERIFICATION`, `emailVerifiedAt` null (chưa xác thực email thì không thành `ACTIVE`). (b) Mở khóa: 200, `status` `ACTIVE`, `emailVerifiedAt` như trước khi khóa. Vé V: 200 ở cả hai lệnh | Tích hợp |
| TC434 | D109, bảng 5.3, D38 | Admin gọi: `lock` Em; `lock` Admin; `unlock` An; `unlock` Dung; `unlock` Admin; `lock` và `unlock` `{id}` 99999 và "abc" | `lock` Em: 409 "Tài khoản đã bị khóa". `lock` Admin: 409 "Không thể khóa tài khoản quản trị". `unlock` An, Dung, Admin: 409 "Tài khoản không bị khóa". 99999: 404 "Không tìm thấy tài khoản" (hai lệnh). "abc": 400. Trạng thái mọi tài khoản không đổi | Tích hợp |
| TC435 | D110, D109, D73 | Gọi `GET /api/admin/users`, `POST /api/admin/users/{Chi}/lock`, `POST /api/admin/users/{Em}/unlock`: không có vé; vé An | Không vé: 401 (ba lệnh). An: 403 (ba lệnh). Chi vẫn `ACTIVE`, Em vẫn `LOCKED` | Tích hợp |
| TC436 | D109, D105, spec 6.3 | Bình có một đánh giá nhận được. Admin khóa Bình. An gọi `GET /api/matches?type=TWO_WAY`, `GET /api/users/search?q=<họ tên của Bình>`, `GET /api/users/{Bình}`, `GET /api/users/{Bình}/reviews`. Admin mở khóa Bình; An gọi lại bốn API | Khi khóa: không có thẻ Bình trong gợi ý; Bình không có trong kết quả tìm kiếm; hai API hồ sơ, đánh giá: 404 "Không tìm thấy người dùng". Sau khi mở khóa: Bình xuất hiện lại ở gợi ý và tìm kiếm; hai API kia 200 | Tích hợp |
| TC437 | D109, D96 (R37) | R0 `PENDING` (An gửi Bình) và phiên Q `SCHEDULED` (Chi–Bình). Admin khóa Bình, rồi mở khóa Bình | Sau mỗi lệnh: R0 vẫn `PENDING`, phiên Q vẫn `SCHEDULED`; dữ liệu yêu cầu và phiên không đổi, kể cả `version` | Tích hợp |
| TC438 | D109 (ghi đè khi chạy chồng) | (a) Bình đăng nhập. Một kết nối JDBC riêng `UPDATE users SET status = 'LOCKED'` cho Bình nhưng **chưa commit**. Bình gọi `PUT /api/me` chỉ đổi `bio` thành "Giới thiệu mới" (các trường khác giữ như cũ); đợi tới khi `pg_stat_activity` cho thấy lệnh của Bình đang chờ khóa; commit kết nối riêng. (b) Dữ liệu mới: kết nối riêng `UPDATE users SET bio = 'Bio từ kết nối riêng'` cho Chi, chưa commit. Admin khóa Chi; đợi lệnh của admin chờ khóa; commit (⚠2) | (a) `PUT /api/me` trả 200; DB: `status` `LOCKED` (lệnh lưu hồ sơ không ghi lại `ACTIVE`), `bio` "Giới thiệu mới". Request kế tiếp của Bình: 403. (b) Lệnh khóa 200; DB: `status` `LOCKED`, `bio` "Bio từ kết nối riêng" (lệnh khóa chỉ ghi `status`, không ghi đè `bio` cũ) | Tích hợp |

## E. Giao diện (thủ công, bước 7–10)

| Mã | Nguồn | Đầu vào | Mong đợi | Loại |
| --- | --- | --- | --- | --- |
| TC439 | D111, D79 | Bước 7. Phiên P đã `COMPLETED`. An mở S09 chi tiết P; bấm "Đánh giá Bình"; trong hộp thoại dùng Tab và phím mũi tên chọn sao; bấm "Gửi" khi chưa chọn sao; chọn 4 sao, nhập nhận xét 2 dòng, gửi. Bình mở S09 của P. Xem ở 360 px và chế độ tối | Có nút "Đánh giá Bình". Nhóm sao chọn được hoàn toàn bằng bàn phím, sao tô màu `warning`. Gửi khi chưa chọn sao: câu "Chưa chọn số sao" hiện dưới nhóm sao, hộp thoại vẫn mở (⚠3). Gửi hợp lệ: hộp thông báo "Đã gửi đánh giá.", phiên tải lại, nút biến mất, có dòng "Bạn đã đánh giá phiên này.". Bình vẫn thấy nút "Đánh giá An". Ô nhận xét không cho quá 1000 ký tự. Đọc được ở 360 px và chế độ tối | Thủ công |
| TC440 | D111, D107 | Bước 7. (a) W, Admin chốt hủy với ghi chú "Buổi học không diễn ra"; An mở S09 của W. (b) W khác, Admin chốt hoàn thành; Bình mở S09 | (a) Hộp "Quản trị viên đã chốt phiên: Hủy" kèm ghi chú và thời điểm (giờ máy); hộp "Phiên đã hủy" ghi người hủy là Quản trị viên; không có nút nào. (b) Hộp "Quản trị viên đã chốt phiên: Hoàn thành" kèm ghi chú, thời điểm; có nút "Đánh giá An" | Thủ công |
| TC441 | D113 | Bước 7. S09: DevTools giả mạng chậm, bấm "Hoàn thành" rồi bấm thử các nút khác trong lúc tải lại. Phiên hẹn sau 1 ngày: dùng Tab đi tới nút "Bắt đầu", nhấn Enter, xem cây trợ năng (DevTools Accessibility). Xem tên trợ năng của link địa điểm/link. S07: gửi khi ô địa điểm/link để trống | Trong lúc tải lại mọi nút bị khóa, không có request thứ hai (Network). Nút "Bắt đầu": Tab tới được, có `aria-disabled="true"`, trình đọc màn hình đọc được câu "Mở lúc …"; Enter không gửi request. Link địa điểm có chữ báo mở tab mới trong tên trợ năng. S07: dưới ô địa điểm/link hiện cả lỗi lẫn gợi ý "Người nhận chỉ thấy sau khi chấp nhận" | Thủ công |
| TC442 | D111, NFR-09 | Bước 8. Bình có 3 đánh giá (một đánh giá có nhận xét 2 dòng); Chi chưa có đánh giá. An mở S06 của Bình, so với JSON `GET /api/users/{Bình}/reviews` trong Network; An mở S06 của Chi; DevTools chặn URL `/reviews` rồi mở lại S06 của Bình; xem ở 360 px | S06 Bình: "★ 4.333 · 3 đánh giá" (số đúng như API, không làm tròn lại); danh sách đúng thứ tự API, mỗi dòng có số sao, nhận xét giữ xuống dòng, tên người viết **không** là link, ngày viết. S06 Chi: "Chưa có đánh giá". Chặn `/reviews`: cả trang hiện `LoadError` kèm "Thử lại". 360 px không cuộn ngang | Thủ công |
| TC443 | D112, D108, D107 | Bước 9. Có B1 (`OPEN`) và một báo cáo đã xử lý. Admin mở "Báo cáo sự cố"; đổi bộ lọc; bấm "Xem" ở B1; bấm "Chốt hủy phiên", gửi khi ghi chú trống, rồi nhập ghi chú và gửi. Hai tab cùng mở chi tiết một báo cáo `OPEN` khác: tab 1 chốt hoàn thành, sau đó tab 2 chốt hủy. Xem ở 360 px và chế độ tối | Danh sách mặc định "Chờ xử lý", chỉ có B1; thẻ có mã báo cáo, mã phiên, hai người, người báo cáo, lúc gửi, lý do, `Badge` trạng thái. Chi tiết có điện thoại, liên hệ khác của cả hai người, kỹ năng, giờ, thời lượng, hình thức, địa điểm/link, lúc bắt đầu, người bấm hoàn thành trước. Hộp thoại ghi hệ quả (chốt hủy: tính vào tỉ lệ hoàn thành của cả hai bên). Ghi chú trống: lỗi "Chưa nhập ghi chú" dưới ô, hộp thoại vẫn mở. Chốt xong: hiện kết quả, ghi chú, người chốt, lúc chốt; hai nút chốt biến mất. Tab 2: hiện `detail` 409 rồi tải lại, thấy kết quả của tab 1. Đọc được ở 360 px, chế độ tối | Thủ công |
| TC444 | D112, D109, D110 | Bước 10. Admin mở "Tài khoản"; tìm bằng một phần email của Chi, rồi bằng một phần họ tên; lọc "Đã khóa". Bấm "Khóa" ở Chi, bấm hủy trong hộp thoại; bấm "Khóa" lần nữa và xác nhận. Chi (đang đăng nhập ở trình duyệt khác) bấm sang trang khác. Admin "Mở khóa" Chi (xác nhận). Khóa rồi mở khóa Dung. Dữ liệu 55 tài khoản của TC431: mở trang. Xem ở 360 px và chế độ tối | Tìm theo email và theo tên đều ra Chi. Hủy hộp thoại: không có request, Chi vẫn "Đang hoạt động". Xác nhận: `Badge` "Đã khóa", nút đổi thành "Mở khóa". Chi nhận lỗi 403 ở thao tác kế tiếp. Mở khóa Chi: "Đang hoạt động"; mở khóa Dung: "Chưa xác thực". Không có dòng nào của tài khoản admin. 55 tài khoản: hiện 50 dòng và câu "Chỉ hiện 50 tài khoản mới nhất, hãy tìm để thu hẹp". 360 px: danh sách dạng thẻ, không cuộn ngang | Thủ công |
| TC445 | D112, D76, D81 | Bước 10. Admin đăng nhập; xem menu; gõ `/sessions/1`, `/users/1`. Sinh viên đăng nhập, gõ `/admin/reports`, `/admin/reports/1`, `/admin/users` | Admin vào `/admin/skills`; menu có đúng ba mục theo thứ tự "Danh mục kỹ năng" (`Tags`), "Báo cáo sự cố" (`Flag`), "Tài khoản" (`Users`). Admin gõ trang sinh viên: về `/admin/skills`. Sinh viên gõ trang admin: về `/profile`; menu sinh viên không đổi so với tuần 6 | Thủ công |

---

## Truy vết quyết định → ca

| Quyết định | Ca |
| --- | --- |
| D102 (phạm vi) | Cả bộ ca; FR-14 không có ca mới (xem mục "Không kiểm ở tuần 7") |
| D103 (quyền, thứ tự kiểm, `Clock`, chuỗi, danh sách) | TC401, TC403, TC404, TC407, TC408, TC412, TC414, TC419, TC421, TC423, TC426, TC430, TC435 |
| D104 (gửi đánh giá) | TC401–TC410, TC427 |
| D105 (đánh giá nhận được) | TC411–TC416, TC436 |
| D106 (Reputation, R44, admin chốt hủy) | TC417, TC418, TC428 |
| D107 (chốt phiên) | TC421–TC425, TC427–TC429, TC440, TC443 |
| D108 (hàng đợi, chi tiết, admin chỉ xem phiên qua báo cáo) | TC419, TC420, TC426, TC443 |
| D109 (khóa, mở khóa, hiệu lực ngay, `@DynamicUpdate`) | TC432–TC438, TC444 |
| D110 (danh sách tài khoản) | TC430, TC431, TC435, TC444 |
| D111 (S09, S06) | TC439, TC440, TC442 |
| D112 (A02, A03, menu) | TC443–TC445 |
| D113 (điểm nhỏ tuần 6) | TC441 (phần frontend S09, `Field`); phần backend: toàn bộ test cũ xanh |
| D114 (đồng bộ tài liệu) | Không có ca TC; R53 kiểm bằng bộ kiểm thử ràng buộc tuần 2 (`docs/tuan_2/kiem_thu/`) |
| D115 (hạn chế) | TC406 (không sửa đánh giá), TC428 (admin chốt hủy tính cho cả hai), TC431 (tối đa 50 dòng) |
| R40 (ghi chú bắt buộc khi admin chốt) | TC422, TC423 |
| R41 (danh sách, khóa tài khoản, A03) | TC430–TC435, TC444 |
| R44 (đánh giá là đánh giá đối tác nói chung) | TC418 |
| R45 (không sửa, không xóa, nhận xét ≤ 1000) | TC404, TC406 |
| R52 (`has_rated` suy ra từ dòng `reviews`; admin chỉ xem phiên có báo cáo) | TC401 (`myReviewed`), TC426 |
| R06 (mở khóa theo `email_verified_at`) | TC433, TC444 |
| Spec 7.1 nhóm 5, phần đánh giá | TC405, TC406, TC407 |

## Không kiểm ở tuần 7

- FR-12, FR-13, FR-23 (tuần 8 nếu kịp; tuần 8 chốt không làm, quyết định tuần 8, D116); đo end-to-end `GET /api/matches` (tuần 8, D61, D127); deploy (R47; tuần 8, D118–D122).
- FR-14 (lịch sử trao đổi): coi như đã đáp ứng bằng bộ lọc trạng thái của S08, S09 (D102); dùng lại ca tuần 6 TC359–TC361, không thêm ca.
- Các điểm nhỏ dời sang tuần 8 (D113): S04, S07, S08, A01, `PageSkeleton`, Ctrl+B của `Sidebar`, `Badge`, biến `--chart-*`, nút "Close" của `DialogFooter`; hàng đợi `GET /api/admin/reports` không đọc liên hệ và địa điểm/link (phát hiện ở bước 6). Tuần 8 làm ở D125 (backend) và D129 (giao diện).
- Các hành vi D113 ghi thành quy tắc mà không sửa code (`status=` rỗng, độ dài UTF-16, thời điểm dạng epoch, ô số nguyên vượt `int` hoặc nhận số thực, chuỗi số): không thêm ca, riêng `status=` rỗng có trong TC419, TC430.
- Hình h3_1, h4_2, h4_3 của báo cáo (D114): vẽ lại khi viết báo cáo tuần 7.
- Thứ tự hai lỗi 409 của lệnh chốt (báo cáo không `OPEN` trước phiên không `WAITING_CONFIRMATION`): qua API và qua SQL hợp lệ đều không dựng được báo cáo `RESOLVED` mà phiên còn `WAITING_CONFIRMATION` (CHECK không chặn nhưng mọi đường ghi đều đổi hai bảng cùng lúc), nên không có ca riêng; TC424 và TC425 kiểm từng lỗi.

## Những điểm tài liệu chưa quy định rõ (phát hiện khi viết ca)

| # | Chỗ chưa rõ | Ca liên quan | Cách xử lý trong bộ ca |
| --- | --- | --- | --- |
| ⚠1 | **`rating` dạng chuỗi số** (`"rating": "4"`). D104 ghi "`rating` không phải số (ví dụ `true`) là JSON không đọc được", còn D113 ghi các ô số nguyên **khác** `rating` nhận chuỗi số. Chưa rõ chuỗi `"4"` có tính là "không phải số" (400 "Nội dung JSON không đọc được") hay được nhận thành 4 như các ô khác (Jackson mặc định nhận) | TC402, TC403 | **Đã chốt 2026-11-27 vào D104** theo tiền lệ D113 (các ô số khác đều nhận chuỗi số; Jackson 3.1.5 đọc `"4"` vào ô `BigDecimal` thành 4, đã chạy thử): `"4"` được nhận như 4; `"4.5"` bị từ chối như 4.5; `"abc"`, `true` là JSON không đọc được. Thêm vào TC402, TC403 |
| ⚠2 | Ca tranh chấp chỉ chắc chắn xảy ra khi tự dựng: chạy hai lệnh cùng lúc có thể không lần nào chồng nhau thật | TC410, TC429, TC438 | Dựng như các test `D90`, `D93`, `D94` tuần 6: kết nối JDBC riêng giữ khóa dòng (hoặc giữ bản chèn chưa commit), đợi `pg_stat_activity` cho thấy lệnh của ứng dụng đang chờ khóa rồi mới commit. TC429: dù câu `UPDATE` báo cáo hay phiên chạy trước, lệnh thứ hai phải thua ở `version` của phiên và hoàn tác cả lệnh ghi báo cáo. TC438 (a): `AccountStatusFilter` và service đọc bản `ACTIVE` vì bản khóa chưa commit (READ COMMITTED), đó đúng là tình huống D109 mô tả |
| ⚠3 | D111 không nói giao diện có tự chặn khi chưa chọn sao hay gửi lên để backend báo lỗi | TC439 | Ca chỉ đòi thấy câu "Chưa chọn số sao" dưới nhóm sao và hộp thoại vẫn mở; theo tiền lệ hộp thoại lý do của tuần 6 (backend kiểm, giao diện không kiểm lặp) thì là câu của backend |
| ⚠4 | `users.created_at` do Hibernate ghi theo giờ thật (D18), không theo `Clock`, nên thứ tự danh sách tài khoản phụ thuộc thứ tự tạo trong test | TC430, TC431 | Hai ca dựng tài khoản bằng SQL với `created_at` ghi rõ, không dựa vào giờ máy |
| ⚠5 | Nhánh phòng vệ "Phiên không còn chờ xác nhận" của D107 không dựng được qua API | TC425 | Dựng bằng SQL như TC327 tuần 6 (dữ liệu không thể có qua API, chỉ để chứng minh service vẫn chặn) |
