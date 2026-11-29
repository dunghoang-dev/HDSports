package controller.admin;

import data.dao.*;
import data.utils.*;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import java.util.List;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.stream.Collectors;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.sql.SQLException;
import java.util.logging.*;
import listener.AppInit;
import model.*;

@WebServlet("/admin/types")
public final class AdminTypeServlet extends HttpServlet {
    private static final Logger LOG = Logger.getLogger(AdminTypeServlet.class.getName());
    private static final int PAGE_SIZE = 10;
    private final AdminCatalogDao dao = Database.getAdminCatalogDao();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        req.setAttribute("adminPage", "types");
        req.setAttribute("adminTitle", "Quản lý loại sản phẩm");
        FlashUtil.consume(req);
        long id = AdminUtil.parseLong(req.getParameter("id"), 0);
        try {
            String q = Validator.trim(req.getParameter("q"));
            if (q.length() > 80)
                q = q.substring(0, 80);
            long categoryId = Math.max(0, AdminUtil.parseLong(req.getParameter("categoryId"), 0));
            final String query = q.toLowerCase(java.util.Locale.ROOT);
            List<ProductType> filtered = dao.types().stream()
                    .filter(t -> (query.isBlank() || t.getName().toLowerCase(java.util.Locale.ROOT).contains(query)) &&
                            (categoryId == 0 || t.getIdCategory() == categoryId))
                    .collect(Collectors.toList());
            // SỬA: Phân trang sau khi lọc, vì danh sách loại sản phẩm nhỏ.
            Pagination pagination = new Pagination(req.getParameter("page"), filtered.size(), PAGE_SIZE);
            int start = pagination.getOffset();
            int end = Math.min(start + PAGE_SIZE, filtered.size());
            req.setAttribute("pagination", pagination);
            req.setAttribute("items", filtered.subList(start, end));
            req.setAttribute("filterQuery", q);
            req.setAttribute("filterCategoryId", categoryId);
            req.setAttribute("edit", id > 0 ? dao.type(id) : null);
            req.setAttribute("categories", dao.categories());
            if (id > 0 && req.getAttribute("edit") == null) {
                res.sendError(404);
                return;
            }
            req.getRequestDispatcher("/WEB-INF/views/admin/types.jsp").forward(req, res);
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Lỗi tải loại sản phẩm", e);
            throw new ServletException(e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws IOException {
        String action = Validator.trim(req.getParameter("action"));
        long id = AdminUtil.parseLong(req.getParameter("id"), 0);
        try {
            if ("delete".equals(action)) {
                if (id <= 0)
                    throw new IllegalArgumentException("ID không hợp lệ");
                int updated;
                long uses = dao.typeUses(id);
                if (uses > 0)
                    throw new IllegalArgumentException("Loại đang được dùng bởi " + uses + " sản phẩm");
                updated = dao.deleteType(id);
                if (updated != 1)
                    throw new IllegalArgumentException("Bản ghi không tồn tại");
            } else if ("save".equals(action)) {
                String name = Validator.trim(req.getParameter("name"));
                if (name.isEmpty() || name.length() > 140)
                    throw new IllegalArgumentException("Tên loại sản phẩm phải dài 1 đến 140 ký tự");
                ProductType x = new ProductType();
                x.setId(id);
                x.setName(name);
                x.setIdCategory(AdminUtil.parseLong(req.getParameter("categoryId"), 0));
                if (x.getIdCategory() <= 0 || dao.category(x.getIdCategory()) == null)
                    throw new IllegalArgumentException("Vui lòng chọn bộ môn hợp lệ");
                dao.saveType(x);
            } else
                throw new IllegalArgumentException("Thao tác không hợp lệ");
            // SỬA: làm mới menu trang khách sau khi cập nhật database.
            AppInit.refreshMenu(getServletContext());
            FlashUtil.put(req, "success", "Đã cập nhật loại sản phẩm thành công");

        } catch (IllegalArgumentException e) {
            FlashUtil.put(req, "danger", e.getMessage());
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Lỗi lưu loại sản phẩm", e);
            int code = e.getErrorCode();
            FlashUtil.put(req, "danger",
                    code == 1062 ? "Tên đã tồn tại"
                            : (code == 1451 || "23000".equals(e.getSQLState()))
                                    ? "Không thể xóa/sửa vì dữ liệu đang được sử dụng"
                                    : "Có lỗi xảy ra, vui lòng thử lại");
        }
        // SỬA: Giữ bộ lọc và trang hiện tại sau khi thao tác POST.
        String q = Validator.trim(req.getParameter("filterQuery"));
        if (q.length() > 80)
            q = q.substring(0, 80);
        long categoryFilter = Math.max(0, AdminUtil.parseLong(req.getParameter("filterCategoryId"), 0));
        int page = Math.max(1, Validator.parseInt(req.getParameter("filterPage"), 1));
        String url = req.getContextPath() + "/admin/types?q="
                + URLEncoder.encode(q, StandardCharsets.UTF_8)
                + "&categoryId=" + categoryFilter + "&page=" + page;
        if ("save".equals(action) && id > 0
                && "danger".equals(req.getSession().getAttribute("flashType"))) {
            url += "&id=" + id;
        }
        res.sendRedirect(url);
    }
}
