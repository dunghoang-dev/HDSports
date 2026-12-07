<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
    <%@ taglib prefix="c" uri="jakarta.tags.core" %>
        <!doctype html>
        <html lang="vi">

        <head>
            <meta charset="UTF-8">
            <meta name="viewport" content="width=device-width, initial-scale=1">
            <title>
                <c:out value="${adminTitle}" /> | HDSports Admin
            </title>
            <link rel="icon" href="${pageContext.request.contextPath}/assets/icon/logo-header.svg" type="image/svg+xml">
            <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
            <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css"
                rel="stylesheet">
            <link href="${pageContext.request.contextPath}/assets/css/hdsports.css" rel="stylesheet">
            <link href="${pageContext.request.contextPath}/assets/css/hdsports-admin.css" rel="stylesheet">
            <link href="${pageContext.request.contextPath}/assets/css/hdsports-mobile.css?v=1" rel="stylesheet">
        </head>

        <body class="hd-admin-body">
            <header class="hd-admin-topbar d-flex justify-content-between align-items-center px-3 px-lg-4 py-2">
                <div class="d-flex align-items-center gap-2">
                    <button class="btn btn-outline-light d-lg-none" type="button" data-bs-toggle="offcanvas"
                        data-bs-target="#hdAdminMenu" aria-controls="hdAdminMenu" aria-label="Mở menu"><i
                            class="bi bi-list"></i></button>
                    <a class="hd-admin-brand" href="${pageContext.request.contextPath}/admin">HDSports
                        <span>Admin</span></a>
                </div>
                <div class="d-flex gap-2 gap-md-3 align-items-center">
                    <span class="hd-admin-username d-none d-md-inline"><i class="bi bi-person-circle me-1"></i>
                        <c:out value="${sessionScope.currentUser.name}" />
                    </span>
                    <a class="hd-admin-shop-link" href="${pageContext.request.contextPath}/profile"
                        aria-label="Hồ sơ cá nhân">
                        <i class="bi bi-person-circle me-1"></i>
                        <span class="d-none d-sm-inline">Hồ sơ</span>
                    </a>
                    <a class="hd-admin-shop-link" href="${pageContext.request.contextPath}/home">Xem trang bán hàng</a>
                    <form method="post" action="${pageContext.request.contextPath}/logout" class="m-0">
                        <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                        <button class="btn btn-sm btn-outline-light" type="submit">Đăng xuất</button>
                    </form>
                </div>
            </header>