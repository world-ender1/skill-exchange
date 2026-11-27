package com.skillexchange.admin;

import java.time.Instant;

import com.skillexchange.admin.AdminReportItem.Person;
import com.skillexchange.exchange.MeetingMode;
import com.skillexchange.exchange.ReportResolution;
import com.skillexchange.exchange.ReportRow;
import com.skillexchange.exchange.ReportStatus;
import com.skillexchange.exchange.RequestType;
import com.skillexchange.exchange.SessionStatus;

/**
 * Chi tiết GET /api/admin/reports/{id} và response của lệnh chốt (bảng 5.2, D107, D108): 9 khóa của AdminReportItem
 * cộng resolvedBy. Đây là chỗ DUY NHẤT admin thấy liên hệ và địa điểm/link ("tra cứu vi phạm" của NFR-02, spec 6.3).
 * Vẫn không có email trường của người tham gia.
 */
public record AdminReportDetail(
        Long id,
        ReportStatus status,
        String reason,
        Instant createdAt,
        Person reporter,
        SessionInfo session,
        ReportResolution resolution,
        String adminNote,
        Instant resolvedAt,
        Person resolvedBy) {

    /** Người tham gia phiên kèm liên hệ hiện tại trong hồ sơ (D108). */
    public record Participant(Long id, String fullName, String phone, String contactInfo) {
    }

    public record SkillRef(Long id, String name) {
    }

    /**
     * Phiên đầy đủ: đúng 18 khóa. firstCompletedBy, cancelledBy là mã người dùng thô (khớp sender.id, receiver.id,
     * hoặc mã admin khi admin chốt hủy), không đổi sang ME/PARTNER như SessionDetail vì admin không phải người tham gia.
     */
    public record SessionInfo(
            Long id,
            Long requestId,
            SessionStatus status,
            RequestType type,
            Instant startAt,
            Participant sender,
            Participant receiver,
            SkillRef senderLearnSkill,
            SkillRef receiverLearnSkill,
            Short durationMinutes,
            MeetingMode mode,
            String locationOrLink,
            Instant startedAt,
            Long firstCompletedBy,
            Instant completedAt,
            Long cancelledBy,
            String cancelReason,
            Instant cancelledAt) {
    }

    static AdminReportDetail from(ReportRow row) {
        SessionInfo session = new SessionInfo(row.sessionId(), row.requestId(), row.sessionStatus(), row.type(),
                row.startAt(),
                new Participant(row.senderId(), row.senderName(), row.senderPhone(), row.senderContactInfo()),
                new Participant(row.receiverId(), row.receiverName(), row.receiverPhone(), row.receiverContactInfo()),
                new SkillRef(row.senderLearnSkillId(), row.senderLearnSkillName()),
                // ONE_WAY: không có kỹ năng chiều ngược (LEFT JOIN ra null) → cả khóa là null, không phải {null, null}.
                row.receiverLearnSkillId() == null
                        ? null : new SkillRef(row.receiverLearnSkillId(), row.receiverLearnSkillName()),
                row.durationMinutes(), row.mode(), row.locationOrLink(),
                row.startedAt(), row.firstCompletedBy(), row.completedAt(),
                row.cancelledBy(), row.cancelReason(), row.cancelledAt());
        return new AdminReportDetail(row.id(), row.status(), row.reason(), row.createdAt(),
                new Person(row.reporterId(), row.reporterName()), session,
                row.resolution(), row.adminNote(), row.resolvedAt(),
                // Báo cáo còn OPEN chưa có người chốt → null.
                row.resolvedById() == null ? null : new Person(row.resolvedById(), row.resolvedByName()));
    }
}
