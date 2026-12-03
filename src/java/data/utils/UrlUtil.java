package data.utils;

public final class UrlUtil {
    private UrlUtil() {
    }

    /** Chỉ cho phép đường dẫn tương đối tại gốc ứng dụng, tránh open redirect. */
    public static String safeReturnUrl(String raw) {
        if (raw == null || !raw.startsWith("/") || raw.startsWith("//")
                || raw.contains("\\") || raw.contains("\r") || raw.contains("\n")
                || raw.contains(":") || raw.contains("%"))
            return "/home";
        return raw;
    }
}
