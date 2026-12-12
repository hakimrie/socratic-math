// Main Application Orchestrator, Streaming-Safe Math Parser, TTS & Toast System

// True when served from serverless static Firebase Hosting (*.web.app / *.firebaseapp.com)
window.isStaticFirebaseHosting = function isStaticFirebaseHosting() {
  return /\.(web\.app|firebaseapp\.com)$/i.test(window.location.hostname || '');
};

// Configure Marked.js to preserve single newlines (breaks: true) in chat dialogues
function ensureMarkedBreaksConfigured() {
  if (typeof marked !== 'undefined' && !marked.__breaksConfigured) {
    if (typeof marked.use === 'function') {
      marked.use({ breaks: true, gfm: true });
    } else if (typeof marked.setOptions === 'function') {
      marked.setOptions({ breaks: true, gfm: true });
    }
    marked.__breaksConfigured = true;
  }
}
ensureMarkedBreaksConfigured();

function escapeHtml(str) {
  return String(str)
    .replace(/&/g, '&amp;')
    .replace(/</g, '&lt;')
    .replace(/>/g, '&gt;');
}

function formatMathAndMarkdown(text, isStreaming = false, highlightQuestion = false) {
  if (!text) return '';

  // 1. Strip think blocks if any leaked into final text (including unclosed think tags while streaming)
  let cleaned = text
    .replace(/<think>[\s\S]*?<\/think>/gi, '')
    .replace(/<think>[\s\S]*$/gi, '')
    .trim();

  // 2. Strip bracket section headers if echoed by the model (Indonesian & English)
  cleaned = cleaned.replace(/\[(?:Apresiasi\/Refleksi\s*Hangat|Petunjuk\/Klarifikasi\s*Langkah|Satu\s*Pertanyaan\s*Pemantik\s*Fokus|Praise|Warm\s*Reflection|Guiding\s*Step|Guiding\s*Question|Response|Tutor|Assistant)\]\s*/gi, '');

  // 3. Unpack LaTeX expressions trapped inside markdown backticks or codeblocks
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

  // 5. Graceful Streaming Math Tail Protection:
  // If actively streaming and the trailing expression has an unclosed $$ or $,
  // hold the incomplete math in a clean preview badge so KaTeX doesn't thrash or flash raw tokens.
  let streamingTailHtml = '';
  if (isStreaming) {
    const doubleDollarParts = cleaned.split('$$');
    if (doubleDollarParts.length % 2 === 0) {
      // Unclosed $$ block at the end
      const unclosedMath = doubleDollarParts.pop();
      cleaned = doubleDollarParts.join('$$');
      streamingTailHtml = `<div class="math-streaming-preview my-1.5 px-3 py-1.5 rounded-lg bg-blue-50/80 border border-blue-200/80 text-xs font-mono text-blue-800 flex items-center gap-2"><span class="w-1.5 h-1.5 rounded-full bg-blue-600 animate-pulse"></span><span>Merangkai rumus: <code>${escapeHtml(unclosedMath.trim())}</code></span></div>`;
    } else {
      // Check unclosed single $ on the last line
      const lastNewlineIdx = cleaned.lastIndexOf('\n');
      const lastLine = lastNewlineIdx >= 0 ? cleaned.slice(lastNewlineIdx + 1) : cleaned;
      const singleDollarMatches = lastLine.replace(/\$\$[\s\S]*?\$\$/g, '').match(/(?<!\\)\$/g);
      if (singleDollarMatches && singleDollarMatches.length % 2 === 1) {
        const lastDollarIdx = cleaned.lastIndexOf('$');
        const unclosedInline = cleaned.slice(lastDollarIdx + 1);
        cleaned = cleaned.slice(0, lastDollarIdx);
        streamingTailHtml = ` <span class="inline-flex items-center gap-1 px-2 py-0.5 rounded bg-blue-50 text-blue-800 font-mono text-xs border border-blue-200">${escapeHtml(unclosedInline)}<span class="typing-cursor"></span></span>`;
      }
    }
  }

  const mathTokens = [];
  // 6. Protect Display math $$...$$
  let protectedText = cleaned.replace(/(\$\$[\s\S]+?\$\$)/g, (match) => {
    const placeholder = `MATHBLOCKTOKEN${mathTokens.length}TOKEN`;
    mathTokens.push(match);
    return placeholder;
  });

  // 7. Protect Inline math $...$ (avoiding escaped \$)
  protectedText = protectedText.replace(/(?<!\\)\$([^\$\n\r]+?)\$/g, (match) => {
    const placeholder = `MATHINLINETOKEN${mathTokens.length}TOKEN`;
    mathTokens.push(match);
    return placeholder;
  });

  // 8. Parse Markdown (with breaks: true to preserve user & tutor newlines)
  ensureMarkedBreaksConfigured();
  let html = typeof marked !== 'undefined' ? marked.parse(protectedText) : protectedText.replace(/\n/g, '<br/>');

  // 9. If completed assistant turn, visually elevate the trailing Socratic Guiding Question
  if (highlightQuestion && !isStreaming) {
    const pCount = (html.match(/<p>/gi) || []).length;
    if (pCount >= 2) {
      html = html.replace(/<p>([\s\S]*?\?(?:<\/strong>|<\/em>)?\s*)<\/p>\s*$/i, (match, inner) => {
        return `<div class="socratic-question-callout"><div class="text-[11px] font-bold uppercase tracking-wider text-emerald-800 mb-1 flex items-center gap-1.5"><span>🧭</span> <span>Pertanyaan Pemantik untuk Kamu</span></div><div>${inner}</div></div>`;
      });
    } else if (pCount === 1) {
      // Single paragraph: split the final question sentence if preceded by a statement sentence (. or !)
      html = html.replace(/^(\s*<p>)([\s\S]+?[.!])\s+([^.!?\n][\s\S]*?\?(?:<\/strong>|<\/em>)?\s*)(<\/p>\s*)$/i, (match, openP, prefixSentences, questionSentence, closeP) => {
        return `${openP}${prefixSentences}</p><div class="socratic-question-callout"><div class="text-[11px] font-bold uppercase tracking-wider text-emerald-800 mb-1 flex items-center gap-1.5"><span>🧭</span> <span>Pertanyaan Pemantik untuk Kamu</span></div><div>${questionSentence}</div></div>`;
      });
    }
  }

  // 10. Restore math expressions
  html = html.replace(/MATH(BLOCK|INLINE)TOKEN(\d+)TOKEN/g, (match, type, idx) => {
    return mathTokens[parseInt(idx, 10)] || match;
  });

  if (isStreaming) {
    html += streamingTailHtml || '<span class="typing-cursor"></span>';
  }

  return html;
}
window.formatMathAndMarkdown = formatMathAndMarkdown;

// Lightweight Non-Blocking Toast Notification System
function showToast(message, type = 'info') {
  const container = document.getElementById('toast-container');
  if (!container) return;

  const palette = {
    info: 'bg-slate-900 text-white border-slate-700',
    success: 'bg-emerald-800 text-white border-emerald-600',
    warning: 'bg-amber-800 text-white border-amber-600',
    error: 'bg-rose-800 text-white border-rose-600'
  };
  const icons = {
    info: '💡',
    success: '✅',
    warning: '⚠️',
    error: '❌'
  };

  const toast = document.createElement('div');
  toast.className = `pointer-events-auto flex items-center gap-2.5 px-4 py-2.5 rounded-2xl border shadow-lg text-xs font-semibold toast-enter ${palette[type] || palette.info}`;
  toast.innerHTML = `<span>${icons[type] || '💡'}</span><span>${escapeHtml(message)}</span>`;
  container.appendChild(toast);

  setTimeout(() => {
    toast.classList.add('toast-exit');
    setTimeout(() => toast.remove(), 220);
  }, 3200);
}
window.showToast = showToast;

// Zero-Dependency Browser Text-to-Speech (Bahasa Indonesia + Math Pronouncer)
let activeSpeechBtn = null;
function speakMathText(rawText, btnElement = null) {
  if (!('speechSynthesis' in window)) {
    showToast('Peramban ini belum mendukung fitur baca suara.', 'warning');
    return;
  }

  // Toggle off if already speaking from the same button
  if (window.speechSynthesis.speaking) {
    window.speechSynthesis.cancel();
    if (activeSpeechBtn) {
      activeSpeechBtn.innerHTML = '<span>🔊</span> <span>Baca</span>';
      activeSpeechBtn.classList.remove('bg-blue-100', 'text-blue-800', 'border-blue-300');
    }
    if (activeSpeechBtn === btnElement) {
      activeSpeechBtn = null;
      return;
    }
  }

  // Convert LaTeX notation into spoken Bahasa Indonesia
  let spoken = String(rawText || '')
    .replace(/<think>[\s\S]*?<\/think>/gi, '')
    .replace(/\\frac\{([^}]+)\}\{([^}]+)\}/g, ' $1 per $2 ')
    .replace(/\\sqrt\{([^}]+)\}/g, ' akar kuadrat dari $1 ')
    .replace(/\^2\b/g, ' kuadrat ')
    .replace(/\^3\b/g, ' pangkat tiga ')
    .replace(/\^\{([^}]+)\}/g, ' pangkat $1 ')
    .replace(/\\times/g, ' dikali ')
    .replace(/\\cdot/g, ' dikali ')
    .replace(/\\div/g, ' dibagi ')
    .replace(/\\pm/g, ' kurang lebih ')
    .replace(/\\le/g, ' kurang dari atau sama dengan ')
    .replace(/\\ge/g, ' lebih dari atau sama dengan ')
    .replace(/\\neq/g, ' tidak sama dengan ')
    .replace(/\\pi/g, ' pi ')
    .replace(/=/g, ' sama dengan ')
    .replace(/\+/g, ' ditambah ')
    .replace(/[$#*`_~[\]\\]/g, ' ')
    .replace(/\s+/g, ' ')
    .trim();

  if (!spoken) return;

  const utterance = new SpeechSynthesisUtterance(spoken);
  utterance.lang = 'id-ID';
  utterance.rate = 0.96;

  // Prefer an Indonesian voice if installed on the OS
  const voices = window.speechSynthesis.getVoices();
  const idVoice = voices.find(v => v.lang && v.lang.toLowerCase().startsWith('id'));
  if (idVoice) utterance.voice = idVoice;

  if (btnElement) {
    activeSpeechBtn = btnElement;
    btnElement.innerHTML = '<span>⏹️</span> <span>Berhenti</span>';
    btnElement.classList.add('bg-blue-100', 'text-blue-800', 'border-blue-300');
  }

  const resetBtn = () => {
    if (btnElement) {
      btnElement.innerHTML = '<span>🔊</span> <span>Baca</span>';
      btnElement.classList.remove('bg-blue-100', 'text-blue-800', 'border-blue-300');
    }
    if (activeSpeechBtn === btnElement) activeSpeechBtn = null;
  };

  utterance.onend = resetBtn;
  utterance.onerror = resetBtn;

  window.speechSynthesis.speak(utterance);
}
window.speakMathText = speakMathText;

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

    if (targetViewId === 'view-teacher') {
      window.GuruSobatAuth?.updateAuthUI?.();
      if (window.TeacherDashboard && window.GuruSobatAuth?.isTeacher?.()) {
        window.TeacherDashboard.refreshAll();
      }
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

  // Initialize Submodules in parallel so static hosting renders Problem Bank & Model Badge immediately
  if (window.GuruSobatAuth) {
    await window.GuruSobatAuth.init().catch(() => {});
  }
  await Promise.allSettled([
    window.SettingsManager ? window.SettingsManager.init() : Promise.resolve(),
    window.StudentApp ? window.StudentApp.init() : Promise.resolve(),
    window.TeacherDashboard ? window.TeacherDashboard.init() : Promise.resolve()
  ]);
});
