package data.utils;

import java.text.Normalizer;
import java.util.Locale;

/** Sinh slug; xử lý va chạm -2/-3 ở DAO tại giai đoạn A4. */
public final class SlugUtil {
    private SlugUtil() {
    }

    public static String fromVietnamese(String input) {
        String raw = Validator.trim(input).replace('đ', 'd').replace('Đ', 'D');
        String normalized = Normalizer.normalize(raw, Normalizer.Form.NFD)
                .replaceAll("\\p{M}+", "");
        String slug = normalized.toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]+", "-").replaceAll("^-+|-+$", "");
        return slug.isEmpty() ? "muc" : slug;
    }
}
