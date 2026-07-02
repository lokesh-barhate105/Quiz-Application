<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Login"/>
<%@ include file="/WEB-INF/views/common/header.jsp" %>
<%@ include file="/WEB-INF/views/common/navbar.jsp" %>

<div class="container py-5">
    <div class="row justify-content-center">
        <div class="col-md-5">
            <div class="card shadow-sm border-0">
                <div class="card-body p-4">
                    <h4 class="card-title fw-bold mb-1">
                        <i class="bi bi-box-arrow-in-right me-2 text-primary"></i>Login
                    </h4>
                    <p class="text-muted small mb-4">Welcome back! Enter your credentials.</p>

                    <!-- Session expired message -->
                    <c:if test="${sessionScope.sessionExpired}">
                        <div class="alert alert-warning py-2">
                            <i class="bi bi-clock me-2"></i>Your session expired. Please log in again.
                        </div>
                        <c:remove var="sessionExpired" scope="session"/>
                    </c:if>

                    <!-- Logout success message -->
                    <c:if test="${param.logout == 'true'}">
                        <div class="alert alert-success py-2">
                            <i class="bi bi-check-circle me-2"></i>You have been logged out.
                        </div>
                    </c:if>

                    <!-- Error message -->
                    <c:if test="${not empty error}">
                        <div class="alert alert-danger py-2">
                            <i class="bi bi-exclamation-circle me-2"></i>${error}
                        </div>
                    </c:if>

                    <form method="post" action="${pageContext.request.contextPath}/login" novalidate>
                        <div class="mb-3">
                            <label class="form-label fw-semibold">Email</label>
                            <input type="email" name="email" class="form-control"
                                   value="${email}" placeholder="you@example.com" required autofocus/>
                        </div>
                        <div class="mb-4">
                            <label class="form-label fw-semibold">Password</label>
                            <div class="input-group">
                                <input type="password" name="password" id="loginPassword"
                                       class="form-control" placeholder="••••••" required/>
                                <button type="button" class="btn btn-outline-secondary"
                                        onclick="togglePassword('loginPassword', this)">
                                    <i class="bi bi-eye"></i>
                                </button>
                            </div>
                        </div>
                        <div class="d-grid">
                            <button type="submit" class="btn btn-primary fw-semibold">
                                <i class="bi bi-box-arrow-in-right me-2"></i>Login
                            </button>
                        </div>
                    </form>

                    <hr class="my-3"/>
                    <p class="text-center text-muted small mb-0">
                        Don't have an account?
                        <a href="${pageContext.request.contextPath}/register" class="fw-semibold">Register</a>
                    </p>
                </div>
            </div>
        </div>
    </div>
</div>

<script>
function togglePassword(id, btn) {
    const input = document.getElementById(id);
    const icon  = btn.querySelector('i');
    if (input.type === 'password') {
        input.type = 'text';
        icon.className = 'bi bi-eye-slash';
    } else {
        input.type = 'password';
        icon.className = 'bi bi-eye';
    }
}
</script>

<%@ include file="/WEB-INF/views/common/footer.jsp" %>
