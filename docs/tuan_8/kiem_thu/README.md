# Kiểm thử tuần 8 – Tích hợp, phân quyền và riêng tư, hiệu năng, deploy, trình duyệt

Mục đích: chứng minh hệ thống chạy đúng **khi ghép các tuần lại**, và chạy được ở môi trường thật. Tuần 3–7 kiểm từng chức năng; tuần 8 kiểm theo chiều ngang: mọi endpoint với mọi loại người gọi (NFR-01), mọi API đọc với dữ liệu riêng tư (NFR-02), luồng xuyên tuần từ đăng ký tới đánh giá, thời gian phản hồi qua HTTP (NFR-03), bản deploy và ba trình duyệt (NFR-08). Ca viết trước từ tài liệu: `ca_kiem_thu.md` (TC501–TC542).

File này viết ở Bước 0 (2026-12-04) với hai phần: **mốc** trước tuần 8 và **ma trận truy vết** yêu cầu → ca → test của tuần 3–7. Hai mục "Làm hỏng code" và "Kiểm thủ công" ở cuối file điền dần sau mỗi bước, như tuần 7. Các mục còn lại (kết quả, đối chiếu D116–D132, giới hạn) điền ở việc kiểm tra cuối tuần (kế hoạch tuần 8, mục 4).

## Các file

| File | Nội dung |
| --- | --- |
| `ca_kiem_thu.md` | 42 ca viết từ tài liệu trước khi code (TC501–TC542) |
| `anh/` | Ảnh của NFR-08 và các ô không đạt (D128); tạo ở Bước 6 |

## Mốc trước tuần 8 (D117)

Chạy ngày 2026-12-04 trên commit `09913ee`, máy dev, PostgreSQL 17.11 trong Docker.

| Kiểm tra | Lệnh | Kết quả |
| --- | --- | --- |
| Test backend | `cd backend; .\mvnw.cmd test` | 557/557 đạt, 0 lỗi |
| Build frontend | `cd frontend; npm run build` | Đạt; gói JavaScript 563.81 kB (gzip 172.04 kB), Vite cảnh báo vượt 500 kB như tuần 6–7 |
| Lint frontend | `npm run lint` | Đạt, oxlint không báo lỗi nào |
| Ràng buộc DB tuần 2 | `docs/tuan_2/kiem_thu/test_constraints.sql` trên DB tạm `design_test` (cách chạy ở README kiểm thử tuần 2) | 94/94 PASS |
| `LC_CTYPE` của DB dev | `SELECT datctype FROM pg_database WHERE datname = current_database()` | `en_US.utf8` (D119; `SHOW lc_ctype` không chạy trên PostgreSQL 17) |

Mốc để kiểm "không sửa test cũ": `git diff --diff-filter=M 09913ee HEAD -- backend/src/test` phải rỗng ở cuối tuần 8.

## Ma trận truy vết (tuần 3–7)

**Cách dựng.** Một script tạm (không đưa vào repo) đọc các dòng ca của `docs/tuan_{3..7}/kiem_thu/ca_kiem_thu.md`, các dòng quyết định của `Quyet_dinh_tuan_{3..7}.md` và mọi `@DisplayName` trong `backend/src/test/java`. Yêu cầu của một ca lấy từ ba nguồn: mã FR, NFR ghi thẳng trong ca; mã D trong cột Nguồn, tra ra mã FR, NFR mà quyết định đó nhắc tới (bỏ các D chỉ nói phạm vi tuần: D31, D52, D86, D102); và từ khóa API của ca (ví dụ `/api/matches` → FR-04). Một ca có thể thuộc nhiều yêu cầu. "Số test" đếm các test mang mã của những ca đó, kể cả test mang mã D. Vì yêu cầu được suy ra một phần theo từ khóa, số ca chỉ để thấy chỗ trống, không dùng làm chỉ số.

**Tổng:** 350 ca của tuần 3–7 (311 tự động, 39 thủ công); 528 test có `@DisplayName`, trong đó 353 mang mã TC, 160 mang mã D. Không có test ghi mã TC không có trong ca; không có ca tự động nào thiếu test.

### Yêu cầu → ca → test

| Yêu cầu | Số ca | Ca tự động | Ca thủ công | Số test | Tuần 8 |
| --- | --- | --- | --- | --- | --- |
| FR-01 | 49 | TC01–TC03, TC05–TC08, TC11, TC32–TC36, TC38–TC44, TC65, TC68–TC73, TC75, TC77–TC78, TC80, TC85–TC87, TC89–TC91, TC176, TC250, TC338, TC350, TC408, TC432–TC433 | TC04, TC31, TC74, TC308–TC309 | 49 | TC513, TC524 (thư thật) |
| FR-02 | 50 | TC16–TC29, TC38, TC45–TC59, TC62–TC64, TC66, TC69, TC73, TC79, TC82–TC84, TC93, TC177, TC432–TC433, TC438 | TC31, TC303–TC304, TC306–TC307 | 52 | TC513, TC525 |
| FR-03 | 31 | TC12–TC15, TC25–TC29, TC52–TC58, TC62, TC79, TC82–TC84, TC92–TC93, TC177, TC204, TC252–TC255 | TC31, TC181 | 34 | TC513, TC516 |
| FR-04 | 52 | TC104–TC108, TC110–TC125, TC131, TC133–TC135, TC137, TC140–TC142, TC204, TC236, TC240–TC242, TC260, TC325, TC345, TC415, TC417–TC418, TC428, TC432–TC433, TC436 | TC179–TC181, TC184, TC307, TC309–TC310, TC356 | 59 | TC513–TC516 |
| FR-05 | 7 | TC328, TC337–TC338 | TC357–TC359, TC441 | 3 | TC513, TC526 |
| FR-06 | 19 | TC338–TC343, TC347–TC350, TC354, TC401, TC421–TC422, TC426 | TC360, TC439–TC441 | 16 | TC513–TC515, TC526 |
| FR-07 | 23 | TC340, TC355, TC401–TC415, TC417–TC418, TC427–TC428, TC436 | TC442 | 25 | TC513, TC515 |
| FR-08 | 26 | TC251–TC261, TC324, TC331, TC350, TC409, TC430–TC433, TC435–TC438 | TC264, TC308, TC444 | 25 | TC514, TC516, TC527 |
| FR-09 | 19 | TC351–TC354, TC419–TC429 | TC360, TC440, TC443, TC445 | 16 | TC515 |
| FR-10 | 20 | TC75–TC76, TC158, TC411–TC416, TC436 | TC180, TC182–TC184, TC304, TC306, TC308, TC356, TC442 | 11 | TC508 |
| FR-11 | 34 | TC141, TC201–TC204, TC209, TC211–TC219, TC221–TC233, TC237, TC239, TC242, TC245 | TC179, TC356 | 40 | – (xong ở tuần 5) |
| FR-12 | 0 | – | – | 0 | Không làm (D116) |
| FR-13 | 0 | – | – | 0 | Không làm (D116) |
| FR-14 | 3 | – | TC359–TC361 | 0 | – (xong ở tuần 7, D102) |
| FR-15 | 0 | – | – | 0 | Không làm (D116) |
| FR-16 | 0 | – | – | 0 | Không làm (D116) |
| FR-23 | 0 | – | – | 0 | Không làm (D116) |
| NFR-01 | 40 | TC37, TC44, TC60–TC71, TC73, TC75, TC77, TC85, TC90, TC173–TC176, TC250, TC322, TC328–TC329, TC338, TC340, TC348, TC350, TC407–TC408, TC414, TC426, TC432, TC435, TC438 | TC444 | 45 | TC501–TC507, TC514 |
| NFR-02 | 35 | TC16–TC17, TC19, TC47, TC76, TC156, TC172, TC311, TC313, TC315, TC336–TC337, TC339–TC340, TC351, TC355, TC401, TC412, TC419–TC422, TC426, TC430–TC431, TC435 | TC182, TC301, TC308–TC310, TC359, TC443–TC444 | 26 | TC508–TC512, TC526 |
| NFR-03 | 2 | TC246 (trong bộ nhớ) | TC249 | 1 | TC517–TC521 (qua HTTP) |
| NFR-04 | 6 | TC107, TC124, TC126, TC141, TC227, TC232 | – | 11 | – |
| NFR-05 | 0 | – | – | 0 | – (xem xét code: tầng và package, CLAUDE.md) |
| NFR-06 | 13 | TC141, TC201–TC204, TC209, TC223, TC233, TC237, TC239, TC242, TC245–TC246 | – | 19 | TC517 |
| NFR-07 | 0 | – | – | 0 | Tuần 9 (D116); tuần 8 viết hướng dẫn deploy (D122) |
| NFR-08 | 14 | – | TC184, TC264, TC301, TC304, TC306, TC308–TC310, TC358, TC360, TC439, TC442–TC444 | 0 | TC531–TC533 (ba trình duyệt) |
| NFR-09 | 9 | TC144 | TC179, TC301, TC308–TC310, TC439–TC440, TC442 | 1 | TC535–TC542 |

**Chỗ trống thấy được:**
- NFR-01 và NFR-02 đã có nhiều ca, nhưng mỗi ca chỉ kiểm vài endpoint của tuần mình. Chưa có ca nào đi qua **mọi** endpoint với **mọi** loại người gọi, nên một endpoint quên phân quyền vẫn có thể lọt: nhóm A và B của tuần 8.
- NFR-03 mới đo trong bộ nhớ (D61): nhóm D.
- NFR-08 chỉ kiểm trên Chrome: nhóm F.
- Các FR "Nên có" (FR-12, FR-13, FR-15, FR-16, FR-23) không có ca: không làm, ghi hạn chế (D116, D132).
- NFR-05 không có ca: là yêu cầu về cấu trúc code (tầng, package), kiểm bằng xem xét code và quy ước trong CLAUDE.md.

### Spec 7.1 (30 nhóm unit test) → ca

Ánh xạ chọn tay theo nội dung ca (script chỉ ghép theo từ khóa nên còn ghép nhầm). Test là các test mang mã của ca ghi trong cột "Ca".

| Mục spec 7.1 | Ca |
| --- | --- |
| 1.1 Không tự gợi ý chính mình | TC127 |
| 1.2 Chưa xác thực hoặc bị khóa không xuất hiện | TC128, TC129, TC154, TC170 |
| 1.3 Admin không xuất hiện | TC130, TC154 |
| 1.4 Kỹ năng ẩn vẫn được tính | TC153, TC162, TC168, TC324 |
| 1.5 Lịch không trùng bị loại | TC132 |
| 1.6 Xung đột hình thức bị loại | TC132 |
| 1.7 Chưa khai lịch, hình thức: trung tính 0.5 | TC133 |
| 2.1 Sim: trùng 1.0 > liên quan 0.5 > 0 | TC101–TC103 |
| 2.2 Thành phần và điểm tổng trong [0, 1] | TC141 |
| 2.3 Người mới Reputation 0.5 | TC120, TC151 |
| 2.4 Không chia cho 0, không NaN | TC107, TC124, TC141 |
| 2.5 CompletionRate: mẫu số theo trạng thái | TC122–TC124, TC155, TC345, TC428 |
| 2.6 Reputation: thiếu dữ liệu, một đánh giá, nhiều phiên | TC120–TC125 |
| 3.1 Chỉ một chiều thì không vào hai chiều | TC136 |
| 3.2 Bằng điểm xếp theo mã | TC138, TC139 |
| 4.1 Một nhãn theo thác nước; nhãn 0, 1, 2; bị loại | TC211–TC221, TC223 |
| 4.2 Nhãn tính trên giá trị thật | TC216, TC222 |
| 4.3 Precision@5, NDCG@5 khớp ví dụ tính tay | TC224–TC229 |
| 4.4 Cùng seed cùng dữ liệu; không nhiễu thì bằng nhau | TC201, TC205 |
| 5.1 Hoàn thành hai bước, không tự hủy | TC343, TC349 |
| 5.2 Chỉ người tham gia phiên `COMPLETED` đánh giá, một lần | TC405–TC407 |
| 5.3 Lỗi khi chốt, sinh viên gọi API quản trị, khóa sai | TC423, TC424, TC426, TC434, TC435 |
| 5.4 Người đã bấm hoàn thành bấm lần hai | TC343 |
| 5.5 Hủy phiên `WAITING_CONFIRMATION` | TC347, TC354 |
| 5.6 Thao tác trên trạng thái cuối | TC329, TC347, TC352, TC424 |
| 5.7 Bắt đầu sớm hơn 15 phút; chấp nhận khi đã tới giờ | TC341, TC330 |
| 5.8 Báo cáo sai trạng thái hoặc trùng; xác nhận khi có báo cáo mở | TC352–TC354 |
| 5.9 Sai vai trò yêu cầu; người ngoài thao tác phiên | TC328, TC348, TC407 |
| 5.10 API yêu cầu không trả liên hệ; `PENDING` không trả địa điểm/link cho người nhận | TC336, TC337, TC340 |
| 5.11 Hồ sơ công khai không có email, số điện thoại, liên hệ | TC76, TC158, TC172, TC412 |

Cả 30 mục đều có ít nhất một ca tự động. Nhóm 5 (trạng thái và quyền) được tuần 8 kiểm thêm theo chiều ngang ở TC501–TC507 (mọi endpoint) và TC513–TC516 (luồng xuyên tuần).

## Làm hỏng code, test phải đỏ

Mỗi lần làm hỏng chạy trong lúc làm từng bước (D117): sửa code, chạy lớp test liên quan, đọc test đỏ, trả code về nguyên văn (`git checkout` file đó, kiểm `git diff -- backend/src/main` rỗng).

| Bước | Ngày | Làm hỏng | Test đỏ |
| --- | --- | --- | --- |
| 3 | 2026-12-05 | `SecurityConfig` bỏ quy tắc `/api/admin/**` → `hasRole("ADMIN")` | TC505: 42/84 lượt (Dung, An, Chi gọi được cả 14 endpoint admin, ví dụ #32 nhận 201 thay 403) |
| 3 | 2026-12-05 | `AccountStatusFilter` bỏ qua tài khoản `LOCKED` | TC502: 10/60 lượt, đúng cột Em `LOCKED` của cả 10 dòng nhóm User (200 thay 403) |
| 3 | 2026-12-05 | Thêm `GET /api/ping-lam-hong` vào `SkillController` (endpoint mới chưa có trong bảng 5.1) | TC506: "endpoint có trong ứng dụng mà thiếu trong bảng 5.1: [GET /api/ping-lam-hong]" (thêm ngoài kế hoạch, để chứng minh cơ chế bắt endpoint quên phân quyền) |
| 3 | 2026-12-05 | Thêm `phone` vào `PublicProfileResponse` | TC508, TC509: "GET /api/users/1 lộ 0911222333" |
| 4 | 2026-12-05 | `MatchingDataRepository.findRatingsReceived` trả map rỗng, không đọc `reviews` | TC513: "(6) Reputation của Bình" khác 0.7 × (5 − 1) / 4 + 0.3 × 1; TC514–TC516 vẫn xanh |
| 5 | 2026-12-05 | `PerfSeedWriter` ghi `trueLevel` thay `declaredLevel` | TC518 `tc518_chosenUserGetsDeclaredValues` |
| 5 | 2026-12-05 | `LatencyStats.p95Ms` bỏ `+ 99` (lấy phần nguyên thay vì làm tròn lên) | TC519 (b): `ArrayIndexOutOfBounds` với một lần đo; TC520 đối chứng đỏ vì p95 sai |
| 5 | 2026-12-05 | `PerfMain.run` bỏ dòng kiểm thư mục kết quả đã có | TC520 `tc520_runStopsBeforeAnyLogin`: công cụ đã gọi API |

## Kiểm thủ công

| Ca | Ngày | Cách chạy | Kết quả |
| --- | --- | --- | --- |
| TC512 | 2026-12-05 | `.\mvnw.cmd -q test "-Dtest=AdminReportApiTest#tc419*+tc420*" "-Dlogging.level.org.hibernate.SQL=DEBUG"`, trước và sau khi sửa `IncidentReportRepository` (D125); lọc các câu `select ... from incident_reports ... join users` trong log | **Trước:** câu danh sách (`where (? is null or ir1_0.status=?) order by ...`) đọc `u2_0.phone`, `u2_0.contact_info`, `u3_0.phone`, `u3_0.contact_info`, `es1_0.location_or_link`. **Sau:** câu danh sách có `cast(null as varchar)` ở đúng 5 vị trí đó và không đọc cột nào trong năm cột; câu chi tiết (`where ir1_0.id=?`) vẫn đọc đủ năm cột. TC419, TC420 xanh. **Đạt** |
| TC521 | 2026-12-05 | Tạo DB `skillexchange_perf`, chạy backend với `POSTGRES_DB=skillexchange_perf` cho Flyway tạo bảng, nạp file SQL của `PerfSeedWriter`, chạy `PerfMain` (các bước ở Javadoc của `PerfMain`), commit `6e9b0a9` | Thư mục `thuc_nghiem/ket_qua/2026-12-05_nfr03_e2e/` có `README.md`, `metrics.csv` (2 dòng), `per_user.csv` (1000 dòng), `log.txt`. Mọi lời gọi trả 200. Trung bình 29.253 ms, p95 43.133 ms, dưới ngưỡng 2 giây. Số đã đưa vào `docs/ket_qua.md` bảng 15, cạnh bảng 7. **Đạt** |
