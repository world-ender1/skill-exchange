package com.skillexchange.admin;

import java.time.Instant;

import com.skillexchange.exchange.ReportResolution;
import com.skillexchange.exchange.ReportRow;
import com.skillexchange.exchange.ReportStatus;
import com.skillexchange.exchange.RequestType;
import com.skillexchange.exchange.SessionStatus;

/**
 * Một phần tử của hàng đợi GET /api/admin/reports (bảng 5.2, D108): đúng 9 khóa, mọi khóa luôn có mặt.
 * Không có liên hệ, địa điểm/link hay email (NFR-02): admin chỉ thấy những thứ đó khi mở chi tiết một báo cáo.
 */
public record AdminReportItem(
        Long id,
        ReportStatus status,
        String reason,
        Instant createdAt,
        Person reporter,
        SessionSummary session,
        ReportResolution resolution,
        String adminNote,
        Instant resolvedAt) {

    /** Một người trong response của admin: chỉ id và họ tên. Dùng chung cho AdminReportDetail. */
    public record Person(Long id, String fullName) {
    }

    /** Phiên bị báo cáo, bản rút gọn: đúng 6 khóa. */
    public record SessionSummary(Long id, SessionStatus status, RequestType type, Instant startAt,
                                 Person sender, Person receiver) {
    }

    static AdminReportItem from(ReportRow row) {
        SessionSummary session = new SessionSummary(row.sessionId(), row.sessionStatus(), row.type(), row.startAt(),
                new Person(row.senderId(), row.senderName()),
                new Person(row.receiverId(), row.receiverName()));
        return new AdminReportItem(row.id(), row.status(), row.reason(), row.createdAt(),
                new Person(row.reporterId(), row.reporterName()), session,
                row.resolution(), row.adminNote(), row.resolvedAt());
    }
}
