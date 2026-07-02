<%@ page contentType="text/html;charset=UTF-8" isErrorPage="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Server Error"/>
<%@ include file="/WEB-INF/views/common/header.jsp" %>
<%@ include file="/WEB-INF/views/common/navbar.jsp" %>
<div class="container text-center py-5">
    <i class="bi bi-exclamation-triangle-fill display-1 text-danger"></i>
    <h1 class="display-4 fw-bold mt-3">500</h1>
    <p class="lead text-muted">Something went wrong on our end.</p>
    <c:if test="${not empty pageContext.exception}">
        <p class="text-danger small">${pageContext.exception.message}</p>
    </c:if>
    <a href="${pageContext.request.contextPath}/" class="btn btn-primary mt-3">
        <i class="bi bi-house me-2"></i>Go Home
    </a>
</div>
<%@ include file="/WEB-INF/views/common/footer.jsp" %>
