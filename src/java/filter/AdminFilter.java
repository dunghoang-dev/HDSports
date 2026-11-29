package filter;

import data.dao.Database;
import data.utils.Constants;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;
import model.User;

/** Chặn /admin và /admin/*; không sử dụng quyền cũ từ session. */
public class AdminFilter implements Filter {
    private static final Logger LOG = Logger.getLogger(AdminFilter.class.getName());

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse res = (HttpServletResponse) response;
        HttpSession session = req.getSession(false);
        User cached = session == null ? null
                : (session.getAttribute(Constants.SESSION_USER) instanceof User u ? u : null);
        if (cached == null) {
            String path = req.getRequestURI().substring(req.getContextPath().length());
            if (!path.equals("/admin") && !path.startsWith("/admin/"))
                path = "/admin";
            String query = req.getQueryString();
            if (query != null && query.matches("[a-zA-Z0-9_=&.%-]{1,300}"))
                path += "?" + query;
            // SỬA A6: tránh redirect POST có ý định thay đổi dữ liệu sang URL hành động.
            if (!"GET".equalsIgnoreCase(req.getMethod()) && !"HEAD".equalsIgnoreCase(req.getMethod()))
                path = "/admin";
            res.sendRedirect(req.getContextPath() + "/login?returnUrl="
                    + URLEncoder.encode(path, StandardCharsets.UTF_8));
            return;
        }
        try {
            // SỬA A6: xác minh lại trạng thái và vai trò tại DB sau mỗi request.
            User current = Database.getUserDao().findById(cached.getId());
            if (current == null || !current.isActive()) {
                session.invalidate();
                res.sendError(HttpServletResponse.SC_FORBIDDEN);
                return;
            }
            if (!"admin".equals(current.getRole())) {
                session.setAttribute(Constants.SESSION_USER, withoutPassword(current));
                res.sendError(HttpServletResponse.SC_FORBIDDEN);
                return;
            }
            session.setAttribute(Constants.SESSION_USER, withoutPassword(current));
            res.setHeader("Cache-Control", "no-store");
            chain.doFilter(request, response);
        } catch (SQLException ex) {
            LOG.log(Level.SEVERE, "Không xác minh được quyền Admin", ex);
            res.sendError(HttpServletResponse.SC_SERVICE_UNAVAILABLE,
                    "Không thể xác minh quyền truy cập, vui lòng thử lại");
        }
    }

    private static User withoutPassword(User user) {
        user.setPassword(null);
        return user;
    }
}
