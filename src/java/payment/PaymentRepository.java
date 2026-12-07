package payment;

import data.driver.DataSourceProvider;
import java.sql.*;
import java.util.*;
import java.util.logging.Logger;

/** Bảng payment_transactions lưu pending, không tin dữ liệu từ client. */
public final class PaymentRepository {
    private static final Logger LOG = Logger.getLogger(PaymentRepository.class.getName());
    private PaymentRepository() {
    }

    public record Pending(long orderId, String orderCode, String ref, long amount) {
    }

    public record Status(String orderCode, String paymentStatus) {
    }

    public record Result(String code, String message) {
    }

    public static Pending findPendingByOrderCode(String code) throws SQLException {
        String sql = "SELECT p.id_order,p.txn_ref,p.amount_vnd,o.order_code FROM payment_transactions p "
                + "JOIN orders o ON o.id=p.id_order WHERE o.order_code=? AND p.status='pending' LIMIT 1";
        try (Connection c = DataSourceProvider.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, code);
            try (ResultSet r = ps.executeQuery()) {
                if (!r.next())
                    throw new SQLException("Không tìm thấy giao dịch VNPAY đang chờ");
                return new Pending(r.getLong(1), r.getString(4), r.getString(2), r.getLong(3));
            }
        }
    }

    public static Status statusByRef(String ref) throws SQLException {
        try (Connection c = DataSourceProvider.getConnection();
                PreparedStatement ps = c.prepareStatement(
                        "SELECT o.order_code,o.payment_status FROM payment_transactions p JOIN orders o ON o.id=p.id_order WHERE p.txn_ref=?")) {
            ps.setString(1, ref);
            try (ResultSet r = ps.executeQuery()) {
                return r.next() ? new Status(r.getString(1), r.getString(2)) : null;
            }
        }
    }

    private static void releaseStock(Connection c, long orderId) throws SQLException {
        try (PreparedStatement p = c.prepareStatement("SELECT id_variant,quantity FROM order_items WHERE id_order=?")) {
            p.setLong(1, orderId);
            try (ResultSet r = p.executeQuery()) {
                try (PreparedStatement update = c
                        .prepareStatement("UPDATE product_variants SET stock=stock+? WHERE id=?")) {
                    while (r.next()) {
                        long variant = r.getLong(1);
                        if (r.wasNull())
                            continue;
                        update.setInt(1, r.getInt(2));
                        update.setLong(2, variant);
                        if (update.executeUpdate() != 1)
                            throw new SQLException("Không hoàn trả được tồn kho");
                    }
                }
            }
        }
    }

    private static void recordStatus(Connection c, long orderId, String oldValue,
            String newValue, String reason) throws SQLException {
        try (PreparedStatement p = c.prepareStatement(
                "INSERT INTO order_status_history(id_order,actor_user_id,old_status,new_status,reason) "
                        + "VALUES (?,NULL,?,?,?)")) {
            p.setLong(1, orderId);
            p.setString(2, oldValue);
            p.setString(3, newValue);
            p.setString(4, reason);
            p.executeUpdate();
        }
    }

    public static Result processIpn(Map<String, String> params) throws SQLException {
        String ref = params.get("vnp_TxnRef"), amountStr = params.get("vnp_Amount");
        if (ref == null || amountStr == null)
            return new Result("01", "Order not found");
        long amount;
        try {
            amount = Long.parseLong(amountStr);
        } catch (NumberFormatException e) {
            return new Result("04", "Invalid amount");
        }
        if (amount <= 0)
            return new Result("04", "Invalid amount");
        try (Connection c = DataSourceProvider.getConnection()) {
            c.setAutoCommit(false);
            try {
                long paymentId, orderId, expected;
                String state;
                try (PreparedStatement ps = c.prepareStatement(
                        "SELECT id,id_order,amount_vnd,status FROM payment_transactions WHERE txn_ref=? FOR UPDATE")) {
                    ps.setString(1, ref);
                    try (ResultSet r = ps.executeQuery()) {
                        if (!r.next()) {
                            c.rollback();
                            return new Result("01", "Order not found");
                        }
                        paymentId = r.getLong(1);
                        orderId = r.getLong(2);
                        expected = r.getLong(3);
                        state = r.getString(4);
                    }
                }
                if (expected > Long.MAX_VALUE / 100 || amount != expected * 100) {
                    c.rollback();
                    return new Result("04", "Invalid amount");
                }
                String orderStatus, method, fulfillmentStatus;
                Timestamp expiry;
                try (PreparedStatement ps = c.prepareStatement(
                        "SELECT payment_status,payment_method,reserved_until,status FROM orders WHERE id=? FOR UPDATE")) {
                    ps.setLong(1, orderId);
                    try (ResultSet r = ps.executeQuery()) {
                        if (!r.next()) {
                            c.rollback();
                            return new Result("01", "Order not found");
                        }
                        orderStatus = r.getString(1);
                        method = r.getString(2);
                        expiry = r.getTimestamp(3);
                        fulfillmentStatus = r.getString(4);
                    }
                }
                if (!"vnpay".equals(method)) {
                    c.rollback();
                    return new Result("02", "Order already processed");
                }
                boolean success = "00".equals(params.get("vnp_ResponseCode"))
                        && "00".equals(params.get("vnp_TransactionStatus"));

                // A signed late SUCCESS after stock was released MUST NOT be discarded.
                // Reconciliation is recorded atomically, but order remains cancelled:
                // NEVER auto-ship or deduct stock again; manual QueryDR/refund is required.
                if (!"pending".equals(state)) {
                    if (success && ("expired".equals(state) || "failed".equals(state))
                            && state.equals(orderStatus) && "cancelled".equals(fulfillmentStatus)) {
                        try (PreparedStatement p = c.prepareStatement(
                                "UPDATE payment_transactions SET status='refund_required',"
                                + "vnp_transaction_no=?,vnp_response_code=?,processed_at=NOW() WHERE id=?")) {
                            p.setString(1, params.get("vnp_TransactionNo"));
                            p.setString(2, params.get("vnp_ResponseCode"));
                            p.setLong(3, paymentId);
                            p.executeUpdate();
                        }
                        try (PreparedStatement p = c.prepareStatement(
                                "UPDATE orders SET payment_status='refund_required' WHERE id=?")) {
                            p.setLong(1, orderId);
                            p.executeUpdate();
                        }
                        recordStatus(c, orderId, "cancelled", "cancelled",
                                "VNPAY xác nhận thu tiền sau khi đơn đã hủy/hoàn kho; cần đối soát và hoàn tiền thủ công");
                        c.commit();
                        LOG.warning("VNPAY LATE PAID: manual QueryDR/refund required for orderId=" + orderId);
                        return new Result("00", "Confirmed; manual refund required");
                    }
                    c.rollback();
                    return new Result("02", "Order already confirmed");
                }
                if (!"pending".equals(orderStatus) || !"pending".equals(fulfillmentStatus)
                        || expiry == null) {
                    c.rollback();
                    // Inconsistent DB state: ask gateway to retry, do not acknowledge lost money.
                    return new Result("99", "Order state requires reconciliation");
                }
                // Reservation is still held while transaction & order remain pending.
                // A valid successful IPN may arrive after the deadline but BEFORE the expiry
                // job releases stock. Accept it now and let the row locks prevent a race.
                if (success && expiry.before(new Timestamp(System.currentTimeMillis()))) {
                    LOG.warning("VNPAY paid after reservation deadline but stock still held: orderId=" + orderId);
                }
                if (!success)
                    releaseStock(c, orderId);
                try (PreparedStatement p = c.prepareStatement(
                        "UPDATE payment_transactions SET status=?,vnp_transaction_no=?,vnp_response_code=?,processed_at=NOW() WHERE id=?")) {
                    p.setString(1, success ? "paid" : "failed");
                    p.setString(2, params.get("vnp_TransactionNo"));
                    p.setString(3, params.get("vnp_ResponseCode"));
                    p.setLong(4, paymentId);
                    p.executeUpdate();
                }
                try (PreparedStatement p = c.prepareStatement(
                        "UPDATE orders SET payment_status=?,status=?,reserved_until=NULL WHERE id=?")) {
                    p.setString(1, success ? "paid" : "failed");
                    p.setString(2, success ? "pending" : "cancelled");
                    p.setLong(3, orderId);
                    p.executeUpdate();
                }
                if (!success)
                    recordStatus(c, orderId, "pending", "cancelled", "VNPAY thông báo thanh toán thất bại/hủy");
                c.commit();
                return new Result("00", "Confirm Success");
            } catch (SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            } finally {
                try {
                    c.setAutoCommit(true);
                } catch (SQLException ignored) {
                }
            }
        }
    }

    /** Hết hạn giải phóng tồn kho giao dịch pending. Gọi từ công việc mỗi phút. */
    public static int expirePending() throws SQLException {
        List<Long> ids = new ArrayList<>();
        try (Connection c = DataSourceProvider.getConnection();
                PreparedStatement p = c.prepareStatement(
                        "SELECT p.id FROM payment_transactions p JOIN orders o ON o.id=p.id_order "
                                + "WHERE p.status='pending' AND o.reserved_until < NOW() ORDER BY p.id LIMIT 40")) {
            try (ResultSet r = p.executeQuery()) {
                while (r.next())
                    ids.add(r.getLong(1));
            }
        }
        int processed = 0;
        for (long id : ids)
            if (expireOne(id))
                processed++;
        return processed;
    }

    private static boolean expireOne(long id) throws SQLException {
        try (Connection c = DataSourceProvider.getConnection()) {
            c.setAutoCommit(false);
            try {
                long orderId;
                String status;
                try (PreparedStatement p = c
                        .prepareStatement("SELECT id_order,status FROM payment_transactions WHERE id=? FOR UPDATE")) {
                    p.setLong(1, id);
                    try (ResultSet r = p.executeQuery()) {
                        if (!r.next()) {
                            c.rollback();
                            return false;
                        }
                        orderId = r.getLong(1);
                        status = r.getString(2);
                    }
                }
                if (!"pending".equals(status)) {
                    c.rollback();
                    return false;
                }
                String payment, fulfillmentStatus;
                Timestamp expiry;
                try (PreparedStatement p = c.prepareStatement(
                        "SELECT payment_status,reserved_until,status FROM orders WHERE id=? FOR UPDATE")) {
                    p.setLong(1, orderId);
                    try (ResultSet r = p.executeQuery()) {
                        if (!r.next()) {
                            c.rollback();
                            return false;
                        }
                        payment = r.getString(1);
                        expiry = r.getTimestamp(2);
                        fulfillmentStatus = r.getString(3);
                    }
                }
                if (!"pending".equals(payment) || !"pending".equals(fulfillmentStatus) || expiry == null
                        || !expiry.before(new Timestamp(System.currentTimeMillis()))) {
                    c.rollback();
                    return false;
                }
                releaseStock(c, orderId);
                try (PreparedStatement p = c.prepareStatement(
                        "UPDATE payment_transactions SET status='expired',processed_at=NOW() WHERE id=?")) {
                    p.setLong(1, id);
                    p.executeUpdate();
                }
                try (PreparedStatement p = c.prepareStatement(
                        "UPDATE orders SET payment_status='expired',status='cancelled',reserved_until=NULL WHERE id=?")) {
                    p.setLong(1, orderId);
                    p.executeUpdate();
                }
                recordStatus(c, orderId, "pending", "cancelled", "Hết thời gian giữ hàng VNPAY");
                c.commit();
                return true;
            } catch (SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            } finally {
                try {
                    c.setAutoCommit(true);
                } catch (SQLException ignored) {
                }
            }
        }
    }
}
