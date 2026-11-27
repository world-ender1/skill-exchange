package com.skillexchange.review;

import org.springframework.data.jpa.repository.JpaRepository;

/** Truy cập bảng reviews: lưu đánh giá (bước 2), đọc đánh giá nhận được (bước 3). */
public interface ReviewRepository extends JpaRepository<Review, Long> {

    /**
     * reviewerId đã viết đánh giá cho phiên chưa (R52: "đã đánh giá" = có dòng reviews).
     * Dùng chung cho myReviewed của chi tiết phiên (D92) và bước kiểm "Bạn đã đánh giá phiên này" (D104),
     * để quy tắc chỉ nằm một chỗ. Spring Data đọc tên hàm (existsBy + SessionId + And + ReviewerId) và tự sinh
     * câu truy vấn kiểm có dòng khớp hay không; không phải viết JPQL.
     */
    boolean existsBySessionIdAndReviewerId(Long sessionId, Long reviewerId);
}
