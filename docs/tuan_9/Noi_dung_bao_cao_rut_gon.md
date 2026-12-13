# Nội dung báo cáo tổng – bản rút gọn (sau tuần 9)

**Nguồn:** `docs/tuan_7/Update báo cáo tuần 7.docx` (121 trang khi xuất PDF, khoảng 41 nghìn từ). Đối chiếu với `docs/báo cáo mẫu.pdf` (khóa luận 72 trang, phần thân 57 trang, khoảng 22 nghìn từ kể cả tài liệu tham khảo).

**Mục tiêu:** khoảng 20 nghìn từ, cỡ 60 trang. Giữ nguyên cấu trúc chương mục của mẫu báo cáo chung (`docs/Mau_bao_cao_Du_an_Cong_nghe.docx`). Mọi con số giữ nguyên văn bản cũ, không tính lại; số thực nghiệm vẫn khớp `docs/ket_qua.md`. Phần chữ điền vào báo cáo không dùng mã D, R.

**Cập nhật sau tuần 8 (07/12/2026):** chép từ `docs/tuan_7/Noi_dung_bao_cao_rut_gon.md` rồi thêm kết quả tuần 8 vào 1.3, 5.1–5.4, 6.1–6.3, 7.2, 7.4 và Phụ lục; Bảng 5.3 thêm dòng tuần 8; Bảng 6.1–6.3 thêm dòng của phần kiểm thử toàn hệ thống. Báo cáo tổng không ghi việc chưa làm của tuần (việc đó ghi ở báo cáo tuần). Số NFR-03 lấy từ `docs/ket_qua.md` bảng 15; số test lấy từ `docs/tuan_8/kiem_thu/README.md`.

**Sửa theo nhận xét báo cáo tuần 7 (07/12/2026):** viết lại phần diễn giải thực nghiệm ở TÓM TẮT, 1.2, 1.4, 3.1, 4.3, 6.3, 6.4, 7.1–7.3 (nhãn dựng từ chính các tiêu chí của P; nhãn không đo lợi ích hai chiều; con số kết luận của P − B1 khi phép có ở hai họ kiểm định; thiết kế khảo sát). Không chạy thêm thực nghiệm, không đổi số. Danh sách sửa: `docs/tuan_8/Sua_theo_nhan_xet_tuan_7.md`.

**Cập nhật sau tuần 9 (09/12/2026, phần 1):** chép từ `docs/tuan_8/Noi_dung_bao_cao_rut_gon.md`. Sửa phần không cần bản triển khai: 1.3 (thêm giả định về cách kiểm khả năng dựng lại), 3.3 (Bảng 3.2, cách kiểm NFR-07 theo quyết định tuần 9), 7.2 (hạn chế của cách kiểm đó), Phụ lục (yêu cầu phần mềm ghi Node.js 24 như README; thêm build, lint frontend vào khối kiểm thử và lệnh trả lại môi trường phát triển vào khối bản thật; sửa lệnh `cd frontend` chạy sau `cd backend`; tài khoản demo và cách nạp, chỉ có mật khẩu mẫu). Kết quả NFR-07 chưa có nên chưa ghi. Phần 2 sau khi có bản triển khai: 5.4, 6.1–6.2, 7.1, 7.2, Bảng 5.3. Chưa có nhận xét báo cáo tuần 8. Đối chiếu số thực nghiệm với `docs/ket_qua.md` (TC633): kết quả ở `docs/tuan_9/kiem_thu/README.md`.

**Cập nhật sau tuần 9 (11/12/2026, phần 2a):** bản triển khai đã chạy trên Heroku (quyết định tuần 9, D142–D145), nên sửa các chỗ tả nơi chạy. Bảng 5.1, dòng đóng gói: Heroku, bản trên máy là bản chạy thử. Câu dẫn của Bảng 5.2: thêm file đóng gói cho Heroku. 5.4: viết lại cho Heroku; bản Docker Compose trên máy thành bản chạy thử và dự phòng. Bảng 5.5: thêm `DATABASE_URL`, `PORT`, ghi biến nào chỉ dùng cho bản trên máy. Phụ lục: thêm khối lệnh triển khai lên Heroku (nguyên văn README); đổi "bản thật" thành "bản đóng gói trên máy"; câu nạp dữ liệu demo trên Heroku. Chưa sửa 6.1–6.2, 7.1, 7.2, Bảng 5.3: chờ xong smoke test và NFR-08 (phần 2b).

**Cập nhật sau tuần 9 (11/12/2026, phần 2b):** TÓM TẮT (953 test, đã triển khai lên Heroku). Bảng 5.3: dòng tuần 9. 6.1: thêm mức kiểm bản triển khai và dựng lại từ mã nguồn; công cụ. 6.2: số test 953/953 (61 lớp, một lệnh, trên bản lấy mới từ GitHub); Bảng 6.1 thêm dòng tuần 9; đoạn kết quả bản triển khai (smoke test, NFR-08 trên Chrome, tải trang đầu) và dựng lại (NFR-07), dữ liệu demo; Bảng 6.2 thêm TC605, TC531; ba phát hiện mới; Hình 6.1 thay bằng lần chạy 953 test (`h6_7_test_tuan_9.png`, vẽ lại từ log). 7.1: mục tiêu 1 và 5. 7.2: NFR-07 kiểm qua API; giao diện kiểm bằng chế độ thiết bị; tải trang đầu đo từ một máy; Heroku một dyno; thư vào Spam. Số lấy từ `docs/tuan_8/kiem_thu/README.md` (mục Heroku) và `docs/tuan_9/kiem_thu/README.md`. Phần chờ kết quả thêm ở phần 2c.

**Cập nhật sau tuần 9 (13/12/2026, phần 2c):** Edge, Firefox (TC532, TC533: 13/13 ô mỗi trình duyệt ở 360 px, chế độ tối) vào 6.1, 6.2, Bảng 7.1 (mục tiêu 1) và 7.2 (39 ô mỗi trình duyệt không kiểm, theo D147); 6.1 thêm cách hiểu "không lỗi Console" của D147. Kiểm thử cuối (TC621–TC624, 13/12) vào 6.1, 6.2: lược đồ 94/94, 953/953 test theo 5 nhóm lớp, build và lint, rà thay đổi code. 6.2: gợi ý demo khớp cả sau khi xóa sạch CSDL Heroku và nạp lại (TC649). Bảng 5.3: dòng tuần 9 kết thúc ở `5997a74`, commit cuối đã push trước khi sửa báo cáo; sau đó chỉ có commit báo cáo. TC529 đo từ 4G đã sửa 5.4, 6.1, 6.2, 7.2 ở commit `80bd048`. Số lấy từ `docs/tuan_8/kiem_thu/README.md` và `docs/tuan_9/kiem_thu/README.md`.

## Cách rút gọn, rút ra từ báo cáo mẫu

1. **Viết theo chủ đề, không theo tuần.** Báo cáo mẫu tả một sản phẩm đã xong, không có câu "tuần này thêm…". Bản cũ cộng dồn theo tuần: 5.1 có bốn câu "Tuần 4/5/6/7 không thêm thư viện", 6.1 và 6.2 lặp năm khối "Kiểm thử tuần N" (bảng ca tiêu biểu, bảng làm hỏng code, phát hiện, ảnh chạy test). Bản mới gom kiểm thử theo loại (như mẫu chia luồng dữ liệu / API / giao diện), mỗi loại một lần. Riêng Bảng 5.3 (commit theo tuần) giữ vì giảng viên yêu cầu.
2. **Giữ "làm gì, vì sao", bỏ "từng mã lỗi".** Mẫu chỉ tả luồng chính và lý do thiết kế. Bản cũ liệt kê thứ tự kiểm lỗi, từng tình huống 400/409, từng kịch bản chạy chồng; các chi tiết này đã nằm trong tài liệu thiết kế và quyết định trong kho mã. Bản mới giữ quy tắc, bỏ phần liệt kê.
3. **Mỗi ý nói một lần.** Ví dụ: kiểm tra trạng thái tài khoản ở mỗi request được tả ở 4.5, 5.3, 6.2 và 7.2; quy tắc riêng tư ở 3.3, 3.5, 4.4, 4.5. Bản mới để mỗi ý ở một mục, chỗ khác dẫn tới.
4. **Hình: mỗi màn hình chính một ảnh.** Bỏ ba wireframe (đã có ảnh chụp thật ở 5.3), hai ví dụ JSON, năm ảnh chạy test cũ (giữ ảnh mới nhất), ảnh trùng màn hình hoặc ít thông tin. Còn 15 hình (cũ 38).
5. **Thực nghiệm giữ nhiều nhất.** Đây là đóng góp chính, tương tự mẫu dành 4 trang cho thực nghiệm chọn ngưỡng. Giữ các bảng trả lời RQ1–RQ3 và các phân tích nhận xét tuần 5 đã yêu cầu (đơn vị kiểm định, Holm, P một danh sách, cơ sở mô hình nhiễu, đo trong từng nhóm). Bỏ bảng phụ (từng seed, chia theo tỉ lệ, kiểm định theo quy mô, cấu hình so với P, latency), đưa số chính vào câu.

**Kết quả đo:** thân bài (Chương 1 đến Phụ lục) còn khoảng 20 nghìn từ, so với 38,9 nghìn từ của bản cũ (51%). Bản docx nháp dựng từ file này (`Báo cáo tổng rút gọn (nháp).docx`, cùng kiểu chữ và trang bìa của docx cũ; Hình 3.1 thu còn 70%), in qua LibreOffice: 66 trang, bản cũ in cùng cách 121 trang (55%). Theo chương: Chương 1–3 từ 23 xuống 18 trang (mẫu bắt buộc đủ nội dung từ bản đề cương); Chương 4–6 từ 83 xuống 35 trang (42%); Chương 7, tài liệu tham khảo, phụ lục từ 7 xuống 6 trang. Số trang trong Word/WPS có thể lệch vài trang.

## Quyết định theo mục

Số từ đếm cùng một cách cho hai cột (đếm cả ký hiệu bảng, nên lớn hơn số từ thật).

| Mục | Cũ (từ) | Mới (từ) | Giữ | Bỏ / gộp |
| --- | --- | --- | --- | --- |
| Sửa đổi theo nhận xét tuần 5 | 275 | 0 | – | Bỏ khỏi báo cáo tổng: đây là nhật ký sửa, đã có ở báo cáo tuần 6; mẫu chung không có mục này |
| 1.1–1.6 | 2217 | 1964 | Bối cảnh có trích dẫn, 5 mục tiêu, Bảng 1.1, 1.2, 4 đóng góp | Danh sách hạn chế viết thành câu; chi tiết seed chuyển về 1.5 và 6.3 |
| 2.1 | 535 | 513 | Đủ 6 khái niệm (giảng viên yêu cầu) | Cắt câu lặp |
| 2.2 | 601 | 438 | Bảng 2.1, ba so sánh | Câu lỗi thời "chưa có thư viện JWT" |
| 2.3 | 733 | 491 | Bảng 2.2 kèm nguồn | Đoạn RECON lặp với 2.1 còn một câu |
| 3.1 | 734 | 659 | Đầu vào, đầu ra, lọc cứng, hàm D, RQ1–RQ3 | Câu lặp |
| 3.2, 3.3 | 1495 | 1255 | Bảng 3.1 (đủ mã FR), Hình 3.1, Bảng 3.2 | Danh sách use case viết thành câu; các yêu cầu Nên có và Mở rộng gộp thành hai dòng, giữ mã |
| 3.4 | 1295 | 898 | Ba bảng đặc tả (gửi và phản hồi yêu cầu gộp một bảng) | Luồng ngoại lệ còn nhóm lỗi chính, bỏ thứ tự kiểm từng bước |
| 3.5 | 1439 | 814 | Hình 3.2, 3.3; bảng chuyển trạng thái phiên; ma trận phân quyền | Bảng chuyển trạng thái yêu cầu (Hình 3.2 đã đủ); danh sách thao tác bị cấm còn một câu; bảng giả định G1–G8 (G2, G8 chuyển vào 7.2, các giả định khác đã có ở 3.4 và 4.5) |
| 4.1 | 386 | 267 | Hình 4.1, bảng package | Bảng vai trò thành phần (trùng Bảng 2.1) |
| 4.2 | 1241 | 683 | ERD, bảng các bảng, quy ước; quy tắc của exchange_sessions viết thành đoạn | Bảng exchange_requests, bảng exchange_sessions, bảng ràng buộc trạng thái, bảng chỉ mục (còn một câu) |
| 4.3 | 2808 | 1888 | Bảng thành phần điểm, ví dụ tính tay, mã giả, độ phức tạp, trường hợp biên, lý do mẫu số ScheduleFit, quy tắc nhãn, "P có thắng sẵn không" | Bảng ánh xạ công thức sang dữ liệu (còn hai câu) |
| 4.4 | 2930 | 838 | Bảng API (có cột yêu cầu FR), Hình điều hướng; 13 màn hình liệt kê trong một đoạn | Bảng màn hình, bảng mã HTTP (còn một câu), hai ví dụ JSON, ba wireframe, đoạn liệt kê 8 API danh mục, bảng truy vết (trùng cột "Yêu cầu" của bảng API), đoạn hệ thống giao diện (chuyển sang 5.3) |
| 4.5 | 1579 | 751 | Xác thực, khóa tài khoản giữa chừng (giảng viên hỏi), phân quyền, riêng tư, đầu vào, đồng thời, khóa bí mật | Thứ tự kiểm lỗi, quy tắc danh mục kỹ năng, vài ý trùng 3.5 |
| 5.1, 5.2 | 1273 | 830 | Bảng 5.1, đoạn dùng AI agent, Bảng 5.2 (gọn còn 7 dòng), 5.3, tag thực nghiệm | Bốn câu "tuần N không thêm thư viện" |
| 5.3 | 4391 | 1917 | Lõi tách khỏi CSDL, Bảng 5.4 (tính tay khớp API), module thực nghiệm, các điểm cài đặt chính, 5 ảnh màn hình | Ảnh S01, S02, S03, S04, S07, S06 cũ, S08, S10, A01, hộp thoại đánh giá S09, hai ảnh 360 px trùng; các danh sách chi tiết giao diện |
| 6.1 | 1456 | 469 | Kiểm thử theo mức, công cụ | Năm khối theo tuần |
| 6.2 | 5679 | 1342 | Một bảng tổng hợp, một bảng ca tiêu biểu (7 ca), một bảng làm hỏng code (9 dòng), các phát hiện chính, một ảnh chạy test | Năm bộ bảng theo tuần, năm ảnh cũ |
| 6.3 | 6135 | 3503 | Thiết lập, cơ sở nhiễu, đơn vị kiểm định, Holm, 7 bảng | Bảng 6.13, 6.16, 6.17, 6.18, 6.21, 6.23, 6.25 cũ (số chính vào câu); cột Precision@5, NDCG@5 bản (1) của bảng kết quả chính; cột *z*, số cặp của bảng kiểm định; cột P bỏ ModeFit của bảng theo mức nhiễu |
| 6.4 | 1282 | 713 | Năm luận điểm, độ tin cậy | Câu lặp số liệu |
| 7.2–7.4 | 1827 | 964 | Hạn chế gom theo nhóm, hướng phát triển, bài học | Các hạn chế nhỏ trùng nhau; bài học trùng ý |

## Đổi số bảng, hình

Bảng: 3.3 và 3.4 gộp thành 3.3, 3.5 → 3.4, 3.6 → 3.5, 3.8 → 3.6, 3.9 → 3.7; 4.2 → 4.1, 4.3 → 4.2, 4.8 → 4.3, 4.9 → 4.4, 4.11 → 4.5, 4.13 → 4.6; 6.12 → 6.4, 6.14 → 6.5, 6.15 → 6.6, 6.19 → 6.7, 6.20 → 6.8, 6.22 → 6.9, 6.24 → 6.10. Bảng 6.1–6.3 viết mới. Bảng 1.x, 2.x, 3.1–3.3, 5.1–5.5 giữ số.

Hình: 4.6 → 4.4; 5.5 → 5.1, 5.6 → 5.2, 5.9 → 5.3, 5.14 → 5.4, 5.17 → 5.5, 5.18 → 5.6, 5.19 → 5.7; 6.6 → 6.1. Hình 3.x, 4.1–4.3 giữ số. Bỏ: 4.4, 4.5, 4.7–4.9, 5.1–5.4, 5.7, 5.8, 5.10–5.13, 5.15, 5.16, 6.1–6.5.

## Sửa kèm (lệch có sẵn trong bản cũ)

- Bảng 3.1 thêm FR-23 (quên mật khẩu, Nên có), Bảng 1.1 thêm "quên mật khẩu" vào dòng Nên có: spec tuần 1 có mã này, 7.2 cũ có nhắc, nhưng hai bảng thiếu.
- 4.2: "gồm 11 bảng" → 12 bảng (`V1__init.sql` có 12 lệnh CREATE TABLE, bảng liệt kê cũng có 12 dòng).
- 2.2: bỏ câu "Mã nguồn hiện chưa có thư viện JWT…" (Bảng 5.1 đã ghi thư viện); "khoảng 12 màn hình" → 13.
- 1.3: vai trò quản trị viên "xử lý nội dung cơ bản" → xử lý báo cáo sự cố, khóa / mở khóa tài khoản (khớp FR-08, FR-09).
- Danh mục từ viết tắt bỏ CORS (câu duy nhất dùng từ này bị cắt).

## Chưa làm, ngoài phạm vi rút gọn

- Sau khi dán: cập nhật Mục lục và Danh mục hình vẽ, bảng biểu (Update Field).

---

**Trang bìa, LỜI CAM ĐOAN:** giữ nguyên. **TÓM TẮT:** viết ở mục "# TÓM TẮT" ngay dưới; script dựng docx thay vào phần đầu. **MỤC LỤC, DANH MỤC HÌNH VẼ VÀ BẢNG BIỂU:** sinh lại. **DANH MỤC TỪ VIẾT TẮT:** giữ, bỏ dòng CORS.

---

# TÓM TẮT

Sinh viên muốn học kỹ năng từ bạn bè thường tìm người qua bài đăng trên mạng xã hội: phải lọc bằng tay, không ghép theo kỹ năng, trình độ hay lịch rảnh, và lộ liên hệ ngay khi đăng. Các nền tảng có sẵn không ghép cặp dạy và học (LinkedIn), chỉ dành cho ngoại ngữ (Tandem) hoặc dùng đơn vị trung gian (TimeRepublik, Simbi).

Đề tài xây dựng Skill Exchange, ứng dụng web cho sinh viên đã xác thực email trường. Hệ thống lọc cứng các ứng viên vi phạm điều kiện bắt buộc, rồi xếp hạng bằng hàm điểm theo kỹ năng, trình độ, lịch rảnh, hình thức học và uy tín; trao đổi hai chiều xếp riêng theo trung bình nhân điểm hai phía. Sau khi ghép, hai bên trao đổi qua yêu cầu, phiên và đánh giá; liên hệ chỉ mở khi yêu cầu được chấp nhận.

Hệ thống có đủ chức năng mức Bắt buộc trên 13 màn hình, đã triển khai lên Heroku, và có 953 test tự động ở backend, kể cả quét phân quyền 45 API với 6 loại người gọi. Trên dữ liệu giả lập 50–1.000 người dùng, chỉ xếp theo kỹ năng đã cách xa xếp ngẫu nhiên (NDCG@5 0.5858 so với 0.4776 ở N = 500); phương án đầy đủ chỉ hơn thêm 0.0152 (p = 0.0339 sau hiệu chỉnh Holm). Tạo Top-5 trên 1.000 hồ sơ có p95 43.133 ms qua HTTP.

Nhãn đánh giá do người thiết kế dựng từ chính các tiêu chí của hàm điểm và chỉ xét lợi ích người học, nên các số trên chỉ cho thấy thuật toán khớp quy tắc đó, chưa chứng minh chất lượng gợi ý ngoài đời hay lợi ích hai chiều. Công thức điểm lịch rảnh ảnh hưởng tới sự công bằng giữa người khai nhiều và người khai ít khung giờ.

**Từ khoá:** hệ gợi ý tương hỗ; gợi ý Top-k; ghép cặp trao đổi kỹ năng; học tập đồng đẳng.

# CHƯƠNG 1. GIỚI THIỆU

## 1.1. Bối cảnh và lý do chọn đề tài

Trong môi trường đại học, mỗi sinh viên thường có thế mạnh ở một số kỹ năng (lập trình, phân tích dữ liệu, thiết kế, ngoại ngữ, âm nhạc, kỹ năng mềm...) và cũng muốn học thêm kỹ năng khác. Học trực tiếp từ bạn bè có chi phí thấp và linh hoạt, nhưng khó ở khâu tìm đúng người: người có kỹ năng mình cần, ở trình độ phù hợp, có lịch rảnh trùng và cùng hình thức học (trực tuyến hoặc trực tiếp).

Hiện nay sinh viên chủ yếu tìm người bằng cách đăng bài hoặc đọc bài đăng trên các nhóm mạng xã hội. Cách này phải đọc và lọc bài đăng bằng tay, không có cơ chế ghép theo kỹ năng, trình độ hay lịch rảnh. Khó tìm được cặp trao đổi hai chiều, tức hai người cùng có kỹ năng mà người kia muốn học. Thông tin liên hệ cá nhân thường phải công khai ngay khi đăng bài, và không có thông tin về độ tin cậy của người dạy (đã hoàn thành buổi trao đổi nào chưa, được đánh giá ra sao).

Hình thức học này đã được nghiên cứu nhiều dưới tên học tập đồng đẳng (peer learning). Topping [1] tổng quan học tập đồng đẳng giai đoạn 1981–2006 và chỉ ra rằng lợi ích cho người hướng dẫn nay được nhấn mạnh ngang với lợi ích cho người được hướng dẫn. Điều này đặc biệt phù hợp với trao đổi hai chiều, khi mỗi sinh viên vừa là người dạy vừa là người học. Trong giáo dục đại học, Topping [2] phân loại các hình thức kèm cặp đồng đẳng và kết luận rằng hiệu quả của một số hình thức đã được chứng minh.

Đề tài Skill Exchange xây dựng một nền tảng cho phép sinh viên khai báo kỹ năng có thể hướng dẫn, kỹ năng muốn học, lịch rảnh và hình thức học. Hệ thống tự lọc và xếp hạng các ứng viên phù hợp nhất cho từng người, giúp giảm công tìm kiếm và tăng khả năng tìm được cặp trao đổi tốt.

## 1.2. Mục tiêu của đề tài

1. **Xây dựng ứng dụng web** cho phép sinh viên đã xác thực email trường thực hiện trọn luồng: khai báo hồ sơ và kỹ năng → nhận gợi ý ứng viên → gửi và phản hồi yêu cầu trao đổi → theo dõi phiên → xác nhận hoàn thành → đánh giá.
2. **Thiết kế thuật toán gợi ý Top-k hai giai đoạn**: lọc cứng các ứng viên không hợp lệ, rồi xếp hạng bằng hàm điểm đa tiêu chí $D(u,v)$ (kỹ năng, trình độ, lịch rảnh, hình thức học, uy tín); xếp riêng gợi ý trao đổi hai chiều (theo $MutualScore$) và mentoring một chiều (theo $D$).
3. **Đánh giá thuật toán bằng thực nghiệm** trên dữ liệu giả lập 50 / 100 / 500 / 1.000 người dùng: so phương án đề xuất P với hai baseline B0, B1 và mốc xếp ngẫu nhiên R theo Precision@5, NDCG@5, Recommendation Coverage và thời gian xử lý; phân tích độ nhạy theo bộ trọng số và công thức ScheduleFit; bỏ lần lượt từng thành phần điểm. Nhãn đánh giá gán bằng quy tắc nghiệp vụ riêng, không dùng hàm điểm của thuật toán; nhãn tính trên giá trị thật, thuật toán chỉ thấy giá trị tự khai có nhiễu.
4. **Đảm bảo phân quyền và quyền riêng tư ở backend**: mọi API nhạy cảm kiểm tra đăng nhập và quyền sở hữu; thông tin liên hệ chỉ hiển thị cho hai bên sau khi yêu cầu được chấp nhận.
5. **Kiểm thử tự động** cho các điều kiện lọc, các thành phần điểm và các quy tắc nghiệp vụ chính (trạng thái phiên, đánh giá).

## 1.3. Phạm vi và đối tượng

**Đối tượng sử dụng:** *sinh viên đã xác thực email trường* quản lý hồ sơ và kỹ năng, tìm ứng viên, gửi hoặc phản hồi yêu cầu trao đổi, tham gia phiên và xác nhận hoàn thành; *quản trị viên* quản lý danh mục kỹ năng và các kỹ năng liên quan, xử lý báo cáo sự cố, khóa / mở khóa tài khoản.

**Nền tảng:** ứng dụng web, frontend và backend tách riêng.

**Trong phạm vi:** các chức năng chia thành ba mức ưu tiên như Bảng 1.1.

*Bảng 1.1: Phạm vi chức năng theo mức ưu tiên*

| Mức | Chức năng |
| --- | --- |
| Bắt buộc (MVP) | Tài khoản và xác thực email trường; hồ sơ, lịch rảnh, hình thức học; kỹ năng kèm trình độ; tìm kiếm; gợi ý Top-k hai chiều / một chiều kèm giải thích; yêu cầu trao đổi kèm lịch đề xuất; trạng thái phiên, xác nhận hoàn thành; báo cáo sự cố; đánh giá; phân quyền backend; quản trị danh mục kỹ năng và tài khoản; thực nghiệm với dữ liệu giả lập và baseline; unit test cho thuật toán và quy tắc nghiệp vụ. |
| Nên có | Lọc theo hình thức học trên giao diện; thông báo trong ứng dụng; lịch sử trao đổi; thống kê đơn giản; khảo sát người dùng; quên mật khẩu. |
| Mở rộng | Chat realtime; báo cáo vi phạm nâng cao; ghép vòng bằng đồ thị; chuỗi nhiều buổi trong một thỏa thuận; dashboard thống kê nâng cao; chứng nhận kỹ năng hoặc time-banking. |

Lịch rảnh và hình thức học thuộc MVP vì bước lọc cứng, các điểm $ScheduleFit$, $ModeFit$ và nhãn đánh giá đều cần hai dữ liệu này. Báo cáo sự cố thuộc MVP vì đây là cách duy nhất xử lý phiên bị kẹt ở trạng thái chờ xác nhận khi hai bên bất đồng.

**Ngoài phạm vi:** thanh toán; hệ thống khóa học; bài kiểm tra kỹ năng tự động.

**Giả định và ràng buộc:**

- Dự án cá nhân, 9 tuần; không làm chức năng mở rộng trước khi xong thuật toán và thực nghiệm cốt lõi.
- Kỹ năng chỉ chọn từ danh mục chuẩn hóa do quản trị viên quản lý (ban đầu 26 kỹ năng thuộc 6 nhóm). Trình độ theo thang 4 bậc; lịch rảnh gồm 21 khung mỗi tuần (7 ngày × Sáng / Chiều / Tối). Một yêu cầu trao đổi ứng với một phiên, tức một buổi gặp.
- Trình độ do người dùng tự khai, chưa được xác minh; xác thực email trường không chứng minh trình độ.
- Thuật toán được đánh giá trên dữ liệu giả lập; không khảo sát sinh viên thật (khảo sát thuộc mức Nên có). Trọng số và ngưỡng trong công thức là cấu hình ban đầu để kiểm nghiệm, không phải kết quả đã được chứng minh.
- Khả năng dựng lại hệ thống (NFR-07) kiểm bằng bản mã lấy mới từ GitHub, làm đúng từng lệnh ở Phụ lục, không nhờ người khác dựng thử; cách kiểm ở Bảng 3.2, hạn chế ở mục 7.2.

## 1.4. Đóng góp chính / điểm nổi bật của đề tài

1. **Thuật toán gợi ý Top-k hai giai đoạn có kiểm soát:** tách bước lọc cứng (loại ứng viên vi phạm điều kiện bắt buộc về tài khoản, kỹ năng, lịch rảnh, hình thức học) khỏi bước xếp hạng đa tiêu chí. Mọi thành phần điểm thuộc $[0,1]$, có quy tắc rõ cho dữ liệu thiếu (giá trị trung tính 0.5) và cho người dùng mới.
2. **Phân loại trao đổi hai chiều và mentoring một chiều:** cặp hai chiều xếp theo trung bình nhân $MutualScore(u,v) = \sqrt{D(u,v) \times D(v,u)}$, phạt nặng cặp lệch (một bên được lợi nhiều, bên kia ít). Hai nhóm xếp riêng, không so điểm trực tiếp với nhau.
3. **Thiết kế đánh giá có đối chứng:** nhãn đúng gán bằng quy tắc nghiệp vụ theo thứ tự thác nước, không dùng $D$ hay $MutualScore$ nhưng dựa trên cùng các tiêu chí với P; nhãn tính trên giá trị thật, thuật toán chỉ thấy giá trị tự khai có nhiễu, và mức không nhiễu làm đối chứng cho thấy phần lợi thế P có sẵn theo thiết kế. Thực nghiệm tách hai câu hỏi: mở rộng tập ứng viên có tăng độ bao phủ không (B0 so với B1), và từng tiêu chí đóng góp bao nhiêu vào thứ tự (B1, P và các phiên bản bỏ từng thành phần trên cùng tập ứng viên).
4. **Quy trình phiên trao đổi chặt chẽ:** máy trạng thái cho yêu cầu và phiên, xác nhận hoàn thành từ hai phía, không tự hủy khi có bất đồng; thông tin liên hệ chỉ mở sau khi yêu cầu được chấp nhận, quyền kiểm tra ở backend.

## 1.5. Tiêu chí hoàn thành

Bảng 1.2 liệt kê các tiêu chí để coi đề tài là hoàn thành, mỗi tiêu chí gắn với một mục tiêu ở mục 1.2.

*Bảng 1.2: Tiêu chí hoàn thành theo từng mục tiêu*

| Mục tiêu | Tiêu chí |
| --- | --- |
| Mục tiêu 1 | Người dùng thực hiện được trọn luồng: đăng ký và xác thực email trường → khai báo kỹ năng → nhận gợi ý → gửi yêu cầu → người nhận chấp nhận → phiên qua Đã lên lịch → Đang diễn ra → Chờ xác nhận → Hoàn thành → mỗi bên đánh giá một lần. Khi hai bên bất đồng, phiên được báo cáo sự cố và quản trị viên chốt sang Hoàn thành hoặc Đã hủy. Quản trị viên thêm / sửa / ẩn được kỹ năng và cấu hình kỹ năng liên quan. |
| Mục tiêu 2 | Không ứng viên vi phạm lọc cứng nào xuất hiện trong Top-k. Mọi thành phần điểm, $D(u,v)$ và $MutualScore$ thuộc $[0,1]$, không chia cho 0, không NaN. Phân loại đúng hai chiều / một chiều; giao diện giải thích được loại đề xuất. |
| Mục tiêu 3 | Báo cáo được Precision@5, NDCG@5, Coverage và latency của B0, B1, P, R trên 4 quy mô, mỗi quy mô 3 seed báo cáo (trung bình, độ lệch chuẩn); 2 seed khác chỉ dùng để chọn cấu hình. Có phân tích độ nhạy (4 bộ trọng số, 3 công thức ScheduleFit), kết quả ở mức không nhiễu và có nhiễu, thí nghiệm bỏ từng thành phần kèm khoảng tin cậy và p-value. Tạo Top-5 ≤ 2 giây trên 1.000 hồ sơ giả lập. |
| Mục tiêu 4 | Các API nhạy cảm từ chối người không có quyền theo đúng ma trận phân quyền, có test kiểm chứng. Thông tin liên hệ không lộ khi yêu cầu còn đang chờ. |
| Mục tiêu 5 | Có unit test cho các điều kiện lọc cứng, các thành phần điểm, Reputation / CompletionRate, phân loại hai chiều / một chiều, quy tắc trạng thái phiên và quy tắc đánh giá; kết quả code khớp các ví dụ tính tay ($D = 0.94$, $NDCG@5 \approx 0.964$). |

## 1.6. Cấu trúc báo cáo

- **Chương 1 – Giới thiệu:** bối cảnh, mục tiêu, phạm vi, đóng góp và tiêu chí hoàn thành.
- **Chương 2 – Cơ sở lý thuyết và công nghệ:** hệ gợi ý Top-k, gợi ý tương hỗ, chỉ số đánh giá xếp hạng và kiểm định; công nghệ sử dụng; so sánh với các nền tảng đã có.
- **Chương 3 – Phân tích yêu cầu và bài toán:** phát biểu bài toán và câu hỏi nghiên cứu, yêu cầu chức năng và phi chức năng, đặc tả chức năng chính, quy tắc nghiệp vụ.
- **Chương 4 – Thiết kế giải pháp:** kiến trúc, cơ sở dữ liệu, thuật toán lọc và chấm điểm, quy tắc gán nhãn cho thực nghiệm, API, giao diện, bảo mật.
- **Chương 5 – Cài đặt:** môi trường, tổ chức mã nguồn, cài đặt các chức năng chính và triển khai.
- **Chương 6 – Kiểm thử và đánh giá:** kết quả kiểm thử, kết quả thực nghiệm trả lời ba câu hỏi nghiên cứu, thảo luận.
- **Chương 7 – Kết luận và hướng phát triển:** đối chiếu kết quả với mục tiêu, hạn chế, hướng mở rộng và bài học.

# CHƯƠNG 2. CƠ SỞ LÝ THUYẾT VÀ CÔNG NGHỆ

## 2.1. Các khái niệm và kiến thức nền tảng

**Gợi ý Top-k.** Với mỗi người dùng, hệ thống chấm điểm các ứng viên rồi trả về k ứng viên điểm cao nhất (thực nghiệm dùng k = 5, giao diện hiển thị tối đa 10). Đây không phải bài toán ghép cặp toàn cục 1–1: mỗi người tự chọn trong danh sách của mình, và một ứng viên có thể nằm trong danh sách của nhiều người. Vì vậy chất lượng được đo theo từng người dùng rồi lấy trung bình.

**Hệ gợi ý tương hỗ.** Trong hệ gợi ý thông thường, đối tượng được gợi ý (phim, sản phẩm) không có nhu cầu riêng. Trong hệ gợi ý tương hỗ, đối tượng được gợi ý cũng là người dùng, nên gợi ý chỉ có ích khi cả hai bên cùng phù hợp với nhau [12], [13]. Cách làm phổ biến là tính mức phù hợp theo từng hướng rồi kết hợp hai giá trị; RECON dùng trung bình điều hòa của hai điểm một chiều [12]. Đề tài tính D(u,v) và D(v,u) rồi kết hợp bằng trung bình nhân MutualScore = √(D(u,v) × D(v,u)). Giống trung bình điều hòa, cách này phạt cặp lệch (một bên rất phù hợp, bên kia không) nặng hơn trung bình cộng.

**Precision@k.** Tỷ lệ ứng viên phù hợp trong k vị trí đầu: Precision@k = (số ứng viên phù hợp trong top k) / k. Chỉ số dễ hiểu nhưng không quan tâm thứ tự bên trong top k, và chỉ phân biệt phù hợp / không phù hợp.

**NDCG@k.** Chỉ số xếp hạng dùng nhãn nhiều mức [14]. Ứng viên ở vị trí i có nhãn rel_i ∈ {0, 1, 2} đóng góp (2^rel_i − 1) / log₂(i + 1) vào DCG@k, nên ứng viên càng phù hợp và đứng càng cao thì đóng góp càng nhiều. NDCG@k = DCG@k / IDCG@k, với IDCG@k là DCG của cách xếp lý tưởng; nhờ vậy NDCG@k thuộc [0, 1] và so được giữa các người dùng có số ứng viên phù hợp khác nhau.

**Khoảng tin cậy bootstrap.** Bootstrap ước lượng độ dao động của một thống kê bằng cách lấy mẫu lại có hoàn lại từ chính mẫu đó nhiều lần [15]. Khi so hai phương án trên cùng một nhóm người dùng, mỗi lần lấy mẫu lại chọn ngẫu nhiên *n* người (có hoàn lại) rồi tính hiệu trung bình của chỉ số giữa hai phương án; khoảng tin cậy 95% là phân vị 2.5% và 97.5% của các hiệu này. Khoảng không chứa 0 cho thấy hiệu khó có thể chỉ do dao động lấy mẫu.

**Kiểm định Wilcoxon theo cặp.** Kiểm định phi tham số cho dữ liệu ghép cặp [16]: xếp hạng giá trị tuyệt đối của hiệu từng cặp, rồi so tổng hạng của các hiệu dương với giá trị kỳ vọng khi hai phương án như nhau. Kiểm định không giả định hiệu có phân phối chuẩn, phù hợp với NDCG@5 và Precision@5 của từng người, vốn bị chặn trong [0, 1] và có nhiều giá trị bằng nhau.

## 2.2. Công nghệ sử dụng

Hệ thống gồm ba thành phần: giao diện web, backend và cơ sở dữ liệu. Bảng 2.1 liệt kê công nghệ của từng thành phần và lý do chọn.

*Bảng 2.1: Công nghệ sử dụng*

| Thành phần | Công nghệ | Dùng để làm gì | Lý do chọn |
| --- | --- | --- | --- |
| Giao diện | React 19, TypeScript 6, Vite 8; Tailwind CSS 4, shadcn/ui (trên Radix UI) | Giao diện người dùng, gọi REST API | TypeScript kiểm kiểu dữ liệu API trả về (kết quả gợi ý có nhiều trường điểm thành phần); Vite khởi động và build nhanh; component (thẻ, nút, hộp thoại, tab, menu) lấy từ shadcn/ui, màu, font và chế độ tối khai báo một lần bằng biến CSS của Tailwind |
| Backend | Spring Boot 4.1, Java 21 | Nghiệp vụ, thuật toán matching | Có sẵn bảo mật, truy cập dữ liệu, kiểm tra đầu vào và định dạng lỗi chuẩn (Problem Details) |
| Bảo mật | Spring Security, JWT | Xác thực và phân quyền ở backend | Kiểm quyền tập trung cho mọi API (NFR-01); JWT không cần lưu phiên trên máy chủ |
| Truy cập dữ liệu | Spring Data JPA | Ánh xạ bảng sang đối tượng Java | Có sẵn khóa lạc quan (đánh số phiên bản bản ghi) để chống thao tác đồng thời trên yêu cầu và phiên |
| Cơ sở dữ liệu | PostgreSQL 17, Flyway | Lưu trữ; quản lý lược đồ theo phiên bản | Hỗ trợ ràng buộc kiểm tra và chỉ mục duy nhất có điều kiện, dùng để đặt quy tắc nghiệp vụ ngay trong CSDL (mục 4.2) |
| Môi trường chạy CSDL | Docker Compose | Chạy PostgreSQL trên máy phát triển | Cùng một phiên bản CSDL, khởi động bằng một lệnh |

**So sánh với phương án khác:**

- **PostgreSQL thay vì MySQL:** thiết kế dùng chỉ mục duy nhất có điều kiện để chặn gửi trùng yêu cầu đang chờ và chặn hai báo cáo sự cố cùng mở cho một phiên; MySQL không hỗ trợ trực tiếp loại chỉ mục này.
- **Spring Boot thay vì Node.js / Express:** xác thực, phân quyền, khóa lạc quan, kiểm tra đầu vào và định dạng lỗi có sẵn và tích hợp với nhau; với Express phải ghép nhiều thư viện độc lập.
- **React thay vì Angular:** ứng dụng có 13 màn hình nên không cần framework đầy đủ như Angular; React có hệ sinh thái lớn, dùng tốt với TypeScript.

## 2.3. Các giải pháp và công trình liên quan

Bảng 2.2 so sánh Skill Exchange với một số mạng xã hội, nền tảng trao đổi ngôn ngữ và mô hình ngân hàng thời gian (time-banking).

*Bảng 2.2: So sánh với các giải pháp đã có*

| Giải pháp | Điểm mạnh | Hạn chế | Nguồn |
| --- | --- | --- | --- |
| Facebook Groups | Nơi kết nối những người cùng sở thích [3], miễn phí [4], dễ tiếp cận cộng đồng sinh viên. | Tìm người thủ công qua bài đăng, không ghép thành viên theo kỹ năng [3]; không lọc theo lịch rảnh; liên hệ dễ lộ khi đăng công khai; không có cơ chế uy tín. | [3], [4] |
| LinkedIn | Hồ sơ có mục kỹ năng (tối đa 100) [5]; mạng lưới nghề nghiệp lớn nhất thế giới [6]. | Hướng tới kết nối nghề nghiệp [6]; không ghép cặp để dạy và học lẫn nhau. | [5], [6] |
| Tandem | Nhắn tin, gọi thoại / video [7]; tìm bạn theo ngôn ngữ, vị trí, sở thích [7], [8]. | Chỉ dành cho học ngoại ngữ [7]; không có tính năng đối khớp khung giờ rảnh [7], [8]. | [7], [8] |
| TimeRepublik, Simbi | Trao đổi dịch vụ lấy đơn vị trung gian thay cho tiền: TimeCoin ứng với 15 phút dịch vụ [9]; Simbi, hiện vẫn hoạt động [10], dùng credit nội bộ [11]. | Trao đổi gián tiếp qua đơn vị trung gian, không ghép tương hỗ trực tiếp; TimeRepublik không có dấu hiệu cập nhật sau năm 2020 [9]. | [9]–[11] |
| Skill Exchange (đề tài này) | Gợi ý Top-k đa tiêu chí, tách trao đổi hai chiều và mentoring một chiều; liên hệ chỉ mở sau khi yêu cầu được chấp nhận; phiên có xác nhận hoàn thành từ hai phía. | (1) Trình độ tự khai, chưa có sát hạch độc lập. (2) Người dùng chỉ trong phạm vi trường nên khó tìm cặp hai chiều hơn nền tảng toàn cầu. (3) Chất lượng phiên phụ thuộc tính tự giác. (4) Thuật toán chỉ được đánh giá trên dữ liệu giả lập. | – |

Điểm mạnh của các nền tảng được đối chiếu với trang chính thức của từng nền tảng (truy cập ngày 24/10/2026); nhận định về hạn chế là đánh giá của người thực hiện khi so với nhu cầu của đề tài.

Về mặt học thuật, bài toán gợi ý người cho người mà cả hai phía đều phải đồng ý là bài toán của hệ gợi ý tương hỗ (mục 2.1). Theo tổng quan của Palomares và cộng sự [13], các hệ này thường tính mức tương hợp hai chiều bằng cách kết hợp các điểm một chiều giữa hai người. Đề tài dùng cùng ý tưởng với RECON [12], nhưng kết hợp bằng trung bình nhân thay cho trung bình điều hòa.

# CHƯƠNG 3. PHÂN TÍCH YÊU CẦU VÀ BÀI TOÁN

## 3.1. Phát biểu bài toán

Hệ thống giải bài toán **gợi ý Top-k ứng viên phù hợp cho từng người dùng** (Top-k Recommendation), không phải bài toán ghép cặp toàn cục tối ưu cho cả hệ thống (Global Bipartite Matching / Stable Marriage). Mỗi người dùng nhận một danh sách ứng viên tương thích nhất với mình và tự quyết định gửi lời mời cho ai. Vì vậy trọng tâm kỹ thuật là hàm lọc cứng và hàm xếp hạng đa tiêu chí, đo bằng Precision@k và NDCG@k [14].

**Ký hiệu:** $u$ là người đang tìm (người học), $v$ là ứng viên (người dạy); $W_u$ là tập kỹ năng $u$ muốn học, $T_v$ là tập kỹ năng $v$ có thể dạy.

**Đầu vào:**

- Danh mục kỹ năng chuẩn hóa và độ tương đồng giữa hai kỹ năng: $Sim(s,t) = 1.0$ nếu trùng chính xác, $0.5$ nếu cùng nhóm và được quản trị viên đánh dấu liên quan, $0$ nếu không liên quan.
- Tập người dùng $U$; với mỗi người: trạng thái tài khoản và xác thực email; $T_v$ kèm trình độ tự khai (1–4); $W_u$ kèm mức mục tiêu (1–4, không bắt buộc); các khung giờ rảnh trong 21 khung/tuần và hình thức học Trực tuyến / Gặp trực tiếp / Cách nào cũng được (đều có thể chưa khai báo); lịch sử đánh giá và lịch sử phiên.
- Người dùng truy vấn $u$ và số gợi ý $k$ (thực nghiệm dùng $k = 5$).

**Đầu ra:** hai danh sách xếp hạng riêng cho $u$, mỗi ứng viên kèm giải thích điểm thành phần:

- **Trao đổi hai chiều** (ưu tiên hiển thị): các $v$ có $SkillFit(u,v) > 0$ và $SkillFit(v,u) > 0$, xếp giảm dần theo $MutualScore(u,v) = \sqrt{D(u,v) \times D(v,u)}$.
- **Mentoring một chiều**: các $v$ có $SkillFit(u,v) > 0$ nhưng $SkillFit(v,u) = 0$, xếp giảm dần theo $D(u,v)$.

**Ràng buộc (lọc cứng – Giai đoạn 1).** Ứng viên $v$ chỉ được xếp hạng khi thỏa mãn toàn bộ:

1. $v \neq u$.
2. Tài khoản $v$ đang hoạt động và đã xác thực email trường.
3. $SkillFit(u,v) > 0$, với $SkillFit(u,v) = \frac{1}{|W_u|}\sum_{s \in W_u}\max_{t \in T_v} Sim(s,t)$.
4. Nếu cả hai đã khai báo lịch rảnh thì có ít nhất một khung trùng.
5. Nếu cả hai đã khai báo hình thức học thì không xung đột hoàn toàn (một bên chỉ học trực tuyến, bên kia chỉ gặp trực tiếp).

Dữ liệu **chưa khai báo** không làm ứng viên bị loại; chỉ dữ liệu **đã khai báo nhưng không phù hợp** mới bị loại.

**Hàm xếp hạng (Giai đoạn 2).** Với ứng viên hợp lệ:

$$D(u,v) = 0.55 \cdot SkillFit + 0.20 \cdot LevelFit + 0.15 \cdot ScheduleFit + 0.05 \cdot ModeFit + 0.05 \cdot Reputation(v)$$

Mọi thành phần thuộc $[0,1]$ và tổng trọng số bằng 1 nên $D(u,v) \in [0,1]$. Dữ liệu thiếu nhận giá trị trung tính 0.5; người chưa có lịch sử có $Reputation = 0.5$. Định nghĩa từng thành phần ở mục 4.3.

**Mục tiêu:** đưa các ứng viên thật sự phù hợp lên đầu danh sách, đo bằng Precision@5 và NDCG@5 so với nhãn đúng gán bằng quy tắc nghiệp vụ riêng (không dùng $D$ hay $MutualScore$, mục 4.3), đồng thời giữ thời gian tạo Top-5 ≤ 2 giây trên 1.000 hồ sơ.

**Câu hỏi đánh giá:**

- **RQ1:** Mở rộng tập ứng viên bằng kỹ năng liên quan (B1) có làm tăng Recommendation Coverage so với chỉ dùng kỹ năng trùng chính xác (B0) không?
- **RQ2:** Trên cùng tập ứng viên, mỗi tiêu chí ngoài kỹ năng (trình độ, lịch rảnh, hình thức học) đóng góp bao nhiêu vào Precision@5 và NDCG@5 so với xếp chỉ theo SkillFit (B1), và còn lại bao nhiêu khi trình độ và lịch tự khai sai lệch so với thực tế?
- **RQ3:** Kết quả của P thay đổi thế nào khi đổi bộ trọng số (4 cấu hình) và công thức ScheduleFit (3 phương án)?

## 3.2. Yêu cầu chức năng

Bảng 3.1 liệt kê các yêu cầu chức năng theo ba mức ưu tiên, khớp với Bảng 1.1. Mã yêu cầu được dùng để tham chiếu ở phần thiết kế và kiểm thử.

*Bảng 3.1: Danh sách yêu cầu chức năng*

| Mã | Chức năng | Mức ưu tiên | Mô tả ngắn |
| --- | --- | --- | --- |
| FR-01 | Tài khoản và xác thực | Bắt buộc | Đăng ký, đăng nhập, đăng xuất; chỉ tài khoản đã xác thực email trường mới được tham gia gợi ý / ghép cặp. |
| FR-02 | Hồ sơ, lịch rảnh, hình thức học | Bắt buộc | Cập nhật hồ sơ; khai báo lịch rảnh theo 21 khung giờ trong tuần và hình thức học. |
| FR-03 | Khai báo kỹ năng | Bắt buộc | Chọn kỹ năng từ danh mục chuẩn hóa; trình độ tự đánh giá cho kỹ năng dạy, mức mục tiêu (không bắt buộc) cho kỹ năng muốn học, thang 4 bậc. |
| FR-04 | Gợi ý ứng viên Top-k | Bắt buộc | Lọc ứng viên đủ điều kiện, phân loại hai chiều / một chiều, xếp hạng và giải thích theo điểm thành phần. |
| FR-05 | Yêu cầu trao đổi | Bắt buộc | Gửi yêu cầu ghi rõ loại, kỹ năng từng chiều và lịch đề xuất (thời điểm, thời lượng, hình thức, địa điểm / link); người nhận chấp nhận hoặc từ chối; người gửi hủy được khi yêu cầu còn chờ. |
| FR-06 | Theo dõi phiên trao đổi | Bắt buộc | Theo dõi trạng thái phiên, xác nhận hoàn thành từ hai phía. |
| FR-07 | Đánh giá | Bắt buộc | Chỉ người tham gia phiên đã hoàn thành mới được đánh giá; mỗi người đánh giá một lần cho mỗi phiên. |
| FR-08 | Quản trị danh mục kỹ năng và tài khoản | Bắt buộc | Thêm, sửa, ẩn kỹ năng và cấu hình kỹ năng liên quan; khóa / mở khóa tài khoản sinh viên (người đã có lịch sử chỉ bị khóa, không bị xóa). |
| FR-09 | Báo cáo sự cố phiên | Bắt buộc | Người tham gia gửi báo cáo sự cố; quản trị viên xem xét và chốt phiên sang Hoàn thành hoặc Đã hủy kèm lý do. |
| FR-10 | Tìm kiếm | Bắt buộc | Tìm người dùng / kỹ năng trong hệ thống. |
| FR-11 | Thực nghiệm đánh giá thuật toán | Bắt buộc | Sinh dữ liệu giả lập có seed cố định, gán nhãn đúng, chạy B0 / B1 / P, xuất Precision@5, NDCG@5, Coverage, latency. |
| FR-12 – FR-16, FR-23 | Các chức năng nên có | Nên có | FR-12 lọc ứng viên Online / Offline trên giao diện; FR-13 thông báo khi có yêu cầu mới hoặc phiên đổi trạng thái; FR-14 xem lại các yêu cầu và phiên đã tham gia; FR-15 thống kê cơ bản về người dùng, kỹ năng, phiên; FR-16 khảo sát phản hồi định tính từ sinh viên thật; FR-23 quên mật khẩu, gửi mã đặt lại qua email trường. |
| FR-17 – FR-22 | Các chức năng mở rộng | Mở rộng | FR-17 chat realtime; FR-18 báo cáo vi phạm nâng cao; FR-19 ghép vòng bằng đồ thị (A dạy B, B dạy C, C dạy A); FR-20 một thỏa thuận gồm nhiều buổi gặp; FR-21 dashboard thống kê nâng cao; FR-22 chứng nhận kỹ năng bằng chứng chỉ / bài kiểm tra, hoặc time-banking. |

Hình 3.1 là sơ đồ use case tổng quát với ba tác nhân. *Khách* đăng ký, đăng nhập. *Sinh viên* xác thực email trường, cập nhật hồ sơ, khai báo kỹ năng và lịch rảnh, tìm kiếm, xem gợi ý, gửi / hủy / chấp nhận / từ chối yêu cầu, xem thông tin liên hệ, xác nhận hoàn thành hoặc hủy phiên, đánh giá, báo cáo sự cố. *Quản trị viên* quản lý danh mục kỹ năng, cấu hình kỹ năng liên quan, xử lý báo cáo sự cố (chốt phiên), khóa / mở khóa tài khoản.

![](../hinh/h3_1_use_case_t7.png)

*Hình 3.1: Sơ đồ use case tổng quát*

## 3.3. Yêu cầu phi chức năng

Bảng 3.2 liệt kê các yêu cầu phi chức năng, mỗi yêu cầu kèm cách kiểm tra.

*Bảng 3.2: Danh sách yêu cầu phi chức năng*

| Mã | Nhóm | Yêu cầu | Cách kiểm tra |
| --- | --- | --- | --- |
| NFR-01 | Bảo mật | Băm mật khẩu; kiểm tra đăng nhập, quyền sở hữu và quyền truy cập ở backend cho mọi API nhạy cảm, theo ma trận phân quyền ở mục 3.5. | Gọi API bằng tài khoản không có quyền phải bị từ chối; mật khẩu trong CSDL không ở dạng rõ. |
| NFR-02 | Riêng tư | Email trường chỉ dùng để xác thực, không hiện trên hồ sơ công khai. Số điện thoại, liên hệ cá nhân và địa điểm/link buổi học chỉ hiển thị cho hai bên từ khi yêu cầu được chấp nhận, và cho quản trị viên khi tra cứu vi phạm qua chi tiết một báo cáo sự cố. Người nhập luôn xem lại được thông tin của chính mình. | Các API hồ sơ, đánh giá, yêu cầu, danh sách phiên, hàng đợi báo cáo, danh sách tài khoản không trả thông tin liên hệ; chỉ chi tiết phiên (hai người tham gia) và chi tiết báo cáo (quản trị viên) mới trả. |
| NFR-03 | Hiệu năng | Tạo và xếp hạng Top-5 ≤ 2 giây trên 1.000 hồ sơ giả lập. | Đo thời gian trung bình trong thực nghiệm, ghi cấu hình máy và cách đo. |
| NFR-04 | Tính đúng | Điểm thành phần và tổng điểm thuộc $[0,1]$; dữ liệu thiếu không gây chia cho 0 hay NaN; loại ứng viên vi phạm điều kiện cứng. | Unit test cho từng điều kiện lọc và từng thành phần điểm, gồm các trường hợp thiếu dữ liệu. |
| NFR-05 | Bảo trì | Tách mô-đun lọc cứng và chấm điểm; cấu hình trọng số tập trung một chỗ để phân tích độ nhạy. | Đổi bộ trọng số chỉ sửa cấu hình, không sửa mã thuật toán. |
| NFR-06 | Tái lập thực nghiệm | Dữ liệu giả lập sinh theo quy tắc cố định với random seed; cùng seed cho cùng kết quả. | Chạy hai lần cùng seed, so kết quả. |
| NFR-07 | Khả năng triển khai | Dựng được toàn bộ hệ thống từ mã nguồn theo Phụ lục; CSDL chạy bằng Docker Compose, bí mật lấy từ biến môi trường. | Lấy mã mới từ GitHub vào thư mục trống, làm đúng từng lệnh ở Phụ lục cho bản phát triển; với bản thật, máy chủ triển khai cũng lấy mã mới từ GitHub và làm theo Phụ lục. Đạt khi: không phải sửa gì ngoài giá trị trong file cấu hình; hai tài khoản mới đăng ký, xác thực email, khai kỹ năng và thấy nhau trong gợi ý; quản trị viên mở được danh mục kỹ năng; ở bản phát triển, toàn bộ test backend chạy xanh bằng một lệnh, build và lint frontend không lỗi. Bước nào phải làm khác hướng dẫn thì sửa hướng dẫn rồi làm lại bước đó. |
| NFR-08 | Tương thích nền tảng | Chạy trên bản mới của Chrome, Edge, Firefox; hiển thị được ở màn hình rộng 360 px. | Thử các màn hình chính trên ba trình duyệt và ở chế độ thiết bị di động. |
| NFR-09 | Khả năng sử dụng | Mỗi gợi ý hiển thị loại đề xuất và lý do phù hợp (kỹ năng khớp, khung giờ trùng, hình thức học). | Kiểm tra màn hình gợi ý với kỹ năng trùng chính xác và kỹ năng liên quan. |

## 3.4. Đặc tả chi tiết các chức năng chính

Bảng 3.3, Bảng 3.4 và Bảng 3.5 đặc tả ba chức năng có nhiều quy tắc nhất. Chức năng gợi ý (FR-04) được trình bày ở mục 3.1 và 4.3.

*Bảng 3.3: Đặc tả chức năng Gửi và phản hồi yêu cầu trao đổi (FR-05)*

| Mục | Nội dung |
| --- | --- |
| Tác nhân | Người gửi (gửi, hủy); người nhận (chấp nhận, từ chối) |
| Tiền điều kiện | Người gửi đã đăng nhập, tài khoản đang hoạt động, đang xem một ứng viên trong danh sách gợi ý hoặc hồ sơ người khác |
| Luồng chính | 1\. Người gửi chọn "Gửi yêu cầu" (S07), chọn kỹ năng từng chiều, thời điểm (giao diện gợi ý các khung rảnh trùng), thời lượng, hình thức, địa điểm hoặc link, lời nhắn → yêu cầu Đang chờ. 2. Người nhận mở hộp yêu cầu (S08) và chọn "Chấp nhận". 3. Trong cùng một giao dịch, yêu cầu chuyển sang Đã chấp nhận và hệ thống tạo phiên Đã lên lịch với thời điểm, thời lượng, hình thức, địa điểm/link chép từ yêu cầu. |
| Luồng thay thế | Người nhận "Từ chối" kèm ghi chú → Đã từ chối. Người gửi "Hủy" khi yêu cầu còn chờ → Đã hủy. |
| Luồng ngoại lệ | *Gửi:* dữ liệu sai, thời điểm không ở tương lai, kỹ năng không khớp với danh sách muốn học hay dạy của hai bên → 400; người nhận không tồn tại, chưa xác thực, bị khóa hoặc là quản trị viên → cùng một lỗi 404, để không dò được trạng thái tài khoản người khác; đã có yêu cầu đang chờ cùng chiều tới người này → 409. *Phản hồi:* không tham gia yêu cầu hoặc sai vai trò → 403; yêu cầu không còn Đang chờ, đã tới thời điểm đề xuất, hoặc người gửi đã bị khóa → không chấp nhận được (409); hủy đúng lúc chấp nhận → thao tác đến sau nhận 409 nhờ khóa lạc quan. |
| Hậu điều kiện | Khi còn chờ: người nhận chưa thấy địa điểm/link, không bên nào thấy liên hệ của bên kia. Khi chấp nhận: có một phiên Đã lên lịch; liên hệ của bên kia và địa điểm/link hiện ở chi tiết phiên cho cả hai người. |

*Bảng 3.4: Đặc tả chức năng Xác nhận hoàn thành phiên (FR-06)*

| Mục | Nội dung |
| --- | --- |
| Tác nhân | Hai người tham gia phiên |
| Tiền điều kiện | Phiên Đang diễn ra (một bên đã bấm "Bắt đầu", không sớm hơn 15 phút trước giờ hẹn) |
| Luồng chính | 1\. Một bên bấm "Hoàn thành" (S09) → phiên chuyển sang Chờ xác nhận, ghi người bấm trước. 2. Bên còn lại bấm "Xác nhận hoàn thành" → Hoàn thành. 3. Hai bên được đánh giá nhau. |
| Luồng ngoại lệ | Người đã bấm hoàn thành bấm xác nhận lần hai → 409. Phiên đang có báo cáo sự cố chưa xử lý → 409, chỉ quản trị viên chốt được. Hai người cùng bấm một lúc → lệnh thứ hai nhận 409 nhờ khóa lạc quan. Bên còn lại không đồng ý → gửi báo cáo sự cố (Bảng 3.5). |
| Hậu điều kiện | Phiên được tính vào tử số $CompletionRate$ của cả hai bên; mỗi bên đánh giá bên kia đúng một lần. |

*Bảng 3.5: Đặc tả chức năng Xử lý báo cáo sự cố (FR-09)*

| Mục | Nội dung |
| --- | --- |
| Tác nhân | Người tham gia phiên (gửi báo cáo); quản trị viên (xử lý) |
| Tiền điều kiện | Phiên đang Chờ xác nhận, hai bên bất đồng; phiên chưa có báo cáo nào đang mở |
| Luồng chính | 1\. Người tham gia bấm "Báo cáo sự cố", nhập lý do → báo cáo Đang mở. 2. Quản trị viên mở hàng đợi báo cáo (A02), rồi mở chi tiết: lý do, người báo cáo, phiên kèm liên hệ hai bên và địa điểm/link. 3. Quản trị viên chọn "Chốt hoàn thành" (buổi học đã diễn ra) hoặc "Chốt hủy phiên" và nhập ghi chú, bắt buộc ở cả hai hướng, tối đa 1000 ký tự. 4. Trong cùng một giao dịch: phiên chuyển sang Hoàn thành hoặc Đã hủy (người hủy là quản trị viên, lý do là ghi chú); báo cáo chuyển sang Đã xử lý, lưu kết luận, ghi chú, người xử lý và thời điểm. |
| Luồng ngoại lệ | Gửi báo cáo khi phiên không Chờ xác nhận hoặc đã có báo cáo đang mở → 409. Chốt phiên thiếu ghi chú → 400; báo cáo đã xử lý hoặc hai quản trị viên chốt cùng lúc → lệnh đến sau nhận 409, không ghi đè kết quả lệnh trước; sinh viên gọi API chốt → 403. |
| Hậu điều kiện | Phiên không còn kẹt ở Chờ xác nhận. Chốt hoàn thành thì hai bên đánh giá được nhau; chốt hủy thì phiên, vì đã bắt đầu, được tính vào mẫu số $CompletionRate$ của cả hai bên. Hai người tham gia thấy kết quả, ghi chú và thời điểm chốt ở chi tiết phiên. |

## 3.5. Quy tắc nghiệp vụ

**Vòng đời yêu cầu và phiên.** Yêu cầu và phiên là hai máy trạng thái riêng (Hình 3.2, Hình 3.3). Yêu cầu Đang chờ chuyển sang Đã chấp nhận, Đã từ chối (người nhận) hoặc Đã hủy (người gửi); ba trạng thái này là trạng thái cuối. Một yêu cầu tạo tối đa một phiên. Đánh giá không phải trạng thái của phiên mà là bản ghi riêng. Bảng 3.6 liệt kê các chuyển trạng thái của phiên.

![](../hinh/h3_2_trang_thai_yeu_cau_vi.png)

*Hình 3.2: Sơ đồ trạng thái của yêu cầu trao đổi*

![](../hinh/h3_3_trang_thai_phien_vi.png)

*Hình 3.3: Sơ đồ trạng thái của phiên trao đổi*

*Bảng 3.6: Các chuyển trạng thái của phiên trao đổi*

| Từ | Sang | Ai thực hiện | Điều kiện / tác động phụ |
| --- | --- | --- | --- |
| Đã lên lịch | Đang diễn ra | Người tham gia | Từ 15 phút trước giờ hẹn trở đi (bắt đầu muộn vẫn được); ghi thời điểm bắt đầu |
| Đã lên lịch | Đã hủy | Người tham gia | Bắt buộc có lý do; phiên chưa bắt đầu nên không tính vào $CompletionRate$ |
| Đang diễn ra | Chờ xác nhận | Người tham gia | Ghi người bấm hoàn thành trước |
| Đang diễn ra | Đã hủy | Người tham gia | Bắt buộc có lý do; **có** tính vào mẫu số $CompletionRate$ |
| Chờ xác nhận | Hoàn thành | Bên còn lại | Người xác nhận khác người bấm trước; mở quyền đánh giá |
| Chờ xác nhận | Hoàn thành / Đã hủy | Quản trị viên | Chỉ khi có báo cáo sự cố đang mở; ghi chú bắt buộc; báo cáo chuyển sang Đã xử lý trong cùng giao dịch. Chốt hủy vẫn tính vào mẫu số $CompletionRate$ của cả hai bên |

Mọi chuyển trạng thái khác bị từ chối (409), trong đó có: tự hủy phiên đang chờ xác nhận, mọi thao tác trên phiên đã hoàn thành hoặc đã hủy (trừ đánh giá phiên đã hoàn thành), xác nhận hoàn thành khi có báo cáo đang mở. Mỗi thao tác bị cấm có một unit test.

**Quy tắc đánh giá.** Chỉ người tham gia phiên đã hoàn thành (kể cả do quản trị viên chốt) mới được đánh giá, mỗi người tối đa một lần cho mỗi phiên. Điểm là số nguyên 1–5 sao, nhận xét không bắt buộc. Đánh giá không sửa, không xóa. Điểm đánh giá là đánh giá đối tác nói chung, nên trong phiên một chiều, điểm người học nhận được vẫn tính vào Reputation của người đó khi họ là ứng viên dạy. Đánh giá do người nay đã bị khóa viết vẫn được tính.

**Khóa tài khoản.** Quản trị viên khóa được tài khoản sinh viên, không khóa được tài khoản quản trị. Mở khóa đưa tài khoản về Đang hoạt động nếu đã xác thực email, ngược lại về Chưa xác thực. Khóa có hiệu lực ở request kế tiếp; người bị khóa không còn trong gợi ý và tìm kiếm, còn yêu cầu, phiên và đánh giá họ đã viết giữ nguyên.

**Phân quyền.** Bảng 3.7 tóm tắt ai được làm gì. Mọi quyền đều kiểm ở backend; giao diện chỉ ẩn nút để dễ dùng.

*Bảng 3.7: Ma trận phân quyền*

| Hành động | Người gửi | Người nhận | Người khác | Quản trị viên |
| --- | --- | --- | --- | --- |
| Tạo yêu cầu | ✔ | – | – | ✖ |
| Chấp nhận / từ chối yêu cầu | ✖ | ✔ | ✖ | ✖ |
| Hủy yêu cầu đang chờ | ✔ | ✖ | ✖ | ✖ |
| Xem số điện thoại, liên hệ của bên kia | ✔ sau khi chấp nhận | ✔ sau khi chấp nhận | ✖ | ✔ qua chi tiết báo cáo sự cố |
| Xem địa điểm/link | ✔ luôn (do mình nhập) | ✔ sau khi chấp nhận | ✖ | ✔ qua chi tiết báo cáo sự cố |
| Bắt đầu / hoàn thành / hủy phiên | ✔ | ✔ | ✖ | ✖ |
| Đánh giá | ✔ | ✔ | ✖ | ✖ |
| Báo cáo sự cố (khi phiên chờ xác nhận) | ✔ | ✔ | ✖ | – |
| Xem và xử lý báo cáo sự cố | ✖ | ✖ | ✖ | ✔ |
| Khóa / mở khóa tài khoản | ✖ | ✖ | ✖ | ✔ (trừ tài khoản quản trị) |

Quản trị viên không dùng các API dành cho sinh viên (yêu cầu, phiên), nên chỉ xem được phiên qua chi tiết báo cáo sự cố.

# CHƯƠNG 4. THIẾT KẾ GIẢI PHÁP

## 4.1. Kiến trúc tổng thể

Hệ thống theo kiến trúc ba tầng (Hình 4.1). Trình duyệt chạy ứng dụng React, gọi REST API của backend qua HTTPS; dữ liệu trao đổi dạng JSON, mỗi request kèm JWT. Backend Spring Boot xử lý nghiệp vụ, phân quyền và thuật toán matching, lưu dữ liệu vào PostgreSQL qua JPA, và gửi mã xác thực email qua máy chủ SMTP.

![](../hinh/h4_1_kien_truc.png)

*Hình 4.1: Kiến trúc tổng thể của hệ thống*

Mã nguồn backend tổ chức theo tính năng (Bảng 4.1): mỗi package chứa đủ controller, service và repository của một tính năng. Cách này giữ mô-đun lọc cứng và chấm điểm tách khỏi phần còn lại (NFR-05), và module thực nghiệm chạy độc lập, không ghi vào bảng nghiệp vụ.

*Bảng 4.1: Các package của backend*

| Package | Trách nhiệm |
| --- | --- |
| auth | Đăng ký, xác thực email, đăng nhập, JWT |
| user | Hồ sơ, lịch rảnh, hình thức học, kỹ năng của người dùng |
| skill | Danh mục kỹ năng, nhóm, quan hệ liên quan |
| matching | Lọc cứng, chấm điểm, phân loại hai chiều / một chiều |
| exchange | Yêu cầu trao đổi và phiên |
| review | Gửi đánh giá, đánh giá nhận được và điểm trung bình |
| admin | Quản trị danh mục kỹ năng, xử lý báo cáo sự cố, khóa / mở khóa tài khoản |
| evaluation | Sinh dữ liệu giả lập, baseline, tính chỉ số (chạy offline) |
| common | Xử lý lỗi, cấu hình chung |

## 4.2. Thiết kế cơ sở dữ liệu / cấu trúc dữ liệu

Hình 4.2 là sơ đồ thực thể – quan hệ gồm 12 bảng; Bảng 4.2 tóm tắt vai trò từng bảng.

![](../hinh/h4_2_erd_t7.png)

*Hình 4.2: Sơ đồ thực thể – quan hệ*

*Bảng 4.2: Các bảng trong cơ sở dữ liệu*

| Bảng | Nội dung | Khóa và ràng buộc chính |
| --- | --- | --- |
| users | Tài khoản và hồ sơ | email UNIQUE; role, status, learning_mode giới hạn bằng CHECK |
| user_tokens | Mã xác thực email / quên mật khẩu | Chỉ lưu bản băm token_hash (UNIQUE); có hạn dùng và thời điểm đã dùng |
| skill_categories | Nhóm kỹ năng | name UNIQUE |
| skills | Kỹ năng | name UNIQUE; is_active = false là kỹ năng bị ẩn |
| skill_relations | Cặp kỹ năng liên quan | PK (skill_a_id, skill_b_id), CHECK skill_a_id < skill_b_id để mỗi cặp chỉ lưu một dòng |
| user_teach_skills | Kỹ năng có thể dạy ($T_v$) | PK (user_id, skill_id); level bắt buộc, 1–4 |
| user_learn_skills | Kỹ năng muốn học ($W_u$) | PK (user_id, skill_id); target_level không bắt buộc, 1–4 |
| user_availability | Lịch rảnh | PK (user_id, day_of_week, period); tối đa 21 dòng mỗi người |
| exchange_requests | Yêu cầu trao đổi | CHECK người gửi khác người nhận; CHECK nhất quán loại yêu cầu; mỗi cặp chỉ một yêu cầu PENDING |
| exchange_sessions | Phiên trao đổi | request_id UNIQUE (một yêu cầu một phiên); CHECK nhất quán trạng thái |
| reviews | Đánh giá | UNIQUE (session_id, reviewer_id); rating 1–5; không tự đánh giá |
| incident_reports | Báo cáo sự cố | Mỗi phiên tối đa một báo cáo OPEN; CHECK nhất quán trạng thái với kết luận |

**Quy ước thiết kế:**

- Khóa chính BIGINT tự tăng; thời gian kiểu TIMESTAMPTZ, lưu theo UTC. Giá trị liệt kê lưu bằng VARCHAR kèm CHECK thay vì kiểu enum của PostgreSQL: thêm giá trị mới chỉ cần sửa CHECK trong một migration, và JPA ánh xạ trực tiếp bằng tên hằng.
- **"Chưa khai báo" là không có dữ liệu:** không có dòng nào trong user_availability là chưa khai báo lịch; learning_mode bằng NULL là chưa khai báo hình thức học. Nhờ vậy phân biệt được *chưa khai báo* với *đã khai báo nhưng không phù hợp*, đúng yêu cầu của bước lọc cứng.
- **Quy tắc nhất quán đặt ngay trong CSDL** bằng CHECK và chỉ mục duy nhất, nên kể cả khi mã nguồn có lỗi, dữ liệu sai cũng không ghi được. Ví dụ, chống gửi trùng yêu cầu bằng chỉ mục duy nhất một phần UNIQUE (sender_id, receiver_id) WHERE status = 'PENDING'.
- **Quy tắc xóa:** yêu cầu, phiên, đánh giá và báo cáo là lịch sử nên không xóa; người dùng đã có lịch sử chỉ bị khóa, kỹ năng đang được dùng chỉ được ẩn.
- Lược đồ do Flyway tạo; Hibernate chỉ kiểm tra khớp (ddl-auto: validate).

**Bảng exchange_sessions** có nhiều quy tắc nhất. Mỗi phiên trỏ tới đúng một yêu cầu (request_id UNIQUE) và chép thời điểm, thời lượng, hình thức, địa điểm/link từ yêu cầu lúc chấp nhận; cột version dùng cho khóa lạc quan. Ràng buộc CHECK đòi đủ dữ liệu cho từng trạng thái: started_at khi phiên đã bắt đầu (IN_PROGRESS, WAITING_CONFIRMATION, COMPLETED), first_completed_by khi chờ xác nhận, completed_at khi hoàn thành, lý do và thời điểm hủy khi đã hủy. Cột started_at giải quyết quy tắc $CompletionRate$: phiên CANCELLED có started_at khác NULL là phiên bị hủy sau khi bắt đầu, nên được tính vào mẫu số. Các CHECK chỉ kiểm dữ liệu của một trạng thái có đủ hay không; thứ tự chuyển trạng thái và người thao tác do tầng service kiểm (Bảng 3.6). Với incident_reports, ràng buộc nhất quán viết thành hai điều kiện riêng (RESOLVED thì đủ kết luận, người xử lý, thời điểm; OPEN thì cả ba trống), vì cách gộp thành một phép so sánh bằng đã bị kiểm thử chứng minh là sai (mục 6.2).

## 4.3. Thiết kế thuật toán / xử lý cốt lõi

**Các thành phần điểm.** Điểm tổng $D(u,v)$ và $MutualScore(u,v)$ định nghĩa ở mục 3.1. Bảng 4.3 trình bày cách tính từng thành phần; mọi thành phần thuộc $[0,1]$. Ký hiệu $A_u$ là tập khung giờ rảnh của $u$.

*Bảng 4.3: Cách tính các thành phần điểm*

| Thành phần | Cách tính | Khi thiếu dữ liệu |
| --- | --- | --- |
| $SkillFit(u,v)$ | $\frac{1}{\lvert W_u \rvert}\sum_{s \in W_u}\max_{t \in T_v} Sim(s,t)$ | $W_u$ rỗng: $u$ không nhận gợi ý |
| $LevelFit(u,v)$ | Với mỗi $s \in W_u$ có $Sim > 0$, chọn $t \in T_v$ có $Sim(s,t)$ lớn nhất (bằng nhau thì chọn trình độ cao hơn). Cặp được 1.0 nếu trình độ của $v$ đạt hoặc vượt mục tiêu của $u$, 0.5 nếu thấp hơn 1 bậc, 0 nếu thấp hơn từ 2 bậc. $LevelFit$ là trung bình trên các cặp | $u$ không đặt mục tiêu cho $s$: cặp đó được 0.5 |
| $ScheduleFit(u,v)$ | $\frac{\lvert A_u \cap A_v \rvert}{\min(\lvert A_u \rvert, \lvert A_v \rvert)}$ | Một hoặc cả hai chưa khai báo: 0.5 |
| $ModeFit(u,v)$ | 1.0 nếu cùng hình thức hoặc ít nhất một bên chọn ANY | Một hoặc cả hai chưa khai báo: 0.5 |
| $RatingNorm(v)$ | $(RatingAverage - 1)/4$, thang 1–5 sao | Chưa có đánh giá: 0.5 |
| $CompletionRate(v)$ | Số phiên hoàn thành chia cho số phiên đã bắt đầu và đã kết thúc (hoàn thành, hoặc bị hủy sau khi bắt đầu) | Chưa có phiên nào như vậy: 0.5 |
| $Reputation(v)$ | $0.7 \cdot RatingNorm(v) + 0.3 \cdot CompletionRate(v)$ | Người dùng mới: 0.5 |

Xung đột hình thức học hoàn toàn và hai lịch đã khai báo mà không trùng đều đã bị loại ở bước lọc cứng. Mỗi đại lượng tính từ bảng tương ứng ở Bảng 4.2: $Sim$ từ skill_relations, $SkillFit$ và $LevelFit$ từ hai bảng kỹ năng, $ScheduleFit$ từ user_availability, $ModeFit$ từ users.learning_mode, $Reputation$ từ reviews và exchange_sessions.

**Ví dụ tính tay.** $u$ chỉ muốn học Java; $v$ dạy Java ở trình độ đạt mục tiêu của $u$; $u$ có 4 khung rảnh, $v$ có 3, trùng 2; cả hai chọn ONLINE; $v$ có điểm trung bình 4.2 sao và hoàn thành 4 trên 5 phiên đã bắt đầu. Bảng 4.4 cho $D(u,v) = 0.94$. Ví dụ này là dữ liệu của một unit test: mã nguồn phải ra đúng kết quả tính tay.

*Bảng 4.4: Ví dụ tính tay điểm D(u, v)*

| Thành phần | Tính | Giá trị |
| --- | --- | --- |
| $SkillFit$ | Java trùng chính xác | 1.0 |
| $LevelFit$ | Trình độ đạt mục tiêu | 1.0 |
| $ScheduleFit$ | $2/\min(4,3)$ | 0.667 |
| $ModeFit$ | Cùng ONLINE | 1.0 |
| $Reputation$ | $0.7 \cdot (4.2-1)/4 + 0.3 \cdot 4/5 = 0.7 \cdot 0.8 + 0.3 \cdot 0.8$ | 0.8 |
| $D(u,v)$ | $0.55 \cdot 1 + 0.20 \cdot 1 + 0.15 \cdot 0.667 + 0.05 \cdot 1 + 0.05 \cdot 0.8$ | 0.94 |

**Cách chạy matching.** Với quy mô mục tiêu 1.000 hồ sơ (NFR-03), backend nạp dữ liệu của mọi sinh viên đang hoạt động bằng 8 truy vấn gộp (số truy vấn không phụ thuộc số người dùng), rồi lọc và chấm điểm trong bộ nhớ bằng một lõi Java thuần (mục 5.3).

**Mã giả.** Hình 4.3 là thuật toán tạo gợi ý cho $u$. Các điều kiện lịch rảnh và hình thức học đối xứng nên chỉ cần kiểm một lần cho cả hai chiều.

```
Thuật toán GOI_Y(u, k)
Vào : người dùng u, số gợi ý k
Ra  : danh sách hai chiều L2, danh sách một chiều L1
1   C <- các sinh viên ACTIVE khác u (đã nạp sẵn kỹ năng, lịch, hình thức, Reputation)
2   L2 <- rỗng ; L1 <- rỗng
3   với mỗi v trong C:
4       nếu SkillFit(u, v) = 0: bỏ qua v                       // lọc cứng: kỹ năng
5       nếu Lich(u) ≠ rỗng và Lich(v) ≠ rỗng
            và Lich(u) ∩ Lich(v) = rỗng: bỏ qua v              // lọc cứng: lịch rảnh
6       nếu {Mode(u), Mode(v)} = {ONLINE, OFFLINE}: bỏ qua v   // lọc cứng: hình thức
7       d <- D(u, v)
8       nếu SkillFit(v, u) > 0:
9           thêm (v, sqrt(d * D(v, u))) vào L2                 // ghép hai chiều
10      ngược lại:
11          thêm (v, d) vào L1                                 // mentoring một chiều
12  trả về k phần tử điểm cao nhất của L2 và của L1
```

*Hình 4.3: Mã giả thuật toán tạo gợi ý*

**Độ phức tạp.** Gọi $N$ là số người dùng, $s$ là số kỹ năng tối đa mỗi người khai báo (dữ liệu giả lập: tối đa 5 kỹ năng dạy, 3 kỹ năng muốn học). Tập cặp kỹ năng liên quan nạp vào bảng băm nên $Sim(s,t)$ tra trong $O(1)$; lịch 21 khung biểu diễn bằng mặt nạ 21 bit nên phép giao lịch cũng $O(1)$. Mỗi ứng viên tốn $O(s^2)$ để tính $SkillFit$ hai chiều, nên một lần gợi ý tốn $O(Ns^2)$ cho lọc và chấm điểm, cộng $O(N\log k)$ để chọn $k$ phần tử lớn nhất bằng hàng đợi ưu tiên. Với $N = 1000$ và $s \leq 5$, số phép tra $Sim$ cỡ vài chục nghìn, phù hợp mục tiêu ≤ 2 giây; thời gian đo thực tế ở mục 6.3.

**Trường hợp biên:**

- $W_u$ rỗng: không có gợi ý, giao diện hướng người dùng sang khai báo kỹ năng. $W_v$ rỗng thì $SkillFit(v,u) = 0$, nên $v$ chỉ có thể là gợi ý một chiều.
- Một bên chưa khai báo lịch rảnh hoặc hình thức học: không bị loại, thành phần tương ứng nhận 0.5. Khi cả hai đã khai lịch, mẫu số $\min(|A_u|,|A_v|)$ luôn lớn hơn 0.
- Hai ứng viên bằng điểm (chênh dưới 10⁻⁹, để bỏ qua sai số số thực): xếp theo mã người dùng tăng dần để kết quả ổn định và tái lập được.
- Kỹ năng bị ẩn vẫn dùng trong matching: ẩn nghĩa là ngừng cho chọn mới, người đã khai kỹ năng đó vẫn được gợi ý như cũ.
- Lời giải thích trên giao diện dùng đúng cặp kỹ năng mà LevelFit đã chọn, nên lý do hiển thị luôn khớp với điểm.

**Lý do chọn mẫu số của ScheduleFit.** ScheduleFit chia số khung trùng cho min(|A_u|, |A_v|), tức đo tỷ lệ lịch của bên bận hơn được bên kia phủ (hệ số overlap). Muốn hẹn được buổi học thì chỉ cần lịch của bên bận hơn khớp, nên người khai nhiều buổi rảnh không bị phạt; chia cho hợp hai lịch (Jaccard) sẽ phạt người rảnh nhiều và khuyến khích khai ít đi. Nhược điểm là người khai rất ít khung được lợi: khai 1 khung và trùng 1 khung thì ScheduleFit = 1.0. Vì vậy phân tích độ nhạy so ba công thức (chia cho min, Jaccard, và số khung trùng có trần min(|A_u ∩ A_v|, 3) / 3) và báo cáo riêng nhóm người khai ≤ 3 khung (mục 6.3, Bảng 6.10).

**Quy tắc gán nhãn cho thực nghiệm.** Thực nghiệm cần "đáp án đúng" cho từng cặp u học từ v. Nhãn gán bằng quy tắc nghiệp vụ theo thứ tự thác nước (Bảng 4.5): xét lần lượt từng bước, cặp dừng ở bước đầu tiên thỏa điều kiện, nên mỗi cặp nhận đúng một nhãn. Quy tắc không dùng điểm D hay MutualScore. Nhãn chỉ xét chiều u học từ v, không xét v có học được từ u không, nên không đánh giá được lợi ích hai chiều (mục 7.2).

*Bảng 4.5: Quy tắc gán nhãn theo thứ tự thác nước*

| Bước | Điều kiện (tính trên giá trị thật) | Kết quả |
| --- | --- | --- |
| 1 | *v* là chính *u*, hoặc tài khoản chưa xác thực / bị khóa; hoặc không có kỹ năng trùng hay liên quan (*Sim* = 0); hoặc cả hai đã khai lịch nhưng lịch thật không trùng khung nào; hoặc cả hai đã khai hình thức học và xung đột hoàn toàn | Loại: không có nhãn, không vào tập lý tưởng |
| 2 | Có ít nhất một kỹ năng *s* ∈ *W<sub>u</sub>* mà *v* dạy đúng kỹ năng đó (*Sim* = 1.0) với trình độ thật đạt mục tiêu của *u* (mục tiêu bỏ trống không tính là đạt); cả hai đã khai lịch và lịch thật trùng ít nhất 2 khung; hình thức học tương thích hoàn toàn (*ModeFit* = 1.0) | Nhãn 2 – phù hợp cao |
| 3 | Không có kỹ năng trùng chính xác, và **mọi** cặp kỹ năng liên quan (*Sim* = 0.5) đều có trình độ thật thấp hơn mục tiêu từ 2 bậc trở lên | Nhãn 0 – không phù hợp |
| 4 | Mọi cặp hợp lệ còn lại | Nhãn 1 – phù hợp một phần |

Nhãn 2 chỉ cần một kỹ năng đạt mục tiêu: nếu đòi mọi kỹ năng khớp đều đạt thì người dạy Java (đạt) cộng MySQL (thiếu 1 bậc) chỉ được nhãn 1, thấp hơn người chỉ dạy Java, dù dạy được nhiều hơn. Ứng viên tốt bị thuật toán lọc nhầm vì nhiễu vẫn nằm trong tập lý tưởng dùng tính IDCG@5, nên vẫn làm giảm NDCG@5.

**Giá trị thật và giá trị tự khai.** Mỗi người dùng giả lập có hai lớp dữ liệu: giá trị thật (trình độ, lịch rảnh) và giá trị tự khai (những gì người đó nhập vào hệ thống). Nhãn tính trên giá trị thật, còn P, B0, B1 chỉ thấy giá trị tự khai, sinh bằng cách thêm nhiễu vào trình độ và lịch theo ba mức (Bảng 6.4). Điều này giống thực tế: trình độ và lịch rảnh do người dùng tự khai, không được xác minh.

**P có "thắng sẵn" theo thiết kế không?** Có. Quy tắc nhãn không dùng điểm D, nhưng mỗi điều kiện của nó ứng với một thành phần của D: kỹ năng trùng chính xác ứng với SkillFit; trình độ thật so với mục tiêu ứng với LevelFit, xét ở cả nhãn 2 và nhãn 0; số khung lịch trùng ứng với ScheduleFit; hình thức học tương thích hoàn toàn chính là ModeFit = 1.0. Các điều kiện loại giống điều kiện của lọc cứng, chỉ khác là tính trên giá trị thật. Chỉ Reputation không có trong nhãn. B1 chỉ dùng SkillFit, nên P gần như chắc chắn khớp nhãn hơn B1; thêm nhiễu không đổi được điều đó, vì dùng một tín hiệu có nhiễu nhưng liên quan tới nhãn gần như luôn tốt hơn bỏ qua nó. Cùng một người thiết kế cả quy tắc nhãn lẫn công thức P; chỉ nguồn đánh giá do người khác tạo (ví dụ sinh viên thật chấm kết quả) mới kiểm chứng được quy tắc đó, và đề tài không có nguồn như vậy. Các biện pháp sau không loại bỏ lợi thế này, chỉ giúp đo nó và giới hạn điều được kết luận:

- **Nhãn trên giá trị thật, thuật toán trên giá trị tự khai có nhiễu**, và **chạy thêm mức không nhiễu làm đối chứng**: khoảng cách giữa các mức cho thấy phần thắng nào chỉ do thiết kế.
- **Tách seed:** 2 seed để chọn cấu hình, 3 seed khác chỉ để báo cáo, để phân tích độ nhạy không biến thành chọn trọng số cho khớp nhãn.
- **Đổi trọng tâm câu hỏi:** RQ2 không hỏi "P có tốt hơn B1 không" mà hỏi mỗi tiêu chí giúp khớp nhãn bao nhiêu và phần đó còn lại bao nhiêu khi dữ liệu sai lệch, trả lời bằng mốc ngẫu nhiên R và thí nghiệm bỏ lần lượt từng thành phần ở nhiều mức nhiễu (mục 6.3, 6.4). Vì nhãn dựng từ chính các tiêu chí, câu trả lời đo độ bền của từng tiêu chí trước nhiễu, không đo tầm quan trọng của tiêu chí đó ngoài đời.

## 4.4. Thiết kế giao diện / API

**Quy ước API.** API theo kiểu REST, dữ liệu JSON, tiền tố /api; mọi request cần đăng nhập gửi Authorization: Bearer \<JWT\>. Các hành động đổi trạng thái dùng endpoint riêng (ví dụ POST /requests/{id}/accept) thay vì cho client gửi trạng thái mới, vì mỗi chuyển trạng thái có điều kiện và người được phép riêng. Lỗi trả về theo chuẩn Problem Details (RFC 9457): 400 dữ liệu sai, 401 chưa đăng nhập, 403 không có quyền, 404 không tìm thấy, 409 sai trạng thái, trùng dữ liệu hoặc bị một thao tác khác thay đổi cùng lúc (khóa lạc quan).

Bảng 4.6 liệt kê các API chính. Ký hiệu quyền: *Public* – không cần đăng nhập; *User* – đã đăng nhập; *Active* – sinh viên đã xác thực (quản trị viên không dùng các API này); *Participant* – người tham gia yêu cầu / phiên; *Admin* – quản trị viên.

*Bảng 4.6: Danh sách API chính*

| Phương thức | Đường dẫn | Quyền | Chức năng | Yêu cầu |
| --- | --- | --- | --- | --- |
| POST | /api/auth/register, /verify-email, /resend-verification, /login | Public | Đăng ký bằng email trường, xác thực, gửi lại mã, đăng nhập (trả access token) | FR-01 |
| GET, PUT | /api/me, /api/me/availability, /api/me/teach-skills, /api/me/learn-skills | User | Hồ sơ của mình (kể cả liên hệ riêng tư); thay cả danh sách lịch rảnh, kỹ năng dạy / muốn học | FR-02, FR-03 |
| GET | /api/skill-categories, /api/skills | User | Danh mục kỹ năng cho ô chọn | FR-03 |
| GET | /api/users/{id}, /api/users/{id}/reviews | Active | Hồ sơ công khai, không có liên hệ; điểm trung bình và các đánh giá nhận được | FR-02, FR-07 |
| GET | /api/users/search | Active | Tìm người dùng theo kỹ năng hoặc tên | FR-10 |
| GET | /api/matches?type=TWO_WAY, ?type=ONE_WAY | Active | Gợi ý hai chiều (xếp theo $MutualScore$), một chiều (xếp theo $D$) | FR-04 |
| POST, GET | /api/requests, /api/requests?box=sent\|received, /api/requests/{id} | Active / Participant | Tạo yêu cầu; hộp đi / đến; chi tiết. Không bao giờ trả số điện thoại, liên hệ | FR-05 |
| POST | /api/requests/{id}/accept, /reject, /cancel | Receiver / Sender | Chấp nhận, từ chối, hủy yêu cầu | FR-05 |
| GET, POST | /api/sessions, /api/sessions/{id}, /start, /complete, /cancel | Participant | Danh sách phiên; chi tiết kèm liên hệ bên kia và địa điểm/link; bắt đầu, hoàn thành / xác nhận, hủy | FR-06 |
| POST | /api/sessions/{id}/reviews, /api/sessions/{id}/reports | Participant | Đánh giá bên kia; gửi báo cáo sự cố | FR-07, FR-09 |
| GET, POST, PUT, DELETE | /api/admin/skills, /skill-categories, /skill-relations | Admin | Xem mọi kỹ năng (kể cả đã ẩn); thêm, sửa, ẩn / hiện kỹ năng; thêm, đổi tên nhóm; thêm, xóa cặp liên quan. Không có API xóa kỹ năng hay nhóm | FR-08 |
| GET, POST | /api/admin/reports, /api/admin/reports/{id}, /resolve | Admin | Hàng đợi báo cáo (không có liên hệ); chi tiết kèm liên hệ hai bên; chốt phiên kèm ghi chú | FR-09 |
| GET, POST | /api/admin/users, /api/admin/users/{id}/lock, /unlock | Admin | Danh sách tài khoản sinh viên (tìm, lọc, tối đa 50 dòng); khóa / mở khóa, trạng thái sau mở khóa do backend suy ra | FR-08 |

Mỗi kết quả gợi ý trả về điểm tổng, các điểm thành phần theo từng chiều, các cặp kỹ năng khớp (trùng hay liên quan) và các khung giờ trùng, để giao diện giải thích lý do phù hợp (NFR-09). Số thực làm tròn 3 chữ số; xếp hạng vẫn dùng điểm chưa làm tròn. Bảng 5.4 đối chiếu một kết quả thật của API với điểm tính tay.

**Giao diện.** Hệ thống có 13 màn hình. Sinh viên dùng S01 đăng ký / đăng nhập, S02 xác thực email, S03 hồ sơ của tôi (kèm lưới lịch rảnh 7 × 3), S04 kỹ năng của tôi, S05 gợi ý ghép cặp (hai tab hai chiều / một chiều), S06 hồ sơ người khác, S07 gửi yêu cầu, S08 hộp yêu cầu, S09 phiên của tôi và chi tiết phiên, S10 tìm kiếm; quản trị viên dùng A01 danh mục kỹ năng, A02 xử lý báo cáo sự cố, A03 quản lý tài khoản. Hình 4.4 là luồng điều hướng; người dùng mới được dẫn qua hồ sơ và kỹ năng trước, vì chưa có kỹ năng thì không có gợi ý.

![](../hinh/h4_3_dieu_huong_t7.png)

*Hình 4.4: Luồng điều hướng giữa các màn hình*

**Điều hướng theo vai trò.** Sau đăng nhập, giao diện đọc vai trò từ /api/me: quản trị viên vào thẳng A01 và có menu ba mục A01, A02, A03; sinh viên vào S03. Sinh viên mở đường dẫn quản trị thì bị chuyển về S03, quản trị viên mở trang sinh viên thì bị chuyển về A01. Việc chuyển trang chỉ để dễ dùng; quyền vẫn kiểm ở backend (mục 4.5).

## 4.5. Thiết kế bảo mật

- **Xác thực:** đăng ký bằng email trường (nhận diện bằng đuôi tên miền cấu hình sẵn); tài khoản chỉ hoạt động sau khi xác thực email. Đăng nhập trả JWT hạn 24 giờ; đăng xuất bằng cách xóa token phía client. Mật khẩu băm bằng BCrypt; mã xác thực email chỉ lưu bản băm, có hạn và dùng một lần.
- **Tài khoản bị khóa không dùng tiếp được token cũ:** JWT có hạn 24 giờ và không có refresh token, nên chỉ kiểm chữ ký là chưa đủ. Sau khi kiểm chữ ký và hạn, một bộ lọc (AccountStatusFilter) đọc lại trạng thái tài khoản trong CSDL ở mỗi request: tài khoản bị khóa nhận 403 ngay ở request kế tiếp, tài khoản không còn tồn tại nhận 401. Chi phí là một truy vấn theo khóa chính mỗi request. Test khóa qua API quản trị xác nhận token cũ của người bị khóa nhận 403 ngay ở request kế tiếp và đăng nhập lại cũng nhận 403 (TC432); mở khóa xong, token cũ chưa hết hạn dùng lại được vì token không chứa trạng thái tài khoản. Hạn chế còn lại: chưa thu hồi được từng token riêng lẻ.
- **Phân quyền ở backend:** mỗi API kiểm lần lượt đã đăng nhập, vai trò, rồi quyền sở hữu tài nguyên (ví dụ người gọi có phải người tham gia phiên không, Bảng 3.7). Bộ lọc trạng thái gắn thêm quyền ACTIVE_STUDENT cho sinh viên đã xác thực; cấu hình bảo mật đòi quyền này cho /api/matches, /api/users, /api/requests, /api/sessions và đòi vai trò ADMIN cho /api/admin. Luật chạy trước controller, nên quản trị viên hay tài khoản chưa xác thực nhận 403 kể cả khi gửi tham số sai.
- **Không dò được trạng thái tài khoản người khác:** /api/users/{id} trả cùng một lỗi 404 cho id không tồn tại, tài khoản chưa xác thực, bị khóa và tài khoản quản trị.
- **Bảo vệ thông tin riêng tư (NFR-02):** số điện thoại và liên hệ cá nhân chỉ trả ở ba chỗ: /api/me cho chính chủ; chi tiết phiên cho hai người tham gia; chi tiết một báo cáo sự cố cho quản trị viên khi tra cứu vi phạm. Địa điểm/link trả cho người gửi, cho người nhận khi yêu cầu đã được chấp nhận và trong chi tiết phiên; luật này nằm ở một hàm ánh xạ duy nhất, dùng chung cho tạo yêu cầu, hộp yêu cầu và chi tiết yêu cầu. Hồ sơ công khai và kết quả tìm kiếm dùng lớp dữ liệu trả về riêng, không chung với /api/me, nên thêm trường riêng tư vào /api/me không thể làm lộ trường đó.
- **Kiểm tra dữ liệu đầu vào:** backend kiểm dữ liệu và trả 400 khi sai; CHECK, UNIQUE, khóa ngoại trong CSDL là lớp chặn thứ hai. Số sao được nhận ở dạng số thập phân rồi kiểm là số nguyên 1–5, vì thư viện đọc JSON mặc định cắt 4.5 thành 4 mà không báo lỗi. Tìm theo tên dùng chuỗi đã escape \\, %, \_, nên gõ % không trả về toàn bộ người dùng.
- **Chống thao tác đồng thời:** bảng yêu cầu và phiên có cột version (khóa lạc quan): hai thao tác xung đột (hủy đúng lúc chấp nhận, hai người cùng bấm hoàn thành, hai quản trị viên cùng chốt một báo cáo) thì thao tác đến sau nhận 409 thay vì ghi đè. Gửi báo cáo sự cố cũng tăng version của phiên, vì ở mức cô lập READ COMMITTED, lệnh xác nhận hoàn thành chạy chồng không thấy báo cáo chưa commit. Bản ghi trùng gửi đúng một lúc (hai yêu cầu đang chờ cùng chiều, hai báo cáo mở, hai đánh giá của cùng một người cho cùng phiên) bị ràng buộc duy nhất của CSDL chặn, trả 409 chứ không phải 500. Tài khoản được cấu hình chỉ ghi các cột đã đổi, để lệnh khóa đúng lúc người đó lưu hồ sơ không bị ghi đè.
- **Quản lý khóa bí mật:** mật khẩu CSDL, khóa ký JWT và tài khoản SMTP không ghi trong mã nguồn. Khi phát triển, các giá trị này nằm trong file .env ở thư mục gốc (có trong .gitignore); .env.example liệt kê tên biến kèm giá trị mẫu; bản chạy thật đọc file .env.prod, cũng nằm ngoài git (mục 5.4). Khóa ký JWT là chuỗi ngẫu nhiên tối thiểu 256 bit, đủ cho HMAC-SHA256.

# CHƯƠNG 5. CÀI ĐẶT

## 5.1. Môi trường và công cụ phát triển

Bảng 5.1 liệt kê ngôn ngữ, framework và công cụ phát triển; phiên bản lấy từ file cấu hình của dự án.

*Bảng 5.1: Môi trường phát triển*

| Hạng mục | Công cụ / phiên bản |
| --- | --- |
| Ngôn ngữ backend | Java 21 |
| Framework backend | Spring Boot 4.1.1 (Spring Security, Spring Data JPA, Validation, Web MVC), quản lý bằng Maven |
| Xác thực | Spring Security 7, spring-boot-starter-security-oauth2-resource-server (ký và kiểm tra JWT HS256) |
| Gửi thư | spring-boot-starter-mail; khi phát triển dùng Mailpit v1.31.6 (Docker) để bắt thư, không gửi ra ngoài; bản chạy thật gửi qua SMTP của Gmail |
| Kiểm thử | JUnit 5, Spring Boot Test, MockMvc, Spring Security Test; CSDL kiểm thử riêng skillexchange_test |
| Cơ sở dữ liệu | PostgreSQL 17 chạy bằng Docker Compose; Flyway quản lý lược đồ |
| Triển khai | Heroku: một image Docker (trang React build bằng Node 24, backend build bằng JDK 21, chạy bằng JRE 21; Spring Boot trả cả trang React), một dyno Basic 512 MB; CSDL Heroku Postgres 17 |
| Bản đóng gói chạy trên máy | Docker Compose ghép PostgreSQL 17, image backend và image frontend phục vụ bằng Caddy 2; dùng để chạy thử cấu hình thật và làm phương án dự phòng |
| Frontend | React 19, TypeScript 6, Vite 8, React Router 8.5, oxlint; Tailwind CSS 4.3, shadcn/ui 4.23 (component trên Radix UI 1.8), icon lucide-react; font Be Vietnam Pro và Inter đóng gói qua @fontsource |
| Quản lý mã nguồn | Git |
| Công cụ phát triển | IntelliJ IDEA, Docker Desktop |
| Công cụ AI | Sử dụng AI agent |
| Hệ điều hành phát triển | Windows 11 |

Lõi matching và module thực nghiệm chỉ dùng thư viện chuẩn của Java: số ngẫu nhiên lấy từ java.util.Random theo seed; hàm phân phối chuẩn dùng cho p-value của kiểm định Wilcoxon tính bằng xấp xỉ hàm erf theo công thức 7.1.26 của [17], sai số dưới 1.5 × 10⁻⁷.

**Sử dụng AI agent.** Sinh viên làm phần chính: xác định yêu cầu, thiết kế, chốt các quyết định triển khai, kiểm thử trên trình duyệt, đọc kết quả thực nghiệm và rút ra kết luận. AI agent hỗ trợ: rà soát tài liệu tìm chỗ mâu thuẫn hoặc chưa rõ, viết một phần mã nguồn và test theo quyết định đã chốt, viết script kiểm tra, review mã nguồn so với tài liệu trong một phiên riêng chỉ đọc, và định dạng tài liệu. Mọi thay đổi do AI thực hiện đều phải qua test tự động và được sinh viên xem xét trước khi commit.

## 5.2. Tổ chức mã nguồn

Mã nguồn: https://github.com/world-ender1/skill-exchange

Dự án gồm hai thư mục chính: backend/ (Spring Boot) và frontend/ (React); docker-compose.yml ở thư mục gốc chạy PostgreSQL và Mailpit cho môi trường phát triển; Dockerfile.heroku, heroku.yml và heroku-start.sh đóng gói bản triển khai trên Heroku; docker-compose.prod.yml chạy bản đóng gói trên một máy (mục 5.4). Bảng 5.2 mô tả các thư mục và package.

*Bảng 5.2: Tổ chức mã nguồn*

| Thư mục / package | Vai trò |
| --- | --- |
| backend/.../auth, user, skill | Đăng ký, xác thực email, đăng nhập, bộ lọc trạng thái tài khoản và quyền Active; hồ sơ, lịch rảnh, kỹ năng, hồ sơ công khai, tìm kiếm; danh mục kỹ năng cho sinh viên chọn |
| backend/.../exchange, review, admin | Yêu cầu trao đổi, phiên, báo cáo sự cố; đánh giá; quản trị danh mục kỹ năng, xử lý báo cáo sự cố, khóa / mở khóa tài khoản |
| backend/.../matching | **Lõi** Java thuần (lọc cứng, các thành phần điểm, Reputation, phân loại, xếp hạng) và **vỏ** nối với Spring |
| backend/.../evaluation | Module thực nghiệm Java thuần, chạy ngoài Spring |
| backend/.../common, db/migration | Cấu hình bảo mật, xử lý lỗi Problem Details, bean Clock; V1\_\_init.sql (lược đồ), V2\_\_seed_skills.sql (danh mục kỹ năng ban đầu) |
| frontend/src | 13 màn hình S01–S10, A01–A03; gọi API, lưu token, chặn trang theo vai trò; component shadcn/ui; luật hiển thị viết thành hàm thuần (\*View.ts) |
| thuc_nghiem/ket_qua/, docs/ket_qua.md | Kết quả thực nghiệm thô và file tổng hợp |

Mỗi package backend chia tầng Controller → Service → Repository → Entity; Controller chỉ nhận và trả DTO. Bảng 5.3 ghi link commit của từng tuần để đối chiếu báo cáo với mã nguồn.

*Bảng 5.3: Commit theo tuần*

| Tuần | Nội dung chính | Link |
| --- | --- | --- |
| 1 | Phân tích yêu cầu, đặc tả thuật toán | https://github.com/world-ender1/skill-exchange/commit/cba39fc |
| 2 | Thiết kế CSDL, API, kiểm thử lược đồ | https://github.com/world-ender1/skill-exchange/compare/cba39fc...b66349b |
| 3 | Đăng ký, xác thực email, đăng nhập JWT, hồ sơ, kỹ năng, giao diện S01–S04 | https://github.com/world-ender1/skill-exchange/compare/b66349b...7ff6730 |
| 4 | Lõi matching và unit test, API gợi ý, hồ sơ công khai, tìm kiếm, giao diện S05, S06, S10 | https://github.com/world-ender1/skill-exchange/compare/7ff6730...3afe4a8 |
| 5 | Module thực nghiệm và kết quả thực nghiệm; quản trị danh mục kỹ năng A01 | https://github.com/world-ender1/skill-exchange/compare/3afe4a8...618c6e7 |
| 6 | Giao diện Tailwind CSS + shadcn/ui; yêu cầu trao đổi, phiên, báo cáo sự cố (S07–S09) | https://github.com/world-ender1/skill-exchange/compare/baa1831...afe2f99 |
| 7 | Đánh giá sau phiên; quản trị viên xử lý báo cáo sự cố, khóa / mở khóa tài khoản; giao diện S06, S09, A02, A03 | https://github.com/world-ender1/skill-exchange/compare/955e9f1...872ea75 |
| 8 | Kiểm thử phân quyền, riêng tư và kịch bản xuyên chức năng; đo NFR-03 qua HTTP; đóng gói Docker; sửa giao diện | https://github.com/world-ender1/skill-exchange/compare/09913ee...f890a35 |
| 9 | Dựng lại hệ thống từ mã nguồn; dữ liệu và kịch bản demo; đóng gói và triển khai lên Heroku; kiểm thử trên bản triển khai; sửa giao diện | https://github.com/world-ender1/skill-exchange/compare/76c935f...5997a74 |

Phiên bản code dùng để chạy thực nghiệm được gắn tag v1.0-thuc-nghiem: https://github.com/world-ender1/skill-exchange/tree/v1.0-thuc-nghiem

## 5.3. Cài đặt các chức năng chính

Ảnh màn hình trong mục này chụp khi chạy thật với tài khoản demo; họ tên, email, số điện thoại đều là dữ liệu giả.

**Tài khoản, hồ sơ, kỹ năng (FR-01 – FR-03).** Email được so khớp với danh sách đuôi email trường trong cấu hình. Hệ thống sinh mã xác thực ngẫu nhiên 32 byte, chỉ lưu bản băm SHA-256, và gửi link sau khi transaction commit để không gửi thư cho tài khoản bị rollback. Link hạn 24 giờ, dùng một lần; gửi lại luôn trả cùng một kết quả để không lộ email nào đã đăng ký. Mọi mốc thời gian (hạn link, JWT, yêu cầu, phiên, báo cáo, đánh giá) lấy từ một bean Clock dùng chung, nên test tua được đồng hồ giả thay vì chờ. Lịch rảnh và hai danh sách kỹ năng dùng PUT thay cả danh sách trong một transaction. Id người dùng luôn lấy từ token, không nhận từ request, nên mỗi người chỉ sửa được dữ liệu của mình.

**Lõi matching tách khỏi CSDL (FR-04).** Package matching chia hai phần (Hình 5.1). Lõi gồm các lớp Java thuần: HardFilter (5 điều kiện lọc cứng), ScoreCalculator (các thành phần điểm và D), ReputationCalculator, RankingComparator (xếp hạng) và MatchingEngine ghép các bước trên. Lõi nhận hồ sơ đã dựng sẵn trong bộ nhớ, không gọi CSDL và không dùng Spring. Vỏ (MatchingService, MatchingDataRepository) nạp dữ liệu, dựng hồ sơ, gọi lõi, rồi đổi kết quả sang JSON. Tách như vậy vì hai lý do: 104 unit test của lõi chạy dưới 1 giây mà không cần CSDL, nên chạy lại được sau mỗi lần sửa code; và module thực nghiệm gọi đúng lõi này, nên kết quả thực nghiệm đo đúng thuật toán đang chạy trong hệ thống (NFR-05).

```
                     ┌──────────────── VỎ (Spring, có CSDL) ───────────────┐
 GET /api/matches →  │ MatchingController → MatchingService                │
                     │   nạp dữ liệu thô (8 truy vấn gộp, JdbcTemplate)    │
                     │   dựng hồ sơ MatchProfile, đổi kết quả sang JSON    │
                     └──────────────────────────┬───────────────────────────┘
                                                ▼
                     ┌──────────────── LÕI (Java thuần) ────────────────────┐
                     │ MatchingEngine                                       │
                     │   ├─ HardFilter            loại ứng viên vi phạm     │
                     │   ├─ ScoreCalculator       SkillFit, LevelFit, ...   │
                     │   ├─ ReputationCalculator                            │
                     │   └─ RankingComparator     xếp hạng                  │
                     └──────────────────────────────────────────────────────┘
                                                ▲
                          module evaluation dựng hồ sơ giả lập, gọi đúng lõi này
```

*Hình 5.1: Lõi matching và lớp vỏ nối với Spring*

Kể cả câu đọc tài khoản ở bộ lọc bảo mật, mỗi lần gọi GET /api/matches chạy 9 câu SQL, không đổi khi số ứng viên tăng từ 20 lên 40 (TC157), tức không có truy vấn lặp theo từng ứng viên. Bộ trọng số nằm ở một chỗ (MatchingWeights); hàm khởi tạo kiểm từng trọng số thuộc [0, 1] và tổng bằng 1, để thực nghiệm truyền bộ trọng số khác mà D không ra ngoài [0, 1].

Bảng 5.4 so điểm tính tay của cặp An–Bình (dữ liệu demo) với kết quả API. An muốn học Java (mục tiêu 3) và Tiếng Anh (không đặt mục tiêu), dạy Python (4), rảnh tối T2, T4, T6, học trực tuyến. Bình muốn học Python (mục tiêu 2), dạy Kotlin (2) và Tiếng Anh (3), rảnh tối T4, T6, sáng T7, sáng CN, học cách nào cũng được. Kotlin và Java là cặp liên quan (Sim = 0.5). Cả hai chưa có lịch sử nên Reputation = 0.5.

*Bảng 5.4: Điểm tính tay và kết quả hệ thống cho cặp An–Bình*

| Thành phần | An học từ Bình: tính tay | API | Bình học từ An: tính tay | API |
| --- | --- | --- | --- | --- |
| SkillFit | Java ← Kotlin 0.5, Tiếng Anh ← Tiếng Anh 1.0; trung bình 0.75 | 0.75 | Python ← Python 1.0 | 1.0 |
| LevelFit | Kotlin mức 2 thấp hơn mục tiêu 3 một bậc → 0.5; Tiếng Anh không đặt mục tiêu → 0.5 | 0.5 | Python mức 4 đạt mục tiêu 2 → 1.0 | 1.0 |
| ScheduleFit | Trùng tối T4, tối T6: 2 / min(3, 4) | 0.667 | Như chiều kia | 0.667 |
| ModeFit | Trực tuyến và "cách nào cũng được" → 1.0 | 1.0 | 1.0 | 1.0 |
| Reputation | Chưa có lịch sử → 0.5 | 0.5 | 0.5 | 0.5 |
| D | 0.55 × 0.75 + 0.20 × 0.5 + 0.15 × 2/3 + 0.05 × 1 + 0.05 × 0.5 = 0.6875 | 0.688 | 0.55 + 0.20 + 0.15 × 2/3 + 0.05 + 0.05 × 0.5 = 0.925 | 0.925 |
| MutualScore | √(0.6875 × 0.925) = 0.79746 | **0.797** | | |

API làm tròn 0.6875 thành 0.688 (làm tròn nửa lên); giao diện hiển thị mức phù hợp 79.7% (Hình 5.2). Ví dụ D = 0.94 ở Bảng 4.4 cũng được kiểm bằng unit test (TC135): code tính ra 0.9400000000000001, khớp khi so với dung sai 10⁻⁹. S05 chỉ hiển thị điểm và lý do do API trả về, không tự tính lại (NFR-09); nút "Xem chi tiết điểm" mở bảng 5 thành phần của từng chiều.

![](../hinh/h5_6_s05_t6.png)

*Hình 5.2: Màn hình S05 – Gợi ý ghép cặp, chi tiết điểm của Bình (khớp Bảng 5.4)*

**Tìm kiếm (FR-10)** theo tên và / hoặc theo kỹ năng người đó dạy; kết quả chỉ gồm sinh viên đang hoạt động, tối đa 20 người, kỹ năng của cả 20 người nạp bằng một truy vấn.

**Module thực nghiệm (FR-11).** Package evaluation là Java thuần như lõi matching: không dùng Spring, không đọc hay ghi CSDL, chạy bằng lệnh java ngoài ứng dụng web (Phụ lục). Hình 5.3 là luồng chạy của một bộ dữ liệu.

```
seed, N, mức nhiễu
   │
   ▼
SyntheticDataGenerator
   │  mỗi người: giá trị thật (trình độ, lịch) + giá trị tự khai có nhiễu
   │
   ├── giá trị thật ──────► GroundTruthLabeler ──► nhãn 0/1/2 của từng cặp,
   │                                               tập lý tưởng của từng người
   │
   └── giá trị tự khai ───► Rankers ──► danh sách của B0, B1, R, P và các biến thể
                              ├─ MatchingEngine (lõi matching, không sửa)
                              └─ Rescorer (tính lại ScheduleFit: Jaccard, trần 3)
nhãn + danh sách ──► RankingMetrics, MetricSummary   Precision@5, NDCG@5, Coverage
                 ──► PairedStatistics                bootstrap, Wilcoxon
                 ──► ResultWriter                    thuc_nghiem/ket_qua/<ngày>_<tên>/
```

*Hình 5.3: Luồng chạy của module thực nghiệm*

- **Đo đúng thuật toán của hệ thống, không sửa lõi.** B1 là lõi với bộ trọng số (1, 0, 0, 0, 0), nên *D* = *SkillFit* và tập ứng viên trùng với P. B0 như B1 nhưng không nạp cặp kỹ năng liên quan nào. R xáo ngẫu nhiên tập ứng viên của B1 theo seed. Hai công thức ScheduleFit khác được tính lại từ các thành phần điểm do lõi trả về.
- **Tái lập theo seed (NFR-06).** Dữ liệu thật, nhiễu và mốc R dùng ba luồng số ngẫu nhiên riêng, nên cùng seed thì dữ liệu thật giống hệt nhau ở mọi mức nhiễu. Bộ sinh chỉ rút số ngẫu nhiên khi duyệt List, không duyệt Set, vì thứ tự duyệt của Set đổi giữa các lần khởi động JVM.
- **Không chọn sau khi xem kết quả.** Cấu hình chọn trên seed 1–2 được ghi và commit **trước** khi chạy seed báo cáo 3–5. Giai đoạn báo cáo dừng nếu backend/ có thay đổi chưa commit, để mọi con số truy được về một commit; mỗi lượt chạy ghi vào một thư mục mới, không ghi đè.

**Yêu cầu trao đổi, phiên và báo cáo sự cố (FR-05, FR-06, FR-09).** Mỗi thao tác đổi trạng thái kiểm người gọi, vai trò, trạng thái và thời điểm ở service, theo bảng trạng thái × hành động chốt trước khi code. Lệnh chấp nhận đổi trạng thái yêu cầu và tạo phiên trong một transaction: tạo phiên lỗi thì đổi trạng thái cũng bị hoàn tác. Hộp yêu cầu, danh sách phiên và hàng đợi báo cáo đọc bằng một câu truy vấn kéo sẵn tên người và tên kỹ năng, không N+1. Vì chạy song song nhiều lần không bảo đảm lần nào cũng tranh chấp thật, khóa lạc quan có thêm test dùng một kết nối JDBC riêng giữ khóa cho tới khi lệnh của ứng dụng phải chờ, rồi mới commit: lệnh của ứng dụng phải nhận 409.

Trên giao diện, S07 gợi ý thời điểm bằng chip khung trùng: bấm "Tối T3" thì điền thứ Ba gần nhất mà 19:00 còn ở tương lai. S08 ghi "Hiện sau khi bạn chấp nhận" thay cho địa điểm/link ở yêu cầu đang chờ phía người nhận. S09 có thanh tiến trình 4 bước; nút "Bắt đầu" bị khóa tới 15 phút trước giờ hẹn và tự mở khi tới giờ (Hình 5.4). Gặp 409 (ví dụ bên kia vừa hủy), giao diện hiện câu lỗi của backend rồi tải lại.

![](../hinh/h5_14_s09.png)

*Hình 5.4: Màn hình S09 – Chi tiết phiên hẹn sau 1 ngày: nút "Bắt đầu" bị khóa, có liên hệ của bên kia*

**Đánh giá (FR-07).** Bản ghi đánh giá chỉ ghi lúc tạo, không bao giờ cập nhật. Số sao nhận ở dạng số thập phân và một ràng buộc viết riêng kiểm giá trị là số nguyên 1–5: 4.0 được nhận là 4, còn 4.5 bị từ chối. Chi tiết phiên (để ẩn nút "Đánh giá") và lệnh gửi đánh giá (để chặn lần hai) dùng chung một hàm kiểm "người này đã đánh giá phiên chưa". Điểm trung bình ở S06 làm tròn bằng cùng hàm với API gợi ý, nên S06 và thẻ gợi ý ở S05 luôn ra cùng một số (TC415). Trên S09, năm ngôi sao là một nhóm nút radio dùng được bằng phím mũi tên; ở S06, tên người viết đánh giá không có link vì người viết có thể đã bị khóa (Hình 5.5).

![](../hinh/h5_17_s06_danh_gia.png)

*Hình 5.5: Màn hình S06 – Hồ sơ công khai có điểm trung bình và đánh giá nhận được*

**Quản trị (FR-08, FR-09).** Ở A01, tên kỹ năng kiểm trùng không phân biệt hoa thường; cặp liên quan lưu đúng một dòng với mã nhỏ trước, API nhận hai mã theo thứ tự bất kỳ. Ở A02 (Hình 5.6), service đổi phiên và ghi kết luận vào báo cáo trong cùng một giao dịch; trang chi tiết đặt thẻ "Chốt phiên" ở cuối để quản trị viên đọc lý do và phiên trước; hai tab cùng chốt thì tab sau hiện lỗi 409 rồi tự tải lại. Ở A03 (Hình 5.7), hai API khóa và mở khóa không đọc dữ liệu gửi kèm; trạng thái sau mở khóa do backend suy ra và hộp thoại báo trước trạng thái đó.

![](../hinh/h5_18_a02.png)

*Hình 5.6: Màn hình A02 – Chi tiết báo cáo sự cố: lý do, phiên kèm liên hệ hai bên, hai nút chốt phiên*

![](../hinh/h5_19_a03_360.png)

*Hình 5.7: A03 trên màn hình rộng 360 px – danh sách tài khoản dạng thẻ, hộp thoại xác nhận khóa*

**Giao diện chung.** Các màn hình dùng component shadcn/ui; mọi cặp chữ/nền đạt tương phản tối thiểu 4.5:1 (WCAG AA); dưới 768 px menu chuyển thành thanh trên cùng, chế độ tối theo cài đặt của hệ điều hành. Luật hiển thị (nút nào hiện theo trạng thái, mốc mở nút "Bắt đầu", trạng thái sau mở khóa) viết thành hàm thuần để kiểm bằng Node mà không cần trình duyệt; quyền vẫn do backend kiểm. Ô chọn kỹ năng (S04) và nút "Đổi tên nhóm" (A01) có tên riêng cho trình đọc màn hình; Back/Forward đưa về đúng tab của hộp yêu cầu; tên kỹ năng dài được xuống dòng.

## 5.4. Triển khai

Bản triển khai chạy trên Heroku, địa chỉ https://skill-exchange-app-0923e9022afc.herokuapp.com, gồm một dyno web loại Basic (512 MB, luôn bật) và một CSDL Heroku Postgres 17 (gói Essential-0, 1 GB). Chọn Heroku vì tài khoản dùng được ngay và không phải tự quản máy chủ (bộ nhớ swap, SSH, tường lửa, chứng chỉ). Dyno loại rẻ hơn tự ngủ sau 30 phút không có request, lần mở sau phải chờ Spring Boot khởi động lại, nên không dùng.

- **Đóng gói:** một image Docker build trên máy của Heroku mỗi lần đẩy mã lên (git push). Image dựng qua ba bước: build trang React bằng Node 24; build backend bằng JDK 21, kèm trang React vừa build; chạy bằng JRE 21 dưới tài khoản thường.
- **Trả trang:** Spring Boot trả cả trang React, không cần máy chủ web riêng. Đường dẫn ứng với một file đã build thì trả file đó. Đường dẫn khác không bắt đầu bằng /api thì trả trang chính của ứng dụng, nên bấm F5 ở một trang con không ra lỗi 404. Đường dẫn /api không có API vẫn trả lỗi 404 dạng Problem Details.
- **HTTPS:** Heroku cấp chứng chỉ cho địa chỉ của app. Request đi qua bộ định tuyến của Heroku; request đến bằng http được backend chuyển sang https, theo header X-Forwarded-Proto mà bộ định tuyến gửi kèm.
- **Khởi động:** một script tách địa chỉ CSDL Heroku cấp (DATABASE_URL) thành cấu hình kết nối của Spring, bắt buộc SSL, rồi chạy backend ở cổng Heroku chỉ định (PORT). Heap giới hạn 300 MB cho vừa dyno 512 MB. Lần chạy đầu, Flyway tạo bảng và danh mục kỹ năng, tài khoản quản trị được tạo theo biến môi trường.
- **CSDL:** nhận kết nối từ Internet, nhưng chỉ khi đúng mật khẩu do Heroku sinh và có mã hóa TLS. Mạng của máy phát triển không tới được CSDL, nên lệnh SQL (ví dụ nạp dữ liệu demo) chạy trong một dyno tạm dựng từ chính image của app; image có kèm psql. Cách này cũng giữ mật khẩu CSDL ở lại trên Heroku.

Bản đóng gói chạy trên một máy gồm ba container ghép bằng Docker Compose: PostgreSQL 17 (chỉ mở trong mạng nội bộ của Compose), backend (giới hạn 512 MB, cổng 8080 chỉ mở nội bộ) và Caddy (trả trang React, chuyển /api sang backend, nén phản hồi). Bản này dùng để chạy thử cấu hình thật, kể cả gửi thư qua Gmail, và làm phương án dự phòng khi Heroku không mở được.

Cấu hình đọc từ biến môi trường (Bảng 5.5): bản phát triển đọc .env, bản đóng gói trên máy đọc .env.prod (mẫu chung ở .env.example), bản trên Heroku đặt bằng biến cấu hình của Heroku. Biến không đặt thì giữ giá trị mặc định của môi trường phát triển. Báo cáo không ghi giá trị thật. Hướng dẫn chạy ở Phụ lục.

*Bảng 5.5: Biến môi trường*

| Biến | Ý nghĩa |
| --- | --- |
| POSTGRES_DB, POSTGRES_USER, POSTGRES_PASSWORD, POSTGRES_PORT | Kết nối PostgreSQL (máy phát triển, bản trên máy) |
| DATABASE_URL, PORT | Địa chỉ CSDL và cổng chạy backend; Heroku tự đặt |
| JWT_SECRET | Khóa ký JWT, tối thiểu 32 byte |
| MAIL_HOST, MAIL_PORT, MAIL_USERNAME, MAIL_PASSWORD | Máy chủ gửi thư (khi phát triển: Mailpit) |
| FRONTEND_URL | Địa chỉ frontend dùng trong link xác thực |
| SITE_ADDRESS | Địa chỉ Caddy phục vụ (bản trên máy) |
| ADMIN_EMAIL, ADMIN_PASSWORD | Tài khoản quản trị tạo lúc khởi động lần đầu; thiếu hoặc sai thì ứng dụng dừng |
| MAIL_SMTP_AUTH, MAIL_SMTP_STARTTLS, MAIL_FROM | Đăng nhập, mã hóa SMTP, địa chỉ người gửi |
| ALLOWED_EMAIL_DOMAINS | Đuôi email trường được đăng ký |

# CHƯƠNG 6. KIỂM THỬ VÀ ĐÁNH GIÁ

## 6.1. Kế hoạch kiểm thử

Kiểm thử làm cùng lúc với từng phần, không dồn về cuối. Trước khi code mỗi phần, các ca kiểm thử được viết trước từ tài liệu; chỗ nào tài liệu chưa quy định rõ thì chốt vào tài liệu rồi mới viết ca. Kiểm thử gồm các mức sau:

- **Lược đồ CSDL:** chạy script tạo lược đồ trên một CSDL PostgreSQL 17 tạm, rồi chạy 94 câu lệnh kiểm thử, mỗi câu tự ghi đạt / không đạt: dữ liệu hợp lệ phải được nhận (29 ca), dữ liệu sai phải bị chặn (59 ca), truy vấn tính các đại lượng của công thức phải ra đúng giá trị tính tay (6 ca). Mỗi ràng buộc CHECK, UNIQUE có ít nhất một câu vi phạm.
- **Unit test lõi matching và module thực nghiệm:** JUnit thuần, không cần CSDL. Số thực so bằng dung sai 10⁻⁹; số mong đợi viết bằng biểu thức lấy từ ví dụ tính tay (ví dụ *z* của kiểm định Wilcoxon viết 2.5 / √13.75), không chép số đã làm tròn. Thêm kiểm thử thuộc tính: chạy matching cho 50 hồ sơ ngẫu nhiên (TC141) và gán nhãn 40 000 cặp ngẫu nhiên rồi so với một bản cài đặt viết riêng trong test (TC223).
- **Test tích hợp API:** gọi API thật bằng MockMvc trên CSDL kiểm thử riêng; thư và đồng hồ được giả lập. Các phần có máy trạng thái viết theo TDD: test chạy đỏ đúng lý do, đọc lại từng ô của bảng trạng thái × hành động, rồi mới code. Thao tác đồng thời được kiểm bằng tranh chấp chắc chắn xảy ra (kết nối JDBC riêng giữ khóa), không chỉ chạy song song nhiều lần.
- **Giao diện:** luật hiển thị viết thành hàm thuần, kiểm bằng Node; các luồng chính kiểm trên trình duyệt Chrome do script điều khiển, gồm màn hình rộng 360 px, chế độ tối, đo tương phản bằng màu thật trình duyệt vẽ, và luồng hai tài khoản.
- **Kiểm tra chất lượng bộ test:** cố ý làm hỏng code (đột biến) rồi xác nhận có test đỏ; mỗi lượt có một lần đối chứng không sửa gì phải ra 0 test đỏ. Thêm hai lượt đối chiếu: code với từng quyết định triển khai, và mọi số trong file tổng hợp kết quả thực nghiệm với dữ liệu thô bằng script.
- **Phân quyền, riêng tư và tích hợp toàn hệ thống:** một test gọi mọi API (45) với 6 loại người gọi (khách, chưa xác thực email, bị khóa, chủ sở hữu, sinh viên khác, quản trị viên) và so mã trả về với bảng phân quyền theo từng API, lập từ ma trận ở Bảng 3.7. Test này còn đọc danh sách API của chính ứng dụng, nên một API mới mà quên khai quyền sẽ làm test đỏ. Một test khác đọc mọi API dưới góc nhìn của từng người, tìm số điện thoại, liên hệ và địa điểm/link của người khác trong phản hồi. Bốn kịch bản đi qua nhiều chức năng liền nhau, từ đăng ký tới đánh giá, khóa tài khoản và chốt phiên.
- **Hiệu năng qua HTTP:** đo API gợi ý với 1.000 hồ sơ trong CSDL (NFR-03, mục 6.3).
- **Bản triển khai:** sau lần triển khai đầu lên Heroku, kiểm nhanh trên địa chỉ thật: đăng ký bằng email trường thật và bấm link trong thư; dữ liệu còn sau khi tải lại trang; luồng hai tài khoản từ yêu cầu tới phiên; các trang quản trị; chứng chỉ HTTPS và chuyển hướng từ http; CSDL từ chối kết nối sai mật khẩu hoặc không mã hóa; so sánh tên kỹ năng không phân biệt hoa thường với chữ có dấu. Giao diện (NFR-08) kiểm trên Chrome đủ 13 màn hình ở hai độ rộng 360 px và 1280 px, chế độ sáng và tối; trên Edge và Firefox kiểm 13 màn hình ở tổ hợp dễ lỗi nhất là 360 px, chế độ tối. Màn hẹp giả lập bằng chế độ thiết bị của công cụ phát triển trong trình duyệt. Mỗi ô phải không có lỗi ở Console, không cuộn ngang, đọc được và làm được thao tác chính; mã lỗi HTTP mà chính thao tác của ô cố ý gây ra (mở link xác thực sai nhận 400) không tính là lỗi. Đo thêm thời gian tải trang đầu và việc nén file.
- **Dựng lại từ mã nguồn (NFR-07):** lấy mã mới từ GitHub vào một thư mục trống, chạy đúng từng lệnh ở Phụ lục cho tới khi đăng ký, nhận gợi ý và chạy hết bộ test; lần triển khai đầu lên Heroku cũng làm từ một bản lấy mới như vậy. Dữ liệu demo được kiểm trên một CSDL tạm: nạp, nạp lại, nạp một bản cố ý sai, rồi so gợi ý của tài khoản demo với điểm tính trước.
- **Kiểm thử cuối:** trước khi nộp, chạy lại toàn bộ test backend, build và lint frontend, kiểm thử lược đồ; đọc lại mọi thay đổi mã nguồn của tuần cuối để chắc không test cũ nào bị sửa và lõi matching không đổi.

**Công cụ:** JUnit Jupiter và bộ Spring Boot Test khai báo trong file cấu hình Maven (MockMvc, Spring Security Test); script SQL chạy bằng công cụ dòng lệnh của PostgreSQL; Node 24 cho luật hiển thị của giao diện; công cụ dòng lệnh của Heroku, curl và openssl cho bản triển khai.

## 6.2. Kết quả kiểm thử

Kiểm thử lược đồ CSDL đạt **94/94 ca** (chạy lại ngày 13/12/2026, trước khi nộp; lược đồ không đổi từ 27/11/2026). Backend đạt **953/953 test** (61 lớp test, chạy bằng một lệnh ngày 11/12/2026 trên bản mã lấy mới từ GitHub khi kiểm khả năng dựng lại; chạy lại ngày 13/12/2026 trên bản cuối, chia 5 nhóm lớp vì máy thiếu bộ nhớ, vẫn đạt cả 953). Lần kiểm cuối còn cho thấy: build và lint frontend không lỗi; trong hai tuần cuối không test cũ nào bị sửa hay xóa; mã nguồn của tuần cuối chỉ đổi ở phần đóng gói cho Heroku và một lỗi giao diện. Bảng 6.1 tổng hợp theo từng phần của hệ thống; danh sách đầy đủ các ca và bảng làm hỏng code nằm trong thư mục kiểm thử của từng tuần trong kho mã. Mọi ca tự động đều có test tương ứng; các ca thủ công đã chạy đều đạt, một số ca đạt sau khi sửa lỗi giao diện tìm ra trong lúc kiểm.

*Bảng 6.1: Tổng hợp kiểm thử theo phần*

| Phần | Ca viết trước từ tài liệu | Test backend | Lần làm hỏng code |
| --- | --- | --- | --- |
| Tài khoản, xác thực email, hồ sơ, kỹ năng | 93 (88 tự động, 3 thủ công, 2 chuyển sang phần matching) | 139 | 6 |
| Matching, hồ sơ công khai, tìm kiếm | 87 (44 unit, 36 tích hợp, 7 thủ công) | 149 (107 unit, 42 tích hợp) | 47 |
| Thực nghiệm, quản trị danh mục kỹ năng | 64 (47 unit, 12 tích hợp, 5 thủ công) | 141 (124 unit, 17 tích hợp) | 13 |
| Yêu cầu trao đổi, phiên, báo cáo sự cố | 61 (45 tích hợp, 16 thủ công) | 68 (63 tích hợp, 5 kiểm ánh xạ Entity với bảng) | 25 backend, 13 frontend |
| Đánh giá, xử lý báo cáo sự cố, khóa tài khoản | 45 (38 tích hợp, 7 thủ công) | 54 (50 tích hợp, 4 kiểm ánh xạ Entity với bảng) | 23 backend, 15 frontend |
| Phân quyền, riêng tư, kịch bản xuyên chức năng, hiệu năng, cấu hình | 44 (19 tích hợp, 25 thủ công hoặc chạy bằng lệnh) | 391 (368 lượt quét phân quyền, 4 riêng tư, 4 kịch bản, 13 công cụ đo, 2 cấu hình) | 9 |
| Lượt thực nghiệm bổ sung | – | 6 | – |
| Dựng lại từ mã nguồn, dữ liệu demo, triển khai lên Heroku | 34 (4 tự động, 30 thủ công hoặc chạy bằng lệnh) | 5 (trả trang React từ backend, chuyển http sang https) | – |
| **Tổng** | **428** | **953** | **151** |

Ngoài ra, luật hiển thị của giao diện có 33 ca kiểm bằng Node cho phần yêu cầu và phiên, 38 ca cho phần đánh giá và quản trị.

Trên bản triển khai, các ca kiểm nhanh đều đạt. Thư xác thực tới hộp thư trường sau khoảng 1 phút nhưng nằm trong mục Spam. Chứng chỉ HTTPS hợp lệ, request http được chuyển sang https; từ một mạng 4G, CSDL nhận kết nối nhưng từ chối mật khẩu sai và kết nối không mã hóa. Thêm "TIẾNG ANH" khi đã có "Tiếng Anh" bị báo trùng, tức CSDL trên Heroku đổi chữ hoa sang chữ thường đúng với chữ có dấu. Trên Chrome, cả 52 ô (13 màn hình × 2 độ rộng × 2 chế độ) đạt, sau khi sửa một lỗi ở ô nhập giờ. Trên Edge 159 và Firefox 162, cả 13 ô ở 360 px, chế độ tối đều đạt, không phải sửa thêm. Trang đăng nhập tải lần đầu, không dùng bộ nhớ đệm, mất trung vị 1.87 s cho 355 kB qua mạng; file JavaScript được nén gzip từ 564 kB còn 170 kB khi tải.

Dựng lại từ mã lấy mới từ GitHub, làm đúng Phụ lục, không có bước nào phải làm khác hướng dẫn. Hệ thống chạy với file cấu hình mẫu giữ nguyên. Hai tài khoản mới đăng ký, xác thực qua thư và thấy nhau trong gợi ý hai chiều; quản trị viên mở được danh mục 26 kỹ năng (hai bước này kiểm qua API). Cả bộ 953 test chạy một lần đều đạt, build và lint frontend không lỗi. Lần triển khai đầu lên Heroku, cũng từ một bản lấy mới, chỉ lệch tên app vì tên định dùng đã có người đăng ký; hướng dẫn đã sửa theo tên thật. Dữ liệu demo nạp đúng số dòng; nạp lại bị chặn vì trùng email; một bản cố ý sai một tên kỹ năng bị bước đếm lại cuối file hủy cả lần nạp. Gợi ý của tài khoản demo khớp điểm tính trước, ở cả CSDL tạm và bản trên Heroku, kể cả sau khi CSDL trên Heroku được xóa sạch dữ liệu kiểm thử và nạp lại: hai chiều 0.75 và 0.552 (qua kỹ năng liên quan), một chiều 0.625.

Bảng 6.2 trích một số ca tiêu biểu.

*Bảng 6.2: Một số ca kiểm thử tiêu biểu*

| Mã TC | Yêu cầu | Mô tả / đầu vào | Kết quả mong đợi | Kết quả |
| --- | --- | --- | --- | --- |
| TC135 | FR-04 | Ví dụ ở Bảng 4.4 | D = 0.94 (so với dung sai 10⁻⁹) | Đạt |
| TC216 | FR-11 | Ứng viên tự khai Java mức 3, trình độ thật mức 2 | Nhãn 1: nhãn dùng trình độ thật | Đạt |
| TC334 | FR-05 | 20 lần: người nhận chấp nhận và người gửi hủy cùng lúc | Mỗi lần một 200, một 409; không lần nào 500; chỉ yêu cầu đã chấp nhận có phiên | Đạt |
| TC337 | NFR-02 | Người nhận xem yêu cầu đang chờ; sau khi chấp nhận | Không có địa điểm/link; có địa điểm/link | Đạt |
| TC402 | FR-07 | Số sao 0, 6, −1, 4.5, "4.5", không có; rồi 4.0 | 400, không tạo bản ghi nào; 4.0: 201, lưu 4 | Đạt |
| TC432 | FR-08, NFR-01 | Khóa Bình khi Bình đang có token; Bình dùng token cũ; đăng nhập lại | Token cũ: 403 ngay ở request kế tiếp; đăng nhập đúng mật khẩu 403, sai mật khẩu 401 | Đạt |
| TC505 | NFR-01 | 14 API quản trị, mỗi API gọi bằng 6 loại người gọi | Khách 401; bốn loại sinh viên 403; quản trị viên nhận đúng mã của API; danh mục kỹ năng không đổi | Đạt |
| TC521 | NFR-03 | GET /api/matches qua HTTP, 1.000 hồ sơ trong CSDL, mỗi người một lần | p95 ≤ 2 giây | Đạt: p95 43.133 ms |
| TC308 | NFR-08 | 12 màn hình ở 360 px, tên 100 ký tự không có dấu cách | Không cuộn ngang | Đạt sau khi sửa (lần đầu S10 rộng 1146 px) |
| TC531 | NFR-08 | 13 màn hình × 360 / 1280 px × sáng / tối trên bản Heroku, Chrome | Không lỗi Console, không cuộn ngang, đọc được, làm được thao tác chính | Đạt sau khi sửa (lần đầu ô giờ ở 360 px bị biểu tượng che chữ) |
| TC605 | NFR-07 | Mã lấy mới từ GitHub; chạy đúng các lệnh kiểm thử ở Phụ lục | Toàn bộ test đạt bằng một lệnh; build, lint không lỗi | Đạt: 953/953 |

Để chắc bộ test bắt được lỗi thật, các quy tắc quan trọng được làm hỏng tạm thời rồi chạy lại test; Bảng 6.3 trích các lần đáng chú ý.

*Bảng 6.3: Một số lần làm hỏng code để kiểm tra bộ test*

| Làm hỏng | Test bắt được |
| --- | --- |
| Link xác thực dùng lại được | Lần đầu **không** test nào đỏ; đã thêm unit test cho token xác thực |
| MutualScore dùng trung bình cộng | TC134, TC140 |
| Nhãn 2 đòi mọi kỹ năng trùng chính xác đạt mục tiêu | Lần đầu không test nào đỏ; sau khi thêm test: test nhãn 2 "một kỹ năng đạt là đủ" |
| Gán nhãn đọc trình độ tự khai thay vì trình độ thật | TC216, TC222 |
| Bỏ khóa lạc quan của yêu cầu | Test tranh chấp chắc chắn của lệnh chấp nhận; TC334 ngay lần lặp đầu |
| Gửi báo cáo không ép tăng số phiên bản của phiên | Chỉ test tranh chấp chắc chắn của báo cáo sự cố |
| Nhận số sao vào ô số nguyên như các ô số khác | TC402 (4.5 được nhận thành 4 sao) |
| Lưu tài khoản ghi lại mọi cột | TC438, cả hai chiều: lệnh khóa bị mất; phần giới thiệu vừa lưu bị ghi đè |
| Ghi báo cáo trong một transaction riêng | TC429: mã 409 vẫn đúng, chỉ câu kiểm dữ liệu ở cuối test bắt được báo cáo bị ghi đè |
| Bỏ quy tắc chỉ quản trị viên được gọi API quản trị | TC505: 42/84 lượt đỏ (sinh viên gọi được API quản trị) |
| Thêm một API mới mà không khai trong bảng phân quyền | TC506 báo đúng tên API bị thiếu |

Các phát hiện đáng chú ý:

- **Ràng buộc trông đúng nhưng sai (B42).** Báo cáo sự cố đang mở vẫn ghi được kết luận, vì ràng buộc viết dạng "(trạng thái là Đã xử lý) = (đủ 3 cột)": khi chỉ điền một trong ba cột thì hai vế cùng sai nên vẫn "bằng nhau". Ràng buộc đã tách thành hai điều kiện (mục 4.2).
- **"Test xanh" chưa đủ.** Điều kiện "link chưa dùng" không kiểm được qua API vì sau lần bấm đầu tài khoản đã kích hoạt và bị chặn ở lớp thứ hai. Bộ gán nhãn có 16 test vẫn để lọt một bản sai, vì không test nào có hai kỹ năng trùng chính xác, một đạt một không. Mỗi chỗ đã thêm test, và bảng làm hỏng code phải chạy lại mỗi khi bộ test thay đổi.
- **Chạy chồng tìm ra lỗ hổng mà quy tắc trên giấy không chặn.** "An gửi báo cáo đúng lúc Bình xác nhận hoàn thành" cho cả hai cùng thành công, nên phiên đã hoàn thành mà báo cáo vẫn mở; đã sửa bằng cách cho lệnh gửi báo cáo tăng version của phiên (mục 4.5). Lệnh khóa và lệnh lưu hồ sơ đổi hai cột khác nhau nhưng vẫn ghi đè nhau, vì công cụ ánh xạ CSDL mặc định ghi lại mọi cột (TC438 đỏ trước khi sửa).
- **Thư viện tự sửa dữ liệu sai mà không báo.** Ô số nguyên nhận 4.5 thành 4 sao; trọng số NaN lọt qua điều kiện "nhỏ hơn 0 hoặc lớn hơn 1" vì mọi phép so sánh với NaN đều sai. Cả hai đã có test ghim lại.
- **Đo thật trên trình duyệt tìm ra lỗi mà test backend không thấy:** tương phản nhãn trạng thái chỉ 3.82–4.37:1 vì chữ màu nằm trên nền nhạt cùng màu; màn hình tìm kiếm ở 360 px bị kéo rộng tới 1146 px; ô nhập nhiều dòng làm hộp thoại tràn màn hình. Ngược lại, review đọc code tìm ra việc mất tiêu đề cấp 1, cấp 2, điều không nhìn thấy trên màn hình. Kiểm tay còn tìm ra: ở hộp yêu cầu, mỗi lần đổi tab ghi hai mục vào lịch sử trình duyệt vì component tab gọi hàm đổi tab hai lần; chọn kỹ năng tên dài làm vỡ form tìm kiếm vì cột lưới không hẹp hơn nội dung dài nhất. Trên bản triển khai, ô nhập giờ ở 360 px chỉ rộng 128 px; trình duyệt để ngôn ngữ tiếng Anh hiện giờ dạng 12 giờ ("09:00 AM") và biểu tượng đồng hồ che một phần chữ; ở màn hẹp ô giờ nay xuống hàng riêng. Tất cả đã sửa và kiểm lại.
- **Test quét phân quyền bắt được một API thật bị quên khai.** Khi cho backend trả trang React, bản đầu phục vụ đường dẫn "/" bằng một API GET mới; test so danh sách API của ứng dụng với bảng phân quyền đỏ ngay. Đường dẫn này đã chuyển sang cùng cơ chế trả file tĩnh, không thêm API, không sửa bảng hay test.
- **Hướng dẫn cài đặt cũng cần kiểm.** Đọc đối chiếu Phụ lục với hướng dẫn trong kho mã tìm ra lệnh `cd frontend` chạy ngay sau `cd backend` sẽ tìm sai thư mục: từng lệnh đúng khi chạy riêng, sai khi chạy liền nhau. Lệnh đã sửa trước lần dựng lại từ mã sạch, và lần dựng đó không gặp chỗ lệch nào khác.
- **Lỗi riêng tư không thấy qua phản hồi API.** Hàng đợi báo cáo sự cố trả đúng các trường, nhưng câu SQL vẫn đọc số điện thoại, liên hệ và địa điểm/link của hai người. Test trên phản hồi không bắt được; phải bật log SQL để so trước và sau khi sửa (TC512).
- **Dữ liệu mẫu của test lệch thực tế.** Kịch bản khóa rồi mở khóa đỏ ở lần chạy đầu: mở khóa đưa tài khoản về Chưa xác thực. Code đúng; dữ liệu mẫu tạo tài khoản đang hoạt động mà không ghi thời điểm xác thực email. Kịch bản tự ghi thời điểm này, không sửa dữ liệu mẫu dùng chung.
- **Số trong báo cáo khớp dữ liệu thô:** script tính lại 476/476 ô của 7 bảng trong file tổng hợp kết quả thực nghiệm đều khớp.

Hình 6.1 là kết quả chạy toàn bộ kiểm thử backend ngày 11/12/2026, trên bản mã lấy mới từ GitHub khi kiểm khả năng dựng lại: 61 lớp test, 953 test đều đạt trong một lần chạy (5 phút 41 giây). Ảnh vẽ lại từ log của lần chạy đó, giữ nguyên chữ, chỉ trích dòng kết quả của từng lớp và phần tổng kết; 2 lớp tô vàng là test của phần đóng gói cho Heroku.

![](../hinh/h6_7_test_tuan_9.png)

*Hình 6.1: Kết quả chạy kiểm thử backend (trích phần kết quả của lệnh mvnw test)*

## 6.3. Đánh giá giải pháp

Mục này trả lời ba câu hỏi nghiên cứu ở mục 3.1 và kiểm NFR-03, NFR-06 bằng thực nghiệm trên dữ liệu giả lập. Mọi số lấy từ file tổng hợp kết quả trong kho mã. Có ba lượt chạy: chọn cấu hình (seed 1–2) và báo cáo (seed 3–5) ngày 14/11 ở tag v1.0-thuc-nghiem (commit 3a01bfc); lượt bổ sung ngày 22/11 (seed 3–5, commit 10ecc31) kiểm các giả thuyết còn mở sau lượt báo cáo. Lõi matching giống nhau ở hai commit.

**Thiết lập.** Bảng 6.4 tóm tắt thiết lập. Tham số sinh dữ liệu, mức nhiễu, trọng số mặc định và cách tính chỉ số được chốt và commit trước khi chạy seed báo cáo.

*Bảng 6.4: Thiết lập thực nghiệm*

| Mục | Thiết lập |
| --- | --- |
| Dữ liệu | Danh mục như CSDL: 6 nhóm, 26 kỹ năng, 9 cặp liên quan. Mỗi người dạy 2–5 kỹ năng chọn theo phân bố Zipf (vài kỹ năng rất nhiều người dạy), trình độ thật 1–4; muốn học 1–3 kỹ năng khác, mỗi kỹ năng bỏ trống mục tiêu với xác suất 0.3. 85% có khai lịch (3–9 khung thật), 85% có khai hình thức học. Mọi người có Reputation = 0.5 vì chưa có lịch sử |
| Nhiễu | Trình độ tự khai lệch ±1 bậc với xác suất *p<sub>level</sub>*; mỗi khung thật bị bỏ sót với xác suất *p<sub>miss</sub>*; mỗi khung không thật được thêm với xác suất *p<sub>extra</sub>*. Ba mức (*p<sub>level</sub>*, *p<sub>miss</sub>*, *p<sub>extra</sub>*): không nhiễu (0, 0, 0), mặc định (0.3, 0.2, 0.05), cao (0.5, 0.4, 0.1) |
| Quy mô | N = 50 (kịch bản thưa), 100, 500, 1.000 người dùng |
| Seed | Seed 1–2 (N = 500) chỉ để chọn cấu hình; seed 3–5 để báo cáo |
| Phương án | B0: chỉ ứng viên trùng chính xác, xếp theo số kỹ năng trùng. B1: thêm ứng viên có kỹ năng liên quan, xếp theo SkillFit. R: tập ứng viên của B1, xếp ngẫu nhiên. P: đúng danh sách lõi trả về (nhóm hai chiều rồi nhóm một chiều), lấy 5 đầu. P một danh sách: điểm như P, gộp hai nhóm xếp chung theo D. P bỏ LevelFit / ScheduleFit / ModeFit: trọng số bị bỏ chia đều cho 4 thành phần còn lại |
| Chỉ số | Precision@5 (đếm nhãn 1 và 2) và Precision@5 nghiêm ngặt (chỉ đếm nhãn 2); NDCG@5 bản (1) trên mọi người dùng và bản (2) bỏ người có tập lý tưởng chỉ một mức nhãn; Coverage; tỷ lệ người có ít nhất 5 ứng viên; latency |
| Thống kê | Trung bình ± độ lệch chuẩn mẫu trên 3 seed. Kiểm định theo cặp: khoảng tin cậy 95% bằng bootstrap 2000 lần, p-value bằng Wilcoxon, hiệu chỉnh Holm–Bonferroni |
| Máy | CPU Intel64 Family 6 Model 154, RAM 15.7 GB, Java 21.0.12.1; chạy đơn luồng |

**Cơ sở của mô hình nhiễu.** Nhiễu chỉ đặt vào hai loại dữ liệu hệ thống không xác minh được: trình độ dạy và lịch rảnh. Mỗi loại dùng kiểu sai đơn giản nhất: trình độ lệch sang bậc kề; lịch có hai kiểu sai độc lập là quên khai một buổi rảnh thật và khai thêm một buổi không rảnh, với giả định quên khai hay gặp hơn. Các xác suất là giả định, chưa đo từ dữ liệu thật, nên thực nghiệm dùng ba mức: không nhiễu làm đối chứng, mặc định, và cao (xác suất lớn hơn mặc định 1.7–2 lần). Kết luận ở RQ2 dựa trên chiều thay đổi qua ba mức (Bảng 6.7).

**Đơn vị kiểm định và kiểm định bội.** Bootstrap và Wilcoxon tính trên từng người dùng thuộc bản (2), gộp ba seed (1091 người ở N = 500). Trong cùng một seed, các danh sách lấy từ chung một tập người nên không hoàn toàn độc lập và khoảng tin cậy gộp có thể hẹp hơn thực tế; vì vậy lượt bổ sung chạy lại từng phép riêng mỗi seed để xem hiệu có cùng chiều ở cả ba bộ dữ liệu không. p-value hiệu chỉnh bằng Holm–Bonferroni [18] theo hai họ: họ 1 gồm 8 phép của lượt báo cáo (Bảng 6.6), đặt ra trước khi chạy; họ 2 gồm 38 phép của lượt bổ sung, đặt ra sau khi xem kết quả lượt báo cáo, nên là phân tích thăm dò. Kết luận chỉ dựa vào họ 1; họ 2 dùng để xem kết luận có vững không và để nêu giả thuyết. Riêng hai phép P − B1 ở N = 500 có mặt ở cả hai họ, vì lượt bổ sung lặp lại P − B1 ở mọi quy mô. Hai lượt cho đúng cùng hiệu và cùng p chưa hiệu chỉnh; p sau hiệu chỉnh khác nhau chỉ vì số phép được hiệu chỉnh chung khác nhau. Trên Precision@5 nghiêm ngặt, cả hai họ đều không có ý nghĩa. Trên NDCG@5, p chưa hiệu chỉnh là 0.0113, sau hiệu chỉnh là 0.0339 trong họ 1 và 0.0904 trong họ 2; báo cáo lấy 0.0339 làm kết luận, và nêu 0.0904 để cho thấy kết luận này mong manh.

Phân tích dựa vào Precision@5 nghiêm ngặt và NDCG@5 bản (2). Precision@5 đếm cả nhãn 1 nên gần 1 với mọi phương án, kể cả xếp ngẫu nhiên (R 0.9152, P 0.9649). Người có tập lý tưởng chỉ một mức nhãn thì thứ tự nào cũng lý tưởng, NDCG@5 luôn bằng 1; ở N = 500 trung bình có 136.3 người như vậy mỗi seed.

**Chọn cấu hình (seed 1–2, N = 500, nhiễu mặc định).** Xét NDCG@5 bản (2) trung bình hai seed. Trong bốn bộ trọng số (SkillFit, LevelFit, ScheduleFit, ModeFit, Reputation), bộ "ưu tiên lịch" (0.50, 0.15, 0.25, 0.05, 0.05) đạt 0.596037, cao nhất; bộ mặc định (0.55, 0.20, 0.15, 0.05, 0.05) đạt 0.592638, bộ "ưu tiên uy tín" (0.45, 0.15, 0.15, 0.05, 0.20) đạt 0.594751, bộ "ưu tiên kỹ năng" (0.65, 0.15, 0.10, 0.05, 0.05) đạt 0.580269. Trong ba công thức ScheduleFit, công thức có trần 3 khung (gọi tắt là công thức trần 3) đạt 0.609458, cao hơn chia cho min (0.592638) và Jaccard (0.576618). Hai cấu hình được chọn chạy thành hai phương án riêng ở giai đoạn báo cáo. Riêng seed 1 thì bộ "ưu tiên uy tín" nhỉnh hơn "ưu tiên lịch"; tiêu chí là trung bình hai seed nên vẫn chọn "ưu tiên lịch". Trọng số và công thức mặc định của hệ thống không đổi; lý do ở mục 6.4.

**Kết quả chính (N = 500, nhiễu mặc định, seed 3–5).** Bảng 6.5 cho kết quả của mọi phương án; Bảng 6.6 là kiểm định theo cặp. Ở quy mô này, cả 9 phương án đều có Coverage = 1, mọi người có ít nhất 5 ứng viên, và 0.6147 ± 0.0153 số người có ít nhất một ứng viên nhãn 2 trong danh sách.

*Bảng 6.5: Kết quả chính (N = 500, nhiễu mặc định; trung bình ± độ lệch chuẩn trên seed 3–5)*

| Phương án | Precision@5 nghiêm ngặt | NDCG@5 bản (2) |
| --- | --- | --- |
| R | 0.0817 ± 0.0044 | 0.4776 ± 0.0221 |
| B0 | 0.1539 ± 0.0030 | 0.5815 ± 0.0144 |
| B1 | 0.1581 ± 0.0026 | 0.5858 ± 0.0154 |
| P | 0.1627 ± 0.0022 | 0.6010 ± 0.0186 |
| P bỏ LevelFit | 0.1489 ± 0.0070 | 0.5780 ± 0.0220 |
| P bỏ ScheduleFit | 0.1647 ± 0.0052 | 0.5937 ± 0.0188 |
| P bỏ ModeFit | 0.1573 ± 0.0012 | 0.5949 ± 0.0169 |
| P (ưu tiên lịch) | 0.1637 ± 0.0028 | 0.6042 ± 0.0169 |
| P (ScheduleFit trần 3) | 0.1825 ± 0.0018 | 0.6228 ± 0.0172 |

*Bảng 6.6: Kiểm định theo cặp (N = 500, nhiễu mặc định, gộp seed 3–5, 1091 người thuộc bản (2); hiệu = P trừ phương án còn lại)*

| So sánh | Chỉ số | Hiệu trung bình | KTC 95% (bootstrap) | *p* | *p* (Holm) |
| --- | --- | --- | --- | --- | --- |
| P − B1 | NDCG@5 | 0.0152 | [0.0038, 0.0261] | 0.0113 | 0.0339 |
| P − B1 | Precision@5 nghiêm ngặt | 0.0062 | [−0.0077, 0.0196] | 0.4992 | 0.6670 |
| P − P bỏ LevelFit | NDCG@5 | 0.0230 | [0.0180, 0.0282] | < 0.0001 | < 0.0001 |
| P − P bỏ LevelFit | Precision@5 nghiêm ngặt | 0.0189 | [0.0119, 0.0255] | < 0.0001 | < 0.0001 |
| P − P bỏ ScheduleFit | NDCG@5 | 0.0073 | [0.0034, 0.0111] | < 0.0001 | 0.0003 |
| P − P bỏ ScheduleFit | Precision@5 nghiêm ngặt | −0.0027 | [−0.0088, 0.0031] | 0.3335 | 0.6670 |
| P − P bỏ ModeFit | NDCG@5 | 0.0062 | [0.0045, 0.0079] | < 0.0001 | < 0.0001 |
| P − P bỏ ModeFit | Precision@5 nghiêm ngặt | 0.0073 | [0.0046, 0.0101] | < 0.0001 | < 0.0001 |

Mọi phép có p dưới 0.05 vẫn dưới 0.05 sau hiệu chỉnh. Chạy lại P − B1 riêng từng seed: trên NDCG@5, hiệu dương ở cả ba seed (0.0053, 0.0237, 0.0167) nhưng chỉ seed 4 có p dưới 0.05; mỗi seed chỉ khoảng 360 người nên khoảng tin cậy rộng hơn bản gộp 1.6–1.9 lần.

**RQ1 – Mở rộng tập ứng viên có tăng độ bao phủ không?** So B0 với B1 theo quy mô (R và P có cùng tập ứng viên với B1). Coverage gần như luôn bằng 1: chỉ ở N = 50, B0 thấp hơn một chút (0.9867 so với 0.9933). Khác biệt rõ hơn ở tỷ lệ người có ít nhất 5 ứng viên: ở N = 50, B1 đạt 0.8333 còn B0 chỉ 0.6400; ở N = 100 là 0.9567 so với 0.8900; từ N = 500 cả hai bằng 1. **Trả lời:** mở rộng bằng kỹ năng liên quan chỉ tăng độ bao phủ khi dữ liệu thưa; với 500 người trở lên, tập ứng viên của B0 đã đủ. Các số này là trung bình 3 seed, chưa có kiểm định.

**RQ2 – Mỗi tiêu chí ngoài kỹ năng đóng góp bao nhiêu, và còn lại bao nhiêu khi dữ liệu sai lệch?**

- *So với chỉ xếp theo kỹ năng.* Ở nhiễu mặc định, P hơn B1 trên NDCG@5: hiệu 0.0152, khoảng tin cậy [0.0038, 0.0261], p = 0.0339 sau hiệu chỉnh trong họ 1. Đây là con số kết luận; tính chung với 38 phép thăm dò thì p sau hiệu chỉnh là 0.0904. Trên Precision@5 nghiêm ngặt thì không có khác biệt có ý nghĩa. Phần hơn này nhỏ so với khoảng cách giữa B1 và xếp ngẫu nhiên R (NDCG@5 0.5858 so với 0.4776).
- *Từng tiêu chí (Bảng 6.6).* LevelFit đóng góp nhiều nhất và có ý nghĩa ở cả hai chỉ số. ModeFit đóng góp ít nhưng nhất quán. ScheduleFit có ý nghĩa trên NDCG@5 nhưng không có trên Precision@5 nghiêm ngặt. Chia đều trọng số bị bỏ làm đổi cả tỷ lệ giữa các thành phần còn lại (bỏ LevelFit làm ModeFit tăng từ 0.05 lên 0.10), nên lượt bổ sung chia lại theo tỉ lệ, giữ tỷ lệ như bộ mặc định. Hai cách cho cùng kết luận: hiệu NDCG@5 theo tỉ lệ là 0.0273 (LevelFit), 0.0123 (ScheduleFit), 0.0072 (ModeFit), và ScheduleFit vẫn không có ý nghĩa trên Precision@5 nghiêm ngặt (0.0049, p sau hiệu chỉnh 0.5604).
- *Theo mức nhiễu (Bảng 6.7).* P hơn B1 nhiều nhất khi không nhiễu (NDCG@5 0.6389 so với 0.6075), ít hơn ở nhiễu mặc định, và gần bằng nhau ở nhiễu cao (0.5669 so với 0.5610). Bỏ LevelFit thì NDCG@5 thấp hơn P ở cả ba mức; bỏ ScheduleFit thì phần chênh với P thu hẹp dần khi nhiễu tăng. Kiểm định chỉ làm ở nhiễu mặc định; ở hai mức còn lại đây là xu hướng của trung bình 3 seed.

*Bảng 6.7: Kết quả theo mức nhiễu (N = 500; trung bình ± độ lệch chuẩn trên seed 3–5)*

| Chỉ số | Mức nhiễu | B1 | P | P bỏ LevelFit | P bỏ ScheduleFit |
| --- | --- | --- | --- | --- | --- |
| Precision@5 nghiêm ngặt | Không | 0.1601 ± 0.0018 | 0.1863 ± 0.0057 | 0.1668 ± 0.0092 | 0.1720 ± 0.0091 |
| Precision@5 nghiêm ngặt | Mặc định | 0.1581 ± 0.0026 | 0.1627 ± 0.0022 | 0.1489 ± 0.0070 | 0.1647 ± 0.0052 |
| Precision@5 nghiêm ngặt | Cao | 0.1453 ± 0.0074 | 0.1455 ± 0.0028 | 0.1309 ± 0.0108 | 0.1464 ± 0.0058 |
| NDCG@5 bản (2) | Không | 0.6075 ± 0.0091 | 0.6389 ± 0.0158 | 0.6119 ± 0.0183 | 0.6231 ± 0.0185 |
| NDCG@5 bản (2) | Mặc định | 0.5858 ± 0.0154 | 0.6010 ± 0.0186 | 0.5780 ± 0.0220 | 0.5937 ± 0.0188 |
| NDCG@5 bản (2) | Cao | 0.5610 ± 0.0205 | 0.5669 ± 0.0164 | 0.5435 ± 0.0186 | 0.5639 ± 0.0165 |

- *Theo quy mô (Bảng 6.8).* Ở N = 50 và 100, trung bình của P thấp hơn B1; hiệu âm ở cả ba seed nhưng không có ý nghĩa (p sau hiệu chỉnh đều là 0.5604). Để tách hai nguyên nhân có thể (công thức điểm, hay cách P luôn đặt nhóm hai chiều lên trước), lượt bổ sung thêm P một danh sách, chỉ khác P ở cách xếp. P một danh sách hơn B1 ở mọi quy mô (NDCG@5 hơn 0.0890–0.1077, p sau hiệu chỉnh < 0.0001, cùng chiều ở cả ba seed) và hơn chính P ở mọi quy mô. Vậy phần thua ở quy mô nhỏ đến từ cách đặt nhóm, không từ công thức điểm. Ở N = 500, đây là cùng phép P − B1 của Bảng 6.6, nên kết luận vẫn theo họ 1 (p = 0.0339); trong họ 2, p sau hiệu chỉnh là 0.0904 (đoạn "Đơn vị kiểm định và kiểm định bội"). Ở N = 1.000, P hơn B1 trên NDCG@5 có ý nghĩa sau hiệu chỉnh trong họ 2 (p < 0.0001), nhưng đây là kết quả thăm dò.

*Bảng 6.8: P một danh sách so với P và B1 theo quy mô (nhiễu mặc định; trung bình ± độ lệch chuẩn trên seed 3–5)*

| N | Chỉ số | B1 | P | P một danh sách |
| --- | --- | --- | --- | --- |
| 50 | NDCG@5 bản (2) | 0.7737 ± 0.0550 | 0.7403 ± 0.0440 | 0.8764 ± 0.0225 |
| 50 | Precision@5 nghiêm ngặt | 0.1280 ± 0.0560 | 0.1147 ± 0.0671 | 0.1547 ± 0.0776 |
| 100 | NDCG@5 bản (2) | 0.7124 ± 0.0218 | 0.6902 ± 0.0295 | 0.8013 ± 0.0224 |
| 100 | Precision@5 nghiêm ngặt | 0.1413 ± 0.0129 | 0.1293 ± 0.0287 | 0.2067 ± 0.0289 |
| 500 | NDCG@5 bản (2) | 0.5858 ± 0.0154 | 0.6010 ± 0.0186 | 0.6916 ± 0.0160 |
| 500 | Precision@5 nghiêm ngặt | 0.1581 ± 0.0026 | 0.1627 ± 0.0022 | 0.2591 ± 0.0173 |
| 1.000 | NDCG@5 bản (2) | 0.5680 ± 0.0185 | 0.5873 ± 0.0154 | 0.6757 ± 0.0149 |
| 1.000 | Precision@5 nghiêm ngặt | 0.1634 ± 0.0193 | 0.1713 ± 0.0092 | 0.2632 ± 0.0137 |

- *Trong từng nhóm (Bảng 6.9).* Trên giao diện, hai nhóm nằm ở hai tab riêng của S05, nên người dùng không thấy danh sách ghép "hai chiều rồi một chiều" mà thực nghiệm dùng để đo P. Lượt bổ sung vì vậy đo thêm trong từng nhóm ở N = 500 (lọc danh sách theo nhóm, giữ thứ tự; tập lý tưởng là các ứng viên của nhóm). Trong cả hai nhóm, P hơn B1 rõ hơn nhiều so với khi đo cả danh sách. Với nhóm hai chiều, con số này chỉ đo lợi ích của người học, vì nhãn không xét chiều ngược lại. Cũng vì vậy, việc P một danh sách (xếp theo D của chiều người học) cao hơn P (xếp theo MutualScore) trong nhóm hai chiều là điều đã định trước, không cho biết MutualScore tốt hay kém.

*Bảng 6.9: Chỉ số trong từng nhóm (N = 500, nhiễu mặc định; trung bình ± độ lệch chuẩn trên seed 3–5; hiệu gộp seed 3–5, trong ngoặc là p sau hiệu chỉnh Holm trong họ 2)*

| Nhóm | Chỉ số | B1 | P | P một danh sách | P − B1 (p Holm) | P một danh sách − B1 (p Holm) |
| --- | --- | --- | --- | --- | --- | --- |
| Hai chiều | NDCG@5 bản (2) | 0.6987 ± 0.0082 | 0.7301 ± 0.0197 | 0.7886 ± 0.0147 | 0.0313 (< 0.0001) | 0.0899 (< 0.0001) |
| Hai chiều | Precision@5 nghiêm ngặt | 0.1411 ± 0.0054 | 0.1611 ± 0.0002 | 0.2179 ± 0.0021 | 0.0243 (< 0.0001) | 0.0933 (< 0.0001) |
| Một chiều | NDCG@5 bản (2) | 0.6626 ± 0.0097 | 0.7537 ± 0.0175 | 0.7537 ± 0.0175 | 0.0913 (< 0.0001) | 0.0913 (< 0.0001) |
| Một chiều | Precision@5 nghiêm ngặt | 0.1452 ± 0.0051 | 0.2369 ± 0.0131 | 0.2369 ± 0.0131 | 0.1066 (< 0.0001) | 0.1066 (< 0.0001) |

**Trả lời RQ2:** trên dữ liệu giả lập này, với nhãn dựng từ chính các tiêu chí, LevelFit giúp khớp nhãn nhiều nhất và vẫn còn tác dụng khi trình độ tự khai sai lệch; ModeFit đóng góp ít nhưng ổn định; ScheduleFit chỉ giúp thứ tự (NDCG@5) và phần đóng góp giảm khi lịch tự khai có nhiễu. Kết luận này không phụ thuộc cách chia lại trọng số. Đo cả danh sách, P chỉ hơn B1 một khoảng nhỏ ở N ≥ 500 và thua (không có ý nghĩa) ở N ≤ 100, do cách đặt nhóm hai chiều lên trước mà nhãn hiện tại không thưởng. Đo trong từng nhóm, đúng như người dùng thấy trên hai tab, P xếp tốt hơn B1 rõ ở cả hai nhóm, nhưng chỉ xét lợi ích của người học; lợi ích hai chiều không đo được (mục 7.2).

**RQ3 – Kết quả thay đổi thế nào theo bộ trọng số và công thức ScheduleFit?**

- *Bộ trọng số.* Ở giai đoạn chọn, 4 bộ chỉ chênh nhau trong khoảng 0.580269–0.596037. Ở seed báo cáo, P (ưu tiên lịch) gần như bằng P: kiểm định sau khi xem kết quả cho hiệu NDCG@5 0.0032, khoảng tin cậy [−0.0003, 0.0067] chứa 0, p = 0.0916, không seed nào có ý nghĩa riêng.
- *Công thức ScheduleFit.* Công thức trần 3 cao nhất ở cả hai giai đoạn. Kiểm định sau trên cùng 1091 người cho công thức này hơn P ở cả hai chỉ số: NDCG@5 0.0217, khoảng tin cậy [0.0179, 0.0256]; Precision@5 nghiêm ngặt 0.0273, [0.0213, 0.0334]; p < 0.0001 và có ý nghĩa ở từng seed riêng. Phép này làm sau khi xem kết quả nên nằm ngoài hai họ hiệu chỉnh, nhưng p đủ nhỏ để kết luận không đổi dù hiệu chỉnh.
- *Nhóm khai ít khung (Bảng 6.10).* Với công thức chia cho min, ứng viên khai 1–3 khung chiếm 0.1128 số vị trí trong top 5, trong khi chỉ chiếm 0.0972 số vị trí trong danh sách ứng viên: họ được đẩy lên nhiều hơn tỷ lệ của mình. Jaccard (0.0859) và công thức trần 3 (0.0743) đảo ngược điều này. Khi chính người học khai 1–3 khung (66 người mỗi seed), chất lượng danh sách của họ gần như không đổi giữa ba công thức.

*Bảng 6.10: Nhóm khai ít khung (lịch tự khai 1–3 khung; N = 500, nhiễu mặc định; trung bình ± độ lệch chuẩn trên seed 3–5)*

| Chỉ số | Chia cho min (P) | Jaccard | Công thức trần 3 |
| --- | --- | --- | --- |
| Precision@5 nghiêm ngặt, người học khai ít khung | 0.1303 ± 0.0213 | 0.1102 ± 0.0209 | 0.1243 ± 0.0187 |
| NDCG@5 bản (2), người học khai ít khung | 0.5176 ± 0.0321 | 0.4936 ± 0.0337 | 0.5128 ± 0.0315 |
| Tỷ lệ vị trí trong top 5 do ứng viên khai ít khung chiếm | 0.1128 ± 0.0213 | 0.0859 ± 0.0289 | 0.0743 ± 0.0221 |
| Tỷ lệ vị trí trong danh sách do ứng viên khai ít khung chiếm | 0.0972 ± 0.0050 | 0.0972 ± 0.0050 | 0.0972 ± 0.0050 |

**Trả lời RQ3:** kết quả ít nhạy với bộ trọng số: bộ tốt nhất ở giai đoạn chọn không hơn bộ mặc định một cách có ý nghĩa ở seed báo cáo. Kết quả nhạy hơn với công thức ScheduleFit: công thức trần 3 hơn công thức chia cho min ở cả hai chỉ số và cả ba seed. Công thức chia cho min làm người khai ít khung được lợi khi họ là ứng viên; công thức trần 3 không chỉ bỏ lợi thế này mà đẩy họ xuống dưới tỷ lệ của mình.

**NFR-03 – Thời gian tạo gợi ý.** Đo trong bộ nhớ với N = 1.000, seed 3, đơn luồng, sau một lượt làm nóng; mỗi lần đo là thời gian tạo danh sách cho một người, 1.000 lần đo mỗi phương án. P mất trung bình 1.258 ms, p95 là 2.799 ms, xa dưới giới hạn 2 giây; B0, B1, R lần lượt 0.671, 1.486, 1.543 ms. Số này chưa gồm truy vấn CSDL và mạng. Lượt đo qua HTTP ngày 05/12 (commit 6e9b0a9) nạp cùng 1.000 hồ sơ vào CSDL rồi gọi GET /api/matches cho từng người, đơn luồng, backend và CSDL cùng máy: trung bình 29.253 ms, p95 43.133 ms, vẫn xa dưới 2 giây. Lõi matching chỉ chiếm khoảng 4% thời gian trung bình; phần còn lại là HTTP, kiểm tra bảo mật, đọc CSDL và chuyển JSON.

**NFR-06 – Tái lập.** Chạy lại giai đoạn báo cáo trong một JVM khác cho ba file kết quả giống hệt lượt chính thức, trừ 8 dòng latency. Lượt bổ sung chạy ở commit khác nhưng 216/216 ô chỉ số của B1 và P vẫn giống hệt lượt báo cáo.

## 6.4. Thảo luận

**Phần lớn chất lượng xếp hạng đến từ kỹ năng.** Xếp theo SkillFit (B1) đã cách xa xếp ngẫu nhiên; các tiêu chí khác chỉ thêm một phần nhỏ. Điều này khớp với cả hàm điểm (SkillFit chiếm trọng số 0.55) lẫn quy tắc nhãn (nhãn 2 đòi kỹ năng trùng chính xác).

**Phần hơn của P so với B1 nói lên được gì.** Nhãn dựng từ chính các tiêu chí của P (mục 4.3), nên P khớp nhãn hơn B1 là điều thiết kế đã định trước. Khi không nhiễu, P thấy đúng giá trị mà nhãn dùng, nên khoảng cách giữa P và B1 lúc này là phần lợi thế có sẵn. Điều thực nghiệm đo được là khoảng cách này còn lại bao nhiêu khi dữ liệu tự khai có nhiễu: nó giảm khi nhiễu tăng và gần như mất ở nhiễu cao. Ở nhiễu mặc định, hiệu NDCG@5 nhỏ (0.0152) và chưa vững: p = 0.0339 sau hiệu chỉnh trong 8 phép đặt trước, lên 0.0904 nếu tính chung với 38 phép thăm dò, và chỉ một seed có ý nghĩa riêng. Vì vậy kết luận chỉ là: trên dữ liệu giả lập, với nhiễu theo mô hình đã giả định, P vẫn khớp quy tắc nhãn hơn B1 một chút về thứ tự, không hơn về số ứng viên phù hợp cao trong top 5. Kết quả không cho biết P có gợi ý tốt hơn B1 ngoài đời không. Các kết quả không dùng nhãn (độ bao phủ ở RQ1, tỷ lệ vị trí của người khai ít khung ở Bảng 6.10, thời gian chạy) không chịu giới hạn này.

**Thứ tự đóng góp của các tiêu chí phản ánh cấu trúc của nhãn.** Một cách giải thích, chưa kiểm riêng: nhãn xét trình độ ở hai bước (nhãn 2 và nhãn 0), còn nhiễu trình độ chỉ lệch ±1 bậc nên trình độ tự khai vẫn mang nhiều thông tin về trình độ thật; vì vậy LevelFit giúp khớp nhãn nhiều nhất và bền với nhiễu. Nhiễu lịch vừa bỏ sót khung thật vừa thêm khung giả, nên số khung trùng tự khai lệch nhiều hơn và phần của ScheduleFit giảm khi nhiễu tăng. ModeFit không có nhiễu, nên phần đóng góp của nó hoàn toàn do nhãn có điều kiện ModeFit = 1.0. Thứ tự này cho biết tiêu chí nào khớp nhãn tốt trước nhiễu, không cho biết tiêu chí nào quan trọng hơn ngoài đời.

**Ở quy mô nhỏ, P thua B1 vì cách đặt nhóm, và thực nghiệm không đánh giá được cách đặt nhóm này.** Nhãn chỉ xét chiều người học học từ ứng viên, nên một cặp hai chiều nhãn thấp vẫn đứng trên một ứng viên một chiều nhãn 2, và nhãn không tính phần lợi của chiều ngược lại. Kết quả này vì vậy không cho biết đặt nhóm hai chiều lên trước là đúng hay sai; muốn biết thì cần nhãn xét cả hai chiều (mục 7.3). Trên giao diện, hai nhóm ở hai tab riêng; đo trong từng nhóm thì P hơn B1 rõ, nhưng trong nhóm hai chiều con số này cũng chỉ đo lợi ích của người học, và mới đo ở N = 500.

**Cấu hình hệ thống đang dùng.** Hệ thống chạy bộ trọng số mặc định và ScheduleFit chia cho min (mục 4.3); mọi số của P trong chương này là của cấu hình này. Bộ "ưu tiên lịch" không được đưa vào vì không hơn bộ mặc định một cách có ý nghĩa. Công thức trần 3 hơn rõ nhưng chưa được đưa vào, vì hai lý do. Thứ nhất, nhãn 2 đòi lịch thật trùng ít nhất 2 khung, và công thức trần 3 cũng đếm số khung trùng, nên dữ liệu giả lập không tách được phần hơn nào do lịch hai người thật sự hợp hơn, phần nào chỉ do công thức đo đúng thứ mà nhãn đếm. Thứ hai, công thức này không làm mất thiên lệch mà đảo chiều nó: người khai ít khung bị đẩy xuống dưới tỷ lệ của mình (0.0743 so với 0.0972, Bảng 6.10), và chưa có dữ liệu thật để biết mức nào là công bằng. Công thức chấm điểm là quy tắc của sản phẩm (lời giải thích điểm trên giao diện theo công thức hiện tại), nên chỉ đổi khi có bằng chứng không phụ thuộc quy tắc nhãn do người thiết kế đặt ra. Bộ "ưu tiên uy tín" không đo được vai trò của uy tín vì mọi người giả lập có Reputation = 0.5.

**Độ tin cậy của kết quả.** Nhãn do chính người thiết kế thuật toán đặt ra và dữ liệu là giả lập, nên kết quả cho biết thuật toán hoạt động thế nào trong kịch bản mô phỏng, không chứng minh mức phù hợp ngoài đời. Chỉ có 3 seed báo cáo, và độ lệch chuẩn giữa các seed thường lớn hơn chênh lệch giữa các phương án. Kiểm định gộp người dùng của 3 seed nên khoảng tin cậy thực tế có thể rộng hơn; mọi so sánh của lượt bổ sung còn ý nghĩa sau hiệu chỉnh đều cùng chiều ở cả ba seed, trừ một trường hợp hiệu đúng bằng 0 ở một seed. Nhãn không thưởng cho tính hai chiều: đo cả danh sách, mức bất lợi này cho P là 0.0884–0.1348 NDCG@5 tùy quy mô.

# CHƯƠNG 7. KẾT LUẬN VÀ HƯỚNG PHÁT TRIỂN

## 7.1. Kết quả đạt được

Bảng 7.1 đối chiếu kết quả với năm mục tiêu ở mục 1.2, theo tiêu chí ở Bảng 1.2. Cả năm mục tiêu đạt theo tiêu chí đã đặt ra; giới hạn của từng kết quả nằm ở mục 7.2.

*Bảng 7.1: Đối chiếu kết quả với mục tiêu*

| Mục tiêu | Mức | Căn cứ |
| --- | --- | --- |
| 1. Ứng dụng web cho trọn luồng | Đạt | Đủ các chức năng mức Bắt buộc trên 13 màn hình (Bảng 3.1). Một kịch bản tự động đi trọn luồng từ đăng ký, xác thực email tới gợi ý, yêu cầu, phiên và hai bên đánh giá nhau (TC513). Hai kịch bản khác đi qua báo cáo sự cố, quản trị viên chốt phiên, và quản trị viên ẩn một kỹ năng đang có người dùng (TC515, TC516). Bản triển khai chạy trên Heroku qua HTTPS: thư xác thực tới hộp thư trường thật, luồng hai tài khoản và các trang quản trị chạy đúng, 13 màn hình hiển thị đúng ở 360 px và 1280 px trên Chrome, và ở 360 px chế độ tối trên Edge, Firefox. Hệ thống dựng lại được từ mã lấy mới từ GitHub theo đúng Phụ lục (mục 6.2). |
| 2. Thuật toán gợi ý Top-k hai giai đoạn | Đạt | Kiểm thuộc tính trên 50 hồ sơ ngẫu nhiên: không ứng viên vi phạm lọc cứng nào lọt vào Top-k, mọi điểm thuộc [0, 1], không có NaN (TC141). Hai chiều và một chiều xếp riêng; S05 hiển thị loại đề xuất và lý do do API trả về (mục 5.3). |
| 3. Đánh giá bằng thực nghiệm | Đạt | Đủ 4 quy mô, 3 seed báo cáo và 2 seed chọn cấu hình; 4 bộ trọng số, 3 công thức ScheduleFit, 3 mức nhiễu; bỏ từng thành phần kèm khoảng tin cậy và p-value (mục 6.3). Top-5 trên 1.000 hồ sơ: trung bình 1.258 ms trong bộ nhớ, p95 43.133 ms qua HTTP. Về nội dung, P chỉ hơn B1 một khoảng nhỏ về thứ tự; phần hơn này chủ yếu do nhãn dựng từ cùng tiêu chí với P, và nhãn không đo lợi ích hai chiều (mục 7.2). |
| 4. Phân quyền và quyền riêng tư ở backend | Đạt | Quét 45 API với 6 loại người gọi: cả 368 lượt đúng bảng phân quyền, lệnh ghi bị chặn không làm đổi dữ liệu. Quét riêng tư không thấy số điện thoại, liên hệ hay địa điểm/link ở API nào ngoài chi tiết phiên và chi tiết báo cáo sự cố, kể cả khi yêu cầu còn đang chờ. Lỗi hàng đợi báo cáo đọc thừa dữ liệu riêng tư trong câu SQL đã sửa (mục 6.2). |
| 5. Kiểm thử tự động | Đạt | 953/953 test backend đạt trong một lần chạy trên mã lấy mới từ GitHub, có unit test cho từng nhóm quy tắc trong tiêu chí. Code khớp hai ví dụ tính tay: D = 0.94 (TC135) và NDCG@5 ≈ 0.964 (TC224). 151 lần cố ý làm hỏng code để kiểm bộ test (Bảng 6.1). |

## 7.2. Hạn chế

**Thực nghiệm.**

- **Nhãn sinh từ chính các tiêu chí của P.** Nhãn 2 đòi kỹ năng trùng chính xác (SkillFit), trình độ thật đạt mục tiêu (LevelFit), lịch thật trùng ít nhất 2 khung (ScheduleFit) và hình thức học tương thích hoàn toàn (ModeFit = 1.0); nhãn 0 cũng xét trình độ; các điều kiện loại giống lọc cứng. Quy tắc này và công thức P do cùng một người đặt ra. Vì vậy phần hơn của P so với B1, và phần đóng góp của từng tiêu chí ở RQ2, chỉ cho thấy P khớp quy tắc đó, và còn khớp bao nhiêu khi dữ liệu tự khai có nhiễu theo một mô hình nhiễu cũng do người thiết kế giả định. Kết quả không cho thấy các tiêu chí và trọng số này tạo ra cặp phù hợp hơn ngoài đời; dữ liệu cũng chỉ là giả lập. Các kết quả không dùng nhãn (độ bao phủ, tỷ lệ vị trí của người khai ít khung, thời gian chạy) không chịu hạn chế này.
- **Thực nghiệm không đo lợi ích hai chiều**, điểm cốt lõi của đề tài. Nhãn chỉ xét người học có học được từ ứng viên không, không xét chiều ngược lại, nên không đánh giá được MutualScore hay việc đặt nhóm hai chiều lên trước. Số liệu của nhóm hai chiều (Bảng 6.9) chỉ cho biết thứ tự trong tab hai chiều hợp với lợi ích của người học tới đâu, và mới đo ở N = 500. Phần hai chiều mới được kiểm là phân loại và xếp đúng định nghĩa, bằng unit test.
- Chỉ có 3 seed báo cáo, người dùng trong cùng một bộ dữ liệu không hoàn toàn độc lập; hai mức nhiễu khác mặc định chưa có kiểm định; các phép của lượt bổ sung là kết quả thăm dò. Phần hơn của P so với B1 trên NDCG@5 ở N = 500 có ý nghĩa sau hiệu chỉnh trong 8 phép đặt trước (p = 0.0339) nhưng không còn khi tính chung với 38 phép thăm dò (p = 0.0904).
- Reputation không đánh giá được vì mọi người giả lập bằng 0.5.
- NFR-03 đo trên máy phát triển: một seed, đơn luồng, backend và CSDL cùng máy, không có lịch sử phiên và đánh giá; chưa đo nhiều người dùng gọi cùng lúc, kể cả trên bản Heroku.

**Tài khoản và bảo mật.**

- Đăng ký lại một email chưa xác thực ghi đè mật khẩu: ai đăng ký sau cùng trước khi link được bấm thì mật khẩu của người đó có hiệu lực. Đăng ký bằng email đã kích hoạt bị báo trùng (409), nên người ngoài biết được email đó đã đăng ký.
- Thư xác thực gửi qua Gmail rơi vào mục Spam của hộp thư trường, ở cả bản đóng gói trên máy và bản trên Heroku; thông báo sau khi đăng ký chưa nhắc xem mục này.
- JWT chưa có refresh token và chưa thu hồi được từng token; token lưu trong bộ nhớ cục bộ của trình duyệt nên có rủi ro nếu trang bị XSS.
- Khóa tài khoản không lưu lý do, không báo cho người bị khóa; danh sách tài khoản tối đa 50 dòng, không phân trang.

**Nghiệp vụ.**

- Không làm các chức năng mức Nên có: lọc theo hình thức học trên giao diện (FR-12), thông báo trong ứng dụng (FR-13), thống kê (FR-15), khảo sát người dùng (FR-16), quên mật khẩu (FR-23).
- Phiên có báo cáo sự cố đang mở chờ cho tới khi quản trị viên xử lý, chưa có hạn xử lý hay nhắc việc. Yêu cầu và phiên không tự hết hạn (yêu cầu đã tới thời điểm đề xuất thì không chấp nhận được nữa). Không chặn một người có hai yêu cầu hay hai phiên chồng giờ, và không kiểm hình thức của yêu cầu với hình thức học của người nhận (người nhận thấy và từ chối được).
- Quản trị viên chốt hủy thì phiên tính vào tỉ lệ hoàn thành của cả hai bên, kể cả người đã bấm hoàn thành. Đánh giá không sửa, không xóa được.
- Quản trị danh mục chưa chặn hai thao tác đồng thời (thêm "Rust" và "rust" cùng lúc; đổi nhóm và thêm quan hệ cùng lúc); chấp nhận vì hệ thống chỉ có một quản trị viên. Tìm theo tên phân biệt dấu ("an" không tìm ra "Ân").

**Kỹ thuật và giao diện.**

- Frontend chưa có test tự động; giao diện chưa thử với trình đọc màn hình thật. Gói JavaScript 564 kB (172 kB khi nén), vượt ngưỡng cảnh báo 500 kB của Vite.
- Khả năng dựng lại bản phát triển (Bảng 3.2) kiểm trên chính máy phát triển, trong thư mục và CSDL riêng. Java 21, Node.js 24, bộ nhớ đệm thư viện Maven và các image Docker đã có sẵn, nên cách kiểm này không phát hiện được lỗi chỉ gặp ở lần cài đặt đầu tiên và không đo được thời gian cài từ đầu. Chỉ chạy các lệnh PowerShell; các lệnh cho macOS / Linux trong hướng dẫn không được chạy thử. Bước đăng ký, nhận gợi ý và mở danh mục kỹ năng của lần dựng lại được kiểm qua API, không mở trên trình duyệt; giao diện của các màn hình này được kiểm trên bản Heroku.
- Giao diện ở 360 px kiểm bằng chế độ thiết bị của công cụ phát triển trên máy tính, chưa thử trên điện thoại thật. Trên Edge và Firefox chỉ kiểm 13 ô ở 360 px, chế độ tối; độ rộng 1280 px và chế độ sáng (39 ô mỗi trình duyệt) không kiểm. Thời gian tải trang đầu đo ba lần từ một máy, một mạng, không giả lập mạng chậm.
- Bản triển khai chạy một dyno 512 MB, không tự mở rộng khi đông người dùng. CSDL trên Heroku mở ra Internet, chỉ được bảo vệ bằng mật khẩu và mã hóa TLS; gói đang dùng không giới hạn được địa chỉ IP nào được kết nối. Nạp hay sửa dữ liệu phải chạy qua một dyno tạm, vì mạng của máy phát triển không tới được CSDL.
- Lượt đối chiếu code với tài liệu cho phần đánh giá, xử lý báo cáo, khóa tài khoản, kiểm thử toàn hệ thống và đóng gói do chính người làm thực hiện, chưa có review độc lập như các phần trước.

## 7.3. Hướng phát triển

- Quyết định có đổi ScheduleFit sang công thức có trần 3 khung hay không: so lại với một bản nhãn không đếm khung trùng, và khi có phiên thật thì đối chiếu điểm lịch của hai công thức với việc cặp đó có hẹn được và hoàn thành phiên không.
- Thay giả định của mô hình nhiễu bằng số đo: so lịch rảnh đã khai với giờ hẹn của các phiên đã hoàn thành, để ước lượng tỷ lệ quên khai và khai thừa.
- Thêm nguồn nhãn không do người thiết kế đặt ra, bắt đầu bằng một khảo sát nhỏ: cho 15–20 sinh viên chấm khoảng 10 cặp hồ sơ giả lập theo thang 0/1/2 ("có muốn học với người này không"), rồi đo độ khớp giữa điểm của sinh viên và quy tắc nhãn (tỷ lệ đồng ý, hệ số kappa có trọng số). Với cỡ mẫu này chỉ kết luận được quy tắc nhãn có hợp lý trong mắt nhóm sinh viên đó hay không: mẫu tiện lợi, hồ sơ giả lập, ý kiến khi khảo sát chưa phải hành vi khi dùng thật, và 20 người không đủ để so P với B1 trừ khi chênh lệch rất lớn. Muốn kiểm P thì cần người dùng thật chấm top 5 gợi ý của chính họ trên hệ thống đang chạy.
- Nhãn cho cặp trao đổi hai chiều, để đánh giá được MutualScore và cách xếp nhóm hai chiều. Nhãn này cũng phải đến từ nguồn khác người thiết kế: nếu chỉ ghép nhãn của hai chiều theo cùng quy tắc thì MutualScore, vốn ghép điểm của hai chiều, sẽ thắng sẵn như P thắng B1. Trước mắt, đo chỉ số trong từng nhóm ở mọi quy mô, nhất là N = 50 và 100.

## 7.4. Bài học kinh nghiệm

- "Test xanh" chưa đủ: chỉ khi cố ý làm hỏng code và thấy test đỏ mới biết bộ test bảo vệ được quy tắc. Bảng làm hỏng code phải chạy lại khi bộ test thay đổi, và cần một lượt đối chứng không sửa gì.
- Số mong đợi trong test nên viết bằng biểu thức lấy từ ví dụ tính tay, không chép số đã làm tròn: làm tròn tay đã sai ở chữ số thứ năm.
- Muốn phân tích độ nhạy không biến thành chọn cấu hình cho khớp nhãn thì phải chốt và commit cấu hình trên seed riêng **trước** khi chạy seed báo cáo. Một giả thuyết nên được kiểm bằng một phương án chỉ khác đúng một điểm, như P một danh sách chỉ khác P ở cách xếp nhóm.
- Thao tác đồng thời phải kiểm bằng tranh chấp chắc chắn xảy ra. Hai thao tác đổi hai cột khác nhau của cùng một dòng vẫn có thể ghi đè nhau; muốn thấy phải đọc câu SQL thật mà công cụ ánh xạ CSDL sinh ra, và test phải kiểm cả dữ liệu trong CSDL, không chỉ mã HTTP.
- Bảng phân quyền viết tay không tự cập nhật khi thêm API. Test quét đọc danh sách API của chính ứng dụng, nên API quên khai quyền làm test đỏ ngay. Lỗi riêng tư cũng có thể nằm trong câu SQL dù phản hồi đúng, nên cần đọc cả log SQL.
- Trước khi chốt một quy tắc kiểm dữ liệu, nên chạy thử hành vi thật của thư viện, vì thư viện có thể "sửa giùm" dữ liệu sai mà không báo.
- Kiểm giao diện bằng trình duyệt thật và review đọc code bổ sung cho nhau; script kiểm giao diện chỉ thấy đúng những gì nó đo, nên cần xem lại ảnh chụp của từng ca.
- Chi tiết chốt trong lúc code phải ghi ngược vào tài liệu ngay, nếu không tài liệu và code lệch dần mà test vẫn xanh. Các câu khẳng định tuyệt đối ("luôn", "chỉ", "mọi") là chỗ dễ lệch nhất.

# TÀI LIỆU THAM KHẢO

[1] K. J. Topping, "Trends in peer learning," *Educational Psychology*, vol. 25, no. 6, pp. 631–645, 2005, doi: 10.1080/01443410500345172.

[2] K. J. Topping, "The effectiveness of peer tutoring in further and higher education: A typology and review of the literature," *Higher Education*, vol. 32, no. 3, pp. 321–345, 1996, doi: 10.1007/BF00138870.

[3] Meta, "Groups," *Facebook Help Center*. [Trực tuyến]. Địa chỉ: https://www.facebook.com/help/1629740080681586 (Truy cập: 24/10/2026).

[4] Meta, "Điều khoản dịch vụ." [Trực tuyến]. Địa chỉ: https://www.facebook.com/terms.php (Truy cập: 24/10/2026).

[5] LinkedIn, "Add and remove skills on your profile," *LinkedIn Help*. [Trực tuyến]. Địa chỉ: https://www.linkedin.com/help/linkedin/answer/a549047 (Truy cập: 24/10/2026).

[6] LinkedIn, "About LinkedIn." [Trực tuyến]. Địa chỉ: https://about.linkedin.com/ (Truy cập: 24/10/2026).

[7] Tandem, "Tandem Language Exchange App." [Trực tuyến]. Địa chỉ: https://www.tandem.net/ (Truy cập: 24/10/2026).

[8] Tandem, "Everything you can do on Tandem (and why it works for language learning)," *Tandem Blog*. [Trực tuyến]. Địa chỉ: https://tandem.net/en/blog/tandem-app-overview (Truy cập: 24/10/2026).

[9] TimeRepublik, "TimeRepublik – Goodbye cash, hello community." [Trực tuyến]. Địa chỉ: https://timerepublik.com/ (Truy cập: 24/10/2026).

[10] Simbi Community Development, "Simbi." [Trực tuyến]. Địa chỉ: https://simbi.com/ (Truy cập: 24/10/2026).

[11] Simbi Community Development, "Frequently asked questions." [Trực tuyến]. Địa chỉ: https://simbi.com/faq (Truy cập: 24/10/2026).

[12] L. Pizzato, T. Rej, T. Chung, I. Koprinska, and J. Kay, "RECON: A reciprocal recommender for online dating," in *Proc. 4th ACM Conf. Recommender Systems (RecSys '10)*, 2010, pp. 207–214, doi: 10.1145/1864708.1864747.

[13] I. Palomares, C. Porcel, L. Pizzato, I. Guy, and E. Herrera-Viedma, "Reciprocal recommender systems: Analysis of state-of-art literature, challenges and opportunities towards social recommendation," *Information Fusion*, vol. 69, pp. 103–127, 2021, doi: 10.1016/j.inffus.2020.12.001.

[14] K. Järvelin and J. Kekäläinen, "Cumulated gain-based evaluation of IR techniques," *ACM Transactions on Information Systems*, vol. 20, no. 4, pp. 422–446, 2002, doi: 10.1145/582415.582418.

[15] B. Efron and R. J. Tibshirani, *An Introduction to the Bootstrap*. New York, NY, USA: Chapman & Hall, 1993.

[16] F. Wilcoxon, "Individual comparisons by ranking methods," *Biometrics Bulletin*, vol. 1, no. 6, pp. 80–83, 1945, doi: 10.2307/3001968.

[17] M. Abramowitz and I. A. Stegun, Eds., *Handbook of Mathematical Functions with Formulas, Graphs, and Mathematical Tables*. Washington, DC, USA: National Bureau of Standards, 1964.

[18] S. Holm, "A simple sequentially rejective multiple test procedure," *Scandinavian Journal of Statistics*, vol. 6, no. 2, pp. 65–70, 1979.

# PHỤ LỤC. HƯỚNG DẪN CÀI ĐẶT VÀ SỬ DỤNG

Yêu cầu: Java 21, Node.js 24, Docker Desktop. Giá trị mẫu trong .env.example chạy được ngay trên máy phát triển (các biến ở Bảng 5.5). Các bước chạy (PowerShell, từ thư mục gốc dự án):

```
copy .env.example .env
docker compose up -d                      # PostgreSQL + Mailpit (http://localhost:8025)
cd backend; .\mvnw.cmd spring-boot:run    # http://localhost:8080 (lần đầu tải thư viện, mất vài phút)
cd frontend; npm install; npm run dev     # http://localhost:5173 (mở terminal khác)
```

Đăng ký bằng email có đuôi @student.example.edu.vn; thư xác thực nằm ở Mailpit (http://localhost:8025). Tài khoản quản trị tạo lúc khởi động theo ADMIN_EMAIL, ADMIN_PASSWORD trong .env (mẫu: admin@student.example.edu.vn / change-me).

Chạy bản đóng gói trên máy bằng Docker Compose (tắt backend và Compose của môi trường phát triển trước, vì dùng chung cổng). Tạo file .env.prod theo mẫu .env.example, điền theo Bảng 5.5, rồi:

```
docker compose down
docker compose -f docker-compose.prod.yml up -d --build   # http://localhost
docker compose -f docker-compose.prod.yml down             # xong thì tắt
docker compose up -d                                       # trả lại môi trường phát triển
```

Triển khai lên Heroku (cần tài khoản Heroku đã gắn thẻ và Heroku CLI). Sau bước tạo CSDL, đặt các biến của Bảng 5.5 bằng heroku config:set, trừ DATABASE_URL, PORT, POSTGRES_* và SITE_ADDRESS (lệnh đầy đủ trong README của repo, mục "Triển khai"):

```
heroku login
heroku create skill-exchange-app --stack container --region us
heroku addons:create heroku-postgresql:essential-0 -a skill-exchange-app --wait -- --version 17
git push heroku main                         # Heroku build image rồi chạy
heroku ps:scale web=1:basic -a skill-exchange-app
```

Chạy bộ kiểm thử (cần PostgreSQL đang chạy; tạo CSDL kiểm thử một lần):

```
docker compose exec db createdb -U skillexchange skillexchange_test
cd backend; .\mvnw.cmd test
# Chỉ test lõi matching (không cần CSDL, khoảng 20 giây):
.\mvnw.cmd -q -o test "-Dtest=com.skillexchange.matching.*Test,!MatchesApiTest"
# Chỉ test thực nghiệm (không cần CSDL, vài giây):
.\mvnw.cmd -q -o test "-Dtest=com.skillexchange.evaluation.*Test"
# Build và lint frontend (đang ở backend):
cd ..\frontend; npm run build; npm run lint
```

Chạy thực nghiệm (từ backend/; giai đoạn báo cáo cần backend/ không có thay đổi chưa commit; mỗi lượt tạo thư mục thuc_nghiem/ket_qua/\<ngày\>\_\<tên\>/, thư mục đã có thì chương trình dừng):

```
.\mvnw.cmd -q compile
java -cp target/classes com.skillexchange.evaluation.EvaluationMain --giai-doan chon --ten chon-cau-hinh
java -cp target/classes com.skillexchange.evaluation.EvaluationMain --giai-doan bao-cao --ten bao-cao --trong-so lich --schedule tran3
java -cp target/classes com.skillexchange.evaluation.EvaluationMain --giai-doan bo-sung --ten bo-sung
# Phân tích sau khi chạy (hiệu chỉnh Holm, kiểm định cấu hình đã chọn), từ thư mục gốc dự án:
python thuc_nghiem/phan_tich/bo_sung_tuan_6.py
```

Dữ liệu demo: tệp demo/du_lieu_demo.sql tạo 6 sinh viên đã xác thực, có hồ sơ, lịch rảnh, hình thức học và kỹ năng. Tệp nằm ngoài Flyway và nạp tay một lần, sau khi backend đã chạy lần đầu; tệp chạy trong một giao dịch, nên thiếu bản băm mật khẩu, bản băm sai dạng hay nạp lần hai (trùng email) đều báo lỗi và CSDL không đổi. Mật khẩu không nằm trong tệp: bản băm BCrypt truyền vào lúc nạp, README ghi sẵn bản băm của mật khẩu mẫu. Bộ dữ liệu này khác dữ liệu dùng cho ảnh chụp và ví dụ tính tay ở mục 5.3.

Sáu tài khoản demo dùng chung mật khẩu mẫu demo12345, email có đuôi @student.example.edu.vn:

| Email | Dạy | Muốn học | Lịch rảnh | Hình thức | Thấy gì khi An đăng nhập |
| --- | --- | --- | --- | --- | --- |
| demo.an | Java (4), SQL (3) | Tiếng Anh (3), Figma (2) | T2 tối, T4 tối, T7 sáng | Trực tuyến | Tài khoản dùng để trình bày |
| demo.binh | Tiếng Anh (3) | Java (3) | T2 tối, T3 tối | Trực tuyến | Hai chiều, kỹ năng trùng chính xác |
| demo.chi | Canva (3) | Kotlin (2) | T4 tối, T5 chiều | Cách nào cũng được | Hai chiều, qua kỹ năng liên quan (Canva–Figma, Java–Kotlin) |
| demo.dung | Figma (4) | Guitar (2) | T7 sáng, CN sáng | Cách nào cũng được | Một chiều |
| demo.giang | Tiếng Anh (4) | Python | T3 sáng, T5 sáng | Cách nào cũng được | Không xuất hiện: lịch không trùng |
| demo.ha | Figma (3) | SQL (2) | T2 tối, T6 chiều | Gặp trực tiếp | Không xuất hiện: hình thức học xung đột |

Nạp vào CSDL của môi trường phát triển (PowerShell, từ thư mục gốc; bản băm đặt trong nháy đơn để PowerShell không đọc ký tự $ thành biến):

```
docker compose cp demo/du_lieu_demo.sql db:/tmp/du_lieu_demo.sql
docker compose exec -T db psql -U skillexchange -d skillexchange -v mat_khau_bam='<bản băm ghi ở README>' -f /tmp/du_lieu_demo.sql
```

Với bản đóng gói trên máy, thêm -f docker-compose.prod.yml sau docker compose và đổi -U, -d theo POSTGRES_USER, POSTGRES_DB của .env.prod. Trên Heroku, file nạp bằng một dyno tạm (lệnh trong README của repo, mục "Dữ liệu demo"). Bản triển khai dùng mật khẩu khác mật khẩu mẫu.
