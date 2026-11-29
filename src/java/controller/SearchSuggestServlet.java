package controller;

import data.dao.Database;
import data.utils.Validator;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.sql.SQLException;
import model.Product;

@WebServlet("/search/suggest")
public class SearchSuggestServlet extends HttpServlet {
    private static String json(String s) {
        if (s == null)
            return "";
        StringBuilder b = new StringBuilder();
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            switch (c) {
                case '"' -> b.append("\\\"");
                case '\\' -> b.append("\\\\");
                case '\n' -> b.append("\\n");
                case '\r' -> b.append("\\r");
                case '\t' -> b.append("\\t");
                default -> {
                    if (c < 32)
                        b.append(String.format("\\u%04x", (int) c));
                    else
                        b.append(c);
                }
            }
        }
        return b.toString();
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        res.setContentType("application/json;charset=UTF-8");
        res.setHeader("Cache-Control", "no-store");
        String q = Validator.trim(req.getParameter("q"));
        if (q.length() < 2) {
            res.getWriter().write("[]");
            return;
        }
        if (q.length() > 100)
            q = q.substring(0, 100);
        try {
            StringBuilder out = new StringBuilder("[");
            int i = 0;
            for (Product p : Database.getProductDao().suggest(q, 4)) {
                if (i++ > 0)
                    out.append(',');
                out.append('{').append("\"name\":\"").append(json(p.getName())).append("\",\"image\":\"")
                        .append(json(p.getImage())).append("\",\"price\":").append(p.getPrice())
                        .append(",\"oldPrice\":").append(p.getOldPrice() == null ? "null" : p.getOldPrice())
                        .append(",\"link\":\"/product?id=").append(p.getId()).append("\"}");
            }
            res.getWriter().write(out.append(']').toString());
        } catch (SQLException ex) {
            getServletContext().log("Lỗi gợi ý tìm kiếm", ex);
            res.sendError(500);
        }
    }
}
