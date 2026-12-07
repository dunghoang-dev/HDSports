<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
  <%@ taglib prefix="c" uri="jakarta.tags.core" %>
    <c:import url="/WEB-INF/inc/header.jsp" />
    <c:import url="/WEB-INF/inc/navbar.jsp" />
    <main class="container-xl hd-page-main py-5">
      <div class="border rounded-3 p-4 mx-auto" style="max-width:720px">
        <h1 class="h3 fw-bold">Thông tin thanh toán VNPAY</h1>
        <c:choose>
          <c:when test="${not verified}">
            <div class="alert alert-danger">Chưa thể xác thực kết quả thanh toán. Vui lòng kiểm tra đơn hàng hoặc thử
              lại sau.</div>
          </c:when>
          <c:when test="${paymentStatus eq 'paid'}">
            <div class="alert alert-success">Thanh toán đã được xác nhận. Cảm ơn bạn đã mua sắm tại HDSports!</div>
          </c:when>
          <c:when test="${paymentStatus eq 'refund_required'}">
            <div class="alert alert-warning">VNPAY đã xác nhận thanh toán nhưng đơn đã hết hạn/hủy.
              HDSports đang đối soát và xử lý hoàn tiền; đơn sẽ không tự động được giao. Vui lòng liên hệ hỗ trợ kèm mã đơn.</div>
          </c:when>
          <c:when test="${paymentStatus eq 'failed' or paymentStatus eq 'expired'}">
            <div class="alert alert-warning">Thanh toán chưa thành công hoặc đã hết thời gian thực hiện. Đơn hàng chưa
              được ghi nhận đã thanh toán.</div>
          </c:when>
          <c:otherwise>
            <div class="alert alert-info">HDSports đang chờ xác nhận giao dịch. Bạn có thể xem lại trạng thái tại mục
              Đơn hàng của tôi.</div>
          </c:otherwise>
        </c:choose>
        <c:if test="${not empty orderCode}">
          <p>Mã đơn hàng: <strong>
              <c:out value="${orderCode}" />
            </strong></p>
        </c:if>
        <p class="text-secondary small"><strong>Lưu ý:</strong> Thanh toán VNPAY hiện được kết nối ở môi trường thử
          nghiệm; giao dịch không thu tiền thực tế.</p>
        <a class="btn hd-btn-primary" href="${pageContext.request.contextPath}/orders">Theo dõi đơn hàng</a>
        <a class="btn btn-outline-secondary" href="${pageContext.request.contextPath}/home">Về trang chủ</a>
      </div>
    </main>
    <c:import url="/WEB-INF/inc/footer.jsp" />