package data.dao;

import java.sql.SQLException;
import java.util.List;
import model.ProductVariant;
import model.CartItem;

public interface CartDao {
    CartItem findAvailableVariant(long variantId) throws SQLException;

    CartItem findFirstAvailableVariant(long productId) throws SQLException;

    List<ProductVariant> listVariantsForProduct(long productId) throws SQLException;
}
