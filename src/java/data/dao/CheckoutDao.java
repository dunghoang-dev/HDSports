package data.dao;

import java.sql.SQLException;
import model.Cart;
import model.Order;

/** Ghi một đơn hàng hoàn chỉnh trong duy nhất một JDBC transaction. */
public interface CheckoutDao {

    String create(long userId, Cart cart, Order shipping, String couponCode) throws SQLException;

}
