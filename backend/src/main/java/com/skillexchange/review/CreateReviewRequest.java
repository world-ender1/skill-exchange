package com.skillexchange.review;

import java.math.BigDecimal;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Body của POST /api/sessions/{id}/reviews (D104). @Valid kiểm trước khi vào service, nên dữ liệu sai là 400
 * kể cả khi phiên không tồn tại hay người gọi không tham gia (400 trước 404, 403; D103).
 *
 * rating là BigDecimal, không phải Integer (Q7): với ô Integer, Jackson âm thầm đọc 4.5 thành 4 trước khi
 * Bean Validation kịp thấy. BigDecimal giữ nguyên 4.5 để @StarRating từ chối. Chuỗi số ("4") Jackson vẫn đọc
 * như số, giống các ô số khác (D113); chuỗi khác ("abc") hay true là JSON không đọc được.
 */
public record CreateReviewRequest(

        @NotNull(message = "Chưa chọn số sao")
        @StarRating
        BigDecimal rating,

        // Chuỗi rỗng hay toàn khoảng trắng đã thành null ở constructor dưới: lưu NULL (D104).
        @Size(max = 1000, message = "Nhận xét dài tối đa 1000 ký tự")
        String comment) {

    /** Cắt khoảng trắng trước khi @Valid kiểm, nên độ dài đếm sau khi cắt (D103). */
    public CreateReviewRequest {
        comment = stripToNull(comment);
    }

    /** Gọi sau khi qua @Valid: rating là số nguyên 1–5 nên đổi sang short không mất gì (4.0 → 4). */
    short ratingValue() {
        return rating.shortValueExact();
    }

    private static String stripToNull(String value) {
        if (value == null) {
            return null;
        }
        String stripped = value.strip();
        return stripped.isEmpty() ? null : stripped;
    }
}
