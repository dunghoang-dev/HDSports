<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
  <%@ taglib prefix="c" uri="jakarta.tags.core" %>
    <c:import url="/WEB-INF/inc/header.jsp" />
    <c:import url="/WEB-INF/inc/navbar.jsp" />
    <c:import url="/WEB-INF/inc/flash.jsp" />
    <main class="container-xl hd-page-main py-5">
      <nav class="small mb-3"><a href="${pageContext.request.contextPath}/home">Trang chủ</a> / Trung tâm hỗ trợ</nav>
      <h1 class="h2 fw-bold mb-3">Thông tin và hỗ trợ</h1>
      <p class="text-secondary mb-4">Những thông tin hữu ích khi lựa chọn sản phẩm và theo dõi đơn hàng tại HDSports.
      </p>
      <div class="row g-4">
        <section class="col-lg-4" id="van-chuyen">
          <div class="border rounded-4 p-4 h-100">
            <h2 class="h5 fw-bold"><i class="bi bi-truck me-2"></i>Giao nhận</h2>
            <p class="mb-0">Vui lòng cung cấp đầy đủ địa chỉ và số điện thoại nhận hàng khi đặt mua. Bạn có thể theo dõi
              trạng thái xử lý và giao hàng trong mục Đơn hàng của tôi.</p>
          </div>
        </section>
        <section class="col-lg-4" id="doi-tra">
          <div class="border rounded-4 p-4 h-100">
            <h2 class="h5 fw-bold"><i class="bi bi-arrow-repeat me-2"></i>Hỗ trợ đơn hàng</h2>
            <p class="mb-0">Hãy kiểm tra kỹ kích thước, màu sắc và số lượng trước khi đặt. Với đơn COD đang chờ xác
              nhận, bạn có thể hủy trực tiếp ở trang chi tiết đơn theo điều kiện hiển thị.</p>
          </div>
        </section>
        <section class="col-lg-4" id="bao-mat">
          <div class="border rounded-4 p-4 h-100">
            <h2 class="h5 fw-bold"><i class="bi bi-shield-lock me-2"></i>Bảo vệ tài khoản</h2>
            <p class="mb-0">Hãy bảo mật mật khẩu đăng nhập. HDSports sử dụng thông tin người nhận bạn cung cấp để tạo và
              hiển thị đơn hàng trong tài khoản của bạn.</p>
          </div>
        </section>
      </div>
      <div class="mt-4 d-flex flex-wrap gap-2"><a class="btn hd-btn-primary"
          href="${pageContext.request.contextPath}/orders">Đơn hàng của tôi</a>
        <a class="btn btn-outline-secondary" href="${pageContext.request.contextPath}/category">Tiếp tục mua sắm</a>
      </div>
    </main>
    <c:import url="/WEB-INF/inc/footer.jsp" />