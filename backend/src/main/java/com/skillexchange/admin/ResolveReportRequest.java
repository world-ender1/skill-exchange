package com.skillexchange.admin;

import com.skillexchange.exchange.ReportResolution;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Body {resolution, note} của POST /api/admin/reports/{id}/resolve (D107). @Valid kiểm trước khi vào service, nên
 * body sai là 400 kể cả khi báo cáo không tồn tại (400 trước 404, D103).
 *
 * resolution là enum: giá trị ngoài SESSION_COMPLETED, SESSION_CANCELLED thì Jackson không đọc được, Spring trả 400
 * "Nội dung JSON không đọc được" trước cả @Valid (như mode ở D89).
 * note bắt buộc ở CẢ HAI hướng (Q1): FR-09 ghi "kèm lý do", và chốt hủy thiếu ghi chú còn vi phạm CHECK cancel_reason.
 */
public record ResolveReportRequest(

        @NotNull(message = "Chưa chọn cách chốt phiên")
        ReportResolution resolution,

        // Chuỗi rỗng hay toàn khoảng trắng đã thành null ở constructor dưới, nên @NotNull bắt được cả ba trường hợp
        // (thiếu khóa, "", "   ") với cùng một câu, như ReasonRequest tuần 6.
        @NotNull(message = "Chưa nhập ghi chú")
        @Size(max = 1000, message = "Ghi chú dài tối đa 1000 ký tự")
        String note) {

    /** Cắt khoảng trắng trước khi @Valid kiểm, nên độ dài đếm sau khi cắt. */
    public ResolveReportRequest {
        note = stripToNull(note);
    }

    private static String stripToNull(String value) {
        if (value == null) {
            return null;
        }
        String stripped = value.strip();
        return stripped.isEmpty() ? null : stripped;
    }
}
