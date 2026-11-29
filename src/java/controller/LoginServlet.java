package controller;

import data.dao.Database;
import data.utils.*;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.sql.SQLException;
import java.util.logging.*;
import model.User;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {
    private static final Logger LOG = Logger.getLogger(LoginServlet.class.getName());

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        if (req.getSession(false) != null && req.getSession(false).getAttribute(Constants.SESSION_USER) != null) {
            res.sendRedirect(req.getContextPath() + "/profile");
            return;
        }
        req.setAttribute("returnUrl", UrlUtil.safeReturnUrl(req.getParameter("returnUrl")));
        FlashUtil.consume(req);
        req.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(req, res);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws IOException {
        String identifier = Validator.trim(req.getParameter("identifier"));
        if (identifier.contains("@"))
            identifier = Validator.email(identifier);
        String password = req.getParameter("password");
        String back = UrlUtil.safeReturnUrl(req.getParameter("returnUrl"));
        try {
            User user = identifier.isBlank() ? null : Database.getUserDao().findByLogin(identifier);
            // SỬA A5: kiểm tra mật khẩu trước, tránh lộ tài khoản đã bị khóa.
            if (user == null || !PasswordUtil.verify(password, user.getPassword())) {
                FlashUtil.put(req, "danger", "Thông tin đăng nhập chưa đúng");
                res.sendRedirect(req.getContextPath() + "/login?returnUrl="
                        + java.net.URLEncoder.encode(back, java.nio.charset.StandardCharsets.UTF_8));
                return;
            }
            if (!user.isActive()) {
                FlashUtil.put(req, "danger", "Tài khoản đã bị khóa");
                res.sendRedirect(req.getContextPath() + "/login?returnUrl="
                        + java.net.URLEncoder.encode(back, java.nio.charset.StandardCharsets.UTF_8));
                return;
            }
            user.setPassword(null); // Không lưu hash mật khẩu trong session
            HttpSession session = req.getSession();
            req.changeSessionId();
            session.setAttribute(Constants.SESSION_USER, user);
            FlashUtil.put(req, "success", "Đăng nhập thành công");
            res.sendRedirect(req.getContextPath() + back);
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Không thể đăng nhập", e);
            FlashUtil.put(req, "danger", "Hệ thống tạm thời không thể đăng nhập");
            res.sendRedirect(req.getContextPath() + "/login");
        }
    }
}
