package controller;

import data.dao.Database;
import data.utils.*;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.sql.SQLException;
import java.util.*;
import java.util.logging.*;
import model.*;

@WebServlet(urlPatterns = { "/cart", "/cart/mini", "/product/variants" })
public class CartServlet extends HttpServlet {
    private static final Logger LOG = Logger.getLogger(CartServlet.class.getName());

    private static Cart cart(HttpSession s) {
        Cart c = (Cart) s.getAttribute(Constants.SESSION_CART);
        if (c == null) {
            c = new Cart();
            s.setAttribute(Constants.SESSION_CART, c);
        }
        return c;
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        if ("/product/variants".equals(req.getServletPath())) {
            long pid = Validator.parseLong(req.getParameter("productId"), -1);
            res.setContentType("application/json;charset=UTF-8");
            res.setHeader("Cache-Control", "no-store");
            if (pid < 1) {
                res.sendError(HttpServletResponse.SC_BAD_REQUEST);
                return;
            }
            try {
                List<ProductVariant> variants = Database.getCartDao().listVariantsForProduct(pid);
                StringBuilder json = new StringBuilder("[");
                for (ProductVariant v : variants) {
                    if (json.length() > 1)
                        json.append(',');
                    json.append("{\"id\":").append(v.getId())
                            .append(",\"size\":\"").append(jsonEscape(v.getSize()))
                            .append("\",\"color\":\"").append(jsonEscape(v.getColor()))
                            .append("\",\"stock\":").append(v.getStock()).append('}');
                }
                res.getWriter().write(json.append(']').toString());
            } catch (SQLException e) {
                LOG.log(Level.SEVERE, "Không thể tải danh sách biến thể", e);
                res.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            }
            return;
        }
        if ("/cart/mini".equals(req.getServletPath())) {
            res.setContentType("text/html;charset=UTF-8");
            req.getRequestDispatcher("/WEB-INF/inc/mini-cart.jsp").include(req, res);
            return;
        }
        HttpSession s = req.getSession();
        Cart c = cart(s);
        // Tính lại tiền và tồn kho theo dữ liệu mới nhất, không dùng giá cũ trong
        // session.
        try {
            Cart fresh = new Cart();
            for (CartItem old : c.getItems()) {
                CartItem item = Database.getCartDao().findAvailableVariant(old.getVariantId());
                if (item == null || item.getStock() == 0)
                    continue;
                int qty = Math.min(old.getQuantity(), Math.min(99, item.getStock()));
                item.setQuantity(qty);
                fresh.add(item);
            }
            s.setAttribute(Constants.SESSION_CART, fresh);
            c = fresh;
            String code = (String) s.getAttribute("hdCouponCode");
            long discount = 0;
            String couponMessage = null;
            if (code != null) {
                Coupon cp = Database.getCouponDao().findByCode(code);
                couponMessage = CouponUtil.validationError(cp, c.getSubtotal());
                if (couponMessage == null)
                    discount = CouponUtil.discount(cp, c.getSubtotal());
                else
                    s.removeAttribute("hdCouponCode");
            }
            req.setAttribute("couponCode", s.getAttribute("hdCouponCode"));
            req.setAttribute("couponError", couponMessage);
            req.setAttribute("cartSubtotal", c.getSubtotal());
            req.setAttribute("cartDiscount", discount);
            req.setAttribute("cartTotal", c.getSubtotal() - discount);
            FlashUtil.consume(req);
            req.getRequestDispatcher("/WEB-INF/views/cart.jsp").forward(req, res);
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Không thể tải giỏ hàng", e);
            throw new ServletException(e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws IOException {
        String action = Validator.trim(req.getParameter("action"));
        Cart c = cart(req.getSession());
        boolean quick = "1".equals(req.getParameter("quick"));
        String error = null;
        try {
            switch (action) {
                case "add" -> {
                    long vid = Validator.parseLong(req.getParameter("variantId"), -1);
                    int qty = Validator.parseInt(req.getParameter("quantity"), 0);
                    if (vid <= 0 || qty < 1)
                        throw new IllegalArgumentException("Hãy chọn size/màu và số lượng hợp lệ");
                    CartItem item = Database.getCartDao().findAvailableVariant(vid);
                    if (item == null)
                        throw new IllegalArgumentException("Sản phẩm không còn bán");
                    item.setQuantity(qty);
                    c.add(item);
                    FlashUtil.put(req, "success", "Đã thêm sản phẩm vào giỏ hàng");
                }
                case "quick-add" -> {
                    long productId = Validator.parseLong(req.getParameter("productId"), -1);
                    if (productId <= 0)
                        throw new IllegalArgumentException("Sản phẩm không hợp lệ");
                    CartItem item = Database.getCartDao().findFirstAvailableVariant(productId);
                    if (item == null)
                        throw new IllegalArgumentException("Sản phẩm đã hết hàng hoặc ngừng bán");
                    c.add(item);
                    if (!quick)
                        FlashUtil.put(req, "success", "Đã thêm sản phẩm vào giỏ hàng");
                }
                case "update" -> {
                    long vid = Validator.parseLong(req.getParameter("variantId"), -1);
                    int qty = Validator.parseInt(req.getParameter("quantity"), 0);
                    if (vid <= 0)
                        throw new IllegalArgumentException("Biến thể không hợp lệ");
                    CartItem item = Database.getCartDao().findAvailableVariant(vid);
                    if (item == null)
                        throw new IllegalArgumentException("Sản phẩm không còn bán");
                    c.update(vid, qty, item.getStock());
                    FlashUtil.put(req, "success", "Đã cập nhật số lượng");
                }
                case "variant" -> {
                    long oldId = Validator.parseLong(req.getParameter("variantId"), -1);
                    long newId = Validator.parseLong(req.getParameter("newVariantId"), -1);
                    if (oldId <= 0 || newId <= 0)
                        throw new IllegalArgumentException("Biến thể không hợp lệ");
                    CartItem target = Database.getCartDao().findAvailableVariant(newId);
                    if (target == null)
                        throw new IllegalArgumentException("Biến thể không còn bán");
                    c.changeVariant(oldId, target);
                    FlashUtil.put(req, "success", "Đã cập nhật màu sắc / kích thước");
                }
                case "delete" -> {
                    long vid = Validator.parseLong(req.getParameter("variantId"), -1);
                    if (vid <= 0)
                        throw new IllegalArgumentException("Biến thể không hợp lệ");
                    c.delete(vid);
                    FlashUtil.put(req, "success", "Đã xóa sản phẩm khỏi giỏ");
                }
                case "clear" -> {
                    c.clear();
                    req.getSession().removeAttribute("hdCouponCode");
                    FlashUtil.put(req, "success", "Đã làm trống giỏ hàng");
                }
                default -> throw new IllegalArgumentException("Thao tác giỏ hàng không hợp lệ");
            }
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Không cập nhật được giỏ", e);
            error = "Không thể truy vấn tồn kho, vui lòng thử lại";
        } catch (IllegalArgumentException e) {
            error = e.getMessage();
        }
        if (quick) {
            res.setContentType("application/json;charset=UTF-8");
            if (error != null)
                res.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            res.getWriter().write("{\"ok\":" + (error == null) + ",\"count\":" + c.getTotalQuantity()
                    + ",\"message\":\"" + jsonEscape(error == null ? "Đã cập nhật giỏ hàng" : error) + "\"}");
            return;
        }
        if (error != null)
            FlashUtil.put(req, "danger", error);
        res.sendRedirect(req.getContextPath() + "/cart");
    }

    // Escape JSON tự viết, không thêm Gson chỉ cho một phản hồi nhỏ.
    private static String jsonEscape(String input) {
        return input.replace("\\", "\\\\").replace("\"", "\\\"")
                .replace("\n", "\\n").replace("\r", "\\r")
                .replace("\t", "\\t");
    }
}
