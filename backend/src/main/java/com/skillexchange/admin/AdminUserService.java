package com.skillexchange.admin;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.skillexchange.common.ConflictException;
import com.skillexchange.common.FieldValidationException;
import com.skillexchange.common.LikePatterns;
import com.skillexchange.common.NotFoundException;
import com.skillexchange.user.Role;
import com.skillexchange.user.User;
import com.skillexchange.user.UserRepository;
import com.skillexchange.user.UserStatus;

/**
 * Admin xem danh sách, khóa và mở khóa tài khoản (A03; D109, D110). Quyền admin đã kiểm ở filter (/api/admin/**).
 *
 * Khóa chỉ đổi users.status. Không đụng yêu cầu, phiên dở dang (D96, R37), không xóa đánh giá, không gửi thư (D109).
 * Hiệu lực ngay mà không cần thu hồi vé: AccountStatusFilter đọc lại status ở mỗi request (D13).
 */
@Service
public class AdminUserService {

    /** D110: bằng độ dài tối đa của cột email. */
    static final int MAX_QUERY_LENGTH = 255;

    // Câu của bảng 5.1 (Quyet_dinh_tuan_7.md).
    private static final String ACCOUNT_NOT_FOUND = "Không tìm thấy tài khoản";
    private static final String CANNOT_LOCK_ADMIN = "Không thể khóa tài khoản quản trị";
    private static final String ALREADY_LOCKED = "Tài khoản đã bị khóa";
    private static final String NOT_LOCKED = "Tài khoản không bị khóa";

    private final UserRepository userRepository;

    public AdminUserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /**
     * GET /api/admin/users. q, status đều có thể null (không lọc).
     * q cắt khoảng trắng hai đầu TRƯỚC khi kiểm độ dài và dựng mẫu (D103, D110): "  anh  " tìm như "anh".
     */
    @Transactional(readOnly = true)
    public List<AdminUserItem> list(String q, UserStatus status) {
        String keyword = q == null || q.isBlank() ? null : q.strip();
        if (keyword != null && keyword.length() > MAX_QUERY_LENGTH) {
            throw new FieldValidationException("q", "q dài tối đa " + MAX_QUERY_LENGTH + " ký tự");
        }

        // LikePatterns escape %, _, \ (D37): q = "%" chỉ khớp người có dấu % trong tên, không khớp mọi người.
        String pattern = keyword == null ? null : LikePatterns.contains(keyword);
        String statusName = status == null ? null : status.name();
        return userRepository.findStudentsForAdmin(pattern, statusName).stream()
                .map(AdminUserItem::from)
                .toList();
    }

    /**
     * POST /api/admin/users/{id}/lock. Thứ tự kiểm của D109: 404 → tài khoản ADMIN 409 → đã LOCKED 409.
     * Xét ADMIN trước LOCKED để admin luôn nhận đúng một câu "Không thể khóa tài khoản quản trị".
     */
    @Transactional
    public AdminUserItem lock(long userId) {
        User user = findAccount(userId);
        if (user.getRole() == Role.ADMIN) {
            throw new ConflictException(CANNOT_LOCK_ADMIN);
        }
        if (user.getStatus() == UserStatus.LOCKED) {
            throw new ConflictException(ALREADY_LOCKED);
        }
        // Entity đang được quản lý trong transaction: đổi field là đủ, Hibernate tự UPDATE khi commit.
        // Nhờ @DynamicUpdate câu đó chỉ ghi status và updated_at (TC438b: không đè bio vừa lưu ở chỗ khác).
        user.lock();
        return AdminUserItem.from(user);
    }

    /**
     * POST /api/admin/users/{id}/unlock. Thứ tự kiểm của D109: 404 → không LOCKED 409 (kể cả tài khoản admin).
     * Trạng thái sau mở khóa do User.unlock() suy ra từ email_verified_at (R06), không có tham số nào từ client.
     */
    @Transactional
    public AdminUserItem unlock(long userId) {
        User user = findAccount(userId);
        if (user.getStatus() != UserStatus.LOCKED) {
            throw new ConflictException(NOT_LOCKED);
        }
        user.unlock();
        return AdminUserItem.from(user);
    }

    /** Mọi tài khoản, kể cả admin (khác PublicUserService.findVisible): admin cần thấy 409 đúng câu cho tài khoản admin. */
    private User findAccount(long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException(ACCOUNT_NOT_FOUND));
    }
}
