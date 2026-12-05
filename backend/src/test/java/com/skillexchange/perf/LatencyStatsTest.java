package com.skillexchange.perf;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.within;

import java.util.Arrays;
import java.util.stream.LongStream;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Trung bình và p95 của công cụ đo NFR-03 end-to-end: TC519 (D127, D61). JUnit thuần.
 * Đầu vào là nano giây, kết quả là ms; số mong đợi là ví dụ tính tay của ca, so bằng dung sai 1e-9 (D36).
 */
class LatencyStatsTest {

    private static final double TOLERANCE = 1e-9;

    @Test
    @DisplayName("TC519 (a) 20 lần đo 1…20 ms xếp lộn xộn: p95 = 19 ms (phần tử thứ ⌈95 × 20 / 100⌉ = 19), trung bình = 21 / 2 ms")
    void tc519_a_twentyShuffledMeasurements() {
        long[] nanos = ms(7, 13, 1, 20, 4, 16, 9, 2, 18, 11, 5, 19, 14, 3, 8, 17, 10, 6, 15, 12);
        long[] original = nanos.clone();
        // Tự kiểm dữ liệu của ca: đúng 20 giá trị 1…20 ms, mỗi giá trị một lần.
        assertThat(sorted(nanos)).containsExactly(ms(LongStream.rangeClosed(1, 20).toArray()));

        assertThat(LatencyStats.p95Ms(nanos)).isCloseTo(19.0, within(TOLERANCE));
        assertThat(LatencyStats.meanMs(nanos)).isCloseTo(21.0 / 2, within(TOLERANCE));
        // Mảng đo giữ nguyên thứ tự: per_user.csv ghi theo thứ tự đo sau khi đã tính p95.
        assertThat(nanos).containsExactly(original);
    }

    @Test
    @DisplayName("TC519 (b) một lần đo 7 ms: p95 = trung bình = 7 ms")
    void tc519_b_singleMeasurement() {
        long[] nanos = ms(7);

        assertThat(LatencyStats.p95Ms(nanos)).isCloseTo(7.0, within(TOLERANCE));
        assertThat(LatencyStats.meanMs(nanos)).isCloseTo(7.0, within(TOLERANCE));
    }

    @Test
    @DisplayName("TC519 (c) 100 lần đo 1…100 ms: p95 = 95 ms")
    void tc519_c_hundredMeasurements() {
        // Ghi từ 100 xuống 1 để hàm phải tự xếp tăng dần.
        long[] nanos = ms(LongStream.iterate(100, value -> value >= 1, value -> value - 1).toArray());
        assertThat(nanos).hasSize(100);

        assertThat(LatencyStats.p95Ms(nanos)).isCloseTo(95.0, within(TOLERANCE));
    }

    @Test
    @DisplayName("TC519 (d) không có lần đo nào: p95 và trung bình đều báo lỗi, không trả 0 hay NaN")
    void tc519_d_noMeasurementIsAnError() {
        assertThatThrownBy(() -> LatencyStats.p95Ms(new long[0])).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> LatencyStats.meanMs(new long[0])).isInstanceOf(IllegalArgumentException.class);
    }

    /** Đổi ms sang nano giây: hàm cần test nhận ns. */
    private static long[] ms(long... millis) {
        return Arrays.stream(millis).map(value -> value * 1_000_000).toArray();
    }

    private static long[] sorted(long[] values) {
        long[] copy = values.clone();
        Arrays.sort(copy);
        return copy;
    }
}
