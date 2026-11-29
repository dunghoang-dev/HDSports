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

@WebServlet("/profile")
public class ProfileServlet extends HttpServlet {
    private static final Logger LOG = Logger.getLogger(ProfileServlet.class.getName());

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        FlashUtil.consume(req);
        req.getRequestDispatcher("/WEB-INF/views/profile.jsp").forward(req, res);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws IOException {
        User sessionUser = (User) req.getSession().getAttribute(Constants.SESSION_USER);
        String action = Validator.trim(req.getParameter("action"));
        String error = null;
        try {
            User current = Database.getUserDao().findById(sessionUser.getId());
            if (current == null || !current.isActive()) {
                req.getSession().invalidate();
                res.sendRedirect(req.getContextPath() + "/login");
                return;
            }
            if ("profile".equals(action)) {
                String name = Validator.trim(req.getParameter("name"));
                String phone = Validator.trim(req.getParameter("phone"));
                if (name.isBlank() || name.length() > 150)
                    error = "Họ tên không hợp lệ";
                else if (!Validator.phoneValid(phone))
                    error = "Số điện thoại không hợp lệ";
                else {
                    Database.getUserDao().updateProfile(current.getId(), name, phone);
                    sessionUser.setName(name);
                    sessionUser.setPhone(phone);
                }
            } else if ("password".equals(action)) {
                String old = req.getParameter("oldPassword"), next = req.getParameter("newPassword");
                if (!PasswordUtil.verify(old, current.getPassword()))
                    error = "Mật khẩu cũ không đúng";
                else if (next == null || next.length() < 8)
                    error = "Mật khẩu mới phải có ít nhất 8 ký tự";
                else
                    Database.getUserDao().updatePassword(current.getId(), PasswordUtil.hash(next));
            } else
                error = "Thao tác không hợp lệ";
            FlashUtil.put(req, error == null ? "success" : "danger", error == null ? "Cập nhật thành công" : error);
        } catch (SQLException e) {
            if ("23000".equals(e.getSQLState()))
                FlashUtil.put(req, "danger", "Số điện thoại đã có người sử dụng");
            else {
                LOG.log(Level.SEVERE, "Không thể cập nhật hồ sơ", e);
                FlashUtil.put(req, "danger", "Không thể cập nhật hồ sơ");
            }
        }
        res.sendRedirect(req.getContextPath() + "/profile");
    }
}
