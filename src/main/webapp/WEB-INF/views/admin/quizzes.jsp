<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Manage Quizzes"/>
<%@ include file="/WEB-INF/views/common/header.jsp" %>
<%@ include file="/WEB-INF/views/common/navbar.jsp" %>

<div class="container-fluid py-4 px-4">

    <c:if test="${not empty sessionScope.flashSuccess}">
        <div class="alert alert-success alert-dismissible fade show">
            <i class="bi bi-check-circle me-2"></i>${sessionScope.flashSuccess}
            <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
        </div>
        <c:remove var="flashSuccess" scope="session"/>
    </c:if>

    <div class="d-flex justify-content-between align-items-center mb-4">
        <h4 class="fw-bold mb-0">
            <i class="bi bi-collection me-2 text-primary"></i>Quizzes
        </h4>
        <a href="${pageContext.request.contextPath}/admin/quizzes?action=new"
           class="btn btn-primary btn-sm">
            <i class="bi bi-plus-circle me-1"></i>New Quiz
        </a>
    </div>

    <div class="card border-0 shadow-sm">
        <div class="card-body p-0">
            <div class="table-responsive">
                <table class="table table-hover mb-0 align-middle small">
                    <thead class="table-light">
                        <tr>
                            <th>Title</th><th>Category</th><th>Difficulty</th>
                            <th>Time</th><th>Daily</th><th>Active</th><th>Actions</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach var="q" items="${quizzes}">
                            <tr>
                                <td class="fw-semibold">${q.title}</td>
                                <td>${q.categoryName}</td>
                                <td>
                                    <span class="badge bg-${q.difficultyBadgeClass}">
                                        ${q.difficultyLabel}
                                    </span>
                                </td>
                                <td>${q.timeLimitSec / 60} min</td>
                                <td>
                                    <c:if test="${q.daily}">
                                        <i class="bi bi-calendar-check text-primary"></i>
                                    </c:if>
                                </td>
                                <td>
                                    <span class="badge ${q.active?'bg-success':'bg-secondary'}">
                                        ${q.active?'Yes':'No'}
                                    </span>
                                </td>
                                <td>
                                    <a href="${pageContext.request.contextPath}/admin/quizzes?action=edit&id=${q.id}"
                                       class="btn btn-sm btn-outline-primary me-1">
                                        <i class="bi bi-pencil"></i>
                                    </a>
                                    <form method="post"
                                          action="${pageContext.request.contextPath}/admin/quizzes"
                                          class="d-inline">
                                        <input type="hidden" name="action" value="delete"/>
                                        <input type="hidden" name="id"     value="${q.id}"/>
                                        <button type="submit" class="btn btn-sm btn-outline-danger"
                                                data-confirm="Delete quiz '${q.title}'?">
                                            <i class="bi bi-trash"></i>
                                        </button>
                                    </form>
                                </td>
                            </tr>
                        </c:forEach>
                    </tbody>
                </table>
            </div>
        </div>
    </div>
</div>

<%@ include file="/WEB-INF/views/common/footer.jsp" %>
