package controller;

import data.dao.Database;
import data.utils.Validator;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.sql.SQLException;
import model.*;

@WebServlet("/product")
public class ProductServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        long id = Validator.parseLong(req.getParameter("id"), 0);
        if (id <= 0) {
            res.sendError(404);
            return;
        }
        try {
            Product p = Database.getProductDao().find(id);
            if (p == null) {
                res.sendError(404);
                return;
            }
            p.setVariants(Database.getProductDao().variants(id));
            req.setAttribute("product", p);
            req.setAttribute("related", Database.getProductDao().featuredForCategory(p.getIdCategory(), 8).stream()
                    .filter(x -> x.getId() != id).limit(4).toList());

            req.getRequestDispatcher("/WEB-INF/views/product.jsp").forward(req, res);
        } catch (SQLException e) {
            getServletContext().log("Không tải được sản phẩm", e);
            throw new ServletException(e);
        }
    }
}
