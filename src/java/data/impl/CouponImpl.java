package data.impl;

import data.dao.CouponDao;
import data.driver.DataSourceProvider;
import data.utils.AdminUtil;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import model.Coupon;

public class CouponImpl implements CouponDao {
    private Coupon map(ResultSet r) throws SQLException {
        Coupon x = new Coupon();
        x.setId(r.getLong("id"));
        x.setCode(r.getString("code"));
        x.setDiscountPercent(r.getInt("discount_percent"));
        long max = r.getLong("max_discount");
        x.setMaxDiscount(r.wasNull() ? null : max);
        x.setMinOrder(r.getLong("min_order"));
        Timestamp exp = r.getTimestamp("expires_at");
        x.setExpiresAt(exp == null ? null : exp.toLocalDateTime());
        x.setActive(r.getBoolean("active"));
        return x;
    }

    @Override
    public Coupon findByCode(String code) throws SQLException {
        String sql = "SELECT id,code,discount_percent,max_discount,min_order,expires_at,active FROM coupons WHERE code=?";
        try (Connection c = DataSourceProvider.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, code);
            try (ResultSet r = ps.executeQuery()) {
                return r.next() ? map(r) : null;
            }
        }
    }

    @Override
    public Coupon findById(long id) throws SQLException {
        String sql = "SELECT id,code,discount_percent,max_discount,min_order,expires_at,active FROM coupons WHERE id=?";
        try (Connection c = DataSourceProvider.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet r = ps.executeQuery()) {
                return r.next() ? map(r) : null;
            }
        }
    }

    @Override
    public List<Coupon> findAdmin(String query, String state) throws SQLException {
        StringBuilder sql = new StringBuilder(
                "SELECT id,code,discount_percent,max_discount,min_order,expires_at,active FROM coupons WHERE 1=1");
        if (!query.isBlank())
            sql.append(" AND code LIKE ? ESCAPE '!'");
        // SỬA A5: lọc theo trạng thái và thời điểm thực tế của database.
        switch (state) {
            case "active" -> sql.append(" AND active=1 AND expires_at > NOW()");
            case "expired" -> sql.append(" AND active=1 AND expires_at <= NOW()");
            case "off" -> sql.append(" AND active=0");
            default -> {
            }
        }
        sql.append(" ORDER BY id DESC");
        List<Coupon> result = new ArrayList<>();
        try (Connection c = DataSourceProvider.getConnection();
                PreparedStatement ps = c.prepareStatement(sql.toString())) {
            if (!query.isBlank())
                ps.setString(1, "%" + AdminUtil.escapeLike(query) + "%");
            try (ResultSet r = ps.executeQuery()) {
                while (r.next())
                    result.add(map(r));
            }
        }
        return result;
    }

    @Override
    public long saveAdmin(Coupon x) throws SQLException {
        boolean editing = x.getId() > 0;
        String sql = editing
                ? "UPDATE coupons SET code=?,discount_percent=?,max_discount=?,min_order=?,expires_at=?,active=? WHERE id=?"
                : "INSERT INTO coupons(code,discount_percent,max_discount,min_order,expires_at,active) VALUES(?,?,?,?,?,?)";
        try (Connection c = DataSourceProvider.getConnection();
                PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, x.getCode());
            ps.setInt(2, x.getDiscountPercent());
            if (x.getMaxDiscount() == null)
                ps.setNull(3, Types.DECIMAL);
            else
                ps.setLong(3, x.getMaxDiscount());
            ps.setLong(4, x.getMinOrder());
            ps.setTimestamp(5, Timestamp.valueOf(x.getExpiresAt()));
            ps.setBoolean(6, x.isActive());
            if (editing)
                ps.setLong(7, x.getId());
            if (ps.executeUpdate() != 1)
                throw new SQLException("Mã giảm giá không tồn tại hoặc không thể cập nhật");
            if (editing)
                return x.getId();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next())
                    return rs.getLong(1);
            }
            throw new SQLException("Không lấy được mã bản ghi mới");
        }
    }

    @Override
    public boolean setActiveAdmin(long id, boolean active) throws SQLException {
        try (Connection c = DataSourceProvider.getConnection();
                PreparedStatement ps = c.prepareStatement("UPDATE coupons SET active=? WHERE id=?")) {
            ps.setBoolean(1, active);
            ps.setLong(2, id);
            return ps.executeUpdate() == 1;
        }
    }

    @Override
    public boolean deleteAdmin(long id) throws SQLException {
        try (Connection c = DataSourceProvider.getConnection();
                PreparedStatement ps = c.prepareStatement("DELETE FROM coupons WHERE id=?")) {
            ps.setLong(1, id);
            return ps.executeUpdate() == 1;
        }
    }
}
