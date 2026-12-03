package data.dao;

import java.sql.SQLException;
import java.util.List;

/** Interface truy vấn danh mục cho chatbot (chỉ đọc). */
public interface ChatCatalogDao {

    record Item(long id, String name, long price,
            String brand, String category, String type, String image) {
    }

    List<Item> activeProducts() throws SQLException;
}
