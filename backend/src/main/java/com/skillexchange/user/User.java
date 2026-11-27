package com.skillexchange.user;

import java.time.Instant;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.DynamicUpdate;
import org.hibernate.annotations.UpdateTimestamp;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Tài khoản – bảng users (V1__init.sql).
 *
 * {@code @DynamicUpdate} (D109, TC438): mặc định Hibernate sinh MỘT câu "UPDATE users SET <mọi cột> WHERE id = ?" lấy giá trị
 * từ Entity đọc lúc đầu transaction. Admin khóa đúng lúc người đó lưu hồ sơ (PUT /api/me đã đọc status = ACTIVE) thì
 * câu UPDATE của hồ sơ ghi lại status = ACTIVE và lệnh khóa bị mất. Có annotation này, câu UPDATE chỉ ghi các cột đã
 * đổi (cộng updated_at): lưu hồ sơ không đụng status, lệnh khóa không đụng bio. Không đổi kết quả của luồng cũ, chỉ
 * đổi câu SQL sinh ra. Không dùng cột version cho users vì cần migration (D109).
 */
@Entity
@Table(name = "users")
@DynamicUpdate
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 255)
    private String email;

    @Column(name = "password_hash", nullable = false, length = 100)
    private String passwordHash;

    @Column(name = "full_name", nullable = false, length = 100)
    private String fullName;

    // D30: cột có DEFAULT trong DB phải gán mặc định ở field,
    // vì Hibernate luôn ghi đủ mọi cột khi INSERT (DEFAULT của DB không được dùng).
    // EnumType.STRING: lưu tên hằng ("STUDENT"), khớp CHECK IN (...) của DB.
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Role role = Role.STUDENT;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private UserStatus status = UserStatus.PENDING_VERIFICATION;

    // D18: mốc xác thực lấy từ bean Clock (truyền vào verifyEmail), không tự lấy giờ.
    @Column(name = "email_verified_at")
    private Instant emailVerifiedAt;

    @Enumerated(EnumType.STRING)
    @Column(name = "learning_mode", length = 10)
    private LearningMode learningMode;

    @Column(columnDefinition = "text")
    private String bio;

    @Column(length = 20)
    private String phone;

    @Column(name = "contact_info", columnDefinition = "text")
    private String contactInfo;

    // D18: created_at, updated_at do Hibernate ghi.
    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected User() {
    }

    /** Tài khoản sinh viên mới, chưa xác thực email. passwordHash phải là bản đã băm. */
    public static User register(String email, String passwordHash, String fullName) {
        User user = new User();
        user.email = email;
        user.passwordHash = passwordHash;
        user.fullName = fullName;
        return user;
    }

    /**
     * Tài khoản admin (D4): đã xác thực sẵn, không qua thư.
     * verifiedAt lấy từ bean Clock (D18), không tự gọi Instant.now().
     */
    public static User createAdmin(String email, String passwordHash, String fullName, Instant verifiedAt) {
        User user = register(email, passwordHash, fullName);
        user.role = Role.ADMIN;
        user.verifyEmail(verifiedAt);
        return user;
    }

    /** D8: đăng ký lại email chưa xác thực thì ghi đè mật khẩu và họ tên. */
    public void overwritePendingRegistration(String passwordHash, String fullName) {
        if (status != UserStatus.PENDING_VERIFICATION) {
            throw new IllegalStateException("Chỉ ghi đè được tài khoản chưa xác thực email");
        }
        this.passwordHash = passwordHash;
        this.fullName = fullName;
    }

    /**
     * PUT /api/me thay toàn bộ hồ sơ (D15): null nghĩa là "chưa khai báo".
     * Giá trị đã được chuẩn hóa và kiểm ở UpdateProfileRequest. Không đổi email, role, status.
     */
    public void updateProfile(String fullName, String bio, LearningMode learningMode,
                              String phone, String contactInfo) {
        this.fullName = fullName;
        this.bio = bio;
        this.learningMode = learningMode;
        this.phone = phone;
        this.contactInfo = contactInfo;
    }

    /** Đánh dấu đã xác thực email (bước 5 gọi với thời điểm lấy từ Clock). */
    public void verifyEmail(Instant verifiedAt) {
        this.status = UserStatus.ACTIVE;
        this.emailVerifiedAt = verifiedAt;
    }

    // ---------- Admin khóa, mở khóa (D109, tuần 7) ----------
    // AdminUserService đã kiểm trạng thái và vai trò trước khi gọi (409 có câu riêng cho từng trường hợp).
    // Đổi field qua Entity (không viết tay "UPDATE users SET status = ..."), để @UpdateTimestamp vẫn ghi updated_at.

    /** ACTIVE hoặc PENDING_VERIFICATION → LOCKED. Giữ email_verified_at để mở khóa biết trả về trạng thái nào. */
    public void lock() {
        this.status = UserStatus.LOCKED;
    }

    /**
     * LOCKED → trạng thái suy ra từ email_verified_at (R06), không theo ý client: đã xác thực email thì ACTIVE,
     * chưa thì PENDING_VERIFICATION. Luôn về ACTIVE thì người chưa xác thực email thành sinh viên dùng được hệ thống.
     */
    public void unlock() {
        this.status = emailVerifiedAt != null ? UserStatus.ACTIVE : UserStatus.PENDING_VERIFICATION;
    }

    public Long getId() {
        return id;
    }

    public String getEmail() {
        return email;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public String getFullName() {
        return fullName;
    }

    public Role getRole() {
        return role;
    }

    public UserStatus getStatus() {
        return status;
    }

    public Instant getEmailVerifiedAt() {
        return emailVerifiedAt;
    }

    public LearningMode getLearningMode() {
        return learningMode;
    }

    public String getBio() {
        return bio;
    }

    public String getPhone() {
        return phone;
    }

    public String getContactInfo() {
        return contactInfo;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}
