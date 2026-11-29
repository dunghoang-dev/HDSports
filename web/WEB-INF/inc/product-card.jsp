<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
  <%@ taglib prefix="c" uri="jakarta.tags.core" %>
    <%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
      <%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
        <fmt:setLocale value="vi_VN" />
        <article class="hd-product-card h-100">
          <a href="${pageContext.request.contextPath}/product?id=${item.id}"
            class="hd-product-image position-relative d-block">
            <img loading="lazy" src="${pageContext.request.contextPath}/${fn:escapeXml(item.image)}"
              alt="${fn:escapeXml(item.name)}"
              onerror="this.onerror=null;this.src='${pageContext.request.contextPath}/assets/images/placeholder.svg'">
            <c:choose>
              <c:when test="${item.status eq 'hot'}"><span class="badge hd-hot hd-card-badge">HOT</span></c:when>
              <c:when test="${item.status eq 'new'}"><span class="badge hd-new hd-card-badge">NEW</span></c:when>
            </c:choose>
          </a>
          <div class="p-3 d-flex flex-column flex-grow-1">
            <div class="small text-uppercase text-secondary fw-semibold">
              <c:out value="${item.brandName}" />
            </div>
            <a class="hd-product-title mt-1 mb-2" href="${pageContext.request.contextPath}/product?id=${item.id}">
              <c:out value="${item.name}" />
            </a>
            <div class="mt-auto">
              <div class="hd-price">
                <fmt:formatNumber value="${item.price}" pattern="#,##0" />₫
              </div>
              <c:if test="${not empty item.oldPrice and item.oldPrice gt item.price}">
                <div class="d-flex gap-2 align-items-center flex-wrap"><span class="hd-old-price small">
                    <fmt:formatNumber value="${item.oldPrice}" pattern="#,##0" />₫
                  </span><span class="badge hd-discount">-
                    <fmt:formatNumber value="${(item.oldPrice-item.price)*100/item.oldPrice}" maxFractionDigits="0" />%
                  </span></div>
              </c:if>
            </div>
            <%-- Thêm nhanh 1 chiếc: server chọn variant còn hàng đầu tiên theo ID. --%>
              <form class="hd-card-quick-add mt-2 ms-auto" action="${pageContext.request.contextPath}/cart"
                method="post" data-hd-quick-add>
                <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                <input type="hidden" name="action" value="quick-add">
                <input type="hidden" name="productId" value="${item.id}">
                <input type="hidden" name="quantity" value="1">
                <input type="hidden" name="quick" value="1">
                <button class="hd-card-cart" type="submit" aria-label="Thêm nhanh 1 sản phẩm vào giỏ"
                  title="Thêm nhanh một sản phẩm (chọn size/màu còn hàng đầu tiên)"><i
                    class="bi bi-bag-plus"></i></button>
              </form>
          </div>
        </article>