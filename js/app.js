// app.js — init, hash router, theme toggle
'use strict';

(function () {

  // ── Router ──────────────────────────────────────────────

  function route() {
    var hash = window.location.hash || '';
    var labMatch = hash.match(/^#\/(lab\d{2})$/);
    if (labMatch) {
      Renderer.renderLab(labMatch[1]);
      Renderer.buildSidebar(labMatch[1]);
    } else {
      // Show welcome screen
      var content = document.getElementById('content');
      content.innerHTML = _welcomeHtml();
      document.getElementById('page-title').textContent = 'Banking Java Labs';
      Renderer.buildSidebar(null);
    }
  }

  function _welcomeHtml() {
    return '<div class="welcome-screen">' +
      '<div class="welcome-hero">' +
        '<div class="welcome-badge">HSBC Engineering Track</div>' +
        '<h2 class="welcome-title">Banking <span class="gradient-text">Java Labs</span></h2>' +
        '<p class="welcome-subtitle">Master Java through real-world banking scenarios — inheritance, interfaces, collections, lambdas, and modern Java.</p>' +
        '<div class="welcome-features">' +
          '<div class="feature-card">' +
            '<span class="feature-icon">&#128214;</span>' +
            '<span class="feature-title">Tutorial</span>' +
            '<span class="feature-desc">Step-by-step explanations</span>' +
          '</div>' +
          '<div class="feature-card">' +
            '<span class="feature-icon">&#9997;</span>' +
            '<span class="feature-title">Exercises</span>' +
            '<span class="feature-desc">Practice with progress tracking</span>' +
          '</div>' +
          '<div class="feature-card">' +
            '<span class="feature-icon">&#128274;</span>' +
            '<span class="feature-title">Source Code</span>' +
            '<span class="feature-desc">Instructor-locked solutions</span>' +
          '</div>' +
        '</div>' +
      '</div>' +
    '</div>';
  }

  // ── Sidebar click delegation ────────────────────────────

  function initSidebarClicks() {
    document.getElementById('lab-list').addEventListener('click', function (e) {
      var item = e.target.closest('.lab-item');
      if (!item) return;
      e.preventDefault();
      var labId = item.getAttribute('data-lab');
      window.location.hash = '#/' + labId;
    });
  }

  // ── Mobile menu toggle ──────────────────────────────────

  function initMenuToggle() {
    var btn = document.getElementById('menu-toggle');
    var sidebar = document.getElementById('sidebar');
    if (!btn || !sidebar) return;
    btn.addEventListener('click', function () {
      sidebar.classList.toggle('open');
    });
    document.getElementById('lab-list').addEventListener('click', function () {
      sidebar.classList.remove('open');
    });
  }

  // ── Theme toggle ────────────────────────────────────────

  function initThemeToggle() {
    var btn = document.getElementById('theme-toggle');
    if (!btn) return;

    // Restore saved theme
    var saved = localStorage.getItem('banking-java-theme');
    if (saved) {
      document.documentElement.setAttribute('data-theme', saved);
    }

    btn.addEventListener('click', function () {
      var current = document.documentElement.getAttribute('data-theme');
      var next = current === 'dark' ? 'light' : 'dark';
      document.documentElement.setAttribute('data-theme', next);
      localStorage.setItem('banking-java-theme', next);
    });
  }

  // ── Init ────────────────────────────────────────────────

  function init() {
    initThemeToggle();
    Renderer.buildSidebar(null);
    initSidebarClicks();
    initMenuToggle();
    window.addEventListener('hashchange', route);
    route();
  }

  if (document.readyState === 'loading') {
    document.addEventListener('DOMContentLoaded', init);
  } else {
    init();
  }

})();
