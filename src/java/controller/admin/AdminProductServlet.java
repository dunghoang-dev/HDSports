package controller.admin;

import data.dao.*;
import data.utils.*;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.sql.SQLException;
import java.util.*;
import java.util.logging.*;
import model.*;

@WebServlet("/admin/products")
@MultipartConfig(fileSizeThreshold = 0, maxFileSize = 5L * 1024 * 1024, maxRequestSize = 6L * 1024 * 1024)
public class AdminProductServlet extends HttpServlet {
    private static final Logger LOG = Logger.getLogger(AdminProductServlet.class.getName());
    private static final Set<String> GENDERS = Set.of("male", "female", "unisex");
    private static final Set<String> STATUSES = Set.of("normal", "new", "hot");
    private static final Set<String> ACTIVE = Set.of("", "0", "1");
    private final AdminProductDao dao = Database.getAdminProductDao();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        req.setAttribute("adminPage", "products");
        FlashUtil.consume(req);
        try {
            if ("new".equals(req.getParameter("action")) || req.getParameter("id") != null) {
                long id = AdminUtil.parseLong(req.getParameter("id"), 0);
                Product p;
                if ("new".equals(req.getParameter("action"))) {
                    p = new Product();
                    p.setActive(true);
                    p.setGender("unisex");
                    p.setStatus("normal");
                } else {
                    if (id <= 0 || (p = dao.find(id)) == null) {
                        res.sendError(404);
                        return;
                    }
                }
                HttpSession session = req.getSession(false);
                if (session != null) {
                    Object draft = session.getAttribute("adminProductDraft");
                    if (draft instanceof Product) {
                        p = (Product) draft;
                        session.removeAttribute("adminProductDraft");
                    }
                }
                req.setAttribute("product", p);
                req.setAttribute("categories", Database.getCategoryDao().findAllWithTypes());
                req.setAttribute("brands", Database.getBrandDao().findAll());
                req.setAttribute("adminTitle", id > 0 ? "Sửa sản phẩm" : "Thêm sản phẩm");
                req.getRequestDispatcher("/WEB-INF/views/admin/product-form.jsp").forward(req, res);
                return;
            }
            String q = Validator.trim(req.getParameter("q"));
            if (q.length() > 80)
                q = q.substring(0, 80);
            long categoryId = Math.max(0, AdminUtil.parseLong(req.getParameter("categoryId"), 0));
            String active = AdminUtil.whitelist(req.getParameter("active"), ACTIVE, "");
            Pagination pagination = new Pagination(req.getParameter("page"), dao.count(q, categoryId, active), 10);
            req.setAttribute("products", dao.findPage(q, categoryId, active, 10, pagination.getOffset()));
            req.setAttribute("pagination", pagination);
            req.setAttribute("categories", Database.getCategoryDao().findAllWithTypes());
            req.setAttribute("filterQuery", q);
            req.setAttribute("filterCategory", categoryId);
            req.setAttribute("filterActive", active);
            req.setAttribute("adminTitle", "Quản lý sản phẩm");
            req.getRequestDispatcher("/WEB-INF/views/admin/products.jsp").forward(req, res);
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Lỗi tải sản phẩm Admin", e);
            throw new ServletException(e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws IOException, ServletException {
        String action = Validator.trim(req.getParameter("action"));
        long id = AdminUtil.parseLong(req.getParameter("id"), 0);
        if ("toggle".equals(action)) {
            try {
                boolean ok = id > 0 && dao.toggle(id);
                FlashUtil.put(req, ok ? "success" : "danger",
                        ok ? "Đã cập nhật hiển thị sản phẩm" : "Không tìm thấy sản phẩm");
            } catch (SQLException e) {
                LOG.log(Level.SEVERE, "Lỗi ẩn/hiện sản phẩm", e);
                FlashUtil.put(req, "danger", "Có lỗi xảy ra, vui lòng thử lại");
            }
            res.sendRedirect(req.getContextPath() + "/admin/products");
            return;
        }
        if (!"save".equals(action)) {
            res.sendError(400);
            return;
        }
        Product p = new Product();
        p.setId(id);
        p.setName(Validator.trim(req.getParameter("name")));
        p.setIdCategory(AdminUtil.parseLong(req.getParameter("categoryId"), 0));
        p.setIdType(AdminUtil.parseLong(req.getParameter("typeId"), 0));
        p.setIdBrand(AdminUtil.parseLong(req.getParameter("brandId"), 0));
        p.setDescription(Validator.trim(req.getParameter("description")));
        p.setGender(Validator.trim(req.getParameter("gender")));
        p.setStatus(Validator.trim(req.getParameter("status")));
        p.setActive(id <= 0 || "1".equals(req.getParameter("active")));
        String rawPrice = Validator.trim(req.getParameter("price"));
        String rawOld = Validator.trim(req.getParameter("oldPrice"));
        String error = null;
        if (!rawPrice.matches("[0-9]{1,9}"))
            error = "Giá bán phải từ 0 đến 999.999.999";
        else
            p.setPrice(Long.parseLong(rawPrice));
        if (error == null && !rawOld.isEmpty()) {
            if (!rawOld.matches("[0-9]{1,9}"))
                error = "Giá cũ phải là số nguyên hợp lệ";
            else {
                p.setOldPrice(Long.parseLong(rawOld));
                if (p.getOldPrice() <= p.getPrice())
                    error = "Giá cũ phải lớn hơn giá bán";
            }
        }
        if (error == null && (p.getName().isEmpty() || p.getName().length() > 220))
            error = "Tên sản phẩm phải dài từ 1 đến 220 ký tự";
        if (error == null && (p.getIdCategory() <= 0 || p.getIdType() <= 0 || p.getIdBrand() <= 0))
            error = "Vui lòng chọn bộ môn, loại và thương hiệu";
        if (error == null && !GENDERS.contains(p.getGender()))
            error = "Giới tính không hợp lệ";
        if (error == null && !STATUSES.contains(p.getStatus()))
            error = "Nhãn sản phẩm không hợp lệ";
        Product existing = null;
        try {
            if (error == null && !dao.validType(p.getIdCategory(), p.getIdType()))
                error = "Loại sản phẩm không thuộc bộ môn đã chọn";
            if (id > 0) {
                existing = dao.find(id);
                if (existing == null)
                    error = "Sản phẩm không tồn tại";
            }
            if (error == null) {
                // Bảng products.image NOT NULL, ảnh mặc định dành cho sản phẩm mới.
                p.setImage(existing != null ? existing.getImage() : "assets/images/placeholder.svg");
                Part image;
                try {
                    image = req.getPart("productImage");
                } catch (IllegalStateException e) {
                    FlashUtil.put(req, "danger", "Ảnh quá lớn; chỉ chấp nhận tối đa 3 MB");
                    req.getSession().setAttribute("adminProductDraft", p);
                    res.sendRedirect(req.getContextPath() + "/admin/products" + (id > 0 ? "?id=" + id : "?action=new"));
                    return;
                }
                String newImage = null;
                try {
                    newImage = ProductImageUtil.save(image);
                    if (newImage != null)
                        p.setImage(newImage);
                    try {
                        dao.save(p);
                        // Không xóa ảnh cũ: order_items có lưu ảnh snapshot, có thể còn tham chiếu.
                        FlashUtil.put(req, "success",
                                id > 0 ? "Đã cập nhật sản phẩm" : "Đã thêm sản phẩm mới. Hãy tạo biến thể và tồn kho.");
                        res.sendRedirect(req.getContextPath() + "/admin/products");
                        return;
                    } catch (SQLException e) {
                        ProductImageUtil.deleteIfOwned(newImage);
                        throw e;
                    }
                } catch (IllegalArgumentException e) {
                    error = e.getMessage();
                } catch (IOException e) {
                    LOG.log(Level.SEVERE, "Lỗi lưu ảnh", e);
                    error = "Không thể lưu ảnh; kiểm tra cấu hình thư mục upload";
                }
            }
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Lỗi lưu sản phẩm", e);
            error = e.getErrorCode() == 1062 ? "Tên/thuộc tính bị trùng" : "Có lỗi xảy ra, vui lòng thử lại";
        }
        if (existing != null)
            p.setImage(existing.getImage());
        FlashUtil.put(req, "danger", error == null ? "Không thể lưu sản phẩm" : error);
        req.getSession().setAttribute("adminProductDraft", p);
        res.sendRedirect(req.getContextPath() + "/admin/products" + (id > 0 ? "?id=" + id : "?action=new"));
    }
}
