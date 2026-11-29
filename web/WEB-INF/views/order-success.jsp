<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
  <%@ taglib prefix="c" uri="jakarta.tags.core" %>
    <%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
      <fmt:setLocale value="vi_VN" />
      <c:import url="/WEB-INF/inc/header.jsp" />
      <c:import url="/WEB-INF/inc/navbar.jsp" />
      <main class="container-xl hd-page-main py-5">
        <div class="mx-auto border rounded-3 p-4 p-lg-5" style="max-width:760px">
          <div class="text-center mb-4"><i class="bi bi-check-circle-fill text-success display-4"
              aria-hidden="true"></i>
            <h1 class="h3 fw-bold mt-3">Đặt hàng thành công!</h1>
            <p>HDSports đã ghi nhận đơn <strong>
                <c:out value="${order.orderCode}" />
              </strong>.</p>
            <c:choose>
              <c:when test="${order.paymentMethod eq 'vnpay'}">
                <p class="alert alert-info">Trạng thái thanh toán: <strong>
                    <c:choose>
                      <c:when test="${order.paymentStatus eq 'paid'}">Đã thanh toán</c:when>
                      <c:when test="${order.paymentStatus eq 'pending'}">Đang xác nhận</c:when>
                      <c:when test="${order.paymentStatus eq 'failed'}">Thanh toán chưa thành công</c:when>
                      <c:when test="${order.paymentStatus eq 'expired'}">Đã hết hạn</c:when>
                      <c:otherwise>Chưa thanh toán</c:otherwise>
                    </c:choose>
                  </strong>. Xem chi tiết đơn hàng để cập nhật kết quả.</p>
              </c:when>
              <c:otherwise>
                <p class="alert alert-info">Thanh toán khi nhận hàng (COD). Vui lòng thanh toán khi đơn hàng được giao.
                </p>
              </c:otherwise>
            </c:choose>
          </div>
          <h2 class="h5 fw-bold">Chi tiết đơn hàng</h2>
          <c:forEach items="${order.items}" var="it">
            <div class="d-flex justify-content-between gap-3 py-2 border-bottom">
              <span>
                <c:out value="${it.productName}" /> ·
                <c:out value="${it.size}" /> /
                <c:out value="${it.color}" /> × ${it.quantity}
              </span>
              <strong>
                <fmt:formatNumber value="${it.price * it.quantity}" pattern="#,##0" />₫
              </strong>
            </div>
          </c:forEach>
          <div class="d-flex justify-content-between mt-3"><span>Giảm giá</span><span>−
              <fmt:formatNumber value="${order.discount}" pattern="#,##0" />₫
            </span></div>
          <div class="d-flex justify-content-between mt-2"><strong>Tổng thanh toán</strong><strong class="hd-price">
              <fmt:formatNumber value="${order.total}" pattern="#,##0" />₫
            </strong></div>
          <p class="small text-secondary mt-3">Người nhận:
            <c:out value="${order.receiverName}" /> –
            <c:out value="${order.receiverPhone}" />
          </p>
          <p class="small text-secondary">
            <c:out value="${order.address}" />,
            <c:out value="${order.ward}" />,
            <c:out value="${order.district}" />,
            <c:out value="${order.province}" />
          </p>
          <div class="d-flex flex-wrap gap-2 mt-4"><a class="btn hd-btn-primary"
              href="${pageContext.request.contextPath}/orders?code=${order.orderCode}">Xem chi tiết đơn</a>
            <a class="btn btn-outline-secondary" href="${pageContext.request.contextPath}/home">Tiếp tục mua hàng</a>
          </div>
        </div>
      </main>
      <c:import url="/WEB-INF/inc/footer.jsp" />