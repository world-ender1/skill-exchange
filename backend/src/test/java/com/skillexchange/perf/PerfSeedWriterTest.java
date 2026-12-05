package com.skillexchange.perf;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import com.skillexchange.evaluation.NoiseLevel;
import com.skillexchange.evaluation.SimTeach;
import com.skillexchange.evaluation.SimUser;
import com.skillexchange.evaluation.SkillCatalog;
import com.skillexchange.evaluation.SyntheticDataGenerator;
import com.skillexchange.matching.Slot;

/**
 * File SQL nạp dữ liệu đo NFR-03 end-to-end: TC517, TC518 (D127). JUnit thuần, không DB.
 *
 * Test đọc file SQL như văn bản, mỗi lệnh INSERT một dòng, bằng các mẫu dòng bên dưới.
 * Giá trị mong đợi lấy từ SimUser của SyntheticDataGenerator (đầu vào của PerfSeedWriter) và từ chính file
 * V2__seed_skills.sql, không lấy từ file vừa sinh.
 */
class PerfSeedWriterTest {

    /** Tham số của TC517: N 1000, seed 3, nhiễu mặc định. */
    private static final int N = 1000;
    private static final long SEED = 3;

    private static final String VALUES_USER = " VALUES \\(\\(SELECT id FROM users WHERE email = '([^']+)'\\), ";

    /** Nhóm: 1 email, 2 password_hash, 3 full_name, 4 role, 5 status, 6 email_verified_at, 7 learning_mode. */
    private static final Pattern USER_ROW = Pattern.compile("^INSERT INTO users \\(email, password_hash, full_name, role,"
            + " status, email_verified_at, learning_mode\\) VALUES \\('([^']+)', '([^']+)', '([^']+)', '([^']+)',"
            + " '([^']+)', (NULL|'[^']+'), (NULL|'[^']+')\\);$");
    /** Nhóm: 1 email, 2 tên kỹ năng, 3 trình độ. */
    private static final Pattern TEACH_ROW = Pattern.compile("^INSERT INTO user_teach_skills \\(user_id, skill_id, level\\)"
            + VALUES_USER + "\\(SELECT id FROM skills WHERE name = '([^']+)'\\), (\\d+)\\);$");
    /** Nhóm: 1 email, 2 tên kỹ năng, 3 mục tiêu (NULL = bỏ trống). */
    private static final Pattern LEARN_ROW = Pattern.compile("^INSERT INTO user_learn_skills \\(user_id, skill_id,"
            + " target_level\\)" + VALUES_USER + "\\(SELECT id FROM skills WHERE name = '([^']+)'\\), (\\d+|NULL)\\);$");
    /** Nhóm: 1 email, 2 ngày trong tuần, 3 buổi. */
    private static final Pattern SLOT_ROW = Pattern.compile("^INSERT INTO user_availability \\(user_id, day_of_week, period\\)"
            + VALUES_USER + "(\\d+), '([^']+)'\\);$");

    private static final Pattern SKILL_NAME = Pattern.compile("\\(SELECT id FROM skills WHERE name = '([^']+)'\\)");
    private static final Pattern INSERT_TABLE = Pattern.compile("INSERT INTO (\\w+)");
    /** Một bộ ('nhóm', 'kỹ năng') trong V2__seed_skills.sql. */
    private static final Pattern V2_SKILL = Pattern.compile("\\('([^']+)',\\s*'([^']+)'\\)");

    private static final SkillCatalog CATALOG = SkillCatalog.V2;

    @TempDir
    Path temp;

    @Test
    @DisplayName("TC517 PerfSeedWriter sinh file SQL hai lần với cùng tham số (N 1000, seed 3, nhiễu mặc định): hai file giống hệt từng byte")
    void tc517_sameParametersGiveSameBytes() throws IOException {
        Path first = temp.resolve("lan_1.sql");
        Path second = temp.resolve("lan_2.sql");

        PerfSeedWriter.write(first, N, SEED, NoiseLevel.MAC_DINH);
        PerfSeedWriter.write(second, N, SEED, NoiseLevel.MAC_DINH);

        byte[] firstBytes = Files.readAllBytes(first);
        assertThat(firstBytes).isNotEmpty();
        assertThat(Files.readAllBytes(second)).containsExactly(firstBytes);
        // Hai lần sinh cách nhau rất ngắn, có thể cùng ngày cùng giây: kiểm thêm file không mang ngày chạy test.
        assertThat(new String(firstBytes, StandardCharsets.UTF_8)).doesNotContain(LocalDate.now().toString());
    }

    @Test
    @DisplayName("TC518 file của TC517 có đúng 1000 lệnh chèn users; mọi người role STUDENT, status ACTIVE, có email_verified_at, chung một password_hash; không trùng email")
    void tc518_thousandActiveStudentsWithSharedHash() throws IOException {
        List<String> userLines = seedLines().stream()
                .filter(line -> line.startsWith("INSERT INTO users "))
                .toList();
        assertThat(userLines).hasSize(1000);

        List<String> emails = new ArrayList<>();
        Set<String> hashes = new HashSet<>();
        for (String line : userLines) {
            Matcher row = USER_ROW.matcher(line);
            assertThat(row.matches()).as("dòng chèn users đúng mẫu: %s", line).isTrue();
            emails.add(row.group(1));
            hashes.add(row.group(2));
            assertThat(row.group(4)).as("role của %s", row.group(1)).isEqualTo("STUDENT");
            assertThat(row.group(5)).as("status của %s", row.group(1)).isEqualTo("ACTIVE");
            assertThat(row.group(6)).as("email_verified_at của %s", row.group(1)).isNotEqualTo("NULL");
        }
        assertThat(hashes).as("password_hash").hasSize(1);
        assertThat(emails).doesNotHaveDuplicates();
    }

    @Test
    @DisplayName("TC518 password_hash chung trong file là bản băm BCrypt của PerfSeedWriter.PASSWORD (so bằng BCryptPasswordEncoder như AuthService), nên PerfMain đăng nhập được")
    void tc518_sharedHashMatchesPerfPassword() throws IOException {
        String hash = seedLines().stream()
                .map(USER_ROW::matcher)
                .filter(Matcher::matches)
                .map(row -> row.group(2))
                .findFirst()
                .orElseThrow();

        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        assertThat(encoder.matches(PerfSeedWriter.PASSWORD, hash)).isTrue();
        assertThat(encoder.matches("mat-khau-khac", hash)).isFalse();
    }

    @Test
    @DisplayName("TC518 người chọn sẵn (mã nhỏ nhất có trình độ dạy và lịch tự khai khác giá trị thật, có khai hình thức và mục tiêu): trình độ dạy, mục tiêu, lịch rảnh, hình thức học trong file là giá trị tự khai của SimUser, không phải giá trị thật")
    void tc518_chosenUserGetsDeclaredValues() throws IOException {
        SimUser chosen = SyntheticDataGenerator.generate(N, SEED, NoiseLevel.MAC_DINH).stream()
                .filter(PerfSeedWriterTest::isGoodWitness)
                .findFirst()
                .orElseThrow(() -> new AssertionError("không có người nào hợp tiêu chí chọn"));
        String email = PerfSeedWriter.emailOf(chosen.id());
        List<String> lines = seedLines();

        // Giá trị tự khai và giá trị thật, đọc thẳng từ SimUser, dạng "tên=giá trị".
        List<String> declaredTeach = new ArrayList<>();
        List<String> trueTeach = new ArrayList<>();
        for (SimTeach teach : chosen.teach()) {
            declaredTeach.add(CATALOG.nameOf(teach.skillId()) + "=" + teach.declaredLevel());
            trueTeach.add(CATALOG.nameOf(teach.skillId()) + "=" + teach.trueLevel());
        }
        List<String> learn = chosen.learn().stream()
                .map(item -> CATALOG.nameOf(item.skillId()) + "=" + (item.target() == null ? "NULL" : item.target()))
                .toList();
        List<String> declaredSlots = slotTexts(chosen.declaredSlots());
        List<String> trueSlots = slotTexts(chosen.trueSlots());

        // Người chọn sẵn phải phân biệt được hai lớp, nếu không test không chứng minh được gì.
        assertThat(declaredTeach).as("trình độ tự khai khác trình độ thật").isNotEqualTo(trueTeach);
        assertThat(new HashSet<>(declaredSlots)).as("lịch tự khai khác lịch thật").isNotEqualTo(new HashSet<>(trueSlots));

        List<String> fileTeach = valuesOf(lines, TEACH_ROW, email);
        List<String> fileSlots = valuesOf(lines, SLOT_ROW, email);
        assertThat(fileTeach).containsExactlyInAnyOrderElementsOf(declaredTeach);
        assertThat(valuesOf(lines, LEARN_ROW, email)).containsExactlyInAnyOrderElementsOf(learn);
        assertThat(fileSlots).containsExactlyInAnyOrderElementsOf(declaredSlots);
        assertThat(new HashSet<>(fileTeach)).isNotEqualTo(new HashSet<>(trueTeach));
        assertThat(new HashSet<>(fileSlots)).isNotEqualTo(new HashSet<>(trueSlots));

        String fileMode = lines.stream()
                .map(USER_ROW::matcher)
                .filter(row -> row.matches() && row.group(1).equals(email))
                .map(row -> row.group(7))
                .findFirst()
                .orElseThrow();
        assertThat(fileMode).isEqualTo("'" + chosen.mode().name() + "'");
    }

    @Test
    @DisplayName("TC518 mọi tên kỹ năng trong file đều có trong V2__seed_skills.sql")
    void tc518_skillNamesExistInV2() throws IOException {
        Set<String> v2Names = v2SkillNames();
        assertThat(v2Names).as("tự kiểm bộ đọc V2").hasSize(26);

        Set<String> fileNames = new TreeSet<>();
        for (String line : seedLines()) {
            Matcher matcher = SKILL_NAME.matcher(line);
            while (matcher.find()) {
                fileNames.add(matcher.group(1));
            }
        }
        assertThat(fileNames).isNotEmpty();
        assertThat(fileNames).isSubsetOf(v2Names);
    }

    @Test
    @DisplayName("TC518 file chỉ chèn users, user_teach_skills, user_learn_skills, user_availability: không có lệnh chèn yêu cầu, phiên, đánh giá, cũng không có lệnh nào khác")
    void tc518_noRequestsSessionsOrReviews() throws IOException {
        List<String> lines = seedLines();

        Set<String> tables = new TreeSet<>();
        for (String line : lines) {
            Matcher matcher = INSERT_TABLE.matcher(line);
            while (matcher.find()) {
                tables.add(matcher.group(1));
            }
        }
        assertThat(tables).containsExactlyInAnyOrder("users", "user_teach_skills", "user_learn_skills", "user_availability");
        assertThat(String.join("\n", lines))
                .doesNotContain("exchange_requests", "exchange_sessions", "reviews", "incident_reports");

        // Mỗi dòng là chú thích, dòng trống, SET/BEGIN/COMMIT, hoặc một trong bốn mẫu chèn: không lọt UPDATE, DELETE...
        List<String> unknown = lines.stream()
                .filter(line -> !isKnownLine(line))
                .toList();
        assertThat(unknown).isEmpty();
    }

    // ---------- Hàm tiện ích ----------

    /** Sinh file SQL của TC517 vào thư mục tạm rồi đọc lại từng dòng. */
    private List<String> seedLines() throws IOException {
        Path file = temp.resolve("perf_seed.sql");
        PerfSeedWriter.write(file, N, SEED, NoiseLevel.MAC_DINH);
        return Files.readAllLines(file, StandardCharsets.UTF_8);
    }

    /**
     * Tiêu chí chọn người của TC518: có kỹ năng dạy lệch trình độ và lịch tự khai khác lịch thật (để phân biệt hai lớp),
     * có khai hình thức học và có ít nhất một mục tiêu (để hai trường này không chỉ là NULL).
     */
    private static boolean isGoodWitness(SimUser user) {
        boolean levelShifted = user.teach().stream().anyMatch(teach -> teach.declaredLevel() != teach.trueLevel());
        // Set chỉ dùng để so bằng, không duyệt.
        boolean slotsDiffer = !new HashSet<>(user.declaredSlots()).equals(new HashSet<>(user.trueSlots()));
        boolean hasTarget = user.learn().stream().anyMatch(item -> item.target() != null);
        return levelShifted && slotsDiffer && user.mode() != null && hasTarget;
    }

    private static List<String> slotTexts(List<Slot> slots) {
        return slots.stream()
                .map(slot -> slot.dayOfWeek() + "=" + slot.period().name())
                .toList();
    }

    /** Các dòng khớp mẫu của một người (nhóm 1 là email), dạng "nhóm 2=nhóm 3". */
    private static List<String> valuesOf(List<String> lines, Pattern pattern, String email) {
        List<String> values = new ArrayList<>();
        for (String line : lines) {
            Matcher row = pattern.matcher(line);
            if (row.matches() && row.group(1).equals(email)) {
                values.add(row.group(2) + "=" + row.group(3));
            }
        }
        return values;
    }

    private static boolean isKnownLine(String line) {
        if (line.isBlank() || line.startsWith("--")) {
            return true;
        }
        if (line.equals("SET client_encoding = 'UTF8';") || line.equals("BEGIN;") || line.equals("COMMIT;")) {
            return true;
        }
        for (Pattern pattern : List.of(USER_ROW, TEACH_ROW, LEARN_ROW, SLOT_ROW)) {
            if (pattern.matcher(line).matches()) {
                return true;
            }
        }
        return false;
    }

    /** Tên 26 kỹ năng đọc từ khối "Kỹ năng" của V2__seed_skills.sql trên classpath (như evaluation.SkillCatalogTest). */
    private static Set<String> v2SkillNames() {
        String sql;
        try (InputStream in = PerfSeedWriterTest.class.getResourceAsStream("/db/migration/V2__seed_skills.sql")) {
            assertThat(in).as("không tìm thấy V2__seed_skills.sql trên classpath").isNotNull();
            sql = new String(in.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        int start = sql.indexOf("-- ---------- Kỹ năng ----------");
        int end = sql.indexOf("-- ---------- Kỹ năng liên quan ----------");
        assertThat(start).as("tiêu đề khối Kỹ năng").isNotNegative();
        assertThat(end).as("tiêu đề khối Kỹ năng liên quan").isGreaterThan(start);

        Set<String> names = new TreeSet<>();
        Matcher matcher = V2_SKILL.matcher(sql.substring(start, end));
        while (matcher.find()) {
            names.add(matcher.group(2));
        }
        return names;
    }
}
