<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Register"/>
<%@ include file="/WEB-INF/views/common/header.jsp" %>
<%@ include file="/WEB-INF/views/common/navbar.jsp" %>

<div class="container py-5">
    <div class="row justify-content-center">
        <div class="col-md-5">
            <div class="card shadow-sm border-0">
                <div class="card-body p-4">
                    <h4 class="card-title fw-bold mb-1">
                        <i class="bi bi-person-plus me-2 text-primary"></i>Create Account
                    </h4>
                    <p class="text-muted small mb-4">Join QuizPlatform and start learning.</p>

                    <c:if test="${not empty error}">
                        <div class="alert alert-danger py-2">
                            <i class="bi bi-exclamation-circle me-2"></i>${error}
                        </div>
                    </c:if>

                    <form method="post" action="${pageContext.request.contextPath}/register" novalidate>
                        <div class="mb-3">
                            <label class="form-label fw-semibold">Full Name</label>
                            <input type="text" name="name" class="form-control"
                                   value="${name}" placeholder="John Doe" required autofocus/>
                        </div>
                        <div class="mb-3">
                            <label class="form-label fw-semibold">Email</label>
                            <input type="email" name="email" class="form-control"
                                   value="${email}" placeholder="you@example.com" required/>
                        </div>
                        <div class="mb-3">
                            <label class="form-label fw-semibold">Password</label>
                            <div class="input-group">
                                <input type="password" name="password" id="regPassword"
                                       class="form-control" placeholder="Min. 6 characters" required/>
                                <button type="button" class="btn btn-outline-secondary"
                                        onclick="togglePassword('regPassword', this)">
                                    <i class="bi bi-eye"></i>
                                </button>
                            </div>
                        </div>
                        <div class="mb-4">
                            <label class="form-label fw-semibold">Confirm Password</label>
                            <input type="password" name="confirm" id="confirmPassword"
                                   class="form-control" placeholder="Repeat password" required/>
                            <div id="matchMsg" class="form-text"></div>
                        </div>
                        <div class="d-grid">
                            <button type="submit" class="btn btn-primary fw-semibold">
                                <i class="bi bi-person-check me-2"></i>Register
                            </button>
                        </div>
                    </form>

                    <hr class="my-3"/>
                    <p class="text-center text-muted small mb-0">
                        Already have an account?
                        <a href="${pageContext.request.contextPath}/login" class="fw-semibold">Login</a>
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
    input.type  = input.type === 'password' ? 'text' : 'password';
    icon.className = input.type === 'password' ? 'bi bi-eye' : 'bi bi-eye-slash';
}

// Live password match feedback
document.getElementById('confirmPassword').addEventListener('input', function () {
    const pass    = document.getElementById('regPassword').value;
    const msg     = document.getElementById('matchMsg');
    if (this.value === '') { msg.textContent = ''; return; }
    if (this.value === pass) {
        msg.textContent = '✓ Passwords match';
        msg.className   = 'form-text text-success';
    } else {
        msg.textContent = '✗ Passwords do not match';
        msg.className   = 'form-text text-danger';
    }
});
</script>

<%@ include file="/WEB-INF/views/common/footer.jsp" %>
