package controller.admin;

import data.dao.Database;
import data.dao.OrderDao;
import data.utils.AdminUtil;
import data.utils.FlashUtil;
import data.utils.OrderStatusUtil;
import data.utils.Pagination;
import data.utils.Validator;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Set;
import java.util.logging.Level;
import java.util.logging.Logger;
import model.Order;
import model.User;
import data.utils.Constants;

@WebServlet("/admin/orders")
public class AdminOrderServlet extends HttpServlet {
    private static final Logger LOG = Logger.getLogger(AdminOrderServlet.class.getName());
    private static final Set<String> STATUSES = Set.of("", "pending", "confirmed", "shipping", "completed",
            "cancelled");
    private static final int PAGE_SIZE = 10;
    private static final Set<String> METHODS = Set.of("", "cod", "vnpay");

    private static LocalDate dateOrNull(String raw) {
        if (raw == null || raw.isBlank())
            return null;
        try {
            LocalDate d = LocalDate.parse(raw);
            return d.getYear() >= 2000 && d.getYear() <= 2100 ? d : null;
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        req.setAttribute("adminPage", "orders");
        FlashUtil.consume(req);
        OrderDao dao = Database.getOrderDao();
        long id = AdminUtil.parseLong(req.getParameter("id"), 0);
        try {
            if (req.getParameter("id") != null) {
                if (id <= 0) {
                    res.sendError(404);
                    return;
                }
                Order o = dao.findById(id);
                if (o == null) {
                    res.sendError(404);
                    return;
                }
                req.setAttribute("order", o);
                req.setAttribute("nextStatuses", OrderStatusUtil.next(o.getStatus()));
                req.setAttribute("adminTitle", "Chi tiết đơn hàng");
                req.getRequestDispatcher("/WEB-INF/views/admin/order-detail.jsp").forward(req, res);
                return;
            }
            String status = AdminUtil.whitelist(req.getParameter("status"), STATUSES, "");
            String search = Validator.trim(req.getParameter("q"));
            if (search.length() > 80)
                search = search.substring(0, 80);
            // SỬA A4+: lọc ngày và phương thức có whitelist.
            String method = AdminUtil.whitelist(req.getParameter("paymentMethod"), METHODS, "");
            LocalDate from = dateOrNull(req.getParameter("fromDate"));
            LocalDate to = dateOrNull(req.getParameter("toDate"));
            if (from != null && to != null && from.isAfter(to)) {
                from = null;
                to = null;
                req.setAttribute("filterWarning", "Từ ngày phải trước hoặc bằng Đến ngày; bộ lọc ngày đã được bỏ qua.");
            }
            Pagination page = new Pagination(req.getParameter("page"),
                    dao.countAdmin(status, search, method, from, to), PAGE_SIZE);
            req.setAttribute("orders", dao.findAdmin(status, search, method, from, to,
                    PAGE_SIZE, page.getOffset()));
            req.setAttribute("pagination", page);
            req.setAttribute("filterStatus", status);
            req.setAttribute("filterQuery", search);
            req.setAttribute("filterPaymentMethod", method);
            req.setAttribute("filterFromDate", from == null ? "" : from.toString());
            req.setAttribute("filterToDate", to == null ? "" : to.toString());
            req.setAttribute("adminTitle", "Quản lý đơn hàng");
            req.getRequestDispatcher("/WEB-INF/views/admin/orders.jsp").forward(req, res);
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Lỗi đọc đơn hàng admin", e);
            throw new ServletException("Không thể tải đơn hàng", e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws IOException {
        long id = AdminUtil.parseLong(req.getParameter("id"), 0);
        String next = Validator.trim(req.getParameter("newStatus"));
        if (id <= 0 || !Set.of("confirmed", "shipping", "completed", "cancelled").contains(next)) {
            FlashUtil.put(req, "danger", "Yêu cầu cập nhật trạng thái không hợp lệ");
            res.sendRedirect(req.getContextPath() + "/admin/orders");
            return;
        }
        try {
            OrderDao dao = Database.getOrderDao();
            Order current = dao.findById(id); // Không tin fromStatus của form.
            if (current == null) {
                FlashUtil.put(req, "danger", "Không tìm thấy đơn hàng");
            } else {
                User admin = (User) req.getSession().getAttribute(Constants.SESSION_USER);
                boolean updated = dao.changeStatus(id, current.getStatus(), next, admin.getId());
                FlashUtil.put(req, updated ? "success" : "danger",
                        updated ? "Đã chuyển đơn " + current.getOrderCode() + " sang " + OrderStatusUtil.label(next)
                                : "Không thể chuyển trạng thái: đơn đã đổi hoặc không đáp ứng điều kiện thanh toán");
            }
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Lỗi cập nhật trạng thái đơn hàng", e);
            FlashUtil.put(req, "danger", "Có lỗi xảy ra, vui lòng thử lại");
        }
        res.sendRedirect(req.getContextPath() + "/admin/orders?id=" + id);
    }
}
