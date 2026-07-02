<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Review Answers"/>
<%@ include file="/WEB-INF/views/common/header.jsp" %>
<%@ include file="/WEB-INF/views/common/navbar.jsp" %>

<div class="container py-4">

    <!-- Header -->
    <div class="d-flex justify-content-between align-items-center mb-4">
        <div>
            <h5 class="fw-bold mb-0">
                <i class="bi bi-eye me-2 text-primary"></i>Review: ${attempt.quizTitle}
            </h5>
            <span class="text-muted small">
                Score: ${attempt.score}/${attempt.totalQ} &mdash; ${attempt.percentage}%
                &mdash; Grade: <strong>${attempt.grade}</strong>
            </span>
        </div>
        <a href="${pageContext.request.contextPath}/quiz/list"
           class="btn btn-outline-secondary btn-sm">
            <i class="bi bi-arrow-left me-1"></i>Back
        </a>
    </div>

    <!-- Answer cards -->
    <c:forEach var="a" items="${answers}" varStatus="loop">
        <div class="card border-0 shadow-sm mb-4 ${a.correct ? 'answer-correct' : 'answer-wrong'}"
             id="q${a.questionId}">
            <div class="card-body">

                <!-- Question text + result badge -->
                <div class="d-flex justify-content-between align-items-start mb-2">
                    <span class="badge bg-secondary">Q${loop.index + 1}</span>
                    <c:choose>
                        <c:when test="${a.correct}">
                            <span class="badge bg-success">
                                <i class="bi bi-check-circle me-1"></i>Correct
                            </span>
                        </c:when>
                        <c:otherwise>
                            <span class="badge bg-danger">
                                <i class="bi bi-x-circle me-1"></i>Wrong
                            </span>
                        </c:otherwise>
                    </c:choose>
                </div>

                <p class="fw-semibold mb-2">${a.questionText}</p>

                <!-- Your answer vs correct -->
                <div class="row g-2 mb-3">
                    <div class="col-md-6">
                        <div class="p-2 rounded border small
                            ${a.correct ? 'border-success bg-success bg-opacity-10'
                                        : 'border-danger bg-danger bg-opacity-10'}">
                            <strong>Your answer:</strong>
                            ${not empty a.chosenOption ? a.chosenOption : '<em>Not answered</em>'}
                            <c:if test="${a.hintUsed}">
                                <span class="badge bg-warning text-dark ms-2">Hint used</span>
                            </c:if>
                        </div>
                    </div>
                    <div class="col-md-6">
                        <div class="p-2 rounded border border-success bg-success bg-opacity-10 small">
                            <strong>Correct answer:</strong> ${a.correctOption}
                        </div>
                    </div>
                </div>

                <!-- Explanation -->
                <c:if test="${not empty a.explanation}">
                    <div class="alert alert-info py-2 small mb-3">
                        <i class="bi bi-lightbulb me-2"></i><strong>Explanation:</strong>
                        ${a.explanation}
                    </div>
                </c:if>

                <!-- Comments section -->
                <div class="mt-3">
                    <h6 class="small fw-semibold text-muted mb-2">
                        <i class="bi bi-chat-dots me-1"></i>Notes / Comments
                    </h6>

                    <c:set var="comments" value="${requestScope['comments_'.concat(a.questionId)]}"/>
                    <c:if test="${not empty comments}">
                        <c:forEach var="c" items="${comments}">
                            <div class="bg-body-secondary rounded p-2 mb-2 small">
                                <strong>${c.userName}:</strong> ${c.comment}
                                <span class="text-muted ms-2">${c.createdAt}</span>
                            </div>
                        </c:forEach>
                    </c:if>

                    <!-- Add comment form -->
                    <form method="post"
                          action="${pageContext.request.contextPath}/quiz/review"
                          class="d-flex gap-2 mt-2">
                        <input type="hidden" name="action"     value="addComment"/>
                        <input type="hidden" name="questionId" value="${a.questionId}"/>
                        <input type="hidden" name="attemptId"  value="${attempt.id}"/>
                        <input type="text" name="comment" class="form-control form-control-sm"
                               placeholder="Add a note…"/>
                        <button type="submit" class="btn btn-sm btn-outline-primary">
                            <i class="bi bi-send"></i>
                        </button>
                    </form>
                </div>

                <!-- Flag question -->
                <c:set var="isFlagged"
                       value="${requestScope['flagged_'.concat(a.questionId)]}"/>
                <div class="mt-2">
                    <c:choose>
                        <c:when test="${isFlagged}">
                            <span class="text-warning small">
                                <i class="bi bi-flag-fill me-1"></i>You flagged this question
                            </span>
                        </c:when>
                        <c:otherwise>
                            <button class="btn btn-sm btn-outline-warning"
                                    data-bs-toggle="collapse"
                                    data-bs-target="#flagForm${a.questionId}">
                                <i class="bi bi-flag me-1"></i>Report Error
                            </button>
                            <div class="collapse mt-2" id="flagForm${a.questionId}">
                                <form method="post"
                                      action="${pageContext.request.contextPath}/quiz/review"
                                      class="d-flex gap-2">
                                    <input type="hidden" name="action"     value="flagQuestion"/>
                                    <input type="hidden" name="questionId" value="${a.questionId}"/>
                                    <input type="hidden" name="attemptId"  value="${attempt.id}"/>
                                    <input type="text" name="reason"
                                           class="form-control form-control-sm"
                                           placeholder="Reason (optional)"/>
                                    <button type="submit" class="btn btn-sm btn-warning">
                                        Flag
                                    </button>
                                </form>
                            </div>
                        </c:otherwise>
                    </c:choose>
                </div>

            </div>
        </div>
    </c:forEach>

    <!-- Retry wrong questions -->
    <div class="text-center mt-2 mb-5">
        <a href="${pageContext.request.contextPath}/quiz/retry?attemptId=${attempt.id}"
           class="btn btn-warning fw-semibold me-2">
            <i class="bi bi-arrow-repeat me-2"></i>Retry Wrong Questions
        </a>
        <a href="${pageContext.request.contextPath}/quiz/list"
           class="btn btn-outline-secondary">
            <i class="bi bi-collection me-2"></i>More Quizzes
        </a>
    </div>

</div>

<%@ include file="/WEB-INF/views/common/footer.jsp" %>
