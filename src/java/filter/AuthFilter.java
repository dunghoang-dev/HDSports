package filter;

import data.dao.Database;
import data.utils.Constants;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;
import model.User;

/**
 * Kiểm tra tài khoản ngay tại DB để tài khoản bị khóa mất quyền trên session
 * cũ.
 */
public class AuthFilter implements Filter {
    private static final Logger LOG = Logger.getLogger(AuthFilter.class.getName());

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse res = (HttpServletResponse) response;
        HttpSession session = req.getSession(false);
        User cached = session == null ? null
                : (session.getAttribute(Constants.SESSION_USER) instanceof User u ? u : null);

        if (cached != null) {
            try {
                // SỬA A6: không chỉ tin active ở session; đọc từ DB cho mỗi request bảo vệ.
                User current = Database.getUserDao().findById(cached.getId());
                if (current != null && current.isActive()) {
                    // Đồng bộ dữ liệu không nhạy cảm; tuyệt đối không lưu mật khẩu vào session.
                    current.setPassword(null);
                    session.setAttribute(Constants.SESSION_USER, current);
                    chain.doFilter(request, response);
                    return;
                }
                session.invalidate();
            } catch (SQLException ex) {
                LOG.log(Level.SEVERE, "Không xác minh được trạng thái tài khoản", ex);
                res.sendError(HttpServletResponse.SC_SERVICE_UNAVAILABLE,
                        "Không thể xác minh tài khoản, vui lòng thử lại");
                return;
            }
        }

        if ("XMLHttpRequest".equals(req.getHeader("X-Requested-With"))) {
            res.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            res.setContentType("application/json;charset=UTF-8");
            res.getWriter().write("{\"ok\":false,\"message\":\"Vui lòng đăng nhập để tiếp tục\"}");
            return;
        }
        String path = req.getRequestURI().substring(req.getContextPath().length());
        String query = req.getQueryString();
        if (query != null && !query.isBlank())
            path += "?" + query;
        if (!"GET".equalsIgnoreCase(req.getMethod()) && !"HEAD".equalsIgnoreCase(req.getMethod()))
            path = "/cart";
        res.sendRedirect(req.getContextPath() + "/login?returnUrl="
                + URLEncoder.encode(path, StandardCharsets.UTF_8));
    }
}
