package data.impl;

import data.dao.CheckoutDao;
import data.driver.DataSourceProvider;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.*;
import model.*;

/** Server tự tính lại giá/khuyến mãi và trừ tồn kho dưới khóa FOR UPDATE. */
public class CheckoutImpl implements CheckoutDao {
    private record Snapshot(long variantId, long productId, String name, String image,
            String size, String color, long price, int quantity) {
    }

    @Override
    public String create(long userId, Cart cart, Order shipping, String couponCode) throws SQLException {
        if (userId <= 0 || cart == null || cart.isEmpty())
            throw new IllegalArgumentException("Giỏ hàng trống");
        List<CartItem> requested = new ArrayList<>(cart.getItems());
        requested.sort(Comparator.comparingLong(CartItem::getVariantId)); // khóa theo thứ tự ổn định
        if (requested.size() > 100)
            throw new IllegalArgumentException("Giỏ hàng quá nhiều dòng");
        try (Connection connection = DataSourceProvider.getConnection()) {
            connection.setAutoCommit(false);
            try {
                List<Snapshot> lines = new ArrayList<>();
                long subtotal = 0;
                String stockSql = "SELECT v.id,v.id_product,v.size,v.color,v.stock,p.name,p.image,p.price "
                        + "FROM product_variants v JOIN products p ON p.id=v.id_product "
                        + "WHERE v.id=? AND p.active=1 FOR UPDATE";
                try (PreparedStatement ps = connection.prepareStatement(stockSql)) {
                    for (CartItem item : requested) {
                        if (item.getQuantity() < 1 || item.getQuantity() > 99)
                            throw new IllegalArgumentException("Số lượng sản phẩm không hợp lệ");
                        ps.setLong(1, item.getVariantId());
                        try (ResultSet r = ps.executeQuery()) {
                            if (!r.next())
                                throw new IllegalArgumentException("Sản phẩm hoặc biến thể không còn bán");
                            int stock = r.getInt("stock");
                            if (stock < item.getQuantity())
                                throw new IllegalArgumentException(
                                        "Sản phẩm " + r.getString("name") + " không đủ tồn kho (còn " + stock + ")");
                            long price = r.getLong("price");
                            subtotal = Math.addExact(subtotal, Math.multiplyExact(price, item.getQuantity()));
                            lines.add(new Snapshot(item.getVariantId(), r.getLong("id_product"), r.getString("name"),
                                    r.getString("image"), r.getString("size"), r.getString("color"), price,
                                    item.getQuantity()));
                        }
                    }
                }
                long discount = 0;
                String normalizedCoupon = null;
                if (couponCode != null && !couponCode.isBlank()) {
                    String couponSql = "SELECT code,discount_percent,max_discount,min_order,expires_at,active "
                            + "FROM coupons WHERE code=? FOR UPDATE";
                    try (PreparedStatement ps = connection.prepareStatement(couponSql)) {
                        ps.setString(1, couponCode);
                        try (ResultSet r = ps.executeQuery()) {
                            if (!r.next() || !r.getBoolean("active") || r.getTimestamp("expires_at") == null
                                    || !r.getTimestamp("expires_at").toLocalDateTime().isAfter(LocalDateTime.now())
                                    || subtotal < r.getLong("min_order")) {
                                throw new IllegalArgumentException(
                                        "Mã giảm giá không còn hợp lệ hoặc chưa đủ điều kiện");
                            }
                            normalizedCoupon = r.getString("code");
                            long max = r.getLong("max_discount");
                            Long cap = r.wasNull() ? null : max;
                            // SỬA A5: đồng bộ công thức giảm giá nguyên, chống tràn số.
                            discount = data.utils.CouponUtil.discountAmount(subtotal, r.getInt("discount_percent"),
                                    cap);
                        }
                    }
                }
                long total = Math.subtractExact(subtotal, discount);
                String orderCode = "HD"
                        + UUID.randomUUID().toString().replace("-", "").substring(0, 20).toUpperCase(Locale.ROOT);
                String insertOrder = "INSERT INTO orders (order_code,id_user,receiver_name,receiver_phone,province,district,ward,address,note,payment_method,subtotal,discount,coupon_code,total,status,payment_status) "
                        + "VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,'pending',?)";
                long orderId;
                try (PreparedStatement ps = connection.prepareStatement(insertOrder, Statement.RETURN_GENERATED_KEYS)) {
                    int i = 1;
                    ps.setString(i++, orderCode);
                    ps.setLong(i++, userId);
                    ps.setString(i++, shipping.getReceiverName());
                    ps.setString(i++, shipping.getReceiverPhone());
                    ps.setString(i++, shipping.getProvince());
                    ps.setString(i++, shipping.getDistrict());
                    ps.setString(i++, shipping.getWard());
                    ps.setString(i++, shipping.getAddress());
                    ps.setString(i++, shipping.getNote());
                    ps.setString(i++, shipping.getPaymentMethod());
                    ps.setLong(i++, subtotal);
                    ps.setLong(i++, discount);
                    ps.setString(i++, normalizedCoupon);
                    ps.setLong(i++, total);
                    ps.setString(i, "vnpay".equals(shipping.getPaymentMethod()) ? "pending" : "unpaid");
                    if (ps.executeUpdate() != 1)
                        throw new SQLException("Không lưu được đơn hàng");
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (!keys.next())
                            throw new SQLException("Không lấy được mã ID đơn hàng");
                        orderId = keys.getLong(1);
                    }
                }
                try (PreparedStatement audit = connection.prepareStatement(
                        "INSERT INTO order_status_history(id_order,actor_user_id,old_status,new_status,reason) VALUES (?,?,NULL,'pending',?)")) {
                    audit.setLong(1, orderId);
                    audit.setLong(2, userId);
                    audit.setString(3, "vnpay".equals(shipping.getPaymentMethod())
                            ? "Khởi tạo đơn và chờ thanh toán VNPAY"
                            : "Đặt đơn COD");
                    audit.executeUpdate();
                }
                String insertItem = "INSERT INTO order_items (id_order,id_product,id_variant,product_name,image,size,color,price,quantity) VALUES (?,?,?,?,?,?,?,?,?)";
                String updateStock = "UPDATE product_variants SET stock=stock-? WHERE id=? AND stock>=?";
                try (PreparedStatement itemPs = connection.prepareStatement(insertItem);
                        PreparedStatement stockPs = connection.prepareStatement(updateStock)) {
                    for (Snapshot line : lines) {
                        int j = 1;
                        itemPs.setLong(j++, orderId);
                        itemPs.setLong(j++, line.productId());
                        itemPs.setLong(j++, line.variantId());
                        itemPs.setString(j++, line.name());
                        itemPs.setString(j++, line.image());
                        itemPs.setString(j++, line.size());
                        itemPs.setString(j++, line.color());
                        itemPs.setLong(j++, line.price());
                        itemPs.setInt(j, line.quantity());
                        if (itemPs.executeUpdate() != 1)
                            throw new SQLException("Không ghi được chi tiết đơn hàng");
                        stockPs.setInt(1, line.quantity());
                        stockPs.setLong(2, line.variantId());
                        stockPs.setInt(3, line.quantity());
                        if (stockPs.executeUpdate() != 1)
                            throw new IllegalArgumentException("Tồn kho vừa thay đổi, vui lòng thử lại");
                    }
                }
                if ("vnpay".equals(shipping.getPaymentMethod())) {
                    try (PreparedStatement reserve = connection.prepareStatement(
                            "UPDATE orders SET reserved_until=DATE_ADD(NOW(), INTERVAL 20 MINUTE) "
                                    + "WHERE id=?")) {
                        reserve.setLong(1, orderId);
                        reserve.executeUpdate();
                    }
                    try (PreparedStatement payment = connection.prepareStatement(
                            "INSERT INTO payment_transactions(id_order,txn_ref,amount_vnd,status) "
                                    + "VALUES (?,?,?,'pending')")) {
                        payment.setLong(1, orderId);
                        payment.setString(2, "VN" + java.util.UUID.randomUUID().toString().replace("-", ""));
                        payment.setLong(3, total);
                        payment.executeUpdate();
                    }
                }
                connection.commit();
                return orderCode;
            } catch (SQLException | RuntimeException ex) {
                try {
                    connection.rollback();
                } catch (SQLException rollbackError) {
                    ex.addSuppressed(rollbackError);
                }
                throw ex;
            } finally {
                // Trả connection về pool sạch transaction state.
                try {
                    connection.setAutoCommit(true);
                } catch (SQLException ignored) {
                }
            }
        }
    }
}
