<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
    <%@ taglib prefix="c" uri="jakarta.tags.core" %>
        <%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
            <header class="hd-header sticky-top">
                <nav class="navbar navbar-expand-lg navbar-dark hd-navbar" aria-label="Điều hướng chính">
                    <div class="container-xl">
                        <a class="navbar-brand hd-navbar-brand" href="${pageContext.request.contextPath}/home"
                            aria-label="HDSports - Trang chủ">
                            <img src="${pageContext.request.contextPath}/assets/icon/logo.svg" class="hd-navbar-logo"
                                alt="HDSports" width="231" height="68">
                        </a>

                        <%--Giỏ hàng trên navbar mobile và hiển thị Mini-cart trên điện thoại --%>
                            <div class="hd-mobile-cart-slot">

                                <%-- Nút dự phòng khi đang ở trang /cart --%>
                                    <a href="${pageContext.request.contextPath}/cart" class="hd-mobile-cart"
                                        aria-label="Xem giỏ hàng">

                                        <i class="bi bi-bag"></i>

                                        <span class="hd-mobile-cart-count" data-hd-cart-badge>
                                            ${empty sessionScope.cart ? 0 : sessionScope.cart.totalQuantity}
                                        </span>
                                    </a>

                            </div>

                            <button class="navbar-toggler" type="button" data-bs-toggle="offcanvas"
                                data-bs-target="#hdMobileNav" aria-controls="hdMobileNav" aria-label="Mở menu"><span
                                    class="navbar-toggler-icon"></span></button>
                            <div class="collapse navbar-collapse" id="hdDesktopNav">
                                <ul class="navbar-nav me-auto align-items-lg-center gap-lg-2">
                                    <li class="nav-item dropdown hd-mega-parent"><a class="nav-link dropdown-toggle"
                                            href="${pageContext.request.contextPath}/category" role="button"
                                            data-bs-toggle="dropdown" aria-expanded="false">MÔN THỂ THAO</a>
                                        <div class="dropdown-menu hd-mega-menu p-4">
                                            <div class="row g-3">
                                                <c:forEach items="${applicationScope.menuCategories}" var="cat">
                                                    <div class="col-6 col-lg-3"><a class="hd-mega-title"
                                                            href="${pageContext.request.contextPath}/category?id=${cat.id}">
                                                            <c:out value="${cat.name}" />
                                                        </a>
                                                        <c:forEach items="${cat.types}" var="type"><a
                                                                class="dropdown-item"
                                                                href="${pageContext.request.contextPath}/category?id=${cat.id}&amp;type=${type.id}">
                                                                <c:out value="${type.name}" />
                                                            </a></c:forEach>
                                                    </div>
                                                </c:forEach>
                                            </div>
                                        </div>
                                    </li>
                                    <li class="nav-item dropdown hd-brand-parent"><a class="nav-link dropdown-toggle"
                                            href="#" data-bs-toggle="dropdown" aria-expanded="false">THƯƠNG HIỆU</a>
                                        <ul class="dropdown-menu">
                                            <c:forEach items="${applicationScope.menuBrands}" var="brand">
                                                <li><a class="dropdown-item"
                                                        href="${pageContext.request.contextPath}/category?brand=${brand.id}">
                                                        <c:out value="${brand.name}" />
                                                    </a></li>
                                            </c:forEach>
                                        </ul>
                                    </li>
                                    <li class="nav-item"><a class="nav-link"
                                            href="${pageContext.request.contextPath}/category?gender=male">NAM</a></li>
                                    <li class="nav-item"><a class="nav-link"
                                            href="${pageContext.request.contextPath}/category?gender=female">NỮ</a></li>
                                </ul>
                                <form role="search" class="hd-search me-lg-3"
                                    action="${pageContext.request.contextPath}/category" method="get"><label
                                        for="hdSearch" class="visually-hidden">Tìm kiếm sản phẩm</label><input
                                        id="hdSearch" class="form-control" name="q" placeholder="Tìm sản phẩm..."
                                        autocomplete="off"><button aria-label="Tìm kiếm" type="submit"><i
                                            class="bi bi-search"></i></button>
                                    <div id="hdSuggestions" class="hd-suggestions" hidden></div>
                                </form>
                                <div class="hd-header-actions d-flex align-items-center gap-3">
                                    <div class="dropdown"><button class="btn hd-icon-btn dropdown-toggle"
                                            data-bs-toggle="dropdown" aria-label="Ngôn ngữ"><span
                                                aria-hidden="true">🇻🇳</span></button>
                                        <ul class="dropdown-menu dropdown-menu-end">
                                            <li><span class="dropdown-item-text">🇻🇳 Tiếng Việt</span></li>
                                        </ul>
                                    </div>
                                    <c:choose>
                                        <c:when test="${not empty sessionScope.currentUser}">
                                            <div class="dropdown"><button class="btn hd-icon-btn dropdown-toggle"
                                                    data-bs-toggle="dropdown" aria-label="Tài khoản"><i
                                                        class="bi bi-person-circle"></i></button>
                                                <ul class="dropdown-menu dropdown-menu-end">
                                                    <li><span class="dropdown-item-text">Xin chào,
                                                            <c:out value="${sessionScope.currentUser.name}" />
                                                        </span></li>
                                                    <%-- SỬA A1: liên kết quản trị chỉ hiện với admin. --%>
                                                        <c:if test="${sessionScope.currentUser.role eq 'admin'}">
                                                            <li><a class="dropdown-item fw-semibold"
                                                                    href="${pageContext.request.contextPath}/admin">Trang
                                                                    quản trị</a></li>
                                                        </c:if>
                                                        <li><a class="dropdown-item"
                                                                href="${pageContext.request.contextPath}/profile">Tài
                                                                khoản</a>
                                                        </li>
                                                        <li><a class="dropdown-item"
                                                                href="${pageContext.request.contextPath}/orders">Đơn
                                                                hàng
                                                                của
                                                                tôi</a></li>
                                                        <li>
                                                            <form method="post"
                                                                action="${pageContext.request.contextPath}/logout">
                                                                <input type="hidden" name="_csrf"
                                                                    value="${sessionScope.csrfToken}"><button
                                                                    class="dropdown-item" type="submit">Đăng
                                                                    xuất</button>
                                                            </form>
                                                        </li>
                                                </ul>
                                            </div>
                                        </c:when>
                                        <c:otherwise><a href="${pageContext.request.contextPath}/login"
                                                class="hd-icon-btn" aria-label="Đăng nhập"><i
                                                    class="bi bi-person-circle"></i></a></c:otherwise>
                                    </c:choose>
                                    <c:choose>
                                        <c:when test="${pageContext.request.servletPath eq '/cart'}">
                                            <a href="${pageContext.request.contextPath}/cart"
                                                class="hd-icon-btn position-relative" aria-label="Giỏ hàng"><i
                                                    class="bi bi-bag"></i><span class="hd-cart-count badge rounded-pill"
                                                    data-hd-cart-badge>${empty sessionScope.cart ? 0 :
                                                    sessionScope.cart.totalQuantity}</span></a>
                                        </c:when>
                                        <c:otherwise>
                                            <div class="dropdown hd-cart-parent">
                                                <a href="${pageContext.request.contextPath}/cart" id="hdCartTrigger"
                                                    class="hd-icon-btn position-relative hd-cart-trigger"
                                                    aria-label="Giỏ hàng" aria-expanded="false"
                                                    data-bs-toggle="dropdown"><i class="bi bi-bag"></i><span
                                                        class="hd-cart-count badge rounded-pill"
                                                        data-hd-cart-badge>${empty sessionScope.cart ? 0 :
                                                        sessionScope.cart.totalQuantity}</span></a>
                                                <c:import url="/WEB-INF/inc/mini-cart.jsp" />
                                            </div>
                                        </c:otherwise>
                                    </c:choose>
                                </div>
                            </div>
                    </div>
                </nav>
            </header>
            <div class="offcanvas offcanvas-start hd-mobile-menu" tabindex="-1" id="hdMobileNav"
                aria-labelledby="hdMobileTitle">

                <div class="offcanvas-header">
                    <h2 class="h5 mb-0" id="hdMobileTitle">
                        Danh mục HDSports
                    </h2>
                    <button type="button" class="btn-close" data-bs-dismiss="offcanvas" aria-label="Đóng"></button>
                </div>

                <div class="offcanvas-body">

                    <div class="accordion hd-mobile-accordion" id="hdMobileCategories">

                        <%-- DANH MỤC THỂ THAO --%>
                            <c:forEach items="${applicationScope.menuCategories}" var="cat">

                                <div class="accordion-item">
                                    <h3 class="accordion-header">
                                        <button class="accordion-button collapsed" type="button"
                                            data-bs-toggle="collapse" data-bs-target="#mobileCat${cat.id}"
                                            aria-expanded="false" aria-controls="mobileCat${cat.id}">
                                            <c:out value="${cat.name}" />
                                        </button>
                                    </h3>

                                    <div id="mobileCat${cat.id}" class="accordion-collapse collapse"
                                        data-bs-parent="#hdMobileCategories">

                                        <div class="accordion-body hd-mobile-submenu">
                                            <a href="${pageContext.request.contextPath}/category?id=${cat.id}">
                                                Xem tất cả
                                            </a>

                                            <c:forEach items="${cat.types}" var="type">
                                                <a
                                                    href="${pageContext.request.contextPath}/category?id=${cat.id}&amp;type=${type.id}">
                                                    <c:out value="${type.name}" />
                                                </a>
                                            </c:forEach>
                                        </div>
                                    </div>
                                </div>

                            </c:forEach>

                            <%-- THƯƠNG HIỆU DẠNG DROPDOWN --%>
                                <div class="accordion-item mt-3">
                                    <h3 class="accordion-header">
                                        <button class="accordion-button collapsed fw-semibold" type="button"
                                            data-bs-toggle="collapse" data-bs-target="#hdMobileBrands"
                                            aria-expanded="false" aria-controls="hdMobileBrands">
                                            <i class="bi bi-award me-2"></i>
                                            Thương hiệu
                                        </button>
                                    </h3>

                                    <div id="hdMobileBrands" class="accordion-collapse collapse"
                                        data-bs-parent="#hdMobileCategories">

                                        <div class="accordion-body hd-mobile-submenu">
                                            <c:forEach items="${applicationScope.menuBrands}" var="brand">
                                                <a href="${pageContext.request.contextPath}/category?brand=${brand.id}">
                                                    <c:out value="${brand.name}" />
                                                </a>
                                            </c:forEach>
                                        </div>
                                    </div>
                                </div>

                    </div>

                    <%-- LIÊN KẾT KHÁC --%>
                        <div class="hd-mobile-links">
                            <a href="${pageContext.request.contextPath}/category?gender=male">
                                <i class="bi bi-person me-2"></i> NAM
                            </a>

                            <a href="${pageContext.request.contextPath}/category?gender=female">
                                <i class="bi bi-person me-2"></i> NỮ
                            </a>
                        </div>

                        <%-- TÀI KHOẢN MOBILE - NẰM CUỐI MENU --%>
                            <div class="accordion hd-mobile-accordion mt-3" id="hdMobileAccountAccordion">

                                <div class="accordion-item">

                                    <h3 class="accordion-header" id="hdMobileAccountHeading">
                                        <button class="accordion-button collapsed" type="button"
                                            data-bs-toggle="collapse" data-bs-target="#hdMobileAccount"
                                            aria-expanded="false" aria-controls="hdMobileAccount">

                                            <i class="bi bi-person-circle me-2"></i>
                                            Tài khoản

                                        </button>
                                    </h3>

                                    <div id="hdMobileAccount" class="accordion-collapse collapse"
                                        aria-labelledby="hdMobileAccountHeading">

                                        <div class="accordion-body hd-mobile-submenu">

                                            <c:choose>

                                                <%-- ĐÃ ĐĂNG NHẬP --%>
                                                    <c:when test="${not empty sessionScope.currentUser}">

                                                        <div class="hd-mobile-user">
                                                            Xin chào,
                                                            <strong>
                                                                <c:out value="${sessionScope.currentUser.name}" />
                                                            </strong>
                                                        </div>

                                                        <%-- CHỈ ADMIN MỚI THẤY TRANG QUẢN TRỊ --%>
                                                            <c:if test="${sessionScope.currentUser.role eq 'admin'}">
                                                                <a href="${pageContext.request.contextPath}/admin">
                                                                    <i class="bi bi-speedometer2 me-2"></i>
                                                                    Trang quản trị
                                                                </a>
                                                            </c:if>

                                                            <a href="${pageContext.request.contextPath}/profile">
                                                                <i class="bi bi-person me-2"></i>
                                                                Hồ sơ cá nhân
                                                            </a>

                                                            <a href="${pageContext.request.contextPath}/orders">
                                                                <i class="bi bi-receipt me-2"></i>
                                                                Đơn hàng của tôi
                                                            </a>

                                                            <form method="post"
                                                                action="${pageContext.request.contextPath}/logout"
                                                                class="m-0">

                                                                <input type="hidden" name="_csrf"
                                                                    value="${sessionScope.csrfToken}">

                                                                <button type="submit" class="hd-mobile-logout">
                                                                    <i class="bi bi-box-arrow-right me-2"></i>
                                                                    Đăng xuất
                                                                </button>

                                                            </form>

                                                    </c:when>

                                                    <%-- CHƯA ĐĂNG NHẬP --%>
                                                        <c:otherwise>

                                                            <a href="${pageContext.request.contextPath}/login">
                                                                <i class="bi bi-box-arrow-in-right me-2"></i>
                                                                Đăng nhập
                                                            </a>

                                                            <a href="${pageContext.request.contextPath}/register">
                                                                <i class="bi bi-person-plus me-2"></i>
                                                                Đăng ký
                                                            </a>

                                                        </c:otherwise>

                                            </c:choose>

                                        </div>

                                    </div>

                                </div>

                            </div>

                </div>
            </div>