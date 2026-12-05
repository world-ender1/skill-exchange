package com.skillexchange.common;

import static com.skillexchange.exchange.ExchangeTestData.S;
import static com.skillexchange.exchange.ExchangeTestData.T1;
import static com.skillexchange.exchange.ExchangeTestData.quote;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.http.HttpMethod.DELETE;
import static org.springframework.http.HttpMethod.GET;
import static org.springframework.http.HttpMethod.POST;
import static org.springframework.http.HttpMethod.PUT;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.servlet.mvc.method.RequestMappingInfo;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;

import com.skillexchange.IntegrationTestBase;
import com.skillexchange.admin.CatalogSnapshots;
import com.skillexchange.auth.JwtTokenService;
import com.skillexchange.user.UserRepository;

/**
 * Quét phân quyền (kế hoạch tuần 8, bước 3; D123; NFR-01): TC501–TC507.
 *
 * Bảng phân quyền ở Quyet_dinh_tuan_8.md mục 5.1 được chép thành TABLE bên dưới: 45 dòng, mỗi dòng là một endpoint
 * kèm nhóm quyền, mã khi "Có" và cách dựng request thăm dò. Mỗi ô (dòng × một trong 6 loại người gọi) là một lượt
 * của test tham số hóa, chạy trên DB vừa xóa sạch (IntegrationTestBase) với dữ liệu mẫu mới (PermissionWorld).
 * Mã mong đợi của một ô suy ra từ nhóm quyền (Group.expectedStatus), đúng bảng tổng của mục 5.1.
 *
 * TC506 đọc mọi endpoint của ứng dụng rồi so với TABLE, nên endpoint thêm sau tuần 8 mà quên đưa vào bảng sẽ làm
 * test đỏ. TC507 chạy lại các ô lệnh ghi bị chặn và kiểm 11 bảng nghiệp vụ không đổi.
 */
class PermissionMatrixTest extends IntegrationTestBase {

    private static final String LOCKED_DETAIL = "Tài khoản đã bị khóa";

    /** Các bảng của TC507 ("dữ liệu không đổi"). */
    private static final List<String> BUSINESS_TABLES = List.of(
            "users", "user_availability", "user_teach_skills", "user_learn_skills",
            "exchange_requests", "exchange_sessions", "incident_reports", "reviews",
            "skill_categories", "skills", "skill_relations");

    /** Danh mục kỹ năng: TC505 kiểm giống hệt trước test sau khi khôi phục (D123, ⚠8). */
    private static final List<String> CATALOG_TABLES = List.of("skill_categories", "skills", "skill_relations");

    // ---------- Người gọi, nhóm quyền ----------

    /** Sáu loại người gọi của D123, theo thứ tự cột của bảng 5.1. */
    enum Caller {
        KHACH("khách"),
        PENDING_VERIFICATION("Dung PENDING_VERIFICATION"),
        LOCKED("Em LOCKED"),
        CHU_SO_HUU("chủ sở hữu"),
        SINH_VIEN_KHAC("Chi sinh viên khác"),
        ADMIN("Admin");

        private final String label;

        Caller(String label) {
            this.label = label;
        }

        @Override
        public String toString() {
            return label;
        }
    }

    /** Nhóm quyền (TK 4.1) với mã mong đợi của từng loại người gọi: đúng bảng tổng của mục 5.1. */
    enum Group {
        PUBLIC, USER, ACTIVE, NGUOI_THAM_GIA, CHI_ADMIN;

        /** successStatus là cột "Mã khi Có" của dòng. */
        int expectedStatus(Caller caller, int successStatus) {
            return switch (this) {
                // Body {} sai dữ liệu: 400 với mọi người gọi, vì API công khai bỏ qua vé gửi kèm (D14).
                case PUBLIC -> 400;
                case USER -> switch (caller) {
                    case KHACH -> 401;
                    case LOCKED -> 403;
                    default -> successStatus;
                };
                case ACTIVE -> switch (caller) {
                    case KHACH -> 401;
                    case CHU_SO_HUU, SINH_VIEN_KHAC -> successStatus;
                    default -> 403;
                };
                case NGUOI_THAM_GIA -> switch (caller) {
                    case KHACH -> 401;
                    case CHU_SO_HUU -> successStatus;
                    default -> 403;
                };
                case CHI_ADMIN -> switch (caller) {
                    case KHACH -> 401;
                    case ADMIN -> successStatus;
                    default -> 403;
                };
            };
        }
    }

    // ---------- Một dòng của bảng 5.1 ----------

    /** Lệnh thăm dò của một ô: URL đã thay biến, body JSON (null = không có body), người là "chủ sở hữu". */
    record Probe(HttpMethod method, String url, String json, long ownerId) {
    }

    /** Cột "Request thăm dò": dựng tài nguyên cần cho dòng (vặn đồng hồ nếu cần) rồi trả lệnh thăm dò. */
    @FunctionalInterface
    interface ProbeFactory {
        Probe build(PermissionWorld world, Caller caller) throws Exception;
    }

    /**
     * Một dòng của bảng 5.1. path là mẫu đường dẫn đúng như trong controller (TC506 so chuỗi này với ứng dụng).
     * changesCatalog: dòng admin đổi danh mục kỹ năng (32, 33, 35, 36, 38, 39), phải khôi phục sau khi chạy.
     */
    record Row(int number, HttpMethod method, String path, Group group, int successStatus,
               boolean changesCatalog, ProbeFactory probe) {

        String endpoint() {
            return method.name() + " " + path;
        }

        boolean isWrite() {
            return !GET.equals(method);
        }

        @Override
        public String toString() {
            return "#" + number + " " + endpoint();
        }
    }

    private static Row row(int number, HttpMethod method, String path, Group group, int successStatus,
                           ProbeFactory probe) {
        return new Row(number, method, path, group, successStatus, false, probe);
    }

    private static Row catalogRow(int number, HttpMethod method, String path, int successStatus, ProbeFactory probe) {
        return new Row(number, method, path, Group.CHI_ADMIN, successStatus, true, probe);
    }

    private static Probe probe(HttpMethod method, String url, String json, long ownerId) {
        return new Probe(method, url, json, ownerId);
    }

    // ---------- Bảng 5.1 ----------

    /** Chủ sở hữu mặc định là An; dòng nào khác thì ghi rõ (như cột "Request thăm dò" của bảng 5.1). */
    private static final List<Row> TABLE = List.of(
            // Public: body {} với mọi người gọi.
            row(1, POST, "/api/auth/register", Group.PUBLIC, 400,
                    (w, c) -> probe(POST, "/api/auth/register", "{}", w.an)),
            row(2, POST, "/api/auth/verify-email", Group.PUBLIC, 400,
                    (w, c) -> probe(POST, "/api/auth/verify-email", "{}", w.an)),
            row(3, POST, "/api/auth/resend-verification", Group.PUBLIC, 400,
                    (w, c) -> probe(POST, "/api/auth/resend-verification", "{}", w.an)),
            row(4, POST, "/api/auth/login", Group.PUBLIC, 400,
                    (w, c) -> probe(POST, "/api/auth/login", "{}", w.an)),

            // User
            row(5, GET, "/api/me", Group.USER, 200,
                    (w, c) -> probe(GET, "/api/me", null, w.an)),
            row(6, PUT, "/api/me", Group.USER, 200,
                    (w, c) -> probe(PUT, "/api/me", ownProfileJson(w, c), w.an)),
            row(7, GET, "/api/me/availability", Group.USER, 200,
                    (w, c) -> probe(GET, "/api/me/availability", null, w.an)),
            row(8, PUT, "/api/me/availability", Group.USER, 200,
                    (w, c) -> probe(PUT, "/api/me/availability", "[]", w.an)),
            row(9, GET, "/api/me/teach-skills", Group.USER, 200,
                    (w, c) -> probe(GET, "/api/me/teach-skills", null, w.an)),
            row(10, PUT, "/api/me/teach-skills", Group.USER, 200,
                    (w, c) -> probe(PUT, "/api/me/teach-skills", "[]", w.an)),
            row(11, GET, "/api/me/learn-skills", Group.USER, 200,
                    (w, c) -> probe(GET, "/api/me/learn-skills", null, w.an)),
            row(12, PUT, "/api/me/learn-skills", Group.USER, 200,
                    (w, c) -> probe(PUT, "/api/me/learn-skills", "[]", w.an)),
            row(13, GET, "/api/skill-categories", Group.USER, 200,
                    (w, c) -> probe(GET, "/api/skill-categories", null, w.an)),
            row(14, GET, "/api/skills", Group.USER, 200,
                    (w, c) -> probe(GET, "/api/skills", null, w.an)),

            // Active
            row(15, GET, "/api/matches", Group.ACTIVE, 200,
                    (w, c) -> probe(GET, "/api/matches?type=TWO_WAY", null, w.an)),
            row(16, GET, "/api/users/search", Group.ACTIVE, 200,
                    (w, c) -> probe(GET, "/api/users/search?q=a", null, w.an)),
            row(17, GET, "/api/users/{id}", Group.ACTIVE, 200,
                    (w, c) -> probe(GET, "/api/users/" + w.binh, null, w.an)),
            row(18, GET, "/api/users/{id}/reviews", Group.ACTIVE, 200,
                    (w, c) -> probe(GET, "/api/users/" + w.binh + "/reviews", null, w.an)),
            row(19, GET, "/api/requests", Group.ACTIVE, 200,
                    (w, c) -> probe(GET, "/api/requests?box=sent", null, w.an)),
            // Chủ sở hữu (An) gửi R0 tới Bình; sinh viên khác (Chi) gửi Q0 tới Bình; người bị chặn gửi R0.
            row(20, POST, "/api/requests", Group.ACTIVE, 201,
                    (w, c) -> probe(POST, "/api/requests",
                            c == Caller.SINH_VIEN_KHAC ? w.oneWayJson(w.binh, "Kotlin") : w.oneWayJson(w.binh, "Java"),
                            w.an)),
            row(21, GET, "/api/sessions", Group.ACTIVE, 200,
                    (w, c) -> probe(GET, "/api/sessions", null, w.an)),

            // Active, người tham gia
            row(22, GET, "/api/requests/{id}", Group.NGUOI_THAM_GIA, 200,
                    (w, c) -> probe(GET, "/api/requests/" + w.requestR0(), null, w.an)),
            row(23, POST, "/api/requests/{id}/accept", Group.NGUOI_THAM_GIA, 200, (w, c) -> {
                long r0 = w.requestR0();
                w.setClock(T1);
                return probe(POST, "/api/requests/" + r0 + "/accept", null, w.binh);
            }),
            row(24, POST, "/api/requests/{id}/reject", Group.NGUOI_THAM_GIA, 200,
                    (w, c) -> probe(POST, "/api/requests/" + w.requestR0() + "/reject", null, w.binh)),
            row(25, POST, "/api/requests/{id}/cancel", Group.NGUOI_THAM_GIA, 200,
                    (w, c) -> probe(POST, "/api/requests/" + w.requestR0() + "/cancel", null, w.an)),
            row(26, GET, "/api/sessions/{id}", Group.NGUOI_THAM_GIA, 200,
                    (w, c) -> probe(GET, "/api/sessions/" + w.sessionP(), null, w.an)),
            row(27, POST, "/api/sessions/{id}/start", Group.NGUOI_THAM_GIA, 200, (w, c) -> {
                long p = w.sessionP();
                w.setClock(S.minus(Duration.ofMinutes(15)));
                return probe(POST, "/api/sessions/" + p + "/start", null, w.an);
            }),
            row(28, POST, "/api/sessions/{id}/complete", Group.NGUOI_THAM_GIA, 200, (w, c) -> {
                long p = w.sessionInProgress();
                w.setClock(S.plus(Duration.ofMinutes(90)));
                return probe(POST, "/api/sessions/" + p + "/complete", null, w.an);
            }),
            row(29, POST, "/api/sessions/{id}/cancel", Group.NGUOI_THAM_GIA, 200,
                    (w, c) -> probe(POST, "/api/sessions/" + w.sessionP() + "/cancel", "{\"reason\": \"Bận\"}", w.an)),
            // W (An bấm hoàn thành trước), chưa có báo cáo; Bình báo cáo.
            row(30, POST, "/api/sessions/{id}/reports", Group.NGUOI_THAM_GIA, 201, (w, c) -> {
                long waiting = w.sessionW();
                w.setClock(S.plus(Duration.ofMinutes(100)));
                return probe(POST, "/api/sessions/" + waiting + "/reports", "{\"reason\": \"Chưa học xong\"}", w.binh);
            }),
            row(31, POST, "/api/sessions/{id}/reviews", Group.NGUOI_THAM_GIA, 201,
                    (w, c) -> probe(POST, "/api/sessions/" + w.sessionCompleted() + "/reviews", "{\"rating\": 5}", w.an)),

            // Admin (ô "Chủ sở hữu" là An gọi)
            catalogRow(32, POST, "/api/admin/skill-categories", 201,
                    (w, c) -> probe(POST, "/api/admin/skill-categories", "{\"name\": \"Nhóm thử quyền\"}", w.an)),
            catalogRow(33, PUT, "/api/admin/skill-categories/{id}", 200,
                    (w, c) -> probe(PUT, "/api/admin/skill-categories/" + w.categoryId("Lập trình"),
                            "{\"name\": \"Lập trình (đổi)\"}", w.an)),
            row(34, GET, "/api/admin/skills", Group.CHI_ADMIN, 200,
                    (w, c) -> probe(GET, "/api/admin/skills", null, w.an)),
            catalogRow(35, POST, "/api/admin/skills", 201,
                    (w, c) -> probe(POST, "/api/admin/skills",
                            "{\"name\": \"Kỹ năng thử quyền\", \"categoryId\": " + w.categoryId("Lập trình") + "}",
                            w.an)),
            catalogRow(36, PUT, "/api/admin/skills/{id}", 200,
                    (w, c) -> probe(PUT, "/api/admin/skills/" + w.skillId("Java"),
                            "{\"name\": \"Java\", \"categoryId\": " + w.categoryId("Lập trình")
                                    + ", \"isActive\": false}",
                            w.an)),
            row(37, GET, "/api/admin/skill-relations", Group.CHI_ADMIN, 200,
                    (w, c) -> probe(GET, "/api/admin/skill-relations", null, w.an)),
            catalogRow(38, POST, "/api/admin/skill-relations", 201,
                    (w, c) -> probe(POST, "/api/admin/skill-relations",
                            "{\"skillAId\": " + w.skillId("Java") + ", \"skillBId\": " + w.skillId("Python") + "}",
                            w.an)),
            catalogRow(39, DELETE, "/api/admin/skill-relations/{aId}/{bId}", 204,
                    (w, c) -> probe(DELETE,
                            "/api/admin/skill-relations/" + w.skillId("Java") + "/" + w.skillId("Kotlin"), null, w.an)),
            row(40, GET, "/api/admin/reports", Group.CHI_ADMIN, 200,
                    (w, c) -> probe(GET, "/api/admin/reports", null, w.an)),
            row(41, GET, "/api/admin/reports/{id}", Group.CHI_ADMIN, 200,
                    (w, c) -> probe(GET, "/api/admin/reports/" + w.reportB1(), null, w.an)),
            row(42, POST, "/api/admin/reports/{id}/resolve", Group.CHI_ADMIN, 200,
                    (w, c) -> probe(POST, "/api/admin/reports/" + w.reportB1() + "/resolve",
                            "{\"resolution\": \"SESSION_COMPLETED\", \"note\": \"Đã học đủ\"}", w.an)),
            row(43, GET, "/api/admin/users", Group.CHI_ADMIN, 200,
                    (w, c) -> probe(GET, "/api/admin/users", null, w.an)),
            row(44, POST, "/api/admin/users/{id}/lock", Group.CHI_ADMIN, 200,
                    (w, c) -> probe(POST, "/api/admin/users/" + w.giang + "/lock", null, w.an)),
            row(45, POST, "/api/admin/users/{id}/unlock", Group.CHI_ADMIN, 200,
                    (w, c) -> probe(POST, "/api/admin/users/" + w.em + "/unlock", null, w.an)));

    // ---------- Bean ----------

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtTokenService jwtTokenService;

    /** Bảng ánh xạ URL → method controller mà Spring MVC dựng lúc khởi động (bean tên requestMappingHandlerMapping). */
    @Autowired
    @Qualifier("requestMappingHandlerMapping")
    private RequestMappingHandlerMapping handlerMapping;

    // ---------- TC501–TC505: từng nhóm quyền ----------

    @ParameterizedTest(name = "{0} – {1}")
    @MethodSource("publicCells")
    @DisplayName("TC501 nhóm Public (dòng 1–4) × 6 loại người gọi, body {}: 400 Problem Details, không 401 hay 403")
    void tc501_publicEndpointsIgnoreToken(Row row, Caller caller) throws Exception {
        checkCell(row, caller, false);
    }

    @ParameterizedTest(name = "{0} – {1}")
    @MethodSource("userCells")
    @DisplayName("TC502 nhóm User (dòng 5–14) × 6 loại người gọi: khách 401, Em LOCKED 403 Tài khoản đã bị khóa, còn lại mã thành công")
    void tc502_userEndpoints(Row row, Caller caller) throws Exception {
        checkCell(row, caller, false);
    }

    @ParameterizedTest(name = "{0} – {1}")
    @MethodSource("activeCells")
    @DisplayName("TC503 nhóm Active (dòng 15–21) × 6 loại người gọi: khách 401; Dung, Em, Admin 403; An và Chi mã thành công")
    void tc503_activeEndpoints(Row row, Caller caller) throws Exception {
        checkCell(row, caller, false);
    }

    @ParameterizedTest(name = "{0} – {1}")
    @MethodSource("participantCells")
    @DisplayName("TC504 nhóm Active, người tham gia (dòng 22–31) × 6 loại người gọi: chỉ chủ sở hữu thành công; Chi gửi cùng request hợp lệ nhận 403")
    void tc504_participantEndpoints(Row row, Caller caller) throws Exception {
        checkCell(row, caller, false);
    }

    @ParameterizedTest(name = "{0} – {1}")
    @MethodSource("adminCells")
    @DisplayName("TC505 nhóm Admin (dòng 32–45) × 6 loại người gọi: chỉ Admin thành công; danh mục kỹ năng giống hệt trước test")
    void tc505_adminEndpoints(Row row, Caller caller) throws Exception {
        checkCell(row, caller, false);
    }

    static Stream<Arguments> publicCells() {
        return cells(Group.PUBLIC);
    }

    static Stream<Arguments> userCells() {
        return cells(Group.USER);
    }

    static Stream<Arguments> activeCells() {
        return cells(Group.ACTIVE);
    }

    static Stream<Arguments> participantCells() {
        return cells(Group.NGUOI_THAM_GIA);
    }

    static Stream<Arguments> adminCells() {
        return cells(Group.CHI_ADMIN);
    }

    /** Mọi ô của một nhóm: từng dòng của nhóm × 6 loại người gọi. */
    private static Stream<Arguments> cells(Group group) {
        return TABLE.stream()
                .filter(row -> row.group() == group)
                .flatMap(row -> Arrays.stream(Caller.values()).map(caller -> Arguments.of(row, caller)));
    }

    // ---------- TC506: bảng khớp ứng dụng ----------

    @Test
    @DisplayName("TC506 mọi endpoint của ứng dụng (RequestMappingHandlerMapping, bỏ /error) trùng đúng 45 dòng của bảng 5.1")
    void tc506_tableMatchesApplicationEndpoints() {
        Set<String> inApplication = new TreeSet<>();
        for (RequestMappingInfo info : handlerMapping.getHandlerMethods().keySet()) {
            for (String path : info.getPatternValues()) {
                if (path.equals("/error")) {
                    continue;                       // trang lỗi mặc định của Spring Boot, không phải API của dự án
                }
                Set<RequestMethod> methods = info.getMethodsCondition().getMethods();
                if (methods.isEmpty()) {
                    inApplication.add("(mọi phương thức) " + path);   // mapping không giới hạn phương thức: cũng phải báo
                }
                methods.forEach(method -> inApplication.add(method.name() + " " + path));
            }
        }
        Set<String> inTable = TABLE.stream().map(Row::endpoint).collect(Collectors.toCollection(TreeSet::new));

        assertThat(difference(inApplication, inTable)).as("endpoint có trong ứng dụng mà thiếu trong bảng 5.1").isEmpty();
        assertThat(difference(inTable, inApplication)).as("dòng của bảng 5.1 mà ứng dụng không có").isEmpty();
        assertThat(TABLE).as("bảng 5.1 có 45 dòng, không dòng nào trùng endpoint").hasSize(45).hasSize(inTable.size());
    }

    private static Set<String> difference(Set<String> from, Set<String> remove) {
        Set<String> result = new TreeSet<>(from);
        result.removeAll(remove);
        return result;
    }

    // ---------- TC507: lệnh ghi bị chặn không đổi dữ liệu ----------

    @ParameterizedTest(name = "{0} – {1}")
    @MethodSource("blockedWriteCells")
    @DisplayName("TC507 mọi ô lệnh ghi (POST, PUT, DELETE) nhận 401 hoặc 403 ở TC502–TC505: 11 bảng nghiệp vụ không đổi")
    void tc507_blockedWritesChangeNothing(Row row, Caller caller) throws Exception {
        checkCell(row, caller, true);
    }

    /** Các ô của TC502–TC505 là lệnh ghi và có mã mong đợi 401 hoặc 403. */
    static Stream<Arguments> blockedWriteCells() {
        return TABLE.stream()
                .filter(row -> row.group() != Group.PUBLIC && row.isWrite())
                .flatMap(row -> Arrays.stream(Caller.values())
                        .filter(caller -> {
                            int expected = row.group().expectedStatus(caller, row.successStatus());
                            return expected == 401 || expected == 403;
                        })
                        .map(caller -> Arguments.of(row, caller)));
    }

    // ---------- Chạy một ô ----------

    /**
     * Một ô của bảng: dựng dữ liệu mẫu và tài nguyên, gửi lệnh thăm dò bằng vé của người gọi, kiểm mã HTTP.
     * 400, 401, 403 phải là Problem Details có status trùng mã (D24); 403 của Em có detail "Tài khoản đã bị khóa" (D13).
     * Dòng đổi danh mục kỹ năng: chụp danh mục trước khi chạy, trả lại sau khi chạy (kể cả khi test đỏ giữa chừng),
     * rồi kiểm danh mục giống hệt trước (D123).
     * compareTables (TC507): chụp 11 bảng nghiệp vụ ngay trước và ngay sau lệnh thăm dò, phải giống hệt.
     */
    private void checkCell(Row row, Caller caller, boolean compareTables) throws Exception {
        Runnable restoreCatalog = row.changesCatalog() ? CatalogSnapshots.takeRestorer(jdbcTemplate) : null;
        Map<String, List<String>> catalogBefore = row.changesCatalog() ? contentsOf(CATALOG_TABLES) : null;
        try {
            PermissionWorld world = new PermissionWorld(mockMvc, jdbcTemplate, userRepository, passwordEncoder,
                    jwtTokenService, clock);
            Probe probe = row.probe().build(world, caller);
            // Mọi vé cấp ở đồng hồ hiện tại (sau khi dựng tài nguyên), như vừa đăng nhập. Em bị khóa ngay sau khi
            // nhận vé, trong mọi lượt, để dòng 45 (mở khóa Em) và các bảng của TC507 giống nhau giữa các người gọi.
            String emToken = world.lockEmAfterIssuingToken();
            String token = tokenOf(world, caller, probe.ownerId(), emToken);
            int expected = row.group().expectedStatus(caller, row.successStatus());

            Map<String, List<String>> tablesBefore = compareTables ? contentsOf(BUSINESS_TABLES) : null;
            ResultActions result = mockMvc.perform(requestOf(probe, token));
            MvcResult response = result.andReturn();

            String body = response.getResponse().getContentAsString(StandardCharsets.UTF_8);
            assertThat(response.getResponse().getStatus())
                    .as("%s, người gọi %s, URL %s; body: %s", row, caller, probe.url(), body)
                    .isEqualTo(expected);
            if (expected >= 400) {
                expectProblemDetails(result, expected, caller);
            }
            if (compareTables) {
                assertThat(contentsOf(BUSINESS_TABLES))
                        .as("%s, người gọi %s: dữ liệu phải không đổi", row, caller)
                        .isEqualTo(tablesBefore);
            }
        } finally {
            if (restoreCatalog != null) {
                restoreCatalog.run();
            }
        }
        if (catalogBefore != null) {
            assertThat(contentsOf(CATALOG_TABLES)).as("danh mục kỹ năng sau khi khôi phục").isEqualTo(catalogBefore);
        }
    }

    /** Vé của người gọi; khách không có vé (null). */
    private static String tokenOf(PermissionWorld world, Caller caller, long ownerId, String emToken) {
        return switch (caller) {
            case KHACH -> null;
            case PENDING_VERIFICATION -> world.tokenOf(world.dung);
            case LOCKED -> emToken;
            case CHU_SO_HUU -> world.tokenOf(ownerId);
            case SINH_VIEN_KHAC -> world.tokenOf(world.chi);
            case ADMIN -> world.tokenOf(world.admin);
        };
    }

    /** Dòng 6: hồ sơ hợp lệ của chính người gọi, chỉ có họ tên (giữ nguyên). Khách không có hồ sơ: gửi họ tên của An. */
    private static String ownProfileJson(PermissionWorld world, Caller caller) {
        long userId = switch (caller) {
            case KHACH, CHU_SO_HUU -> world.an;
            case PENDING_VERIFICATION -> world.dung;
            case LOCKED -> world.em;
            case SINH_VIEN_KHAC -> world.chi;
            case ADMIN -> world.admin;
        };
        return "{\"fullName\": " + quote(world.fullNameOf(userId)) + "}";
    }

    private static MockHttpServletRequestBuilder requestOf(Probe probe, String token) {
        MockHttpServletRequestBuilder request = MockMvcRequestBuilders.request(probe.method(), probe.url());
        if (token != null) {
            request.header(HttpHeaders.AUTHORIZATION, "Bearer " + token);
        }
        if (probe.json() != null) {
            request.contentType(MediaType.APPLICATION_JSON).content(probe.json());
        }
        return request;
    }

    private static void expectProblemDetails(ResultActions result, int status, Caller caller) throws Exception {
        result.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(status));
        if (status == 403 && caller == Caller.LOCKED) {
            result.andExpect(jsonPath("$.detail").value(LOCKED_DETAIL));
        }
    }

    /**
     * Nội dung các bảng. Mỗi dòng đổi thành một chuỗi bằng PostgreSQL (CAST(t AS text) gồm mọi cột, kể cả version),
     * xếp theo chuỗi để so được hai lần chụp mà không phụ thuộc thứ tự đọc.
     */
    private Map<String, List<String>> contentsOf(List<String> tables) {
        Map<String, List<String>> contents = new LinkedHashMap<>();
        for (String table : tables) {
            contents.put(table, jdbcTemplate.queryForList(
                    "SELECT CAST(t AS text) FROM " + table + " t ORDER BY 1", String.class));
        }
        return contents;
    }
}
