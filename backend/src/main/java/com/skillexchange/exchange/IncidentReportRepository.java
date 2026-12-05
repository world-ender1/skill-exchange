package com.skillexchange.exchange;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/**
 * Truy cập incident_reports. Tuần 6 bước 7: hai câu đọc cho chi tiết phiên (D92); bước 8: gửi báo cáo, chặn hoàn
 * thành. Tuần 7 bước 4: hàng đợi và chi tiết cho admin (D108).
 */
public interface IncidentReportRepository extends JpaRepository<IncidentReport, Long> {

    /** Phiên có báo cáo ở trạng thái này không. existsBy... = SELECT ... LIMIT 1, chỉ trả true/false. */
    boolean existsBySessionIdAndStatus(Long sessionId, ReportStatus status);

    /**
     * Báo cáo theo phiên và trạng thái. Với OPEN có tối đa một dòng (chỉ mục uq_reports_one_open của DB),
     * nên findFirst... trả đúng báo cáo đang mở, nếu có.
     */
    Optional<IncidentReport> findFirstBySessionIdAndStatus(Long sessionId, ReportStatus status);

    /**
     * Báo cáo RESOLVED mới nhất của phiên (resolution của SessionDetail, D92). Spring Data đọc tên hàm:
     * findFirst = LIMIT 1, OrderByResolvedAtDescIdDesc = ORDER BY resolved_at DESC, id DESC. Xếp theo
     * resolved_at chứ không theo id: báo cáo tạo trước có thể được chốt sau; id là thứ tự phụ khi trùng giờ.
     */
    Optional<IncidentReport> findFirstBySessionIdAndStatusOrderByResolvedAtDescIdDesc(Long sessionId,
                                                                                      ReportStatus status);

    /**
     * Phần FROM ... JOIN dùng chung cho hàng đợi và chi tiết của admin (D108): mỗi lệnh đọc trong MỘT câu
     * (skill jpa-patterns: không N+1). Entity giữ khóa ngoại dạng Long nên JOIN theo điều kiện ON.
     * Loại phiên (type) nằm ở yêu cầu gốc, không ở phiên. Kỹ năng không lọc is_active: kỹ năng đã ẩn vẫn hiện tên.
     * LEFT JOIN: ONE_WAY không có kỹ năng chiều ngược; báo cáo OPEN chưa có admin chốt.
     */
    String REPORT_FROM = """
            FROM IncidentReport r
            JOIN User reporter ON reporter.id = r.reporterId
            JOIN ExchangeSession s ON s.id = r.sessionId
            JOIN ExchangeRequest q ON q.id = s.requestId
            JOIN User sender ON sender.id = q.senderId
            JOIN User receiver ON receiver.id = q.receiverId
            JOIN Skill senderSkill ON senderSkill.id = q.senderLearnSkillId
            LEFT JOIN Skill receiverSkill ON receiverSkill.id = q.receiverLearnSkillId
            LEFT JOIN User resolver ON resolver.id = r.resolvedBy
            """;

    /**
     * Chi tiết báo cáo: đọc đủ, kể cả liên hệ của hai người và địa điểm/link (D108). Liên hệ (phone, contact_info)
     * là giá trị HIỆN TẠI trong hồ sơ.
     */
    String REPORT_DETAIL_SELECT = """
            SELECT new com.skillexchange.exchange.ReportRow(
                r.id, r.status, r.reason, r.createdAt, reporter.id, reporter.fullName,
                r.resolution, r.adminNote, r.resolvedAt, resolver.id, resolver.fullName,
                s.id, q.id, s.status, q.type, s.startAt,
                sender.id, sender.fullName, sender.phone, sender.contactInfo,
                receiver.id, receiver.fullName, receiver.phone, receiver.contactInfo,
                senderSkill.id, senderSkill.name, receiverSkill.id, receiverSkill.name,
                s.durationMinutes, s.mode, s.locationOrLink,
                s.startedAt, s.firstCompletedBy, s.completedAt, s.cancelledBy, s.cancelReason, s.cancelledAt)
            """;

    /**
     * Hàng đợi: AdminReportItem không trả liên hệ và địa điểm/link, nên cũng không đọc chúng khỏi DB (D125, NFR-02).
     * Vị trí của chúng thay bằng NULL có kiểu, như SESSION_LIST_SELECT của ExchangeSessionRepository: CAST cho
     * Hibernate biết đây là String để chọn đúng constructor ReportRow. Thứ tự đối số phải giống hệt
     * REPORT_DETAIL_SELECT; lệch thì ứng dụng không khởi động được.
     */
    String REPORT_LIST_SELECT = """
            SELECT new com.skillexchange.exchange.ReportRow(
                r.id, r.status, r.reason, r.createdAt, reporter.id, reporter.fullName,
                r.resolution, r.adminNote, r.resolvedAt, resolver.id, resolver.fullName,
                s.id, q.id, s.status, q.type, s.startAt,
                sender.id, sender.fullName, CAST(NULL AS String), CAST(NULL AS String),
                receiver.id, receiver.fullName, CAST(NULL AS String), CAST(NULL AS String),
                senderSkill.id, senderSkill.name, receiverSkill.id, receiverSkill.name,
                s.durationMinutes, s.mode, CAST(NULL AS String),
                s.startedAt, s.firstCompletedBy, s.completedAt, s.cancelledBy, s.cancelReason, s.cancelledAt)
            """;

    @Query(REPORT_DETAIL_SELECT + REPORT_FROM + "WHERE r.id = :id")
    Optional<ReportRow> findRowById(@Param("id") Long id);

    /**
     * Hàng đợi (D108): status null nghĩa là mọi báo cáo (cùng cách viết với findSentRows). Xếp created_at rồi id
     * giảm dần: báo cáo mới nhất lên đầu, hai báo cáo cùng thời điểm vẫn có thứ tự cố định. Các ô liên hệ và
     * địa điểm/link của dòng trả về luôn null (D125).
     */
    @Query(REPORT_LIST_SELECT + REPORT_FROM + """
            WHERE (:status IS NULL OR r.status = :status)
            ORDER BY r.createdAt DESC, r.id DESC
            """)
    List<ReportRow> findRows(@Param("status") ReportStatus status);
}
