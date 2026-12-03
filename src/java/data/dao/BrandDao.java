package data.dao;

import java.sql.SQLException;
import java.util.List;
import model.Brand;

public interface BrandDao {

    List<Brand> findAll() throws SQLException;

}
