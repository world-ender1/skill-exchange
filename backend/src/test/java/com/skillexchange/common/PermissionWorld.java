package com.skillexchange.common;

import static com.skillexchange.exchange.ExchangeTestData.S;
import static com.skillexchange.exchange.ExchangeTestData.T0;
import static com.skillexchange.exchange.ExchangeTestData.T1;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Duration;
import java.time.Instant;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

import com.jayway.jsonpath.JsonPath;
import com.skillexchange.MutableClock;
import com.skillexchange.TestAccounts;
import com.skillexchange.auth.JwtTokenService;
import com.skillexchange.exchange.ExchangeTestData;
import com.skillexchange.exchange.ExchangeTestData.Student;
import com.skillexchange.user.Role;
import com.skillexchange.user.UserRepository;
import com.skillexchange.user.UserStatus;

/**
 * Dữ liệu của MỘT lượt quét phân quyền (D123; ca kiểm thử tuần 8, mục "Dữ liệu mẫu dùng chung").
 * Cùng người, cùng hồ sơ, cùng mốc giờ, cùng yêu cầu R0, phiên P, W, báo cáo B1 với dữ liệu mẫu tuần 7
 * (ExchangeTestData); yêu cầu, phiên, báo cáo dựng qua API như tuần 7.
 *
 * Bảng phân quyền có khoảng 370 lượt, mỗi lượt trên DB vừa xóa sạch, nên phần dựng chung phải nhanh. Hai chỗ khác
 * ExchangeTestData, đều chỉ để đỡ thời gian, không đổi dữ liệu:
 * - Tài khoản và hồ sơ (họ tên, liên hệ, kỹ năng dạy, kỹ năng muốn học) ghi thẳng bằng SQL. Khai qua API tốn 10 lệnh
 *   PUT, khoảng 0,3 giây mỗi lượt, gần hai phút cho cả lớp; API hồ sơ đã có test riêng từ tuần 3.
 * - Vé lấy thẳng từ JwtTokenService (đúng bean mà API đăng nhập dùng để ký vé) thay vì gọi API đăng nhập, vì mỗi
 *   lần đăng nhập tốn một lần băm BCrypt (khoảng 0,1 giây). Đăng nhập đã có test riêng ở tuần 3.
 *
 * Lớp thường, không phải bean: mỗi lượt tạo một world mới bằng new PermissionWorld(...).
 */
final class PermissionWorld {

    /** Băm một lần khi nạp lớp; không lượt nào đăng nhập bằng mật khẩu nhưng cột password_hash phải có giá trị. */
    private static final String PASSWORD_HASH = new BCryptPasswordEncoder().encode(TestAccounts.PASSWORD);

    private static final String B1_REASON = "An chưa dạy xong";

    final long an;
    final long binh;
    final long chi;
    final long giang;
    final long dung;
    final long em;
    final long admin;

    private final JdbcTemplate jdbcTemplate;
    private final UserRepository userRepository;
    private final JwtTokenService jwtTokenService;
    private final MutableClock clock;
    private final ExchangeTestData data;

    /**
     * Dữ liệu mẫu lúc T0: bảy tài khoản và hồ sơ như ExchangeTestData.an(), binh(), chi(), giang(), dungToken(),
     * emTokenThenLocked(), adminToken(). Đồng hồ để lại ở T0.
     */
    PermissionWorld(MockMvc mockMvc, JdbcTemplate jdbcTemplate, UserRepository userRepository,
                    PasswordEncoder passwordEncoder, JwtTokenService jwtTokenService, MutableClock clock) {
        this.jdbcTemplate = jdbcTemplate;
        this.userRepository = userRepository;
        this.jwtTokenService = jwtTokenService;
        this.clock = clock;
        // Chỉ dùng các hàm gọi API (tạo yêu cầu, chấp nhận, bắt đầu...) của ExchangeTestData, không dùng hàm tạo người.
        this.data = new ExchangeTestData(mockMvc, jdbcTemplate, userRepository, passwordEncoder);

        clock.setInstant(T0);
        this.an = create(ExchangeTestData.AN, "An", UserStatus.ACTIVE, Role.STUDENT, "0901000001", "Zalo: An");
        teach(an, "Tiếng Anh", 3);
        learn(an, "Java", 3);
        learn(an, "Python", null);

        this.binh = create(ExchangeTestData.BINH, "Bình", UserStatus.ACTIVE, Role.STUDENT, null, "Facebook: Bình");
        teach(binh, "Kotlin", 3);
        learn(binh, "Tiếng Anh", null);
        learn(binh, "Figma", null);

        this.chi = create(ExchangeTestData.CHI, "Chi", UserStatus.ACTIVE, Role.STUDENT, null, null);
        teach(chi, "Java", 2);
        learn(chi, "Kotlin", null);

        this.giang = create(ExchangeTestData.GIANG, "Giang", UserStatus.ACTIVE, Role.STUDENT, null, null);
        teach(giang, "Java", 4);

        this.dung = create(ExchangeTestData.DUNG, "Dung", UserStatus.PENDING_VERIFICATION, Role.STUDENT, null, null);

        // Em còn ACTIVE tới ngay trước lệnh thăm dò: lockEmAfterIssuingToken() cấp vé rồi mới khóa (D13).
        this.em = create(ExchangeTestData.EM, "Em", UserStatus.ACTIVE, Role.STUDENT, null, null);
        teach(em, "Java", 2);

        this.admin = create(ExchangeTestData.ADMIN, "Quản trị viên", UserStatus.ACTIVE, Role.ADMIN, null, null);
    }

    /** Một tài khoản, mật khẩu băm sẵn; trả id. Cột không ghi (bio, learning_mode...) để NULL như tài khoản mới. */
    private long create(String email, String fullName, UserStatus status, Role role, String phone, String contactInfo) {
        return jdbcTemplate.queryForObject("""
                INSERT INTO users (email, password_hash, full_name, status, role, phone, contact_info)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                RETURNING id
                """, Long.class, email, PASSWORD_HASH, fullName, status.name(), role.name(), phone, contactInfo);
    }

    private void teach(long userId, String skill, int level) {
        jdbcTemplate.update("INSERT INTO user_teach_skills (user_id, skill_id, level) VALUES (?, ?, ?)",
                userId, skillId(skill), level);
    }

    /** targetLevel null = không đặt mục tiêu. */
    private void learn(long userId, String skill, Integer targetLevel) {
        jdbcTemplate.update("INSERT INTO user_learn_skills (user_id, skill_id, target_level) VALUES (?, ?, ?)",
                userId, skillId(skill), targetLevel);
    }

    // ---------- Vé ----------

    /**
     * Vé cấp ở đồng hồ hiện tại, như vừa đăng nhập. Đọc lại user từ DB để claim role đúng vai trò hiện tại.
     * Vé chỉ có hạn 24 giờ theo đồng hồ giả, nên lệnh nào chạy sau khi vặn đồng hồ thì gọi lại hàm này.
     */
    String tokenOf(long userId) {
        return jwtTokenService.issueAccessToken(userRepository.findById(userId).orElseThrow());
    }

    /** Vé của Em cấp lúc Em còn ACTIVE, rồi Em bị khóa bằng SQL: vé đúng chữ ký nhưng filter chặn (D13). */
    String lockEmAfterIssuingToken() {
        String token = tokenOf(em);
        jdbcTemplate.update("UPDATE users SET status = 'LOCKED' WHERE id = ?", em);
        return token;
    }

    String fullNameOf(long userId) {
        return jdbcTemplate.queryForObject("SELECT full_name FROM users WHERE id = ?", String.class, userId);
    }

    long skillId(String name) {
        return jdbcTemplate.queryForObject("SELECT id FROM skills WHERE name = ?", Long.class, name);
    }

    long categoryId(String name) {
        return jdbcTemplate.queryForObject("SELECT id FROM skill_categories WHERE name = ?", Long.class, name);
    }

    /** Body tạo yêu cầu ONE_WAY như ExchangeTestData.oneWay (giờ S, 90 phút, ONLINE). */
    String oneWayJson(long receiverId, String skill) {
        return ExchangeTestData.json(data.oneWay(receiverId, skill));
    }

    // ---------- Tài nguyên (cột "Request thăm dò" của bảng 5.1) ----------

    /** R0: An gửi Bình lúc T0, còn PENDING. Đồng hồ để lại ở T0. */
    long requestR0() throws Exception {
        return data.create(student(an), data.r0(binh));
    }

    /** Phiên P SCHEDULED: An gửi R0 lúc T0, Bình chấp nhận lúc T1. Đồng hồ để lại ở T1. */
    long sessionP() throws Exception {
        long r0 = requestR0();
        clock.setInstant(T1);
        return data.acceptToSession(student(binh), r0);
    }

    /** P IN_PROGRESS: An bắt đầu lúc S − 15 phút. Đồng hồ để lại ở S − 15 phút. */
    long sessionInProgress() throws Exception {
        long p = sessionP();
        clock.setInstant(S.minus(Duration.ofMinutes(15)));
        data.start(tokenOf(an), p).andExpect(status().isOk());
        return p;
    }

    /**
     * W: P tới WAITING_CONFIRMATION như mục "Dữ liệu mẫu": Bình bắt đầu lúc S − 15 phút, An hoàn thành lúc
     * S + 90 phút. Đồng hồ để lại ở S + 90 phút.
     */
    long sessionW() throws Exception {
        long p = sessionP();
        clock.setInstant(S.minus(Duration.ofMinutes(15)));
        data.start(tokenOf(binh), p).andExpect(status().isOk());
        clock.setInstant(S.plus(Duration.ofMinutes(90)));
        data.complete(tokenOf(an), p).andExpect(status().isOk());
        return p;
    }

    /** P COMPLETED: W rồi Bình xác nhận lúc S + 91 phút. Đồng hồ để lại ở S + 91 phút. */
    long sessionCompleted() throws Exception {
        long w = sessionW();
        clock.setInstant(S.plus(Duration.ofMinutes(91)));
        data.complete(tokenOf(binh), w).andExpect(status().isOk());
        return w;
    }

    /** B1: báo cáo OPEN của Bình trên W lúc S + 100 phút. Đồng hồ để lại ở S + 100 phút. */
    long reportB1() throws Exception {
        long w = sessionW();
        clock.setInstant(S.plus(Duration.ofMinutes(100)));
        String body = ExchangeTestData.body(
                data.report(tokenOf(binh), w, B1_REASON).andExpect(status().isCreated()));
        return ((Number) JsonPath.read(body, "$.id")).longValue();
    }

    void setClock(Instant instant) {
        clock.setInstant(instant);
    }

    private Student student(long userId) {
        String email = jdbcTemplate.queryForObject("SELECT email FROM users WHERE id = ?", String.class, userId);
        return new Student(userId, email, tokenOf(userId));
    }
}
