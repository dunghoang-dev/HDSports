package payment;

/**
 * Lấy credentials từ biến môi trường của process NetBeans/Tomcat; không
 * hardcode secret.
 */
public final class VnpayConfig {
    private VnpayConfig() {
    }

    private static String read(String property, String env) {
        String s = System.getProperty(property);
        if (s == null || s.isBlank())
            s = System.getenv(env);
        return s == null ? "" : s.trim();
    }

    public static String tmnCode() {
        return read("hdsports.vnpay.tmnCode", "HDSPORTS_VNPAY_TMN_CODE");
    }

    public static String hashSecret() {
        return read("hdsports.vnpay.hashSecret", "HDSPORTS_VNPAY_HASH_SECRET");
    }

    public static String publicBaseUrl() {
        String url = read("hdsports.vnpay.publicBaseUrl", "HDSPORTS_VNPAY_PUBLIC_BASE_URL");
        if (url.endsWith("/"))
            url = url.substring(0, url.length() - 1);
        return url;
    }

    public static void requireConfigured() {
        if (tmnCode().isBlank() || hashSecret().isBlank()
                || !publicBaseUrl().startsWith("https://")
                || !publicBaseUrl().endsWith("/HDSports")) {
            throw new IllegalArgumentException(
                    "Chưa cấu hình VNPAY Sandbox (TmnCode, HashSecret, HTTPS publicBaseUrl/HDSports).");
        }
    }
}
