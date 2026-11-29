<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
    <%@ taglib prefix="c" uri="jakarta.tags.core" %>
        <%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
            <c:import url="/WEB-INF/inc/header.jsp" />
            <c:import url="/WEB-INF/inc/navbar.jsp" />
            <c:import url="/WEB-INF/inc/flash.jsp" />
            <main id="main" class="container-xl py-4 py-lg-5">
                <nav aria-label="breadcrumb" class="hd-breadcrumb-nav">
                    <ol class="breadcrumb small">
                        <li class="breadcrumb-item"><a href="${pageContext.request.contextPath}/home">Trang chủ</a></li>
                        <li class="breadcrumb-item active" aria-current="page">
                            <c:choose>
                                <c:when test="${not empty f.categoryId}"><a
                                        href="${pageContext.request.contextPath}/category?id=${f.categoryId}">
                                        <c:out value="${heading}" />
                                    </a></c:when>
                                <c:otherwise><a href="${pageContext.request.contextPath}/category">
                                        <c:out value="${heading}" />
                                    </a></c:otherwise>
                            </c:choose>
                        </li>
                    </ol>
                </nav>
                <h1 class="h3 fw-bold mb-4">
                    <c:out value="${heading}" />
                </h1>
                <div class="row g-4">
                    <aside class="col-lg-3 d-none d-lg-block">
                        <h2 class="h5 fw-bold">Bộ lọc</h2>
                        <c:set var="filterPrefix" value="desktop" scope="request" />
                        <%@ include file="/WEB-INF/inc/catalog-filters.jsp" %>
                    </aside>
                    <section class="col-lg-9">
                        <form class="row g-2 mb-3 align-items-end" action="${pageContext.request.contextPath}/category"
                            method="get">
                            <c:if test="${not empty f.categoryId}"><input type="hidden" name="id"
                                    value="${f.categoryId}"></c:if>
                            <c:if test="${not empty f.typeId}"><input type="hidden" name="type" value="${f.typeId}">
                            </c:if>
                            <c:if test="${not empty f.brandId}"><input type="hidden" name="brand" value="${f.brandId}">
                            </c:if>
                            <c:if test="${not empty f.gender}"><input type="hidden" name="gender" value="${f.gender}">
                            </c:if>
                            <c:forEach items="${f.sizes}" var="size"><input type="hidden" name="size"
                                    value="${fn:escapeXml(size)}"></c:forEach>
                            <c:forEach items="${f.colors}" var="color"><input type="hidden" name="color"
                                    value="${fn:escapeXml(color)}"></c:forEach>
                            <c:forEach items="${f.prices}" var="price"><input type="hidden" name="price"
                                    value="${price}"></c:forEach>
                            <div class="col-md-7"><label for="catalogSearch" class="form-label small">Tìm kiếm sản phẩm
                                    trong trang này</label>
                                <div class="input-group"><input id="catalogSearch" class="form-control" name="q"
                                        value="${fn:escapeXml(f.query)}" placeholder="Tên sản phẩm..."><button
                                        class="btn hd-btn-primary" type="submit">Tìm</button></div>
                            </div>
                            <div class="col-md-5"><label class="form-label small" for="catalogSort">Sắp
                                    xếp</label><select id="catalogSort" class="form-select" name="sort"
                                    onchange="this.form.submit()">
                                    <option value="default" ${f.sort=='default' ?'selected':''}>Mặc định</option>
                                    <option value="price_asc" ${f.sort=='price_asc' ?'selected':''}>Giá tăng</option>
                                    <option value="price_desc" ${f.sort=='price_desc' ?'selected':''}>Giá giảm</option>
                                    <option value="newest" ${f.sort=='newest' ?'selected':''}>Mới nhất</option>
                                </select></div>
                        </form>
                        <div class="d-flex align-items-center justify-content-between mb-3">
                            <p class="mb-0">Tìm thấy <strong>${total}</strong> sản phẩm · Tổng <strong>${pages}</strong>
                                trang</p><button class="btn btn-outline-dark d-lg-none" type="button"
                                data-bs-toggle="offcanvas" data-bs-target="#hdFiltersMobile"><i
                                    class="bi bi-funnel"></i> Bộ lọc</button>
                        </div>
                        <c:choose>
                            <c:when test="${empty products}">
                                <div class="alert alert-light border">Không tìm thấy sản phẩm phù hợp. Hãy thử bộ lọc
                                    khác.</div>
                            </c:when>
                            <c:otherwise>
                                <div class="row g-3">
                                    <c:forEach items="${products}" var="item">
                                        <div class="col-6 col-xl-3 d-flex">
                                            <%@ include file="/WEB-INF/inc/product-card.jsp" %>
                                        </div>
                                    </c:forEach>
                                </div>
                            </c:otherwise>
                        </c:choose>
                        <%@ include file="/WEB-INF/inc/pagination.jsp" %>
                    </section>
                </div>
            </main>
            <div class="offcanvas offcanvas-start" tabindex="-1" id="hdFiltersMobile"
                aria-labelledby="hdFilterMobileTitle">
                <div class="offcanvas-header">
                    <h2 class="h5" id="hdFilterMobileTitle">Bộ lọc sản phẩm</h2><button class="btn-close"
                        data-bs-dismiss="offcanvas" aria-label="Đóng"></button>
                </div>
                <div class="offcanvas-body">
                    <c:set var="filterPrefix" value="mobile" scope="request" />
                    <%@ include file="/WEB-INF/inc/catalog-filters.jsp" %>
                </div>
            </div>
            <c:import url="/WEB-INF/inc/footer.jsp" />