package com.skillexchange.perf;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import com.skillexchange.evaluation.ResultWriter.GitInfo;
import com.skillexchange.evaluation.ResultWriter.MachineInfo;

/**
 * Công cụ đo NFR-03 end-to-end (kế hoạch tuần 8, bước 5; D127; ca TC521): gọi GET /api/matches?type=TWO_WAY&limit=5
 * trên backend thật cho từng người trong 1.000 sinh viên của PerfSeedWriter, ghi trung bình và p95 (ms).
 *
 * Thứ tự của một lượt (D127):
 * 1. Kiểm thư mục kết quả thuc_nghiem/ket_qua/<ngày>_nfr03_e2e/: đã có thì dừng ngay, chưa đăng nhập ai,
 *    không ghi gì (D72, TC520).
 * 2. Đăng nhập từng người, không tính giờ. Lỗi ở bước này (backend chưa chạy, chưa nạp SQL) là lỗi chuẩn bị:
 *    chưa đo gì nên không ghi gì, sửa rồi chạy lại.
 * 3. Một lượt làm nóng gọi API cho cả 1.000 người, không ghi.
 * 4. Đo K = 1000 lượt, mỗi người một lần theo mã 1..1000, bằng System.nanoTime() quanh HttpClient.send; đơn luồng.
 * 5. Ghi README.md, metrics.csv, per_user.csv, log.txt (PerfResultWriter).
 * Lời gọi trả mã khác 200 ở bước 3–4 thì dừng: lượt đo hỏng vẫn có thư mục, README.md ghi lý do, kèm log.txt (D72).
 *
 * Cách chạy TC521, PowerShell, bắt đầu ở C:\DACN. Mật khẩu đăng nhập là hằng PerfSeedWriter.PASSWORD (dữ liệu đo,
 * không phải bí mật), không đọc từ biến môi trường hay .env. Biến môi trường duy nhất cần đặt là POSTGRES_DB của backend.
 * <pre>
 * # 1. Tạo DB đo, một lần (như skillexchange_test của D39).
 * docker compose up -d
 * docker exec dacn-db-1 createdb -U skillexchange skillexchange_perf
 *
 * # 2. Cửa sổ PowerShell thứ nhất: tắt backend dev nếu đang chạy (cổng 8080), rồi chạy backend trên DB đo.
 * #    Biến môi trường được ưu tiên hơn .env (D127). Flyway tạo bảng và nạp 26 kỹ năng (V2), AdminInitializer tạo admin.
 * #    Để backend chạy suốt bước 3–5.
 * cd backend
 * $env:POSTGRES_DB = 'skillexchange_perf'
 * .\mvnw.cmd spring-boot:run
 *
 * # 3. Cửa sổ PowerShell thứ hai, từ C:\DACN: dịch code test, lấy classpath, sinh file SQL vào backend/target/perf/.
 * cd backend
 * .\mvnw.cmd -q test-compile
 * New-Item -ItemType Directory -Force target/perf | Out-Null
 * .\mvnw.cmd -q dependency:build-classpath "-Dmdep.outputFile=target/perf/classpath.txt"
 * $cp = "target/test-classes;target/classes;" + (Get-Content target/perf/classpath.txt -Raw).Trim()
 * java -cp $cp com.skillexchange.perf.PerfSeedWriter --out target/perf/perf_seed.sql
 *
 * # 4. Nạp file SQL (cửa sổ thứ hai, vẫn ở backend/). Chép file vào container rồi cho psql đọc, để chữ tiếng Việt
 * #    không bị PowerShell đổi mã khi đi qua đường ống. Cả file là một giao dịch; ON_ERROR_STOP: lỗi thì dừng, không nạp dở.
 * docker cp target/perf/perf_seed.sql dacn-db-1:/tmp/perf_seed.sql
 * docker exec dacn-db-1 psql -U skillexchange -d skillexchange_perf -v ON_ERROR_STOP=1 -q -f /tmp/perf_seed.sql
 * docker exec dacn-db-1 psql -U skillexchange -d skillexchange_perf -c "SELECT role, status, count(*) FROM users GROUP BY role, status"
 * #    Mong đợi: STUDENT | ACTIVE | 1000, cộng một dòng ADMIN của AdminInitializer.
 *
 * # 5. Đo (cửa sổ thứ hai, vẫn ở backend/; backend ở cửa sổ thứ nhất đang chạy).
 * #    Backend không ở cổng 8080 thì thêm --url http://localhost:<cổng>.
 * java -cp $cp com.skillexchange.perf.PerfMain
 *
 * # Xong: Ctrl+C backend ở cửa sổ thứ nhất rồi đóng cửa sổ đó (bỏ luôn $env:POSTGRES_DB); chạy lại backend dev nếu cần.
 * </pre>
 * Thời gian: phần đăng nhập là 1.000 lần so BCrypt (AuthService ghi chừng 0,1 giây một lần), khoảng 1–2 phút;
 * phần làm nóng và đo là 2.000 lời gọi, mỗi lời gọi đọc lại toàn bộ hồ sơ từ DB rồi chạy lõi matching.
 */
public final class PerfMain {

    static final String DEFAULT_URL = "http://localhost:8080";

    /** Lệnh ghi vào README.md; $cp dựng như bước 3 ở trên. */
    private static final String COMMAND = "java -cp $cp com.skillexchange.perf.PerfMain";
    private static final String USAGE = "Cách dùng: PerfMain [--url <địa chỉ backend>], mặc định " + DEFAULT_URL;
    private static final String UNKNOWN_POSTGRES = "không rõ (không chạy được docker compose exec -T db postgres --version)";

    /** Ngưỡng của NFR-03: p95 không quá 2 giây. */
    private static final double NFR03_P95_LIMIT_MS = 2000;

    /** In tiến độ đăng nhập sau mỗi chừng này người. */
    private static final int PROGRESS_EVERY = 100;

    /** Hai trường ở gốc của MatchListResponse (TK 4.5). Tên trường của từng ứng viên không trùng hai tên này. */
    private static final Pattern NEEDS_LEARN_SKILLS = Pattern.compile("\"needsLearnSkills\"\\s*:\\s*true");
    private static final Pattern TOTAL = Pattern.compile("\"total\"\\s*:\\s*(\\d+)");

    /** Thông tin cho README.md. main đọc từ máy thật; test truyền giá trị giả để không phụ thuộc môi trường. */
    record RunInfo(String command, String baseUrl, GitInfo git, MachineInfo machine, String postgres) {
    }

    private PerfMain() {
    }

    public static void main(String[] args) {
        Path backendDir = Path.of("").toAbsolutePath();
        // Thư mục kết quả và "git status -- ." đều tính từ backend/, như EvaluationMain (D71).
        if (!Files.isRegularFile(backendDir.resolve("pom.xml"))) {
            System.out.println("Hãy chạy từ thư mục backend/; đang ở " + backendDir);
            System.exit(1);
            return;
        }
        String baseUrl;
        try {
            baseUrl = parseUrl(args);
        } catch (IllegalArgumentException e) {
            System.out.println("Lỗi tham số: " + e.getMessage());
            System.out.println(USAGE);
            System.exit(1);
            return;
        }

        Path repoDir = backendDir.getParent();
        Path ketQuaRoot = repoDir.resolve("thuc_nghiem").resolve("ket_qua");
        String command = args.length == 0 ? COMMAND : COMMAND + " " + String.join(" ", args);
        RunInfo info = new RunInfo(command, baseUrl, GitInfo.read(backendDir), MachineInfo.current(),
                postgresVersion(repoDir));
        int exit = run(info, ketQuaRoot, LocalDate.now(), new HttpPerfApi(URI.create(baseUrl)), System.out::println);
        System.exit(exit);
    }

    /** Không tham số: DEFAULT_URL. Chỉ nhận thêm "--url <địa chỉ http(s)>". Sai thì IllegalArgumentException. */
    static String parseUrl(String[] args) {
        if (args.length == 0) {
            return DEFAULT_URL;
        }
        if (args.length != 2 || !args[0].equals("--url")) {
            throw new IllegalArgumentException("chỉ nhận một tham số --url <địa chỉ>");
        }
        String url = args[1];
        if (!url.startsWith("http://") && !url.startsWith("https://")) {
            throw new IllegalArgumentException("--url phải bắt đầu bằng http:// hoặc https://: " + url);
        }
        URI.create(url); // sai cú pháp thì IllegalArgumentException
        return url;
    }

    /**
     * Toàn bộ lượt đo, trả mã thoát (0 xong, 1 lỗi). Nhận thư mục gốc, ngày, API từ ngoài để test chạy được
     * trong thư mục tạm, không cần mạng (TC520).
     */
    static int run(RunInfo info, Path ketQuaRoot, LocalDate today, PerfApi api, Consumer<String> console) {
        Path runDir = PerfResultWriter.runDir(ketQuaRoot, today);
        // 1. Kiểm trước mọi việc khác: lượt đo của ngày này đã có thì dừng, chưa đăng nhập ai, không ghi gì (D72, TC520).
        if (Files.exists(runDir)) {
            console.accept("Dừng: thư mục kết quả đã tồn tại, không ghi đè: " + runDir + " (D72)");
            return 1;
        }

        ZonedDateTime startedAt = ZonedDateTime.now().truncatedTo(ChronoUnit.SECONDS);
        long startNanos = System.nanoTime();
        RunLog log = new RunLog(console);
        log.add("Bắt đầu đo NFR-03 end-to-end: GET " + PerfApi.MATCHES_PATH + " trên " + info.baseUrl() + ", "
                + PerfSeedWriter.N + " người (seed " + PerfSeedWriter.SEED + ", nhiễu " + PerfSeedWriter.NOISE.ten() + ")");

        // 2. Đăng nhập. Chưa đo gì nên lỗi ở đây không để lại thư mục.
        List<String> tokens;
        try {
            tokens = loginAll(api, log);
        } catch (IOException | RuntimeException e) {
            console.accept("Lỗi khi đăng nhập, chưa đo nên không ghi gì: " + describe(e));
            return 1;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            console.accept("Bị ngắt khi đăng nhập, chưa đo nên không ghi gì");
            return 1;
        }

        // 3–4. Làm nóng rồi đo. Lỗi ở đây là lượt đo hỏng: vẫn ghi thư mục kèm lý do (D72).
        long[] nanos;
        try {
            warmUp(api, tokens, log);
            nanos = measure(api, tokens, log);
        } catch (IOException | RuntimeException e) {
            return fail(runDir, info, startedAt, startNanos, describe(e), log, console);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return fail(runDir, info, startedAt, startNanos, "bị ngắt giữa chừng", log, console);
        }

        double meanMs = LatencyStats.meanMs(nanos);
        double p95Ms = LatencyStats.p95Ms(nanos);
        log.add(String.format(Locale.ROOT, "Kết quả: trung bình %.3f ms, p95 %.3f ms (K = %d)", meanMs, p95Ms, nanos.length));
        log.add(String.format(Locale.ROOT, "p95 không quá %.0f ms (ngưỡng NFR-03): %s",
                NFR03_P95_LIMIT_MS, p95Ms <= NFR03_P95_LIMIT_MS ? "có" : "không"));

        // 5. Ghi kết quả.
        try {
            PerfResultWriter.writeSuccess(runDir, report(info, startedAt, startNanos), nanos, log.lines());
        } catch (IllegalStateException | UncheckedIOException e) {
            console.accept("Lỗi khi ghi kết quả: " + e.getMessage());
            return 1;
        }
        console.accept("Đã ghi kết quả vào " + runDir);
        return 0;
    }

    // ---------- Các bước của lượt đo ----------

    /** Đăng nhập người mã 1..N theo thứ tự; tokens.get(k) là vé của người mã k + 1. Không tính giờ (D127). */
    private static List<String> loginAll(PerfApi api, RunLog log) throws IOException, InterruptedException {
        List<String> tokens = new ArrayList<>();
        for (int id = 1; id <= PerfSeedWriter.N; id++) {
            tokens.add(api.login(PerfSeedWriter.emailOf(id), PerfSeedWriter.PASSWORD));
            if (id % PROGRESS_EVERY == 0) {
                log.add("Đã đăng nhập " + id + "/" + PerfSeedWriter.N + " người");
            }
        }
        return tokens;
    }

    /**
     * Một lượt làm nóng cho mọi người, không ghi thời gian (D127): JIT của backend, pool kết nối DB, kết nối HTTP.
     * Tiện kiểm dữ liệu đã nạp: mọi người giả lập đều có 1–3 kỹ năng muốn học, nên needsLearnSkills = true nghĩa là
     * file SQL chưa nạp đủ, đo tiếp chỉ đo nhánh trả về sớm. Tổng total ghi vào log làm dấu vết của dữ liệu đã dùng.
     */
    private static void warmUp(PerfApi api, List<String> tokens, RunLog log) throws IOException, InterruptedException {
        long totalCandidates = 0;
        for (int k = 0; k < tokens.size(); k++) {
            String body = callMatches(api, tokens, k).body();
            if (NEEDS_LEARN_SKILLS.matcher(body).find()) {
                throw new IllegalStateException(PerfSeedWriter.emailOf(k + 1)
                        + ": needsLearnSkills = true, dữ liệu đo chưa nạp đủ");
            }
            totalCandidates += totalOf(body);
        }
        log.add("Xong lượt làm nóng: " + tokens.size() + " lời gọi, tổng total (số ứng viên hai chiều) = " + totalCandidates);
    }

    /**
     * Đo K = N lượt, mỗi người một lần theo mã 1..N, đơn luồng: lời gọi sau chờ lời gọi trước xong (D127).
     * nanos[k] là thời gian của người mã k + 1. Thời gian do HttpPerfApi đo quanh riêng HttpClient.send.
     */
    private static long[] measure(PerfApi api, List<String> tokens, RunLog log) throws IOException, InterruptedException {
        long[] nanos = new long[tokens.size()];
        for (int k = 0; k < tokens.size(); k++) {
            nanos[k] = callMatches(api, tokens, k).nanos();
        }
        log.add("Xong lượt đo: " + nanos.length + " lời gọi, mọi lời gọi trả 200");
        return nanos;
    }

    /** Gọi API cho người mã k + 1. Mã khác 200 thì thêm email vào thông báo, để biết lỗi ở người nào. */
    private static PerfApi.Response callMatches(PerfApi api, List<String> tokens, int k)
            throws IOException, InterruptedException {
        try {
            return api.matches(tokens.get(k));
        } catch (IllegalStateException e) {
            throw new IllegalStateException(PerfSeedWriter.emailOf(k + 1) + ": " + e.getMessage(), e);
        }
    }

    /** Lượt đo hỏng ở bước 3–4: ghi thư mục với README.md nêu lý do và log.txt (D72). Luôn trả 1. */
    private static int fail(Path runDir, RunInfo info, ZonedDateTime startedAt, long startNanos, String reason,
            RunLog log, Consumer<String> console) {
        log.add("Hỏng: " + reason);
        try {
            PerfResultWriter.writeFailure(runDir, report(info, startedAt, startNanos), reason, log.lines());
            console.accept("Lượt đo hỏng, đã ghi lý do vào " + runDir.resolve("README.md"));
        } catch (IllegalStateException | UncheckedIOException e) {
            console.accept("Lỗi khi ghi kết quả: " + e.getMessage());
        }
        return 1;
    }

    // ---------- Tiện ích ----------

    private static PerfResultWriter.Report report(RunInfo info, ZonedDateTime startedAt, long startNanos) {
        return new PerfResultWriter.Report(info, startedAt, (System.nanoTime() - startNanos) / 1e9);
    }

    private static long totalOf(String body) {
        Matcher matcher = TOTAL.matcher(body);
        if (!matcher.find()) {
            throw new IllegalStateException("response của /api/matches không có trường total");
        }
        return Long.parseLong(matcher.group(1));
    }

    /** Tên lỗi kèm thông báo; nhiều lỗi kết nối (ConnectException) không có thông báo nên cần tên lớp. */
    private static String describe(Exception e) {
        String message = e.getMessage();
        String name = e.getClass().getSimpleName();
        return message == null || message.isBlank() ? name : name + ": " + message;
    }

    /**
     * Phiên bản PostgreSQL của container db cho README.md (D127), đọc bằng docker compose từ thư mục gốc repo,
     * như GitInfo.read gọi git. Không đọc được thì ghi "không rõ", không dừng lượt đo.
     */
    static String postgresVersion(Path repoDir) {
        try {
            Process process = new ProcessBuilder("docker", "compose", "exec", "-T", "db", "postgres", "--version")
                    .directory(repoDir.toFile())
                    .redirectError(ProcessBuilder.Redirect.DISCARD)
                    .start();
            // Đọc hết đầu ra trước khi waitFor, như GitInfo: đầu ra không được đọc có thể làm tiến trình con treo.
            String output = new String(process.getInputStream().readAllBytes(), StandardCharsets.UTF_8).strip();
            return process.waitFor() == 0 && !output.isEmpty() ? output : UNKNOWN_POSTGRES;
        } catch (IOException e) {
            return UNKNOWN_POSTGRES; // không tìm thấy lệnh docker
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return UNKNOWN_POSTGRES;
        }
    }

    /** Log của lượt đo: in ra màn hình ngay, giữ trong bộ nhớ để ghi log.txt khi xong hoặc khi hỏng. */
    private static final class RunLog {

        private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm:ss");

        private final List<String> lines = new ArrayList<>();
        private final Consumer<String> console;

        RunLog(Consumer<String> console) {
            this.console = console;
        }

        void add(String message) {
            String line = LocalTime.now().format(TIME) + " " + message;
            lines.add(line);
            console.accept(line);
        }

        List<String> lines() {
            return List.copyOf(lines);
        }
    }
}
