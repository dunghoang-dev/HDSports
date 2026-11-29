<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
    <%@ taglib prefix="c" uri="jakarta.tags.core" %>
        <c:import url="/WEB-INF/inc/admin/admin-header.jsp" />
        <div class="d-flex hd-admin-layout">
            <c:import url="/WEB-INF/inc/admin/admin-sidebar.jsp" />
            <main class="hd-admin-main" id="main">
                <nav aria-label="breadcrumb">
                    <ol class="breadcrumb small">
                        <li class="breadcrumb-item"><a href="${pageContext.request.contextPath}/admin">Admin</a></li>
                        <li class="breadcrumb-item"><a href="${pageContext.request.contextPath}/admin/products">Sản
                                phẩm</a></li>
                        <li class="breadcrumb-item active">Biến thể</li>
                    </ol>
                </nav>
                <h1 class="h3 fw-bold">Biến thể —
                    <c:out value="${product.name}" />
                </h1>
                <c:if test="${not empty flashMessage}">
                    <div class="alert ${flashType eq 'success' ? 'alert-success' : 'alert-danger'}">
                        <c:out value="${flashMessage}" />
                    </div>
                </c:if>
                <div class="table-responsive">
                    <table class="table table-hover align-middle">
                        <thead>
                            <tr>
                                <th>Size</th>
                                <th>Màu</th>
                                <th>Mã màu</th>
                                <th>Tồn kho</th>
                                <th>Thao tác</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:forEach items="${variants}" var="v">
                                <tr>
                                    <td>
                                        <c:out value="${v.size}" />
                                    </td>
                                    <td>
                                        <c:out value="${v.color}" />
                                    </td>
                                    <td><span class="d-inline-block border rounded me-1"
                                            style="display:inline-block;width:20px;height:20px;background-color:<c:out value='${v.colorHex}'/>;"></span>
                                        <c:out value="${v.colorHex}" />
                                    </td>
                                    <td>
                                        <form class="d-flex align-items-center gap-2" method="post"
                                            action="${pageContext.request.contextPath}/admin/variants"><input
                                                type="hidden" name="_csrf"
                                                value="<c:out value='${sessionScope.csrfToken}'/>"><input type="hidden"
                                                name="action" value="stock"><input type="hidden" name="productId"
                                                value="${product.id}"><input type="hidden" name="variantId"
                                                value="${v.id}"><input class="form-control form-control-sm"
                                                type="number" min="0" max="100000" name="stock" value="${v.stock}"
                                                required style="max-width:110px"><button type="submit"
                                                class="btn btn-sm btn-outline-primary">Lưu</button></form>
                                    </td>
                                    <td>
                                        <form method="post" action="${pageContext.request.contextPath}/admin/variants"
                                            onsubmit="return confirm('Xóa biến thể này? Đơn hàng cũ sẽ giữ thông tin snapshot.')">
                                            <input type="hidden" name="_csrf"
                                                value="<c:out value='${sessionScope.csrfToken}'/>"><input type="hidden"
                                                name="action" value="delete"><input type="hidden" name="productId"
                                                value="${product.id}"><input type="hidden" name="variantId"
                                                value="${v.id}"><button class="btn btn-sm btn-outline-danger"
                                                type="submit">Xóa</button></form>
                                    </td>
                                </tr>
                            </c:forEach>
                            <c:if test="${empty variants}">
                                <tr>
                                    <td colspan="5" class="text-center text-secondary">Chưa có biến thể.</td>
                                </tr>
                            </c:if>
                        </tbody>
                    </table>
                </div>
                <h2 class="h5 mt-4">Thêm biến thể mới</h2>
                <form class="card card-body" method="post" action="${pageContext.request.contextPath}/admin/variants">
                    <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>"><input
                        type="hidden" name="action" value="add"><input type="hidden" name="productId"
                        value="${product.id}">
                    <div class="row g-3">
                        <div class="col-md-3"><label class="form-label" for="size">Size</label><input id="size"
                                class="form-control" name="size" maxlength="20" value="FREE"></div>
                        <div class="col-md-3"><label class="form-label" for="color">Tên màu *</label><input id="color"
                                class="form-control" name="color" maxlength="60" required></div>
                        <div class="col-md-3"><label class="form-label" for="colorHex">Màu *</label><input id="colorHex"
                                class="form-control form-control-color" type="color" name="colorHex" value="#222222">
                        </div>
                        <div class="col-md-3"><label class="form-label" for="stock">Tồn kho *</label><input id="stock"
                                type="number" class="form-control" name="stock" min="0" max="100000" value="0" required>
                        </div>
                    </div>
                    <div class="mt-3"><button class="btn btn-success" type="submit">Thêm biến thể</button></div>
                </form>
                <p class="small text-secondary mt-3">Biến thể đã xóa sẽ không còn bán; đơn hàng cũ vẫn giữ tên, size,
                    màu và giá đã mua.</p>
                <c:import url="/WEB-INF/inc/admin/admin-footer.jsp" />