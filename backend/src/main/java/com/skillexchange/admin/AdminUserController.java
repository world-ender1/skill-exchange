package com.skillexchange.admin;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.skillexchange.user.UserStatus;

/**
 * Quản lý tài khoản sinh viên (A03; TK 4.9, D109, D110). Luật hasRole("ADMIN") cho /api/admin/** ở SecurityConfig
 * chặn từ tầng filter: không vé 401, sinh viên 403.
 *
 * {id} kiểu long và status kiểu enum: "abc" hay status=FOO thành 400 (D38) trước khi gọi service.
 */
@RestController
@RequestMapping("/api/admin/users")
public class AdminUserController {

    private final AdminUserService adminUserService;

    public AdminUserController(AdminUserService adminUserService) {
        this.adminUserService = adminUserService;
    }

    /**
     * Hai tham số không bắt buộc. "status=" rỗng được Spring đổi thành null (không lọc), như hàng đợi báo cáo.
     * q để kiểu String: cắt khoảng trắng và kiểm độ dài ở service (D110 cần cắt trước khi đếm).
     */
    @GetMapping
    public List<AdminUserItem> list(@RequestParam(required = false) String q,
                                    @RequestParam(required = false) UserStatus status) {
        return adminUserService.list(q, status);
    }

    /**
     * Cố ý KHÔNG có @RequestBody: body nếu có bị bỏ qua (D109), nên client không có cách nào chọn trạng thái.
     * Đổi trạng thái bằng endpoint riêng theo quy ước TK 4.1, thay cho body {status} của thiết kế cũ.
     */
    @PostMapping("/{id}/lock")
    public AdminUserItem lock(@PathVariable long id) {
        return adminUserService.lock(id);
    }

    /** Như lock: không đọc body. Trạng thái sau mở khóa do backend suy ra (R06). */
    @PostMapping("/{id}/unlock")
    public AdminUserItem unlock(@PathVariable long id) {
        return adminUserService.unlock(id);
    }
}
