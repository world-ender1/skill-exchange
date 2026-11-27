package com.skillexchange.review;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Đánh giá một người nhận được (TK 4.3, D105). Đường dẫn nằm dưới /api/users nên SecurityConfig đã chặn người gọi
 * không phải sinh viên ACTIVE (403) trước khi tới đây (D44). Cùng tiền tố với PublicUserController nhưng ở package
 * review (như SessionReviewController): package user không phải biết tới đánh giá.
 */
@RestController
@RequestMapping("/api/users")
public class UserReviewController {

    private final ReviewService reviewService;

    public UserReviewController(ReviewService reviewService) {
        this.reviewService = reviewService;
    }

    /** {id} kiểu long: "abc" thành 400 (D38) trước khi gọi service. */
    @GetMapping("/{id}/reviews")
    public UserReviewsResponse received(@PathVariable long id) {
        return reviewService.receivedBy(id);
    }
}
