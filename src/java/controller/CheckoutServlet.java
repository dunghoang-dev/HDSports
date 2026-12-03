package controller;

import data.dao.CheckoutDao;
import data.impl.CheckoutImpl;
import payment.VnpayConfig;
import payment.VnpayGateway;
import payment.PaymentRepository;
import data.utils.Constants;
import data.utils.FlashUtil;
import data.utils.Validator;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;
import model.*;

/** POST /checkout; CSRF và đăng nhập do web.xml filters đảm nhiệm. */
@WebServlet("/checkout")
public class CheckoutServlet extends HttpServlet {
    private static final Logger LOG = Logger.getLogger(CheckoutServlet.class.getName());
    private final CheckoutDao checkout = new CheckoutImpl();

    private static String field(HttpServletRequest req, String key, int max) {
        String s = Validator.trim(req.getParameter(key));
        if (s.isEmpty() || s.length() > max)
            throw new IllegalArgumentException("Thông tin " + key + " không hợp lệ");
        return s;
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws IOException {
        res.sendRedirect(req.getContextPath() + "/cart");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws IOException {
        HttpSession session = req.getSession(false);
        if (session == null || !(session.getAttribute(Constants.SESSION_USER) instanceof User)) {
            res.sendRedirect(req.getContextPath() + "/login?returnUrl=%2Fcart");
            return;
        }
        synchronized (session) {
            try {
                User user = (User) session.getAttribute(Constants.SESSION_USER);
                if (user == null || !user.isActive())
                    throw new IllegalArgumentException("Vui lòng đăng nhập lại");
                Cart cart = (Cart) session.getAttribute(Constants.SESSION_CART);
                if (cart == null || cart.isEmpty())
                    throw new IllegalArgumentException("Giỏ hàng đang trống");
                Order shipping = new Order();
                shipping.setReceiverName(field(req, "receiverName", 150));
                shipping.setReceiverPhone(field(req, "receiverPhone", 15));
                if (!Validator.phoneValid(shipping.getReceiverPhone()))
                    throw new IllegalArgumentException("Số điện thoại cần có 10 chữ số, bắt đầu bằng 0");
                shipping.setProvince(field(req, "province", 120));
                shipping.setDistrict(field(req, "district", 120));
                shipping.setWard(field(req, "ward", 120));
                shipping.setAddress(field(req, "address", 255));
                String note = Validator.trim(req.getParameter("note"));
                if (note.length() > 1000)
                    throw new IllegalArgumentException("Ghi chú quá dài");
                shipping.setNote(note);
                String method = Validator.trim(req.getParameter("paymentMethod"));
                if (!"cod".equals(method) && !"vnpay".equals(method))
                    throw new IllegalArgumentException("Phương thức thanh toán không hợp lệ");
                // Không nhận thông tin thẻ tại HDSports.
                shipping.setPaymentMethod(method);
                // Xác minh cấu hình trước khi ghi DB và trừ tồn kho.
                if ("vnpay".equals(method))
                    VnpayConfig.requireConfigured();
                String coupon = (String) session.getAttribute("hdCouponCode");
                String code = checkout.create(user.getId(), cart, shipping, coupon);
                if ("vnpay".equals(method)) {
                    // Don + hang da giu duoc commit truoc khi chuyen cong thanh toan.
                    PaymentRepository.Pending pending = PaymentRepository.findPendingByOrderCode(code);
                    String url = VnpayGateway.createPaymentUrl(pending, req.getRemoteAddr());
                    session.removeAttribute(Constants.SESSION_CART);
                    session.removeAttribute("hdCouponCode");
                    res.sendRedirect(url);
                    return;
                }
                // Chỉ dọn session sau commit thành công.
                session.removeAttribute(Constants.SESSION_CART);
                session.removeAttribute("hdCouponCode");
                res.sendRedirect(req.getContextPath() + "/order-success?code=" + code);
                return;
            } catch (IllegalArgumentException | ArithmeticException e) {
                FlashUtil.put(req, "danger", e.getMessage());
            } catch (SQLException e) {
                LOG.log(Level.SEVERE, "Giao dịch đặt hàng thất bại; đã rollback", e);
                FlashUtil.put(req, "danger", "Không thể tạo đơn hàng. Kiểm tra cấu hình database và thử lại.");
            }
            res.sendRedirect(req.getContextPath() + "/cart");
        }
    }
}
