package controller.admin;

import data.dao.AdminStatsDao;
import data.dao.Database;
import data.utils.FlashUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;

@WebServlet(urlPatterns = { "/admin", "/admin/" })
public class DashboardServlet extends HttpServlet {
    private static final Logger LOG = Logger.getLogger(DashboardServlet.class.getName());

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            FlashUtil.consume(request);
            AdminStatsDao stats = Database.getAdminStatsDao();
            request.setAttribute("summary", stats.summary());
            request.setAttribute("latestOrders", stats.latestOrders());
            request.setAttribute("lowStock", stats.lowStock());
            request.setAttribute("bestSellers", stats.bestSellers());
            request.setAttribute("adminPage", "dashboard");
            request.setAttribute("adminTitle", "Tổng quan");
            request.getRequestDispatcher("/WEB-INF/views/admin/dashboard.jsp").forward(request, response);
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Không đọc được dữ liệu dashboard", e);
            throw new ServletException("Không thể hiển thị Dashboard", e);
        }
    }
}
