package com.skillexchange.common;

import static com.skillexchange.exchange.ExchangeTestData.S;
import static com.skillexchange.exchange.ExchangeTestData.T0;
import static com.skillexchange.exchange.ExchangeTestData.T1;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import com.jayway.jsonpath.JsonPath;
import com.skillexchange.IntegrationTestBase;
import com.skillexchange.TestAccounts;
import com.skillexchange.exchange.ExchangeTestData;
import com.skillexchange.exchange.ExchangeTestData.Student;
import com.skillexchange.user.UserRepository;

/**
 * Quét riêng tư (kế hoạch tuần 8, bước 3; D124; NFR-02): TC508–TC511.
 *
 * Dữ liệu mẫu tuần 7 (ExchangeTestData) rồi đặt "dấu hiệu riêng tư" bằng PUT /api/me: số điện thoại, liên hệ dễ nhận
 * ra cho An và Bình, kèm email trường của hai người và link của R0 (bảng "Dấu hiệu riêng tư" của ca kiểm thử).
 * Mỗi API được phép gọi trả body JSON thô; test tìm dấu hiệu như chuỗi con của body, không theo tên khóa, để bắt cả
 * trường hợp giá trị lọt ra dưới một khóa khác (D124). Mỗi test có đối chứng dương: chứng minh dấu hiệu có trong DB
 * và quét không đạt chỉ vì dữ liệu rỗng.
 */
class PrivacySweepTest extends IntegrationTestBase {

    // Dấu hiệu riêng tư (ca kiểm thử tuần 8).
    private static final String AN_PHONE = "0911222333";
    private static final String AN_CONTACT = "RIENGTU-LIENHE-AN";
    private static final String AN_EMAIL = ExchangeTestData.AN;
    private static final String BINH_PHONE = "0944555666";
    private static final String BINH_CONTACT = "RIENGTU-LIENHE-BINH";
    private static final String BINH_EMAIL = ExchangeTestData.BINH;
    private static final String R0_LINK = "https://meet.google.com/riengtu-r0";
    /** Phần dễ nhận ra của link; tìm phần này để không phụ thuộc cách JSON viết dấu "/". */
    private static final String LINK_MARK = "riengtu-r0";

    private static final List<String> ALL_MARKS = List.of(
            AN_PHONE, AN_CONTACT, AN_EMAIL, BINH_PHONE, BINH_CONTACT, BINH_EMAIL, LINK_MARK);

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private ExchangeTestData data;
    private TestAccounts accounts;
    private Student an;
    private Student binh;
    private Student chi;

    @BeforeEach
    void setUp() throws Exception {
        data = new ExchangeTestData(mockMvc, jdbcTemplate, userRepository, passwordEncoder);
        accounts = new TestAccounts(mockMvc, jdbcTemplate, userRepository, passwordEncoder);
        // Chạy sau @BeforeEach của lớp cha (xóa dữ liệu, đặt đồng hồ về START), nên ghi đè được.
        clock.setInstant(T0);
        an = data.an();
        binh = data.binh();
        chi = data.chi();
        // Dấu hiệu riêng tư thay liên hệ của dữ liệu mẫu (⚠7); họ tên giữ nguyên.
        accounts.putProfile(an.token(), "An", null, AN_PHONE, AN_CONTACT);
        accounts.putProfile(binh.token(), "Bình", null, BINH_PHONE, BINH_CONTACT);
    }

    // ---------- Dựng dữ liệu ----------

    /** An gửi R0 cho Bình lúc T0, link là dấu hiệu. Trả id R0. */
    private long sendR0() throws Exception {
        Map<String, Object> body = data.r0(binh.id());
        body.put("locationOrLink", R0_LINK);
        return data.create(an, body);
    }

    /** Bình chấp nhận lúc T1; trả id phiên. Đồng hồ để lại ở T1. */
    private long acceptAtT1(long r0) throws Exception {
        clock.setInstant(T1);
        return data.acceptToSession(binh, r0);
    }

    /**
     * Đưa phiên tới WAITING_CONFIRMATION (W): S − 15 phút Bình bắt đầu, S + 90 phút An hoàn thành. Vặn đồng hồ quá
     * 24 giờ nên đăng nhập lại cả ba người trước. Đồng hồ để lại ở S + 90 phút.
     */
    private void toWaiting(long p) throws Exception {
        clock.setInstant(S.minus(Duration.ofMinutes(15)));
        reloginAll();
        data.start(binh.token(), p).andExpect(status().isOk());
        clock.setInstant(S.plus(Duration.ofMinutes(90)));
        data.complete(an.token(), p).andExpect(status().isOk());
    }

    private void reloginAll() throws Exception {
        an = data.relogin(an);
        binh = data.relogin(binh);
        chi = data.relogin(chi);
    }

    // ---------- Gọi API, kiểm body ----------

    /** GET path (kèm cặp tên, giá trị tham số); phải ra 200. Trả body thô. */
    private String get200(String token, String path, String... params) throws Exception {
        MockHttpServletRequestBuilder request = get(path).header(HttpHeaders.AUTHORIZATION, "Bearer " + token);
        for (int i = 0; i < params.length; i += 2) {
            request.param(params[i], params[i + 1]);
        }
        MvcResult result = mockMvc.perform(request).andReturn();
        String body = result.getResponse().getContentAsString(StandardCharsets.UTF_8);
        assertThat(result.getResponse().getStatus())
                .as("%s phải 200; body: %s", describe(path, params), body)
                .isEqualTo(200);
        return body;
    }

    private static String describe(String path, String... params) {
        StringBuilder call = new StringBuilder("GET ").append(path);
        for (int i = 0; i < params.length; i += 2) {
            call.append(i == 0 ? "?" : "&").append(params[i]).append('=').append(params[i + 1]);
        }
        return call.toString();
    }

    private static void assertContainsNone(String call, String body, List<String> marks) {
        for (String mark : marks) {
            assertThat(body).as("%s lộ %s; body: %s", call, mark, body).doesNotContain(mark);
        }
    }

    private static void assertContainsAll(String call, String body, List<String> marks) {
        for (String mark : marks) {
            assertThat(body).as("%s phải có %s (đối chứng); body: %s", call, mark, body).contains(mark);
        }
    }

    /**
     * Tự kiểm trước khi quét (D124): không dấu hiệu nào là chuỗi con của một dữ liệu nào khác trong DB có thể xuất
     * hiện trong response (họ tên, email, giới thiệu, tên kỹ năng, tên nhóm, lời nhắn, lý do, nhận xét). Nếu có,
     * thấy dấu hiệu trong body không chứng minh được là lộ, và ngược lại. Ô trùng đúng bằng dấu hiệu (email của chính
     * người đó) không tính.
     */
    private void assertMarksAreDistinctive() {
        List<String> texts = jdbcTemplate.queryForList("""
                SELECT full_name FROM users
                UNION ALL SELECT email FROM users
                UNION ALL SELECT bio FROM users WHERE bio IS NOT NULL
                UNION ALL SELECT name FROM skills
                UNION ALL SELECT name FROM skill_categories
                UNION ALL SELECT message FROM exchange_requests WHERE message IS NOT NULL
                UNION ALL SELECT response_note FROM exchange_requests WHERE response_note IS NOT NULL
                UNION ALL SELECT cancel_reason FROM exchange_sessions WHERE cancel_reason IS NOT NULL
                UNION ALL SELECT reason FROM incident_reports
                UNION ALL SELECT admin_note FROM incident_reports WHERE admin_note IS NOT NULL
                UNION ALL SELECT comment FROM reviews WHERE comment IS NOT NULL
                """, String.class);
        for (String mark : ALL_MARKS) {
            for (String text : texts) {
                if (!text.equals(mark)) {
                    assertThat(text).as("dấu hiệu %s nằm trong dữ liệu khác: %s", mark, text).doesNotContain(mark);
                }
            }
        }
    }

    // ---------- TC508: người thứ ba ----------

    @Test
    @DisplayName("TC508 Chi (người thứ ba) gọi 18 API GET được phép sau khi An, Bình hoàn thành phiên và đánh giá nhau: không body nào chứa dấu hiệu riêng tư của An, Bình")
    void tc508_thirdPartySeesNoPrivateData() throws Exception {
        long p = acceptAtT1(sendR0());
        toWaiting(p);
        clock.setInstant(S.plus(Duration.ofMinutes(91)));
        data.complete(binh.token(), p).andExpect(status().isOk());
        clock.setInstant(S.plus(Duration.ofHours(2)));
        data.review(an.token(), p, "{\"rating\": 5}").andExpect(status().isCreated());
        data.review(binh.token(), p, "{\"rating\": 4}").andExpect(status().isCreated());
        assertMarksAreDistinctive();

        String kotlin = String.valueOf(data.skillId("Kotlin"));
        String anId = String.valueOf(an.id());
        String binhId = String.valueOf(binh.id());
        String[][] calls = {
                {"/api/me"},
                {"/api/me/availability"},
                {"/api/me/teach-skills"},
                {"/api/me/learn-skills"},
                {"/api/skills"},
                {"/api/skill-categories"},
                {"/api/matches", "type", "TWO_WAY"},
                {"/api/matches", "type", "ONE_WAY"},
                {"/api/users/search", "q", "An"},
                {"/api/users/search", "q", "Bình"},
                {"/api/users/search", "skillId", kotlin},
                {"/api/users/" + anId},
                {"/api/users/" + binhId},
                {"/api/users/" + anId + "/reviews"},
                {"/api/users/" + binhId + "/reviews"},
                {"/api/requests", "box", "sent"},
                {"/api/requests", "box", "received"},
                {"/api/sessions"},
        };
        for (String[] call : calls) {
            String path = call[0];
            String[] params = Arrays.copyOfRange(call, 1, call.length);
            String body = get200(chi.token(), path, params);
            assertContainsNone(describe(path, params), body, ALL_MARKS);
        }

        // Đối chứng: các API trên thật sự trả dữ liệu của An, Bình (quét không trống).
        assertThat((String) JsonPath.read(get200(chi.token(), "/api/users/" + anId), "$.fullName")).isEqualTo("An");
        assertThat((String) JsonPath.read(get200(chi.token(), "/api/users/" + binhId), "$.fullName")).isEqualTo("Bình");
        List<String> reviewers = JsonPath.read(get200(chi.token(), "/api/users/" + binhId + "/reviews"),
                "$.reviews[*].reviewer.fullName");
        assertThat(reviewers).containsExactly("An");
        List<Number> oneWayCards = JsonPath.read(get200(chi.token(), "/api/matches", "type", "ONE_WAY"),
                "$.items[*].userId");
        assertThat(oneWayCards).extracting(Number::longValue).contains(binh.id());
        List<Number> found = JsonPath.read(get200(chi.token(), "/api/users/search", "skillId", kotlin), "$[*].id");
        assertThat(found).extracting(Number::longValue).contains(binh.id());
    }

    // ---------- TC509, TC510: người nhận trước và sau khi chấp nhận ----------

    @Test
    @DisplayName("TC509 R0 còn PENDING: Bình (người nhận) gọi 7 API không thấy link của R0, số điện thoại, liên hệ, email của An; An (người gửi) thấy link trong R0")
    void tc509_receiverOfPendingRequestSeesNoPrivateData() throws Exception {
        long r0 = sendR0();
        assertMarksAreDistinctive();
        List<String> anPrivate = List.of(LINK_MARK, AN_PHONE, AN_CONTACT, AN_EMAIL);

        String anId = String.valueOf(an.id());
        String[][] calls = {
                {"/api/requests", "box", "received"},
                {"/api/requests/" + r0},
                {"/api/matches", "type", "TWO_WAY"},
                {"/api/users/" + anId},
                {"/api/users/" + anId + "/reviews"},
                {"/api/users/search", "q", "An"},
                {"/api/sessions"},
        };
        for (String[] call : calls) {
            String path = call[0];
            String[] params = Arrays.copyOfRange(call, 1, call.length);
            assertContainsNone(describe(path, params), get200(binh.token(), path, params), anPrivate);
        }

        // Đối chứng: Bình đọc được R0 (có tên An), chỉ thiếu link; An là người gửi thấy lại link mình nhập (D91).
        String binhView = get200(binh.token(), "/api/requests/" + r0);
        assertThat((String) JsonPath.read(binhView, "$.sender.fullName")).isEqualTo("An");
        assertThat((Object) JsonPath.read(binhView, "$.locationOrLink")).isNull();
        assertContainsAll("GET /api/requests/" + r0 + " của An", get200(an.token(), "/api/requests/" + r0),
                List.of(LINK_MARK));
    }

    @Test
    @DisplayName("TC510 sau khi Bình chấp nhận R0: link có ở chi tiết yêu cầu và chi tiết phiên; số điện thoại, liên hệ của bên kia chỉ có ở GET /api/sessions/{id}; email không có ở đâu")
    void tc510_afterAcceptContactsOnlyInSessionDetail() throws Exception {
        long r0 = sendR0();
        long p = acceptAtT1(r0);
        assertMarksAreDistinctive();

        // Bình (người nhận)
        String request = get200(binh.token(), "/api/requests/" + r0);
        assertContainsAll("GET /api/requests/{R0} của Bình", request, List.of(LINK_MARK));
        assertContainsNone("GET /api/requests/{R0} của Bình", request, List.of(AN_PHONE, AN_CONTACT, AN_EMAIL));

        String received = get200(binh.token(), "/api/requests", "box", "received");
        assertContainsAll("GET /api/requests?box=received của Bình", received, List.of(LINK_MARK));
        assertContainsNone("GET /api/requests?box=received của Bình", received, List.of(AN_PHONE, AN_CONTACT, AN_EMAIL));

        assertContainsNone("GET /api/sessions của Bình", get200(binh.token(), "/api/sessions"),
                List.of(LINK_MARK, AN_PHONE, AN_CONTACT, AN_EMAIL));

        String binhSession = get200(binh.token(), "/api/sessions/" + p);
        assertContainsAll("GET /api/sessions/{P} của Bình", binhSession, List.of(AN_PHONE, AN_CONTACT, LINK_MARK));
        assertContainsNone("GET /api/sessions/{P} của Bình", binhSession, List.of(AN_EMAIL));

        // An (người gửi)
        String anSession = get200(an.token(), "/api/sessions/" + p);
        assertContainsAll("GET /api/sessions/{P} của An", anSession, List.of(BINH_PHONE, BINH_CONTACT));
        assertContainsNone("GET /api/sessions/{P} của An", anSession, List.of(BINH_EMAIL));

        assertContainsNone("GET /api/sessions của An", get200(an.token(), "/api/sessions"),
                List.of(LINK_MARK, BINH_PHONE, BINH_CONTACT, BINH_EMAIL));
    }

    // ---------- TC511: admin ----------

    @Test
    @DisplayName("TC511 Admin: liên hệ và link chỉ có ở GET /api/admin/reports/{id}; email chỉ có ở GET /api/admin/users; các API khác không có dấu hiệu nào")
    void tc511_adminSeesPrivateDataOnlyWhereAllowed() throws Exception {
        long p = acceptAtT1(sendR0());
        toWaiting(p);
        clock.setInstant(S.plus(Duration.ofMinutes(100)));
        String report = ExchangeTestData.body(
                data.report(binh.token(), p, "An chưa dạy xong").andExpect(status().isCreated()));
        long b1 = ((Number) JsonPath.read(report, "$.id")).longValue();
        // Admin tạo sau khi vặn đồng hồ, nên vé của admin còn hạn.
        String admin = data.adminToken();
        assertMarksAreDistinctive();

        String detail = get200(admin, "/api/admin/reports/" + b1);
        assertContainsAll("GET /api/admin/reports/{B1}", detail,
                List.of(AN_PHONE, AN_CONTACT, BINH_PHONE, BINH_CONTACT, LINK_MARK));
        assertContainsNone("GET /api/admin/reports/{B1}", detail, List.of(AN_EMAIL, BINH_EMAIL));

        String users = get200(admin, "/api/admin/users");
        assertContainsAll("GET /api/admin/users", users, List.of(AN_EMAIL, BINH_EMAIL));
        assertContainsNone("GET /api/admin/users", users,
                List.of(AN_PHONE, AN_CONTACT, BINH_PHONE, BINH_CONTACT, LINK_MARK));

        String[][] calls = {
                {"/api/admin/reports"},
                {"/api/admin/reports", "status", "OPEN"},
                {"/api/admin/skills"},
                {"/api/admin/skill-relations"},
                {"/api/me"},
                {"/api/skills"},
        };
        for (String[] call : calls) {
            String path = call[0];
            String[] params = Arrays.copyOfRange(call, 1, call.length);
            assertContainsNone(describe(path, params), get200(admin, path, params), ALL_MARKS);
        }
    }
}
