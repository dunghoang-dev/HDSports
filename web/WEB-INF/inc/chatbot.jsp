<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
    <%-- C1: chỉ hiển thị trên các trang có footer khách hàng --%>
        <div id="hdChatbot" class="hd-chatbot" data-chat-url="${pageContext.request.contextPath}/chat">
            <button type="button" class="hd-chatbot-launcher" id="hdChatToggle" aria-label="Mở Trợ lý ảo HDSports"
                aria-expanded="false" aria-controls="hdChatPanel">
                <i class="bi bi-chat-dots-fill" aria-hidden="true"></i>
                <span class="hd-chatbot-launcher-label">Hỗ trợ</span>
            </button>
            <section id="hdChatPanel" class="hd-chatbot-panel" role="region" aria-label="Trợ lý ảo HDSports" hidden>
                <header class="hd-chatbot-head">
                    <span class="hd-chatbot-avatar"><i class="bi bi-robot" aria-hidden="true"></i></span>
                    <span class="hd-chatbot-headings"><strong>Trợ lý ảo HDSports</strong>
                        <small>Hỗ trợ tự động · Không phải người thật</small></span>
                    <button id="hdChatClose" class="hd-chatbot-close" type="button" aria-label="Đóng chatbot">
                        <i class="bi bi-x-lg" aria-hidden="true"></i>
                    </button>
                </header>
                <div id="hdChatMessages" class="hd-chatbot-messages" role="log" aria-live="polite"
                    aria-relevant="additions">
                    <p class="hd-chatbot-bubble hd-chatbot-bot">Xin chào! Mình là <strong>Trợ lý ảo HDSports</strong>,
                        hệ thống hỗ trợ tự động, không phải nhân viên thật. Mình có thể hướng dẫn mua sắm,
                        thanh toán và theo dõi đơn hàng.</p>
                </div>
                <div id="hdChatQuick" class="hd-chatbot-quick" aria-label="Câu hỏi gợi ý">
                    <button type="button" data-question="Tìm sản phẩm thể thao">Tìm sản phẩm</button>
                    <button type="button" data-question="Hướng dẫn thanh toán VNPAY">Thanh toán</button>
                    <button type="button" data-question="Theo dõi đơn hàng">Đơn hàng</button>
                </div>
                <p class="hd-chatbot-warning">Không gửi mật khẩu, mã OTP hoặc thông tin thẻ thanh toán.</p>
                <form id="hdChatForm" class="hd-chatbot-form" autocomplete="off">
                    <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                    <label for="hdChatInput" class="visually-hidden">Nhập câu hỏi</label>
                    <input type="text" id="hdChatInput" name="message" maxlength="400" required
                        placeholder="Nhập câu hỏi về HDSports…" aria-label="Nhập câu hỏi về HDSports">
                    <button type="submit" id="hdChatSend" aria-label="Gửi câu hỏi"><i class="bi bi-send-fill"
                            aria-hidden="true"></i></button>
                </form>
            </section>
        </div>