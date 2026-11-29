<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<fmt:setLocale value="vi_VN"/>
<c:import url="/WEB-INF/inc/admin/admin-header.jsp" />
<div class="d-flex hd-admin-layout">
    <c:import url="/WEB-INF/inc/admin/admin-sidebar.jsp" />
    <main class="hd-admin-main" id="main">
        <div class="d-flex justify-content-between align-items-start flex-wrap gap-2 mb-4">
            <div>
                <nav aria-label="breadcrumb"><ol class="breadcrumb small mb-2"><li class="breadcrumb-item">Admin</li><li class="breadcrumb-item active">Dashboard</li></ol></nav>
                <h1 class="h3 fw-bold mb-0">Tổng quan cửa hàng</h1>
            </div>
        </div>
        <c:if test="${not empty flashMessage}">
            <div class="alert alert-${flashType eq 'success' ? 'success' : 'danger'}" role="alert"><c:out value="${flashMessage}"/></div>
        </c:if>
        <div class="row g-3 mb-3">
            <div class="col-sm-6 col-xl-4"><section class="hd-admin-stat"><h2>Đơn chờ xác nhận</h2><div class="value"><c:out value="${summary.pending_orders}"/></div></section></div>
            <div class="col-sm-6 col-xl-4"><section class="hd-admin-stat"><h2>Đơn đang giao</h2><div class="value"><c:out value="${summary.shipping_orders}"/></div></section></div>
            <div class="col-sm-6 col-xl-4"><section class="hd-admin-stat"><h2>Doanh thu hôm nay</h2><div class="value hd-admin-price"><fmt:formatNumber value="${summary.today_revenue}" pattern="#,##0"/>₫</div></section></div>
            <div class="col-sm-6 col-xl-4"><section class="hd-admin-stat"><h2>Doanh thu tháng này</h2><div class="value hd-admin-price"><fmt:formatNumber value="${summary.month_revenue}" pattern="#,##0"/>₫</div></section></div>
            <div class="col-sm-6 col-xl-4"><section class="hd-admin-stat"><h2>Sản phẩm đang bán</h2><div class="value"><c:out value="${summary.active_products}"/></div></section></div>
            <div class="col-sm-6 col-xl-4"><section class="hd-admin-stat"><h2>Tổng người dùng</h2><div class="value"><c:out value="${summary.total_users}"/></div></section></div>
        </div>
        <p class="text-secondary small mb-4">Do cơ sở dữ liệu chưa có ngày hoàn thành, doanh thu chỉ tính các đơn có trạng thái <strong>completed</strong> và được phân nhóm theo <strong>ngày tạo đơn (created_at)</strong>.</p>
        <div class="row g-3">
            <div class="col-12 col-xl-7"><section class="hd-admin-table-box h-100">
                <h2>5 đơn hàng mới nhất</h2>
                <div class="table-responsive"><table class="table table-hover align-middle mb-0"><thead><tr><th>Mã đơn</th><th>Khách nhận</th><th>Tổng tiền</th><th>Trạng thái</th></tr></thead><tbody>
                <c:forEach items="${latestOrders}" var="o"><tr>
                    <td><a href="${pageContext.request.contextPath}/admin/orders?id=${o.id}"><c:out value="${o.order_code}"/></a></td>
                    <td><c:out value="${o.receiver_name}"/></td>
                    <td class="hd-admin-price"><fmt:formatNumber value="${o.total}" pattern="#,##0"/>₫</td>
                    <td><span class="badge text-bg-secondary"><c:out value="${o.status}"/></span></td>
                </tr></c:forEach>
                <c:if test="${empty latestOrders}"><tr><td colspan="4" class="text-secondary">Chưa có đơn hàng.</td></tr></c:if>
                </tbody></table></div>
            </section></div>
            <div class="col-12 col-xl-5"><section class="hd-admin-table-box h-100">
                <h2>Biến thể sắp hết hàng (≤ 3)</h2>
                <div class="table-responsive"><table class="table table-hover align-middle mb-0"><thead><tr><th>Sản phẩm</th><th>Size / Màu</th><th>Tồn</th></tr></thead><tbody>
                    <c:forEach items="${lowStock}" var="v"><tr><td><a href="${pageContext.request.contextPath}/admin/variants?productId=${v.product_id}"><c:out value="${v.product_name}"/></a></td><td><c:out value="${v.size}"/> / <c:out value="${v.color}"/></td><td><strong><c:out value="${v.stock}"/></strong></td></tr></c:forEach>
                    <c:if test="${empty lowStock}"><tr><td colspan="3" class="text-secondary">Không có biến thể sắp hết hàng.</td></tr></c:if>
                </tbody></table></div>
            </section></div>
            <div class="col-12"><section class="hd-admin-table-box">
                <h2>Top 5 sản phẩm bán chạy (đơn hoàn thành)</h2>
                <div class="table-responsive"><table class="table table-hover align-middle mb-0"><thead><tr><th>Tên sản phẩm tại thời điểm mua</th><th class="text-end">Số lượng bán</th></tr></thead><tbody>
                    <c:forEach items="${bestSellers}" var="p"><tr><td><c:out value="${p.product_name}"/></td><td class="text-end"><c:out value="${p.sold_quantity}"/></td></tr></c:forEach>
                    <c:if test="${empty bestSellers}"><tr><td colspan="2" class="text-secondary">Chưa có đơn hoàn thành.</td></tr></c:if>
                </tbody></table></div>
            </section></div>
        </div>
<c:import url="/WEB-INF/inc/admin/admin-footer.jsp" />
