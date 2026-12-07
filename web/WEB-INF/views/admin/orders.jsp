<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
    <%@ taglib prefix="c" uri="jakarta.tags.core" %>
        <%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
            <fmt:setLocale value="vi_VN" />
            <c:import url="/WEB-INF/inc/admin/admin-header.jsp" />
            <div class="d-flex hd-admin-layout">
                <c:import url="/WEB-INF/inc/admin/admin-sidebar.jsp" />
                <main class="hd-admin-main" id="main">
                    <nav aria-label="breadcrumb">
                        <ol class="breadcrumb small">
                            <li class="breadcrumb-item"><a href="${pageContext.request.contextPath}/admin">Admin</a>
                            </li>
                            <li class="breadcrumb-item active">Đơn hàng</li>
                        </ol>
                    </nav>
                    <h1 class="h3 fw-bold mb-4">Quản lý đơn hàng</h1>
                    <c:if test="${not empty flashMessage}">
                        <div class="alert alert-${flashType eq 'success' ? 'success':'danger'}">
                            <c:out value="${flashMessage}" />
                        </div>
                    </c:if>
                    <c:if test="${not empty filterWarning}">
                        <div class="alert alert-warning">
                            <c:out value="${filterWarning}" />
                        </div>
                    </c:if>
                    <form class="row g-2 align-items-end mb-3" method="get"
                        action="${pageContext.request.contextPath}/admin/orders">
                        <div class="col-md-3"><label class="form-label" for="search">Mã đơn hoặc SĐT</label><input
                                class="form-control" id="search" name="q" maxlength="80"
                                value="<c:out value='${filterQuery}'/>" /></div>
                        <div class="col-md-2"><label class="form-label" for="status">Trạng thái</label><select
                                id="status" name="status" class="form-select">
                                <option value="">Tất cả</option>
                                <c:forEach items="${applicationScope.orderStatusLabels}" var="entry">
                                    <option value="<c:out value='${entry.key}'/>" ${filterStatus eq entry.key
                                        ? 'selected' : '' }>
                                        <c:out value="${entry.value}" />
                                    </option>
                                </c:forEach>
                            </select></div>
                        <div class="col-md-2"><label class="form-label" for="paymentMethod">Thanh toán</label><select
                                id="paymentMethod" name="paymentMethod" class="form-select">
                                <option value="">Tất cả</option>
                                <option value="cod" ${filterPaymentMethod eq 'cod' ? 'selected' : '' }>COD</option>
                                <option value="vnpay" ${filterPaymentMethod eq 'vnpay' ? 'selected' : '' }>VNPAY
                                </option>
                            </select></div>
                        <div class="col-md-2"><label class="form-label" for="fromDate">Từ ngày</label><input
                                id="fromDate" name="fromDate" type="date" class="form-control"
                                value="<c:out value='${filterFromDate}'/>" /></div>
                        <div class="col-md-2"><label class="form-label" for="toDate">Đến ngày</label><input id="toDate"
                                name="toDate" type="date" class="form-control"
                                value="<c:out value='${filterToDate}'/>" /></div>
                        <div class="col-md-1"><button class="btn btn-primary w-100" type="submit">Lọc</button></div>
                        <div class="col-12"><a href="${pageContext.request.contextPath}/admin/orders"
                                class="btn btn-sm btn-outline-secondary">Xóa lọc</a></div>
                    </form>
                    <div class="table-responsive">
                        <table class="table table-hover align-middle">
                            <thead>
                                <tr>
                                    <th>Mã đơn</th>
                                    <th>Khách nhận</th>
                                    <th>Tổng cộng</th>
                                    <th>Thanh toán</th>
                                    <th>Trạng thái</th>
                                    <th>Ngày tạo</th>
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
                                            <c:out value="${o.receiverName}" />
                                            <div class="small text-secondary">
                                                <c:out value="${o.receiverPhone}" />
                                            </div>
                                        </td>
                                        <td class="hd-admin-price">
                                            <fmt:formatNumber value="${o.total}" pattern="#,##0" />₫
                                        </td>
                                        <td>
                                            <c:choose>
                                                <c:when test="${o.paymentMethod eq 'cod'}">COD</c:when>
                                                <c:when test="${o.paymentMethod eq 'vnpay'}">VNPAY</c:when>
                                                <c:otherwise>
                                                    <c:out value="${o.paymentMethod}" />
                                                </c:otherwise>
                                            </c:choose>
                                            <c:if test="${o.paymentStatus eq 'refund_required'}">
                                                <div><span class="badge bg-danger">CẦN ĐỐI SOÁT / HOÀN TIỀN</span></div>
                                            </c:if>
                                        </td>
                                        <td><span class="badge ${applicationScope.orderStatusClasses[o.status]}">
                                                <c:out value="${applicationScope.orderStatusLabels[o.status]}" />
                                            </span></td>
                                        <td>
                                            <c:out value="${o.createdAt}" />
                                        </td>
                                        <td><a class="btn btn-sm btn-outline-primary"
                                                href="${pageContext.request.contextPath}/admin/orders?id=${o.id}">Xem</a>
                                        </td>
                                    </tr>
                                </c:forEach>
                                <c:if test="${empty orders}">
                                    <tr>
                                        <td colspan="7" class="text-center text-secondary">Không có đơn hàng phù hợp.
                                        </td>
                                    </tr>
                                </c:if>
                            </tbody>
                        </table>
                    </div>
                    <c:if test="${pagination.totalPages gt 1}">
                        <nav aria-label="Phân trang đơn hàng" class="mt-3">
                            <ul class="pagination flex-wrap justify-content-center">
                                <c:if test="${pagination.hasPrevious}">
                                    <c:url var="orderPrevUrl" value="/admin/orders">
                                        <c:param name="status" value="${filterStatus}" />
                                        <c:param name="q" value="${filterQuery}" />
                                        <c:param name="paymentMethod" value="${filterPaymentMethod}" />
                                        <c:param name="fromDate" value="${filterFromDate}" />
                                        <c:param name="toDate" value="${filterToDate}" />
                                        <c:param name="page" value="${pagination.page - 1}" />
                                    </c:url>
                                    <li class="page-item"><a class="page-link" href="${orderPrevUrl}">Trước</a></li>
                                </c:if>
                                <c:forEach begin="1" end="${pagination.totalPages}" var="p">
                                    <c:url var="pageUrl" value="/admin/orders">
                                        <c:param name="status" value="${filterStatus}" />
                                        <c:param name="q" value="${filterQuery}" />
                                        <c:param name="paymentMethod" value="${filterPaymentMethod}" />
                                        <c:param name="fromDate" value="${filterFromDate}" />
                                        <c:param name="toDate" value="${filterToDate}" />
                                        <c:param name="page" value="${p}" />
                                    </c:url>
                                    <li class="page-item ${p eq pagination.page ? 'active' : ''}"><a class="page-link"
                                            href="${pageUrl}" ${p eq pagination.page ? 'aria-current="page"' : '' }>
                                            <c:out value="${p}" />
                                        </a></li>
                                </c:forEach>
                                <c:if test="${pagination.hasNext}">
                                    <c:url var="orderNextUrl" value="/admin/orders">
                                        <c:param name="status" value="${filterStatus}" />
                                        <c:param name="q" value="${filterQuery}" />
                                        <c:param name="paymentMethod" value="${filterPaymentMethod}" />
                                        <c:param name="fromDate" value="${filterFromDate}" />
                                        <c:param name="toDate" value="${filterToDate}" />
                                        <c:param name="page" value="${pagination.page + 1}" />
                                    </c:url>
                                    <li class="page-item"><a class="page-link" href="${orderNextUrl}">Sau</a></li>
                                </c:if>
                            </ul>
                        </nav>
                    </c:if>
                </main>
            </div>
            <c:import url="/WEB-INF/inc/admin/admin-footer.jsp" />