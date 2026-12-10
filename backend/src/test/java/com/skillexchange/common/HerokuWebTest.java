package com.skillexchange.common;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.skillexchange.IntegrationTestBase;
import com.skillexchange.TestAccounts;
import com.skillexchange.user.UserRepository;

/**
 * Spring Boot trả trang React trên Heroku (D143), cấu hình thường (máy dev, test, bản prod trên laptop).
 * Hai file giả trong src/test/resources/spa/ đứng thay trang React đã build:
 * index.html có chữ "kiem-thu-index", assets/kiem-thu.js có chữ "kiem-thu-js".
 * Phần chuyển sang HTTPS khi chạy trên Heroku: HerokuHttpsRedirectTest.
 */
class HerokuWebTest extends IntegrationTestBase {

    private static final String INDEX_MARK = "kiem-thu-index";
    private static final String STUDENT = "sv@student.example.edu.vn";

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private TestAccounts accounts;

    @BeforeEach
    void setUpAccounts() {
        accounts = new TestAccounts(mockMvc, jdbcTemplate, userRepository, passwordEncoder);
    }

    @Test
    @DisplayName("TC641 không vé: GET / trả index.html; GET /assets/kiem-thu.js trả đúng file đó")
    void tc641_staticFilesServedWithoutToken() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString(INDEX_MARK)));

        mockMvc.perform(get("/assets/kiem-thu.js"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("kiem-thu-js")))
                .andExpect(content().string(not(containsString(INDEX_MARK))));
    }

    @Test
    @DisplayName("TC642 không vé: đường dẫn của React Router (/sessions/1, /matches, /admin/skills, /verify-email?token=abc) trả index.html")
    void tc642_clientRoutesFallBackToIndex() throws Exception {
        for (String path : new String[] {"/sessions/1", "/matches", "/admin/skills", "/verify-email?token=abc"}) {
            mockMvc.perform(get(path))
                    .andExpect(status().isOk())
                    .andExpect(content().string(containsString(INDEX_MARK)));
        }
    }

    @Test
    @DisplayName("TC643 /api/khong-co: không vé 401, có vé 404 Problem Details (không phải index.html); /api/me không vé 401")
    void tc643_unknownApiPathIsNotIndex() throws Exception {
        mockMvc.perform(get("/api/khong-co"))
                .andExpect(status().isUnauthorized())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON));

        accounts.activeStudent(STUDENT, "Sinh viên");
        String token = accounts.login(STUDENT);
        mockMvc.perform(get("/api/khong-co").header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(content().string(not(containsString(INDEX_MARK))));

        mockMvc.perform(get("/api/me"))
                .andExpect(status().isUnauthorized())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON));
    }

    @Test
    @DisplayName("TC644 (2) cấu hình thường (máy dev, laptop): X-Forwarded-Proto: http không bị chuyển sang https")
    void tc644_noRedirectOutsideHeroku() throws Exception {
        mockMvc.perform(get("/login").header("X-Forwarded-Proto", "http"))
                .andExpect(status().isOk())
                .andExpect(header().doesNotExist(HttpHeaders.LOCATION))
                .andExpect(content().string(containsString(INDEX_MARK)));
    }
}
