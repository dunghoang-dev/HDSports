package controller;

import data.dao.Database;
import data.utils.Constants;
import data.utils.Validator;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.sql.SQLException;
import java.util.logging.*;
import model.*;

@WebServlet("/order-success")
public class OrderSuccessServlet extends HttpServlet {
    private static final Logger LOG = Logger.getLogger(OrderSuccessServlet.class.getName());

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        User user = (User) req.getSession().getAttribute(Constants.SESSION_USER);
        String code = Validator.trim(req.getParameter("code"));
        if (code.isEmpty() || code.length() > 40) {
            res.sendError(404);
            return;
        }
        try {
            Order order = Database.getOrderDao().findByUserAndCode(user.getId(), code);
            if (order == null) {
                res.sendError(404);
                return;
            }
            res.setHeader("Cache-Control", "no-store");
            req.setAttribute("order", order);
            req.getRequestDispatcher("/WEB-INF/views/order-success.jsp").forward(req, res);
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Không thể tải đơn hàng", e);
            throw new ServletException(e);
        }
    }
}
