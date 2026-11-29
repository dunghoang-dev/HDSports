<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
    <%@ taglib prefix="c" uri="jakarta.tags.core" %>
        <c:import url="/WEB-INF/inc/admin/admin-header.jsp" />
        <div class="d-flex hd-admin-layout">
            <c:import url="/WEB-INF/inc/admin/admin-sidebar.jsp" />
            <main class="hd-admin-main" id="main">
                <nav aria-label="breadcrumb">
                    <ol class="breadcrumb small">
                        <li class="breadcrumb-item"><a href="${pageContext.request.contextPath}/admin">Admin</a></li>
                        <li class="breadcrumb-item active">loại sản phẩm</li>
                    </ol>
                </nav>
                <h1 class="h3 fw-bold mb-3">Quản lý loại sản phẩm</h1>
                <c:if test="${not empty flashMessage}">
                    <div class="alert ${flashType eq 'danger' ? 'alert-danger' : 'alert-success'}">
                        <c:out value="${flashMessage}" />
                    </div>
                </c:if>
                <form method="post" action="${pageContext.request.contextPath}/admin/types" class="card card-body mb-4">
                    <h2 class="h5">${edit ne null ? 'Sửa' : 'Thêm'} loại sản phẩm</h2>
                    <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>"><input
                        type="hidden" name="action" value="save"><input type="hidden" name="id" value="${edit.id}">
                    <input type="hidden" name="filterQuery" value="<c:out value='${filterQuery}'/>">
                    <input type="hidden" name="filterCategoryId" value="${filterCategoryId}">
                    <input type="hidden" name="filterPage" value="${pagination.page}">
                    <div class="row g-3">
                        <div class="col-md-4"><label class="form-label">Tên *</label><input name="name" maxlength="140"
                                required class="form-control" value="<c:out value='${edit.name}'/>" /></div>
                        <div class="col-md-5"><label class="form-label">Bộ môn *</label><select class="form-select"
                                name="categoryId" required>
                                <option value="">-- Chọn --</option>
                                <c:forEach var="cat" items="${categories}">
                                    <option value="${cat.id}" ${edit.idCategory eq cat.id ? 'selected' : '' }>
                                        <c:out value="${cat.name}" />
                                    </option>
                                </c:forEach>
                            </select></div>
                    </div>
                    <div class="mt-3"><button class="btn btn-success" type="submit">Lưu loại sản phẩm</button> <a
                            class="btn btn-outline-secondary" href="${pageContext.request.contextPath}/admin/types">Làm
                            mới form</a></div>
                </form>
                <form class="row g-2 mb-3 align-items-end" method="get"
                    action="${pageContext.request.contextPath}/admin/types">
                    <div class="col-md-4"><label class="form-label">Tìm tên loại</label><input name="q"
                            class="form-control" maxlength="80" value="<c:out value='${filterQuery}'/>" /></div>
                    <div class="col-md-4"><label class="form-label">Bộ môn</label><select class="form-select"
                            name="categoryId">
                            <option value="0">Tất cả</option>
                            <c:forEach items="${categories}" var="cat">
                                <option value="${cat.id}" ${filterCategoryId eq cat.id ? 'selected' : '' }>
                                    <c:out value="${cat.name}" />
                                </option>
                            </c:forEach>
                        </select></div>
                    <div class="col-md-4"><button class="btn btn-primary" type="submit">Lọc</button> <a
                            class="btn btn-outline-secondary" href="${pageContext.request.contextPath}/admin/types">Xóa
                            lọc</a></div>
                </form>
                <div class="d-flex justify-content-between align-items-center mb-2">
                    <span class="text-secondary small">Tìm thấy <strong>
                            <c:out value="${pagination.totalRows}" />
                        </strong> loại sản phẩm · Trang
                        <c:out value="${pagination.page}" />/
                        <c:out value="${pagination.totalPages}" />
                    </span>
                </div>
                <div class="table-responsive">
                    <table class="table table-hover align-middle">
                        <thead>
                            <tr>
                                <th>Tên loại</th>
                                <th>Bộ môn</th>
                                <th>Thao tác</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:forEach items="${items}" var="item">
                                <tr>
                                    <td>
                                        <c:out value="${item.name}" />
                                    </td>
                                    <td>
                                        <c:forEach items="${categories}" var="cat">
                                            <c:if test="${cat.id eq item.idCategory}">
                                                <c:out value="${cat.name}" />
                                            </c:if>
                                        </c:forEach>
                                    </td>
                                    <td>
                                        <div class="d-flex gap-2 flex-wrap">
                                            <c:url var="editTypeUrl" value="/admin/types">
                                                <c:param name="id" value="${item.id}" />
                                                <c:param name="q" value="${filterQuery}" />
                                                <c:param name="categoryId" value="${filterCategoryId}" />
                                                <c:param name="page" value="${pagination.page}" />
                                            </c:url><a class="btn btn-sm btn-outline-primary"
                                                href="${editTypeUrl}">Sửa</a>
                                            <form method="post" action="${pageContext.request.contextPath}/admin/types"
                                                onsubmit="return confirm('Bạn chắc chắn muốn xóa loại sản phẩm này?')">
                                                <input type="hidden" name="_csrf"
                                                    value="<c:out value='${sessionScope.csrfToken}'/>"><input
                                                    type="hidden" name="action" value="delete"><input type="hidden"
                                                    name="id" value="${item.id}"><input type="hidden" name="filterQuery"
                                                    value="<c:out value='${filterQuery}'/>"><input type="hidden"
                                                    name="filterCategoryId" value="${filterCategoryId}"><input
                                                    type="hidden" name="filterPage" value="${pagination.page}"><button
                                                    class="btn btn-sm btn-outline-danger" type="submit">Xóa</button>
                                            </form>
                                        </div>
                                    </td>
                                </tr>
                            </c:forEach>
                            <c:if test="${empty items}">
                                <tr>
                                    <td colspan="3" class="text-center text-secondary">Chưa có dữ liệu</td>
                                </tr>
                            </c:if>
                        </tbody>
                    </table>
                </div>
                <c:if test="${pagination.totalPages gt 1}">
                    <nav aria-label="Phân trang loại sản phẩm" class="mt-3">
                        <ul class="pagination flex-wrap justify-content-center">
                            <c:if test="${pagination.hasPrevious}">
                                <c:url var="typePrevUrl" value="/admin/types">
                                    <c:param name="q" value="${filterQuery}" />
                                    <c:param name="categoryId" value="${filterCategoryId}" />
                                    <c:param name="page" value="${pagination.page - 1}" />
                                </c:url>
                                <li class="page-item"><a class="page-link" href="${typePrevUrl}">Trước</a></li>
                            </c:if>
                            <c:forEach begin="1" end="${pagination.totalPages}" var="p">
                                <c:url var="typePageUrl" value="/admin/types">
                                    <c:param name="q" value="${filterQuery}" />
                                    <c:param name="categoryId" value="${filterCategoryId}" />
                                    <c:param name="page" value="${p}" />
                                </c:url>
                                <li class="page-item ${p eq pagination.page ? 'active' : ''}"><a class="page-link"
                                        href="${typePageUrl}">
                                        <c:out value="${p}" />
                                    </a></li>
                            </c:forEach>
                            <c:if test="${pagination.hasNext}">
                                <c:url var="typeNextUrl" value="/admin/types">
                                    <c:param name="q" value="${filterQuery}" />
                                    <c:param name="categoryId" value="${filterCategoryId}" />
                                    <c:param name="page" value="${pagination.page + 1}" />
                                </c:url>
                                <li class="page-item"><a class="page-link" href="${typeNextUrl}">Sau</a></li>
                            </c:if>
                        </ul>
                    </nav>
                </c:if>
                <c:import url="/WEB-INF/inc/admin/admin-footer.jsp" />