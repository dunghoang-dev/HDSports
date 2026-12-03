package controller;

import data.utils.FlashUtil;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;

@WebServlet({ "/coming-soon", "/support" })
public class ComingSoonServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        FlashUtil.consume(req);
        req.getRequestDispatcher("/WEB-INF/views/coming-soon.jsp").forward(req, res);
    }
}
