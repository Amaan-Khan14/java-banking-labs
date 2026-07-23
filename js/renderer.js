// renderer.js — build sidebar, lab page, wire checkboxes, password gate
'use strict';

var Renderer = (function () {

  var UNLOCK_KEY = 'banking-java-unlocked';
  var PASSWORD = 'instructor2026';

  // ── Sidebar ─────────────────────────────────────────────

  function buildSidebar(activeLab) {
    var labs = Loader.getAllLabs();
    var html = '';
    var currentPhase = '';

    labs.forEach(function (lab) {
      if (lab.phase !== currentPhase) {
        currentPhase = lab.phase;
        html += '<div class="phase-heading">' + currentPhase + '</div>';
      }
      var status = Progress.getLabStatus(lab.id, lab.sectionCount || 0, lab.exerciseCount || 0);
      var dotClass = status === 'complete' ? 'complete' : status === 'started' ? 'started' : '';
      var activeClass = lab.id === activeLab ? ' active' : '';
      var pct = Progress.getLabPercent(lab.id, lab.sectionCount || 0, lab.exerciseCount || 0);
      var pctStr = pct > 0 ? pct + '%' : '';
      html += '<a class="lab-item' + activeClass + '" href="#/' + lab.id + '" data-lab="' + lab.id + '">' +
        '<span class="lab-dot ' + dotClass + '"></span>' +
        '<span class="lab-item-text">Lab ' + String(lab.num).padStart(2, '0') + ': ' + lab.title + '</span>' +
        (pctStr ? '<span class="lab-item-pct">' + pctStr + '</span>' : '') +
      '</a>';
    });

    document.getElementById('lab-list').innerHTML = html;
    updateOverallProgress();
  }

  function updateOverallProgress() {
    var labs = Loader.getAllLabs();
    var pct = Progress.getOverallPercent(labs);
    var fill = document.getElementById('overall-bar-fill');
    var label = document.getElementById('overall-label');
    if (fill) fill.style.width = pct + '%';
    if (label) label.textContent = pct + '% complete';
  }

  // ── Lab page ────────────────────────────────────────────

  function renderLab(labId) {
    var content = document.getElementById('content');
    var meta = Loader.getLabMeta(labId);
    if (!meta) {
      content.innerHTML = '<div class="error-msg">Lab not found: ' + labId + '</div>';
      return;
    }

    document.getElementById('page-title').textContent =
      'Lab ' + String(meta.num).padStart(2, '0') + ': ' + meta.title;

    content.innerHTML = '<div id="lab-page"><p style="color:var(--text-dim)">Loading...</p></div>';

    // Load MD + skeleton + solution files in parallel
    Promise.all([Loader.loadMd(labId), Loader.loadJavaFiles(labId), Loader.loadSolutionFiles(labId)])
      .then(function (results) {
        var md = results[0];
        var skeletonFiles = results[1];
        var solutionFiles = results[2];
        var parsed = Parser.parse(md);

        meta.sectionCount = parsed.sections.length;
        meta.exerciseCount = parsed.exercises.filter(function (e) { return !e.isGroup; }).length;

        var page = document.getElementById('lab-page');
        if (!page) return;

        page.innerHTML =
          _buildHeader(meta) +
          _buildProgressBar(labId, meta) +
          _buildTabs() +
          '<div id="tab-tutorial" class="tab-panel active">' +
            _buildTutorial(labId, parsed) +
          '</div>' +
          '<div id="tab-exercises" class="tab-panel">' +
            _buildExercises(labId, parsed.exercises) +
          '</div>' +
          '<div id="tab-code" class="tab-panel">' +
            _buildCode(skeletonFiles, solutionFiles, meta) +
          '</div>';

        _wireTabButtons();
        _wireCheckboxes(labId, meta);
        _wirePasswordGate();
        buildSidebar(labId);
      })
      .catch(function (err) {
        var page = document.getElementById('lab-page');
        if (page) page.innerHTML = '<div class="error-msg">Error loading lab: ' + err.message + '</div>';
      });
  }

  // ── Private builders ────────────────────────────────────

  function _buildHeader(meta) {
    var mainClassName = meta.mainFile.replace('.java', '');
    var testClassName = meta.testFile.replace('.java', '');
    var pkg = meta.pkg;

    // JDK commands
    var compileCmd = 'javac -d out ' + meta.domainFiles.concat([meta.mainFile, meta.testFile]).join(' ');
    var runCmd = 'java -cp out com.banking.tests.' + testClassName;

    // Maven commands
    var mvnRun = 'mvn exec:java -Dexec.mainClass="com.banking.labs.' + pkg + '.' + mainClassName + '"';
    var mvnTest = 'mvn exec:java -Dexec.mainClass="com.banking.tests.' + testClassName + '"';

    return '<div class="lab-header">' +
      '<h2>Lab ' + String(meta.num).padStart(2, '0') + ': ' + meta.title + '</h2>' +
      '<div class="lab-meta">' +
        '<code class="run-cmd">JDK: ' + runCmd + '</code>' +
        '<code class="run-cmd">Maven: ' + mvnTest + '</code>' +
      '</div>' +
    '</div>';
  }

  function _buildProgressBar(labId, meta) {
    var pct = Progress.getLabPercent(labId, meta.sectionCount || 0, meta.exerciseCount || 0);
    return '<div class="lab-progress-wrap">' +
      '<div class="lab-progress-label">' +
        '<span>Lab Progress</span>' +
        '<span id="lab-pct-label">' + pct + '%</span>' +
      '</div>' +
      '<div class="lab-progress-bar">' +
        '<div class="lab-progress-fill" id="lab-progress-fill" style="width:' + pct + '%"></div>' +
      '</div>' +
    '</div>';
  }

  function _buildTabs() {
    return '<div class="tabs">' +
      '<button class="tab-btn active" data-tab="tutorial">&#128214; Tutorial</button>' +
      '<button class="tab-btn" data-tab="exercises">&#9997; Exercises</button>' +
      '<button class="tab-btn" data-tab="code">&#128187; Source Code</button>' +
    '</div>';
  }

  function _buildTutorial(labId, parsed) {
    var data = Progress.getLabData(labId);
    var raw = parsed.rawHtml;
    var sectionRegex = /__SECTION_START__([^_]+)__\n([\s\S]*?)__SECTION_END__/g;

    var result = raw.replace(sectionRegex, function (_, secId, body) {
      var sec = parsed.sections.find(function (s) { return s.id === secId; });
      var label = sec ? sec.label : secId;
      var checked = data.sections[secId] ? 'checked' : '';
      var bodyClass = data.sections[secId] ? ' checked' : '';
      return '<div class="tutorial-section">' +
        '<input type="checkbox" class="section-check" data-secid="' + secId + '" ' + checked + ' title="Mark section complete">' +
        '<div class="section-body' + bodyClass + '">' + body + '</div>' +
      '</div>';
    });

    return '<div class="tutorial-content">' + result + '</div>';
  }

  function _buildExercises(labId, exercises) {
    if (!exercises || exercises.length === 0) {
      return '<p style="color:var(--text-dim)">No exercises found for this lab.</p>';
    }
    var data = Progress.getLabData(labId);
    var html = '';
    exercises.forEach(function (ex) {
      if (ex.isGroup) {
        html += '<div class="ex-section-title">' + ex.label + '</div>';
        return;
      }
      var checked = data.exercises[ex.id] ? 'checked' : '';
      var doneClass = data.exercises[ex.id] ? ' exercise-done' : '';
      html += '<div class="exercise-item' + doneClass + '" id="wrap-' + ex.id + '">' +
        '<input type="checkbox" class="ex-check" data-exid="' + ex.id + '" ' + checked + '>' +
        '<label class="ex-label">' + ex.label + '</label>' +
      '</div>';
    });
    return html;
  }

  function _buildCode(skeletonFiles, solutionFiles, meta) {
    if (!skeletonFiles || skeletonFiles.length === 0) {
      return '<div class="error-msg">Could not load source files.</div>';
    }

    var unlocked = sessionStorage.getItem(UNLOCK_KEY) === 'true';
    var html = '';

    html += '<div class="ex-section-title">Student Skeleton (edit these)</div>';
    html += _renderFileGroup(skeletonFiles, false);

    if (unlocked && solutionFiles && solutionFiles.length > 0) {
      html += '<div class="solution-divider"><span>Solutions (Instructor)</span></div>';
      html += _renderFileGroup(solutionFiles, true);
    } else {
      html += _buildPasswordGate();
    }

    return html;
  }

  function _renderFileGroup(files, isSolution) {
    var appFiles = files.filter(function (f) { return !f.isTest && !f.isDomain; });
    var domainFiles = files.filter(function (f) { return f.isDomain; });
    var testFiles = files.filter(function (f) { return f.isTest; });

    var html = '';

    function addFile(f, label) {
      var labelHtml = '<span class="file-name' + (isSolution ? ' solution-tag' : '') + '">' + esc(label || f.name) + '</span>';
      html += '<div class="file-block">' + labelHtml + Parser.codeBlock(f.code, 'java') + '</div>';
    }

    appFiles.forEach(function (f) { addFile(f, f.name); });
    if (domainFiles.length) {
      domainFiles.forEach(function (f) { addFile(f); });
    }
    if (testFiles.length) {
      testFiles.forEach(function (f) { addFile(f, f.name + ' (read only)'); });
    }
    return html;
  }

  function _buildPasswordGate() {
    return '<div class="password-gate" id="password-gate">' +
      '<div class="lock-icon">&#128274;</div>' +
      '<h3>Solutions Locked</h3>' +
      '<p>Enter the instructor password to reveal complete solution files for this lab.</p>' +
      '<input type="password" class="password-input" id="pw-input" placeholder="Password" autocomplete="off">' +
      '<button class="unlock-btn" id="pw-unlock-btn">Unlock Solutions</button>' +
      '<div class="password-error" id="pw-error"></div>' +
    '</div>';
  }

  // ── Wiring ──────────────────────────────────────────────

  function _wireTabButtons() {
    var btns = document.querySelectorAll('.tab-btn');
    btns.forEach(function (btn) {
      btn.addEventListener('click', function () {
        btns.forEach(function (b) { b.classList.remove('active'); });
        btn.classList.add('active');
        var tabId = btn.getAttribute('data-tab');
        document.querySelectorAll('.tab-panel').forEach(function (p) { p.classList.remove('active'); });
        var panel = document.getElementById('tab-' + tabId);
        if (panel) panel.classList.add('active');
      });
    });
  }

  function _wireCheckboxes(labId, meta) {
    document.querySelectorAll('.section-check').forEach(function (cb) {
      cb.addEventListener('change', function () {
        var secId = cb.getAttribute('data-secid');
        Progress.setSectionChecked(labId, secId, cb.checked);
        var body = cb.nextElementSibling;
        if (body) body.classList.toggle('checked', cb.checked);
        _updateLabProgressBar(labId, meta);
        buildSidebar(labId);
      });
    });

    document.querySelectorAll('.ex-check').forEach(function (cb) {
      cb.addEventListener('change', function () {
        var exId = cb.getAttribute('data-exid');
        Progress.setExerciseChecked(labId, exId, cb.checked);
        var wrap = document.getElementById('wrap-' + exId);
        if (wrap) wrap.classList.toggle('exercise-done', cb.checked);
        _updateLabProgressBar(labId, meta);
        buildSidebar(labId);
      });
    });
  }

  function _wirePasswordGate() {
    var gate = document.getElementById('password-gate');
    if (!gate) return;

    var input = document.getElementById('pw-input');
    var btn = document.getElementById('pw-unlock-btn');
    var errEl = document.getElementById('pw-error');

    function attemptUnlock() {
      var val = input.value.trim();
      if (val === PASSWORD) {
        sessionStorage.setItem(UNLOCK_KEY, 'true');
        // Re-render the current lab to show solutions
        var hash = window.location.hash || '';
        var labMatch = hash.match(/^#\/(lab\d{2})$/);
        if (labMatch) renderLab(labMatch[1]);
      } else {
        errEl.textContent = 'Incorrect password. Please try again.';
        input.value = '';
        input.focus();
      }
    }

    btn.addEventListener('click', attemptUnlock);
    input.addEventListener('keydown', function (e) {
      if (e.key === 'Enter') attemptUnlock();
    });
  }

  function _updateLabProgressBar(labId, meta) {
    var pct = Progress.getLabPercent(labId, meta.sectionCount || 0, meta.exerciseCount || 0);
    var fill = document.getElementById('lab-progress-fill');
    var label = document.getElementById('lab-pct-label');
    if (fill) fill.style.width = pct + '%';
    if (label) label.textContent = pct + '%';
  }

  function esc(s) {
    return s.replace(/&/g, '&amp;').replace(/</g, '&lt;').replace(/>/g, '&gt;');
  }

  return { buildSidebar: buildSidebar, renderLab: renderLab };
})();
