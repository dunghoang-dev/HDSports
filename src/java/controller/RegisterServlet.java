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

@WebServlet("/register")
public class RegisterServlet extends HttpServlet {
    private static final Logger LOG = Logger.getLogger(RegisterServlet.class.getName());

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        FlashUtil.consume(req);
        req.getRequestDispatcher("/WEB-INF/views/register.jsp").forward(req, res);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws IOException {
        String name = Validator.trim(req.getParameter("name"));
        String email = Validator.email(req.getParameter("email"));
        String phone = Validator.trim(req.getParameter("phone"));
        String password = req.getParameter("password");
        String error = null;
        if (name.isBlank() || name.length() > 150)
            error = "Họ tên không hợp lệ";
        else if (!Validator.emailValid(email) || email.length() > 190)
            error = "Email không hợp lệ";
        else if (!Validator.phoneValid(phone))
            error = "Số điện thoại phải gồm 10 số và bắt đầu bằng 0";
        else if (password == null || password.length() < 8)
            error = "Mật khẩu phải có ít nhất 8 ký tự";
        else if (!"on".equals(req.getParameter("agree")))
            error = "Bạn cần đồng ý với chính sách bảo mật";
        if (error != null) {
            FlashUtil.put(req, "danger", error);
            res.sendRedirect(req.getContextPath() + "/register");
            return;
        }
        User u = new User();
        u.setName(name);
        u.setEmail(email);
        u.setPhone(phone);
        u.setPassword(PasswordUtil.hash(password));
        try {
            long id = Database.getUserDao().insert(u);
            u.setId(id);
            u.setPassword(null);
            u.setRole("user");
            u.setActive(true);
            HttpSession session = req.getSession();
            req.changeSessionId();
            session.setAttribute(Constants.SESSION_USER, u);
            FlashUtil.put(req, "success", "Đăng ký thành công");
            res.sendRedirect(req.getContextPath() + "/home");
        } catch (SQLException e) {
            if ("23000".equals(e.getSQLState()))
                FlashUtil.put(req, "danger", "Email hoặc số điện thoại đã được sử dụng");
            else {
                LOG.log(Level.SEVERE, "Đăng ký thất bại", e);
                FlashUtil.put(req, "danger", "Không thể tạo tài khoản lúc này");
            }
            res.sendRedirect(req.getContextPath() + "/register");
        }
    }
}
