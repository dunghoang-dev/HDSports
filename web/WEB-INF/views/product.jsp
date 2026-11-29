<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
    <%@ taglib prefix="c" uri="jakarta.tags.core" %>
        <%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
            <%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
                <fmt:setLocale value="vi_VN" />
                <c:import url="/WEB-INF/inc/header.jsp" />
                <c:import url="/WEB-INF/inc/navbar.jsp" />
                <c:import url="/WEB-INF/inc/flash.jsp" />
                <c:set var="breadcrumbCategoryName" value="Danh mục" />
                <c:forEach items="${applicationScope.menuCategories}" var="cat">
                    <c:if test="${cat.id == product.idCategory}">
                        <c:set var="breadcrumbCategoryName" value="${cat.name}" />
                    </c:if>
                </c:forEach>
                <main id="main" class="container-xl py-4 py-lg-5">
                    <nav aria-label="breadcrumb" class="hd-breadcrumb-nav">
                        <ol class="breadcrumb small">
                            <li class="breadcrumb-item"><a href="${pageContext.request.contextPath}/home">Trang chủ</a>
                            </li>
                            <li class="breadcrumb-item"><a
                                    href="${pageContext.request.contextPath}/category?id=${product.idCategory}">
                                    <c:out value="${breadcrumbCategoryName}" />
                                </a></li>
                            <li class="breadcrumb-item active" aria-current="page"><a
                                    href="${pageContext.request.contextPath}/product?id=${product.id}">
                                    <c:out value="${product.name}" />
                                </a></li>
                        </ol>
                    </nav>
                    <div class="row g-4">
                        <div class="col-md-6"><img class="hd-detail-image"
                                src="${pageContext.request.contextPath}/${fn:escapeXml(product.image)}"
                                alt="${fn:escapeXml(product.name)}"
                                onerror="this.onerror=null;this.src='${pageContext.request.contextPath}/assets/images/placeholder.svg'">
                        </div>
                        <div class="col-md-6">
                            <div class="text-uppercase fw-bold text-secondary small">
                                <c:out value="${product.brandName}" />
                            </div>
                            <h1 class="h2 fw-bold my-3">
                                <c:out value="${product.name}" />
                            </h1>
                            <div class="hd-price fs-3">
                                <fmt:formatNumber value="${product.price}" pattern="#,##0" />₫
                            </div>
                            <c:if test="${not empty product.oldPrice and product.oldPrice gt product.price}">
                                <div class="hd-old-price">
                                    <fmt:formatNumber value="${product.oldPrice}" pattern="#,##0" />₫
                                </div>
                            </c:if>
                            <p class="mt-3">
                                <c:out value="${product.description}" />
                            </p>
                            <form action="${pageContext.request.contextPath}/cart" method="post" class="hd-detail-buy"
                                data-hd-ajax-add><input type="hidden" name="_csrf"
                                    value="${sessionScope.csrfToken}"><input type="hidden" name="action"
                                    value="add"><input type="hidden" name="quick" value="1"><input type="hidden"
                                    name="productId" value="${product.id}">
                                <div class="hd-variant-controls hd-detail-variant" data-hd-variant-picker
                                    data-product-id="${product.id}" data-current-id="0"
                                    data-variants-url="${pageContext.request.contextPath}/product/variants?productId=${product.id}">
                                    <label><span class="form-label fw-bold d-block">Màu sắc</span>
                                        <select class="hd-pill-select" data-hd-color aria-label="Chọn màu sắc">
                                            <option>Đang tải...</option>
                                        </select>
                                    </label>
                                    <label><span class="form-label fw-bold d-block">Kích thước</span>
                                        <select class="hd-pill-select" data-hd-size aria-label="Chọn kích thước">
                                            <option>Đang tải...</option>
                                        </select>
                                    </label>
                                    <input type="hidden" name="variantId" value="" data-hd-target-variant>
                                    <small class="hd-variant-stock" data-hd-stock-note aria-live="polite"></small>
                                </div>
                                <div class="hd-detail-purchase">
                                    <label for="hdQuantity" class="form-label fw-bold mb-0">Số lượng</label>
                                    <div class="hd-stepper" data-hd-stepper>
                                        <button type="button" class="hd-stepper-button" data-hd-step="-1"
                                            aria-label="Giảm số lượng">−</button>
                                        <input id="hdQuantity" class="hd-stepper-value" type="number" name="quantity"
                                            min="1" max="99" value="1" readonly aria-label="Số lượng">
                                        <button type="button" class="hd-stepper-button" data-hd-step="1"
                                            aria-label="Tăng số lượng">+</button>
                                    </div>
                                    <button type="submit" class="btn hd-btn-primary" data-hd-add-button disabled><i
                                            class="bi bi-bag-plus"></i> Thêm vào giỏ</button>
                                </div>
                                <c:if test="${empty sessionScope.currentUser}">
                                    <p class="small text-secondary mt-2">Đăng nhập để thêm sản phẩm vào giỏ hàng.</p>
                                </c:if>
                            </form>
                        </div>
                    </div>
                    <c:if test="${not empty related}">
                        <h2 class="h4 fw-bold mt-5 mb-3">Sản phẩm liên quan</h2>
                        <div class="row g-3">
                            <c:forEach items="${related}" var="item">
                                <div class="col-6 col-lg-3 d-flex">
                                    <%@ include file="/WEB-INF/inc/product-card.jsp" %>
                                </div>
                            </c:forEach>
                        </div>
                    </c:if>
                </main>
                <c:import url="/WEB-INF/inc/footer.jsp" />