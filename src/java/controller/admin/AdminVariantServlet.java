package controller.admin;

import data.dao.*;
import data.utils.*;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.sql.SQLException;
import java.util.Locale;
import java.util.logging.*;
import model.Product;

@WebServlet("/admin/variants")
public class AdminVariantServlet extends HttpServlet {
    private static final Logger LOG = Logger.getLogger(AdminVariantServlet.class.getName());
    private final AdminProductDao dao = Database.getAdminProductDao();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws IOException, ServletException {
        long id = AdminUtil.parseLong(req.getParameter("productId"), 0);
        try {
            Product p = id > 0 ? dao.find(id) : null;
            if (p == null) {
                res.sendError(404);
                return;
            }
            FlashUtil.consume(req);
            req.setAttribute("product", p);
            req.setAttribute("variants", dao.variants(id));
            req.setAttribute("adminPage", "products");
            req.setAttribute("adminTitle", "Biến thể sản phẩm");
            req.getRequestDispatcher("/WEB-INF/views/admin/variants.jsp").forward(req, res);
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Lỗi tải biến thể", e);
            throw new ServletException(e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws IOException {
        long pid = AdminUtil.parseLong(req.getParameter("productId"), 0);
        long id = AdminUtil.parseLong(req.getParameter("variantId"), 0);
        String action = Validator.trim(req.getParameter("action"));
        String message = "Đã cập nhật biến thể";
        boolean ok = false;
        try {
            if (pid <= 0 || dao.find(pid) == null)
                throw new IllegalArgumentException("Sản phẩm không tồn tại");
            switch (action) {
                case "add" -> {
                    String size = Validator.trim(req.getParameter("size")).toUpperCase(Locale.ROOT);
                    String color = Validator.trim(req.getParameter("color"));
                    String hex = Validator.trim(req.getParameter("colorHex"));
                    int stock = parseStock(req.getParameter("stock"));
                    if (size.isEmpty())
                        size = "FREE";
                    if (size.length() > 20 || color.isEmpty() || color.length() > 60 || !AdminUtil.validHex(hex))
                        throw new IllegalArgumentException("Size, tên màu hoặc mã màu không hợp lệ");
                    ok = dao.addVariant(pid, size, color, hex, stock);
                }
                case "stock" -> {
                    if (id <= 0)
                        throw new IllegalArgumentException("ID biến thể không hợp lệ");
                    ok = dao.updateStock(pid, id, parseStock(req.getParameter("stock")));
                }
                case "delete" -> {
                    if (id <= 0)
                        throw new IllegalArgumentException("ID biến thể không hợp lệ");
                    ok = dao.deleteVariant(pid, id);
                }
                default -> throw new IllegalArgumentException("Thao tác không hợp lệ");
            }
            if (!ok)
                message = "Không tìm thấy biến thể";
        } catch (IllegalArgumentException e) {
            message = e.getMessage();
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Lỗi thay đổi biến thể", e);
            message = e.getErrorCode() == 1062 ? "Biến thể này đã tồn tại" : "Có lỗi xảy ra, vui lòng thử lại";
        }
        FlashUtil.put(req, ok ? "success" : "danger", message);
        res.sendRedirect(req.getContextPath() + "/admin/variants?productId=" + Math.max(0, pid));
    }

    private static int parseStock(String raw) {
        if (raw == null || !raw.matches("[0-9]{1,6}"))
            throw new IllegalArgumentException("Tồn kho phải từ 0 đến 100000");
        int value = Integer.parseInt(raw);
        if (value > 100000)
            throw new IllegalArgumentException("Tồn kho tối đa 100000");
        return value;
    }
}
