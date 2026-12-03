package filter;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

public class EncodingFilter implements Filter {
    @Override
    public void doFilter(ServletRequest req, ServletResponse resp, FilterChain chain)
            throws IOException, ServletException {
        req.setCharacterEncoding("UTF-8");
        resp.setCharacterEncoding("UTF-8");

        if (resp instanceof HttpServletResponse r) {
            r.setHeader("X-Content-Type-Options", "nosniff");
        }
        chain.doFilter(req, resp);
    }
}
