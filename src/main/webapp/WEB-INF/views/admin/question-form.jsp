<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="${editMode ? 'Edit Question' : 'Add Question'}"/>
<%@ include file="/WEB-INF/views/common/header.jsp" %>
<%@ include file="/WEB-INF/views/common/navbar.jsp" %>

<div class="container py-4">
    <div class="row justify-content-center">
        <div class="col-md-8">

            <div class="d-flex align-items-center mb-4 gap-3">
                <a href="${pageContext.request.contextPath}/admin/questions"
                   class="btn btn-outline-secondary btn-sm">
                    <i class="bi bi-arrow-left"></i>
                </a>
                <h4 class="fw-bold mb-0">
                    ${editMode ? 'Edit Question' : 'Add New Question'}
                </h4>
            </div>

            <div class="card border-0 shadow-sm">
                <div class="card-body p-4">
                    <form method="post"
                          action="${pageContext.request.contextPath}/admin/questions">
                        <input type="hidden" name="action"
                               value="${editMode ? 'update' : 'create'}"/>
                        <c:if test="${editMode}">
                            <input type="hidden" name="id" value="${question.id}"/>
                        </c:if>

                        <div class="row g-3">
                            <!-- Quiz -->
                            <div class="col-md-6">
                                <label class="form-label fw-semibold">Quiz</label>
                                <select name="quizId" class="form-select" required>
                                    <option value="">Select quiz…</option>
                                    <c:forEach var="quiz" items="${quizzes}">
                                        <option value="${quiz.id}"
                                            ${editMode && question.quizId == quiz.id
                                              ? 'selected' : ''}>
                                            ${quiz.title}
                                        </option>
                                    </c:forEach>
                                </select>
                            </div>

                            <!-- Category -->
                            <div class="col-md-6">
                                <label class="form-label fw-semibold">Category</label>
                                <select name="categoryId" class="form-select" required>
                                    <option value="">Select category…</option>
                                    <c:forEach var="cat" items="${categories}">
                                        <option value="${cat.id}"
                                            ${editMode && question.categoryId == cat.id
                                              ? 'selected' : ''}>
                                            ${cat.name}
                                        </option>
                                    </c:forEach>
                                </select>
                            </div>

                            <!-- Type -->
                            <div class="col-md-6">
                                <label class="form-label fw-semibold">Question Type</label>
                                <select name="type" id="typeSelect" class="form-select"
                                        onchange="toggleOptions()" required>
                                    <option value="mcq"
                                        ${editMode && question.type.name()=='mcq'?'selected':''}>
                                        Multiple Choice (MCQ)
                                    </option>
                                    <option value="true_false"
                                        ${editMode && question.type.name()=='true_false'?'selected':''}>
                                        True / False
                                    </option>
                                    <option value="fill_blank"
                                        ${editMode && question.type.name()=='fill_blank'?'selected':''}>
                                        Fill in the Blank
                                    </option>
                                </select>
                            </div>

                            <!-- Difficulty -->
                            <div class="col-md-6">
                                <label class="form-label fw-semibold">Difficulty</label>
                                <select name="difficulty" class="form-select" required>
                                    <option value="1"
                                        ${editMode && question.difficulty==1?'selected':''}>
                                        Easy
                                    </option>
                                    <option value="2"
                                        ${editMode && question.difficulty==2?'selected':''}>
                                        Medium
                                    </option>
                                    <option value="3"
                                        ${editMode && question.difficulty==3?'selected':''}>
                                        Hard
                                    </option>
                                </select>
                            </div>

                            <!-- Question text -->
                            <div class="col-12">
                                <label class="form-label fw-semibold">Question Text</label>
                                <textarea name="text" class="form-control" rows="3"
                                          required>${editMode ? question.text : ''}</textarea>
                            </div>

                            <!-- MCQ Options -->
                            <div id="mcqOptions" class="col-12">
                                <div class="row g-2">
                                    <div class="col-md-6">
                                        <label class="form-label small">Option A</label>
                                        <input type="text" name="optionA" class="form-control"
                                               value="${editMode && question.type.name()=='mcq'
                                                        ? question.optionA : ''}"/>
                                    </div>
                                    <div class="col-md-6">
                                        <label class="form-label small">Option B</label>
                                        <input type="text" name="optionB" class="form-control"
                                               value="${editMode && question.type.name()=='mcq'
                                                        ? question.optionB : ''}"/>
                                    </div>
                                    <div class="col-md-6">
                                        <label class="form-label small">Option C</label>
                                        <input type="text" name="optionC" class="form-control"
                                               value="${editMode && question.type.name()=='mcq'
                                                        ? question.optionC : ''}"/>
                                    </div>
                                    <div class="col-md-6">
                                        <label class="form-label small">Option D</label>
                                        <input type="text" name="optionD" class="form-control"
                                               value="${editMode && question.type.name()=='mcq'
                                                        ? question.optionD : ''}"/>
                                    </div>
                                </div>
                            </div>

                            <!-- Correct Answer -->
                            <div class="col-12">
                                <label class="form-label fw-semibold">Correct Answer</label>
                                <input type="text" name="correctOption" class="form-control"
                                       placeholder="A / B / C / D  |  true / false  |  exact text"
                                       value="${editMode ? question.correctOption : ''}"
                                       required/>
                                <div class="form-text">
                                    MCQ: enter A, B, C or D &nbsp;|&nbsp;
                                    True/False: enter true or false &nbsp;|&nbsp;
                                    Fill-blank: enter exact expected answer
                                </div>
                            </div>

                            <!-- Explanation -->
                            <div class="col-12">
                                <label class="form-label fw-semibold">
                                    Explanation <span class="text-muted fw-normal">(optional)</span>
                                </label>
                                <textarea name="explanation" class="form-control"
                                          rows="2">${editMode ? question.explanation : ''}</textarea>
                            </div>
                        </div>

                        <div class="d-flex gap-2 mt-4">
                            <button type="submit" class="btn btn-primary fw-semibold">
                                <i class="bi bi-save me-2"></i>
                                ${editMode ? 'Update Question' : 'Create Question'}
                            </button>
                            <a href="${pageContext.request.contextPath}/admin/questions"
                               class="btn btn-outline-secondary">Cancel</a>
                        </div>
                    </form>
                </div>
            </div>
        </div>
    </div>
</div>

<script>
function toggleOptions() {
    const type    = document.getElementById('typeSelect').value;
    const mcqDiv  = document.getElementById('mcqOptions');
    mcqDiv.style.display = type === 'mcq' ? '' : 'none';
}
// Run on page load
toggleOptions();
</script>

<%@ include file="/WEB-INF/views/common/footer.jsp" %>
