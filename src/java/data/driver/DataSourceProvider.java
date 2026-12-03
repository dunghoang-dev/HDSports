package data.driver;

import java.sql.Connection;
import java.sql.SQLException;
import javax.naming.InitialContext;
import javax.naming.NamingException;
import javax.sql.DataSource;

/** Tomcat quản lý pool; DAO tự đóng connection qua try-with-resources. */
public final class DataSourceProvider {
    private DataSourceProvider() {
    }

    private static class Holder {
        static final DataSource SOURCE = load();

        static DataSource load() {
            try {
                return (DataSource) new InitialContext().lookup("java:comp/env/jdbc/hdsports");
            } catch (NamingException e) {
                throw new IllegalStateException("Chưa cấu hình JNDI jdbc/hdsports", e);
            }
        }
    }

    public static Connection getConnection() throws SQLException {
        return Holder.SOURCE.getConnection();
    }
}
