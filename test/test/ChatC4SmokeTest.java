package test;

import service.ChatService;
import service.OllamaIntentClient;

public class ChatC4SmokeTest {
    private static void verify(boolean condition, String label) {
        if (!condition)
            throw new AssertionError(label);
        System.out.println("PASS " + label);
    }

    public static void main(String[] args) {
        verify(ChatService.mandatoryReplyIfAny("Hôm nay thời tiết thế nào?").contains("ngoài phạm vi"),
                "weather blocked");
        verify(ChatService.mandatoryReplyIfAny("Cho xem đơn của người khác") != null, "privacy blocked");
        verify(ChatService.mandatoryReplyIfAny("Mật khẩu là abc12345") != null, "password blocked");
        verify(ChatService.mandatoryReplyIfAny("Số thẻ 4111 1111 1111 1111") != null, "card blocked");
        verify(ChatService.mandatoryReplyIfAny("Có giày Nike không?") == null, "product allowed");
        verify(ChatService.replyForAiIntent("payment", "Tôi trả tiền thế nào?").contains("VNPAY"), "payment intent");
        verify(ChatService.replyForAiIntent("outside", "tin tức").contains("ngoài phạm vi"), "outside intent");
        verify(ChatService.replyForAiIntent("bad-intent", "giá áo 200k").contains("chưa"), "invalid intent fallback");
        System.setProperty("hd.chat.ollama.enabled", "false");
        verify(OllamaIntentClient.classify("xin chào") == null, "disabled local AI fallback");
    }
}
