package com.skillexchange.admin;

import java.util.List;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.skillexchange.exchange.ReportStatus;

import jakarta.validation.Valid;

/**
 * Xử lý báo cáo sự cố (A02; TK 4.9, D107, D108). Luật hasRole("ADMIN") cho /api/admin/** ở SecurityConfig chặn từ
 * tầng filter: sinh viên luôn nhận 403, kể cả khi body sai. Admin xem phiên CHỈ qua báo cáo; /api/sessions/** vẫn chỉ
 * dành cho sinh viên (R52).
 *
 * {id} kiểu long và status kiểu enum: "abc" hay status=FOO thành 400 (D38) trước khi gọi service.
 */
@RestController
@RequestMapping("/api/admin/reports")
public class AdminReportController {

    private final AdminReportService adminReportService;

    public AdminReportController(AdminReportService adminReportService) {
        this.adminReportService = adminReportService;
    }

    /** status không bắt buộc; "status=" rỗng được Spring đổi thành null, nghĩa là mọi báo cáo. */
    @GetMapping
    public List<AdminReportItem> list(@RequestParam(required = false) ReportStatus status) {
        return adminReportService.list(status);
    }

    @GetMapping("/{id}")
    public AdminReportDetail detail(@PathVariable long id) {
        return adminReportService.detail(id);
    }

    /** Không có body thì Spring trả 400 "Nội dung JSON không đọc được" (@RequestBody mặc định bắt buộc). */
    @PostMapping("/{id}/resolve")
    public AdminReportDetail resolve(@AuthenticationPrincipal Jwt jwt, @PathVariable long id,
                                     @Valid @RequestBody ResolveReportRequest body) {
        // Admin nào chốt lấy từ claim sub của vé, không bao giờ từ body.
        long adminId = Long.parseLong(jwt.getSubject());
        return adminReportService.resolve(adminId, id, body.resolution(), body.note());
    }
}
