package service;

import data.dao.ChatCatalogDao;
import data.dao.Database;
import java.sql.SQLException;
import java.text.Normalizer;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import model.ProductVariant;

/** Tra cứu read-only bằng DB, không suy diễn giá/tồn kho. */
public final class ChatCatalogService {
    private ChatCatalogService() {
    }

    private static final ChatCatalogDao DAO = Database.getChatCatalogDao();
    private static final Pattern MONEY = Pattern
            .compile("(?<![0-9])([0-9]{1,9}(?:[.,][0-9]{3})*)(?:\\s*)(trieu|tr|nghin|ngan|k|vnd|d|dong)?(?![a-z0-9])");
    private static final Pattern SIZE = Pattern.compile("(?:size|sz|co)\\s*(xxl|xxxl|xl|xs|s|m|l|[2-5][0-9])\\b");
    private static final Pattern COLOR = Pattern
            .compile("\\bmau\\s+(den|trang|do|xanh|vang|hong|tim|cam|xam|nau|be)\\b");
    private static final Set<String> STOP = new HashSet<>(List.of("toi", "minh", "ban", "co", "khong", "nao", "gi",
            "cho", "hoi", "muon", "mua", "tim", "kiem", "tra", "cuu", "tu", "van", "san", "pham", "cua", "shop",
            "hdsports", "gia", "bao", "nhieu", "tien", "duoi", "tren", "tu", "den", "khoang", "ngan", "sach", "con",
            "hang", "ton", "kho", "size", "sz", "mau", "la", "may", "bao", "gio", "can", "goi", "y", "cac", "loai",
            "voi", "the", "nao", "thich", "hop", "nhat", "nhe", "a", "oi", "duoc", "mot", "chiec", "doi", "cai", "va",
            "tai", "dau", "dang", "ban", "neu", "em", "anh", "chi", "nay", "giup", "xem", "thu", "co", "gia", "chi",
            "tiet", "stock", "gia", "nhat", "bao", "nua"));

    public static boolean isProductQuestion(String q) {
        if (contains(q, "thoi tiet", "don hang", "tai khoan", "dang nhap", "thanh toan", "vnpay", "cod", "gio hang",
                "doi tra", "bao hanh", "van chuyen", "giao hang", "khuyen mai", "voucher", "ma giam", "huy don"))
            return false;
        return contains(q, "san pham", "giay", "ao", "quan", "vot", "balo", "tui", "bong", "phu kien", "nike", "adidas",
                "puma", "asics", "yonex", "pickleball", "cau long", "bong da", "bong ro", "chay bo", "boi loi",
                "thuong hieu", "size", "mau", "ton kho")
                || (contains(q, "gia", "duoi", "ngan sach", "tim", "tu van", "con hang")
                        && !contains(q, "don hang", "giao hang", "mua hang nhu the nao", "cach mua", "cach dat hang"));
    }

    /** Phản hồi có cấu trúc: chỉ các trường danh mục đã được xác thực mới được gửi đến giao diện người dùng (UI). */
    public record ProductCard(long id, String name, long price,
            String size, String color, Integer stock, String url, String imagePath) {
    }

    public record Result(String message, List<ProductCard> products) {
    }

    public static Result search(String raw, String contextPath) throws SQLException {
        String q = normalize(raw.replaceAll("(?<=\\d)[.,](?=\\d{3}(?:\\D|$))", ""));
        String size = group(SIZE, q);
        String color = group(COLOR, q);
        Long ceiling = budget(q);
        List<String> words = keywords(q);
        if (words.isEmpty()) {
            return new Result("Bạn vui lòng cho biết tên sản phẩm, bộ môn hoặc thương hiệu để mình tìm chính xác nhé.",
                    List.of());
        }
        List<Scored> candidates = new ArrayList<>();
        for (ChatCatalogDao.Item item : DAO.activeProducts()) {
            if (ceiling != null && item.price() > ceiling)
                continue;
            String searchable = normalize(join(item.name(), item.brand(), item.category(), item.type()));
            int matched = 0;
            for (String w : words)
                if (wordContains(searchable, w))
                    matched++;
            if (matched == words.size())
                candidates.add(new Scored(item, matched));
        }
        candidates.sort(Comparator.comparingLong((Scored x) -> x.item.price())
                .thenComparingLong(x -> -x.item.id()));
        List<ProductCard> cards = new ArrayList<>();
        for (Scored entry : candidates) {
            ChatCatalogDao.Item p = entry.item;
            List<ProductVariant> variants = Database.getProductDao().variants(p.id());
            int matchedStock = 0;
            int totalStock = 0;
            boolean hasMatchingVariant = false;
            String displaySize = null;
            String displayColor = null;
            for (ProductVariant v : variants) {
                int quantity = Math.max(0, v.getStock());
                totalStock += quantity;
                boolean sizeOk = size == null || size.equals(normalize(v.getSize()));
                boolean colorOk = color == null || normalize(v.getColor()).contains(color);
                if (sizeOk && colorOk) {
                    hasMatchingVariant = true;
                    matchedStock += quantity;
                    if (quantity > 0 && displaySize == null) {
                        displaySize = v.getSize();
                        displayColor = v.getColor();
                    }
                }
            }
            if ((size != null || color != null) && (!hasMatchingVariant || matchedStock == 0))
                continue;
            // Không gợi ý kích thước/màu sắc ngẫu nhiên khi người dùng không yêu cầu các biến thể.
            if (size == null && color == null) {
                displaySize = null;
                displayColor = null;
            }
            Integer stock = variants.isEmpty() ? null
                    : ((size == null && color == null) ? totalStock : matchedStock);
            String root = contextPath == null ? "" : contextPath;
            // URL được tạo ra hoàn toàn từ ID cơ sở dữ liệu đã xác thực (không phải URL do người dùng cung cấp).
            cards.add(new ProductCard(p.id(), safe(p.name()), p.price(),
                    safeOptional(displaySize), safeOptional(displayColor), stock,
                    root + "/product?id=" + p.id(), safeImagePath(p.image())));
            if (cards.size() >= 3)
                break;
        }
        if (cards.isEmpty()) {
            return new Result(size != null || color != null
                    ? "Mình chưa tìm thấy biến thể màu/size còn hàng phù hợp. Bạn thử màu hoặc size khác nhé."
                    : "Mình chưa tìm thấy sản phẩm phù hợp trong HDSports. Bạn thử tên sản phẩm hoặc ngân sách khác nhé.",
                    List.of());
        }
        return new Result("Mình tìm được " + cards.size() + " sản phẩm phù hợp tại HDSports:",
                List.copyOf(cards));
    }

    public static String answer(String raw, String contextPath) throws SQLException {
        Result result = search(raw, contextPath);
        if (result.products().isEmpty())
            return result.message();
        StringBuilder sb = new StringBuilder(result.message());
        for (ProductCard p : result.products()) {
            sb.append("\n").append(p.name()).append(" — ")
                    .append(NumberFormat.getIntegerInstance(Locale.of("vi", "VN")).format(p.price()))
                    .append("đ — ").append(p.url());
        }
        return sb.toString();
    }

    /**
    * Chỉ phục vụ các đường dẫn cục bộ mà HDSports dự kiến. Tuyệt đối không chuyển hướng trình duyệt đến các URL bên ngoài tùy ý,
     * các đường dẫn truy cập thư mục khác (traversal), hoặc các giao thức (scheme) không đáng tin cậy.
     */
    static String safeImagePath(String path) {
        if (path == null)
            return null;
        String image = path.trim().replace('\\', '/');
        if (image.matches("uploads/products/product-[a-f0-9]{32}\\.(?:jpg|png|webp)")) {
            return image;
        }
        if (image.matches("assets/images/products/[a-zA-Z0-9_-]+(?:\\.[a-zA-Z0-9_-]+)*\\.(?:svg|png|jpg|jpeg|webp)")) {
            return image;
        }
        return null;
    }

    private static String safeOptional(String s) {
        return s == null || s.isBlank() ? null : safe(s);
    }

    private record Scored(ChatCatalogDao.Item item, int score) {
    }

    private static String safe(String s) {
        return s == null ? "chưa cập nhật" : s.replaceAll("[\\r\\n\\t]+", " ").trim();
    }

    private static String join(String... s) {
        StringBuilder b = new StringBuilder();
        for (String x : s)
            if (x != null)
                b.append(x).append(' ');
        return b.toString();
    }

    private static String normalize(String s) {
        if (s == null)
            return "";
        return Normalizer.normalize(s.toLowerCase(Locale.ROOT).replace('đ', 'd'), Normalizer.Form.NFD)
                .replaceAll("\\p{M}+", "").replaceAll("[^a-z0-9]+", " ").trim().replaceAll(" +", " ");
    }

    private static boolean wordContains(String s, String token) {
        return (" " + s + " ").contains(" " + token + " ");
    }

    private static boolean contains(String s, String... values) {
        for (String v : values)
            if (wordContains(s, v))
                return true;
        return false;
    }

    private static String group(Pattern p, String s) {
        Matcher m = p.matcher(s);
        return m.find() ? m.group(1) : null;
    }

    private static Long budget(String s) {
        if (!contains(s, "duoi", "toi da", "khong qua", "ngan sach", "tam", "nho hon"))
            return null;
        Matcher m = MONEY.matcher(s);
        while (m.find()) {
            String raw = m.group(1).replace(".", "").replace(",", "");
            long amount;
            try {
                amount = Long.parseLong(raw);
            } catch (NumberFormatException e) {
                continue;
            }
            String unit = m.group(2);
            if (unit == null && amount < 10000)
                continue;
            if (unit != null) {
                switch (unit) {
                    case "trieu", "tr" -> amount *= 1_000_000L;
                    case "nghin", "ngan", "k" -> amount *= 1_000L;
                    case "vnd", "d", "dong" -> {
                    }
                    default -> {
                    }
                }
            }
            if (amount >= 1000L && amount <= 1_000_000_000L)
                return amount;
        }
        return null;
    }

    private static List<String> keywords(String s) {
        // Bỏ giá, size, màu trước khi tách từ.
        String clean = SIZE.matcher(s).replaceAll(" ");
        clean = COLOR.matcher(clean).replaceAll(" ");
        clean = MONEY.matcher(clean).replaceAll(" ");
        clean = clean.replaceAll("\\b(?:vnd|dong|nghin|ngan|trieu|k|tr)\\b", " ");
        Set<String> out = new java.util.LinkedHashSet<>();
        for (String x : clean.split(" +"))
            if (x.length() > 1 && !STOP.contains(x) && !x.matches("[0-9]+"))
                out.add(x);
        return new ArrayList<>(out);
    }
}
