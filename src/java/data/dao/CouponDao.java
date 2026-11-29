package data.dao;

import java.sql.SQLException;
import java.util.List;
import model.Coupon;

public interface CouponDao {
    Coupon findByCode(String code) throws SQLException;

    Coupon findById(long id) throws SQLException;

    List<Coupon> findAdmin(String query, String state) throws SQLException;

    long saveAdmin(Coupon coupon) throws SQLException;

    boolean setActiveAdmin(long id, boolean active) throws SQLException;

    boolean deleteAdmin(long id) throws SQLException;
}
