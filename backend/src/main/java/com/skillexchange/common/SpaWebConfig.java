package com.skillexchange.common;

import java.io.IOException;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.function.RouterFunction;
import org.springframework.web.servlet.function.RouterFunctions;
import org.springframework.web.servlet.function.ServerResponse;
import org.springframework.web.servlet.resource.PathResourceResolver;

/**
 * Trả trang React đã build từ classpath:/spa/ (D143, bản deploy trên Heroku).
 *
 * Trên Heroku chỉ có một tiến trình, nên Spring Boot làm luôn việc Caddy làm ở bản prod trên laptop:
 * (a) file có thật (index.html, /assets/...) thì trả file đó;
 * (b) đường dẫn không phải file, không thuộc /api, thì trả index.html, để F5 ở /sessions/1 vẫn ra trang
 *     (React Router đọc đường dẫn trên trình duyệt rồi tự vẽ trang tương ứng).
 *
 * Thư mục spa/ chứ không phải static/: Spring Boot coi static/index.html là "trang chào" và xử lý "/" bằng
 * một cơ chế riêng (forward). Dùng thư mục riêng thì mọi đường dẫn, kể cả "/", cho cùng một kết quả.
 * Dockerfile.heroku chép frontend/dist/ vào src/main/resources/spa/ trước khi build jar.
 * Jar build ở máy dev không có thư mục spa/, nên ở máy dev mọi đường dẫn ngoài /api vẫn ra 404 như cũ.
 *
 * Trang không phải API: không có controller nào ở đây, nên bảng phân quyền 5.1 (TC506) chỉ chứa API như trước.
 */
@Configuration
// Chạy trước cấu hình web mặc định của Spring Boot: Spring Boot thấy "/**" đã có người đăng ký thì không
// thêm bộ trả file tĩnh của nó nữa, nên chỉ còn bộ của class này.
@Order(Ordered.HIGHEST_PRECEDENCE)
public class SpaWebConfig implements WebMvcConfigurer {

    private static final String LOCATION = "classpath:/spa/";
    private static final String INDEX_HTML = "index.html";

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/**")
                .addResourceLocations(LOCATION)
                // resourceChain(true): nhớ kết quả tìm file theo đường dẫn, lần sau không tìm lại.
                .resourceChain(true)
                .addResolver(new IndexFallbackResolver());
    }

    /**
     * Riêng "/": bộ trả file tĩnh ở trên bỏ qua đường dẫn rỗng trước khi kịp hỏi IndexFallbackResolver,
     * nên "/" cần một route riêng. Route trả thẳng nội dung index.html (không forward), giống mọi đường dẫn khác.
     * RouterFunction là cách khai báo route bằng code (Spring "functional endpoint"), thay cho @GetMapping.
     */
    @Bean
    RouterFunction<ServerResponse> spaIndexRoute() {
        Resource indexHtml = new ClassPathResource("spa/" + INDEX_HTML);
        return RouterFunctions.route()
                .GET("/", request -> indexHtml.exists()
                        ? ServerResponse.ok().contentType(MediaType.TEXT_HTML).body(indexHtml)
                        : ServerResponse.notFound().build())   // jar ở máy dev không có trang: 404 như trước
                .build();
    }

    /**
     * Tìm file như bình thường; không thấy thì trả index.html, trừ đường dẫn /api.
     * Trả null nghĩa là "không có": Spring ném NoResourceFoundException và GlobalExceptionHandler
     * trả 404 Problem Details, nên /api/khong-co không bao giờ nhận nhầm trang HTML.
     */
    static class IndexFallbackResolver extends PathResourceResolver {

        @Override
        protected Resource getResource(String resourcePath, Resource location) throws IOException {
            // Lớp cha đã kiểm: file tồn tại, đọc được (thư mục thì không), nằm trong spa/ (chặn "../").
            Resource file = super.getResource(resourcePath, location);
            if (file != null) {
                return file;
            }
            if (isApiPath(resourcePath)) {
                return null;
            }
            return super.getResource(INDEX_HTML, location); // null nếu jar không có index.html (máy dev)
        }

        /** resourcePath không có dấu "/" ở đầu: request "/api/me" thành "api/me". */
        private static boolean isApiPath(String resourcePath) {
            return resourcePath.equals("api") || resourcePath.startsWith("api/");
        }
    }
}
