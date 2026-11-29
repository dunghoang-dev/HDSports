<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
  <%@ taglib prefix="c" uri="jakarta.tags.core" %>
    <c:import url="/WEB-INF/inc/admin/admin-header.jsp" />
    <div class="d-flex hd-admin-layout">
      <c:import url="/WEB-INF/inc/admin/admin-sidebar.jsp" />
      <main class="hd-admin-main" id="main">
        <nav aria-label="breadcrumb">
          <ol class="breadcrumb small">
            <li class="breadcrumb-item"><a href="${pageContext.request.contextPath}/admin">Admin</a></li>
            <li class="breadcrumb-item active">Người dùng</li>
          </ol>
        </nav>
        <h1 class="h3 fw-bold mb-3">Quản lý người dùng</h1>
        <c:if test="${not empty flashMessage}">
          <div class="alert ${flashType eq 'danger' ? 'alert-danger' : 'alert-success'}">
            <c:out value="${flashMessage}" />
          </div>
        </c:if>
        <p class="small text-secondary">Chỉ khóa/mở tài khoản người dùng. Không xóa tài khoản, không đổi vai trò và
          không khóa Admin.</p>
        <form class="row g-2 mb-3 align-items-end" method="get" action="${pageContext.request.contextPath}/admin/users">
          <div class="col-md-6"><label class="form-label">Tìm theo tên, email hoặc SĐT</label><input
              class="form-control" name="q" maxlength="80" value="<c:out value='${filterQuery}'/>" /></div>
          <div class="col-md-3"><label class="form-label">Trạng thái</label><select class="form-select" name="state">
              <option value="">Tất cả</option>
              <option value="active" ${filterState eq 'active' ? 'selected' : '' }>Hoạt động</option>
              <option value="locked" ${filterState eq 'locked' ? 'selected' : '' }>Bị khóa</option>
            </select></div>
          <div class="col-md-3"><button type="submit" class="btn btn-primary">Lọc</button> <a
              class="btn btn-outline-secondary" href="${pageContext.request.contextPath}/admin/users">Xóa lọc</a></div>
        </form>
        <div class="table-responsive">
          <table class="table table-hover align-middle">
            <thead>
              <tr>
                <th>Tên</th>
                <th>Email</th>
                <th>SĐT</th>
                <th>Vai trò</th>
                <th>Số đơn</th>
                <th>Ngày đăng ký</th>
                <th>Trạng thái</th>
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
                    <c:out value="${item.email}" />
                  </td>
                  <td>
                    <c:out value="${item.phone}" />
                  </td>
                  <td>${item.role eq 'admin' ? 'Admin' : 'Khách hàng'}</td>
                  <td>
                    <c:out value="${item.orderCount}" />
                  </td>
                  <td>
                    <c:out value="${item.createdAt}" />
                  </td>
                  <td><span class="badge ${item.active ? 'bg-success' : 'bg-secondary'}">${item.active ? 'Hoạt động' :
                      'Bị khóa'}</span></td>
                  <td>
                    <c:if test="${item.role eq 'user' and item.id ne sessionScope.currentUser.id}">
                      <form method="post" action="${pageContext.request.contextPath}/admin/users"
                        onsubmit="return confirm('Bạn chắc chắn muốn thay đổi trạng thái tài khoản này?')"><input
                          type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>" /><input
                          type="hidden" name="action" value="toggle" /><input type="hidden" name="id"
                          value="${item.id}" /><input type="hidden" name="filterQuery"
                          value="<c:out value='${filterQuery}'/>" /><input type="hidden" name="filterState"
                          value="<c:out value='${filterState}'/>" /><input type="hidden" name="filterPage"
                          value="${pagination.page}" /><button type="submit"
                          class="btn btn-sm ${item.active ? 'btn-outline-danger' : 'btn-outline-success'}">${item.active
                          ? 'Khóa' : 'Mở khóa'}</button></form>
                    </c:if>
                  </td>
                </tr>
              </c:forEach>
              <c:if test="${empty items}">
                <tr>
                  <td colspan="8" class="text-center text-secondary py-4">Không có người dùng phù hợp</td>
                </tr>
              </c:if>
            </tbody>
          </table>
        </div>
        <%-- SỬA: Hiển thị số trang ngay cả khi tổng cộng chỉ có 1 trang. --%>
          <nav aria-label="Phân trang người dùng">
            <ul class="pagination justify-content-center flex-wrap">
              <c:choose>
                <c:when test="${pagination.hasPrevious}">
                  <c:url var="prevUrl" value="/admin/users">
                    <c:param name="q" value="${filterQuery}" />
                    <c:param name="state" value="${filterState}" />
                    <c:param name="page" value="${pagination.page - 1}" />
                  </c:url>
                  <li class="page-item"><a class="page-link" href="${prevUrl}">Trước</a></li>
                </c:when>
                <c:otherwise>
                  <li class="page-item disabled"><span class="page-link" aria-disabled="true">Trước</span></li>
                </c:otherwise>
              </c:choose>
              <c:forEach begin="1" end="${pagination.totalPages}" var="n">
                <c:url var="pageUrl" value="/admin/users">
                  <c:param name="q" value="${filterQuery}" />
                  <c:param name="state" value="${filterState}" />
                  <c:param name="page" value="${n}" />
                </c:url>
                <li class="page-item ${pagination.page eq n ? 'active' : ''}"><a class="page-link" href="${pageUrl}">
                    <c:out value="${n}" />
                  </a></li>
              </c:forEach>
              <c:choose>
                <c:when test="${pagination.hasNext}">
                  <c:url var="nextUrl" value="/admin/users">
                    <c:param name="q" value="${filterQuery}" />
                    <c:param name="state" value="${filterState}" />
                    <c:param name="page" value="${pagination.page + 1}" />
                  </c:url>
                  <li class="page-item"><a class="page-link" href="${nextUrl}">Sau</a></li>
                </c:when>
                <c:otherwise>
                  <li class="page-item disabled"><span class="page-link" aria-disabled="true">Sau</span></li>
                </c:otherwise>
              </c:choose>
            </ul>
          </nav>
          <p class="small text-secondary">Tổng cộng
            <c:out value="${pagination.totalRows}" /> tài khoản · Trang
            <c:out value="${pagination.page}" />/
            <c:out value="${pagination.totalPages}" />
          </p>
          <c:import url="/WEB-INF/inc/admin/admin-footer.jsp" />