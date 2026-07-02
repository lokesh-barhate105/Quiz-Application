<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<nav class="navbar navbar-expand-lg navbar-dark bg-primary shadow-sm">
    <div class="container">
        <a class="navbar-brand fw-bold" href="${pageContext.request.contextPath}/">
            <i class="bi bi-patch-question-fill me-2"></i>QuizPlatform
        </a>
        <button class="navbar-toggler" type="button" data-bs-toggle="collapse" data-bs-target="#navMenu">
            <span class="navbar-toggler-icon"></span>
        </button>

        <div class="collapse navbar-collapse" id="navMenu">
            <ul class="navbar-nav me-auto mb-2 mb-lg-0">
                <c:if test="${not empty sessionScope.userId}">
                    <li class="nav-item">
                        <a class="nav-link" href="${pageContext.request.contextPath}/quiz/list">
                            <i class="bi bi-collection me-1"></i>Quizzes
                        </a>
                    </li>
                    <li class="nav-item">
                        <a class="nav-link" href="${pageContext.request.contextPath}/quiz/daily">
                            <i class="bi bi-calendar-check me-1"></i>Daily Challenge
                        </a>
                    </li>
                    <li class="nav-item">
                        <a class="nav-link" href="${pageContext.request.contextPath}/analytics">
                            <i class="bi bi-bar-chart-line me-1"></i>Analytics
                        </a>
                    </li>
                    <c:if test="${sessionScope.userRole == 'admin' || sessionScope.userRole == 'teacher'}">
                        <li class="nav-item">
                            <a class="nav-link" href="${pageContext.request.contextPath}/teacher/dashboard">
                                <i class="bi bi-pencil-square me-1"></i>Manage
                            </a>
                        </li>
                    </c:if>
                    <c:if test="${sessionScope.userRole == 'admin'}">
                        <li class="nav-item">
                            <a class="nav-link" href="${pageContext.request.contextPath}/admin/dashboard">
                                <i class="bi bi-shield-lock me-1"></i>Admin
                            </a>
                        </li>
                    </c:if>
                </c:if>
            </ul>

            <ul class="navbar-nav ms-auto align-items-center gap-2">
                <!-- Dark/Light toggle -->
                <li class="nav-item">
                    <button id="themeToggle" class="btn btn-sm btn-outline-light" title="Toggle theme">
                        <i class="bi bi-moon-stars-fill"></i>
                    </button>
                </li>

                <c:choose>
                    <c:when test="${not empty sessionScope.userId}">
                        <li class="nav-item dropdown">
                            <a class="nav-link dropdown-toggle d-flex align-items-center gap-2"
                               href="#" data-bs-toggle="dropdown">
                                <i class="bi bi-person-circle fs-5"></i>
                                <span>${sessionScope.userName}</span>
                                <span class="badge bg-warning text-dark text-capitalize">
                                    ${sessionScope.userRole}
                                </span>
                            </a>
                            <ul class="dropdown-menu dropdown-menu-end">
                                <li>
                                    <a class="dropdown-item" href="${pageContext.request.contextPath}/profile">
                                        <i class="bi bi-person me-2"></i>Profile
                                    </a>
                                </li>
                                <li><hr class="dropdown-divider"/></li>
                                <li>
                                    <a class="dropdown-item text-danger"
                                       href="${pageContext.request.contextPath}/logout">
                                        <i class="bi bi-box-arrow-right me-2"></i>Logout
                                    </a>
                                </li>
                            </ul>
                        </li>
                    </c:when>
                    <c:otherwise>
                        <li class="nav-item">
                            <a class="btn btn-outline-light btn-sm"
                               href="${pageContext.request.contextPath}/login">Login</a>
                        </li>
                        <li class="nav-item">
                            <a class="btn btn-light btn-sm text-primary fw-semibold"
                               href="${pageContext.request.contextPath}/register">Register</a>
                        </li>
                    </c:otherwise>
                </c:choose>
            </ul>
        </div>
    </div>
</nav>
