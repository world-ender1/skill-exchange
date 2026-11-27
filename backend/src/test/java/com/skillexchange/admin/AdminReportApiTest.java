package com.skillexchange.admin;

import static com.skillexchange.exchange.ExchangeTestData.ADMIN;
import static com.skillexchange.exchange.ExchangeTestData.AN;
import static com.skillexchange.exchange.ExchangeTestData.BINH;
import static com.skillexchange.exchange.ExchangeTestData.MEET;
import static com.skillexchange.exchange.ExchangeTestData.S;
import static com.skillexchange.exchange.ExchangeTestData.T0;
import static com.skillexchange.exchange.ExchangeTestData.T1;
import static com.skillexchange.exchange.ExchangeTestData.body;
import static com.skillexchange.exchange.ExchangeTestData.expectDetail;
import static com.skillexchange.exchange.ExchangeTestData.expectFieldError;
import static com.skillexchange.exchange.ExchangeTestData.ids;
import static com.skillexchange.exchange.ExchangeTestData.quote;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;
import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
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
 * Admin xử lý báo cáo sự cố (kế hoạch tuần 7, bước 4): TC419–TC429 và D107 (R37); D107, D108, bảng 5.1,
 * cột resolve của bảng 5.3. GET /api/admin/reports?status=, GET /api/admin/reports/{id},
 * POST /api/admin/reports/{id}/resolve.
 *
 * Dữ liệu mẫu theo docs/tuan_7/kiem_thu/ca_kiem_thu.md: An, Bình, Chi và Admin có sẵn trước mỗi test, đồng hồ giả
 * ở T0. "Có B1": phiên P (An gửi R0 lúc T0, Bình chấp nhận lúc T1) đi tới W: S − 15 phút Bình bắt đầu, S + 90 phút
 * An hoàn thành, S + 100 phút Bình gửi B1 {"reason": "An chưa dạy xong"}. Mốc admin chốt TA = S + 1 ngày.
 */
class AdminReportApiTest extends IntegrationTestBase {

    // Câu detail và câu lỗi theo trường của bảng 5.1 (Quyet_dinh_tuan_7.md).
    private static final String REPORT_NOT_FOUND = "Không tìm thấy báo cáo";
    private static final String RESOLUTION_MISSING = "Chưa chọn cách chốt phiên";
    private static final String NOTE_MISSING = "Chưa nhập ghi chú";
    private static final String NOTE_TOO_LONG = "Ghi chú dài tối đa 1000 ký tự";
    private static final String ALREADY_RESOLVED = "Báo cáo đã được xử lý";
    private static final String NOT_WAITING = "Phiên không còn chờ xác nhận";
    private static final String STALE = "Dữ liệu vừa được thay đổi, hãy tải lại";
    private static final String UNREADABLE = "Nội dung JSON không đọc được";
    // Câu của bảng 2.1 tuần 6: gửi báo cáo vào phiên không còn chờ xác nhận.
    private static final String ONLY_WAITING = "Chỉ gửi được báo cáo khi phiên đang chờ xác nhận hoàn thành";

    private static final Instant TA = S.plus(Duration.ofDays(1));
    private static final String B1_REASON = "An chưa dạy xong";

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    /** Kết nối JDBC riêng cho TC429 (một giao dịch khác ngoài ứng dụng). */
    @Autowired
    private DataSource dataSource;

    private ExchangeTestData data;
    private Student an;
    private Student binh;
    private Student chi;
    /** Admin dùng chung kiểu Student (id, email, vé) để đăng nhập lại được như sinh viên. */
    private Student admin;

    @BeforeEach
    void setUp() throws Exception {
        data = new ExchangeTestData(mockMvc, jdbcTemplate, userRepository, passwordEncoder);
        // Chạy sau @BeforeEach của lớp cha (xóa dữ liệu, đặt đồng hồ về START), nên ghi đè được.
        clock.setInstant(T0);
        an = data.an();
        binh = data.binh();
        chi = data.chi();
        String adminToken = data.adminToken();
        admin = new Student(idOf(ADMIN), ADMIN, adminToken);
    }

    // ---------- Dựng dữ liệu ----------

    /** Phiên P: An gửi R0 lúc T0, Bình chấp nhận lúc T1. Đồng hồ để lại ở T1. */
    private long sessionP() throws Exception {
        long requestId = data.create(an, data.r0(binh.id()));
        clock.setInstant(T1);
        return data.acceptToSession(binh, requestId);
    }

    /** Phiên Q: Chi gửi Q0 (học Kotlin, giờ hẹn S) cho Bình, Bình chấp nhận ngay. Đồng hồ phải còn trước S. */
    private long sessionQ() throws Exception {
        return data.acceptToSession(binh, data.create(chi, data.oneWay(binh.id(), "Kotlin")));
    }

    /**
     * Đưa P tới W rồi Bình gửi B1 (mục Phiên mẫu của ca kiểm thử): S − 15 phút Bình bắt đầu, S + 90 phút An hoàn
     * thành, S + 100 phút Bình báo cáo. Trả id B1; đồng hồ để lại ở S + 100 phút.
     */
    private long reportB1(long p) throws Exception {
        moveClockTo(S.minus(Duration.ofMinutes(15)));
        data.start(binh.token(), p).andExpect(status().isOk());
        clock.setInstant(S.plus(Duration.ofMinutes(90)));
        data.complete(an.token(), p).andExpect(status().isOk());
        clock.setInstant(S.plus(Duration.ofMinutes(100)));
        return idOf(data.report(binh.token(), p, B1_REASON).andExpect(status().isCreated()));
    }

    /**
     * Vặn đồng hồ rồi đăng nhập lại cả bốn người. Vé chỉ có hạn 24 giờ và được kiểm bằng cùng đồng hồ giả (D18):
     * đi từ T0 tới S, hay từ S tới TA, thì vé cũ thành 401.
     */
    private void moveClockTo(Instant instant) throws Exception {
        clock.setInstant(instant);
        an = data.relogin(an);
        binh = data.relogin(binh);
        chi = data.relogin(chi);
        admin = data.relogin(admin);
    }

    private long idOf(String email) {
        return jdbcTemplate.queryForObject("SELECT id FROM users WHERE email = ?", Long.class, email);
    }

    private static long idOf(ResultActions created) throws Exception {
        return ((Number) JsonPath.read(body(created), "$.id")).longValue();
    }

    // ---------- Gọi API quản trị ----------

    /** GET /api/admin/reports + query, ví dụ "?status=OPEN" hoặc "". */
    private ResultActions listReports(String token, String query) throws Exception {
        return mockMvc.perform(get("/api/admin/reports" + query)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token));
    }

    /** GET /api/admin/reports/{id}. id kiểu Object để truyền được cả "abc". */
    private ResultActions getReport(String token, Object id) throws Exception {
        return mockMvc.perform(get("/api/admin/reports/" + id)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token));
    }

    /** POST /api/admin/reports/{id}/resolve với body JSON viết sẵn. */
    private ResultActions resolve(String token, Object id, String json) throws Exception {
        return data.postJson(token, "/api/admin/reports/" + id + "/resolve", json);
    }

    private static String resolveBody(String resolution, String note) {
        return "{\"resolution\": " + quote(resolution) + ", \"note\": " + quote(note) + "}";
    }

    // ---------- Đọc DB ----------

    /** Mọi cột của một báo cáo, để so "dữ liệu không đổi" trước và sau một lệnh bị từ chối. */
    private Map<String, Object> reportRow(long reportId) {
        return jdbcTemplate.queryForMap("SELECT * FROM incident_reports WHERE id = ?", reportId);
    }

    private int sessionVersion(long sessionId) {
        return jdbcTemplate.queryForObject("SELECT version FROM exchange_sessions WHERE id = ?", Integer.class,
                sessionId);
    }

    private static Instant instant(Object timestamp) {
        return ((Timestamp) timestamp).toInstant();
    }

    /** forward.reputation của thẻ userId trong GET /api/matches?type=TWO_WAY mà viewer thấy. */
    private double reputationSeenBy(Student viewer, long userId) throws Exception {
        String response = body(mockMvc.perform(get("/api/matches?type=TWO_WAY")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + viewer.token()))
                .andExpect(status().isOk()));
        List<Number> values = JsonPath.read(response, "$.items[?(@.userId == " + userId + ")].forward.reputation");
        assertThat(values).as("thẻ của người dùng " + userId).hasSize(1);
        return values.get(0).doubleValue();
    }

    // ================= Hàng đợi và chi tiết (D108) =================

    @Test
    @DisplayName("TC419 hàng đợi: OPEN [B2], RESOLVED [B1] kèm kết quả, không status hay status= rỗng [B2, B1], FOO 400; 9 khóa, session 6 khóa, người chỉ {id, fullName}; không lộ liên hệ, địa điểm/link, email")
    void tc419_queueFilterOrderAndShape() throws Exception {
        long w = sessionP();
        long q = sessionQ();
        long b1 = reportB1(w);
        // Q tới WAITING_CONFIRMATION (Bình bấm trước), Chi gửi B2 sau B1.
        data.start(binh.token(), q).andExpect(status().isOk());
        clock.setInstant(S.plus(Duration.ofMinutes(105)));
        data.complete(binh.token(), q).andExpect(status().isOk());
        clock.setInstant(S.plus(Duration.ofMinutes(110)));
        long b2 = idOf(data.report(chi.token(), q, "Bình chưa dạy xong").andExpect(status().isCreated()));

        moveClockTo(TA);
        resolve(admin.token(), b1, resolveBody("SESSION_COMPLETED", "Đã học đủ")).andExpect(status().isOk());

        assertThat(ids(body(listReports(admin.token(), "?status=OPEN").andExpect(status().isOk()))))
                .containsExactly(b2);
        listReports(admin.token(), "?status=RESOLVED")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id").value(b1))
                .andExpect(jsonPath("$[0].status").value("RESOLVED"))
                .andExpect(jsonPath("$[0].resolution").value("SESSION_COMPLETED"))
                .andExpect(jsonPath("$[0].adminNote").value("Đã học đủ"))
                .andExpect(jsonPath("$[0].resolvedAt").value("2026-11-21T12:00:00Z"));

        // Không có status và status= rỗng: mọi báo cáo, created_at giảm dần (B2 tạo sau B1).
        String all = body(listReports(admin.token(), "").andExpect(status().isOk()));
        assertThat(ids(all)).containsExactly(b2, b1);
        assertThat(ids(body(listReports(admin.token(), "?status=").andExpect(status().isOk()))))
                .containsExactly(b2, b1);
        expectDetail(listReports(admin.token(), "?status=FOO"), 400, "Tham số status có giá trị không hợp lệ: FOO");

        // Hình dạng từng phần tử (bảng 5.2, AdminReportItem).
        for (int i = 0; i < 2; i++) {
            String item = "$[" + i + "]";
            assertThat(JsonPath.<Map<String, Object>>read(all, item)).containsOnlyKeys(
                    "id", "status", "reason", "createdAt", "reporter", "session",
                    "resolution", "adminNote", "resolvedAt");
            assertThat(JsonPath.<Map<String, Object>>read(all, item + ".session")).containsOnlyKeys(
                    "id", "status", "type", "startAt", "sender", "receiver");
            for (String person : List.of(".reporter", ".session.sender", ".session.receiver")) {
                assertThat(JsonPath.<Map<String, Object>>read(all, item + person)).containsOnlyKeys("id", "fullName");
            }
        }
        // B2 (phần tử đầu): Chi báo cáo phiên Q của Chi–Bình, Q đang chờ xác nhận.
        Map<String, Object> first = JsonPath.read(all, "$[0]");
        assertThat(first).containsEntry("status", "OPEN").containsEntry("reason", "Bình chưa dạy xong")
                .containsEntry("resolution", null).containsEntry("adminNote", null).containsEntry("resolvedAt", null);
        assertThat(JsonPath.<Number>read(all, "$[0].reporter.id").longValue()).isEqualTo(chi.id());
        assertThat(JsonPath.<Number>read(all, "$[0].session.id").longValue()).isEqualTo(q);
        assertThat(JsonPath.<String>read(all, "$[0].session.status")).isEqualTo("WAITING_CONFIRMATION");
        assertThat(JsonPath.<String>read(all, "$[0].session.type")).isEqualTo("ONE_WAY");
        assertThat(JsonPath.<String>read(all, "$[0].session.startAt")).isEqualTo("2026-11-20T12:00:00Z");
        assertThat(JsonPath.<String>read(all, "$[0].session.sender.fullName")).isEqualTo("Chi");
        assertThat(JsonPath.<String>read(all, "$[0].session.receiver.fullName")).isEqualTo("Bình");
        // B1 (phần tử sau): phiên W đã COMPLETED sau khi chốt.
        assertThat(JsonPath.<String>read(all, "$[1].session.status")).isEqualTo("COMPLETED");

        // Danh sách không có liên hệ, địa điểm/link, email ở bất kỳ mức nào (D108, NFR-02).
        assertThat(all).doesNotContain("\"phone\"", "\"contactInfo\"", "\"locationOrLink\"", "\"email\"",
                "0901000001", "Zalo: An", "Facebook: Bình", MEET, AN, BINH);
    }

    @Test
    @DisplayName("TC420 chi tiết B1: 10 khóa, session 18 khóa kèm liên hệ hiện tại của cả hai người và địa điểm/link, không email; 99999: 404; abc: 400")
    void tc420_detailWithContacts() throws Exception {
        long w = sessionP();
        long b1 = reportB1(w);
        long requestId = jdbcTemplate.queryForObject(
                "SELECT request_id FROM exchange_sessions WHERE id = ?", Long.class, w);

        String detail = body(getReport(admin.token(), b1)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(b1))
                .andExpect(jsonPath("$.status").value("OPEN"))
                .andExpect(jsonPath("$.reason").value(B1_REASON))
                .andExpect(jsonPath("$.createdAt").value("2026-11-20T13:40:00Z"))
                .andExpect(jsonPath("$.reporter.id").value(binh.id()))
                .andExpect(jsonPath("$.reporter.fullName").value("Bình"))
                .andExpect(jsonPath("$.resolution").value(nullValue()))
                .andExpect(jsonPath("$.adminNote").value(nullValue()))
                .andExpect(jsonPath("$.resolvedAt").value(nullValue()))
                .andExpect(jsonPath("$.resolvedBy").value(nullValue()))
                .andExpect(jsonPath("$.session.id").value(w))
                .andExpect(jsonPath("$.session.requestId").value(requestId))
                .andExpect(jsonPath("$.session.status").value("WAITING_CONFIRMATION"))
                .andExpect(jsonPath("$.session.type").value("ONE_WAY"))
                .andExpect(jsonPath("$.session.startAt").value("2026-11-20T12:00:00Z"))
                .andExpect(jsonPath("$.session.sender.id").value(an.id()))
                .andExpect(jsonPath("$.session.sender.fullName").value("An"))
                .andExpect(jsonPath("$.session.sender.phone").value("0901000001"))
                .andExpect(jsonPath("$.session.sender.contactInfo").value("Zalo: An"))
                .andExpect(jsonPath("$.session.receiver.id").value(binh.id()))
                .andExpect(jsonPath("$.session.receiver.fullName").value("Bình"))
                .andExpect(jsonPath("$.session.receiver.phone").value(nullValue()))
                .andExpect(jsonPath("$.session.receiver.contactInfo").value("Facebook: Bình"))
                .andExpect(jsonPath("$.session.senderLearnSkill.id").value(data.skillId("Java")))
                .andExpect(jsonPath("$.session.senderLearnSkill.name").value("Java"))
                .andExpect(jsonPath("$.session.receiverLearnSkill").value(nullValue()))
                .andExpect(jsonPath("$.session.durationMinutes").value(90))
                .andExpect(jsonPath("$.session.mode").value("ONLINE"))
                .andExpect(jsonPath("$.session.locationOrLink").value(MEET))
                .andExpect(jsonPath("$.session.startedAt").value("2026-11-20T11:45:00Z"))
                .andExpect(jsonPath("$.session.firstCompletedBy").value(an.id()))
                .andExpect(jsonPath("$.session.completedAt").value(nullValue()))
                .andExpect(jsonPath("$.session.cancelledBy").value(nullValue()))
                .andExpect(jsonPath("$.session.cancelReason").value(nullValue()))
                .andExpect(jsonPath("$.session.cancelledAt").value(nullValue())));

        assertThat(JsonPath.<Map<String, Object>>read(detail, "$")).containsOnlyKeys(
                "id", "status", "reason", "createdAt", "reporter", "session",
                "resolution", "adminNote", "resolvedAt", "resolvedBy");
        assertThat(JsonPath.<Map<String, Object>>read(detail, "$.session")).containsOnlyKeys(
                "id", "requestId", "status", "type", "startAt", "sender", "receiver",
                "senderLearnSkill", "receiverLearnSkill", "durationMinutes", "mode", "locationOrLink",
                "startedAt", "firstCompletedBy", "completedAt", "cancelledBy", "cancelReason", "cancelledAt");
        assertThat(JsonPath.<Map<String, Object>>read(detail, "$.session.sender"))
                .containsOnlyKeys("id", "fullName", "phone", "contactInfo");
        assertThat(JsonPath.<Map<String, Object>>read(detail, "$.reporter")).containsOnlyKeys("id", "fullName");
        // Không API admin nào trả email trường của người tham gia (D108).
        assertThat(detail).doesNotContain("\"email\"", AN, BINH);

        expectDetail(getReport(admin.token(), 99999), 404, REPORT_NOT_FOUND);
        getReport(admin.token(), "abc").andExpect(status().isBadRequest());
    }

    // ================= Chốt phiên (D107) =================

    @Test
    @DisplayName("TC421 chốt hoàn thành lúc TA: 200 chi tiết mới (ghi chú đã cắt, resolvedBy Admin), phiên COMPLETED giữ startedAt, firstCompletedBy; version +1; hai người thấy resolution, openReport null")
    void tc421_resolveAsCompleted() throws Exception {
        long w = sessionP();
        long b1 = reportB1(w);
        int versionBefore = sessionVersion(w);
        moveClockTo(TA);

        String detail = body(resolve(admin.token(), b1,
                        resolveBody("SESSION_COMPLETED", "  Hai bên đã học đủ buổi  "))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(b1))
                .andExpect(jsonPath("$.status").value("RESOLVED"))
                .andExpect(jsonPath("$.resolution").value("SESSION_COMPLETED"))
                .andExpect(jsonPath("$.adminNote").value("Hai bên đã học đủ buổi"))
                .andExpect(jsonPath("$.resolvedAt").value("2026-11-21T12:00:00Z"))
                .andExpect(jsonPath("$.resolvedBy.id").value(admin.id()))
                .andExpect(jsonPath("$.resolvedBy.fullName").value("Quản trị viên"))
                .andExpect(jsonPath("$.session.status").value("COMPLETED"))
                .andExpect(jsonPath("$.session.completedAt").value("2026-11-21T12:00:00Z"))
                .andExpect(jsonPath("$.session.startedAt").value("2026-11-20T11:45:00Z"))
                .andExpect(jsonPath("$.session.firstCompletedBy").value(an.id()))
                .andExpect(jsonPath("$.session.cancelledBy").value(nullValue()))
                .andExpect(jsonPath("$.session.cancelReason").value(nullValue()))
                .andExpect(jsonPath("$.session.cancelledAt").value(nullValue())));
        assertThat(JsonPath.<Map<String, Object>>read(detail, "$")).containsOnlyKeys(
                "id", "status", "reason", "createdAt", "reporter", "session",
                "resolution", "adminNote", "resolvedAt", "resolvedBy");
        assertThat(JsonPath.<Map<String, Object>>read(detail, "$.resolvedBy")).containsOnlyKeys("id", "fullName");

        assertThat(sessionVersion(w)).isEqualTo(versionBefore + 1);
        Map<String, Object> row = reportRow(b1);
        assertThat(((Number) row.get("resolved_by")).longValue()).isEqualTo(admin.id());
        assertThat(instant(row.get("resolved_at"))).isEqualTo(TA);
        assertThat(row.get("admin_note")).isEqualTo("Hai bên đã học đủ buổi");

        for (Student participant : List.of(an, binh)) {
            data.getSession(participant.token(), w)
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.status").value("COMPLETED"))
                    .andExpect(jsonPath("$.resolution.result").value("SESSION_COMPLETED"))
                    .andExpect(jsonPath("$.resolution.adminNote").value("Hai bên đã học đủ buổi"))
                    .andExpect(jsonPath("$.resolution.resolvedAt").value("2026-11-21T12:00:00Z"))
                    .andExpect(jsonPath("$.openReport").value(nullValue()))
                    .andExpect(jsonPath("$.cancelledBy").value(nullValue()));
        }
    }

    @Test
    @DisplayName("TC422 chốt hủy lúc TA: phiên CANCELLED (cancelledBy = Admin, cancelReason = ghi chú), giữ startedAt; hai người thấy cancelledBy ADMIN; báo cáo mới vào W: 409")
    void tc422_resolveAsCancelled() throws Exception {
        long w = sessionP();
        long b1 = reportB1(w);
        moveClockTo(TA);

        resolve(admin.token(), b1, resolveBody("SESSION_CANCELLED", "Buổi học không diễn ra"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("RESOLVED"))
                .andExpect(jsonPath("$.resolution").value("SESSION_CANCELLED"))
                .andExpect(jsonPath("$.adminNote").value("Buổi học không diễn ra"))
                .andExpect(jsonPath("$.session.status").value("CANCELLED"))
                .andExpect(jsonPath("$.session.cancelledBy").value(admin.id()))
                .andExpect(jsonPath("$.session.cancelReason").value("Buổi học không diễn ra"))
                .andExpect(jsonPath("$.session.cancelledAt").value("2026-11-21T12:00:00Z"))
                .andExpect(jsonPath("$.session.startedAt").value("2026-11-20T11:45:00Z"))
                .andExpect(jsonPath("$.session.firstCompletedBy").value(an.id()))
                .andExpect(jsonPath("$.session.completedAt").value(nullValue()));

        for (Student participant : List.of(an, binh)) {
            data.getSession(participant.token(), w)
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.status").value("CANCELLED"))
                    .andExpect(jsonPath("$.cancelledBy").value("ADMIN"))
                    .andExpect(jsonPath("$.cancelReason").value("Buổi học không diễn ra"))
                    .andExpect(jsonPath("$.resolution.result").value("SESSION_CANCELLED"))
                    .andExpect(jsonPath("$.openReport").value(nullValue()));
        }

        expectDetail(data.report(an.token(), w, "Báo lại"), 409, ONLY_WAITING);
        assertThat(jdbcTemplate.queryForObject(
                "SELECT count(*) FROM incident_reports WHERE status = 'OPEN'", Integer.class)).isZero();
    }

    @Test
    @DisplayName("TC423 body sai: không body, FOO → JSON không đọc được; {} → hai lỗi; thiếu resolution; thiếu hoặc trắng note (cả khi hủy); 1001 ký tự; dữ liệu không đổi; 99999 {} 400 trước 404; 99999 404; abc 400; 1000 ký tự sau khi cắt: 200")
    void tc423_bodyValidationAndCheckOrder() throws Exception {
        long w = sessionP();
        long b1 = reportB1(w);
        moveClockTo(TA);
        String path = "/api/admin/reports/" + b1 + "/resolve";
        Map<String, Object> reportBefore = reportRow(b1);
        Map<String, Object> sessionBefore = data.sessionSnapshot(w);

        expectDetail(data.postWithoutBody(admin.token(), path), 400, UNREADABLE);
        expectDetail(resolve(admin.token(), b1, "{\"resolution\": \"FOO\", \"note\": \"x\"}"), 400, UNREADABLE);

        resolve(admin.token(), b1, "{}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors", hasSize(2)))
                .andExpect(jsonPath("$.errors[*].field").value(containsInAnyOrder("resolution", "note")))
                .andExpect(jsonPath("$.errors[*].message").value(containsInAnyOrder(RESOLUTION_MISSING, NOTE_MISSING)));
        expectFieldError(resolve(admin.token(), b1, "{\"note\": \"Ghi chú\"}"), "resolution", RESOLUTION_MISSING);
        expectFieldError(resolve(admin.token(), b1, "{\"resolution\": \"SESSION_COMPLETED\"}"), "note", NOTE_MISSING);
        expectFieldError(resolve(admin.token(), b1, resolveBody("SESSION_CANCELLED", "   ")), "note", NOTE_MISSING);
        expectFieldError(resolve(admin.token(), b1, resolveBody("SESSION_COMPLETED", "n".repeat(1001))),
                "note", NOTE_TOO_LONG);

        assertThat(reportRow(b1)).isEqualTo(reportBefore);
        assertThat(data.sessionSnapshot(w)).isEqualTo(sessionBefore);

        // 400 trước 404 (D103): body sai thì không cần biết báo cáo có tồn tại không.
        resolve(admin.token(), 99999, "{}").andExpect(status().isBadRequest());
        expectDetail(resolve(admin.token(), 99999, resolveBody("SESSION_COMPLETED", "x")), 404, REPORT_NOT_FOUND);
        resolve(admin.token(), "abc", resolveBody("SESSION_COMPLETED", "x")).andExpect(status().isBadRequest());

        // Đúng 1000 ký tự sau khi cắt hai dấu cách mỗi đầu.
        resolve(admin.token(), b1, resolveBody("SESSION_COMPLETED", "  " + "n".repeat(1000) + "  "))
                .andExpect(status().isOk());
        assertThat((String) reportRow(b1).get("admin_note")).hasSize(1000);
    }

    @Test
    @DisplayName("TC424 B1 đã chốt hoàn thành: chốt lại (hoàn thành hay hủy) → 409 Báo cáo đã được xử lý, dữ liệu không đổi")
    void tc424_alreadyResolved() throws Exception {
        long w = sessionP();
        long b1 = reportB1(w);
        moveClockTo(TA);
        resolve(admin.token(), b1, resolveBody("SESSION_COMPLETED", "Đã học đủ")).andExpect(status().isOk());
        Map<String, Object> reportBefore = reportRow(b1);
        Map<String, Object> sessionBefore = data.sessionSnapshot(w);

        clock.setInstant(TA.plus(Duration.ofHours(1)));
        expectDetail(resolve(admin.token(), b1, resolveBody("SESSION_COMPLETED", "Lần hai")), 409, ALREADY_RESOLVED);
        expectDetail(resolve(admin.token(), b1, resolveBody("SESSION_CANCELLED", "Đổi ý")), 409, ALREADY_RESOLVED);

        assertThat(reportRow(b1)).isEqualTo(reportBefore);
        assertThat(data.sessionSnapshot(w)).isEqualTo(sessionBefore);
        assertThat(data.sessionStatus(w)).isEqualTo("COMPLETED");
    }

    @Test
    @DisplayName("TC425 nhánh phòng vệ: báo cáo OPEN chèn bằng SQL trên phiên IN_PROGRESS và COMPLETED → 409 Phiên không còn chờ xác nhận, dữ liệu không đổi")
    void tc425_sessionNotWaitingIsRejected() throws Exception {
        long inProgress = data.session(an, binh);
        long completed = data.session(an, binh);
        moveClockTo(S);
        data.start(binh.token(), inProgress).andExpect(status().isOk());
        data.start(binh.token(), completed).andExpect(status().isOk());
        data.complete(an.token(), completed).andExpect(status().isOk());
        data.complete(binh.token(), completed).andExpect(status().isOk());

        // Qua API không có báo cáo OPEN trên các phiên này (D94): dựng thẳng bằng SQL.
        for (long session : List.of(inProgress, completed)) {
            long report = jdbcTemplate.queryForObject("""
                    INSERT INTO incident_reports (session_id, reporter_id, reason, created_at)
                    VALUES (?, ?, 'Dựng bằng SQL', ?) RETURNING id
                    """, Long.class, session, binh.id(), Timestamp.from(S));
            Map<String, Object> reportBefore = reportRow(report);
            Map<String, Object> sessionBefore = data.sessionSnapshot(session);

            expectDetail(resolve(admin.token(), report, resolveBody("SESSION_CANCELLED", "x")), 409, NOT_WAITING);

            assertThat(reportRow(report)).isEqualTo(reportBefore);
            assertThat(data.sessionSnapshot(session)).isEqualTo(sessionBefore);
        }
    }

    // ================= Quyền (D103, D108) =================

    @Test
    @DisplayName("TC426 không vé: 401; vé sinh viên: 403 với ba API quản trị báo cáo; admin GET /api/sessions/{W}: 403; B1 vẫn OPEN")
    void tc426_onlyAdminAndOnlyThroughReports() throws Exception {
        long w = sessionP();
        long b1 = reportB1(w);
        String validBody = resolveBody("SESSION_COMPLETED", "x");

        mockMvc.perform(get("/api/admin/reports")).andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/admin/reports/" + b1)).andExpect(status().isUnauthorized());
        mockMvc.perform(post("/api/admin/reports/" + b1 + "/resolve")
                        .contentType(MediaType.APPLICATION_JSON).content(validBody))
                .andExpect(status().isUnauthorized());

        listReports(an.token(), "").andExpect(status().isForbidden());
        getReport(an.token(), b1).andExpect(status().isForbidden());
        resolve(an.token(), b1, validBody).andExpect(status().isForbidden());

        // Admin chỉ xem phiên qua báo cáo; /api/sessions/** vẫn chỉ cho sinh viên (D108, test D87 tuần 6).
        data.getSession(admin.token(), w).andExpect(status().isForbidden());

        assertThat(reportRow(b1).get("status")).isEqualTo("OPEN");
    }

    // ================= Sau khi chốt: đánh giá và Reputation =================

    @Test
    @DisplayName("TC427 admin chốt hoàn thành: cả An và Bình đánh giá W được (201), myReviewed true")
    void tc427_reviewAfterAdminCompletes() throws Exception {
        long w = sessionP();
        long b1 = reportB1(w);
        moveClockTo(TA);
        resolve(admin.token(), b1, resolveBody("SESSION_COMPLETED", "Đã học đủ")).andExpect(status().isOk());

        data.review(an.token(), w, "{\"rating\": 5}").andExpect(status().isCreated());
        data.review(binh.token(), w, "{\"rating\": 4}").andExpect(status().isCreated());
        data.getSession(an.token(), w).andExpect(jsonPath("$.myReviewed").value(true));
        data.getSession(binh.token(), w).andExpect(jsonPath("$.myReviewed").value(true));
    }

    @Test
    @DisplayName("TC428a admin chốt hủy: phiên đã bắt đầu được tính cho cả hai, forward.reputation = 0.7 × 0.5 + 0.3 × 0 ở cả hai phía")
    void tc428a_adminCancelCountsForBoth() throws Exception {
        long w = sessionP();
        long b1 = reportB1(w);
        moveClockTo(TA);
        resolve(admin.token(), b1, resolveBody("SESSION_CANCELLED", "Buổi học không diễn ra"))
                .andExpect(status().isOk());

        assertThat(reputationSeenBy(an, binh.id())).isCloseTo(0.7 * 0.5 + 0.3 * 0, within(1e-9));
        assertThat(reputationSeenBy(binh, an.id())).isCloseTo(0.7 * 0.5 + 0.3 * 0, within(1e-9));
    }

    @Test
    @DisplayName("TC428b admin chốt hoàn thành: forward.reputation = 0.7 × 0.5 + 0.3 × 1 ở cả hai phía")
    void tc428b_adminCompleteCountsForBoth() throws Exception {
        long w = sessionP();
        long b1 = reportB1(w);
        moveClockTo(TA);
        resolve(admin.token(), b1, resolveBody("SESSION_COMPLETED", "Đã học đủ")).andExpect(status().isOk());

        assertThat(reputationSeenBy(an, binh.id())).isCloseTo(0.7 * 0.5 + 0.3 * 1, within(1e-9));
        assertThat(reputationSeenBy(binh, an.id())).isCloseTo(0.7 * 0.5 + 0.3 * 1, within(1e-9));
    }

    // ================= Khóa lạc quan và trạng thái tài khoản =================

    @Test
    @DisplayName("TC429 hai tab: tab 1 (kết nối riêng) chốt hoàn thành chưa commit, tab 2 chốt hủy đứng chờ → tab 2 409 Dữ liệu vừa được thay đổi, không ghi đè gì")
    void tc429_secondTabLosesOnSessionVersion() throws Exception {
        long w = sessionP();
        long b1 = reportB1(w);
        moveClockTo(TA);
        int v = sessionVersion(w);

        ExecutorService pool = Executors.newSingleThreadExecutor();
        try (Connection other = dataSource.getConnection()) {
            // Một giao dịch khác làm thay lệnh chốt của tab 1 nhưng CHƯA commit: PostgreSQL khóa hai dòng này.
            other.setAutoCommit(false);
            try (PreparedStatement completeSession = other.prepareStatement("""
                    UPDATE exchange_sessions SET status = 'COMPLETED', completed_at = ?, version = version + 1
                    WHERE id = ?
                    """);
                 PreparedStatement resolveReport = other.prepareStatement("""
                    UPDATE incident_reports
                    SET status = 'RESOLVED', resolution = 'SESSION_COMPLETED', admin_note = 'Tab 1',
                        resolved_by = ?, resolved_at = ?
                    WHERE id = ?
                    """)) {
                completeSession.setTimestamp(1, Timestamp.from(TA));
                completeSession.setLong(2, w);
                completeSession.executeUpdate();
                resolveReport.setLong(1, admin.id());
                resolveReport.setTimestamp(2, Timestamp.from(TA));
                resolveReport.setLong(3, b1);
                resolveReport.executeUpdate();
            }

            // Tab 2 đọc bản đã commit (B1 OPEN, W chờ xác nhận) nên qua mọi kiểm tra, rồi đứng chờ khi ghi.
            Future<MvcResult> tab2 = pool.submit(() ->
                    resolve(admin.token(), b1, resolveBody("SESSION_CANCELLED", "Tab 2")).andReturn());
            data.waitUntilSomeoneWaitsForRowLock(tab2);
            other.commit();

            // Lúc được ghi, version của phiên đã tăng: câu UPDATE ... WHERE version = v không khớp dòng nào,
            // cả transaction của tab 2 bị hoàn tác (kể cả câu ghi báo cáo nếu nó chạy trước).
            MvcResult result = tab2.get(10, TimeUnit.SECONDS);
            status().isConflict().match(result);
            jsonPath("$.detail").value(STALE).match(result);
        } finally {
            pool.shutdownNow();
        }

        Map<String, Object> session = data.sessionSnapshot(w);
        assertThat(session.get("status")).isEqualTo("COMPLETED");
        assertThat(session.get("version")).isEqualTo(v + 1);
        assertThat(session.get("cancel_reason")).isNull();
        Map<String, Object> report = reportRow(b1);
        assertThat(report.get("status")).isEqualTo("RESOLVED");
        assertThat(report.get("resolution")).isEqualTo("SESSION_COMPLETED");
        assertThat(report.get("admin_note")).isEqualTo("Tab 1");
    }

    @Test
    @DisplayName("D107 không xét trạng thái tài khoản của hai người tham gia (R37): An và Bình đều bị khóa, admin vẫn chốt được (200)")
    void d107_participantsAccountStatusIsIgnored() throws Exception {
        long w = sessionP();
        long b1 = reportB1(w);
        moveClockTo(TA);
        jdbcTemplate.update("UPDATE users SET status = 'LOCKED' WHERE id IN (?, ?)", an.id(), binh.id());

        resolve(admin.token(), b1, resolveBody("SESSION_COMPLETED", "Đã học đủ"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("RESOLVED"))
                .andExpect(jsonPath("$.session.status").value("COMPLETED"));
        assertThat(data.sessionStatus(w)).isEqualTo("COMPLETED");
    }
}
