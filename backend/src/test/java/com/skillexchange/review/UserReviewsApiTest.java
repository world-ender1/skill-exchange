package com.skillexchange.review;

import static com.skillexchange.exchange.ExchangeTestData.ADMIN;
import static com.skillexchange.exchange.ExchangeTestData.AN;
import static com.skillexchange.exchange.ExchangeTestData.DUNG;
import static com.skillexchange.exchange.ExchangeTestData.EM;
import static com.skillexchange.exchange.ExchangeTestData.S;
import static com.skillexchange.exchange.ExchangeTestData.T0;
import static com.skillexchange.exchange.ExchangeTestData.body;
import static com.skillexchange.exchange.ExchangeTestData.expectDetail;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.ResultActions;

import com.jayway.jsonpath.DocumentContext;
import com.jayway.jsonpath.JsonPath;
import com.skillexchange.IntegrationTestBase;
import com.skillexchange.exchange.ExchangeTestData;
import com.skillexchange.exchange.ExchangeTestData.Student;
import com.skillexchange.user.UserRepository;

/**
 * Đánh giá nhận được và Reputation thật (kế hoạch tuần 7, bước 3): TC411–TC418; D105, D106.
 * GET /api/users/{id}/reviews và GET /api/matches.
 *
 * Dữ liệu mẫu theo docs/tuan_7/kiem_thu/ca_kiem_thu.md: An, Bình, Chi có sẵn trước mỗi test, đồng hồ giả ở T0.
 * Mọi phiên được tạo và chấp nhận lúc T0 (giờ hẹn phải ở tương lai), rồi đồng hồ đi tới giờ hẹn để đi trọn qua API:
 * người nhận bắt đầu, người gửi hoàn thành, người nhận xác nhận. Phiên P = An–Bình học Java, phiên Q = Chi–Bình học
 * Kotlin (một chiều). Mốc đánh giá TR = S + 2 giờ.
 */
class UserReviewsApiTest extends IntegrationTestBase {

    // Câu của bảng 5.1 (Quyet_dinh_tuan_7.md), trùng câu của GET /api/users/{id}.
    private static final String USER_NOT_FOUND = "Không tìm thấy người dùng";

    private static final Instant TR = S.plus(Duration.ofHours(2));

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private ExchangeTestData data;
    private Student an;
    private Student binh;
    private Student chi;

    @BeforeEach
    void setUp() throws Exception {
        data = new ExchangeTestData(mockMvc, jdbcTemplate, userRepository, passwordEncoder);
        // Chạy sau @BeforeEach của lớp cha (xóa dữ liệu, đặt đồng hồ về START), nên ghi đè được.
        clock.setInstant(T0);
        an = data.an();
        binh = data.binh();
        chi = data.chi();
    }

    // ---------- Tiện ích ----------

    /**
     * Phiên SCHEDULED: sender gửi yêu cầu ONE_WAY học skill với giờ hẹn startAt, receiver chấp nhận ngay ở đồng hồ
     * hiện tại. Gọi nhiều lần cho cùng cặp được: yêu cầu trước đã ACCEPTED nên không còn PENDING chặn.
     */
    private long scheduled(Student sender, Student receiver, String skill, Instant startAt) throws Exception {
        Map<String, Object> body = data.oneWay(receiver.id(), skill);
        body.put("proposedStartAt", startAt.toString());
        return data.acceptToSession(receiver, data.create(sender, body));
    }

    /** Đi trọn phiên tới COMPLETED ở đồng hồ hiện tại (phải từ giờ hẹn − 15 phút trở đi). */
    private void finish(long session, Student sender, Student receiver) throws Exception {
        data.start(receiver.token(), session).andExpect(status().isOk());
        data.complete(sender.token(), session).andExpect(status().isOk());
        data.complete(receiver.token(), session).andExpect(status().isOk());
        assertThat(data.sessionStatus(session)).isEqualTo("COMPLETED");
    }

    /**
     * Vặn đồng hồ rồi đăng nhập lại cả ba. Vé chỉ có hạn 24 giờ và được kiểm bằng cùng đồng hồ giả (D18), nên đi từ
     * T0 tới quanh giờ hẹn S (hơn 2 ngày) thì vé cũ thành 401.
     */
    private void moveClockTo(Instant instant) throws Exception {
        clock.setInstant(instant);
        an = data.relogin(an);
        binh = data.relogin(binh);
        chi = data.relogin(chi);
    }

    /** Gửi đánh giá, phải ra 201; trả id đánh giá. */
    private long review(Student reviewer, long session, String json) throws Exception {
        String response = body(data.review(reviewer.token(), session, json).andExpect(status().isCreated()));
        return ((Number) JsonPath.read(response, "$.id")).longValue();
    }

    private long rate(Student reviewer, long session, int rating) throws Exception {
        return review(reviewer, session, "{\"rating\": " + rating + "}");
    }

    /** GET /api/users/{id}/reviews. userId kiểu Object để truyền được cả "abc". */
    private ResultActions receivedReviews(String token, Object userId) throws Exception {
        return mockMvc.perform(get("/api/users/" + userId + "/reviews")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token));
    }

    private static List<Long> reviewIds(String response) {
        List<Number> raw = JsonPath.read(response, "$.reviews[*].id");
        return raw.stream().map(Number::longValue).toList();
    }

    /** Thẻ của userId trong GET /api/matches?type=... mà viewer thấy; phải có đúng một thẻ. */
    private DocumentContext card(Student viewer, String type, long userId) throws Exception {
        String response = body(mockMvc.perform(get("/api/matches?type=" + type)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + viewer.token()))
                .andExpect(status().isOk()));
        List<Map<String, Object>> cards = JsonPath.read(response, "$.items[?(@.userId == " + userId + ")]");
        assertThat(cards).as("thẻ của người dùng " + userId).hasSize(1);
        return JsonPath.parse(cards.get(0));
    }

    private static double reputation(DocumentContext card) {
        return card.<Number>read("$.forward.reputation").doubleValue();
    }

    private long idOf(String email) {
        return jdbcTemplate.queryForObject("SELECT id FROM users WHERE email = ?", Long.class, email);
    }

    // ================= Đánh giá nhận được (D105) =================

    @Test
    @DisplayName("TC411 Bình chưa có đánh giá: 200 đúng 3 khóa, ratingAverage null, reviewCount 0, reviews []")
    void tc411_noReviewsYet() throws Exception {
        String response = body(receivedReviews(chi.token(), binh.id())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ratingAverage").value(nullValue()))
                .andExpect(jsonPath("$.reviewCount").value(0))
                .andExpect(jsonPath("$.reviews", hasSize(0))));
        Map<String, Object> json = JsonPath.read(response, "$");
        assertThat(json).containsOnlyKeys("ratingAverage", "reviewCount", "reviews");
    }

    @Test
    @DisplayName("TC412 ba đánh giá An viết cho Bình: 4.333, reviewCount 3; xếp createdAt rồi id giảm dần; mỗi phần tử 5 khóa, reviewer {id, fullName}; không lộ email, liên hệ")
    void tc412_shapeOrderAndPrivacy() throws Exception {
        long s1 = scheduled(an, binh, "Java", S);
        long s2 = scheduled(an, binh, "Java", S.plus(Duration.ofHours(3)));
        long s3 = scheduled(an, binh, "Java", S.plus(Duration.ofHours(6)));
        moveClockTo(S.plus(Duration.ofHours(6)));
        finish(s1, an, binh);
        finish(s2, an, binh);
        finish(s3, an, binh);

        Instant tx = S.plus(Duration.ofHours(7));                     // 2026-11-20T19:00:00Z
        clock.setInstant(tx);
        long r1 = review(an, s1, "{\"rating\": 5, \"comment\": \"Tốt\"}");
        clock.setInstant(tx.plus(Duration.ofHours(1)));
        long r2 = rate(an, s2, 4);
        long r3 = rate(an, s3, 4);

        String response = body(receivedReviews(chi.token(), binh.id())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ratingAverage").value(4.333))   // 13/3 làm tròn 3 chữ số
                .andExpect(jsonPath("$.reviewCount").value(3))
                .andExpect(jsonPath("$.reviews[0].rating").value(4))
                .andExpect(jsonPath("$.reviews[0].comment").value(nullValue()))
                .andExpect(jsonPath("$.reviews[0].createdAt").value("2026-11-20T20:00:00Z"))
                .andExpect(jsonPath("$.reviews[2].rating").value(5))
                .andExpect(jsonPath("$.reviews[2].comment").value("Tốt"))
                .andExpect(jsonPath("$.reviews[2].createdAt").value("2026-11-20T19:00:00Z")));

        // r2, r3 cùng createdAt (TX + 1 giờ) nên id lớn hơn đứng trước.
        assertThat(reviewIds(response)).containsExactly(r3, r2, r1);
        for (int i = 0; i < 3; i++) {
            Map<String, Object> review = JsonPath.read(response, "$.reviews[" + i + "]");
            assertThat(review).containsOnlyKeys("id", "rating", "comment", "createdAt", "reviewer");
            Map<String, Object> reviewer = JsonPath.read(response, "$.reviews[" + i + "].reviewer");
            assertThat(reviewer).containsOnlyKeys("id", "fullName");
            assertThat(((Number) reviewer.get("id")).longValue()).isEqualTo(an.id());
            assertThat(reviewer.get("fullName")).isEqualTo("An");
        }
        // Không có mã phiên, email, liên hệ của người viết (NFR-02).
        assertThat(response).doesNotContain("sessionId", AN, "0901000001", "Zalo: An");
    }

    @Test
    @DisplayName("TC413a Bình nhận 5, 5, 4: ratingAverage 4.667 (14/3 làm tròn HALF_UP 3 chữ số), reviewCount 3")
    void tc413a_roundsHalfUpToThreeDigits() throws Exception {
        long p1 = scheduled(an, binh, "Java", S);
        long p2 = scheduled(an, binh, "Java", S.plus(Duration.ofHours(3)));
        long q = scheduled(chi, binh, "Kotlin", S);
        moveClockTo(S.plus(Duration.ofHours(3)));
        finish(p1, an, binh);
        finish(p2, an, binh);
        finish(q, chi, binh);

        clock.setInstant(S.plus(Duration.ofHours(4)));
        rate(an, p1, 5);
        rate(an, p2, 5);
        rate(chi, q, 4);

        receivedReviews(chi.token(), binh.id())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ratingAverage").value(4.667))
                .andExpect(jsonPath("$.reviewCount").value(3));
    }

    @Test
    @DisplayName("TC413b An nhận 5, 4 (Bình viết): ratingAverage 4.5, reviewCount 2")
    void tc413b_averageOfTwo() throws Exception {
        long p1 = scheduled(an, binh, "Java", S);
        long p2 = scheduled(an, binh, "Java", S.plus(Duration.ofHours(3)));
        moveClockTo(S.plus(Duration.ofHours(3)));
        finish(p1, an, binh);
        finish(p2, an, binh);

        clock.setInstant(S.plus(Duration.ofHours(4)));
        rate(binh, p1, 5);
        rate(binh, p2, 4);

        receivedReviews(chi.token(), an.id())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ratingAverage").value(4.5))
                .andExpect(jsonPath("$.reviewCount").value(2));
    }

    @Test
    @DisplayName("TC414 người không có, chưa xác thực, bị khóa, admin: 404 cùng câu; \"abc\" 400; xem của mình 200; admin, chưa xác thực gọi 403; không vé 401")
    void tc414_whoCanBeViewedAndWhoCanCall() throws Exception {
        String dungToken = data.dungToken();
        data.emTokenThenLocked();
        String adminToken = data.adminToken();

        // Cùng một câu cho mọi trường hợp: người ngoài không dò được "id này có tài khoản nhưng bị khóa".
        for (long id : List.of(99999L, idOf(DUNG), idOf(EM), idOf(ADMIN))) {
            expectDetail(receivedReviews(chi.token(), id), 404, USER_NOT_FOUND);
        }
        receivedReviews(chi.token(), "abc").andExpect(status().isBadRequest());
        receivedReviews(binh.token(), binh.id()).andExpect(status().isOk());

        // Người GỌI không phải sinh viên ACTIVE: chặn ở filter (D44).
        receivedReviews(adminToken, binh.id()).andExpect(status().isForbidden());
        receivedReviews(dungToken, binh.id()).andExpect(status().isForbidden());
        mockMvc.perform(get("/api/users/" + binh.id() + "/reviews")).andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("TC415 An chấm Bình 1 rồi bị khóa, Chi chấm 5: đánh giá của An vẫn hiện và vẫn tính (3.0, reviewCount 2), bằng số ở thẻ Bình của /api/matches")
    void tc415_reviewByLockedReviewerStillCounts() throws Exception {
        long p = scheduled(an, binh, "Java", S);
        long q = scheduled(chi, binh, "Kotlin", S);
        moveClockTo(S);
        finish(p, an, binh);
        finish(q, chi, binh);

        clock.setInstant(TR);
        long byAn = rate(an, p, 1);
        long byChi = rate(chi, q, 5);
        jdbcTemplate.update("UPDATE users SET status = 'LOCKED' WHERE id = ?", an.id());

        String response = body(receivedReviews(chi.token(), binh.id())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ratingAverage").value(3.0))
                .andExpect(jsonPath("$.reviewCount").value(2)));
        // Cùng createdAt TR: đánh giá của Chi (id lớn hơn) đứng trước.
        assertThat(reviewIds(response)).containsExactly(byChi, byAn);
        assertThat(JsonPath.<String>read(response, "$.reviews[1].reviewer.fullName")).isEqualTo("An");

        // Cùng nguồn với /api/matches: mọi dòng reviews có reviewee_id là Bình (D105).
        DocumentContext binhCard = card(chi, "ONE_WAY", binh.id());
        assertThat(binhCard.<Number>read("$.ratingAverage").doubleValue()).isEqualTo(3.0);
        assertThat(binhCard.<Number>read("$.reviewCount").intValue()).isEqualTo(2);
    }

    @Test
    @DisplayName("TC416 Bình đã có đánh giá: GET /api/users/{Bình} vẫn đúng 7 khóa, không có ratingAverage, reviewCount")
    void tc416_publicProfileUnchanged() throws Exception {
        long p = scheduled(an, binh, "Java", S);
        moveClockTo(S);
        finish(p, an, binh);
        clock.setInstant(TR);
        rate(an, p, 5);

        String response = body(mockMvc.perform(get("/api/users/" + binh.id())
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + chi.token()))
                .andExpect(status().isOk()));
        Map<String, Object> profile = JsonPath.read(response, "$");
        assertThat(profile).containsOnlyKeys(
                "id", "fullName", "bio", "learningMode", "teachSkills", "learnSkills", "availability");
    }

    // ================= Reputation qua /api/matches (D106) =================

    @Test
    @DisplayName("TC417a P hoàn thành, An chấm Bình 5, Bình chấm An 3: forward.reputation = 0.7 × RatingNorm + 0.3 × 1 ở cả hai phía")
    void tc417a_reputationFromRealReviews() throws Exception {
        long p = scheduled(an, binh, "Java", S);
        moveClockTo(S);
        finish(p, an, binh);
        clock.setInstant(TR);

        rate(an, p, 5);
        DocumentContext binhCard = card(an, "TWO_WAY", binh.id());
        assertThat(reputation(binhCard)).isCloseTo(0.7 * ((5 - 1) / 4.0) + 0.3 * 1, within(1e-9));
        assertThat(binhCard.<Number>read("$.ratingAverage").doubleValue()).isEqualTo(5.0);
        assertThat(binhCard.<Number>read("$.reviewCount").intValue()).isEqualTo(1);

        rate(binh, p, 3);
        DocumentContext anCard = card(binh, "TWO_WAY", an.id());
        assertThat(reputation(anCard)).isCloseTo(0.7 * ((3 - 1) / 4.0) + 0.3 * 1, within(1e-9));
    }

    @Test
    @DisplayName("TC417b P hoàn thành, An chấm Bình 1: forward.reputation = 0.7 × 0 + 0.3 × 1")
    void tc417b_lowestRating() throws Exception {
        long p = scheduled(an, binh, "Java", S);
        moveClockTo(S);
        finish(p, an, binh);
        clock.setInstant(TR);

        rate(an, p, 1);
        assertThat(reputation(card(an, "TWO_WAY", binh.id())))
                .isCloseTo(0.7 * ((1 - 1) / 4.0) + 0.3 * 1, within(1e-9));
    }

    @Test
    @DisplayName("TC418 Bình (người dạy) chấm Chi 2 trong phiên một chiều Q: tính vào Reputation của Chi khi Chi là ứng viên dạy của An (R44)")
    void tc418_learnerRatingCountsWhenTeaching() throws Exception {
        long q = scheduled(chi, binh, "Kotlin", S);
        moveClockTo(S);
        finish(q, chi, binh);
        clock.setInstant(TR);

        rate(binh, q, 2);
        DocumentContext chiCard = card(an, "ONE_WAY", chi.id());
        assertThat(reputation(chiCard)).isCloseTo(0.7 * ((2 - 1) / 4.0) + 0.3 * 1, within(1e-9));
        assertThat(chiCard.<Number>read("$.ratingAverage").doubleValue()).isEqualTo(2.0);
        assertThat(chiCard.<Number>read("$.reviewCount").intValue()).isEqualTo(1);
    }
}
