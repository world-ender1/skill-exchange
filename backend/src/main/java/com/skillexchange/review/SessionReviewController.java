package com.skillexchange.review;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

/**
 * Gửi đánh giá (TK 4.8, D104). Đường dẫn nằm dưới /api/sessions nên SecurityConfig đã chặn người không phải sinh
 * viên ACTIVE (403) trước khi tới đây (D103, D44). Cùng tiền tố với ExchangeSessionController nhưng khác package:
 * Spring gom mọi controller lại, chỉ cần hai đường dẫn đầy đủ không trùng nhau.
 *
 * {id} kiểu long: "abc" thành 400 (D38) trước khi gọi service.
 */
@RestController
@RequestMapping("/api/sessions")
public class SessionReviewController {

    private final ReviewService reviewService;

    public SessionReviewController(ReviewService reviewService) {
        this.reviewService = reviewService;
    }

    /**
     * 201 không có header Location, như POST /api/sessions/{id}/reports (D94): chưa có API đọc một đánh giá để trỏ
     * tới. Không có body thì Spring trả 400 "Nội dung JSON không đọc được" (@RequestBody mặc định bắt buộc).
     */
    @PostMapping("/{id}/reviews")
    @ResponseStatus(HttpStatus.CREATED)
    public ReviewResponse create(@AuthenticationPrincipal Jwt jwt, @PathVariable long id,
                                 @Valid @RequestBody CreateReviewRequest body) {
        // "Tôi là ai" lấy từ claim sub của vé, không bao giờ từ tham số hay body.
        long reviewerId = Long.parseLong(jwt.getSubject());
        return reviewService.create(reviewerId, id, body.ratingValue(), body.comment());
    }
}
