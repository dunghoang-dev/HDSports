package controller;

import data.dao.Database;
import data.utils.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.sql.SQLException;
import java.util.Locale;
import java.util.logging.*;
import model.*;

@WebServlet("/coupon")
public class CouponServlet extends HttpServlet {
    private static final Logger LOG = Logger.getLogger(CouponServlet.class.getName());

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws IOException {
        HttpSession session = req.getSession();
        String action = Validator.trim(req.getParameter("action"));
        if ("remove".equals(action)) {
            session.removeAttribute("hdCouponCode");
            FlashUtil.put(req, "success", "Đã bỏ mã giảm giá");
        } else if ("apply".equals(action)) {
            String code = Validator.trim(req.getParameter("code")).toUpperCase(Locale.ROOT);
            if (!code.matches("[A-Z0-9_-]{1,30}"))
                FlashUtil.put(req, "danger", "Mã giảm giá không hợp lệ");
            else {
                try {
                    Cart c = (Cart) session.getAttribute(Constants.SESSION_CART);
                    long subtotal = 0;
                    if (c != null)
                        for (CartItem line : c.getItems()) {
                            CartItem db = Database.getCartDao().findAvailableVariant(line.getVariantId());
                            if (db != null && db.getStock() >= line.getQuantity())
                                subtotal = Math.addExact(subtotal,
                                        Math.multiplyExact(db.getPrice(), line.getQuantity()));
                        }
                    Coupon coupon = Database.getCouponDao().findByCode(code);
                    String err = subtotal <= 0 ? "Giỏ hàng trống hoặc sản phẩm đã hết hàng"
                            : CouponUtil.validationError(coupon, subtotal);
                    if (err != null)
                        FlashUtil.put(req, "danger", err);
                    else {
                        session.setAttribute("hdCouponCode", code);
                        FlashUtil.put(req, "success", "Đã áp dụng mã " + code);
                    }
                } catch (SQLException e) {
                    LOG.log(Level.SEVERE, "Không kiểm tra được mã giảm giá", e);
                    FlashUtil.put(req, "danger", "Không thể kiểm tra mã giảm giá");
                } catch (ArithmeticException e) {
                    FlashUtil.put(req, "danger", "Giá trị giỏ hàng không hợp lệ");
                }
            }
        } else
            FlashUtil.put(req, "danger", "Thao tác mã giảm giá không hợp lệ");
        res.sendRedirect(req.getContextPath() + "/cart");
    }
}
