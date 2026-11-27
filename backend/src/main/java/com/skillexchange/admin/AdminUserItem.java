package com.skillexchange.admin;

import java.time.Instant;

import com.skillexchange.user.User;
import com.skillexchange.user.UserStatus;

/**
 * Một tài khoản trong màn hình quản lý tài khoản (bảng 5.2, D109, D110): đúng 6 khóa, mọi khóa luôn có mặt.
 * Dùng cho cả phần tử của GET /api/admin/users và response của lock, unlock.
 *
 * Có email trường (NFR-02 chỉ cấm hiện email trên hồ sơ công khai). Cố ý KHÔNG có phone, contactInfo: admin chỉ
 * xem liên hệ khi tra cứu vi phạm qua chi tiết báo cáo (D108, D110).
 */
public record AdminUserItem(
        Long id,
        String email,
        String fullName,
        UserStatus status,
        Instant emailVerifiedAt,
        Instant createdAt) {

    static AdminUserItem from(User user) {
        return new AdminUserItem(user.getId(), user.getEmail(), user.getFullName(), user.getStatus(),
                user.getEmailVerifiedAt(), user.getCreatedAt());
    }
}
