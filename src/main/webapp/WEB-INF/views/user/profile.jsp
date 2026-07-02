<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c"   uri="jakarta.tags.core" %>
<%@ taglib prefix="fn"  uri="jakarta.tags.functions" %>
<c:set var="pageTitle" value="My Profile"/>
<%@ include file="/WEB-INF/views/common/header.jsp" %>
<%@ include file="/WEB-INF/views/common/navbar.jsp" %>

<div class="container py-4">

    <!-- Alerts -->
    <c:if test="${not empty success}">
        <div class="alert alert-success alert-dismissible fade show">
            <i class="bi bi-check-circle me-2"></i>${success}
            <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
        </div>
    </c:if>
    <c:if test="${not empty error}">
        <div class="alert alert-danger alert-dismissible fade show">
            <i class="bi bi-exclamation-circle me-2"></i>${error}
            <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
        </div>
    </c:if>

    <div class="row g-4">

        <!-- Left: Profile Card -->
        <div class="col-md-4">
            <div class="card shadow-sm border-0 text-center p-4">
                <div class="mb-3">
                    <c:choose>
                        <c:when test="${not empty user.avatarUrl}">
                            <img src="${user.avatarUrl}" class="rounded-circle border"
                                 width="100" height="100" alt="Avatar"
                                 style="object-fit:cover"/>
                        </c:when>
                        <c:otherwise>
                            <div class="bg-primary text-white rounded-circle d-inline-flex
                                        align-items-center justify-content-center"
                                 style="width:100px;height:100px;font-size:2.5rem">
                                ${fn:substring(user.name,0,1)}
                            </div>
                        </c:otherwise>
                    </c:choose>
                </div>
                <h5 class="fw-bold mb-1">${user.name}</h5>
                <p class="text-muted small mb-2">${user.email}</p>
                <span class="badge bg-primary text-capitalize mb-3">${user.role}</span>

                <div class="row text-center g-2">
                    <div class="col-6">
                        <div class="bg-body-secondary rounded p-2">
                            <div class="fw-bold fs-5 text-primary">${user.totalScore}</div>
                            <div class="text-muted small">Total Score</div>
                        </div>
                    </div>
                    <div class="col-6">
                        <div class="bg-body-secondary rounded p-2">
                            <div class="fw-bold fs-5 text-warning">${user.badgeCount}</div>
                            <div class="text-muted small">Badges</div>
                        </div>
                    </div>
                </div>

                <button class="btn btn-outline-primary btn-sm mt-3"
                        data-bs-toggle="modal" data-bs-target="#editProfileModal">
                    <i class="bi bi-pencil me-1"></i>Edit Profile
                </button>
            </div>
        </div>

        <!-- Right: Badges + History -->
        <div class="col-md-8">

            <!-- Badges -->
            <div class="card shadow-sm border-0 mb-4">
                <div class="card-header bg-transparent fw-semibold">
                    <i class="bi bi-award me-2 text-warning"></i>Badges Earned
                </div>
                <div class="card-body">
                    <c:choose>
                        <c:when test="${empty badges}">
                            <p class="text-muted small mb-0">No badges yet. Complete quizzes to earn them!</p>
                        </c:when>
                        <c:otherwise>
                            <div class="d-flex flex-wrap gap-3">
                                <c:forEach var="badge" items="${badges}">
                                    <div class="text-center" title="${badge.description}">
                                        <div class="bg-warning bg-opacity-10 rounded-circle
                                                    d-inline-flex align-items-center justify-content-center mb-1"
                                             style="width:56px;height:56px">
                                            <i class="bi ${badge.icon} fs-4 text-warning"></i>
                                        </div>
                                        <div class="small fw-semibold">${badge.name}</div>
                                    </div>
                                </c:forEach>
                            </div>
                        </c:otherwise>
                    </c:choose>
                </div>
            </div>

            <!-- Attempt History -->
            <div class="card shadow-sm border-0">
                <div class="card-header bg-transparent fw-semibold">
                    <i class="bi bi-clock-history me-2 text-primary"></i>Recent Attempts
                </div>
                <div class="card-body p-0">
                    <c:choose>
                        <c:when test="${empty history}">
                            <p class="text-muted small p-3 mb-0">No attempts yet.</p>
                        </c:when>
                        <c:otherwise>
                            <div class="table-responsive">
                                <table class="table table-hover mb-0 align-middle">
                                    <thead class="table-light">
                                        <tr>
                                            <th>Quiz</th>
                                            <th>Score</th>
                                            <th>Grade</th>
                                            <th>Date</th>
                                            <th></th>
                                        </tr>
                                    </thead>
                                    <tbody>
                                        <c:forEach var="a" items="${history}">
                                            <tr>
                                                <td>${a.quizTitle}</td>
                                                <td>${a.score}/${a.totalQ}
                                                    <span class="text-muted small">(${a.percentage}%)</span>
                                                </td>
                                                <td>
                                                    <span class="badge bg-${a.grade == 'A' ? 'success' :
                                                                            a.grade == 'B' ? 'primary' :
                                                                            a.grade == 'C' ? 'warning' :
                                                                            a.grade == 'D' ? 'secondary' : 'danger'}">
                                                        ${a.grade}
                                                    </span>
                                                </td>
                                                <td class="text-muted small">
                                                    ${a.submittedDateOnly}
                                                </td>
                                                <td>
                                                    <a href="${pageContext.request.contextPath}/quiz/review?attemptId=${a.id}"
                                                       class="btn btn-sm btn-outline-secondary">
                                                        <i class="bi bi-eye"></i>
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
        </div>
    </div>
</div>

<!-- Edit Profile Modal -->
<div class="modal fade" id="editProfileModal" tabindex="-1">
    <div class="modal-dialog">
        <div class="modal-content">
            <div class="modal-header">
                <h5 class="modal-title fw-bold">Edit Profile</h5>
                <button type="button" class="btn-close" data-bs-dismiss="modal"></button>
            </div>
            <form method="post" action="${pageContext.request.contextPath}/profile">
                <input type="hidden" name="action" value="updateProfile"/>
                <div class="modal-body">
                    <div class="mb-3">
                        <label class="form-label fw-semibold">Full Name</label>
                        <input type="text" name="name" class="form-control"
                               value="${user.name}" required/>
                    </div>
                    <div class="mb-3">
                        <label class="form-label fw-semibold">Avatar URL</label>
                        <input type="url" name="avatarUrl" class="form-control"
                               value="${user.avatarUrl}" placeholder="https://..."/>
                    </div>
                </div>
                <div class="modal-footer">
                    <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">Cancel</button>
                    <button type="submit" class="btn btn-primary">Save Changes</button>
                </div>
            </form>
        </div>
    </div>
</div>

<!-- Change Password Modal -->
<div class="modal fade" id="changePasswordModal" tabindex="-1">
    <div class="modal-dialog">
        <div class="modal-content">
            <div class="modal-header">
                <h5 class="modal-title fw-bold">Change Password</h5>
                <button type="button" class="btn-close" data-bs-dismiss="modal"></button>
            </div>
            <form method="post" action="${pageContext.request.contextPath}/profile">
                <input type="hidden" name="action" value="changePassword"/>
                <div class="modal-body">
                    <div class="mb-3">
                        <label class="form-label fw-semibold">Current Password</label>
                        <input type="password" name="currentPassword" class="form-control" required/>
                    </div>
                    <div class="mb-3">
                        <label class="form-label fw-semibold">New Password</label>
                        <input type="password" name="newPassword" class="form-control" required/>
                    </div>
                    <div class="mb-3">
                        <label class="form-label fw-semibold">Confirm New Password</label>
                        <input type="password" name="confirmPassword" class="form-control" required/>
                    </div>
                </div>
                <div class="modal-footer">
                    <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">Cancel</button>
                    <button type="submit" class="btn btn-primary">Update Password</button>
                </div>
            </form>
        </div>
    </div>
</div>

<%@ include file="/WEB-INF/views/common/footer.jsp" %>
