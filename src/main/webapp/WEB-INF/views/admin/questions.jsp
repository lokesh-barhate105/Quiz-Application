<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c"  uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="pageTitle" value="Manage Questions"/>
<%@ include file="/WEB-INF/views/common/header.jsp" %>
<%@ include file="/WEB-INF/views/common/navbar.jsp" %>

<div class="container-fluid py-4 px-4">

    <!-- Flash -->
    <c:if test="${not empty sessionScope.flashSuccess}">
        <div class="alert alert-success alert-dismissible fade show">
            <i class="bi bi-check-circle me-2"></i>${sessionScope.flashSuccess}
            <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
        </div>
        <c:remove var="flashSuccess" scope="session"/>
    </c:if>
    <c:if test="${not empty sessionScope.flashError}">
        <div class="alert alert-danger alert-dismissible fade show">
            <i class="bi bi-exclamation-circle me-2"></i>${sessionScope.flashError}
            <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
        </div>
        <c:remove var="flashError" scope="session"/>
    </c:if>

    <div class="d-flex justify-content-between align-items-center mb-4">
        <h4 class="fw-bold mb-0">
            <i class="bi bi-question-circle me-2 text-primary"></i>Questions
        </h4>
        <div class="d-flex gap-2">
            <!-- Bulk CSV import -->
            <button class="btn btn-outline-success btn-sm"
                    data-bs-toggle="modal" data-bs-target="#importModal">
                <i class="bi bi-upload me-1"></i>Import CSV
            </button>
            <a href="${pageContext.request.contextPath}/admin/questions?action=new"
               class="btn btn-primary btn-sm">
                <i class="bi bi-plus-circle me-1"></i>Add Question
            </a>
        </div>
    </div>

    <div class="card border-0 shadow-sm">
        <div class="card-body p-0">
            <div class="table-responsive">
                <table class="table table-hover mb-0 align-middle small" id="questionsTable">
                    <thead class="table-light">
                        <tr>
                            <th>#</th><th>Question</th><th>Type</th>
                            <th>Difficulty</th><th>Category</th>
                            <th>Flagged</th><th>Actions</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach var="q" items="${questions}" varStatus="s">
                            <tr class="${q.flagged ? 'table-warning' : ''}">
                                <td class="text-muted">${s.index + 1}</td>
                                <td style="max-width:300px">
                                    <span title="${q.text}">
                                        <c:choose>
                                            <c:when test="${fn:length(q.text) > 80}">
                                                ${fn:substring(q.text, 0, 80)}…
                                            </c:when>
                                            <c:otherwise>${q.text}</c:otherwise>
                                        </c:choose>
                                    </span>
                                </td>
                                <td>
                                    <span class="badge bg-secondary">${q.typeLabel}</span>
                                </td>
                                <td>
                                    <span class="badge bg-${q.difficulty==1?'success':
                                                            q.difficulty==2?'warning':'danger'}">
                                        ${q.difficulty==1?'Easy':q.difficulty==2?'Medium':'Hard'}
                                    </span>
                                </td>
                                <td>${q.categoryName}</td>
                                <td>
                                    <c:if test="${q.flagged}">
                                        <i class="bi bi-flag-fill text-warning"></i>
                                    </c:if>
                                </td>
                                <td>
                                    <a href="${pageContext.request.contextPath}/admin/questions?action=edit&id=${q.id}"
                                       class="btn btn-sm btn-outline-primary me-1">
                                        <i class="bi bi-pencil"></i>
                                    </a>
                                    <form method="post"
                                          action="${pageContext.request.contextPath}/admin/questions"
                                          class="d-inline">
                                        <input type="hidden" name="action" value="delete"/>
                                        <input type="hidden" name="id"     value="${q.id}"/>
                                        <button type="submit" class="btn btn-sm btn-outline-danger"
                                                data-confirm="Delete this question?">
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

<!-- CSV Import Modal -->
<div class="modal fade" id="importModal" tabindex="-1">
    <div class="modal-dialog">
        <div class="modal-content">
            <div class="modal-header">
                <h5 class="modal-title fw-bold">
                    <i class="bi bi-upload me-2"></i>Import Questions from CSV
                </h5>
                <button type="button" class="btn-close" data-bs-dismiss="modal"></button>
            </div>
            <form method="post" action="${pageContext.request.contextPath}/admin/csv"
                  enctype="multipart/form-data">
                <input type="hidden" name="action" value="import"/>
                <div class="modal-body">
                    <p class="text-muted small mb-3">
                        CSV must have headers:
                        <code>quiz_id, category_id, type, text, option_a, option_b,
                        option_c, option_d, correct_option, difficulty, explanation</code>
                    </p>
                    <input type="file" name="csvFile" class="form-control" accept=".csv" required/>
                </div>
                <div class="modal-footer">
                    <button type="button" class="btn btn-secondary"
                            data-bs-dismiss="modal">Cancel</button>
                    <button type="submit" class="btn btn-success">
                        <i class="bi bi-upload me-1"></i>Import
                    </button>
                </div>
            </form>
        </div>
    </div>
</div>

<%@ include file="/WEB-INF/views/common/footer.jsp" %>
