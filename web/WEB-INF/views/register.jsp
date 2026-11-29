<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
    <%@ taglib prefix="c" uri="jakarta.tags.core" %>
        <%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
            <fmt:setLocale value="vi_VN" />
            <c:import url="/WEB-INF/inc/header.jsp" />
            <c:import url="/WEB-INF/inc/navbar.jsp" />
            <c:import url="/WEB-INF/inc/flash.jsp" />
            <main class="container-xl hd-page-main py-5">
                <div class="hd-account-wrap">
                    <div class="hd-account-box shadow-sm">
                        <h1 class="h4 text-center fw-bold mb-4">Tạo tài khoản HDSports</h1>
                        <form method="post" action="${pageContext.request.contextPath}/register">
                            <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                            <div class="mb-3"><label class="form-label" for="regName">Họ và tên</label><input
                                    id="regName" name="name" class="form-control" maxlength="150" required
                                    autocomplete="name"></div>
                            <div class="mb-3"><label class="form-label" for="regPhone">Số điện thoại</label><input
                                    id="regPhone" name="phone" class="form-control" maxlength="10" inputmode="numeric"
                                    pattern="0[0-9]{9}" required autocomplete="tel"></div>
                            <div class="mb-3"><label class="form-label" for="regEmail">Email</label><input id="regEmail"
                                    type="email" name="email" class="form-control" maxlength="190" required
                                    autocomplete="email"></div>
                            <div class="mb-3"><label class="form-label" for="regPass">Mật khẩu (ít nhất 8 ký
                                    tự)</label><input id="regPass" type="password" name="password" class="form-control"
                                    minlength="8" required autocomplete="new-password"></div>
                            <div class="form-check mb-3"><input class="form-check-input" type="checkbox"
                                    id="agreePolicy" name="agree" required><label class="form-check-label small"
                                    for="agreePolicy">Tôi đã đọc và đồng ý với <a
                                        href="${pageContext.request.contextPath}/coming-soon">chính sách bảo
                                        mật</a></label></div>
                            <button class="btn hd-btn-primary w-100 mb-3" type="submit">ĐĂNG KÝ TÀI KHOẢN</button>
                        </form>
                        <div class="hd-account-links"><a href="${pageContext.request.contextPath}/login">Đăng nhập</a><a
                                href="${pageContext.request.contextPath}/coming-soon">Quên mật khẩu?</a></div>
                    </div>
                </div>
            </main>
            <c:import url="/WEB-INF/inc/footer.jsp" />
