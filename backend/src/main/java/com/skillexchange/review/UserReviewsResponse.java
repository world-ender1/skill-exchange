package com.skillexchange.review;

import java.time.Instant;
import java.util.List;

import com.skillexchange.matching.Rounding;

/**
 * Response của GET /api/users/{id}/reviews (bảng 5.2, D105): đúng 3 khóa; ratingAverage null khi chưa có đánh giá.
 * Record riêng, không dùng chung với ReviewResponse: ở đây không có sessionId (người xem là người ngoài phiên).
 */
public record UserReviewsResponse(Double ratingAverage, int reviewCount, List<ReviewItem> reviews) {

    /** Một đánh giá: đúng 5 khóa; comment null vẫn có khóa. */
    public record ReviewItem(Long id, Short rating, String comment, Instant createdAt, Reviewer reviewer) {
    }

    /** Người viết: chỉ id và họ tên (NFR-02), không email, phone, contactInfo. */
    public record Reviewer(Long id, String fullName) {
    }

    static UserReviewsResponse from(List<ReceivedReviewRow> rows) {
        List<ReviewItem> reviews = rows.stream()
                .map(row -> new ReviewItem(row.id(), row.rating(), row.comment(), row.createdAt(),
                        new Reviewer(row.reviewerId(), row.reviewerName())))
                .toList();
        return new UserReviewsResponse(ratingAverage(rows), rows.size(), reviews);
    }

    /**
     * Cùng công thức với MatchingService.ratingAverage: trung bình các số nguyên ra double, rồi làm tròn bằng chung
     * một hàm. Hai API tính trên cùng tập dòng reviews nên ra đúng một số (D105).
     */
    private static Double ratingAverage(List<ReceivedReviewRow> rows) {
        if (rows.isEmpty()) {
            return null;                    // chưa có đánh giá: giao diện hiện "Chưa có đánh giá", không phải 0 sao
        }
        double average = rows.stream().mapToInt(row -> row.rating()).average().orElseThrow();
        return Rounding.round3(average);
    }
}
