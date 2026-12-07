# Sửa báo cáo theo nhận xét báo cáo tuần 7

Ngày 07/12/2026. Các sửa đổi dưới đây đã đưa vào báo cáo tổng (`docs/tuan_8/Báo cáo tổng.docx`, nội dung ở `docs/tuan_8/Noi_dung_bao_cao_rut_gon.md`), chủ yếu ở mục 4.3, 6.3, 6.4, chương 7 và TÓM TẮT. Không chạy thêm thực nghiệm, không đổi số liệu; mọi số lấy từ `docs/ket_qua.md`.

## 1. Tóm tắt

| Nhận xét | Đã làm | Vị trí trong báo cáo tổng |
| --- | --- | --- |
| 1a. Nhãn có đo được lợi ích hai chiều không; kết luận về nhóm hai chiều nên viết thế nào | Không đo được. Ghi thành hạn chế; viết lại mọi câu nói về nhóm hai chiều | 4.3 (quy tắc gán nhãn); 6.3 đoạn "Trong từng nhóm" và "Trả lời RQ2"; 6.4 đoạn "Ở quy mô nhỏ…"; 7.2 ý 2; 7.3; TÓM TẮT |
| 1b. Nhãn có sinh từ các thành phần khác của P không; phần hơn của P so với B1 nói lên được gì | Có. Đối chiếu từng thành phần với điều kiện của nhãn; viết lại điều phần hơn của P nói lên được | 4.3 đoạn "P có thắng sẵn…"; 6.4 hai đoạn đầu về P; 7.2 ý 1; Bảng 7.1 dòng 3; 1.2, 1.4, 3.1 (bỏ chữ "độc lập"); TÓM TẮT |
| 2. P − B1 ở N = 500 có ở hai họ kiểm định: dùng số nào | Kết luận dùng p = 0.0339 của họ 1; mỗi chỗ nêu 0.0904 của họ 2 đều kèm câu giải thích | 6.3 đoạn "Đơn vị kiểm định và kiểm định bội", "So với chỉ xếp theo kỹ năng", "Theo quy mô"; 6.4; 7.2 ý 3 |
| 3a. Khảo sát: đo gì, kết luận được tới đâu | Không làm khảo sát; ghi thiết kế và giới hạn của kết luận | 7.3 |
| 3b. Ưu tiên kiểm thử phân quyền, đo NFR-03, báo cáo tổng; không làm thêm FR-12, FR-13, FR-23 | Đã làm ở tuần 8 | 6.2 (Bảng 6.1–6.3), 6.3 đoạn NFR-03, Bảng 7.1, 7.2 |

## 2. Nhãn đánh giá và tính hai chiều

**Nhãn có đo được lợi ích hai chiều không?** Không. Nhãn của cặp (u, v) chỉ xét u có học được từ v không: kỹ năng u muốn học, và trình độ thật của v so với mục tiêu của u. Lịch rảnh và hình thức học là điều kiện đối xứng, nhưng phần kỹ năng và trình độ chỉ xét một chiều; nhãn không xét v có học được từ u không. Vì vậy thực nghiệm không đánh giá được MutualScore, cũng không đánh giá được việc đặt nhóm hai chiều lên trước nhóm một chiều.

**Kết luận về nhóm hai chiều, viết lại:**

- Số liệu trong nhóm hai chiều (Bảng 6.9) chỉ cho biết thứ tự trong tab hai chiều hợp với lợi ích của người học tới đâu.
- P một danh sách (xếp theo D của chiều người học) cao hơn P (xếp theo MutualScore) trong nhóm hai chiều là điều đã định trước theo cách đặt nhãn, không cho biết MutualScore tốt hay kém.
- Ở N = 50 và 100, P thua B1 vì cách đặt nhóm. Bản cũ viết "đây là giới hạn của cách đo hơn là của hệ thống"; câu này đã bỏ. Thực nghiệm không đo được gì về phần hai chiều, nên không kết luận được cách đặt nhóm là đúng hay sai.
- Phần hai chiều mới được kiểm là phân loại, tính MutualScore và xếp đúng định nghĩa, bằng unit test.
- 7.2 ghi thành hạn chế riêng: thực nghiệm không đo lợi ích hai chiều, điểm cốt lõi của đề tài.

**Nhãn có sinh từ chính các thành phần khác của P không?** Có. Đối chiếu với code gán nhãn (`GroundTruthLabeler`):

| Thành phần của P | Điều kiện tương ứng trong nhãn |
| --- | --- |
| SkillFit | Nhãn 2 đòi kỹ năng trùng chính xác; bị loại khi không có kỹ năng trùng hay liên quan |
| LevelFit | Nhãn 2 đòi trình độ thật đạt mục tiêu; nhãn 0 khi mọi kỹ năng liên quan thấp hơn mục tiêu từ 2 bậc |
| ScheduleFit | Nhãn 2 đòi lịch thật trùng ít nhất 2 khung; bị loại khi cả hai đã khai lịch mà không trùng khung nào |
| ModeFit | Nhãn 2 đòi đúng ModeFit = 1.0; bị loại khi hình thức học xung đột hoàn toàn |
| Reputation | Không có trong nhãn |

Các điều kiện loại giống năm điều kiện của lọc cứng, chỉ khác là tính trên giá trị thật. Bản cũ trả lời "P có thắng sẵn không?" là "Có một phần"; bản mới trả lời "Có".

**Phần hơn của P so với B1 nói lên được gì.** Chỉ hai điều:

1. Code của P khớp quy tắc nhãn do chính người thiết kế đặt ra.
2. Dữ liệu tự khai có nhiễu vẫn còn đủ thông tin để khớp quy tắc đó, với mô hình nhiễu cũng do người thiết kế giả định. Khoảng cách P − B1 lớn nhất khi không nhiễu, giảm khi nhiễu tăng và gần như mất ở nhiễu cao.

Nó không cho thấy các tiêu chí và trọng số tạo ra cặp phù hợp hơn ngoài đời. Thứ tự đóng góp ở RQ2 cũng phản ánh cấu trúc của nhãn:

- Nhãn xét trình độ ở hai bước, nên LevelFit giúp khớp nhãn nhiều nhất.
- Hình thức học không có nhiễu, nên phần đóng góp của ModeFit hoàn toàn do nhãn có điều kiện ModeFit = 1.0.

Báo cáo vì vậy đổi "LevelFit đóng góp rõ nhất" thành "LevelFit giúp khớp nhãn nhiều nhất". Bỏ chữ "độc lập" khi nói về quy tắc nhãn ở 1.2, 1.4, 3.1: quy tắc không dùng D, nhưng không độc lập với các tiêu chí của D.

Các kết quả không dùng nhãn không chịu hạn chế này: độ bao phủ (RQ1), tỷ lệ vị trí trong top 5 của người khai ít khung (Bảng 6.10), thời gian chạy (NFR-03).

**Không chạy thêm nhãn hai chiều.** Có thể tính nhãn theo chiều ngược lại, rồi ghép thành nhãn hai chiều (ví dụ lấy mức thấp hơn của hai chiều). Nhưng MutualScore ghép điểm của hai chiều, nên với nhãn ghép theo cùng quy tắc nó sẽ thắng sẵn, đúng như P thắng B1. Phép này lại đặt ra sau khi xem kết quả. Vì vậy chạy thêm không thêm bằng chứng. 7.3 ghi rằng nhãn hai chiều cũng phải đến từ nguồn khác người thiết kế.

## 3. Trình bày kết quả kiểm định

**Con số kết luận:** p = 0.0339, p sau hiệu chỉnh Holm trong họ 1.

- Họ 1 gồm 8 phép đặt ra trước khi chạy, nên là phần kiểm chứng.
- Họ 2 gồm 38 phép đặt ra sau khi xem kết quả lượt báo cáo, nên là phần thăm dò.
- Hai phép P − B1 ở N = 500 có mặt ở cả hai họ, vì lượt bổ sung lặp lại P − B1 ở mọi quy mô. Hai lượt cho đúng cùng hiệu và cùng p chưa hiệu chỉnh. Trên NDCG@5: hiệu 0.0152, khoảng tin cậy [0.0038, 0.0261], p chưa hiệu chỉnh 0.0113. Sau hiệu chỉnh, p là 0.0339 trong họ 1 và 0.0904 trong họ 2.
- Trên Precision@5 nghiêm ngặt, cả hai họ đều không có ý nghĩa.

**Cách viết để người đọc không hiểu nhầm.** Không đặt 0.0339 và 0.0904 như hai kết quả riêng. Câu trong báo cáo: P hơn B1 trên NDCG@5 với p = 0.0339 sau hiệu chỉnh trong họ 1, và đây là con số kết luận. Tính chung với 38 phép thăm dò thì p sau hiệu chỉnh là 0.0904. Hai số không mâu thuẫn nhau: cùng một phép, chỉ khác số phép được hiệu chỉnh chung. Chúng cho thấy bằng chứng yếu. Kết hợp với việc chỉ một trong ba seed có ý nghĩa riêng, kết luận là: P khớp nhãn hơn B1 một chút về thứ tự, không hơn về số ứng viên phù hợp cao trong top 5.

Phép P − B1 ở N = 1.000 và mọi phép trong từng nhóm chỉ có ở họ 2, nên được ghi là kết quả thăm dò.

## 4. Khảo sát và ưu tiên hai tuần cuối

**Khảo sát đo gì, nếu làm.** Cho 15–20 sinh viên chấm khoảng 10 cặp hồ sơ giả lập theo thang 0/1/2 ("có muốn học với người này không"). Sau đó đo độ khớp giữa điểm của sinh viên và quy tắc nhãn: tỷ lệ đồng ý và hệ số kappa có trọng số. Đây là nguồn nhãn duy nhất không do người thiết kế đặt ra.

**Kết luận được tới đâu.** Chỉ biết quy tắc nhãn có hợp lý trong mắt nhóm sinh viên đó hay không. Kết luận bị giới hạn vì:

- mẫu tiện lợi, không đại diện;
- hồ sơ là giả lập;
- ý kiến khi khảo sát chưa phải hành vi khi dùng thật;
- 20 người không đủ để so P với B1, trừ khi chênh lệch rất lớn.

Muốn kiểm P thì cần người dùng thật chấm top 5 gợi ý của chính họ trên hệ thống đang chạy. 20 người dùng thật lại chỉ tạo một tập ứng viên rất thưa, cỡ quy mô N = 50 của thực nghiệm.

**Không làm khảo sát ở tuần 8–9.** Khảo sát thuộc mức Nên có. Thời gian còn lại dành cho các việc giảng viên đề nghị ưu tiên. Thiết kế và giới hạn trên được ghi vào 7.3.

**Các việc ưu tiên đã làm ở tuần 8:**

- **Kiểm thử phân quyền:** quét 45 API với 6 loại người gọi, cả 368 lượt đúng bảng phân quyền. Quét riêng tư tìm ra một lỗi: hàng đợi báo cáo sự cố đọc thừa dữ liệu liên hệ trong câu SQL. Lỗi này đã sửa (mục 6.2).
- **NFR-03:** đo qua HTTP với 1.000 hồ sơ trong CSDL, trung bình 29.253 ms, p95 43.133 ms (mục 6.3).
- **Báo cáo tổng:** hoàn thiện, kể cả TÓM TẮT và mục 7.1.
- **FR-12, FR-13, FR-23:** không làm, ghi ở 7.2.

## 5. Còn lại

- Chưa có nguồn nhãn không do người thiết kế đặt ra, nên chưa kiểm được quy tắc nhãn.
- Lợi ích hai chiều và MutualScore chưa được đánh giá bằng thực nghiệm.
- Chỉ số trong từng nhóm mới đo ở N = 500.
