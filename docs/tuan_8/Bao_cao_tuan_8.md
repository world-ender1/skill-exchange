# Báo cáo tuần 8 (30/11 – 06/12/2026)

Tuần 8 không thêm chức năng mới. Hệ thống được kiểm qua các tính năng của tuần 3–7 cùng lúc: phân quyền và riêng tư trên mọi API, bốn kịch bản xuyên tuần, hiệu năng qua HTTP; đồng thời đóng gói để deploy và sửa các điểm nhỏ còn lại ở giao diện. Phần kỹ thuật bắt đầu từ 04/12 nên kế hoạch kéo đến 10/12; báo cáo chốt ngày 07/12.

Repo: https://github.com/world-ender1/skill-exchange

## 1. Việc đã làm

| Việc | Commit |
| --- | --- |
| Chốt quyết định triển khai, viết 42 ca kiểm thử trước khi code, lập kế hoạch tuần | [04a6b44](https://github.com/world-ender1/skill-exchange/commit/04a6b44), [8de1c2f](https://github.com/world-ender1/skill-exchange/commit/8de1c2f) |
| Đóng gói Docker (backend, frontend, Caddy); cấu hình máy chủ đọc từ biến môi trường | [c3bb1a1](https://github.com/world-ender1/skill-exchange/commit/c3bb1a1) … [0e90b90](https://github.com/world-ender1/skill-exchange/commit/0e90b90) |
| Quét phân quyền 45 API × 6 loại người gọi, quét riêng tư; sửa hàng đợi báo cáo đọc thừa liên hệ | [f4d9789](https://github.com/world-ender1/skill-exchange/commit/f4d9789), [e59a44e](https://github.com/world-ender1/skill-exchange/commit/e59a44e) |
| Bốn kịch bản xuyên tuần, từ đăng ký tới đánh giá | [2ea17ef](https://github.com/world-ender1/skill-exchange/commit/2ea17ef) |
| Công cụ đo API gợi ý qua HTTP; lượt đo với 1.000 hồ sơ | [6e9b0a9](https://github.com/world-ender1/skill-exchange/commit/6e9b0a9), [6111005](https://github.com/world-ender1/skill-exchange/commit/6111005) |
| Sửa 9 điểm nhỏ giao diện: trợ năng, nút Back, khóa nút, tên kỹ năng dài | [63efe45](https://github.com/world-ender1/skill-exchange/commit/63efe45) … [ec49c56](https://github.com/world-ender1/skill-exchange/commit/ec49c56) |
| Kiểm tay giao diện trên Chrome; sửa 3 lỗi tìm ra lúc kiểm | [07ded29](https://github.com/world-ender1/skill-exchange/commit/07ded29) … [838d5d0](https://github.com/world-ender1/skill-exchange/commit/838d5d0) |
| Hướng dẫn deploy trong README; ngày 07/12 viết lại phần tạo máy cho AWS | [d4ec793](https://github.com/world-ender1/skill-exchange/commit/d4ec793), [5bfa314](https://github.com/world-ender1/skill-exchange/commit/5bfa314) |
| Kiểm tra cả tuần (948/948 test); chạy thử bản thật trên máy dev với Gmail thật | [9d294d6](https://github.com/world-ender1/skill-exchange/commit/9d294d6), [1d33668](https://github.com/world-ender1/skill-exchange/commit/1d33668) |

## 2. Kết quả chính

- **Kiểm thử:** 948/948 test đạt (557 cũ, 391 mới). Không sửa test cũ, không đổi lõi matching, không thêm migration. 9/9 lần làm hỏng code đều có test đỏ.
- **Phân quyền (NFR-01):** 368 lượt gọi (45 API × 6 loại người gọi) đều đúng bảng phân quyền; lệnh ghi bị chặn không đổi dữ liệu. API thêm sau mà quên phân quyền sẽ làm test đỏ.
- **Riêng tư (NFR-02):** không API nào trả số điện thoại, liên hệ, địa điểm/link cho người không có quyền. Hàng đợi báo cáo sự cố vẫn đọc 5 cột riêng tư trong câu SQL dù không trả ra; đã sửa.
- **Kịch bản xuyên tuần:** từ đăng ký, gợi ý, yêu cầu, phiên tới đánh giá nhau; quản trị viên khóa tài khoản, chốt hủy phiên, ẩn kỹ năng đang có người dùng.
- **Hiệu năng (NFR-03), đạt:** với 1.000 hồ sơ, p95 là 43.133 ms qua HTTP (lõi matching trong bộ nhớ: 2.799 ms). Nguồn: `docs/ket_qua.md`, bảng 15.
- **Giao diện:** sửa 9 điểm nhỏ; kiểm tay trên Chrome tìm thêm 3 lỗi (form tìm kiếm vỡ với tên dài, phải bấm Back hai lần ở hộp yêu cầu, danh sách chọn kỹ năng cắt từ dài), đã sửa; 10/10 ca đạt.
- **Chạy thử bản thật trên máy dev (07/12), đạt:** đăng ký bằng email trường thật, thư gửi qua Gmail tới ngay nhưng nằm trong mục Spam; cổng backend và CSDL không mở ra ngoài; dữ liệu dev còn nguyên.

## 3. Trạng thái yêu cầu

| Mã | Trạng thái |
| --- | --- |
| FR-01 – FR-11 (Bắt buộc) | **Đã làm**; tuần 8 kiểm lại xuyên chức năng |
| FR-14 (Nên có) | **Đáp ứng** bằng bộ lọc trạng thái ở S08, S09 |
| FR-12, FR-13, FR-15, FR-16, FR-23 (Nên có) | **Không làm** (mục 4) |
| NFR-01, NFR-02, NFR-03 | **Đạt** (mục 2) |
| NFR-07 | Có hướng dẫn trong README; dựng lại từ repo sạch ở tuần 9 |
| NFR-08 | **Chưa kiểm** (mục 6) |

## 4. Điều chỉnh so với báo cáo trước

1. **Không làm các chức năng Nên có và khảo sát:** chỉ còn khoảng 9 ngày, dành cho kiểm thử và deploy.
2. **Deploy làm ở tuần 8 thay vì tuần 9**, để còn thời gian sửa lỗi môi trường. Ngày 07/12 đổi nơi chạy từ Azure for Students sang AWS, vì người làm đã có tài khoản AWS gói miễn phí (100 USD credit): máy t3.small 2 GiB RAM ở vùng Sydney, chạy Docker Compose như máy dev.
3. **Kiểm thử đầu-cuối không dùng công cụ tự động trên trình duyệt** (học Playwright tốn ít nhất một ngày): kịch bản chạy ở tầng API, smoke test và kiểm tay trên địa chỉ thật.
4. **Bảng phân quyền lập lại** cho 45 API hiện có; **NFR-03 đo trên CSDL riêng**, cùng dữ liệu với thực nghiệm tuần 5.

## 5. Khó khăn

- **Lỗi riêng tư không thấy từ phản hồi API:** phải bật log SQL mới thấy hàng đợi báo cáo đọc thừa liên hệ.
- **Dữ liệu mẫu của test lệch thực tế:** dữ liệu mẫu không ghi thời điểm xác thực email, nên kịch bản "khóa rồi mở khóa" đỏ dù code đúng.
- **Chạy bản thật trên máy dev có thể ghi đè CSDL dev:** đã đặt tên dự án Docker Compose và file cấu hình riêng.
- **Máy dev thiếu RAM:** phải chạy test theo nhóm lớp và đóng bớt ứng dụng khi đo.

## 6. Phần chưa làm của tuần 8

- **Deploy lên máy chủ và smoke test: chưa làm.** Lý do: tới hết 06/12, thời gian dành cho kiểm thử và sửa lỗi nên chưa kịp tạo máy Azure; ngày 07/12 đổi sang AWS, nhưng tài khoản mới đang chờ AWS xác minh (có thể tới 2 ngày) nên chưa mở được trang quản lý máy chủ (EC2). Hết 10/12 mà chưa xong thì chạy bản thật trên laptop, mở ra ngoài qua Cloudflare Tunnel.
- **Kiểm trên ba trình duyệt (NFR-08): chưa làm.** Lý do: kế hoạch chốt kiểm 13 màn hình và đo thời gian tải trang đầu trên địa chỉ thật, mà chưa deploy.

## 7. Hạn chế đã biết

- Không làm các chức năng Nên có; quên mật khẩu phải nhờ người quản trị hệ thống sửa trong CSDL.
- Đăng ký bằng email đã có bị báo trùng (409), nên người ngoài biết email đó đã đăng ký.
- Thư xác thực rơi vào mục Spam; thông báo sau khi đăng ký chưa nhắc xem mục này.
- Giao diện không có test tự động; NFR-03 chỉ đo một luồng trên máy dev, chưa đo tải đồng thời.
- Gói JavaScript không tách theo trang; hai thao tác đồng thời của quản trị viên trên danh mục kỹ năng chưa được chặn.

## 8. Kế hoạch tuần 9

- Deploy, smoke test và kiểm trên ba trình duyệt (mục 6), nếu chưa xong trước 11/12.
- NFR-07: dựng lại hệ thống từ repo sạch theo README, sửa README chỗ nào không chạy được.
- Hoàn thiện báo cáo tổng và chuẩn bị bản demo.
