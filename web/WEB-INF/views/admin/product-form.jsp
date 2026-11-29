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
                            <li class="breadcrumb-item"><a href="${pageContext.request.contextPath}/admin/products">Sản
                                    phẩm</a></li>
                            <li class="breadcrumb-item active">
                                <c:out value="${adminTitle}" />
                            </li>
                        </ol>
                    </nav>
                    <h1 class="h3 fw-bold mb-3">
                        <c:out value="${adminTitle}" />
                    </h1>
                    <c:if test="${not empty flashMessage}">
                        <div class="alert ${flashType eq 'success' ? 'alert-success' : 'alert-danger'}">
                            <c:out value="${flashMessage}" />
                        </div>
                    </c:if>
                    <form method="post" enctype="multipart/form-data"
                        action="${pageContext.request.contextPath}/admin/products" class="card card-body"
                        id="productForm">
                        <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>"><input
                            type="hidden" name="action" value="save"><input type="hidden" name="id"
                            value="${product.id}">
                        <div class="row g-3">
                            <div class="col-12"><label class="form-label" for="name">Tên sản phẩm *</label><input
                                    id="name" class="form-control" required name="name" maxlength="220"
                                    value="<c:out value='${product.name}'/>"></div>
                            <div class="col-lg-4"><label class="form-label" for="categoryId">Bộ môn *</label><select
                                    id="categoryId" class="form-select" name="categoryId" required>
                                    <option value="">-- Chọn bộ môn --</option>
                                    <c:forEach items="${categories}" var="c">
                                        <option value="${c.id}" ${product.idCategory eq c.id ? 'selected' : '' }>
                                            <c:out value="${c.name}" />
                                        </option>
                                    </c:forEach>
                                </select></div>
                            <div class="col-lg-4"><label class="form-label" for="typeId">Loại sản phẩm *</label><select
                                    id="typeId" class="form-select" name="typeId" required>
                                    <option value="">-- Chọn loại --</option>
                                    <c:forEach items="${categories}" var="c">
                                        <c:forEach items="${c.types}" var="t">
                                            <option data-category="${c.id}" value="${t.id}" ${product.idType eq t.id
                                                ? 'selected' : '' }>
                                                <c:out value="${t.name}" />
                                            </option>
                                        </c:forEach>
                                    </c:forEach>
                                </select></div>
                            <div class="col-lg-4"><label class="form-label" for="brandId">Thương hiệu *</label><select
                                    id="brandId" name="brandId" class="form-select" required>
                                    <option value="">-- Chọn thương hiệu --</option>
                                    <c:forEach items="${brands}" var="b">
                                        <option value="${b.id}" ${product.idBrand eq b.id ? 'selected' : '' }>
                                            <c:out value="${b.name}" />
                                        </option>
                                    </c:forEach>
                                </select></div>
                            <div class="col-md-6"><label class="form-label" for="price">Giá bán (VNĐ) *</label><input
                                    class="form-control" id="price" type="number" name="price" min="0" max="999999999"
                                    step="1" required value="${product.price}"></div>
                            <div class="col-md-6"><label class="form-label" for="oldPrice">Giá cũ (để trống nếu không
                                    có)</label><input class="form-control" id="oldPrice" type="number" name="oldPrice"
                                    min="0" max="999999999" step="1" value="<c:out value='${product.oldPrice}'/>"></div>
                            <div class="col-md-6"><label class="form-label" for="gender">Giới tính *</label><select
                                    name="gender" id="gender" class="form-select">
                                    <option value="unisex" ${product.gender eq 'unisex' ? 'selected' : '' }>Unisex
                                    </option>
                                    <option value="male" ${product.gender eq 'male' ? 'selected' : '' }>Nam</option>
                                    <option value="female" ${product.gender eq 'female' ? 'selected' : '' }>Nữ</option>
                                </select></div>
                            <div class="col-md-6"><label class="form-label" for="status">Nhãn *</label><select
                                    name="status" id="status" class="form-select">
                                    <option value="normal" ${product.status eq 'normal' ? 'selected' : '' }>Bình thường
                                    </option>
                                    <option value="new" ${product.status eq 'new' ? 'selected' : '' }>Mới</option>
                                    <option value="hot" ${product.status eq 'hot' ? 'selected' : '' }>Hot</option>
                                </select></div>
                            <div class="col-12"><label class="form-label" for="description">Mô tả</label><textarea
                                    class="form-control" name="description" id="description"
                                    rows="4"><c:out value="${product.description}"/></textarea></div>
                            <div class="col-12"><label class="form-label" for="productImage">Ảnh sản phẩm (JPG, JPEG,
                                    PNG, WebP; tối đa 3 MB)</label><input class="form-control" type="file"
                                    id="productImage" name="productImage"
                                    accept=".jpg,.jpeg,.png,.webp,image/jpeg,image/png,image/webp">
                                <p class="form-text">Khi sửa và không chọn ảnh mới, hệ thống giữ ảnh cũ. Khi thêm mà
                                    không chọn ảnh, hệ thống dùng ảnh mặc định.</p>
                                <img id="imagePreview"
                                    src="${pageContext.request.contextPath}/<c:out value='${product.image}'/>"
                                    alt="Xem trước"
                                    style="${empty product.image ? 'display:none;' : ''}max-width:220px;max-height:220px;object-fit:contain"
                                    class="border rounded p-2 mt-2">
                            </div>
                            <c:if test="${product.id gt 0}">
                                <div class="col-12"><label class="form-label">Hiển thị</label><select name="active"
                                        class="form-select">
                                        <option value="1" ${product.active ? 'selected' : '' }>Đang bán</option>
                                        <option value="0" ${not product.active ? 'selected' : '' }>Đã ẩn</option>
                                    </select></div>
                            </c:if>
                        </div>
                        <div class="d-flex flex-wrap gap-2 mt-4"><button class="btn btn-success" type="submit">Lưu sản
                                phẩm</button><a class="btn btn-outline-secondary"
                                href="${pageContext.request.contextPath}/admin/products">Quay lại</a>
                            <c:if test="${product.id gt 0}"><a class="btn btn-outline-primary"
                                    href="${pageContext.request.contextPath}/admin/variants?productId=${product.id}">Quản
                                    lý biến thể</a></c:if>
                        </div>
                    </form>
                    <script src="${pageContext.request.contextPath}/assets/js/hdsports-admin-products.js"
                        defer></script>
                    <c:import url="/WEB-INF/inc/admin/admin-footer.jsp" />