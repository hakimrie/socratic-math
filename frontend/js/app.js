// Main Application Orchestrator and Tab Switcher

function formatMathAndMarkdown(text) {
  if (!text) return '';

  // 1. Strip think blocks if any leaked into final text
  let cleaned = text.replace(/<think>[\s\S]*?<\/think>/gi, '').trim();

  // 2. Strip bracket section headers if echoed by the model (Indonesian & English)
  cleaned = cleaned.replace(/\[(?:Apresiasi\/Refleksi\s*Hangat|Petunjuk\/Klarifikasi\s*Langkah|Satu\s*Pertanyaan\s*Pemantik\s*Fokus|Praise|Warm\s*Reflection|Guiding\s*Step|Guiding\s*Question|Response|Tutor|Assistant)\]\s*/gi, '');

  // 3. Unpack LaTeX expressions trapped inside markdown backticks or codeblocks
  // e.g. `$10x + 5$` or ```latex $$...$$ ```
  cleaned = cleaned
    .replace(/```(?:latex|math|tex)?\s*([\s\S]+?)\s*```/gi, (match, inner) => {
      if (inner.includes('$') || inner.includes('\\frac') || inner.includes('\\sqrt') || inner.includes('\\times') || inner.includes('\\cdot')) {
        return inner.trim();
      }
      return match;
    })
    .replace(/`+(\$\$[\s\S]+?\$\$|\$[^\`\n\r]+?\$|\\\[[\s\S]+?\\\]|\\\([\s\S]+?\\\))`+/g, '$1');

  // 4. Normalize \[ \] to $$ and \( \) to $
  cleaned = cleaned
    .replace(/\\\[([\s\S]+?)\\\]/g, '$$$$$1$$$$')
    .replace(/\\\(([\s\S]+?)\\\)/g, '$$$1$$');

  const mathTokens = [];
  // 5. Protect Display math $$...$$
  let protectedText = cleaned.replace(/(\$\$[\s\S]+?\$\$)/g, (match) => {
    const placeholder = `MATHBLOCKTOKEN${mathTokens.length}TOKEN`;
    mathTokens.push(match);
    return placeholder;
  });

  // 6. Protect Inline math $...$ (avoiding escaped \$)
  protectedText = protectedText.replace(/(?<!\\)\$([^\$\n\r]+?)\$/g, (match) => {
    const placeholder = `MATHINLINETOKEN${mathTokens.length}TOKEN`;
    mathTokens.push(match);
    return placeholder;
  });

  // 7. Parse Markdown
  let html = typeof marked !== 'undefined' ? marked.parse(protectedText) : protectedText.replace(/\n/g, '<br/>');

  // 8. Restore math expressions
  html = html.replace(/MATH(BLOCK|INLINE)TOKEN(\d+)TOKEN/g, (match, type, idx) => {
    return mathTokens[parseInt(idx, 10)] || match;
  });

  return html;
}
window.formatMathAndMarkdown = formatMathAndMarkdown;

function renderMathInKaTeX(element) {
  if (!element || typeof katex === 'undefined') return;

  // 1. Prefer KaTeX official auto-render if available (traverses text nodes safely)
  if (typeof renderMathInElement === 'function') {
    try {
      renderMathInElement(element, {
        delimiters: [
          { left: '$$', right: '$$', display: true },
          { left: '\\[', right: '\\]', display: true },
          { left: '\\(', right: '\\)', display: false },
          { left: '$', right: '$', display: false }
        ],
        // Do NOT ignore code tags so that math wrapped in code by markdown still renders properly
        ignoredTags: ["script", "noscript", "style", "textarea", "annotation", "annotation-xml"],
        throwOnError: false
      });
      return;
    } catch (e) {
      console.warn("KaTeX auto-render warning:", e);
    }
  }

  // 2. High-fidelity Fallback regex
  try {
    // Display Math
    element.innerHTML = element.innerHTML
      .replace(/\$\$([\s\S]+?)\$\$/g, (match, tex) => {
        try { return katex.renderToString(tex.trim(), { displayMode: true, throwOnError: false }); }
        catch (e) { return match; }
      })
      .replace(/\\\[([\s\S]+?)\\\]/g, (match, tex) => {
        try { return katex.renderToString(tex.trim(), { displayMode: true, throwOnError: false }); }
        catch (e) { return match; }
      });

    // Inline Math
    element.innerHTML = element.innerHTML
      .replace(/\\\(([\s\S]+?)\\\)/g, (match, tex) => {
        try { return katex.renderToString(tex.trim(), { displayMode: false, throwOnError: false }); }
        catch (e) { return match; }
      })
      .replace(/(^|[^\\])\$([^\$\n\r]+?)\$/g, (match, prefix, tex) => {
        if (!tex.trim()) return match;
        try {
          return prefix + katex.renderToString(tex.trim(), { displayMode: false, throwOnError: false });
        } catch (e) {
          return match;
        }
      });
  } catch (err) {
    console.error("renderMathInKaTeX fallback error:", err);
  }
}
window.renderMathInKaTeX = renderMathInKaTeX;

document.addEventListener('DOMContentLoaded', async () => {
  // Navigation Tabs
  const navTabs = [
    { btnId: 'nav-btn-student', viewId: 'view-student' },
    { btnId: 'nav-btn-teacher', viewId: 'view-teacher' },
    { btnId: 'nav-btn-settings', viewId: 'view-settings' }
  ];

  function switchTab(targetViewId) {
    navTabs.forEach(tab => {
      const btn = document.getElementById(tab.btnId);
      const view = document.getElementById(tab.viewId);
      const isActive = tab.viewId === targetViewId;

      if (view) {
        view.classList.toggle('hidden', !isActive);
      }

      if (btn) {
        btn.classList.toggle('active', isActive);
      }
    });

    if (targetViewId === 'view-teacher' && window.TeacherDashboard) {
      window.TeacherDashboard.refreshAll();
    }
    if (targetViewId === 'view-student' && window.StudentApp) {
      setTimeout(() => window.StudentApp.resizeCanvas(), 80);
    }
  }

  navTabs.forEach(tab => {
    const btn = document.getElementById(tab.btnId);
    if (btn) {
      btn.addEventListener('click', () => switchTab(tab.viewId));
    }
  });

  // Model badge click jumps to settings
  const modelBadge = document.getElementById('active-model-badge');
  if (modelBadge) {
    modelBadge.addEventListener('click', () => switchTab('view-settings'));
  }

  // Keyboard shortcut: Alt+W to toggle Whiteboard
  window.addEventListener('keydown', (e) => {
    if (e.altKey && (e.key === 'w' || e.key === 'W')) {
      e.preventDefault();
      if (window.StudentApp && typeof window.StudentApp.toggleWhiteboard === 'function') {
        window.StudentApp.toggleWhiteboard();
      }
    }
    if (e.key === 'Escape') {
      const wbContainer = document.getElementById('whiteboard-panel');
      if (wbContainer && !wbContainer.classList.contains('hidden')) {
        if (window.StudentApp && typeof window.StudentApp.toggleWhiteboard === 'function') {
          window.StudentApp.toggleWhiteboard();
        } else {
          wbContainer.classList.add('hidden');
        }
      }
    }
  });

  // Auto-resize chat textarea
  const chatInput = document.getElementById('chat-input');
  if (chatInput) {
    chatInput.addEventListener('input', () => {
      chatInput.style.height = 'auto';
      chatInput.style.height = Math.min(chatInput.scrollHeight, 200) + 'px';
    });
  }

  // Initialize Submodules independently
  try {
    if (window.StudentApp) await window.StudentApp.init();
  } catch (err) {
    console.error('Error initializing StudentApp:', err);
  }

  try {
    if (window.SettingsManager) await window.SettingsManager.init();
  } catch (err) {
    console.error('Error initializing SettingsManager:', err);
  }

  try {
    if (window.TeacherDashboard) await window.TeacherDashboard.init();
  } catch (err) {
    console.error('Error initializing TeacherDashboard:', err);
  }
});
