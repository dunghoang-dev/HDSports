package data.utils;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Một nguồn sự thật cho trạng thái đơn trên cả Admin và trang khách. */
public final class OrderStatusUtil {
    private OrderStatusUtil() {
    }

    private static final Map<String, List<String>> TRANSITIONS = Map.of(
            "pending", List.of("confirmed", "cancelled"),
            "confirmed", List.of("shipping", "cancelled"),
            "shipping", List.of("completed"));
    private static final Map<String, String> LABELS;
    private static final Map<String, String> CSS;
    static {
        Map<String, String> names = new LinkedHashMap<>();
        names.put("pending", "Chờ xác nhận");
        names.put("confirmed", "Đã xác nhận");
        names.put("shipping", "Đang giao");
        names.put("completed", "Hoàn thành");
        names.put("cancelled", "Đã hủy");
        LABELS = Map.copyOf(names);
        CSS = Map.of("pending", "text-bg-warning", "confirmed", "text-bg-info",
                "shipping", "text-bg-primary", "completed", "text-bg-success",
                "cancelled", "text-bg-secondary");
    }

    public static Map<String, String> labels() {
        return LABELS;
    }

    public static Map<String, String> classes() {
        return CSS;
    }

    public static boolean allowed(String from, String to) {
        return TRANSITIONS.getOrDefault(from, List.of()).contains(to);
    }

    public static List<String> next(String from) {
        return TRANSITIONS.getOrDefault(from, List.of());
    }

    public static String label(String status) {
        return LABELS.getOrDefault(status, status);
    }
}
