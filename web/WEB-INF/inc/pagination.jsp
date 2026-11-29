<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
    <%@ taglib prefix="c" uri="jakarta.tags.core" %>
        <c:if test="${pages gt 1}">
            <nav aria-label="Phân trang sản phẩm" class="mt-4">
                <ul class="pagination justify-content-center flex-wrap">
                    <li class="page-item ${f.page==1?'disabled':''}"><a class="page-link"
                            href="${pageContext.request.contextPath}/category?page=${f.page-1}${querySuffix}">Trước</a>
                    </li>
                    <c:forEach items="${pageNumbers}" var="n">
                        <li class="page-item ${n==f.page?'active':''}"><a class="page-link"
                                href="${pageContext.request.contextPath}/category?page=${n}${querySuffix}">
                                <c:out value="${n}" />
                            </a></li>
                    </c:forEach>
                    <li class="page-item ${f.page==pages?'disabled':''}"><a class="page-link"
                            href="${pageContext.request.contextPath}/category?page=${f.page+1}${querySuffix}">Sau</a>
                    </li>
                </ul>
            </nav>
        </c:if>