# Kiểm thử tuần 8 – Tích hợp, phân quyền và riêng tư, hiệu năng, deploy, trình duyệt

Mục đích: chứng minh hệ thống chạy đúng **khi ghép các tuần lại**, và chạy được ở môi trường thật. Tuần 3–7 kiểm từng chức năng; tuần 8 kiểm theo chiều ngang: mọi endpoint với mọi loại người gọi (NFR-01), mọi API đọc với dữ liệu riêng tư (NFR-02), luồng xuyên tuần từ đăng ký tới đánh giá, thời gian phản hồi qua HTTP (NFR-03), bản deploy và ba trình duyệt (NFR-08). Ca viết trước từ tài liệu: `ca_kiem_thu.md` (TC501–TC544; TC543, TC544 thêm sau khi kiểm tay TC537, TC540).

File này viết ở Bước 0 (2026-12-04) với hai phần: **mốc** trước tuần 8 và **ma trận truy vết** yêu cầu → ca → test của tuần 3–7. Hai mục "Làm hỏng code" và "Kiểm thủ công" điền dần sau mỗi bước, như tuần 7. Các mục kết quả, đối chiếu D116–D132 và giới hạn điền ở lượt kiểm tra cuối tuần (kế hoạch tuần 8, mục 4). Lượt đầu chạy ngày 2026-12-07 cho mọi phần không cần máy chủ. TC523 (bản prod trên máy dev, Gmail thật) chạy cùng ngày, sau khi có App Password. **Chưa xong:** deploy và smoke test (Bước 2, TC524–TC530), NFR-08 trên ba trình duyệt (Bước 6, TC531–TC534). Các ca này chạy xong thì điền vào "Kiểm thủ công" và sửa các mục liên quan.

## Các file

| File | Nội dung |
| --- | --- |
| `ca_kiem_thu.md` | 44 ca: 42 ca viết từ tài liệu trước khi code (TC501–TC542), cộng TC543, TC544 viết trước khi sửa các lỗi tìm ra lúc kiểm tay |
| `backend/src/test/java/com/skillexchange/common/PermissionMatrixTest.java`, `PrivacySweepTest.java`, `PermissionWorld.java` | Quét phân quyền và riêng tư (nhóm A, B); `PermissionWorld` dựng dữ liệu chung của hai lớp |
| `backend/src/test/java/com/skillexchange/common/ConfigFromEnvTest.java` | Biến môi trường mới của D121, cả hai chiều có đặt và không đặt |
| `backend/src/test/java/com/skillexchange/scenario/ScenarioTest.java` | Kịch bản xuyên tuần K1–K4 (nhóm C) |
| `backend/src/test/java/com/skillexchange/perf/` | Công cụ đo NFR-03 (`PerfSeedWriter`, `PerfMain`, ...) và unit test của nó (nhóm D) |
| `backend/src/test/java/com/skillexchange/admin/CatalogSnapshots.java` | Mở `CatalogSnapshot` của tuần 5 cho package `common`, vì D117 không cho sửa file test cũ |
| `ket_qua.txt` | Kết quả lần chạy gần nhất: mỗi lớp test một dòng `Tests run`, cộng dòng tổng |
| `du_lieu_nfr08.sql` | Dữ liệu cho các ô NFR-08 trên bản Heroku: yêu cầu chờ, phiên ở bốn trạng thái, đánh giá, báo cáo sự cố (quyết định tuần 9, D147); chạy trong dyno tạm trước mỗi lượt trình duyệt |
| `anh/` | Ảnh của NFR-08 (D128): S05, S09 ở 360 px chế độ tối của Chrome (TC531), Edge (TC532), Firefox (TC533). Không có ô nào không đạt |

## Cách chạy lại

```powershell
# C:\DACN, Docker đang chạy; DB test tạo một lần (D39):
docker compose up -d
cd backend
.\mvnw.cmd test

# Máy thiếu RAM: chạy theo 5 nhóm, mỗi nhóm một lệnh ở tiền cảnh (cách đã dùng ngày 2026-12-07).
# Ghép kết quả các nhóm tương đương một lượt cả bộ, vì mỗi lớp @SpringBootTest tự xóa DB trước mỗi test.
.\mvnw.cmd -q test "-Dtest=com.skillexchange.matching.*Test,com.skillexchange.evaluation.*Test,com.skillexchange.perf.*Test"
.\mvnw.cmd -q test "-Dtest=com.skillexchange.auth.*Test,com.skillexchange.user.*Test,com.skillexchange.skill.*Test,com.skillexchange.review.*Test"
.\mvnw.cmd -q test "-Dtest=com.skillexchange.exchange.*Test,com.skillexchange.admin.*Test"
.\mvnw.cmd -q test "-Dtest=com.skillexchange.common.*Test,com.skillexchange.scenario.*Test"
.\mvnw.cmd -q test "-Dtest=com.skillexchange.BackendApplicationTests"
# Cộng kết quả: đếm trong target\surefire-reports\TEST-*.xml (xóa thư mục này trước nhóm đầu)

# Chỉ test của tuần 8:
.\mvnw.cmd test "-Dtest=PermissionMatrixTest,PrivacySweepTest,ConfigFromEnvTest,ScenarioTest,com.skillexchange.perf.*Test"
```

Frontend: `cd frontend; npm run build; npm run lint`. Lượt đo NFR-03 (TC521): các bước ở Javadoc của `PerfMain`.

Các dòng `ERROR` trong log lúc chạy test là **cố ý**, như tuần 7: `Application run failed` của `AdminInitializerTest` (khởi động thiếu, sai tài khoản admin để kiểm ứng dụng dừng lại), và các dòng `violates ... constraint` của test ghi dữ liệu sai để chứng minh DB tự chặn.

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
| NFR-09 | 9 | TC144 | TC179, TC301, TC308–TC310, TC439–TC440, TC442 | 1 | TC535–TC544 |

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

## Kết quả

**948/948 test đạt** (2026-12-07, PostgreSQL 17.11, chạy theo 5 nhóm lớp như mục "Cách chạy lại"; `ket_qua.txt`). Con số gồm:
- 557 test của mốc trước tuần 8;
- 391 test thêm ở tuần 8: `PermissionMatrixTest` 368 lượt, `PrivacySweepTest` 4, `ConfigFromEnvTest` 2, `ScenarioTest` 4, package `perf` 13 (`PerfSeedWriterTest` 6, `LatencyStatsTest` 4, `PerfMainTest` 3).

Frontend: `npm run build` và `npm run lint` không lỗi (2026-12-07, sau 12 commit sửa giao diện của Bước 7: 8 ca của D129, chữ ẩn của menu trên điện thoại tìm ra ở TC542, và 3 lỗi tìm ra khi kiểm tay). Gói JavaScript chính 563.90 kB (gzip 172.13 kB), như mốc; Vite vẫn cảnh báo vượt 500 kB (không tách gói, D128).

NFR-03 end-to-end (TC521): trung bình 29.253 ms, p95 43.133 ms với 1.000 người, **đạt** (ngưỡng p95 2 giây). Số ở `docs/ket_qua.md` bảng 15.

Các điều kiện của cả tuần (kế hoạch tuần 8, mục 4), kiểm 2026-12-07:

| Điều kiện | Kết quả |
| --- | --- |
| `.\mvnw.cmd test` xanh toàn bộ | 948/948 |
| `npm run build`, `npm run lint` không lỗi | Đạt |
| Không sửa file test đã có | `git diff --diff-filter=M 09913ee HEAD -- backend/src/test` rỗng. 15 file test mới; `ExchangeTestData`, `TestAccounts` không đổi |
| Không đổi logic `matching/`, `evaluation/` | `git diff 09913ee HEAD` rỗng ở code chính của hai module |
| Không thêm migration | `git diff 09913ee HEAD -- backend/src/main/resources/db` rỗng; vẫn chỉ có `V1__init.sql`, `V2__seed_skills.sql`. Bộ kiểm thử ràng buộc tuần 2 không chạy lại vì lược đồ không đổi so với mốc (94/94) |
| Truy vết ca → test | Đủ 19/19 ca tự động (TC501–TC511, TC513–TC520), bảng dưới |
| Làm hỏng code thì test đỏ | 9/9 lần; cả 7 lớp test mới đều có ít nhất một lần (mục "Làm hỏng code") |
| Ca thủ công, ca lệnh | Đạt: TC512, TC521, TC522, TC523, TC535–TC544 (TC540 đạt khi chạy lại, sau khi sửa lỗi tìm ra ở lượt đầu). TC524–TC534 chưa chạy được ở tuần 8 (chưa có URL thật); chạy ở tuần 9 trên Heroku (D146), 2026-12-10 tới 2026-12-13: **đều đạt**, kết quả ở mục "Kiểm thủ công" |
| Đối chiếu code với D116–D133 | Code khớp; D122 (smoke test) và D128 (trình duyệt) chạy ở tuần 9 trên Heroku (D146): đạt; D133 (AWS EC2) thay bằng D142 (Heroku) (mục "Đối chiếu") |

### Truy vết ca → test (tuần 8)

| Ca | Test | Số test / lượt |
| --- | --- | --- |
| TC501 | `PermissionMatrixTest.tc501_publicEndpointsIgnoreToken` (4 endpoint × 6 người gọi) | 24 |
| TC502 | `PermissionMatrixTest.tc502_userEndpoints` (10 × 6) | 60 |
| TC503 | `PermissionMatrixTest.tc503_activeEndpoints` (7 × 6) | 42 |
| TC504 | `PermissionMatrixTest.tc504_participantEndpoints` (10 × 6) | 60 |
| TC505 | `PermissionMatrixTest.tc505_adminEndpoints` (14 × 6) | 84 |
| TC506 | `PermissionMatrixTest.tc506_tableMatchesApplicationEndpoints` | 1 |
| TC507 | `PermissionMatrixTest.tc507_blockedWritesChangeNothing` (mọi ô ghi bị chặn) | 97 |
| TC508–TC511 | `PrivacySweepTest`, mỗi ca một test | 4 |
| TC512 | Thủ công (log SQL) | – |
| TC513–TC516 | `ScenarioTest`, mỗi kịch bản một test | 4 |
| TC517 | `PerfSeedWriterTest` | 1 |
| TC518 | `PerfSeedWriterTest` | 5 |
| TC519 | `LatencyStatsTest` | 4 |
| TC520 | `PerfMainTest` | 3 |
| TC521 | Thủ công (lượt đo) | – |
| TC522 | Lệnh (toàn bộ test) và `ConfigFromEnvTest` (D121, 2 test) | – |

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
| 1 | 2026-12-07 | `application.yml` trả URL của DB về `localhost` ghi cứng như trước tuần 8 (bỏ `${POSTGRES_HOST:localhost}`) | `ConfigFromEnvTest.d121_serverVariablesOverrideDefaults`: mong đợi `jdbc:postgresql://db:5432/skillexchange`, nhận `...//localhost:5432/...`. Làm bù ở lượt kiểm tra cuối tuần: lớp này thêm ở Bước 1 mà chưa có lần làm hỏng nào như D117 đòi |

## Kiểm thủ công

| Ca | Ngày | Cách chạy | Kết quả |
| --- | --- | --- | --- |
| TC512 | 2026-12-05 | `.\mvnw.cmd -q test "-Dtest=AdminReportApiTest#tc419*+tc420*" "-Dlogging.level.org.hibernate.SQL=DEBUG"`, trước và sau khi sửa `IncidentReportRepository` (D125); lọc các câu `select ... from incident_reports ... join users` trong log | **Trước:** câu danh sách (`where (? is null or ir1_0.status=?) order by ...`) đọc `u2_0.phone`, `u2_0.contact_info`, `u3_0.phone`, `u3_0.contact_info`, `es1_0.location_or_link`. **Sau:** câu danh sách có `cast(null as varchar)` ở đúng 5 vị trí đó và không đọc cột nào trong năm cột; câu chi tiết (`where ir1_0.id=?`) vẫn đọc đủ năm cột. TC419, TC420 xanh. **Đạt** |
| TC521 | 2026-12-05 | Tạo DB `skillexchange_perf`, chạy backend với `POSTGRES_DB=skillexchange_perf` cho Flyway tạo bảng, nạp file SQL của `PerfSeedWriter`, chạy `PerfMain` (các bước ở Javadoc của `PerfMain`), commit `6e9b0a9` | Thư mục `thuc_nghiem/ket_qua/2026-12-05_nfr03_e2e/` có `README.md`, `metrics.csv` (2 dòng), `per_user.csv` (1000 dòng), `log.txt`. Mọi lời gọi trả 200. Trung bình 29.253 ms, p95 43.133 ms, dưới ngưỡng 2 giây. Số đã đưa vào `docs/ket_qua.md` bảng 15, cạnh bảng 7. **Đạt** |
| TC522 | 2026-12-07 | `.env` của máy dev không có biến mới nào của D121 (chỉ kiểm tên biến bằng `grep`, không đọc giá trị); chạy toàn bộ test theo 5 nhóm (mục "Cách chạy lại") | 948/948 đạt, gồm 557 test cũ: giá trị mặc định giữ đúng hành vi cũ. `ConfigFromEnvTest` kiểm thêm chiều có đặt biến. **Đạt** |
| TC523 | 2026-12-07 | `.env.prod` có Gmail riêng của dự án và App Password. Script chỉ in biến có giá trị hay không và độ dài App Password, không in giá trị. Các biến khác: `ALLOWED_EMAIL_DOMAINS=vnu.edu.vn`, `SITE_ADDRESS=:80`, `FRONTEND_URL=http://localhost`. Đếm số dòng 13 bảng của DB dev; `docker compose down`; `docker compose -f docker-compose.prod.yml build` rồi `up -d` (backend khởi động sau khoảng 12 giây). `curl` các đường dẫn; `Test-NetConnection` tới 8080, 5432, 80. Người dùng đăng ký bằng email trường thật ở `http://localhost/register`, bấm link trong thư, đăng nhập, bấm F5 ở `/matches`. Xong thì `down` bản prod, `docker compose up -d`, đếm lại DB dev | `/`, `/matches`, `/sessions/1`, `/register` trả 200 cùng `index.html`, không ra 404 của Caddy. `/api/me` khi chưa đăng nhập trả 401 `application/problem+json`. File JS chính trả về dạng nén (`Content-Encoding: zstd`). 8080 và 5432 đóng, 80 mở. Thư tới ngay nhưng **nằm trong mục Spam**. Bấm link thì xác thực thành công; đăng nhập được; F5 ở `/matches` ra trang của ứng dụng. Log backend không có lỗi gửi thư. DB dev: số dòng của 13 bảng trùng với lúc trước. **Đạt** |
| TC541 | 2026-12-07 | `grep -rn "chart" frontend/src` sau commit `09359de` | Không còn dòng nào: 5 biến `--chart-*` và 5 dòng `--color-chart-*` đã xóa khỏi `index.css`, không file nào dùng. **Đạt** |
| TC542 | 2026-12-07 | `grep -rn "Close" frontend/src`, bỏ qua tên component và prop (`DialogClose`, `SheetClose`, `showCloseButton`, ...) | Lượt đầu còn chữ `Close` ẩn ở nút đóng của `ui/sheet.tsx`. Nút này đang bị `[&>button]:hidden` của menu trên điện thoại ẩn đi, nên chưa ai thấy. Cùng lúc tìm ra tiêu đề và mô tả ẩn của menu trên điện thoại vẫn là tiếng Anh ("Sidebar", "Displays the mobile sidebar."), mà trình đọc màn hình đọc ra khi mở menu. Đã sửa cả ba (`ec49c56`); `DialogFooter` ghi "Đóng" (`aace3ac`). Lượt sau không còn chữ "Close" nào hiện cho người dùng. **Đạt** |
| TC535 | 2026-12-07 | S04 (An) và A01 (admin). Đọc tên trợ năng bằng cây Accessibility của extension Claude in Chrome và thuộc tính `aria-label` trong DOM, không mở bảng Accessibility của DevTools | S04: hai ô tên "Chọn kỹ năng để thêm vào: Kỹ năng tôi có thể dạy" và "… Kỹ năng tôi muốn học". A01: 6 nút "Đổi tên nhóm" có 6 tên khác nhau, mỗi tên chứa tên nhóm của nút ("Đổi tên nhóm Âm nhạc" … "Đổi tên nhóm Thiết kế"). **Đạt** |
| TC536 | 2026-12-07 | An mở `/users/3/request?type=TWO_WAY` (3 là Bình). Giao diện không có link đi thẳng từ S07 sang S07, nên bước "tới `?type=ONE_WAY`" giả bằng `history.pushState` cộng `PopStateEvent`: React Router đổi trang như khi bấm link, không tải lại trang. Sau đó bấm Back, Forward thật của trình duyệt | Loại đang chọn: `TWO_WAY`, sang `ONE_WAY` sau khi tới, về `TWO_WAY` sau Back, lại `ONE_WAY` sau Forward. Cả lượt vẫn là một trang, không tải lại. **Đạt** |
| TC537 | 2026-12-07 | (a) Bình đang ở tab "Đã gửi", sang tab "Đã nhận" và chấp nhận yêu cầu `TWO_WAY` của An, rồi bấm Back về `box=sent`. Sau đó hủy yêu cầu Bình đã gửi cho An và bấm "Yêu cầu" trên thanh bên. (b) Mạng chậm giả bằng cách bọc `window.fetch` trong trang: lệnh chấp nhận của Chi chậm 2 giây, của Giang 6 giây; bấm hai thẻ liên tiếp. (c) So "Bạn học/Bạn dạy" của yêu cầu An→Bình ở S08 với S09 (chi tiết phiên và danh sách phiên), phía Bình rồi phía An | (a) Thông báo "Đã chấp nhận…" mất khi Back về `box=sent`. "Đã hủy yêu cầu." mất khi về `/requests` bằng thanh bên. Bấm sang tab khác cũng làm mất thông báo. (b) Ở giây thứ 3, thẻ của Chi đã xong (200 sau 2078 ms) mà hai nút của thẻ Giang vẫn khóa. Thẻ Giang xong ở giây thứ 6. (c) Bình học Tiếng Anh, dạy Java; An học Java, dạy Tiếng Anh. Cả ba chỗ ghi giống nhau ở mỗi phía. **Đạt**. Tìm thêm lỗi 1 (mục dưới): phải bấm Back hai lần mới về tab trước. **Kiểm lại (a) sau khi sửa lỗi 1** (`681bf1d`), với yêu cầu mới Giang→Bình tạo qua API: thông báo "Đã chấp nhận…" ở tab "Đã nhận" mất sau **một** lần Back về `box=sent`. **Đạt** |
| TC538 | 2026-12-07 | Bọc `fetch` cho `GET /api/requests` chậm 6 giây, sang S08 bằng thanh bên, đọc cây Accessibility của extension trong lúc khung chờ còn hiện | Cây có một nút `status` tên "Đang tải yêu cầu" (`role="status"`, `aria-busy="true"`). Khung chờ biến mất khi danh sách về. **Đạt** |
| TC539 | 2026-12-07 | Cửa sổ Chrome chỉ cho trang rộng 1034 px vì panel của extension chiếm phần còn lại. Vì vậy mở app trong một `iframe` cùng nguồn rộng 1280 px; breakpoint tính theo bề rộng iframe. Bấm chuột vào trang rồi nhấn Ctrl+B, sau đó bấm vào ô "Họ tên" rồi nhấn Ctrl+B. Một bộ nghe `keydown` xác nhận sự kiện mang `ctrlKey: true` | Sau cả hai lần, thanh bên vẫn `data-state="expanded"`, rộng 256 px. Ở 1280 px không có nút nào bấm chuột mà ẩn được thanh bên: nút "Mở menu" chỉ hiện dưới 768 px, và không có thanh kéo (`rail`). **Đạt**. Lúc gửi phím, công cụ chèn chữ "b" vào ô "Họ tên"; form không được lưu |
| TC540 | 2026-12-07 | Kỹ năng tên 100 ký tự, trong đó có một từ 63 ký tự không có khoảng trắng; admin thêm qua API, Giang khai dạy. Chi mở S10 trong `iframe` rộng 360 px, chọn kỹ năng này ở ô "Kỹ năng người đó dạy", bấm "Tìm". Đo lại cùng trạng thái ở 640, 1024 và 1280 px | Badge ở kết quả đúng như D129 (4): tên xuống 4 dòng, đọc được hết, nằm trong thẻ. **Không đạt** ở form lọc phía trên (lỗi 2): ở 360 px, ba ô của form rộng tới 810 px trong thẻ 344 px. Phần thừa bị cắt, kể cả chữ "Tìm" trên nút. Ở 1024 px cả trang cuộn ngang. Trong danh sách để chọn, từ dài cũng bị cắt (lỗi 3). **Chạy lại sau khi sửa** (`ccf4c4a`, `838d5d0`): form nằm trong thẻ, ô lọc cắt tên bằng "…", nút "Tìm" hiện đủ chữ; badge kết quả xuống 4 dòng, đọc hết tới "(3)"; trang không cuộn ngang. **Đạt** |
| TC543 | 2026-12-07 | Sau `681bf1d`. Bình mở S08 ở `box=received`; đếm số lần gọi `history.pushState` (React Router ghi mỗi mục lịch sử qua hàm này) và `history.length`. (a) Bấm chuột vào tab "Đã gửi", bấm Back một lần. (b) Đưa focus vào tab đang chọn bằng script, nhấn mũi tên trái, Enter, mũi tên phải, Space. Thêm: bấm chuột vào tab đang được chọn | (a) Một lần bấm ghi đúng 1 mục; Back một lần về `box=received`. (b) Mũi tên chỉ chuyển focus, địa chỉ và tab đang chọn giữ nguyên; Enter và Space đổi tab, mỗi lần ghi 1 mục. Bấm vào tab đang chọn không ghi mục nào. **Đạt** |
| TC544 | 2026-12-07 | Sau `ccf4c4a`, `838d5d0`. Dữ liệu như TC540. Chi mở S10 trong `iframe`. Đo bề rộng các ô của form ở 360, 640, 1024, 1280 px trước khi chọn; mở ô kỹ năng ở 360 px, gõ "Kubernetes", chọn; đo lại ở bốn bề rộng. Làm lại bước mở và chọn ở ô thêm kỹ năng dạy của S04, 360 px, không lưu | Danh sách để chọn: tên xuống 4 dòng ở S10, 5 dòng ở S04, không phần nào vượt khung. Sau khi chọn, bề rộng từng ô trùng với lúc chưa chọn ở cả bốn bề rộng (ví dụ 1280 px: "Tên" 414 px, ô kỹ năng 414 px, "Tìm" 69 px). Ô lọc cắt tên bằng "…", không phần nào vượt mép thẻ, trang không cuộn ngang. S04: ô chọn cắt bằng "…", trang không cuộn ngang. **Đạt** |

Ca TC535–TC544 chạy trên Chrome 158 của máy dev, điều khiển bằng extension Claude in Chrome. Backend chạy trên DB riêng `skillexchange_tc8`, frontend chạy bằng `npm run dev`. Dữ liệu dựng bằng API (đăng ký, xác thực qua Mailpit): 4 sinh viên An, Bình, Chi, Giang; 4 yêu cầu đang chờ, gồm An→Bình `TWO_WAY`, Chi→Bình, Giang→Bình và Bình→An; một kỹ năng tên dài. Admin của lượt chạy đặt bằng biến môi trường, chỉ có trong DB này. DB dev không bị đụng. Kiểm lại xong thì xóa DB `skillexchange_tc8` và xóa token của tài khoản thử khỏi `localStorage` của trình duyệt.

### Lỗi tìm ra khi kiểm tay (đã sửa)

Cả ba sửa ngày 2026-12-07 theo cách đã chốt ở kế hoạch Bước 7, mục "Chốt thêm", mỗi lỗi một commit: lỗi 1 ở `681bf1d` (TC543), lỗi 2 ở `ccf4c4a`, lỗi 3 ở `838d5d0` (TC544). Sau mỗi commit, build và lint đều không lỗi.

1. **S08: mỗi lần bấm tab ghi hai mục giống nhau vào lịch sử trình duyệt**, nên phải bấm Back hai lần mới về tab trước. Đo bằng `history.length`: tăng 2 sau một lần bấm. Nguyên nhân nằm ở `TabsTrigger` của Radix. Trong `onMouseDown`, Radix gọi `focus()` trước. `onFocus` chạy ngay lúc đó, khi tab chưa được chọn, nên gọi `onValueChange` một lần; sau đó `onMouseDown` gọi thêm lần nữa. Trang đăng nhập và S05 giữ tab trong `useState`, gọi hai lần cùng một giá trị thì không sao. S08 gọi `setSearchParams` nên mỗi lần gọi đẩy thêm một mục lịch sử. Lỗi có từ khi S08 đọc tab từ `?box=`, không do Bước 7.
2. **S10: chọn kỹ năng tên dài làm vỡ form lọc.** Dưới 640 px, form là `grid` không khai cột. Lưới tự tạo một cột `auto`, mà cột `auto` không hẹp hơn nội dung dài nhất của nó (`min-content`). Từ 640 px, cột `1fr` cũng giữ mức tối thiểu đó. `truncate` giữ tên trên một dòng, nên nội dung dài nhất là cả tên, rộng 778 px; dấu "…" không bao giờ được dùng tới. Hậu quả đo được: ở 360 px form tràn và bị cắt; ở 640 px và 1280 px ô "Tên" chỉ còn 41–50 px, dòng gợi ý xuống từng chữ; ở 1024 px cả trang cuộn ngang. S04 dùng cùng ô chọn trong một hàng `flex` nên vẫn cắt đúng bằng dấu "…".
3. **Danh sách của ô chọn kỹ năng (S04, S10) cắt từ dài.** Dòng chọn rộng 280 px mà chữ cần 513 px. Từ 63 ký tự bị cắt ở "…EnvoyPromet", nên lúc chọn không đọc được hết tên. Badge ở kết quả S10 đã có `wrap-anywhere` (D129 (4)); dòng chọn thì chưa.

### Smoke test và NFR-08 trên Heroku (chạy ở tuần 9, D146)

Ngày 2026-12-07 các ca TC524–TC534 chưa chạy vì chưa có URL thật. Từ 2026-12-10 chúng chạy trên bản deploy ở Heroku: https://skill-exchange-app-0923e9022afc.herokuapp.com (quyết định tuần 9, D142–D145). Các bản:
- deploy lần đầu là release v5 (`596b3bb`);
- v6 (`3044a26`) thêm `psql` vào image;
- v7 (`677f247`) sửa ô giờ ở S07.

Kết quả các ca mới của tuần 9 cho phần này (TC607, TC618, TC641–TC650) ghi ở README kiểm thử tuần 9.

Claude không đăng nhập trên bản Heroku. Khi cần một tài khoản, người dùng tự đăng nhập trong tab Chrome mà Claude điều khiển (D147).

Dữ liệu dùng để kiểm:
- 6 tài khoản demo và admin;
- `du_lieu_nfr08.sql`, chạy trong dyno tạm trước lượt Chrome (2026-12-10) và trước hai lượt Firefox, Edge (2026-12-11 01:07, dyno `run.5677`). Lần nạp sau quá hạn chấp nhận yêu cầu (khoảng 9 giờ sáng 12/12), nên được chạy lại lúc 2026-12-12 09:17 (giờ Việt Nam), ngay trước hai lượt; số dyno của lần này không được ghi lại. Mốc của lần nạp đọc được từ `created_at` của yêu cầu id 38–48 (câu SELECT ngày 2026-12-13, dyno `run.1712`).

| Ca | Ngày | Cách chạy | Kết quả |
| --- | --- | --- | --- |
| TC524 | 2026-12-10 | Người dùng đăng ký trên bản Heroku bằng email trường thật, mở thư, bấm link | Thư tới sau khoảng 1 phút, **nằm trong mục Spam** (như TC523). Link mở trang `verify-email` trên địa chỉ Heroku và báo xác thực thành công; đăng nhập được. **Đạt** |
| TC525 | 2026-12-10, 2026-12-11 | Chrome, An (người dùng đăng nhập): sửa giới thiệu và tick thêm buổi Sáng CN ở S03, bấm F5 ở `/profile`; thêm C++ ở S04, bấm F5 ở `/skills`. Lệnh `curl` tới 5 đường dẫn của ca | `PUT /api/me` và `PUT /api/me/availability` đều 200. Sau F5, giới thiệu và 4 buổi rảnh còn nguyên; C++ vẫn còn. `/profile`, `/skills`, `/matches`, `/requests`, `/sessions` đều trả 200 `text/html` là trang của app (có `<div id="root">`), đo ngày 2026-12-11; `/sessions/1` cũng 200 (đo ngày 2026-12-10). Xong lượt, hồ sơ, lịch và kỹ năng của An trả về như dữ liệu demo. **Đạt** |
| TC526 | 2026-12-10 | Bước 1, An ở 1280 px tối: gửi Bình yêu cầu `TWO_WAY` (học Tiếng Anh, dạy Java, 19:00 T2 14/12, trực tuyến). Bước 2, Bình ở 360 px sáng: mở S08, chấp nhận, mở S09. Bước 3, An ở 360 px tối: mở S09 | `POST /api/requests` 201; người gửi thấy link. Trước khi chấp nhận, thẻ ở S08 của Bình ghi "Hiện sau khi bạn chấp nhận", không lộ link. `POST /api/requests/12/accept` 200, sau đó thẻ hiện link. `/sessions/11`: Bình thấy link, điện thoại và Zalo của An; An thấy điện thoại và Zalo của Bình. **Đạt** |
| TC527 | 2026-12-10 | Người dùng đăng nhập admin; Claude mở A01, A02, A03 | Sau khi đăng nhập vào `/admin/skills`. Ba trang đều mở được. A03 tìm "demo" ra 6 tài khoản demo. **Đạt** |
| TC528 | 2026-12-10, 2026-12-11 | `curl -I http://<app>/login`; `curl` và `openssl s_client` tới cổng 443; Chrome 158 mở `https://<app>/login` (cách kiểm sửa theo D147 ngày 2026-12-11) | Chuyển hướng: 302, `Location: https://<app>/login` (đo cả hai ngày). Chứng chỉ: `CN=*.herokuapp.com`, do `Amazon RSA 2048 M01` (Amazon) cấp, hiệu lực từ 26/10/2026 tới 11/05/2027. `curl` xác minh chuỗi thành công (`ssl_verify_result=0`, trả 200). Chrome mở thẳng trang đăng nhập, không có trang cảnh báo (`isSecureContext` là `true`). **Đạt** |
| TC529 | 2026-12-10, 2026-12-13 | 2026-12-10, từ mạng của máy dev: `Test-NetConnection <host DB> -Port 5432`; đối chứng `hh-pgsql-public.ebi.ac.uk` cổng 5432. 2026-12-13, từ 4G (laptop nối điểm phát cá nhân của điện thoại, gateway `172.20.10.1`): `Test-NetConnection` tới 4 cổng của tên miền app, cổng 5432 của host DB (lấy từ `heroku pg:credentials:url`, chỉ trích host) và máy đối chứng; rồi `psql` trong container DB của máy dev tới host DB với tài khoản và mật khẩu bịa, một lần `sslmode=require`, một lần `sslmode=disable` | 2026-12-10: host DB hết giờ chờ; máy đối chứng kết nối được. 2026-12-13: tên miền app: 5432 và 8080 không kết nối được (hết giờ chờ sau 85–88 s), 80 và 443 kết nối được; máy đối chứng kết nối được; **host DB kết nối được** (2,9 s). `psql` có TLS: `FATAL: password authentication failed`; không TLS: `FATAL: no pg_hba.conf entry … no encryption`. Tức DB nhận kết nối từ Internet nhưng từ chối mật khẩu sai và kết nối không mã hóa; lần đo 10/12 hết giờ chờ là do mạng của máy dev. Kết quả mong đợi của ca và D144 sửa theo lần đo này (người dùng chốt 2026-12-13). **Đạt** |
| TC530 | 2026-12-10 | Dyno tạm chạy câu `datctype` của ca. Chrome: admin thêm "TIẾNG ANH" vào nhóm Ngoại ngữ ở A01 | `datctype` = `en_US.UTF-8`; trong dyno, `lower('Ế')` cho `ế`. Giao diện: `POST /api/admin/skills` trả 409, trang hiện "Tên kỹ năng đã tồn tại", danh mục vẫn 26 kỹ năng. **Đạt** |
| TC531 | 2026-12-10 | Chrome 158 trên máy dev, Heroku v6 (`3044a26`), cách kiểm theo D147: người dùng bật DevTools `Responsive` (1280 × 720, 360 × 720); Claude bật chế độ tối bằng cách đổi điều kiện `prefers-color-scheme`. Bấm bằng `element.click()`, vì bấm bằng chuột ảo bị treo khi DevTools mở. Mỗi ô được kiểm bốn điều: Console không lỗi; không cuộn ngang (`scrollWidth` bằng `clientWidth`; riêng 360 px kiểm thêm không phần tử nào vượt mép phải); ảnh chụp đọc được; thao tác chính làm được | **52/52 ô đạt** (26 ô ở 1280 px, 26 ô ở 360 px). Thao tác chính trả mã mong đợi: S03, S04 và A01 `PUT` 200; S07 `POST` 201; S08 `accept` 200; S09 `start` và `complete` 200, đánh giá và báo cáo sự cố 201; S10 `GET search` 200. Ảnh: `anh/TC531_S05_360_toi_chrome.png`, `anh/TC531_S09_360_toi_chrome.png`. **Một lỗi hiển thị** (mục dưới, lỗi 4): ô giờ ở S07 360 px. Đã sửa ở v7, kiểm lại bằng TC650 (tuần 9): đạt. Hai ghi chú không tính là lỗi: nhãn tab "Tìm người hướng dẫn" ở S05 1280 px xuống 2 dòng; nút thanh bên ở vài trang có `aria-label` tiếng Anh "Toggle Sidebar" (mặc định của shadcn), trang khác ghi "Mở menu". Xong lượt: đăng xuất, xóa token; tên Ukulele đã đổi lại như cũ |
| TC532 | 2026-12-12, 2026-12-13 | Edge 159.0.4402.55 trên máy dev, Heroku v7 (`677f247`). Người dùng tự kiểm cả 13 ô, không qua extension như bản sửa ngày 2026-12-11 của D147: DevTools `Responsive` 360 × 720, chế độ tối bằng điều kiện `prefers-color-scheme: dark` (ảnh hôm 12/12 và 13/12 đều ở nền tối). S01–S08 làm ngày 12/12 (09:37–09:51), S09–A03 làm ngày 13/12 (khoảng 13:00). Thao tác ghi đối chiếu bằng câu SELECT trên DB Heroku (dyno `run.1712`) và ảnh chụp | **13/13 ô đạt** (người dùng báo, 2026-12-13). Dấu vết trong DB: S07 An gửi Chi (yêu cầu id 49, 09:46); S08 An chấp nhận yêu cầu của **Hà** (id 41, 09:50; kế hoạch ghi Giang, nhưng chấp nhận người nào cũng là đúng thao tác chính); S09 An đánh giá phiên #29 với Hà (trang hiện "Bạn đã đánh giá phiên này"). A03 tìm "An" ra An và Giang, đúng D110 (khớp chuỗi con: "Gi**an**g"). **S02:** Console của Edge có một dòng đỏ `POST /api/auth/verify-email 400`. Đây là phản hồi mà ô cố ý gây ra (token `abc` sai), và trang báo link không hợp lệ; theo phần làm rõ ở D147 ngày 2026-12-13 thì **không tính là lỗi**. Lượt Chrome không thấy dòng này vì công cụ đọc Console của extension chỉ đọc thông điệp của trang. Các ô làm ngày 13/12, người dùng xác nhận đã kiểm ở chế độ tối, nhưng ảnh chụp lúc đó ở chế độ sáng nên không dùng làm ảnh của ca. Ảnh S05, S09 ở 360 px tối chụp lại ngày 13/12 (13:27): `anh/TC532_S05_360_toi_edge.png`, `anh/TC532_S09_360_toi_edge.png` (phiên #29) |
| TC533 | 2026-12-12, 2026-12-13 | Firefox 162.0 trên máy dev, Heroku v7 (`677f247`). Người dùng tự kiểm: Responsive Design Mode 360 × 720, chế độ tối bằng điều kiện `prefers-color-scheme: dark` (nút giả lập ở khung Rules của Inspector, hoặc cài đặt "Website appearance: Dark" của Firefox). S01–S08 làm ngày 12/12 (khoảng 10:31), S09–A03 làm ngày 13/12 (khoảng 13:04) | **13/13 ô đạt** (người dùng báo, 2026-12-13). Dấu vết trong DB: S07 An gửi Dũng (id 50, 10:31); S08 An chấp nhận yêu cầu của Bình (id 38, 10:31); S09 An bấm Bắt đầu ở phiên #26 với Dũng (trang hiện "Đã bắt đầu phiên", trạng thái Đang diễn ra). Ảnh S05, S09 ở 360 px tối chụp lại ngày 13/12 (13:32; chế độ tối bằng cài đặt "Website appearance: Dark" của Firefox, cùng điều kiện `prefers-color-scheme`): `anh/TC533_S05_360_toi_firefox.png`, `anh/TC533_S09_360_toi_firefox.png` (phiên #26, "Bắt đầu lúc: 13:03, CN 13/12/2026") |
| TC534 | 2026-12-10, 2026-12-11 | 2026-12-10: `curl` file JavaScript chính, có gửi `Accept-Encoding`. 2026-12-11 (cách đo sửa theo D147): Chrome 158 qua extension, chưa đăng nhập, mạng của máy dev, không giả lập mạng chậm, Heroku v7. Mở `/login`, rồi tải lại bỏ qua cache (Ctrl+Shift+R) 3 lần; mỗi lần đọc Navigation Timing và Resource Timing | Nén: `Content-Encoding: gzip` (đo cả hai ngày). File JS tải 170.4 kB thay cho 563.9 kB. Ba lần: Load 2.033 s, 1.870 s, 1.868 s, **trung vị 1.870 s**. Mỗi lần: transferred 355.4 kB (dữ liệu sau khi giải nén 837.1 kB), 7 yêu cầu, không tài nguyên nào lấy từ cache. **Đạt** (ca chỉ đòi ghi số; tiêu chí nén đạt) |

**Lỗi 4 (tìm ra ở TC531, đã sửa).** Ở S07 360 px, ô giờ (`<input type="time">`) chỉ rộng 128 px. Ngôn ngữ của trang là tiếng Việt, nhưng Chrome để ngôn ngữ en-US nên ô hiện giờ dạng 12 giờ ("09:00 AM"), và biểu tượng đồng hồ che mất một phần chữ "AM". Sửa ở `677f247`: dưới 640 px ô giờ xuống hàng riêng, rộng bằng ô ngày; từ 640 px thì nằm cùng hàng, rộng 10rem. TC650 được viết trước khi sửa, theo D136 (một lỗi một commit `fix:` có ca riêng). Kết quả kiểm lại ở README kiểm thử tuần 9.

Từ 2026-12-13, TC524–TC534 đều đã chạy và đạt.

## Đối chiếu code với quyết định (D116–D133)

Đối chiếu một lượt (2026-12-07), do chính phiên AI đã viết phần lớn code tuần 8 thực hiện, **không phải** review độc lập. Cách làm: đọc code và file cấu hình đã đổi từ `09913ee` (`git diff 09913ee HEAD`), so với từng câu của quyết định và mục "Chốt ở bước này" của kế hoạch.

| D | Đã làm ở đâu | Kết quả |
| --- | --- | --- |
| D116 | Làm: kịch bản xuyên tuần, quét phân quyền và riêng tư, NFR-03 end-to-end, đóng gói, điểm nhỏ D113. Không có code nào cho FR-12, FR-13, FR-15, FR-16, FR-23, Playwright | Khớp. Deploy và NFR-08 làm ở tuần 9 (D146) |
| D117 | `git diff --diff-filter=M 09913ee HEAD -- backend/src/test` rỗng; hàm dựng dữ liệu mới ở file mới (`PermissionWorld`, `CatalogSnapshots`); mỗi test có `@DisplayName("TCxxx ...")` hoặc `"D121 ..."`; mọi lớp test mới có lần làm hỏng code | Khớp, sau khi làm bù lần làm hỏng của `ConfigFromEnvTest` (2026-12-07) |
| D118 | Đã thay bằng D133 (2026-12-07) | – |
| D119 | `docker-compose.prod.yml`: `postgres:17`, volume `pgdata`, không có `ports`. Hướng dẫn thêm swap 2 GB ở `README.md` | Code khớp. Bản deploy chạy trên Heroku (D144 thay phần DB của D119); TC530 đạt trên Heroku Postgres (2026-12-10) |
| D120 | `backend/Dockerfile` (JDK 21 build bỏ test, JRE 21, `-XX:MaxRAMPercentage=60`, chạy bằng tài khoản thường); `frontend/Dockerfile` (`npm ci`, `npm run build`, Caddy); `Caddyfile` (`encode zstd gzip`, `/api/*` sang `backend:8080`, `try_files {path} /index.html`, `{$SITE_ADDRESS::80}`); compose có `name: skillexchange-prod`, `mem_limit: 512m`, `restart: unless-stopped`, `db` có healthcheck, `backend` chờ `service_healthy`, Caddy giữ chứng chỉ trong volume, chỉ `web` mở 80 và 443; hai `.dockerignore` | Khớp |
| D121 | `application.yml`: `POSTGRES_HOST`, `MAIL_SMTP_AUTH`, `MAIL_SMTP_STARTTLS`, `MAIL_FROM`, `ALLOWED_EMAIL_DOMAINS` đều có giá trị mặc định; `env_file: .env.prod` ở cả ba service, file compose không có `${...}`; `.gitignore` chặn `.env.*` trừ `.env.example`; `.env.example` có các biến mới; không có `application-prod.yml` | Khớp |
| D122 | `README.md` mục "Triển khai": từng bước, cập nhật bằng `git pull` rồi `up -d --build`, build trên máy dev rồi chuyển bằng `docker save`, `scp`, `docker load` (dùng file thay vì dấu `|` vì PowerShell 5.1) | Code khớp; bản prod chạy đúng trên máy dev (TC523). Phần máy chủ thay bằng D145 (Heroku); deploy làm đúng README ngày 2026-12-10, chỉ lệch tên app (TC607, README kiểm thử tuần 9) |
| D123 | `PermissionMatrixTest`: 45 dòng × 6 người gọi theo bảng 5.1, Problem Details cho 401, 403, `detail` của `LOCKED`; TC506 so với `RequestMappingHandlerMapping` theo hai chiều; TC507 kiểm lệnh ghi bị chặn không đổi dữ liệu; khôi phục danh mục bằng `CatalogSnapshots` | Khớp |
| D124 | `PrivacySweepTest`: dấu hiệu riêng tư, kiểm trên body JSON thô, tự kiểm dấu hiệu không là chuỗi con của dữ liệu công khai; bốn phần (a)–(d) ứng với TC508–TC511 | Khớp |
| D125 | `IncidentReportRepository`: câu danh sách thay 5 cột riêng tư bằng `CAST(NULL AS String)`, dùng chung phần FROM/JOIN với câu chi tiết; TC512 (log SQL) | Khớp |
| D126 | `ScenarioTest` K1–K4; K1 lấy mã xác thực từ thư trong mock `JavaMailSender` | Khớp |
| D127 | `perf/`: `PerfSeedWriter` ánh xạ kỹ năng theo tên, ghi giá trị tự khai; `PerfMain` đo `GET /api/matches?type=TWO_WAY&limit=5`, làm nóng, K = 1000, đơn luồng, dừng khi thư mục đã có; p95 theo thứ hạng gần nhất | Khớp |
| D128 | Cách kiểm sửa theo D147 (Chrome 52 ô, Edge và Firefox mỗi trình duyệt 13 ô) | Chrome 52/52 đạt (TC531). Thời gian tải đạt (TC534, trung vị 1.870 s). Edge 13/13, Firefox 13/13 đạt (TC532, TC533, 2026-12-13); "Console không có lỗi" làm rõ ở D147 |
| D129 | 8 commit `fix(ui)` (`477e5f1` tới `aace3ac`), mỗi ca TC535–TC542 một commit, cộng `ec49c56` tìm ra ở TC542; cách sửa chốt trước ở kế hoạch Bước 7 (`63efe45`) | Code khớp. Kiểm tay TC535–TC540 tìm thêm 3 lỗi, đã sửa ở `681bf1d`, `ccf4c4a`, `838d5d0` theo cách chốt ở kế hoạch Bước 7; TC540, TC543, TC544 đạt sau khi sửa (mục "Kiểm thủ công") |
| D130 | Không thêm migration | Khớp (hạn chế, ghi vào báo cáo) |
| D131 | Sửa ngược trong `04a6b44` | Khớp |
| D132 | Danh sách hạn chế | Ghi vào báo cáo tuần 8 |
| D133 | Chưa tạo máy: tài khoản AWS (gói Free, vùng Sydney) đang chờ AWS xác minh. **Đã thay bằng D142 của quyết định tuần 9 (Heroku) ngày 2026-12-10**; `README.md` mục "Triển khai" viết lại cho Heroku (D145), phần EC2 bỏ | Thay bằng D142 |

## Giới hạn

- **Deploy, smoke test và NFR-08 chạy ở tuần 9 trên Heroku** (D146), không phải trên máy chủ EC2 như kế hoạch tuần 8. CSDL Heroku nhận kết nối từ Internet, chỉ chặn bằng mật khẩu (Heroku sinh) và TLS bắt buộc; gói Essential không lọc theo IP (TC529, D144). Edge, Firefox chỉ kiểm 13 ô mỗi trình duyệt, 39 ô còn lại không kiểm (D147). Kết quả từng ô của Edge, Firefox do người dùng báo; Claude chỉ đối chiếu được các thao tác ghi (qua DB) và ảnh chụp, không đối chiếu được các ô chỉ xem.
- **NFR-08 trên Chrome (TC531) dùng các cách thay thế:** bề rộng 360 px và 1280 px là giả lập thiết bị của DevTools; chế độ tối bật bằng cách đổi điều kiện `prefers-color-scheme` của CSS trong trang, không bật ở hệ điều hành; Claude bấm bằng `element.click()`. Edge và Firefox chỉ kiểm 13 ô ở 360 px tối; 1280 px và chế độ sáng chỉ kiểm trên Chrome (D147).
- **Thư xác thực vào mục Spam** ở lần chạy TC523: gửi từ Gmail mới tạo của dự án tới hộp thư `@vnu.edu.vn`. Trên bản Heroku thư cũng vào mục Spam (TC524, 2026-12-10). Trang đăng nhập sau khi đăng ký chỉ nhắc "mở hộp thư email trường", chưa nhắc xem mục Spam. Hướng dẫn deploy ở `README.md` viết theo D118–D122 và D133 (AWS EC2), chưa thử trên máy chủ thật. Từ 10/12 hướng dẫn viết lại cho Heroku (quyết định tuần 9, D142–D145).
- **Kiểm tay các điểm giao diện của Bước 7 (TC535–TC544) chạy trên một trình duyệt** (Chrome 158) và dùng các cách thay thế. Cây Accessibility đọc qua extension, không qua bảng của DevTools. Mạng chậm giả bằng cách bọc `fetch`. Bề rộng 360 px và 1280 px giả bằng `iframe`. Bước S07 sang S07 của TC536 giả bằng `pushState`. Sau khi sửa 3 lỗi, chỉ chạy lại các ca chạm tới chỗ sửa (TC537 (a), TC540, TC543, TC544), không chạy lại cả lượt. Frontend vẫn không có test tự động (D132).
- Toàn bộ test chạy theo 5 nhóm lớp, không chạy một lượt, vì máy dev thiếu RAM. Kết quả tương đương, vì mỗi lớp `@SpringBootTest` tự xóa DB trước mỗi test.
- Đối chiếu D116–D132 là một lượt do chính phiên đã viết code, chưa có review độc lập.
- Bảng "Làm hỏng code" chạy rải rác trong lúc làm từng bước, chưa chạy lại cả bảng một lượt.
- NFR-03 end-to-end đo trên máy dev, một seed, đơn luồng, backend và DB cùng máy, không có lịch sử phiên và đánh giá; không đo tải đồng thời (D132).
- Gói JavaScript 564 kB (gzip 172 kB) không tách theo trang (D128). Thời gian tải trang đầu (TC534) chỉ đo từ một máy, qua mạng của máy dev, tới dyno ở vùng `us` của Heroku: trung vị 1.870 s. Số này đọc bằng Performance API của trang, không đọc từ tab Network của DevTools (D147). Chưa đo qua mạng chậm hay trên điện thoại.
- TC528 xem chứng chỉ bằng lệnh `curl`, `openssl`, cộng với việc Chrome không cảnh báo, chứ không mở hộp xem chứng chỉ của trình duyệt (D147).
- Hai tình huống chạy đồng thời của D74 giữ là hạn chế (D130).
- Chưa đo độ phủ mã (coverage).
