package data.impl;

import data.dao.ContentDao;
import data.driver.DataSourceProvider;
import java.sql.*;
import java.util.*;
import model.*;

/** Nội dung tĩnh lấy từ DB, không dùng SQL tại JSP. */
public class ContentImpl implements ContentDao {
    public List<Banner> banners() throws SQLException {
        List<Banner> out = new ArrayList<>();
        try (Connection c = DataSourceProvider.getConnection();
                PreparedStatement ps = c.prepareStatement(
                        "SELECT id,title,image,link,sort_order,active FROM banners WHERE active=1 ORDER BY sort_order,id");
                ResultSet r = ps.executeQuery()) {
            while (r.next()) {
                Banner x = new Banner();
                x.setId(r.getLong(1));
                x.setTitle(r.getString(2));
                x.setImage(r.getString(3));
                x.setLink(r.getString(4));
                x.setSortOrder(r.getInt(5));
                x.setActive(r.getBoolean(6));
                out.add(x);
            }
        }
        return out;
    }

    public List<PopularSearch> popularSearches() throws SQLException {
        List<PopularSearch> out = new ArrayList<>();
        try (Connection c = DataSourceProvider.getConnection();
                PreparedStatement ps = c.prepareStatement(
                        "SELECT id,label,image,link,sort_order FROM popular_searches ORDER BY sort_order,id");
                ResultSet r = ps.executeQuery()) {
            while (r.next()) {
                PopularSearch x = new PopularSearch();
                x.setId(r.getLong(1));
                x.setLabel(r.getString(2));
                x.setImage(r.getString(3));
                x.setLink(r.getString(4));
                x.setSortOrder(r.getInt(5));
                out.add(x);
            }
        }
        return out;
    }

    public List<Testimonial> testimonials() throws SQLException {
        List<Testimonial> out = new ArrayList<>();
        try (Connection c = DataSourceProvider.getConnection();
                PreparedStatement ps = c.prepareStatement(
                        "SELECT id,customer_name,location,content,image,active FROM testimonials WHERE active=1 ORDER BY id");
                ResultSet r = ps.executeQuery()) {
            while (r.next()) {
                Testimonial x = new Testimonial();
                x.setId(r.getLong(1));
                x.setCustomerName(r.getString(2));
                x.setLocation(r.getString(3));
                x.setContent(r.getString(4));
                x.setImage(r.getString(5));
                x.setActive(r.getBoolean(6));
                out.add(x);
            }
        }
        return out;
    }

    public List<Brand> featuredBrands() throws SQLException {
        List<Brand> out = new ArrayList<>();
        try (Connection c = DataSourceProvider.getConnection();
                PreparedStatement ps = c.prepareStatement(
                        "SELECT id,name,logo,is_featured FROM brands WHERE is_featured=1 ORDER BY id");
                ResultSet r = ps.executeQuery()) {
            while (r.next()) {
                Brand x = new Brand();
                x.setId(r.getLong(1));
                x.setName(r.getString(2));
                x.setLogo(r.getString(3));
                x.setFeatured(r.getBoolean(4));
                out.add(x);
            }
        }
        return out;
    }
}
