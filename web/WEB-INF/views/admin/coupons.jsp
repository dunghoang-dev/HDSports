<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
    <%@ taglib prefix="c" uri="jakarta.tags.core" %>
        <%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
            <c:import url="/WEB-INF/inc/admin/admin-header.jsp" />
            <div class="d-flex hd-admin-layout">
                <c:import url="/WEB-INF/inc/admin/admin-sidebar.jsp" />
                <main class="hd-admin-main" id="main">
                    <nav aria-label="breadcrumb">
                        <ol class="breadcrumb small">
                            <li class="breadcrumb-item"><a href="${pageContext.request.contextPath}/admin">Admin</a>
                            </li>
                            <li class="breadcrumb-item active">Mã giảm giá</li>
                        </ol>
                    </nav>
                    <h1 class="h3 fw-bold mb-3">Quản lý mã giảm giá</h1>
                    <c:if test="${not empty flashMessage}">
                        <div class="alert ${flashType eq 'danger' ? 'alert-danger' : 'alert-success'}">
                            <c:out value="${flashMessage}" />
                        </div>
                    </c:if>
                    <c:set var="formCode" value="${draft ne null ? draft.code : edit.code}" />
                    <c:set var="formPercent" value="${draft ne null ? draft.discountPercent : edit.discountPercent}" />
                    <c:set var="formMax" value="${draft ne null ? draft.maxDiscount : edit.maxDiscount}" />
                    <c:set var="formMin" value="${draft ne null ? draft.minOrder : edit.minOrder}" />
                    <c:set var="formExpiry" value="${draft ne null ? draft.expiresAt : edit.expiresAt}" />
                    <c:set var="formActive"
                        value="${draft ne null ? draft.active eq '1' : (edit eq null or edit.active)}" />
                    <form class="card card-body mb-4" method="post"
                        action="${pageContext.request.contextPath}/admin/coupons">
                        <h2 class="h5 mb-3">${edit ne null ? 'Sửa mã giảm giá' : 'Thêm mã giảm giá'}</h2>
                        <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>" />
                        <input type="hidden" name="action" value="save" /><input type="hidden" name="id"
                            value="${edit ne null ? edit.id : 0}" />
                        <input type="hidden" name="filterQuery" value="<c:out value='${filterQuery}'/>" /><input
                            type="hidden" name="filterState" value="<c:out value='${filterState}'/>" />
                        <div class="row g-3">
                            <div class="col-lg-3 col-md-6"><label class="form-label" for="couponCode">Mã *</label><input
                                    id="couponCode" class="form-control text-uppercase" name="code" maxlength="30"
                                    required value="<c:out value='${formCode}'/>" placeholder="VD: HD10" /></div>
                            <div class="col-lg-2 col-md-6"><label class="form-label" for="percent">Giảm (%)
                                    *</label><input id="percent" class="form-control" type="number"
                                    name="discountPercent" min="1" max="100" required
                                    value="<c:out value='${formPercent}'/>" /></div>
                            <div class="col-lg-2 col-md-6"><label class="form-label" for="max">Giảm tối đa
                                    (₫)</label><input id="max" class="form-control" type="number" min="0"
                                    name="maxDiscount" value="<c:out value='${formMax}'/>"
                                    placeholder="Không giới hạn" /></div>
                            <div class="col-lg-2 col-md-6"><label class="form-label" for="min">Đơn tối thiểu
                                    (₫)</label><input id="min" class="form-control" type="number" min="0"
                                    name="minOrder" required
                                    value="<c:out value='${draft ne null ? draft.minOrder : edit ne null ? edit.minOrder : 0}'/>" />
                            </div>
                            <div class="col-lg-3 col-md-6"><label class="form-label" for="expiry">Hạn dùng
                                    *</label><input id="expiry" class="form-control" type="datetime-local"
                                    name="expiresAt" required value="<c:out value='${formExpiry}'/>" /></div>
                            <div class="col-12">
                                <div class="form-check"><input class="form-check-input" type="checkbox" name="active"
                                        value="1" id="couponActive" ${formActive ? 'checked' : '' } /><label
                                        class="form-check-label" for="couponActive">Bật mã giảm giá</label></div>
                            </div>
                        </div>
                        <div class="mt-3"><button class="btn btn-success" type="submit">Lưu mã giảm giá</button> <a
                                class="btn btn-outline-secondary"
                                href="${pageContext.request.contextPath}/admin/coupons">Làm mới form</a></div>
                    </form>
                    <form method="get" class="row g-2 align-items-end mb-3"
                        action="${pageContext.request.contextPath}/admin/coupons">
                        <div class="col-md-5"><label class="form-label">Tìm mã giảm giá</label><input
                                class="form-control" name="q" maxlength="80" value="<c:out value='${filterQuery}'/>"
                                placeholder="Nhập mã..." /></div>
                        <div class="col-md-3"><label class="form-label">Trạng thái</label><select class="form-select"
                                name="state">
                                <option value="">Tất cả</option>
                                <option value="active" ${filterState eq 'active' ? 'selected' : '' }>Còn hạn</option>
                                <option value="expired" ${filterState eq 'expired' ? 'selected' : '' }>Hết hạn</option>
                                <option value="off" ${filterState eq 'off' ? 'selected' : '' }>Đã tắt</option>
                            </select></div>
                        <div class="col-md-4"><button class="btn btn-primary" type="submit">Lọc</button> <a
                                class="btn btn-outline-secondary"
                                href="${pageContext.request.contextPath}/admin/coupons">Xóa lọc</a></div>
                    </form>
                    <div class="table-responsive">
                        <table class="table table-hover align-middle">
                            <thead>
                                <tr>
                                    <th>Mã</th>
                                    <th>Giảm</th>
                                    <th>Giảm tối đa</th>
                                    <th>Đơn tối thiểu</th>
                                    <th>Hạn dùng</th>
                                    <th>Trạng thái</th>
                                    <th>Thao tác</th>
                                </tr>
                            </thead>
                            <tbody>
                                <c:forEach var="item" items="${items}">
                                    <tr>
                                        <td><strong>
                                                <c:out value="${item.code}" />
                                            </strong></td>
                                        <td>
                                            <c:out value="${item.discountPercent}" />%
                                        </td>
                                        <td>
                                            <c:choose>
                                                <c:when test="${item.maxDiscount ne null}">
                                                    <fmt:formatNumber value="${item.maxDiscount}" groupingUsed="true"
                                                        maxFractionDigits="0" />₫
                                                </c:when>
                                                <c:otherwise>Không giới hạn</c:otherwise>
                                            </c:choose>
                                        </td>
                                        <td>
                                            <fmt:formatNumber value="${item.minOrder}" groupingUsed="true"
                                                maxFractionDigits="0" />₫
                                        </td>
                                        <td>
                                            <c:out value="${item.expiresAt}" />
                                        </td>
                                        <td>
                                            <c:choose>
                                                <c:when test="${!item.active}"><span class="badge bg-secondary">Đã
                                                        tắt</span></c:when>
                                                <c:when test="${item.adminStatus eq 'active'}"><span
                                                        class="badge bg-success">Còn hạn</span></c:when>
                                                <c:otherwise><span class="badge bg-warning text-dark">Hết hạn</span>
                                                </c:otherwise>
                                            </c:choose>
                                        </td>
                                        <td>
                                            <div class="d-flex flex-wrap gap-2">
                                                <a class="btn btn-sm btn-outline-primary"
                                                    href="${pageContext.request.contextPath}/admin/coupons?id=${item.id}">Sửa</a>
                                                <form method="post"
                                                    action="${pageContext.request.contextPath}/admin/coupons"><input
                                                        type="hidden" name="_csrf"
                                                        value="<c:out value='${sessionScope.csrfToken}'/>" /><input
                                                        type="hidden" name="action" value="toggle" /><input
                                                        type="hidden" name="id" value="${item.id}" /><input
                                                        type="hidden" name="filterQuery"
                                                        value="<c:out value='${filterQuery}'/>" /><input type="hidden"
                                                        name="filterState"
                                                        value="<c:out value='${filterState}'/>" /><button
                                                        class="btn btn-sm btn-outline-secondary"
                                                        type="submit">${item.active ? 'Tắt' : 'Bật'}</button></form>
                                                <form method="post"
                                                    action="${pageContext.request.contextPath}/admin/coupons"
                                                    onsubmit="return confirm('Bạn muốn xóa mã giảm giá này?')"><input
                                                        type="hidden" name="_csrf"
                                                        value="<c:out value='${sessionScope.csrfToken}'/>" /><input
                                                        type="hidden" name="action" value="delete" /><input
                                                        type="hidden" name="id" value="${item.id}" /><input
                                                        type="hidden" name="filterQuery"
                                                        value="<c:out value='${filterQuery}'/>" /><input type="hidden"
                                                        name="filterState"
                                                        value="<c:out value='${filterState}'/>" /><button
                                                        class="btn btn-sm btn-outline-danger" type="submit">Xóa</button>
                                                </form>
                                            </div>
                                        </td>
                                    </tr>
                                </c:forEach>
                                <c:if test="${empty items}">
                                    <tr>
                                        <td colspan="7" class="text-center text-secondary py-4">Không tìm thấy mã giảm
                                            giá phù hợp</td>
                                    </tr>
                                </c:if>
                            </tbody>
                        </table>
                    </div>
                    <c:import url="/WEB-INF/inc/admin/admin-footer.jsp" />