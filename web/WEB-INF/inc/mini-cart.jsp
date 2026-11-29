<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
  <%@ taglib prefix="c" uri="jakarta.tags.core" %>
    <%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
      <%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
        <fmt:setLocale value="vi_VN" />
        <div class="hd-mini-cart dropdown-menu dropdown-menu-end p-3"
          data-cart-count="${empty sessionScope.cart ? 0 : sessionScope.cart.totalQuantity}"
          aria-label="Giỏ hàng thu nhỏ">
          <h2 class="h6 fw-bold hd-mini-title">GIỎ HÀNG CỦA BẠN (
            <c:out value="${empty sessionScope.cart ? 0 : sessionScope.cart.totalQuantity}" /> sản phẩm)
          </h2>
          <c:choose>
            <c:when test="${empty sessionScope.cart or sessionScope.cart.totalQuantity == 0}">
              <p class="small text-secondary my-3">Giỏ hàng trống.</p>
            </c:when>
            <c:otherwise>
              <div class="hd-mini-cart-scroll">
                <c:forEach items="${sessionScope.cart.items}" var="line">
                  <div class="hd-mini-line">
                    <a class="hd-mini-photo" href="${pageContext.request.contextPath}/product?id=${line.productId}">
                      <img src="${pageContext.request.contextPath}/${fn:escapeXml(line.image)}" width="75" height="75"
                        alt="${fn:escapeXml(line.name)}"
                        onerror="this.onerror=null;this.src='${pageContext.request.contextPath}/assets/images/placeholder.svg'">
                    </a>
                    <div class="hd-mini-body">
                      <a class="hd-mini-name" href="${pageContext.request.contextPath}/product?id=${line.productId}">
                        <c:out value="${line.name}" />
                      </a>
                      <div class="hd-variant-controls" data-hd-variant-picker data-product-id="${line.productId}"
                        data-current-id="${line.variantId}" data-current-size="${fn:escapeXml(line.size)}"
                        data-current-color="${fn:escapeXml(line.color)}"
                        data-variants-url="${pageContext.request.contextPath}/product/variants?productId=${line.productId}">
                        <label><span class="visually-hidden">Màu sắc</span><select class="hd-pill-select" data-hd-color
                            aria-label="Chọn màu sắc">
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
                          class="hd-variant-change-form" data-hd-mini-action>
                          <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                          <input type="hidden" name="action" value="variant">
                          <input type="hidden" name="quick" value="1">
                          <input type="hidden" name="variantId" value="${line.variantId}">
                          <input type="hidden" name="newVariantId" value="${line.variantId}" data-hd-target-variant>
                        </form>
                      </div>
                      <div class="hd-mini-purchase">
                        <span class="hd-mini-unit">
                          <fmt:formatNumber value="${line.price}" pattern="#,##0" />₫
                        </span>
                        <span class="hd-mini-multiply" aria-hidden="true">×</span>
                        <form class="hd-cart-qty-form" action="${pageContext.request.contextPath}/cart" method="post"
                          data-hd-mini-action>
                          <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                          <input type="hidden" name="action" value="update">
                          <input type="hidden" name="quick" value="1">
                          <input type="hidden" name="variantId" value="${line.variantId}">
                          <label class="visually-hidden" for="miniQty${line.variantId}">Số lượng</label>
                          <div class="hd-stepper" data-hd-stepper>
                            <button type="button" class="hd-stepper-button" data-hd-step="-1"
                              aria-label="Giảm số lượng">−</button>
                            <input id="miniQty${line.variantId}" class="hd-stepper-value" type="number" name="quantity"
                              min="1" max="${line.stock gt 99 ? 99 : line.stock}" value="${line.quantity}"
                              data-hd-auto-qty readonly aria-label="Số lượng">
                            <button type="button" class="hd-stepper-button" data-hd-step="1"
                              aria-label="Tăng số lượng">+</button>
                          </div>
                        </form>
                        <strong class="hd-mini-total hd-price">
                          <fmt:formatNumber value="${line.lineTotal}" pattern="#,##0" />₫
                        </strong>
                      </div>
                      <div class="hd-mini-bottom">
                        <form action="${pageContext.request.contextPath}/cart" method="post" data-hd-mini-action>
                          <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                          <input type="hidden" name="action" value="delete">
                          <input type="hidden" name="quick" value="1">
                          <input type="hidden" name="variantId" value="${line.variantId}">
                          <button type="submit" class="hd-mini-delete">Xóa <i class="bi bi-trash"
                              aria-hidden="true"></i></button>
                        </form>
                      </div>
                    </div>
                  </div>
                </c:forEach>
              </div>
            </c:otherwise>
          </c:choose>
          <div class="hd-mini-actions mt-3">
            <a class="btn btn-outline-secondary btn-sm" href="${pageContext.request.contextPath}/home"><i
                class="bi bi-arrow-left" aria-hidden="true"></i> TIẾP TỤC MUA HÀNG</a>
            <a class="btn hd-btn-primary btn-sm" href="${pageContext.request.contextPath}/cart">CHI TIẾT ĐƠN HÀNG</a>
          </div>
        </div>