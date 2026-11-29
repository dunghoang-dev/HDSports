package data.impl;

import data.dao.UserDao;
import data.driver.DataSourceProvider;
import model.User;
import java.sql.*;
import java.util.List;
import java.util.ArrayList;
import data.utils.AdminUtil;

public class UserImpl implements UserDao {
    private User map(ResultSet r) throws SQLException {
        User u = new User();
        u.setId(r.getLong("id"));
        u.setName(r.getString("name"));
        u.setEmail(r.getString("email"));
        u.setPhone(r.getString("phone"));
        u.setPassword(r.getString("password"));
        u.setRole(r.getString("role"));
        u.setActive(r.getBoolean("active"));
        Timestamp t = r.getTimestamp("created_at");
        if (t != null)
            u.setCreatedAt(t.toLocalDateTime());
        return u;
    }

    @Override
    public User findByLogin(String identifier) throws SQLException {
        String sql = "SELECT * FROM users WHERE email=? OR phone=? LIMIT 1";
        try (Connection c = DataSourceProvider.getConnection(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setString(1, identifier);
            p.setString(2, identifier);
            try (ResultSet r = p.executeQuery()) {
                return r.next() ? map(r) : null;
            }
        }
    }

    @Override
    public User findById(long id) throws SQLException {
        try (Connection c = DataSourceProvider.getConnection();
                PreparedStatement p = c.prepareStatement("SELECT * FROM users WHERE id=? LIMIT 1")) {
            p.setLong(1, id);
            try (ResultSet r = p.executeQuery()) {
                return r.next() ? map(r) : null;
            }
        }
    }

    @Override
    public long insert(User u) throws SQLException {
        String sql = "INSERT INTO users(name,email,phone,password,role,active) VALUES(?,?,?,?,'user',1)";
        try (Connection c = DataSourceProvider.getConnection();
                PreparedStatement p = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            p.setString(1, u.getName());
            p.setString(2, u.getEmail());
            p.setString(3, u.getPhone());
            p.setString(4, u.getPassword());
            p.executeUpdate();
            try (ResultSet r = p.getGeneratedKeys()) {
                if (r.next())
                    return r.getLong(1);
            }
            throw new SQLException("Không lấy được ID tài khoản");
        }
    }

    @Override
    public void updateProfile(long id, String name, String phone) throws SQLException {
        try (Connection c = DataSourceProvider.getConnection();
                PreparedStatement p = c.prepareStatement("UPDATE users SET name=?, phone=? WHERE id=? AND active=1")) {
            p.setString(1, name);
            p.setString(2, phone);
            p.setLong(3, id);
            if (p.executeUpdate() != 1)
                throw new SQLException("Tài khoản không khả dụng");
        }
    }

    @Override
    public void updatePassword(long id, String passwordHash) throws SQLException {
        try (Connection c = DataSourceProvider.getConnection();
                PreparedStatement p = c.prepareStatement("UPDATE users SET password=? WHERE id=? AND active=1")) {
            p.setString(1, passwordHash);
            p.setLong(2, id);
            if (p.executeUpdate() != 1)
                throw new SQLException("Tài khoản không khả dụng");
        }
    }

    private String adminWhere(String query, String state) {
        return " WHERE 1=1"
                + (query.isBlank() ? ""
                        : " AND (name LIKE ? ESCAPE '!' OR email LIKE ? ESCAPE '!' OR phone LIKE ? ESCAPE '!')")
                + ("active".equals(state) ? " AND active=1" : "locked".equals(state) ? " AND active=0" : "");
    }

    @Override
    public long countAdmin(String query, String state) throws SQLException {
        String sql = "SELECT COUNT(*) FROM users" + adminWhere(query, state);
        try (Connection c = DataSourceProvider.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            if (!query.isBlank())
                bindQuery(ps, query);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getLong(1);
            }
        }
    }

    private void bindQuery(PreparedStatement ps, String q) throws SQLException {
        String like = "%" + AdminUtil.escapeLike(q) + "%";
        ps.setString(1, like);
        ps.setString(2, like);
        ps.setString(3, like);
    }

    @Override
    public List<User> findAdmin(String query, String state, int limit, int offset) throws SQLException {
        String sql = "SELECT u.*, (SELECT COUNT(*) FROM orders o WHERE o.id_user=u.id) AS order_count FROM users u"
                + adminWhere(query, state) + " ORDER BY u.id DESC LIMIT ? OFFSET ?";
        List<User> users = new ArrayList<>();
        try (Connection c = DataSourceProvider.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            int index = 1;
            if (!query.isBlank()) {
                bindQuery(ps, query);
                index = 4;
            }
            ps.setInt(index, limit);
            ps.setInt(index + 1, offset);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    User u = map(rs);
                    u.setPassword(null); // Không trả về hash mật khẩu cho view admin.
                    u.setOrderCount(rs.getLong("order_count"));
                    users.add(u);
                }
            }
        }
        return users;
    }

    @Override
    public boolean setActiveAdmin(long targetUserId, long actorUserId, boolean active) throws SQLException {
        // SỬA A5: thực hiện kiểm tra quyền và cập nhật trong cùng câu SQL.
        String sql = "UPDATE users SET active=? WHERE id=? AND id<>? AND role='user' AND active<>?";
        try (Connection c = DataSourceProvider.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setBoolean(1, active);
            ps.setLong(2, targetUserId);
            ps.setLong(3, actorUserId);
            ps.setBoolean(4, active);
            return ps.executeUpdate() == 1;
        }
    }
}
