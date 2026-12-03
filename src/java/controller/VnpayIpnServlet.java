package controller;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.sql.SQLException;
import java.util.*;
import java.util.logging.*;
import payment.*;

@WebServlet("/vnpay-ipn")
public class VnpayIpnServlet extends HttpServlet {
    private static final Logger LOG = Logger.getLogger(VnpayIpnServlet.class.getName());

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws IOException {
        res.setContentType("application/json;charset=UTF-8");
        res.setHeader("Cache-Control", "no-store");
        Map<String, String> p = new HashMap<>();
        req.getParameterMap().forEach((key, value) -> {
            if (value.length > 0)
                p.put(key, value[0]);
        });
        PaymentRepository.Result result;
        if (!VnpayGateway.verify(p))
            result = new PaymentRepository.Result("97", "Invalid signature");
        else if (!VnpayConfig.tmnCode().equals(p.get("vnp_TmnCode")))
            result = new PaymentRepository.Result("97", "Invalid TmnCode");
        else
            try {
                result = PaymentRepository.processIpn(p);
            } catch (SQLException ex) {
                LOG.log(Level.SEVERE, "VNPAY IPN database error", ex);
                result = new PaymentRepository.Result("99", "Database error");
            }
        res.getWriter().write("{\"RspCode\":\"" + result.code()
                + "\",\"Message\":\"" + result.message() + "\"}");
    }
}
