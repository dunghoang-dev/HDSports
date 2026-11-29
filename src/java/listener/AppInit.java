package listener;

import data.dao.Database;
import data.utils.Constants;
import data.utils.OrderStatusUtil;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebListener;
import java.sql.SQLException;
import java.util.logging.*;

@WebListener
public class AppInit implements ServletContextListener {
    private static final Logger LOG = Logger.getLogger(AppInit.class.getName());

    /** Tải lại menu sau khi quản trị thay đổi danh mục/thương hiệu về sau. */
    public static synchronized void refreshMenu(ServletContext context) throws SQLException {
        context.setAttribute(Constants.MENU_CATEGORIES, Database.getCategoryDao().findAllWithTypes());
        context.setAttribute(Constants.MENU_BRANDS, Database.getBrandDao().findAll());
    }

    @Override
    public void contextInitialized(ServletContextEvent event) {
        try {
            // SỬA A2: nhãn/màu dùng chung cho Admin và khách.
            event.getServletContext().setAttribute("orderStatusLabels", OrderStatusUtil.labels());
            event.getServletContext().setAttribute("orderStatusClasses", OrderStatusUtil.classes());
            refreshMenu(event.getServletContext());
            LOG.info("HDSports menu loaded");
        } catch (SQLException | IllegalStateException e) {
            LOG.log(Level.SEVERE, "Không tải được menu từ database hdsports", e);
            throw new IllegalStateException("Không khởi tạo được HDSports: kiểm tra MariaDB và JNDI", e);
        }
    }
}
