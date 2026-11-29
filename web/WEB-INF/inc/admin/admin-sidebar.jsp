<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
    <%@ taglib prefix="c" uri="jakarta.tags.core" %>
        <div class="offcanvas-lg offcanvas-start hd-admin-side" tabindex="-1" id="hdAdminMenu"
            aria-labelledby="hdAdminMenuTitle">
            <div class="offcanvas-header d-lg-none">
                <h2 class="h5 mb-0" id="hdAdminMenuTitle">HDSports Admin</h2>
                <button type="button" class="btn-close btn-close-white" data-bs-dismiss="offcanvas"
                    data-bs-target="#hdAdminMenu" aria-label="Đóng"></button>
            </div>
            <nav class="offcanvas-body d-flex flex-column p-3" aria-label="Điều hướng quản trị">
                <a href="${pageContext.request.contextPath}/admin"
                    class="hd-admin-nav-link ${adminPage eq 'dashboard' ? 'active' : ''}"><i class="bi bi-grid"></i>
                    Dashboard</a>
                <%-- A2-A5: các URL bên dưới sẽ hoạt động khi triển khai giai đoạn tương ứng. --%>
                    <a href="${pageContext.request.contextPath}/admin/orders"
                        class="hd-admin-nav-link ${adminPage eq 'orders' ? 'active' : ''}"><i class="bi bi-receipt"></i>
                        Đơn hàng</a>
                    <a href="${pageContext.request.contextPath}/admin/products"
                        class="hd-admin-nav-link ${adminPage eq 'products' ? 'active' : ''}"><i
                            class="bi bi-box-seam"></i> Sản phẩm</a>
                    <a href="${pageContext.request.contextPath}/admin/categories"
                        class="hd-admin-nav-link ${adminPage eq 'categories' ? 'active' : ''}"><i
                            class="bi bi-tags"></i> Bộ môn</a>
                    <a href="${pageContext.request.contextPath}/admin/types"
                        class="hd-admin-nav-link ${adminPage eq 'types' ? 'active' : ''}"><i class="bi bi-list-ul"></i>
                        Loại sản phẩm</a>
                    <a href="${pageContext.request.contextPath}/admin/brands"
                        class="hd-admin-nav-link ${adminPage eq 'brands' ? 'active' : ''}"><i class="bi bi-award"></i>
                        Thương hiệu</a>
                    <a href="${pageContext.request.contextPath}/admin/coupons"
                        class="hd-admin-nav-link ${adminPage eq 'coupons' ? 'active' : ''}"><i
                            class="bi bi-ticket-perforated"></i> Mã giảm giá</a>
                    <a href="${pageContext.request.contextPath}/admin/users"
                        class="hd-admin-nav-link ${adminPage eq 'users' ? 'active' : ''}"><i class="bi bi-people"></i>
                        Người dùng</a>
            </nav>
        </div>