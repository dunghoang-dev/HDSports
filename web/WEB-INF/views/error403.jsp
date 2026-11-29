<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" isErrorPage="true" %>
    <%@ taglib prefix="c" uri="jakarta.tags.core" %>
        <c:import url="/WEB-INF/inc/header.jsp" />
        <c:import url="/WEB-INF/inc/navbar.jsp" />
        <main class="container-xl text-center py-5 hd-page-main">
            <h1 class="display-1 fw-bold">403</h1>
            <h2 class="h4">Không có quyền truy cập</h2>
            <p>Trang này chỉ dành cho quản trị viên HDSports.</p>
            <a class="btn hd-btn-primary" href="${pageContext.request.contextPath}/home">Về trang chủ</a>
        </main>
        <c:import url="/WEB-INF/inc/footer.jsp" />