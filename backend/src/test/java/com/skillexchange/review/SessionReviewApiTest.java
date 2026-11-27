package com.skillexchange.review;

import static com.skillexchange.exchange.ExchangeTestData.S;
import static com.skillexchange.exchange.ExchangeTestData.T0;
import static com.skillexchange.exchange.ExchangeTestData.T1;
import static com.skillexchange.exchange.ExchangeTestData.body;
import static com.skillexchange.exchange.ExchangeTestData.expectDetail;
import static com.skillexchange.exchange.ExchangeTestData.expectFieldError;
import static com.skillexchange.exchange.ExchangeTestData.quote;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.Timestamp;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import javax.sql.DataSource;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.ResultActions;

import com.jayway.jsonpath.JsonPath;
import com.skillexchange.IntegrationTestBase;
import com.skillexchange.exchange.ExchangeTestData;
import com.skillexchange.exchange.ExchangeTestData.Student;
import com.skillexchange.user.UserRepository;

/**
 * Gửi đánh giá (kế hoạch tuần 7, bước 2): TC401–TC410; D103, D104, bảng 5.1, cột reviews của bảng 5.3.
 * POST /api/sessions/{id}/reviews.
 *
 * Dữ liệu mẫu theo docs/tuan_7/kiem_thu/ca_kiem_thu.md (dùng lại An, Bình, Chi của tuần 6): An và Bình có sẵn
 * trước mỗi test, đồng hồ giả ở T0. Phiên P = An gửi R0 lúc T0, Bình chấp nhận lúc T1; start_at = S.
 * "P hoàn thành": S − 15 phút Bình bắt đầu, S + 90 phút An hoàn thành, S + 91 phút Bình xác nhận.
 * Mốc đánh giá TR = S + 2 giờ.
 */
class SessionReviewApiTest extends IntegrationTestBase {

    // Câu detail và câu lỗi theo trường của bảng 5.1 (Quyet_dinh_tuan_7.md).
    private static final String RATING_MISSING = "Chưa chọn số sao";
    private static final String RATING_RANGE = "Số sao từ 1 đến 5";
    private static final String COMMENT_TOO_LONG = "Nhận xét dài tối đa 1000 ký tự";
    private static final String SESSION_NOT_FOUND = "Không tìm thấy phiên";
    private static final String NOT_PARTICIPANT = "Bạn không tham gia phiên này";
    private static final String NOT_COMPLETED = "Chỉ đánh giá được phiên đã hoàn thành";
    private static final String ALREADY_REVIEWED = "Bạn đã đánh giá phiên này";
    private static final String UNREADABLE = "Nội dung JSON không đọc được";
    private static final String DUPLICATE = "Dữ liệu xung đột với dữ liệu đã có";

    private static final Instant TR = S.plus(Duration.ofHours(2));

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    /** Kết nối JDBC riêng cho TC410 (một giao dịch khác ngoài ứng dụng). */
    @Autowired
    private DataSource dataSource;

    private ExchangeTestData data;
    private Student an;
    private Student binh;

    @BeforeEach
    void setUp() throws Exception {
        data = new ExchangeTestData(mockMvc, jdbcTemplate, userRepository, passwordEncoder);
        // Chạy sau @BeforeEach của lớp cha (xóa dữ liệu, đặt đồng hồ về START), nên ghi đè được.
        clock.setInstant(T0);
        an = data.an();
        binh = data.binh();
    }

    // ---------- Tiện ích ----------

    /** Phiên P: An gửi R0 lúc T0, Bình chấp nhận lúc T1. Đồng hồ để lại ở T1. */
    private long sessionP() throws Exception {
        long requestId = data.create(an, data.r0(binh.id()));
        clock.setInstant(T1);
        return data.acceptToSession(binh, requestId);
    }

    /** "P hoàn thành" (mục Phiên mẫu của ca kiểm thử). Đồng hồ để lại ở S + 91 phút. */
    private long completedP() throws Exception {
        long p = sessionP();
        moveClockTo(S.minus(Duration.ofMinutes(15)));
        data.start(binh.token(), p).andExpect(status().isOk());
        clock.setInstant(S.plus(Duration.ofMinutes(90)));
        data.complete(an.token(), p).andExpect(status().isOk());
        clock.setInstant(S.plus(Duration.ofMinutes(91)));
        data.complete(binh.token(), p).andExpect(status().isOk());
        assertThat(data.sessionStatus(p)).isEqualTo("COMPLETED");
        return p;
    }

    /**
     * Vặn đồng hồ rồi đăng nhập lại An và Bình. Vé chỉ có hạn 24 giờ và được kiểm bằng cùng đồng hồ giả (D18),
     * nên đi từ T0 tới quanh giờ hẹn S (hơn 2 ngày) thì vé cũ thành 401.
     */
    private void moveClockTo(Instant instant) throws Exception {
        clock.setInstant(instant);
        an = data.relogin(an);
        binh = data.relogin(binh);
    }

    private ResultActions review(Student who, Object sessionId, String json) throws Exception {
        return data.review(who.token(), sessionId, json);
    }

    private int reviewCount() {
        return jdbcTemplate.queryForObject("SELECT count(*) FROM reviews", Integer.class);
    }

    private Map<String, Object> reviewRow(long sessionId, long reviewerId) {
        return jdbcTemplate.queryForMap("""
                SELECT reviewee_id, rating, comment, created_at FROM reviews
                WHERE session_id = ? AND reviewer_id = ?
                """, sessionId, reviewerId);
    }

    private static Instant instant(Object timestamp) {
        return ((Timestamp) timestamp).toInstant();
    }

    // ================= Dữ liệu (D103, D104) =================

    @Test
    @DisplayName("TC401 An rồi Bình đánh giá P: 201 đúng 5 khóa, không Location; reviewee là bên kia; created_at từ Clock; version phiên không đổi; myReviewed theo người xem")
    void tc401_bothParticipantsReview() throws Exception {
        long p = completedP();
        Object versionBefore = data.sessionSnapshot(p).get("version");
        clock.setInstant(TR);

        String response = body(review(an, p, "{\"rating\": 5, \"comment\": \"  Bạn giảng dễ hiểu  \"}")
                .andExpect(status().isCreated())
                .andExpect(header().doesNotExist(HttpHeaders.LOCATION))
                .andExpect(jsonPath("$.sessionId").value(p))
                .andExpect(jsonPath("$.rating").value(5))
                .andExpect(jsonPath("$.comment").value("Bạn giảng dễ hiểu"))
                .andExpect(jsonPath("$.createdAt").value("2026-11-20T14:00:00Z")));
        Map<String, Object> created = JsonPath.read(response, "$");
        assertThat(created).containsOnlyKeys("id", "sessionId", "rating", "comment", "createdAt");

        Map<String, Object> anRow = reviewRow(p, an.id());
        assertThat(((Number) anRow.get("reviewee_id")).longValue()).isEqualTo(binh.id());
        assertThat(instant(anRow.get("created_at"))).isEqualTo(TR);
        // Gửi đánh giá không đổi version của phiên (D104).
        assertThat(data.sessionSnapshot(p).get("version")).isEqualTo(versionBefore);

        data.getSession(an.token(), p).andExpect(jsonPath("$.myReviewed").value(true));
        data.getSession(binh.token(), p).andExpect(jsonPath("$.myReviewed").value(false));

        clock.setInstant(TR.plus(Duration.ofHours(1)));
        review(binh, p, "{\"rating\": 4}")
                .andExpect(status().isCreated())
                // Khóa comment có mặt với giá trị null (bảng 5.2: mọi khóa luôn có mặt).
                .andExpect(jsonPath("$.comment").value(nullValue()));

        Map<String, Object> binhRow = reviewRow(p, binh.id());
        assertThat(((Number) binhRow.get("reviewee_id")).longValue()).isEqualTo(an.id());
        assertThat(instant(binhRow.get("created_at"))).isEqualTo(TR.plus(Duration.ofHours(1)));
        data.getSession(binh.token(), p).andExpect(jsonPath("$.myReviewed").value(true));
    }

    @Test
    @DisplayName("TC402 rating 0, 6, -1, 4.5, \"4.5\" → Số sao từ 1 đến 5; null → Chưa chọn số sao; 4.0 lưu 4; chuỗi \"1\" lưu 1")
    void tc402_ratingRange() throws Exception {
        long p = completedP();
        clock.setInstant(TR);

        for (String rating : List.of("0", "6", "-1", "4.5", "\"4.5\"")) {
            expectFieldError(review(an, p, "{\"rating\": " + rating + "}"), "rating", RATING_RANGE);
        }
        expectFieldError(review(an, p, "{\"rating\": null}"), "rating", RATING_MISSING);
        assertThat(reviewCount()).isZero();

        review(an, p, "{\"rating\": 4.0}")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.rating").value(4));
        assertThat(((Number) reviewRow(p, an.id()).get("rating")).intValue()).isEqualTo(4);

        // Chuỗi số được đọc như số, như các ô số khác (D104, ⚠1 của ca kiểm thử).
        review(binh, p, "{\"rating\": \"1\"}")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.rating").value(1));
    }

    @Test
    @DisplayName("TC403 không body, true, \"abc\" → JSON không đọc được; {} → Chưa chọn số sao; rating 6 + nhận xét 1001 → hai lỗi cùng lúc")
    void tc403_bodyShape() throws Exception {
        long p = completedP();
        clock.setInstant(TR);
        String path = "/api/sessions/" + p + "/reviews";

        expectDetail(data.postWithoutBody(an.token(), path), 400, UNREADABLE);
        expectFieldError(review(an, p, "{}"), "rating", RATING_MISSING);
        expectFieldError(review(an, p, "{\"comment\": \"Tốt\"}"), "rating", RATING_MISSING);
        expectDetail(review(an, p, "{\"rating\": true}"), 400, UNREADABLE);
        expectDetail(review(an, p, "{\"rating\": \"abc\"}"), 400, UNREADABLE);

        review(an, p, "{\"rating\": 6, \"comment\": " + quote("c".repeat(1001)) + "}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors", hasSize(2)))
                .andExpect(jsonPath("$.errors[*].field", containsInAnyOrder("rating", "comment")));

        assertThat(reviewCount()).isZero();
    }

    @Test
    @DisplayName("TC404 nhận xét 1001 → 400; 1000 sau khi cắt được nhận; chỉ khoảng trắng → lưu NULL")
    void tc404_commentBoundary() throws Exception {
        long p = completedP();
        clock.setInstant(TR);

        expectFieldError(review(an, p, "{\"rating\": 5, \"comment\": " + quote("c".repeat(1001)) + "}"),
                "comment", COMMENT_TOO_LONG);
        assertThat(reviewCount()).isZero();

        String comment = "c".repeat(1000);
        review(an, p, "{\"rating\": 5, \"comment\": " + quote("  " + comment + "  ") + "}")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.comment").value(comment));

        review(binh, p, "{\"rating\": 3, \"comment\": \"   \"}")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.comment").value(nullValue()));
        assertThat(reviewRow(p, binh.id()).get("comment")).isNull();
    }

    // ================= Trạng thái phiên (bảng 5.3, spec 7.1 nhóm 5) =================

    @Test
    @DisplayName("TC405 phiên SCHEDULED, IN_PROGRESS, WAITING_CONFIRMATION (có và không có báo cáo), CANCELLED (hai đường): mọi lệnh 409, dữ liệu không đổi")
    void tc405_onlyCompletedSessionsCanBeReviewed() throws Exception {
        // Sáu phiên An–Bình, cùng giờ hẹn S, tạo khi đồng hồ còn ở T0.
        long scheduled = data.session(an, binh);
        long inProgress = data.session(an, binh);
        long waiting = data.session(an, binh);
        long waitingReported = data.session(an, binh);
        long cancelledEarly = data.session(an, binh);
        long cancelledLate = data.session(an, binh);
        data.cancelSession(an.token(), cancelledEarly, "Bận đột xuất").andExpect(status().isOk());

        moveClockTo(S.minus(Duration.ofMinutes(15)));
        for (long id : List.of(inProgress, waiting, waitingReported, cancelledLate)) {
            data.start(binh.token(), id).andExpect(status().isOk());
        }
        data.cancelSession(an.token(), cancelledLate, "Mất mạng").andExpect(status().isOk());
        clock.setInstant(S.plus(Duration.ofMinutes(90)));
        data.complete(an.token(), waiting).andExpect(status().isOk());
        data.complete(an.token(), waitingReported).andExpect(status().isOk());
        clock.setInstant(S.plus(Duration.ofMinutes(100)));
        data.report(binh.token(), waitingReported, "An chưa dạy xong").andExpect(status().isCreated());
        clock.setInstant(TR);

        for (long id : List.of(scheduled, inProgress, waiting, waitingReported, cancelledEarly, cancelledLate)) {
            Map<String, Object> before = data.sessionSnapshot(id);
            for (Student who : List.of(an, binh)) {
                expectDetail(review(who, id, "{\"rating\": 5}"), 409, NOT_COMPLETED);
            }
            assertThat(data.sessionSnapshot(id)).as("phiên %d", id).isEqualTo(before);
        }
        assertThat(reviewCount()).isZero();
    }

    @Test
    @DisplayName("TC406 mỗi người một lần: lần hai 409 và không sửa đánh giá cũ; bên kia vẫn đánh giá được")
    void tc406_onceForEachParticipant() throws Exception {
        long p = completedP();
        clock.setInstant(TR);

        review(an, p, "{\"rating\": 5, \"comment\": \"Lần đầu\"}").andExpect(status().isCreated());
        expectDetail(review(an, p, "{\"rating\": 1, \"comment\": \"Lần hai\"}"), 409, ALREADY_REVIEWED);

        Map<String, Object> anRow = reviewRow(p, an.id());
        assertThat(((Number) anRow.get("rating")).intValue()).isEqualTo(5);
        assertThat(anRow.get("comment")).isEqualTo("Lần đầu");

        review(binh, p, "{\"rating\": 4}").andExpect(status().isCreated());
        assertThat(reviewCount()).isEqualTo(2);
    }

    // ================= Quyền và thứ tự kiểm (D103, D87) =================

    @Test
    @DisplayName("TC407 người ngoài 403 (kể cả phiên chưa COMPLETED: 403 trước 409); {id} 99999 → 404, abc → 400; 400 trước 404 và trước 403")
    void tc407_participantsOnlyAndCheckOrder() throws Exception {
        Student chi = data.chi();
        long p = completedP();
        clock.setInstant(TR);
        chi = data.relogin(chi);
        // Phiên An–Bình thứ hai, SCHEDULED: giờ hẹn 3 ngày sau S để còn ở tương lai lúc TR (D89 bước 3).
        Map<String, Object> later = data.r0(binh.id());
        later.put("proposedStartAt", "2026-11-23T19:00:00+07:00");
        long scheduled = data.acceptToSession(binh, data.create(an, later));

        expectDetail(review(chi, p, "{\"rating\": 5}"), 403, NOT_PARTICIPANT);
        expectDetail(review(chi, scheduled, "{\"rating\": 5}"), 403, NOT_PARTICIPANT);
        expectDetail(review(an, 99999, "{\"rating\": 5}"), 404, SESSION_NOT_FOUND);
        review(an, "abc", "{\"rating\": 5}").andExpect(status().isBadRequest());
        expectFieldError(review(an, 99999, "{\"rating\": 0}"), "rating", RATING_RANGE);
        expectFieldError(review(chi, p, "{\"rating\": 0}"), "rating", RATING_RANGE);

        assertThat(reviewCount()).isZero();
    }

    @Test
    @DisplayName("TC408 không vé 401; admin, tài khoản chưa xác thực, tài khoản bị khóa (vé cũ): 403 ở filter")
    void tc408_filterGuards() throws Exception {
        long p = completedP();
        clock.setInstant(TR);
        String path = "/api/sessions/" + p + "/reviews";

        mockMvc.perform(post(path).contentType(MediaType.APPLICATION_JSON).content("{\"rating\": 5}"))
                .andExpect(status().isUnauthorized());
        for (String token : List.of(data.adminToken(), data.dungToken(), data.emTokenThenLocked())) {
            data.review(token, p, "{\"rating\": 5}").andExpect(status().isForbidden());
        }
        assertThat(reviewCount()).isZero();
    }

    @Test
    @DisplayName("TC409 bên kia đã bị khóa vẫn được đánh giá (R37, Q8)")
    void tc409_partnerLockedCanStillBeReviewed() throws Exception {
        long p = completedP();
        clock.setInstant(TR);
        jdbcTemplate.update("UPDATE users SET status = 'LOCKED' WHERE id = ?", binh.id());

        review(an, p, "{\"rating\": 2}").andExpect(status().isCreated());
        assertThat(((Number) reviewRow(p, an.id()).get("reviewee_id")).longValue()).isEqualTo(binh.id());
    }

    // ================= Chạy song song (D104, lưới D24) =================

    @Test
    @DisplayName("TC410 hai lệnh đánh giá chạy chồng, tranh chấp chắc chắn: lệnh của An đụng UNIQUE (session_id, reviewer_id) → 409 lưới D24, vẫn một đánh giá")
    void tc410_concurrentReviewHitsUniqueConstraint() throws Exception {
        long p = completedP();
        clock.setInstant(TR);

        ExecutorService pool = Executors.newSingleThreadExecutor();
        try (Connection other = dataSource.getConnection()) {
            // Một giao dịch khác chèn đánh giá của An cho P nhưng CHƯA commit.
            other.setAutoCommit(false);
            try (PreparedStatement insert = other.prepareStatement("""
                    INSERT INTO reviews (session_id, reviewer_id, reviewee_id, rating, created_at)
                    VALUES (?, ?, ?, 3, ?)
                    """)) {
                insert.setLong(1, p);
                insert.setLong(2, an.id());
                insert.setLong(3, binh.id());
                insert.setTimestamp(4, Timestamp.from(clock.instant()));
                insert.executeUpdate();
            }

            // Lệnh của An không thấy dòng chưa commit nên qua bước kiểm "đã đánh giá", rồi đứng chờ ở UNIQUE.
            Future<MvcResult> anReviews = pool.submit(() -> review(an, p, "{\"rating\": 5}").andReturn());
            data.waitUntilSomeoneWaitsForRowLock(anReviews);
            other.commit();

            MvcResult result = anReviews.get(10, TimeUnit.SECONDS);
            status().isConflict().match(result);
            jsonPath("$.detail").value(DUPLICATE).match(result);
        } finally {
            pool.shutdownNow();
        }

        assertThat(reviewCount()).isEqualTo(1);
        assertThat(((Number) reviewRow(p, an.id()).get("rating")).intValue()).isEqualTo(3);
    }
}
