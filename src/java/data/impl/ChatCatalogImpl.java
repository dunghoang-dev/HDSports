package data.impl;

import data.dao.ChatCatalogDao;
import data.driver.DataSourceProvider;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** C3: chỉ đọc sản phẩm ACTIVE. Không truy cập tài khoản/đơn hàng. */
public final class ChatCatalogImpl implements ChatCatalogDao {

    /** Giới hạn số bản ghi nhằm tránh chat sử dụng quá nhiều tài nguyên. */
    @Override
    public List<Item> activeProducts() throws SQLException {
        String sql = "SELECT p.id,p.name,p.price,p.image,b.name AS brand_name, "
                + "c.name AS category_name,t.name AS type_name "
                + "FROM products p "
                + "JOIN brands b ON b.id=p.id_brand "
                + "LEFT JOIN categories c ON c.id=p.id_category "
                + "LEFT JOIN product_types t ON t.id=p.id_type "
                + "WHERE p.active=1 ORDER BY p.id DESC LIMIT 2000";
        List<Item> result = new ArrayList<>();
        try (Connection cn = DataSourceProvider.getConnection();
                PreparedStatement st = cn.prepareStatement(sql);
                ResultSet rs = st.executeQuery()) {
            while (rs.next()) {
                java.math.BigDecimal price = rs.getBigDecimal("price");
                if (price == null)
                    continue;
                result.add(new Item(rs.getLong("id"), rs.getString("name"),
                        price.longValue(), rs.getString("brand_name"),
                        rs.getString("category_name"), rs.getString("type_name"), rs.getString("image")));
            }
        }
        return result;
    }
}
