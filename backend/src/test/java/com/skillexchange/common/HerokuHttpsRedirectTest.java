package com.skillexchange.common;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.test.context.TestPropertySource;

import com.skillexchange.IntegrationTestBase;

/**
 * Chuyển HTTP sang HTTPS khi chạy trên Heroku (D143, TC644 phần 1).
 * Trên Heroku, Spring Boot thấy biến DYNO và coi nền tảng là HEROKU. Test không đặt được biến môi trường,
 * nên ép nền tảng bằng thuộc tính spring.main.cloud-platform: cùng một cách Spring Boot dùng để quyết định.
 * Router của Heroku giữ chứng chỉ và báo giao thức gốc của trình duyệt bằng header X-Forwarded-Proto.
 */
@TestPropertySource(properties = "spring.main.cloud-platform=heroku")
class HerokuHttpsRedirectTest extends IntegrationTestBase {

    private static final String FORWARDED_PROTO = "X-Forwarded-Proto";

    @Test
    @DisplayName("TC644 (1) trên Heroku: http → 3xx tới https://localhost/login; https → 200 trang; /api/me qua https không vé → 401, không chuyển")
    void tc644_redirectsHttpToHttpsOnHeroku() throws Exception {
        mockMvc.perform(get("/login").header(FORWARDED_PROTO, "http"))
                .andExpect(status().is3xxRedirection())
                .andExpect(header().string(HttpHeaders.LOCATION, "https://localhost/login"));

        mockMvc.perform(get("/login").header(FORWARDED_PROTO, "https").secure(true))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("kiem-thu-index")));

        mockMvc.perform(get("/api/me").header(FORWARDED_PROTO, "https").secure(true))
                .andExpect(status().isUnauthorized())
                .andExpect(header().doesNotExist(HttpHeaders.LOCATION));
    }
}
