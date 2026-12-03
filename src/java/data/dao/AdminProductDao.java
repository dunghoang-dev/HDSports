package data.dao;

import java.sql.SQLException;
import java.util.List;
import model.Product;
import model.ProductVariant;

public interface AdminProductDao {
    long count(String query, long categoryId, String active) throws SQLException;

    List<Product> findPage(String query, long categoryId, String active, int limit, int offset) throws SQLException;

    Product find(long id) throws SQLException;

    boolean validType(long categoryId, long typeId) throws SQLException;

    long save(Product product) throws SQLException;

    boolean toggle(long id) throws SQLException;

    List<ProductVariant> variants(long productId) throws SQLException;

    boolean addVariant(long productId, String size, String color, String hex, int stock) throws SQLException;

    boolean updateStock(long productId, long variantId, int stock) throws SQLException;

    boolean deleteVariant(long productId, long variantId) throws SQLException;
}
