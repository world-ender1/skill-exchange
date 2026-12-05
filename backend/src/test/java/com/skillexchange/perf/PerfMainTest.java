package com.skillexchange.perf;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.within;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import com.skillexchange.evaluation.ResultWriter.GitInfo;
import com.skillexchange.evaluation.ResultWriter.MachineInfo;

/**
 * Thư mục kết quả của công cụ đo NFR-03 end-to-end: TC520 (D127, D72). JUnit thuần, chỉ ghi vào @TempDir, không mạng:
 * PerfMain.run nhận một PerfApi giả đếm số lần gọi.
 */
class PerfMainTest {

    private static final LocalDate DAY = LocalDate.of(2026, 12, 8);
    private static final String RUN_DIR_NAME = "2026-12-08_nfr03_e2e";

    private static final PerfMain.RunInfo INFO = new PerfMain.RunInfo(
            "java -cp $cp com.skillexchange.perf.PerfMain",
            "http://localhost:8080",
            new GitInfo("abc1234", true, false),
            new MachineInfo("CPU thử", 16L * 1024 * 1024 * 1024, "21.0.5"),
            "postgres (PostgreSQL) 17.0");
    private static final PerfResultWriter.Report REPORT = new PerfResultWriter.Report(
            INFO, ZonedDateTime.of(2026, 12, 8, 9, 0, 0, 0, ZoneOffset.ofHours(7)), 12.5);

    private static final List<String> LOG = List.of("09:00:00 dòng log thử");

    @TempDir
    Path temp;

    @Test
    @DisplayName("TC520 thư mục <ngày>_nfr03_e2e đã có: phần ghi kết quả của PerfMain (lượt xong và lượt hỏng) dừng, báo thư mục đã có; không tạo hay sửa file nào, thư mục cũ giữ nguyên")
    void tc520_writerRefusesExistingRunDirectory() throws IOException {
        Path runDir = temp.resolve(RUN_DIR_NAME);
        Files.createDirectory(runDir);
        Path old = runDir.resolve("metrics.csv");
        Files.writeString(old, "du lieu cu\n");

        assertThat(PerfResultWriter.runDir(temp, DAY)).isEqualTo(runDir);
        assertThatThrownBy(() -> PerfResultWriter.writeSuccess(runDir, REPORT, ms(2, 1, 3), LOG))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("đã tồn tại");
        assertThatThrownBy(() -> PerfResultWriter.writeFailure(runDir, REPORT, "lý do thử", LOG))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("đã tồn tại");

        assertUnchanged(runDir, old);
    }

    @Test
    @DisplayName("TC520 PerfMain.run khi thư mục <ngày>_nfr03_e2e đã có: dừng với mã 1 trước khi đăng nhập ai, báo thư mục đã có; không tạo hay sửa file nào")
    void tc520_runStopsBeforeAnyLogin() throws IOException {
        Path runDir = temp.resolve(RUN_DIR_NAME);
        Files.createDirectory(runDir);
        Path old = runDir.resolve("metrics.csv");
        Files.writeString(old, "du lieu cu\n");
        CountingApi api = new CountingApi();
        List<String> console = new ArrayList<>();

        int exit = PerfMain.run(INFO, temp, DAY, api, console::add);

        assertThat(exit).isEqualTo(1);
        assertThat(api.calls).as("số lời gọi API (đăng nhập, matches)").isZero();
        assertThat(console).anySatisfy(line -> assertThat(line).contains("đã tồn tại"));
        assertUnchanged(runDir, old);
    }

    @Test
    @DisplayName("TC520 đối chứng: cùng phần ghi kết quả vào thư mục chưa có thì tạo thư mục cha còn thiếu; lượt xong có README.md, metrics.csv, per_user.csv, log.txt đúng cột D127, lượt hỏng có README.md ghi lý do và log.txt")
    void tc520_controlWritesFilesWhenDirectoryIsNew() throws IOException {
        Path ketQua = temp.resolve("thuc_nghiem").resolve("ket_qua");

        // Lượt xong: 3 lần đo 2, 1, 3 ms theo thứ tự đo.
        Path done = PerfResultWriter.runDir(ketQua, DAY);
        PerfResultWriter.writeSuccess(done, REPORT, ms(2, 1, 3), LOG);

        assertThat(fileNames(done)).containsExactlyInAnyOrder("README.md", "metrics.csv", "per_user.csv", "log.txt");
        List<String> metrics = Files.readAllLines(done.resolve("metrics.csv"), StandardCharsets.UTF_8);
        assertThat(metrics).hasSize(3);
        assertThat(metrics.get(0)).isEqualTo("seed,vai_tro_seed,n,muc_nhieu,phuong_an,chi_so,gia_tri,so_nguoi_tinh");
        assertMetric(metrics.get(1), "latency_tb_ms", (2.0 + 1 + 3) / 3);
        assertMetric(metrics.get(2), "latency_p95_ms", 3.0); // phần tử thứ ⌈95 × 3 / 100⌉ = 3 sau khi xếp: 3 ms

        List<String> perUser = Files.readAllLines(done.resolve("per_user.csv"), StandardCharsets.UTF_8);
        assertThat(perUser).hasSize(4);
        assertThat(perUser.get(0)).isEqualTo("user_id,latency_ms");
        assertPerUser(perUser.get(1), "1", 2.0);
        assertPerUser(perUser.get(2), "2", 1.0);
        assertPerUser(perUser.get(3), "3", 3.0);

        assertThat(Files.readString(done.resolve("log.txt"), StandardCharsets.UTF_8)).isEqualTo("09:00:00 dòng log thử\n");
        assertThat(Files.readString(done.resolve("README.md"), StandardCharsets.UTF_8))
                .contains("| Trạng thái | Xong |", "| Seed | 3 |", "abc1234", "postgres (PostgreSQL) 17.0");

        // Lượt hỏng (ngày khác để không trùng thư mục): chỉ README.md kèm lý do và log.txt.
        Path failed = PerfResultWriter.runDir(ketQua, DAY.plusDays(1));
        PerfResultWriter.writeFailure(failed, REPORT, "GET trả mã 500", LOG);

        assertThat(fileNames(failed)).containsExactlyInAnyOrder("README.md", "log.txt");
        assertThat(Files.readString(failed.resolve("README.md"), StandardCharsets.UTF_8))
                .contains("| Trạng thái | Hỏng: GET trả mã 500 |");
    }

    // ---------- Hàm tiện ích ----------

    /** Thư mục cũ chỉ còn đúng file cũ với nội dung cũ, và không có thư mục nào khác mọc ra bên cạnh. */
    private void assertUnchanged(Path runDir, Path old) throws IOException {
        try (Stream<Path> files = Files.list(runDir)) {
            assertThat(files).containsExactly(old);
        }
        assertThat(Files.readString(old)).isEqualTo("du lieu cu\n");
        try (Stream<Path> siblings = Files.list(temp)) {
            assertThat(siblings).containsExactly(runDir);
        }
    }

    /** Một dòng metrics.csv của D127: seed 3, vai_tro_seed nfr03, n 1000, mac_dinh, P_e2e; so_nguoi_tinh = 3 lần đo. */
    private static void assertMetric(String line, String chiSo, double expectedMs) {
        String[] cells = line.split(",", -1);
        assertThat(cells).hasSize(8);
        assertThat(List.of(cells).subList(0, 6)).containsExactly("3", "nfr03", "1000", "mac_dinh", "P_e2e", chiSo);
        assertThat(Double.parseDouble(cells[6])).isCloseTo(expectedMs, within(1e-9));
        assertThat(cells[7]).isEqualTo("3");
    }

    private static void assertPerUser(String line, String userId, double expectedMs) {
        String[] cells = line.split(",", -1);
        assertThat(cells).hasSize(2);
        assertThat(cells[0]).isEqualTo(userId);
        assertThat(Double.parseDouble(cells[1])).isCloseTo(expectedMs, within(1e-9));
    }

    private static List<String> fileNames(Path dir) throws IOException {
        try (Stream<Path> files = Files.list(dir)) {
            return files.map(file -> file.getFileName().toString()).toList();
        }
    }

    private static long[] ms(long... millis) {
        long[] nanos = new long[millis.length];
        for (int i = 0; i < millis.length; i++) {
            nanos[i] = millis[i] * 1_000_000;
        }
        return nanos;
    }

    /** PerfApi giả: chỉ đếm số lần gọi. TC520 đòi số này bằng 0. */
    private static final class CountingApi implements PerfApi {

        int calls;

        @Override
        public String login(String email, String password) {
            calls++;
            return "ve-gia";
        }

        @Override
        public Response matches(String token) {
            calls++;
            return new Response(1_000_000, "{\"needsLearnSkills\":false,\"total\":0}");
        }
    }
}
