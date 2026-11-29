
package service;

import data.dao.Database;
import data.utils.Constants;
import data.utils.OrderStatusUtil;
import jakarta.servlet.http.HttpSession;

import java.sql.SQLException;
import java.text.Normalizer;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import model.Order;
import model.User;

/**
 * Chatbot HDSports - Tra cứu đơn hàng cá nhân.
 *
 * - Chỉ tra cứu đơn thuộc tài khoản đăng nhập.
 * - Nhận diện mã đơn ở mọi vị trí trong tin nhắn.
 * - Không hiển thị đơn gần đây khi đã nhập mã cụ thể.
 * - Không tiết lộ thông tin khách hàng khác.
 */
public final class ChatOrderService {

    private ChatOrderService() {
    }

    private static final DateTimeFormatter DATE =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    /*
     * Mã đơn HDSports:
     * "HD" + 20 ký tự hexadecimal.
     *
     * Ví dụ: HDE552BE45961A411C8697
     */
    private static final Pattern GENERATED_ORDER_CODE =
            Pattern.compile(
                    "(?i)(?<![A-Z0-9])HD[A-F0-9]{20}(?![A-Z0-9])"
            );

    /*
     * Nhận diện chuỗi giống mã đơn nhưng nhập sai.
     * Không chuyển sang hiển thị đơn gần đây.
     */
    private static final Pattern CODE_LIKE =
            Pattern.compile(
                    "(?i)(?<![A-Z0-9])HD[A-Z0-9]{6,40}(?![A-Z0-9])"
            );

    /*
     * Hỗ trợ cách nhập:
     * "Mã đơn HD..."
     * "Đơn số HD..."
     * "Order #HD..."
     */
    private static final Pattern EXPLICIT_CODE =
            Pattern.compile(
                    "(?iu)(?:mã\\s+đơn|ma\\s+don"
                    + "|mã\\s+dh|ma\\s+dh"
                    + "|order\\s*#|đơn\\s+số"
                    + "|don\\s+so)"
                    + "\\s*[:#-]?\\s*"
                    + "([A-Z0-9_-]{6,40})\\b"
            );

    public record OrderCard(
            String code,
            String status,
            String payment,
            long total,
            String date
    ) {
    }

    public record Result(
            String message,
            List<OrderCard> orders
    ) {
    }

    /* =============================================
       1. NHẬN DIỆN CÂU HỎI ĐƠN HÀNG
       ============================================= */

    public static boolean isOrderQuestion(String message) {

        if (message == null || message.isBlank()) {
            return false;
        }

        // Nhận diện mã HD... dù đứng riêng một dòng.
        if (GENERATED_ORDER_CODE.matcher(message).find()
                || CODE_LIKE.matcher(message).find()) {
            return true;
        }

        String q = normalize(message);

        return contains(
                q,
                "don hang",
                "don mua",
                "ma don",
                "ma dh",
                "order",
                "lich su mua",
                "theo doi don",
                "kiem tra don",
                "tra cuu don",
                "don cua toi",
                "don cua minh",
                "tinh trang don",
                "don moi nhat"
        );
    }

    /* =============================================
       2. XỬ LÝ TRA CỨU ĐƠN HÀNG
       ============================================= */

    public static Result lookup(
            String message,
            HttpSession session,
            String contextPath
    ) throws SQLException {

        /* BƯỚC 1: Kiểm tra đăng nhập */

        Object obj = session == null
                ? null
                : session.getAttribute(Constants.SESSION_USER);

        if (!(obj instanceof User cached)
                || cached.getId() <= 0) {

            return new Result(
                    "Để xem đơn hàng của mình, bạn vui "
                    + "lòng đăng nhập HDSports trước nhé.",
                    List.of()
            );
        }

        /* BƯỚC 2: Xác minh tài khoản từ MySQL */

        User current = Database.getUserDao()
                .findById(cached.getId());

        if (current == null || !current.isActive()) {

            return new Result(
                    "Phiên đăng nhập không còn hợp lệ. "
                    + "Bạn vui lòng đăng nhập lại "
                    + "để xem đơn hàng.",
                    List.of()
            );
        }

        /* BƯỚC 3: Tìm mã đơn trong câu hỏi */

        String requestedCode = explicitCode(message);

        if (requestedCode != null) {

            /*
             * Chỉ truy vấn đơn thuộc userId
             * của tài khoản đang đăng nhập.
             */
            Order found = Database.getOrderDao()
                    .findByUserAndCode(
                            current.getId(),
                            requestedCode
                    );

            /* Không tìm thấy hoặc không thuộc tài khoản */

            if (found == null) {

                return new Result(
                        "Mình không tìm thấy đơn hàng "
                        + "với mã bạn cung cấp trong "
                        + "tài khoản hiện tại. "
                        + "Bạn vui lòng kiểm tra lại "
                        + "mã đơn nhé.",
                        List.of()
                );
            }

            /* Đơn thuộc tài khoản hiện tại */

            return new Result(
                    "Đây là đơn hàng thuộc tài khoản "
                    + "của bạn:",
                    List.of(card(found))
            );
        }

        /*
         * BƯỚC 4:
         * Phát hiện mã đơn nhập sai định dạng.
         *
         * Tuyệt đối không chuyển sang lấy
         * danh sách đơn hàng gần đây.
         */

        if (CODE_LIKE.matcher(
                message == null ? "" : message
        ).find()) {

            return new Result(
                    "Mình không tìm thấy đơn hàng "
                    + "với mã bạn cung cấp trong "
                    + "tài khoản hiện tại. "
                    + "Bạn vui lòng kiểm tra lại "
                    + "mã đơn.",
                    List.of()
            );
        }

        /*
         * BƯỚC 5:
         * Không nhập mã đơn cụ thể:
         * Hiển thị tối đa 3 đơn gần đây.
         */

        List<Order> owned = Database.getOrderDao()
                .findByUser(current.getId());

        if (owned.isEmpty()) {

            return new Result(
                    "Tài khoản của bạn hiện chưa "
                    + "có đơn hàng trong hệ thống "
                    + "HDSports.",
                    List.of()
            );
        }

        List<OrderCard> cards = new ArrayList<>();

        for (Order order : owned) {

            if (cards.size() >= 3) {
                break;
            }

            cards.add(card(order));
        }

        return new Result(
                "Đây là " + cards.size()
                + " đơn hàng gần đây của bạn:",
                List.copyOf(cards)
        );
    }

    /* =============================================
       3. CHUYỂN ĐƠN HÀNG THÀNH ORDER CARD
       ============================================= */

    private static OrderCard card(Order order) {

        String payment = switch (
                String.valueOf(order.getPaymentStatus())
                        .toLowerCase(Locale.ROOT)
        ) {
            case "paid" -> "Đã thanh toán";

            case "failed" ->
                "Thanh toán chưa thành công";

            case "refunded" -> "Đã hoàn tiền";

            default -> "Chưa xác nhận thanh toán";
        };

        String date = order.getCreatedAt() == null
                ? "Chưa có ngày tạo"
                : DATE.format(order.getCreatedAt());

        return new OrderCard(
                order.getOrderCode() == null
                        ? ""
                        : order.getOrderCode(),
                OrderStatusUtil.label(order.getStatus()),
                payment,
                Math.max(0L, order.getTotal()),
                date
        );
    }

    /* =============================================
       4. TRÍCH XUẤT MÃ ĐƠN
       ============================================= */

    private static String explicitCode(String raw) {

        if (raw == null || raw.isBlank()) {
            return null;
        }

        /*
         * Ưu tiên nhận diện mã đơn HDSports.
         * Không phụ thuộc mã nằm ở dòng nào.
         */
        Matcher generated =
                GENERATED_ORDER_CODE.matcher(raw);

        if (generated.find()) {

            return generated.group()
                    .toUpperCase(Locale.ROOT);
        }

        /*
         * Hỗ trợ cách nhập mã đơn có
         * tiền tố: mã đơn, order #...
         */
        Matcher match = EXPLICIT_CODE.matcher(raw);

        if (!match.find()) {
            return null;
        }

        String code = match.group(1);

        boolean hasDigit = code.chars()
                .anyMatch(Character::isDigit);

        return hasDigit
                ? code.toUpperCase(Locale.ROOT)
                : null;
    }

    /* =============================================
       5. CHUẨN HÓA TIẾNG VIỆT
       ============================================= */

    private static String normalize(String s) {

        return Normalizer.normalize(
                s.toLowerCase(Locale.ROOT)
                        .replace('đ', 'd'),
                Normalizer.Form.NFD
        )
        .replaceAll("\\p{M}+", "")
        .replaceAll("\\s+", " ")
        .trim();
    }

    /* =============================================
       6. KIỂM TRA TỪ KHÓA
       ============================================= */

    private static boolean contains(
            String q,
            String... needles
    ) {

        for (String needle : needles) {

            if (q.contains(needle)) {
                return true;
            }
        }

        return false;
    }
}
