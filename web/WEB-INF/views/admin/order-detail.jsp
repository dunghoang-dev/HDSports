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
                            <li class="breadcrumb-item"><a href="${pageContext.request.contextPath}/admin/orders">Đơn
                                    hàng</a></li>
                            <li class="breadcrumb-item active">Chi tiết</li>
                        </ol>
                    </nav>
                    <h1 class="h3 mb-4">Chi tiết đơn
                        <c:out value="${order.orderCode}" />
                    </h1>
                    <c:if test="${not empty flashMessage}">
                        <div class="alert alert-${flashType eq 'success' ? 'success':'danger'}">
                            <c:out value="${flashMessage}" />
                        </div>
                    </c:if>
                    <c:if test="${order.paymentStatus eq 'refund_required'}">
                        <div class="alert alert-danger" role="alert">
                            <strong>CẢNH BÁO THANH TOÁN MUỘN:</strong> VNPAY đã xác nhận giao dịch sau khi đơn bị hủy và hoàn kho.
                            Không giao hàng, không trừ kho thêm. Admin cần kiểm tra QueryDR và thực hiện hoàn tiền/đối soát
                            theo quy trình VNPAY, sau đó ghi nhận kết quả xử lý.
                        </div>
                    </c:if>
                    <div class="row g-4">
                        <div class="col-lg-7">
                            <section class="card mb-3">
                                <div class="card-body">
                                    <h2 class="h5">Thông tin người nhận</h2>
                                    <p><strong>
                                            <c:out value="${order.receiverName}" />
                                        </strong> ·
                                        <c:out value="${order.receiverPhone}" />
                                    </p>
                                    <p>
                                        <c:out value="${order.address}" />,
                                        <c:out value="${order.ward}" />,
                                        <c:out value="${order.district}" />,
                                        <c:out value="${order.province}" />
                                    </p>
                                    <p>Ghi chú:
                                        <c:out value="${order.note}" default="Không có" />
                                    </p>
                                    <p>Ngày tạo:
                                        <c:out value="${order.createdAt}" />
                                    </p>
                                    <p>Phương thức:
                                        <c:out value="${order.paymentMethod eq 'cod' ? 'COD' : 'VNPAY'}" /> · Thanh
                                        toán: <strong>
                                            <c:choose>
                                                <c:when test="${order.paymentStatus eq 'paid'}">Đã thanh toán</c:when>
                                                <c:when test="${order.paymentStatus eq 'pending'}">Đang xác nhận
                                                </c:when>
                                                <c:when test="${order.paymentStatus eq 'unpaid'}">Chưa thanh toán
                                                </c:when>
                                                <c:when test="${order.paymentStatus eq 'failed'}">Thanh toán chưa thành
                                                    công</c:when>
                                                <c:when test="${order.paymentStatus eq 'expired'}">Đã hết hạn</c:when>
                                                <c:when test="${order.paymentStatus eq 'refund_required'}">Cần đối soát và hoàn tiền (thanh toán muộn)</c:when>
                                                <c:when test="${order.paymentStatus eq 'refunded'}">Đã hoàn tiền
                                                </c:when>
                                                <c:otherwise>
                                                    <c:out value="${order.paymentStatus}" />
                                                </c:otherwise>
                                            </c:choose>
                                        </strong>
                                    </p>
                                </div>
                            </section>
                            <section class="card">
                                <div class="card-body">
                                    <h2 class="h5">Sản phẩm đã đặt</h2>
                                    <div class="table-responsive">
                                        <table class="table align-middle">
                                            <thead>
                                                <tr>
                                                    <th>Sản phẩm</th>
                                                    <th>Size / màu</th>
                                                    <th>Giá</th>
                                                    <th>SL</th>
                                                    <th>Thành tiền</th>
                                                </tr>
                                            </thead>
                                            <tbody>
                                                <c:forEach items="${order.items}" var="it">
                                                    <tr>
                                                        <td>
                                                            <div class="d-flex align-items-center gap-2"><img
                                                                    src="${pageContext.request.contextPath}/<c:out value='${it.image}'/>"
                                                                    width="56" height="56" style="object-fit:cover"
                                                                    alt="Ảnh sản phẩm" loading="lazy">
                                                                <c:out value="${it.productName}" />
                                                            </div>
                                                        </td>
                                                        <td>
                                                            <c:out value="${it.size}" /> /
                                                            <c:out value="${it.color}" />
                                                        </td>
                                                        <td>
                                                            <fmt:formatNumber value="${it.price}" pattern="#,##0" />₫
                                                        </td>
                                                        <td>
                                                            <c:out value="${it.quantity}" />
                                                        </td>
                                                        <td>
                                                            <fmt:formatNumber value="${it.price * it.quantity}"
                                                                pattern="#,##0" />₫
                                                        </td>
                                                    </tr>
                                                </c:forEach>
                                            </tbody>
                                        </table>
                                    </div>
                                </div>
                            </section>
                        </div>
                        <div class="col-lg-5">
                            <section class="card mb-3">
                                <div class="card-body">
                                    <h2 class="h5">Tổng kết</h2>
                                    <p class="d-flex justify-content-between"><span>Tạm tính</span><span>
                                            <fmt:formatNumber value="${order.subtotal}" pattern="#,##0" />₫
                                        </span></p>
                                    <p class="d-flex justify-content-between"><span>Giảm giá
                                            <c:out value="${order.couponCode}" />
                                        </span><span>-
                                            <fmt:formatNumber value="${order.discount}" pattern="#,##0" />₫
                                        </span></p>
                                    <p class="d-flex justify-content-between fw-bold hd-admin-price"><span>Tổng
                                            cộng</span><span>
                                            <fmt:formatNumber value="${order.total}" pattern="#,##0" />₫
                                        </span></p>
                                    <p>Trạng thái: <span
                                            class="badge ${applicationScope.orderStatusClasses[order.status]}">
                                            <c:out value="${applicationScope.orderStatusLabels[order.status]}" />
                                        </span></p>
                                </div>
                            </section>
                            <section class="card">
                                <div class="card-body">
                                    <h2 class="h5">Đổi trạng thái</h2>
                                    <p class="small text-secondary">Xác nhận = đã liên hệ khách; Đang giao = bàn giao
                                        vận chuyển; Hoàn thành = khách đã nhận hàng. COD hoàn thành không tự ghi nhận
                                        thu tiền.</p>
                                    <c:choose>
                                        <c:when test="${empty nextStatuses}">
                                            <p class="text-secondary">Đơn đã kết thúc, không còn bước chuyển.</p>
                                        </c:when>
                                        <c:otherwise>
                                            <c:forEach items="${nextStatuses}" var="next">
                                                <c:choose>
                                                    <c:when
                                                        test="${order.paymentMethod eq 'vnpay' and (order.paymentStatus ne 'paid' or next eq 'cancelled')}">
                                                        <p class="small text-secondary">Không thể
                                                            <c:out
                                                                value="${applicationScope.orderStatusLabels[next]}" />:
                                                            giao dịch VNPAY chưa thanh toán hoặc cần hoàn tiền riêng.
                                                        </p>
                                                    </c:when>
                                                    <c:otherwise>
                                                        <form method="post"
                                                            action="${pageContext.request.contextPath}/admin/orders"
                                                            class="mb-2"
                                                            onsubmit="return confirm('Xác nhận thay đổi trạng thái đơn?')">
                                                            <input type="hidden" name="_csrf"
                                                                value="${sessionScope.csrfToken}" />
                                                            <input type="hidden" name="id" value="${order.id}" /><input
                                                                type="hidden" name="newStatus"
                                                                value="<c:out value='${next}'/>" />
                                                            <button type="submit"
                                                                class="btn ${next eq 'cancelled' ? 'btn-outline-danger':'btn-primary'} w-100">
                                                                <c:out
                                                                    value="${applicationScope.orderStatusLabels[next]}" />
                                                            </button>
                                                        </form>
                                                    </c:otherwise>
                                                </c:choose>
                                            </c:forEach>
                                        </c:otherwise>
                                    </c:choose>
                                </div>
                            </section>
                        </div>
                    </div>
                </main>
            </div>
            <c:import url="/WEB-INF/inc/admin/admin-footer.jsp" />