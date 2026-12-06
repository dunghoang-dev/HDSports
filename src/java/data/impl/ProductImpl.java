package data.impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import data.dao.ProductDao;
import data.driver.DataSourceProvider;
import data.utils.SqlUtil;
import model.CatalogFilter;
import model.FilterColor;
import model.Product;
import model.ProductVariant;

/** Toàn bộ giá trị người dùng đều bind bằng PreparedStatement. */
public class ProductImpl implements ProductDao {
    private static final String FIELDS = "p.id,p.id_category,p.id_type,p.id_brand,p.name,p.image,p.description,p.price,p.old_price,p.gender,p.status,p.active,p.created_at,b.name AS brand_name";
    private static final String FROM = " FROM products p JOIN brands b ON b.id=p.id_brand ";

    private static Product read(ResultSet r) throws SQLException {
        Product x = new Product();
        x.setId(r.getLong("id"));
        x.setIdCategory(r.getLong("id_category"));
        x.setIdType(r.getLong("id_type"));
        x.setIdBrand(r.getLong("id_brand"));
        x.setName(r.getString("name"));
        x.setImage(r.getString("image"));
        x.setDescription(r.getString("description"));
        x.setPrice(r.getBigDecimal("price").longValue());
        java.math.BigDecimal old = r.getBigDecimal("old_price");
        x.setOldPrice(old == null ? null : old.longValue());
        x.setGender(r.getString("gender"));
        x.setStatus(r.getString("status"));
        x.setActive(r.getBoolean("active"));
        x.setBrandName(r.getString("brand_name"));
        Timestamp t = r.getTimestamp("created_at");
        if (t != null)
            x.setCreatedAt(t.toLocalDateTime());
        return x;
    }

    private static class Clause {
        final String sql;
        final List<Object> params;

        Clause(String s, List<Object> p) {
            sql = s;
            params = p;
        }
    }

    private Clause where(CatalogFilter f, boolean includeVariants) {
        StringBuilder s = new StringBuilder(" WHERE p.active=1 ");
        List<Object> args = new ArrayList<>();
        if (f.getCategoryId() != null) {
            s.append(" AND p.id_category=?");
            args.add(f.getCategoryId());
        }
        if (f.getTypeId() != null) {
            s.append(" AND p.id_type=?");
            args.add(f.getTypeId());
        }
        if (f.getBrandId() != null) {
            s.append(" AND p.id_brand=?");
            args.add(f.getBrandId());
        }
        if (!f.getGender().isEmpty()) {
            s.append(" AND (p.gender=? OR p.gender='unisex')");
            args.add(f.getGender());
        }
        if (!f.getQuery().isBlank()) {
            s.append(" AND (p.name COLLATE utf8mb4_general_ci LIKE ? ESCAPE '!' "
                    + "OR b.name COLLATE utf8mb4_general_ci LIKE ? ESCAPE '!')");
            String pattern = "%" + SqlUtil.escapedLike(f.getQuery()) + "%";
            args.add(pattern);
            args.add(pattern);
        }
        if (!f.getPrices().isEmpty()) {
            List<String> bands = new ArrayList<>();
            for (int v : f.getPrices())
                switch (v) {
                    case 1 -> bands.add("p.price < 200000");
                    case 2 -> bands.add("(p.price >= 200000 AND p.price < 500000)");
                    case 3 -> bands.add("(p.price >= 500000 AND p.price <= 1000000)");
                    case 4 -> bands.add("p.price > 1000000");
                    default -> {
                    }
                }
            if (!bands.isEmpty())
                s.append(" AND (").append(String.join(" OR ", bands)).append(")");
        }
        if (includeVariants && (!f.getSizes().isEmpty() || !f.getColors().isEmpty())) {
            // Size và màu PHẢI cùng khớp trên một biến thể, không phải hai biến thể khác
            // nhau.
            s.append(" AND EXISTS (SELECT 1 FROM product_variants v WHERE v.id_product=p.id");
            if (!f.getSizes().isEmpty()) {
                s.append(" AND v.size IN (").append(SqlUtil.placeholders(f.getSizes().size())).append(")");
                args.addAll(f.getSizes());
            }
            if (!f.getColors().isEmpty()) {
                s.append(" AND v.color IN (").append(SqlUtil.placeholders(f.getColors().size())).append(")");
                args.addAll(f.getColors());
            }
            s.append(")");
        }
        return new Clause(s.toString(), args);
    }

    private static String sorting(String sort) {
        return switch (sort) {
            case "price_asc" -> " ORDER BY p.price ASC,p.id DESC";
            case "price_desc" -> " ORDER BY p.price DESC,p.id DESC";
            case "newest" -> " ORDER BY p.created_at DESC,p.id DESC";
            default -> " ORDER BY FIELD(p.status,'hot','new','normal'),p.created_at DESC,p.id DESC";
        };
    }

    private static List<Product> executeProducts(String sql, List<Object> args) throws SQLException {
        List<Product> out = new ArrayList<>();
        try (Connection c = DataSourceProvider.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            SqlUtil.bind(ps, args);
            try (ResultSet r = ps.executeQuery()) {
                while (r.next())
                    out.add(read(r));
            }
        }
        return out;
    }

    public List<Product> featuredForCategory(long categoryId, int limit) throws SQLException {
        return executeProducts(
                "SELECT " + FIELDS + FROM + " WHERE p.active=1 AND p.id_category=?" + sorting("default") + " LIMIT ?",
                Arrays.asList(categoryId, limit));
    }

    public long count(CatalogFilter f) throws SQLException {
        Clause w = where(f, true);
        try (Connection c = DataSourceProvider.getConnection();
                PreparedStatement ps = c.prepareStatement("SELECT COUNT(*)" + FROM + w.sql)) {
            SqlUtil.bind(ps, w.params);
            try (ResultSet r = ps.executeQuery()) {
                return r.next() ? r.getLong(1) : 0;
            }
        }
    }

    public List<Product> search(CatalogFilter f, int limit, int offset) throws SQLException {
        Clause w = where(f, true);
        List<Object> args = new ArrayList<>(w.params);
        args.add(limit);
        args.add(offset);
        return executeProducts("SELECT " + FIELDS + FROM + w.sql + sorting(f.getSort()) + " LIMIT ? OFFSET ?", args);
    }

    public List<Product> suggest(String q, int limit) throws SQLException {
        CatalogFilter f = new CatalogFilter();
        f.setQuery(q);
        Clause w = where(f, false);
        List<Object> args = new ArrayList<>(w.params);
        args.add(limit);
        return executeProducts(
                "SELECT " + FIELDS + FROM + w.sql + " ORDER BY FIELD(p.status,'hot','new','normal'),p.id DESC LIMIT ?",
                args);
    }

    public Product find(long id) throws SQLException {
        List<Product> a = executeProducts("SELECT " + FIELDS + FROM + " WHERE p.active=1 AND p.id=?", List.of(id));
        return a.isEmpty() ? null : a.get(0);
    }

    public List<ProductVariant> variants(long id) throws SQLException {
        List<ProductVariant> out = new ArrayList<>();
        String sql = "SELECT v.id,v.id_product,v.size,v.color,v.color_hex,v.stock FROM product_variants v JOIN products p ON p.id=v.id_product WHERE v.id_product=? AND p.active=1 ORDER BY v.size,v.color,v.id";
        try (Connection c = DataSourceProvider.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet r = ps.executeQuery()) {
                while (r.next()) {
                    ProductVariant v = new ProductVariant();
                    v.setId(r.getLong(1));
                    v.setIdProduct(r.getLong(2));
                    v.setSize(r.getString(3));
                    v.setColor(r.getString(4));
                    v.setColorHex(r.getString(5));
                    v.setStock(r.getInt(6));
                    out.add(v);
                }
            }
        }
        return out;
    }

    public List<String> availableSizes(CatalogFilter f) throws SQLException {
        Clause w = where(f, false);
        List<String> out = new ArrayList<>();
        String sql = "SELECT DISTINCT v.size" + FROM + " JOIN product_variants v ON v.id_product=p.id" + w.sql
                + " ORDER BY v.size";
        try (Connection c = DataSourceProvider.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            SqlUtil.bind(ps, w.params);
            try (ResultSet r = ps.executeQuery()) {
                while (r.next())
                    out.add(r.getString(1));
            }
        }
        return out;
    }

    public List<FilterColor> availableColors(CatalogFilter f) throws SQLException {
        Clause w = where(f, false);
        List<FilterColor> out = new ArrayList<>();
        String sql = "SELECT v.color,MIN(v.color_hex) AS color_hex" + FROM
                + " JOIN product_variants v ON v.id_product=p.id" + w.sql + " GROUP BY v.color ORDER BY v.color";
        try (Connection c = DataSourceProvider.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            SqlUtil.bind(ps, w.params);
            try (ResultSet r = ps.executeQuery()) {
                while (r.next())
                    out.add(new FilterColor(r.getString(1), r.getString(2)));
            }
        }
        return out;
    }
}
