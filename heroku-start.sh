#!/bin/sh
# Lệnh chạy của image Heroku (Dockerfile.heroku; quyết định tuần 9, D144). Heroku chạy file này mỗi lần dyno khởi động.
#
# Heroku tự đặt hai biến:
#   PORT          cổng dyno phải nhận kết nối, trong 60 giây kể từ lúc khởi động (quá hạn: lỗi R10, dyno bị dừng)
#   DATABASE_URL  postgres://<user>:<mật khẩu>@<host>:<cổng>/<db>, do add-on Heroku Postgres đặt
# Spring không đọc được dạng postgres://..., nên script tách nó thành ba biến SPRING_DATASOURCE_*.
# Biến môi trường mang tên này đè giá trị spring.datasource.* trong application.yml, nên application.yml giữ nguyên.
# Tách lúc khởi động chứ không chép vào config var: Heroku có thể đổi mật khẩu DB khi bảo trì; khi đó nó đặt lại
# DATABASE_URL và khởi động lại dyno, script chạy lại và lấy mật khẩu mới.
set -eu

if [ -z "${DATABASE_URL:-}" ]; then
    echo "Thiếu biến DATABASE_URL: app chưa có add-on Heroku Postgres (README, mục Triển khai, bước 2)." >&2
    exit 1
fi
if [ -z "${PORT:-}" ]; then
    echo "Thiếu biến PORT: script này chỉ dùng trên Heroku, nơi Heroku tự đặt PORT." >&2
    exit 1
fi

# Cắt chuỗi bằng cú pháp ${...} của sh. Không in giá trị nào ra log, vì chuỗi có mật khẩu DB.
rest="${DATABASE_URL#*://}"      # <user>:<mật khẩu>@<host>:<cổng>/<db>
credentials="${rest%@*}"         # <user>:<mật khẩu>   (cắt ở dấu @ cuối cùng)
location="${rest##*@}"           # <host>:<cổng>/<db>

export SPRING_DATASOURCE_USERNAME="${credentials%%:*}"
export SPRING_DATASOURCE_PASSWORD="${credentials#*:}"
# Heroku Postgres chỉ nhận kết nối mã hóa.
export SPRING_DATASOURCE_URL="jdbc:postgresql://${location}?sslmode=require"

# Dyno Basic có 512 MB: heap 300 MB, ngăn xếp mỗi luồng 512 KB, 2 luồng biên dịch JIT
# (giá trị Heroku dùng cho dyno 512 MB). "exec": java thay chỗ sh, nên nhận thẳng tín hiệu dừng của Heroku
# và Spring tắt gọn gàng.
exec java -Xmx300m -Xss512k -XX:CICompilerCount=2 -Dserver.port="$PORT" -jar /app/app.jar
