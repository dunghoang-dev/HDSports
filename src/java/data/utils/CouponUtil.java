package data.utils;

import java.math.BigInteger;
import java.time.LocalDateTime;
import model.Coupon;

public final class CouponUtil {
    private CouponUtil() {
    }

    public static String validationError(Coupon c, long subtotal) {
        if (c == null)
            return "Mã giảm giá không tồn tại";
        if (!c.isActive() || c.getExpiresAt() == null || !c.getExpiresAt().isAfter(LocalDateTime.now()))
            return "Mã giảm giá đã hết hạn hoặc không hoạt động";
        if (subtotal < c.getMinOrder())
            return "Giỏ hàng chưa đạt giá trị tối thiểu để sử dụng mã";
        return null;
    }

    public static long discount(Coupon c, long subtotal) {
        if (subtotal <= 0 || validationError(c, subtotal) != null)
            return 0;
        return discountAmount(subtotal, c.getDiscountPercent(), c.getMaxDiscount());
    }

    // Dùng chung cho giỏ và checkout (checkout đã xác minh coupon trong transaction).
    public static long discountAmount(long subtotal, int percent, Long maxDiscount) {
        if (subtotal <= 0 || percent <= 0)
            return 0;
        BigInteger amount = BigInteger.valueOf(subtotal).multiply(BigInteger.valueOf(percent))
                .divide(BigInteger.valueOf(100));
        if (maxDiscount != null)
            amount = amount.min(BigInteger.valueOf(Math.max(0, maxDiscount)));
        return amount.max(BigInteger.ZERO).min(BigInteger.valueOf(subtotal)).longValue();
    }
}
