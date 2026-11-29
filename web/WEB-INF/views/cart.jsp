<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
  <%@ taglib prefix="c" uri="jakarta.tags.core" %>
    <%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
      <%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
        <fmt:setLocale value="vi_VN" />
        <c:import url="/WEB-INF/inc/header.jsp" />
        <c:import url="/WEB-INF/inc/navbar.jsp" />
        <c:import url="/WEB-INF/inc/flash.jsp" />
        <main class="container-xl py-4 py-lg-5 hd-page-main">
          <nav aria-label="breadcrumb">
            <ol class="breadcrumb small">
              <li class="breadcrumb-item"><a href="${pageContext.request.contextPath}/home">Trang chủ</a></li>
              <li class="breadcrumb-item active">Giỏ hàng</li>
            </ol>
          </nav>
          <h1 class="h3 fw-bold mb-4">Giỏ hàng của bạn (
            <c:out value="${sessionScope.cart.totalQuantity}" /> sản phẩm)
          </h1>
          <c:choose>
            <c:when test="${empty sessionScope.cart or sessionScope.cart.totalQuantity == 0}">
              <div class="text-center py-5"><i class="bi bi-bag fs-1"></i>
                <p class="mt-3">Giỏ hàng đang trống.</p><a class="btn hd-btn-primary"
                  href="${pageContext.request.contextPath}/home">Tiếp tục mua hàng</a>
              </div>
            </c:when>
            <c:otherwise>
              <div class="row g-4 align-items-start">
                <section class="col-lg-7" aria-label="Thông tin giao hàng">
                  <div class="hd-cart-panel">
                    <h2 class="h5 fw-bold mb-3">THÔNG TIN GIAO HÀNG</h2>
                    <form id="hdCheckoutForm" method="post" action="${pageContext.request.contextPath}/checkout">
                      <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                      <div class="row g-3">
                        <div class="col-md-6"><label class="form-label" for="hdReceiver">Họ tên *</label><input
                            class="form-control" id="hdReceiver" name="receiverName" maxlength="250" required
                            value="${fn:escapeXml(sessionScope.currentUser.name)}"></div>
                        <div class="col-md-6"><label class="form-label" for="hdReceiverPhone">Điện thoại *</label><input
                            class="form-control" id="hdReceiverPhone" name="receiverPhone" type="tel" maxlength="10"
                            pattern="0[0-9]{9}" required value="${fn:escapeXml(sessionScope.currentUser.phone)}"></div>
                        <div class="col-md-4"><label class="form-label" for="hdProvince">Tỉnh/Thành *</label><select
                            class="form-select" id="hdProvince" name="province" required>
                            <option value="">Chọn tỉnh/thành</option>
                          </select></div>
                        <div class="col-md-4"><label class="form-label" for="hdDistrict">Quận/Huyện *</label><select
                            class="form-select" id="hdDistrict" name="district" required>
                            <option value="">Chọn quận/huyện</option>
                          </select></div>
                        <div class="col-md-4"><label class="form-label" for="hdWard">Phường/Xã *</label><select
                            class="form-select" id="hdWard" name="ward" required>
                            <option value="">Chọn phường/xã</option>
                          </select></div>
                        <div class="col-12"><label class="form-label" for="hdAddress">Địa chỉ cụ thể *</label><input
                            class="form-control" id="hdAddress" name="address" maxlength="500" required
                            placeholder="Số nhà, tên đường..."></div>
                        <div class="col-12"><label class="form-label" for="hdNote">Ghi chú</label><textarea
                            class="form-control" id="hdNote" name="note" rows="3" maxlength="1000"></textarea></div>
                      </div>
                      <h2 class="h5 fw-bold mt-4 mb-3">PHƯƠNG THỨC THANH TOÁN</h2>
                      <div class="hd-real-payments" role="radiogroup" aria-label="Phương thức thanh toán">
                        <label class="hd-real-pay-row">
                          <input type="radio" name="paymentMethod" value="cod" checked>
                          <span>Thanh toán khi nhận hàng (COD)</span>
                          <img src="${pageContext.request.contextPath}/assets/images/payment/cod-demo.svg" width="28"
                            height="28" alt="" aria-hidden="true">
                        </label>
                        <label class="hd-real-pay-row">
                          <input type="radio" name="paymentMethod" value="vnpay" data-gateway-choice>
                          <span>Thanh toán trực tuyến qua VNPAY</span>
                          <span class="hd-checkout-payment-logos" aria-label="Các biểu tượng thanh toán qua cổng VNPAY">
                            <span class="hd-footer-payment-item " title="Visa"><img
                                src="${pageContext.request.contextPath}/assets/images/payment/visa-demo.svg" alt="Visa"
                                loading="lazy"></span>
                            <span class="hd-footer-payment-item " title="Mastercard"><img
                                src="${pageContext.request.contextPath}/assets/images/payment/mastercard-demo.svg"
                                alt="Mastercard" loading="lazy"></span>
                            <span class="hd-footer-payment-item " title="American Express"><img
                                src="${pageContext.request.contextPath}/assets/images/payment/amex-demo.svg"
                                alt="American Express" loading="lazy"></span>
                            <span class="hd-footer-payment-item " title="JCB"><img
                                src="${pageContext.request.contextPath}/assets/images/payment/jcb-demo.svg" alt="JCB"
                                loading="lazy"></span>
                            <span class="hd-footer-payment-item " title="UnionPay"><img
                                src="${pageContext.request.contextPath}/assets/images/payment/unionpay-demo.svg"
                                alt="UnionPay" loading="lazy"></span>
                            <span class="hd-footer-payment-item is-icon" title="Biểu tượng thanh toán QR"><img
                                src="${pageContext.request.contextPath}/assets/images/payment/qr-icon-demo.svg"
                                alt="Biểu tượng thanh toán QR" loading="lazy"></span>
                            <span class="hd-footer-payment-item hd-real-pay-vnpay-logo px-3 fw-semibold"
                              title="Thanh toán qua VNPAY"><strong>VN</strong>PAY</span>
                          </span>
                        </label>
                      </div>
                      <p class="small text-secondary mt-2 mb-0">Bạn sẽ được chuyển đến cổng VNPAY để lựa chọn phương
                        thức thanh toán phù hợp.</p>
                    </form>
                    <div class="alert alert-info mt-3 mb-0 small" role="status">Giá bán, ưu đãi và tình trạng hàng sẽ
                      được kiểm tra trước khi xác nhận đơn. Bạn có thể theo dõi tình trạng thanh toán tại mục Đơn hàng
                      của tôi.</div>
                  </div>
                </section>
                <aside class="col-lg-5" aria-label="Đơn hàng của bạn">
                  <div class="hd-cart-panel">
                    <h2 class="h5 fw-bold mb-3">ĐƠN HÀNG CỦA BẠN</h2>
                    <c:forEach items="${sessionScope.cart.items}" var="line">
                      <div class="hd-cart-line hd-cart-line-unified">
                        <a href="${pageContext.request.contextPath}/product?id=${line.productId}">
                          <img class="hd-cart-photo"
                            src="${pageContext.request.contextPath}/${fn:escapeXml(line.image)}"
                            alt="${fn:escapeXml(line.name)}"
                            onerror="this.onerror=null;this.src='${pageContext.request.contextPath}/assets/images/placeholder.svg'">
                        </a>
                        <div class="hd-cart-line-body">
                          <a class="fw-semibold" href="${pageContext.request.contextPath}/product?id=${line.productId}">
                            <c:out value="${line.name}" />
                          </a>
                          <div class="hd-variant-controls" data-hd-variant-picker data-product-id="${line.productId}"
                            data-current-id="${line.variantId}" data-current-size="${fn:escapeXml(line.size)}"
                            data-current-color="${fn:escapeXml(line.color)}"
                            data-variants-url="${pageContext.request.contextPath}/product/variants?productId=${line.productId}">
                            <label><span class="visually-hidden">Màu sắc</span><select class="hd-pill-select"
                                data-hd-color aria-label="Chọn màu sắc">
                                <option>
                                  <c:out value="${line.color}" />
                                </option>
                              </select></label>
                            <label><span class="visually-hidden">Kích thước</span><select class="hd-pill-select"
                                data-hd-size aria-label="Chọn kích thước">
                                <option>
                                  <c:out value="${line.size}" />
                                </option>
                              </select></label>
                            <form method="post" action="${pageContext.request.contextPath}/cart"
                              class="hd-variant-change-form">
                              <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                              <input type="hidden" name="action" value="variant">

                              <input type="hidden" name="variantId" value="${line.variantId}">
                              <input type="hidden" name="newVariantId" value="${line.variantId}" data-hd-target-variant>
                            </form>
                          </div>
                          <div class="hd-cart-purchase">
                            <span class="hd-price hd-cart-unit">
                              <fmt:formatNumber value="${line.price}" pattern="#,##0" />₫
                            </span>
                            <span class="hd-cart-times" aria-hidden="true">×</span>
                            <form method="post" action="${pageContext.request.contextPath}/cart"
                              class="hd-cart-qty-form">
                              <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                              <input type="hidden" name="action" value="update">
                              <input type="hidden" name="variantId" value="${line.variantId}">
                              <label class="visually-hidden" for="quantity${line.variantId}">Số lượng</label>
                              <div class="hd-stepper" data-hd-stepper>
                                <button type="button" class="hd-stepper-button" data-hd-step="-1"
                                  aria-label="Giảm số lượng">−</button>
                                <input id="quantity${line.variantId}" class="hd-stepper-value" type="number"
                                  name="quantity" min="1" max="${line.stock gt 99 ? 99 : line.stock}"
                                  value="${line.quantity}" data-hd-auto-qty readonly aria-label="Số lượng">
                                <button type="button" class="hd-stepper-button" data-hd-step="1"
                                  aria-label="Tăng số lượng">+</button>
                              </div>
                            </form>
                            <strong class="hd-price hd-cart-total">
                              <fmt:formatNumber value="${line.lineTotal}" pattern="#,##0" />₫
                            </strong>
                          </div>
                          <form method="post" action="${pageContext.request.contextPath}/cart"
                            class="hd-cart-delete-form">
                            <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                            <input type="hidden" name="action" value="delete">
                            <input type="hidden" name="variantId" value="${line.variantId}">
                            <button type="submit" class="hd-mini-delete">Xóa <i class="bi bi-trash"
                                aria-hidden="true"></i></button>
                          </form>
                        </div>
                      </div>
                    </c:forEach>
                    <form method="post" action="${pageContext.request.contextPath}/coupon" class="mt-3 d-flex gap-2">
                      <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}"><input type="hidden"
                        name="action" value="apply"><label class="visually-hidden" for="hdCoupon">Mã giảm
                        giá</label><input id="hdCoupon" name="code" class="form-control" maxlength="30"
                        placeholder="Mã giảm giá" value="${fn:escapeXml(couponCode)}"><button class="btn hd-btn-primary"
                        type="submit">Áp dụng</button>
                    </form>
                    <c:if test="${not empty couponCode}">
                      <form method="post" action="${pageContext.request.contextPath}/coupon" class="mt-2"><input
                          type="hidden" name="_csrf" value="${sessionScope.csrfToken}"><input type="hidden"
                          name="action" value="remove"><button type="submit"
                          class="btn btn-link text-secondary p-0 small">Bỏ mã
                          <c:out value="${couponCode}" />
                        </button></form>
                    </c:if>
                    <c:if test="${not empty couponError}">
                      <div class="small text-danger mt-2">
                        <c:out value="${couponError}" />
                      </div>
                    </c:if>
                    <div class="d-flex justify-content-between mt-4"><span>Tạm tính</span><span>
                        <fmt:formatNumber value="${cartSubtotal}" pattern="#,##0" />₫
                      </span></div>
                    <div class="d-flex justify-content-between mt-2"><span>Giảm giá</span><span>−
                        <fmt:formatNumber value="${cartDiscount}" pattern="#,##0" />₫
                      </span></div>
                    <div class="d-flex justify-content-between align-items-center mt-3 pt-3 border-top fw-bold">
                      <span>TỔNG CỘNG</span><strong class="hd-price fs-4">
                        <fmt:formatNumber value="${cartTotal}" pattern="#,##0" />₫
                      </strong>
                    </div>
                    <p class="text-secondary small mt-2">Giá trên chưa bao gồm phí vận chuyển.</p>
                    <div class="d-grid gap-2"><a href="${pageContext.request.contextPath}/home"
                        class="btn btn-outline-secondary">TIẾP TỤC MUA HÀNG</a><button type="submit"
                        form="hdCheckoutForm" class="btn hd-btn-primary">HOÀN TẤT ĐƠN HÀNG</button></div>
                  </div>
                </aside>
              </div>
            </c:otherwise>
          </c:choose>
        </main>
        <c:import url="/WEB-INF/inc/footer.jsp" />