package data.utils;

import java.sql.*;
import java.util.*;

public final class SqlUtil {
    private SqlUtil() {
    }

    public static String placeholders(int n) {
        if (n < 1)
            throw new IllegalArgumentException("Danh sách rỗng");
        return String.join(",", Collections.nCopies(n, "?"));
    }

    public static String escapedLike(String text) {
        return Validator.trim(text).replace("!", "!!").replace("%", "!%").replace("_", "!_");
    }

    public static void bind(PreparedStatement ps, List<?> params) throws SQLException {
        for (int i = 0; i < params.size(); i++) {
            ps.setObject(i + 1, params.get(i));
        }
    }
}
