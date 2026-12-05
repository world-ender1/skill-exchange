package com.skillexchange.perf;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Bản thật của PerfApi: gọi backend đang chạy bằng java.net.http.HttpClient (D127).
 *
 * Một HttpClient cho cả lượt đo: các lời gọi nối tiếp nhau (đơn luồng) dùng lại một kết nối keep-alive,
 * như trình duyệt của một người dùng.
 */
final class HttpPerfApi implements PerfApi {

    /** Chờ tối đa cho một lời gọi; quá thì HttpTimeoutException và lượt đo dừng. Ngưỡng NFR-03 chỉ là 2 giây. */
    private static final Duration REQUEST_TIMEOUT = Duration.ofSeconds(60);
    private static final Duration CONNECT_TIMEOUT = Duration.ofSeconds(10);

    /** Body của đăng nhập: {"accessToken":"..."} (D29). Vé JWT không có dấu ngoặc kép. */
    private static final Pattern ACCESS_TOKEN = Pattern.compile("\"accessToken\"\\s*:\\s*\"([^\"]+)\"");

    /** Phần body đưa vào thông báo lỗi, đủ để đọc Problem Details mà không in cả trang. */
    private static final int BODY_EXCERPT = 300;

    private final URI baseUrl;
    private final HttpClient client;

    HttpPerfApi(URI baseUrl) {
        this.baseUrl = baseUrl;
        this.client = HttpClient.newBuilder()
                // Ghi rõ HTTP/1.1: backend chạy HTTP thường (không TLS). Để mặc định HTTP/2 thì HttpClient gắn thêm
                // header xin nâng cấp giao thức (h2c) vào request; ghi rõ để mọi lời gọi đi cùng một kiểu.
                .version(HttpClient.Version.HTTP_1_1)
                .connectTimeout(CONNECT_TIMEOUT)
                .build();
    }

    @Override
    public String login(String email, String password) throws IOException, InterruptedException {
        // Ghép JSON bằng tay: email và mật khẩu là hằng của PerfSeedWriter, không có dấu ngoặc kép hay "\".
        String json = "{\"email\":\"" + email + "\",\"password\":\"" + password + "\"}";
        HttpRequest request = HttpRequest.newBuilder(baseUrl.resolve("/api/auth/login"))
                .timeout(REQUEST_TIMEOUT)
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        requireOk("POST /api/auth/login (" + email + ")", response);

        Matcher matcher = ACCESS_TOKEN.matcher(response.body());
        if (!matcher.find()) {
            throw new IllegalStateException("Đăng nhập " + email + " trả 200 nhưng body không có accessToken");
        }
        return matcher.group(1);
    }

    @Override
    public Response matches(String token) throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder(baseUrl.resolve(MATCHES_PATH))
                .timeout(REQUEST_TIMEOUT)
                .header("Authorization", "Bearer " + token)
                .GET()
                .build();
        // Chỉ bao quanh send (D127): dựng request trước, kiểm mã sau, không tính vào thời gian đo.
        // BodyHandlers.ofString() đọc hết body rồi send mới trả về, nên thời gian gồm cả lúc nhận JSON.
        long start = System.nanoTime();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        long nanos = System.nanoTime() - start;
        requireOk("GET " + MATCHES_PATH, response);
        return new Response(nanos, response.body());
    }

    /** D127: lời gọi trả mã khác 200 thì dừng, kèm mã và đầu body để biết lý do. */
    private static void requireOk(String call, HttpResponse<String> response) {
        if (response.statusCode() != 200) {
            String body = response.body();
            String excerpt = body.length() > BODY_EXCERPT ? body.substring(0, BODY_EXCERPT) + "..." : body;
            throw new IllegalStateException(call + " trả mã " + response.statusCode() + " (cần 200): " + excerpt);
        }
    }
}
