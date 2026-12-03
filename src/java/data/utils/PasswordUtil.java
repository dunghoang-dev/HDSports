package data.utils;

import org.mindrot.jbcrypt.BCrypt;

public final class PasswordUtil {
    private PasswordUtil() {
    }

    public static String hash(String password) {
        if (password == null || password.length() < 8)
            throw new IllegalArgumentException("Mật khẩu phải có ít nhất 8 ký tự");
        return BCrypt.hashpw(password, BCrypt.gensalt(12));
    }

    public static boolean verify(String raw, String hash) {
        if (raw == null || hash == null || !hash.startsWith("$2a$"))
            return false;

        try {
            return BCrypt.checkpw(raw, hash);
        } catch (IllegalArgumentException e) {
            return false;
        }
    }
}
