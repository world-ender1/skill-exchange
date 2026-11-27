package com.skillexchange.review;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.skillexchange.IntegrationTestBase;
import com.skillexchange.TestAccounts;
import com.skillexchange.exchange.ExchangeRequest;
import com.skillexchange.exchange.ExchangeRequestRepository;
import com.skillexchange.exchange.ExchangeSession;
import com.skillexchange.exchange.ExchangeSessionRepository;
import com.skillexchange.exchange.MeetingMode;
import com.skillexchange.exchange.RequestType;
import com.skillexchange.user.UserRepository;

/**
 * Bước 1 tuần 7: Entity Review khớp bảng reviews của V1 (D30), created_at lấy từ Clock (D103), và DB vẫn là lưới
 * cuối cho các luật của bảng (Entity không tự kiểm, như tuần 6 bước 4). Bước này chưa có ca TC (kế hoạch tuần 7,
 * mục 3); test riêng của bước.
 *
 * Phiên dựng thẳng bằng Repository, không qua API: DB không ràng buộc trạng thái phiên khi chèn đánh giá
 * (luật "chỉ phiên COMPLETED" là của service, bước 2), nên phiên SCHEDULED là đủ để thử ánh xạ.
 */
class ReviewMappingTest extends IntegrationTestBase {

    private static final Instant PROPOSED = Instant.parse("2026-11-20T12:00:00Z");

    @Autowired
    private UserRepository userRepository;
    @Autowired
    private PasswordEncoder passwordEncoder;
    @Autowired
    private ExchangeRequestRepository requestRepository;
    @Autowired
    private ExchangeSessionRepository sessionRepository;
    @Autowired
    private ReviewRepository reviewRepository;

    private long an;
    private long binh;
    private long session;

    @BeforeEach
    void setUp() {
        TestAccounts accounts = new TestAccounts(mockMvc, jdbcTemplate, userRepository, passwordEncoder);
        an = accounts.activeStudent("an@student.example.edu.vn", "An");
        binh = accounts.activeStudent("binh@student.example.edu.vn", "Bình");
        session = newSession(an, binh);
    }

    /**
     * Yêu cầu dựng thẳng vẫn ở PENDING (không qua accept), nên mỗi chiều chỉ dựng được một phiên:
     * chỉ mục uq_requests_one_pending của DB chặn yêu cầu PENDING thứ hai cùng chiều.
     */
    private long newSession(long sender, long receiver) {
        ExchangeRequest request = requestRepository.save(ExchangeRequest.create(sender, receiver, RequestType.ONE_WAY,
                jdbcTemplate.queryForObject("SELECT id FROM skills WHERE name = 'Java'", Long.class), null,
                PROPOSED, (short) 90, MeetingMode.ONLINE, "https://meet.google.com/abc-defg-hij", null,
                clock.instant()));
        return sessionRepository.save(ExchangeSession.scheduleFrom(request, clock.instant())).getId();
    }

    @Test
    @DisplayName("D30, D103: lưu rồi đọc lại đánh giá – đủ cột, rating SMALLINT, created_at từ Clock; nhận xét null được")
    void d30_reviewRoundTrip() {
        clock.advance(Duration.ofHours(2));
        Review review = Review.write(session, an, binh, (short) 5, "Bạn giảng dễ hiểu", clock.instant());

        Review saved = reviewRepository.save(review);

        // save() phải persist chính object này: id do DB sinh (IDENTITY) được gán vào object đang cầm.
        assertThat(saved).isSameAs(review);
        assertThat(review.getId()).isNotNull();

        Review loaded = reviewRepository.findById(review.getId()).orElseThrow();
        assertThat(loaded.getSessionId()).isEqualTo(session);
        assertThat(loaded.getReviewerId()).isEqualTo(an);
        assertThat(loaded.getRevieweeId()).isEqualTo(binh);
        assertThat(loaded.getRating()).isEqualTo((short) 5);
        assertThat(loaded.getComment()).isEqualTo("Bạn giảng dễ hiểu");
        // Giờ của đồng hồ giả, không phải DEFAULT now() của DB hay giờ máy.
        assertThat(loaded.getCreatedAt()).isEqualTo(START.plus(Duration.ofHours(2)));

        Review withoutComment = reviewRepository.save(
                Review.write(session, binh, an, (short) 1, null, clock.instant()));
        Map<String, Object> row = jdbcTemplate.queryForMap(
                "SELECT rating, comment FROM reviews WHERE id = ?", withoutComment.getId());
        assertThat(row.get("rating")).isEqualTo(1);
        assertThat(row.get("comment")).isNull();
    }

    @Test
    @DisplayName("D92, R52: \"đã đánh giá\" suy ra từ việc có dòng reviews – theo người viết và theo phiên")
    void r52_existsBySessionAndReviewer() {
        long otherSession = newSession(binh, an);
        reviewRepository.save(Review.write(session, an, binh, (short) 4, null, clock.instant()));

        assertThat(reviewRepository.existsBySessionIdAndReviewerId(session, an)).isTrue();
        // Bình là người được đánh giá, chưa viết gì: chưa "đã đánh giá".
        assertThat(reviewRepository.existsBySessionIdAndReviewerId(session, binh)).isFalse();
        assertThat(reviewRepository.existsBySessionIdAndReviewerId(otherSession, an)).isFalse();
    }

    @Test
    @DisplayName("TK 3.3: CHECK của DB vẫn chặn tự đánh giá mình và số sao ngoài 1–5 (Entity không tự kiểm)")
    void tk33_selfReviewAndRatingOutOfRangeAreRejectedByDatabase() {
        assertThatThrownBy(() -> reviewRepository.save(
                Review.write(session, an, an, (short) 5, null, clock.instant())))
                .isInstanceOf(DataIntegrityViolationException.class);
        assertThatThrownBy(() -> reviewRepository.save(
                Review.write(session, an, binh, (short) 0, null, clock.instant())))
                .isInstanceOf(DataIntegrityViolationException.class);
        assertThatThrownBy(() -> reviewRepository.save(
                Review.write(session, an, binh, (short) 6, null, clock.instant())))
                .isInstanceOf(DataIntegrityViolationException.class);

        assertThat(reviewRepository.count()).isZero();
    }

    @Test
    @DisplayName("TK 3.3: UNIQUE (session_id, reviewer_id) chặn người viết thứ hai lần cho cùng phiên; bên kia vẫn viết được")
    void tk33_secondReviewBySameReviewerIsRejectedByDatabase() {
        reviewRepository.save(Review.write(session, an, binh, (short) 5, "Lần đầu", clock.instant()));

        assertThatThrownBy(() -> reviewRepository.save(
                Review.write(session, an, binh, (short) 1, "Lần hai", clock.instant())))
                .isInstanceOf(DataIntegrityViolationException.class);

        reviewRepository.save(Review.write(session, binh, an, (short) 4, null, clock.instant()));
        assertThat(reviewRepository.count()).isEqualTo(2);
    }
}
