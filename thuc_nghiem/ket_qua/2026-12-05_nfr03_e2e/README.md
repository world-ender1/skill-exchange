# Lượt đo NFR-03 end-to-end (D127)

| Mục | Giá trị |
| --- | --- |
| Trạng thái | Xong |
| Lệnh | `java -cp $cp com.skillexchange.perf.PerfMain` (dựng `$cp` và các bước trước: Javadoc của `PerfMain`) |
| Lệnh đo | `GET /api/matches?type=TWO_WAY&limit=5` trên http://localhost:8080 |
| Cách đo | đăng nhập từng người (không tính giờ); một lượt làm nóng cho mọi người (không ghi); K = 1000 lượt, mỗi người một lần, đơn luồng, `System.nanoTime()` quanh `HttpClient.send` |
| Dữ liệu | DB `skillexchange_perf` nạp bằng `PerfSeedWriter`: `SyntheticDataGenerator.generate(1000, 3, mac_dinh)`, giá trị tự khai, không có phiên hay đánh giá |
| Seed | 3 |
| Commit | 6e9b0a9 |
| Thay đổi chưa commit trong `backend/` | không |
| CPU | Intel64 Family 6 Model 154 Stepping 3, GenuineIntel |
| RAM | 15.7 GB |
| Java | 21.0.12.1+1-LTS (JVM chạy PerfMain) |
| PostgreSQL | postgres (PostgreSQL) 17.11 (Debian 17.11-1.pgdg13+2) |
| Bắt đầu | 2026-12-05T18:53:45+07:00 |
| Thời gian chạy | 170.0 giây (gồm cả đăng nhập) |

## File

- `metrics.csv`: trung bình và p95 (ms) của K lần đo, cùng cột với tuần 5 (D72); `vai_tro_seed` = `nfr03`, `phuong_an` = `P_e2e`.
- `per_user.csv`: thời gian một lời gọi của từng người (ms), theo thứ tự đo. `user_id` là mã người giả lập 1..1000 (email `perf0001@...`), không phải `users.id` trong DB.
- `log.txt`: log lượt đo, có giờ.

## Ghi chú

Đo end-to-end: gồm HTTP, Spring Security, đọc DB và lõi matching; backend và PostgreSQL cùng chạy trên máy đo. Đặt cạnh số đo trong bộ nhớ của cùng dữ liệu (D61, `docs/ket_qua.md` bảng 7): phần chênh là chi phí của HTTP, Spring và DB. Đạt NFR-03 khi p95 không quá 2 giây.
