<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
  <footer class="hd-footer mt-auto">
    <div class="hd-footer-bar">
      <div class="container-xl d-flex flex-wrap justify-content-between align-items-center gap-2 py-3"><strong>HDSports
          — Vận động mỗi ngày</strong><a href="${pageContext.request.contextPath}/category">Khám phá bộ sưu tập <i
            class="bi bi-arrow-right"></i></a></div>
    </div>
    <%-- SỬA: Ba cột footer cân đối, cùng chiều rộng và khoảng cách. --%>
      <div class="container-xl hd-footer-main">
        <div class="row row-cols-1 row-cols-md-2 row-cols-lg-3 g-4 g-lg-5 hd-footer-columns">
          <section class="col hd-footer-column" aria-labelledby="hd-footer-about-title">
            <h2 class="hd-footer-heading" id="hd-footer-about-title">HDSports</h2>
            <p class="hd-footer-description">Trang phục, giày và phụ kiện dành cho những khoảnh khắc vận động mỗi ngày.
            </p>
            <div class="hd-footer-contact">
              <p>Email: hdsports@gmail.com</p>
              <p>Hotline: 1900 9999</p>
            </div>
          </section>
          <nav class="col hd-footer-column" aria-labelledby="hd-footer-support-title">
            <h2 class="hd-footer-heading" id="hd-footer-support-title">Hỗ trợ</h2>
            <div class="hd-footer-links">
              <a href="${pageContext.request.contextPath}/support#bao-mat">Thông tin bảo mật</a>
              <a href="${pageContext.request.contextPath}/support#doi-tra">Hỗ trợ đổi trả</a>
              <a href="${pageContext.request.contextPath}/support#van-chuyen">Thông tin vận chuyển</a>
              <a href="${pageContext.request.contextPath}/orders">Theo dõi đơn hàng</a>
            </div>
          </nav>
          <section class="col hd-footer-column" aria-labelledby="hd-footer-payment-title">
            <h2 class="hd-footer-heading" id="hd-footer-payment-title">Phương thức thanh toán</h2>
            <div class="hd-footer-payment-logos" aria-label="Phương thức thanh toán tại HDSports">
              <span class="hd-footer-payment-item hd-real-pay-vnpay-logo px-3 fw-semibold"
                title="Thanh toán qua VNPAY"><strong>VN</strong>PAY</span>
              <span class="hd-footer-payment-item " title="Visa"><img
                  src="${pageContext.request.contextPath}/assets/images/payment/visa-demo.svg" alt="Visa"
                  loading="lazy"></span>
              <span class="hd-footer-payment-item " title="Mastercard"><img
                  src="${pageContext.request.contextPath}/assets/images/payment/mastercard-demo.svg" alt="Mastercard"
                  loading="lazy"></span>
              <span class="hd-footer-payment-item " title="American Express"><img
                  src="${pageContext.request.contextPath}/assets/images/payment/amex-demo.svg" alt="American Express"
                  loading="lazy"></span>
              <span class="hd-footer-payment-item " title="JCB"><img
                  src="${pageContext.request.contextPath}/assets/images/payment/jcb-demo.svg" alt="JCB"
                  loading="lazy"></span>
              <span class="hd-footer-payment-item " title="UnionPay"><img
                  src="${pageContext.request.contextPath}/assets/images/payment/unionpay-demo.svg" alt="UnionPay"
                  loading="lazy"></span>
              <span class="hd-footer-payment-item is-icon" title="Biểu tượng thanh toán QR"><img
                  src="${pageContext.request.contextPath}/assets/images/payment/qr-icon-demo.svg"
                  alt="Biểu tượng thanh toán QR" loading="lazy"></span>
              <span class="hd-footer-payment-item is-icon" title="Thanh toán khi nhận hàng"><img
                  src="${pageContext.request.contextPath}/assets/images/payment/cod-demo.svg" alt="COD"
                  loading="lazy"></span>
            </div>
          </section>
        </div>
      </div>
      <div class="hd-footer-bottom text-center py-3">© HDSports</div>
  </footer>
  <%-- C1: Trợ lý ảo HDSports trên mọi trang khách --%>
    <jsp:include page="/WEB-INF/inc/chatbot.jsp" />
    <script src="${pageContext.request.contextPath}/assets/js/hdsports-chatbot.js?v=2" accesskey="  "defer></script>
    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
    <script src="${pageContext.request.contextPath}/assets/js/hdsports.js" defer></script>
    <script src="${pageContext.request.contextPath}/assets/js/hdsports-addresses.js"></script>
    <script src="${pageContext.request.contextPath}/assets/js/hdsports-cart.js"></script>
    </body>

    </html>