<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c"  uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="pageTitle" value="My Analytics"/>
<%@ include file="/WEB-INF/views/common/header.jsp" %>
<%@ include file="/WEB-INF/views/common/navbar.jsp" %>

<div class="container py-4">

    <h4 class="fw-bold mb-4">
        <i class="bi bi-bar-chart-line me-2 text-primary"></i>My Analytics
    </h4>

    <!-- ── Summary stat cards ─────────────────────────────── -->
    <div class="row g-3 mb-4">
        <div class="col-6 col-md-3">
            <div class="card border-0 shadow-sm text-center p-3">
                <div class="fw-bold fs-3 text-primary">${summary.totalAttempts}</div>
                <div class="text-muted small">Quizzes Taken</div>
            </div>
        </div>
        <div class="col-6 col-md-3">
            <div class="card border-0 shadow-sm text-center p-3">
                <div class="fw-bold fs-3 text-success">${summary.avgPct}%</div>
                <div class="text-muted small">Avg Score</div>
            </div>
        </div>
        <div class="col-6 col-md-3">
            <div class="card border-0 shadow-sm text-center p-3">
                <div class="fw-bold fs-3 text-warning">${summary.bestPct}%</div>
                <div class="text-muted small">Best Score</div>
            </div>
        </div>
        <div class="col-6 col-md-3">
            <div class="card border-0 shadow-sm text-center p-3">
                <div class="fw-bold fs-3 text-info">${summary.totalScore}</div>
                <div class="text-muted small">Total Points</div>
            </div>
        </div>
    </div>

    <div class="row g-4 mb-4">

        <!-- ── Score Trend Line Chart ──────────────────────── -->
        <div class="col-md-8">
            <div class="card border-0 shadow-sm h-100">
                <div class="card-header bg-transparent fw-semibold">
                    <i class="bi bi-graph-up me-2 text-primary"></i>Score Trend
                </div>
                <div class="card-body">
                    <c:choose>
                        <c:when test="${empty history}">
                            <div class="text-center text-muted py-4">
                                <i class="bi bi-inbox display-4"></i>
                                <p class="mt-2">No attempts yet. Take a quiz to see your trend!</p>
                            </div>
                        </c:when>
                        <c:otherwise>
                            <canvas id="scoreTrendChart" height="120"></canvas>
                        </c:otherwise>
                    </c:choose>
                </div>
            </div>
        </div>

        <!-- ── Topic Radar Chart ───────────────────────────── -->
        <div class="col-md-4">
            <div class="card border-0 shadow-sm h-100">
                <div class="card-header bg-transparent fw-semibold">
                    <i class="bi bi-reception-4 me-2 text-success"></i>Topic Strength
                </div>
                <div class="card-body d-flex align-items-center justify-content-center">
                    <c:choose>
                        <c:when test="${empty history}">
                            <p class="text-muted small text-center">No data yet.</p>
                        </c:when>
                        <c:otherwise>
                            <canvas id="radarChart" style="max-height:260px"></canvas>
                        </c:otherwise>
                    </c:choose>
                </div>
            </div>
        </div>
    </div>

    <div class="row g-4 mb-4">

        <!-- ── Most Missed Questions ───────────────────────── -->
        <div class="col-md-6">
            <div class="card border-0 shadow-sm h-100">
                <div class="card-header bg-transparent fw-semibold">
                    <i class="bi bi-exclamation-triangle me-2 text-danger"></i>Most Missed Questions
                </div>
                <div class="card-body p-0">
                    <c:choose>
                        <c:when test="${empty mostMissed}">
                            <p class="text-muted small p-3 mb-0">No data yet.</p>
                        </c:when>
                        <c:otherwise>
                            <ul class="list-group list-group-flush">
                                <c:forEach var="q" items="${mostMissed}" varStatus="s">
                                    <li class="list-group-item d-flex justify-content-between
                                               align-items-start py-3">
                                        <div class="me-3">
                                            <div class="small fw-semibold">
                                                <c:choose>
                                                    <c:when test="${fn:length(q.questionText) > 70}">
                                                        ${fn:substring(q.questionText, 0, 70)}…
                                                    </c:when>
                                                    <c:otherwise>${q.questionText}</c:otherwise>
                                                </c:choose>
                                            </div>
                                            <span class="badge bg-secondary mt-1">
                                                ${q.categoryName}
                                            </span>
                                        </div>
                                        <span class="badge bg-danger rounded-pill flex-shrink-0">
                                            ✗ ${q.missCount}
                                        </span>
                                    </li>
                                </c:forEach>
                            </ul>
                        </c:otherwise>
                    </c:choose>
                </div>
            </div>
        </div>

        <!-- ── Attempt History ─────────────────────────────── -->
        <div class="col-md-6">
            <div class="card border-0 shadow-sm h-100">
                <div class="card-header bg-transparent fw-semibold">
                    <i class="bi bi-clock-history me-2 text-primary"></i>Attempt History
                </div>
                <div class="card-body p-0">
                    <c:choose>
                        <c:when test="${empty history}">
                            <p class="text-muted small p-3 mb-0">No attempts yet.</p>
                        </c:when>
                        <c:otherwise>
                            <div class="table-responsive" style="max-height:300px;overflow-y:auto">
                                <table class="table table-hover mb-0 align-middle small">
                                    <thead class="table-light sticky-top">
                                        <tr>
                                            <th>Quiz</th><th>Score</th>
                                            <th>Grade</th><th>Date</th><th></th>
                                        </tr>
                                    </thead>
                                    <tbody>
                                        <c:forEach var="a" items="${history}">
                                            <tr>
                                                <td>${a.quizTitle}</td>
                                                <td>${a.score}/${a.totalQ}
                                                    <span class="text-muted">(${a.percentage}%)</span>
                                                </td>
                                                <td>
                                                    <span class="badge
                                                        bg-${a.grade=='A'?'success':
                                                             a.grade=='B'?'primary':
                                                             a.grade=='C'?'warning':'danger'}">
                                                        ${a.grade}
                                                    </span>
                                                </td>
                                                <td class="text-muted">${a.submittedDateOnly}</td>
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

    <!-- ── Leaderboards ────────────────────────────────────── -->
    <div class="row g-4">

        <!-- Weekly -->
        <div class="col-md-6">
            <div class="card border-0 shadow-sm">
                <div class="card-header bg-transparent fw-semibold">
                    <i class="bi bi-calendar-week me-2 text-warning"></i>Weekly Leaderboard
                </div>
                <div class="card-body p-0">
                    <c:choose>
                        <c:when test="${empty weeklyBoard}">
                            <p class="text-muted small p-3 mb-0">No activity this week yet.</p>
                        </c:when>
                        <c:otherwise>
                            <ul class="list-group list-group-flush">
                                <c:forEach var="u" items="${weeklyBoard}">
                                    <li class="list-group-item d-flex justify-content-between
                                               align-items-center py-2">
                                        <div class="d-flex align-items-center gap-3">
                                            <span class="badge rounded-pill
                                                rank-${u.rank <= 3 ? u.rank : 'other'}
                                                ${u.rank > 3 ? 'bg-secondary' : ''}"
                                                  style="min-width:28px">
                                                #${u.rank}
                                            </span>
                                            <span class="fw-semibold small">${u.name}</span>
                                        </div>
                                        <span class="fw-bold text-warning">${u.weeklyScore} pts</span>
                                    </li>
                                </c:forEach>
                            </ul>
                        </c:otherwise>
                    </c:choose>
                </div>
            </div>
        </div>

        <!-- All-time -->
        <div class="col-md-6">
            <div class="card border-0 shadow-sm">
                <div class="card-header bg-transparent fw-semibold">
                    <i class="bi bi-trophy me-2 text-warning"></i>All-Time Leaderboard
                </div>
                <div class="card-body p-0">
                    <c:choose>
                        <c:when test="${empty leaderboard}">
                            <p class="text-muted small p-3 mb-0">No data yet.</p>
                        </c:when>
                        <c:otherwise>
                            <ul class="list-group list-group-flush">
                                <c:forEach var="u" items="${leaderboard}">
                                    <li class="list-group-item d-flex justify-content-between
                                               align-items-center py-2">
                                        <div class="d-flex align-items-center gap-3">
                                            <span class="badge rounded-pill
                                                ${u.rank == 1 ? 'rank-1' :
                                                  u.rank == 2 ? 'rank-2' :
                                                  u.rank == 3 ? 'rank-3' : 'bg-secondary'}"
                                                  style="min-width:28px">
                                                #${u.rank}
                                            </span>
                                            <div>
                                                <div class="fw-semibold small">${u.name}</div>
                                                <div class="text-muted" style="font-size:.75rem">
                                                    <i class="bi bi-award me-1"></i>${u.badgeCount} badges
                                                </div>
                                            </div>
                                        </div>
                                        <span class="fw-bold text-primary">${u.totalScore} pts</span>
                                    </li>
                                </c:forEach>
                            </ul>
                        </c:otherwise>
                    </c:choose>
                </div>
            </div>
        </div>
    </div>

</div>

<!-- ── Chart.js initialization ─────────────────────────────── -->
<script>
(function () {
    // Parse JSON data injected from servlet
    const trendData   = ${scoreTrendJson};
    const radarData   = ${topicStrengthJson};

    // ── Score Trend Line Chart ──────────────────────────────
    const trendCanvas = document.getElementById('scoreTrendChart');
    if (trendCanvas && trendData.length > 0) {
        new Chart(trendCanvas, {
            type: 'line',
            data: {
                labels: trendData.map(d => d.label),
                datasets: [{
                    label: 'Score %',
                    data:  trendData.map(d => d.percentage),
                    borderColor:     'rgba(13, 110, 253, 0.9)',
                    backgroundColor: 'rgba(13, 110, 253, 0.1)',
                    borderWidth: 2,
                    pointRadius: 5,
                    pointHoverRadius: 7,
                    fill: true,
                    tension: 0.3
                }]
            },
            options: {
                responsive: true,
                plugins: {
                    legend: { display: false },
                    tooltip: {
                        callbacks: {
                            title: (items) => trendData[items[0].dataIndex].quizTitle,
                            label: (item)  => ` Score: ${item.raw}%`
                        }
                    }
                },
                scales: {
                    y: {
                        min: 0, max: 100,
                        ticks: { callback: v => v + '%' }
                    }
                }
            }
        });
    }

    // ── Topic Radar Chart ───────────────────────────────────
    const radarCanvas = document.getElementById('radarChart');
    if (radarCanvas && radarData.length > 0) {
        new Chart(radarCanvas, {
            type: 'radar',
            data: {
                labels: radarData.map(d => d.categoryName),
                datasets: [{
                    label: 'Strength %',
                    data:  radarData.map(d => d.percentage),
                    borderColor:     'rgba(25, 135, 84, 0.9)',
                    backgroundColor: 'rgba(25, 135, 84, 0.15)',
                    borderWidth: 2,
                    pointRadius: 4
                }]
            },
            options: {
                responsive: true,
                plugins: { legend: { display: false } },
                scales: {
                    r: {
                        min: 0, max: 100,
                        ticks: {
                            stepSize: 25,
                            callback: v => v + '%'
                        }
                    }
                }
            }
        });
    }
})();
</script>

<%@ include file="/WEB-INF/views/common/footer.jsp" %>
