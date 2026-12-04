# syntax=docker/dockerfile:1
# Image backend của bản prod (quyết định tuần 8, D120). Build từ docker-compose.prod.yml, không chạy riêng.
# Hai giai đoạn: giai đoạn 1 có JDK để build file jar; giai đoạn 2 chỉ có JRE và file jar,
# nên image chạy nhỏ hơn và không chứa mã nguồn hay Maven.

# ---------- Giai đoạn 1: build file jar ----------
FROM eclipse-temurin:21-jdk AS build
WORKDIR /src
COPY . .
# --mount=type=cache: thư mục ~/.m2 (Maven và các thư viện đã tải) được giữ giữa các lần build,
# nên lần build sau không tải lại từ đầu. Bỏ qua test: test cần DB skillexchange_test,
# chạy ở máy dev trước khi deploy (D120).
RUN --mount=type=cache,target=/root/.m2 \
    ./mvnw -q -DskipTests package \
    && cp target/backend-*.jar /app.jar

# ---------- Giai đoạn 2: chạy ----------
FROM eclipse-temurin:21-jre
WORKDIR /app
# Chạy bằng tài khoản thường, không phải root: lỡ ứng dụng có lỗ hổng thì kẻ tấn công cũng không có quyền root
# trong container.
RUN groupadd --system app && useradd --system --gid app --no-create-home app
COPY --from=build /app.jar app.jar
USER app
EXPOSE 8080
# MaxRAMPercentage: heap tối đa tính theo phần trăm bộ nhớ của container (mem_limit trong
# docker-compose.prod.yml), không theo RAM của cả máy. Giá trị chốt ở kế hoạch tuần 8, Bước 1.
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=60", "-jar", "app.jar"]
