package com.skillexchange.admin;

import static com.skillexchange.exchange.ExchangeTestData.ADMIN;
import static com.skillexchange.exchange.ExchangeTestData.AN;
import static com.skillexchange.exchange.ExchangeTestData.BINH;
import static com.skillexchange.exchange.ExchangeTestData.CHI;
import static com.skillexchange.exchange.ExchangeTestData.DUNG;
import static com.skillexchange.exchange.ExchangeTestData.EM;
import static com.skillexchange.exchange.ExchangeTestData.S;
import static com.skillexchange.exchange.ExchangeTestData.T0;
import static com.skillexchange.exchange.ExchangeTestData.T1;
import static com.skillexchange.exchange.ExchangeTestData.body;
import static com.skillexchange.exchange.ExchangeTestData.expectDetail;
import static com.skillexchange.exchange.ExchangeTestData.expectFieldError;
import static com.skillexchange.exchange.ExchangeTestData.ids;
import static com.skillexchange.exchange.ExchangeTestData.quote;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.notNullValue;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.Timestamp;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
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
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import com.jayway.jsonpath.JsonPath;
import com.skillexchange.IntegrationTestBase;
import com.skillexchange.TestAccounts;
import com.skillexchange.auth.EmailDomainProperties;
import com.skillexchange.exchange.ExchangeTestData;
import com.skillexchange.exchange.ExchangeTestData.Student;
import com.skillexchange.user.UserRepository;

/**
 * Khóa và mở khóa tài khoản (kế hoạch tuần 7, bước 5): TC430–TC438; D109, D110, bảng 5.1 phần tài khoản,
 * bảng 5.3 phần tài khoản. GET /api/admin/users?q=&status=, POST /api/admin/users/{id}/lock,
 * POST /api/admin/users/{id}/unlock.
 *
 * Trước mỗi test chỉ có Admin, đồng hồ giả ở T0: TC430, TC431 dùng "dữ liệu riêng của ca, chỉ có Admin".
 * Ca dùng dữ liệu mẫu (docs/tuan_7/kiem_thu/ca_kiem_thu.md) gọi createSampleUsers(): An, Bình, Chi, Dung, Em.
 */
class AdminUserApiTest extends IntegrationTestBase {

    // Câu detail và câu lỗi theo trường của bảng 5.1 (Quyet_dinh_tuan_7.md).
    private static final String ACCOUNT_NOT_FOUND = "Không tìm thấy tài khoản";
    private static final String CANNOT_LOCK_ADMIN = "Không thể khóa tài khoản quản trị";
    private static final String ALREADY_LOCKED = "Tài khoản đã bị khóa";
    private static final String NOT_LOCKED = "Tài khoản không bị khóa";
    private static final String Q_TOO_LONG = "q dài tối đa 255 ký tự";
    // Câu 403 của AccountStatusFilter (vé của người bị khóa) và của đăng nhập đúng mật khẩu (D13).
    // Trùng chữ với câu 409 ALREADY_LOCKED, nhưng là lỗi khác (403 ở filter, không phải 409 của lệnh khóa).
    private static final String LOCKED_ACCOUNT = "Tài khoản đã bị khóa";
    // Câu 404 của GET /api/users/{id} và /api/users/{id}/reviews (D105, bảng 5.1).
    private static final String USER_NOT_FOUND = "Không tìm thấy người dùng";

    /** Mốc xác thực email của các tài khoản mẫu đã xác thực (bất kỳ, chỉ cần có giá trị và so lại được). */
    private static final Instant VERIFIED_AT = Instant.parse("2026-11-01T02:00:00Z");

    /** Mốc đánh giá TR = S + 2 giờ (mục "Phiên mẫu" của ca kiểm thử). */
    private static final Instant TR = S.plus(Duration.ofHours(2));

    /** Mốc gốc của created_at ghi bằng SQL ở TC430, TC431 (⚠4: không dựa vào giờ máy lúc tạo). */
    private static final Instant CREATED_BASE = Instant.parse("2026-11-01T00:00:00Z");

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    /** Đuôi email trường của cấu hình test (app.allowed-email-domains), để không ghi cứng trong test. */
    @Autowired
    private EmailDomainProperties emailDomains;

    /** Kết nối JDBC riêng cho TC438 (một giao dịch khác ngoài ứng dụng, giữ khóa dòng chưa commit). */
    @Autowired
    private DataSource dataSource;

    private ExchangeTestData data;
    /** Admin dùng chung kiểu Student (id, email, vé) như AdminReportApiTest. */
    private Student admin;

    // Chỉ có sau createSampleUsers().
    private Student an;
    private Student binh;
    private Student chi;
    private String dungToken;
    private String emToken;

    /** Băm mật khẩu một lần cho mọi tài khoản chèn bằng SQL (BCrypt chậm). */
    private String passwordHash;

    @BeforeEach
    void setUp() throws Exception {
        data = new ExchangeTestData(mockMvc, jdbcTemplate, userRepository, passwordEncoder);
        // Chạy sau @BeforeEach của lớp cha (xóa dữ liệu, đặt đồng hồ về START), nên ghi đè được.
        clock.setInstant(T0);
        String adminToken = data.adminToken();
        admin = new Student(idOf(ADMIN), ADMIN, adminToken);
        // Admin thật (User.createAdmin, D4) đã xác thực sẵn; TestAccounts chỉ đổi status, role bằng SQL.
        markVerified(ADMIN);
    }

    // ---------- Dựng dữ liệu ----------

    /**
     * Người dùng của bảng "Dữ liệu mẫu dùng chung" cần cho nhóm D: An, Bình, Chi (ACTIVE), Dung (PENDING_VERIFICATION,
     * email_verified_at NULL), Em (LOCKED, có vé cấp trước khi bị khóa).
     *
     * An, Bình, Chi, Em ghi thêm email_verified_at: tài khoản ACTIVE qua luồng thật luôn đã xác thực email, nhưng
     * TestAccounts chỉ đổi status bằng SQL nên cột này còn NULL. Thiếu nó thì mở khóa (R06) đúng ra phải về
     * PENDING_VERIFICATION, không về ACTIVE (kế hoạch tuần 7, bước 5, "Chốt ở bước này").
     */
    private void createSampleUsers() throws Exception {
        an = data.an();
        binh = data.binh();
        chi = data.chi();
        dungToken = data.dungToken();
        emToken = data.emTokenThenLocked();
        for (String email : List.of(AN, BINH, CHI, EM)) {
            markVerified(email);
        }
    }

    private void markVerified(String email) {
        jdbcTemplate.update("UPDATE users SET email_verified_at = ? WHERE email = ?", Timestamp.from(VERIFIED_AT), email);
    }

    /**
     * Chèn thẳng một sinh viên bằng SQL với created_at ghi rõ (⚠4: users.created_at do Hibernate ghi theo giờ thật,
     * không theo Clock, nên thứ tự danh sách không được dựa vào thứ tự tạo). verifiedAt null = chưa xác thực email.
     * Email = localPart + "@" + đuôi trường của cấu hình test. Trả id.
     */
    private long insertStudent(String fullName, String localPart, String status, Instant createdAt, Instant verifiedAt) {
        if (passwordHash == null) {
            passwordHash = passwordEncoder.encode(TestAccounts.PASSWORD);
        }
        return jdbcTemplate.queryForObject("""
                INSERT INTO users (email, password_hash, full_name, role, status, email_verified_at, created_at, updated_at)
                VALUES (?, ?, ?, 'STUDENT', ?, ?, ?, ?)
                RETURNING id
                """, Long.class,
                localPart + "@" + schoolDomain(), passwordHash, fullName, status,
                verifiedAt == null ? null : Timestamp.from(verifiedAt),
                Timestamp.from(createdAt), Timestamp.from(createdAt));
    }

    private String schoolDomain() {
        return emailDomains.allowedEmailDomains().get(0).strip();
    }

    private long idOf(String email) {
        return jdbcTemplate.queryForObject("SELECT id FROM users WHERE email = ?", Long.class, email);
    }

    /**
     * Vặn đồng hồ rồi đăng nhập lại An, Bình, Chi và Admin. Vé chỉ có hạn 24 giờ và được kiểm bằng cùng đồng hồ giả
     * (D18), nên đi từ T0 tới quanh giờ hẹn S (hơn 2 ngày) thì vé cũ thành 401. Chỉ gọi sau createSampleUsers().
     */
    private void moveClockTo(Instant instant) throws Exception {
        clock.setInstant(instant);
        an = data.relogin(an);
        binh = data.relogin(binh);
        chi = data.relogin(chi);
        admin = data.relogin(admin);
    }

    /**
     * "Bình có một đánh giá nhận được" (TC436), cũng là "đánh giá An đã viết" (D109): phiên P đi qua API tới
     * COMPLETED theo mục "Phiên mẫu" (An gửi R0 lúc T0, Bình chấp nhận lúc T1; S − 15 phút Bình bắt đầu, S + 90 phút
     * An hoàn thành, S + 91 phút Bình hoàn thành), rồi lúc TR An chấm Bình 5 sao. Đồng hồ để lại ở TR. Trả id đánh giá.
     */
    private long anRatesBinhAfterP() throws Exception {
        long requestId = data.create(an, data.r0(binh.id()));
        clock.setInstant(T1);
        long p = data.acceptToSession(binh, requestId);
        moveClockTo(S.minus(Duration.ofMinutes(15)));
        data.start(binh.token(), p).andExpect(status().isOk());
        clock.setInstant(S.plus(Duration.ofMinutes(90)));
        data.complete(an.token(), p).andExpect(status().isOk());
        clock.setInstant(S.plus(Duration.ofMinutes(91)));
        data.complete(binh.token(), p).andExpect(status().isOk());
        clock.setInstant(TR);
        String review = body(data.review(an.token(), p, "{\"rating\": 5}").andExpect(status().isCreated()));
        return ((Number) JsonPath.read(review, "$.id")).longValue();
    }

    // ---------- Gọi API của sinh viên (để thấy hệ quả của khóa, mở khóa) ----------

    /** GET path bằng vé token, ví dụ "/api/me", "/api/users/7". */
    private ResultActions getAs(String token, String path) throws Exception {
        return mockMvc.perform(get(path).header(HttpHeaders.AUTHORIZATION, "Bearer " + token));
    }

    /** Các userId của thẻ trong GET /api/matches?type=TWO_WAY mà vé token thấy. */
    private List<Long> matchedUserIds(String token) throws Exception {
        String response = body(getAs(token, "/api/matches?type=TWO_WAY").andExpect(status().isOk()));
        List<Number> raw = JsonPath.read(response, "$.items[*].userId");
        return raw.stream().map(Number::longValue).toList();
    }

    /** Các id của GET /api/users/search?q=... (phải 200). param() đưa chữ có dấu nguyên văn. */
    private List<Long> searchedIds(String token, String q) throws Exception {
        return ids(body(mockMvc.perform(get("/api/users/search").param("q", q)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isOk())));
    }

    /** POST /api/auth/login như màn hình đăng nhập. */
    private ResultActions login(String email, String password) throws Exception {
        return mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"email\": " + quote(email) + ", \"password\": " + quote(password) + "}"));
    }

    /** PUT /api/me với body JSON viết sẵn. */
    private ResultActions putMe(String token, String json) throws Exception {
        return mockMvc.perform(put("/api/me")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(json));
    }

    // ---------- Gọi API quản trị tài khoản ----------

    /** GET /api/admin/users bằng vé admin; params là các cặp tên, giá trị, ví dụ ("q", "anh", "status", "ACTIVE"). */
    private ResultActions listUsers(String... params) throws Exception {
        return listUsersAs(admin.token(), params);
    }

    private ResultActions listUsersAs(String token, String... params) throws Exception {
        MockHttpServletRequestBuilder request = get("/api/admin/users")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token);
        // param() đưa giá trị nguyên văn (không qua mã hóa URL), nên "%", "\" và khoảng trắng đến controller đúng như gõ.
        for (int i = 0; i < params.length; i += 2) {
            request.param(params[i], params[i + 1]);
        }
        return mockMvc.perform(request);
    }

    /** Các id của danh sách (phải 200), theo thứ tự trả về. */
    private List<Long> listedIds(String... params) throws Exception {
        return ids(body(listUsers(params).andExpect(status().isOk())));
    }

    /** POST /api/admin/users/{id}/lock không có body (D109). id kiểu Object để truyền được cả "abc". */
    private ResultActions lock(String token, Object userId) throws Exception {
        return data.postWithoutBody(token, "/api/admin/users/" + userId + "/lock");
    }

    private ResultActions unlock(String token, Object userId) throws Exception {
        return data.postWithoutBody(token, "/api/admin/users/" + userId + "/unlock");
    }

    // ---------- Đọc DB ----------

    /** "Dữ liệu không đổi" của tài khoản (quy ước của ca kiểm thử): status, email_verified_at của mọi tài khoản. */
    private List<Map<String, Object>> accountStates() {
        return jdbcTemplate.queryForList("SELECT id, status, email_verified_at FROM users ORDER BY id");
    }

    private String statusOf(long userId) {
        return jdbcTemplate.queryForObject("SELECT status FROM users WHERE id = ?", String.class, userId);
    }

    private String bioOf(long userId) {
        return jdbcTemplate.queryForObject("SELECT bio FROM users WHERE id = ?", String.class, userId);
    }

    private Instant emailVerifiedAtOf(long userId) {
        Timestamp value = jdbcTemplate.queryForObject(
                "SELECT email_verified_at FROM users WHERE id = ?", Timestamp.class, userId);
        return value == null ? null : value.toInstant();
    }

    private Instant updatedAtOf(long userId) {
        return jdbcTemplate.queryForObject("SELECT updated_at FROM users WHERE id = ?", Timestamp.class, userId)
                .toInstant();
    }

    /** Mọi cột của mọi yêu cầu và mọi phiên, để so "dữ liệu không đổi" (kể cả version) trước và sau một lệnh. */
    private List<Map<String, Object>> allRequestsAndSessions() {
        List<Map<String, Object>> rows = new ArrayList<>(
                jdbcTemplate.queryForList("SELECT * FROM exchange_requests ORDER BY id"));
        rows.addAll(jdbcTemplate.queryForList("SELECT * FROM exchange_sessions ORDER BY id"));
        return rows;
    }

    /** Kiểm một AdminUserItem (bảng 5.2): đúng 6 khóa. */
    private static void expectAdminUserItemKeys(String json) {
        assertThat(JsonPath.<Map<String, Object>>read(json, "$")).containsOnlyKeys(
                "id", "email", "fullName", "status", "emailVerifiedAt", "createdAt");
    }

    // ================= Danh sách (D110) =================

    @Test
    @DisplayName("TC430 danh sách: chỉ sinh viên, created_at giảm dần, đúng 6 khóa; q theo họ tên hoặc email (không phân biệt hoa thường, phân biệt dấu; %, _, \\ theo nghĩa đen); q chỉ khoảng trắng và status= như không lọc; q 255: 200, 256: 400; lọc status; status=FOO: 400")
    void tc430_listFilterOrderAndShape() throws Exception {
        // Thứ tự tạo S1 → S4, created_at tăng dần (cách nhau 1 giờ).
        long s1 = insertStudent("Lê Thị Ánh", "le.anh", "ACTIVE",
                CREATED_BASE, CREATED_BASE.plus(Duration.ofMinutes(5)));
        long s2 = insertStudent("Nguyễn Văn Anh", "nguyen.vananh", "ACTIVE",
                CREATED_BASE.plus(Duration.ofHours(1)), CREATED_BASE.plus(Duration.ofHours(1)).plus(Duration.ofMinutes(5)));
        long s3 = insertStudent("Trần 50%_Giảm", "tran.giam", "LOCKED",
                CREATED_BASE.plus(Duration.ofHours(2)), CREATED_BASE.plus(Duration.ofHours(2)).plus(Duration.ofMinutes(5)));
        long s4 = insertStudent("Võ Bảo", "vo.bao", "PENDING_VERIFICATION",
                CREATED_BASE.plus(Duration.ofHours(3)), null);

        // Không tham số: mọi sinh viên, created_at giảm dần; không có Admin (D110 chỉ gồm role STUDENT).
        String all = body(listUsers()
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$", hasSize(4)))
                // S4 (phần tử đầu): chưa xác thực nên emailVerifiedAt null.
                .andExpect(jsonPath("$[0].id").value(s4))
                .andExpect(jsonPath("$[0].email").value("vo.bao@" + schoolDomain()))
                .andExpect(jsonPath("$[0].fullName").value("Võ Bảo"))
                .andExpect(jsonPath("$[0].status").value("PENDING_VERIFICATION"))
                .andExpect(jsonPath("$[0].emailVerifiedAt").value(nullValue()))
                .andExpect(jsonPath("$[0].createdAt").value("2026-11-01T03:00:00Z"))
                // S1 (phần tử cuối): đã xác thực.
                .andExpect(jsonPath("$[3].status").value("ACTIVE"))
                .andExpect(jsonPath("$[3].emailVerifiedAt").value("2026-11-01T00:05:00Z"))
                .andExpect(jsonPath("$[3].createdAt").value("2026-11-01T00:00:00Z")));
        assertThat(ids(all)).containsExactly(s4, s3, s2, s1);
        // Mỗi phần tử đúng 6 khóa của AdminUserItem (bảng 5.2): không có phone, contactInfo (D110).
        for (int i = 0; i < 4; i++) {
            assertThat(JsonPath.<Map<String, Object>>read(all, "$[" + i + "]")).containsOnlyKeys(
                    "id", "email", "fullName", "status", "emailVerifiedAt", "createdAt");
        }

        // Không phân biệt hoa thường, phân biệt dấu: "ÁNH" khớp "Ánh" của S1, không khớp "Anh" của S2.
        assertThat(listedIds("q", "ÁNH")).containsExactly(s1);
        // "anh": S2 khớp qua họ tên, S1 khớp qua email le.anh (họ tên "Ánh" có dấu, không khớp).
        assertThat(listedIds("q", "anh")).containsExactly(s2, s1);
        // Chỉ khớp qua email ("Nguyễn" có dấu); dấu chấm là ký tự thường.
        assertThat(listedIds("q", "NGUYEN.VAN")).containsExactly(s2);
        // Ký tự đặc biệt của LIKE hiểu theo nghĩa đen (D37).
        assertThat(listedIds("q", "%")).containsExactly(s3);
        assertThat(listedIds("q", "_")).containsExactly(s3);
        assertThat(listedIds("q", "\\")).isEmpty();
        // q chỉ có khoảng trắng: cắt xong rỗng thì không lọc (D110, D103).
        assertThat(listedIds("q", "   ")).containsExactly(s4, s3, s2, s1);

        // Độ dài q: tối đa 255 (bằng cột email).
        assertThat(listedIds("q", "x".repeat(255))).isEmpty();
        expectFieldError(listUsers("q", "x".repeat(256)), "q", Q_TOO_LONG);

        // Lọc status, và kết hợp với q.
        assertThat(listedIds("status", "LOCKED")).containsExactly(s3);
        assertThat(listedIds("q", "anh", "status", "ACTIVE")).containsExactly(s2, s1);
        expectDetail(listUsers("status", "FOO"), 400, "Tham số status có giá trị không hợp lệ: FOO");
        // status= rỗng coi như không truyền (D113).
        assertThat(listedIds("status", "")).containsExactly(s4, s3, s2, s1);
    }

    @Test
    @DisplayName("TC431 55 sinh viên created_at cách nhau 1 phút: đúng 50 phần tử mới nhất theo created_at giảm dần, 5 cũ nhất không có; mảng không bọc")
    void tc431_atMost50NewestFirst() throws Exception {
        // Tài khoản thứ m (m = 0..54) có created_at = CREATED_BASE + m phút. Chèn phút chẵn trước rồi phút lẻ, để thứ tự
        // id không cùng chiều created_at: code xếp theo id thay vì created_at thì test này đỏ.
        long[] idOfMinute = new long[55];
        for (int m = 0; m < 55; m += 2) {
            idOfMinute[m] = insertSequenced(m);
        }
        for (int m = 1; m < 55; m += 2) {
            idOfMinute[m] = insertSequenced(m);
        }

        String response = body(listUsers()
                .andExpect(status().isOk())
                // Mảng JSON không bọc trong object, nên không có khóa nào báo "còn nữa" (như D45).
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$", hasSize(50))));

        // Mong đợi: phút 54, 53, ..., 5 (50 tài khoản mới nhất); phút 0–4 (5 tài khoản cũ nhất) không có.
        Long[] newestFirst = new Long[50];
        for (int i = 0; i < 50; i++) {
            newestFirst[i] = idOfMinute[54 - i];
        }
        assertThat(ids(response)).containsExactly(newestFirst);
        assertThat(ids(response)).doesNotContain(idOfMinute[0], idOfMinute[1], idOfMinute[2], idOfMinute[3],
                idOfMinute[4]);
    }

    /** Sinh viên ACTIVE thứ m của TC431: created_at = CREATED_BASE + m phút. */
    private long insertSequenced(int minute) {
        Instant createdAt = CREATED_BASE.plus(Duration.ofMinutes(minute));
        return insertStudent("Sinh viên %02d".formatted(minute), "sv%02d".formatted(minute), "ACTIVE",
                createdAt, createdAt.plus(Duration.ofMinutes(5)));
    }

    @Test
    @DisplayName("D110 q có chữ và khoảng trắng hai đầu: cắt rồi mới lọc (\"  anh  \" như \"anh\"); độ dài đếm sau khi cắt (255 ký tự kèm khoảng trắng hai đầu: 200)")
    void d110_qIsStrippedBeforeFilterAndLengthCheck() throws Exception {
        // TC430 chỉ có q toàn khoảng trắng và q không có khoảng trắng; D110 "cắt khoảng trắng hai đầu", D103 "độ dài
        // đếm sau khi cắt" (bảng 5.1: "q dài hơn 255 sau khi cắt") áp cả cho q có chữ.
        long s1 = insertStudent("Lê Thị Ánh", "le.anh", "ACTIVE",
                CREATED_BASE, CREATED_BASE.plus(Duration.ofMinutes(5)));
        long s2 = insertStudent("Nguyễn Văn Anh", "nguyen.vananh", "ACTIVE",
                CREATED_BASE.plus(Duration.ofHours(1)), CREATED_BASE.plus(Duration.ofHours(1)).plus(Duration.ofMinutes(5)));

        // Không cắt thì mẫu tìm là "  anh  " và không khớp ai.
        assertThat(listedIds("q", "  anh  ")).containsExactly(s2, s1);
        // 259 ký tự trước khi cắt, 255 sau khi cắt: hợp lệ.
        assertThat(listedIds("q", "  " + "x".repeat(255) + "  ")).isEmpty();
    }

    @Test
    @DisplayName("D110 ba sinh viên cùng created_at: id giảm dần (id lớn hơn đứng trước)")
    void d110_sameCreatedAtLargerIdFirst() throws Exception {
        // TC430, TC431 đều có created_at khác nhau nên không thấy phần "rồi id giảm dần" của thứ tự.
        Instant sameTime = CREATED_BASE;
        long first = insertStudent("Cùng giờ Một", "cung.gio1", "ACTIVE", sameTime, sameTime.plus(Duration.ofMinutes(5)));
        long second = insertStudent("Cùng giờ Hai", "cung.gio2", "ACTIVE", sameTime, sameTime.plus(Duration.ofMinutes(5)));
        long third = insertStudent("Cùng giờ Ba", "cung.gio3", "ACTIVE", sameTime, sameTime.plus(Duration.ofMinutes(5)));

        assertThat(listedIds()).containsExactly(third, second, first);
    }

    // ================= Khóa, mở khóa thành công (D109, bảng 5.3) =================

    @Test
    @DisplayName("TC432 khóa Bình: 200 AdminUserItem status LOCKED, DB LOCKED; vé V cũ của Bình nhận 403 Tài khoản đã bị khóa ngay ở GET /api/me và /api/matches; đăng nhập đúng mật khẩu 403, sai mật khẩu 401")
    void tc432_lockTakesEffectImmediately() throws Exception {
        createSampleUsers();
        // createSampleUsers() đã cho Bình đăng nhập: đây là vé V, cấp lúc Bình còn ACTIVE.
        String ticketV = binh.token();

        String item = body(lock(admin.token(), binh.id())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(binh.id()))
                .andExpect(jsonPath("$.email").value(BINH))
                .andExpect(jsonPath("$.fullName").value("Bình"))
                .andExpect(jsonPath("$.status").value("LOCKED"))
                .andExpect(jsonPath("$.emailVerifiedAt").value(VERIFIED_AT.toString()))
                .andExpect(jsonPath("$.createdAt").value(notNullValue())));
        expectAdminUserItemKeys(item);
        assertThat(statusOf(binh.id())).isEqualTo("LOCKED");

        // Vé V vẫn đúng chữ ký, còn hạn; AccountStatusFilter đọc lại tài khoản ở mỗi request (D13) nên chặn ngay.
        expectDetail(getAs(ticketV, "/api/me"), 403, LOCKED_ACCOUNT);
        expectDetail(getAs(ticketV, "/api/matches?type=TWO_WAY"), 403, LOCKED_ACCOUNT);

        // Đăng nhập lại: xét trạng thái SAU mật khẩu (D13, R07).
        login(BINH, TestAccounts.PASSWORD)
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.detail").value(LOCKED_ACCOUNT))
                .andExpect(jsonPath("$.accessToken").doesNotExist());
        login(BINH, "saimatkhau").andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("TC433a khóa rồi mở khóa Dung (chưa xác thực email): khóa 200 LOCKED; mở khóa 200 PENDING_VERIFICATION, emailVerifiedAt null (R06)")
    void tc433a_unlockUnverifiedGoesBackToPending() throws Exception {
        createSampleUsers();
        long dungId = idOf(DUNG);

        lock(admin.token(), dungId)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(dungId))
                .andExpect(jsonPath("$.status").value("LOCKED"));
        assertThat(statusOf(dungId)).isEqualTo("LOCKED");

        // Mở khóa không đặt trạng thái theo ý ai: chưa xác thực email thì không thành ACTIVE.
        String item = body(unlock(admin.token(), dungId)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(dungId))
                .andExpect(jsonPath("$.status").value("PENDING_VERIFICATION"))
                .andExpect(jsonPath("$.emailVerifiedAt").value(nullValue())));
        expectAdminUserItemKeys(item);
        assertThat(statusOf(dungId)).isEqualTo("PENDING_VERIFICATION");
        assertThat(emailVerifiedAtOf(dungId)).isNull();
    }

    @Test
    @DisplayName("TC433b khóa rồi mở khóa Bình (đã xác thực): mở khóa 200 ACTIVE, emailVerifiedAt như trước khi khóa; vé V cũ dùng lại được ở GET /api/me và /api/matches (200)")
    void tc433b_unlockVerifiedGoesBackToActiveAndOldTicketWorks() throws Exception {
        createSampleUsers();
        String ticketV = binh.token();

        lock(admin.token(), binh.id()).andExpect(status().isOk()).andExpect(jsonPath("$.status").value("LOCKED"));
        unlock(admin.token(), binh.id())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(binh.id()))
                .andExpect(jsonPath("$.status").value("ACTIVE"))
                .andExpect(jsonPath("$.emailVerifiedAt").value(VERIFIED_AT.toString()));
        assertThat(statusOf(binh.id())).isEqualTo("ACTIVE");
        assertThat(emailVerifiedAtOf(binh.id())).isEqualTo(VERIFIED_AT);

        // Vé không chứa trạng thái tài khoản, nên vé cấp trước khi khóa (chưa hết hạn) dùng lại được.
        getAs(ticketV, "/api/me").andExpect(status().isOk());
        getAs(ticketV, "/api/matches?type=TWO_WAY").andExpect(status().isOk());
    }

    // ================= Khóa, mở khóa: các lệnh bị từ chối (D109, bảng 5.3) =================

    @Test
    @DisplayName("TC434 lock Em (đã khóa), lock Admin, unlock An/Dung/Admin: 409 đúng câu bảng 5.1; lock, unlock 99999: 404; abc: 400; trạng thái mọi tài khoản không đổi")
    void tc434_rejectedLockAndUnlock() throws Exception {
        createSampleUsers();
        long dungId = idOf(DUNG);
        long emId = idOf(EM);
        List<Map<String, Object>> before = accountStates();

        // Bảng 5.3: STUDENT LOCKED → lock 409; ADMIN → lock 409 câu riêng.
        expectDetail(lock(admin.token(), emId), 409, ALREADY_LOCKED);
        expectDetail(lock(admin.token(), admin.id()), 409, CANNOT_LOCK_ADMIN);
        // Bảng 5.3: ACTIVE, PENDING_VERIFICATION, ADMIN → unlock 409.
        expectDetail(unlock(admin.token(), an.id()), 409, NOT_LOCKED);
        expectDetail(unlock(admin.token(), dungId), 409, NOT_LOCKED);
        expectDetail(unlock(admin.token(), admin.id()), 409, NOT_LOCKED);

        // Không có tài khoản: 404 ở cả hai lệnh.
        expectDetail(lock(admin.token(), 99999), 404, ACCOUNT_NOT_FOUND);
        expectDetail(unlock(admin.token(), 99999), 404, ACCOUNT_NOT_FOUND);
        // {id} không phải số: 400 (D38).
        lock(admin.token(), "abc").andExpect(status().isBadRequest());
        unlock(admin.token(), "abc").andExpect(status().isBadRequest());

        assertThat(accountStates()).isEqualTo(before);
    }

    // ================= Quyền (D73, D103) =================

    @Test
    @DisplayName("TC435 không vé: 401; vé sinh viên An: 403 với danh sách, lock Chi, unlock Em; Chi vẫn ACTIVE, Em vẫn LOCKED")
    void tc435_onlyAdmin() throws Exception {
        createSampleUsers();
        long emId = idOf(EM);

        mockMvc.perform(get("/api/admin/users")).andExpect(status().isUnauthorized());
        mockMvc.perform(post("/api/admin/users/" + chi.id() + "/lock")).andExpect(status().isUnauthorized());
        mockMvc.perform(post("/api/admin/users/" + emId + "/unlock")).andExpect(status().isUnauthorized());

        listUsersAs(an.token()).andExpect(status().isForbidden());
        lock(an.token(), chi.id()).andExpect(status().isForbidden());
        unlock(an.token(), emId).andExpect(status().isForbidden());

        assertThat(statusOf(chi.id())).isEqualTo("ACTIVE");
        assertThat(statusOf(emId)).isEqualTo("LOCKED");
    }

    // ================= Hệ quả của khóa, mở khóa với người khác và dữ liệu (D109, D105, D96) =================

    @Test
    @DisplayName("TC436 Bình (có một đánh giá nhận được) bị khóa: biến khỏi gợi ý và tìm kiếm của An, hồ sơ và đánh giá 404; mở khóa: xuất hiện lại, hai API kia 200")
    void tc436_lockedUserDisappearsAndComesBack() throws Exception {
        createSampleUsers();
        anRatesBinhAfterP();
        String binhProfile = "/api/users/" + binh.id();
        String binhReviews = "/api/users/" + binh.id() + "/reviews";

        // Điều kiện đầu: trước khi khóa An thấy Bình ở cả hai nơi (để "không thấy" bên dưới là do khóa).
        assertThat(matchedUserIds(an.token())).contains(binh.id());
        assertThat(searchedIds(an.token(), "Bình")).contains(binh.id());

        lock(admin.token(), binh.id()).andExpect(status().isOk());

        assertThat(matchedUserIds(an.token())).doesNotContain(binh.id());
        assertThat(searchedIds(an.token(), "Bình")).doesNotContain(binh.id());
        // Cùng câu với người không tồn tại: không lộ "id này có tài khoản nhưng bị khóa" (D105).
        expectDetail(getAs(an.token(), binhProfile), 404, USER_NOT_FOUND);
        expectDetail(getAs(an.token(), binhReviews), 404, USER_NOT_FOUND);

        unlock(admin.token(), binh.id()).andExpect(status().isOk());

        assertThat(matchedUserIds(an.token())).contains(binh.id());
        assertThat(searchedIds(an.token(), "Bình")).contains(binh.id());
        getAs(an.token(), binhProfile).andExpect(status().isOk()).andExpect(jsonPath("$.id").value(binh.id()));
        // Khóa không đổi dữ liệu: đánh giá Bình nhận được vẫn còn.
        getAs(an.token(), binhReviews).andExpect(status().isOk()).andExpect(jsonPath("$.reviewCount").value(1));
    }

    @Test
    @DisplayName("TC437 R0 PENDING (An gửi Bình), phiên Q SCHEDULED (Chi–Bình): sau khi khóa và sau khi mở khóa Bình, yêu cầu và phiên không đổi, kể cả version")
    void tc437_requestsAndSessionsUntouched() throws Exception {
        createSampleUsers();
        long r0 = data.create(an, data.r0(binh.id()));
        long q = data.acceptToSession(binh, data.create(chi, data.oneWay(binh.id(), "Kotlin")));
        List<Map<String, Object>> before = allRequestsAndSessions();

        lock(admin.token(), binh.id()).andExpect(status().isOk());
        assertThat(data.requestStatus(r0)).isEqualTo("PENDING");
        assertThat(data.sessionStatus(q)).isEqualTo("SCHEDULED");
        assertThat(allRequestsAndSessions()).isEqualTo(before);

        unlock(admin.token(), binh.id()).andExpect(status().isOk());
        assertThat(data.requestStatus(r0)).isEqualTo("PENDING");
        assertThat(data.sessionStatus(q)).isEqualTo("SCHEDULED");
        assertThat(allRequestsAndSessions()).isEqualTo(before);
    }

    // ================= Ghi đè khi chạy chồng (D109, @DynamicUpdate; ⚠2) =================

    @Test
    @DisplayName("TC438a khóa Bình (kết nối riêng, chưa commit) trong lúc Bình lưu hồ sơ: PUT /api/me 200; DB vẫn LOCKED (lệnh lưu hồ sơ không ghi lại ACTIVE), bio mới được lưu; request kế tiếp của Bình 403")
    void tc438a_profileSaveDoesNotOverwriteLock() throws Exception {
        createSampleUsers();
        // Hồ sơ của Bình (ExchangeTestData.binh()) chỉ đổi bio; các trường khác giữ như cũ.
        String newProfile = "{\"fullName\": \"Bình\", \"bio\": \"Giới thiệu mới\", \"learningMode\": null,"
                + " \"phone\": null, \"contactInfo\": \"Facebook: Bình\"}";

        ExecutorService pool = Executors.newSingleThreadExecutor();
        try (Connection other = dataSource.getConnection()) {
            // Một giao dịch khác làm thay lệnh khóa nhưng CHƯA commit: PostgreSQL khóa dòng users của Bình.
            other.setAutoCommit(false);
            try (PreparedStatement lockBinh = other.prepareStatement(
                    "UPDATE users SET status = 'LOCKED' WHERE id = ?")) {
                lockBinh.setLong(1, binh.id());
                lockBinh.executeUpdate();
            }

            // AccountStatusFilter và service đọc bản đã commit (ACTIVE, READ COMMITTED) nên cho qua;
            // câu UPDATE của hồ sơ đứng chờ khóa dòng.
            Future<MvcResult> saveProfile = pool.submit(() -> putMe(binh.token(), newProfile).andReturn());
            data.waitUntilSomeoneWaitsForRowLock(saveProfile);
            other.commit();

            MvcResult result = saveProfile.get(10, TimeUnit.SECONDS);
            status().isOk().match(result);
        } finally {
            pool.shutdownNow();
        }

        // Câu UPDATE ghi mọi cột thì status = ACTIVE (bản đọc lúc trước) đè lên LOCKED và lệnh khóa bị mất.
        assertThat(statusOf(binh.id())).isEqualTo("LOCKED");
        assertThat(bioOf(binh.id())).isEqualTo("Giới thiệu mới");
        expectDetail(getAs(binh.token(), "/api/me"), 403, LOCKED_ACCOUNT);
    }

    @Test
    @DisplayName("TC438b Chi đổi bio (kết nối riêng, chưa commit) trong lúc admin khóa Chi: lệnh khóa 200; DB LOCKED và bio của kết nối riêng (lệnh khóa không ghi đè bio cũ)")
    void tc438b_lockDoesNotOverwriteProfile() throws Exception {
        createSampleUsers();

        ExecutorService pool = Executors.newSingleThreadExecutor();
        try (Connection other = dataSource.getConnection()) {
            // Một giao dịch khác sửa hồ sơ của Chi nhưng CHƯA commit: PostgreSQL khóa dòng users của Chi.
            other.setAutoCommit(false);
            try (PreparedStatement changeBio = other.prepareStatement("UPDATE users SET bio = ? WHERE id = ?")) {
                changeBio.setString(1, "Bio từ kết nối riêng");
                changeBio.setLong(2, chi.id());
                changeBio.executeUpdate();
            }

            // Lệnh khóa đọc bản đã commit (bio cũ = NULL), rồi câu UPDATE đứng chờ khóa dòng.
            Future<MvcResult> locking = pool.submit(() -> lock(admin.token(), chi.id()).andReturn());
            data.waitUntilSomeoneWaitsForRowLock(locking);
            other.commit();

            MvcResult result = locking.get(10, TimeUnit.SECONDS);
            status().isOk().match(result);
        } finally {
            pool.shutdownNow();
        }

        // Câu UPDATE ghi mọi cột thì bio = NULL (bản lệnh khóa đọc lúc trước) đè lên bio vừa commit.
        assertThat(statusOf(chi.id())).isEqualTo("LOCKED");
        assertThat(bioOf(chi.id())).isEqualTo("Bio từ kết nối riêng");
    }

    // ================= Phần D109 chưa có ca TC =================

    @Test
    @DisplayName("D109 body nếu có bị bỏ qua: lock Bình kèm {\"status\": \"ACTIVE\"} vẫn LOCKED; unlock Dung kèm {\"status\": \"ACTIVE\"} vẫn về PENDING_VERIFICATION (R06)")
    void d109_bodyIsIgnored() throws Exception {
        createSampleUsers();
        long dungId = idOf(DUNG);
        String clientWish = "{\"status\": \"ACTIVE\"}";

        data.postJson(admin.token(), "/api/admin/users/" + binh.id() + "/lock", clientWish)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("LOCKED"));
        assertThat(statusOf(binh.id())).isEqualTo("LOCKED");

        lock(admin.token(), dungId).andExpect(status().isOk());
        // Lý do có hai endpoint thay cho body {status} (D109, R06): client không chọn được trạng thái sau mở khóa.
        data.postJson(admin.token(), "/api/admin/users/" + dungId + "/unlock", clientWish)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("PENDING_VERIFICATION"));
        assertThat(statusOf(dungId)).isEqualTo("PENDING_VERIFICATION");
    }

    @Test
    @DisplayName("D109 updated_at được ghi khi khóa và khi mở khóa (đặt sẵn 2000-01-01 bằng SQL, sau lệnh phải mới hơn)")
    void d109_updatedAtIsWritten() throws Exception {
        createSampleUsers();
        Instant old = Instant.parse("2000-01-01T00:00:00Z");
        String setOld = "UPDATE users SET updated_at = ? WHERE id = ?";

        jdbcTemplate.update(setOld, Timestamp.from(old), binh.id());
        lock(admin.token(), binh.id()).andExpect(status().isOk());
        assertThat(updatedAtOf(binh.id())).isAfter(old);

        jdbcTemplate.update(setOld, Timestamp.from(old), binh.id());
        unlock(admin.token(), binh.id()).andExpect(status().isOk());
        assertThat(updatedAtOf(binh.id())).isAfter(old);
    }

    @Test
    @DisplayName("D109 không gửi thư báo: khóa, mở khóa Bình và Dung (200) không gửi thư nào")
    void d109_noMailSent() throws Exception {
        createSampleUsers();
        long dungId = idOf(DUNG);

        lock(admin.token(), binh.id()).andExpect(status().isOk());
        unlock(admin.token(), binh.id()).andExpect(status().isOk());
        lock(admin.token(), dungId).andExpect(status().isOk());
        unlock(admin.token(), dungId).andExpect(status().isOk());

        assertThat(sentMails()).isEmpty();
    }

    @Test
    @DisplayName("D109 đánh giá người bị khóa đã viết vẫn hiện và vẫn tính: An chấm Bình 5 rồi bị khóa qua API; Chi xem đánh giá của Bình: reviewCount 1, ratingAverage 5.0, người viết An")
    void d109_reviewsWrittenByLockedUserStillCount() throws Exception {
        createSampleUsers();
        long reviewId = anRatesBinhAfterP();

        lock(admin.token(), an.id()).andExpect(status().isOk());

        getAs(chi.token(), "/api/users/" + binh.id() + "/reviews")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.reviewCount").value(1))
                .andExpect(jsonPath("$.ratingAverage").value(5.0))
                .andExpect(jsonPath("$.reviews", hasSize(1)))
                .andExpect(jsonPath("$.reviews[0].id").value(reviewId))
                .andExpect(jsonPath("$.reviews[0].reviewer.id").value(an.id()));
    }
}
