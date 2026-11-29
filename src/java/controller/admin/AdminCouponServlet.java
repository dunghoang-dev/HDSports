package controller.admin;

import data.dao.CouponDao;
import data.dao.Database;
import data.utils.*;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.logging.*;
import java.util.regex.Pattern;
import model.Coupon;

@WebServlet("/admin/coupons")
public class AdminCouponServlet extends HttpServlet {
    private static final Logger LOG = Logger.getLogger(AdminCouponServlet.class.getName());
    private static final Set<String> STATES = Set.of("", "active", "expired", "off");
    private static final Pattern CODE = Pattern.compile("^[A-Z0-9_-]{3,30}$");
    private final CouponDao dao = Database.getCouponDao();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        req.setAttribute("adminPage", "coupons");
        req.setAttribute("adminTitle", "Quản lý mã giảm giá");
        FlashUtil.consume(req);
        String query = Validator.trim(req.getParameter("q"));
        if (query.length() > 80)
            query = query.substring(0, 80);
        String state = AdminUtil.whitelist(req.getParameter("state"), STATES, "");
        long id = AdminUtil.parseLong(req.getParameter("id"), 0);
        try {
            Coupon edit = id > 0 ? dao.findById(id) : null;
            if (id > 0 && edit == null) {
                res.sendError(404);
                return;
            }
            // Giá trị form bị lỗi được lưu trong session chỉ cho đúng một lần GET (PRG).
            Object draft = req.getSession().getAttribute("couponDraft");
            req.getSession().removeAttribute("couponDraft");
            req.setAttribute("draft", draft);
            req.setAttribute("items", dao.findAdmin(query, state));
            req.setAttribute("edit", edit);
            req.setAttribute("now", LocalDateTime.now());
            req.setAttribute("filterQuery", query);
            req.setAttribute("filterState", state);
            req.getRequestDispatcher("/WEB-INF/views/admin/coupons.jsp").forward(req, res);
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Lỗi lấy mã giảm giá", e);
            throw new ServletException("Không thể tải mã giảm giá", e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws IOException {
        String action = Validator.trim(req.getParameter("action"));
        long id = AdminUtil.parseLong(req.getParameter("id"), 0);
        String q = Validator.trim(req.getParameter("filterQuery"));
        if (q.length() > 80)
            q = q.substring(0, 80);
        String state = AdminUtil.whitelist(req.getParameter("filterState"), STATES, "");
        boolean failed = false;
        try {
            if ("save".equals(action)) {
                Map<String, String> draft = new HashMap<>();
                for (String field : new String[] { "code", "discountPercent", "maxDiscount", "minOrder", "expiresAt" })
                    draft.put(field, Validator.trim(req.getParameter(field)));
                draft.put("active", req.getParameter("active") != null ? "1" : "0");
                draft.put("id", Long.toString(id));
                req.getSession().setAttribute("couponDraft", draft);
                Coupon coupon = validate(req, id);
                if (id > 0 && dao.findById(id) == null)
                    throw new IllegalArgumentException("Mã giảm giá không tồn tại");
                dao.saveAdmin(coupon);
                req.getSession().removeAttribute("couponDraft");
            } else if ("toggle".equals(action)) {
                if (id <= 0)
                    throw new IllegalArgumentException("Mã không hợp lệ");
                Coupon old = dao.findById(id);
                if (old == null || !dao.setActiveAdmin(id, !old.isActive()))
                    throw new IllegalArgumentException("Mã đã thay đổi, vui lòng tải lại");
            } else if ("delete".equals(action)) {
                if (id <= 0 || !dao.deleteAdmin(id))
                    throw new IllegalArgumentException("Không tìm thấy mã giảm giá cần xóa");
            } else
                throw new IllegalArgumentException("Thao tác không hợp lệ");
            FlashUtil.put(req, "success", "Đã cập nhật mã giảm giá thành công");
        } catch (IllegalArgumentException e) {
            failed = true;
            FlashUtil.put(req, "danger", e.getMessage());
        } catch (SQLException e) {
            failed = true;
            LOG.log(Level.SEVERE, "Lỗi quản lý coupon", e);
            FlashUtil.put(req, "danger",
                    e.getErrorCode() == 1062 ? "Mã giảm giá đã tồn tại" : "Có lỗi xảy ra, vui lòng thử lại");
        }
        String url = req.getContextPath() + "/admin/coupons?q=" + URLEncoder.encode(q, StandardCharsets.UTF_8)
                + "&state=" + state;
        if ("save".equals(action) && failed && id > 0)
            url += "&id=" + id;
        res.sendRedirect(url);
    }

    private Coupon validate(HttpServletRequest req, long id) {
        String code = Validator.trim(req.getParameter("code")).toUpperCase(Locale.ROOT);
        if (!CODE.matcher(code).matches())
            throw new IllegalArgumentException("Mã phải gồm 3–30 ký tự A-Z, số, _ hoặc -");
        int percent = AdminUtil.parseInt(req.getParameter("discountPercent"), -1);
        if (percent < 1 || percent > 100)
            throw new IllegalArgumentException("Phần trăm giảm phải từ 1 đến 100");
        String maxRaw = Validator.trim(req.getParameter("maxDiscount"));
        Long max = null;
        if (!maxRaw.isEmpty()) {
            max = AdminUtil.parseLong(maxRaw, -1);
            if (max < 0 || max > 999999999999L)
                throw new IllegalArgumentException("Giảm tối đa phải từ 0 đến 999.999.999.999 đồng");
        }
        long min = AdminUtil.parseLong(req.getParameter("minOrder"), -1);
        if (min < 0 || min > 999999999999L)
            throw new IllegalArgumentException("Giá trị đơn tối thiểu không hợp lệ");
        LocalDateTime expiry;
        try {
            expiry = LocalDateTime.parse(Validator.trim(req.getParameter("expiresAt")));
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Vui lòng chọn ngày giờ hết hạn hợp lệ");
        }
        if (expiry.getYear() < 1000 || expiry.getYear() > 9999)
            throw new IllegalArgumentException("Năm hết hạn không hợp lệ");
        Coupon c = new Coupon();
        c.setId(id);
        c.setCode(code);
        c.setDiscountPercent(percent);
        c.setMaxDiscount(max);
        c.setMinOrder(min);
        c.setExpiresAt(expiry);
        c.setActive("1".equals(req.getParameter("active")));
        return c;
    }
}
