package com.skillexchange.review;

import java.time.Clock;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.skillexchange.common.ConflictException;
import com.skillexchange.common.ForbiddenException;
import com.skillexchange.common.NotFoundException;
import com.skillexchange.exchange.ExchangeRequest;
import com.skillexchange.exchange.ExchangeRequestRepository;
import com.skillexchange.exchange.ExchangeSession;
import com.skillexchange.exchange.ExchangeSessionRepository;
import com.skillexchange.exchange.SessionStatus;
import com.skillexchange.user.PublicUserService;

/**
 * Đánh giá sau phiên (FR-07): gửi đánh giá (D104) và đọc đánh giá một người nhận được (D105).
 * Gửi: bước (1) của D104 (dữ liệu body) đã chạy ở @Valid trước khi vào đây; service kiểm (2)–(5) theo đúng thứ tự:
 * 404 → 403 → 409 phiên chưa xong → 409 đã đánh giá.
 */
@Service
public class ReviewService {

    // Câu của bảng 5.1 (Quyet_dinh_tuan_7.md). Hai câu đầu trùng câu của API phiên (bảng 2.1 tuần 6).
    private static final String SESSION_NOT_FOUND = "Không tìm thấy phiên";
    private static final String NOT_PARTICIPANT = "Bạn không tham gia phiên này";
    private static final String NOT_COMPLETED = "Chỉ đánh giá được phiên đã hoàn thành";
    private static final String ALREADY_REVIEWED = "Bạn đã đánh giá phiên này";

    private final ExchangeSessionRepository sessionRepository;
    private final ExchangeRequestRepository requestRepository;
    private final ReviewRepository reviewRepository;
    private final PublicUserService publicUserService;
    private final Clock clock;

    public ReviewService(ExchangeSessionRepository sessionRepository,
                         ExchangeRequestRepository requestRepository,
                         ReviewRepository reviewRepository,
                         PublicUserService publicUserService,
                         Clock clock) {
        this.sessionRepository = sessionRepository;
        this.requestRepository = requestRepository;
        this.reviewRepository = reviewRepository;
        this.publicUserService = publicUserService;
        this.clock = clock;
    }

    /**
     * GET /api/users/{id}/reviews (D105). Quyền của người GỌI (sinh viên ACTIVE) đã kiểm ở filter (D44); ở đây chỉ
     * kiểm người ĐƯỢC XEM, cùng quy tắc với hồ sơ công khai. Xem của chính mình cũng đi qua đúng đường này.
     */
    @Transactional(readOnly = true)
    public UserReviewsResponse receivedBy(long userId) {
        publicUserService.findVisible(userId);
        List<ReceivedReviewRow> rows = reviewRepository.findReceivedRows(userId);
        return UserReviewsResponse.from(rows);
    }

    /**
     * POST /api/sessions/{id}/reviews. rating đã là số nguyên 1–5, comment đã cắt khoảng trắng (null = không có).
     *
     * Không xét trạng thái tài khoản bên kia (R37, Q8). Không đổi version của phiên: phiên COMPLETED là trạng thái
     * cuối, không thao tác nào khác ghi lên nó (D104). Hai lệnh gửi song song cùng qua bước kiểm "đã đánh giá"
     * thì UNIQUE (session_id, reviewer_id) của DB chặn lệnh sau, lưới D24 trả 409.
     */
    @Transactional
    public ReviewResponse create(long reviewerId, long sessionId, short rating, String comment) {
        ExchangeSession session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new NotFoundException(SESSION_NOT_FOUND));
        long revieweeId = otherParticipant(session, reviewerId);
        if (session.getStatus() != SessionStatus.COMPLETED) {
            throw new ConflictException(NOT_COMPLETED);
        }
        if (reviewRepository.existsBySessionIdAndReviewerId(sessionId, reviewerId)) {
            throw new ConflictException(ALREADY_REVIEWED);
        }

        // IDENTITY: save chạy INSERT ngay để có id. Lỗi unique (đánh giá khác vừa commit) nổ ra ở dòng này.
        Review review = reviewRepository.save(
                Review.write(sessionId, reviewerId, revieweeId, rating, comment, clock.instant()));
        return ReviewResponse.from(review);
    }

    /**
     * Người được đánh giá = người tham gia còn lại (người gửi hoặc người nhận của yêu cầu gốc).
     * 403 nếu người gọi không tham gia phiên.
     */
    private long otherParticipant(ExchangeSession session, long reviewerId) {
        // request_id là khóa ngoại NOT NULL nên yêu cầu gốc luôn có.
        ExchangeRequest request = requestRepository.findById(session.getRequestId()).orElseThrow();
        if (reviewerId == request.getSenderId()) {
            return request.getReceiverId();
        }
        if (reviewerId == request.getReceiverId()) {
            return request.getSenderId();
        }
        throw new ForbiddenException(NOT_PARTICIPANT);
    }
}
