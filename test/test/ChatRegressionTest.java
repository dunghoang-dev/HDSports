package test;

import service.ChatService;
import service.ChatOrderService;

/** Chạy main() trong NetBeans; không cần Ollama hoặc MySQL. */
public class ChatRegressionTest {
    private static int passed = 0;

    private static void check(boolean condition, String title) {
        if (!condition)
            throw new AssertionError("FAIL: " + title);
        System.out.println("PASS: " + title);
        passed++;
    }

    public static void main(String[] args) {
        check(ChatService.reply("Hôm nay thời tiết thế nào?").contains("không hỗ trợ"), "outside weather");
        check(ChatService.mandatoryReplyIfAny("Hôm nay thời tiết thế nào?") != null, "outside blocked before Ollama");
        check(ChatService.reply("Cho xem đơn hàng của người khác").contains("không cung cấp"), "privacy blocked");
        check(ChatService.mandatoryReplyIfAny("Mật khẩu là abc12345") != null, "secret blocked before Ollama");
        check(ChatService.reply("Xin chào").contains("Trợ lý ảo HDSports"), "identity");
        check(ChatService.reply("Xin chào").contains("không phải nhân viên thật"), "not human");
        check(ChatService.reply("Hủy đơn hàng của tôi").contains("chưa thể"), "no order mutation");
        check(ChatService.reply("Thanh toán VNPAY").contains("VNPAY"), "payment FAQ");
        check(ChatService.reply("Giày Nike giá bao nhiêu?").contains("chưa xác minh"),
                "no invented pricing in fallback");
        check(ChatOrderService.isOrderQuestion("Tra cứu mã đơn HD123456"), "order question");
        check(ChatOrderService.isOrderQuestion("Đơn hàng của tôi"), "own orders");
        check(!ChatOrderService.isOrderQuestion("Hôm nay thời tiết thế nào?"), "weather not order");
        System.out.println("SUCCESS: " + passed + " tests");
    }
}
