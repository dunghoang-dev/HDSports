package payment;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

/**
 * VNPAY Payment v2.1.0, HMAC SHA512, query sort va encode nhu tai lieu Java demo.
 */
public final class VnpayGateway {
    public static final String SANDBOX = "https://sandbox.vnpayment.vn/paymentv2/vpcpay.html";
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

    private VnpayGateway() {
    }

    private static String encode(String x) {
        return URLEncoder.encode(x, StandardCharsets.UTF_8);
    }

    public static String canonical(Map<String, String> input) {
        SortedMap<String, String> map = new TreeMap<>(input);
        StringJoiner joiner = new StringJoiner("&");
        for (Map.Entry<String, String> entry : map.entrySet()) {
            String k = entry.getKey(), v = entry.getValue();
            if (!k.startsWith("vnp_") || k.equals("vnp_SecureHash")
                    || k.equals("vnp_SecureHashType") || v == null || v.isEmpty())
                continue;
            joiner.add(encode(k) + "=" + encode(v));
        }
        return joiner.toString();
    }

    public static String sign(String data) {
        try {
            Mac m = Mac.getInstance("HmacSHA512");
            m.init(new SecretKeySpec(VnpayConfig.hashSecret().getBytes(StandardCharsets.UTF_8), "HmacSHA512"));
            return HexFormat.of().formatHex(m.doFinal(data.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception ex) {
            throw new IllegalStateException("Không ký được VNPAY", ex);
        }
    }

    public static boolean verify(Map<String, String> params) {
        String received = params.get("vnp_SecureHash");
        if (received == null || !received.matches("(?i)[0-9a-f]{128}") || VnpayConfig.hashSecret().isBlank())
            return false;
        return MessageDigest.isEqual(sign(canonical(params)).getBytes(StandardCharsets.US_ASCII),
                received.toLowerCase(Locale.ROOT).getBytes(StandardCharsets.US_ASCII));
    }

    public static String createPaymentUrl(PaymentRepository.Pending pending, String ip) {
        VnpayConfig.requireConfigured();
        if (pending.amount() < 1 || pending.amount() > Long.MAX_VALUE / 100)
            throw new IllegalArgumentException("Giá trị đơn hàng không hợp lệ");
        Map<String, String> p = new HashMap<>();
        p.put("vnp_Version", "2.1.0");
        p.put("vnp_Command", "pay");
        p.put("vnp_TmnCode", VnpayConfig.tmnCode());
        p.put("vnp_Amount", String.valueOf(Math.multiplyExact(pending.amount(), 100)));
        p.put("vnp_CurrCode", "VND");
        p.put("vnp_TxnRef", pending.ref());
        p.put("vnp_OrderInfo", "Thanh toan don hang " + pending.orderCode());
        p.put("vnp_OrderType", "other");
        p.put("vnp_Locale", "vn");
        p.put("vnp_ReturnUrl", VnpayConfig.publicBaseUrl() + "/vnpay-return");
        p.put("vnp_IpAddr", ip == null || ip.isBlank() ? "127.0.0.1" : ip);
        ZonedDateTime now = ZonedDateTime.now(ZoneId.of("Asia/Ho_Chi_Minh"));
        p.put("vnp_CreateDate", now.format(TIME));
        p.put("vnp_ExpireDate", now.plusMinutes(15).format(TIME));
        String data = canonical(p);
        return SANDBOX + "?" + data + "&vnp_SecureHash=" + sign(data);
    }
}
