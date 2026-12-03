package data.utils;

import java.util.Locale;
import java.util.regex.Pattern;

public final class Validator {
    private Validator() {
    }

    private static final Pattern PHONE = Pattern.compile("^0\\d{9}$");

    private static final Pattern EMAIL = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

    public static String trim(String value) {
        return value == null ? "" : value.trim();
    }

    public static String email(String value) {
        return trim(value).toLowerCase(Locale.ROOT);
    }

    public static boolean phoneValid(String value) {
        return PHONE.matcher(trim(value)).matches();
    }

    public static boolean emailValid(String value) {
        return EMAIL.matcher(email(value)).matches();
    }

    public static int parseInt(String value, int fallback) {
        try {
            return Integer.parseInt(trim(value));
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    public static long parseLong(String value, long fallback) {
        try {
            return Long.parseLong(trim(value));
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    public static boolean nonBlank(String value) {
        return !trim(value).isEmpty();
    }
}
