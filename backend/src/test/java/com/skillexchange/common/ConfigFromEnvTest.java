package com.skillexchange.common;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.context.properties.bind.Binder;
import org.springframework.boot.env.YamlPropertySourceLoader;
import org.springframework.core.env.PropertySource;
import org.springframework.core.io.ClassPathResource;
import org.springframework.mock.env.MockEnvironment;

import com.skillexchange.auth.EmailDomainProperties;

/**
 * D121 (quyết định tuần 8): application.yml đọc thêm biến môi trường cho bản prod. Mọi biến mới có giá trị mặc định
 * giữ đúng hành vi của máy dev, nên máy dev và test không phải đặt thêm gì.
 *
 * Không khởi động Spring: nạp đúng file application.yml của src/main vào một Environment giả rồi đọc giá trị, như
 * Spring làm lúc khởi động. MockEnvironment không chứa biến môi trường thật của máy, nên kết quả không phụ thuộc máy
 * chạy test. TC522 (toàn bộ test vẫn xanh) chỉ chứng minh chiều "không đặt biến"; test này kiểm cả chiều "có đặt biến",
 * là chiều chỉ lộ lỗi trên máy chủ.
 */
class ConfigFromEnvTest {

    @Test
    @DisplayName("D121 Không đặt biến mới: DB ở localhost, SMTP không xác thực, không STARTTLS, người gửi và đuôi email như trước tuần 8")
    void d121_defaultsKeepDevBehaviour() throws IOException {
        MockEnvironment env = environment(Map.of());

        assertThat(env.getProperty("spring.datasource.url"))
                .isEqualTo("jdbc:postgresql://localhost:5432/skillexchange");
        assertThat(env.getProperty("spring.mail.properties.mail.smtp.auth")).isEqualTo("false");
        assertThat(env.getProperty("spring.mail.properties.mail.smtp.starttls.enable")).isEqualTo("false");
        assertThat(env.getProperty("app.mail.from")).isEqualTo("no-reply@skillexchange.local");
        assertThat(emailDomains(env).allowedEmailDomains()).containsExactly("student.example.edu.vn");
    }

    @Test
    @DisplayName("D121 Đặt biến cho máy chủ: DB ở host db, SMTP có xác thực và STARTTLS, người gửi riêng, nhiều đuôi email cách nhau bởi dấu phẩy")
    void d121_serverVariablesOverrideDefaults() throws IOException {
        MockEnvironment env = environment(Map.of(
                "POSTGRES_HOST", "db",
                "MAIL_SMTP_AUTH", "true",
                "MAIL_SMTP_STARTTLS", "true",
                "MAIL_FROM", "skillexchange@example.com",
                // Có khoảng trắng sau dấu phẩy, như người ta hay gõ.
                "ALLOWED_EMAIL_DOMAINS", "truong-a.edu.vn, truong-b.edu.vn"));

        assertThat(env.getProperty("spring.datasource.url"))
                .isEqualTo("jdbc:postgresql://db:5432/skillexchange");
        assertThat(env.getProperty("spring.mail.properties.mail.smtp.auth")).isEqualTo("true");
        assertThat(env.getProperty("spring.mail.properties.mail.smtp.starttls.enable")).isEqualTo("true");
        assertThat(env.getProperty("app.mail.from")).isEqualTo("skillexchange@example.com");

        EmailDomainProperties domains = emailDomains(env);
        assertThat(domains.allowedEmailDomains()).hasSize(2);
        assertThat(domains.isSchoolEmail("an@truong-a.edu.vn")).isTrue();
        assertThat(domains.isSchoolEmail("binh@truong-b.edu.vn")).isTrue();
        // Đặt biến là thay cả danh sách, không cộng thêm vào đuôi mặc định.
        assertThat(domains.isSchoolEmail("chi@student.example.edu.vn")).isFalse();
    }

    /** Environment chỉ gồm các biến truyền vào và file application.yml (bản trong src/main). */
    private static MockEnvironment environment(Map<String, String> variables) throws IOException {
        MockEnvironment env = new MockEnvironment();
        // Biến bắt buộc đã có từ trước tuần 8 (không có giá trị mặc định), đặt để đọc được URL của DB.
        env.setProperty("POSTGRES_DB", "skillexchange");
        variables.forEach(env::setProperty);
        List<PropertySource<?>> yaml = new YamlPropertySourceLoader()
                .load("application.yml", new ClassPathResource("application.yml"));
        yaml.forEach(env.getPropertySources()::addLast);
        return env;
    }

    /** Gắn "app.allowed-email-domains" vào record như lúc khởi động (@ConfigurationProperties dùng cùng Binder). */
    private static EmailDomainProperties emailDomains(MockEnvironment env) {
        return Binder.get(env).bind("app", EmailDomainProperties.class).get();
    }
}
