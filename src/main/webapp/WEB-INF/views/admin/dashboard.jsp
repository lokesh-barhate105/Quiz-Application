<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Admin Dashboard"/>
<%@ include file="/WEB-INF/views/common/header.jsp" %>
<%@ include file="/WEB-INF/views/common/navbar.jsp" %>

<div class="container-fluid py-4 px-4">

    <!-- Flash messages -->
    <c:if test="${not empty sessionScope.flashSuccess}">
        <div class="alert alert-success alert-dismissible fade show">
            <i class="bi bi-check-circle me-2"></i>${sessionScope.flashSuccess}
            <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
        </div>
        <c:remove var="flashSuccess" scope="session"/>
    </c:if>

    <h4 class="fw-bold mb-4">
        <i class="bi bi-shield-lock me-2 text-primary"></i>Admin Dashboard
    </h4>

    <!-- Stat cards -->
    <div class="row g-3 mb-4">
        <div class="col-6 col-md-3">
            <div class="card border-0 shadow-sm text-center p-3">
                <i class="bi bi-people-fill fs-2 text-primary mb-2"></i>
                <div class="fw-bold fs-4">${totalUsers}</div>
                <div class="text-muted small">Total Users</div>
            </div>
        </div>
        <div class="col-6 col-md-3">
            <div class="card border-0 shadow-sm text-center p-3">
                <i class="bi bi-collection-fill fs-2 text-success mb-2"></i>
                <div class="fw-bold fs-4">${totalQuizzes}</div>
                <div class="text-muted small">Quizzes</div>
            </div>
        </div>
        <div class="col-6 col-md-3">
            <div class="card border-0 shadow-sm text-center p-3">
                <i class="bi bi-question-circle-fill fs-2 text-warning mb-2"></i>
                <div class="fw-bold fs-4">${totalQuestions}</div>
                <div class="text-muted small">Questions</div>
            </div>
        </div>
        <div class="col-6 col-md-3">
            <div class="card border-0 shadow-sm text-center p-3">
                <i class="bi bi-clipboard-check-fill fs-2 text-info mb-2"></i>
                <div class="fw-bold fs-4">${totalAttempts}</div>
                <div class="text-muted small">Attempts</div>
            </div>
        </div>
    </div>

    <!-- Quick actions -->
    <div class="row g-3 mb-4">
        <div class="col-12">
            <div class="card border-0 shadow-sm">
                <div class="card-body d-flex flex-wrap gap-2">
                    <a href="${pageContext.request.contextPath}/admin/quizzes?action=new"
                       class="btn btn-primary btn-sm">
                        <i class="bi bi-plus-circle me-1"></i>New Quiz
                    </a>
                    <a href="${pageContext.request.contextPath}/admin/questions?action=new"
                       class="btn btn-success btn-sm">
                        <i class="bi bi-plus-circle me-1"></i>New Question
                    </a>
                    <a href="${pageContext.request.contextPath}/admin/questions"
                       class="btn btn-outline-secondary btn-sm">
                        <i class="bi bi-list-ul me-1"></i>All Questions
                    </a>
                    <a href="${pageContext.request.contextPath}/admin/attempts"
                       class="btn btn-outline-info btn-sm">
                        <i class="bi bi-clipboard me-1"></i>All Attempts
                    </a>
                    <c:if test="${flaggedCount > 0}">
                        <a href="${pageContext.request.contextPath}/admin/flags"
                           class="btn btn-warning btn-sm">
                            <i class="bi bi-flag me-1"></i>Flagged
                            <span class="badge bg-danger ms-1">${flaggedCount}</span>
                        </a>
                    </c:if>
                    <!-- Export CSV -->
                    <form method="post" action="${pageContext.request.contextPath}/admin/csv"
                          class="d-inline">
                        <input type="hidden" name="action" value="export"/>
                        <button type="submit" class="btn btn-outline-dark btn-sm">
                            <i class="bi bi-download me-1"></i>Export Results CSV
                        </button>
                    </form>
                    <!-- Schedule daily quiz -->
                    <form method="post"
                          action="${pageContext.request.contextPath}/admin/schedule-daily"
                          class="d-inline">
                        <button type="submit" class="btn btn-outline-warning btn-sm">
                            <i class="bi bi-calendar-plus me-1"></i>Schedule Daily Quiz
                        </button>
                    </form>
                </div>
            </div>
        </div>
    </div>

    <div class="row g-4">
        <!-- Recent Attempts -->
        <div class="col-md-8">
            <div class="card border-0 shadow-sm">
                <div class="card-header bg-transparent fw-semibold">
                    <i class="bi bi-clock-history me-2 text-primary"></i>Recent Attempts
                </div>
                <div class="card-body p-0">
                    <div class="table-responsive">
                        <table class="table table-hover mb-0 align-middle small">
                            <thead class="table-light">
                                <tr>
                                    <th>User</th><th>Quiz</th>
                                    <th>Score</th><th>Grade</th><th>Date</th>
                                </tr>
                            </thead>
                            <tbody>
                                <c:forEach var="a" items="${recentAttempts}">
                                    <tr>
                                        <td>${a.userName}</td>
                                        <td>${a.quizTitle}</td>
                                        <td>${a.score}/${a.totalQ}
                                            <span class="text-muted">(${a.percentage}%)</span>
                                        </td>
                                        <td>
                                            <span class="badge bg-${a.grade=='A'?'success':
                                                                     a.grade=='B'?'primary':
                                                                     a.grade=='C'?'warning':'danger'}">
                                                ${a.grade}
                                            </span>
                                        </td>
                                        <td class="text-muted">
                                                ${a.submittedAtFormatted}
                                        </td>
                                    </tr>
                                </c:forEach>
                            </tbody>
                        </table>
                    </div>
                </div>
            </div>
        </div>

        <!-- User list -->
        <div class="col-md-4">
            <div class="card border-0 shadow-sm">
                <div class="card-header bg-transparent fw-semibold">
                    <i class="bi bi-people me-2 text-primary"></i>Users
                </div>
                <div class="card-body p-0">
                    <ul class="list-group list-group-flush">
                        <c:forEach var="u" items="${users}" end="9">
                            <li class="list-group-item d-flex justify-content-between
                                       align-items-center py-2">
                                <div>
                                    <div class="fw-semibold small">${u.name}</div>
                                    <div class="text-muted" style="font-size:.75rem">
                                        ${u.email}
                                    </div>
                                </div>
                                <span class="badge bg-primary text-capitalize">
                                    ${u.role}
                                </span>
                            </li>
                        </c:forEach>
                    </ul>
                </div>
            </div>
        </div>
    </div>
</div>

<%@ include file="/WEB-INF/views/common/footer.jsp" %>
