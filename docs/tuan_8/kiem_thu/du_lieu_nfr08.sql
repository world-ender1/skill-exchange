-- =====================================================================
-- du_lieu_nfr08.sql – Dữ liệu cho các ô NFR-08 trên bản Heroku
-- (quyết định tuần 9, D147; ca TC531–TC533 của tuần 8).
--
-- Chạy trước lượt Chrome, và một lần trước hai lượt Firefox, Edge (mỗi
-- lượt 13 ô, dùng mục riêng; D147 sửa 2026-12-11), sau khi đã
-- nạp dữ liệu demo (D139). Xong mọi ca trên Heroku thì DB được xóa sạch
-- và nạp lại dữ liệu demo (TC649), nên dữ liệu ở đây không còn lúc demo.
--
-- Cách chạy (PowerShell, thư mục C:\DACN). Mạng của máy dev không tới
-- được DB Heroku, nên chạy psql -c trong dyno tạm (D145): bỏ các dòng chú
-- thích, nối các dòng còn lại bằng dấu cách thành một lệnh.
--   $sql = ((Get-Content -Encoding utf8 docs\tuan_8\kiem_thu\du_lieu_nfr08.sql | Where-Object { $_.Trim() -and $_ -notmatch '^\s*--' }) -join ' ') -replace '\s+', ' '
--   heroku run:detached --size=basic -a skill-exchange-app ('psql $DATABASE_URL -c ''' + $sql + '''')
--   heroku logs -n 30 --dyno <run.N> -a skill-exchange-app
-- Đạt khi log có "Da tao du lieu NFR-08" và "Process exited with status 0".
--
-- Vì lệnh đi qua PowerShell, cmd và bộ tách lệnh của Heroku: phần SQL chỉ
-- dùng chữ ASCII; không có nháy đơn (chuỗi viết bằng $q$...$q$); không có
-- dấu %; chú thích chỉ đặt trên dòng riêng (chú thích cuối dòng sẽ nuốt
-- phần còn lại khi các dòng bị nối). Lệnh sau khi nối phải dưới 8191 ký tự
-- (giới hạn của cmd, mà heroku trên Windows là heroku.cmd); vì vậy khoảng
-- trắng liền nhau được gộp lại.
--
-- Kỹ năng tra theo người dạy hoặc người học, không tra theo tên: ở A01
-- thao tác chính là sửa kỹ năng, và tên có dấu không qua được dòng lệnh.
-- Cả khối DO chạy trong một transaction: lỗi ở đâu thì DB không đổi.
--
-- Tạo:
--   S08: hủy các yêu cầu đang chờ có An (còn từ lượt trước), thêm 4 yêu
--        cầu chờ gửi tới An (Bình, Chi, Giang, Hà), giờ đề xuất ngày mai.
--   S09: 4 phiên của An, mỗi phiên một trạng thái có nút để bấm:
--        SCHEDULED, giờ hẹn 10 phút sau lúc chạy (nút Bắt đầu mở từ 15 phút
--        trước giờ hẹn); IN_PROGRESS (Hoàn thành); WAITING_CONFIRMATION,
--        Chi đã bấm hoàn thành (Báo cáo); COMPLETED chưa đánh giá (Đánh giá).
--   S06: 2 phiên đã hoàn thành của Bình, mỗi phiên một đánh giá cho Bình.
--   A02: 1 báo cáo đang mở của Hà về phiên với Dũng.
-- =====================================================================
DO $nfr$
DECLARE
    an BIGINT; binh BIGINT; chi BIGINT; dung BIGINT; giang BIGINT; ha BIGINT;
    java BIGINT; sql_skill BIGINT; figma BIGINT; canva BIGINT; tieng_anh BIGINT;
    req BIGINT[];
BEGIN
    SELECT id INTO an    FROM users WHERE email = $q$demo.an@student.example.edu.vn$q$;
    SELECT id INTO binh  FROM users WHERE email = $q$demo.binh@student.example.edu.vn$q$;
    SELECT id INTO chi   FROM users WHERE email = $q$demo.chi@student.example.edu.vn$q$;
    SELECT id INTO dung  FROM users WHERE email = $q$demo.dung@student.example.edu.vn$q$;
    SELECT id INTO giang FROM users WHERE email = $q$demo.giang@student.example.edu.vn$q$;
    SELECT id INTO ha    FROM users WHERE email = $q$demo.ha@student.example.edu.vn$q$;
    IF an IS NULL OR binh IS NULL OR chi IS NULL OR dung IS NULL OR giang IS NULL OR ha IS NULL THEN
        RAISE EXCEPTION $q$Chua co du 6 tai khoan demo: nap demo/du_lieu_demo.sql truoc$q$;
    END IF;

-- Bảng 3.1: Bình học Java, Hà học SQL, Dũng dạy Figma, Chi dạy Canva, Bình dạy Tiếng Anh (mỗi người chỉ một kỹ năng ở cột đó).
    SELECT skill_id INTO java      FROM user_learn_skills WHERE user_id = binh;
    SELECT skill_id INTO sql_skill FROM user_learn_skills WHERE user_id = ha;
    SELECT skill_id INTO figma     FROM user_teach_skills WHERE user_id = dung;
    SELECT skill_id INTO canva     FROM user_teach_skills WHERE user_id = chi;
    SELECT skill_id INTO tieng_anh FROM user_teach_skills WHERE user_id = binh;

-- S08: yêu cầu đang chờ có An (lượt trước để lại) chuyển sang CANCELLED, rồi thêm 4 yêu cầu mới gửi tới An.
    UPDATE exchange_requests SET status = $q$CANCELLED$q$, responded_at = now()
     WHERE status = $q$PENDING$q$ AND (sender_id = an OR receiver_id = an);
    INSERT INTO exchange_requests (sender_id, receiver_id, type, sender_learn_skill_id, proposed_start_at,
                                   duration_minutes, mode, location_or_link, message)
    VALUES (binh,  an, $q$ONE_WAY$q$, java,      date_trunc($q$hour$q$, now()) + interval $q$26 hours$q$, 60, $q$ONLINE$q$, $q$https://meet.example.com/nfr08-s08-1$q$, $q$Kiem thu NFR-08 (S08)$q$),
           (chi,   an, $q$ONE_WAY$q$, java,      date_trunc($q$hour$q$, now()) + interval $q$28 hours$q$, 60, $q$ONLINE$q$, $q$https://meet.example.com/nfr08-s08-2$q$, $q$Kiem thu NFR-08 (S08)$q$),
           (giang, an, $q$ONE_WAY$q$, sql_skill, date_trunc($q$hour$q$, now()) + interval $q$30 hours$q$, 60, $q$ONLINE$q$, $q$https://meet.example.com/nfr08-s08-3$q$, $q$Kiem thu NFR-08 (S08)$q$),
           (ha,    an, $q$ONE_WAY$q$, sql_skill, date_trunc($q$hour$q$, now()) + interval $q$32 hours$q$, 60, $q$ONLINE$q$, $q$https://meet.example.com/nfr08-s08-4$q$, $q$Kiem thu NFR-08 (S08)$q$);

-- Bảy yêu cầu đã chấp nhận, mỗi yêu cầu một phiên. Thứ tự trong VALUES là thứ tự id (cột IDENTITY), ghi vào mảng req:
--   req[1] S09 SCHEDULED, An học Figma của Dũng, giờ hẹn 10 phút sau: nút Bắt đầu.
--   req[2] S09 IN_PROGRESS, An học Tiếng Anh của Giang: nút Hoàn thành.
--   req[3] S09 WAITING_CONFIRMATION, An học Canva của Chi, Chi đã bấm hoàn thành: nút Báo cáo.
--   req[4] S09 COMPLETED, An học Figma của Hà, chưa ai đánh giá: nút Đánh giá.
--   req[5], req[6] S06: Chi, Dũng học Tiếng Anh của Bình, đã hoàn thành.
--   req[7] A02: Dũng học Figma của Hà (OFFLINE), Dũng đã bấm hoàn thành, Hà báo cáo sự cố.
    WITH ins AS (
        INSERT INTO exchange_requests (sender_id, receiver_id, type, sender_learn_skill_id, proposed_start_at,
                                       duration_minutes, mode, status, responded_at)
        VALUES (an,   dung,  $q$ONE_WAY$q$, figma,     now() + interval $q$10 minutes$q$, 60, $q$ONLINE$q$,  $q$ACCEPTED$q$, now()),
               (an,   giang, $q$ONE_WAY$q$, tieng_anh, now() - interval $q$10 minutes$q$, 60, $q$ONLINE$q$,  $q$ACCEPTED$q$, now()),
               (an,   chi,   $q$ONE_WAY$q$, canva,     now() - interval $q$2 hours$q$,    60, $q$ONLINE$q$,  $q$ACCEPTED$q$, now()),
               (an,   ha,    $q$ONE_WAY$q$, figma,     now() - interval $q$1 day$q$,      60, $q$ONLINE$q$,  $q$ACCEPTED$q$, now()),
               (chi,  binh,  $q$ONE_WAY$q$, tieng_anh, now() - interval $q$3 days$q$,     60, $q$ONLINE$q$,  $q$ACCEPTED$q$, now()),
               (dung, binh,  $q$ONE_WAY$q$, tieng_anh, now() - interval $q$2 days$q$,     60, $q$ONLINE$q$,  $q$ACCEPTED$q$, now()),
               (dung, ha,    $q$ONE_WAY$q$, figma,     now() - interval $q$5 hours$q$,    60, $q$OFFLINE$q$, $q$ACCEPTED$q$, now())
        RETURNING id
    )
    SELECT array_agg(id ORDER BY id) INTO req FROM ins;

-- Phiên lấy giờ, thời lượng, hình thức từ yêu cầu; phiên đã bắt đầu thì started_at bằng giờ hẹn.
    INSERT INTO exchange_sessions (request_id, start_at, duration_minutes, mode, location_or_link, status,
                                   started_at, first_completed_by, completed_at)
    SELECT e.id, e.proposed_start_at, e.duration_minutes, e.mode, v.dia_diem, v.trang_thai,
           CASE WHEN v.trang_thai = $q$SCHEDULED$q$ THEN NULL ELSE e.proposed_start_at END,
           v.bam_truoc, v.xong_luc
    FROM (VALUES (req[1], $q$https://meet.example.com/nfr08-1$q$, $q$SCHEDULED$q$,            NULL::BIGINT, NULL::TIMESTAMPTZ),
                 (req[2], $q$https://meet.example.com/nfr08-2$q$, $q$IN_PROGRESS$q$,          NULL,         NULL),
                 (req[3], $q$https://meet.example.com/nfr08-3$q$, $q$WAITING_CONFIRMATION$q$, chi,          NULL),
                 (req[4], $q$https://meet.example.com/nfr08-4$q$, $q$COMPLETED$q$,            ha,           now() - interval $q$23 hours$q$),
                 (req[5], $q$https://meet.example.com/nfr08-5$q$, $q$COMPLETED$q$,            binh,         now() - interval $q$71 hours$q$),
                 (req[6], $q$https://meet.example.com/nfr08-6$q$, $q$COMPLETED$q$,            binh,         now() - interval $q$47 hours$q$),
                 (req[7], $q$Thu vien truong, tang 2$q$,          $q$WAITING_CONFIRMATION$q$, dung,         NULL))
         AS v (request_id, dia_diem, trang_thai, bam_truoc, xong_luc)
    JOIN exchange_requests e ON e.id = v.request_id;

-- S06: mỗi phiên req[5], req[6] một đánh giá cho Bình (5 và 4 sao).
    INSERT INTO reviews (session_id, reviewer_id, reviewee_id, rating, comment)
    SELECT id, chi, binh, 5, $q$Kiem thu NFR-08: giai thich de hieu, dung gio$q$ FROM exchange_sessions WHERE request_id = req[5]
    UNION ALL
    SELECT id, dung, binh, 4, $q$Kiem thu NFR-08: nhiet tinh, nen chuan bi them bai tap$q$ FROM exchange_sessions WHERE request_id = req[6];

-- A02: báo cáo đang mở của Hà về phiên req[7].
    INSERT INTO incident_reports (session_id, reporter_id, reason)
    SELECT id, ha, $q$Kiem thu NFR-08: buoi hoc khong dien ra nhung ban kia da bam hoan thanh$q$
    FROM exchange_sessions WHERE request_id = req[7];

    RAISE NOTICE $q$Da tao du lieu NFR-08$q$;
END
$nfr$;
