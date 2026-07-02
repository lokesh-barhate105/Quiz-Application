<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="QuizPlatform — Learn. Test. Grow."/>
<%@ include file="/WEB-INF/views/common/header.jsp" %>
<%@ include file="/WEB-INF/views/common/navbar.jsp" %>

<!-- Hero Section -->
<section class="py-5 bg-primary text-white text-center">
    <div class="container py-4">
        <h1 class="display-5 fw-bold mb-3">
            <i class="bi bi-patch-question-fill me-3"></i>QuizPlatform
        </h1>
        <p class="lead mb-4 opacity-75">
            Test your knowledge, track your progress, and compete with others.
        </p>
        <c:choose>
            <c:when test="${not empty sessionScope.userId}">
                <a href="${pageContext.request.contextPath}/quiz/list"
                   class="btn btn-light btn-lg fw-semibold me-2">
                    <i class="bi bi-play-fill me-2"></i>Browse Quizzes
                </a>
                <a href="${pageContext.request.contextPath}/quiz/daily"
                   class="btn btn-outline-light btn-lg">
                    <i class="bi bi-calendar-check me-2"></i>Daily Challenge
                </a>
            </c:when>
            <c:otherwise>
                <a href="${pageContext.request.contextPath}/register"
                   class="btn btn-light btn-lg fw-semibold me-2">
                    <i class="bi bi-person-plus me-2"></i>Get Started Free
                </a>
                <a href="${pageContext.request.contextPath}/login"
                   class="btn btn-outline-light btn-lg">Login</a>
            </c:otherwise>
        </c:choose>
    </div>
</section>

<!-- Features Section -->
<section class="py-5">
    <div class="container">
        <div class="row g-4 text-center">
            <div class="col-md-4">
                <div class="card border-0 shadow-sm h-100 p-4">
                    <i class="bi bi-lightning-charge-fill fs-1 text-warning mb-3"></i>
                    <h5 class="fw-bold">Timed Quizzes</h5>
                    <p class="text-muted small">
                        Race against the clock with live countdowns and auto-submit.
                    </p>
                </div>
            </div>
            <div class="col-md-4">
                <div class="card border-0 shadow-sm h-100 p-4">
                    <i class="bi bi-bar-chart-line-fill fs-1 text-primary mb-3"></i>
                    <h5 class="fw-bold">Analytics Dashboard</h5>
                    <p class="text-muted small">
                        Track score trends, topic strengths, and climb the leaderboard.
                    </p>
                </div>
            </div>
            <div class="col-md-4">
                <div class="card border-0 shadow-sm h-100 p-4">
                    <i class="bi bi-trophy-fill fs-1 text-success mb-3"></i>
                    <h5 class="fw-bold">Badges & Achievements</h5>
                    <p class="text-muted small">
                        Earn badges for streaks, perfect scores, and daily challenges.
                    </p>
                </div>
            </div>
        </div>
    </div>
</section>

<%@ include file="/WEB-INF/views/common/footer.jsp" %>
