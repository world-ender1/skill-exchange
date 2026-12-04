# Kiểm thử tuần 7 – Đánh giá, admin xử lý báo cáo sự cố, khóa tài khoản

Mục đích: chứng minh code tuần 7 làm đúng 45 ca kiểm thử viết trước từ tài liệu (`ca_kiem_thu.md`). Bộ test phải **bắt được lỗi thật** ở các chỗ: thứ tự kiểm, số sao có phần lẻ, làm tròn điểm trung bình, chốt phiên trong một transaction, khóa lạc quan, hiệu lực ngay của lệnh khóa, ghi đè khi hai lệnh ghi chồng nhau (`@DynamicUpdate`). Các màn S06, S09, A02, A03 phải đạt D111, D112 khi chạy thật trên trình duyệt.

## Các file

| File | Nội dung |
| --- | --- |
| `ca_kiem_thu.md` | 45 ca viết từ tài liệu trước khi code (TC401–TC445) |
| `backend/src/test/java/com/skillexchange/review/*Test.java`, `.../admin/AdminReportApiTest.java`, `.../admin/AdminUserApiTest.java` | Test tự động. Mỗi test có `@DisplayName("TCxxx ...")` hoặc `"Dxxx ..."`, riêng `ReviewMappingTest` là test của bước 1 |
| `ket_qua.txt` | Trích kết quả lần chạy gần nhất (`Tests run`, `FAIL`, `ERROR`) |
| `anh/` | 14 ảnh chụp các ca thủ công TC439–TC445 (tên file bắt đầu bằng mã ca) |

## Cách chạy lại

```powershell
# C:\DACN, Docker đang chạy; DB test tạo một lần (D39):
docker compose up -d
cd backend
.\mvnw.cmd test | Select-String "Tests run|FAIL|ERROR" | Out-File -Encoding utf8 ..\docs\tuan_7\kiem_thu\ket_qua.txt

# Chỉ test của tuần 7:
.\mvnw.cmd test "-Dtest=com.skillexchange.review.*Test,AdminReportApiTest,AdminUserApiTest"
```

Frontend: `cd frontend; npm run build; npm run lint`. Dữ liệu cho các ca thủ công: mục "Bước 7" tới "Bước 10" của `hoc_vibe_coding/http/tuan_7.http` (tài liệu học, không nằm trong repo).

Trong `ket_qua.txt` có 4 dòng `Error starting ApplicationContext`. Đó là các test TC81 của tuần 3 **cố ý** khởi động ứng dụng thiếu hoặc sai `ADMIN_EMAIL`/`ADMIN_PASSWORD` để kiểm ứng dụng dừng lại, không phải lỗi. Các dòng `violates unique constraint` / `check constraint` cũng là cố ý: test ghi dữ liệu sai để chứng minh DB tự chặn. Các dòng mới của tuần 7 gồm:
- `reviews_check`, `reviews_rating_check`: `ReviewMappingTest` thử tự đánh giá mình và ghi `rating` 0, 6;
- `reviews_session_id_reviewer_id_key`: đánh giá trùng, kể cả TC410 hai lệnh chạy chồng.

## Thiết kế kiểm thử

| Nhóm ca | Số ca | Loại | Lớp test |
| --- | --- | --- | --- |
| A. Gửi đánh giá | 10 (TC401–TC410) | Tích hợp | `SessionReviewApiTest` |
| B. Đánh giá nhận được, Reputation | 8 (TC411–TC418) | Tích hợp | `UserReviewsApiTest` |
| C. Admin xử lý báo cáo sự cố | 11 (TC419–TC429) | Tích hợp | `AdminReportApiTest` |
| D. Khóa, mở khóa, danh sách tài khoản | 9 (TC430–TC438) | Tích hợp | `AdminUserApiTest` |
| E. Giao diện S09, S06, A02, A03, menu admin | 7 (TC439–TC445) | Thủ công | Chrome headless điều khiển bằng script (xem "Kiểm thủ công") |

| Loại test | Số lượng (thêm ở tuần 7) | Cách làm |
| --- | --- | --- |
| Test tích hợp (`@SpringBootTest` + MockMvc) | 50 test trong 4 lớp | Gọi 8 API của tuần 7 trên DB `skillexchange_test` (D39), giả giờ bằng `MutableClock`. Dữ liệu dựng qua API như service tạo. Chỉ dựng bằng SQL những gì API chưa có hoặc không thể có: khóa tài khoản ở bước 3, vì API khóa có từ bước 5; báo cáo `OPEN` trên phiên không chờ xác nhận ở TC425; tài khoản có `created_at` ghi sẵn ở TC430, TC431 (⚠4) |
| Test ánh xạ Entity | 4 test trong `ReviewMappingTest` | Lưu và đọc lại `Review`; DB vẫn chặn tự đánh giá mình, `rating` 0 và 6, đánh giá trùng (phiên, người viết) |
| Kiểm bằng Node (không trình duyệt) | 38 ca trên 4 file TypeScript thuần | `sessionView.ts` (bước 7, 11 ca), `formatDate` trong `format.ts` (bước 8, 7 ca, `TZ=Asia/Ho_Chi_Minh`), `reportView.ts` (bước 9, 9 ca), `accountView.ts` (bước 10, 11 ca). Chạy thẳng file `.ts` bằng Node 24 |
| Kiểm thủ công | 7 ca | TC439–TC445: Chrome headless qua DevTools Protocol, 63 lượt kiểm (2026-11-29) |

Bước 2, 4, 5 viết theo TDD hai lượt. Lượt TEST viết test, chạy thấy đỏ đúng lý do (404 vì chưa có endpoint; TC438a đỏ vì lỗi ghi đè có thật trước khi thêm `@DynamicUpdate`), người học đọc từng ô của bảng 5.3. Lượt CODE viết code cho xanh, không sửa test. Các test xanh sẵn ngay từ lượt TEST đều có lý do đã ghi ở kế hoạch: TC408, TC426, TC435 (luật filter có từ trước), TC416–TC418 (hồ sơ công khai không đổi; Reputation đã đọc đánh giá thật từ tuần 4, D106).

Ngoài TC còn 7 test ghi mã quyết định cho phần TC chưa phủ:
- D107 (1): không xét trạng thái tài khoản của hai người tham gia;
- D109 (4): body bị bỏ qua; `updated_at` được ghi; không gửi thư; đánh giá người bị khóa đã viết vẫn tính;
- D110 (2): `q` cắt khoảng trắng trước khi lọc và đếm độ dài; cùng `created_at` thì `id` giảm dần.

TC413, TC417, TC428, TC433, TC438 mỗi ca tách hai test (`a`, `b`), vì mỗi ca gồm hai kịch bản độc lập.

Test cũ không bị sửa. File test có từ trước duy nhất thay đổi là `ExchangeTestData`, đổi theo kế hoạch bước 2: thêm `public` để package `review`, `admin` dùng chung dữ liệu mẫu, và thêm hàm `review(...)`. Không `@Test` nào bị đổi. Lệnh kiểm: `git diff --name-only --diff-filter=M 955e9f1 HEAD -- backend/src/test`, với `955e9f1` là commit cuối tuần 6.

## Truy vết ca → test

Kiểm bằng script Node (2026-11-28): đọc 45 ca của `ca_kiem_thu.md` (cột "Loại") và mọi `@DisplayName` trong `backend/src/test/java`, so mã ca với tên method.

| Ca | Trạng thái | Ghi chú |
| --- | --- | --- |
| 38 ca tích hợp: TC401–TC438 | **Có test** | Mỗi ca có ít nhất một test mang mã `TCxxx` trong `@DisplayName` (43 test). Tên method bắt đầu đúng `tcxxx_` hoặc `tcxxxa_`. Không test nào ghi mã ca không tồn tại |
| 7 ca thủ công: TC439–TC445 | Thủ công | Không ca thủ công nào có test tự động |

Kiểm tổng: 43 test TC, 7 test D, 4 test `ReviewMappingTest`, tổng 54. Con số này bằng đúng tổng `Tests run` của 5 lớp tuần 7 trong `ket_qua.txt` (4 + 10 + 10 + 13 + 17).

| Ca | Test |
| --- | --- |
| TC401–TC410 | `SessionReviewApiTest`: `tc401_bothParticipantsReview`, `tc402_ratingRange`, `tc403_bodyShape`, `tc404_commentBoundary`, `tc405_onlyCompletedSessionsCanBeReviewed`, `tc406_onceForEachParticipant`, `tc407_participantsOnlyAndCheckOrder`, `tc408_filterGuards`, `tc409_partnerLockedCanStillBeReviewed`, `tc410_concurrentReviewHitsUniqueConstraint` |
| TC411–TC418 | `UserReviewsApiTest`: `tc411_noReviewsYet`, `tc412_shapeOrderAndPrivacy`, `tc413a_roundsHalfUpToThreeDigits`, `tc413b_averageOfTwo`, `tc414_whoCanBeViewedAndWhoCanCall`, `tc415_reviewByLockedReviewerStillCounts`, `tc416_publicProfileUnchanged`, `tc417a_reputationFromRealReviews`, `tc417b_lowestRating`, `tc418_learnerRatingCountsWhenTeaching` |
| TC419–TC429 | `AdminReportApiTest`: `tc419_queueFilterOrderAndShape`, `tc420_detailWithContacts`, `tc421_resolveAsCompleted`, `tc422_resolveAsCancelled`, `tc423_bodyValidationAndCheckOrder`, `tc424_alreadyResolved`, `tc425_sessionNotWaitingIsRejected`, `tc426_onlyAdminAndOnlyThroughReports`, `tc427_reviewAfterAdminCompletes`, `tc428a_adminCancelCountsForBoth`, `tc428b_adminCompleteCountsForBoth`, `tc429_secondTabLosesOnSessionVersion` |
| TC430–TC438 | `AdminUserApiTest`: `tc430_listFilterOrderAndShape`, `tc431_atMost50NewestFirst`, `tc432_lockTakesEffectImmediately`, `tc433a_unlockUnverifiedGoesBackToPending`, `tc433b_unlockVerifiedGoesBackToActiveAndOldTicketWorks`, `tc434_rejectedLockAndUnlock`, `tc435_onlyAdmin`, `tc436_lockedUserDisappearsAndComesBack`, `tc437_requestsAndSessionsUntouched`, `tc438a_profileSaveDoesNotOverwriteLock`, `tc438b_lockDoesNotOverwriteProfile` |
| Test D | `AdminReportApiTest#d107_participantsAccountStatusIsIgnored`; `AdminUserApiTest#d109_bodyIsIgnored`, `#d109_updatedAtIsWritten`, `#d109_noMailSent`, `#d109_reviewsWrittenByLockedUserStillCount`, `#d110_qIsStrippedBeforeFilterAndLengthCheck`, `#d110_sameCreatedAtLargerIdFirst` |

Nhận xét số 4 của giảng viên ("vé cũ của người bị khóa") được trả lời bằng hai test:
- TC432: vé cũ của Bình nhận 403 "Tài khoản đã bị khóa" ngay ở request kế tiếp;
- TC433b: mở khóa xong, vé cũ dùng lại được.

## Kết quả

**557/557 test đạt** (lần chạy 2026-11-28, PostgreSQL 17.11, Spring Boot 4.1.1). Con số gồm:
- 497 test của tuần 3–6 (lần chạy báo cáo tuần 6);
- 6 test `evaluation` thêm ở `10ecc31` (thực nghiệm bổ sung theo nhận xét tuần 5, commit sau lần chạy báo cáo tuần 6);
- 54 test của tuần 7: 50 tích hợp, 4 ánh xạ Entity.

Frontend: `npm run build` và `npm run lint` không lỗi (2026-11-28; chạy lại 2026-11-29 sau khi sửa lỗi ô nhập nhiều dòng). Build có một cảnh báo: gói JavaScript chính 564 kB (gzip 172 kB), lớn hơn ngưỡng 500 kB Vite đặt sẵn. Tuần 6 là 540 kB.

Kiểm thủ công: **7/7 ca, 63/63 lượt kiểm đạt** (2026-11-29), sau khi sửa một lỗi giao diện mà chính lượt chạy đầu tìm ra (xem "Kiểm thủ công").

Các điều kiện của cả tuần (kế hoạch tuần 7, mục 4), kiểm 2026-11-28:

| Điều kiện | Kết quả |
| --- | --- |
| `.\mvnw.cmd test` xanh toàn bộ | 557/557 |
| `npm run build`, `npm run lint` không lỗi | Đạt |
| `matching/` chỉ đổi `Rounding` sang `public` | `git diff 955e9f1 HEAD -- .../matching` chỉ có `Rounding.java`: `final class` thành `public final class`, `static double round3` thành `public static double round3`, thêm comment lý do (D105). Thân hàm không đổi. Test của `matching` không đổi |
| `evaluation/` không đổi | `git diff 955e9f1 HEAD` rỗng ở cả code chính và test |
| Không thêm migration | Vẫn chỉ có `V1__init.sql`, `V2__seed_skills.sql` (Q2: không thêm CHECK `admin_note`; D109: không thêm cột `version` cho `users`) |
| Test đã duyệt không bị sửa | Như trên: chỉ `ExchangeTestData` đổi theo kế hoạch bước 2 |
| Truy vết ca → test | Đủ 38/38 ca tích hợp |
| 7 ca thủ công | 7/7 (2026-11-29), sau khi sửa ô nhập nhiều dòng tràn hộp thoại |
| Làm hỏng code thì test đỏ | Backend 23/23 lần (1 lần không tách riêng được, xem bảng); frontend 14/15 lần (lần còn lại là đột biến tương đương) |
| Đối chiếu code với D102–D115 | Code khớp; 2 chỗ tài liệu sửa ở `358dd9d` (xem bên dưới) |

## Làm hỏng code, test phải đỏ

Mỗi lần làm hỏng chạy **trong lúc làm từng bước** (2026-11-27, 2026-11-28), ghi ở mục "Tự kiểm" của kế hoạch bước 1–10. Cách làm: sửa code, chạy lớp test liên quan, đọc test đỏ, trả code về nguyên văn. Tuần này chưa chạy lại cả bảng một lượt trên worktree riêng như tuần 6 (xem "Giới hạn").

| Bước | Làm hỏng | Test đỏ |
| --- | --- | --- |
| 1 | `rating` của `Review` kiểu `Integer` thay `Short` | 4/4 lớp `ReviewMappingTest` (ứng dụng không khởi động: "wrong column type encountered in column [rating]") |
| 1 | `Review.write` ghi `Instant.now()` thay `createdAt` truyền vào | Test lưu và đọc lại (giờ máy thay vì giờ đồng hồ giả) |
| 1 | `myReviewed` luôn `false` | TC355 tuần 6: câu `EXISTS` mới qua `ReviewRepository` có test đọc thật |
| 2 | Bỏ kiểm `COMPLETED` | TC405 (201 thay vì 409) |
| 2 | Người được đánh giá = người gọi | TC401, TC402, TC404, TC406, TC409 (CHECK `reviewer_id <> reviewee_id` chặn, ra 409 của lưới D24) |
| 2 | `createdAt` bằng `Instant.now()` | TC401 |
| 2 | Bỏ kiểm "đã đánh giá" | TC406 (vẫn 409 nhưng câu chung của lưới D24, vì UNIQUE của DB chặn thay) |
| 2 | Kiểm trạng thái phiên trước người tham gia | TC407 (Chi nhận 409 thay vì 403) |
| 2 | `rating` kiểu `Integer` với `@Min`/`@Max` | TC402 (`4.5` được nhận thành 4 sao, 201 thay vì 400) |
| 3 | `Math.round(x * 100) / 100.0` thay `Rounding.round3` | TC412 (4.33 thay vì 4.333), TC413a |
| 3 | Bỏ `findVisible` | TC414 (200 thay vì 404) |
| 3 | Câu JOIN lọc thêm `reviewer.status = ACTIVE` | TC415 (5.0 thay vì 3.0) |
| 3 | `id` tăng dần khi cùng `createdAt` | TC412, TC415 |
| 4 | `cancelByAdmin` ghi `cancel_reason` null | TC422, TC428a (CHECK của DB chặn, 409 thay vì 200) |
| 4 | Bỏ `@Version` | **Không tách riêng được:** cả 13 test đỏ ngay ở bước dựng dữ liệu. Thiếu `@Version` thì Hibernate chèn `version` NULL vào cột `NOT NULL`; gán thêm `= 0` thì lệnh gửi báo cáo tuần 6 (ép tăng `version`, D94) ra 500. Thay bằng đột biến ở dòng dưới |
| 4 | Ghi báo cáo trong transaction riêng (`REQUIRES_NEW`, commit trước khi ghi phiên) | TC429: API vẫn trả 409, nhưng báo cáo bị tab 2 ghi đè thành `SESSION_CANCELLED` trong khi phiên `COMPLETED`; chỉ câu kiểm DB cuối của TC429 bắt được |
| 4 | Bỏ kiểm báo cáo `OPEN` | TC424 (vẫn 409 nhưng câu "Phiên không còn chờ xác nhận") |
| 4 | `resolved_at` bằng `Instant.now()` | TC419, TC421 |
| 5 | `User.unlock()` luôn đặt `ACTIVE` | TC433a, `d109_bodyIsIgnored` (Dung về `ACTIVE` thay vì `PENDING_VERIFICATION`) |
| 5 | Bỏ kiểm `Role.ADMIN` khi khóa | TC434 (200 thay vì 409 "Không thể khóa tài khoản quản trị") |
| 5 | Bỏ `@DynamicUpdate` | TC438a (DB `ACTIVE` thay vì `LOCKED`), TC438b (`bio` bị lệnh khóa ghi lại bản cũ) |
| 5 | Dựng mẫu `"%" + q + "%"` không qua `LikePatterns` | TC430 (`q=%` ra cả bốn tài khoản thay vì một) |
| 6 | Bỏ `@ExceptionHandler` của khóa lạc quan | 6 test, đều 500 thay vì 409: `d90_staleAcceptIsRejectedByVersion`, TC334, `d93_staleCompleteIsRejectedByVersion`, TC349, `d94_reportRacingConfirmationIsRejectedByVersion`, TC429 |

Ba điểm của bước 6 không test nào phân biệt được, nên kiểm bằng đọc code:
- bắt lớp cha thay lớp con `OptimisticLockingFailureException`: mọi đường hiện có đều ném lớp con;
- câu danh sách phiên không còn đọc liên hệ: `SessionItem` không có ô để trả ra, chỉ log SQL thấy được;
- nhánh `default` của hai `switch`: không gọi được qua API khi enum chưa có giá trị mới.

Frontend (bước 7–10): làm hỏng trên bản chép của file `.ts` trong thư mục tạm, chạy các ca kiểm bằng Node. Lượt đối chứng (không sửa gì) của mỗi file đều 0 ca đỏ.

| Bước | Làm hỏng | Ca đỏ |
| --- | --- | --- |
| 7 | Hiện "Đánh giá" cả khi đã đánh giá | ca đã đánh giá |
| 7 | Cho đánh giá phiên đã hủy | ca `CANCELLED` |
| 7 | Không cho người bấm hoàn thành trước đánh giá | ca đó |
| 7 | Đảo chữ "Hoàn thành"/"Hủy" của `RESOLUTION_LABELS` | ca `RESOLUTION_LABELS` |
| 8 | `formatDate` dùng `getUTCDate`, `getUTCMonth`, `getUTCFullYear` | 2 ca qua nửa đêm giờ Việt Nam |
| 8 | Quên `+ 1` của tháng | 6 ca |
| 8 | Bỏ `pad` | 2 ca có ngày, tháng một chữ số |
| 9 | Đảo người gửi/người nhận trong `participantName` | 3 ca tra tên |
| 9 | Mã không khớp thì trả tên người gửi | ca `null`, ca mã admin |
| 9 | Đoán theo vị trí (người gửi là mã nhỏ hơn) | ca người nhận có mã nhỏ hơn |
| 9 | Đảo màu `Badge` của báo cáo | 2 ca màu |
| 10 | Mở khóa luôn về `ACTIVE` | ca chưa xác thực email |
| 10 | Đảo điều kiện email của `unlockTarget` | 2 ca mở khóa |
| 10 | Chỉ `ACTIVE` mới khóa được | ca `PENDING_VERIFICATION` |
| 10 | `=== null` đổi thành `!emailVerifiedAt` | **Không ca nào đỏ**: đột biến tương đương. `emailVerifiedAt` là `Instant` của Java, ra JSON chỉ có thể là chuỗi ISO hoặc `null`, không có chuỗi rỗng để phân biệt (đã ghi ở kế hoạch bước 10) |

## Phần "Tự kiểm" của từng bước

| Bước | Tự kiểm của kế hoạch | Kết quả |
| --- | --- | --- |
| 1 | Đổi `rating` sang `Integer` thì app không khởi động; TC355, test D92 tuần 6 vẫn xanh sau khi đổi câu `EXISTS` | Đạt (bảng trên) |
| 2–5 | Làm hỏng code | Xem bảng trên |
| 6 | Log SQL của TC339, TC351 trước và sau khi sửa; toàn bộ test xanh | Đạt: câu danh sách có `cast(null as varchar)` ở 5 vị trí, câu chi tiết (TC340) vẫn đọc đủ; 557 test xanh, `git diff --stat -- backend/src/test` rỗng |
| 7 | `sessionView.ts` chạy bằng Node; phần cần trình duyệt người dùng tự làm | Node: 11/11 ca, 4/4 lần làm hỏng đỏ. Trình duyệt (TC439–TC441): đạt sau khi sửa ô nhập nhiều dòng (2026-11-29, mục "Kiểm thủ công") |
| 8 | `formatDate` chạy bằng Node; phần cần trình duyệt người dùng tự làm | Node: 7/7 ca, 3/3 lần làm hỏng đỏ; chạy với `TZ=UTC` thì đỏ đúng các ca qua nửa đêm. Trình duyệt (TC442): đạt (2026-11-29) |
| 9 | `reportView.ts` chạy bằng Node; S09 sau khi chuyển `ReasonDialog` ra file chung | Node: 9/9 ca, 4/4 lần làm hỏng đỏ. Diff của S09 chỉ có import và hai tham số `fieldLabel`, `fieldName`, chữ không đổi. Trình duyệt (TC443): đạt (2026-11-29) |
| 10 | `accountView.ts` chạy bằng Node | Node: 11/11 ca, 3/4 lần làm hỏng đỏ, lần còn lại là đột biến tương đương. Trình duyệt (TC444, TC445): đạt (2026-11-29) |

## Đối chiếu code với quyết định (D102–D115)

Đối chiếu một lượt (2026-11-28). Lượt này do chính phiên AI đã viết code thực hiện, **không phải** review độc lập như tuần 6. Cách làm: đọc code của `review`, `admin`, các Entity và Repository liên quan, `SecurityConfig`, `GlobalExceptionHandler` và các màn S06, S09, A02, A03, so với từng câu của quyết định và mục "Chốt ở bước này" của kế hoạch. Phần tài liệu của D114 thì grep trong spec, TK và README bộ kiểm thử ràng buộc.

| D | Đã làm ở đâu | Kết quả |
| --- | --- | --- |
| D102 | Đủ 8 API: `SessionReviewController`, `UserReviewController` (2), `AdminReportController` (3), `AdminUserController` (3); màn mới A02, A03; sửa S06, S09 | Khớp |
| D103 | `SecurityConfig`: `/api/admin/**` dùng `hasRole("ADMIN")`; `/api/sessions/**`, `/api/users/**` dùng `ACTIVE_STUDENT`. Không còn `Instant.now()` hay `@CreationTimestamp` trong `review`, `admin`, `exchange`. Chuỗi tự do cắt bằng `strip()`. Danh sách xếp `created_at`, `id` giảm dần. Khóa lạc quan ra 409 | Khớp |
| D104 | `CreateReviewRequest` (`BigDecimal` + `@StarRating`, `comment` rỗng thành `null`); `ReviewService.create` kiểm 404 → 403 → 409 → 409, không đụng `version` của phiên; 201 không có `Location` | Khớp |
| D105 | `PublicUserService.findVisible` dùng chung; `ReviewRepository.findReceivedRows` là một câu JOIN, không lọc trạng thái người viết; `Rounding.round3` dùng chung với `/api/matches` | Khớp |
| D106 | `matching/` chỉ đổi `Rounding`; TC417, TC418, TC428 kiểm qua `/api/matches` | Khớp |
| D107 | `AdminReportService.resolve`: 404 → 409 → 409, một `@Transactional`, giờ từ `Clock`, `flush` trước khi dựng response; `cancelByAdmin` giữ `started_at`; `ResolveReportRequest` bắt buộc `note` ở cả hai hướng | Khớp |
| D108 | `AdminReportItem` không có liên hệ, địa điểm/link; `AdminReportDetail` có liên hệ cả hai người, không có email | Khớp |
| D109 | `AdminUserService`: 404 → ADMIN → LOCKED; `User.unlock()` theo `emailVerifiedAt`; controller không có `@RequestBody`; `User` có `@DynamicUpdate` | Khớp |
| D110 | `UserRepository.findStudentsForAdmin`: chỉ `STUDENT`, `ILIKE … ESCAPE` trên họ tên hoặc email, `LIMIT 50`; `q` cắt rồi mới đếm 255 | Khớp |
| D111 | S09: nút và hộp thoại đánh giá, "Bạn đã đánh giá phiên này.", hộp "Quản trị viên đã chốt phiên". S06: `Promise.all` ba API, "Chưa có đánh giá", tên người viết không có link | Khớp |
| D112 | Menu admin 3 mục theo thứ tự; A02 danh sách và chi tiết; A03; chuyển hướng theo D76 | Code khớp; **câu chữ của D112 đã sửa** (dòng dưới) |
| D113 | Backend: bắt `OptimisticLockingFailureException`; nhánh `default` ở `cancel` và `resolve`; `findRowsOf` dùng `CAST(NULL AS String)`. Frontend S09: cờ `reloading`, `aria-disabled`, chữ ẩn "(mở trong tab mới)", `Field` hiện gợi ý cùng lỗi | Khớp; phần dời sang tuần 8 đúng như đã chốt |
| D114 | Spec 6.3 (R52, R44, R45); TK 3.1 `NO ACTION`; ERD có 3 khóa ngoại; TK 4.10 có 3 dòng quyền admin; TK 6.1 có A03; bộ kiểm thử ràng buộc 94 ca | Khớp; hình h3_1, h4_2, h4_3 vẽ lại khi viết báo cáo, như D114 đã định (`66b4025`) |
| D115 | Code không có cột lý do khóa, không gửi thư, tối đa 50 dòng | Khớp; các hạn chế đã đưa vào báo cáo (mục 7.2 của `Noi_dung_bao_cao_Tuan_7.md`) |

| Kết quả | Chỗ lệch | Xử lý |
| --- | --- | --- |
| Tài liệu rộng hơn code | D112 ghi "Mọi lỗi hiện `detail` bằng `Notice` rồi tải lại". Thực tế có hai ngoại lệ. Một: lỗi theo trường (`note` ở A02, `q` ở A03) hiện dưới ô, và chính TC443 đòi như vậy với "Chưa nhập ghi chú". Hai: tải trang thất bại thì hiện `LoadError` có "Thử lại", không tự tải lại. Kế hoạch bước 9, 10 đã ghi đúng nhưng D112 chưa được sửa ngược trong commit bước 10. Thêm nữa, thẻ A02 có dòng "Kết quả" mà D112 chưa liệt kê | Sửa câu chữ D112 – `358dd9d` |
| Tài liệu dễ đọc nhầm | `docs/tuan_2/kiem_thu/README.md`, mục "Kết quả": dòng đầu in đậm "73/73 PASS", còn kết quả mới nhất 94/94 nằm ở cuối đoạn | Đưa "94/94 PASS" lên đầu – `358dd9d` |

### Truy vết quyết định → ca, test

| Quyết định | Kiểm bằng |
| --- | --- |
| D102 phạm vi | Cả bộ ca; FR-14 dùng lại TC359–TC361 tuần 6 |
| D103 quyền, thứ tự kiểm, `Clock`, chuỗi, danh sách | TC401, TC403, TC404, TC407, TC408, TC412, TC414, TC419, TC421, TC423, TC426, TC430, TC435 |
| D104 gửi đánh giá | TC401–TC410, TC427 |
| D105 đánh giá nhận được | TC411–TC416, TC436 |
| D106 Reputation, R44, admin chốt hủy | TC417, TC418, TC428 |
| D107 chốt phiên | TC421–TC425, TC427–TC429, TC440 (thủ công), TC443 (thủ công); 1 test D107 |
| D108 hàng đợi, chi tiết | TC419, TC420, TC426, TC443 (thủ công) |
| D109 khóa, mở khóa, `@DynamicUpdate` | TC432–TC438, TC444 (thủ công); 4 test D109 |
| D110 danh sách tài khoản | TC430, TC431, TC435, TC444 (thủ công); 2 test D110 |
| D111 S09, S06 | TC439, TC440, TC442 (thủ công); 18 ca kiểm bằng Node (bước 7, 8) |
| D112 A02, A03, menu | TC443–TC445 (thủ công); 20 ca kiểm bằng Node (bước 9, 10) |
| D113 điểm nhỏ tuần 6 | TC441 (thủ công, phần S09 và `Field`); phần backend: toàn bộ test cũ xanh, 6 test đỏ khi bỏ bộ bắt khóa lạc quan |
| D114 đồng bộ tài liệu | Bộ kiểm thử ràng buộc tuần 2: 94/94 (2026-11-27) |
| D115 hạn chế | TC406, TC428, TC431 |

## Kiểm thủ công

TC439–TC445 chạy ngày 2026-11-29 bằng Chrome 158 headless điều khiển qua DevTools Protocol, cùng cách tuần 6 (script viết riêng, không nằm trong repo): **63 lượt kiểm, đạt 63**.
- **Môi trường:** DB tạm `skillexchange_w7m` tạo bằng `createdb` và xóa sau khi xong, để tài khoản thử không vào DB dev. Mỗi người dùng một browser context riêng.
- **Thao tác:** bấm chuột và gõ phím đi qua sự kiện thật của Chrome (`Input.dispatchMouseEvent`, `Input.dispatchKeyEvent`, `Input.insertText`).
- **Dữ liệu:** dựng qua API như người dùng thật. An, Bình, Chi đã xác thực email; Dung chưa xác thực. Bảy phiên ở các trạng thái từng ca cần; ba báo cáo, trong đó hai báo cáo admin chốt qua API, một báo cáo gửi từ S09 ở TC441. Mã xác thực lấy từ thư trong Mailpit.
- **Giả lập:** mạng chậm bằng `Network.emulateNetworkConditions` (trễ 1,5 giây); chặn `/reviews` bằng `Fetch.failRequest`; tên và mô tả trợ năng đọc từ cây Accessibility của Chrome.
- **Chưa làm:** chưa bấm thử bằng tay trên trình duyệt thật; chưa thử với trình đọc màn hình thật.

Lượt chạy đầu tìm ra **1 lỗi thật** ở TC439. Các chỗ trượt khác là lỗi của script (bộ chọn menu, chữ ẩn `sr-only` lẫn vào dòng điểm, chữ của nút xác nhận) và đã sửa trong script.

| Lỗi | Thấy bằng cách nào | Sửa |
| --- | --- | --- |
| `Textarea` của shadcn/ui có `field-sizing-content` (ô nở theo nội dung). **Chiều ngang:** một chuỗi dài không dấu cách đẩy cả hộp thoại rộng ra. Một URL 110 ký tự làm nội dung hộp thoại đánh giá tràn 392 px sang phải ở 360 px và 253 px ở 1280 px: câu mô tả, ô nhập, nút "Gửi" bị cắt. Ô "Giới thiệu" ở S03 cũng tràn nhưng bị thẻ che. **Chiều dọc:** sửa xong chiều ngang mới lộ ra. 1000 ký tự ở 360 px làm ô cao khoảng 34 dòng. Hộp thoại không tự cuộn nên cao quá màn hình, mất tiêu đề và nút "Gửi". Lỗi có từ tuần 6 ở mọi ô nhập nhiều dòng, nhưng chưa ca nào thử nội dung dài | Ảnh `tc439_s09_360_toi_hop_thoai.png`. Phép kiểm của script lúc đó chỉ đo khung ngoài hộp thoại (16–344 px), nên vẫn báo đạt | `src/index.css` thêm quy tắc `[data-slot="textarea"]` gồm `max-h-48 wrap-anywhere`: chuỗi dài được ngắt giữa chữ; quá khoảng 8 dòng thì cuộn trong ô. Quy tắc áp cho cả 6 chỗ dùng `Textarea` trong code: S03 (2 ô), S07, S08, `ReasonDialog` (hộp thoại lý do của S09, ghi chú của A02), hộp thoại đánh giá. Không sửa `components/ui/textarea.tsx`, theo kế hoạch tuần 6 bước 10 (không sửa tay component shadcn/ui ngoài 3 ngoại lệ đã ghi). Script thêm hai phép đo: phần tràn bên trong hộp thoại, và mép trên, mép dưới so với màn hình. Đo lại: URL 110 ký tự không còn tràn ở 360 px và 1280 px; ô ở S03 nằm trong 328 px; với 1000 ký tự ở 360 px, hộp thoại nằm trong khoảng 116–664 px của khung cao 780 px |

Bảng dưới là lượt chạy trên code đã sửa.

| Ca | Kết quả |
| --- | --- |
| TC439 – S09 đánh giá | Đạt.<br>- An mở phiên P (đã hoàn thành): có nút "Đánh giá Trần Thị Bình". Hộp thoại báo trước "Gửi rồi thì không sửa, không xóa được".<br>- Gửi khi chưa chọn sao: "Chưa chọn số sao" nối với nhóm sao bằng `aria-describedby`, hộp thoại vẫn mở.<br>- Chỉ dùng bàn phím: Tab 1 lần tới "1 sao", Space rồi 3 lần mũi tên phải thì chọn đúng "4 sao", chữ "4/5". Sao 1–4 màu `warning`, sao 5 không.<br>- Gửi nhận xét 2 dòng (Enter giữa hai dòng): hiện "Đã gửi đánh giá.", nút biến mất, có "Bạn đã đánh giá phiên này.". API lưu 4 sao và đúng 2 dòng.<br>- Bình vẫn thấy "Đánh giá Nguyễn Văn An".<br>- Dán 1005 ký tự: ô chỉ nhận 1000.<br>- 360 px, chế độ tối, ô chứa 1000 ký tự không dấu cách: hộp thoại nằm trong khung, không tràn. Tương phản tiêu đề 17.04:1, sao đã chọn 10.35:1.<br>Ảnh `tc439_s09_da_danh_gia.png`, `tc439_s09_360_toi_hop_thoai.png` |
| TC440 – S09 kết quả chốt | Đạt.<br>- (a) An mở W1 (admin chốt hủy với ghi chú "Buổi học không diễn ra"): hộp "Quản trị viên đã chốt phiên: Hủy", "Ghi chú: Buổi học không diễn ra", "Lúc …" đúng `resolvedAt` theo giờ máy. Hộp "Phiên đã hủy" ghi "Quản trị viên đã hủy lúc …", lý do là ghi chú. Không có nút nào.<br>- (b) Bình mở W2 (chốt hoàn thành): hộp "… Hoàn thành" kèm ghi chú và thời điểm; có nút "Đánh giá Nguyễn Văn An".<br>Ảnh `tc440a_s09_chot_huy.png`, `tc440b_s09_chot_hoan_thanh.png` |
| TC441 – điểm nhỏ D113 | Đạt.<br>- Mạng chậm, bấm "Hoàn thành": trong lúc chờ, "Hoàn thành" và "Hủy phiên" đều khóa; bấm thêm không mở hộp thoại; đúng 1 request `complete`.<br>- Gửi báo cáo sự cố (API không trả phiên nên trang tải lại): trong lúc tải lại, nút "Báo cáo sự cố" khóa; đúng 1 request báo cáo.<br>- Phiên hẹn sau 1 ngày: Tab 11 lần tới "Bắt đầu"; nút có `aria-disabled="true"`, không có `disabled`. Cây trợ năng: tên "Bắt đầu", mô tả "Mở lúc …" (giờ hẹn trừ 15 phút), `disabled: true`. Enter và Space không gửi request.<br>- Link địa điểm có tên trợ năng "https://meet.google.com/… (mở trong tab mới)".<br>- S07 để trống địa điểm/link: dưới ô có cả gợi ý "Người nhận chỉ thấy sau khi chấp nhận" lẫn lỗi "Chưa nhập địa điểm hoặc link".<br>Ảnh `tc441_s07_loi_va_goi_y.png` |
| TC442 – S06 | Đạt.<br>- Bình có 3 đánh giá: 4 sao kèm nhận xét 2 dòng từ An (gửi qua S09 ở TC439), 4 sao không nhận xét từ Chi, 5 sao từ An.<br>- S06 hiện "★ 4.333 · 3 đánh giá", đúng chuỗi `ratingAverage` của `GET /api/users/{Bình}/reviews`. Danh sách đúng thứ tự API.<br>- Mỗi dòng có hình "n sao" (`role="img"`), ngày `dd/MM/yyyy` khớp `createdAt`, tên người viết không có link. Nhận xét 2 dòng giữ xuống dòng (`white-space: pre-line`).<br>- S06 Chi: "Chưa có đánh giá".<br>- Chặn `/reviews`: cả trang là `LoadError` "Không kết nối được máy chủ…" kèm "Thử lại", không còn phần hồ sơ. Bỏ chặn rồi bấm "Thử lại" thì trang tải đủ.<br>- 360 px: `scrollWidth` 360.<br>Ảnh `tc442_s06_chan_reviews.png`, `tc442_s06_360.png` |
| TC443 – A02 | Đạt.<br>- Danh sách mặc định "Chờ xử lý", chỉ có B1. Thẻ có mã báo cáo, mã phiên, hai người, người báo cáo, lúc gửi, lý do, `Badge` "Chờ xử lý"; không có liên hệ hay địa điểm/link.<br>- Lọc "Đã xử lý": 2 báo cáo; "Tất cả": 3.<br>- Chi tiết: đủ điện thoại và liên hệ khác của cả hai người, kỹ năng, giờ, thời lượng, hình thức, link, lúc bắt đầu, "Bấm hoàn thành trước: Nguyễn Văn An".<br>- Hộp thoại chốt hủy ghi rõ phiên được "tính vào tỉ lệ hoàn thành của cả hai bên". Ghi chú trống: "Chưa nhập ghi chú" dưới ô (gợi ý vẫn hiện), hộp thoại vẫn mở.<br>- Chốt xong: hiện "Đã chốt hủy phiên."; khung kết quả có "Đã chốt phiên: Hủy", ghi chú, "Người chốt: Quản trị viên", thời điểm; hai nút chốt biến mất.<br>- Hai tab cùng mở một báo cáo khác: tab 1 chốt hoàn thành; tab 2 chốt hủy thì nhận 409, hiện "Báo cáo đã được xử lý" rồi tải lại, thấy ghi chú của tab 1.<br>- 360 px, chế độ tối (cả chi tiết và danh sách): không cuộn ngang, tương phản tiêu đề 17.04:1.<br>Ảnh `tc443_a02_da_chot.png`, `tc443_a02_tab2_409.png`, `tc443_a02_360_toi.png`, `tc443_a02_danh_sach_360_toi.png` |
| TC444 – A03 | Đạt.<br>- Không có dòng nào của tài khoản admin.<br>- Tìm "chi.le" (một phần email) và "Minh Chi" (một phần họ tên) đều ra đúng Chi. Lọc "Đã khóa" khi chưa khóa ai: danh sách trống.<br>- Bấm "Khóa Lê Minh Chi" rồi "Quay lại": không có request `lock`, Chi vẫn "Đang hoạt động", tiêu điểm về đúng nút vừa bấm.<br>- Xác nhận "Khóa tài khoản": `Badge` "Đã khóa", nút đổi thành "Mở khóa Lê Minh Chi".<br>- Chi đang đăng nhập (context khác) bấm "Yêu cầu": `GET /api/requests` nhận 403, trang hiện "Tài khoản đã bị khóa" kèm "Thử lại".<br>- Mở khóa Chi: hộp thoại báo trước "Tài khoản về Đang hoạt động"; xong thì thành "Đang hoạt động".<br>- Khóa rồi mở khóa Dung (chưa xác thực): hộp thoại báo trước "Chưa xác thực"; xong thì thành "Chưa xác thực".<br>- Thêm 51 tài khoản cho đủ 55 sinh viên: hiện 50 dòng và câu "Chỉ hiện 50 tài khoản mới nhất, hãy tìm để thu hẹp.".<br>- 360 px: bảng ẩn, 50 thẻ, không cuộn ngang; chế độ tối đạt.<br>Ảnh `tc444_a03_1280.png`, `tc444_chi_bi_khoa.png`, `tc444_a03_360_toi.png` |
| TC445 – menu, chuyển hướng | Đạt.<br>- Admin đăng nhập trên S01 thì vào `/admin/skills`. Menu đúng 3 mục theo thứ tự, icon `lucide-tags`, `lucide-flag`, `lucide-users`. Gõ `/sessions/1` hay `/users/1` đều về `/admin/skills`.<br>- Sinh viên đăng nhập: menu "Hồ sơ, Kỹ năng, Gợi ý, Tìm kiếm, Yêu cầu, Phiên", như tuần 6. Gõ `/admin/reports`, `/admin/reports/1`, `/admin/users` đều về `/profile` |

Hình 5.16–5.19 của báo cáo chính chụp trong cùng lượt chạy, lưu ở `docs/hinh/h5_16_s09_danh_gia.png` … `h5_19_a03_360.png`, độ phân giải 1,5×. Riêng Hình 5.19 chụp 2× và ghép hai khung 360 px cạnh nhau: danh sách dạng thẻ và hộp thoại xác nhận khóa. Lý do: lớp phủ của hộp thoại làm mờ các thẻ phía sau, chụp chung một khung thì không đọc được danh sách. Hình 6.6 vẽ lại từ `ket_qua.txt`, cùng cách Hình 6.5 của tuần 6.

## Giới hạn

- **Bảy ca thủ công chạy bằng Chrome headless do script điều khiển**, chưa bấm tay trên trình duyệt thật. Trợ năng mới kiểm qua cây Accessibility của Chrome, chưa thử với trình đọc màn hình thật.
- **Frontend chưa có test tự động.** Script Node và script kiểm thủ công chạy từ thư mục tạm, không lưu trong repo; kiểu TypeScript vẫn là lưới an toàn chính.
- Bảng "Làm hỏng code" được chạy rải rác trong lúc làm từng bước, chưa chạy lại cả bảng một lượt trên worktree riêng như tuần 6.
- Đột biến "bỏ `@Version`" không tách riêng được: cả luồng phiên tuần 6 dựa vào nó, nên tuần 7 thay bằng đột biến "ghi báo cáo trong transaction riêng".
- Đối chiếu D102–D115 là một lượt do chính phiên đã viết code, chưa có review độc lập.
- Ba điểm phòng xa của bước 6 chỉ kiểm bằng đọc code (xem "Làm hỏng code").
- `users.created_at` theo giờ thật (D18), không theo `Clock`, nên TC430, TC431 phải chèn tài khoản bằng SQL với `created_at` ghi rõ (⚠4).
- Gói JavaScript 564 kB (gzip 172 kB) vượt ngưỡng cảnh báo 500 kB của Vite; chưa tách code theo trang (xem lại khi deploy, tuần 8). Tuần 8 chốt không tách, ghi thời gian tải trang đầu trên URL thật (quyết định tuần 8, D128).
- **Hạn chế đã chốt ở D115:**
  - điểm đánh giá là đánh giá đối tác nói chung, kể cả trong phiên một chiều;
  - admin chốt hủy thì phiên được tính vào tỉ lệ hoàn thành của cả hai bên, kể cả người đã bấm hoàn thành;
  - đánh giá không sửa, không xóa được;
  - khóa tài khoản không lưu lý do, không báo cho người bị khóa;
  - danh sách tài khoản tối đa 50 dòng, không phân trang;
  - hai lệnh khóa/mở khóa chạy chồng thì lệnh ghi sau thắng.
- **Dời sang tuần 8 (D113; tuần 8 làm ở D125 và D129 của quyết định tuần 8):**
  - các điểm nhỏ ở S04, S07, S08, A01, `PageSkeleton`, Ctrl+B của `Sidebar`, `whitespace-nowrap` của `Badge`, biến `--chart-*`, nút "Close" của `DialogFooter`;
  - hàng đợi `GET /api/admin/reports` vẫn đọc liên hệ hai người và địa điểm/link dù `AdminReportItem` không trả ra (`ReportRow` dùng chung với chi tiết).
- Chưa đo độ phủ mã (coverage).
