package com.skillexchange.exchange;

import java.time.Instant;

/**
 * Một báo cáo sự cố kèm phiên, yêu cầu gốc, ba người (người báo cáo, người gửi, người nhận), hai kỹ năng và admin đã
 * chốt, đọc bằng MỘT câu JPQL (IncidentReportRepository: REPORT_DETAIL_SELECT hoặc REPORT_LIST_SELECT, cùng
 * REPORT_FROM). Dữ liệu thô dùng chung cho hàng đợi và chi tiết của admin (D108): AdminReportItem chỉ lấy phần không
 * riêng tư, AdminReportDetail lấy thêm liên hệ và địa điểm/link. Dòng của hàng đợi không đọc liên hệ và
 * địa điểm/link: năm ô đó luôn null (D125).
 *
 * public và dùng kiểu bọc như RequestRow: Hibernate gọi constructor này từ "SELECT new ...", và LEFT JOIN có thể đưa
 * null vào (receiverLearnSkill khi ONE_WAY, resolvedBy khi báo cáo còn OPEN).
 */
public record ReportRow(
        Long id,
        ReportStatus status,
        String reason,
        Instant createdAt,
        Long reporterId,
        String reporterName,
        ReportResolution resolution,
        String adminNote,
        Instant resolvedAt,
        Long resolvedById,
        String resolvedByName,
        Long sessionId,
        Long requestId,
        SessionStatus sessionStatus,
        RequestType type,
        Instant startAt,
        Long senderId,
        String senderName,
        String senderPhone,
        String senderContactInfo,
        Long receiverId,
        String receiverName,
        String receiverPhone,
        String receiverContactInfo,
        Long senderLearnSkillId,
        String senderLearnSkillName,
        Long receiverLearnSkillId,
        String receiverLearnSkillName,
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
