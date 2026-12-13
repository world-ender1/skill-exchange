# Báo cáo tuần 9 (07/12 – 13/12/2026)

Tuần 9 gồm việc của tuần 9 (dựng lại hệ thống từ repo sạch, dữ liệu và kịch bản demo, báo cáo tổng) và phần tuần 8 còn lại (deploy, smoke test, kiểm trên trình duyệt). Không thêm chức năng hay migration, không sửa test cũ; code chỉ đổi ở phần đóng gói cho Heroku và một lỗi giao diện tìm ra lúc kiểm. Báo cáo chốt ngày 13/12.

Repo: https://github.com/world-ender1/skill-exchange · Bản deploy: https://skill-exchange-app-0923e9022afc.herokuapp.com

## 1. Việc đã làm

| Việc | Commit |
| --- | --- |
| Chốt quyết định tuần 9, viết 34 ca kiểm thử trước khi làm, lập kế hoạch tuần | [051caac](https://github.com/world-ender1/skill-exchange/commit/051caac), [d1f2bc0](https://github.com/world-ender1/skill-exchange/commit/d1f2bc0) |
| Dữ liệu demo (6 sinh viên, mỗi người minh họa một nhánh của thuật toán) và kịch bản demo | [42843be](https://github.com/world-ender1/skill-exchange/commit/42843be), [b3efa63](https://github.com/world-ender1/skill-exchange/commit/b3efa63) |
| Đổi nơi deploy sang Heroku; một image, Spring Boot trả cả trang React; chạy SQL trên CSDL Heroku qua dyno tạm | [ac45097](https://github.com/world-ender1/skill-exchange/commit/ac45097), [596b3bb](https://github.com/world-ender1/skill-exchange/commit/596b3bb), [3044a26](https://github.com/world-ender1/skill-exchange/commit/3044a26) |
| Deploy từ bản clone mới, smoke test, nạp dữ liệu demo; kiểm 52 ô giao diện trên Chrome, sửa ô nhập giờ ở màn hẹp | [b2976b3](https://github.com/world-ender1/skill-exchange/commit/b2976b3), [677f247](https://github.com/world-ender1/skill-exchange/commit/677f247), [5386599](https://github.com/world-ender1/skill-exchange/commit/5386599) |
| Dựng lại hệ thống từ repo sạch trên máy dev (NFR-07); kiểm dữ liệu demo | [ab53769](https://github.com/world-ender1/skill-exchange/commit/ab53769) |
| Kiểm thử cuối; kiểm giao diện trên Edge, Firefox (13 ô mỗi trình duyệt) | [21d4c17](https://github.com/world-ender1/skill-exchange/commit/21d4c17), [c867c3f](https://github.com/world-ender1/skill-exchange/commit/c867c3f) |
| Kiểm log Heroku; đo lại từ mạng 4G, sửa kết luận về CSDL Heroku; xóa sạch CSDL Heroku, nạp lại dữ liệu demo | [6a1bdfa](https://github.com/world-ender1/skill-exchange/commit/6a1bdfa), [80bd048](https://github.com/world-ender1/skill-exchange/commit/80bd048), [5997a74](https://github.com/world-ender1/skill-exchange/commit/5997a74) |
| Cập nhật báo cáo tổng; đối chiếu 334 số thực nghiệm với `docs/ket_qua.md` | [ad61e17](https://github.com/world-ender1/skill-exchange/commit/ad61e17), [95d35cd](https://github.com/world-ender1/skill-exchange/commit/95d35cd), [bfd0cc5](https://github.com/world-ender1/skill-exchange/commit/bfd0cc5) |

## 2. Kết quả chính

- **Deploy:** Heroku, một dyno Basic (512 MB, luôn bật), CSDL Heroku Postgres 17. Lần deploy đầu làm từ một bản clone mới theo README; chỉ lệch tên app vì `skill-exchange` đã có người dùng, README đã sửa theo tên thật.
- **Smoke test, 7/7 ca đạt:** thư xác thực tới hộp thư trường sau khoảng 1 phút, nhưng nằm trong mục Spam; dữ liệu còn sau khi tải lại trang; link học chỉ hiện với người nhận sau khi chấp nhận; chứng chỉ HTTPS hợp lệ, `http` chuyển sang `https`; "TIẾNG ANH" bị báo trùng với "Tiếng Anh" (409). Đo từ mạng 4G (13/12): app chỉ mở cổng 80, 443; CSDL nhận kết nối từ Internet nhưng từ chối mật khẩu sai và kết nối không mã hóa. Lần đo đầu từ mạng của máy dev không tới được CSDL, nên đã kết luận nhầm là CSDL không mở ra ngoài; tài liệu đã sửa theo lần đo mới.
- **Giao diện trên Chrome (NFR-08):** 52/52 ô đạt (13 màn hình × 360/1280 px × sáng/tối) sau khi sửa S07 ở 360 px: trình duyệt để tiếng Anh hiện giờ dạng "09:00 AM" và biểu tượng đồng hồ che một phần chữ. Trang đăng nhập tải lần đầu mất trung vị 1.87 s; file JavaScript nén gzip từ 564 kB còn 170 kB.
- **Giao diện trên Edge 159, Firefox 162:** 13/13 ô mỗi trình duyệt (360 px, chế độ tối) đạt, không phải sửa thêm. Ở S02, Console có dòng đỏ `POST /api/auth/verify-email 400` do chính ca mở link xác thực sai gây ra; quyết định tuần 9 ghi rõ loại này không tính là lỗi.
- **Kiểm thử cuối (13/12), đạt:** 953/953 test (chạy theo 5 nhóm lớp vì máy thiếu RAM), build và lint không lỗi, 94/94 ca kiểm thử lược đồ. Từ đầu tuần 8 không test cũ nào bị sửa hay xóa; code tuần 9 chỉ đổi ở 2 commit (đóng gói Heroku, ô nhập giờ), không đụng lõi matching hay migration.
- **Bản Heroku trước buổi demo:** 1.500 dòng log gần nhất không có lỗi khởi động quá giờ (R10), quá bộ nhớ (R14, R15) hay `OutOfMemoryError`. CSDL được xóa sạch dữ liệu kiểm thử rồi nạp lại, còn admin và 6 tài khoản demo; gợi ý của An vẫn khớp: Bình 75%, Chi 55.2%, Dũng 62.5%.
- **Dựng lại từ repo sạch (NFR-07), đạt:** clone từ GitHub vào thư mục trống, chạy nguyên văn README, không bước nào phải làm khác. **953/953 test** chạy trong một lệnh (5 phút 41 giây); build, lint không lỗi. Bước đăng ký, gợi ý và trang quản trị kiểm qua API. Phần bản prod là lần deploy Heroku ở trên.
- **Dữ liệu demo, đạt:** nạp đúng số dòng; nạp lại bị chặn; bản cố ý sai một tên kỹ năng bị hủy cả lần nạp. Gợi ý của An khớp điểm tính trước: Bình 0.75, Chi 0.552 (qua kỹ năng liên quan), Dũng 0.625 (một chiều). Trên Heroku, tài khoản demo dùng mật khẩu riêng, không ghi trong repo.
- **Kiểm thử:** 953 test (948 cũ, 5 mới cho phần đóng gói Heroku). Test quét phân quyền bắt được một lỗi thật: bản đầu trả trang `/` bằng một API chưa có trong bảng phân quyền; đã chuyển sang cách trả file tĩnh.
- **Báo cáo tổng:** thêm cách kiểm và kết quả NFR-07, phần triển khai trên Heroku, kết quả kiểm thử (kể cả Edge, Firefox và lần kiểm thử cuối ngày 13/12), Hình 6.1 mới (953 test). 333/334 số khớp `docs/ket_qua.md`; số còn lại là ví dụ tính tay của TC224.

## 3. Trạng thái yêu cầu

| Mã | Trạng thái |
| --- | --- |
| FR-01 – FR-11 (Bắt buộc) | **Đã làm**; tuần 9 kiểm lại trên bản Heroku |
| FR-14 (Nên có) | **Đáp ứng** bằng bộ lọc trạng thái ở S08, S09 |
| FR-12, FR-13, FR-15, FR-16, FR-23 (Nên có) | **Không làm** |
| NFR-01, NFR-02, NFR-03 | **Đạt** (tuần 8) |
| NFR-07 | **Đạt** (mục 2) |
| NFR-08 | **Đạt** trong phạm vi đã thu hẹp (mục 4): Chrome 52/52 ô; Edge, Firefox 13/13 ô mỗi trình duyệt |

## 4. Điều chỉnh so với báo cáo trước

1. **Deploy lên Heroku thay cho AWS EC2.** Tài khoản AWS tạo ngày 07/12, tới 09/12 vẫn chờ xác minh. Heroku dùng được ngay (đã có tài khoản gắn thẻ) và không phải tự quản máy chủ. Chi phí tối đa khoảng 12 USD/tháng. Không dùng dyno Eco vì nó ngủ sau 30 phút không có request, dễ hỏng lúc demo. Phương án dự phòng laptop với Cloudflare Tunnel không cần nữa.
2. **Đổi thứ tự:** ngày 09/12 gác phần tuần 8 để làm NFR-07, dữ liệu demo và báo cáo tổng trước; ngày 10/12 quay lại deploy. Deploy, smoke test và NFR-08 tính vào tuần 9; báo cáo tuần 8 đã nộp nên kết quả ghi ở đây.
3. **NFR-07 dựng trên chính máy dev** (thư mục và CSDL riêng, mã clone từ GitHub), không dựng trên máy khác.
4. **NFR-08 thu hẹp:** Chrome đủ 52 ô; Edge và Firefox mỗi trình duyệt 13 ô ở tổ hợp dễ lỗi nhất (360 px, chế độ tối). Màn hẹp giả lập bằng DevTools, vì Spring Security chặn trang đặt trong `iframe` (header chống clickjacking, nên giữ).

## 5. Khó khăn

- **Tài khoản AWS xác minh lâu,** phải đổi nơi deploy giữa chừng.
- **Máy dev không kết nối được tới CSDL Heroku:** lệnh SQL (như nạp dữ liệu demo) phải chạy trong dyno tạm, nên phải thêm `psql` vào image.
- **Dữ liệu kiểm giao diện có hạn dùng:** yêu cầu chỉ chấp nhận được trước giờ đề xuất, nên lượt kiểm kéo dài thì phải nạp lại dữ liệu.
- **Máy dev thiếu RAM:** Docker chiếm khoảng 2,2 GB; phải đóng bớt ứng dụng, kể cả Chrome, mới dựng lại được hệ thống, nên các bước giao diện của NFR-07 kiểm qua API.

## 6. Phần chưa làm của tuần 9

- **Tập demo hai lần, bấm giờ: chưa làm.** Lý do: phải tập trên dữ liệu sạch, mà CSDL Heroku mới được xóa sạch và nạp lại chiều 13/12.

## 7. Hạn chế đã biết

- Không làm các chức năng Nên có; quên mật khẩu phải nhờ người quản trị hệ thống sửa trong CSDL.
- Đăng ký bằng email đã có bị báo trùng (409), nên người ngoài biết email đó đã đăng ký. Thư xác thực rơi vào mục Spam; thông báo sau khi đăng ký chưa nhắc xem mục này.
- Giao diện không có test tự động; màn hẹp kiểm bằng DevTools, chưa thử trên điện thoại thật; Edge, Firefox chỉ kiểm 13/52 ô mỗi trình duyệt (360 px, chế độ tối); thời gian tải trang đầu đo từ một máy, một mạng.
- NFR-07 kiểm trên chính máy dev, nơi Java, Node.js, thư viện Maven và image Docker đã có sẵn, nên không phát hiện được lỗi chỉ gặp ở lần cài đầu tiên.
- Bản Heroku chạy một dyno 512 MB, không tự mở rộng; NFR-03 chỉ đo trên máy dev, chưa đo tải đồng thời. CSDL Heroku mở ra Internet, chỉ được bảo vệ bằng mật khẩu và mã hóa TLS; gói đang dùng không lọc theo địa chỉ IP.
- Gói JavaScript không tách theo trang; hai thao tác đồng thời của quản trị viên trên danh mục kỹ năng chưa được chặn.
