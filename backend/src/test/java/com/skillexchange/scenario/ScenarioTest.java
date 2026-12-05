package com.skillexchange.scenario;

import static com.skillexchange.TestAccounts.slot;
import static com.skillexchange.exchange.ExchangeTestData.S;
import static com.skillexchange.exchange.ExchangeTestData.T0;
import static com.skillexchange.exchange.ExchangeTestData.T1;
import static com.skillexchange.exchange.ExchangeTestData.body;
import static com.skillexchange.exchange.ExchangeTestData.expectDetail;
import static com.skillexchange.exchange.ExchangeTestData.ids;
import static com.skillexchange.exchange.ExchangeTestData.quote;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.sql.Timestamp;
import java.time.Duration;
import java.time.Instant;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.assertj.core.data.Offset;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.ResultActions;

import com.jayway.jsonpath.DocumentContext;
import com.jayway.jsonpath.JsonPath;
import com.skillexchange.IntegrationTestBase;
import com.skillexchange.TestAccounts;
import com.skillexchange.admin.CatalogSnapshots;
import com.skillexchange.exchange.ExchangeTestData;
import com.skillexchange.exchange.ExchangeTestData.Student;
import com.skillexchange.user.UserRepository;

/**
 * Kịch bản xuyên tuần (kế hoạch tuần 8, bước 4; D126): TC513–TC516, tức K1–K4 ở nhóm C của ca kiểm thử tuần 8.
 *
 * Mỗi kịch bản là MỘT test dài, đi qua nhiều tính năng của tuần 3–7 theo đúng thứ tự người dùng thật làm. Đây là phần
 * thay cho kiểm thử E2E qua giao diện (R49, Q5): giao diện được kiểm riêng bằng smoke test trên URL thật (D122).
 * - Dữ liệu dựng qua API như tuần 7; đồng hồ giả (MutableClock) vặn tới từng mốc của ca.
 * - K1 bắt đầu từ đăng ký và xác thực email: mã xác thực lấy trong thư mà mock JavaMailSender "đã gửi".
 * - K2–K4 dùng dữ liệu mẫu chung An, Bình, Chi, Giang của tuần 6–7 (ExchangeTestData), gọi như các test tuần 7.
 * - Reputation ghi bằng biểu thức của spec 4.3, so với dung sai 1e-9 (D36). API trả số đã làm tròn 3 chữ số (TK 4.5),
 *   nên mọi số mong đợi ở đây đều có không quá 3 chữ số thập phân.
 * - K4 ẩn kỹ năng Kotlin. TRUNCATE users của lớp cha không xóa danh mục kỹ năng, nên K4 chụp danh mục trước, trả lại
 *   trong finally và kiểm danh mục giống hệt trước (⚠8 của ca kiểm thử), như PermissionMatrixTest.
 *
 * Lớp này chỉ dùng lại hàm của ExchangeTestData, TestAccounts, CatalogSnapshots; không sửa file test nào đã có (D117).
 */
class ScenarioTest extends IntegrationTestBase {

    /** Link trong thư xác thực: ${FRONTEND_URL}/verify-email?token=... (frontend-url của profile test, D5). */
    private static final Pattern VERIFY_LINK =
            Pattern.compile("http://localhost:5173/verify-email\\?token=([A-Za-z0-9_-]+)");

    /** Dung sai khi so số thực (D36). */
    private static final Offset<Double> TOLERANCE = within(1e-9);

    // Câu detail của Problem Details, chép từ bảng 2.1 tuần 6 và bảng 5.1 tuần 7.
    private static final String ACCOUNT_LOCKED = "Tài khoản đã bị khóa";
    private static final String HAS_OPEN_REPORT = "Phiên đang có báo cáo sự cố chờ quản trị viên xử lý";
    private static final String WAITING_CANNOT_CANCEL =
            "Phiên đang chờ xác nhận, không hủy được; hãy gửi báo cáo sự cố nếu có bất đồng";
    private static final String NOT_COMPLETED = "Chỉ đánh giá được phiên đã hoàn thành";

    /** K3: mốc admin chốt báo cáo B1. */
    private static final Instant TA = S.plus(Duration.ofDays(1));
    /** K3: giờ hẹn của R0' (yêu cầu thứ hai, sau khi phiên đầu bị admin hủy). */
    private static final Instant S2 = S.plus(Duration.ofDays(3));

    /** Ba bảng của danh mục kỹ năng: K4 kiểm giống hệt trước test (⚠8). */
    private static final List<String> CATALOG_TABLES = List.of("skill_categories", "skills", "skill_relations");

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private ExchangeTestData data;
    private TestAccounts accounts;

    // Người của kịch bản đang chạy. null = kịch bản không dùng người đó (moveClockTo bỏ qua).
    private Student an;
    private Student binh;
    private Student chi;
    private Student giang;
    /** Admin dùng chung kiểu Student (id, email, vé) để đăng nhập lại được như sinh viên. */
    private Student admin;

    @BeforeEach
    void setUp() {
        data = new ExchangeTestData(mockMvc, jdbcTemplate, userRepository, passwordEncoder);
        accounts = new TestAccounts(mockMvc, jdbcTemplate, userRepository, passwordEncoder);
        // Chạy sau @BeforeEach của lớp cha (xóa dữ liệu, đặt đồng hồ về START), nên ghi đè được.
        clock.setInstant(T0);
    }

    // =====================================================================================================
    // TC513 – K1
    // =====================================================================================================

    @Test
    @DisplayName("TC513 K1 hai sinh viên mới đăng ký, xác thực email, khai hồ sơ, thấy nhau ở /matches, gửi và chấp nhận yêu cầu TWO_WAY, hoàn thành phiên, đánh giá nhau: Reputation trong /matches đổi đúng spec 4.3")
    void tc513_k1_newStudentsExchangeAndReviewEachOther() throws Exception {
        // ----- Đồng hồ T0. Đăng ký, lấy mã trong thư, xác thực email, đăng nhập (tuần 3) -----
        an = registerVerifyLogin(ExchangeTestData.AN, "An");
        binh = registerVerifyLogin(ExchangeTestData.BINH, "Bình");

        // ----- Khai hồ sơ, lịch rảnh, kỹ năng qua API (tuần 3); mỗi lệnh PUT phải 200 -----
        accounts.putProfile(an.token(), "An", "ONLINE", null, null);
        accounts.putAvailability(an.token(), slot(2, "EVENING"), slot(4, "EVENING"));     // tối thứ Ba, tối thứ Năm
        accounts.putTeachSkills(an.token(), accounts.teach("Tiếng Anh", 3));
        accounts.putLearnSkills(an.token(), accounts.learn("Java", 3));

        accounts.putProfile(binh.token(), "Bình", "ONLINE", null, null);
        accounts.putAvailability(binh.token(), slot(2, "EVENING"), slot(6, "MORNING"));   // tối thứ Ba, sáng thứ Bảy
        accounts.putTeachSkills(binh.token(), accounts.teach("Java", 3));
        accounts.putLearnSkills(binh.token(), accounts.learn("Tiếng Anh", null));

        // ----- (1) An xem gợi ý hai chiều (tuần 4) -----
        String step1 = matches(an, "TWO_WAY");
        assertThat(cardUserIds(step1)).as("(1) có đúng một thẻ, là Bình").containsExactly(binh.id());
        DocumentContext binhCard = card(step1, binh.id());
        assertThat(binhCard.<String>read("$.type")).isEqualTo("TWO_WAY");
        // Bình chưa có đánh giá và chưa có phiên nào: người hoàn toàn chưa có lịch sử có Reputation = 0.5 (spec 4.3).
        assertThat(number(binhCard, "$.forward.reputation")).isCloseTo(0.5, TOLERANCE);
        assertThat(binhCard.<Object>read("$.ratingAverage")).isNull();
        assertThat(binhCard.<Integer>read("$.reviewCount")).isZero();
        assertThat(binhCard.<Boolean>read("$.hasPendingRequest")).isFalse();
        // Lịch trùng nhau của hai người chỉ có tối thứ Ba.
        List<Map<String, Object>> commonSlots = binhCard.read("$.commonSlots");
        assertThat(commonSlots).as("(1) commonSlots").hasSize(1);
        assertThat(((Number) commonSlots.get(0).get("dayOfWeek")).intValue()).isEqualTo(2);
        assertThat(commonSlots.get(0).get("period")).isEqualTo("EVENING");

        // ----- (2) An gửi Bình yêu cầu TWO_WAY (tuần 6) -----
        // r2 = R0 với TWO_WAY: An học Java, Bình học Tiếng Anh, giờ hẹn S. data.create kiểm 201.
        long request = data.create(an, data.r2(binh.id()));
        assertThat(card(matches(an, "TWO_WAY"), binh.id()).<Boolean>read("$.hasPendingRequest"))
                .as("(2) yêu cầu còn PENDING").isTrue();

        // ----- (3) Đồng hồ T1: Bình chấp nhận (vé cấp lúc T0 vẫn còn hạn) -----
        clock.setInstant(T1);
        long p = data.acceptToSession(binh, request);          // kiểm 200, trả id phiên vừa sinh ra
        assertThat(card(matches(an, "TWO_WAY"), binh.id()).<Boolean>read("$.hasPendingRequest"))
                .as("(3) yêu cầu đã ACCEPTED, không còn PENDING").isFalse();

        // ----- (4) Học xong: An bắt đầu, An hoàn thành, Bình xác nhận (tuần 6) -----
        moveClockTo(S.minus(Duration.ofMinutes(15)));
        data.start(an.token(), p).andExpect(status().isOk());
        clock.setInstant(S.plus(Duration.ofMinutes(90)));
        data.complete(an.token(), p).andExpect(status().isOk());
        clock.setInstant(S.plus(Duration.ofMinutes(91)));
        data.complete(binh.token(), p)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("COMPLETED"));

        // ----- (5) S + 2 giờ: đánh giá nhau (tuần 7) -----
        clock.setInstant(S.plus(Duration.ofHours(2)));
        data.review(an.token(), p, "{\"rating\": 5}").andExpect(status().isCreated());
        data.review(binh.token(), p, "{\"rating\": 4}").andExpect(status().isCreated());

        // ----- (6) Reputation trong /matches đổi theo dữ liệu thật (D106) -----
        // Bình: nhận một đánh giá 5 sao → RatingNorm = (5 − 1) / 4; có một phiên COMPLETED trong một phiên đã bắt đầu
        // và đã kết thúc → CompletionRate = 1.
        DocumentContext binhSeenByAn = card(matches(an, "TWO_WAY"), binh.id());
        assertThat(number(binhSeenByAn, "$.forward.reputation"))
                .as("(6) Reputation của Bình").isCloseTo(0.7 * (5.0 - 1) / 4 + 0.3 * 1, TOLERANCE);
        assertThat(number(binhSeenByAn, "$.ratingAverage")).isCloseTo(5.0, TOLERANCE);
        assertThat(binhSeenByAn.<Integer>read("$.reviewCount")).isEqualTo(1);

        // API đánh giá nhận được cho cùng ratingAverage, reviewCount với /matches (D105).
        String binhReviews = body(getAs(an, "/api/users/" + binh.id() + "/reviews").andExpect(status().isOk()));
        assertThat(JsonPath.<Number>read(binhReviews, "$.ratingAverage").doubleValue()).isCloseTo(5.0, TOLERANCE);
        assertThat(JsonPath.<Integer>read(binhReviews, "$.reviewCount")).isEqualTo(1);

        // An: nhận một đánh giá 4 sao → RatingNorm = (4 − 1) / 4; CompletionRate = 1 như Bình.
        DocumentContext anSeenByBinh = card(matches(binh, "TWO_WAY"), an.id());
        assertThat(number(anSeenByBinh, "$.forward.reputation"))
                .as("(6) Reputation của An").isCloseTo(0.7 * (4.0 - 1) / 4 + 0.3 * 1, TOLERANCE);
        assertThat(number(anSeenByBinh, "$.ratingAverage")).isCloseTo(4.0, TOLERANCE);
        assertThat(anSeenByBinh.<Integer>read("$.reviewCount")).isEqualTo(1);
    }

    // =====================================================================================================
    // TC514 – K2
    // =====================================================================================================

    @Test
    @DisplayName("TC514 K2 admin khóa Bình khi Bình đang có phiên P: Bình biến mất khỏi gợi ý và tìm kiếm, vé cũ của Bình nhận 403, An vẫn xem và bắt đầu được P; mở khóa thì Bình thấy P và trở lại gợi ý")
    void tc514_k2_lockedStudentDisappearsButSessionStays() throws Exception {
        // ----- Dữ liệu mẫu; R0 → phiên P SCHEDULED (Bình chấp nhận lúc T1) -----
        an = data.an();
        binh = data.binh();
        // Tài khoản ACTIVE của dữ liệu mẫu coi như đã xác thực email (ca tuần 8, ⚠9): bước 7 mở khóa, mà mở khóa
        // suy trạng thái từ email_verified_at (R06). TestAccounts chỉ đổi status bằng SQL nên phải đặt cột này.
        markEmailVerified(an);
        markEmailVerified(binh);
        long r0 = data.create(an, data.r0(binh.id()));
        clock.setInstant(T1);
        long p = data.acceptToSession(binh, r0);

        // ----- (1) Đối chứng: trước khi khóa, An thấy Bình ở gợi ý (và ở tìm kiếm, để bước 3 có nghĩa) -----
        assertThat(cardUserIds(matches(an, "TWO_WAY"))).as("(1) thẻ Bình trước khi khóa").contains(binh.id());
        assertThat(searchIds(an, "Bình")).as("(1) tìm Bình trước khi khóa").contains(binh.id());

        // ----- (2) T1 + 1 giờ: admin khóa Bình (D109) -----
        clock.setInstant(T1.plus(Duration.ofHours(1)));
        admin = createAdmin();
        data.postWithoutBody(admin.token(), "/api/admin/users/" + binh.id() + "/lock")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("LOCKED"));

        // ----- (3) Bình biến mất khỏi gợi ý và tìm kiếm của An -----
        assertThat(cardUserIds(matches(an, "TWO_WAY"))).as("(3) thẻ Bình sau khi khóa").doesNotContain(binh.id());
        assertThat(searchIds(an, "Bình")).as("(3) tìm Bình sau khi khóa").doesNotContain(binh.id());

        // ----- (4) Vé cũ của Bình (cấp lúc T0, chưa hết hạn) -----
        // AccountStatusFilter đọc lại tài khoản ở mỗi request nên khóa có hiệu lực ngay (D13, D109).
        expectProblem(getAs(binh, "/api/me"), 403, ACCOUNT_LOCKED);
        expectProblem(getAs(binh, "/api/sessions/" + p), 403, ACCOUNT_LOCKED);

        // ----- (5) An vẫn xem được P; khóa không đổi dữ liệu phiên, kể cả liên hệ của Bình (D96) -----
        String anView = body(getAs(an, "/api/sessions/" + p).andExpect(status().isOk()));
        assertThat(JsonPath.<String>read(anView, "$.status")).isEqualTo("SCHEDULED");
        assertThat(JsonPath.<Number>read(anView, "$.partner.id").longValue()).isEqualTo(binh.id());
        assertThat(JsonPath.<String>read(anView, "$.partner.contactInfo")).isEqualTo("Facebook: Bình");

        // ----- (6) S − 15 phút: An bắt đầu P (thao tác trên phiên không xét tài khoản bên kia, R37) -----
        // Vé của An cấp lúc T0 đã quá 24 giờ nên đăng nhập lại. Bình còn bị khóa: không đăng nhập lại được (403).
        clock.setInstant(S.minus(Duration.ofMinutes(15)));
        an = data.relogin(an);
        data.start(an.token(), p)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("IN_PROGRESS"));

        // ----- (7) Admin mở khóa; Bình đăng nhập lại, thấy P đang diễn ra; An lại có thẻ Bình -----
        admin = data.relogin(admin);
        data.postWithoutBody(admin.token(), "/api/admin/users/" + binh.id() + "/unlock")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ACTIVE"));
        binh = data.relogin(binh);
        getAs(binh, "/api/sessions/" + p)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("IN_PROGRESS"));
        assertThat(cardUserIds(matches(an, "TWO_WAY"))).as("(7) thẻ Bình sau khi mở khóa").contains(binh.id());
    }

    // =====================================================================================================
    // TC515 – K3
    // =====================================================================================================

    @Test
    @DisplayName("TC515 K3 Bình báo cáo sự cố trên phiên chờ xác nhận, admin chốt hủy: phiên đã bắt đầu vào mẫu số CompletionRate của cả hai bên (D106, D115); một phiên hoàn thành sau đó đưa CompletionRate lên 1/2")
    void tc515_k3_adminCancelCountsForBothSides() throws Exception {
        // ----- Dữ liệu mẫu; R0 → W → B1 -----
        an = data.an();
        binh = data.binh();
        long r0 = data.create(an, data.r0(binh.id()));
        clock.setInstant(T1);
        long w = data.acceptToSession(binh, r0);
        moveClockTo(S.minus(Duration.ofMinutes(15)));
        data.start(binh.token(), w).andExpect(status().isOk());
        clock.setInstant(S.plus(Duration.ofMinutes(90)));
        data.complete(an.token(), w)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("WAITING_CONFIRMATION"));
        clock.setInstant(S.plus(Duration.ofMinutes(100)));
        String reported = body(data.report(binh.token(), w, "An chưa dạy xong").andExpect(status().isCreated()));
        long b1 = JsonPath.<Number>read(reported, "$.id").longValue();

        // ----- (1) Có báo cáo OPEN: Bình không xác nhận được; phiên chờ xác nhận không hủy được (D93) -----
        expectProblem(data.complete(binh.token(), w), 409, HAS_OPEN_REPORT);
        expectProblem(data.cancelSession(an.token(), w, "Bận việc đột xuất"), 409, WAITING_CANNOT_CANCEL);

        // ----- (2) Hàng đợi báo cáo OPEN của admin -----
        admin = createAdmin();
        String queue = body(getAs(admin, "/api/admin/reports?status=OPEN").andExpect(status().isOk()));
        assertThat(ids(queue)).as("(2) hàng đợi OPEN").containsExactly(b1);

        // ----- (3) TA = S + 1 ngày: admin chốt hủy (D107) -----
        moveClockTo(TA);
        data.postJson(admin.token(), "/api/admin/reports/" + b1 + "/resolve",
                        "{\"resolution\": \"SESSION_CANCELLED\", \"note\": " + quote("Buổi học không diễn ra") + "}")
                .andExpect(status().isOk());

        // ----- (4) Cả hai thấy phiên bị admin hủy; phiên hủy không đánh giá được -----
        for (Student viewer : List.of(an, binh)) {
            String detail = body(getAs(viewer, "/api/sessions/" + w).andExpect(status().isOk()));
            String who = "(4) chi tiết W của " + viewer.email();
            assertThat(JsonPath.<String>read(detail, "$.status")).as(who).isEqualTo("CANCELLED");
            assertThat(JsonPath.<String>read(detail, "$.cancelledBy")).as(who).isEqualTo("ADMIN");
            assertThat(JsonPath.<String>read(detail, "$.resolution.result")).as(who).isEqualTo("SESSION_CANCELLED");
            assertThat(JsonPath.<Object>read(detail, "$.openReport")).as(who).isNull();
        }
        expectProblem(data.review(an.token(), w, "{\"rating\": 5}"), 409, NOT_COMPLETED);

        // ----- (5) Reputation sau khi admin hủy -----
        // Mỗi người: chưa có đánh giá → RatingNorm = 0.5; W đã bắt đầu (started_at có giá trị) rồi bị hủy, nên nằm
        // trong mẫu số của CẢ HAI bên, kể cả An là người đã bấm hoàn thành (D106, D115) → CompletionRate = 0 / 1.
        double afterAdminCancel = 0.7 * 0.5 + 0.3 * 0;
        assertThat(reputationSeenBy(an, binh.id())).as("(5) Reputation của Bình").isCloseTo(afterAdminCancel, TOLERANCE);
        assertThat(reputationSeenBy(binh, an.id())).as("(5) Reputation của An").isCloseTo(afterAdminCancel, TOLERANCE);

        // ----- (6) TA + 1 giờ: R0' (như R0, giờ hẹn S2 = S + 3 ngày) rồi hoàn thành phiên mới -----
        clock.setInstant(TA.plus(Duration.ofHours(1)));                // vé cấp lúc TA vẫn còn hạn
        Map<String, Object> r0Again = data.r0(binh.id());
        r0Again.put("proposedStartAt", S2.toString());
        long p2 = data.acceptToSession(binh, data.create(an, r0Again));
        moveClockTo(S2.minus(Duration.ofMinutes(15)));
        data.start(an.token(), p2).andExpect(status().isOk());
        clock.setInstant(S2.plus(Duration.ofMinutes(90)));
        data.complete(an.token(), p2).andExpect(status().isOk());
        clock.setInstant(S2.plus(Duration.ofMinutes(91)));
        data.complete(binh.token(), p2)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("COMPLETED"));

        // ----- (7) Reputation sau phiên thứ hai -----
        // RatingNorm vẫn 0.5 (chưa ai đánh giá); mẫu số có W (admin hủy sau khi bắt đầu) và phiên mới COMPLETED
        // → CompletionRate = 1 / 2 cho cả hai bên.
        double afterSecondSession = 0.7 * 0.5 + 0.3 * (1 / 2.0);
        assertThat(reputationSeenBy(an, binh.id())).as("(7) Reputation của Bình").isCloseTo(afterSecondSession, TOLERANCE);
        assertThat(reputationSeenBy(binh, an.id())).as("(7) Reputation của An").isCloseTo(afterSecondSession, TOLERANCE);
    }

    // =====================================================================================================
    // TC516 – K4
    // =====================================================================================================

    @Test
    @DisplayName("TC516 K4 admin ẩn Kotlin: người đang giữ Kotlin vẫn được ghép, giữ được khi PUT lại, vẫn dùng được trong yêu cầu; người chưa có không thêm mới được (400); hiện lại thì thêm được; cuối test danh mục kỹ năng giống hệt trước")
    void tc516_k4_hiddenSkillKeptByOwnersOnly() throws Exception {
        // Chụp danh mục trước khi đổi; trả lại trong finally kể cả khi test đỏ giữa chừng (⚠8).
        Runnable restoreCatalog = CatalogSnapshots.takeRestorer(jdbcTemplate);
        Map<String, List<String>> catalogBefore = catalogContents();
        try {
            // ----- Dữ liệu mẫu: An, Bình (dạy Kotlin), Chi (học Kotlin), Giang -----
            an = data.an();
            binh = data.binh();
            chi = data.chi();
            giang = data.giang();
            admin = createAdmin();
            long kotlin = data.skillId("Kotlin");
            long kotlinCategory = jdbcTemplate.queryForObject(
                    "SELECT category_id FROM skills WHERE id = ?", Long.class, kotlin);

            // ----- (1) Admin ẩn Kotlin (D73, D75) -----
            putAs(admin, "/api/admin/skills/" + kotlin, skillJson("Kotlin", kotlinCategory, false))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.isActive").value(false));

            // ----- (2) Danh sách chọn mới không còn Kotlin; người đang có vẫn thấy -----
            String skills = body(getAs(an, "/api/skills").andExpect(status().isOk()));
            assertThat(JsonPath.<List<String>>read(skills, "$[*].name"))
                    .as("(2) /api/skills").doesNotContain("Kotlin").contains("Java");

            String binhTeach = body(getAs(binh, "/api/me/teach-skills").andExpect(status().isOk()));
            assertThat(JsonPath.<List<String>>read(binhTeach, "$[*].skillName")).containsExactly("Kotlin");
            assertThat(JsonPath.<List<Boolean>>read(binhTeach, "$[*].isActive")).containsExactly(false);

            // Hồ sơ công khai vẫn hiện kỹ năng bị ẩn (D46 c).
            String binhProfile = body(getAs(an, "/api/users/" + binh.id()).andExpect(status().isOk()));
            assertThat(JsonPath.<List<String>>read(binhProfile, "$.teachSkills[*].skillName")).contains("Kotlin");

            // ----- (3) Người đang giữ kỹ năng ẩn vẫn được ghép (spec 4.1) -----
            assertThat(cardUserIds(matches(an, "TWO_WAY"))).as("(3) TWO_WAY của An").contains(binh.id());
            assertThat(cardUserIds(matches(chi, "ONE_WAY"))).as("(3) ONE_WAY của Chi").contains(binh.id());

            // ----- (4) PUT lại danh sách (D20) -----
            // Bình, Chi đã có Kotlin từ trước: giữ được.
            String binhKept = body(putAs(binh, "/api/me/teach-skills", array(accounts.teach("Kotlin", 3)))
                    .andExpect(status().isOk()));
            assertThat(JsonPath.<List<String>>read(binhKept, "$[*].skillName")).containsExactly("Kotlin");
            String chiKept = body(putAs(chi, "/api/me/learn-skills", array(accounts.learn("Kotlin", null)))
                    .andExpect(status().isOk()));
            assertThat(JsonPath.<List<String>>read(chiKept, "$[*].skillName")).containsExactly("Kotlin");

            // Giang, An chưa có Kotlin trong danh sách đó: thêm mới kỹ năng ẩn bị từ chối, danh sách không đổi.
            String giangBefore = body(getAs(giang, "/api/me/teach-skills").andExpect(status().isOk()));
            expectFieldRejected(putAs(giang, "/api/me/teach-skills",
                    array(accounts.teach("Java", 4), accounts.teach("Kotlin", 2))), "[1].skillId");
            assertThat(body(getAs(giang, "/api/me/teach-skills").andExpect(status().isOk())))
                    .as("(4) danh sách dạy của Giang").isEqualTo(giangBefore);

            String anBefore = body(getAs(an, "/api/me/learn-skills").andExpect(status().isOk()));
            expectFieldRejected(putAs(an, "/api/me/learn-skills",
                    array(accounts.learn("Java", 3), accounts.learn("Python", null), accounts.learn("Kotlin", null))),
                    "[2].skillId");
            assertThat(body(getAs(an, "/api/me/learn-skills").andExpect(status().isOk())))
                    .as("(4) danh sách học của An").isEqualTo(anBefore);

            // ----- (5) Kỹ năng ẩn vẫn dùng được trong yêu cầu (D89); data.create kiểm 201 -----
            data.create(an, data.r0(binh.id()));                  // R0: An học Java, Bình dạy Kotlin (liên quan)
            data.create(chi, data.oneWay(binh.id(), "Kotlin"));   // Q0: Chi học Kotlin

            // ----- (6) Admin hiện lại Kotlin; Giang gửi lại lệnh của bước 4 -----
            putAs(admin, "/api/admin/skills/" + kotlin, skillJson("Kotlin", kotlinCategory, true))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.isActive").value(true));
            String giangAfter = body(putAs(giang, "/api/me/teach-skills",
                    array(accounts.teach("Java", 4), accounts.teach("Kotlin", 2)))
                    .andExpect(status().isOk()));
            assertThat(JsonPath.<List<String>>read(giangAfter, "$[*].skillName")).contains("Java", "Kotlin");
        } finally {
            restoreCatalog.run();
        }
        assertThat(catalogContents()).as("danh mục kỹ năng cuối test").isEqualTo(catalogBefore);
    }

    // =====================================================================================================
    // Dựng dữ liệu
    // =====================================================================================================

    /**
     * K1: đăng ký qua API, lấy mã trong thư gửi tới email đó, xác thực email, rồi đăng nhập. Mật khẩu là
     * TestAccounts.PASSWORD để ExchangeTestData.relogin đăng nhập lại được sau khi vặn đồng hồ.
     */
    private Student registerVerifyLogin(String email, String fullName) throws Exception {
        String registered = body(mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\": " + quote(email)
                                + ", \"password\": " + quote(TestAccounts.PASSWORD)
                                + ", \"fullName\": " + quote(fullName) + "}"))
                .andExpect(status().isCreated()));
        long id = JsonPath.<Number>read(registered, "$.id").longValue();

        mockMvc.perform(post("/api/auth/verify-email")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"token\": " + quote(verifyTokenSentTo(email)) + "}"))
                .andExpect(status().isNoContent());

        return new Student(id, email, accounts.login(email));
    }

    /** Mã xác thực trong link của thư đã "gửi" tới email (mock JavaMailSender); phải có đúng một thư. */
    private String verifyTokenSentTo(String email) {
        List<SimpleMailMessage> mails = sentMails().stream()
                .filter(mail -> mail.getTo() != null && Arrays.asList(mail.getTo()).contains(email))
                .toList();
        assertThat(mails).as("thư xác thực gửi tới %s", email).hasSize(1);
        Matcher matcher = VERIFY_LINK.matcher(mails.get(0).getText());
        assertThat(matcher.find()).as("thư phải chứa link xác thực").isTrue();
        return matcher.group(1);
    }

    /**
     * Đặt email_verified_at = T0 như người đã xác thực email (ca tuần 8, ⚠9). Cùng cách với markVerified của
     * AdminUserApiTest; viết lại ở đây vì D117 không cho sửa file test cũ để dùng chung.
     */
    private void markEmailVerified(Student student) {
        jdbcTemplate.update("UPDATE users SET email_verified_at = ? WHERE id = ?", Timestamp.from(T0), student.id());
    }

    /** Admin của dữ liệu mẫu, vé cấp ở đồng hồ hiện tại. */
    private Student createAdmin() throws Exception {
        String token = data.adminToken();
        long id = jdbcTemplate.queryForObject(
                "SELECT id FROM users WHERE email = ?", Long.class, ExchangeTestData.ADMIN);
        return new Student(id, ExchangeTestData.ADMIN, token);
    }

    /**
     * Vặn đồng hồ rồi đăng nhập lại mọi người của kịch bản (bỏ qua người null). Vé chỉ có hạn 24 giờ và được kiểm
     * bằng cùng đồng hồ giả (D18): đi từ T0 tới quanh giờ hẹn S (hơn 2 ngày) thì vé cũ thành 401.
     * K2 không dùng hàm này vì Bình đang bị khóa thì không đăng nhập lại được.
     */
    private void moveClockTo(Instant instant) throws Exception {
        clock.setInstant(instant);
        an = reloginIfPresent(an);
        binh = reloginIfPresent(binh);
        chi = reloginIfPresent(chi);
        giang = reloginIfPresent(giang);
        admin = reloginIfPresent(admin);
    }

    private Student reloginIfPresent(Student student) throws Exception {
        return student == null ? null : data.relogin(student);
    }

    // =====================================================================================================
    // Gọi API
    // =====================================================================================================

    /** GET path (có thể kèm query) bằng vé của who. */
    private ResultActions getAs(Student who, String path) throws Exception {
        return mockMvc.perform(get(path).header(HttpHeaders.AUTHORIZATION, "Bearer " + who.token()));
    }

    /** PUT path với body JSON viết sẵn, bằng vé của who. */
    private ResultActions putAs(Student who, String path, String json) throws Exception {
        return mockMvc.perform(put(path)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + who.token())
                .contentType(MediaType.APPLICATION_JSON)
                .content(json));
    }

    /** GET /api/matches?type=..., phải 200; trả body thô. */
    private String matches(Student viewer, String type) throws Exception {
        return body(getAs(viewer, "/api/matches?type=" + type).andExpect(status().isOk()));
    }

    /** GET /api/users/search?q=..., phải 200; trả id các người tìm được. */
    private List<Long> searchIds(Student who, String q) throws Exception {
        String found = body(mockMvc.perform(get("/api/users/search")
                        .param("q", q)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + who.token()))
                .andExpect(status().isOk()));
        return ids(found);
    }

    /** forward.reputation của thẻ userId trong GET /api/matches?type=TWO_WAY mà viewer thấy. */
    private double reputationSeenBy(Student viewer, long userId) throws Exception {
        return number(card(matches(viewer, "TWO_WAY"), userId), "$.forward.reputation");
    }

    /** Body của PUT /api/admin/skills/{id} (D73): đủ ba trường name, categoryId, isActive. */
    private static String skillJson(String name, long categoryId, boolean active) {
        return "{\"name\": " + quote(name) + ", \"categoryId\": " + categoryId + ", \"isActive\": " + active + "}";
    }

    /** Mảng JSON từ các phần tử viết sẵn, ví dụ accounts.teach("Java", 4). */
    private static String array(String... items) {
        return "[" + String.join(", ", items) + "]";
    }

    // =====================================================================================================
    // Đọc response
    // =====================================================================================================

    /** userId của các thẻ trong body /api/matches, theo thứ tự. */
    private static List<Long> cardUserIds(String matchesBody) {
        List<Number> ids = JsonPath.read(matchesBody, "$.items[*].userId");
        return ids.stream().map(Number::longValue).toList();
    }

    /** Thẻ của userId trong body /api/matches, để đọc từng khóa, ví dụ card.read("$.forward.reputation"). */
    private static DocumentContext card(String matchesBody, long userId) {
        List<Map<String, Object>> items = JsonPath.read(matchesBody, "$.items");
        Map<String, Object> item = items.stream()
                .filter(i -> ((Number) i.get("userId")).longValue() == userId)
                .findFirst()
                .orElseThrow(() -> new AssertionError("Không có thẻ của người dùng " + userId + " trong " + matchesBody));
        return JsonPath.parse(item);
    }

    /** Số thực ở path; đọc qua Number vì JSON "1.0" và "1" có thể ra Double hoặc Integer. */
    private static double number(DocumentContext json, String path) {
        return json.<Number>read(path).doubleValue();
    }

    /**
     * Nội dung ba bảng danh mục. Mỗi dòng đổi thành một chuỗi bằng PostgreSQL (CAST(t AS text) gồm mọi cột),
     * xếp theo chuỗi để so được hai lần chụp mà không phụ thuộc thứ tự đọc (cách của PermissionMatrixTest).
     */
    private Map<String, List<String>> catalogContents() {
        Map<String, List<String>> contents = new LinkedHashMap<>();
        for (String table : CATALOG_TABLES) {
            contents.put(table, jdbcTemplate.queryForList(
                    "SELECT CAST(t AS text) FROM " + table + " t ORDER BY 1", String.class));
        }
        return contents;
    }

    // =====================================================================================================
    // Kiểm lỗi
    // =====================================================================================================

    /** Lỗi dạng Problem Details (RFC 9457): đúng mã, status trong body trùng mã, đúng detail, không có errors. */
    private static void expectProblem(ResultActions result, int status, String detail) throws Exception {
        result.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(status));
        expectDetail(result, status, detail);
    }

    /**
     * 400 Problem Details với đúng một lỗi theo trường (D24). Kỹ năng bị ẩn mà thêm mới thì lỗi nằm ở phần tử đó,
     * field "[i].skillId" (kế hoạch tuần 3, D20).
     */
    private static void expectFieldRejected(ResultActions result, String field) throws Exception {
        String problem = body(result
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").value(ExchangeTestData.INVALID)));
        assertThat(JsonPath.<List<String>>read(problem, "$.errors[*].field")).containsExactly(field);
    }
}
