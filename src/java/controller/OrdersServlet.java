package controller;

import data.dao.Database;
import data.utils.*;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.sql.SQLException;
import java.util.logging.*;
import model.Order;
import model.User;

@WebServlet("/orders")
public class OrdersServlet extends HttpServlet {
    private static final Logger LOG = Logger.getLogger(OrdersServlet.class.getName());

    // SỬA A2: khách chỉ hủy đơn của chính mình đang pending, dùng chung DAO với
    // Admin.
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws IOException {
        User user = (User) req.getSession().getAttribute(Constants.SESSION_USER);
        String code = Validator.trim(req.getParameter("code"));
        try {
            Order order = code.length() > 40 ? null : Database.getOrderDao().findByUserAndCode(user.getId(), code);
            boolean ok = order != null && "pending".equals(order.getStatus())
                    && Database.getOrderDao().changeStatus(order.getId(), "pending", "cancelled", user.getId());
            FlashUtil.put(req, ok ? "success" : "danger",
                    ok ? "Đã hủy đơn hàng" : "Không thể hủy đơn này. Đơn có thể đã được xử lý hoặc là đơn VNPAY.");
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Lỗi hủy đơn của khách", e);
            FlashUtil.put(req, "danger", "Có lỗi xảy ra, vui lòng thử lại");
        }
        res.sendRedirect(req.getContextPath() + "/orders");
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        User user = (User) req.getSession().getAttribute(Constants.SESSION_USER);
        String code = Validator.trim(req.getParameter("code"));
        try {
            if (code.isEmpty()) {
                req.setAttribute("orders", Database.getOrderDao().findByUser(user.getId()));
                FlashUtil.consume(req);
                req.getRequestDispatcher("/WEB-INF/views/orders.jsp").forward(req, res);
            } else {
                if (code.length() > 40) {
                    res.sendError(404);
                    return;
                }
                Order order = Database.getOrderDao().findByUserAndCode(user.getId(), code);
                if (order == null) {
                    res.sendError(404);
                    return;
                }
                FlashUtil.consume(req);
                req.setAttribute("order", order);
                req.getRequestDispatcher("/WEB-INF/views/order-detail.jsp").forward(req, res);
            }
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Lỗi truy vấn đơn hàng", e);
            throw new ServletException(e);
        }
    }
}
