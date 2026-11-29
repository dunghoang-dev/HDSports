package data.dao;

import java.sql.SQLException;
import java.util.List;
import model.*;

public interface ProductDao {
    List<Product> featuredForCategory(long categoryId, int limit) throws SQLException;

    long count(CatalogFilter f) throws SQLException;

    List<Product> search(CatalogFilter f, int limit, int offset) throws SQLException;

    List<Product> suggest(String q, int limit) throws SQLException;

    Product find(long id) throws SQLException;

    List<ProductVariant> variants(long productId) throws SQLException;

    List<String> availableSizes(CatalogFilter f) throws SQLException;

    List<FilterColor> availableColors(CatalogFilter f) throws SQLException;
}
