# Kiểm thử tuần 9 – NFR-07, dữ liệu demo, báo cáo

Kết quả các ca ở `ca_kiem_thu.md`, ghi theo từng lần chạy. Ca nào chưa chạy thì chưa có dòng ở đây.

## Các file

| File | Nội dung |
| --- | --- |
| `ca_kiem_thu.md` | Ca kiểm thử tuần 9: A (NFR-07, TC601–TC607), B (dữ liệu demo, TC611–TC618), C (kiểm thử cuối, TC621–TC624), D (báo cáo, TC631–TC635) |

## Nhóm A, B – NFR-07 và dữ liệu demo

| Ngày giờ | Việc | Kết quả |
| --- | --- | --- |
| 2026-12-09 16:41 | Lần chạy tự động của Bước 3 (b) | Không chạy: RAM trống 1,72 GB / 15,7 GB, dưới ngưỡng 3 GB. Chưa push, chưa clone, không tạo container hay volume |

Chạy thử `demo/du_lieu_demo.sql` trên DB tạm dựng từ V1, V2 (2026-12-09, chưa phải TC611–TC613): ghi ở quyết định tuần 9, D139.

## Chỗ lệch README

Theo D138: bước nào phải làm khác README thì sửa README và Phụ lục báo cáo tổng trong cùng commit, rồi chạy lại ca đó.

| Ngày | Chỗ | README trước | Sửa thành | Tìm ra khi | Ca chạy lại |
| --- | --- | --- | --- | --- | --- |
| 2026-12-09 | "Chạy trên máy", dòng yêu cầu | `Node.js 22+` | `Node.js 24` | D138 (chỉ kiểm được bản đang cài) | TC602 |
| 2026-12-09 | "Kiểm thử", dòng 3 | `cd frontend; npm run build; npm run lint` | `cd ..\frontend; npm run build; npm run lint` | Đối chiếu Phụ lục với README (TC634), **chưa chạy**: dòng 2 `cd backend; ...` để terminal ở `backend`, nên chạy liền dòng 3 sẽ tìm `backend\frontend` và lỗi | TC605 |

## Nhóm D – Báo cáo tổng (phần 1, 2026-12-09 17:03)

File kiểm: `docs/tuan_9/Noi_dung_bao_cao_rut_gon.md` sau khi sửa 1.3, 3.3, 7.2, Phụ lục. "Phần thân" là từ `# TÓM TẮT` tới hết file (cũng là phần script dựng docx lấy), 1094 dòng.

| Mã | Lệnh | Kết quả | Kết luận |
| --- | --- | --- | --- |
| TC631 | `grep -n "Cần bổ sung"` trên phần thân | 0 dòng | Đạt |
| TC632 | `grep -n -i "chưa làm\|chưa deploy\|chưa triển khai"` trên phần thân | 1 dòng, mục 5.3: "xếp hạng vẫn dùng điểm **chưa làm tròn**" | **Chờ chốt.** Theo nguyên văn ca là không đạt (mong đợi 0 dòng). Dòng tìm được nói về số chưa làm tròn, không phải việc chưa làm (D141). Không sửa câu để né mẫu tìm. Hai cách: thu hẹp mẫu của ca (ví dụ bỏ các dòng có "chưa làm tròn"), hoặc viết lại câu |
| TC633 | `python doi_chieu_so.py docs/tuan_9/Noi_dung_bao_cao_rut_gon.md docs/ket_qua.md` (script ở thư mục tạm của phiên; so theo giá trị tuyệt đối, vì báo cáo có chỗ dùng dấu "−" Unicode hoặc ghi độ lớn của hiệu âm) | 334 số có từ 3 chữ số thập phân ở TÓM TẮT, 1.2, 6.3, 6.4, 7.1; 333 có nguyên văn trong `ket_qua.md`. Không tìm thấy: **0.964** (7.1, "NDCG@5 ≈ 0.964 (TC224)") | **Chờ chốt.** 0.964 là ví dụ tính tay của ca TC224 tuần 5 (≈ 0.9639), câu ghi rõ nguồn; không phải số thực nghiệm, cũng không tính từ số của `ket_qua.md`, nên nằm ngoài cả hai nhóm ca cho phép. Kết quả giống lượt chạy thử trên bản tuần 8 (333/334), tức các chỗ sửa tuần 9 không đổi số nào |
| TC634 | Script so dòng yêu cầu và từng lệnh (bỏ chú thích sau `#`) của Phụ lục với `README.md` | Dòng yêu cầu: cả hai ghi "Java 21, Node.js 24, Docker Desktop". Khối "Chạy trên máy": 4/4 lệnh có nguyên văn trong README. Khối bản thật: 4/4 | Đạt |

Ngoài phạm vi TC634, ghi để biết: khối kiểm thử của Phụ lục có thêm hai lệnh test nhanh (lõi matching, thực nghiệm) và khối thực nghiệm; README không có các lệnh này (chúng ở `CLAUDE.md` và README kiểm thử các tuần). Lệnh nạp dữ liệu demo trong Phụ lục ghi `<bản băm ghi ở README>` thay cho bản băm, để bản băm của `demo12345` chỉ nằm ở README (TC635).

TC635 chưa chạy: cần bản băm mật khẩu của máy chủ (TC618).
