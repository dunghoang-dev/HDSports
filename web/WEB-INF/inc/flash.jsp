<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
    <%@ taglib prefix="c" uri="jakarta.tags.core" %>
        <c:if test="${not empty flashMessage}">
            <div class="container-xl mt-3">
                <div class="alert ${flashType eq 'success' ? 'alert-success' : 'alert-danger'}" role="alert">
                    <c:out value="${flashMessage}" />
                </div>
            </div>
        </c:if>