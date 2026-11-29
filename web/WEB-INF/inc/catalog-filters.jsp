<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
    <%@ taglib prefix="c" uri="jakarta.tags.core" %>
        <%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
            <form action="${pageContext.request.contextPath}/category" method="get" class="hd-filter-form">
                <c:if test="${not empty f.categoryId}"><input type="hidden" name="id" value="${f.categoryId}"></c:if>
                <c:if test="${not empty f.typeId}"><input type="hidden" name="type" value="${f.typeId}"></c:if>
                <c:if test="${not empty f.brandId}"><input type="hidden" name="brand" value="${f.brandId}"></c:if>
                <c:if test="${not empty f.gender}"><input type="hidden" name="gender" value="${fn:escapeXml(f.gender)}">
                </c:if>
                <c:if test="${not empty f.query}"><input type="hidden" name="q" value="${fn:escapeXml(f.query)}"></c:if>
                <input type="hidden" name="sort" value="${fn:escapeXml(f.sort)}">
                <div class="accordion hd-filter" id="${filterPrefix}Accordion">
                    <div class="accordion-item">
                        <h3 class="accordion-header"><button class="accordion-button" type="button"
                                data-bs-toggle="collapse" data-bs-target="#${filterPrefix}Sizes">Kích thước</button>
                        </h3>
                        <div id="${filterPrefix}Sizes" class="accordion-collapse collapse show">
                            <div class="accordion-body d-flex flex-wrap gap-2">
                                <c:forEach items="${availableSizes}" var="size"><label class="hd-filter-choice"><input
                                            type="checkbox" name="size" value="${fn:escapeXml(size)}"
                                            ${f.sizes.contains(size)?'checked':''}><span>
                                            <c:out value="${size}" />
                                        </span></label></c:forEach>
                            </div>
                        </div>
                    </div>
                    <div class="accordion-item">
                        <h3 class="accordion-header"><button class="accordion-button" type="button"
                                data-bs-toggle="collapse" data-bs-target="#${filterPrefix}Colors">Màu sắc</button></h3>
                        <div id="${filterPrefix}Colors" class="accordion-collapse collapse show">
                            <div class="accordion-body d-flex flex-wrap gap-2">
                                <c:forEach items="${availableColors}" var="color"><label class="hd-filter-color"><input
                                            type="checkbox" name="color" value="${fn:escapeXml(color.name)}"
                                            ${f.colors.contains(color.name)?'checked':''}><span class="hd-color-dot"
                                            style="background-color:${fn:escapeXml(color.hex)}"></span><span>
                                            <c:out value="${color.name}" />
                                        </span></label></c:forEach>
                            </div>
                        </div>
                    </div>
                    <div class="accordion-item">
                        <h3 class="accordion-header"><button class="accordion-button" type="button"
                                data-bs-toggle="collapse" data-bs-target="#${filterPrefix}Prices">Khoảng giá</button>
                        </h3>
                        <div id="${filterPrefix}Prices" class="accordion-collapse collapse show">
                            <div class="accordion-body d-grid gap-2">
                                <c:forEach begin="1" end="4" var="n"><label><input type="checkbox" name="price"
                                            value="${n}" ${f.prices.contains(n)?'checked':''}><span class="ms-2">
                                            <c:choose>
                                                <c:when test="${n==1}">Dưới 200.000₫</c:when>
                                                <c:when test="${n==2}">200.000 – dưới 500.000₫</c:when>
                                                <c:when test="${n==3}">500.000 – 1.000.000₫</c:when>
                                                <c:otherwise>Trên 1.000.000₫</c:otherwise>
                                            </c:choose>
                                        </span></label></c:forEach>
                            </div>
                        </div>
                    </div>
                </div>
                <button type="submit" class="btn hd-btn-primary w-100 mt-3">Áp dụng bộ lọc</button>
                <a href="${pageContext.request.contextPath}/category" class="btn btn-outline-secondary w-100 mt-2">Xóa
                    bộ lọc</a>
            </form>