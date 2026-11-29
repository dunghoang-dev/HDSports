package data.dao;

import java.sql.SQLException;
import java.util.List;
import model.*;

public interface ContentDao {
    List<Banner> banners() throws SQLException;

    List<PopularSearch> popularSearches() throws SQLException;

    List<Testimonial> testimonials() throws SQLException;

    List<Brand> featuredBrands() throws SQLException;
}
