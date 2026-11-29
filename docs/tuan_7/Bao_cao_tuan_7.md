# Báo cáo tuần 7 (23/11 – 29/11/2026)

Chủ đề tuần này gồm bốn phần:
- đánh giá sau phiên (FR-07), và điểm đánh giá thật đưa vào Reputation;
- quản trị viên xử lý báo cáo sự cố (FR-09, phần quản trị);
- khóa / mở khóa tài khoản (FR-08, phần còn lại);
- hiện đánh giá ở hồ sơ công khai và ở chi tiết phiên.

Repo: https://github.com/world-ender1/skill-exchange

## 1. Việc đã làm

| Việc | Commit |
| --- | --- |
| Chốt 14 quyết định triển khai, gồm 7 vấn đề còn mở từ lượt rà soát tài liệu và 12 câu hỏi. Sửa lại tài liệu phân tích yêu cầu và thiết kế theo các quyết định. Bộ kiểm thử lược đồ CSDL thêm 21 ca (94/94 đạt). Viết 45 ca kiểm thử từ tài liệu trước khi code. Lập kế hoạch tuần | [320b35c](https://github.com/world-ender1/skill-exchange/commit/320b35c), [e7bd0c2](https://github.com/world-ender1/skill-exchange/commit/e7bd0c2) |
| Entity đánh giá. Quy tắc "đã đánh giá" nằm ở một chỗ, dùng chung cho chi tiết phiên và lệnh gửi đánh giá | [7edd0e0](https://github.com/world-ender1/skill-exchange/commit/7edd0e0) |
| API gửi đánh giá: số nguyên 1–5 sao, mỗi người một lần cho mỗi phiên đã hoàn thành. Viết theo TDD | [87e3b94](https://github.com/world-ender1/skill-exchange/commit/87e3b94) |
| API đánh giá nhận được: điểm trung bình làm tròn đúng như API gợi ý; Reputation dùng điểm đánh giá thật | [0c04986](https://github.com/world-ender1/skill-exchange/commit/0c04986) |
| Quản trị viên xử lý báo cáo sự cố: hàng đợi; chi tiết kèm liên hệ hai bên; chốt hoàn thành hoặc hủy trong một transaction, kèm khóa lạc quan. Viết theo TDD | [72ccc65](https://github.com/world-ender1/skill-exchange/commit/72ccc65) |
| Danh sách tài khoản, khóa / mở khóa. Chặn lỗi ghi đè khi khóa đúng lúc người đó đang lưu hồ sơ. Viết theo TDD | [2eb727b](https://github.com/world-ender1/skill-exchange/commit/2eb727b) |
| Sửa các điểm nhỏ ở backend còn lại từ review tuần 6; dời một điểm cùng dạng sang tuần 8 | [e807b06](https://github.com/world-ender1/skill-exchange/commit/e807b06), [3c351e4](https://github.com/world-ender1/skill-exchange/commit/3c351e4) |
| Giao diện sinh viên: S09 có nút đánh giá và hộp kết quả quản trị viên chốt, kèm sửa 4 điểm nhỏ về trợ năng và trạng thái nút còn lại từ tuần 6; S06 hiện đánh giá nhận được | [39f3255](https://github.com/world-ender1/skill-exchange/commit/39f3255), [c17b45a](https://github.com/world-ender1/skill-exchange/commit/c17b45a) |
| Giao diện quản trị: A02 Báo cáo sự cố (danh sách, chi tiết, chốt phiên); A03 Tài khoản (tìm, lọc, khóa / mở khóa có hỏi xác nhận) | [389b65c](https://github.com/world-ender1/skill-exchange/commit/389b65c), [8327674](https://github.com/world-ender1/skill-exchange/commit/8327674) |
| Kiểm tra cả tuần: 557/557 test đạt, truy vết ca → test, đối chiếu code với quyết định, sửa 2 chỗ tài liệu; báo cáo kiểm thử tuần 7 | [358dd9d](https://github.com/world-ender1/skill-exchange/commit/358dd9d), [872ea75](https://github.com/world-ender1/skill-exchange/commit/872ea75) |
| Báo cáo tuần 7 | [6ed10c8](https://github.com/world-ender1/skill-exchange/commit/6ed10c8) |
| Vẽ lại sơ đồ use case, sơ đồ thực thể – quan hệ và luồng điều hướng cho báo cáo chính | [66b4025](https://github.com/world-ender1/skill-exchange/commit/66b4025) |
| Chạy 7 ca thủ công trên trình duyệt, chụp ảnh cho báo cáo chính. Sửa lỗi ô nhập nhiều dòng làm hộp thoại tràn ra ngoài màn hình (tìm ra khi chạy thủ công) | [db416f1](https://github.com/world-ender1/skill-exchange/commit/db416f1), [c6ae410](https://github.com/world-ender1/skill-exchange/commit/c6ae410) |

## 2. Kết quả chính

- **Kiểm thử:** backend đạt 557/557 test. Con số gồm:
  - 497 test của tuần 3–6;
  - 6 test thực nghiệm bổ sung theo nhận xét tuần 5;
  - 54 test thêm ở tuần 7: 50 tích hợp, 4 kiểm ánh xạ Entity với bảng.

  Cả 38 ca tích hợp đều có test. Lõi matching không đổi logic, chỉ mở phạm vi truy cập của hàm làm tròn để API đánh giá dùng chung. Không thêm migration, không sửa test cũ.
- **Bộ test bắt được lỗi thật:** 23 lần làm hỏng backend đều có test đỏ. Một lần trong đó (bỏ khóa lạc quan) làm cả 13 test đỏ ngay ở bước dựng dữ liệu, nên được thay bằng một cách làm hỏng khác. Ở giao diện, 14/15 lần làm hỏng luật hiển thị có ca đỏ; lần còn lại là đột biến tương đương, tức kết quả không đổi.
- **Tài khoản bị khóa không dùng tiếp được token cũ** (nhận xét số 4):
  - khóa qua API quản trị xong, token cũ nhận 403 "Tài khoản đã bị khóa" ngay ở request kế tiếp; đăng nhập lại đúng mật khẩu cũng nhận 403 (TC432);
  - mở khóa xong, token cũ chưa hết hạn dùng lại được (TC433).
- **Thao tác đồng thời:** ba test tạo tranh chấp chắc chắn, mỗi test dùng một kết nối riêng giữ khóa dòng:
  - hai lệnh đánh giá cùng lúc: lệnh sau nhận 409, chỉ còn đúng một đánh giá;
  - hai tab cùng chốt một báo cáo: tab sau nhận 409 và không ghi đè gì;
  - khóa đúng lúc người đó lưu hồ sơ: cả hai thay đổi đều được giữ.
- **Riêng tư (NFR-02):**
  - đánh giá nhận được chỉ có tên người viết, không có email, số điện thoại, liên hệ (TC412);
  - hàng đợi báo cáo và danh sách tài khoản không có liên hệ; chỉ chi tiết một báo cáo mới có liên hệ của hai bên;
  - quản trị viên gọi API phiên vẫn nhận 403 (TC426).
- **Giao diện:** build và lint không lỗi; 38 ca kiểm bằng Node cho luật hiển thị của S06, S09, A02, A03. Bảy ca thủ công (TC439–TC445) đều đạt, chạy trên trình duyệt Chrome do script điều khiển (63 lượt kiểm). Lượt chạy đầu tìm ra một lỗi: ô nhập nhiều dòng nở theo nội dung, nên chuỗi dài làm hộp thoại tràn ra ngoài màn hình. Đã sửa rồi chạy lại cả 7 ca.

## 3. Trạng thái chức năng bắt buộc

| Mã | Chức năng | Trạng thái |
| --- | --- | --- |
| FR-01 | Đăng ký email trường, xác thực, đăng nhập, đăng xuất | **Đã làm** |
| FR-02 | Hồ sơ, lịch rảnh, hình thức học | **Đã làm** |
| FR-03 | Kỹ năng dạy (có trình độ) / muốn học (mục tiêu tùy chọn) | **Đã làm** |
| FR-04 | Matching, xếp hạng, giải thích điểm | **Đã làm** (Reputation dùng tỉ lệ hoàn thành phiên từ tuần 6 và điểm đánh giá thật từ tuần 7) |
| FR-05 | Yêu cầu trao đổi kèm lịch đề xuất | **Đã làm** (tuần 6) |
| FR-06 | Phiên trao đổi, xác nhận hoàn thành từ hai phía | **Đã làm** (tuần 6) |
| FR-07 | Đánh giá | **Đã làm** (tuần 7) |
| FR-08 | Quản trị kỹ năng, khóa tài khoản | **Đã làm** (danh mục kỹ năng A01 ở tuần 5; khóa / mở khóa A03 ở tuần 7) |
| FR-09 | Báo cáo sự cố | **Đã làm** (gửi báo cáo ở tuần 6; quản trị viên xử lý A02 ở tuần 7) |
| FR-10 | Tìm kiếm, hồ sơ công khai | **Đã làm** (S06 hiện đánh giá từ tuần 7) |
| FR-11 | Thực nghiệm đánh giá thuật toán | **Đã làm** (đo end-to-end NFR-03 ở tuần 8; tổng hợp lại ở tuần 9) |
| FR-14 (Nên có) | Lịch sử trao đổi | **Đáp ứng** bằng bộ lọc trạng thái ở S08, S09 (xem lại yêu cầu và phiên đã kết thúc), không thêm API hay màn hình |

## 4. Điều chỉnh so với báo cáo trước

Proposal và các báo cáo tuần đã nộp không sửa lại. Các điều chỉnh dưới đây được chốt ngày 27/11, trước khi code tuần 7, hoặc trong lúc làm. Tài liệu phân tích yêu cầu và thiết kế đã sửa theo; báo cáo chính sửa ở các mục tương ứng.

1. **Khóa và mở khóa là hai thao tác riêng; mở khóa không chọn được trạng thái.** Thiết kế cũ (Bảng 4.13) có một API nhận trạng thái mới do client gửi lên. Nay có hai API khóa và mở khóa, không nhận dữ liệu gì. Mở khóa đưa tài khoản về Đang hoạt động nếu người đó đã xác thực email, ngược lại về Chưa xác thực. Nhờ vậy quản trị viên không thể vô tình biến một tài khoản chưa xác thực email thành tài khoản dùng được hệ thống. Thiết kế mới cũng đúng quy ước đổi trạng thái bằng endpoint riêng.

   Danh sách tài khoản chỉ gồm sinh viên, tìm theo họ tên hoặc email, tối đa 50 dòng. Thêm màn hình A03, nên hệ thống có 13 màn hình thay vì 12. Không khóa được tài khoản quản trị.
2. **Quản trị viên xem phiên chỉ qua báo cáo sự cố.** Thiết kế cũ ghi quản trị viên "xem phiên khi xử lý báo cáo" mà chưa nói qua API nào. Nay chi tiết một báo cáo trả kèm phiên, liên hệ hiện tại của hai bên và địa điểm/link, và đây là chỗ duy nhất quản trị viên thấy các thông tin này. API phiên vẫn chỉ dành cho sinh viên.
3. **Điểm trung bình nằm ở API đánh giá, không thêm vào hồ sơ công khai.** Hồ sơ công khai giữ nguyên các trường như tuần 4. API đánh giá nhận được trả điểm trung bình, số đánh giá và danh sách đánh giá. Điểm làm tròn bằng cùng một hàm với API gợi ý, nên hai nơi luôn ra cùng một số.
4. **Ghi chú bắt buộc khi quản trị viên chốt phiên, ở cả hai hướng.** Yêu cầu chức năng ghi chốt phiên "kèm lý do", nhưng thiết kế cũ chưa nói ghi chú có bắt buộc không. Nay bắt buộc cả khi chốt hoàn thành. Riêng chốt hủy mà thiếu ghi chú còn vi phạm ràng buộc "phiên đã hủy phải có lý do" của CSDL. Hộp thoại chốt phiên nói trước rằng ghi chú sẽ hiện ở chi tiết phiên của cả hai người.
5. **Số sao phải là số nguyên.** Thư viện đọc JSON mặc định cắt 4.5 thành 4 mà không báo lỗi (đã chạy thử). Nay 4.5 bị từ chối, còn 4.0 được nhận là 4.
6. **Đánh giá do người nay đã bị khóa viết vẫn hiện và vẫn tính; tên người viết không có link.** Khóa tài khoản không xóa hay đổi dữ liệu. Link tới người bị khóa sẽ mở ra trang "không tìm thấy", nên tên người viết để dạng chữ thường.
7. **Lưu tài khoản chỉ ghi các cột đã đổi** (phát hiện khi chốt quyết định). Mặc định, lệnh lưu ghi lại mọi cột của tài khoản. Nếu quản trị viên khóa đúng lúc người đó đang lưu hồ sơ, lệnh lưu hồ sơ ghi lại trạng thái cũ và lệnh khóa bị mất. Đã đổi cách lưu để chỉ ghi các cột đã đổi. Test tạo tranh chấp chắc chắn đỏ trước khi sửa và xanh sau khi sửa.
8. **Lịch sử trao đổi (FR-14, Nên có)** được coi là đã đáp ứng bằng bộ lọc trạng thái có sẵn ở hộp yêu cầu và danh sách phiên.
9. **Điểm nhỏ còn lại từ review tuần 6.** Những điểm nằm trong các file tuần 7 đụng tới thì sửa luôn:
   - backend: bắt lỗi khóa lạc quan ở loại cha; danh sách phiên không đọc cột riêng tư;
   - S09: khóa nút trong lúc tải lại; nút "Bắt đầu" bị khóa vẫn Tab tới được; link mở tab mới có báo cho trình đọc màn hình; gợi ý dưới ô không bị lỗi che.

   Các điểm còn lại dời sang tuần 8.

## 5. Khó khăn

- **Thư viện tự sửa dữ liệu sai mà không báo.** Ô số nguyên nhận 4.5 thành 4. Các annotation kiểm số có sẵn thì lại từ chối cả 4.0 (vì 4.0 có một chữ số thập phân), và ba annotation cùng sai một giá trị thì trả ba lỗi trùng nhau. Cuối cùng phải nhận số sao ở dạng số thập phân rồi viết một ràng buộc riêng.
- **Lỗi ghi đè giữa hai thao tác khác nhau trên cùng một dòng.** Lệnh khóa và lệnh lưu hồ sơ đổi hai cột khác nhau, nên đọc code không thấy xung đột. Chỉ khi xem câu lệnh SQL mà công cụ ánh xạ CSDL sinh ra (ghi lại mọi cột) mới thấy. Test tạo tranh chấp chắc chắn đỏ ngay ở lượt viết test, chứng minh lỗi có thật trước khi sửa.
- **Một lần làm hỏng code không tách riêng được.** Bỏ khóa lạc quan thì toàn bộ luồng phiên của tuần 6 hỏng ngay từ bước dựng dữ liệu. Phải thay bằng cách làm hỏng khác: ghi báo cáo trong một transaction riêng. Lúc đó API vẫn trả đúng mã 409, chỉ câu kiểm dữ liệu trong CSDL ở cuối test mới phát hiện báo cáo đã bị ghi đè.
- **Dữ liệu test theo thứ tự thời gian.** Thời điểm tạo tài khoản lấy theo giờ thật chứ không theo đồng hồ giả của test. Vì vậy các test về thứ tự danh sách tài khoản phải chèn tài khoản bằng SQL, ghi rõ thời điểm tạo.
- **Component giao diện không hợp nhu cầu.** Nút chọn của bộ shadcn/ui luôn vẽ hình tròn, không vẽ được ngôi sao, nên phải dùng component gốc của Radix. Hộp thoại mở bằng code (không có nút mở) thì khi đóng, tiêu điểm bàn phím rơi về đầu trang. Vì vậy mỗi nút "Khóa" / "Mở khóa" có hộp thoại riêng.
- **Phép kiểm tự động bỏ sót lỗi giao diện.** Script kiểm thủ công đo khung ngoài của hộp thoại thấy vẫn nằm trong màn hình nên báo đạt, trong khi nội dung bên trong đã tràn ra ngoài khi ô nhập chứa một URL dài. Phải xem ảnh chụp mới thấy. Sửa xong chiều ngang lại lộ ra chiều dọc: 1000 ký tự làm hộp thoại cao quá màn hình, mất nút "Gửi".
- **Tài liệu viết rộng hơn code.** Lúc đối chiếu cuối tuần mới thấy một câu "mọi lỗi đều hiện thông báo rồi tải lại", trong khi chính ca kiểm thử của tuần đòi lỗi theo ô hiện ngay dưới ô. Đã sửa câu chữ.

## 6. Kế hoạch tuần 8

- Kiểm thử tích hợp và bảo mật: kiểm ma trận phân quyền (Bảng 3.9) bằng các tài khoản có vai trò, trạng thái khác nhau.
- Đo thời gian end-to-end của API gợi ý với 1.000 hồ sơ trong CSDL (NFR-03).
- Sửa các điểm nhỏ đã dời (S04, S07, S08, A01, hàng đợi báo cáo không đọc liên hệ).
- Nếu kịp: lọc theo hình thức học (FR-12), thông báo trong ứng dụng (FR-13), quên mật khẩu (FR-23); khảo sát 15–20 sinh viên thật.
