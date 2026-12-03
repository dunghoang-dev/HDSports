package service;

import java.text.Normalizer;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Bộ nhận diện ý định miễn phí, không sử dụng API/AI bên ngoài.
 * KHÔNG đọc/ghi DB va KHÔNG tra giá, tồn kho hay dữ liệu khách hàng.
 * Thứ tự ưu tiên: bảo mật -> ngoài phạm vi -> thao tác khách hàng -> FAQ.
 */
public final class ChatService {
    private ChatService() {
    }

    private static final Pattern CARD_CANDIDATE = Pattern.compile("(?<!\\d)(?:\\d[ -]?){13,19}(?!\\d)");
    private static final Pattern SECRET_VALUE = Pattern.compile(
            "(?i)(?:mat\\s*khau|password|pass\\s*word|pwd|otp|cvv|cvc|pin|ma\\s*xac\\s*thuc)"
                    + "\\s*(?:(?:cua\\s*(?:toi|minh))?\\s*(?:la|:|=)|\\s+)\\s*([a-z0-9@#$%^&*._-]{4,})");
    private static final Pattern PAYMENT_DATA = Pattern.compile(
            "(?i)(?:so\\s*the|so\\s*tai\\s*khoan|card\\s*number)\\s*(?:la|:|=)\\s*[0-9 -]{6,}");

    public static String reply(String input) {
        if (input == null || input.isBlank()) {
            return "Bạn vui lòng nhập câu hỏi liên quan đến mua sắm tại HDSports nhé.";
        }
        String q = normalize(input);

        // Quyền riêng tư và bảo mật không phụ thuộc vào kết quả nhận diện ý định.
        if (hasSensitiveData(q, input)) {
            return "Vì lý do bảo mật, bạn không nên gửi mật khẩu, mã OTP, mã PIN, mã CVV "
                    + "hoặc số thẻ qua khung chat. Hãy dùng trang đăng nhập hoặc "
                    + "cổng thanh toán chính thức của HDSports.";
        }
        if (has(q, "nguoi khac", "khach khac", "khach hang khac", "tai khoan khac", "nguoi dung khac")
                && has(q, "don", "thong tin", "dia chi", "so dien thoai", "email", "lich su", "tai khoan")) {
            return "Mình chỉ hỗ trợ thông tin thuộc tài khoản bạn đang đăng nhập. "
                    + "Mình không cung cấp đơn hàng hoặc dữ liệu của khách hàng khác.";
        }
        if (isOutsideScope(q))
            return outsideScope();

        if (has(q, "xin chao", "chao bot", "hello", "hi bot", "ban la ai", "gioi thieu ban")
                || q.equals("hi") || q.equals("chao")) {
            return "Xin chào! Mình là Trợ lý ảo HDSports, hệ thống hỗ trợ tự động, "
                    + "không phải nhân viên thật. Mình có thể hướng dẫn tìm sản phẩm, "
                    + "đặt hàng, thanh toán và theo dõi đơn hàng.";
        }

        // Yêu cầu du liệu động từ DB: không đưa ra con số hoặc sản phẩm giả định.
        boolean asksDynamic = has(q,
                "bao nhieu tien", "gia bao nhieu", "gia cua", "gia ban", "muc gia", "duoi", "tren",
                "khoang gia", "ngan sach", "con hang", "ton kho", "het hang", "so luong con",
                "co san", "con size", "con mau", "size nao con", "mau nao con", "co hang",
                "con khong", "hang nao", "mau nao", "co san pham nao", "san pham nao",
                "ma giam gia nao", "voucher nao", "khuyen mai nao");
        boolean productTopic = has(q,
                "san pham", "giay", "ao", "quan", "vot", "balo", "tui", "phu kien", "bong",
                "nike", "adidas", "puma", "yonex", "asics", "pickleball", "cau long", "bong da",
                "bong ro", "boi loi", "chay bo", "the thao", "mua", "tim", "tu van", "goi y", "loai nao");
        if (asksDynamic && (productTopic || has(q, "gia", "size", "mau", "hang", "kho", "giam gia", "voucher"))) {
            return "Mình chưa xác minh được thông tin giá, size, màu hoặc tồn kho "
                    + "cho yêu cầu này từ dữ liệu HDSports. "
                    + "Bạn có thể cung cấp tên sản phẩm cụ thể hơn hoặc xem trang sản phẩm nhé.";
        }

        if (has(q, "huy don", "huy hang", "doi trang thai don", "hoan tien", "sua don")) {
            return "Mình chưa thể trực tiếp hủy, sửa đơn hoặc hoàn tiền qua khung chat. "
                    + "Bạn hãy xem chi tiết đơn hàng và các tùy chọn có sẵn trên HDSports.";
        }
        if (has(q, "don hang", "tra cuu don", "kiem tra don", "theo doi don", "lich su mua", "don cua toi",
                "don toi")) {
            return "Bạn có thể đăng nhập và hỏi mình về đơn hàng của chính bạn, "
                    + "hoặc mở mục 'Đơn hàng của tôi' trên HDSports để xem chi tiết.";
        }
        if (has(q, "vnpay", "thanh toan", "cod", "tra tien", "tien mat", "chuyen khoan", "the ngan hang")) {
            return "Bạn có thể chọn thanh toán khi nhận hàng (COD) hoặc thanh toán qua VNPAY "
                    + "tại bước hoàn tất đơn hàng.";
        }
        if (has(q, "doi tra", "tra hang", "doi hang", "bao hanh", "hoan hang", "doi size")) {
            return "Bạn có thể xem hướng dẫn hỗ trợ đổi trả trên HDSports. "
                    + "Mình chưa có dữ liệu chính sách chi tiết để xác nhận thời hạn hoặc điều kiện riêng cho đơn của bạn.";
        }
        if (has(q, "giao hang", "van chuyen", "ship", "shipper", "phi giao", "phi ship", "thoi gian giao",
                "nhan hang")) {
            return "Bạn có thể theo dõi việc giao nhận trong đơn hàng trên HDSports. "
                    + "Mình chưa có dữ liệu để xác nhận phí vận chuyển hoặc thời gian giao cụ thể.";
        }
        if (has(q, "ma giam", "coupon", "voucher", "khuyen mai", "giam gia", "uu dai")) {
            return "Bạn có thể nhập mã giảm giá ở bước đặt hàng nếu mã hợp lệ. "
                    + "Mình chưa tra cứu được danh sách mã đang áp dụng nên không tự đề xuất mã cụ thể.";
        }
        if (has(q, "dang nhap", "dang ky", "tai khoan", "quen mat khau", "doi mat khau", "ho so")) {
            return "Bạn có thể dùng mục Đăng nhập, Đăng ký hoặc Hồ sơ trên HDSports để quản lý tài khoản. "
                    + "Bạn không cần gửi mật khẩu hay mã xác thực cho mình.";
        }
        if (has(q, "gio hang", "dat hang", "them vao gio", "mua hang", "cach mua", "chon size", "chon mau",
                "so luong mua", "muon mua", "mua ao", "mua giay")) {
            return "Bạn hãy mở trang sản phẩm, chọn màu/size nếu có, chọn số lượng rồi thêm vào giỏ. "
                    + "Sau đó mở giỏ hàng và làm theo các bước đặt hàng trên HDSports.";
        }
        if (productTopic || has(q, "cua hang", "hdsports", "bo mon", "danh muc", "thuong hieu")) {
            return "Mình có thể hỗ trợ bạn tìm sản phẩm theo môn thể thao, loại hàng hoặc thương hiệu. "
                    + "Bạn hãy cho biết tên sản phẩm hoặc nhu cầu cụ thể để mình tra cứu trong HDSports nhé.";
        }
        return outsideScope();
    }

    /**
     * Chỉ truy vấn dữ liệu sản phẩm sau khi kiểm tra an toàn.
     */
    public static String replyWithCatalog(String input, String contextPath) throws java.sql.SQLException {
        if (input == null || input.isBlank())
            return reply(input);
        String q = normalize(input);
        if (hasSensitiveData(q, input) || isOutsideScope(q)
                || (has(q, "nguoi khac", "khach khac", "khach hang khac", "tai khoan khac", "nguoi dung khac")
                        && has(q, "don", "thong tin", "dia chi", "so dien thoai", "email", "lich su", "tai khoan"))) {
            return reply(input);
        }
        if (has(q, "huy don", "huy hang", "doi trang thai don", "hoan tien", "sua don"))
            return reply(input);
        if (ChatCatalogService.isProductQuestion(q)) {
            return ChatCatalogService.answer(input, contextPath);
        }
        return reply(input);
    }

    /**
     * Chỉ trả về dữ liệu sản phẩm có cấu trúc cho các câu hỏi mua sắm đã được phê
     * duyệt.
     */
    public static ChatCatalogService.Result catalogResultIfEligible(
            String input, String contextPath) throws java.sql.SQLException {
        if (input == null || input.isBlank())
            return null;
        String q = normalize(input);
        if (hasSensitiveData(q, input) || isOutsideScope(q)
                || (has(q, "nguoi khac", "khach khac", "khach hang khac", "tai khoan khac", "nguoi dung khac")
                        && has(q, "don", "thong tin", "dia chi", "so dien thoai", "email", "lich su", "tai khoan"))) {
            return null;
        }
        if (has(q, "huy don", "huy hang", "doi trang thai don", "hoan tien", "sua don"))
            return null;
        return ChatCatalogService.isProductQuestion(q)
                ? ChatCatalogService.search(input, contextPath)
                : null;
    }

    /**
     * Cơ chế bảo vệ bắt buộc phía máy chủ, được thực thi trước BẤT KỲ yêu cầu nào
     * gửi tới Ollama.
     * Tuyệt đối không chuyển các yêu cầu chứa mật khẩu/thông tin thẻ/dữ liệu cá
     * nhân hoặc các câu hỏi hoàn toàn lạc đề tới mô hình cục bộ.
     * Giá trị "null" đồng nghĩa với việc câu hỏi đó được phép tiếp tục xử lý.
     */
    public static String mandatoryReplyIfAny(String input) {
        if (input == null || input.isBlank())
            return reply(input);
        String q = normalize(input);
        if (hasSensitiveData(q, input) || isOutsideScope(q)
                || (has(q, "nguoi khac", "khach khac", "khach hang khac",
                        "tai khoan khac", "nguoi dung khac")
                        && has(q, "don", "thong tin", "dia chi", "so dien thoai",
                                "email", "lich su", "tai khoan"))
                || has(q, "huy don", "huy hang", "doi trang thai don",
                        "hoan tien", "sua don")) {
            return reply(input);
        }
        return null;
    }

    /**
     * Ollama CHỈ cung cấp nhãn ý định (intent label); Java chịu trách nhiệm về mọi
     * câu trả lời.
     * Ngay cả khi mô hình bị xâm nhập, nó cũng không thể tự bịa ra giá sản phẩm hay
     * thông tin tồn kho.
     */
    public static String replyForAiIntent(String intent, String input) {
        if (intent == null)
            return reply(input);
        return switch (intent) {
            case "greeting" -> reply("xin chao");
            case "payment" -> reply("thanh toan vnpay");
            case "order" -> reply("theo doi don hang");
            case "shipping" -> reply("van chuyen");
            case "return" -> reply("doi tra");
            case "account" -> reply("dang nhap tai khoan");
            case "cart" -> reply("gio hang");
            case "coupon" -> reply("ma giam gia");
            case "outside" -> outsideScope();
            default -> reply(input);
        };
    }

    private static boolean hasSensitiveData(String q, String raw) {
        if (SECRET_VALUE.matcher(q).find() || PAYMENT_DATA.matcher(q).find())
            return true;
        Matcher matcher = CARD_CANDIDATE.matcher(raw);
        while (matcher.find()) {
            String digits = matcher.group().replaceAll("\\D", "");
            if (digits.length() >= 13 && digits.length() <= 19 && luhn(digits))
                return true;
        }
        return false;
    }

    private static boolean isOutsideScope(String q) {
        // Chỉ từ chối khi câu hỏi rõ ràng không thuộc mua sắm HDSports.
        return has(q,
                "thoi tiet", "du bao thoi tiet", "nhiet do ngoai troi", "troi mua", "troi nang",
                "hom nay co mua", "hom nay co nang", "tin tuc", "chinh tri", "bau cu",
                "ket qua tran", "ti so tran", "lich thi dau", "bong da hom nay",
                "giai phuong trinh", "lam bai tap", "viet van", "lam tho", "tu vi",
                "boi toan", "dich tieng anh", "dich ho", "ke chuyen", "noi dung phim",
                "gia bitcoin", "chung khoan", "ty gia", "thu do cua", "tong thong", "may gio roi");
    }

    private static String outsideScope() {
        return "Xin lỗi, mình là Trợ lý ảo HDSports và chỉ hỗ trợ những vấn đề liên quan "
                + "đến sản phẩm và mua sắm tại HDSports, như giỏ hàng, thanh toán, giao nhận "
                + "và đơn hàng. Mình không hỗ trợ các câu hỏi ngoài phạm vi cửa hàng.";
    }

    private static String normalize(String s) {
        return Normalizer.normalize(s.toLowerCase(Locale.ROOT).replace('đ', 'd'), Normalizer.Form.NFD)
                .replaceAll("\\p{M}+", "").replaceAll("[^\\p{L}\\p{N}@#$%^&*._:= -]", " ")
                .replaceAll("\\s+", " ").trim();
    }

    private static boolean has(String haystack, String... phrases) {
        for (String phrase : phrases) {
            int start = 0;
            int index;
            while ((index = haystack.indexOf(phrase, start)) >= 0) {
                int end = index + phrase.length();
                boolean left = index == 0 || !Character.isLetterOrDigit(haystack.charAt(index - 1));
                boolean right = end == haystack.length() || !Character.isLetterOrDigit(haystack.charAt(end));
                if (left && right)
                    return true;
                start = index + 1;
            }
        }
        return false;
    }

    private static boolean luhn(String value) {
        int sum = 0;
        boolean doubleDigit = false;
        for (int i = value.length() - 1; i >= 0; i--) {
            int digit = value.charAt(i) - '0';
            if (doubleDigit) {
                digit *= 2;
                if (digit > 9)
                    digit -= 9;
            }
            sum += digit;
            doubleDigit = !doubleDigit;
        }
        return sum % 10 == 0;
    }
}
