package com.skillexchange.review;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/** Truy cập bảng reviews: lưu đánh giá (bước 2), đọc đánh giá nhận được (bước 3). */
public interface ReviewRepository extends JpaRepository<Review, Long> {

    /**
     * reviewerId đã viết đánh giá cho phiên chưa (R52: "đã đánh giá" = có dòng reviews).
     * Dùng chung cho myReviewed của chi tiết phiên (D92) và bước kiểm "Bạn đã đánh giá phiên này" (D104),
     * để quy tắc chỉ nằm một chỗ. Spring Data đọc tên hàm (existsBy + SessionId + And + ReviewerId) và tự sinh
     * câu truy vấn kiểm có dòng khớp hay không; không phải viết JPQL.
     */
    boolean existsBySessionIdAndReviewerId(Long sessionId, Long reviewerId);

    /**
     * Mọi đánh giá revieweeId nhận được, kèm tên người viết, trong MỘT câu (không N+1: không đọc từng người viết).
     * Review giữ reviewer_id dạng Long nên JOIN User theo điều kiện ON, như REQUEST_ROW_QUERY tuần 6.
     *
     * Không lọc trạng thái người viết: đánh giá do người nay đã bị khóa viết vẫn hiện (Q8, D105), cùng nguồn với
     * MatchingDataRepository.findRatingsReceived nên ratingAverage, reviewCount khớp /api/matches.
     * Xếp created_at rồi id giảm dần: hai đánh giá cùng thời điểm vẫn có thứ tự cố định.
     */
    @Query("""
            SELECT new com.skillexchange.review.ReceivedReviewRow(
                r.id, r.rating, r.comment, r.createdAt, reviewer.id, reviewer.fullName)
            FROM Review r
            JOIN User reviewer ON reviewer.id = r.reviewerId
            WHERE r.revieweeId = :revieweeId
            ORDER BY r.createdAt DESC, r.id DESC
            """)
    List<ReceivedReviewRow> findReceivedRows(@Param("revieweeId") Long revieweeId);
}
