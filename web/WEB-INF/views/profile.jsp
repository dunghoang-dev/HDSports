<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
    <%@ taglib prefix="c" uri="jakarta.tags.core" %>
        <%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
            <fmt:setLocale value="vi_VN" />
            <c:import url="/WEB-INF/inc/header.jsp" />
            <c:import url="/WEB-INF/inc/navbar.jsp" />
            <c:import url="/WEB-INF/inc/flash.jsp" />
            <main class="container-xl hd-page-main py-5">
                <h1 class="h3 fw-bold mb-4">Tài khoản của tôi</h1>
                <div class="row g-4">
                    <section class="col-lg-6">
                        <div class="border rounded-3 p-4">
                            <h2 class="h5">Thông tin cá nhân</h2>
                            <p class="small text-secondary">Email:
                                <c:out value="${sessionScope.currentUser.email}" />
                            </p>
                            <form method="post" action="${pageContext.request.contextPath}/profile"><input type="hidden"
                                    name="_csrf" value="${sessionScope.csrfToken}"><input type="hidden" name="action"
                                    value="profile">
                                <div class="mb-3"><label for="profileName" class="form-label">Họ tên</label><input
                                        id="profileName" name="name" class="form-control" maxlength="150" required
                                        value="<c:out value='${sessionScope.currentUser.name}'/>"></div>
                                <div class="mb-3"><label for="profilePhone" class="form-label">Số điện
                                        thoại</label><input id="profilePhone" name="phone" class="form-control"
                                        pattern="0[0-9]{9}" maxlength="10" required
                                        value="<c:out value='${sessionScope.currentUser.phone}'/>"></div>
                                <button class="btn hd-btn-primary" type="submit">Lưu thông tin</button>
                            </form>
                        </div>
                    </section>
                    <section class="col-lg-6">
                        <div class="border rounded-3 p-4">
                            <h2 class="h5">Đổi mật khẩu</h2>
                            <form method="post" action="${pageContext.request.contextPath}/profile"><input type="hidden"
                                    name="_csrf" value="${sessionScope.csrfToken}"><input type="hidden" name="action"
                                    value="password">
                                <div class="mb-3"><label for="oldPass" class="form-label">Mật khẩu hiện
                                        tại</label><input id="oldPass" type="password" name="oldPassword"
                                        class="form-control" required autocomplete="current-password"></div>
                                <div class="mb-3"><label for="newPass" class="form-label">Mật khẩu mới</label><input
                                        id="newPass" type="password" name="newPassword" minlength="8"
                                        class="form-control" required autocomplete="new-password"></div>
                                <button class="btn hd-btn-primary" type="submit">Đổi mật khẩu</button>
                            </form>
                        </div>
                    </section>
                </div>
                <a class="d-inline-block mt-4" href="${pageContext.request.contextPath}/orders">Xem lịch sử đơn hàng</a>
            </main>
            <c:import url="/WEB-INF/inc/footer.jsp" />