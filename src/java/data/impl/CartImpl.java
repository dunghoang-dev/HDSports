package data.impl;

import data.dao.CartDao;
import data.driver.DataSourceProvider;
import java.sql.*;
import java.util.*;
import model.ProductVariant;
import model.CartItem;

/** Dữ liệu sản phẩm và tồn kho lấy từ DB, không tin dữ liệu gửi từ client. */
public class CartImpl implements CartDao {
    /** Mặc định chọn variant còn hàng có id nhỏ nhất cho nút thêm nhanh. */
    @Override
    public CartItem findFirstAvailableVariant(long productId) throws SQLException {
        String sql = "SELECT v.id AS variant_id,p.id AS product_id,p.name,p.image,p.price,v.size,v.color,v.stock "
                + "FROM product_variants v JOIN products p ON p.id=v.id_product "
                + "WHERE p.id=? AND p.active=1 AND v.stock>0 ORDER BY v.id ASC LIMIT 1";
        try (Connection c = DataSourceProvider.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, productId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next())
                    return null;
                return new CartItem(rs.getLong("variant_id"), rs.getLong("product_id"),
                        rs.getString("name"), rs.getString("image"), rs.getString("size"),
                        rs.getString("color"), rs.getLong("price"), 1, rs.getInt("stock"));
            }
        }
    }

    @Override
    public CartItem findAvailableVariant(long variantId) throws SQLException {
        String sql = "SELECT v.id AS variant_id,p.id AS product_id,p.name,p.image,p.price,v.size,v.color,v.stock "
                + "FROM product_variants v JOIN products p ON p.id=v.id_product "
                + "WHERE v.id=? AND p.active=1";
        try (Connection c = DataSourceProvider.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, variantId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next())
                    return null;
                return new CartItem(rs.getLong("variant_id"), rs.getLong("product_id"),
                        rs.getString("name"), rs.getString("image"), rs.getString("size"),
                        rs.getString("color"), rs.getLong("price"), 1, rs.getInt("stock"));
            }
        }
    }

    /** Chỉ trả các biến thể của sản phẩm đang bán; stock=0 để UI khóa lựa chọn. */
    @Override
    public List<ProductVariant> listVariantsForProduct(long productId) throws SQLException {
        String sql = "SELECT v.id, v.id_product, v.size, v.color, v.color_hex, v.stock "
                + "FROM product_variants v JOIN products p ON p.id=v.id_product "
                + "WHERE p.id=? AND p.active=1 ORDER BY v.id";
        List<ProductVariant> result = new ArrayList<>();
        try (Connection c = DataSourceProvider.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, productId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ProductVariant v = new ProductVariant();
                    v.setId(rs.getLong("id"));
                    v.setIdProduct(rs.getLong("id_product"));
                    v.setSize(rs.getString("size"));
                    v.setColor(rs.getString("color"));
                    v.setColorHex(rs.getString("color_hex"));
                    v.setStock(rs.getInt("stock"));
                    result.add(v);
                }
            }
        }
        return result;
    }

}
