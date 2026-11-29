package data.impl;

import data.dao.CategoryDao;
import data.driver.DataSourceProvider;
import java.sql.*;
import java.util.*;
import model.*;

/** Một query JOIN duy nhất; không N+1. */
public class CategoryImpl implements CategoryDao {
    @Override public List<Category> findAllWithTypes() throws SQLException {
        String sql="SELECT c.id,c.name,c.slug,c.image,c.sort_order,c.show_on_home, t.id AS type_id,t.name AS type_name "
            +"FROM categories c LEFT JOIN product_types t ON t.id_category=c.id ORDER BY c.sort_order,c.id,t.id";
        Map<Long,Category> map = new LinkedHashMap<>();
        try(Connection con = DataSourceProvider.getConnection();
                PreparedStatement ps = con.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()){
            while(rs.next()){
                long id = rs.getLong("id");
                Category c = map.get(id);
                if(c == null){
                    c = new Category();
                    c.setId(id);
                    c.setName(rs.getString("name"));
                    c.setSlug(rs.getString("slug"));
                    c.setImage(rs.getString("image"));
                    c.setSortOrder(rs.getInt("sort_order"));
                    c.setShowOnHome(rs.getBoolean("show_on_home"));
                    c.setTypes(new ArrayList<>());
                    map.put(id,c);
                }
                long tid = rs.getLong("type_id");
                if(!rs.wasNull()){
                    ProductType t=new ProductType();
                    t.setId(tid);
                    t.setIdCategory(id);
                    t.setName(rs.getString("type_name"));
                    c.getTypes().add(t);
                }
            }
        }
        return new ArrayList<>(map.values());
    }
}
