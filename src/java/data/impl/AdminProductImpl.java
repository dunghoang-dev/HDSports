package data.impl;

import data.dao.AdminProductDao;
import data.driver.DataSourceProvider;
import data.utils.SqlUtil;
import java.sql.*;
import java.util.*;
import model.*;

/** DAO quản trị: không lọc active, vì Admin cần thấy cả sản phẩm đã ẩn. */
public class AdminProductImpl implements AdminProductDao {
    private static final String SELECT = "SELECT p.id,p.id_category,p.id_type,p.id_brand,p.name,p.image,"
            + "p.description,p.price,p.old_price,p.gender,p.status,p.active,p.created_at,"
            + "b.name AS brand_name,c.name AS category_name,t.name AS type_name,"
            + "COALESCE((SELECT SUM(v.stock) FROM product_variants v WHERE v.id_product=p.id),0) AS stock_total "
            + "FROM products p JOIN brands b ON b.id=p.id_brand "
            + "JOIN categories c ON c.id=p.id_category "
            + "JOIN product_types t ON t.id=p.id_type AND t.id_category=p.id_category "
            + "";

    private static Product read(ResultSet r) throws SQLException {
        Product p = new Product();
        p.setId(r.getLong("id"));
        p.setIdCategory(r.getLong("id_category"));
        p.setIdType(r.getLong("id_type"));
        p.setIdBrand(r.getLong("id_brand"));
        p.setName(r.getString("name"));
        p.setImage(r.getString("image"));
        p.setDescription(r.getString("description"));
        p.setPrice(r.getLong("price"));
        long old = r.getLong("old_price");
        p.setOldPrice(r.wasNull() ? null : old);
        p.setGender(r.getString("gender"));
        p.setStatus(r.getString("status"));
        p.setActive(r.getBoolean("active"));
        p.setBrandName(r.getString("brand_name"));
        p.setCategoryName(r.getString("category_name"));
        p.setTypeName(r.getString("type_name"));
        p.setTotalStock(r.getLong("stock_total"));
        Timestamp created = r.getTimestamp("created_at");
        if (created != null)
            p.setCreatedAt(created.toLocalDateTime());
        return p;
    }

    private static String filter(String q, long categoryId, String active, List<Object> args) {
        StringBuilder where = new StringBuilder(" WHERE 1=1");
        if (q != null && !q.isBlank()) {
            where.append(" AND p.name LIKE ? ESCAPE '!'");
            args.add("%" + SqlUtil.escapedLike(q) + "%");
        }
        if (categoryId > 0) {
            where.append(" AND p.id_category=?");
            args.add(categoryId);
        }
        if ("1".equals(active) || "0".equals(active)) {
            where.append(" AND p.active=?");
            args.add(Integer.parseInt(active));
        }
        return where.toString();
    }

    private static void bind(PreparedStatement ps, List<Object> args) throws SQLException {
        for (int i = 0; i < args.size(); i++) {
            Object item = args.get(i);
            if (item instanceof String)
                ps.setString(i + 1, (String) item);
            else if (item instanceof Integer)
                ps.setInt(i + 1, (Integer) item);
            else
                ps.setLong(i + 1, (Long) item);
        }
    }

    @Override
    public long count(String q, long cat, String active) throws SQLException {
        List<Object> args = new ArrayList<>();
        String where = filter(q, cat, active, args);
        try (Connection c = DataSourceProvider.getConnection();
                PreparedStatement ps = c.prepareStatement("SELECT COUNT(*) FROM products p" + where)) {
            bind(ps, args);
            try (ResultSet r = ps.executeQuery()) {
                return r.next() ? r.getLong(1) : 0;
            }
        }
    }

    @Override
    public List<Product> findPage(String q, long cat, String active, int limit, int offset) throws SQLException {
        List<Object> args = new ArrayList<>();
        String where = filter(q, cat, active, args);
        args.add(limit);
        args.add(offset);
        String sql = SELECT + where + " ORDER BY p.id DESC LIMIT ? OFFSET ?";
        List<Product> result = new ArrayList<>();
        try (Connection c = DataSourceProvider.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            bind(ps, args);
            try (ResultSet r = ps.executeQuery()) {
                while (r.next())
                    result.add(read(r));
            }
        }
        return result;
    }

    @Override
    public Product find(long id) throws SQLException {
        String sql = SELECT + " WHERE p.id=?";
        try (Connection c = DataSourceProvider.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet r = ps.executeQuery()) {
                return r.next() ? read(r) : null;
            }
        }
    }

    @Override
    public boolean validType(long categoryId, long typeId) throws SQLException {
        try (Connection c = DataSourceProvider.getConnection();
                PreparedStatement ps = c.prepareStatement(
                        "SELECT 1 FROM product_types WHERE id=? AND id_category=?")) {
            ps.setLong(1, typeId);
            ps.setLong(2, categoryId);
            try (ResultSet r = ps.executeQuery()) {
                return r.next();
            }
        }
    }

    @Override
    public long save(Product p) throws SQLException {
        if (p.getId() > 0) {
            String sql = "UPDATE products SET id_category=?,id_type=?,id_brand=?,name=?,image=?,"
                    + "description=?,price=?,old_price=?,gender=?,status=?,active=? WHERE id=?";
            try (Connection c = DataSourceProvider.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
                fill(ps, p);
                ps.setInt(11, p.isActive() ? 1 : 0);
                ps.setLong(12, p.getId());
                if (ps.executeUpdate() != 1)
                    throw new SQLException("Sản phẩm không còn tồn tại");
                return p.getId();
            }
        }
        String sql = "INSERT INTO products(id_category,id_type,id_brand,name,image,description,price,old_price,gender,status,active)"
                + " VALUES(?,?,?,?,?,?,?,?,?,?,?)";
        try (Connection c = DataSourceProvider.getConnection();
                PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            fill(ps, p);
            ps.setInt(11, p.isActive() ? 1 : 0);
            ps.executeUpdate();
            try (ResultSet r = ps.getGeneratedKeys()) {
                if (r.next())
                    return r.getLong(1);
            }
            throw new SQLException("Không lấy được ID sản phẩm");
        }
    }

    private static void fill(PreparedStatement ps, Product p) throws SQLException {
        ps.setLong(1, p.getIdCategory());
        ps.setLong(2, p.getIdType());
        ps.setLong(3, p.getIdBrand());
        ps.setString(4, p.getName());
        ps.setString(5, p.getImage());
        ps.setString(6, p.getDescription());
        ps.setLong(7, p.getPrice());
        if (p.getOldPrice() == null)
            ps.setNull(8, Types.DECIMAL);
        else
            ps.setLong(8, p.getOldPrice());
        ps.setString(9, p.getGender());
        ps.setString(10, p.getStatus());
    }

    @Override
    public boolean toggle(long id) throws SQLException {
        try (Connection c = DataSourceProvider.getConnection();
                PreparedStatement ps = c.prepareStatement(
                        "UPDATE products SET active=1-active WHERE id=?")) {
            ps.setLong(1, id);
            return ps.executeUpdate() == 1;
        }
    }

    @Override
    public List<ProductVariant> variants(long productId) throws SQLException {
        List<ProductVariant> list = new ArrayList<>();
        try (Connection c = DataSourceProvider.getConnection();
                PreparedStatement ps = c.prepareStatement(
                        "SELECT id,id_product,size,color,color_hex,stock FROM product_variants WHERE id_product=? ORDER BY id")) {
            ps.setLong(1, productId);
            try (ResultSet r = ps.executeQuery()) {
                while (r.next()) {
                    ProductVariant v = new ProductVariant();
                    v.setId(r.getLong("id"));
                    v.setIdProduct(r.getLong("id_product"));
                    v.setSize(r.getString("size"));
                    v.setColor(r.getString("color"));
                    v.setColorHex(r.getString("color_hex"));
                    v.setStock(r.getInt("stock"));
                    list.add(v);
                }
            }
        }
        return list;
    }

    @Override
    public boolean addVariant(long productId, String size, String color, String hex, int stock) throws SQLException {
        try (Connection c = DataSourceProvider.getConnection();
                PreparedStatement ps = c.prepareStatement(
                        "INSERT INTO product_variants(id_product,size,color,color_hex,stock) VALUES(?,?,?,?,?)")) {
            ps.setLong(1, productId);
            ps.setString(2, size);
            ps.setString(3, color);
            ps.setString(4, hex);
            ps.setInt(5, stock);
            return ps.executeUpdate() == 1;
        }
    }

    @Override
    public boolean updateStock(long productId, long id, int stock) throws SQLException {
        try (Connection c = DataSourceProvider.getConnection();
                PreparedStatement ps = c.prepareStatement(
                        "UPDATE product_variants SET stock=? WHERE id=? AND id_product=?")) {
            ps.setInt(1, stock);
            ps.setLong(2, id);
            ps.setLong(3, productId);
            return ps.executeUpdate() == 1;
        }
    }

    @Override
    public boolean deleteVariant(long productId, long id) throws SQLException {
        try (Connection c = DataSourceProvider.getConnection();
                PreparedStatement ps = c.prepareStatement(
                        "DELETE FROM product_variants WHERE id=? AND id_product=?")) {
            ps.setLong(1, id);
            ps.setLong(2, productId);
            return ps.executeUpdate() == 1;
        }
    }
}
