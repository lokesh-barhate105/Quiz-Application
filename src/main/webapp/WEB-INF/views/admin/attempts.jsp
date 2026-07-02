<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="All Attempts"/>
<%@ include file="/WEB-INF/views/common/header.jsp" %>
<%@ include file="/WEB-INF/views/common/navbar.jsp" %>

<div class="container-fluid py-4 px-4">

    <div class="d-flex justify-content-between align-items-center mb-4">
        <h4 class="fw-bold mb-0">
            <i class="bi bi-clipboard-check me-2 text-primary"></i>All Attempts
        </h4>
        <form method="post" action="${pageContext.request.contextPath}/admin/csv">
            <input type="hidden" name="action" value="export"/>
            <button type="submit" class="btn btn-outline-dark btn-sm">
                <i class="bi bi-download me-1"></i>Export CSV
            </button>
        </form>
    </div>

    <div class="card border-0 shadow-sm">
        <div class="card-body p-0">
            <div class="table-responsive">
                <table class="table table-hover mb-0 align-middle small">
                    <thead class="table-light">
                        <tr>
                            <th>#</th><th>User</th><th>Quiz</th>
                            <th>Score</th><th>%</th><th>Grade</th>
                            <th>Status</th><th>Submitted</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach var="a" items="${attempts}" varStatus="s">
                            <tr>
                                <td class="text-muted">${s.index+1}</td>
                                <td>${a.userName}</td>
                                <td>${a.quizTitle}</td>
                                <td>${a.score}/${a.totalQ}</td>
                                <td>${a.percentage}%</td>
                                <td>
                                    <span class="badge bg-${a.grade=='A'?'success':
                                                            a.grade=='B'?'primary':
                                                            a.grade=='C'?'warning':'danger'}">
                                        ${a.grade}
                                    </span>
                                </td>
                                <td>
                                    <span class="badge ${a.status.name()=='submitted'?'bg-success':
                                                        a.status.name()=='timed_out'?'bg-warning text-dark':
                                                        'bg-secondary'}">
                                        ${a.status}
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

<%@ include file="/WEB-INF/views/common/footer.jsp" %>
