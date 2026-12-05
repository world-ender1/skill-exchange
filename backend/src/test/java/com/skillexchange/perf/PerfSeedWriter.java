package com.skillexchange.perf;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;

import com.skillexchange.evaluation.NoiseLevel;
import com.skillexchange.evaluation.SimLearn;
import com.skillexchange.evaluation.SimTeach;
import com.skillexchange.evaluation.SimUser;
import com.skillexchange.evaluation.SkillCatalog;
import com.skillexchange.evaluation.SyntheticDataGenerator;
import com.skillexchange.matching.Slot;

/**
 * Sinh file SQL nạp 1.000 sinh viên giả lập vào DB đo skillexchange_perf (kế hoạch tuần 8, bước 5; D127; TC517, TC518).
 *
 * Dữ liệu giống D61: SyntheticDataGenerator.generate(1000, 3, nhiễu mặc định). DB nhận giá trị TỰ KHAI (trình độ dạy,
 * lịch rảnh) cùng mục tiêu và hình thức học (hai thứ này không có nhiễu, spec 5.4), vì đó là thứ hệ thống thật thấy.
 * Không chèn yêu cầu, phiên, đánh giá: không có lịch sử nên Reputation = 0.5 như spec 5.4.
 *
 * Kỹ năng ánh xạ theo TÊN bằng subquery (SELECT id FROM skills WHERE name = '...'), vì mã 1..26 của
 * evaluation.SkillCatalog không khớp id trong DB. Người dùng cũng tra id theo email: users.id do DB tự sinh
 * (GENERATED ALWAYS), và admin do AdminInitializer tạo trước đã chiếm id đầu tiên.
 *
 * Cùng tham số thì cùng file, giống từng byte (TC517, NFR-06):
 * - không băm BCrypt lúc chạy (muối ngẫu nhiên), dùng hằng PASSWORD_HASH băm sẵn;
 * - không ghi giờ hiện tại, email_verified_at là một mốc hằng;
 * - chỉ duyệt List có thứ tự cố định (D64): người theo mã 1..N, kỹ năng và khung giờ theo thứ tự trong SimUser;
 * - luôn xuống dòng bằng "\n", ghi UTF-8 không BOM.
 *
 * Chạy từ backend/ (lệnh đầy đủ của TC521 ở Javadoc của PerfMain):
 * <pre>
 * java -cp $cp com.skillexchange.perf.PerfSeedWriter --out target/perf/perf_seed.sql
 * </pre>
 */
public final class PerfSeedWriter {

    /** Tham số dữ liệu của D127, giống lượt đo trong bộ nhớ của D61. */
    public static final int N = 1000;
    public static final long SEED = 3;
    public static final NoiseLevel NOISE = NoiseLevel.MAC_DINH;

    /**
     * Mật khẩu chung của cả 1.000 người trong DB đo; PerfMain dùng nó để đăng nhập.
     * Là dữ liệu đo như TestAccounts.PASSWORD, không phải bí mật: chỉ dùng cho DB skillexchange_perf trên máy dev.
     */
    public static final String PASSWORD = "matkhau-do-nfr03";

    /**
     * Bản băm BCrypt của PASSWORD, tức của chuỗi "matkhau-do-nfr03" (cost 10, như new BCryptPasswordEncoder() trong
     * SecurityConfig), băm sẵn một lần bằng BCryptPasswordEncoder.encode rồi chép vào đây.
     * Không băm lúc chạy: BCrypt rút muối ngẫu nhiên nên mỗi lần băm ra một chuỗi khác, hai file sẽ khác nhau (TC517).
     * PerfSeedWriterTest kiểm bản băm này khớp PASSWORD (TC518).
     */
    static final String PASSWORD_HASH = "$2a$10$C088uKh7z4pu3eZQy75OqeleuW5qGqRTHVjowuHLEcy9YQLngoQj2";

    /** Mốc xác thực email cố định (một ngày trước khi viết công cụ). Ghi giờ hiện tại thì mỗi lần sinh một file khác. */
    static final String EMAIL_VERIFIED_AT = "2026-12-01T00:00:00Z";

    /** Đuôi email mặc định của app.allowed-email-domains. Đăng nhập không kiểm đuôi, chọn đuôi này cho giống dữ liệu thật. */
    private static final String EMAIL_DOMAIN = "student.example.edu.vn";

    private static final SkillCatalog CATALOG = SkillCatalog.V2;

    private static final String USAGE = "Cách dùng: PerfSeedWriter --out <file .sql>";

    private PerfSeedWriter() {
    }

    public static void main(String[] args) throws IOException {
        if (args.length != 2 || !args[0].equals("--out")) {
            System.out.println(USAGE);
            System.exit(1);
            return;
        }
        Path out = Path.of(args[1]);
        write(out, N, SEED, NOISE);
        System.out.println("Đã ghi " + out.toAbsolutePath() + ": " + N + " người, seed " + SEED
                + ", nhiễu " + NOISE.ten());
    }

    /** Ghi file SQL cho n người (tạo thư mục cha còn thiếu). File đã có thì ghi đè: cùng tham số thì cùng nội dung. */
    public static void write(Path file, int n, long seed, NoiseLevel noise) throws IOException {
        Path parent = file.toAbsolutePath().getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
        Files.writeString(file, sql(n, seed, noise), StandardCharsets.UTF_8);
    }

    /** Email của người giả lập mã id: perf0001@..., perf1000@... PerfMain đăng nhập bằng đúng các email này. */
    public static String emailOf(long id) {
        return String.format(Locale.ROOT, "perf%04d@%s", id, EMAIL_DOMAIN);
    }

    /** Toàn bộ nội dung file SQL. Cả file là một giao dịch: lỗi giữa chừng thì không nạp dở. */
    static String sql(int n, long seed, NoiseLevel noise) {
        List<SimUser> users = SyntheticDataGenerator.generate(n, seed, noise);

        StringBuilder sql = new StringBuilder();
        sql.append("-- Dữ liệu đo NFR-03 end-to-end (D127), sinh bởi com.skillexchange.perf.PerfSeedWriter.\n");
        sql.append("-- SyntheticDataGenerator.generate(").append(n).append(", ").append(seed).append(", ")
                .append(noise.ten()).append("): giá trị tự khai (trình độ dạy, lịch rảnh), mục tiêu, hình thức học.\n");
        sql.append("-- Chỉ nạp vào DB đo skillexchange_perf, sau khi backend đã chạy một lần để Flyway tạo bảng.\n");
        sql.append("-- Mật khẩu chung: PerfSeedWriter.PASSWORD. Kỹ năng và người dùng tra id theo tên, theo email.\n");
        sql.append("SET client_encoding = 'UTF8';\n");
        sql.append("BEGIN;\n");
        for (SimUser user : users) { // List xếp theo mã 1..n
            appendUser(sql, user);
        }
        sql.append("\nCOMMIT;\n");
        return sql.toString();
    }

    private static void appendUser(StringBuilder sql, SimUser user) {
        String userId = "(SELECT id FROM users WHERE email = " + quote(emailOf(user.id())) + ")";
        // learning_mode NULL = chưa khai hình thức học (spec 4.6), như mode null của SimUser.
        String mode = user.mode() == null ? "NULL" : quote(user.mode().name());

        sql.append("\n-- Người ").append(user.id()).append('\n');
        sql.append("INSERT INTO users (email, password_hash, full_name, role, status, email_verified_at, learning_mode)")
                .append(" VALUES (")
                .append(quote(emailOf(user.id()))).append(", ")
                .append(quote(PASSWORD_HASH)).append(", ")
                .append(quote(String.format(Locale.ROOT, "Sinh viên đo %04d", user.id()))).append(", ")
                .append("'STUDENT', 'ACTIVE', ")
                .append(quote(EMAIL_VERIFIED_AT)).append(", ")
                .append(mode).append(");\n");

        for (SimTeach teach : user.teach()) {
            // declaredLevel (tự khai), không phải trueLevel: hệ thống thật chỉ thấy trình độ người dùng khai (spec 5.1).
            sql.append("INSERT INTO user_teach_skills (user_id, skill_id, level) VALUES (")
                    .append(userId).append(", ")
                    .append(skillId(teach.skillId())).append(", ")
                    .append(teach.declaredLevel()).append(");\n");
        }
        for (SimLearn learn : user.learn()) {
            // target_level NULL = không đặt mục tiêu.
            String target = learn.target() == null ? "NULL" : String.valueOf(learn.target());
            sql.append("INSERT INTO user_learn_skills (user_id, skill_id, target_level) VALUES (")
                    .append(userId).append(", ")
                    .append(skillId(learn.skillId())).append(", ")
                    .append(target).append(");\n");
        }
        for (Slot slot : user.declaredSlots()) {
            // declaredSlots (tự khai), không phải trueSlots. Người không khai lịch thì danh sách rỗng, không chèn dòng nào.
            sql.append("INSERT INTO user_availability (user_id, day_of_week, period) VALUES (")
                    .append(userId).append(", ")
                    .append(slot.dayOfWeek()).append(", ")
                    .append(quote(slot.period().name())).append(");\n");
        }
    }

    /** Mã kỹ năng 1..26 của SkillCatalog → subquery tra id trong DB theo tên (D127). */
    private static String skillId(long catalogId) {
        return "(SELECT id FROM skills WHERE name = " + quote(CATALOG.nameOf(catalogId)) + ")";
    }

    /** Chuỗi SQL trong dấu nháy đơn; nháy đơn bên trong viết đôi theo chuẩn SQL. */
    private static String quote(String value) {
        return "'" + value.replace("'", "''") + "'";
    }
}
