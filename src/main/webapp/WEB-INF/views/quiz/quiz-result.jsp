<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Quiz Result"/>
<%@ include file="/WEB-INF/views/common/header.jsp" %>
<%@ include file="/WEB-INF/views/common/navbar.jsp" %>

<div class="container py-4">
    <div class="row justify-content-center">
        <div class="col-md-7">

            <!-- Score Card -->
            <div class="card border-0 shadow text-center p-4 mb-4">
                <div class="mb-3">
                    <c:choose>
                        <c:when test="${attempt.percentage >= 90}">
                            <i class="bi bi-trophy-fill display-3 text-warning"></i>
                        </c:when>
                        <c:when test="${attempt.percentage >= 60}">
                            <i class="bi bi-patch-check-fill display-3 text-success"></i>
                        </c:when>
                        <c:otherwise>
                            <i class="bi bi-emoji-frown display-3 text-danger"></i>
                        </c:otherwise>
                    </c:choose>
                </div>

                <h3 class="fw-bold">${attempt.quizTitle}</h3>

                <!-- Circular score display -->
                <div class="my-4">
                    <div class="display-4 fw-bold
                        ${attempt.percentage >= 60 ? 'text-success' : 'text-danger'}">
                        ${attempt.percentage}%
                    </div>
                    <div class="text-muted">
                        ${attempt.score} / ${attempt.totalQ} correct
                    </div>
                </div>

                <!-- Grade badge -->
                <div class="mb-3">
                    <span class="badge fs-5 px-4 py-2
                        bg-${attempt.grade == 'A' ? 'success' :
                             attempt.grade == 'B' ? 'primary' :
                             attempt.grade == 'C' ? 'warning' :
                             attempt.grade == 'D' ? 'secondary' : 'danger'}">
                        Grade: ${attempt.grade}
                    </span>
                </div>

                <!-- Status -->
                <c:if test="${attempt.status == 'timed_out'}">
                    <div class="alert alert-warning py-2 mb-3">
                        <i class="bi bi-clock me-2"></i>Time ran out — quiz was auto-submitted.
                    </div>
                </c:if>

                <!-- Progress bar -->
                <div class="progress mb-4" style="height:12px">
                    <div class="progress-bar
                        bg-${attempt.percentage >= 60 ? 'success' : 'danger'}"
                         style="width:${attempt.percentage}%">
                    </div>
                </div>

                <!-- Action buttons -->
                <div class="d-flex gap-2 justify-content-center flex-wrap">
                    <a href="${pageContext.request.contextPath}/quiz/review?attemptId=${attempt.id}"
                       class="btn btn-primary">
                        <i class="bi bi-eye me-2"></i>Review Answers
                    </a>
                    <a href="${pageContext.request.contextPath}/quiz/list"
                       class="btn btn-outline-secondary">
                        <i class="bi bi-collection me-2"></i>More Quizzes
                    </a>
                    <a href="${pageContext.request.contextPath}/analytics"
                       class="btn btn-outline-info">
                        <i class="bi bi-bar-chart me-2"></i>My Analytics
                    </a>
                </div>
            </div>

            <!-- Newly earned badges -->
            <c:if test="${not empty badges}">
                <div class="card border-0 shadow-sm p-3">
                    <h6 class="fw-bold mb-3">
                        <i class="bi bi-award text-warning me-2"></i>Your Badges
                    </h6>
                    <div class="d-flex flex-wrap gap-3">
                        <c:forEach var="badge" items="${badges}">
                            <div class="text-center" title="${badge.description}">
                                <div class="bg-warning bg-opacity-10 rounded-circle
                                            d-inline-flex align-items-center justify-content-center"
                                     style="width:52px;height:52px">
                                    <i class="bi ${badge.icon} fs-4 text-warning"></i>
                                </div>
                                <div class="small mt-1">${badge.name}</div>
                            </div>
                        </c:forEach>
                    </div>
                </div>
            </c:if>

        </div>
    </div>
</div>

<%@ include file="/WEB-INF/views/common/footer.jsp" %>
