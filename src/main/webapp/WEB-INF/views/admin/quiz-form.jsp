<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="${editMode ? 'Edit Quiz' : 'Create Quiz'}"/>
<%@ include file="/WEB-INF/views/common/header.jsp" %>
<%@ include file="/WEB-INF/views/common/navbar.jsp" %>

<div class="container py-4">
    <div class="row justify-content-center">
        <div class="col-md-7">
            <div class="d-flex align-items-center mb-4 gap-3">
                <a href="${pageContext.request.contextPath}/admin/quizzes"
                   class="btn btn-outline-secondary btn-sm">
                    <i class="bi bi-arrow-left"></i>
                </a>
                <h4 class="fw-bold mb-0">
                    ${editMode ? 'Edit Quiz' : 'Create New Quiz'}
                </h4>
            </div>

            <div class="card border-0 shadow-sm">
                <div class="card-body p-4">
                    <form method="post"
                          action="${pageContext.request.contextPath}/admin/quizzes">
                        <input type="hidden" name="action"
                               value="${editMode ? 'update' : 'create'}"/>
                        <c:if test="${editMode}">
                            <input type="hidden" name="id" value="${quiz.id}"/>
                        </c:if>

                        <div class="row g-3">
                            <div class="col-12">
                                <label class="form-label fw-semibold">Title</label>
                                <input type="text" name="title" class="form-control"
                                       value="${editMode ? quiz.title : ''}" required/>
                            </div>
                            <div class="col-12">
                                <label class="form-label fw-semibold">Description</label>
                                <textarea name="description" class="form-control"
                                          rows="2">${editMode ? quiz.description : ''}</textarea>
                            </div>
                            <div class="col-md-6">
                                <label class="form-label fw-semibold">Category</label>
                                <select name="categoryId" class="form-select" required>
                                    <c:forEach var="cat" items="${categories}">
                                        <option value="${cat.id}"
                                            ${editMode && quiz.categoryId==cat.id?'selected':''}>
                                            ${cat.name}
                                        </option>
                                    </c:forEach>
                                </select>
                            </div>
                            <div class="col-md-6">
                                <label class="form-label fw-semibold">Difficulty</label>
                                <select name="difficulty" class="form-select">
                                    <option value="1" ${editMode&&quiz.difficulty==1?'selected':''}>Easy</option>
                                    <option value="2" ${editMode&&quiz.difficulty==2?'selected':''}>Medium</option>
                                    <option value="3" ${editMode&&quiz.difficulty==3?'selected':''}>Hard</option>
                                </select>
                            </div>
                            <div class="col-md-6">
                                <label class="form-label fw-semibold">Time Limit (seconds)</label>
                                <input type="number" name="timeLimitSec" class="form-control"
                                       value="${editMode ? quiz.timeLimitSec : 600}"
                                       min="30" required/>
                            </div>
                            <div class="col-md-6">
                                <label class="form-label fw-semibold">Scheduled Date
                                    <span class="text-muted fw-normal">(daily only)</span>
                                </label>
                                <input type="date" name="scheduledDate" class="form-control"
                                       value="${editMode ? quiz.scheduledDate : ''}"/>
                            </div>
                            <div class="col-md-6 d-flex align-items-center gap-4 pt-3">
                                <div class="form-check">
                                    <input class="form-check-input" type="checkbox"
                                           name="isDaily" id="isDaily"
                                           ${editMode && quiz.daily ? 'checked' : ''}/>
                                    <label class="form-check-label" for="isDaily">
                                        Daily Challenge
                                    </label>
                                </div>
                                <div class="form-check">
                                    <input class="form-check-input" type="checkbox"
                                           name="isActive" id="isActive"
                                           ${!editMode || quiz.active ? 'checked' : ''}/>
                                    <label class="form-check-label" for="isActive">
                                        Active
                                    </label>
                                </div>
                            </div>
                        </div>

                        <div class="d-flex gap-2 mt-4">
                            <button type="submit" class="btn btn-primary fw-semibold">
                                <i class="bi bi-save me-2"></i>
                                ${editMode ? 'Update Quiz' : 'Create Quiz'}
                            </button>
                            <a href="${pageContext.request.contextPath}/admin/quizzes"
                               class="btn btn-outline-secondary">Cancel</a>
                        </div>
                    </form>
                </div>
            </div>
        </div>
    </div>
</div>

<%@ include file="/WEB-INF/views/common/footer.jsp" %>
