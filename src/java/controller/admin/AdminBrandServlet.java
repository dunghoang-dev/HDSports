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

@WebServlet("/admin/brands")
@MultipartConfig(maxFileSize = 4L * 1024 * 1024, maxRequestSize = 5L * 1024 * 1024)
public final class AdminBrandServlet extends HttpServlet {
    private static final Logger LOG = Logger.getLogger(AdminBrandServlet.class.getName());
    private final AdminCatalogDao dao = Database.getAdminCatalogDao();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        req.setAttribute("adminPage", "brands");
        req.setAttribute("adminTitle", "Quản lý thương hiệu");
        FlashUtil.consume(req);
        long id = AdminUtil.parseLong(req.getParameter("id"), 0);
        try {
            String q = Validator.trim(req.getParameter("q"));
            if (q.length() > 80)
                q = q.substring(0, 80);
            String featured = AdminUtil.whitelist(req.getParameter("featured"), java.util.Set.of("", "0", "1"), "");
            final String query = q.toLowerCase(java.util.Locale.ROOT);
            List<Brand> filtered = dao.brands().stream()
                    .filter(b -> (query.isBlank() || b.getName().toLowerCase(java.util.Locale.ROOT).contains(query)) &&
                            (featured.isBlank() || b.isFeatured() == "1".equals(featured)))
                    .collect(Collectors.toList());
            req.setAttribute("items", filtered);
            req.setAttribute("filterQuery", q);
            req.setAttribute("filterFeatured", featured);
            req.setAttribute("edit", id > 0 ? dao.brand(id) : null);
            if (id > 0 && req.getAttribute("edit") == null) {
                res.sendError(404);
                return;
            }
            req.getRequestDispatcher("/WEB-INF/views/admin/brands.jsp").forward(req, res);
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Lỗi tải thương hiệu", e);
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
                long uses = dao.brandUses(id);
                if (uses > 0)
                    throw new IllegalArgumentException("Thương hiệu đang được dùng bởi " + uses + " sản phẩm");
                updated = dao.deleteBrand(id);
                if (updated != 1)
                    throw new IllegalArgumentException("Bản ghi không tồn tại");
            } else if ("save".equals(action)) {
                String name = Validator.trim(req.getParameter("name"));
                if (name.isEmpty() || name.length() > 120)
                    throw new IllegalArgumentException("Tên thương hiệu phải dài 1 đến 120 ký tự");
                Brand x = new Brand();
                x.setId(id);
                x.setName(name);
                Brand old = id > 0 ? dao.brand(id) : null;
                if (id > 0 && old == null)
                    throw new IllegalArgumentException("Không tìm thấy thương hiệu");
                try {
                    newImage = CatalogImageUtil.save(req.getPart("imageFile"), "brands");
                } catch (IllegalStateException e) {
                    throw new IllegalArgumentException("Ảnh không được vượt 3 MB");
                }
                String logo = newImage != null ? newImage
                        : (old != null ? old.getLogo() : "assets/images/placeholder.svg");
                x.setLogo(logo);
                x.setFeatured("1".equals(req.getParameter("featured")));
                dao.saveBrand(x);
            } else
                throw new IllegalArgumentException("Thao tác không hợp lệ");
            // SỬA: làm mới menu trang khách sau khi cập nhật database.
            AppInit.refreshMenu(getServletContext());
            FlashUtil.put(req, "success", "Đã cập nhật thương hiệu thành công");

        } catch (IllegalArgumentException e) {
            CatalogImageUtil.deleteIfOwned(newImage);
            FlashUtil.put(req, "danger", e.getMessage());
        } catch (ServletException | IOException e) {
            CatalogImageUtil.deleteIfOwned(newImage);
            LOG.log(Level.SEVERE, "Upload logo", e);
            FlashUtil.put(req, "danger", "Không thể tải logo lên; kiểm tra định dạng hoặc thư mục upload");
        } catch (SQLException e) {
            CatalogImageUtil.deleteIfOwned(newImage);
            LOG.log(Level.SEVERE, "Lỗi lưu thương hiệu", e);
            int code = e.getErrorCode();
            FlashUtil.put(req, "danger",
                    code == 1062 ? "Tên đã tồn tại"
                            : (code == 1451 || "23000".equals(e.getSQLState()))
                                    ? "Không thể xóa/sửa vì dữ liệu đang được sử dụng"
                                    : "Có lỗi xảy ra, vui lòng thử lại");
        }
        res.sendRedirect(req.getContextPath() + "/admin/brands" + ("save".equals(action) && id > 0 &&
                "danger".equals(req.getSession().getAttribute("flashType")) ? "?id=" + id : ""));
    }
}
