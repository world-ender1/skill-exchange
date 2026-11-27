package com.skillexchange.review;

import java.time.Instant;

/**
 * Một đánh giá ai đó nhận được, kèm tên người viết, đọc bằng MỘT câu JPQL (ReviewRepository.findReceivedRows).
 *
 * public và dùng kiểu bọc như RequestRow tuần 6: Hibernate gọi constructor này từ "SELECT new ...".
 * Chỉ có các cột được phép lộ ra (D105): không có email, phone, contact_info, mã phiên.
 */
public record ReceivedReviewRow(
        Long id,
        Short rating,
        String comment,
        Instant createdAt,
        Long reviewerId,
        String reviewerName) {
}
