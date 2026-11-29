package data.impl;

import data.dao.AdminCatalogDao;
import data.driver.DataSourceProvider;
import data.utils.SlugUtil;
import java.sql.*;
import java.util.*;
import model.*;

/** Mọi giá trị đầu vào được bind bằng PreparedStatement. */
public final class AdminCatalogImpl implements AdminCatalogDao {
    private static Category readCategory(ResultSet r) throws SQLException {
        Category x = new Category();
        x.setId(r.getLong("id"));
        x.setName(r.getString("name"));
        x.setSlug(r.getString("slug"));
        x.setImage(r.getString("image"));
        x.setSortOrder(r.getInt("sort_order"));
        x.setShowOnHome(r.getBoolean("show_on_home"));
        return x;
    }

    private static ProductType readType(ResultSet r) throws SQLException {
        ProductType x = new ProductType();
        x.setId(r.getLong("id"));
        x.setIdCategory(r.getLong("id_category"));
        x.setName(r.getString("name"));
        return x;
    }

    private static Brand readBrand(ResultSet r) throws SQLException {
        Brand x = new Brand();
        x.setId(r.getLong("id"));
        x.setName(r.getString("name"));
        x.setLogo(r.getString("logo"));
        x.setFeatured(r.getBoolean("is_featured"));
        return x;
    }

    private static long count(String sql, long id) throws SQLException {
        try (Connection c = DataSourceProvider.getConnection(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setLong(1, id);
            try (ResultSet r = p.executeQuery()) {
                return r.next() ? r.getLong(1) : 0;
            }
        }
    }

    @Override
    public List<Category> categories() throws SQLException {
        List<Category> list = new ArrayList<>();
        try (Connection c = DataSourceProvider.getConnection();
                PreparedStatement p = c.prepareStatement(
                        "SELECT id,name,slug,image,sort_order,show_on_home FROM categories ORDER BY sort_order,id");
                ResultSet r = p.executeQuery()) {
            while (r.next())
                list.add(readCategory(r));
        }
        return list;
    }

    @Override
    public Category category(long id) throws SQLException {
        try (Connection c = DataSourceProvider.getConnection();
                PreparedStatement p = c.prepareStatement(
                        "SELECT id,name,slug,image,sort_order,show_on_home FROM categories WHERE id=?")) {
            p.setLong(1, id);
            try (ResultSet r = p.executeQuery()) {
                return r.next() ? readCategory(r) : null;
            }
        }
    }

    private static boolean slugExists(Connection c, String slug, long ignoreId) throws SQLException {
        try (PreparedStatement p = c.prepareStatement("SELECT 1 FROM categories WHERE slug=? AND id<>?")) {
            p.setString(1, slug);
            p.setLong(2, ignoreId);
            try (ResultSet r = p.executeQuery()) {
                return r.next();
            }
        }
    }

    @Override
    public void saveCategory(Category x) throws SQLException {
        try (Connection c = DataSourceProvider.getConnection()) {
            String slug;
            if (x.getId() > 0) {
                // SỬA: giữ slug khi chỉ đổi tên, tránh phá liên kết ngoài.
                try (PreparedStatement p = c.prepareStatement("SELECT slug FROM categories WHERE id=?")) {
                    p.setLong(1, x.getId());
                    try (ResultSet r = p.executeQuery()) {
                        if (!r.next())
                            throw new SQLException("Không tìm thấy bộ môn");
                        slug = r.getString(1);
                    }
                }
            } else {
                String root = SlugUtil.fromVietnamese(x.getName());
                slug = root;
                int n = 2;
                while (slugExists(c, slug, 0))
                    slug = root + "-" + (n++);
            }
            // UNIQUE ở DB vẫn bảo vệ cạnh tranh đồng thời khi tạo slug.
            if (x.getId() > 0) {
                try (PreparedStatement p = c.prepareStatement(
                        "UPDATE categories SET name=?,image=?,sort_order=?,show_on_home=? WHERE id=?")) {
                    p.setString(1, x.getName());
                    p.setString(2, x.getImage());
                    p.setInt(3, x.getSortOrder());
                    p.setBoolean(4, x.isShowOnHome());
                    p.setLong(5, x.getId());
                    if (p.executeUpdate() != 1)
                        throw new SQLException("Bộ môn không còn tồn tại");
                }
            } else {
                try (PreparedStatement p = c.prepareStatement(
                        "INSERT INTO categories(name,slug,image,sort_order,show_on_home) VALUES(?,?,?,?,?)")) {
                    p.setString(1, x.getName());
                    p.setString(2, slug);
                    p.setString(3, x.getImage());
                    p.setInt(4, x.getSortOrder());
                    p.setBoolean(5, x.isShowOnHome());
                    p.executeUpdate();
                }
            }
        }
    }

    @Override
    public long categoryUses(long id) throws SQLException {
        return count("SELECT (SELECT COUNT(*) FROM product_types WHERE id_category=?)", id) +
                count("SELECT COUNT(*) FROM products WHERE id_category=?", id);
    }

    @Override
    public int deleteCategory(long id) throws SQLException {
        try (Connection c = DataSourceProvider.getConnection();
                PreparedStatement p = c.prepareStatement("DELETE FROM categories WHERE id=?")) {
            p.setLong(1, id);
            return p.executeUpdate();
        }
    }

    @Override
    public int homeCount() throws SQLException {
        try (Connection c = DataSourceProvider.getConnection();
                PreparedStatement p = c.prepareStatement("SELECT COUNT(*) FROM categories WHERE show_on_home=1");
                ResultSet r = p.executeQuery()) {
            return r.next() ? r.getInt(1) : 0;
        }
    }

    @Override
    public List<ProductType> types() throws SQLException {
        List<ProductType> list = new ArrayList<>();
        try (Connection c = DataSourceProvider.getConnection();
                PreparedStatement p = c.prepareStatement(
                        "SELECT id,id_category,name FROM product_types ORDER BY id_category,name,id");
                ResultSet r = p.executeQuery()) {
            while (r.next())
                list.add(readType(r));
        }
        return list;
    }

    @Override
    public ProductType type(long id) throws SQLException {
        try (Connection c = DataSourceProvider.getConnection();
                PreparedStatement p = c.prepareStatement("SELECT id,id_category,name FROM product_types WHERE id=?")) {
            p.setLong(1, id);
            try (ResultSet r = p.executeQuery()) {
                return r.next() ? readType(r) : null;
            }
        }
    }

    @Override
    public void saveType(ProductType x) throws SQLException {
        try (Connection c = DataSourceProvider.getConnection()) {
            if (x.getId() > 0) {
                try (PreparedStatement p = c
                        .prepareStatement("UPDATE product_types SET id_category=?,name=? WHERE id=?")) {
                    p.setLong(1, x.getIdCategory());
                    p.setString(2, x.getName());
                    p.setLong(3, x.getId());
                    if (p.executeUpdate() != 1)
                        throw new SQLException("Loại không còn tồn tại");
                }
            } else {
                try (PreparedStatement p = c
                        .prepareStatement("INSERT INTO product_types(id_category,name) VALUES(?,?)")) {
                    p.setLong(1, x.getIdCategory());
                    p.setString(2, x.getName());
                    p.executeUpdate();
                }
            }
        }
    }

    @Override
    public long typeUses(long id) throws SQLException {
        return count("SELECT COUNT(*) FROM products WHERE id_type=?", id);
    }

    @Override
    public int deleteType(long id) throws SQLException {
        try (Connection c = DataSourceProvider.getConnection();
                PreparedStatement p = c.prepareStatement("DELETE FROM product_types WHERE id=?")) {
            p.setLong(1, id);
            return p.executeUpdate();
        }
    }

    @Override
    public List<Brand> brands() throws SQLException {
        List<Brand> list = new ArrayList<>();
        try (Connection c = DataSourceProvider.getConnection();
                PreparedStatement p = c.prepareStatement(
                        "SELECT id,name,logo,is_featured FROM brands ORDER BY name,id");
                ResultSet r = p.executeQuery()) {
            while (r.next())
                list.add(readBrand(r));
        }
        return list;
    }

    @Override
    public Brand brand(long id) throws SQLException {
        try (Connection c = DataSourceProvider.getConnection();
                PreparedStatement p = c.prepareStatement("SELECT id,name,logo,is_featured FROM brands WHERE id=?")) {
            p.setLong(1, id);
            try (ResultSet r = p.executeQuery()) {
                return r.next() ? readBrand(r) : null;
            }
        }
    }

    @Override
    public void saveBrand(Brand x) throws SQLException {
        try (Connection c = DataSourceProvider.getConnection()) {
            if (x.getId() > 0) {
                try (PreparedStatement p = c
                        .prepareStatement("UPDATE brands SET name=?,logo=?,is_featured=? WHERE id=?")) {
                    p.setString(1, x.getName());
                    p.setString(2, x.getLogo());
                    p.setBoolean(3, x.isFeatured());
                    p.setLong(4, x.getId());
                    if (p.executeUpdate() != 1)
                        throw new SQLException("Thương hiệu không còn tồn tại");
                }
            } else {
                try (PreparedStatement p = c
                        .prepareStatement("INSERT INTO brands(name,logo,is_featured) VALUES(?,?,?)")) {
                    p.setString(1, x.getName());
                    p.setString(2, x.getLogo());
                    p.setBoolean(3, x.isFeatured());
                    p.executeUpdate();
                }
            }
        }
    }

    @Override
    public long brandUses(long id) throws SQLException {
        return count("SELECT COUNT(*) FROM products WHERE id_brand=?", id);
    }

    @Override
    public int deleteBrand(long id) throws SQLException {
        try (Connection c = DataSourceProvider.getConnection();
                PreparedStatement p = c.prepareStatement("DELETE FROM brands WHERE id=?")) {
            p.setLong(1, id);
            return p.executeUpdate();
        }
    }
}
