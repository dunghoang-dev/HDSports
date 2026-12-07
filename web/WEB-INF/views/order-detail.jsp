<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
    <%@ taglib prefix="c" uri="jakarta.tags.core" %>
        <%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
            <fmt:setLocale value="vi_VN" />
            <c:import url="/WEB-INF/inc/header.jsp" />
            <c:import url="/WEB-INF/inc/navbar.jsp" />
            <c:import url="/WEB-INF/inc/flash.jsp" />
            <main class="container-xl hd-page-main py-5">
                <nav aria-label="breadcrumb"><a href="${pageContext.request.contextPath}/orders">Đơn hàng của tôi</a> /
                    Chi tiết</nav>
                <h1 class="h3 fw-bold my-4">Đơn hàng
                    <c:out value="${order.orderCode}" />
                </h1>
                <div class="row g-4">
                    <section class="col-lg-7">
                        <h2 class="h5">Sản phẩm đã đặt</h2>
                        <c:forEach items="${order.items}" var="it">
                            <div class="d-flex gap-3 border-bottom py-3"><img
                                    src="${pageContext.request.contextPath}/<c:out value='${it.image}'/>" alt=""
                                    width="72" height="72" class="hd-order-item-photo" loading="lazy"
                                    onerror="this.onerror=null;this.src='${pageContext.request.contextPath}/assets/images/placeholder.svg'">
                                <div class="flex-grow-1"><strong>
                                        <c:out value="${it.productName}" />
                                    </strong>
                                    <div class="small text-secondary">Size:
                                        <c:out value="${it.size}" /> · Màu:
                                        <c:out value="${it.color}" /> · SL: ${it.quantity}
                                    </div><span class="hd-price">
                                        <fmt:formatNumber value="${it.price}" pattern="#,##0" />₫
                                    </span>
                                </div>
                            </div>
                        </c:forEach>
                    </section>
                    <aside class="col-lg-5">
                        <div class="border rounded-3 p-4">
                            <h2 class="h5">Thông tin đơn hàng</h2>
                            <p>Trạng thái:
                                <span class="badge ${applicationScope.orderStatusClasses[order.status]}">
                                    <c:out value="${applicationScope.orderStatusLabels[order.status]}" />
                                </span>
                            </p>
                            <p>Trạng thái thanh toán: <strong>
                                    <c:choose>
                                        <c:when test="${order.paymentStatus eq 'paid'}">Đã thanh toán</c:when>
                                        <c:when test="${order.paymentStatus eq 'pending'}">Đang xác nhận</c:when>
                                        <c:when test="${order.paymentStatus eq 'unpaid'}">Chưa thanh toán</c:when>
                                        <c:when test="${order.paymentStatus eq 'failed'}">Thanh toán chưa thành công
                                        </c:when>
                                        <c:when test="${order.paymentStatus eq 'expired'}">Đã hết hạn</c:when>
                                        <c:when test="${order.paymentStatus eq 'refund_required'}">Cần đối soát và hoàn tiền (thanh toán muộn)</c:when>
                                                <c:when test="${order.paymentStatus eq 'refunded'}">Đã hoàn tiền</c:when>
                                        <c:otherwise>
                                            <c:out value="${order.paymentStatus}" />
                                        </c:otherwise>
                                    </c:choose>
                                </strong></p>
                            <p>Người nhận:
                                <c:out value="${order.receiverName}" />
                            </p>
                            <p>Điện thoại:
                                <c:out value="${order.receiverPhone}" />
                            </p>
                            <p>Địa chỉ:
                                <c:out value="${order.address}" />,
                                <c:out value="${order.ward}" />,
                                <c:out value="${order.district}" />,
                                <c:out value="${order.province}" />
                            </p>
                            <p>Thanh toán:
                                <c:choose>
                                    <c:when test="${order.paymentMethod eq 'cod'}">Thanh toán khi nhận hàng (COD)
                                    </c:when>
                                    <c:when test="${order.paymentMethod eq 'vnpay'}">VNPAY</c:when>
                                    <c:otherwise>
                                        <c:out value="${order.paymentMethod}" />
                                    </c:otherwise>
                                </c:choose>
                            </p>
                            <p>Tạm tính:
                                <fmt:formatNumber value="${order.subtotal}" pattern="#,##0" />₫
                            </p>
                            <p>Giảm giá:
                                <fmt:formatNumber value="${order.discount}" pattern="#,##0" />₫
                            </p>
                            <p class="hd-price">Tổng cộng:
                                <fmt:formatNumber value="${order.total}" pattern="#,##0" />₫
                            </p>
                        </div>
                    </aside>
                </div>
                <c:if test="${not empty flashMessage}">
                    <div class="alert alert-${flashType eq 'success' ? 'success' : 'danger'} mt-3">
                        <c:out value="${flashMessage}" />
                    </div>
                </c:if>
                <c:if test="${order.status eq 'pending' and order.paymentMethod eq 'cod'}">
                    <form method="post" action="${pageContext.request.contextPath}/orders"
                        onsubmit="return confirm('Bạn chắc chắn muốn hủy đơn hàng?')" class="mt-3">
                        <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}" />
                        <input type="hidden" name="code" value="<c:out value='${order.orderCode}'/>" />
                        <button type="submit" class="btn btn-outline-danger">Hủy đơn hàng</button>
                    </form>
                </c:if>
            </main>
            <c:import url="/WEB-INF/inc/footer.jsp" />