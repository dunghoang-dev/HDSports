<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
    <%@ taglib prefix="c" uri="jakarta.tags.core" %>
        <%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
            <c:import url="/WEB-INF/inc/header.jsp" />
            <c:import url="/WEB-INF/inc/navbar.jsp" />
            <c:import url="/WEB-INF/inc/flash.jsp" />
            <main id="main" class="container-xl py-4">
                <c:if test="${not empty banners}">
                    <div id="hdBannerCarousel" class="carousel slide mb-5" data-bs-ride="carousel">
                        <div class="carousel-indicators">
                            <c:forEach items="${banners}" var="b" varStatus="s"><button type="button"
                                    data-bs-target="#hdBannerCarousel" data-bs-slide-to="${s.index}"
                                    class="${s.first?'active':''}" aria-label="Banner ${s.count}"
                                    aria-current="${s.first?'true':'false'}"></button></c:forEach>
                        </div>
                        <div class="carousel-inner rounded-4 overflow-hidden">
                            <c:forEach items="${banners}" var="b" varStatus="s">
                                <div class="carousel-item ${s.first?'active':''}"><a
                                        href="${pageContext.request.contextPath}${fn:escapeXml(b.link)}"
                                        style="--hd-banner-bg:url('${pageContext.request.contextPath}/${fn:escapeXml(b.image)}')"><img
                                            class="hd-banner"
                                            src="${pageContext.request.contextPath}/${fn:escapeXml(b.image)}"
                                            alt="${fn:escapeXml(b.title)}"></a></div>
                            </c:forEach>
                        </div><button class="carousel-control-prev" type="button" data-bs-target="#hdBannerCarousel"
                            data-bs-slide="prev" aria-label="Trước"><span
                                class="carousel-control-prev-icon"></span></button><button class="carousel-control-next"
                            type="button" data-bs-target="#hdBannerCarousel" data-bs-slide="next" aria-label="Sau"><span
                                class="carousel-control-next-icon"></span></button>
                    </div>
                </c:if>
                <section class="mb-5">
                    <h2 class="h4 fw-bold mb-4">Sản phẩm được tìm kiếm nhiều nhất</h2>
                    <div class="row g-3 justify-content-center">
                        <c:forEach items="${popular}" var="pop">
                            <div class="col-4 col-md"><a class="hd-popular"
                                    href="${pageContext.request.contextPath}${fn:escapeXml(pop.link)}"><img
                                        src="${pageContext.request.contextPath}/${fn:escapeXml(pop.image)}"
                                        alt="${fn:escapeXml(pop.label)}" loading="lazy"><span>
                                        <c:out value="${pop.label}" />
                                    </span></a></div>
                        </c:forEach>
                    </div>
                </section>
                <h2 class="hd-section-heading text-center mb-5">SẢN PHẨM NỔI BẬT</h2>
                <c:forEach items="${sections}" var="section">
                    <section class="mb-5" aria-label="${fn:escapeXml(section.category.name)}">
                        <div class="d-flex justify-content-between align-items-center mb-3">
                            <h3 class="h4 fw-bold mb-0 text-uppercase">
                                <c:out value="${section.category.name}" />
                            </h3><a class="hd-view-all"
                                href="${pageContext.request.contextPath}/category?id=${section.category.id}">Xem tất cả
                                <i class="bi bi-arrow-right"></i></a>
                        </div>
                        <div class="row g-3">
                            <div class="col-12 col-lg-3"><a
                                    href="${pageContext.request.contextPath}/category?id=${section.category.id}"><img
                                        class="hd-section-image"
                                        src="${pageContext.request.contextPath}/${fn:escapeXml(section.category.image)}"
                                        alt="${fn:escapeXml(section.category.name)}" loading="lazy"></a></div>
                            <div class="col-12 col-lg-9">
                                <div class="row g-3">
                                    <c:forEach items="${section.products}" var="item">
                                        <div class="col-6 col-lg-3 d-flex">
                                            <%@ include file="/WEB-INF/inc/product-card.jsp" %>
                                        </div>
                                    </c:forEach>
                                </div>
                            </div>
                        </div>
                    </section>
                </c:forEach>
                <section class="mb-5">
                    <h2 class="h4 fw-bold text-center mb-4">THƯƠNG HIỆU NỔI BẬT</h2>
                    <div class="row row-cols-2 row-cols-md-3 row-cols-lg-6 g-3">
                        <c:forEach items="${featuredBrands}" var="b">
                            <div class="col"><a class="hd-brand-card"
                                    href="${pageContext.request.contextPath}/category?brand=${b.id}"><img
                                        src="${pageContext.request.contextPath}/${fn:escapeXml(b.logo)}"
                                        alt="${fn:escapeXml(b.name)}" loading="lazy"><span>
                                        <c:out value="${b.name}" />
                                    </span></a></div>
                        </c:forEach>
                    </div>
                </section>
                <c:if test="${not empty testimonials}">
                    <section class="mb-3">
                        <h2 class="h4 fw-bold text-center mb-4">CẢM NHẬN KHÁCH HÀNG</h2>
                            <div id="hdTestimonials" class="carousel slide" data-bs-ride="carousel">
                                <div class="carousel-inner">
                                    <c:forEach items="${testimonials}" var="t" varStatus="s">
                                        <div class="carousel-item ${s.first?'active':''}">
                                            <div class="hd-testimonial mx-auto"><img
                                                    src="${pageContext.request.contextPath}/${fn:escapeXml(t.image)}"
                                                    alt="Ảnh minh họa khách hàng" loading="lazy">
                                                <blockquote>
                                                    <c:out value="${t.content}" />
                                                </blockquote><strong>
                                                    <c:out value="${t.customerName}" />
                                                </strong><span class="text-secondary small">
                                                    <c:out value="${t.location}" />
                                                </span>
                                            </div>
                                        </div>
                                    </c:forEach>
                                </div><button class="carousel-control-prev hd-slider-arrow"
                                    data-bs-target="#hdTestimonials" data-bs-slide="prev" aria-label="Trước"><i
                                        class="bi bi-chevron-left"></i></button><button
                                    class="carousel-control-next hd-slider-arrow" data-bs-target="#hdTestimonials"
                                    data-bs-slide="next" aria-label="Sau"><i class="bi bi-chevron-right"></i></button>
                            </div>
                    </section>
                </c:if>
<!--            <section class="mb-5" aria-label="Trải nghiệm mua sắm tại HDSports">
                    <h2 class="h4 fw-bold text-center mb-4">MUA SẮM THỂ THAO DỄ DÀNG HƠN</h2>
                    <div class="row g-3">
                        <div class="col-md-4">
                            <div class="border rounded-4 h-100 p-4 text-center">
                                <i class="bi bi-grid fs-2 text-success" aria-hidden="true"></i>
                                <h3 class="h6 fw-bold mt-3">Khám phá theo bộ môn</h3>
                                <p class="text-secondary small mb-0">Dễ dàng tìm trang phục, giày và phụ kiện theo môn
                                    thể thao bạn yêu thích.</p>
                            </div>
                        </div>
                        <div class="col-md-4">
                            <div class="border rounded-4 h-100 p-4 text-center">
                                <i class="bi bi-sliders fs-2 text-success" aria-hidden="true"></i>
                                <h3 class="h6 fw-bold mt-3">Lựa chọn phù hợp</h3>
                                <p class="text-secondary small mb-0">Chọn kích thước, màu sắc và số lượng ngay trên
                                    trang sản phẩm hoặc giỏ hàng.</p>
                            </div>
                        </div>
                        <div class="col-md-4">
                            <div class="border rounded-4 h-100 p-4 text-center">
                                <i class="bi bi-bag-check fs-2 text-success" aria-hidden="true"></i>
                                <h3 class="h6 fw-bold mt-3">Theo dõi đơn hàng</h3>
                                <p class="text-secondary small mb-0">Xem lại sản phẩm đã đặt và cập nhật trạng thái đơn
                                    trong tài khoản HDSports.</p>
                            </div>
                        </div>
                    </div>
                </section>-->
            </main>
            <c:import url="/WEB-INF/inc/footer.jsp" />