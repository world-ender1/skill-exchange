package com.skillexchange.perf;

import java.util.Arrays;

/**
 * Trung bình và p95 của các lần đo NFR-03 end-to-end (D127): nhận nano giây, trả ms.
 *
 * Chép đúng định nghĩa của ExperimentRunner.meanMs và p95Ms (D61). Hai hàm đó chỉ mở ở mức package evaluation,
 * nên viết lại ở đây thay vì sửa module evaluation (D71, D117). LatencyStatsTest so với ví dụ tính tay (TC519).
 */
final class LatencyStats {

    private LatencyStats() {
    }

    /** Trung bình, ms. Cộng long (nano giây) nên không sai số làm tròn trong lúc cộng. Không có lần đo nào thì báo lỗi. */
    static double meanMs(long[] nanos) {
        requireMeasurements(nanos);
        long total = 0;
        for (long value : nanos) {
            total += value;
        }
        return total / (double) nanos.length / 1e6;
    }

    /**
     * p95 theo thứ hạng gần nhất: phần tử thứ ⌈95n/100⌉ (đếm từ 1) sau khi xếp tăng dần (D61), ms.
     * Xếp trên bản chép, mảng của người gọi giữ nguyên thứ tự đo (per_user.csv ghi theo thứ tự này).
     */
    static double p95Ms(long[] nanos) {
        requireMeasurements(nanos);
        long[] sorted = nanos.clone();
        Arrays.sort(sorted);
        // ⌈95n/100⌉ tính bằng số nguyên: (95n + 99) / 100, không qua số thực nên không lệch vì làm tròn.
        int position = (95 * sorted.length + 99) / 100;
        return sorted[position - 1] / 1e6;
    }

    /** Không có lần đo thì không có trung bình hay p95: báo lỗi thay vì trả 0 hay NaN (TC519d). */
    private static void requireMeasurements(long[] nanos) {
        if (nanos.length == 0) {
            throw new IllegalArgumentException("Không có lần đo nào");
        }
    }
}
