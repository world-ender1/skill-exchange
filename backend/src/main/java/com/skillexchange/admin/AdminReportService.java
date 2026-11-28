package com.skillexchange.admin;

import java.time.Clock;
import java.time.Instant;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.skillexchange.common.ConflictException;
import com.skillexchange.common.NotFoundException;
import com.skillexchange.exchange.ExchangeSession;
import com.skillexchange.exchange.ExchangeSessionRepository;
import com.skillexchange.exchange.IncidentReport;
import com.skillexchange.exchange.IncidentReportRepository;
import com.skillexchange.exchange.ReportResolution;
import com.skillexchange.exchange.ReportStatus;
import com.skillexchange.exchange.SessionStatus;

/**
 * Admin xử lý báo cáo sự cố (FR-09 phần quản trị; D107, D108). Quyền admin đã kiểm ở filter (/api/admin/**).
 * Không xét trạng thái tài khoản của hai người tham gia (R37): khóa tài khoản không chặn việc chốt phiên.
 */
@Service
public class AdminReportService {

    // Câu của bảng 5.1 (Quyet_dinh_tuan_7.md).
    private static final String REPORT_NOT_FOUND = "Không tìm thấy báo cáo";
    private static final String ALREADY_RESOLVED = "Báo cáo đã được xử lý";
    private static final String NOT_WAITING = "Phiên không còn chờ xác nhận";

    private final IncidentReportRepository reportRepository;
    private final ExchangeSessionRepository sessionRepository;
    private final Clock clock;

    public AdminReportService(IncidentReportRepository reportRepository,
                              ExchangeSessionRepository sessionRepository,
                              Clock clock) {
        this.reportRepository = reportRepository;
        this.sessionRepository = sessionRepository;
        this.clock = clock;
    }

    /** GET /api/admin/reports. status null = mọi báo cáo (thiếu tham số hoặc "status=" rỗng). */
    @Transactional(readOnly = true)
    public List<AdminReportItem> list(ReportStatus status) {
        return reportRepository.findRows(status).stream()
                .map(AdminReportItem::from)
                .toList();
    }

    /** GET /api/admin/reports/{id}. */
    @Transactional(readOnly = true)
    public AdminReportDetail detail(long reportId) {
        return reportRepository.findRowById(reportId)
                .map(AdminReportDetail::from)
                .orElseThrow(() -> new NotFoundException(REPORT_NOT_FOUND));
    }

    /**
     * POST /api/admin/reports/{id}/resolve. Bước (1) của D107 (body) đã chạy ở @Valid; ở đây kiểm (2)–(4) theo thứ
     * tự: 404 → 409 báo cáo đã xử lý → 409 phiên không còn chờ xác nhận. note đã cắt khoảng trắng, khác null.
     *
     * Phiên và báo cáo đổi trong CÙNG một transaction: lỗi ở câu ghi nào thì cả hai cùng hoàn tác.
     * Khóa lạc quan: lệnh chốt luôn đổi phiên nên version của phiên tăng. Hai tab cùng chốt thì tab ghi sau gặp
     * UPDATE exchange_sessions ... WHERE version = <bản cũ> không khớp dòng nào → 409 (GlobalExceptionHandler).
     * Bảng incident_reports không có cột version, nên dựa vào version của phiên.
     */
    @Transactional
    public AdminReportDetail resolve(long adminId, long reportId, ReportResolution resolution, String note) {
        IncidentReport report = reportRepository.findById(reportId)
                .orElseThrow(() -> new NotFoundException(REPORT_NOT_FOUND));
        if (report.getStatus() != ReportStatus.OPEN) {
            throw new ConflictException(ALREADY_RESOLVED);
        }
        // session_id là khóa ngoại NOT NULL nên phiên luôn có.
        ExchangeSession session = sessionRepository.findById(report.getSessionId()).orElseThrow();
        if (session.getStatus() != SessionStatus.WAITING_CONFIRMATION) {
            // Nhánh phòng vệ: qua API không có báo cáo OPEN trên phiên ở trạng thái khác (D94).
            throw new ConflictException(NOT_WAITING);
        }

        Instant now = clock.instant();
        switch (resolution) {
            case SESSION_COMPLETED -> session.completeByAdmin(now);
            case SESSION_CANCELLED -> session.cancelByAdmin(adminId, note, now);
            // Như cancel của ExchangeSessionService (D113): kết quả mới chưa xử lý thì báo cáo không được thành
            // RESOLVED trong khi phiên giữ nguyên.
            default -> throw new IllegalStateException("Chốt báo cáo chưa xử lý kết quả " + resolution);
        }
        report.resolve(resolution, note, adminId, now);

        // Ghi xuống DB ngay (như flushAndRead tuần 6): lỗi khóa lạc quan nổ ra ở đây, trước khi dựng response.
        // Gọi qua repository để Spring đổi lỗi của Hibernate thành ObjectOptimisticLockingFailureException.
        sessionRepository.flush();
        return detail(reportId);
    }
}
