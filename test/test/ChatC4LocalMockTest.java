package test;

import service.OllamaIntentClient;

public class ChatC4LocalMockTest {
  public static void main(String[] args) {
    System.setProperty("hd.chat.ollama.enabled", "true");
    String i = OllamaIntentClient.classify("Tôi muốn trả tiền qua VNPAY");
    if (!"payment".equals(i))
      throw new AssertionError("unexpected intent: " + i);
    System.out.println("PASS local Ollama JSON /api/generate integration");
  }
}
