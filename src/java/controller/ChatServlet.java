package controller;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.SQLException;
import service.ChatService;
import service.ChatCatalogService;
import service.OllamaIntentClient;
import service.ChatOrderService;

/** C4: Endpoint chatbot, MySQL + AI Ollama cục bộ tùy chọn. */
@WebServlet("/chat")
public class ChatServlet extends HttpServlet {
    private static final int MAX_LENGTH = 400;
    private static final int MAX_PER_MINUTE = 15;
    private static final String RATE_KEY = "hdChatRate";

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws IOException {
        res.setCharacterEncoding("UTF-8");
        res.setContentType("application/json;charset=UTF-8");
        res.setHeader("Cache-Control", "no-store");
        res.setHeader("X-Content-Type-Options", "nosniff");

        String message = req.getParameter("message");
        if (message == null || message.isBlank() || message.length() > MAX_LENGTH) {
            res.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            send(res, false, "Câu hỏi phải có nội dung và không quá " + MAX_LENGTH + " ký tự.");
            return;
        }
        HttpSession session = req.getSession();
        synchronized (session) {
            long now = System.currentTimeMillis();
            long[] counter = (long[]) session.getAttribute(RATE_KEY);
            if (counter == null || now - counter[0] >= 60_000L || now < counter[0]) {
                counter = new long[] { now, 0L };
                session.setAttribute(RATE_KEY, counter);
            }
            if (counter[1] >= MAX_PER_MINUTE) {
                res.setStatus(429);
                send(res, false, "Bạn đã gửi nhiều câu hỏi. Vui lòng thử lại sau ít phút.");
                return;
            }
            counter[1]++;
        }
        // Mandatory server-side checks before any Ollama request.
        // Do not log or persist raw messages.
        String blocked = ChatService.mandatoryReplyIfAny(message);
        if (blocked != null) {
            send(res, true, blocked);
            return;
        }
        try {
            // C5: order requests are handled in Java, before product search or Ollama.
            // This path never trusts user IDs or account information from the request.
            if (ChatOrderService.isOrderQuestion(message)) {
                sendOrders(res, ChatOrderService.lookup(message, session, req.getContextPath()));
                return;
            }
            ChatCatalogService.Result catalog = ChatService.catalogResultIfEligible(message, req.getContextPath());
            if (catalog != null) {
                sendCatalog(res, catalog);
                return;
            }

            // C4: local Ollama is optional. Its output is only a trusted ENUM
            // after validation, NEVER a customer-visible AI-generated claim.
            String intent = OllamaIntentClient.classify(message);
            if ("product".equals(intent)) {
                sendCatalog(res, ChatCatalogService.search(message, req.getContextPath()));
            } else if ("order".equals(intent)) {
                sendOrders(res, ChatOrderService.lookup(message, session, req.getContextPath()));
            } else {
                send(res, true, ChatService.replyForAiIntent(intent, message));
            }
        } catch (SQLException | IllegalStateException ex) {
            // Không đưa câu hỏi hoặc thông tin DB ra log; không tiết lộ chi tiết lỗi cho
            // khách.
            getServletContext().log("Chatbot: lỗi truy vấn dữ liệu", ex);
            send(res, true, "Xin lỗi, mình chưa thể kiểm tra dữ liệu HDSports lúc này. "
                    + "Bạn vui lòng thử lại sau hoặc xem thông tin trên website nhé.");
        }
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws IOException {
        res.setHeader("Allow", "POST");
        res.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
    }

    private static void send(HttpServletResponse res, boolean ok, String message) throws IOException {
        res.getWriter().write("{\"ok\":" + ok + ",\"message\":\"" + jsonEscape(message) + "\"}");
    }

    /** Serialize a small, fixed schema; never produce HTML from database text. */
    private static void sendCatalog(HttpServletResponse res, ChatCatalogService.Result result)
            throws IOException {
        StringBuilder json = new StringBuilder(256);
        json.append("{\"ok\":true,\"message\":\"")
                .append(jsonEscape(result.message())).append("\",\"products\":[");
        boolean first = true;
        for (ChatCatalogService.ProductCard p : result.products()) {
            if (!first)
                json.append(',');
            first = false;
            json.append("{\"id\":").append(p.id())
                    .append(",\"name\":\"").append(jsonEscape(p.name())).append('"')
                    .append(",\"price\":").append(p.price())
                    .append(",\"size\":");
            appendNullableString(json, p.size());
            json.append(",\"color\":");
            appendNullableString(json, p.color());
            json.append(",\"stock\":");
            if (p.stock() == null)
                json.append("null");
            else
                json.append(p.stock());
            json.append(",\"url\":\"").append(jsonEscape(p.url())).append('"');
            json.append(",\"imagePath\":");
            appendNullableString(json, p.imagePath());
            json.append('}');
        }
        json.append("]}");
        res.getWriter().write(json.toString());
    }

    /**
     * C5: only owner-scoped order fields are serialized. No addresses, phone or
     * email.
     */
    private static void sendOrders(HttpServletResponse res, ChatOrderService.Result result)
            throws IOException {
        StringBuilder json = new StringBuilder(256);
        json.append("{\"ok\":true,\"message\":\"")
                .append(jsonEscape(result.message())).append("\",\"orders\":[");
        boolean first = true;
        for (ChatOrderService.OrderCard o : result.orders()) {
            if (!first)
                json.append(',');
            first = false;
            json.append("{\"code\":\"").append(jsonEscape(o.code())).append('"')
                    .append(",\"status\":\"").append(jsonEscape(o.status())).append('"')
                    .append(",\"payment\":\"").append(jsonEscape(o.payment())).append('"')
                    .append(",\"total\":").append(o.total())
                    .append(",\"date\":\"").append(jsonEscape(o.date())).append('"')
                    .append('}');
        }
        json.append("]}");
        res.getWriter().write(json.toString());
    }

    private static void appendNullableString(StringBuilder json, String value) {
        if (value == null)
            json.append("null");
        else
            json.append('"').append(jsonEscape(value)).append('"');
    }

    private static String jsonEscape(String s) {
        StringBuilder out = new StringBuilder(s.length() + 16);
        for (int i = 0; i < s.length(); i++) {
            char ch = s.charAt(i);
            switch (ch) {
                case '"' -> out.append("\\\"");
                case '\\' -> out.append("\\\\");
                case '\n' -> out.append("\\n");
                case '\r' -> out.append("\\r");
                case '\t' -> out.append("\\t");
                default -> {
                    if (ch < 0x20)
                        out.append(String.format("\\u%04x", (int) ch));
                    else
                        out.append(ch);
                }
            }
        }
        return out.toString();
    }
}
