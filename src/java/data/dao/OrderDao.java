package data.dao;

import java.sql.SQLException;
import java.util.List;
import model.Order;

public interface OrderDao {
        // Admin lọc/phan trang, chi tiết, cập nhật có transaction.
        long countAdmin(String status, String keyword) throws SQLException;

        List<Order> findAdmin(String status, String keyword, int limit, int offset) throws SQLException;

        // Lọc theo các phương thức và khoảng ngày (inclusive).
        long countAdmin(String status, String keyword, String paymentMethod, java.time.LocalDate from,
                        java.time.LocalDate to) throws SQLException;

        List<Order> findAdmin(String status, String keyword, String paymentMethod, java.time.LocalDate from,
                        java.time.LocalDate to, int limit, int offset) throws SQLException;

        Order findById(long id) throws SQLException;

        boolean changeStatus(long orderId, String fromStatus, String toStatus) throws SQLException;

        boolean changeStatus(long orderId, String fromStatus, String toStatus, Long actorUserId) throws SQLException;

        List<Order> findByUser(long userId) throws SQLException;

        Order findByUserAndCode(long userId, String code) throws SQLException;
}
