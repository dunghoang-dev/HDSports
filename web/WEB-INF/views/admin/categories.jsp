<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
    <%@ taglib prefix="c" uri="jakarta.tags.core" %>
        <c:import url="/WEB-INF/inc/admin/admin-header.jsp" />
        <div class="d-flex hd-admin-layout">
            <c:import url="/WEB-INF/inc/admin/admin-sidebar.jsp" />
            <main class="hd-admin-main" id="main">
                <nav aria-label="breadcrumb">
                    <ol class="breadcrumb small">
                        <li class="breadcrumb-item"><a href="${pageContext.request.contextPath}/admin">Admin</a></li>
                        <li class="breadcrumb-item active">bộ môn</li>
                    </ol>
                </nav>
                <h1 class="h3 fw-bold mb-3">Quản lý bộ môn</h1>
                <c:if test="${not empty flashMessage}">
                    <div class="alert ${flashType eq 'danger' ? 'alert-danger' : 'alert-success'}">
                        <c:out value="${flashMessage}" />
                    </div>
                </c:if>
                <form method="post" action="${pageContext.request.contextPath}/admin/categories"
                    enctype="multipart/form-data" class="card card-body mb-4">
                    <h2 class="h5">${edit ne null ? 'Sửa' : 'Thêm'} bộ môn</h2>
                    <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>"><input
                        type="hidden" name="action" value="save"><input type="hidden" name="id" value="${edit.id}">
                    <div class="row g-3">
                        <div class="col-md-4"><label class="form-label">Tên *</label><input name="name" maxlength="120"
                                required class="form-control" value="<c:out value='${edit.name}'/>" /></div>
                        <div class="col-md-4"><label class="form-label" for="catalogImageFile">Ảnh bộ môn (JPG, PNG,
                                WebP)</label><input id="catalogImageFile" type="file" name="imageFile"
                                class="form-control" accept=".jpg,.jpeg,.png,.webp,image/jpeg,image/png,image/webp" />
                            <div class="form-text">Tối đa 3 MB. Nếu đang sửa và không chọn ảnh, giữ nguyên ảnh cũ.</div>
                            <c:if test="${edit ne null}"><img id="catalogImagePreview"
                                    src="${pageContext.request.contextPath}/<c:out value='${edit.image}'/>"
                                    alt="Ảnh bộ môn" class="mt-2 border rounded"
                                    style="max-width:150px;max-height:100px;object-fit:contain"></c:if>
                            <c:if test="${edit eq null}"><img id="catalogImagePreview" alt="Xem trước ảnh"
                                    class="mt-2 border rounded d-none"
                                    style="max-width:150px;max-height:100px;object-fit:contain"></c:if>
                        </div>
                        <div class="col-md-2"><label class="form-label">Thứ tự</label><input name="sortOrder"
                                type="number" class="form-control" value="${edit ne null ? edit.sortOrder : 0}" /></div>
                        <div class="col-md-2 d-flex align-items-center">
                            <div class="form-check"><input class="form-check-input" type="checkbox" name="showOnHome"
                                    value="1" id="showOnHome" ${edit.showOnHome ? 'checked' : '' }><label
                                    class="form-check-label" for="showOnHome">Hiện trang chủ</label></div>
                        </div>
                    </div>
                    <div class="mt-3"><button class="btn btn-success" type="submit">Lưu bộ môn</button> <a
                            class="btn btn-outline-secondary"
                            href="${pageContext.request.contextPath}/admin/categories">Làm mới form</a></div>
                </form>
                <p class="small text-secondary mt-3">Slug tự sinh khi thêm mới; khi đổi tên, slug cũ được giữ để không
                    làm hỏng liên kết.</p>
                <c:if test="${homeCount ne 4}">
                    <p class="alert alert-warning">Hiện có
                        <c:out value="${homeCount}" /> bộ môn xuất hiện ở trang chủ; thiết kế đề xuất 4 bộ môn.
                    </p>
                </c:if>
                <form class="row g-2 mb-3 align-items-end" method="get"
                    action="${pageContext.request.contextPath}/admin/categories">
                    <div class="col-md-5"><label class="form-label">Tìm tên hoặc slug</label><input class="form-control"
                            name="q" maxlength="80" value="<c:out value='${filterQuery}'/>" /></div>
                    <div class="col-md-3"><label class="form-label">Hiện trang chủ</label><select class="form-select"
                            name="home">
                            <option value="">Tất cả</option>
                            <option value="1" ${filterHome eq '1' ? 'selected' : '' }>Có</option>
                            <option value="0" ${filterHome eq '0' ? 'selected' : '' }>Không</option>
                        </select></div>
                    <div class="col-md-4"><button type="submit" class="btn btn-primary">Lọc</button> <a
                            class="btn btn-outline-secondary"
                            href="${pageContext.request.contextPath}/admin/categories">Xóa lọc</a></div>
                </form>
                <div class="table-responsive">
                    <table class="table table-hover align-middle">
                        <thead>
                            <tr>
                                <th>Tên / slug</th>
                                <th>Ảnh</th>
                                <th>Thứ tự</th>
                                <th>Trang chủ</th>
                                <th>Thao tác</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:forEach items="${items}" var="item">
                                <tr>
                                    <td><strong>
                                            <c:out value="${item.name}" />
                                        </strong>
                                        <div class="small text-secondary">
                                            <c:out value="${item.slug}" />
                                        </div>
                                    </td>
                                    <td><img loading="lazy" alt="Ảnh bộ môn"
                                            src="${pageContext.request.contextPath}/<c:out value='${item.image}'/>"
                                            style="height:50px;width:74px;object-fit:contain" class="border rounded" />
                                    </td>
                                    <td>
                                        <c:out value="${item.sortOrder}" />
                                    </td>
                                    <td>${item.showOnHome ? 'Có' : 'Không'}</td>
                                    <td>
                                        <div class="d-flex gap-2 flex-wrap"><a class="btn btn-sm btn-outline-primary"
                                                href="${pageContext.request.contextPath}/admin/categories?id=${item.id}">Sửa</a>
                                            <form method="post"
                                                action="${pageContext.request.contextPath}/admin/categories"
                                                onsubmit="return confirm('Bạn chắc chắn muốn xóa bộ môn này?')"><input
                                                    type="hidden" name="_csrf"
                                                    value="<c:out value='${sessionScope.csrfToken}'/>"><input
                                                    type="hidden" name="action" value="delete"><input type="hidden"
                                                    name="id" value="${item.id}"><button
                                                    class="btn btn-sm btn-outline-danger" type="submit">Xóa</button>
                                            </form>
                                        </div>
                                    </td>
                                </tr>
                            </c:forEach>
                            <c:if test="${empty items}">
                                <tr>
                                    <td colspan="5" class="text-center text-secondary">Chưa có dữ liệu</td>
                                </tr>
                            </c:if>
                        </tbody>
                    </table>
                </div>
                <script defer src="${pageContext.request.contextPath}/assets/js/hdsports-admin-catalog.js"></script>
                <c:import url="/WEB-INF/inc/admin/admin-footer.jsp" />