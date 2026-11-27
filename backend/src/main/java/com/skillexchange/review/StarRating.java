package com.skillexchange.review;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

/**
 * Số sao hợp lệ: số nguyên từ 1 đến 5 (D104). 4.0 được coi là 4; 4.5, 0, 6 bị từ chối với cùng một câu.
 * null được coi là hợp lệ ở đây; "thiếu số sao" do @NotNull báo câu riêng.
 *
 * Ràng buộc tự viết thay cho @DecimalMin/@DecimalMax/@Digits có sẵn: @Digits(fraction = 0) từ chối cả 4.0
 * (BigDecimal 4.0 có một chữ số lẻ), và ba annotation cùng sai một giá trị thì trả nhiều lỗi trùng câu.
 * Phần kiểm nằm ở StarRatingValidator (validatedBy bên dưới).
 */
@Documented
@Constraint(validatedBy = StarRatingValidator.class)
@Target({ElementType.FIELD, ElementType.METHOD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
public @interface StarRating {

    String message() default "Số sao từ 1 đến 5";

    // Hai thuộc tính bắt buộc của mọi ràng buộc Bean Validation; dự án không dùng tới.
    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
