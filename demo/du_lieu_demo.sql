-- =====================================================================
-- du_lieu_demo.sql – Dữ liệu demo: 6 sinh viên đã xác thực, có hồ sơ,
-- lịch rảnh và kỹ năng (quyết định tuần 9, D139 và bảng 3.1).
--
-- Nạp tay, nằm ngoài Flyway: migration chạy cả trên DB prod lẫn DB test,
-- còn file này chỉ nạp khi cần demo. Không có yêu cầu, phiên, đánh giá:
-- tạo trực tiếp lúc demo (D140, docs/tuan_9/kich_ban_demo.md).
--
-- Cách nạp: README, mục "Dữ liệu demo". Cần biến psql mat_khau_bam là
-- bản băm BCrypt (cost 10) của mật khẩu chung; file không chứa mật khẩu.
--
-- Cả file chạy trong một transaction. Gặp lỗi đầu tiên thì dừng và hủy
-- hết, kể cả khi nạp lần hai (trùng email): DB không đổi.
-- =====================================================================

\set ON_ERROR_STOP on

-- ---------- Kiểm tra biến mat_khau_bam ----------
-- Thiếu biến, hoặc bản băm sai dạng (ví dụ PowerShell đọc "$2a$10$..."
-- trong nháy kép thành biến và cắt mất) thì dừng trước khi ghi gì.
\if :{?mat_khau_bam}
\else
DO $$ BEGIN RAISE EXCEPTION 'Thiếu biến mat_khau_bam: thêm -v mat_khau_bam=''<bản băm BCrypt>'' vào lệnh psql (README, mục "Dữ liệu demo")'; END $$;
\endif

SELECT :'mat_khau_bam' ~ '^\$2[aby]\$10\$[./A-Za-z0-9]{53}$' AS bam_hop_le \gset
\if :bam_hop_le
\else
DO $$ BEGIN RAISE EXCEPTION 'Biến mat_khau_bam không phải bản băm BCrypt cost 10 (60 ký tự, bắt đầu bằng $2a$10$). Trong PowerShell, đặt bản băm trong nháy đơn'; END $$;
\endif

BEGIN;

-- ---------- Sáu tài khoản (bảng 3.1) ----------
-- Bảng tạm giữ danh sách email một chỗ; các bước sau và bước đếm lại
-- đều JOIN vào bảng này. Bảng tự xóa khi COMMIT.
CREATE TEMP TABLE demo_tai_khoan (
    email          TEXT PRIMARY KEY,
    full_name      TEXT NOT NULL,
    learning_mode  TEXT NOT NULL,
    bio            TEXT NOT NULL,
    phone          TEXT NOT NULL,
    contact_info   TEXT NOT NULL
) ON COMMIT DROP;

INSERT INTO demo_tai_khoan (email, full_name, learning_mode, bio, phone, contact_info) VALUES
    ('demo.an@student.example.edu.vn',    'Nguyễn Văn An',   'ONLINE',  'Dạy Java và SQL.',  '0900000001', 'Zalo demo: An'),
    ('demo.binh@student.example.edu.vn',  'Trần Thị Bình',   'ONLINE',  'Dạy Tiếng Anh.',    '0900000002', 'Zalo demo: Bình'),
    ('demo.chi@student.example.edu.vn',   'Lê Minh Chi',     'ANY',     'Dạy Canva.',        '0900000003', 'Zalo demo: Chi'),
    ('demo.dung@student.example.edu.vn',  'Phạm Quốc Dũng',  'ANY',     'Dạy Figma.',        '0900000004', 'Zalo demo: Dũng'),
    ('demo.giang@student.example.edu.vn', 'Hoàng Thu Giang', 'ANY',     'Dạy Tiếng Anh.',    '0900000005', 'Zalo demo: Giang'),
    ('demo.ha@student.example.edu.vn',    'Vũ Ngọc Hà',      'OFFLINE', 'Dạy Figma.',        '0900000006', 'Zalo demo: Hà');

-- Tài khoản ACTIVE coi như đã xác thực email (⚠9 của ca kiểm thử tuần 8),
-- nên email_verified_at phải có giá trị. Email trùng thì lỗi UNIQUE và dừng.
INSERT INTO users (email, password_hash, full_name, role, status, email_verified_at,
                   learning_mode, bio, phone, contact_info)
SELECT d.email, :'mat_khau_bam', d.full_name, 'STUDENT', 'ACTIVE', now(),
       d.learning_mode, d.bio, d.phone, d.contact_info
FROM demo_tai_khoan d;

-- ---------- Kỹ năng có thể dạy (trình độ 1–4) ----------
-- Tra kỹ năng theo tên. Gõ sai tên thì JOIN không khớp, dòng đó bị bỏ
-- qua và bước đếm lại cuối file báo lỗi (như V2__seed_skills.sql).
INSERT INTO user_teach_skills (user_id, skill_id, level)
SELECT u.id, s.id, k.level
FROM (VALUES
    ('demo.an@student.example.edu.vn',    'Java',      4),
    ('demo.an@student.example.edu.vn',    'SQL',       3),
    ('demo.binh@student.example.edu.vn',  'Tiếng Anh', 3),
    ('demo.chi@student.example.edu.vn',   'Canva',     3),
    ('demo.dung@student.example.edu.vn',  'Figma',     4),
    ('demo.giang@student.example.edu.vn', 'Tiếng Anh', 4),
    ('demo.ha@student.example.edu.vn',    'Figma',     3)
) AS k(email, skill_name, level)
JOIN users u  ON u.email = k.email
JOIN skills s ON s.name = k.skill_name;

-- ---------- Kỹ năng muốn học (mục tiêu 1–4, NULL = không đặt) ----------
INSERT INTO user_learn_skills (user_id, skill_id, target_level)
SELECT u.id, s.id, k.target_level
FROM (VALUES
    ('demo.an@student.example.edu.vn',    'Tiếng Anh', 3),
    ('demo.an@student.example.edu.vn',    'Figma',     2),
    ('demo.binh@student.example.edu.vn',  'Java',      3),
    ('demo.chi@student.example.edu.vn',   'Kotlin',    2),
    ('demo.dung@student.example.edu.vn',  'Guitar',    2),
    ('demo.giang@student.example.edu.vn', 'Python',    NULL),
    ('demo.ha@student.example.edu.vn',    'SQL',       2)
) AS k(email, skill_name, target_level)
JOIN users u  ON u.email = k.email
JOIN skills s ON s.name = k.skill_name;

-- ---------- Lịch rảnh (1 = Thứ Hai … 7 = Chủ nhật) ----------
INSERT INTO user_availability (user_id, day_of_week, period)
SELECT u.id, l.day_of_week, l.period
FROM (VALUES
    ('demo.an@student.example.edu.vn',    1, 'EVENING'),
    ('demo.an@student.example.edu.vn',    3, 'EVENING'),
    ('demo.an@student.example.edu.vn',    6, 'MORNING'),
    ('demo.binh@student.example.edu.vn',  1, 'EVENING'),
    ('demo.binh@student.example.edu.vn',  2, 'EVENING'),
    ('demo.chi@student.example.edu.vn',   3, 'EVENING'),
    ('demo.chi@student.example.edu.vn',   4, 'AFTERNOON'),
    ('demo.dung@student.example.edu.vn',  6, 'MORNING'),
    ('demo.dung@student.example.edu.vn',  7, 'MORNING'),
    ('demo.giang@student.example.edu.vn', 2, 'MORNING'),
    ('demo.giang@student.example.edu.vn', 4, 'MORNING'),
    ('demo.ha@student.example.edu.vn',    1, 'EVENING'),
    ('demo.ha@student.example.edu.vn',    5, 'AFTERNOON')
) AS l(email, day_of_week, period)
JOIN users u ON u.email = l.email;

-- ---------- Kiểm tra số dòng ----------
-- INSERT ... SELECT không báo lỗi khi JOIN không khớp (chỉ chèn ít dòng hơn),
-- nên đếm lại; sai thì RAISE EXCEPTION và cả transaction bị hủy.
DO $$
DECLARE
    so_nguoi  INTEGER;
    so_day    INTEGER;
    so_hoc    INTEGER;
    so_lich   INTEGER;
BEGIN
    SELECT count(*) INTO so_nguoi FROM users u JOIN demo_tai_khoan d ON d.email = u.email;
    SELECT count(*) INTO so_day   FROM user_teach_skills t JOIN users u ON u.id = t.user_id JOIN demo_tai_khoan d ON d.email = u.email;
    SELECT count(*) INTO so_hoc   FROM user_learn_skills l JOIN users u ON u.id = l.user_id JOIN demo_tai_khoan d ON d.email = u.email;
    SELECT count(*) INTO so_lich  FROM user_availability a JOIN users u ON u.id = a.user_id JOIN demo_tai_khoan d ON d.email = u.email;

    IF so_nguoi <> 6 OR so_day <> 7 OR so_hoc <> 7 OR so_lich <> 13 THEN
        RAISE EXCEPTION 'Dữ liệu demo sai số dòng: % tài khoản (mong đợi 6), % kỹ năng dạy (mong đợi 7), % kỹ năng muốn học (mong đợi 7), % khung rảnh (mong đợi 13)',
            so_nguoi, so_day, so_hoc, so_lich;
    END IF;
END
$$;

COMMIT;

\echo 'Đã nạp 6 tài khoản demo (quyết định tuần 9, bảng 3.1).'
