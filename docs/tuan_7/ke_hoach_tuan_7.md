# KẾ HOẠCH TUẦN 7

Lập ngày 2026-11-27. Áp dụng `docs/tuan_7/Quyet_dinh_tuan_7.md`: D102–D115 (chốt ở Bước 0). Ca kiểm thử: `docs/tuan_7/kiem_thu/ca_kiem_thu.md` (45 ca, TC401–TC445, viết ở Bước 0).

**Phạm vi** (spec 9, dòng tuần 7): FR-07 (đánh giá sau phiên, Reputation từ dữ liệu thật); FR-09 phần quản trị (A02); FR-08 phần còn lại (khóa/mở khóa tài khoản, A03 theo R41); spec 7.1 nhóm 5 phần đánh giá. FR-14 coi như đã đáp ứng bằng bộ lọc trạng thái của S08, S09 (D102). Đóng đợt 4b của rà soát.

**Không làm tuần này:** FR-12, FR-13, FR-23 (tuần 8 nếu kịp; tuần 8 chốt không làm, quyết định tuần 8, D116); đo end-to-end `GET /api/matches` (tuần 8, D61, D127); deploy (R47, đợt 5; tuần 8, D118–D122); các điểm nhỏ tuần 6 nằm ngoài file tuần này đụng tới (tuần 8, D113).

**Khối lượng:** 8 API, 2 màn hình mới (A02, A03), sửa 2 màn hình (S06, S09). Tuần 6 có 12 API, 3 màn hình cộng việc chuyển giao diện.

Quy ước chung:
- **Bước 0 là cổng:** chưa có D102 trở đi và ca kiểm thử thì không code bước nào.
- Backend: package `review` (đánh giá) và `admin` (báo cáo, tài khoản). Test tích hợp kế thừa `IntegrationTestBase`, giả giờ bằng `MutableClock`; mỗi test có `@DisplayName("TCxxx ...")`.
- **Bước 2, 4, 5 làm TDD hai lượt** như tuần 6: lượt TEST viết test, chạy thấy đỏ, người học đọc từng ô của bảng 5.3; lượt CODE viết code cho xanh, không sửa test. Gọi `/buoc-tuan` cho các bước này thì skill dừng sau lượt TEST.
- Sau mỗi bước backend: `git diff --stat -- backend/src/test` để chắc test đã duyệt không bị sửa; `.\mvnw.cmd test` xanh toàn bộ, kể cả test tuần 3–6. Lõi `matching/` không đổi logic; thay đổi duy nhất trong package `matching` là cho hàm làm tròn dùng chung được (bước 3).
- Sau mỗi bước frontend: `npm run build`, `npm run lint` không lỗi; xem ở 360 px và ở chế độ tối.

## 1. Việc làm trước (không phải code, tự làm)

| Trước bước | Việc |
| --- | --- |
| 1 | Đọc `reviews`, `incident_reports` trong `V1__init.sql` (CHECK nhất quán `RESOLVED`/`OPEN`, `UNIQUE (session_id, reviewer_id)`, CHECK `reviewer_id <> reviewee_id`); đọc lại D92–D94 |
| 2 | Tự điền hai cột "review" và "admin resolve" của bảng trạng thái × hành động (phụ lục rà soát) theo D104, D107, trên giấy, rồi mới xem bảng 5.3 và ca |
| 5 | Đọc D13 và `AccountStatusFilter`: vì sao khóa có hiệu lực ngay mà không cần thu hồi vé |
| 7 | Chuẩn bị trong `hoc_vibe_coding/http/tuan_7.http`: một phiên `COMPLETED`, một phiên `WAITING_CONFIRMATION` có báo cáo `OPEN`, một sinh viên để thử khóa |

## 2. Các bước

### Bước 0 – Chốt quyết định và viết ca kiểm thử (tài liệu, không code)

**Trạng thái:** xong 2026-11-27. Người dùng duyệt Q1–Q12 "theo đề xuất" (gồm Q5 đổi body đã duyệt ở R41); kết quả là D102–D115.

- **Làm:**
  1. Chốt đợt 4b của rà soát (R40, R41 phần tài khoản, R44, R45, R52–R54) và Q1–Q12 thành D102–D115 trong `Quyet_dinh_tuan_7.md`, kèm bảng câu báo lỗi (5.1), dạng response (5.2), bảng trạng thái × hành động bổ sung (5.3).
  2. Sửa ngược trong cùng commit: spec 6.2, 6.3 (R44, R45, R52), NFR-02, 7.1 nhóm 5, 9; TK 3.1, 3.2, 3.3 (R54), 3.6 (R53), 4.3 (Q4), 4.7, 4.8, 4.9 (Q1, Q3, Q5, Q6), 4.10 (R52), 5.2, 6.1 (A03), 6.2, 7; bộ kiểm thử ràng buộc tuần 2 (R53, Q12); quyết định tuần 5 (D76), tuần 6 (D81, D86, mục 2.3); CLAUDE.md; rà soát (đợt 4b, phụ lục).
  3. Viết `docs/tuan_7/kiem_thu/ca_kiem_thu.md` (TC401 trở đi).
  4. Điền dòng "Ca" của bước 1–10 và mục 3.

- **Câu hỏi đã chốt.** Phương án chọn theo tiêu chí "ít ảnh hưởng nhất tới việc đã làm".

  | Mã | Nguồn | Câu hỏi | Chốt | Lý do |
  | --- | --- | --- | --- | --- |
  | Q1 | R40, FR-09 | Admin chốt phiên có bắt buộc ghi chú? | Bắt buộc ở cả hai hướng (D107) | FR-09 Bắt buộc ghi "kèm lý do"; chốt hủy thiếu ghi chú còn vi phạm CHECK `cancel_reason` (lỗi 500). Bỏ: chỉ bắt buộc khi hủy; không bắt buộc kèm câu mặc định |
  | Q2 | R40 ("tùy chọn") | Thêm CHECK `admin_note` bằng migration? | Không (D107) | Ca A22 của bộ kiểm thử ràng buộc chốt báo cáo không có `admin_note`; service tự bảo đảm như `responded_at` (D90) |
  | Q3 | TK 4.7, D87 | Admin xem chi tiết phiên qua đâu? | `GET /api/admin/reports/{id}`; `/api/sessions/**` vẫn chỉ cho sinh viên (D108) | Test D87 tuần 6 kiểm admin gọi `GET /api/sessions/{id}` nhận 403. Khớp R52 (chỉ phiên có báo cáo). Bỏ: mở `/api/sessions/{id}` cho admin; API admin xem mọi phiên |
  | Q4 | TK 4.3, TC76 | Điểm trung bình ở hồ sơ công khai đặt ở đâu? | Trong `GET /api/users/{id}/reviews` (D105) | TC76 tuần 4 kiểm hồ sơ công khai đúng 7 khóa. Bỏ: thêm khóa và sửa TC76; API tóm tắt riêng |
  | Q5 | R41, TK 4.1 | API khóa/mở khóa? | `POST .../lock`, `.../unlock` (D109) | Quy ước đổi trạng thái bằng endpoint riêng; mở khóa có thể về `PENDING_VERIFICATION` (R06). Bỏ: `PUT .../status {status}` |
  | Q6 | R41 | Danh sách tài khoản? | Chỉ sinh viên; `q` theo họ tên hoặc email; tối đa 50 dòng (D110) | Admin cần tìm theo email; 1.000 dòng quá nặng ở 360 px. Bỏ: gồm cả admin; chỉ tìm theo tên; phân trang; không giới hạn |
  | Q7 | – | `rating` không phải số nguyên? | Kiểm riêng ô `rating`, 400 theo trường (D104) | Jackson 3.1.5 mặc định đọc `4.5` vào `Integer` thành 4 (đã chạy thử). Bỏ: để Jackson cắt; tắt nhận số thực cho cả hệ thống |
  | Q8 | R37, D96 | Đánh giá và tài khoản bị khóa? | Đánh giá do người bị khóa viết vẫn hiện và tính; tên người viết không có link (D105, D111) | Khóa không đổi dữ liệu; link tới người bị khóa ra 404 |
  | Q9 | TK 6.1 | Bố cục A02, A03? | A02 có trang chi tiết; A03 hỏi xác nhận khi khóa/mở khóa (D112) | Chi tiết không vừa hộp thoại ở 360 px; khóa có hiệu lực ngay |
  | Q10 | FR-14 | Lịch sử trao đổi? | Đáp ứng bằng bộ lọc của S08, S09 (D102) | TK 7 đã ghi "Dùng lại `/requests`, `/sessions`" |
  | Q11 | README kiểm thử tuần 6 | Điểm nhỏ tuần 6? | Sửa điểm nằm trong file tuần 7 đụng tới, còn lại dời tuần 8 (D113) | Sửa khi đang mở file là rẻ nhất |
  | Q12 | R53 ("hoặc") | Bộ kiểm thử ràng buộc chưa phủ hết? | Thêm ca, chạy lại (D114) | Tuần 7 dùng đúng các ràng buộc chưa có ca; câu "mỗi ràng buộc ít nhất một câu vi phạm" giữ đúng |

- **Chốt theo tiền lệ** (không hỏi lại): thứ tự kiểm như D87; mốc thời gian mới lấy từ `Clock`; chuỗi cắt khoảng trắng, đếm sau khi cắt; danh sách xếp `created_at` rồi `id` giảm dần; lỗi unique khi chạy song song ra 409 của lưới D24; R44 giữ nguyên và ghi hạn chế; R45 không sửa, không xóa, không thời hạn; admin chốt hủy được tính vào CompletionRate của cả hai bên (spec 4.3); admin đăng nhập vẫn vào A01 (D76).
- **Phát hiện khi viết quyết định:** khóa tài khoản đúng lúc người đó lưu hồ sơ thì câu `UPDATE` ghi mọi cột của hồ sơ ghi lại `status = ACTIVE`. Chốt `@DynamicUpdate` cho `User` (D109), làm ở bước 5.
- **Phát hiện khi viết ca (⚠1):** `"rating": "4"` (chuỗi số) chưa có quy tắc. Chốt vào D104 theo tiền lệ D113: chuỗi số được đọc như số; `"abc"` là JSON không đọc được.
- **Commit:** `docs: add week-7 decisions (D102-D115)` (gồm phần sửa ngược và R53); `docs: add week-7 test cases`.

### Bước 1 – Entity `Review`

- **Tạo** trong `review`: Entity `Review`, `ReviewRepository`. **Sửa:** `ExchangeSessionRepository` (bỏ câu native `hasReviewBy`), `ExchangeSessionService` (`myReviewed` đọc qua `ReviewRepository`), như kế hoạch tuần 6 bước 7 đã hẹn.
- **Test:** `ReviewMappingTest`: lưu và đọc lại đủ cột; DB vẫn chặn tự đánh giá mình (`reviewer_id <> reviewee_id`), `rating` 0 và 6, trùng (phiên, người viết).
- **Ca:** không có ca TC (bước chỉ dựng Entity); `ReviewMappingTest` là test riêng của bước.
- **Chốt ở bước này:** kiểu theo D30: `rating` → `Short`, `created_at` → `Instant`; khóa ngoại dạng `Long` như tuần 6 bước 4 (không có quan hệ LAZY); tạo bằng hàm tĩnh `Review.write(sessionId, reviewerId, revieweeId, rating, comment, createdAt)`, `createdAt` truyền từ `Clock` của service (D103), không dựa vào `DEFAULT now()`.
  - `myReviewed` của chi tiết phiên và bước kiểm "đã đánh giá" của bước 2 dùng chung một hàm `ReviewRepository.existsBySessionIdAndReviewerId` (Spring Data sinh câu truy vấn từ tên hàm), thay cho câu native `hasReviewBy` của `ExchangeSessionRepository`. Quy tắc "đã đánh giá = có dòng `reviews`" (R52) chỉ nằm một chỗ; `exchange` gọi sang `review` ở đúng hàm này.
  - Mọi cột của `Review` đặt `updatable = false`: đánh giá không sửa được (R45), Hibernate không bao giờ sinh câu `UPDATE reviews`.
- **Tự kiểm:** đổi `rating` sang `Integer` thì app không khởi động (`ddl-auto: validate`); TC355 và test D92 tuần 6 (đọc `myReviewed`) vẫn xanh sau khi đổi câu `EXISTS`. Khi làm (`ReviewMappingTest`, 4 test; làm hỏng rồi trả lại):
  - field `rating` kiểu `Integer` → cả 4 test lỗi khi dựng ứng dụng: "wrong column type encountered in column [rating] in table [reviews]";
  - `Review.write` ghi `Instant.now()` thay `createdAt` truyền vào → test lưu/đọc lại đỏ (giờ máy thay vì giờ đồng hồ giả);
  - `myReviewed` luôn `false` → TC355 tuần 6 đỏ: câu `EXISTS` cũ có test đọc thật, nên đổi sang `ReviewRepository` được kiểm.
  - Phát hiện khi viết test: hai phiên dựng thẳng (không qua `accept`) cùng chiều An → Bình bị chỉ mục `uq_requests_one_pending` chặn, vì yêu cầu vẫn `PENDING`; phiên thứ hai đi chiều ngược lại.
- **Commit:** `feat(review): add review entity`

### Bước 2 – Gửi đánh giá `POST /api/sessions/{id}/reviews` (TDD hai lượt; D103, D104)

- **Tạo:** `SessionReviewController`, `ReviewService`, DTO `CreateReviewRequest`, `ReviewResponse`.
- **Ca:** TC401–TC410.
- **Phải phủ:** cột `reviews` của bảng 5.3 đủ mọi ô; mỗi dòng "Gửi đánh giá" của bảng 5.1; `rating` `4.5` → 400, `4.0` → lưu 4; `comment` rỗng → `NULL`, dài đúng 1000 được; người được đánh giá là bên kia; `myReviewed` theo người xem; đánh giá được người nay đã bị khóa (Q8); lệnh bị từ chối không đổi dữ liệu; `createdAt` từ `Clock`.
- **Chốt ở bước này:**
  - `rating` trong DTO là `BigDecimal` (giữ phần lẻ, Q7); kiểm "số nguyên 1–5" bằng Bean Validation (số có phần lẻ khác 0 bị từ chối, `4.0` được), rồi đổi sang `Short` sau khi qua kiểm. Không đổi cấu hình Jackson toàn cục.
  - Phát hiện khi làm: không dùng `@DecimalMin`, `@DecimalMax`, `@Digits(fraction = 0)` có sẵn, vì `@Digits` từ chối cả `4.0` (`BigDecimal` 4.0 có một chữ số lẻ) và ba annotation cùng sai một giá trị thì trả nhiều lỗi trùng câu. Viết ràng buộc riêng `@StarRating` (annotation + `StarRatingValidator`): `stripTrailingZeros().scale() <= 0` và nằm trong [1, 5]; `null` để `@NotNull` báo "Chưa chọn số sao".
  - Thứ tự kiểm theo D104 đã được TC407 ghim (400 trước 404, 400 trước 403, 403 trước 409), nên không thêm test `D104` riêng. Thứ tự (4) "chưa COMPLETED" trước (5) "đã đánh giá" không quan sát được qua API (không có đánh giá trên phiên chưa `COMPLETED`), như các cặp tương tự ở tuần 6.
  - `ExchangeTestData` (thư mục test, package `exchange`) chuyển sang `public` như `TestAccounts`, để test ở `review` (bước 2–3) và `admin` (bước 4–5) dùng chung dữ liệu mẫu An, Bình, Chi... và lời gọi API. Chỉ thêm từ khóa `public` và hàm `review(...)`; hành vi không đổi, test tuần 6 không sửa.
  - TC408 (không vé 401; admin, tài khoản chưa xác thực, bị khóa 403) xanh sẵn từ lượt TEST vì luật `ACTIVE_STUDENT` của `/api/sessions/**` đã có từ tuần 6.
  - Hai lệnh gửi song song: tranh chấp chắc chắn theo mẫu test D94 tuần 6 (kết nối JDBC riêng chèn đánh giá chưa commit; lệnh của API đứng chờ ở chỉ mục unique; commit) → 409 câu chung của lưới D24, đúng một đánh giá.
- **Tự kiểm:** bỏ kiểm `COMPLETED` → ca phiên `WAITING_CONFIRMATION` đỏ; lấy người được đánh giá là người gọi → CHECK của DB chặn, ra 409 câu D24 thay vì 201; dùng `Instant.now()` → ca `createdAt` đỏ; bỏ kiểm "đã đánh giá" → vẫn 409 nhưng câu D24, ca so câu riêng đỏ; `rating` kiểu `Integer` → ca `4.5` đỏ (201 với 4 sao). Khi làm (`SessionReviewApiTest`, 10 test: TC401–TC410; lượt TEST: 9 đỏ vì 404 chưa có endpoint, TC408 xanh sẵn; làm hỏng rồi trả lại, cả 6 lần đều đỏ):
  - bỏ kiểm `COMPLETED` → TC405 đỏ (201 thay vì 409);
  - người được đánh giá = người gọi → TC401, TC402, TC404, TC406, TC409 đỏ (409 lưới D24 vì CHECK `reviewer_id <> reviewee_id`);
  - `Instant.now()` → TC401 đỏ (`createdAt` là giờ máy);
  - bỏ kiểm "đã đánh giá" → TC406 đỏ: vẫn 409 nhưng câu chung "Dữ liệu xung đột với dữ liệu đã có" (UNIQUE của DB chặn thay);
  - kiểm trạng thái phiên trước người tham gia → TC407 đỏ (Chi nhận 409 thay vì 403);
  - `rating` kiểu `Integer` với `@Min`/`@Max` → TC402 đỏ (`4.5` được nhận thành 4 sao, 201 thay vì 400).
- **Commit:** `feat(review): add session review API`

### Bước 3 – Đánh giá nhận được `GET /api/users/{id}/reviews` và Reputation thật (D105, D106)

- **Tạo** trong `review`: `UserReviewController`, DTO `UserReviewsResponse`, `ReceivedReviewRow`. **Sửa:** `ReviewRepository` (câu đọc đánh giá nhận được), `ReviewService` (thêm hàm đọc), `PublicUserService` (tách hàm "ai được xem" ra dùng chung); `matching/Rounding` đổi sang `public` để `review` dùng chung cách làm tròn với `/api/matches` (không đổi logic; hook chạy lại test lõi).
- **Ca:** TC411–TC418.
- **Phải phủ:** 404 cho người không có, không `ACTIVE`, không `STUDENT`; chưa có đánh giá → `ratingAverage: null`, `reviewCount: 0`, `reviews: []`; làm tròn HALF_UP 3 chữ số; thứ tự; đánh giá của người viết đã bị khóa vẫn hiện; không có email, `phone`, `contactInfo`; TC76 vẫn xanh (`GET /api/users/{id}` không đổi); `ratingAverage`, `reviewCount` khớp `/api/matches`; Reputation qua `/api/matches` ghi mong đợi bằng biểu thức (D36).
- **Chốt ở bước này:**
  - Danh sách và tên người viết đọc bằng một câu JOIN (không N+1, skill `jpa-patterns`), dạng `SELECT new ReceivedReviewRow(...)` như `RequestRow` tuần 6.
  - Controller riêng `UserReviewController` trong package `review` (`@RequestMapping("/api/users")`), không thêm vào `PublicUserController`: cùng cách với `SessionReviewController` ở bước 2, và package `user` không phải phụ thuộc `review`.
  - Quy tắc "ai được người khác xem" (sinh viên `ACTIVE`, ngược lại 404 "Không tìm thấy người dùng") chỉ nằm một chỗ: `PublicUserService.findVisible(id)` dùng chung cho `GET /api/users/{id}` và API này.
  - `ratingAverage` tính trong Java từ chính danh sách vừa đọc (không thêm câu `AVG`), cùng công thức với `MatchingService` (trung bình số nguyên ra `double`, rồi `Rounding.round3`), để hai API ra đúng một số. `reviews[].rating` là số nguyên như `ReviewResponse`.
  - TC413, TC417 có phần (b) "dữ liệu mới" tách thành hai test `tc413a_`, `tc413b_` như TC345a–c tuần 6.
  - TC412 "dựng nối tiếp": An gửi ba yêu cầu giờ hẹn S, S + 3 giờ, S + 6 giờ, mỗi yêu cầu được Bình chấp nhận ngay lúc T0 (yêu cầu trước đã `ACCEPTED` nên không vướng `uq_requests_one_pending`); đồng hồ tới S + 6 giờ rồi đi trọn ba phiên. TX = S + 7 giờ.
- **Tự kiểm:** làm tròn kiểu khác (`Math.round` hai chữ số) → ca làm tròn đỏ; bỏ lọc `ACTIVE`/`STUDENT` → ca 404 đỏ. Khi làm (`UserReviewsApiTest`, 10 test: TC411, TC412, TC413a, TC413b, TC414–TC416, TC417a, TC417b, TC418; trước khi code: 6 đỏ vì 404 "No static resource" (chưa có endpoint), TC416–TC418 xanh sẵn vì `GET /api/users/{id}` không đổi và Reputation đã đọc đánh giá thật từ tuần 4 (D106); làm hỏng rồi trả lại, cả 4 lần đều đỏ):
  - `Math.round(x * 100) / 100.0` thay `Rounding.round3` → TC412 (4.33 thay vì 4.333), TC413a (4.67 thay vì 4.667) đỏ;
  - bỏ `findVisible` → TC414 đỏ (200 thay vì 404 cho người không có, bị khóa, admin);
  - câu JOIN lọc thêm `reviewer.status = ACTIVE` → TC415 đỏ (5.0 thay vì 3.0: mất đánh giá của An đã bị khóa);
  - chỉ đảo phần phụ của thứ tự (`id` tăng dần khi cùng `createdAt`) → TC412, TC415 đỏ.
- **Commit:** `feat(review): add received reviews API`

### Bước 4 – Admin xử lý báo cáo sự cố (TDD hai lượt; D107, D108)

- **API:** `GET /api/admin/reports?status=`, `GET /api/admin/reports/{id}`, `POST /api/admin/reports/{id}/resolve`.
- **Tạo** trong `admin`: `AdminReportController`, `AdminReportService`, DTO `ResolveReportRequest`, `AdminReportItem`, `AdminReportDetail`. **Sửa:** `ExchangeSession` (thêm `completeByAdmin(now)`, `cancelByAdmin(adminId, note, now)`), `IncidentReport` (thêm `resolve(resolution, note, adminId, now)`), `IncidentReportRepository` (truy vấn danh sách, chi tiết).
- **Ca:** TC419–TC429.
- **Phải phủ:** mỗi dòng lỗi của bảng 5.1 phần báo cáo; chốt hai hướng ghi đủ cột trong một transaction; báo cáo đã `RESOLVED` → 409; nhánh phòng vệ (phiên không `WAITING_CONFIRMATION`, dựng bằng SQL) → 409; sinh viên 403 ở filter, không vé 401; sau khi chốt, chi tiết phiên của hai bên có `resolution`, `openReport: null`, khi hủy `cancelledBy: "ADMIN"`; phiên admin chốt hoàn thành thì đánh giá được; admin chốt hủy được tính vào CompletionRate của cả hai (qua `/api/matches`); danh sách không có liên hệ và địa điểm/link, chi tiết có liên hệ cả hai người và địa điểm/link; admin vẫn 403 với `GET /api/sessions/{id}` (D108).
- **Chốt ở bước này:**
  - Tranh chấp chắc chắn hai lệnh chốt (hai tab) theo mẫu `d93_staleCompleteIsRejectedByVersion`: kết nối JDBC riêng làm thay lệnh chốt thứ nhất (phiên `COMPLETED`, báo cáo `RESOLVED`, tăng `version`) nhưng chưa commit; gọi `resolve`; đợi lệnh chờ khóa trong `pg_stat_activity`; commit. Lệnh của API nhận 409 "Dữ liệu vừa được thay đổi, hãy tải lại" (nếu nó đã đọc báo cáo `OPEN` cũ) và không đổi gì.
  - Danh sách và chi tiết đọc bằng một câu JPQL như `findRowById` của tuần 6 (JOIN phiên, yêu cầu, hai người, hai kỹ năng kể cả kỹ năng đã ẩn). Dòng đọc ra là record `ReportRow` ở package `exchange`, cạnh câu truy vấn (để `exchange` không phụ thuộc `admin`); `AdminReportItem` chỉ lấy phần không riêng tư, `AdminReportDetail` lấy thêm liên hệ và địa điểm/link.
  - Lệnh chốt ghi xuống DB (`flush`) rồi mới dựng response, như `flushAndRead` tuần 6, để lỗi khóa lạc quan nổ ra trước.
  - Test (`AdminReportApiTest`, package `admin`): mốc admin chốt TA = S + 1 ngày, nên test đăng nhập lại cả admin (vé hạn 24 giờ). B2 của TC419: sau khi có B1 (đồng hồ S + 100 phút), Bình bắt đầu Q, S + 105 phút Bình bấm hoàn thành Q, S + 110 phút Chi gửi B2 `{"reason": "Bình chưa dạy xong"}`. TC428 tách `tc428a_`, `tc428b_` như TC345a–c. TC425 dựng hai phiên An–Bình qua API (một `IN_PROGRESS`, một `COMPLETED`) rồi chèn báo cáo `OPEN` bằng SQL.
  - D107 "không xét trạng thái tài khoản của hai người tham gia (R37)" chưa có ca TC: thêm test `D107` (khóa An và Bình bằng SQL, admin vẫn chốt được, 200).
- **Tự kiểm:** không ghi `cancel_reason` khi chốt hủy → CHECK của DB chặn, ca chốt hủy đỏ; bỏ `@Version` → test tranh chấp đỏ; bỏ kiểm `OPEN` → ca báo cáo đã xử lý đỏ; ghi `resolved_at` bằng `Instant.now()` → ca thời điểm đỏ. Khi làm (`AdminReportApiTest`, 13 test: TC419–TC427, TC428a, TC428b, TC429, D107; lượt TEST: 12 đỏ vì 404 chưa có endpoint, TC426 xanh sẵn vì luật filter của `/api/admin/**` và `/api/sessions/**` đã có; làm hỏng rồi trả lại):
  - `cancelByAdmin` ghi `cancel_reason` null → TC422, TC428a đỏ (CHECK của DB chặn, lưới D24 ra 409 thay vì 200);
  - **bỏ `@Version` không làm riêng được:** cả 13 test đỏ ngay khi dựng dữ liệu. Không có `@Version` thì Hibernate chèn `version` NULL vào cột `NOT NULL` (lệnh chấp nhận ra 409); gán thêm `= 0` thì lệnh gửi báo cáo tuần 6 (ép tăng `version`, D94) ra 500. `@Version` là chỗ dựa của cả luồng phiên tuần 6, không bỏ riêng cho lệnh chốt được;
  - thay bằng đột biến "ghi báo cáo trong transaction riêng" (`TransactionTemplate` `REQUIRES_NEW`, commit trước khi ghi phiên) → TC429 đỏ: API vẫn trả 409 nhưng báo cáo bị tab 2 ghi đè thành `SESSION_CANCELLED` trong khi phiên `COMPLETED`; chỉ câu kiểm DB cuối của TC429 bắt được;
  - bỏ kiểm `OPEN` → TC424 đỏ (vẫn 409 nhờ kiểm phiên, nhưng câu "Phiên không còn chờ xác nhận");
  - `resolved_at` = `Instant.now()` → TC419, TC421 đỏ (giờ máy thay vì TA).
- **Commit:** `feat(admin): add incident report handling API`

### Bước 5 – Khóa và mở khóa tài khoản (TDD hai lượt; D109, D110)

- **API:** `GET /api/admin/users?q=&status=`, `POST /api/admin/users/{id}/lock`, `POST /api/admin/users/{id}/unlock`.
- **Tạo** trong `admin`: `AdminUserController`, `AdminUserService`, DTO `AdminUserItem`. **Sửa:** `User` (thêm `lock()`, `unlock()`; `@DynamicUpdate`), `UserRepository` (truy vấn danh sách theo D110, dùng lại cách escape `LIKE` của D37).
- **Ca:** TC430–TC438.
- **Phải phủ:** bảng 5.3 phần tài khoản đủ mọi ô; 404; mở khóa theo `email_verified_at` (R06); vé cũ của người bị khóa nhận 403 ở request kế tiếp (trả lời nhận xét số 4 của giảng viên); đăng nhập khi bị khóa: đúng mật khẩu 403, sai 401; người bị khóa biến khỏi `/matches`, `/users/search`; `/users/{id}` và `/users/{id}/reviews` trả 404; mở khóa xong xuất hiện lại, vé cũ dùng lại được; yêu cầu, phiên dở dang không đổi; danh sách: chỉ sinh viên, `q` theo tên hoặc email, ký tự `%` `_` `\` theo nghĩa đen, `q` rỗng không lọc, `q` 256 ký tự → 400, lọc `status`, tối đa 50 dòng, thứ tự, không có `phone`, `contactInfo`.
- **Chốt ở bước này:**
  - **Ghi đè khi chạy chồng** (D109) có test tranh chấp chắc chắn: kết nối JDBC riêng khóa tài khoản (chưa commit); người đó gọi `PUT /api/me` (đọc được `ACTIVE`, câu `UPDATE` đứng chờ khóa dòng); commit. Sau đó `status` vẫn `LOCKED` và hồ sơ mới vẫn được lưu. Bỏ `@DynamicUpdate` thì `status` bị ghi lại thành `ACTIVE`.
  - `@DynamicUpdate` là annotation của Hibernate trên Entity; không đổi kết quả của test tuần 3 (chỉ đổi câu SQL sinh ra).
  - Test (`AdminUserApiTest`, package `admin`): trước mỗi test chỉ có Admin, vì TC430, TC431 dùng "dữ liệu riêng của ca, chỉ có Admin"; ca dùng dữ liệu mẫu gọi `createSampleUsers()` (An, Bình, Chi, Dung, Em qua `ExchangeTestData`).
  - An, Bình, Chi, Em và Admin có `email_verified_at`: bảng dữ liệu mẫu chỉ ghi NULL cho Dung, và tài khoản `ACTIVE` đi qua luồng thật luôn đã xác thực email. `TestAccounts` chỉ đổi `status` bằng SQL nên cột này còn NULL; `AdminUserApiTest` ghi thêm bằng SQL, không sửa `TestAccounts`, `ExchangeTestData`. Thiếu bước này thì mở khóa Bình đúng theo R06 sẽ về `PENDING_VERIFICATION`, TC433 (b) và TC436 không dựng được.
  - TC430, TC431 chèn tài khoản bằng `INSERT ... RETURNING id` với `created_at` ghi rõ (⚠4); đuôi email lấy từ bean `EmailDomainProperties` (cấu hình test), không ghi cứng. TC430: S1–S4 cách nhau 1 giờ, `email_verified_at` = `created_at` + 5 phút (S4 NULL). TC431: chèn tài khoản phút chẵn trước rồi phút lẻ, để thứ tự `id` không cùng chiều `created_at` (code xếp theo `id` thì đỏ).
  - `{id}` = "abc" chỉ kiểm mã 400 như TC420, TC423 (tên tham số đường dẫn trong câu D38 tùy code).
  - TC433 và TC438 tách `tc433a_`, `tc433b_`, `tc438a_`, `tc438b_` như TC428a/b: hai phần là hai kịch bản độc lập (TC438 (b) ghi "dữ liệu mới").
  - TC436: "Bình có một đánh giá nhận được" là phiên P hoàn thành theo mục "Phiên mẫu" rồi lúc TR An chấm Bình 5 sao; tìm kiếm gọi `q=Bình`. Test kiểm thêm điều kiện đầu (trước khi khóa, An thấy Bình ở gợi ý và tìm kiếm) để câu "không có Bình" không đúng một cách vô nghĩa. TC437: "dữ liệu không đổi" so mọi cột của mọi dòng `exchange_requests`, `exchange_sessions`. TC438 (a): body `PUT /api/me` là hồ sơ hiện có của Bình (`fullName` "Bình", `contactInfo` "Facebook: Bình", còn lại null) chỉ đổi `bio`; "request kế tiếp" là `GET /api/me`.
  - Câu của D109, D110 chưa có ca TC, thêm test `D109`, `D110`: `q` có chữ kèm khoảng trắng hai đầu được cắt rồi mới lọc, độ dài đếm sau khi cắt (`"  " + 255 ký tự + "  "` → 200); cùng `created_at` thì `id` giảm dần (ba tài khoản); body của `lock`, `unlock` bị bỏ qua (gửi `{"status": "ACTIVE"}`: khóa vẫn `LOCKED`, mở khóa Dung vẫn `PENDING_VERIFICATION`); `updated_at` được ghi khi khóa và khi mở khóa (đặt sẵn 2000-01-01 bằng SQL, sau lệnh phải mới hơn; không so với `Clock` vì `users.updated_at` theo giờ thật, D18); không gửi thư khi khóa và khi mở khóa, kể cả mở khóa về `PENDING_VERIFICATION` (không gửi lại thư xác thực; người đó tự gọi gửi lại nếu cần); đánh giá người bị khóa đã viết vẫn hiện và vẫn tính khi khóa qua API (TC415 khóa bằng SQL). "Hai lệnh khóa/mở khóa chạy chồng thì lệnh sau thắng" và "không thêm cột `version`" là hạn chế (D115), không có test.
- **Tự kiểm:** mở khóa luôn về `ACTIVE` → ca tài khoản chưa xác thực đỏ; cho khóa tài khoản `ADMIN` → ca 409 đỏ; bỏ `@DynamicUpdate` → test ghi đè đỏ; danh sách không escape `%` → ca ký tự đặc biệt đỏ. Khi làm (`AdminUserApiTest`, 17 test: TC430–TC432, TC433a, TC433b, TC434–TC437, TC438a, TC438b, D110 ×2, D109 ×4; lượt TEST: 16 đỏ, trong đó 15 vì 404 "No static resource" (chưa có endpoint) và TC438a vì `PUT /api/me` ghi lại `status = ACTIVE` (`User` chưa có `@DynamicUpdate`, lỗi ghi đè có thật trước khi code); TC435 xanh sẵn vì luật `hasRole("ADMIN")` của `/api/admin/**` ở filter đã có từ D73; làm hỏng rồi trả lại, cả 4 lần đều đỏ, không lần nào hỏng phần dựng dữ liệu):
  - `User.unlock()` luôn đặt `ACTIVE` → TC433a, `d109_bodyIsIgnored` đỏ (mở khóa Dung trả `status` `ACTIVE` thay vì `PENDING_VERIFICATION`); TC433b vẫn xanh vì Bình đã xác thực email, đúng là về `ACTIVE`;
  - bỏ kiểm `Role.ADMIN` trong `AdminUserService.lock` → TC434 đỏ (`lock` Admin 200 thay vì 409 "Không thể khóa tài khoản quản trị");
  - bỏ `@DynamicUpdate` → TC438a đỏ (DB `ACTIVE` thay vì `LOCKED`: câu `UPDATE` của hồ sơ ghi lại `status` đọc trước khi lệnh khóa commit), TC438b đỏ (`bio` null thay vì "Bio từ kết nối riêng": câu `UPDATE` của lệnh khóa ghi lại `bio` cũ);
  - dựng mẫu `"%" + q + "%"` không qua `LikePatterns` → TC430 đỏ ngay ở `q=%` (ra cả bốn S4, S3, S2, S1 thay vì chỉ S3).
- **Commit:** `feat(admin): add account lock API`

### Bước 6 – Điểm nhỏ backend còn từ tuần 6 (D113)

- **Sửa:** `GlobalExceptionHandler` (bắt `OptimisticLockingFailureException`), `ExchangeSessionService` (`switch` của `cancel` có nhánh `default` ném lỗi), `ExchangeSessionRepository` (`findRowsOf` không đọc `phone`, `contact_info`, `location_or_link`; sửa chú thích về câu cập nhật `version`), `AdminReportService` (`switch (resolution)` có nhánh `default`).
- **Ca:** không có ca mới; toàn bộ test tuần 3–7 xanh là đủ.
- **Chốt ở bước này:**
  - Nhánh `default` của `cancel` ném `IllegalStateException`: trạng thái chưa được xử lý là lỗi lập trình, không phải lỗi người dùng, nên ra 500 qua bộ bắt cuối của `GlobalExceptionHandler` (stack trace vào log). Không dùng `ConflictException` vì trạng thái mới chưa có câu báo lỗi ở bảng 2.1 tuần 6. Cùng lý do, `switch (resolution)` của `AdminReportService.resolve` (bước 4, cùng mẫu: thêm một `ReportResolution` mới thì báo cáo thành `RESOLVED` mà phiên không đổi) cũng có nhánh `default` như vậy.
  - `findRowsOf` có phần SELECT riêng, dùng chung phần FROM/JOIN với `findRowById`; các cột riêng tư được thay bằng `CAST(NULL AS String)`: `phone`, `contact_info` của hai người, và cả `location_or_link` (`SessionItem` cũng không trả, NFR-02; cùng lý do với hai cột kia nên gộp vào D113). Vẫn một dạng `SessionRow`, không thêm record; `SessionItem.from` không đọc các ô này. Hàng đợi báo cáo của admin (`ReportRow`, bước 4) cũng đọc liên hệ cho cả danh sách: người dùng chọn dời sang tuần 8 (D113).
  - Chú thích của `findByIdIncrementingVersion` ghi câu SQL thật xem bằng log `org.hibernate.SQL`, không ghi theo trí nhớ.
- **Tự kiểm.** Khi làm (557 test xanh, `git diff --stat -- backend/src/test` rỗng):
  - log SQL của TC339, TC351 trước khi sửa: câu ép tăng thật là `update exchange_sessions set version=? where id=? and version=?` (Hibernate tự tính giá trị mới); câu danh sách đọc `u1_0.phone, u1_0.contact_info, u2_0.phone, u2_0.contact_info, es1_0.location_or_link`. Sau khi sửa: năm vị trí đó là `cast(null as varchar)`; câu chi tiết (TC340) vẫn đọc đủ;
  - bỏ `@ExceptionHandler` của khóa lạc quan → 6 test đỏ, đều 500 thay vì 409: `d90_staleAcceptIsRejectedByVersion`, TC334, `d93_staleCompleteIsRejectedByVersion`, TC349, `d94_reportRacingConfirmationIsRejectedByVersion`, TC429;
  - không test nào phân biệt bắt lớp cha với lớp con (mọi đường hiện có đều ném lớp con, code cũ chính là đột biến này và vẫn xanh); câu danh sách đọc lại liên hệ cũng không test nào bắt (`SessionItem` không có ô để trả ra), chỉ log SQL thấy; nhánh `default` không gọi được qua API khi enum chưa có giá trị mới. Ba điểm này là phòng xa, kiểm bằng đọc code.
- **Commit:** `fix(exchange): address week-6 review notes`

### Bước 7 – S09: đánh giá và kết quả xử lý (D111, D113)

- **Sửa:** `SessionDetailPage.tsx`, `src/sessionView.ts`, `api/types.ts`, `components/Field.tsx`, `components/InfoLine.tsx`. **Tạo:** component chọn sao (`RatingInput`, dùng `RadioGroup` đã có).
- **Ca:** TC439–TC441 (thủ công).
- **Chốt ở bước này:** hộp thoại đánh giá theo cách của hộp thoại lý do tuần 6 (lỗi theo trường ở dưới ô, lỗi khác đóng hộp thoại); phần quyết định hiện nút "Đánh giá" nằm trong `sessionView.ts`, chạy thử bằng Node như tuần 6; sửa bốn điểm nhỏ của D113 ở S09 và `Field`.
  - `RatingInput`: `FieldSet` + `FieldLegend` "Số sao" như hai nhóm radio của S07, lỗi `rating` hiện bằng `FieldError` ngay dưới nhóm sao. Gốc là `RadioGroup` của shadcn/ui (Tab vào nhóm, phím mũi tên đổi sao, Space chọn: Radix lo phần bàn phím). Mỗi sao là `RadioGroupPrimitive.Item` của `radix-ui`, vì `RadioGroupItem` của shadcn/ui luôn vẽ vòng tròn và bỏ qua `children`. Mỗi sao có tên trợ năng "{n} sao"; sao 1 tới sao đã chọn tô `fill-current text-warning` như S05, còn lại viền `text-muted-foreground`; cạnh nhóm ghi "{n}/5" hoặc "Chưa chọn". Không tô thử khi rê chuột.
  - Giao diện không tự chặn khi chưa chọn sao (⚠3): gửi `rating: null`, câu "Chưa chọn số sao" là của backend. `comment` gửi nguyên văn; backend cắt khoảng trắng, rỗng thì lưu `NULL` (D104).
  - Hộp thoại: tiêu đề "Đánh giá {tên}"; mô tả "Đánh giá hiện ở hồ sơ của {tên}. Gửi rồi thì không sửa, không xóa được." (R45, D115); ô "Nhận xét" gợi ý "Không bắt buộc, tối đa 1000 ký tự"; nút "Quay lại", "Gửi". `POST .../reviews` trả `ReviewResponse`, không trả phiên, nên gửi xong tải lại phiên như báo cáo sự cố.
  - Nút "Đánh giá {tên}" (icon `Star`) và dòng "Bạn đã đánh giá phiên này." nằm ở chân thẻ, dưới dòng "Phiên đã hoàn thành.". `sessionActions` thêm ô `review` = `COMPLETED` và `myReviewed = false`.
  - Hộp kết quả chốt nằm ngay dưới thanh tiến trình (hoặc hộp "Phiên đã hủy"): "Quản trị viên đã chốt phiên: Hoàn thành/Hủy", "Ghi chú: …" (giữ xuống dòng), "Lúc …" (`formatDateTime`). Chữ "Hoàn thành"/"Hủy" lấy từ bảng `RESOLUTION_LABELS` trong `sessionView.ts`. Phiên admin chốt hủy thì ghi chú hiện ở cả hai hộp (hộp "Phiên đã hủy" đọc `cancelReason`), đúng TC440.
  - Khóa nút trong lúc tải lại (D113): `SessionDetailContent` giữ cờ `reloading`, bật khi một thao tác cần tải lại phiên (lỗi, báo cáo, đánh giá), tắt khi lần đọc `GET` xong (được hay lỗi). Mọi nút, kể cả nút mở hộp thoại, khóa khi `busy` hoặc `reloading`.
  - Nút "Bắt đầu" chưa tới giờ: `aria-disabled="true"`, giữ `aria-describedby` trỏ tới "Mở lúc …", hàm bấm tự bỏ qua (Enter, Space, chuột không gửi request), trông mờ bằng `aria-disabled:opacity-50`. Lúc `busy`/`reloading` vẫn dùng `disabled` như các nút khác.
  - Link địa điểm/link thêm chữ ẩn " (mở trong tab mới)" trong `LinkOrText`, nên S08 cũng có.
  - `Field` hiện gợi ý rồi tới lỗi, `aria-describedby` trỏ cả hai. Áp cho mọi form có `hint` (15 chỗ), không riêng S07.
- **Tự kiểm:** chạy `sessionView.ts` bằng Node: nút "Đánh giá" chỉ có khi `COMPLETED` và `myReviewed = false`; làm hỏng (hiện cả khi đã đánh giá) thì đỏ. Phần cần trình duyệt người dùng tự làm. Khi làm: `npm run build` (gồm `tsc -b`) và `npm run lint` sạch; gói JavaScript 545 kB (tuần 6: 540 kB, vẫn cảnh báo ngưỡng 500 kB như cũ). `sessionView.ts` chạy bằng Node 24 (script ở thư mục tạm, gọi thẳng file `.ts`), 11 ca: `COMPLETED` chưa đánh giá chỉ có "Đánh giá"; đã đánh giá không có nút; người bấm hoàn thành trước vẫn đánh giá được; `CANCELLED`, `SCHEDULED`, `IN_PROGRESS`, `WAITING_CONFIRMATION` (bốn tổ hợp đã bấm/báo cáo) không có "Đánh giá" và giữ đúng nút của tuần 6; chữ `RESOLUTION_LABELS`. Trước khi code: 11/11 đỏ (chưa có ô `review`, chưa có `RESOLUTION_LABELS`). Làm hỏng trên bản sao rồi chạy, lượt đối chứng 0 đỏ, cả 4 lần đều đỏ đúng ca:
  - hiện "Đánh giá" cả khi đã đánh giá → đỏ ở ca đã đánh giá;
  - cho đánh giá cả phiên đã hủy → đỏ ở ca `CANCELLED`;
  - không cho người bấm hoàn thành trước đánh giá → đỏ ở ca đó;
  - đảo chữ "Hoàn thành"/"Hủy" → đỏ ở ca `RESOLUTION_LABELS`.
  - Phần cần trình duyệt (TC439–TC441: bàn phím ở nhóm sao, 360 px, chế độ tối, cây trợ năng của nút "Bắt đầu" và link, khóa nút khi mạng chậm) người dùng tự làm; dữ liệu dựng theo mục "Bước 7" của `hoc_vibe_coding/http/tuan_7.http`.
- **Commit:** `feat(frontend): add review and resolution to session detail`

### Bước 8 – S06: đánh giá nhận được (D111)

- **Sửa:** `UserProfilePage.tsx`, `api/types.ts`, `format.ts` (hàm `formatDate`).
- **Ca:** TC442 (thủ công).
- **Chốt ở bước này:** tải song song hồ sơ và đánh giá; số lấy nguyên văn API; tên người viết không có link.
  - Một `Promise.all` gọi ba API: hồ sơ, đánh giá, `/api/me` (đã có, để ẩn nút "Gửi yêu cầu"). Một trong ba lỗi thì `LoadError` cả trang, hiện `detail` của lỗi đến trước (D111). Hồ sơ không có hoặc bị khóa thì hai API cùng trả 404 "Không tìm thấy người dùng" (D105), nên câu báo không phụ thuộc lỗi nào đến trước.
  - Phần đầu trang, dưới họ tên, trên dòng "Hình thức học": `ratingAverage` là `null` thì ghi "Chưa có đánh giá" (chữ mờ). Ngược lại ghi "★ {ratingAverage} · {reviewCount} đánh giá": icon `Star` tô `fill-current text-warning` như S05. Số in bằng giá trị số của JavaScript như S05 (D50, NFR-09), không tự thêm hay bớt chữ số: API trả `3.0` thì JSON đọc ra 3 và hiện "3", `4.333` hiện "4.333". Icon và dấu "·" ẩn khỏi trình đọc màn hình, thêm chữ ẩn " sao trung bình," sau số để nghe thành "4.333 sao trung bình, 3 đánh giá".
  - Thẻ "Đánh giá nhận được" đứng cuối trang, sau "Lịch rảnh", mô tả "Do người cùng tham gia phiên viết sau khi phiên hoàn thành." (cùng kiểu câu "Trình độ do người dùng tự khai báo." của thẻ "Có thể dạy"). Danh sách giữ đúng thứ tự API, không sắp xếp lại. Không có đánh giá thì ghi "Chưa có đánh giá." như "Chưa khai báo." của các thẻ khác.
  - Mỗi đánh giá: dòng đầu là họ tên người viết (chữ đậm, không link, Q8) và ngày viết; dòng hai là năm sao, sao 1 tới sao `rating` tô như `RatingInput`, cả nhóm có `role="img"` và tên trợ năng "{n} sao" (cùng cách gọi với nút ở `RatingInput`); dòng ba là nhận xét (`whitespace-pre-line`, `break-words`). `comment` là `null` thì không có dòng nhận xét.
  - Ngày viết: hàm mới `formatDate` trong `format.ts`, dạng "dd/mm/yyyy" theo giờ máy, bằng phần ngày của `formatDateTime`, đặt trong thẻ `<time dateTime>`. Đánh giá viết 01:30 sáng 28/11 giờ Việt Nam (18:30Z ngày 27) hiện "28/11/2026".
- **Tự kiểm:** `npm run build` (gồm `tsc -b`) và `npm run lint` sạch; gói JavaScript 547 kB (bước 7: 545 kB). `formatDate` chạy bằng Node 24 với `TZ=Asia/Ho_Chi_Minh` (script ở thư mục tạm, gọi thẳng `format.ts`), 7 ca: giữa ngày; 18:30Z ngày 27 ra ngày 28; 16:59Z vẫn ngày 27; ngày, tháng một chữ số có số 0; 17:00Z ngày 31/12 sang năm mới; chuỗi có phần lẻ của giây như `Instant` của Java; `formatDateTime` không đổi. Trước khi code, chạy với `format.ts` của commit trước: 6/6 ca mới đỏ (chưa có hàm). Cùng script chạy với `TZ=UTC` thì đỏ đúng các ca qua nửa đêm giờ Việt Nam, nghĩa là hàm theo giờ máy chứ không theo giờ UTC. Làm hỏng trên bản sao, lượt đối chứng 0 đỏ, cả 3 lần đều đỏ:
  - đổi sang `getUTCDate`, `getUTCMonth`, `getUTCFullYear` → đỏ ở hai ca qua nửa đêm;
  - quên `+ 1` của tháng → đỏ 6 ca;
  - bỏ `pad` → đỏ ở hai ca có ngày, tháng một chữ số.
  - Phần cần trình duyệt (TC442: so S06 với JSON trong Network, chặn URL `/reviews`, 360 px, chế độ tối, cây trợ năng của dòng điểm và nhóm sao) người dùng tự làm; dữ liệu dựng theo mục "Bước 8" của `hoc_vibe_coding/http/tuan_7.http`.
- **Commit:** `feat(frontend): show received reviews on public profile`

### Bước 9 – A02 xử lý báo cáo sự cố (D112)

- **Tạo:** `AdminReportsPage.tsx` (`/admin/reports`), `AdminReportDetailPage.tsx` (`/admin/reports/:id`), `components/ReasonDialog.tsx` (chuyển từ S09), `src/reportView.ts`. **Sửa:** `Layout.tsx` (mục "Báo cáo sự cố", `Flag`), `App.tsx` (hai route trong `RequireAdmin`), `api/types.ts`, `SessionDetailPage.tsx` (dùng hộp thoại chung).
- **Ca:** TC443 (thủ công).
- **Chốt ở bước này:** hộp thoại nhập ghi chú dùng lại hộp thoại lý do của S09; gặp 409 thì hiện `detail` và tải lại báo cáo.
  - **Dùng lại hộp thoại:** `ReasonDialog`, `ReasonForm` chuyển từ `SessionDetailPage.tsx` sang `components/ReasonDialog.tsx`, thêm hai tham số: nhãn ô ("Lý do" ở S09, "Ghi chú" ở A02) và tên trường lỗi (`reason`, `note`); kiểu dữ liệu API trả là tham số kiểu (generic) thay cho `SessionDetail`. S09 giữ nguyên chữ và cách đóng/mở. Gợi ý "Bắt buộc, tối đa 1000 ký tự" dùng chung (lý do và ghi chú cùng quy tắc, D88, D107).
  - **Danh sách:** ô lọc "Trạng thái" bằng `NativeSelect` như S09: "Chờ xử lý" (`OPEN`, mặc định), "Đã xử lý" (`RESOLVED`), "Tất cả" (không gửi `status`); lọc ở backend; giữ trong state như S09, mở lại trang thì về "Chờ xử lý". Mỗi thẻ: tiêu đề "Báo cáo #id", dòng phụ "Phiên #id"; `Badge` "Chờ xử lý" màu `warning` (cùng màu phiên "Chờ xác nhận"), "Đã xử lý" màu `secondary`; dòng "Người tham gia" ("{người gửi yêu cầu} và {người nhận}"), "Người báo cáo", "Gửi lúc", "Lý do" (hiện đủ như "Lời nhắn" ở S08); báo cáo `RESOLVED` thêm dòng "Kết quả" (Hoàn thành/Hủy, có sẵn trong `AdminReportItem`). Nút "Xem" ở chân thẻ như "Xem chi tiết" của S09. Danh sách rỗng: "Không có báo cáo nào chờ xử lý." / "Không có báo cáo nào đã xử lý." / "Chưa có báo cáo nào.". Tên người ở A02 không có link: admin không mở được S06 (D76).
  - **Chi tiết:** link "Báo cáo sự cố" về danh sách, `h1` "Báo cáo #id", ba khối theo thứ tự đọc. (1) Thẻ báo cáo: `Badge`, người báo cáo, gửi lúc, lý do (giữ xuống dòng); báo cáo `RESOLVED` thêm hộp "Đã chốt phiên: Hoàn thành/Hủy", ghi chú (giữ xuống dòng), "Người chốt", "Lúc" (chữ "Hoàn thành"/"Hủy" lấy từ `RESOLUTION_LABELS` của S09). (2) Thẻ "Phiên #id": `Badge` loại và trạng thái phiên như S09; "{tên} học: {kỹ năng}" cho người gửi, thêm dòng của người nhận ở phiên hai chiều; thời điểm (thời lượng), hình thức, địa điểm/link (`LinkOrText`), bắt đầu lúc, "Bấm hoàn thành trước" (tên tra từ `firstCompletedBy`); mỗi người một mục "Liên hệ {tên}" có điện thoại, liên hệ khác, chưa khai thì "Chưa khai báo" như S09. Không hiện thêm `completedAt`, `cancelledAt`, `cancelReason`: với báo cáo đã chốt, các mốc này trùng "Lúc" và ghi chú của hộp kết quả. (3) Báo cáo `OPEN`: thẻ "Chốt phiên" đứng cuối trang (đọc lý do và phiên trước rồi mới chốt), có hai nút "Chốt hoàn thành", "Chốt hủy phiên".
  - **Hộp thoại ghi hệ quả** (D112). Chốt hoàn thành: tiêu đề "Chốt hoàn thành phiên #id", mô tả "Phiên chuyển sang Hoàn thành, hai bên đánh giá được nhau. Ghi chú hiện ở chi tiết phiên của cả hai bên. Chốt rồi thì không đổi được.", nút gửi "Chốt hoàn thành". Chốt hủy: tiêu đề "Chốt hủy phiên #id", mô tả "Phiên chuyển sang Đã hủy và được tính vào tỉ lệ hoàn thành của cả hai bên. Ghi chú hiện ở chi tiết phiên của cả hai bên, cũng là lý do hủy. Chốt rồi thì không đổi được.", nút gửi "Chốt hủy phiên" kiểu `destructive`. Ghi chú hiện cho sinh viên là hệ quả thật: S09 đọc `resolution.adminNote` (D111), nên admin cần biết trước khi viết.
  - **Sau khi gửi:** thành công thì response là `AdminReportDetail` mới, vẽ luôn mà không gọi lại `GET` (như D93 ở S09), báo "Đã chốt hoàn thành phiên." / "Đã chốt hủy phiên." ở đầu trang. Lỗi `note` hiện dưới ô, hộp thoại vẫn mở. Lỗi khác (409 vì tab khác đã chốt, 409 khóa lạc quan...) thì đóng hộp thoại, hiện `detail` ở đầu trang rồi tải lại báo cáo; trong lúc tải lại, mọi nút bị khóa (cờ `reloading` như S09, D113).
  - **`reportView.ts`** là hàm thuần, chạy được bằng Node như `sessionView.ts`: `REPORT_STATUS_LABELS`, `REPORT_STATUS_BADGE`, `participantName(session, userId)` (tên người tham gia theo mã, dùng cho "Bấm hoàn thành trước").
  - Menu admin: "Báo cáo sự cố" (`Flag`) đứng sau "Danh mục kỹ năng"; "Tài khoản" thêm ở bước 10.
- **Tự kiểm:** `npm run build` (gồm `tsc -b`) và `npm run lint` sạch; gói JavaScript 556 kB (bước 8: 547 kB). `reportView.ts` chạy bằng Node 24 (script ở thư mục tạm, gọi thẳng file `.ts`), 9 ca: mã người gửi, mã người nhận, `null`, mã admin không tham gia, người nhận có mã nhỏ hơn người gửi; nhãn và màu của hai trạng thái. Làm hỏng trên bản sao rồi chạy, lượt đối chứng 0 đỏ, cả 4 lần đều đỏ đúng ca:
  - đảo người gửi/người nhận → đỏ 3 ca tra tên;
  - mã không khớp thì trả tên người gửi → đỏ ở ca `null` và ca mã admin;
  - đoán theo vị trí (người gửi là mã nhỏ hơn) → đỏ ở ca người nhận có mã nhỏ hơn;
  - đảo màu `Badge` → đỏ 2 ca màu.
  - S09 sau khi chuyển hộp thoại: diff chỉ có import và hai tham số `fieldLabel="Lý do" fieldName="reason"`, chữ không đổi. Hộp thoại hủy phiên và báo cáo sự cố của S09 nên bấm lại một lần khi làm TC443.
  - Phần cần trình duyệt (TC443: bộ lọc, chi tiết, ghi chú trống, chốt hủy, hai tab, 360 px, chế độ tối) người dùng tự làm; dữ liệu dựng theo mục "Bước 9" của `hoc_vibe_coding/http/tuan_7.http`.
- **Commit:** `feat(frontend): add admin incident report pages`

### Bước 10 – A03 quản lý tài khoản (D112)

- **Tạo:** `AdminUsersPage.tsx` (`/admin/users`), `src/accountView.ts`. **Sửa:** `Layout.tsx` (mục "Tài khoản", `Users`), `App.tsx`, `api/types.ts`.
- **Ca:** TC444, TC445 (thủ công).
- **Chốt ở bước này:** hộp thoại xác nhận ghi hệ quả (khóa có hiệu lực ngay; mở khóa về trạng thái nào); dòng "Chỉ hiện 50 tài khoản mới nhất..." khi có đúng 50 dòng.
  - **Tìm và lọc:** một form gồm ô "Họ tên hoặc email", ô chọn "Trạng thái" (Tất cả, Đang hoạt động, Chưa xác thực, Đã khóa) và nút "Tìm". Cả hai điều kiện chỉ gửi khi bấm "Tìm" hoặc Enter, vì chúng là một form có một nút (S10 cũng chỉ tìm khi bấm). Mở trang thì tải ngay danh sách không lọc (TC444: 55 tài khoản, mở trang là thấy 50 dòng). `q` rỗng và "Tất cả" thì không gửi tham số; ký tự đặc biệt mã hóa bằng `URLSearchParams` như S10. Lỗi `q` ("q dài tối đa 255 ký tự") hiện dưới ô như S10; lỗi tải khác hiện `LoadError` có "Thử lại" (tìm lại với điều kiện vừa gửi).
  - **Danh sách:** từ 640 px là bảng 4 cột: "Tài khoản" (họ tên đậm, email dòng dưới; gộp hai thứ vào một cột để bảng vẫn đọc được ở 768 px, khi thanh bên đã chiếm chỗ), "Trạng thái", "Ngày tạo" (`formatDate`), cột nút (tiêu đề ẩn "Thao tác"). Dưới 640 px mỗi tài khoản một thẻ, cùng nội dung. Hai cách hiện cùng vẽ, CSS ẩn một cách như `AvailabilityGrid` (D84): phần đang ẩn có `display: none`, không nhận Tab, trình đọc màn hình không đọc. `Badge`: "Đang hoạt động" `success`, "Chưa xác thực" `warning`, "Đã khóa" `destructive`. Không có kết quả: "Không tìm thấy tài khoản nào.". Có đúng 50 dòng thì dưới danh sách ghi "Chỉ hiện 50 tài khoản mới nhất, hãy tìm để thu hẹp" như dòng "Chỉ hiện 20 người đầu tiên" của S10.
  - **Nút và hộp thoại:** "Khóa" (`Lock`, `destructive`) cho `ACTIVE`, `PENDING_VERIFICATION`; "Mở khóa" (`LockOpen`, `outline`) cho `LOCKED`; mỗi nút có tên trợ năng kèm họ tên ("Khóa Chi"). Mỗi nút mở hộp thoại xác nhận của riêng nó (`DialogTrigger`, cùng cách với `ReasonDialog`): đóng hộp thoại thì tiêu điểm bàn phím về lại đúng nút vừa bấm; hộp thoại chỉ được vẽ khi mở nên 50 dòng × 2 cách hiện không tốn thêm. Hộp thoại giữ tên, email và hành động của lúc mở, để lúc mờ dần sau khi khóa xong chữ không nhảy sang "Mở khóa". Tiêu đề "Khóa tài khoản {tên}?" / "Mở khóa tài khoản {tên}?", dòng dưới là email (hai sinh viên có thể trùng tên). Mô tả khóa: "Có hiệu lực ngay: {tên} bị từ chối ở thao tác kế tiếp, không đăng nhập lại được, không còn hiện trong gợi ý và tìm kiếm. Yêu cầu, phiên đang dở và đánh giá đã viết giữ nguyên. Hệ thống không gửi thư báo." (D109, D115). Mô tả mở khóa theo `emailVerifiedAt` (R06): có thì "Tài khoản về Đang hoạt động: {tên} dùng lại được ngay và lại hiện trong gợi ý, tìm kiếm."; không có thì "Tài khoản về Chưa xác thực vì {tên} chưa xác thực email: phải xác thực email rồi mới dùng được. Hệ thống không tự gửi lại thư xác thực.". Nút "Quay lại", "Khóa tài khoản" (`destructive`) / "Mở khóa". Bấm "Quay lại" hay đóng hộp thoại thì không gửi request (TC444). Câu báo trước trạng thái sau mở khóa chỉ để admin đọc; trạng thái hiện ra sau đó lấy từ response.
  - **Sau khi gửi:** thành công thì đóng hộp thoại, thay dòng đó bằng `AdminUserItem` trong response (như D93: response đã là dữ liệu mới), báo "Đã khóa tài khoản {tên}." / "Đã mở khóa tài khoản {tên}, trạng thái: {nhãn}." trong `Notice` ngay trên danh sách. Dòng vừa đổi vẫn ở chỗ cũ dù không còn khớp bộ lọc (ví dụ đang lọc "Đang hoạt động"), để admin thấy kết quả; bấm "Tìm" lại thì danh sách mới bỏ dòng đó. Lỗi (409 vì tab khác vừa đổi, 404...) thì đóng hộp thoại, hiện `detail` rồi tải lại danh sách với điều kiện vừa gửi. Trong lúc gửi hay tải lại, mọi nút "Khóa"/"Mở khóa" bị khóa (như cờ `reloading` của S09, A02).
  - **`accountView.ts`** là hàm thuần, chạy được bằng Node như `reportView.ts`: `ACCOUNT_STATUS_LABELS`, `ACCOUNT_STATUS_BADGE`, `accountAction(status)` (nút nào hiện), `unlockTarget(user)` (trạng thái sau mở khóa, theo R06).
  - Menu admin: "Tài khoản" (`Users`) đứng cuối, sau "Báo cáo sự cố" (D112). Chuyển hướng giữa trang sinh viên và trang admin không phải sửa: `RequireAdmin`, `RequireStudent` bọc theo nhóm route (D76).
- **Tự kiểm:** `npm run build` (gồm `tsc -b`) và `npm run lint` sạch; gói JavaScript 564 kB (bước 9: 556 kB). `accountView.ts` chạy bằng Node 24 (script ở thư mục tạm), 11 ca: nút của ba trạng thái; mở khóa khi đã và chưa xác thực email; nhãn và màu của ba trạng thái. Làm hỏng trên bản sao, lượt đối chứng 0 đỏ:
  - mở khóa luôn về `ACTIVE` → đỏ ở ca chưa xác thực;
  - đảo điều kiện email → đỏ 2 ca mở khóa;
  - chỉ `ACTIVE` mới khóa được → đỏ ở ca `PENDING_VERIFICATION`;
  - `=== null` đổi thành `!emailVerifiedAt` → vẫn xanh: đột biến tương đương, vì `emailVerifiedAt` là `Instant` của Java ra JSON chỉ có thể là chuỗi ISO hoặc `null`, không có chuỗi rỗng để phân biệt.
  - Phần cần trình duyệt (TC444: tìm, lọc, hủy hộp thoại không gửi request, khóa Chi rồi Chi nhận 403, mở khóa Chi và Dung, 55 tài khoản, 360 px, chế độ tối; TC445: menu và chuyển hướng) người dùng tự làm; dữ liệu dựng theo mục "Bước 10" của `hoc_vibe_coding/http/tuan_7.http`.
- **Commit:** `feat(frontend): add admin account page`

## 3. Đối chiếu ca kiểm thử

Đã đối chiếu 45 ca (38 tích hợp, 7 thủ công): mọi ca thuộc đúng một bước.

| Bước | Ca |
| --- | --- |
| 1 | – (test riêng `ReviewMappingTest`) |
| 2 | TC401–TC410 |
| 3 | TC411–TC418 |
| 4 | TC419–TC429 |
| 5 | TC430–TC438 |
| 6 | – (toàn bộ test cũ xanh) |
| 7 | TC439–TC441 (thủ công) |
| 8 | TC442 (thủ công) |
| 9 | TC443 (thủ công) |
| 10 | TC444, TC445 (thủ công) |

Ba ca tranh chấp TC410, TC429, TC438 dựng bằng kết nối JDBC riêng giữ khóa dòng và đợi `pg_stat_activity` (⚠2 của ca kiểm thử), như test D90, D93, D94 tuần 6. TC425 (nhánh phòng vệ) và TC430, TC431 (tài khoản có `created_at` ghi sẵn, vì `users.created_at` theo giờ thật) dựng dữ liệu bằng SQL.

## 4. Sau bước 10 – Kiểm tra cả tuần

- `.\mvnw.cmd test` xanh toàn bộ; `npm run build`, `npm run lint` không lỗi.
- `git diff` của `matching/` so với cuối tuần 6 chỉ có phần đổi `Rounding` (lớp và hàm `round3`) sang `public`, kèm comment lý do; `evaluation/` không đổi.
- Truy vết ca → test; làm hỏng code để chắc test đỏ (các mục "Tự kiểm").
- Đối chiếu code với D102–D115; viết `docs/tuan_7/kiem_thu/README.md`.
- Nội dung báo cáo tuần 7: mục "Điều chỉnh so với báo cáo trước" (Q3, Q4, Q5 khác thiết kế tuần 2; `@DynamicUpdate`); link commit của tuần (nhận xét số 3); trả lời nhận xét số 4 bằng test "vé cũ của người bị khóa nhận 403" ở bước 5; vẽ lại hình h3_1, h4_2, h4_3 (D114).
