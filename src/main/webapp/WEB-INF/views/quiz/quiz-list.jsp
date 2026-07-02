<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c"   uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Browse Quizzes"/>
<%@ include file="/WEB-INF/views/common/header.jsp" %>
<%@ include file="/WEB-INF/views/common/navbar.jsp" %>

<div class="container py-4">
    <div class="d-flex justify-content-between align-items-center mb-4">
        <h4 class="fw-bold mb-0"><i class="bi bi-collection me-2 text-primary"></i>Browse Quizzes</h4>
    </div>

    <!-- Filters -->
    <div class="card border-0 shadow-sm mb-4">
        <div class="card-body py-3">
            <form method="get" class="row g-2 align-items-end">
                <div class="col-md-4">
                    <label class="form-label small fw-semibold mb-1">Category</label>
                    <select name="category" class="form-select form-select-sm">
                        <option value="">All Categories</option>
                        <c:forEach var="cat" items="${categories}">
                            <option value="${cat.id}"
                                ${selCat == cat.id ? 'selected' : ''}>${cat.name}</option>
                        </c:forEach>
                    </select>
                </div>
                <div class="col-md-3">
                    <label class="form-label small fw-semibold mb-1">Difficulty</label>
                    <select name="difficulty" class="form-select form-select-sm">
                        <option value="">All Levels</option>
                        <option value="1" ${selDiff == '1' ? 'selected' : ''}>Easy</option>
                        <option value="2" ${selDiff == '2' ? 'selected' : ''}>Medium</option>
                        <option value="3" ${selDiff == '3' ? 'selected' : ''}>Hard</option>
                    </select>
                </div>
                <div class="col-md-2">
                    <button type="submit" class="btn btn-primary btn-sm w-100">
                        <i class="bi bi-funnel me-1"></i>Filter
                    </button>
                </div>
                <div class="col-md-2">
                    <a href="${pageContext.request.contextPath}/quiz/list"
                       class="btn btn-outline-secondary btn-sm w-100">Clear</a>
                </div>
            </form>
        </div>
    </div>

    <!-- Quiz Cards -->
    <c:choose>
        <c:when test="${empty quizzes}">
            <div class="text-center py-5 text-muted">
                <i class="bi bi-inbox display-4"></i>
                <p class="mt-3">No quizzes found. Try a different filter.</p>
            </div>
        </c:when>
        <c:otherwise>
            <div class="row g-4">
                <c:forEach var="quiz" items="${quizzes}">
                    <div class="col-md-4">
                        <div class="card h-100 border-0 shadow-sm">
                            <div class="card-body d-flex flex-column">
                                <div class="d-flex justify-content-between align-items-start mb-2">
                                    <span class="badge bg-primary bg-opacity-10 text-primary">
                                        ${quiz.categoryName}
                                    </span>
                                    <span class="badge bg-${quiz.difficultyBadgeClass}">
                                        ${quiz.difficultyLabel}
                                    </span>
                                </div>
                                <h5 class="card-title fw-bold">${quiz.title}</h5>
                                <p class="card-text text-muted small flex-grow-1">
                                    ${not empty quiz.description ? quiz.description : 'No description.'}
                                </p>
                                <div class="d-flex justify-content-between align-items-center mt-3">
                                    <span class="text-muted small">
                                        <i class="bi bi-clock me-1"></i>
                                        ${quiz.timeLimitSec / 60} min
                                    </span>
                                    <form method="post"
                                          action="${pageContext.request.contextPath}/quiz/start">
                                        <input type="hidden" name="quizId" value="${quiz.id}"/>
                                        <button type="submit" class="btn btn-primary btn-sm">
                                            <i class="bi bi-play-fill me-1"></i>Start
                                        </button>
                                    </form>
                                </div>
                            </div>
                        </div>
                    </div>
                </c:forEach>
            </div>
        </c:otherwise>
    </c:choose>
</div>

<%@ include file="/WEB-INF/views/common/footer.jsp" %>
