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
                        <h1 class="h4 text-center fw-bold mb-4">Đăng nhập</h1>
                        <form method="post" action="${pageContext.request.contextPath}/login">
                            <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                            <input type="hidden" name="returnUrl" value="<c:out value='${returnUrl}'/>">
                            <div class="mb-3"><label class="form-label" for="loginId">Email/SĐT của bạn</label><input
                                    id="loginId" name="identifier" class="form-control" maxlength="190" required
                                    autocomplete="username"></div>
                            <div class="mb-3"><label class="form-label" for="loginPass">Mật khẩu</label>
                                <div class="input-group"><input id="loginPass" type="password" name="password"
                                        class="form-control" required autocomplete="current-password"><button
                                        class="btn btn-outline-secondary" type="button"
                                        data-hd-toggle-password="loginPass" aria-label="Hiện hoặc ẩn mật khẩu"><i
                                            class="bi bi-eye"></i></button></div>
                            </div>
                            <button class="btn hd-btn-primary w-100 mt-2 mb-3" type="submit">ĐĂNG NHẬP</button>
                        </form>
                        <div class="hd-account-links"><a href="${pageContext.request.contextPath}/register">Đăng ký tài
                                khoản mới</a><a href="${pageContext.request.contextPath}/coming-soon">Quên mật khẩu?</a>
                        </div>
                    </div>
                </div>
            </main>
            <c:import url="/WEB-INF/inc/footer.jsp" />