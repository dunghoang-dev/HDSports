package controller.admin;

import data.dao.*;
import data.utils.*;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.annotation.MultipartConfig;
import java.util.List;
import java.util.stream.Collectors;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.sql.SQLException;
import java.util.logging.*;
import listener.AppInit;
import model.*;

@WebServlet("/admin/categories")
@MultipartConfig(maxFileSize = 4L * 1024 * 1024, maxRequestSize = 5L * 1024 * 1024)
public final class AdminCategoryServlet extends HttpServlet {
    private static final Logger LOG = Logger.getLogger(AdminCategoryServlet.class.getName());
    private final AdminCatalogDao dao = Database.getAdminCatalogDao();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        req.setAttribute("adminPage", "categories");
        req.setAttribute("adminTitle", "Quản lý bộ môn");
        FlashUtil.consume(req);
        long id = AdminUtil.parseLong(req.getParameter("id"), 0);
        try {
            String q = Validator.trim(req.getParameter("q"));
            if (q.length() > 80)
                q = q.substring(0, 80);
            String home = AdminUtil.whitelist(req.getParameter("home"), java.util.Set.of("", "0", "1"), "");
            final String query = q.toLowerCase(java.util.Locale.ROOT);
            List<Category> filtered = dao.categories().stream()
                    .filter(c -> (query.isBlank() || c.getName().toLowerCase(java.util.Locale.ROOT).contains(query)
                            || c.getSlug().toLowerCase(java.util.Locale.ROOT).contains(query)) &&
                            (home.isBlank() || c.isShowOnHome() == "1".equals(home)))
                    .collect(Collectors.toList());
            req.setAttribute("items", filtered);
            req.setAttribute("filterQuery", q);
            req.setAttribute("filterHome", home);
            req.setAttribute("edit", id > 0 ? dao.category(id) : null);
            req.setAttribute("homeCount", dao.homeCount());
            if (id > 0 && req.getAttribute("edit") == null) {
                res.sendError(404);
                return;
            }
            req.getRequestDispatcher("/WEB-INF/views/admin/categories.jsp").forward(req, res);
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Lỗi tải bộ môn", e);
            throw new ServletException(e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws IOException {
        String action = Validator.trim(req.getParameter("action"));
        long id = AdminUtil.parseLong(req.getParameter("id"), 0);
        String newImage = null;
        try {
            if ("delete".equals(action)) {
                if (id <= 0)
                    throw new IllegalArgumentException("ID không hợp lệ");
                int updated;
                long uses = dao.categoryUses(id);
                if (uses > 0)
                    throw new IllegalArgumentException("Bộ môn này đang được dùng bởi " + uses + " loại/sản phẩm.");
                updated = dao.deleteCategory(id);
                if (updated != 1)
                    throw new IllegalArgumentException("Bản ghi không tồn tại");
            } else if ("save".equals(action)) {
                String name = Validator.trim(req.getParameter("name"));
                if (name.isEmpty() || name.length() > 120)
                    throw new IllegalArgumentException("Tên bộ môn phải dài 1 đến 120 ký tự");
                Category x = new Category();
                x.setId(id);
                x.setName(name);
                Category old = id > 0 ? dao.category(id) : null;
                if (id > 0 && old == null)
                    throw new IllegalArgumentException("Không tìm thấy bộ môn");
                try {
                    newImage = CatalogImageUtil.save(req.getPart("imageFile"), "categories");
                } catch (IllegalStateException e) {
                    throw new IllegalArgumentException("Ảnh không được vượt 3 MB");
                }
                String image = newImage != null ? newImage
                        : (old != null ? old.getImage() : "assets/images/placeholder.svg");
                x.setImage(image);
                x.setSortOrder(Validator.parseInt(req.getParameter("sortOrder"), 0));
                x.setShowOnHome("1".equals(req.getParameter("showOnHome")));
                dao.saveCategory(x);
            } else
                throw new IllegalArgumentException("Thao tác không hợp lệ");
            // SỬA: làm mới menu trang khách sau khi cập nhật database.
            AppInit.refreshMenu(getServletContext());
            FlashUtil.put(req, "success",
                    dao.homeCount() != 4
                            ? "Đã cập nhật bộ môn. Lưu ý: hiện có " + dao.homeCount()
                                    + " bộ môn trên trang chủ; thiết kế gợi ý 4."
                            : "Đã cập nhật bộ môn thành công");
        } catch (IllegalArgumentException e) {
            CatalogImageUtil.deleteIfOwned(newImage);
            FlashUtil.put(req, "danger", e.getMessage());
        } catch (ServletException | IOException e) {
            CatalogImageUtil.deleteIfOwned(newImage);
            LOG.log(Level.SEVERE, "Upload ảnh bộ môn", e);
            FlashUtil.put(req, "danger", "Không thể tải ảnh lên; kiểm tra định dạng hoặc thư mục upload");
        } catch (SQLException e) {
            CatalogImageUtil.deleteIfOwned(newImage);
            LOG.log(Level.SEVERE, "Lỗi lưu bộ môn", e);
            int code = e.getErrorCode();
            FlashUtil.put(req, "danger",
                    code == 1062 ? "Tên đã tồn tại"
                            : (code == 1451 || "23000".equals(e.getSQLState()))
                                    ? "Không thể xóa/sửa vì dữ liệu đang được sử dụng"
                                    : "Có lỗi xảy ra, vui lòng thử lại");
        }
        res.sendRedirect(req.getContextPath() + "/admin/categories" + ("save".equals(action) && id > 0 &&
                "danger".equals(req.getSession().getAttribute("flashType")) ? "?id=" + id : ""));
    }
}
