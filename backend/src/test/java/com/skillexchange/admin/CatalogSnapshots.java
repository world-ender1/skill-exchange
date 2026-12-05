package com.skillexchange.admin;

import org.springframework.jdbc.core.JdbcTemplate;

/**
 * Cửa public cho CatalogSnapshot (tuần 5), để test ở package khác (quét phân quyền tuần 8, D123) chụp và trả lại
 * danh mục kỹ năng sau khi gọi các lệnh admin đổi danh mục. CatalogSnapshot là package-private, mà D117 không cho
 * sửa file test đã có, nên mở qua lớp mới này thay vì chép lại cách khôi phục.
 */
public final class CatalogSnapshots {

    private CatalogSnapshots() {
    }

    /** Chụp danh mục ngay lúc gọi. Chạy run() của kết quả để trả danh mục về đúng ảnh chụp (xóa luôn người dùng). */
    public static Runnable takeRestorer(JdbcTemplate jdbcTemplate) {
        CatalogSnapshot snapshot = CatalogSnapshot.take(jdbcTemplate);
        return snapshot::restore;
    }
}
