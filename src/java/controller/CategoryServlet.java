package controller;

import data.dao.Database;
import data.utils.*;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.util.*;
import model.*;

@WebServlet("/category")
public class CategoryServlet extends HttpServlet {
    private static final int PAGE_SIZE = 12;

    private static Long positive(String s) {
        long v = Validator.parseLong(s, 0);
        return v > 0 ? v : null;
    }

    private static List<String> strings(String[] raw) {
        LinkedHashSet<String> out = new LinkedHashSet<>();
        if (raw != null)
            for (String s : raw) {
                s = Validator.trim(s);
                if (!s.isEmpty() && s.length() <= 60)
                    out.add(s);
                if (out.size() >= 20)
                    break;
            }
        return new ArrayList<>(out);
    }

    private static List<Integer> prices(String[] raw) {
        LinkedHashSet<Integer> out = new LinkedHashSet<>();
        if (raw != null)
            for (String s : raw) {
                int x = Validator.parseInt(s, 0);
                if (x >= 1 && x <= 4)
                    out.add(x);
            }
        return new ArrayList<>(out);
    }

    private static void append(StringBuilder b, String key, String value) {
        if (value == null || value.isBlank())
            return;
        b.append('&').append(key).append('=').append(URLEncoder.encode(value, StandardCharsets.UTF_8));
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        CatalogFilter f = new CatalogFilter();
        f.setCategoryId(positive(req.getParameter("id")));
        f.setTypeId(positive(req.getParameter("type")));
        f.setBrandId(positive(req.getParameter("brand")));
        String gender = Validator.trim(req.getParameter("gender"));
        if (gender.equals("male") || gender.equals("female"))
            f.setGender(gender);
        String q = Validator.trim(req.getParameter("q"));
        if (q.length() > 100)
            q = q.substring(0, 100);
        f.setQuery(q);
        String sort = Validator.trim(req.getParameter("sort"));
        if (Set.of("price_asc", "price_desc", "newest").contains(sort))
            f.setSort(sort);
        f.setSizes(strings(req.getParameterValues("size")));
        f.setColors(strings(req.getParameterValues("color")));
        f.setPrices(prices(req.getParameterValues("price")));
        int page = Math.max(1, Validator.parseInt(req.getParameter("page"), 1));
        f.setPage(page);
        try {
            long total = Database.getProductDao().count(f);
            int pages = (int) Math.max(1, (total + PAGE_SIZE - 1) / PAGE_SIZE);
            page = Math.min(page, pages);
            f.setPage(page);
            List<Product> products = Database.getProductDao().search(f, PAGE_SIZE, (page - 1) * PAGE_SIZE);
            // Các lựa chọn size/màu lấy theo phạm vi bộ môn/brand/gender/query; không N+1.
            CatalogFilter scope = new CatalogFilter();
            scope.setCategoryId(f.getCategoryId());
            scope.setTypeId(f.getTypeId());
            scope.setBrandId(f.getBrandId());
            scope.setGender(f.getGender());
            scope.setQuery(f.getQuery());
            req.setAttribute("availableSizes", Database.getProductDao().availableSizes(scope));
            req.setAttribute("availableColors", Database.getProductDao().availableColors(scope));
            String heading = "Tất cả sản phẩm";
            if (f.getCategoryId() != null) {
                for (Category c : Database.getCategoryDao().findAllWithTypes())
                    if (c.getId() == f.getCategoryId()) {
                        heading = c.getName();
                        if (f.getTypeId() != null)
                            for (ProductType t : c.getTypes())
                                if (t.getId() == f.getTypeId())
                                    heading += " / " + t.getName();
                        break;
                    }
            } else if (f.getBrandId() != null) {
                for (Brand b : Database.getBrandDao().findAll())
                    if (b.getId() == f.getBrandId()) {
                        heading = "Thương hiệu " + b.getName();
                        break;
                    }
            } else if (!f.getGender().isBlank())
                heading = f.getGender().equals("male") ? "Sản phẩm Nam" : "Sản phẩm Nữ";
            if (!q.isBlank())
                heading += " · " + q;
            StringBuilder query = new StringBuilder();
            if (f.getCategoryId() != null)
                append(query, "id", f.getCategoryId().toString());
            if (f.getTypeId() != null)
                append(query, "type", f.getTypeId().toString());
            if (f.getBrandId() != null)
                append(query, "brand", f.getBrandId().toString());
            append(query, "gender", f.getGender());
            append(query, "q", f.getQuery());
            for (String s : f.getSizes())
                append(query, "size", s);
            for (String s : f.getColors())
                append(query, "color", s);
            for (Integer x : f.getPrices())
                append(query, "price", x.toString());
            if (!f.getSort().equals("default"))
                append(query, "sort", f.getSort());
            List<Integer> numbers = new ArrayList<>();
            for (int n = Math.max(1, page - 2); n <= Math.min(pages, page + 2); n++)
                numbers.add(n);
            req.setAttribute("f", f);
            req.setAttribute("heading", heading);
            req.setAttribute("products", products);
            req.setAttribute("total", total);
            req.setAttribute("pages", pages);
            req.setAttribute("pageNumbers", numbers);
            req.setAttribute("querySuffix", query.toString());
            req.getRequestDispatcher("/WEB-INF/views/category.jsp").forward(req, res);
        } catch (SQLException ex) {
            getServletContext().log("Lỗi tải danh mục", ex);
            throw new ServletException(ex);
        }
    }
}
