package com.skillexchange.review;

import java.time.Instant;

/** Response 201 của gửi đánh giá (bảng 5.2, D104): đúng 5 khóa; comment null vẫn có khóa. */
public record ReviewResponse(Long id, Long sessionId, Short rating, String comment, Instant createdAt) {

    static ReviewResponse from(Review review) {
        return new ReviewResponse(review.getId(), review.getSessionId(), review.getRating(), review.getComment(),
                review.getCreatedAt());
    }
}
