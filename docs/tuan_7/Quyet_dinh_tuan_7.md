# QUYẾT ĐỊNH TRIỂN KHAI – TUẦN 7

Chốt ngày 2026-11-27. File này là tài liệu mới nhất cho phạm vi tuần 7. Nếu khác spec tuần 1, thiết kế tuần 2 hoặc quyết định tuần 3–6 thì file này đúng. Khi thêm hoặc đổi một quyết định ở đây, phải sửa luôn các tài liệu cũ nhắc tới điểm đó trong cùng commit. Mã quyết định đánh số tiếp theo tuần 6 (D102 trở đi).

Kế hoạch thực hiện: `docs/tuan_7/ke_hoach_tuan_7.md`. Ca kiểm thử: `docs/tuan_7/kiem_thu/ca_kiem_thu.md`.

**Nguồn:** đợt 4b của rà soát (R40, R41 phần tài khoản, R44, R45, R52–R54; người dùng duyệt "theo gợi ý" ngày 2026-10-29) và Q1–Q12 của kế hoạch tuần 7 (người dùng duyệt "theo đề xuất" ngày 2026-11-27). Phương án chọn theo tiêu chí "ít ảnh hưởng nhất tới việc đã làm" như tuần 5–6. Ba mục đổi so với tài liệu cũ, có lý do ở từng dòng: Q3 (admin không gọi `/api/sessions/{id}`, khác TK 4.7), Q4 (điểm trung bình không nằm trong `GET /api/users/{id}`, khác TK 4.3), Q5 (khóa/mở khóa bằng hai endpoint, khác body `{status}` đã duyệt ở R41). Phát hiện khi viết file này: lệnh khóa và lệnh sửa hồ sơ chạy chồng nhau có thể ghi đè trạng thái (D109, mục "Ghi đè khi chạy chồng").

## 1. Phạm vi và quy ước chung

| Mã | Quyết định |
| --- | --- |
| D102 | **Phạm vi tuần 7 (spec 9; Q10, Q11).** Làm: FR-07 (`POST /api/sessions/{id}/reviews`, `GET /api/users/{id}/reviews`, phần đánh giá ở S06 và S09); Reputation từ đánh giá thật (D106); FR-09 phần quản trị (`GET /api/admin/reports`, `GET /api/admin/reports/{id}`, `POST /api/admin/reports/{id}/resolve`, màn hình A02); FR-08 phần tài khoản (`GET /api/admin/users`, `POST /api/admin/users/{id}/lock`, `POST /api/admin/users/{id}/unlock`, màn hình A03); spec 7.1 nhóm 5 phần đánh giá. **FR-14** (lịch sử trao đổi, Nên có) coi như đã đáp ứng bằng bộ lọc trạng thái của S08, S09 (xem lại yêu cầu và phiên đã kết thúc), không thêm API hay màn hình (Q10). Không làm: FR-12, FR-13, FR-23 (tuần 8 chốt không làm, quyết định tuần 8, D116), đo end-to-end `GET /api/matches` (tuần 8, D61, D127), deploy (R47; tuần 8, D118–D122). Các điểm nhỏ còn từ tuần 6: D113. |
| D103 | **Quyền, thứ tự kiểm, thời gian, chuỗi, danh sách.** `POST /api/sessions/{id}/reviews` và `GET /api/users/{id}/reviews` nằm dưới `/api/sessions/**`, `/api/users/**` nên cần quyền `ACTIVE_STUDENT` (D44): admin và tài khoản chưa xác thực nhận 403 ở filter. Các API `/api/admin/**` dùng luật `hasRole("ADMIN")` sẵn có (D73): sinh viên 403, không vé 401. Thứ tự kiểm như D87: 401 → 403 ở filter → 400 (tham số, `{id}` không phải số theo D38, body) → 404 → 403 (không tham gia) → 409. Mốc thời gian mới (`reviews.created_at`; `resolved_at` của báo cáo; `completed_at`, `cancelled_at` của phiên do admin chốt) lấy từ bean `Clock` (mở rộng D18, D88), không dựa vào `DEFAULT now()` của cột. Chuỗi tự do (`comment`, `note`, `q`) cắt khoảng trắng hai đầu bằng `strip()`, độ dài đếm sau khi cắt (D16, D88). Danh sách xếp `created_at` giảm dần rồi `id` giảm dần, chưa phân trang (như D91, D92), trừ `GET /api/admin/users` (D110). Vi phạm ràng buộc unique khi hai lệnh chạy song song: 409 "Dữ liệu xung đột với dữ liệu đã có" (lưới D24). Thất bại vì khóa lạc quan: 409 "Dữ liệu vừa được thay đổi, hãy tải lại" (D90). API có body mà gửi không có body: 400 "Nội dung JSON không đọc được" (như D88). |

## 2. Đánh giá (FR-07)

| Mã | Quyết định |
| --- | --- |
| D104 | **Gửi đánh giá `POST /api/sessions/{id}/reviews` (R45, Q7, Q8; spec 6.3; TK 4.8).** Body `{rating, comment}`. Kiểm theo thứ tự, gặp lỗi đầu tiên thì dừng, trừ bước (1): (1) Bean Validation trả cùng lúc mọi lỗi theo trường: `rating` thiếu → "Chưa chọn số sao"; `rating` ngoài 1–5 hoặc có phần lẻ khác 0 (ví dụ `4.5`) → "Số sao từ 1 đến 5"; `4.0` được coi là 4; `comment` không bắt buộc, rỗng sau khi cắt thì lưu `NULL`, dài hơn 1000 ký tự → "Nhận xét dài tối đa 1000 ký tự". `rating` viết dạng chuỗi số được đọc như số, giống các ô số khác (D113): `"4"` được nhận như 4, `"4.5"` bị từ chối như 4.5; chuỗi không phải số (`"abc"`) hoặc giá trị không phải số (`true`) là JSON không đọc được (chốt khi viết ca kiểm thử, ⚠1; Jackson 3.1.5 đọc vào ô `BigDecimal` đúng như vậy, đã chạy thử). Lý do của cách kiểm `rating` (Q7): Jackson 3.1.5 với cấu hình mặc định đọc `4.5` vào ô `Integer` thành 4 mà không báo lỗi (đã chạy thử), nên DTO nhận `rating` ở kiểu giữ được phần lẻ rồi tự kiểm; chỉ áp cho `rating`, các ô số nguyên khác giữ hành vi hiện có (D113). (2) Không có phiên → 404 "Không tìm thấy phiên". (3) Người gọi không tham gia phiên → 403 "Bạn không tham gia phiên này". (4) Phiên không `COMPLETED` → 409 "Chỉ đánh giá được phiên đã hoàn thành". (5) Người gọi đã đánh giá phiên này → 409 "Bạn đã đánh giá phiên này"; hai lệnh gửi song song cùng qua bước (5) thì `UNIQUE (session_id, reviewer_id)` chặn lệnh sau, lưới D24 trả 409. Người được đánh giá (`reviewee_id`) là người tham gia còn lại. Phiên `COMPLETED` do admin chốt (D107) cũng đánh giá được. Không xét trạng thái tài khoản của bên kia (như R37): đánh giá được người nay đã bị khóa (Q8). Không sửa, không xóa, không có thời hạn (R45). Gửi đánh giá không đổi `version` của phiên: phiên `COMPLETED` là trạng thái cuối, không thao tác nào khác ghi lên nó, chống trùng đã có ràng buộc unique. Thành công: 201, body `ReviewResponse` (mục 5.2), không có header `Location` (như D94). Lệnh bị từ chối không đổi dữ liệu. Sau khi gửi, `myReviewed` trong chi tiết phiên của người viết là `true`, của bên kia không đổi (D92). |
| D105 | **Đánh giá nhận được `GET /api/users/{id}/reviews` (Q4, Q8; TK 4.3).** Người được xem phải `ACTIVE` và `STUDENT`, ngược lại 404 "Không tìm thấy người dùng" (cùng câu với `GET /api/users/{id}`, không lộ trạng thái tài khoản); xem của chính mình được. Trả 200 một object `UserReviewsResponse` (mục 5.2) gồm `ratingAverage`, `reviewCount`, `reviews`. `ratingAverage` là trung bình mọi đánh giá người đó nhận được, làm tròn 3 chữ số thập phân kiểu HALF_UP như `ratingAverage` của `/api/matches` (TK 4.5; dùng chung hàm làm tròn của package `matching`), `null` khi chưa có đánh giá. `reviews` gồm mọi đánh giá nhận được, kể cả đánh giá do người nay đã bị khóa viết (Q8; khóa không đổi dữ liệu, D96), xếp `created_at` giảm dần rồi `id` giảm dần, chưa phân trang. Mỗi đánh giá có tên người viết; không có email, `phone`, `contactInfo`, mã phiên hay kỹ năng. Cùng một người thì `ratingAverage`, `reviewCount` ở đây bằng ở `/api/matches` (cùng nguồn: mọi dòng `reviews` có `reviewee_id` là người đó). **`GET /api/users/{id}` không đổi** (giữ đúng 7 khóa mà TC76 tuần 4 kiểm): điểm trung bình không thêm vào hồ sơ công khai mà nằm ở API này, vì S06 vẫn phải gọi API danh sách đánh giá (Q4). |
| D106 | **Reputation từ dữ liệu thật (FR-07; spec 4.3; D32, D43; R44).** Không sửa lõi `matching/` hay câu truy vấn: `MatchingDataRepository.findRatingsReceived` đã đọc mọi đánh giá nhận được và `ReputationCalculator` tính theo spec 4.3 từ tuần 4. Tuần 7 chỉ thêm test tích hợp qua `GET /api/matches`. **R44:** điểm đánh giá là đánh giá đối tác nói chung; điểm người học nhận trong phiên một chiều vẫn tính vào Reputation của người đó khi họ là ứng viên dạy. Ghi ở spec 6.3 và phần hạn chế. **Admin chốt hủy** phiên `WAITING_CONFIRMATION` (D107): phiên đã có `started_at` (CHECK của DB) nên được tính vào mẫu số CompletionRate của cả hai bên, đúng spec 4.3 và 6.2; hạn chế: người đã bấm hoàn thành cũng bị tính (D115). |

## 3. Admin xử lý báo cáo sự cố (FR-09 phần quản trị)

| Mã | Quyết định |
| --- | --- |
| D107 | **Chốt phiên `POST /api/admin/reports/{id}/resolve` (R40, Q1, Q2; spec 6.2; TK 4.9, 5.2).** Body `{resolution, note}`. Kiểm theo thứ tự: (1) Bean Validation: `resolution` thiếu → "Chưa chọn cách chốt phiên"; giá trị ngoài `SESSION_COMPLETED`, `SESSION_CANCELLED` là JSON không đọc được (enum, như `mode` ở D89); `note` thiếu hoặc rỗng sau khi cắt → "Chưa nhập ghi chú"; dài hơn 1000 ký tự → "Ghi chú dài tối đa 1000 ký tự". **`note` bắt buộc ở cả hai hướng** (Q1): FR-09 là yêu cầu Bắt buộc và ghi "kèm lý do"; thiếu ghi chú khi chốt hủy còn vi phạm CHECK `cancel_reason` của DB. (2) Không có báo cáo → 404 "Không tìm thấy báo cáo". (3) Báo cáo không `OPEN` → 409 "Báo cáo đã được xử lý". (4) Phiên của báo cáo không `WAITING_CONFIRMATION` → 409 "Phiên không còn chờ xác nhận"; đây là nhánh phòng vệ: qua API không có báo cáo `OPEN` trên phiên ở trạng thái khác (D94), nên chỉ dựng được bằng SQL. Thành công trong **một transaction**: `SESSION_COMPLETED` → phiên `COMPLETED`, `completed_at` = bây giờ, giữ `started_at`, `first_completed_by`; `SESSION_CANCELLED` → phiên `CANCELLED`, `cancelled_by` = admin, `cancel_reason` = ghi chú, `cancelled_at` = bây giờ, giữ `started_at` (D106); báo cáo → `RESOLVED`, `resolution`, `admin_note` = ghi chú, `resolved_by` = admin, `resolved_at` = bây giờ. **Không thêm CHECK `admin_note`** vào DB (Q2): service bảo đảm; ca A22 của bộ kiểm thử ràng buộc tuần 2 chốt báo cáo không có `admin_note` và vẫn đúng với DB. **Khóa lạc quan:** lệnh chốt luôn đổi phiên nên `version` của phiên tăng; hai lệnh chốt chồng nhau (hai tab) thì lệnh ghi sau nhận 409 "Dữ liệu vừa được thay đổi, hãy tải lại" và không đổi gì (bảng `incident_reports` không có cột `version`, nên dựa vào `version` của phiên). Không xét trạng thái tài khoản của hai người tham gia (R37). Trả 200 `AdminReportDetail` mới (mục 5.2). Sau khi chốt, chi tiết phiên của hai người tham gia có `resolution` = `{result, adminNote, resolvedAt}`, `openReport` = `null`; khi chốt hủy thì `cancelledBy` = `ADMIN`, `cancelReason` = ghi chú (D92, đã làm ở tuần 6). |
| D108 | **Hàng đợi và chi tiết báo cáo (Q3, Q9; R52; NFR-02; TK 4.9).** `GET /api/admin/reports?status=`: `status` không bắt buộc, ∈ {`OPEN`, `RESOLVED`}, sai giá trị thì 400 (D38), thiếu hoặc để rỗng thì trả mọi báo cáo; trả mảng `AdminReportItem` (mục 5.2), không có liên hệ và địa điểm/link. `GET /api/admin/reports/{id}`: trả `AdminReportDetail`, gồm `phone`, `contactInfo` hiện tại trong hồ sơ của **cả hai** người tham gia và địa điểm/link của phiên; đây là "tra cứu vi phạm" của NFR-02 và spec 6.3. **Admin chỉ xem phiên qua báo cáo** (R52): `/api/sessions/**` vẫn chỉ dành cho sinh viên `ACTIVE` (D86, D87); không có API cho admin xem phiên không bị báo cáo. Lý do (Q3): test D87 tuần 6 (đã duyệt) kiểm admin gọi `GET /api/sessions/{id}` nhận 403; mở API này cho admin thì phải sửa test đó và luật filter. Không API admin nào trả email trường của người tham gia phiên. |

## 4. Tài khoản (FR-08 phần còn lại)

| Mã | Quyết định |
| --- | --- |
| D109 | **Khóa và mở khóa `POST /api/admin/users/{id}/lock`, `POST /api/admin/users/{id}/unlock` (R41, R06, Q5; spec 6.3; TK 4.9).** Không có body (body nếu có bị bỏ qua). Thay cho `PUT /api/admin/users/{id}/status {status}` của TK 4.9 và R41, vì quy ước TK 4.1 đổi trạng thái bằng endpoint riêng, và mở khóa không đặt trạng thái theo ý client (R06) nên body `{status: "ACTIVE"}` có thể nhận lại trạng thái khác. Kiểm theo thứ tự: không có tài khoản → 404 "Không tìm thấy tài khoản"; `lock`: tài khoản `ADMIN` → 409 "Không thể khóa tài khoản quản trị", đã `LOCKED` → 409 "Tài khoản đã bị khóa", còn lại (`ACTIVE`, `PENDING_VERIFICATION`) → `LOCKED`; `unlock`: không `LOCKED` (kể cả tài khoản admin) → 409 "Tài khoản không bị khóa", còn lại → `ACTIVE` nếu `email_verified_at` có giá trị, ngược lại `PENDING_VERIFICATION` (R06). Trả 200 `AdminUserItem` mới (mục 5.2). `updated_at` do Hibernate ghi như D18. **Hiệu lực ngay:** `AccountStatusFilter` đọc lại tài khoản ở mỗi request (D13), nên vé đã cấp của người bị khóa nhận 403 "Tài khoản đã bị khóa" từ request kế tiếp; đăng nhập lại đúng mật khẩu nhận 403, sai mật khẩu 401 (D13, R07). Sau khi mở khóa, vé cũ chưa hết hạn dùng lại được (vé không chứa trạng thái tài khoản). Người bị khóa không xuất hiện trong gợi ý và tìm kiếm; hồ sơ và đánh giá nhận được của họ trả 404 (D105). Yêu cầu và phiên dở dang không đổi (D96, R37); đánh giá họ đã viết vẫn hiện và vẫn tính (D105). Không gửi thư báo, không lưu lý do khóa (DB không có cột; D115). **Ghi đè khi chạy chồng** (phát hiện khi viết quyết định): Entity `User` hiện ghi mọi cột trong câu `UPDATE`; nếu admin khóa đúng lúc người đó đang lưu hồ sơ (`PUT /api/me` đã đọc tài khoản `ACTIVE` trước khi lệnh khóa commit) thì câu `UPDATE` của hồ sơ ghi lại `status = ACTIVE` và lệnh khóa bị mất. Chốt: `User` dùng `@DynamicUpdate` để câu `UPDATE` chỉ ghi cột đã đổi; lệnh khóa chỉ ghi `status` (và `updated_at`), lệnh sửa hồ sơ không ghi `status`. Không thêm cột `version` cho `users` (cần migration, và hai lệnh khóa/mở khóa của cùng một admin chạy chồng nhau thì lệnh sau thắng là chấp nhận được). |
| D110 | **Danh sách tài khoản `GET /api/admin/users?q=&status=` (R41, Q6).** Chỉ gồm tài khoản `role = STUDENT`: A03 quản lý tài khoản sinh viên; gọi thẳng API khóa tài khoản admin vẫn bị chặn ở D109. `q` không bắt buộc, cắt khoảng trắng hai đầu, rỗng thì không lọc, dài hơn 255 ký tự (bằng cột `email`) → 400 theo trường `q` "q dài tối đa 255 ký tự" (cùng dạng với D45); `q` khớp chuỗi con của `full_name` **hoặc** `email`, không phân biệt hoa thường, phân biệt dấu, ký tự `\`, `%`, `_` hiểu theo nghĩa đen (D37). `status` không bắt buộc, ∈ {`PENDING_VERIFICATION`, `ACTIVE`, `LOCKED`}, sai giá trị thì 400 (D38). Xếp `created_at` giảm dần rồi `id` giảm dần, **tối đa 50 dòng**; trả mảng JSON không bọc, không báo "còn nữa" (như D45). Mỗi phần tử `AdminUserItem` (mục 5.2). Admin thấy email trường ở đây: NFR-02 chỉ cấm hiện email trên hồ sơ công khai. Danh sách không trả `phone`, `contactInfo`: admin chỉ xem liên hệ khi tra cứu vi phạm qua báo cáo (D108). |

## 5. Giao diện, điểm nhỏ, đồng bộ tài liệu, hạn chế

| Mã | Quyết định |
| --- | --- |
| D111 | **S09, S06 (Q8; TK 6.1).** **S09 chi tiết phiên:** phiên `COMPLETED` và `myReviewed = false` thì có nút "Đánh giá {tên bên kia}", mở hộp thoại chọn 1–5 sao (bắt buộc; nhóm nút chọn dùng được bằng bàn phím, sao tô màu `warning` như S05) và ô nhận xét (không bắt buộc, tối đa 1000 ký tự). Gửi xong hiện "Đã gửi đánh giá." và tải lại phiên. `myReviewed = true` thì thay nút bằng dòng "Bạn đã đánh giá phiên này."; không hiện lại đánh giá đã viết (`SessionDetail` chỉ có `myReviewed`). Lỗi theo trường hiện dưới ô, hộp thoại vẫn mở; lỗi khác đóng hộp thoại, hiện `detail` ở hộp lỗi đầu trang rồi tải lại phiên (như hộp thoại hủy phiên ở tuần 6). Có `resolution` thì hiện hộp "Quản trị viên đã chốt phiên: Hoàn thành" hoặc "... Hủy", kèm ghi chú và thời điểm (giờ máy). **S06 hồ sơ người khác:** tải song song hồ sơ và đánh giá nhận được; một trong hai lỗi thì `LoadError` cả trang (như S07). Phần đầu trang có "★ {ratingAverage} · {reviewCount} đánh giá" (số lấy nguyên văn API như S05, NFR-09) hoặc "Chưa có đánh giá". Danh sách đánh giá: số sao, nhận xét (giữ xuống dòng), tên người viết **không có link** (Q8: người viết có thể đã bị khóa, link sẽ ra trang 404), ngày viết. |
| D112 | **A02, A03, menu admin (Q9; TK 6.1, 6.2; D76, D81).** Menu admin: "Danh mục kỹ năng" (`Tags`), "Báo cáo sự cố" (`Flag`), "Tài khoản" (`Users`). Admin đăng nhập xong vẫn vào `/admin/skills` (D76); quy tắc chuyển hướng giữa trang sinh viên và trang admin của D76 áp cho cả các đường dẫn mới. **A02:** `/admin/reports` là danh sách, ô lọc trạng thái (mặc định "Chờ xử lý"; "Đã xử lý"; "Tất cả"), mỗi thẻ có mã báo cáo, mã phiên, hai người tham gia, người báo cáo, lúc gửi, lý do, `Badge` trạng thái, kết quả (Hoàn thành/Hủy, chỉ khi `RESOLVED`; thêm ở kế hoạch bước 9) và nút "Xem". `/admin/reports/:id` là chi tiết: lý do, người báo cáo; phiên gồm hai người tham gia kèm điện thoại và liên hệ khác, kỹ năng, giờ, thời lượng, hình thức, địa điểm/link, lúc bắt đầu, người bấm hoàn thành trước. Báo cáo `OPEN` có hai nút "Chốt hoàn thành" và "Chốt hủy phiên", mỗi nút mở hộp thoại nhập ghi chú (bắt buộc, tối đa 1000 ký tự) ghi rõ hệ quả (chốt hủy: tính vào tỉ lệ hoàn thành của cả hai bên; chốt hoàn thành: hai bên đánh giá được); báo cáo `RESOLVED` hiện kết quả, ghi chú, người chốt và lúc chốt. Trang riêng thay cho hộp thoại vì nội dung chi tiết không vừa hộp thoại ở 360 px (cùng lý do S07 là trang riêng). **A03:** `/admin/users` có ô tìm "Họ tên hoặc email", ô lọc trạng thái (Tất cả, Đang hoạt động, Chưa xác thực, Đã khóa), nút "Tìm"; danh sách hiện họ tên, email, `Badge` trạng thái, ngày tạo (dạng thẻ dưới 640 px); nút "Khóa" (kiểu `destructive`) cho tài khoản `ACTIVE`, `PENDING_VERIFICATION`, nút "Mở khóa" cho `LOCKED`; **cả hai hỏi xác nhận** bằng hộp thoại, vì khóa có hiệu lực ngay (D109). Có đúng 50 dòng thì ghi "Chỉ hiện 50 tài khoản mới nhất, hãy tìm để thu hẹp". **Lỗi ở A02, A03:** lỗi của lệnh chốt, khóa, mở khóa hiện `detail` bằng `Notice` rồi tải lại (báo cáo hoặc danh sách); lỗi theo trường hiện dưới ô, hộp thoại hoặc form vẫn mở (`note` "Chưa nhập ghi chú" ở A02 như TC443, `q` ở A03 như S10); tải trang thất bại thì hiện `LoadError` có nút "Thử lại", không tự tải lại (sửa câu chữ khi đối chiếu cuối tuần 7: bản trước ghi "mọi lỗi … rồi tải lại", rộng hơn cách làm của kế hoạch bước 9, 10 và TC443). Giao diện không kiểm lặp quy tắc của backend (như D76); quyền vẫn kiểm ở backend. |
| D113 | **Điểm nhỏ còn từ tuần 6 (Q11; README kiểm thử tuần 6, mục "Giới hạn").** **Sửa trong tuần 7** (nằm trong file tuần 7 đụng tới): backend: `GlobalExceptionHandler` bắt `OptimisticLockingFailureException` (lớp cha) thay cho `ObjectOptimisticLockingFailureException`; `switch` của `cancel` trong `ExchangeSessionService` có nhánh `default` ném lỗi (cùng mẫu: `switch (resolution)` của `AdminReportService.resolve`, chốt ở bước 6); `findRowsOf` của `ExchangeSessionRepository` không đọc `phone`, `contact_info` (và `location_or_link`, cũng không có trong `SessionItem`; chốt ở bước 6); sửa chú thích sai về câu cập nhật `version`. Frontend S09: khóa mọi nút trong lúc tải lại phiên; nút "Bắt đầu" chưa tới giờ dùng `aria-disabled` thay cho `disabled` (phím Tab tới được, trình đọc màn hình đọc được câu "Mở lúc …"); link địa điểm mở tab mới có chữ ẩn báo mở tab mới; `Field` hiện gợi ý cả khi ô có lỗi. **Dời sang tuần 8:** các điểm còn lại ở S04, S07, S08, A01, `PageSkeleton`, phím tắt Ctrl+B của `Sidebar`, `whitespace-nowrap` của `Badge`, biến `--chart-*`, nút "Close" của `DialogFooter`; cùng dạng với `findRowsOf` nhưng ở code tuần 7: hàng đợi `GET /api/admin/reports` đọc liên hệ hai người và địa điểm/link dù `AdminReportItem` không trả ra (`ReportRow` dùng chung với chi tiết, bước 4; phát hiện ở bước 6, người dùng chọn dời). Tuần 8 làm phần backend ở D125, phần giao diện ở D129. **Ghi thành quy tắc theo hành vi hiện có, không sửa code:** tham số `status=` để rỗng coi như không truyền; độ dài chuỗi đếm theo đơn vị UTF-16 (emoji tính 2, như D16); ô thời điểm nhận cả số epoch; ô số nguyên vượt giới hạn `int` ra 400 "Nội dung JSON không đọc được"; ô số nguyên (trừ `rating`, D104) nhận số thực và cắt bỏ phần lẻ; mọi ô số, kể cả `rating`, nhận cả chuỗi số (`"4"`). |
| D114 | **Đồng bộ tài liệu đợt 4b (R41, R52–R54; Q12).** R52: spec 6.3 bỏ câu "`has_rated` lưu riêng", thay bằng "suy ra từ việc có dòng `reviews`" như TK 3.3; TK 4.10 thêm dòng khóa/mở khóa và xem báo cáo (kèm phiên bị báo cáo); truy vết FR-07 đã có S06. R53 (Q12): bộ kiểm thử ràng buộc tuần 2 thêm 21 ca (A24–A29: `DEFAULT`, `CASCADE`; B45–B59: CHECK `completed_at`, nửa `cancelled_at`, miền giá trị, `skill_categories.name` UNIQUE, cận dưới, khóa chính `user_learn_skills`, ba khóa ngoại của R54), chạy lại ngày 2026-11-27: 94/94 đạt, lược đồ không đổi. TK 3.6 và README của bộ kiểm thử ghi số ca mới; câu "mỗi ràng buộc ít nhất một câu vi phạm" thu về đúng phạm vi đã phủ: `CHECK`, `UNIQUE` (kể cả khóa chính và chỉ mục một phần); `NOT NULL` và khóa ngoại được kiểm đại diện. R54: ERD (TK 3.2) thêm khóa ngoại `first_completed_by`, `cancelled_by`, `resolved_by`; TK 3.3 ghi kiểu và DEFAULT của các bảng kỹ năng; TK 3.1 sửa "mặc định `RESTRICT`" thành "mặc định `NO ACTION`: chặn xóa dòng cha còn được tham chiếu". R41: TK 6.1 thêm A03; TK 6.2 ghi luồng của admin bằng chữ (như D76). Hình h3_1 (use case, thiếu "Khóa/mở khóa"), h4_2 (ERD, thiếu ba khóa ngoại trên) và h4_3 (điều hướng) là hình của báo cáo: vẽ lại khi viết báo cáo tuần 7, không chặn việc code. |
| D115 | **Hạn chế ghi vào báo cáo.** Điểm đánh giá là đánh giá đối tác nói chung, kể cả trong phiên một chiều (R44). Admin chốt hủy làm phiên được tính vào CompletionRate của cả hai bên, kể cả người đã bấm hoàn thành (D106). Đánh giá không sửa, không xóa được (R45). Khóa tài khoản không lưu lý do, không báo cho người bị khóa; danh sách tài khoản hiện tối đa 50 dòng, không phân trang (D109, D110). Hai lệnh khóa/mở khóa chạy chồng nhau thì lệnh ghi sau thắng (D109). |

### 5.1. Câu báo lỗi

Lỗi theo trường dùng dạng `errors: [{field, message}]` với `detail` "Dữ liệu không hợp lệ" (D24). Các lỗi khác chỉ có `detail`.

| API | Tình huống | Mã | `detail` hoặc `errors[]` |
| --- | --- | --- | --- |
| Gửi đánh giá | Không có body | 400 | "Nội dung JSON không đọc được" |
| Gửi đánh giá | `rating` thiếu | 400 | `rating`: "Chưa chọn số sao" |
| Gửi đánh giá | `rating` ngoài 1–5 hoặc có phần lẻ khác 0 | 400 | `rating`: "Số sao từ 1 đến 5" |
| Gửi đánh giá | `rating` không phải số hay chuỗi số (`true`, `"abc"`) | 400 | "Nội dung JSON không đọc được" |
| Gửi đánh giá | `comment` dài hơn 1000 | 400 | `comment`: "Nhận xét dài tối đa 1000 ký tự" |
| Gửi đánh giá | Không có phiên | 404 | "Không tìm thấy phiên" |
| Gửi đánh giá | Người gọi không tham gia | 403 | "Bạn không tham gia phiên này" |
| Gửi đánh giá | Phiên không `COMPLETED` | 409 | "Chỉ đánh giá được phiên đã hoàn thành" |
| Gửi đánh giá | Đã đánh giá phiên này | 409 | "Bạn đã đánh giá phiên này" |
| Gửi đánh giá | Hai lệnh gửi đúng một lúc, cùng qua bước kiểm trên | 409 | "Dữ liệu xung đột với dữ liệu đã có" (lưới D24) |
| Đánh giá nhận được | Người được xem không có, không `ACTIVE` hoặc không `STUDENT` | 404 | "Không tìm thấy người dùng" |
| Hàng đợi báo cáo | `status` sai giá trị | 400 | "Tham số status có giá trị không hợp lệ: <giá trị>" (D38) |
| Báo cáo `{id}` | Không có | 404 | "Không tìm thấy báo cáo" |
| Chốt phiên | Không có body | 400 | "Nội dung JSON không đọc được" |
| Chốt phiên | `resolution` thiếu | 400 | `resolution`: "Chưa chọn cách chốt phiên" |
| Chốt phiên | `resolution` ngoài hai giá trị | 400 | "Nội dung JSON không đọc được" |
| Chốt phiên | `note` thiếu hoặc rỗng sau khi cắt | 400 | `note`: "Chưa nhập ghi chú" |
| Chốt phiên | `note` dài hơn 1000 | 400 | `note`: "Ghi chú dài tối đa 1000 ký tự" |
| Chốt phiên | Báo cáo không `OPEN` | 409 | "Báo cáo đã được xử lý" |
| Chốt phiên | Phiên không `WAITING_CONFIRMATION` (chỉ dựng được bằng SQL) | 409 | "Phiên không còn chờ xác nhận" |
| Chốt phiên | Thất bại vì khóa lạc quan | 409 | "Dữ liệu vừa được thay đổi, hãy tải lại" |
| Danh sách tài khoản | `q` dài hơn 255 sau khi cắt | 400 | `q`: "q dài tối đa 255 ký tự" |
| Danh sách tài khoản | `status` sai giá trị | 400 | "Tham số status có giá trị không hợp lệ: <giá trị>" (D38) |
| Khóa, mở khóa | Không có tài khoản | 404 | "Không tìm thấy tài khoản" |
| Khóa | Tài khoản `ADMIN` | 409 | "Không thể khóa tài khoản quản trị" |
| Khóa | Đã `LOCKED` | 409 | "Tài khoản đã bị khóa" |
| Mở khóa | Không `LOCKED` | 409 | "Tài khoản không bị khóa" |

### 5.2. Dạng dữ liệu trả về

Mọi khóa luôn có mặt; không có giá trị thì là `null`. Thời điểm dạng `Instant` giờ UTC (D88).

`ReviewResponse` (D104):

```json
{"id": 9, "sessionId": 12, "rating": 5, "comment": "Bạn giảng dễ hiểu", "createdAt": "2026-11-28T03:00:00Z"}
```

`UserReviewsResponse` (D105):

```json
{
  "ratingAverage": 4.333, "reviewCount": 3,
  "reviews": [
    {"id": 9, "rating": 5, "comment": "Bạn giảng dễ hiểu", "createdAt": "2026-11-28T03:00:00Z",
     "reviewer": {"id": 7, "fullName": "Nguyễn An"}}
  ]
}
```

`AdminReportItem` (D108), phần tử của `GET /api/admin/reports`:

```json
{
  "id": 3, "status": "OPEN", "reason": "Bình không đến buổi học", "createdAt": "2026-11-24T14:00:00Z",
  "reporter": {"id": 7, "fullName": "Nguyễn An"},
  "session": {
    "id": 12, "status": "WAITING_CONFIRMATION", "type": "TWO_WAY", "startAt": "2026-11-24T12:00:00Z",
    "sender": {"id": 7, "fullName": "Nguyễn An"},
    "receiver": {"id": 17, "fullName": "Trần Bình"}
  },
  "resolution": null, "adminNote": null, "resolvedAt": null
}
```

`AdminReportDetail` (D107, D108) = các khóa của `AdminReportItem`, trong đó `session` có thêm các khóa dưới đây và `sender`, `receiver` có thêm `phone`, `contactInfo`; cộng khóa `resolvedBy` (`{id, fullName}` của admin đã chốt, `null` khi `OPEN`):

```json
{
  "session": {
    "id": 12, "requestId": 41, "status": "WAITING_CONFIRMATION", "type": "TWO_WAY",
    "startAt": "2026-11-24T12:00:00Z",
    "sender": {"id": 7, "fullName": "Nguyễn An", "phone": "0901234567", "contactInfo": "Zalo: 0901234567"},
    "receiver": {"id": 17, "fullName": "Trần Bình", "phone": null, "contactInfo": null},
    "senderLearnSkill": {"id": 1, "name": "Java"},
    "receiverLearnSkill": {"id": 15, "name": "Tiếng Anh"},
    "durationMinutes": 90, "mode": "ONLINE", "locationOrLink": "https://meet.google.com/abc-defg-hij",
    "startedAt": "2026-11-24T11:50:00Z", "firstCompletedBy": 17, "completedAt": null,
    "cancelledBy": null, "cancelReason": null, "cancelledAt": null
  },
  "resolvedBy": null
}
```

`firstCompletedBy`, `cancelledBy` là mã người dùng (khớp `sender.id` hoặc `receiver.id`, hoặc mã admin khi admin chốt hủy).

`AdminUserItem` (D109, D110):

```json
{"id": 17, "email": "binh.tran@st.example.edu.vn", "fullName": "Trần Bình", "status": "ACTIVE",
 "emailVerifiedAt": "2026-11-01T02:00:00Z", "createdAt": "2026-11-01T01:55:00Z"}
```

### 5.3. Bảng trạng thái × hành động (bổ sung)

Bổ sung cho bảng của quyết định tuần 6, mục 2.3. P = người tham gia phiên, Khác = sinh viên không tham gia.

**Phiên: đánh giá và admin chốt.** Admin và tài khoản không `ACTIVE` gọi `reviews` nhận 403 ở filter; sinh viên gọi `resolve` nhận 403 ở filter.

| Trạng thái phiên | `POST /sessions/{id}/reviews` | `POST /admin/reports/{id}/resolve` |
| --- | --- | --- |
| `SCHEDULED`, `IN_PROGRESS` | P: 409. Khác: 403 | Qua API không có báo cáo `OPEN` ở các trạng thái này; dựng bằng SQL thì 409 "Phiên không còn chờ xác nhận" |
| `WAITING_CONFIRMATION` | P: 409. Khác: 403 | Báo cáo `OPEN`: → `COMPLETED` hoặc `CANCELLED`, báo cáo → `RESOLVED` |
| `COMPLETED` | P chưa đánh giá: 201. P đã đánh giá: 409. Khác: 403 | Báo cáo đã `RESOLVED`: 409 |
| `CANCELLED` | P: 409. Khác: 403 | Báo cáo đã `RESOLVED`: 409 |

**Tài khoản: khóa, mở khóa** (chỉ admin; sinh viên 403 ở filter).

| Tài khoản | `lock` | `unlock` |
| --- | --- | --- |
| `STUDENT`, `ACTIVE` | → `LOCKED` | 409 |
| `STUDENT`, `PENDING_VERIFICATION` | → `LOCKED` | 409 |
| `STUDENT`, `LOCKED` | 409 | → `ACTIVE` nếu đã xác thực email, ngược lại → `PENDING_VERIFICATION` |
| `ADMIN` | 409 "Không thể khóa tài khoản quản trị" | 409 "Tài khoản không bị khóa" |

## 6. Việc cần xong trước khi code tuần 7

- Bước 0 của kế hoạch: D102–D115; sửa ngược spec 6.2, 6.3, NFR-02, 7.1, 9; TK 3.1–3.3, 3.6, 4.3, 4.7–4.10, 5.2, 6.1, 6.2, 7; bộ kiểm thử ràng buộc tuần 2 (R53); quyết định tuần 5 (D76), tuần 6 (D81, D86, mục 2.3); CLAUDE.md; rà soát (đợt 4b, phụ lục).
- Ca kiểm thử tuần 7: `docs/tuan_7/kiem_thu/ca_kiem_thu.md`.
