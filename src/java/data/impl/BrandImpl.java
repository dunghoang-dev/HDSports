package data.impl;

import data.dao.BrandDao;
import data.driver.DataSourceProvider;
import java.sql.*;
import java.util.*;
import model.Brand;

public class BrandImpl implements BrandDao {
    @Override
    public List<Brand> findAll() throws SQLException {
        List<Brand> result = new ArrayList<>();
        try (Connection con = DataSourceProvider.getConnection();
                PreparedStatement ps = con.prepareStatement("SELECT id,name,logo,is_featured FROM brands ORDER BY id");
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Brand b = new Brand();
                b.setId(rs.getLong("id"));
                b.setName(rs.getString("name"));
                b.setLogo(rs.getString("logo"));
                b.setFeatured(rs.getBoolean("is_featured"));
                result.add(b);
            }
        }
        return result;
    }
}
