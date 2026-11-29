package data.dao;

import java.sql.SQLException;
import java.util.List;
import java.util.Map;

/** Số liệu dashboard đọc trực tiếp từ database. */
public interface AdminStatsDao {
    Map<String, Long> summary() throws SQLException;

    List<Map<String, Object>> latestOrders() throws SQLException;

    List<Map<String, Object>> lowStock() throws SQLException;

    List<Map<String, Object>> bestSellers() throws SQLException;
}
