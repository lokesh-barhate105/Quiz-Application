<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c"  uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="pageTitle" value="Flagged Questions"/>
<%@ include file="/WEB-INF/views/common/header.jsp" %>
<%@ include file="/WEB-INF/views/common/navbar.jsp" %>

<div class="container-fluid py-4 px-4">

    <h4 class="fw-bold mb-4">
        <i class="bi bi-flag-fill me-2 text-warning"></i>Flagged Questions
    </h4>

    <c:choose>
        <c:when test="${empty flags}">
            <div class="text-center py-5 text-muted">
                <i class="bi bi-check-circle display-4 text-success"></i>
                <p class="mt-3">No flagged questions. All clear!</p>
            </div>
        </c:when>
        <c:otherwise>
            <div class="card border-0 shadow-sm">
                <div class="card-body p-0">
                    <div class="table-responsive">
                        <table class="table table-hover mb-0 align-middle small">
                            <thead class="table-light">
                                <tr>
                                    <th>Question</th><th>Reported By</th>
                                    <th>Reason</th><th>Date</th><th>Actions</th>
                                </tr>
                            </thead>
                            <tbody>
                                <c:forEach var="f" items="${flags}">
                                    <tr>
                                        <td style="max-width:300px">
                                            <span title="${f.questionText}">
                                                <c:choose>
                                                    <c:when test="${fn:length(f.questionText) > 70}">
                                                        ${fn:substring(f.questionText, 0, 70)}…
                                                    </c:when>
                                                    <c:otherwise>${f.questionText}</c:otherwise>
                                                </c:choose>
                                            </span>
                                        </td>
                                        <td>${f.userName}</td>
                                        <td class="text-muted">
                                            ${not empty f.reason ? f.reason : '—'}
                                        </td>
                                        <td class="text-muted">
                                            ${f.createdAt}
                                        </td>
                                        <td>
                                            <!-- Edit question -->
                                            <a href="${pageContext.request.contextPath}/admin/questions?action=edit&id=${f.questionId}"
                                               class="btn btn-sm btn-outline-primary me-1">
                                                <i class="bi bi-pencil"></i>
                                            </a>
                                            <!-- Dismiss flag only -->
                                            <form method="post"
                                                  action="${pageContext.request.contextPath}/admin/flags"
                                                  class="d-inline">
                                                <input type="hidden" name="action"   value="dismiss"/>
                                                <input type="hidden" name="flagId"   value="${f.id}"/>
                                                <button type="submit"
                                                        class="btn btn-sm btn-outline-secondary me-1"
                                                        title="Dismiss flag">
                                                    <i class="bi bi-x-circle"></i>
                                                </button>
                                            </form>
                                            <!-- Unflag question + dismiss -->
                                            <form method="post"
                                                  action="${pageContext.request.contextPath}/admin/flags"
                                                  class="d-inline">
                                                <input type="hidden" name="action"     value="unflag"/>
                                                <input type="hidden" name="flagId"     value="${f.id}"/>
                                                <input type="hidden" name="questionId" value="${f.questionId}"/>
                                                <button type="submit"
                                                        class="btn btn-sm btn-outline-success"
                                                        title="Mark as resolved">
                                                    <i class="bi bi-check-circle"></i>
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
        </c:otherwise>
    </c:choose>
</div>

<%@ include file="/WEB-INF/views/common/footer.jsp" %>
