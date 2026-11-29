package data.impl;

import data.dao.AdminStatsDao;
import data.driver.DataSourceProvider;
import java.sql.*;
import java.util.*;

public class AdminStatsImpl implements AdminStatsDao {
    @Override
    public Map<String, Long> summary() throws SQLException {
        Map<String, Long> s = new HashMap<>();
        // SỬA: doanh thu theo created_at vì DB chưa có completed_at.
        String sql = "SELECT "
                + "(SELECT COUNT(*) FROM orders WHERE status='pending') AS pending_orders, "
                + "(SELECT COUNT(*) FROM orders WHERE status='shipping') AS shipping_orders, "
                + "(SELECT COALESCE(SUM(total),0) FROM orders WHERE status='completed' "
                + "AND created_at >= CURRENT_DATE() AND created_at < CURRENT_DATE() + INTERVAL 1 DAY) AS today_revenue, "
                + "(SELECT COALESCE(SUM(total),0) FROM orders WHERE status='completed' "
                + "AND created_at >= DATE_FORMAT(CURRENT_DATE(),'%Y-%m-01') "
                + "AND created_at < DATE_FORMAT(CURRENT_DATE() + INTERVAL 1 MONTH,'%Y-%m-01')) AS month_revenue, "
                + "(SELECT COUNT(*) FROM products WHERE active=1) AS active_products, "
                + "(SELECT COUNT(*) FROM users) AS total_users";
        try (Connection c = DataSourceProvider.getConnection();
                PreparedStatement ps = c.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                for (String key : new String[] { "pending_orders", "shipping_orders", "today_revenue",
                        "month_revenue", "active_products", "total_users" }) {
                    s.put(key, rs.getLong(key));
                }
            }
        }
        return s;
    }

    private List<Map<String, Object>> query(String sql) throws SQLException {
        List<Map<String, Object>> rows = new ArrayList<>();
        try (Connection c = DataSourceProvider.getConnection();
                PreparedStatement ps = c.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            ResultSetMetaData md = rs.getMetaData();
            while (rs.next()) {
                Map<String, Object> row = new LinkedHashMap<>();
                for (int i = 1; i <= md.getColumnCount(); i++) {
                    row.put(md.getColumnLabel(i), rs.getObject(i));
                }
                rows.add(row);
            }
        }
        return rows;
    }

    @Override
    public List<Map<String, Object>> latestOrders() throws SQLException {
        return query("SELECT id, order_code, receiver_name, total, status, created_at "
                + "FROM orders ORDER BY created_at DESC, id DESC LIMIT 5");
    }

    @Override
    public List<Map<String, Object>> lowStock() throws SQLException {
        // Một câu SQL cho cả bảng, không tạo N+1 query.
        return query("SELECT p.id AS product_id, p.name AS product_name, v.size, v.color, v.stock "
                + "FROM product_variants v JOIN products p ON p.id=v.id_product "
                + "WHERE p.active=1 AND v.stock<=3 ORDER BY v.stock ASC,p.id ASC,v.id ASC LIMIT 8");
    }

    @Override
    public List<Map<String, Object>> bestSellers() throws SQLException {
        // Snapshot tên sản phẩm giúp không phụ thuộc dữ liệu sản phẩm hiện tại.
        return query("SELECT oi.product_name, SUM(oi.quantity) AS sold_quantity "
                + "FROM order_items oi JOIN orders o ON o.id=oi.id_order "
                + "WHERE o.status='completed' GROUP BY oi.product_name "
                + "ORDER BY sold_quantity DESC, oi.product_name ASC LIMIT 5");
    }
}
