package com.skillexchange.review;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Đánh giá sau phiên – bảng reviews (TK 3.3, FR-07).
 *
 * Mỗi người tham gia phiên COMPLETED đánh giá bên kia tối đa một lần: UNIQUE (session_id, reviewer_id) của DB.
 * "Đã đánh giá" không có cột riêng, suy ra từ việc có dòng hay không (R52; ReviewRepository).
 * Luật nghiệp vụ (phiên phải COMPLETED, người viết phải tham gia phiên...) do service kiểm ở bước 2;
 * Entity không tự kiểm, CHECK và UNIQUE của DB là lưới cuối (như các Entity tuần 6).
 *
 * Mọi cột đặt updatable = false: đánh giá không sửa được (R45, D104), nên Hibernate không bao giờ sinh
 * câu UPDATE cho bảng này.
 */
@Entity
@Table(name = "reviews")
public class Review {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Khóa ngoại giữ dạng Long như các Entity tuần 6: không có quan hệ LAZY để lỡ đọc ngoài transaction.
    @Column(name = "session_id", nullable = false, updatable = false)
    private Long sessionId;

    @Column(name = "reviewer_id", nullable = false, updatable = false)
    private Long reviewerId;

    @Column(name = "reviewee_id", nullable = false, updatable = false)
    private Long revieweeId;

    // SMALLINT → Short (D30); dùng Integer thì ddl-auto: validate báo sai kiểu cột.
    @Column(nullable = false, updatable = false)
    private Short rating;

    @Column(columnDefinition = "text", updatable = false)
    private String comment;

    // Lấy từ Clock của service (D103), không dựa vào DEFAULT now() của cột.
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected Review() {
        // JPA cần constructor không tham số để dựng object khi đọc từ DB.
    }

    /**
     * Đánh giá mới. rating, comment đã được service kiểm và cắt khoảng trắng (D104); comment null = không có
     * nhận xét.
     */
    public static Review write(Long sessionId, Long reviewerId, Long revieweeId, short rating, String comment,
                               Instant createdAt) {
        Review review = new Review();
        review.sessionId = sessionId;
        review.reviewerId = reviewerId;
        review.revieweeId = revieweeId;
        review.rating = rating;
        review.comment = comment;
        review.createdAt = createdAt;
        return review;
    }

    public Long getId() {
        return id;
    }

    public Long getSessionId() {
        return sessionId;
    }

    public Long getReviewerId() {
        return reviewerId;
    }

    public Long getRevieweeId() {
        return revieweeId;
    }

    public Short getRating() {
        return rating;
    }

    public String getComment() {
        return comment;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
