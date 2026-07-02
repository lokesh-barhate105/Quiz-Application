<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Daily Challenge"/>
<%@ include file="/WEB-INF/views/common/header.jsp" %>
<%@ include file="/WEB-INF/views/common/navbar.jsp" %>

<div class="container py-5">
    <div class="row justify-content-center">
        <div class="col-md-6 text-center">
            <i class="bi bi-calendar-check-fill display-3 text-primary mb-3"></i>
            <h3 class="fw-bold">Daily Challenge</h3>

            <c:choose>
                <c:when test="${noDaily}">
                    <p class="text-muted mt-3">No daily challenge scheduled for today. Check back tomorrow!</p>
                    <a href="${pageContext.request.contextPath}/quiz/list"
                       class="btn btn-primary mt-3">Browse Quizzes</a>
                </c:when>
                <c:when test="${alreadyDone}">
                    <div class="alert alert-success mt-3">
                        <i class="bi bi-check-circle me-2"></i>
                        You've already completed today's challenge. Great work!
                    </div>
                    <a href="${pageContext.request.contextPath}/analytics"
                       class="btn btn-outline-primary mt-2">View My Stats</a>
                </c:when>
                <c:otherwise>
                    <div class="card border-0 shadow-sm mt-4 text-start">
                        <div class="card-body p-4">
                            <h5 class="fw-bold">${daily.title}</h5>
                            <p class="text-muted">${daily.description}</p>
                            <div class="d-flex gap-3 mb-4">
                                <span class="badge bg-primary">${daily.categoryName}</span>
                                <span class="badge bg-${daily.difficultyBadgeClass}">
                                    ${daily.difficultyLabel}
                                </span>
                                <span class="text-muted small">
                                    <i class="bi bi-clock me-1"></i>${daily.timeLimitSec / 60} min
                                </span>
                            </div>
                            <form method="post"
                                  action="${pageContext.request.contextPath}/quiz/start">
                                <input type="hidden" name="quizId" value="${daily.id}"/>
                                <button type="submit" class="btn btn-primary w-100 fw-semibold">
                                    <i class="bi bi-play-fill me-2"></i>Start Daily Challenge
                                </button>
                            </form>
                        </div>
                    </div>
                </c:otherwise>
            </c:choose>
        </div>
    </div>
</div>

<%@ include file="/WEB-INF/views/common/footer.jsp" %>
