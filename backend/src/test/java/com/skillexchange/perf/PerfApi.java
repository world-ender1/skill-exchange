package com.skillexchange.perf;

import java.io.IOException;

/**
 * Hai lời gọi HTTP mà PerfMain cần. Tách thành interface (như Repository tách khỏi Service) để test chạy được
 * PerfMain.run mà không cần mạng (TC520): bản thật là HttpPerfApi, test truyền bản giả đếm số lần gọi.
 */
interface PerfApi {

    /** Lệnh đo của D127. limit=5 vì NFR-03 nói "Top-5"; type không đổi khối lượng việc của backend. */
    String MATCHES_PATH = "/api/matches?type=TWO_WAY&limit=5";

    /** POST /api/auth/login, trả vé (accessToken). Mã khác 200 thì IllegalStateException. */
    String login(String email, String password) throws IOException, InterruptedException;

    /** GET MATCHES_PATH bằng vé token. Mã khác 200 thì IllegalStateException. */
    Response matches(String token) throws IOException, InterruptedException;

    /** nanos: thời gian của riêng lời gọi HTTP; body: JSON nhận về (đã đọc hết). */
    record Response(long nanos, String body) {
    }
}
