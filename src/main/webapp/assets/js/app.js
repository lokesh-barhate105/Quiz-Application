/* ============================================================
   QuizPlatform — Global JS
   ============================================================ */

// ── Dark / Light Mode Toggle ──────────────────────────────────
(function () {
    const html   = document.documentElement;
    const btn    = document.getElementById('themeToggle');
    const stored = localStorage.getItem('theme') || 'light';

    html.setAttribute('data-bs-theme', stored);
    updateIcon(stored);

    if (btn) {
        btn.addEventListener('click', () => {
            const current = html.getAttribute('data-bs-theme');
            const next    = current === 'dark' ? 'light' : 'dark';
            html.setAttribute('data-bs-theme', next);
            localStorage.setItem('theme', next);
            updateIcon(next);

            // Persist to server session via fetch (optional)
            fetch(`${getContextPath()}/api/theme?mode=${next}`, { method: 'POST' })
                .catch(() => {}); // silent fail
        });
    }

    function updateIcon(theme) {
        if (!btn) return;
        btn.querySelector('i').className =
            theme === 'dark' ? 'bi bi-sun-fill' : 'bi bi-moon-stars-fill';
    }
})();

// ── Context path helper ───────────────────────────────────────
function getContextPath() {
    return window.location.pathname.split('/').slice(0, 2).join('/');
}

// ── Auto-dismiss alerts after 4 seconds ──────────────────────
document.querySelectorAll('.alert.alert-success, .alert.alert-info').forEach(el => {
    setTimeout(() => {
        const bsAlert = bootstrap.Alert.getOrCreateInstance(el);
        bsAlert.close();
    }, 4000);
});

// ── Confirm delete dialogs ────────────────────────────────────
document.querySelectorAll('[data-confirm]').forEach(el => {
    el.addEventListener('click', function (e) {
        if (!confirm(this.dataset.confirm || 'Are you sure?')) {
            e.preventDefault();
        }
    });
});
