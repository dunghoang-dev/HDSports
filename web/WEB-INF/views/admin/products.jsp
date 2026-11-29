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
                            <li class="breadcrumb-item active">Sản phẩm</li>
                        </ol>
                    </nav>
                    <div class="d-flex justify-content-between align-items-center flex-wrap gap-2 mb-3">
                        <h1 class="h3 fw-bold m-0">Quản lý sản phẩm</h1>
                        <a class="btn btn-success"
                            href="${pageContext.request.contextPath}/admin/products?action=new"><i
                                class="bi bi-plus-circle"></i> Thêm sản phẩm</a>
                    </div>
                    <c:if test="${not empty flashMessage}">
                        <div class="alert ${flashType eq 'success' ? 'alert-success' : 'alert-danger'}">
                            <c:out value="${flashMessage}" />
                        </div>
                    </c:if>
                    <form method="get" action="${pageContext.request.contextPath}/admin/products"
                        class="row g-2 align-items-end mb-3">
                        <div class="col-md-5"><label class="form-label" for="q">Tên sản phẩm</label><input id="q"
                                class="form-control" name="q" maxlength="80" value="<c:out value='${filterQuery}'/>">
                        </div>
                        <div class="col-md-3"><label class="form-label" for="cat">Bộ môn</label><select id="cat"
                                name="categoryId" class="form-select">
                                <option value="">Tất cả</option>
                                <c:forEach items="${categories}" var="c">
                                    <option value="${c.id}" ${filterCategory eq c.id ? 'selected' : '' }>
                                        <c:out value="${c.name}" />
                                    </option>
                                </c:forEach>
                            </select></div>
                        <div class="col-md-2"><label class="form-label" for="active">Hiển thị</label><select id="active"
                                name="active" class="form-select">
                                <option value="">Tất cả</option>
                                <option value="1" ${filterActive eq '1' ? 'selected' : '' }>Đang bán</option>
                                <option value="0" ${filterActive eq '0' ? 'selected' : '' }>Đã ẩn</option>
                            </select></div>
                        <div class="col-md-2"><button class="btn btn-primary" type="submit">Lọc</button> <a
                                class="btn btn-outline-secondary"
                                href="${pageContext.request.contextPath}/admin/products">Xóa lọc</a></div>
                    </form>
                    <p class="small text-secondary">Ẩn sản phẩm sẽ không hiển thị tại trang khách; lịch sử đơn hàng vẫn
                        được giữ.</p>
                    <div class="table-responsive">
                        <table class="table table-hover align-middle">
                            <thead>
                                <tr>
                                    <th>Ảnh</th>
                                    <th>Sản phẩm</th>
                                    <th>Danh mục</th>
                                    <th>Thương hiệu</th>
                                    <th>Giá</th>
                                    <th>Nhãn</th>
                                    <th>Hiển thị</th>
                                    <th>Tồn kho</th>
                                    <th>Thao tác</th>
                                </tr>
                            </thead>
                            <tbody>
                                <c:forEach items="${products}" var="p">
                                    <tr>
                                        <td><img width="58" height="58" class="object-fit-contain rounded border"
                                                src="${pageContext.request.contextPath}/<c:out value='${p.image}'/>"
                                                alt="<c:out value='${p.name}'/>" loading="lazy"></td>
                                        <td><strong>
                                                <c:out value="${p.name}" />
                                            </strong></td>
                                        <td>
                                            <c:out value="${p.categoryName}" />
                                            <div class="small text-secondary">
                                                <c:out value="${p.typeName}" />
                                            </div>
                                        </td>
                                        <td>
                                            <c:out value="${p.brandName}" />
                                        </td>
                                        <td class="hd-admin-price">
                                            <fmt:formatNumber value="${p.price}" pattern="#,##0" />₫<c:if
                                                test="${p.oldPrice ne null}">
                                                <div class="text-decoration-line-through text-secondary small">
                                                    <fmt:formatNumber value="${p.oldPrice}" pattern="#,##0" />₫
                                                </div>
                                            </c:if>
                                        </td>
                                        <td>
                                            <c:out value="${p.status}" />
                                        </td>
                                        <td><span
                                                class="badge ${p.active ? 'text-bg-success' : 'text-bg-secondary'}">${p.active
                                                ? 'Đang bán' : 'Đã ẩn'}</span></td>
                                        <td>
                                            <c:out value="${p.totalStock}" />
                                        </td>
                                        <td>
                                            <div class="d-flex flex-wrap gap-1"><a
                                                    class="btn btn-sm btn-outline-primary"
                                                    href="${pageContext.request.contextPath}/admin/products?id=${p.id}">Sửa</a>
                                                <a class="btn btn-sm btn-outline-secondary"
                                                    href="${pageContext.request.contextPath}/admin/variants?productId=${p.id}">Biến
                                                    thể</a>
                                                <form method="post"
                                                    action="${pageContext.request.contextPath}/admin/products"
                                                    onsubmit="return confirm('Bạn có chắc muốn thay đổi trạng thái hiển thị?')">
                                                    <input type="hidden" name="_csrf"
                                                        value="<c:out value='${sessionScope.csrfToken}'/>"><input
                                                        type="hidden" name="action" value="toggle"><input type="hidden"
                                                        name="id" value="${p.id}">
                                                    <button type="submit"
                                                        class="btn btn-sm ${p.active ? 'btn-outline-danger' : 'btn-outline-success'}">${p.active
                                                        ? 'Ẩn' : 'Hiện'}</button>
                                                </form>
                                            </div>
                                        </td>
                                    </tr>
                                </c:forEach>
                                <c:if test="${empty products}">
                                    <tr>
                                        <td colspan="9" class="text-center text-secondary py-4">Không có sản phẩm phù
                                            hợp.</td>
                                    </tr>
                                </c:if>
                            </tbody>
                        </table>
                    </div>
                    <c:if test="${pagination.totalPages gt 1}">
                        <nav aria-label="Phân trang sản phẩm" class="mt-3">
                            <ul class="pagination flex-wrap justify-content-center">
                                <c:if test="${pagination.hasPrevious}">
                                    <c:url var="productPrevUrl" value="/admin/products">
                                        <c:param name="q" value="${filterQuery}" />
                                        <c:param name="categoryId" value="${filterCategory}" />
                                        <c:param name="active" value="${filterActive}" />
                                        <c:param name="page" value="${pagination.page - 1}" />
                                    </c:url>
                                    <li class="page-item"><a class="page-link" href="${productPrevUrl}">Trước</a></li>
                                </c:if>
                                <c:forEach begin="1" end="${pagination.totalPages}" var="pageNo">
                                    <c:url var="url" value="/admin/products">
                                        <c:param name="q" value="${filterQuery}" />
                                        <c:param name="categoryId" value="${filterCategory}" />
                                        <c:param name="active" value="${filterActive}" />
                                        <c:param name="page" value="${pageNo}" />
                                    </c:url>
                                    <li class="page-item ${pageNo eq pagination.page ? 'active' : ''}"><a
                                            class="page-link" href="${url}" ${pageNo eq pagination.page
                                            ? 'aria-current="page"' : '' }>
                                            <c:out value="${pageNo}" />
                                        </a></li>
                                </c:forEach>
                                <c:if test="${pagination.hasNext}">
                                    <c:url var="productNextUrl" value="/admin/products">
                                        <c:param name="q" value="${filterQuery}" />
                                        <c:param name="categoryId" value="${filterCategory}" />
                                        <c:param name="active" value="${filterActive}" />
                                        <c:param name="page" value="${pagination.page + 1}" />
                                    </c:url>
                                    <li class="page-item"><a class="page-link" href="${productNextUrl}">Sau</a></li>
                                </c:if>
                            </ul>
                        </nav>
                    </c:if>
                    <c:import url="/WEB-INF/inc/admin/admin-footer.jsp" />