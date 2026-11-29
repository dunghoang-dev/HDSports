package controller.admin;

import data.dao.Database;
import data.dao.UserDao;
import data.utils.*;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.util.Set;
import java.util.logging.*;
import model.User;

@WebServlet("/admin/users")
public class AdminUserServlet extends HttpServlet {
    private static final Logger LOG = Logger.getLogger(AdminUserServlet.class.getName());
    private static final Set<String> STATES = Set.of("", "active", "locked");
    private static final int PAGE_SIZE = 10;
    private final UserDao dao = Database.getUserDao();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        req.setAttribute("adminPage", "users");
        req.setAttribute("adminTitle", "Quản lý người dùng");
        FlashUtil.consume(req);
        String query = Validator.trim(req.getParameter("q"));
        if (query.length() > 80)
            query = query.substring(0, 80);
        String state = AdminUtil.whitelist(req.getParameter("state"), STATES, "");
        try {
            Pagination page = new Pagination(req.getParameter("page"), dao.countAdmin(query, state), PAGE_SIZE);
            req.setAttribute("items", dao.findAdmin(query, state, PAGE_SIZE, page.getOffset()));
            req.setAttribute("pagination", page);
            req.setAttribute("filterQuery", query);
            req.setAttribute("filterState", state);
            req.getRequestDispatcher("/WEB-INF/views/admin/users.jsp").forward(req, res);
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Lỗi đọc danh sách users", e);
            throw new ServletException("Không thể tải người dùng", e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws IOException {
        long id = AdminUtil.parseLong(req.getParameter("id"), 0);
        String query = Validator.trim(req.getParameter("filterQuery"));
        if (query.length() > 80)
            query = query.substring(0, 80);
        String state = AdminUtil.whitelist(req.getParameter("filterState"), STATES, "");
        int page = Math.max(1, AdminUtil.parseInt(req.getParameter("filterPage"), 1));
        try {
            if (!"toggle".equals(req.getParameter("action")) || id <= 0)
                throw new IllegalArgumentException("Thao tác không hợp lệ");
            User admin = (User) req.getSession().getAttribute(Constants.SESSION_USER);
            User target = dao.findById(id);
            if (admin == null || target == null || id == admin.getId() || "admin".equals(target.getRole()))
                throw new IllegalArgumentException("Không được khóa chính mình hoặc tài khoản Admin");
            if (!dao.setActiveAdmin(id, admin.getId(), !target.isActive()))
                throw new IllegalArgumentException("Tài khoản đã thay đổi, vui lòng tải lại trang");
            FlashUtil.put(req, "success", "Đã cập nhật trạng thái tài khoản");
        } catch (IllegalArgumentException e) {
            FlashUtil.put(req, "danger", e.getMessage());
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Lỗi khóa/mở user", e);
            FlashUtil.put(req, "danger", "Có lỗi xảy ra, vui lòng thử lại");
        }
        res.sendRedirect(req.getContextPath() + "/admin/users?q=" + URLEncoder.encode(query, StandardCharsets.UTF_8)
                + "&state=" + state + "&page=" + page);
    }
}
