<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Teacher Dashboard"/>
<%@ include file="/WEB-INF/views/common/header.jsp" %>
<%@ include file="/WEB-INF/views/common/navbar.jsp" %>

<div class="container py-4">

    <c:if test="${not empty sessionScope.flashSuccess}">
        <div class="alert alert-success alert-dismissible fade show">
            <i class="bi bi-check-circle me-2"></i>${sessionScope.flashSuccess}
            <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
        </div>
        <c:remove var="flashSuccess" scope="session"/>
    </c:if>

    <div class="d-flex justify-content-between align-items-center mb-4">
        <h4 class="fw-bold mb-0">
            <i class="bi bi-pencil-square me-2 text-primary"></i>Teacher Dashboard
        </h4>
        <div class="d-flex gap-2">
            <a href="${pageContext.request.contextPath}/admin/quizzes?action=new"
               class="btn btn-primary btn-sm">
                <i class="bi bi-plus-circle me-1"></i>New Quiz
            </a>
            <a href="${pageContext.request.contextPath}/admin/questions?action=new"
               class="btn btn-success btn-sm">
                <i class="bi bi-plus-circle me-1"></i>New Question
            </a>
        </div>
    </div>

    <!-- My Quizzes -->
    <div class="card border-0 shadow-sm mb-4">
        <div class="card-header bg-transparent fw-semibold">
            <i class="bi bi-collection me-2 text-primary"></i>My Quizzes
        </div>
        <div class="card-body p-0">
            <c:choose>
                <c:when test="${empty myQuizzes}">
                    <p class="text-muted small p-3 mb-0">
                        No quizzes yet.
                        <a href="${pageContext.request.contextPath}/admin/quizzes?action=new">
                            Create one now.
                        </a>
                    </p>
                </c:when>
                <c:otherwise>
                    <div class="table-responsive">
                        <table class="table table-hover mb-0 align-middle small">
                            <thead class="table-light">
                                <tr>
                                    <th>Title</th><th>Category</th>
                                    <th>Difficulty</th><th>Active</th><th>Actions</th>
                                </tr>
                            </thead>
                            <tbody>
                                <c:forEach var="q" items="${myQuizzes}">
                                    <tr>
                                        <td class="fw-semibold">${q.title}</td>
                                        <td>${q.categoryName}</td>
                                        <td>
                                            <span class="badge bg-${q.difficultyBadgeClass}">
                                                ${q.difficultyLabel}
                                            </span>
                                        </td>
                                        <td>
                                            <span class="badge ${q.active?'bg-success':'bg-secondary'}">
                                                ${q.active?'Yes':'No'}
                                            </span>
                                        </td>
                                        <td>
                                            <a href="${pageContext.request.contextPath}/admin/quizzes?action=edit&id=${q.id}"
                                               class="btn btn-sm btn-outline-primary">
                                                <i class="bi bi-pencil"></i>
                                            </a>
                                        </td>
                                    </tr>
                                </c:forEach>
                            </tbody>
                        </table>
                    </div>
                </c:otherwise>
            </c:choose>
        </div>
    </div>

    <!-- Recent Attempts on my quizzes -->
    <div class="card border-0 shadow-sm">
        <div class="card-header bg-transparent fw-semibold">
            <i class="bi bi-clipboard-check me-2 text-primary"></i>Recent Student Attempts
        </div>
        <div class="card-body p-0">
            <div class="table-responsive">
                <table class="table table-hover mb-0 align-middle small">
                    <thead class="table-light">
                        <tr>
                            <th>Student</th><th>Quiz</th>
                            <th>Score</th><th>Grade</th><th>Date</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach var="a" items="${allAttempts}" end="14">
                            <tr>
                                <td>${a.userName}</td>
                                <td>${a.quizTitle}</td>
                                <td>${a.score}/${a.totalQ} (${a.percentage}%)</td>
                                <td>
                                    <span class="badge bg-${a.grade=='A'?'success':
                                                            a.grade=='B'?'primary':
                                                            a.grade=='C'?'warning':'danger'}">
                                        ${a.grade}
                                    </span>
                                </td>
                                <td class="text-muted">${a.submittedAtFormatted}</td>
                            </tr>
                        </c:forEach>
                    </tbody>
                </table>
            </div>
        </div>
    </div>
</div>

<%@ include file="/WEB-INF/views/common/footer.jsp" %>
