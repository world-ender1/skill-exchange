# Báo cáo tuần 8 (30/11 – 06/12/2026)

Tuần 8 không thêm chức năng mới. Hệ thống được kiểm theo chiều ngang, qua các tính năng của tuần 3–7 cùng lúc:
- quét phân quyền mọi API với mọi loại người gọi (NFR-01), và quét lộ dữ liệu riêng tư (NFR-02);
- bốn kịch bản đi xuyên nhiều tuần, từ đăng ký tới đánh giá;
- đo thời gian phản hồi của API gợi ý qua HTTP với 1.000 hồ sơ trong CSDL (NFR-03);
- đóng gói để deploy, sửa các điểm nhỏ còn lại ở giao diện.

Lịch tuần 8 là 30/11 – 06/12, nhưng phần kỹ thuật bắt đầu từ 04/12, nên kế hoạch kéo đến 10/12. Tuần 9 còn 11/12 – 13/12. Báo cáo chốt ngày 07/12. Bản thật đã chạy thử trên máy dev với Gmail thật; còn hai việc chưa làm: deploy kèm smoke test, kiểm trên ba trình duyệt (mục 6).

Repo: https://github.com/world-ender1/skill-exchange

## 1. Việc đã làm

| Việc | Commit |
| --- | --- |
| Chốt 17 quyết định triển khai từ đợt rà soát cuối và 9 câu hỏi; sửa lại tài liệu yêu cầu và thiết kế cho khớp. Dựng bảng truy vết yêu cầu → ca kiểm thử → test của tuần 3–7 để tìm chỗ chưa kiểm. Viết 42 ca kiểm thử trước khi code. Lập kế hoạch tuần | [04a6b44](https://github.com/world-ender1/skill-exchange/commit/04a6b44), [8de1c2f](https://github.com/world-ender1/skill-exchange/commit/8de1c2f) |
| Đóng gói bản chạy thật: image Docker cho backend và frontend; Caddy trả trang, chuyển `/api` sang backend, nén và tự lấy chứng chỉ HTTPS. Cấu hình máy chủ đọc từ biến môi trường, không đặt thì giữ nguyên như máy dev | [c3bb1a1](https://github.com/world-ender1/skill-exchange/commit/c3bb1a1), [3a6df76](https://github.com/world-ender1/skill-exchange/commit/3a6df76), [0e90b90](https://github.com/world-ender1/skill-exchange/commit/0e90b90) |
| Quét phân quyền 45 API × 6 loại người gọi, kèm test báo đỏ khi có API mới chưa được phân quyền. Quét riêng tư. Sửa hàng đợi báo cáo sự cố để thôi đọc các cột liên hệ | [f4d9789](https://github.com/world-ender1/skill-exchange/commit/f4d9789), [e59a44e](https://github.com/world-ender1/skill-exchange/commit/e59a44e) |
| Bốn kịch bản xuyên tuần (mục 2) | [2ea17ef](https://github.com/world-ender1/skill-exchange/commit/2ea17ef) |
| Công cụ đo thời gian phản hồi của API gợi ý qua HTTP; lượt đo với 1.000 hồ sơ | [6e9b0a9](https://github.com/world-ender1/skill-exchange/commit/6e9b0a9), [6111005](https://github.com/world-ender1/skill-exchange/commit/6111005) |
| Sửa 8 điểm nhỏ giao diện còn lại từ review tuần 6 (trợ năng, nút Back của trình duyệt, khóa nút, tên kỹ năng dài); sửa thêm một điểm tìm ra lúc kiểm | [63efe45](https://github.com/world-ender1/skill-exchange/commit/63efe45), [477e5f1](https://github.com/world-ender1/skill-exchange/commit/477e5f1) … [ec49c56](https://github.com/world-ender1/skill-exchange/commit/ec49c56) (9 commit) |
| Kiểm tay các điểm giao diện đã sửa trên Chrome; sửa 3 lỗi tìm ra lúc kiểm (form tìm kiếm vỡ với tên kỹ năng dài, nút Back ở hộp yêu cầu, danh sách chọn kỹ năng cắt từ dài) | [07ded29](https://github.com/world-ender1/skill-exchange/commit/07ded29), [681bf1d](https://github.com/world-ender1/skill-exchange/commit/681bf1d), [ccf4c4a](https://github.com/world-ender1/skill-exchange/commit/ccf4c4a), [838d5d0](https://github.com/world-ender1/skill-exchange/commit/838d5d0) |
| Hướng dẫn deploy từng bước trong README; ngày 07/12 viết lại phần tạo máy cho AWS (chưa chạy thử trên máy chủ, mục 6) | [d4ec793](https://github.com/world-ender1/skill-exchange/commit/d4ec793) |
| Kiểm tra cả tuần: 948/948 test đạt, đối chiếu code với quyết định; báo cáo kiểm thử tuần 8 | [9d294d6](https://github.com/world-ender1/skill-exchange/commit/9d294d6) |

## 2. Kết quả chính

- **Kiểm thử:** backend đạt 948/948 test, gồm 557 test của tuần 3–7 và 391 test thêm ở tuần 8. Không sửa test cũ, không đổi lõi matching, không thêm migration. Mỗi lớp test mới đều được thử làm hỏng code: 9/9 lần có test đỏ.
- **Phân quyền (NFR-01):** 368 lượt gọi, mỗi lượt một API với một loại người gọi (khách, chưa xác thực email, bị khóa, chủ sở hữu, sinh viên khác, quản trị viên), đều nhận đúng mã HTTP theo bảng phân quyền. Lệnh ghi bị chặn không đổi dữ liệu nào. Một test đọc danh sách API thật của ứng dụng rồi so với bảng, nên API thêm sau mà quên phân quyền sẽ làm test đỏ. Đã thử bằng một API giả.
- **Riêng tư (NFR-02):** test tìm thẳng giá trị riêng tư (số điện thoại, liên hệ, email trường, địa điểm/link) trong nội dung phản hồi, không dựa vào tên trường. Kết quả:
  - người không tham gia, và người nhận khi chưa chấp nhận yêu cầu, không thấy các giá trị này ở bất kỳ API đọc nào;
  - quản trị viên chỉ thấy liên hệ ở chi tiết một báo cáo sự cố;
  - hàng đợi báo cáo sự cố trước đó vẫn đọc 5 cột riêng tư từ CSDL dù không trả ra. Chỉ xem câu SQL trong log mới thấy. Đã sửa.
- **Kịch bản xuyên tuần:** bốn test dài đi qua nhiều chức năng:
  - hai sinh viên mới đăng ký, xác thực email, thấy nhau trong gợi ý, gửi và chấp nhận yêu cầu, hoàn thành phiên, đánh giá nhau; điểm uy tín trong gợi ý đổi đúng công thức;
  - quản trị viên khóa một người đang có phiên;
  - quản trị viên chốt hủy một phiên đã bắt đầu;
  - quản trị viên ẩn một kỹ năng đang có người dùng.
- **Hiệu năng (NFR-03), đạt:** cùng dữ liệu 1.000 hồ sơ với thực nghiệm tuần 5 (seed 3).

  | Cách đo | Trung bình (ms) | p95 (ms) |
  | --- | --- | --- |
  | Chỉ lõi matching, trong bộ nhớ (tuần 5) | 1.258 | 2.799 |
  | Qua HTTP, gồm xác thực và đọc CSDL (tuần 8) | 29.253 | 43.133 |

  p95 thấp hơn nhiều so với ngưỡng 2 giây. Lõi matching chỉ chiếm khoảng 4% thời gian; phần lớn là chi phí của HTTP, Spring và đọc CSDL. Nguồn: `docs/ket_qua.md`, bảng 15.
- **Giao diện:** build và lint không lỗi sau 12 commit sửa giao diện. Các sửa đổi:
  - hai ô chọn kỹ năng và các nút "Đổi tên nhóm" có tên riêng cho trình đọc màn hình;
  - trang gửi yêu cầu đổi theo địa chỉ khi bấm Back/Forward;
  - hộp yêu cầu không còn hiện thông báo của tab cũ; xong lệnh ở thẻ này không mở khóa nút của thẻ khác;
  - tên kỹ năng dài được xuống dòng;
  - bỏ phím tắt có thể ẩn menu mà không có nút mở lại.

  Kiểm tay trên Chrome ngày 07/12 tìm thêm ba lỗi. Khi chọn kỹ năng tên dài ở ô lọc, form tìm kiếm bị vỡ. Ở hộp yêu cầu, bấm đổi tab xong phải bấm Back hai lần mới về tab trước. Danh sách để chọn kỹ năng cắt mất từ dài. Cả ba đã sửa và kiểm lại; 10/10 ca kiểm tay giao diện đạt.
- **Chạy thử bản thật trên máy dev (07/12):** đạt.
  - Đăng ký bằng email trường thật. Thư xác thực gửi qua Gmail tới ngay nhưng nằm trong mục Spam; bấm link thì xác thực và đăng nhập được.
  - Mở thẳng các đường dẫn sâu hay bấm F5 không ra lỗi 404.
  - Cổng của backend và CSDL không mở ra ngoài; dữ liệu dev còn nguyên.
- **Deploy và kiểm trên ba trình duyệt:** chưa làm (mục 6).

## 3. Trạng thái chức năng

| Mã | Chức năng | Trạng thái |
| --- | --- | --- |
| FR-01 – FR-11 | Các chức năng bắt buộc | **Đã làm** (như tuần 7); tuần 8 kiểm lại xuyên chức năng |
| FR-14 (Nên có) | Lịch sử trao đổi | **Đáp ứng** bằng bộ lọc trạng thái ở S08, S09 (tuần 7) |
| FR-12, FR-13, FR-15, FR-23 (Nên có) | Lọc theo hình thức học, thông báo trong ứng dụng, thống kê, quên mật khẩu | **Không làm**, ghi vào hạn chế |
| FR-16 (Nên có) | Khảo sát người dùng thật | **Không làm**, ghi vào hạn chế |

| Mã | Yêu cầu phi chức năng | Trạng thái |
| --- | --- | --- |
| NFR-01 | Bảo mật, phân quyền ở backend | **Đạt**: quét 45 API × 6 loại người gọi |
| NFR-02 | Riêng tư | **Đạt**: quét mọi API đọc |
| NFR-03 | Gợi ý Top-5 ≤ 2 giây với 1.000 hồ sơ | **Đạt**: p95 43 ms qua HTTP |
| NFR-07 | Người khác dựng được hệ thống theo hướng dẫn | Đã có hướng dẫn trong README; dựng lại từ repo sạch ở tuần 9 |
| NFR-08 | Chạy trên Chrome, Edge, Firefox; màn hình 360 px | **Chưa kiểm**: cần địa chỉ thật sau khi deploy (mục 6). Mới kiểm tay trên Chrome ở máy dev các điểm giao diện đã sửa |

## 4. Điều chỉnh so với báo cáo trước

Proposal và các báo cáo tuần đã nộp không sửa lại. Các điều chỉnh dưới đây so với mục "Kế hoạch tuần 8" của báo cáo tuần 7 được chốt ngày 04/12, trước khi code. Tài liệu yêu cầu và thiết kế đã sửa theo.

1. **Không làm các chức năng "Nên có" còn lại và khảo sát.** Báo cáo tuần 7 ghi "nếu kịp" cho FR-12, FR-13, FR-23 và khảo sát 15–20 sinh viên. Tới hết tuần 9 chỉ còn khoảng 9 ngày, nên tuần 8 dành cho kiểm thử và deploy. Cả bốn đều ở mức "Nên có"; tài liệu yêu cầu cũng ghi khảo sát không phải điều kiện bắt buộc. FR-15 (thống kê) cũng không làm.
2. **Deploy làm ở tuần 8 thay vì tuần 9**, để còn thời gian sửa lỗi môi trường. Nơi chạy: một máy ảo Azure for Students (đăng ký bằng email trường, không cần thẻ), chạy bằng Docker Compose như máy dev, CSDL nằm cùng máy. Đã loại các dịch vụ miễn phí khác vì lý do cụ thể: có nơi chặn cổng gửi thư nên không gửi được thư xác thực, có nơi xóa CSDL sau 30 ngày, có nơi đòi thẻ. Nếu Azure chưa duyệt kịp thì chạy trên laptop và mở ra ngoài qua Cloudflare Tunnel, ghi vào hạn chế. **Ngày 07/12 đổi nơi chạy sang AWS:** người làm đã có tài khoản AWS gói miễn phí (100 USD credit, không tính tiền). Máy chủ là một máy t3.small 2 GiB RAM ở vùng Sydney, vì gói miễn phí chỉ cho dùng vùng được gán. Cách chạy (Docker Compose, CSDL cùng máy) giữ nguyên. Tài khoản mới đang chờ AWS xác minh, nên tới ngày chốt báo cáo vẫn chưa deploy (mục 5, mục 6).
3. **Kiểm thử đầu-cuối không dùng công cụ tự động trên trình duyệt.** Học một công cụ như Playwright tốn ít nhất một ngày. Thay vào đó có ba lớp kiểm: kịch bản xuyên tuần chạy ở tầng API; smoke test thủ công trên địa chỉ thật; kiểm tay 13 màn hình trên Chrome, Edge, Firefox, ở 1280 px và 360 px, chế độ sáng và tối.
4. **Bảng phân quyền dùng bản mới nhất.** Báo cáo tuần 7 nhắc Bảng 3.9 của báo cáo chính. Các tuần 6–7 đã thêm API nên tuần 8 lập lại bảng: 45 API × 6 loại người gọi.
5. **Đo NFR-03 trên CSDL riêng**, cùng dữ liệu với thực nghiệm tuần 5. Nhờ vậy đặt được số đo qua HTTP cạnh số đo trong bộ nhớ, và không làm bẩn CSDL dev. CSDL đo không có lịch sử phiên và đánh giá, như dữ liệu của thực nghiệm.
6. **Điểm nhỏ đã dời:** làm đủ các điểm báo cáo tuần 7 đã nêu (S04, S07, S08, A01, hàng đợi báo cáo không đọc liên hệ). Làm thêm các điểm còn lại trong thư viện giao diện: khung chờ tải chưa được trình đọc màn hình đọc ra, phím tắt ẩn menu, biến màu không dùng, chữ tiếng Anh do công cụ sinh code để lại.
7. **Gói JavaScript không tách theo trang.** Bản nén chỉ 172 kB. Thời gian tải trang đầu sẽ đo trên địa chỉ thật sau khi deploy (mục 6).

## 5. Khó khăn

- **Dữ liệu mẫu của test lệch thực tế.** Kịch bản "khóa rồi mở khóa" đỏ ở lần chạy đầu: mở khóa đưa tài khoản về "Chưa xác thực". Code đúng; nguyên nhân là dữ liệu mẫu tạo tài khoản đang hoạt động mà không ghi thời điểm xác thực email. Không sửa dữ liệu mẫu dùng chung (để không đụng test cũ); kịch bản tự ghi thời điểm này cho hai tài khoản nó dùng.
- **Lỗi riêng tư không thấy được từ bên ngoài.** Hàng đợi báo cáo trả đúng các trường, nhưng câu SQL vẫn đọc số điện thoại và liên hệ của hai người. Test trên phản hồi API không bắt được; phải bật log SQL để so trước và sau khi sửa.
- **Chạy thử bản thật trên máy dev có thể ghi đè dữ liệu dev.** Hai file Docker Compose nằm cùng thư mục nên mặc định dùng chung tên dự án và chung CSDL. Ngoài ra, Docker Compose tự đọc file cấu hình của máy dev, nên bản thật có thể vô tình nhận mật khẩu của máy dev. Đã đặt tên dự án riêng và cho bản thật chỉ đọc file cấu hình riêng của nó.
- **Tài khoản cloud chưa dùng được.** Tài khoản AWS mới phải chờ AWS xác minh, có thể tới 2 ngày. Trong lúc chờ, trang quản lý máy chủ (EC2) không mở được, nên chưa tạo được máy. Gói miễn phí còn khóa tài khoản vào vùng Sydney, nên không chọn được Singapore gần Việt Nam hơn.
- **Máy chủ ít RAM** (bản đầu 1 GiB, máy AWS 2 GiB). Không giới hạn bộ nhớ cho container thì JVM tính bộ nhớ theo RAM của cả máy, nên mỗi máy chạy một kiểu. Đã giới hạn container backend 512 MB và heap 60% con số đó, đo trên máy dev trước. Hướng dẫn deploy có thêm bước tạo 2 GB swap.
- **Máy dev thiếu RAM.** Chạy cả bộ test hay chạy đo hiệu năng ở chế độ nền đều bị dừng giữa chừng. Phải chạy test theo nhóm lớp và đóng bớt ứng dụng trước khi đo.
- **Quét phân quyền chạy chậm.** Bản đầu dựng dữ liệu bằng API cho từng lượt, mất 166 giây. Chuyển phần tạo tài khoản và hồ sơ sang ghi thẳng bằng SQL thì còn khoảng 60–80 giây. Yêu cầu, phiên và báo cáo vẫn dựng qua API để đi đúng luồng nghiệp vụ.

## 6. Phần chưa làm của tuần 8

Kế hoạch tuần 8 cho làm tới 10/12; chưa xong thì chuyển sang tuần 9 (mục 8), kết quả ghi vào báo cáo tuần 9. Thứ tự làm như dưới, vì việc sau cần kết quả của việc trước:
- **Deploy lên máy chủ và smoke test: chưa làm.** Lý do:
  - Phần kỹ thuật của tuần 8 bắt đầu từ 04/12. Tới hết 06/12, thời gian dành cho kiểm thử và sửa lỗi (mục 2), nên chưa kịp tạo máy trên Azure như kế hoạch.
  - Ngày 07/12 đổi sang AWS, vì người làm đã có tài khoản AWS kèm 100 USD credit (mục 4). Tài khoản mới phải chờ AWS xác minh, có thể tới 2 ngày. Trong lúc chờ, trang quản lý máy chủ (EC2) không mở được, nên chưa tạo được máy.

  Phần không cần máy chủ đã xong: đóng gói, hướng dẫn deploy, chạy thử bản thật trên máy dev (mục 2). Khi tài khoản được xác minh thì tạo máy, deploy và smoke test trên địa chỉ thật: đăng ký bằng email trường thật và nhận thư, gửi và chấp nhận yêu cầu, quản trị viên, HTTPS, cổng CSDL đóng. Hết 10/12 mà chưa chạy được trên AWS thì chạy bản thật trên laptop, mở ra ngoài qua Cloudflare Tunnel.
- **Kiểm trên ba trình duyệt (NFR-08): chưa làm.** Lý do: kế hoạch chốt kiểm trên địa chỉ thật và đo thời gian tải trang đầu trên địa chỉ đó, mà chưa deploy. Cách làm: kiểm 13 màn hình trên Chrome, Edge, Firefox, ở 1280 px và 360 px, chế độ sáng và tối; đo thời gian tải trang đầu.

## 7. Hạn chế đã biết

- Không làm FR-12, FR-13, FR-15, FR-23 và khảo sát người dùng (FR-16). Người dùng quên mật khẩu không tự lấy lại được, phải nhờ người quản trị hệ thống sửa trong CSDL.
- Đăng ký bằng email đã có thì bị báo trùng (mã 409), nên người ngoài biết được email đó đã đăng ký.
- Thư xác thực rơi vào mục Spam của hộp thư trường (lần chạy thử 07/12). Thông báo sau khi đăng ký chỉ nhắc mở hộp thư, chưa nhắc xem mục Spam.
- Giao diện không có test tự động. Chỉ kiểm qua kịch bản ở tầng API và kiểm tay trên trình duyệt.
- Đo NFR-03 trên máy dev: một seed, một luồng, backend và CSDL cùng máy, không có lịch sử phiên và đánh giá. Chưa đo nhiều người dùng cùng lúc.
- Máy chủ 2 GiB RAM chạy chung CSDL, backend và Caddy. Máy đặt ở Sydney nên mỗi lượt gọi từ Việt Nam chậm hơn so với đặt ở Singapore.
- Gói JavaScript không tách theo trang.
- Hai tình huống quản trị viên thao tác đồng thời trên danh mục kỹ năng (thêm "Rust" và "rust" cùng lúc; đổi nhóm và thêm quan hệ cùng lúc) chưa được chặn; hệ thống chỉ có một quản trị viên.

## 8. Kế hoạch tuần 9

- Deploy và kiểm trên ba trình duyệt (mục 6), nếu chưa xong trước 11/12.
- NFR-07: dựng lại toàn bộ hệ thống từ repo sạch theo đúng README, trên một máy khác hoặc một thư mục mới; sửa README ở chỗ nào làm theo mà không chạy được.
- Hoàn thiện báo cáo tổng: cập nhật số liệu kiểm thử, hiệu năng, deploy và phần hạn chế.
- Chuẩn bị bản demo trên địa chỉ thật.
