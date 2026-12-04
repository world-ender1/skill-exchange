# syntax=docker/dockerfile:1
# Image web của bản prod (quyết định tuần 8, D120): Caddy trả các file đã build của React và chuyển /api
# sang backend. Build từ docker-compose.prod.yml, không chạy riêng.

# ---------- Giai đoạn 1: build React ----------
# Node 24, cùng phiên bản chính với máy dev.
FROM node:24-alpine AS build
WORKDIR /src
# Chép package.json và package-lock.json trước, chạy npm ci, rồi mới chép mã nguồn: sửa mã nguồn mà không đổi
# thư viện thì Docker dùng lại lớp đã cài, không cài lại.
COPY package.json package-lock.json ./
RUN --mount=type=cache,target=/root/.npm npm ci
COPY . .
RUN npm run build

# ---------- Giai đoạn 2: Caddy ----------
FROM caddy:2-alpine
COPY Caddyfile /etc/caddy/Caddyfile
COPY --from=build /src/dist /srv
