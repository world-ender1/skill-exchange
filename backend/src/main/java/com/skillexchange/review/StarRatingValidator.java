package com.skillexchange.review;

import java.math.BigDecimal;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

/** Phần kiểm của @StarRating: số nguyên (phần lẻ bằng 0) và nằm trong [1, 5]. */
public class StarRatingValidator implements ConstraintValidator<StarRating, BigDecimal> {

    private static final BigDecimal MIN = BigDecimal.ONE;
    private static final BigDecimal MAX = BigDecimal.valueOf(5);

    @Override
    public boolean isValid(BigDecimal value, ConstraintValidatorContext context) {
        if (value == null) {
            return true;    // @NotNull lo trường hợp thiếu, với câu "Chưa chọn số sao"
        }
        // stripTrailingZeros: 4.0 → 4 (scale 0), 4.5 giữ scale 1. Scale ≤ 0 nghĩa là không có phần lẻ.
        boolean wholeNumber = value.stripTrailingZeros().scale() <= 0;
        return wholeNumber && value.compareTo(MIN) >= 0 && value.compareTo(MAX) <= 0;
    }
}
