package data.utils;

import java.util.Set;
import java.util.regex.Pattern;

public final class AdminUtil {
    private static final Pattern HEX = Pattern.compile("^#[0-9A-Fa-f]{6}$");
    private static final Pattern IMAGE = Pattern.compile("^[a-zA-Z0-9][a-zA-Z0-9._-]{0,254}\\.(?i:jpe?g|png|webp)$");

    private AdminUtil() {
    }

    public static int parseInt(String value, int fallback) {
        return Validator.parseInt(value, fallback);
    }

    public static long parseLong(String value, long fallback) {
        return Validator.parseLong(value, fallback);
    }

    public static String escapeLike(String input) {
        return SqlUtil.escapedLike(input);
    }

    public static boolean validHex(String value) {
        return value != null && HEX.matcher(value).matches();
    }

    public static boolean validImageName(String value) {
        return value != null && !value.contains("..") && IMAGE.matcher(value).matches();
    }

    public static String whitelist(String input, Set<String> options, String fallback) {
        return input != null && options.contains(input) ? input : fallback;
    }
}
