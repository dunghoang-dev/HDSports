package data.dao;

import java.sql.SQLException;
import java.util.List;
import model.Category;

public interface CategoryDao {

    List<Category> findAllWithTypes() throws SQLException;

}
