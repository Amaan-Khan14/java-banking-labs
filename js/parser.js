// parser.js — Convert Markdown to HTML, extract exercises section
'use strict';

var Parser = (function () {

  function esc(s) {
    return s.replace(/&/g, '&amp;').replace(/</g, '&lt;').replace(/>/g, '&gt;');
  }

  // Java syntax highlighter — line-by-line so comments aren't double-processed
  function highlightJava(code) {
    return code.split('\n').map(function (line) {
      var escaped = esc(line);

      // Comment line
      if (/^\s*\/\//.test(line)) {
        if (/\/\/\s*TODO/.test(line)) {
          return '<span class="todo-mark">' + escaped + '</span>';
        }
        return '<span class="cmt">' + escaped + '</span>';
      }

      // Strings
      escaped = escaped.replace(/(&quot;[^&\n]*?&quot;)/g, '<span class="str">$1</span>');

      // Annotations
      escaped = escaped.replace(/(@\w+)/g, '<span class="ann">$1</span>');

      // Keywords
      escaped = escaped.replace(/\b(public|private|protected|static|final|class|interface|extends|implements|void|int|double|float|long|short|byte|char|boolean|new|return|if|else|for|while|do|switch|case|break|continue|try|catch|finally|throw|throws|import|package|abstract|super|this|true|false|null|instanceof|enum|var|record|sealed|permits|yield|synchronized|volatile|transient|native|default|non-sealed)\b/g,
        '<span class="kw">$1</span>');

      // Common types
      escaped = escaped.replace(/\b(String|System|Math|Arrays|ArrayList|List|Map|HashMap|LinkedHashMap|TreeMap|Set|HashSet|TreeSet|Object|Integer|Double|Float|Long|Scanner|PrintStream|Exception|RuntimeException|StringBuilder|ByteArrayOutputStream|Comparator|Predicate|Function|Consumer|Supplier|Optional|ConcurrentHashMap|CopyOnWriteArrayList|Thread|Runnable|Callable|Future|Executors|ExecutorService|CountDownLatch|Collections|UUID|LocalDate|BigDecimal|Pattern|Matcher|Stream)\b/g,
        '<span class="typ">$1</span>');

      // Numbers
      escaped = escaped.replace(/\b(\d+\.?\d*[fFdDlL]?)\b/g, '<span class="num">$1</span>');

      return escaped;
    }).join('\n');
  }

  function codeBlock(code, lang) {
    lang = lang || '';
    var highlighted = (lang === 'java') ? highlightJava(code) : esc(code);
    var id = 'cb-' + Math.random().toString(36).slice(2);
    return '<div class="code-block">' +
      '<div class="code-header">' +
        '<span class="code-lang">' + esc(lang || 'text') + '</span>' +
        '<button class="copy-btn" onclick="Parser.copyCode(\'' + id + '\')">Copy</button>' +
      '</div>' +
      '<div class="code-body"><pre id="' + id + '">' + highlighted + '</pre></div>' +
    '</div>';
  }

  function copyCode(id) {
    var el = document.getElementById(id);
    if (!el) return;
    navigator.clipboard.writeText(el.textContent).then(function () {
      var btn = el.closest('.code-block').querySelector('.copy-btn');
      if (btn) { btn.textContent = 'Copied!'; setTimeout(function () { btn.textContent = 'Copy'; }, 1800); }
    }).catch(function () {});
  }

  function inlineToHtml(s) {
    return s
      .replace(/`([^`]+)`/g, '<code>$1</code>')
      .replace(/\*\*([^*]+)\*\*/g, '<strong>$1</strong>')
      .replace(/\*([^*]+)\*/g, '<em>$1</em>')
      .replace(/\[([^\]]+)\]\(([^)]+)\)/g, '<a href="$2" target="_blank">$1</a>');
  }

  function parse(md) {
    var lines = md.split('\n');
    var htmlParts = [];
    var sections = [];
    var exercises = [];

    var inCode = false;
    var codeLang = '';
    var codeLines = [];
    var inTable = false;
    var tableLines = [];
    var inExSection = false;

    function flushTable() {
      if (tableLines.length < 2) { tableLines = []; inTable = false; return; }
      var html = '<table>';
      tableLines.forEach(function (row, i) {
        if (i === 1) return;
        var cells = row.split('|').filter(function (c, idx, arr) { return idx > 0 && idx < arr.length - 1; });
        var tag = i === 0 ? 'th' : 'td';
        html += '<tr>' + cells.map(function (c) { return '<' + tag + '>' + inlineToHtml(c.trim()) + '</' + tag + '>'; }).join('') + '</tr>';
      });
      html += '</table>';
      htmlParts.push(html);
      tableLines = [];
      inTable = false;
    }

    var exSectionCounter = 0;

    for (var i = 0; i < lines.length; i++) {
      var line = lines[i];

      // Fenced code block
      if (!inCode && line.match(/^```/)) {
        inCode = true;
        codeLang = line.slice(3).trim();
        codeLines = [];
        continue;
      }
      if (inCode) {
        if (line.match(/^```/)) {
          htmlParts.push(codeBlock(codeLines.join('\n'), codeLang));
          inCode = false; codeLines = []; codeLang = '';
        } else {
          codeLines.push(line);
        }
        continue;
      }

      // Table row
      if (line.match(/^\|/)) {
        inTable = true;
        tableLines.push(line);
        continue;
      }
      if (inTable) { flushTable(); }

      // HR
      if (line.match(/^---+$/)) { htmlParts.push('<hr>'); continue; }

      // Headings
      var h1 = line.match(/^#\s+(.*)/);
      var h2 = line.match(/^##\s+(.*)/);
      var h3 = line.match(/^###\s+(.*)/);
      var h4 = line.match(/^####\s+(.*)/);
      var h5 = line.match(/^#####\s+(.*)/);
      var h6 = line.match(/^######\s+(.*)/);

      if (h1) { continue; } // skip — title shown in header

      if (h2) {
        var h2text = h2[1].trim();
        var secId = 'sec-' + sections.length;
        inExSection = /practice exercises/i.test(h2text);
        if (!inExSection) {
          sections.push({ id: secId, label: h2text });
          htmlParts.push('__SECTION_START__' + secId + '__');
          htmlParts.push('<h2>' + inlineToHtml(esc(h2text)) + '</h2>');
          htmlParts.push('__SECTION_END__');
        }
        continue;
      }

      if (h3) {
        var h3text = h3[1].trim();
        if (inExSection) {
          exSectionCounter++;
          exercises.push({ id: '__group__' + exSectionCounter, label: h3text, isGroup: true });
        } else {
          htmlParts.push('<h3>' + inlineToHtml(esc(h3text)) + '</h3>');
        }
        continue;
      }

      if (h4) { htmlParts.push('<h4>' + inlineToHtml(esc(h4[1])) + '</h4>'); continue; }
      if (h5) { htmlParts.push('<h5>' + inlineToHtml(esc(h5[1])) + '</h5>'); continue; }
      if (h6) { htmlParts.push('<h6>' + inlineToHtml(esc(h6[1])) + '</h6>'); continue; }

      // Exercise line: **Exercise N.x**: ...
      var exMatch = line.match(/^\*\*Exercise\s+([\d.]+)\*\*:?\s*(.*)/);
      if (exMatch) {
        var exId = 'ex-' + exMatch[1].replace('.', '-');
        var exText = exMatch[2];
        while (i + 1 < lines.length && lines[i + 1] !== '' && !lines[i + 1].match(/^\*\*Exercise/) && !lines[i + 1].match(/^#/) && !lines[i + 1].match(/^```/)) {
          i++;
          exText += ' ' + lines[i];
        }
        exercises.push({ id: exId, label: '<strong>Exercise ' + exMatch[1] + '</strong>: ' + inlineToHtml(exText) });
        continue;
      }

      if (inExSection) continue;

      // Unordered list
      var ulMatch = line.match(/^[-*]\s+(.*)/);
      if (ulMatch) {
        var ulItems = [ulMatch[1]];
        while (i + 1 < lines.length && lines[i + 1].match(/^[-*]\s+/)) {
          i++;
          ulItems.push(lines[i].match(/^[-*]\s+(.*)/)[1]);
        }
        htmlParts.push('<ul>' + ulItems.map(function (it) { return '<li>' + inlineToHtml(it) + '</li>'; }).join('') + '</ul>');
        continue;
      }

      // Ordered list
      var olMatch = line.match(/^\d+\.\s+(.*)/);
      if (olMatch) {
        var olItems = [olMatch[1]];
        while (i + 1 < lines.length && lines[i + 1].match(/^\d+\.\s+/)) {
          i++;
          olItems.push(lines[i].match(/^\d+\.\s+(.*)/)[1]);
        }
        htmlParts.push('<ol>' + olItems.map(function (it) { return '<li>' + inlineToHtml(it) + '</li>'; }).join('') + '</ol>');
        continue;
      }

      // Blank line
      if (line.trim() === '') { continue; }

      // Paragraph
      htmlParts.push('<p>' + inlineToHtml(line) + '</p>');
    }

    if (inTable) flushTable();
    if (inCode) htmlParts.push(codeBlock(codeLines.join('\n'), codeLang));

    return {
      rawHtml: htmlParts.join('\n'),
      sections: sections,
      exercises: exercises
    };
  }

  return { parse: parse, highlightJava: highlightJava, codeBlock: codeBlock, copyCode: copyCode };
})();
