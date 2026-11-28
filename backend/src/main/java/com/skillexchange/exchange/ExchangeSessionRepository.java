package com.skillexchange.exchange;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jakarta.persistence.LockModeType;

/**
 * Truy cập exchange_sessions: tạo phiên khi chấp nhận yêu cầu (bước 6), danh sách và chi tiết (bước 7), đọc phiên
 * kèm ép tăng version khi gửi báo cáo (bước 8).
 */
public interface ExchangeSessionRepository extends JpaRepository<ExchangeSession, Long> {

    /**
     * Phần FROM ... JOIN dùng chung cho chi tiết và danh sách, như REQUEST_ROW_QUERY của bước 6: phiên, yêu cầu gốc,
     * hai người, hai kỹ năng trong MỘT câu SQL (không N+1). Kỹ năng không lọc is_active: kỹ năng đã ẩn vẫn hiện tên
     * (bảng 2.2). LEFT JOIN vì ONE_WAY không có kỹ năng chiều ngược.
     */
    String SESSION_FROM = """
            FROM ExchangeSession s
            JOIN ExchangeRequest r ON r.id = s.requestId
            JOIN User sender ON sender.id = r.senderId
            JOIN User receiver ON receiver.id = r.receiverId
            JOIN Skill senderSkill ON senderSkill.id = r.senderLearnSkillId
            LEFT JOIN Skill receiverSkill ON receiverSkill.id = r.receiverLearnSkillId
            """;

    /** Chi tiết phiên: đọc đủ, kể cả liên hệ của hai người và địa điểm/link (D92). */
    String SESSION_DETAIL_SELECT = """
            SELECT new com.skillexchange.exchange.SessionRow(
                s.id, r.id, r.type, s.status,
                sender.id, sender.fullName, sender.phone, sender.contactInfo,
                receiver.id, receiver.fullName, receiver.phone, receiver.contactInfo,
                senderSkill.id, senderSkill.name, receiverSkill.id, receiverSkill.name,
                s.startAt, s.durationMinutes, s.mode, s.locationOrLink,
                s.startedAt, s.firstCompletedBy, s.completedAt,
                s.cancelledBy, s.cancelReason, s.cancelledAt, s.createdAt)
            """;

    /**
     * Danh sách phiên: SessionItem không trả liên hệ và địa điểm/link, nên cũng không đọc chúng khỏi DB (D113, NFR-02).
     * Vị trí của chúng thay bằng NULL có kiểu: CAST cho Hibernate biết đây là String để chọn đúng constructor
     * SessionRow. Thứ tự đối số phải giống hệt SESSION_DETAIL_SELECT; lệch thì ứng dụng không khởi động được.
     */
    String SESSION_LIST_SELECT = """
            SELECT new com.skillexchange.exchange.SessionRow(
                s.id, r.id, r.type, s.status,
                sender.id, sender.fullName, CAST(NULL AS String), CAST(NULL AS String),
                receiver.id, receiver.fullName, CAST(NULL AS String), CAST(NULL AS String),
                senderSkill.id, senderSkill.name, receiverSkill.id, receiverSkill.name,
                s.startAt, s.durationMinutes, s.mode, CAST(NULL AS String),
                s.startedAt, s.firstCompletedBy, s.completedAt,
                s.cancelledBy, s.cancelReason, s.cancelledAt, s.createdAt)
            """;

    @Query(SESSION_DETAIL_SELECT + SESSION_FROM + "WHERE s.id = :id")
    Optional<SessionRow> findRowById(@Param("id") Long id);

    /**
     * Đọc phiên như findById, kèm khóa lạc quan ép tăng (D94, bước 8): ngay trước khi transaction commit, Hibernate
     * chạy thêm "update exchange_sessions set version=? where id=? and version=?" dù không field nào đổi (câu thật,
     * xem bằng log org.hibernate.SQL). Giá trị mới (cũ + 1) do Hibernate tính rồi truyền xuống, không phải
     * "version = version + 1" trong SQL. Gửi báo cáo chỉ chèn vào incident_reports; nhờ câu này nó cũng "ghi vào
     * phiên", nên chạy chồng với lệnh xác nhận hoàn thành thì một trong hai thua khóa lạc quan (409). Transaction
     * rollback thì câu UPDATE không chạy.
     */
    @Lock(LockModeType.OPTIMISTIC_FORCE_INCREMENT)
    @Query("SELECT s FROM ExchangeSession s WHERE s.id = :id")
    Optional<ExchangeSession> findByIdIncrementingVersion(@Param("id") Long id);

    /**
     * Các phiên userId tham gia (gửi hoặc nhận yêu cầu gốc) (D92). status null nghĩa là mọi trạng thái.
     * Xếp created_at rồi id giảm dần, như hộp yêu cầu. Các ô liên hệ và địa điểm/link của dòng trả về luôn null.
     */
    @Query(SESSION_LIST_SELECT + SESSION_FROM + """
            WHERE (r.senderId = :userId OR r.receiverId = :userId)
              AND (:status IS NULL OR s.status = :status)
            ORDER BY s.createdAt DESC, s.id DESC
            """)
    List<SessionRow> findRowsOf(@Param("userId") Long userId, @Param("status") SessionStatus status);
}
