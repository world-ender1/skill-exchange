# Nội dung điền vào mẫu báo cáo – Tuần 7 (Đánh giá, xử lý báo cáo sự cố, khóa tài khoản)

**Nguồn:**
- `git log` tuần 7 (`955e9f1..872ea75`);
- `Quyet_dinh_tuan_7.md` (D102–D115, bảng 5.1–5.3), `ke_hoach_tuan_7.md`, `kiem_thu/README.md`;
- spec tuần 1 (FR-08, NFR-02, mục 6.2, 6.3, đã sửa ngược ở bước 0 của tuần 7);
- thiết kế tuần 2 (mục 3.6, 4.3, 4.7–4.10, 6.1, 6.2).

Số liệu kiểm thử lấy từ lần chạy ngày 28/11/2026 ở commit `8327674` (backend không đổi từ `e807b06`). Bảy ca thủ công chạy ngày 29/11/2026, trên code đã sửa lỗi ô nhập nhiều dòng mà lượt chạy đầu tìm ra. Số bảng và số hình nối tiếp bản báo cáo sau tuần 6 (`docs/tuan_6/Update báo cáo tuần 6.docx`).

Phần chữ điền vào báo cáo (các đoạn trích dẫn và các bảng) không dùng mã quyết định, mã rà soát hay số mục của tài liệu nội bộ, theo nhận xét báo cáo tuần 5. Chỉ dùng các mã đã định nghĩa trong báo cáo: FR/NFR, G, S/A, TC. Mã D, R chỉ xuất hiện trong các ghi chú làm việc của file này.

## Bảng đối chiếu: phần nào của tuần 7 điền vào mục nào của mẫu

| Phần của tuần 7 | Mục trong mẫu | Ghi chú |
| --- | --- | --- |
| FR-08 gồm khóa tài khoản; NFR-02 có quản trị viên tra cứu vi phạm (D114, R41) | 3.2, 3.3 | Sửa dòng FR-08 của Bảng 3.1, danh sách tác nhân trước Hình 3.1, dòng NFR-02 của Bảng 3.2; vẽ lại Hình 3.1 |
| Chốt phiên, ghi chú bắt buộc (D107); đánh giá (D104, R44, R45, R52); khóa tài khoản (D109) | 3.4, 3.5 | Sửa Bảng 3.6, 3.8, 3.9, G7 của Bảng 3.10; thay đoạn "Quy tắc đánh giá", thêm đoạn "Khóa tài khoản" |
| Package `review`, `admin` | 4.1 | Sửa hai dòng của Bảng 4.2 |
| Ba khóa ngoại trên ERD (R54) | 4.2 | Vẽ lại Hình 4.2 |
| 8 API mới (D104, D105, D107–D110), A02, A03 (D112) | 4.4 | Bảng 4.12, 4.13, 4.14, 4.15; câu sau Bảng 4.13; đoạn "Giao diện", "Điều hướng theo vai trò"; vẽ lại Hình 4.6 |
| Khóa có hiệu lực ngay (nhận xét số 4 của giảng viên), lưu tài khoản chỉ ghi cột đã đổi, riêng tư khi quản trị viên tra cứu (D108, D109) | 4.5 | Sửa 4 ý, thêm 3 ý |
| Không thêm thư viện | 5.1 | Thêm một câu |
| Package mới, màn hình mới; commit tuần 7 | 5.2 | Thay Bảng 5.2; thêm dòng tuần 7 vào Bảng 5.3 |
| Đánh giá, xử lý báo cáo, khóa tài khoản; S06, S09, A02, A03 | 5.3 | Thêm 4 đoạn, Hình 5.16–5.19 |
| Bộ kiểm thử lược đồ 94 ca (D114, R53) | 6.1, 6.2 | Sửa ý đầu của 6.1 và câu đầu của 6.2 |
| `kiem_thu/README.md` | 6.1, 6.2 | Thêm ý tuần 7; Bảng 6.10, 6.11 mới, Hình 6.6; **dời số 14 bảng của mục 6.3** |
| Điều chỉnh so với báo cáo trước | Báo cáo tuần 7 (`Bao_cao_tuan_7.md`, mục 4) | Báo cáo chính sửa thẳng ở các mục trên |
| Hạn chế (D115), Reputation đủ dữ liệu, điểm nhỏ đã sửa, kiểm thủ công tuần 7 | 7.2 | Thay 5 ý, thêm 5 ý |
| Bài học trong tuần | 7.4 | Thêm 5 ý |

**Đổi số bảng ở Chương 6.** Hai bảng mới của tuần 7 nằm cuối mục 6.2, trước mục 6.3. Vì vậy 14 bảng của mục 6.3 dời số: 6.10 → 6.12, 6.11 → 6.13, …, 6.23 → 6.25 (mỗi bảng cộng 2). Nên đổi từ số lớn về số nhỏ (6.23 trước, 6.10 sau), để một số vừa đổi không bị đổi thêm lần nữa. Phải sửa cả mọi chỗ nhắc tới các bảng này:
- **Mục 4.3:** đoạn "Độ phức tạp" (Bảng 6.23); đoạn "Lý do chọn mẫu số của ScheduleFit" (Bảng 6.11, 6.22); đoạn "Giá trị thật và giá trị tự khai" (Bảng 6.10).
- **Mục 6.3:** câu dẫn và chú thích của cả 14 bảng, cộng các chỗ nhắc chéo:
  - đoạn "Cơ sở của mô hình nhiễu" (6.17);
  - đoạn "Kiểm định bội" (6.13, 6.21);
  - đoạn "Phân tích dựa vào Precision@5 nghiêm ngặt…" (6.12);
  - đoạn "Kết quả chính" (6.12, 6.13);
  - ý "Từng tiêu chí" (6.13, 6.16);
  - ý "Bộ trọng số" (6.11, 6.21);
  - ý "Công thức ScheduleFit" (6.21).
- **Mục 6.4:**
  - đoạn "Vì sao LevelFit bền với nhiễu còn ScheduleFit thì không" (6.16);
  - đoạn "Ở quy mô nhỏ, P thua B1…" (6.18, 6.20);
  - đoạn "Cấu hình hệ thống đang dùng" (6.21, 6.22);
  - ý "Chỉ có 3 seed báo cáo" (6.13).

Hình không đổi số: Hình 6.6 mới nằm sau Hình 6.5, mục 6.3 không có hình. Hình 5.16–5.19 nằm sau Hình 5.15, trước mục 5.4. Chương 3 và 4 không thêm bảng hay hình, chỉ sửa và vẽ lại.

---

# CHƯƠNG 3 – sửa mục 3.2, 3.3, 3.4, 3.5

## 3.2 – Bảng 3.1, thay dòng FR-08

| Mã | Chức năng | Mức ưu tiên | Mô tả ngắn |
| --- | --- | --- | --- |
| FR-08 | Quản trị danh mục kỹ năng và tài khoản | Bắt buộc | Quản trị viên thêm, sửa, ẩn kỹ năng và cấu hình các kỹ năng liên quan; khóa / mở khóa tài khoản sinh viên (người dùng đã có lịch sử chỉ bị khóa, không bị xóa). |

## 3.2 – danh sách tác nhân trước Hình 3.1, thay ý "Quản trị viên"

> - *Quản trị viên:* Quản lý danh mục kỹ năng, Cấu hình kỹ năng liên quan, Xử lý báo cáo sự cố (chốt phiên), Khóa / mở khóa tài khoản.

Hình 3.1 vẽ lại, thêm use case "Khóa / mở khóa tài khoản" cho quản trị viên; các use case khác giữ nguyên:

![](../hinh/h3_1_use_case_t7.png)

*Hình 3.1: Sơ đồ use case tổng quát*

## 3.3 – Bảng 3.2, thay dòng NFR-02

| Mã | Nhóm | Yêu cầu | Cách kiểm tra |
| --- | --- | --- | --- |
| NFR-02 | Riêng tư | Email trường chỉ dùng để xác thực danh tính sinh viên, không hiện trên hồ sơ công khai. Số điện thoại, liên hệ cá nhân và địa điểm/link buổi học không công khai; chỉ hiển thị cho hai bên từ khi yêu cầu được chấp nhận, và cho quản trị viên khi tra cứu vi phạm qua chi tiết một báo cáo sự cố. Người nhập luôn xem lại được thông tin của chính mình. | Test các API hồ sơ, đánh giá, yêu cầu, danh sách phiên, hàng đợi báo cáo, danh sách tài khoản không trả thông tin liên hệ; chỉ chi tiết phiên (cho hai người tham gia) và chi tiết báo cáo (cho quản trị viên) mới trả. |

## 3.4 – Bảng 3.6, thay ba dòng "Luồng chính", "Luồng ngoại lệ", "Hậu điều kiện"

| Mục | Nội dung |
| --- | --- |
| Luồng chính | 1\. Người tham gia bấm "Báo cáo sự cố" và nhập lý do → báo cáo ở trạng thái Đang mở. 2. Quản trị viên mở hàng đợi báo cáo (A02, mặc định chỉ hiện báo cáo chờ xử lý), rồi mở chi tiết: lý do, người báo cáo, phiên kèm liên hệ của hai bên và địa điểm/link. 3. Quản trị viên chọn "Chốt hoàn thành" (buổi học đã diễn ra) hoặc "Chốt hủy phiên" (không diễn ra) và nhập ghi chú, bắt buộc ở cả hai hướng, tối đa 1000 ký tự. 4. Trong cùng một giao dịch: phiên chuyển sang Hoàn thành hoặc Đã hủy (người hủy là quản trị viên, lý do hủy là ghi chú); báo cáo chuyển sang Đã xử lý, lưu kết luận, ghi chú, người xử lý và thời điểm. |
| Luồng ngoại lệ | *Gửi báo cáo:* phiên không ở trạng thái Chờ xác nhận → 409; phiên đã có báo cáo đang mở → không tạo thêm (409), kể cả khi hai báo cáo gửi đúng một lúc; người không tham gia phiên → 403; lý do để trống → 400. *Chốt phiên:* thiếu cách chốt hoặc ghi chú, ghi chú quá 1000 ký tự → 400, báo lỗi theo từng ô; báo cáo không tồn tại → 404; báo cáo đã xử lý → 409; phiên không còn chờ xác nhận → 409; hai quản trị viên (hoặc hai tab) chốt cùng lúc → lệnh đến sau thất bại (409) nhờ khóa lạc quan của phiên, không ghi đè kết quả của lệnh trước; sinh viên gọi API chốt → 403. |
| Hậu điều kiện | Phiên không còn bị kẹt ở trạng thái Chờ xác nhận. Chốt hoàn thành thì hai bên đánh giá được nhau. Chốt hủy thì phiên, vì đã bắt đầu, được tính vào mẫu số $CompletionRate$ của cả hai bên. Hai người tham gia thấy kết quả, ghi chú và thời điểm chốt ở chi tiết phiên. |

## 3.5 – Bảng 3.8, thay dòng cuối (quản trị viên)

| Từ | Sang | Ai thực hiện | Điều kiện / tác động phụ |
| --- | --- | --- | --- |
| Chờ xác nhận | Hoàn thành / Đã hủy | Quản trị viên | Chỉ khi có báo cáo sự cố đang mở; ghi chú bắt buộc ở cả hai hướng; báo cáo chuyển sang Đã xử lý trong cùng giao dịch. Chốt hủy: người hủy là quản trị viên, lý do hủy là ghi chú; phiên vẫn tính vào mẫu số $CompletionRate$ của cả hai bên |

## 3.5 – thay đoạn "Quy tắc đánh giá"

> **Quy tắc đánh giá:** chỉ người tham gia phiên đã hoàn thành mới được đánh giá, kể cả phiên do quản trị viên chốt hoàn thành. Mỗi người đánh giá bên kia tối đa một lần cho mỗi phiên, và không được tự đánh giá mình. Điểm là số nguyên từ 1 đến 5 sao (4.5 bị từ chối); nhận xét không bắt buộc, tối đa 1000 ký tự. Đánh giá không sửa, không xóa và không có thời hạn. Trạng thái "đã đánh giá" không lưu riêng: hệ thống suy ra từ việc người đó đã có bản ghi đánh giá cho phiên. Điểm đánh giá là đánh giá đối tác nói chung, nên trong phiên một chiều, điểm người học nhận được vẫn tính vào Reputation của người đó khi họ là ứng viên dạy. Đánh giá do người nay đã bị khóa viết vẫn hiện và vẫn được tính.

## 3.5 – thêm đoạn sau "Quy tắc đánh giá"

> **Khóa tài khoản.** Quản trị viên khóa được tài khoản sinh viên đang hoạt động hoặc chưa xác thực email; không khóa được tài khoản quản trị. Mở khóa chỉ áp cho tài khoản đang bị khóa. Tài khoản về Đang hoạt động nếu người đó đã xác thực email, ngược lại về Chưa xác thực; quản trị viên không chọn được trạng thái. Khóa có hiệu lực ngay ở request kế tiếp. Người bị khóa không còn xuất hiện trong gợi ý và tìm kiếm; hồ sơ và đánh giá nhận được của họ trả "không tìm thấy". Yêu cầu, phiên đang dở và các đánh giá họ đã viết giữ nguyên. Hệ thống không lưu lý do khóa và không gửi thư báo.

## 3.5 – Bảng 3.9, sửa hai dòng, thêm hai dòng

Sửa cột "Quản trị viên" của hai dòng xem liên hệ và xem địa điểm/link:

| Hành động | Người gửi | Người nhận | Người khác | Quản trị viên |
| --- | --- | --- | --- | --- |
| Xem số điện thoại, liên hệ của bên kia | ✔ sau khi chấp nhận | ✔ sau khi chấp nhận | ✖ | ✔ qua chi tiết báo cáo sự cố (tra cứu vi phạm) |
| Xem địa điểm/link | ✔ luôn (do chính mình nhập) | ✔ sau khi chấp nhận | ✖ | ✔ qua chi tiết báo cáo sự cố (tra cứu vi phạm) |

Thêm sau dòng "Xử lý báo cáo sự cố":

| Hành động | Người gửi | Người nhận | Người khác | Quản trị viên |
| --- | --- | --- | --- | --- |
| Xem báo cáo và phiên bị báo cáo | ✖ | ✖ | ✖ | ✔ |
| Khóa / mở khóa tài khoản | ✖ | ✖ | ✖ | ✔ (trừ tài khoản quản trị) |

Thêm câu ngay sau Bảng 3.9:

> Quản trị viên không dùng các API dành cho sinh viên (yêu cầu, phiên): phiên chỉ xem được qua chi tiết báo cáo sự cố, nên phiên không bị báo cáo thì quản trị viên không xem được.

## 3.5 – Bảng 3.10, thay G7

| Mã | Giả định |
| --- | --- |
| G7 | Quản trị viên khóa / mở khóa được tài khoản sinh viên; người dùng đã có lịch sử chỉ bị khóa, không bị xóa. Mở khóa đưa tài khoản về trạng thái theo việc đã xác thực email hay chưa. |

---

# CHƯƠNG 4 – sửa mục 4.1, 4.2, 4.4, 4.5

## 4.1 – Bảng 4.2, thay hai dòng

| Package | Trách nhiệm |
| --- | --- |
| review | Gửi đánh giá, đánh giá nhận được và điểm trung bình (Reputation tính ở matching) |
| admin | Quản trị danh mục kỹ năng, xử lý báo cáo sự cố, khóa / mở khóa tài khoản |

## 4.2 – Hình 4.2

Vẽ lại: thêm ba khóa ngoại tới `users` (`first_completed_by`, `cancelled_by` ở `exchange_sessions`; `resolved_by` ở `incident_reports`), và quan hệ `users` – `exchange_sessions` ("bấm hoàn thành trước / hủy") mà hai khóa ngoại đầu tạo ra. Bảng 4.3–4.7 không đổi.

![](../hinh/h4_2_erd_t7.png)

*Hình 4.2: Sơ đồ thực thể – quan hệ*

## 4.4 – Bảng 4.12, thay dòng 409

| Mã HTTP | Khi nào |
| --- | --- |
| 409 | Xung đột trạng thái: chuyển trạng thái không hợp lệ, đánh giá lần hai, gửi trùng yêu cầu, báo cáo đã được xử lý, khóa tài khoản đã bị khóa; dữ liệu vừa bị một thao tác khác thay đổi (khóa lạc quan) |

## 4.4 – Bảng 4.13, thay hai dòng đánh giá và dòng báo cáo; bỏ dòng `PUT /api/admin/users/{id}/status`, thay bằng hai dòng tài khoản

| Phương thức | Đường dẫn | Quyền | Chức năng | Yêu cầu |
| --- | --- | --- | --- | --- |
| GET | /api/users/{id}/reviews | Active | Điểm trung bình (làm tròn 3 chữ số như API gợi ý), số đánh giá và các đánh giá người đó nhận được, mới nhất lên đầu; chỉ có tên người viết, không có email, liên hệ | FR-07, NFR-02 |
| POST | /api/sessions/{id}/reviews | Participant | Đánh giá bên kia khi phiên đã hoàn thành (1–5 sao, nhận xét không bắt buộc) | FR-07 |
| GET, POST | /api/admin/reports?status=, /api/admin/reports/{id}, /api/admin/reports/{id}/resolve | Admin | Hàng đợi báo cáo (lọc chờ xử lý / đã xử lý, không có liên hệ); chi tiết báo cáo kèm phiên, liên hệ hai bên, địa điểm/link; chốt phiên sang hoàn thành hoặc hủy kèm ghi chú bắt buộc | FR-09, NFR-02 |
| GET | /api/admin/users?q=&status= | Admin | Danh sách tài khoản sinh viên: tìm theo họ tên hoặc email, lọc trạng thái, mới tạo trước, tối đa 50 dòng | FR-08 |
| POST | /api/admin/users/{id}/lock, /unlock | Admin | Khóa / mở khóa tài khoản; không nhận trạng thái từ client, mở khóa tự suy ra trạng thái | FR-08 |

Thay đoạn ngay sau Bảng 4.13:

> Quản trị viên gọi /api/requests/\*\*, /api/sessions/\*\* nhận 403 như các API dành cho sinh viên; quản trị viên xem phiên chỉ qua chi tiết báo cáo sự cố (GET /api/admin/reports/{id}). Mọi lỗi trả về dạng Problem Details, câu detail của từng tình huống được chốt trong tài liệu thiết kế trước khi code.

## 4.4 – đoạn "Giao diện", thay "12 màn hình" bằng "13 màn hình"

> **Giao diện.** Hệ thống có 13 màn hình (Bảng 4.14). …

## 4.4 – Bảng 4.14, thay ba dòng S06, S09, A02, thêm dòng A03

| Mã | Màn hình | Nội dung chính |
| --- | --- | --- |
| S06 | Hồ sơ người khác | Thông tin công khai, kỹ năng; điểm trung bình và số đánh giá ở đầu trang; danh sách đánh giá nhận được (số sao, nhận xét, tên người viết không có link, ngày viết); nút "Gửi yêu cầu" |
| S09 | Phiên của tôi (/sessions), chi tiết phiên (/sessions/:id) | Danh sách lọc theo trạng thái; chi tiết có thanh tiến trình, liên hệ bên kia, địa điểm/link; nút Bắt đầu (khóa tới 15 phút trước giờ hẹn) / Hoàn thành / Xác nhận / Hủy / Báo cáo sự cố theo trạng thái; phiên đã hoàn thành có nút "Đánh giá {tên}" mở hộp thoại chọn 1–5 sao; phiên do quản trị viên chốt có hộp kết quả kèm ghi chú và thời điểm |
| A02 | Xử lý báo cáo sự cố (/admin/reports, /admin/reports/:id) | Danh sách lọc Chờ xử lý / Đã xử lý / Tất cả; trang chi tiết có lý do, người báo cáo, phiên kèm liên hệ hai bên; hai nút "Chốt hoàn thành", "Chốt hủy phiên" mở hộp thoại nhập ghi chú, ghi rõ hệ quả |
| A03 | Quản lý tài khoản (/admin/users) | Tìm theo họ tên hoặc email, lọc trạng thái; bảng (dạng thẻ dưới 640 px) gồm họ tên, email, trạng thái, ngày tạo; nút "Khóa" / "Mở khóa" có hộp thoại xác nhận ghi hệ quả |

Hình 4.6 vẽ lại, thêm luồng của quản trị viên: đăng nhập xong vào thẳng A01; từ menu sang A03 và danh sách báo cáo của A02; báo cáo sự cố của sinh viên vào hàng đợi A02 (nét đứt); từ danh sách mở trang chi tiết để chốt phiên. Luồng của sinh viên giữ nguyên.

![](../hinh/h4_3_dieu_huong_t7.png)

*Hình 4.6: Luồng điều hướng giữa các màn hình*

## 4.4 – đoạn "Điều hướng theo vai trò", thay hai câu

Thay "Menu của quản trị viên chỉ có "Danh mục kỹ năng" (A02 thêm ở tuần 7)." bằng:

> Menu của quản trị viên có ba mục: Danh mục kỹ năng (A01), Báo cáo sự cố (A02), Tài khoản (A03).

Thay "quản trị viên mở trang dành cho sinh viên (S03–S06, S10) thì bị chuyển về A01" bằng:

> quản trị viên mở trang dành cho sinh viên (S03–S10) thì bị chuyển về A01

## 4.4 – Bảng 4.15, thay bốn dòng

| Yêu cầu | Bảng dữ liệu | API | Màn hình |
| --- | --- | --- | --- |
| FR-07 Đánh giá | reviews | /sessions/{id}/reviews, /users/{id}/reviews | S06, S09 |
| FR-08 Quản trị danh mục, tài khoản | skills, skill_categories, skill_relations, users | /admin/skill\*, /skill-categories, /admin/users\* | A01, A03 |
| FR-09 Báo cáo sự cố | incident_reports, exchange_sessions | /sessions/{id}/reports, /admin/reports\* | S09, A02 |
| NFR-02 Riêng tư | phone, contact_info, location_or_link | Chỉ trả về trong /me, /sessions/{id} (hai người tham gia) và /admin/reports/{id} (quản trị viên) | S09, A02 |

## 4.5 – sửa bốn ý, thêm ba ý

Thay ý "Tài khoản bị khóa không dùng tiếp được token cũ" (trả lời nhận xét số 4, nay có thêm test của chính thao tác khóa):

> - **Tài khoản bị khóa không dùng tiếp được token cũ:** JWT có hạn 24 giờ và không có refresh token, nên chỉ kiểm chữ ký là chưa đủ. Sau khi kiểm chữ ký và hạn của token, một bộ lọc (AccountStatusFilter) đọc lại trạng thái tài khoản trong CSDL ở mỗi request: tài khoản bị khóa nhận 403 ngay ở request kế tiếp, tài khoản không còn tồn tại nhận 401. Chi phí là một truy vấn theo khóa chính mỗi request. TC69 (tuần 3) khẳng định hành vi này với tài khoản bị khóa trực tiếp trong CSDL. Từ tuần 7, thao tác khóa thật qua API quản trị cũng được kiểm: token cũ của người bị khóa nhận 403 "Tài khoản đã bị khóa" ngay ở request kế tiếp, và đăng nhập lại đúng mật khẩu cũng nhận 403 (TC432). Mở khóa xong, token cũ chưa hết hạn dùng lại được, vì token không chứa trạng thái tài khoản (TC433). Hạn chế còn lại: chưa thu hồi được từng token riêng lẻ; đăng xuất chỉ xóa token phía trình duyệt.

Thay ý "Bảo vệ thông tin riêng tư (NFR-02)":

> - **Bảo vệ thông tin riêng tư (NFR-02):** số điện thoại và liên hệ cá nhân chỉ được trả về ở ba chỗ:
>   - qua /api/me, cho chính chủ tài khoản;
>   - qua chi tiết phiên (GET /api/sessions/{id}, cùng response của start, complete, cancel), cho hai người tham gia;
>   - qua chi tiết một báo cáo sự cố (GET /api/admin/reports/{id}), cho quản trị viên khi tra cứu vi phạm.
>
>   Hàng đợi báo cáo và danh sách tài khoản của quản trị viên không có các trường này. Danh sách tài khoản có email trường, vì quy tắc riêng tư chỉ cấm hiện email trên hồ sơ công khai.
>
>   Về địa điểm/link: người gửi luôn xem lại được nội dung do chính mình nhập; người nhận chỉ thấy khi yêu cầu đã được chấp nhận; danh sách phiên không có trường này. API yêu cầu không bao giờ trả số điện thoại, liên hệ. Luật "ai thấy địa điểm/link" nằm ở một hàm ánh xạ duy nhất, dùng chung cho tạo yêu cầu, hộp yêu cầu và chi tiết yêu cầu.
>
>   Hồ sơ công khai /api/users/{id} không chứa các trường riêng tư. Đánh giá nhận được chỉ có tên người viết.

Sửa ý "Kiểm tra dữ liệu đầu vào", thêm vào cuối:

> Số sao được nhận ở dạng số thập phân rồi kiểm là số nguyên 1–5. Lý do: thư viện đọc JSON mặc định cắt 4.5 thành 4 mà không báo lỗi, nên nếu nhận thẳng vào ô số nguyên thì backend không bao giờ thấy giá trị sai.

Sửa ý "Thứ tự kiểm lỗi cố định", thay câu đầu bằng:

> - **Thứ tự kiểm lỗi cố định:** mọi API yêu cầu, phiên và đánh giá kiểm theo cùng một thứ tự: chưa đăng nhập 401 → không có quyền *Active* 403 (ở bộ lọc) → dữ liệu sai 400 → không tìm thấy 404 → không tham gia 403 → sai vai trò 403 → sai trạng thái 409. Các API quản trị đi theo cùng thứ tự, với bước 403 ở bộ lọc là "không phải quản trị viên".

Thêm ba ý:

> - **Khóa đúng lúc người đó lưu hồ sơ không bị ghi đè.** Mặc định, công cụ ánh xạ CSDL ghi lại mọi cột của tài khoản trong câu cập nhật, lấy giá trị đã đọc ở đầu giao dịch. Nếu quản trị viên khóa đúng lúc người đó đang lưu hồ sơ, câu cập nhật hồ sơ sẽ ghi lại trạng thái Đang hoạt động và lệnh khóa bị mất. Tài khoản được đổi sang chỉ ghi các cột đã thay đổi: lưu hồ sơ không đụng tới trạng thái, lệnh khóa không đụng tới hồ sơ. Test tạo tranh chấp chắc chắn (TC438) đỏ trước khi sửa. Bảng users không thêm cột version; hai lệnh khóa và mở khóa chạy chồng nhau thì lệnh ghi sau thắng.
> - **Hai lần chốt cùng một báo cáo.** Bảng báo cáo sự cố không có cột version. Lệnh chốt luôn đổi phiên, nên dựa vào version của phiên: lệnh chốt đến sau nhận 409 và không ghi đè gì, kể cả phần ghi vào báo cáo (TC429).
> - **Hai lệnh đánh giá cùng lúc.** Nếu cả hai lệnh cùng vượt qua bước kiểm "đã đánh giá chưa", ràng buộc duy nhất (phiên, người viết) của CSDL chặn lệnh sau. Lệnh sau nhận 409, không phải 500 (TC410).

---

# CHƯƠNG 5 – MỤC 5.1 đến 5.3

## 5.1. Môi trường và công cụ phát triển

Thêm sau đoạn tuần 6:

> Tuần 7 không thêm thư viện. Ô chọn số sao dùng nhóm nút radio của Radix UI có sẵn. Annotation chỉ ghi cột đã đổi của tài khoản là của Hibernate, có sẵn trong Spring Data JPA. Không đổi Bảng 5.1.

## 5.2. Tổ chức mã nguồn

Sửa câu trước Bảng 5.2: "Bảng 5.2 mô tả các thư mục và package đã có sau tuần 5" → "… sau tuần 7".

*Bảng 5.2: Tổ chức mã nguồn sau tuần 7*

| Thư mục / package | Vai trò |
| --- | --- |
| backend/.../auth | Đăng ký, xác thực email, gửi lại link, đăng nhập, tạo admin đầu tiên, bộ lọc trạng thái tài khoản và quyền Active |
| backend/.../user | Hồ sơ của tôi, lịch rảnh, kỹ năng dạy / muốn học; hồ sơ công khai và tìm kiếm người dùng; quy tắc "ai được người khác xem" dùng chung cho hồ sơ và đánh giá nhận được |
| backend/.../skill | Danh mục kỹ năng cho sinh viên chọn (chỉ đọc, không gồm kỹ năng đã ẩn); Entity kỹ năng, nhóm |
| backend/.../exchange | Yêu cầu trao đổi, phiên, báo cáo sự cố phía người dùng; thêm hai thao tác chốt phiên của quản trị viên trên Entity phiên và báo cáo |
| backend/.../review | **Mới:** Entity đánh giá (chỉ ghi một lần, không cập nhật), ràng buộc kiểm số sao, service, hai controller (gửi đánh giá, đánh giá nhận được) |
| backend/.../admin | API quản trị danh mục kỹ năng (A01); **mới:** xử lý báo cáo sự cố (A02), danh sách và khóa / mở khóa tài khoản (A03) |
| backend/.../matching | **Lõi** Java thuần: lọc cứng, các thành phần điểm, Reputation, phân loại, xếp hạng. **Vỏ** nối với Spring. Tuần 7 chỉ mở phạm vi truy cập của hàm làm tròn để package review dùng chung; logic không đổi |
| backend/.../evaluation | Module thực nghiệm Java thuần, chạy ngoài Spring. Tuần 7 không đổi |
| backend/.../common | Cấu hình bảo mật, xử lý lỗi Problem Details (lỗi khóa lạc quan → 409), bean Clock, escape chuỗi tìm kiếm |
| backend/src/main/resources/db/migration | V1\_\_init.sql (lược đồ), V2\_\_seed_skills.sql; tuần 4–7 không thêm migration |
| frontend/src/components/ui | Component shadcn/ui do CLI sinh (nút, thẻ, hộp thoại, tab, menu...); chỉ sửa tay ba chỗ: thêm kiểu success cho Alert; hai kiểu success, warning cho Badge; chữ đọc cho trình đọc màn hình của nút đóng Dialog ("Đóng" thay cho "Close") |
| frontend/src/api, auth, components, pages | Gọi API, lưu vé, chặn trang theo vai trò, thành phần dùng chung (thêm ô chọn số sao và hộp thoại nhập lý do / ghi chú dùng chung), 13 màn hình S01–S10, A01–A03 |
| frontend/src/requestTime.ts, sessionView.ts, reportView.ts, accountView.ts, format.ts | Luật hiển thị viết thành hàm thuần, không phụ thuộc React: ngày giờ của chip khung trùng (S07); nút nào hiện và mốc mở nút "Bắt đầu" (S09, tuần 7 thêm nút "Đánh giá"); nhãn trạng thái báo cáo, tên người bấm hoàn thành trước (A02); nút khóa / mở khóa và trạng thái sau mở khóa (A03); cách ghi ngày giờ |
| thuc_nghiem/ket_qua/, docs/ket_qua.md | Kết quả thực nghiệm (tuần 5, bổ sung ở tuần 6), không đổi |

*Bảng 5.3: Commit theo tuần* – thêm dòng:

| Tuần | Nội dung chính | Link |
| --- | --- | --- |
| 7 | Đánh giá sau phiên; quản trị viên xử lý báo cáo sự cố, khóa / mở khóa tài khoản; giao diện S06, S09, A02, A03 | https://github.com/world-ender1/skill-exchange/compare/955e9f1...872ea75 |

## 5.3. Cài đặt các chức năng chính (bổ sung)

Sửa câu ở đoạn "Báo cáo sự cố (FR-09, phần người dùng)": bỏ "(tuần 7)" sau "chỉ quản trị viên chốt được phiên".

Thêm sau Hình 5.15 (trước mục 5.4):

**Đánh giá (FR-07).** Package review gồm Entity Review, một service và hai controller (gửi đánh giá, đánh giá nhận được). Mọi cột của Review chỉ ghi lúc tạo, nên hệ thống không bao giờ sinh câu cập nhật đánh giá. Các điểm đáng chú ý:

- **Số sao là số nguyên.** Số sao được nhận ở dạng số thập phân. Một ràng buộc viết riêng kiểm giá trị là số nguyên 1–5 sau khi bỏ các số 0 thừa: 4.0 được nhận là 4, còn 4.5 bị từ chối. Các annotation kiểm số có sẵn không dùng được: chúng từ chối cả 4.0, và báo nhiều lỗi trùng câu cho cùng một giá trị.
- **"Đã đánh giá" chỉ nằm ở một chỗ.** Chi tiết phiên (để ẩn nút "Đánh giá") và lệnh gửi đánh giá (để chặn lần hai) dùng chung một hàm kiểm "người này đã có bản ghi đánh giá cho phiên chưa". Hai lệnh cùng lúc vượt qua bước kiểm này thì ràng buộc duy nhất của CSDL chặn lệnh sau (mục 4.5).
- **Một con số ở hai nơi.** Đánh giá nhận được đọc bằng một câu truy vấn kèm tên người viết, không N+1. Điểm trung bình tính trong Java từ chính danh sách đó, làm tròn bằng cùng hàm với API gợi ý. Nhờ vậy S06 và thẻ gợi ý ở S05 luôn ra cùng một số (TC415). Lõi matching không đổi logic, chỉ mở phạm vi truy cập của hàm làm tròn.

**Xử lý báo cáo sự cố (FR-09, phần quản trị).** Service kiểm theo thứ tự: báo cáo không tồn tại (404) → báo cáo đã xử lý (409) → phiên không còn chờ xác nhận (409). Sau đó, trong cùng một giao dịch, service đổi phiên, ghi kết luận vào báo cáo, và ghi xuống CSDL ngay trước khi dựng response, để lỗi khóa lạc quan (nếu có) nổ ra trước. Mốc thời gian lấy từ bean Clock. Hàng đợi và chi tiết dùng chung phần chọn và nối bảng của câu truy vấn, chỉ khác điều kiện lọc; câu truy vấn kéo sẵn tên hai người và hai kỹ năng, kể cả kỹ năng đã ẩn, nên không N+1. Hàng đợi chỉ trả phần không riêng tư.

**Khóa tài khoản (FR-08, phần còn lại).** Hai API khóa và mở khóa không đọc dữ liệu gửi kèm. Khi mở khóa, trạng thái mới do backend suy ra từ thời điểm xác thực email. Danh sách tài khoản tìm theo họ tên hoặc email, không phân biệt hoa thường; ký tự `%`, `_`, `\` được hiểu đúng nghĩa đen như ô tìm kiếm của sinh viên. Danh sách xếp mới tạo trước và giới hạn 50 dòng. Tài khoản chỉ ghi các cột đã đổi (mục 4.5).

**Màn hình S06, S09, A02, A03.** Luật hiển thị viết thành hàm thuần và kiểm bằng Node (38 ca): nút "Đánh giá" thêm vào sessionView.ts; tên người bấm hoàn thành trước nằm trong reportView.ts; nút khóa / mở khóa và trạng thái sau mở khóa nằm trong accountView.ts. Quyền vẫn do backend kiểm. Hộp thoại nhập lý do của S09 được tách thành component dùng chung, để A02 dùng lại cho ghi chú chốt phiên.

- **S09 (Hình 5.16):**
  - nút "Đánh giá {tên}" chỉ hiện khi phiên đã hoàn thành và mình chưa đánh giá;
  - năm ngôi sao là một nhóm nút radio: Tab vào nhóm, phím mũi tên đổi số sao;
  - gửi khi chưa chọn sao thì câu lỗi của backend hiện dưới nhóm sao, hộp thoại vẫn mở;
  - phiên do quản trị viên chốt có hộp "Quản trị viên đã chốt phiên: Hoàn thành / Hủy", kèm ghi chú và thời điểm.

  Tuần này cũng sửa các điểm nhỏ còn lại từ tuần 6: mọi nút bị khóa trong lúc tải lại phiên; nút "Bắt đầu" chưa tới giờ vẫn Tab tới được để trình đọc màn hình đọc được giờ mở; link địa điểm báo "mở trong tab mới"; gợi ý dưới ô vẫn hiện khi ô báo lỗi. Kiểm thử thủ công còn tìm ra một lỗi có từ tuần 6 ở mọi ô nhập nhiều dòng: ô nở theo nội dung, nên một chuỗi dài không dấu cách đẩy hộp thoại rộng ra ngoài màn hình, còn 1000 ký tự làm hộp thoại cao quá màn hình, mất nút "Gửi". Đã sửa bằng một quy tắc giao diện chung: chuỗi dài được ngắt giữa chữ, quá khoảng 8 dòng thì cuộn trong ô.
- **S06 (Hình 5.17):**
  - tải song song hồ sơ và đánh giá;
  - điểm in nguyên văn số API trả về, ví dụ "★ 4.333 · 3 đánh giá";
  - tên người viết không có link, vì người viết có thể đã bị khóa.
- **A02 (Hình 5.18):**
  - danh sách mặc định chỉ hiện báo cáo chờ xử lý;
  - trang chi tiết đặt thẻ "Chốt phiên" ở cuối, để quản trị viên đọc lý do và phiên trước rồi mới chốt;
  - hộp thoại nói trước hệ quả và việc ghi chú sẽ hiện cho hai người tham gia;
  - hai tab cùng chốt thì tab sau hiện câu lỗi 409 rồi tự tải lại, thấy kết quả của tab trước.
- **A03 (Hình 5.19):**
  - từ 640 px là bảng, hẹp hơn thì mỗi tài khoản một thẻ;
  - mỗi nút có hộp thoại xác nhận riêng, đóng hộp thoại thì tiêu điểm bàn phím về đúng nút vừa bấm;
  - hộp thoại mở khóa báo trước tài khoản sẽ về trạng thái nào;
  - khóa xong, dòng đó đổi trạng thái ngay tại chỗ.

![](../hinh/h5_16_s09_danh_gia.png)

*Hình 5.16: Màn hình S09 – Hộp thoại đánh giá bên kia sau khi phiên hoàn thành*

![](../hinh/h5_17_s06_danh_gia.png)

*Hình 5.17: Màn hình S06 – Hồ sơ công khai có điểm trung bình và đánh giá nhận được*

![](../hinh/h5_18_a02.png)

*Hình 5.18: Màn hình A02 – Chi tiết báo cáo sự cố: lý do, phiên kèm liên hệ hai bên, hai nút chốt phiên*

![](../hinh/h5_19_a03_360.png)

*Hình 5.19: A03 trên màn hình rộng 360 px – danh sách tài khoản dạng thẻ, hộp thoại xác nhận khóa*

---

# CHƯƠNG 6 – MỤC 6.1, 6.2

## 6.1. Kế hoạch kiểm thử (sửa ý đầu, bổ sung tuần 7)

Thay ý "Kiểm thử lược đồ CSDL (tuần 2, đã làm)":

> - **Kiểm thử lược đồ CSDL (tuần 2, bổ sung ở tuần 7, đã làm):** chạy script tạo lược đồ trên một CSDL PostgreSQL 17 tạm, rồi chạy 94 câu lệnh kiểm thử, mỗi câu tự ghi đạt / không đạt. Gồm ba nhóm:
>   - dữ liệu hợp lệ phải được nhận (29 ca);
>   - dữ liệu sai phải bị chặn (59 ca);
>   - truy vấn tính các đại lượng của công thức phải ra đúng giá trị tính tay (6 ca).
>
>   Bản đầu có 73 ca. Tuần 7 thêm 21 ca, để mỗi ràng buộc CHECK, UNIQUE đều có ít nhất một câu vi phạm, cộng các giá trị mặc định và đường xóa theo người dùng.

Thêm sau các ý của tuần 6:

> - **Kiểm thử tuần 7 (đã làm):** 45 ca viết trước từ tài liệu: 38 ca tích hợp, 7 ca thủ công. Chia 5 nhóm: gửi đánh giá; đánh giá nhận được và Reputation; quản trị viên xử lý báo cáo sự cố; khóa, mở khóa, danh sách tài khoản; giao diện S06, S09, A02, A03.
> - **Test tích hợp:** gọi 8 API trên CSDL kiểm thử riêng, giả giờ bằng đồng hồ giả lập. Phần gửi đánh giá, xử lý báo cáo và khóa tài khoản viết theo TDD: test chạy đỏ đúng lý do, đọc lại từng ô của bảng trạng thái × hành động, rồi mới code.
> - **Thao tác đồng thời:** ba test tạo tranh chấp chắc chắn bằng kết nối JDBC giữ khóa: hai lệnh đánh giá cùng lúc; hai lần chốt cùng một báo cáo; khóa đúng lúc người đó lưu hồ sơ (cả hai chiều).
> - **Luật hiển thị của giao diện:** 38 ca kiểm bằng Node cho các hàm thuần của S06, S09, A02, A03.
> - **Kiểm tra chất lượng bộ test:** cố ý làm hỏng code 23 lần ở backend và 15 lần ở frontend.
> - **Đối chiếu code với tài liệu:** một lượt đối chiếu code với từng quyết định triển khai của tuần 7.
> - **Thủ công:** 7 ca, chạy trên trình duyệt Chrome do script điều khiển: bàn phím ở nhóm sao, hai tab cùng chốt báo cáo, người bị khóa nhận 403 ở thao tác kế tiếp, màn hình rộng 360 px, chế độ tối.

## 6.2. Kết quả kiểm thử (sửa câu đầu, bổ sung tuần 7)

Thay câu đầu của mục 6.2:

> Kiểm thử lược đồ CSDL đạt **94/94 ca** (lần chạy gần nhất ngày 27/11/2026 trên PostgreSQL 17; 73 ca ban đầu đạt từ ngày 24/10/2026). Bảng 6.1 trích một số ca tiêu biểu; danh sách đầy đủ ở thư mục kiểm thử tuần 2 trong kho mã.

Thêm cuối mục 6.2, sau Hình 6.5:

Kiểm thử tuần 7: backend đạt **557/557 test** (chạy ngày 28/11/2026). Con số gồm:
- 497 test của tuần 3–6;
- 6 test của lượt thực nghiệm bổ sung;
- 54 test thêm ở tuần 7: 50 tích hợp, 4 kiểm ánh xạ Entity với bảng.

Cả 38/38 ca tích hợp đều có test. Bảy ca thủ công đều đạt (63 lượt kiểm, chạy ngày 29/11/2026). Lượt chạy đầu tìm ra một lỗi giao diện ở ô nhập nhiều dòng (mục 5.3); sửa xong thì chạy lại cả 7 ca. Lõi matching không đổi logic so với cuối tuần 6, chỉ mở phạm vi truy cập của hàm làm tròn. Không thêm migration; không test cũ nào bị sửa.

*Bảng 6.10: Một số ca kiểm thử tiêu biểu tuần 7*

| Mã TC | Yêu cầu | Mô tả / đầu vào | Kết quả mong đợi | Kết quả |
| --- | --- | --- | --- | --- |
| TC401 | FR-07 | An đánh giá Bình 5 sao, nhận xét có khoảng trắng hai đầu; 1 giờ sau Bình đánh giá An 4 sao | 201; nhận xét đã cắt khoảng trắng; người được đánh giá là bên kia; thời điểm lấy từ đồng hồ dùng chung; phiên không đổi; mỗi người thấy "đã đánh giá" đúng theo mình | Đạt |
| TC402 | FR-07 | Số sao 0, 6, −1, 4.5, "4.5", không có; rồi 4.0 | 400 "Số sao từ 1 đến 5" (thiếu: "Chưa chọn số sao"), không tạo bản ghi nào; 4.0: 201, lưu 4 | Đạt |
| TC405 | FR-07 | Đánh giá phiên đã lên lịch, đang diễn ra, chờ xác nhận (có và không có báo cáo), đã hủy (hai đường) | Mọi lệnh 409 "Chỉ đánh giá được phiên đã hoàn thành" | Đạt |
| TC406 | FR-07 | An đánh giá lần hai với số sao khác | 409; đánh giá đầu không đổi; Bình vẫn đánh giá được | Đạt |
| TC410 | FR-07 | Hai lệnh đánh giá của An chạy chồng (kết nối riêng giữ bản ghi chưa commit) | 409, không 500; đúng một đánh giá | Đạt |
| TC412 | FR-07, NFR-02 | Bình nhận 5, 4, 4 sao; Chi xem đánh giá của Bình | Điểm trung bình 4.333, 3 đánh giá, mới nhất lên đầu; mỗi đánh giá chỉ có tên người viết, không có email, số điện thoại, liên hệ | Đạt |
| TC415 | FR-04, FR-07 | An chấm Bình 1 sao rồi bị khóa; Chi chấm Bình 5 sao | Đánh giá của An vẫn hiện và vẫn tính: 3.0, 2 đánh giá; API gợi ý ra đúng số này | Đạt |
| TC422 | FR-09 | Quản trị viên chốt hủy phiên có báo cáo đang mở, ghi chú "Buổi học không diễn ra" | Phiên Đã hủy, người hủy là quản trị viên, lý do là ghi chú, giữ thời điểm bắt đầu; báo cáo Đã xử lý; hai người thấy kết quả ở chi tiết phiên | Đạt |
| TC423 | FR-09 | Chốt khi thiếu cách chốt, thiếu ghi chú, ghi chú toàn khoảng trắng, ghi chú 1001 ký tự | 400 theo từng ô, kể cả chốt hủy thiếu ghi chú; ghi chú dài đúng 1000 ký tự sau khi cắt thì được | Đạt |
| TC428 | FR-04, FR-09 | Quản trị viên chốt hủy; ở bộ dữ liệu khác, chốt hoàn thành; xem Reputation qua API gợi ý | Hủy: 0.7 × 0.5 + 0.3 × 0 ở cả hai phía; hoàn thành: 0.7 × 0.5 + 0.3 × 1 | Đạt |
| TC429 | FR-09 | Hai tab: tab 1 chốt hoàn thành (chưa commit), tab 2 chốt hủy | Tab 2: 409, không 500; phiên Hoàn thành, báo cáo giữ ghi chú của tab 1 | Đạt |
| TC432 | FR-08, NFR-01 | Khóa Bình khi Bình đang có token; Bình dùng token cũ; đăng nhập lại | Token cũ: 403 ngay ở request kế tiếp; đăng nhập đúng mật khẩu 403, sai mật khẩu 401 | Đạt |
| TC433 | FR-08 | Khóa rồi mở khóa Dung (chưa xác thực email) và Bình (đã xác thực) | Dung về Chưa xác thực; Bình về Đang hoạt động, token cũ dùng lại được | Đạt |
| TC438 | FR-08 | Khóa Bình đúng lúc Bình lưu hồ sơ (tranh chấp chắc chắn) | Lưu hồ sơ 200; tài khoản vẫn bị khóa, phần giới thiệu mới vẫn được lưu | Đạt |
| TC443 | FR-09, NFR-08 | A02 trên trình duyệt: lọc, mở chi tiết, gửi ghi chú trống, chốt hủy, hai tab, 360 px, chế độ tối | Lỗi ghi chú dưới ô; chốt xong hiện kết quả và hai nút biến mất; tab 2 hiện lỗi 409 rồi tải lại | Đạt |
| TC444 | FR-08, NFR-08 | A03: tìm theo email và tên, hủy hộp thoại, khóa Chi đang đăng nhập, mở khóa, 55 tài khoản, 360 px | Hủy hộp thoại không gửi request; Chi nhận 403 ở thao tác kế tiếp; 55 tài khoản hiện 50 dòng kèm câu nhắc; không cuộn ngang | Đạt |

*Bảng 6.11: Làm hỏng code để kiểm tra bộ test (38 lần; bảng đủ ở báo cáo kiểm thử tuần 7 trong kho mã)*

| Làm hỏng | Test bắt được |
| --- | --- |
| Nhận số sao vào ô số nguyên như các ô số khác | TC402 (4.5 được nhận thành 4 sao) |
| Bỏ kiểm "phiên đã hoàn thành" | TC405 |
| Bỏ kiểm "đã đánh giá" | TC406 (vẫn 409 nhưng là câu chung, vì ràng buộc của CSDL chặn thay) |
| Làm tròn hai chữ số thay vì ba | TC412 (4.33 thay vì 4.333), TC413 |
| Đánh giá nhận được bỏ đánh giá của người đã bị khóa | TC415 (5.0 thay vì 3.0) |
| Chốt hủy không ghi lý do hủy | TC422, TC428 (CSDL chặn, 409 thay vì 200) |
| Ghi báo cáo trong một transaction riêng (thay cho "bỏ khóa lạc quan", vốn làm hỏng cả luồng phiên nên không tách riêng được) | TC429: mã 409 vẫn đúng, chỉ câu kiểm dữ liệu ở cuối test bắt được báo cáo bị ghi đè |
| Lệnh chốt lấy giờ máy thay vì đồng hồ dùng chung | TC419, TC421 |
| Mở khóa luôn về Đang hoạt động | TC433 (Dung chưa xác thực email), test "bỏ qua dữ liệu gửi kèm" |
| Bỏ chặn khóa tài khoản quản trị | TC434 |
| Lưu tài khoản ghi lại mọi cột | TC438, cả hai chiều: lệnh khóa bị mất; phần giới thiệu vừa lưu bị ghi đè |
| Tìm tài khoản không escape ký tự đặc biệt | TC430 ("%" ra mọi người) |
| Bỏ bộ bắt lỗi khóa lạc quan | 6 test (500 thay vì 409), gồm các test tranh chấp của tuần 6 |
| (Giao diện) Câu báo trước luôn ghi mở khóa về Đang hoạt động | Ca "chưa xác thực email" |
| (Giao diện) Kiểm "chưa xác thực" bằng giá trị rỗng thay vì null | Không ca nào đỏ: đột biến tương đương (API chỉ trả chuỗi thời điểm hoặc null) |

Ba phát hiện đáng chú ý:

- **Lỗi ghi đè giữa hai thao tác không đụng cùng cột.** Lệnh khóa chỉ đổi trạng thái, lệnh lưu hồ sơ chỉ đổi phần giới thiệu, nên đọc code không thấy xung đột. Nhưng công cụ ánh xạ CSDL mặc định ghi lại mọi cột trong câu cập nhật. Phát hiện khi chốt quyết định. Test tạo tranh chấp chắc chắn (TC438) đỏ ngay ở lượt viết test, tức lỗi có thật trước khi sửa. Đổi sang chỉ ghi cột đã đổi thì cả hai chiều đều giữ được thay đổi.
- **Thư viện tự sửa dữ liệu sai mà không báo.** Chạy thử trước khi chốt quy tắc cho thấy ô số nguyên nhận 4.5 thành 4. Nếu dùng ô số nguyên, test "4.5 bị từ chối" sẽ đỏ, và lượt làm hỏng code ở dòng đầu Bảng 6.11 chứng minh điều đó.
- **Mã HTTP đúng chưa chắc dữ liệu đúng.** Khi lệnh chốt thứ hai ghi báo cáo trong một transaction riêng, API vẫn trả 409 như mong đợi, nhưng báo cáo đã bị ghi đè thành kết luận của tab sau trong khi phiên theo kết luận của tab trước. Chỉ câu kiểm dữ liệu trong CSDL ở cuối TC429 bắt được lỗi này.

Hình 6.6 là kết quả chạy toàn bộ kiểm thử backend ngày 28/11/2026: 52 lớp test, 557 test đều đạt. Ảnh vẽ lại từ log của lần chạy đó, giữ nguyên chữ, chỉ trích dòng kết quả của từng lớp và phần tổng kết; 5 lớp tô vàng là test của tuần 7.

![](../hinh/h6_6_test_tuan_7.png)

*Hình 6.6: Kết quả chạy kiểm thử backend tuần 7 (trích phần kết quả của lệnh mvnw test)*

---

# CHƯƠNG 7 – MỤC 7.2, 7.4 (ghi dần)

## 7.2 – Hạn chế

Thay ý "Reputation đọc dữ liệu thật. Từ tuần 6, …":

> - Reputation đọc dữ liệu thật: tỉ lệ hoàn thành phiên có từ tuần 6, điểm đánh giá có từ tuần 7 (TC417, TC418 kiểm qua API gợi ý).

Thay ý "Phiên có báo cáo sự cố đang mở bị giữ ở trạng thái chờ xác nhận cho tới khi quản trị viên xử lý (A02, tuần 7).":

> - Phiên có báo cáo sự cố đang mở chờ ở trạng thái chờ xác nhận cho tới khi quản trị viên xử lý; chưa có hạn xử lý hay nhắc việc. Quản trị viên chỉ xem được phiên có báo cáo sự cố.

Thay ý "Gói JavaScript sau khi thêm thư viện giao diện là 540 kB…":

> - Gói JavaScript là 564 kB (172 kB khi nén) sau tuần 7, vượt ngưỡng cảnh báo 500 kB của Vite; chưa tách code theo trang.

Thay ý "Giao diện chưa có test tự động; luật hiển thị S07–S09 kiểm bằng Node…":

> - Giao diện chưa có test tự động; luật hiển thị của S06–S09, A02, A03 kiểm bằng Node, giao diện kiểm bằng trình duyệt do script điều khiển, chưa bấm tay và chưa thử với trình đọc màn hình thật.

Thay ý "Vài điểm nhỏ về trợ năng và trạng thái giao diện review tìm ra…":

> - Vài điểm nhỏ về trợ năng và trạng thái giao diện ở S04, S07, S08, A01 và một số component dùng chung chưa sửa, dời sang tuần 8; danh sách ở báo cáo kiểm thử tuần 7 trong kho mã, mục "Giới hạn". Các điểm ở S09 đã sửa ở tuần 7.

Thêm:

> - Điểm đánh giá là đánh giá đối tác nói chung: trong phiên một chiều, điểm người học nhận được cũng tính vào Reputation của người đó khi họ là ứng viên dạy.
> - Quản trị viên chốt hủy thì phiên được tính vào tỉ lệ hoàn thành của cả hai bên, kể cả người đã bấm hoàn thành.
> - Đánh giá không sửa, không xóa được.
> - Khóa tài khoản không lưu lý do và không báo cho người bị khóa. Danh sách tài khoản hiện tối đa 50 dòng, không phân trang. Hai lệnh khóa và mở khóa chạy chồng nhau thì lệnh ghi sau thắng.
> - Đối chiếu code với tài liệu ở tuần 7 là một lượt do chính người làm thực hiện, chưa có review độc lập như tuần 4–6. Bảng làm hỏng code được chạy trong lúc làm từng phần, chưa chạy lại cả bảng một lượt.

## 7.4 – Bài học kinh nghiệm (ghi dần), thêm

> - Thư viện có thể "sửa giùm" dữ liệu sai mà không báo, như ô số nguyên nhận 4.5 thành 4. Trước khi chốt một quy tắc kiểm dữ liệu, nên chạy thử hành vi thật của thư viện.
> - Hai thao tác đổi hai cột khác nhau của cùng một dòng vẫn có thể ghi đè nhau. Muốn thấy phải đọc câu SQL thật mà công cụ ánh xạ CSDL sinh ra, không chỉ đọc code Java.
> - Khi một lần làm hỏng code không tách riêng được, nên thay bằng một cách làm hỏng khác phá đúng điều cần bảo vệ. Ở đây cách làm hỏng thay thế cho thấy test phải kiểm cả dữ liệu trong CSDL, không chỉ mã HTTP.
> - Kiểm giao diện bằng script chỉ thấy đúng những gì script đo. Hộp thoại tràn nội dung vẫn "đạt" vì phép kiểm chỉ đo khung ngoài; xem ảnh chụp mới thấy lỗi. Sau mỗi lượt chạy nên xem lại ảnh của từng ca, rồi thêm phép đo cho chỗ vừa lộ ra.
> - Đối chiếu cuối tuần vẫn tìm ra một câu tài liệu dùng chữ "mọi" rộng hơn cách làm thật, đúng loại câu mà bài học tuần 6 đã cảnh báo. Nên rà riêng các câu khẳng định tuyệt đối ngay lúc viết quyết định.
