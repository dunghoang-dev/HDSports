package controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.sql.SQLException;
import java.util.*;
import java.util.logging.*;
import payment.*;

@WebServlet("/vnpay-return")
public class VnpayReturnServlet extends HttpServlet {
    private static final Logger LOG = Logger.getLogger(VnpayReturnServlet.class.getName());

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        res.setHeader("Cache-Control", "no-store");
        Map<String, String> p = new HashMap<>();
        req.getParameterMap().forEach((key, value) -> {
            if (value.length > 0)
                p.put(key, value[0]);
        });
        boolean verified = VnpayGateway.verify(p)
                && VnpayConfig.tmnCode().equals(p.get("vnp_TmnCode"));
        req.setAttribute("verified", verified);
        req.setAttribute("gatewaySuccess", verified && "00".equals(p.get("vnp_ResponseCode"))
                && "00".equals(p.get("vnp_TransactionStatus")));
        if (verified)
            try {
                PaymentRepository.Status status = PaymentRepository.statusByRef(p.get("vnp_TxnRef"));
                if (status != null) {
                    req.setAttribute("paymentStatus", status.paymentStatus());
                    req.setAttribute("orderCode", status.orderCode());
                }
            } catch (SQLException ex) {
                LOG.log(Level.SEVERE, "Return DB failed", ex);
                throw new ServletException(ex);
            }
        // ReturnUrl không được thay thế bởi IPN; chỉ hiển thị trạng thái DB.
        req.getRequestDispatcher("/WEB-INF/views/vnpay-result.jsp").forward(req, res);
    }
}
