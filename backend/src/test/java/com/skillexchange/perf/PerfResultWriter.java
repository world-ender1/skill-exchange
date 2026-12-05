package com.skillexchange.perf;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

import com.skillexchange.evaluation.ResultWriter;

/**
 * Ghi thư mục kết quả của một lượt đo NFR-03 end-to-end: thuc_nghiem/ket_qua/<ngày>_nfr03_e2e/ gồm README.md,
 * metrics.csv, per_user.csv, log.txt (D127; D72; docs/To_chuc_ket_qua.md §3.2).
 *
 * Khác ResultWriter của tuần 5 (tạo thư mục trước rồi ghi dần): lượt đo giữ mọi số trong bộ nhớ, chỉ tạo thư mục khi
 * đã đo xong hoặc đã hỏng. Nhờ vậy dừng ngang bằng Ctrl+C không để lại thư mục dở. Lượt đo hỏng vẫn có thư mục,
 * README.md ghi lý do, kèm log.txt (D72; To_chuc_ket_qua.md §3.2).
 *
 * Thư mục đã có thì từ chối, không tạo hay sửa file nào (TC520). Đường dẫn gốc là tham số, để test ghi vào thư mục tạm.
 */
final class PerfResultWriter {

    /** Phần tên lượt đo trong tên thư mục <yyyy-MM-dd>_nfr03_e2e (D127). */
    static final String TEN = "nfr03_e2e";

    /** Giá trị cột của metrics.csv cho lượt đo này (D127). */
    private static final String VAI_TRO_SEED = "nfr03";
    private static final String PHUONG_AN = "P_e2e";

    /** metrics.csv cùng cột với tuần 5 (D72); per_user.csv có cột riêng của D127. */
    private static final String METRICS_HEADER = "seed,vai_tro_seed,n,muc_nhieu,phuong_an,chi_so,gia_tri,so_nguoi_tinh";
    private static final String PER_USER_HEADER = "user_id,latency_ms";

    /** README.md cần biết: lệnh và máy (RunInfo), giờ bắt đầu, thời gian chạy tính bằng giây. */
    record Report(PerfMain.RunInfo info, ZonedDateTime startedAt, double seconds) {
    }

    private PerfResultWriter() {
    }

    /** Thư mục của lượt đo ngày date: <ketQuaRoot>/<yyyy-MM-dd>_nfr03_e2e. */
    static Path runDir(Path ketQuaRoot, LocalDate date) {
        return ketQuaRoot.resolve(date + "_" + TEN);
    }

    /**
     * Lượt đo xong: ghi đủ bốn file. nanos[k] là thời gian (ns) của người mã k + 1, theo thứ tự đo.
     * Thư mục đã có thì IllegalStateException, không ghi gì.
     */
    static void writeSuccess(Path runDir, Report report, long[] nanos, List<String> logLines) {
        // Dựng nội dung trước khi tạo thư mục: dựng lỗi (ví dụ không có lần đo nào) thì không để lại thư mục rỗng.
        String metrics = metricsCsv(nanos);
        String perUser = perUserCsv(nanos);
        String log = logText(logLines);
        String readme = readme(report, null);

        createRunDir(runDir);
        writeFile(runDir, "metrics.csv", metrics);
        writeFile(runDir, "per_user.csv", perUser);
        writeFile(runDir, "log.txt", log);
        // README.md ghi sau cùng: thiếu README.md là dấu hiệu lượt ghi dở (D72).
        writeFile(runDir, "README.md", readme);
    }

    /** Lượt đo hỏng: vẫn giữ thư mục, README.md ghi lý do, kèm log.txt tới chỗ hỏng (D72). Không có CSV. */
    static void writeFailure(Path runDir, Report report, String reason, List<String> logLines) {
        String log = logText(logLines);
        String readme = readme(report, reason);

        createRunDir(runDir);
        writeFile(runDir, "log.txt", log);
        writeFile(runDir, "README.md", readme);
    }

    // ---------- Thư mục và file ----------

    private static void createRunDir(Path runDir) {
        try {
            Path parent = runDir.toAbsolutePath().getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            // createDirectory (không phải createDirectories) báo lỗi khi thư mục đã có, và kiểm + tạo là một thao tác
            // của hệ điều hành (như ResultWriter.create của tuần 5): không ghi đè được lượt đo cũ.
            Files.createDirectory(runDir);
        } catch (FileAlreadyExistsException e) {
            throw new IllegalStateException("Thư mục kết quả đã tồn tại, không ghi đè: " + runDir + " (D72)");
        } catch (IOException e) {
            throw new UncheckedIOException("Không tạo được thư mục kết quả " + runDir, e);
        }
    }

    private static void writeFile(Path runDir, String name, String content) {
        try {
            // CREATE_NEW: thêm một lớp an toàn, file đã có thì lỗi chứ không ghi đè.
            Files.writeString(runDir.resolve(name), content, StandardCharsets.UTF_8, StandardOpenOption.CREATE_NEW);
        } catch (IOException e) {
            throw new UncheckedIOException("Không ghi được " + runDir.resolve(name), e);
        }
    }

    // ---------- Nội dung từng file ----------

    /** Hai dòng latency_tb_ms, latency_p95_ms; so_nguoi_tinh là số lần đo K. Số thực ghi như tuần 5 (ResultWriter.number). */
    private static String metricsCsv(long[] nanos) {
        StringBuilder csv = new StringBuilder();
        csv.append(METRICS_HEADER).append('\n');
        csv.append(metricRow("latency_tb_ms", LatencyStats.meanMs(nanos), nanos.length));
        csv.append(metricRow("latency_p95_ms", LatencyStats.p95Ms(nanos), nanos.length));
        return csv.toString();
    }

    private static String metricRow(String chiSo, double giaTri, int soNguoiTinh) {
        return String.join(",",
                String.valueOf(PerfSeedWriter.SEED),
                VAI_TRO_SEED,
                String.valueOf(PerfSeedWriter.N),
                PerfSeedWriter.NOISE.ten(),
                PHUONG_AN,
                chiSo,
                ResultWriter.number(giaTri),
                String.valueOf(soNguoiTinh)) + "\n";
    }

    /** Mỗi lần đo một dòng, theo thứ tự đo. user_id là mã người giả lập (email perf0001@...), không phải users.id. */
    private static String perUserCsv(long[] nanos) {
        StringBuilder csv = new StringBuilder();
        csv.append(PER_USER_HEADER).append('\n');
        for (int k = 0; k < nanos.length; k++) {
            csv.append(k + 1).append(',').append(ResultWriter.number(nanos[k] / 1e6)).append('\n');
        }
        return csv.toString();
    }

    private static String logText(List<String> logLines) {
        StringBuilder text = new StringBuilder();
        for (String line : logLines) {
            text.append(line).append('\n'); // luôn "\n", không theo hệ điều hành
        }
        return text.toString();
    }

    /** failure null = đo xong. */
    private static String readme(Report report, String failure) {
        PerfMain.RunInfo info = report.info();
        StringBuilder md = new StringBuilder();
        md.append("# Lượt đo NFR-03 end-to-end (D127)\n\n");
        md.append("| Mục | Giá trị |\n| --- | --- |\n");
        row(md, "Trạng thái", failure == null ? "Xong" : "Hỏng: " + failure);
        row(md, "Lệnh", "`" + info.command() + "` (dựng `$cp` và các bước trước: Javadoc của `PerfMain`)");
        row(md, "Lệnh đo", "`GET " + PerfApi.MATCHES_PATH + "` trên " + info.baseUrl());
        row(md, "Cách đo", "đăng nhập từng người (không tính giờ); một lượt làm nóng cho mọi người (không ghi); "
                + "K = " + PerfSeedWriter.N + " lượt, mỗi người một lần, đơn luồng, `System.nanoTime()` quanh `HttpClient.send`");
        row(md, "Dữ liệu", "DB `skillexchange_perf` nạp bằng `PerfSeedWriter`: `SyntheticDataGenerator.generate("
                + PerfSeedWriter.N + ", " + PerfSeedWriter.SEED + ", " + PerfSeedWriter.NOISE.ten()
                + ")`, giá trị tự khai, không có phiên hay đánh giá");
        row(md, "Seed", String.valueOf(PerfSeedWriter.SEED));
        row(md, "Commit", info.git().commit());
        row(md, "Thay đổi chưa commit trong `backend/`",
                !info.git().known() ? "không rõ" : info.git().dirty() ? "có" : "không");
        row(md, "CPU", info.machine().cpu());
        row(md, "RAM", info.machine().ramBytes() > 0
                ? String.format(Locale.ROOT, "%.1f GB", info.machine().ramBytes() / (1024.0 * 1024 * 1024))
                : "không rõ");
        row(md, "Java", info.machine().java() + " (JVM chạy PerfMain)");
        row(md, "PostgreSQL", info.postgres());
        row(md, "Bắt đầu", report.startedAt().format(DateTimeFormatter.ISO_OFFSET_DATE_TIME));
        row(md, "Thời gian chạy", String.format(Locale.ROOT, "%.1f giây (gồm cả đăng nhập)", report.seconds()));

        md.append("\n## File\n\n");
        if (failure == null) {
            md.append("- `metrics.csv`: trung bình và p95 (ms) của K lần đo, cùng cột với tuần 5 (D72); `vai_tro_seed` = `")
                    .append(VAI_TRO_SEED).append("`, `phuong_an` = `").append(PHUONG_AN).append("`.\n");
            md.append("- `per_user.csv`: thời gian một lời gọi của từng người (ms), theo thứ tự đo. `user_id` là mã người")
                    .append(" giả lập 1..").append(PerfSeedWriter.N).append(" (email `perf0001@...`), không phải `users.id` trong DB.\n");
        } else {
            md.append("Lượt đo hỏng nên không có `metrics.csv` và `per_user.csv` (D72).\n\n");
        }
        md.append("- `log.txt`: log lượt đo, có giờ.\n");

        md.append("\n## Ghi chú\n\n");
        md.append("Đo end-to-end: gồm HTTP, Spring Security, đọc DB và lõi matching; backend và PostgreSQL cùng chạy trên")
                .append(" máy đo. Đặt cạnh số đo trong bộ nhớ của cùng dữ liệu (D61, `docs/ket_qua.md` bảng 7): phần chênh")
                .append(" là chi phí của HTTP, Spring và DB. Đạt NFR-03 khi p95 không quá 2 giây.\n");
        return md.toString();
    }

    /** Một dòng bảng Markdown; "|" trong giá trị (ví dụ lý do hỏng) làm vỡ bảng nên đổi thành "/". */
    private static void row(StringBuilder md, String label, String value) {
        String safe = value.replace('|', '/').replace('\n', ' ').replace('\r', ' ');
        md.append("| ").append(label).append(" | ").append(safe).append(" |\n");
    }
}
