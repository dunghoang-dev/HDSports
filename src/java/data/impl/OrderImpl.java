package data.impl;

import data.dao.OrderDao;
import data.utils.OrderStatusUtil;
import data.utils.SqlUtil;
import data.driver.DataSourceProvider;
import model.Order;
import model.OrderItem;
import java.sql.*;
import java.util.*;

public class OrderImpl implements OrderDao {
    private Order map(ResultSet r) throws SQLException {
        Order o = new Order();
        o.setId(r.getLong("id"));
        o.setIdUser(r.getLong("id_user"));
        o.setOrderCode(r.getString("order_code"));
        o.setReceiverName(r.getString("receiver_name"));
        o.setReceiverPhone(r.getString("receiver_phone"));
        o.setProvince(r.getString("province"));
        o.setDistrict(r.getString("district"));
        o.setWard(r.getString("ward"));
        o.setAddress(r.getString("address"));
        o.setNote(r.getString("note"));
        o.setPaymentMethod(r.getString("payment_method"));
        o.setPaymentStatus(r.getString("payment_status"));
        o.setSubtotal(r.getLong("subtotal"));
        o.setDiscount(r.getLong("discount"));
        o.setTotal(r.getLong("total"));
        o.setCouponCode(r.getString("coupon_code"));
        o.setStatus(r.getString("status"));
        Timestamp t = r.getTimestamp("created_at");
        if (t != null)
            o.setCreatedAt(t.toLocalDateTime());
        return o;
    }

    // SỬA A2: Thống nhất cách đọc chi tiết đơn cho cả Admin và khách.
    private void loadItems(Connection c, Order o) throws SQLException {
        List<OrderItem> items = new ArrayList<>();
        try (PreparedStatement p = c.prepareStatement(
                "SELECT * FROM order_items WHERE id_order=? ORDER BY id")) {
            p.setLong(1, o.getId());
            try (ResultSet r = p.executeQuery()) {
                while (r.next()) {
                    OrderItem it = new OrderItem();
                    it.setId(r.getLong("id"));
                    it.setIdOrder(o.getId());
                    long product = r.getLong("id_product");
                    if (!r.wasNull())
                        it.setIdProduct(product);
                    long variant = r.getLong("id_variant");
                    if (!r.wasNull())
                        it.setIdVariant(variant);
                    it.setProductName(r.getString("product_name"));
                    it.setImage(r.getString("image"));
                    it.setSize(r.getString("size"));
                    it.setColor(r.getString("color"));
                    it.setPrice(r.getLong("price"));
                    it.setQuantity(r.getInt("quantity"));
                    items.add(it);
                }
            }
        }
        o.setItems(items);
    }

    @Override
    public Order findById(long id) throws SQLException {
        try (Connection c = DataSourceProvider.getConnection();
                PreparedStatement p = c.prepareStatement("SELECT * FROM orders WHERE id=?")) {
            p.setLong(1, id);
            try (ResultSet r = p.executeQuery()) {
                if (!r.next())
                    return null;
                Order o = map(r);
                loadItems(c, o);
                return o;
            }
        }
    }

    // SỬA A4+: giữ phương thức A2 cũ để không ảnh hưởng caller khác.
    @Override
    public long countAdmin(String status, String keyword) throws SQLException {
        return countAdmin(status, keyword, "", null, null);
    }

    @Override
    public List<Order> findAdmin(String status, String keyword, int limit, int offset) throws SQLException {
        return findAdmin(status, keyword, "", null, null, limit, offset);
    }

    @Override
    public long countAdmin(String status, String keyword, String method,
            java.time.LocalDate from, java.time.LocalDate to) throws SQLException {
        StringBuilder sql = new StringBuilder("SELECT COUNT(*) FROM orders WHERE 1=1");
        List<Object> params = adminFilter(sql, status, keyword, method, from, to);
        try (Connection c = DataSourceProvider.getConnection();
                PreparedStatement ps = c.prepareStatement(sql.toString())) {
            SqlUtil.bind(ps, params);
            try (ResultSet r = ps.executeQuery()) {
                r.next();
                return r.getLong(1);
            }
        }
    }

    @Override
    public List<Order> findAdmin(String status, String keyword, String method,
            java.time.LocalDate from, java.time.LocalDate to,
            int limit, int offset) throws SQLException {
        StringBuilder sql = new StringBuilder("SELECT * FROM orders WHERE 1=1");
        List<Object> params = adminFilter(sql, status, keyword, method, from, to);
        sql.append(" ORDER BY created_at DESC,id DESC LIMIT ? OFFSET ?");
        params.add(limit);
        params.add(offset);
        List<Order> result = new ArrayList<>();
        try (Connection c = DataSourceProvider.getConnection();
                PreparedStatement ps = c.prepareStatement(sql.toString())) {
            SqlUtil.bind(ps, params);
            try (ResultSet r = ps.executeQuery()) {
                while (r.next())
                    result.add(map(r));
            }
        }
        return result;
    }

    private List<Object> adminFilter(StringBuilder sql, String status, String keyword, String method,
            java.time.LocalDate from, java.time.LocalDate to) {
        List<Object> params = new ArrayList<>();
        if (status != null && !status.isBlank()) {
            sql.append(" AND status=?");
            params.add(status);
        }
        if (keyword != null && !keyword.isBlank()) {
            sql.append(" AND (order_code LIKE ? ESCAPE '!' OR receiver_phone LIKE ? ESCAPE '!')");
            String pattern = "%" + SqlUtil.escapedLike(keyword) + "%";
            params.add(pattern);
            params.add(pattern);
        }
        if ("cod".equals(method) || "vnpay".equals(method)) {
            sql.append(" AND payment_method=?");
            params.add(method);
        }
        // [from 00:00; ngày sau to 00:00), tránh bỏ sót giờ cuối ngày.
        if (from != null) {
            sql.append(" AND created_at>=?");
            params.add(java.sql.Timestamp.valueOf(from.atStartOfDay()));
        }
        if (to != null) {
            sql.append(" AND created_at<?");
            params.add(java.sql.Timestamp.valueOf(to.plusDays(1).atStartOfDay()));
        }
        return params;
    }

    @Override
    public boolean changeStatus(long id, String from, String to) throws SQLException {
        return changeStatus(id, from, to, null);
    }

    @Override
    public boolean changeStatus(long id, String from, String to, Long actor) throws SQLException {
        if (id <= 0 || !OrderStatusUtil.allowed(from, to))
            return false;
        try (Connection c = DataSourceProvider.getConnection()) {
            c.setAutoCommit(false);
            try {
                // SỬA A2: dùng cùng thứ tự khóa như IPN (transaction -> order)
                // để tránh việc Admin hủy trong lúc VNPAY đang xác nhận.
                try (PreparedStatement lockTxn = c.prepareStatement(
                        "SELECT id FROM payment_transactions WHERE id_order=? ORDER BY id FOR UPDATE")) {
                    lockTxn.setLong(1, id);
                    try (ResultSet ignore = lockTxn.executeQuery()) {
                        while (ignore.next()) {
                            /* giữ khóa tới commit */ }
                    }
                }
                String actual, method, payment;
                try (PreparedStatement lockOrder = c.prepareStatement(
                        "SELECT status,payment_method,payment_status FROM orders WHERE id=? FOR UPDATE")) {
                    lockOrder.setLong(1, id);
                    try (ResultSet r = lockOrder.executeQuery()) {
                        if (!r.next()) {
                            c.rollback();
                            return false;
                        }
                        actual = r.getString(1);
                        method = r.getString(2);
                        payment = r.getString(3);
                    }
                }
                if (!from.equals(actual)) {
                    c.rollback();
                    return false;
                }
                // Đơn VNPAY chưa trả tiền không được xử lý/giao; đã thanh toán
                // không thể hủy đơn bằng cách chỉ hoàn kho (chưa hoàn tiền).
                if ("vnpay".equals(method) && !"paid".equals(payment)) {
                    c.rollback();
                    return false;
                }
                if ("cancelled".equals(to) && !"cod".equals(method)) {
                    c.rollback();
                    return false;
                }
                try (PreparedStatement update = c.prepareStatement(
                        "UPDATE orders SET status=? WHERE id=? AND status=?")) {
                    update.setString(1, to);
                    update.setLong(2, id);
                    update.setString(3, from);
                    if (update.executeUpdate() != 1) {
                        c.rollback();
                        return false;
                    }
                }
                if ("cancelled".equals(to)) {
                    // Cùng transaction với UPDATE có điều kiện: hoàn kho chỉ 1 lần.
                    try (PreparedStatement items = c.prepareStatement(
                            "SELECT id_variant,quantity FROM order_items WHERE id_order=?")) {
                        items.setLong(1, id);
                        try (ResultSet r = items.executeQuery();
                                PreparedStatement stock = c.prepareStatement(
                                        "UPDATE product_variants SET stock=stock+? WHERE id=?")) {
                            while (r.next()) {
                                long variant = r.getLong(1);
                                if (r.wasNull())
                                    continue; // biến thể đã xóa, FK SET NULL
                                stock.setInt(1, r.getInt(2));
                                stock.setLong(2, variant);
                                // Bản ghi variant không còn tồn tại thì bỏ qua; không tạo tồn kho ảo.
                                stock.executeUpdate();
                            }
                        }
                    }
                }
                // Bảng đã có từ migration VNPAY; không tạo schema mới.
                try (PreparedStatement history = c.prepareStatement(
                        "INSERT INTO order_status_history(id_order,actor_user_id,old_status,new_status,reason) "
                                + "VALUES (?,?,?,?,?)")) {
                    history.setLong(1, id);
                    if (actor == null)
                        history.setNull(2, Types.BIGINT);
                    else
                        history.setLong(2, actor);
                    history.setString(3, from);
                    history.setString(4, to);
                    history.setString(5, "Thay đổi trạng thái đơn hàng");
                    history.executeUpdate();
                }
                c.commit();
                return true;
            } catch (SQLException | RuntimeException ex) {
                c.rollback();
                throw ex;
            } finally {
                try {
                    c.setAutoCommit(true);
                } catch (SQLException ignored) {
                }
            }
        }
    }

    @Override
    public List<Order> findByUser(long userId) throws SQLException {
        List<Order> list = new ArrayList<>();
        String sql = "SELECT * FROM orders WHERE id_user=? ORDER BY created_at DESC,id DESC LIMIT 100";
        try (Connection c = DataSourceProvider.getConnection(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setLong(1, userId);
            try (ResultSet r = p.executeQuery()) {
                while (r.next())
                    list.add(map(r));
            }
        }
        return list;
    }

    @Override
    public Order findByUserAndCode(long userId, String code) throws SQLException {
        String sql = "SELECT * FROM orders WHERE id_user=? AND order_code=? LIMIT 1";
        try (Connection c = DataSourceProvider.getConnection(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setLong(1, userId);
            p.setString(2, code);
            try (ResultSet r = p.executeQuery()) {
                if (!r.next())
                    return null;
                Order o = map(r);
                List<OrderItem> items = new ArrayList<>();
                try (PreparedStatement detail = c
                        .prepareStatement("SELECT * FROM order_items WHERE id_order=? ORDER BY id")) {
                    detail.setLong(1, o.getId());
                    try (ResultSet ri = detail.executeQuery()) {
                        while (ri.next()) {
                            OrderItem it = new OrderItem();
                            it.setId(ri.getLong("id"));
                            it.setIdOrder(o.getId());
                            long product = ri.getLong("id_product");
                            if (!ri.wasNull())
                                it.setIdProduct(product);
                            long variant = ri.getLong("id_variant");
                            if (!ri.wasNull())
                                it.setIdVariant(variant);
                            it.setProductName(ri.getString("product_name"));
                            it.setImage(ri.getString("image"));
                            it.setSize(ri.getString("size"));
                            it.setColor(ri.getString("color"));
                            it.setPrice(ri.getLong("price"));
                            it.setQuantity(ri.getInt("quantity"));
                            items.add(it);
                        }
                    }
                }
                o.setItems(items);
                return o;
            }
        }
    }
}
