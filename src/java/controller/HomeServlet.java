package controller;

import data.dao.Database;
import data.utils.FlashUtil;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.sql.SQLException;
import java.util.*;
import model.*;

@WebServlet("/home")
public class HomeServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        try {
            FlashUtil.consume(req);
            List<HomeSection> sections = new ArrayList<>();
            List<Category> cats = Database.getCategoryDao().findAllWithTypes();
            for (Category c : cats) {
                if (c.isShowOnHome() && sections.size() < 4) {
                    sections.add(new HomeSection(c, Database.getProductDao().featuredForCategory(c.getId(), 8)));
                }
            }
            req.setAttribute("sections", sections);
            req.setAttribute("banners", Database.getContentDao().banners());
            req.setAttribute("popular", Database.getContentDao().popularSearches());
            req.setAttribute("featuredBrands", Database.getContentDao().featuredBrands());
            // SỬA: Nạp lại dữ liệu cảm nhận để trang chủ hiển thị carousel.
            req.setAttribute("testimonials", Database.getContentDao().testimonials());
            req.getRequestDispatcher("/WEB-INF/views/home.jsp").forward(req, res);
        } catch (SQLException ex) {
            getServletContext().log("Không tải được trang chủ HDSports", ex);
            throw new ServletException("Lỗi tải trang chủ", ex);
        }
    }
}
