<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="${quizTitle}"/>
<%@ include file="/WEB-INF/views/common/header.jsp" %>
<%@ include file="/WEB-INF/views/common/navbar.jsp" %>

<div class="container py-4">

    <!-- Header bar: title + timer -->
    <div class="d-flex justify-content-between align-items-center mb-4">
        <h5 class="fw-bold mb-0">
            <i class="bi bi-pencil-square me-2 text-primary"></i>${quizTitle}
        </h5>
        <div class="d-flex align-items-center gap-3">
            <span class="text-muted small">
                <i class="bi bi-list-ol me-1"></i>${questions.size()} questions
            </span>
            <!-- Live streak counter (updated by JS after submit) -->
            <span id="streakBadge" class="badge bg-warning text-dark d-none">
                <i class="bi bi-fire me-1"></i><span id="streakCount">0</span> streak
            </span>
            <div id="quizTimer" class="text-success">
                <i class="bi bi-clock me-1"></i><span id="timerDisplay">--:--</span>
            </div>
        </div>
    </div>

    <!-- Progress bar -->
    <div class="progress mb-4" style="height:6px">
        <div class="progress-bar bg-primary" id="progressBar" style="width:0%"></div>
    </div>

    <!-- Quiz Form -->
    <form id="quizForm" method="post"
          action="${pageContext.request.contextPath}/quiz/submit">
        <input type="hidden" name="attemptId" value="${attemptId}"/>
        <input type="hidden" name="timedOut"  id="timedOutFlag" value="false"/>

        <c:forEach var="q" items="${questions}" varStatus="loop">
            <div class="card border-0 shadow-sm mb-4" id="q${q.id}">
                <div class="card-body">

                    <!-- Question header -->
                    <div class="d-flex justify-content-between align-items-start mb-3">
                        <span class="badge bg-secondary">Q${loop.index + 1}</span>
                        <div class="d-flex gap-2">
                            <span class="badge bg-light text-dark border">${q.typeLabel}</span>
                            <span class="badge bg-${q.difficulty == 1 ? 'success' :
                                                    q.difficulty == 2 ? 'warning' : 'danger'}">
                                ${q.difficulty == 1 ? 'Easy' : q.difficulty == 2 ? 'Medium' : 'Hard'}
                            </span>
                        </div>
                    </div>

                    <p class="fw-semibold mb-3">${q.text}</p>

                    <!-- MCQ Options -->
                    <c:if test="${q.type == 'mcq'}">
                        <div class="d-grid gap-2">
                            <c:forEach var="opt" items="${q.shuffledOptions}">
                                <button type="button"
                                        class="btn btn-outline-secondary option-btn"
                                        data-qid="${q.id}"
                                        data-val="${opt.key}"
                                        onclick="selectOption(this)">
                                    <span class="badge bg-secondary me-2">${opt.key}</span>
                                    ${opt.text}
                                </button>
                            </c:forEach>
                        </div>
                        <input type="hidden" name="answer_${q.id}" id="ans_${q.id}"/>
                    </c:if>

                    <!-- True / False -->
                    <c:if test="${q.type == 'true_false'}">
                        <div class="d-flex gap-3">
                            <button type="button"
                                    class="btn btn-outline-success option-btn flex-fill"
                                    data-qid="${q.id}" data-val="true"
                                    onclick="selectOption(this)">
                                <i class="bi bi-check-circle me-2"></i>True
                            </button>
                            <button type="button"
                                    class="btn btn-outline-danger option-btn flex-fill"
                                    data-qid="${q.id}" data-val="false"
                                    onclick="selectOption(this)">
                                <i class="bi bi-x-circle me-2"></i>False
                            </button>
                        </div>
                        <input type="hidden" name="answer_${q.id}" id="ans_${q.id}"/>
                    </c:if>

                    <!-- Fill in the blank -->
                    <c:if test="${q.type == 'fill_blank'}">
                        <input type="text" name="answer_${q.id}"
                               class="form-control" placeholder="Type your answer…"
                               oninput="updateProgress()"/>
                    </c:if>

                    <!-- Hint button -->
                    <div class="mt-3 d-flex align-items-center gap-2">
                        <button type="button"
                                class="btn btn-sm btn-outline-warning hint-btn"
                                data-qid="${q.id}"
                                onclick="useHint(this, '${q.id}')">
                            <i class="bi bi-lightbulb me-1"></i>Hint (-1 mark)
                        </button>
                        <span class="text-muted small hint-text-${q.id}" style="display:none">
                            💡 Hint used — 1 mark deducted if correct.
                        </span>
                        <input type="hidden" name="hint_${q.id}" id="hint_${q.id}" value="false"/>
                    </div>

                </div>
            </div>
        </c:forEach>

        <!-- Submit button -->
        <div class="d-grid mt-2 mb-5">
            <button type="button" class="btn btn-success btn-lg fw-semibold"
                    onclick="confirmSubmit()">
                <i class="bi bi-send-check me-2"></i>Submit Quiz
            </button>
        </div>
    </form>
</div>

<script>
// ── Timer ─────────────────────────────────────────────────────
const TIME_LIMIT = ${timeLimitSec};
const START_MS   = ${startTime};
let   remaining  = TIME_LIMIT - Math.floor((Date.now() - START_MS) / 1000);

function tick() {
    if (remaining <= 0) {
        document.getElementById('timedOutFlag').value = 'true';
        document.getElementById('quizForm').submit();
        return;
    }
    const m = String(Math.floor(remaining / 60)).padStart(2, '0');
    const s = String(remaining % 60).padStart(2, '0');
    document.getElementById('timerDisplay').textContent = m + ':' + s;

    const timerEl = document.getElementById('quizTimer');
    timerEl.className = remaining <= 60
        ? 'text-danger fs-5 fw-bold'
        : 'text-success fs-5 fw-bold';

    remaining--;
}
tick();
setInterval(tick, 1000);

// ── Option selection ──────────────────────────────────────────
function selectOption(btn) {
    const qid = btn.dataset.qid;
    // Deselect all siblings for this question
    document.querySelectorAll(`.option-btn[data-qid="${qid}"]`).forEach(b => {
        b.classList.remove('selected', 'btn-primary', 'btn-success', 'btn-danger');
        // Restore original outline class based on data-val
        if (b.dataset.val === 'true') {
            b.classList.add('btn-outline-success');
        } else if (b.dataset.val === 'false') {
            b.classList.add('btn-outline-danger');
        } else {
            b.classList.add('btn-outline-secondary');
        }
    });
    // Highlight selected
    btn.classList.remove('btn-outline-secondary', 'btn-outline-success', 'btn-outline-danger');
    btn.classList.add('selected', 'btn-primary');
    // Set hidden input value
    document.getElementById('ans_' + qid).value = btn.dataset.val;
    updateProgress();
}

// ── Progress bar ──────────────────────────────────────────────
const TOTAL = ${questions.size()};
function updateProgress() {
    let answered = 0;
    document.querySelectorAll('.option-btn.selected').forEach(() => answered++);
    // Also count fill-blank inputs with values
    document.querySelectorAll('input[name^="answer_"]').forEach(inp => {
        if (inp.type === 'text' && inp.value.trim()) answered++;
    });
    const pct = Math.min(100, Math.round((answered / TOTAL) * 100));
    document.getElementById('progressBar').style.width = pct + '%';
}

// ── Streak tracker (visual only — actual badge awarded server-side) ──
let currentStreak = 0;
function updateStreak(correct) {
    if (correct) {
        currentStreak++;
    } else {
        currentStreak = 0;
    }
    const badge = document.getElementById('streakBadge');
    const count = document.getElementById('streakCount');
    if (currentStreak >= 2) {
        badge.classList.remove('d-none');
        count.textContent = currentStreak;
        if (currentStreak >= 5) {
            badge.className = 'badge bg-danger text-white';
        } else {
            badge.className = 'badge bg-warning text-dark';
        }
    } else {
        badge.classList.add('d-none');
    }
}

// ── Hint system ───────────────────────────────────────────────
function useHint(btn, qid) {
    if (btn.disabled) return;
    btn.disabled = true;
    btn.classList.add('shake');
    document.getElementById('hint_' + qid).value = 'true';

    const hintText = document.querySelector('.hint-text-' + qid);
    hintText.style.display = 'inline';

    setTimeout(() => btn.classList.remove('shake'), 400);
}

// ── Submit confirmation ───────────────────────────────────────
function confirmSubmit() {
    let unanswered = 0;
    // Check hidden inputs for MCQ/TrueFalse
    document.querySelectorAll('input[id^="ans_"]').forEach(inp => {
        if (!inp.value) unanswered++;
    });
    // Check text inputs for fill-blank
    document.querySelectorAll('input[type="text"][name^="answer_"]').forEach(inp => {
        if (!inp.value.trim()) unanswered++;
    });
    const msg = unanswered > 0
        ? `You have ${unanswered} unanswered question(s). Submit anyway?`
        : 'Submit the quiz now? You cannot change answers after submission.';
    if (confirm(msg)) {
        document.getElementById('quizForm').submit();
    }
}
</script>

<%@ include file="/WEB-INF/views/common/footer.jsp" %>
