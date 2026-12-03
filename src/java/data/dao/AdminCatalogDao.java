package data.dao;

import java.sql.SQLException;
import java.util.List;
import model.Brand;
import model.Category;
import model.ProductType;

/** CRUD danh mục cho quản trị, không thay thế DAO menu phía khách. */
public interface AdminCatalogDao {
    List<Category> categories() throws SQLException;

    Category category(long id) throws SQLException;

    void saveCategory(Category item) throws SQLException;

    int deleteCategory(long id) throws SQLException;

    long categoryUses(long id) throws SQLException;

    int homeCount() throws SQLException;

    List<ProductType> types() throws SQLException;

    ProductType type(long id) throws SQLException;

    void saveType(ProductType item) throws SQLException;

    int deleteType(long id) throws SQLException;

    long typeUses(long id) throws SQLException;

    List<Brand> brands() throws SQLException;

    Brand brand(long id) throws SQLException;

    void saveBrand(Brand item) throws SQLException;

    int deleteBrand(long id) throws SQLException;

    long brandUses(long id) throws SQLException;
}
