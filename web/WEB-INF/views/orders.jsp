<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
    <%@ taglib prefix="c" uri="jakarta.tags.core" %>
        <%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
            <fmt:setLocale value="vi_VN" />
            <c:import url="/WEB-INF/inc/header.jsp" />
            <c:import url="/WEB-INF/inc/navbar.jsp" />
            <c:import url="/WEB-INF/inc/flash.jsp" />
            <main class="container-xl hd-page-main py-5">
                <h1 class="h3 fw-bold mb-4">Đơn hàng của tôi</h1>
                <c:choose>
                    <c:when test="${empty orders}">
                        <div class="alert alert-light border">Bạn chưa có đơn hàng nào. <a
                                href="${pageContext.request.contextPath}/category">Mua sắm ngay</a>.</div>
                    </c:when>
                    <c:otherwise>
                        <div class="table-responsive">
                            <table class="table hd-order-table">
                                <thead>
                                    <tr>
                                        <th>Mã đơn</th>
                                        <th>Ngày đặt</th>
                                        <th>Trạng thái</th>
                                        <th class="text-end">Tổng tiền</th>
                                        <th></th>
                                    </tr>
                                </thead>
                                <tbody>
                                    <c:forEach items="${orders}" var="o">
                                        <tr>
                                            <td>
                                                <c:out value="${o.orderCode}" />
                                            </td>
                                            <td>
                                                <c:out value="${o.createdAt}" />
                                            </td>
                                            <td>
                                                <span class="badge ${applicationScope.orderStatusClasses[o.status]}">
                                                    <c:out value="${applicationScope.orderStatusLabels[o.status]}" />
                                                </span>
                                            </td>
                                            <td class="hd-price text-end">
                                                <fmt:formatNumber value="${o.total}" pattern="#,##0" />₫
                                            </td>
                                            <td><a
                                                    href="${pageContext.request.contextPath}/orders?code=<c:out value='${o.orderCode}'/>">Chi
                                                    tiết</a></td>
                                        </tr>
                                    </c:forEach>
                                </tbody>
                            </table>
                        </div>
                    </c:otherwise>
                </c:choose>
            </main>
            <c:import url="/WEB-INF/inc/footer.jsp" />