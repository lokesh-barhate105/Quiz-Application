<%@ page contentType="text/html;charset=UTF-8" isErrorPage="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Page Not Found"/>
<%@ include file="/WEB-INF/views/common/header.jsp" %>
<%@ include file="/WEB-INF/views/common/navbar.jsp" %>
<div class="container text-center py-5">
    <i class="bi bi-emoji-dizzy display-1 text-muted"></i>
    <h1 class="display-4 fw-bold mt-3">404</h1>
    <p class="lead text-muted">Oops! That page doesn't exist.</p>
    <a href="${pageContext.request.contextPath}/" class="btn btn-primary mt-3">
        <i class="bi bi-house me-2"></i>Go Home
    </a>
</div>
<%@ include file="/WEB-INF/views/common/footer.jsp" %>
