package filter;

import data.utils.Constants;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.security.SecureRandom;
import java.util.Base64;

public class CsrfFilter implements Filter {
    private static final SecureRandom RANDOM = new SecureRandom();

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse res = (HttpServletResponse) response;
        HttpSession session = req.getSession();
        String token = (String) session.getAttribute(Constants.CSRF_TOKEN);
        if (token == null) {
            byte[] bytes = new byte[32];
            RANDOM.nextBytes(bytes);
            token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
            session.setAttribute(Constants.CSRF_TOKEN, token);
        }
        if ("POST".equalsIgnoreCase(req.getMethod())) {
            String provided = req.getParameter("_csrf");
            if (provided == null
                    || !java.security.MessageDigest.isEqual(token.getBytes(java.nio.charset.StandardCharsets.UTF_8),
                            provided.getBytes(java.nio.charset.StandardCharsets.UTF_8))) {
                // AJAX cần JSON; không trả cả trang lỗi HTML của Tomcat vào giao diện.
                if ("XMLHttpRequest".equals(req.getHeader("X-Requested-With"))) {
                    res.setStatus(HttpServletResponse.SC_FORBIDDEN);
                    res.setContentType("application/json;charset=UTF-8");
                    res.setHeader("Cache-Control", "no-store");
                    res.getWriter().write(
                            "{\"ok\":false,\"message\":\"Phiên biểu mẫu không hợp lệ. Tải lại trang và thử lại.\"}");
                } else {
                    res.sendError(HttpServletResponse.SC_FORBIDDEN, "Biểu mẫu không hợp lệ (CSRF)");
                }
                return;
            }
        }
        chain.doFilter(request, response);
    }
}
