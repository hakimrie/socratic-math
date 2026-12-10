// Student Socratic Interface Logic
const StudentApp = {
  sessionId: 'sess_' + Math.random().toString(36).substring(2, 10),
  studentName: 'Siswa Merdeka',
  currentFase: 'fase_d',
  currentTopicId: 'fase_d_plsv',
  currentTopicName: 'Persamaan Linear Satu Variabel (PLSV)',
  scaffoldingLevel: 'adaptive',
  messages: [],
  fasesData: {},
  isStreaming: false,
  activeProblemCategory: 'all',

  // Whiteboard properties
  whiteboardCanvas: null,
  whiteboardCtx: null,
  isDrawing: false,
  isEraser: false,
  penColor: '#1d4ed8',
  penSize: 3,
  whiteboardHistory: [],
  isWhiteboardExpanded: false,

  // Multimodal inline attachment state & Socratic stage
  pendingImageFile: null,
  pendingImagePreviewUrl: null,
  currentSocraticStage: 1,

  // Web Speech API ASR state & Motion Micro-interactions
  speechRecognition: null,
  isListening: false,
  voiceBaseInput: '',
  masteryCount: 0,
  _celebrateTimer: null,

  setTutorAvatarState(state = 'IDLE') {
    const avatar = document.getElementById('header-tutor-avatar');
    if (avatar) {
      avatar.setAttribute('data-state', state);
    }
  },

  renderUserAvatarHtml() {
    return `
      <div class="student-chat-avatar" aria-label="Siswa">
        <img src="./vendor/student-avatar.png?v=2" alt="Siswa" loading="lazy" onerror="this.style.display='none';this.nextElementSibling.style.display='block';" />
        <svg style="display:none" class="w-5 h-5 text-white" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
          <path d="M22 10v6M2 10l10-5 10 5-10 5z"/>
          <path d="M6 12v5c3 3 9 3 12 0v-5"/>
        </svg>
      </div>
    `;
  },

  renderTutorAvatarHtml(state = 'IDLE') {
    return `
      <div data-state="${state}" class="chat-tutor-avatar tutor-avatar-shell w-9 h-9 flex items-center justify-center text-white shrink-0 mt-0.5" aria-label="Guru-Sobat">
        <span class="tutor-avatar-ring" aria-hidden="true"></span>
        <span class="tutor-avatar-sparkles" aria-hidden="true">
          <span></span><span></span><span></span><span></span><span></span><span></span>
        </span>
        <div class="tutor-avatar-core">
          <svg class="avatar-motif avatar-motif-face w-5 h-5" viewBox="0 0 24 24" fill="none">
            <rect class="avatar-eye" x="7" y="8" width="2.6" height="3.2" rx="1.3" fill="currentColor"/>
            <rect class="avatar-eye" x="14.4" y="8" width="2.6" height="3.2" rx="1.3" fill="currentColor"/>
            <path d="M8.5 14.5C9.6 16.1 14.4 16.1 15.5 14.5" stroke="currentColor" stroke-width="2" stroke-linecap="round"/>
          </svg>
          <div class="avatar-motif avatar-motif-listen" aria-hidden="true">
            <span></span><span></span><span></span>
          </div>
          <div class="avatar-motif avatar-motif-orbit" aria-hidden="true">
            <span></span><span></span><span></span>
          </div>
        </div>
      </div>
    `;
  },

  triggerMasteryCelebration() {
    this.masteryCount = (this.masteryCount || 0) + 1;
    const badge = document.getElementById('mastery-streak-badge');
    const valEl = document.getElementById('mastery-count-val');
    if (badge && valEl) {
      valEl.textContent = String(this.masteryCount);
      badge.classList.remove('hidden');
      badge.classList.add('inline-flex');
    }

    this.setTutorAvatarState('CELEBRATING');
    clearTimeout(this._celebrateTimer);
    this._celebrateTimer = setTimeout(() => {
      if (!this.isStreaming && !this.isListening) {
        this.setTutorAvatarState('IDLE');
      }
    }, 2400);

    // Lightweight confetti burst anchored to the Socratic stepper
    if (!window.matchMedia?.('(prefers-reduced-motion: reduce)').matches) {
      const anchor = document.getElementById('socratic-step-tracker') || document.getElementById('header-tutor-avatar');
      const rect = anchor ? anchor.getBoundingClientRect() : { left: window.innerWidth / 2, top: 80, width: 40, height: 20 };
      const cx = rect.left + rect.width * 0.75;
      const cy = rect.top + rect.height / 2;
      const colors = ['#2563eb', '#10b981', '#f59e0b', '#6366f1', '#ec4899'];
      for (let i = 0; i < 16; i++) {
        const p = document.createElement('span');
        p.className = 'mastery-confetti-particle';
        p.style.left = `${cx}px`;
        p.style.top = `${cy}px`;
        p.style.backgroundColor = colors[i % colors.length];
        const angle = (Math.PI * 2 * i) / 16 + (Math.random() - 0.5) * 0.35;
        const dist = 42 + Math.random() * 58;
        p.style.setProperty('--tx', `${Math.round(Math.cos(angle) * dist)}px`);
        p.style.setProperty('--ty', `${Math.round(Math.sin(angle) * dist - 18)}px`);
        p.style.setProperty('--rot', `${Math.round((Math.random() - 0.5) * 420)}deg`);
        document.body.appendChild(p);
        setTimeout(() => p.remove(), 1200);
      }
    }

    if (typeof window.showToast === 'function') {
      const isEn = window.I18nManager?.getLang?.() === 'en';
      window.showToast(
        isEn ? '🏆 Mastery Milestone! You reasoned through all 4 Socratic stages.' : '🏆 Hebat! Kamu menuntaskan 4 tahap berpikir Sokratik secara mandiri.',
        'success'
      );
    }
  },

  async init() {
    // 1. Initialize or restore session ID from localStorage
    const savedSession = localStorage.getItem('guru_sobat_session_id');
    if (savedSession) {
      this.sessionId = savedSession;
    } else {
      localStorage.setItem('guru_sobat_session_id', this.sessionId);
    }

    try {
      this.initWhiteboard();
    } catch (e) { console.error("Whiteboard init error:", e); }

    try {
      this.bindEvents();
    } catch (e) { console.error("Bind events error:", e); }

    try {
      this.initMathSymbolDock();
    } catch (e) { console.error("Math symbol dock error:", e); }

    try {
      await this.loadCurriculum();
    } catch (e) { console.error("Curriculum load error:", e); }

    try {
      await this.restoreSessionHistory();
    } catch (e) {
      console.error("Session restore error:", e);
      this.addWelcomeMessage();
    }

    this.updateSessionsCountBadge();
  },

  async loadCurriculum() {
    try {
      let data = null;
      if (!window.isStaticFirebaseHosting?.()) {
        try {
          const res = await fetch('/api/curriculum/fases');
          const ctype = res.headers.get('content-type') || '';
          if (res.ok && ctype.includes('json')) {
            data = await res.json();
          }
        } catch (_) {}
      }

      if (!data) {
        const staticRes = await fetch('./vendor/curriculum-fases.json');
        if (!staticRes.ok) throw new Error("Gagal mengambil data kurikulum");
        data = await staticRes.json();
      }

      this.fasesData = data;
      this.renderFaseDropdown();
      this.updateTopics();
    } catch (e) {
      console.error("Curriculum load error:", e);
    }
  },

  renderFaseDropdown() {
    const selector = document.getElementById('fase-select');
    if (!selector) return;

    if (selector.value && this.fasesData[selector.value]) {
      this.currentFase = selector.value;
    }

    selector.innerHTML = '';
    const icons = {
      fase_a: '🐣',
      fase_b: '🎒',
      fase_c: '📐',
      fase_d: '⚡',
      fase_e: '🚀',
      fase_f: '🎓'
    };

    for (const [key, val] of Object.entries(this.fasesData)) {
      const opt = document.createElement('option');
      opt.value = key;
      const ico = icons[key] || '📚';
      opt.textContent = `${ico} ${val.code} (${val.grades})`;
      if (key === this.currentFase) opt.selected = true;
      selector.appendChild(opt);
    }
  },

  updateTopics() {
    const faseObj = this.fasesData[this.currentFase];
    if (!faseObj) return;

    const topicSelect = document.getElementById('topic-select');
    let found = false;
    if (topicSelect) {
      topicSelect.innerHTML = '';
      (faseObj.topics || []).forEach((t) => {
        const opt = document.createElement('option');
        opt.value = t.id;
        opt.textContent = t.name;
        if (t.id === this.currentTopicId) {
          opt.selected = true;
          found = true;
        }
        topicSelect.appendChild(opt);
      });
    } else {
      found = Boolean((faseObj.topics || []).find(t => t.id === this.currentTopicId));
    }

    if (!found && faseObj.topics && faseObj.topics.length > 0) {
      this.currentTopicId = faseObj.topics[0].id;
      this.currentTopicName = faseObj.topics[0].name;
      if (topicSelect && topicSelect.options.length > 0) topicSelect.selectedIndex = 0;
    } else if (faseObj.topics) {
      const activeT = faseObj.topics.find(t => t.id === this.currentTopicId);
      if (activeT) this.currentTopicName = activeT.name;
    }

    this.updateRibbon();
    this.renderProblemBank();
  },

  renderProblemBank() {
    const sampleChips = document.getElementById('sample-chips-container');
    if (!sampleChips || !this.fasesData) return;

    sampleChips.innerHTML = '';

    // Aggregate practice problems across all available topics so students don't need to pick Fase/Topic first
    const allProblems = [];
    Object.values(this.fasesData).forEach((faseObj) => {
      (faseObj.topics || []).forEach((topic) => {
        const probs = topic.problems && topic.problems.length > 0
          ? topic.problems
          : [{ level: 'Latihan', title: topic.name, question: topic.sample_problem, hint: 'Pahami apa yang diketahui dan apa yang ditanyakan.', category: 'reguler' }];
        probs.forEach((p) => allProblems.push({ ...p, topicName: topic.name }));
      });
    });

    // Synchronize category filter buttons state
    const cat = this.activeProblemCategory || 'all';
    const filterBtns = document.querySelectorAll('#problem-category-filters .prob-filter-btn');
    filterBtns.forEach(b => {
      b.classList.toggle('active', (b.dataset.category || 'all') === cat);
    });

    // Filter by activeProblemCategory
    let filteredProblems = allProblems;
    if (cat === 'nusantara') {
      filteredProblems = allProblems.filter(p => p.category === 'nusantara');
    } else if (cat === 'akm') {
      filteredProblems = allProblems.filter(p => p.category === 'akm');
    } else if (cat === 'reguler') {
      filteredProblems = allProblems.filter(p => !p.category || p.category === 'reguler');
    }

    // Header showing Bank Soal & count
    const topicHeading = document.createElement('div');
    topicHeading.className = 'text-[11px] font-bold text-blue-800 bg-blue-50/90 px-3 py-1.5 rounded-xl border border-blue-100 flex items-center justify-between mb-2.5';
    topicHeading.innerHTML = `
      <span class="truncate">📖 Bank Soal Latihan</span>
      <span class="text-[10px] text-slate-500 font-medium shrink-0 ml-1">${filteredProblems.length} latihan</span>
    `;
    sampleChips.appendChild(topicHeading);

    if (filteredProblems.length === 0) {
      const emptyCard = document.createElement('div');
      emptyCard.className = 'p-4 text-center bg-slate-50 border border-slate-200/90 rounded-2xl text-xs text-slate-500 space-y-2';
      emptyCard.innerHTML = `
        <p class="font-medium text-slate-600">Belum ada latihan kategori ini untuk topik ini.</p>
        <button type="button" class="btn-reset-cat inline-flex items-center gap-1 text-[11px] font-bold text-blue-600 hover:text-blue-800 bg-white border border-blue-200 px-3 py-1 rounded-lg transition shadow-2xs cursor-pointer">
          Tampilkan Semua Soal
        </button>
      `;
      emptyCard.querySelector('.btn-reset-cat').addEventListener('click', () => {
        this.activeProblemCategory = 'all';
        const btns = document.querySelectorAll('#problem-category-filters .prob-filter-btn');
        btns.forEach(b => b.classList.toggle('active', b.dataset.category === 'all'));
        this.renderProblemBank();
      });
      sampleChips.appendChild(emptyCard);
      this.renderMathInElement(topicHeading);
      return;
    }

    filteredProblems.forEach((prob, idx) => {
      const card = document.createElement('div');
      let cardTypeClass = 'problem-card';
      let badgeClass = 'bg-slate-100 text-slate-700 border-slate-200';
      let badgeLabel = prob.level || 'Latihan';

      if (prob.category === 'nusantara') {
        cardTypeClass += ' problem-card-nusantara';
        badgeClass = 'bg-amber-100 text-amber-900 border-amber-300';
        badgeLabel = '🏛️ Nusantara';
      } else if (prob.category === 'akm') {
        cardTypeClass += ' problem-card-akm';
        badgeClass = 'bg-teal-100 text-teal-900 border-teal-300';
        badgeLabel = '📊 AKM Numerasi';
      } else if (prob.level === 'Mudah') {
        badgeClass = 'bg-emerald-50 text-emerald-800 border-emerald-200/90';
      } else if (prob.level === 'Sedang') {
        badgeClass = 'bg-blue-50 text-blue-800 border-blue-200/90';
      } else if (prob.level === 'HOTS') {
        badgeClass = 'bg-purple-50 text-purple-800 border-purple-200/90';
      }

      card.className = `${cardTypeClass} group text-left mb-2.5 cursor-pointer`;
      const hintId = `hint_${this.currentTopicId}_${idx}`;

      let extraContentHtml = '';
      if (prob.category === 'nusantara' && prob.cultural_context) {
        extraContentHtml = `
          <div class="nusantara-context-box mb-2">
            <strong class="text-amber-900 block mb-0.5 font-semibold">🏛️ Konteks Budaya Nusantara:</strong>
            ${prob.cultural_context}
          </div>
        `;
      } else if (prob.category === 'akm' && prob.akm_stimulus) {
        extraContentHtml = `
          <div class="akm-stimulus-box mb-2">
            <strong class="text-teal-900 block mb-1 font-semibold">📑 Stimulus Data / Kasus:</strong>
            ${prob.akm_stimulus}
          </div>
        `;
      }

      card.innerHTML = `
        <div class="flex items-center justify-between mb-1.5">
          <span class="text-[10px] font-bold px-2 py-0.5 rounded-full border ${badgeClass}">
            ${badgeLabel}
          </span>
          <span class="text-[11px] font-semibold text-slate-700 truncate ml-1">${prob.title || 'Soal ' + (idx + 1)}</span>
        </div>
        ${extraContentHtml}
        <p class="text-xs text-slate-700 leading-relaxed font-sans mb-2">${prob.question}</p>
        
        <div id="${hintId}" class="hidden text-[11px] text-amber-900 bg-amber-50/90 border border-amber-200/90 rounded-xl p-2.5 mb-2 leading-relaxed">
          <strong>💡 Petunjuk Berpikir:</strong> ${prob.hint || 'Coba perhatikan variabel atau pola angkanya.'}
        </div>

        <div class="flex items-center justify-between pt-1.5 border-t border-slate-100 text-xs">
          ${prob.hint ? `<button type="button" class="btn-toggle-hint text-[11px] text-slate-500 hover:text-amber-800 font-medium flex items-center gap-1 cursor-pointer" data-target="${hintId}">💡 Petunjuk</button>` : '<span></span>'}
          <button type="button" class="btn-use-problem text-[11px] font-bold text-blue-600 hover:text-blue-800 flex items-center gap-1 group-hover:translate-x-0.5 transition cursor-pointer">
            Kerjakan &rarr;
          </button>
        </div>
      `;

      this.renderMathInElement(card);

      // Bind hint toggle
      const hintBtn = card.querySelector('.btn-toggle-hint');
      if (hintBtn) {
        hintBtn.addEventListener('click', (e) => {
          e.stopPropagation();
          const targetBox = card.querySelector(`#${hintId}`);
          if (targetBox) targetBox.classList.toggle('hidden');
        });
      }

      // Bind use problem
      const actionBtn = card.querySelector('.btn-use-problem');
      const clickAction = () => {
        const input = document.getElementById('chat-input');
        if (!input) return;
        let questionPrompt = prob.question;
        if (prob.category === 'akm' && prob.akm_stimulus) {
          questionPrompt = `[Stimulus AKM Numerasi]\n${prob.akm_stimulus}\n\n[Pertanyaan]\n${prob.question}`;
        } else if (prob.category === 'nusantara' && prob.cultural_context) {
          questionPrompt = `[Konteks Etnomatematika Nusantara: ${prob.cultural_context}]\n\n${prob.question}`;
        }
        input.value = questionPrompt;
        input.style.height = 'auto';
        input.style.height = Math.min(input.scrollHeight, 200) + 'px';
        input.focus({ preventScroll: true });

        // Ensure page containers are never lifted or scrolled out of bounds
        window.scrollTo(0, 0);
        const main = document.querySelector('main');
        if (main) main.scrollTop = 0;
        const viewStudent = document.getElementById('view-student');
        if (viewStudent) viewStudent.scrollTop = 0;

        // Scroll chat stream container to latest message
        const chatContainer = document.getElementById('chat-messages');
        if (chatContainer) {
          chatContainer.scrollTop = chatContainer.scrollHeight;
        }
      };
      if (actionBtn) actionBtn.addEventListener('click', clickAction);
      card.addEventListener('click', (e) => {
        if (!e.target.closest('.btn-toggle-hint')) clickAction();
      });

      sampleChips.appendChild(card);
    });

    this.renderMathInElement(topicHeading);
  },

  updateRibbon() {
    const ribbonFase = document.getElementById('ribbon-fase-badge');
    const ribbonTopic = document.getElementById('ribbon-topic-name');

    if (ribbonFase) {
      ribbonFase.textContent = 'Matematika Adaptif';
    }
    if (ribbonTopic) {
      ribbonTopic.textContent = 'Bimbingan Sokratik';
    }
  },

  getLocalWebSessions() {
    try {
      const raw = localStorage.getItem('guru_sobat_web_sessions');
      return raw ? JSON.parse(raw) : {};
    } catch {
      return {};
    }
  },

  persistLocalWebSession() {
    if (!this.sessionId || this.messages.length === 0) return;
    try {
      const map = this.getLocalWebSessions();
      const now = new Date().toISOString();
      const existing = map[this.sessionId];
      const lastUserOrAssistant = [...this.messages].reverse()[0]?.content || 'Sesi belajar';
      map[this.sessionId] = {
        session_id: this.sessionId,
        fase_id: this.currentFase,
        topic_id: this.currentTopicId,
        created_at: existing?.created_at || now,
        updated_at: now,
        turns_count: this.messages.filter(m => m.role === 'user').length,
        last_message: lastUserOrAssistant,
        messages: this.messages
      };
      localStorage.setItem('guru_sobat_web_sessions', JSON.stringify(map));
    } catch {}
  },

  async restoreSessionHistory() {
    if (!this.sessionId) {
      this.addWelcomeMessage();
      return;
    }

    try {
      let messages = null;
      let sessionInfo = {};
      if (!window.isStaticFirebaseHosting?.()) {
        try {
          const res = await fetch(`/api/chat/sessions/${this.sessionId}/messages`);
          const ctype = res.headers.get('content-type') || '';
          if (res.ok && ctype.includes('json')) {
            const data = await res.json();
            messages = data.messages || [];
            sessionInfo = data.session || {};
          }
        } catch (_) {}
      }

      if (!messages) {
        const localMap = this.getLocalWebSessions();
        const saved = localMap[this.sessionId];
        messages = saved?.messages || [];
        sessionInfo = saved || {};
      }

      if (messages.length === 0) {
        this.addWelcomeMessage();
        return;
      }

      const streamInner = document.getElementById('chat-stream-inner');
      if (streamInner) streamInner.innerHTML = '';
      this.messages = [];

      messages.forEach(msg => {
        this.appendMessage(msg.role, msg.content, msg.has_guardrail_trigger);
        this.messages.push({ role: msg.role, content: msg.content });
      });

      // Synchronize session's fase & topic with UI
      if (sessionInfo.fase_id && this.fasesData[sessionInfo.fase_id]) {
        this.currentFase = sessionInfo.fase_id;
        const faseSelect = document.getElementById('fase-select');
        if (faseSelect) faseSelect.value = sessionInfo.fase_id;
        this.updateTopics();
      }
      if (sessionInfo.topic_id) {
        this.currentTopicId = sessionInfo.topic_id;
        const topicSelect = document.getElementById('topic-select');
        if (topicSelect) topicSelect.value = sessionInfo.topic_id;
        const opt = topicSelect ? topicSelect.options[topicSelect.selectedIndex] : null;
        if (opt) this.currentTopicName = opt.textContent;
        this.updateRibbon();
        this.renderProblemBank();
      }
    } catch (e) {
      console.warn("Could not restore session:", e);
      this.addWelcomeMessage();
    }
  },

  startNewSession() {
    this.sessionId = 'sess_' + Math.random().toString(36).substring(2, 10);
    localStorage.setItem('guru_sobat_session_id', this.sessionId);
    const streamInner = document.getElementById('chat-stream-inner');
    if (streamInner) streamInner.innerHTML = '';
    this.messages = [];
    this.addWelcomeMessage();
    this.closeHistoryDrawer();
    this.updateSessionsCountBadge();
  },

  toggleHistoryDrawer() {
    const drawer = document.getElementById('history-drawer');
    const wbPanel = document.getElementById('whiteboard-panel');
    if (!drawer) return;

    const willShow = drawer.classList.contains('hidden');
    drawer.classList.toggle('hidden');

    if (willShow) {
      if (wbPanel && !wbPanel.classList.contains('hidden')) {
        this.toggleWhiteboard();
      }
      this.loadHistorySessions();
    }
  },

  closeHistoryDrawer() {
    const drawer = document.getElementById('history-drawer');
    if (drawer) drawer.classList.add('hidden');
  },

  async loadHistorySessions() {
    const container = document.getElementById('history-sessions-list');
    const totalCount = document.getElementById('history-total-count');
    if (!container) return;

    container.innerHTML = '<div class="text-xs text-slate-400 py-6 text-center animate-pulse">Memuat riwayat sesi...</div>';

    try {
      let sessions = null;
      if (!window.isStaticFirebaseHosting?.()) {
        try {
          const res = await fetch('/api/chat/sessions');
          const ctype = res.headers.get('content-type') || '';
          if (res.ok && ctype.includes('json')) {
            sessions = await res.json();
          }
        } catch (_) {}
      }

      if (!sessions) {
        sessions = Object.values(this.getLocalWebSessions()).sort(
          (a, b) => new Date(b.updated_at || 0) - new Date(a.updated_at || 0)
        );
      }

      if (totalCount) totalCount.textContent = `${sessions.length} sesi`;
      const deleteAllBtn = document.getElementById('btn-delete-all-history');
      if (deleteAllBtn) {
        deleteAllBtn.classList.toggle('hidden', sessions.length === 0);
      }
      this.updateSessionsCountBadge(sessions.length);

      if (sessions.length === 0) {
        container.innerHTML = `
          <div class="text-center py-12 text-slate-400 text-xs">
            <span class="text-3xl block mb-2">🌱</span>
            Belum ada riwayat sesi tersimpan.<br/>Mulai diskusikan soal pertamamu!
          </div>
        `;
        return;
      }

      container.innerHTML = '';
      sessions.forEach(s => {
        const isActive = s.session_id === this.sessionId;
        const card = document.createElement('div');
        card.className = `history-session-card ${isActive ? 'active-session' : ''}`;

        let dateStr = '';
        try {
          const d = new Date(s.updated_at || s.created_at);
          dateStr = d.toLocaleDateString('id-ID', { day: 'numeric', month: 'short' }) + ', ' + d.toLocaleTimeString('id-ID', { hour: '2-digit', minute: '2-digit' });
        } catch {
          dateStr = s.updated_at || '';
        }

        const topicLabel = s.topic_id ? s.topic_id.replace(/^fase_[a-f]_/, '').replace(/_/g, ' ').toUpperCase() : 'Matematika';
        const faseLabel = s.fase_id ? s.fase_id.toUpperCase().replace('_', ' ') : 'Fase D';
        const snippet = (s.last_message || 'Sesi belajar').replace(/(\$\$[\s\S]+?\$\$|\\\[[\s\S]+?\\\]|\$[^\$]+\$)/g, '[rumus]').substring(0, 85);

        card.innerHTML = `
          <div class="flex items-center justify-between mb-1.5">
            <div class="flex items-center gap-1.5 truncate">
              <span class="text-[10px] font-bold px-2 py-0.5 rounded-full bg-blue-50 text-blue-800 border border-blue-200">${faseLabel}</span>
              <span class="text-xs font-bold text-slate-800 truncate">${topicLabel}</span>
            </div>
            <span class="text-[10px] text-slate-400 shrink-0 font-medium">${dateStr}</span>
          </div>

          <p class="text-[11px] text-slate-600 line-clamp-2 leading-relaxed mb-2">${snippet}...</p>

          <div class="flex items-center justify-between pt-1 border-t border-slate-100 text-[10px]">
            <div class="flex items-center gap-2">
              <span class="text-slate-400">${s.turns_count || 0} langkah dialog</span>
              ${isActive ? '<span class="text-emerald-700 font-bold bg-emerald-50 px-1.5 py-0.2 rounded border border-emerald-200">✓ Aktif</span>' : ''}
            </div>
            <div class="flex items-center gap-1">
              <button type="button" class="btn-delete-session p-1 text-slate-400 hover:text-rose-600 hover:bg-rose-50 rounded transition" data-id="${s.session_id}" title="Hapus sesi ini">
                <svg class="w-3.5 h-3.5" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M3 6h18M19 6v14a2 2 0 0 1-2 2H7a2 2 0 0 1-2-2V6m3 0V4a2 2 0 0 1 2-2h4a2 2 0 0 1 2 2v2"/></svg>
              </button>
            </div>
          </div>
        `;

        card.addEventListener('click', (e) => {
          if (e.target.closest('.btn-delete-session')) return;
          this.switchSession(s.session_id);
        });

        const delBtn = card.querySelector('.btn-delete-session');
        if (delBtn) {
          delBtn.addEventListener('click', async (e) => {
            e.stopPropagation();
            const confirmed = await this.confirmDeleteHistoryDialog(
              'Hapus Riwayat Sesi?',
              'Riwayat sesi percakapan ini akan dihapus secara permanen.'
            );
            if (confirmed) {
              await this.deleteSession(s.session_id);
            }
          });
        }

        container.appendChild(card);
      });
    } catch (e) {
      console.error(e);
      container.innerHTML = '<div class="text-xs text-rose-600 py-4 text-center">Gagal memuat sesi.</div>';
    }
  },

  async switchSession(sessionId) {
    if (this.sessionId === sessionId) {
      this.closeHistoryDrawer();
      return;
    }
    this.sessionId = sessionId;
    localStorage.setItem('guru_sobat_session_id', sessionId);
    await this.restoreSessionHistory();
    this.closeHistoryDrawer();
    this.updateSessionsCountBadge();
  },

  confirmDeleteHistoryDialog(title, body) {
    const dialog = document.getElementById('confirm-delete-history-dialog');
    if (!dialog || typeof dialog.showModal !== 'function') {
      return Promise.resolve(confirm(body));
    }
    const titleEl = document.getElementById('confirm-delete-history-title');
    const bodyEl = document.getElementById('confirm-delete-history-body');
    if (titleEl) titleEl.textContent = title;
    if (bodyEl) bodyEl.textContent = body;

    return new Promise((resolve) => {
      dialog.returnValue = '';
      dialog.addEventListener('close', () => {
        const result = dialog.returnValue;
        dialog.returnValue = '';
        resolve(result === 'delete');
      }, { once: true });
      dialog.showModal();
    });
  },

  async deleteSession(sessionId) {
    try {
      const map = this.getLocalWebSessions();
      if (map[sessionId]) {
        delete map[sessionId];
        localStorage.setItem('guru_sobat_web_sessions', JSON.stringify(map));
      }
      try {
        await fetch(`/api/chat/sessions/${sessionId}`, { method: 'DELETE' });
      } catch (_) {}
      if (this.sessionId === sessionId) {
        this.startNewSession();
      } else {
        await this.loadHistorySessions();
      }
    } catch (e) {
      console.error("Delete session error:", e);
    }
  },

  async deleteAllSessions() {
    try {
      localStorage.removeItem('guru_sobat_web_sessions');
      try {
        await fetch('/api/chat/sessions', { method: 'DELETE' });
      } catch (_) {}
      this.startNewSession();
      await this.loadHistorySessions();
      if (typeof window.showToast === 'function') {
        window.showToast('Semua riwayat percakapan telah dihapus.', 'info');
      }
    } catch (e) {
      console.error("Delete all sessions error:", e);
    }
  },

  async updateSessionsCountBadge(countOverride = null) {
    const badge = document.getElementById('history-count-badge');
    if (!badge) return;

    if (countOverride !== null) {
      if (countOverride > 0) {
        badge.textContent = countOverride;
        badge.classList.remove('hidden');
      } else {
        badge.classList.add('hidden');
      }
      return;
    }

    if (!window.isStaticFirebaseHosting?.()) {
      try {
        const res = await fetch('/api/chat/sessions');
        const ctype = res.headers.get('content-type') || '';
        if (res.ok && ctype.includes('json')) {
          const data = await res.json();
          if (data.length > 0) {
            badge.textContent = data.length;
            badge.classList.remove('hidden');
          } else {
            badge.classList.add('hidden');
          }
          return;
        }
      } catch {}
    }

    const localCount = Object.keys(this.getLocalWebSessions()).length;
    if (localCount > 0) {
      badge.textContent = localCount;
      badge.classList.remove('hidden');
    } else {
      badge.classList.add('hidden');
    }
  },

  addWelcomeMessage() {
    const welcomeText = `Halo! Saya **Guru-Sobat**, teman belajar matematikamu. 🌿

Saya siap memandumu membedah langkah matematika secara bertahap tanpa membocorkan jawaban langsung, agar kamu benar-benar paham konsepnya!

Ketik atau unggah foto soal matematika apa saja, atau pilih latihan dari Bank Soal di sebelah kiri.`;
    const welcomeDiv = this.appendMessage('assistant', welcomeText, false);
    if (welcomeDiv) {
      this.attachAssistantQuickChips(welcomeDiv.querySelector('.chat-bubble-assistant'));
    }
  },

  appendMessage(role, text, isGuardrail = false, customHtml = null) {
    const streamInner = document.getElementById('chat-stream-inner');
    const chatContainer = document.getElementById('chat-messages');
    if (!streamInner) return;

    const msgDiv = document.createElement('div');
    msgDiv.className = `chat-msg-row flex gap-3.5 mb-4 ${role === 'user' ? 'justify-end' : 'justify-start'}`;

    const avatar = role === 'user'
      ? this.renderUserAvatarHtml()
      : this.renderTutorAvatarHtml('IDLE');

    if (role === 'user') {
      msgDiv.innerHTML = `
        <div class="chat-bubble-user text-white px-4 py-3 max-w-[85%] md:max-w-[75%] text-[14px] leading-relaxed">
          ${customHtml || this.formatMathAndMarkdown(text, false, false)}
        </div>
        ${avatar}
      `;
    } else {
      let bodyHtml = '';
      if (isGuardrail) {
        bodyHtml = `
          <div class="socratic-guardrail-card max-w-[90%] md:max-w-[85%] shadow-subtle">
            <div class="flex items-center gap-2 font-bold text-xs text-amber-800 mb-1.5">
              <span>🛡️</span> <span>Prinsip Pendampingan Sokrates Guru-Sobat</span>
            </div>
            <div class="text-[13.5px] font-medium leading-relaxed">${this.formatMathAndMarkdown(text, false, false)}</div>
          </div>
        `;
      } else {
        bodyHtml = `
          <div class="chat-bubble-assistant text-slate-800 p-4 md:p-5 max-w-[90%] md:max-w-[85%]">
            <div class="flex items-center justify-between gap-2 mb-2 pb-1.5 border-b border-slate-100">
              <span class="text-[11px] font-bold text-blue-800 bg-blue-50 px-2.5 py-0.5 rounded-full border border-blue-100 flex items-center gap-1.5">
                <span>🌱</span> Guru-Sobat Tutor
              </span>
              <div class="flex items-center gap-2">
                <button type="button" class="btn-tts-speak text-[11px] font-semibold px-2 py-0.5 rounded-lg border border-slate-200 text-slate-600 hover:text-blue-700 hover:border-blue-300 transition flex items-center gap-1 cursor-pointer" title="Dengarkan penjelasan Guru-Sobat (Suara Bahasa Indonesia)">
                  <span>🔊</span> <span>Baca</span>
                </button>
                <span class="text-[10px] text-slate-400 hidden sm:inline">Kurikulum Merdeka</span>
              </div>
            </div>
            <div class="message-content text-[14px] text-slate-700 leading-relaxed space-y-2">
              ${this.formatMathAndMarkdown(text, false, true)}
            </div>
          </div>
        `;
      }

      msgDiv.innerHTML = `
        ${avatar}
        ${bodyHtml}
      `;

      const ttsBtn = msgDiv.querySelector('.btn-tts-speak');
      if (ttsBtn && typeof window.speakMathText === 'function') {
        ttsBtn.addEventListener('click', () => window.speakMathText(text, ttsBtn));
      }
    }

    streamInner.appendChild(msgDiv);
    this.scrollToBottom(true);
    this.renderMathInElement(msgDiv);
    return msgDiv;
  },

  isNearBottom(threshold = 150) {
    const chatContainer = document.getElementById('chat-messages');
    if (!chatContainer) return true;
    return (chatContainer.scrollHeight - chatContainer.scrollTop - chatContainer.clientHeight) < threshold;
  },

  scrollToBottom(force = false) {
    const chatContainer = document.getElementById('chat-messages');
    if (!chatContainer) return;
    if (force || this.isNearBottom(160)) {
      requestAnimationFrame(() => {
        chatContainer.scrollTop = chatContainer.scrollHeight;
      });
    }
  },

  updateSocraticStage(stageNum = null) {
    const prevStage = this.currentSocraticStage || 1;
    if (stageNum === null) {
      // Count genuine mathematical student turns (excluding "idk" / pure clue clicks / guardrail triggers)
      const nonReasoning = new Set(['?', '??', 'idk', "i don't know", 'ga tau', 'gak tau', 'tidak tahu', 'bingung']);
      const validTurns = this.messages.filter(m => {
        if (m.role !== 'user') return false;
        const clean = (m.content || '').trim().toLowerCase();
        if (clean.length < 3 || nonReasoning.has(clean)) return false;
        if (clean.startsWith('💡') || clean.startsWith('🍎')) return false;
        if (window.FirebaseHybridAI?.evaluateGuardrail?.(clean)?.isBlocked) return false;
        return true;
      }).length;
      if (validTurns <= 1) stageNum = 1;
      else if (validTurns === 2) stageNum = 2;
      else if (validTurns <= 4) stageNum = 3;
      else stageNum = 4;
    }
    this.currentSocraticStage = stageNum;
    const pills = document.querySelectorAll('.socratic-stage-pill');
    pills.forEach(pill => {
      const s = parseInt(pill.dataset.stage || '1', 10);
      const isNowActive = s === stageNum;
      pill.classList.toggle('active', isNowActive);
      pill.classList.toggle('completed', s < stageNum);
      if (isNowActive && stageNum !== prevStage) {
        pill.classList.remove('stage-just-activated');
        void pill.offsetWidth;
        pill.classList.add('stage-just-activated');
      }
    });
    if (stageNum === 4 && prevStage < 4) {
      this.triggerMasteryCelebration();
    }
  },

  formatMathAndMarkdown(text, isStreaming = false, highlightQuestion = false) {
    if (!text) return '';
    if (typeof window.formatMathAndMarkdown === 'function') {
      return window.formatMathAndMarkdown(text, isStreaming, highlightQuestion);
    }
    return text;
  },

  renderMathInElement(element) {
    if (typeof renderMathInKaTeX !== 'undefined') {
      try {
        renderMathInKaTeX(element);
      } catch (e) {
        console.error("KaTeX render error:", e);
      }
    }
  },

  initMathSymbolDock() {
    const buttons = document.querySelectorAll('.math-symbol-btn');
    const input = document.getElementById('chat-input');
    const dock = document.getElementById('math-symbol-dock');
    const toggleBtn = document.getElementById('btn-toggle-symbol-dock');

    if (toggleBtn && dock) {
      toggleBtn.addEventListener('click', () => {
        const isExpanded = dock.classList.toggle('is-expanded');
        toggleBtn.setAttribute('aria-expanded', String(isExpanded));
        if (!isExpanded) {
          dock.setAttribute('inert', '');
        } else {
          dock.removeAttribute('inert');
        }
      });
    }

    if (!input) return;

    buttons.forEach(btn => {
      btn.addEventListener('click', (e) => {
        e.preventDefault();
        const symbol = btn.getAttribute('data-insert');
        if (!symbol) return;

        const cursorOffset = parseInt(btn.getAttribute('data-cursor-offset') || '0', 10);
        const start = input.selectionStart ?? input.value.length;
        const end = input.selectionEnd ?? input.value.length;
        const currentVal = input.value;

        input.value = currentVal.substring(0, start) + symbol + currentVal.substring(end);
        input.focus({ preventScroll: true });
        const nextPos = Math.max(0, start + symbol.length + cursorOffset);
        input.setSelectionRange(nextPos, nextPos);
      });
    });
  },

  async sendMessage(customText = null, customScaffoldLevel = null) {
    if (this.isStreaming) return;
    const input = document.getElementById('chat-input');

    // If a photo attachment is staged in the inline preview bar, send multimodal request
    if (this.pendingImageFile && !customText) {
      const fileToSend = this.pendingImageFile;
      const previewToSend = this.pendingImagePreviewUrl;
      const caption = (input && input.value.trim())
        ? input.value.trim()
        : 'Bimbing saya memahami soal pada foto ini langkah demi langkah.';
      if (input) {
        input.value = '';
        input.style.height = 'auto';
      }
      this.clearStagedPhoto(false);
      await this.handleImageUpload(fileToSend, caption, previewToSend);
      return;
    }

    const text = customText || (input ? input.value.trim() : '');
    if (!text) return;

    if (!customText && input) {
      input.value = '';
      input.style.height = 'auto';
    }

    const activeScaffold = customScaffoldLevel || this.scaffoldingLevel;
    if (customScaffoldLevel) {
      const scSelect = document.getElementById('scaffold-select');
      if (scSelect) scSelect.value = customScaffoldLevel;
      this.scaffoldingLevel = customScaffoldLevel;
    }

    // Append user message
    this.appendMessage('user', text);
    this.messages.push({ role: 'user', content: text });
    this.updateSocraticStage();

    // Create streaming placeholder card
    const streamInner = document.getElementById('chat-stream-inner');
    
    const fbCfg = window.FirebaseHybridAI?.getConfig?.();
    const isLocalMode = !fbCfg || fbCfg.inferenceMode === 'prefer_on_device' || fbCfg.inferenceMode === 'only_on_device';
    const thinkingAvatarState = isLocalMode ? 'THINKING_LOCAL' : 'THINKING_CLOUD';

    const assistantDiv = document.createElement('div');
    assistantDiv.className = 'chat-msg-row flex gap-3.5 mb-4 justify-start';
    assistantDiv.innerHTML = `
      ${this.renderTutorAvatarHtml(thinkingAvatarState)}
      <div class="chat-bubble-assistant text-slate-800 p-4 md:p-5 max-w-[90%] md:max-w-[85%]">
        <div class="flex items-center justify-between gap-2 mb-2 pb-1.5 border-b border-slate-100">
          <span class="text-[11px] font-bold text-blue-800 bg-blue-50 px-2.5 py-0.5 rounded-full border border-blue-100 flex items-center gap-1.5">
            <span>🌱</span> Guru-Sobat Tutor
          </span>
          <div class="flex items-center gap-2">
            <button type="button" class="btn-tts-speak hidden text-[11px] font-semibold px-2 py-0.5 rounded-lg border border-slate-200 text-slate-600 hover:text-blue-700 hover:border-blue-300 transition items-center gap-1 cursor-pointer" title="Dengarkan penjelasan Guru-Sobat (Suara Bahasa Indonesia)">
              <span>🔊</span> <span>Baca</span>
            </button>
            <span class="text-[10px] text-slate-400 hidden sm:inline">Kurikulum Merdeka</span>
          </div>
        </div>
        <div class="message-content text-[14px] text-slate-700 leading-relaxed space-y-2">
          <span class="inline-flex gap-1.5 items-center py-1">
            <span class="w-2 h-2 rounded-full bg-blue-500 typing-dot"></span>
            <span class="w-2 h-2 rounded-full bg-blue-500 typing-dot"></span>
            <span class="w-2 h-2 rounded-full bg-blue-500 typing-dot"></span>
          </span>
        </div>
      </div>
    `;
    streamInner.appendChild(assistantDiv);
    this.scrollToBottom(true);

    const contentContainer = assistantDiv.querySelector('.message-content');
    const bubbleAvatar = assistantDiv.querySelector('.chat-tutor-avatar');
    this.isStreaming = true;
    this.setTutorAvatarState(thinkingAvatarState);
    let fullReply = '';
    let guardrailTriggered = false;

    // P0 Low-End Device Optimization: RAF + Time-Throttled Stream Renderer (~110ms)
    // Prevents synchronous layout thrashing and redundant KaTeX AST rebuilds on every SSE token.
    let renderPending = false;
    let streamCompleted = false;
    let streamTimerId = null;
    let streamRafId = null;
    let lastRenderTime = 0;
    const RENDER_INTERVAL_MS = 110;

    const cancelPendingStreamRender = () => {
      renderPending = false;
      if (streamTimerId !== null) {
        clearTimeout(streamTimerId);
        streamTimerId = null;
      }
      if (streamRafId !== null) {
        cancelAnimationFrame(streamRafId);
        streamRafId = null;
      }
    };

    const flushStreamRender = (isFinal = false) => {
      if (streamCompleted && !isFinal) return;
      renderPending = false;
      lastRenderTime = performance.now();
      if (!fullReply && !isFinal) return;
      const displayReply = (!isFinal && window.GuruSobatA2UI?.stripStreamingA2uiBlock)
        ? window.GuruSobatA2UI.stripStreamingA2uiBlock(fullReply)
        : fullReply;
      contentContainer.innerHTML = this.formatMathAndMarkdown(displayReply, !isFinal, isFinal && !guardrailTriggered);
      if (isFinal) {
        contentContainer.querySelectorAll('.typing-cursor, .math-streaming-preview').forEach(el => el.remove());
      }
      this.renderMathInElement(contentContainer);
      this.scrollToBottom(false);
    };

    const scheduleStreamRender = () => {
      if (renderPending || streamCompleted) return;
      const elapsed = performance.now() - lastRenderTime;
      if (elapsed >= RENDER_INTERVAL_MS) {
        renderPending = true;
        streamRafId = requestAnimationFrame(() => {
          streamRafId = null;
          flushStreamRender(false);
        });
      } else {
        renderPending = true;
        streamTimerId = setTimeout(() => {
          streamTimerId = null;
          if (streamCompleted) return;
          streamRafId = requestAnimationFrame(() => {
            streamRafId = null;
            flushStreamRender(false);
          });
        }, RENDER_INTERVAL_MS - elapsed);
      }
    };

    try {
      if (window.isStaticFirebaseHosting?.() && window.FirebaseHybridAI?.autoInitFromHosting) {
        await window.FirebaseHybridAI.autoInitFromHosting();
      }
      const useFirebaseHybrid = (
        window.isStaticFirebaseHosting?.() ||
        window.SettingsManager?.isFirebaseHybridActive?.()
      ) && window.FirebaseHybridAI?.isConfigured?.();

      if (useFirebaseHybrid) {
        let inferenceSource = null;
        await new Promise((resolve, reject) => {
          window.FirebaseHybridAI.streamSocraticChat({
            faseId: this.currentFase,
            topicName: this.currentTopicName,
            scaffoldingLevel: activeScaffold,
            messages: this.messages,
            onChunk: (chunkText) => {
              fullReply += chunkText;
              scheduleStreamRender();
            },
            onDone: (meta) => {
              guardrailTriggered = Boolean(meta?.guardrailTriggered);
              inferenceSource = meta?.inferenceSource || null;
              resolve();
            },
            onError: (err) => reject(err)
          });
        });

        streamCompleted = true;
        cancelPendingStreamRender();

        const isCloudTurn = inferenceSource === 'IN_CLOUD' || inferenceSource === 'CLOUD_VISION';
        let parsedA2ui = null;
        if (isCloudTurn && window.GuruSobatA2UI?.extractAndParse) {
          parsedA2ui = window.GuruSobatA2UI.extractAndParse(fullReply);
          fullReply = parsedA2ui.cleanText;
        } else if (window.GuruSobatA2UI?.stripStreamingA2uiBlock) {
          fullReply = window.GuruSobatA2UI.stripStreamingA2uiBlock(fullReply);
        }
        flushStreamRender(true);

        if (parsedA2ui?.surface && window.GuruSobatA2UI?.renderSurface) {
          const surfaceEl = window.GuruSobatA2UI.renderSurface(parsedA2ui.surface, {
            onAction: (event) => {
              if (event?.userMessageText) {
                this.sendMessage(event.userMessageText);
              }
            },
            renderMath: (el) => this.renderMathInElement(el)
          });
          if (surfaceEl) {
            contentContainer.parentNode.insertBefore(surfaceEl, contentContainer.nextSibling);
            this.scrollToBottom(false);
          }
        }

        if (inferenceSource && inferenceSource !== 'GUARDRAIL') {
          const srcBadge = document.createElement('div');
          const isLocalNano = inferenceSource === 'ON_DEVICE';
          srcBadge.className = isLocalNano
            ? 'mb-2 inline-flex items-center gap-1.5 px-2.5 py-0.5 rounded-full text-[11px] font-semibold bg-emerald-100 text-emerald-800 border border-emerald-200'
            : 'mb-2 inline-flex items-center gap-1.5 px-2.5 py-0.5 rounded-full text-[11px] font-semibold bg-blue-100 text-blue-800 border border-blue-200';
          srcBadge.innerHTML = isLocalNano
            ? '<span>🟢</span><span>On-Device &bull; Gemini Nano</span>'
            : '<span>☁️</span><span>Cloud Fallback &bull; Gemini</span>';
          contentContainer.parentNode.insertBefore(srcBadge, contentContainer);
        }

        const ttsBtn = assistantDiv.querySelector('.btn-tts-speak');
        if (ttsBtn && fullReply && typeof window.speakMathText === 'function') {
          ttsBtn.classList.remove('hidden');
          ttsBtn.classList.add('flex');
          ttsBtn.addEventListener('click', () => window.speakMathText(fullReply, ttsBtn));
        }

        if (guardrailTriggered) {
          const badge = document.createElement('div');
          badge.className = 'mb-2 inline-flex items-center gap-1.5 px-2.5 py-0.5 rounded-full text-xs font-semibold bg-amber-100 text-amber-800 border border-amber-300';
          badge.innerHTML = '🛡️ <span>Pedagogical Guardrail: Memandu Proses Berpikir</span>';
          contentContainer.parentNode.insertBefore(badge, contentContainer);
        }

        this.messages.push({ role: 'assistant', content: fullReply });
        this.persistLocalWebSession();
        this.attachAssistantQuickChips(assistantDiv.querySelector('.chat-bubble-assistant'));
        return;
      }

      const response = await fetch('/api/chat/message', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({
          session_id: this.sessionId,
          student_name: this.studentName,
          scaffolding_level: activeScaffold,
          messages: this.messages,
          stream: true
        })
      });

      if (!response.ok) {
        throw new Error(`HTTP Error: ${response.status}`);
      }

      const reader = response.body.getReader();
      const decoder = new TextDecoder('utf-8');
      let buffer = '';
      let isTruncated = false;
      let streamError = false;
      let errorDetail = '';
      let thinkingContainer = null;

      while (true) {
        const { value, done } = await reader.read();
        if (done) break;

        buffer += decoder.decode(value, { stream: true });
        const lines = buffer.split('\n');
        buffer = lines.pop();

        for (const line of lines) {
          if (line.startsWith('data: ')) {
            const dataStr = line.substring(6).trim();
            if (!dataStr) continue;
            try {
              const data = JSON.parse(dataStr);
              
              if (data.reasoning && !fullReply) {
                if (!thinkingContainer) {
                  thinkingContainer = document.createElement('div');
                  thinkingContainer.className = 'mb-2.5 p-2 rounded-lg bg-indigo-50/80 border border-indigo-100 text-xs text-indigo-700 flex items-center gap-2 animate-pulse';
                  thinkingContainer.innerHTML = '<span>🧠</span><span class="font-medium">Guru-Sobat sedang menganalisis & merancang bimbingan Sokratik...</span>';
                  contentContainer.parentNode.insertBefore(thinkingContainer, contentContainer);
                }
              }

              if (data.chunk) {
                if (thinkingContainer) {
                  thinkingContainer.remove();
                  thinkingContainer = null;
                }
                fullReply += data.chunk;
                scheduleStreamRender();
              }

              if (data.guardrail_triggered) {
                guardrailTriggered = true;
              }

              if (data.truncated) {
                isTruncated = true;
              }

              if (data.error) {
                streamError = true;
                errorDetail = data.error_detail || 'Terjadi kesalahan komunikasi model.';
              }

              if (data.done) {
                console.log("[Guru-Sobat Chat] Stream complete:", { finish_reason: data.finish_reason, truncated: data.truncated });
              }
            } catch (err) {
              console.error("JSON parse error:", err);
            }
          }
        }
      }

      if (thinkingContainer) {
        thinkingContainer.remove();
      }

      // Cancel any pending throttled stream timer/RAF before final pass
      streamCompleted = true;
      cancelPendingStreamRender();

      // Final high-fidelity pass once stream is complete
      flushStreamRender(true);

      // Enable Read-Aloud TTS button on completed assistant bubble
      const ttsBtn = assistantDiv.querySelector('.btn-tts-speak');
      if (ttsBtn && fullReply && typeof window.speakMathText === 'function') {
        ttsBtn.classList.remove('hidden');
        ttsBtn.classList.add('flex');
        ttsBtn.addEventListener('click', () => window.speakMathText(fullReply, ttsBtn));
      }

      if (guardrailTriggered) {
        const badge = document.createElement('div');
        badge.className = 'mb-2 inline-flex items-center gap-1.5 px-2.5 py-0.5 rounded-full text-xs font-semibold bg-amber-100 text-amber-800 border border-amber-300';
        badge.innerHTML = '🛡️ <span>Pedagogical Guardrail: Memandu Proses Berpikir</span>';
        contentContainer.parentNode.insertBefore(badge, contentContainer);
      }

      if (isTruncated) {
        const truncBanner = document.createElement('div');
        truncBanner.className = 'mt-3 p-2.5 rounded-xl bg-amber-50 border border-amber-200 text-xs text-amber-900 flex flex-wrap items-center justify-between gap-2 shadow-xs';
        truncBanner.innerHTML = `
          <div class="flex items-center gap-1.5 font-medium">
            <span>⚠️</span>
            <span>Respons terhenti sebelum selesai (batas token model tercapai).</span>
          </div>
          <button type="button" class="btn-continue-chat px-3 py-1 bg-amber-600 hover:bg-amber-700 text-white rounded-lg font-semibold text-xs transition shadow-xs flex items-center gap-1 cursor-pointer">
            <span>▶️ Lanjutkan Jawaban</span>
          </button>
        `;
        const continueBtn = truncBanner.querySelector('.btn-continue-chat');
        continueBtn.addEventListener('click', () => {
          truncBanner.remove();
          this.sendMessage('Lanjutkan penjelasanmu dari kalimat terakhir tadi.');
        });
        contentContainer.appendChild(truncBanner);
      }

      if (streamError) {
        const errBanner = document.createElement('div');
        errBanner.className = 'mt-3 p-2.5 rounded-xl bg-rose-50 border border-rose-200 text-xs text-rose-900 flex flex-wrap items-center justify-between gap-2';
        errBanner.innerHTML = `
          <div class="flex items-center gap-1.5 font-medium">
            <span>⚠️</span>
            <span>${errorDetail || 'Terjadi gangguan komunikasi model.'}</span>
          </div>
          <button type="button" class="btn-retry-chat px-3 py-1 bg-rose-600 hover:bg-rose-700 text-white rounded-lg font-semibold text-xs transition shadow-xs flex items-center gap-1 cursor-pointer">
            <span>🔄 Coba Lagi</span>
          </button>
        `;
        const retryBtn = errBanner.querySelector('.btn-retry-chat');
        retryBtn.addEventListener('click', () => {
          errBanner.remove();
          this.sendMessage(text);
        });
        contentContainer.appendChild(errBanner);
      }

      this.messages.push({ role: 'assistant', content: fullReply });
      this.attachAssistantQuickChips(assistantDiv.querySelector('.chat-bubble-assistant'));
    } catch (error) {
      console.error("Chat error:", error);
      contentContainer.innerHTML = `
        <div class="p-3 bg-rose-50 border border-rose-200 rounded-xl text-xs text-rose-800 space-y-2">
          <div class="font-semibold flex items-center gap-1.5">
            <span>⚠️</span>
            <span>Terjadi kendala teknis: ${error.message}</span>
          </div>
          <button type="button" class="btn-retry-chat-catch px-3 py-1 bg-rose-600 hover:bg-rose-700 text-white rounded-lg font-medium transition cursor-pointer">
            🔄 Coba Lagi
          </button>
        </div>
      `;
      const retryBtn = contentContainer.querySelector('.btn-retry-chat-catch');
      if (retryBtn) {
        retryBtn.addEventListener('click', () => {
          this.sendMessage(text);
        });
      }
    } finally {
      streamCompleted = true;
      cancelPendingStreamRender();
      this.isStreaming = false;
      if (bubbleAvatar) {
        bubbleAvatar.setAttribute('data-state', 'IDLE');
      }
      if (!this.isListening && document.getElementById('header-tutor-avatar')?.getAttribute('data-state') !== 'CELEBRATING') {
        this.setTutorAvatarState('IDLE');
      }
      contentContainer.querySelectorAll('.typing-cursor, .math-streaming-preview').forEach(el => el.remove());
      this.renderMathInElement(contentContainer);
      this.updateSessionsCountBadge();
    }
  },

  saveWhiteboardSnapshot() {
    if (!this.whiteboardCanvas || !this.whiteboardCtx) return;
    if (this.whiteboardCanvas.width === 0 || this.whiteboardCanvas.height === 0) return;
    try {
      const snap = this.whiteboardCtx.getImageData(0, 0, this.whiteboardCanvas.width, this.whiteboardCanvas.height);
      this.whiteboardHistory.push(snap);
      if (this.whiteboardHistory.length > 10) {
        this.whiteboardHistory.shift();
      }
      const undoBtn = document.getElementById('btn-undo-whiteboard');
      if (undoBtn) undoBtn.disabled = this.whiteboardHistory.length === 0;
    } catch (e) {
      console.warn("Whiteboard snapshot warning:", e);
    }
  },

  undoWhiteboard() {
    if (!this.whiteboardCtx || !this.whiteboardCanvas || this.whiteboardHistory.length === 0) return;
    const prevSnap = this.whiteboardHistory.pop();
    if (prevSnap) {
      this.whiteboardCtx.putImageData(prevSnap, 0, 0);
    }
    const undoBtn = document.getElementById('btn-undo-whiteboard');
    if (undoBtn) undoBtn.disabled = this.whiteboardHistory.length === 0;
  },

  initWhiteboard() {
    this.whiteboardCanvas = document.getElementById('whiteboard-canvas');
    if (!this.whiteboardCanvas) return;

    this.whiteboardCtx = this.whiteboardCanvas.getContext('2d', { willReadFrequently: true });
    this.resizeCanvas();
    window.addEventListener('resize', () => this.resizeCanvas());

    const canvas = this.whiteboardCanvas;
    const ctx = this.whiteboardCtx;

    const getPos = (e) => {
      const rect = canvas.getBoundingClientRect();
      const clientX = e.clientX !== undefined ? e.clientX : (e.touches && e.touches[0] ? e.touches[0].clientX : 0);
      const clientY = e.clientY !== undefined ? e.clientY : (e.touches && e.touches[0] ? e.touches[0].clientY : 0);
      return {
        x: clientX - rect.left,
        y: clientY - rect.top
      };
    };

    const startDraw = (e) => {
      if (e.cancelable && e.type.startsWith('touch')) e.preventDefault();
      this.saveWhiteboardSnapshot();
      this.isDrawing = true;
      const pos = getPos(e);
      if (this.isEraser) {
        ctx.globalCompositeOperation = 'destination-out';
        ctx.lineWidth = this.penSize || 24;
      } else {
        ctx.globalCompositeOperation = 'source-over';
        ctx.lineWidth = this.penSize || 3;
        ctx.strokeStyle = this.penColor || '#1d4ed8';
      }
      ctx.lineCap = 'round';
      ctx.lineJoin = 'round';
      ctx.beginPath();
      ctx.moveTo(pos.x, pos.y);
      ctx.lineTo(pos.x, pos.y);
      ctx.stroke();
    };

    const draw = (e) => {
      if (!this.isDrawing) return;
      if (e.cancelable && e.type.startsWith('touch')) e.preventDefault();
      const pos = getPos(e);
      ctx.lineTo(pos.x, pos.y);
      ctx.stroke();
    };

    const stopDraw = () => {
      if (this.isDrawing) {
        this.isDrawing = false;
        ctx.beginPath();
      }
    };

    canvas.addEventListener('mousedown', startDraw);
    canvas.addEventListener('mousemove', draw);
    canvas.addEventListener('mouseup', stopDraw);
    canvas.addEventListener('mouseleave', stopDraw);

    canvas.addEventListener('touchstart', startDraw, { passive: false });
    canvas.addEventListener('touchmove', draw, { passive: false });
    canvas.addEventListener('touchend', stopDraw);
  },

  toggleWhiteboard() {
    const wbPanel = document.getElementById('whiteboard-panel');
    const btnTop = document.getElementById('btn-toggle-whiteboard-top');
    const btnShortcut = document.getElementById('btn-scratchpad-input-shortcut');
    if (!wbPanel) return;

    const isCurrentlyHidden = wbPanel.classList.contains('hidden');
    wbPanel.classList.toggle('hidden');

    if (btnTop) {
      btnTop.classList.toggle('bg-blue-100', isCurrentlyHidden);
      btnTop.classList.toggle('text-blue-800', isCurrentlyHidden);
      btnTop.classList.toggle('border-blue-300', isCurrentlyHidden);
    }
    if (btnShortcut) {
      btnShortcut.classList.toggle('bg-blue-100', isCurrentlyHidden);
      btnShortcut.classList.toggle('text-blue-700', isCurrentlyHidden);
    }

    if (isCurrentlyHidden) {
      setTimeout(() => this.resizeCanvas(), 60);
    }
  },

  resizeCanvas() {
    if (!this.whiteboardCanvas) return;
    const wrapper = document.getElementById('whiteboard-canvas-wrapper') || this.whiteboardCanvas.parentElement;
    if (!wrapper) return;
    const rect = wrapper.getBoundingClientRect();
    if (rect.width > 0 && rect.height > 0) {
      let temp = null;
      if (this.whiteboardCanvas.width > 0 && this.whiteboardCanvas.height > 0) {
        temp = document.createElement('canvas');
        temp.width = this.whiteboardCanvas.width;
        temp.height = this.whiteboardCanvas.height;
        const tCtx = temp.getContext('2d');
        if (tCtx) tCtx.drawImage(this.whiteboardCanvas, 0, 0);
      }
      this.whiteboardCanvas.width = rect.width;
      this.whiteboardCanvas.height = rect.height;
      if (temp && this.whiteboardCtx) {
        this.whiteboardCtx.drawImage(temp, 0, 0);
      }
    }
  },

  clearWhiteboard() {
    if (!this.whiteboardCtx || !this.whiteboardCanvas) return;
    if (!this.isCanvasBlank()) {
      this.saveWhiteboardSnapshot();
    }
    this.whiteboardCtx.clearRect(0, 0, this.whiteboardCanvas.width, this.whiteboardCanvas.height);
    this.whiteboardCtx.beginPath();
  },

  toggleWhiteboardExpand() {
    const wbPanel = document.getElementById('whiteboard-panel');
    if (!wbPanel) return;
    this.isWhiteboardExpanded = !this.isWhiteboardExpanded;
    wbPanel.classList.toggle('wb-expanded', this.isWhiteboardExpanded);
    setTimeout(() => this.resizeCanvas(), 220);
  },

  isCanvasBlank() {
    if (!this.whiteboardCanvas || !this.whiteboardCtx) return true;
    const { width, height } = this.whiteboardCanvas;
    if (width === 0 || height === 0) return true;
    try {
      const imgData = this.whiteboardCtx.getImageData(0, 0, width, height);
      const data = imgData.data;
      for (let i = 3; i < data.length; i += 4) {
        if (data[i] > 10) return false;
      }
      return true;
    } catch {
      return false;
    }
  },

  exportCanvasToBlob() {
    return new Promise((resolve) => {
      if (!this.whiteboardCanvas) return resolve(null);
      const exportCanvas = document.createElement('canvas');
      exportCanvas.width = this.whiteboardCanvas.width;
      exportCanvas.height = this.whiteboardCanvas.height;
      const eCtx = exportCanvas.getContext('2d');
      // Solid white background for high-contrast vision AI analysis
      eCtx.fillStyle = '#ffffff';
      eCtx.fillRect(0, 0, exportCanvas.width, exportCanvas.height);
      eCtx.drawImage(this.whiteboardCanvas, 0, 0);
      exportCanvas.toBlob((blob) => resolve(blob), 'image/png');
    });
  },

  attachAssistantQuickChips(assistantBubble) {
    if (!assistantBubble || assistantBubble.querySelector('.assistant-quick-chips')) return;
    const chipsDiv = document.createElement('div');
    chipsDiv.className = 'assistant-quick-chips mt-3 pt-2.5 border-t border-slate-100 flex flex-wrap items-center gap-1.5 text-xs text-slate-500';
    chipsDiv.innerHTML = `
      <span class="text-[10px] font-bold text-slate-400 uppercase tracking-wider mr-1">Respon Cepat:</span>
      <button type="button" class="chip-ask-hint suggestion-pill text-[11px] py-1 px-2.5 bg-blue-50/80 text-blue-700 border-blue-200/80 hover:bg-blue-100 cursor-pointer shadow-2xs">
        <span>💡</span> Butuh Clue
      </button>
      <button type="button" class="chip-ask-analogy suggestion-pill text-[11px] py-1 px-2.5 bg-amber-50/80 text-amber-800 border-amber-200/80 hover:bg-amber-100 cursor-pointer shadow-2xs">
        <span>🍎</span> Contoh Angka Kecil
      </button>
      <button type="button" class="chip-check-step suggestion-pill text-[11px] py-1 px-2.5 bg-emerald-50/80 text-emerald-800 border-emerald-200/80 hover:bg-emerald-100 cursor-pointer shadow-2xs">
        <span>✅</span> Cek Pemahamanku
      </button>
      <button type="button" class="chip-open-wb suggestion-pill text-[11px] py-1 px-2.5 bg-indigo-50/80 text-indigo-700 border-indigo-200/80 hover:bg-indigo-100 cursor-pointer shadow-2xs">
        <span>✏️</span> Coret di Papan
      </button>
    `;

    chipsDiv.querySelector('.chip-ask-hint').addEventListener('click', () => {
      this.sendMessage('💡 Guru-Sobat, berikan saya petunjuk langkah awal (clue kecil) untuk melanjutkan, tanpa membocorkan jawabannya ya.', 'level_2_langkah_awal');
    });

    chipsDiv.querySelector('.chip-ask-analogy').addEventListener('click', () => {
      this.sendMessage('🍎 Bisakah kamu buatkan analogi atau contoh dengan angka yang lebih kecil agar saya lebih paham?', 'level_3_analogi');
    });

    chipsDiv.querySelector('.chip-check-step').addEventListener('click', () => {
      const input = document.getElementById('chat-input');
      if (input) {
        input.value = 'Menurut perhitunganku, langkah selanjutnya adalah ';
        input.focus();
      }
    });

    chipsDiv.querySelector('.chip-open-wb').addEventListener('click', () => {
      this.toggleWhiteboard();
    });

    assistantBubble.appendChild(chipsDiv);
  },

  stagePhotoAttachment(file) {
    if (!file) return;
    if (this.pendingImagePreviewUrl) {
      URL.revokeObjectURL(this.pendingImagePreviewUrl);
    }
    this.pendingImageFile = file;
    this.pendingImagePreviewUrl = URL.createObjectURL(file);

    const previewBar = document.getElementById('photo-attachment-preview');
    const thumb = document.getElementById('photo-preview-thumb');
    const nameEl = document.getElementById('photo-preview-name');
    const input = document.getElementById('chat-input');

    if (thumb) thumb.src = this.pendingImagePreviewUrl;
    if (nameEl) nameEl.textContent = file.name || 'foto_soal_matematika.png';
    if (previewBar) {
      previewBar.classList.remove('hidden');
      previewBar.classList.add('flex');
    }
    if (input) {
      if (!input.value.trim()) {
        input.value = 'Bimbing saya memahami soal pada foto ini langkah demi langkah.';
      }
      input.focus();
      input.select();
    }
  },

  clearStagedPhoto(revoke = true) {
    if (revoke && this.pendingImagePreviewUrl) {
      URL.revokeObjectURL(this.pendingImagePreviewUrl);
    }
    this.pendingImageFile = null;
    this.pendingImagePreviewUrl = null;
    const previewBar = document.getElementById('photo-attachment-preview');
    if (previewBar) {
      previewBar.classList.add('hidden');
      previewBar.classList.remove('flex');
    }
  },

  bindEvents() {
    // Fase Change
    const faseSelect = document.getElementById('fase-select');
    if (faseSelect) {
      faseSelect.addEventListener('change', (e) => {
        this.currentFase = e.target.value;
        this.updateTopics();
      });
    }

    // Topic Change
    const topicSelect = document.getElementById('topic-select');
    if (topicSelect) {
      topicSelect.addEventListener('change', (e) => {
        this.currentTopicId = e.target.value;
        const opt = e.target.options[e.target.selectedIndex];
        this.currentTopicName = opt ? opt.textContent : '';
        this.updateRibbon();
        this.renderProblemBank();
      });
    }

    // Scaffolding Level Change
    const scaffoldSelect = document.getElementById('scaffold-select');
    if (scaffoldSelect) {
      scaffoldSelect.addEventListener('change', (e) => {
        this.scaffoldingLevel = e.target.value;
      });
    }

    // 4-Step Socratic Problem-Solving Stage Pills
    const stepTracker = document.getElementById('socratic-step-tracker');
    if (stepTracker) {
      const stagePrompts = {
        1: '🔍 Mari kita mulai dari Tahap 1 (Pahami Soal): Bantu saya mengidentifikasi apa saja informasi yang diketahui dan apa yang ditanyakan pada soal ini.',
        2: '📐 Mari masuk ke Tahap 2 (Susun Model): Konsep atau model persamaan matematika apa yang tepat untuk menghubungkan informasi pada soal ini?',
        3: '✏️ Mari lanjut ke Tahap 3 (Uji Hitungan): Bimbing saya menyusun langkah perhitungan dari model matematika tadi satu per satu.',
        4: '✅ Mari lakukan Tahap 4 (Cek Hasil): Bagaimana cara kita memeriksa kembali apakah hasil perhitungan tadi sudah masuk akal dan tepat?'
      };
      stepTracker.addEventListener('click', (e) => {
        const pill = e.target.closest('.socratic-stage-pill');
        if (!pill) return;
        const stage = parseInt(pill.dataset.stage || '1', 10);
        this.updateSocraticStage(stage);
        if (stagePrompts[stage]) {
          this.sendMessage(stagePrompts[stage]);
        }
      });
    }

    // Scroll-to-Bottom Floating Pill Listener
    const chatContainer = document.getElementById('chat-messages');
    const btnScrollBottom = document.getElementById('btn-scroll-bottom');
    if (chatContainer && btnScrollBottom) {
      chatContainer.addEventListener('scroll', () => {
        const isUp = !this.isNearBottom(180);
        btnScrollBottom.classList.toggle('hidden', !isUp);
      }, { passive: true });
      btnScrollBottom.addEventListener('click', () => {
        this.scrollToBottom(true);
      });
    }

    // Problem Category Filter Buttons (Semua, Nusantara, AKM, Reguler)
    const categoryFilterContainer = document.getElementById('problem-category-filters');
    if (categoryFilterContainer) {
      categoryFilterContainer.addEventListener('click', (e) => {
        const btn = e.target.closest('.prob-filter-btn');
        if (!btn) return;
        const cat = btn.dataset.category || 'all';
        this.activeProblemCategory = cat;
        categoryFilterContainer.querySelectorAll('.prob-filter-btn').forEach(b => {
          b.classList.remove('active');
        });
        btn.classList.add('active');
        this.renderProblemBank();
      });
    }

    // Chat submit
    const btnSend = document.getElementById('btn-send-chat');
    if (btnSend) {
      btnSend.addEventListener('click', () => this.sendMessage());
    }

    // Voice Input (Web Speech API ASR)
    const btnVoice = document.getElementById('btn-voice-input');
    if (btnVoice) {
      btnVoice.addEventListener('click', () => this.toggleVoiceRecognition());
    }

    const input = document.getElementById('chat-input');
    if (input) {
      input.addEventListener('keydown', (e) => {
        if (e.key === 'Enter' && !e.shiftKey) {
          e.preventDefault();
          this.sendMessage();
        }
      });

      // Support pasting screenshots/images directly into chat input (Ctrl+V)
      input.addEventListener('paste', (e) => {
        const items = e.clipboardData && e.clipboardData.items;
        if (!items) return;
        for (const item of items) {
          if (item.type.startsWith('image/')) {
            e.preventDefault();
            const blob = item.getAsFile();
            if (blob) {
              const pastedFile = new File([blob], 'tangkapan_soal.png', { type: blob.type });
              this.stagePhotoAttachment(pastedFile);
              if (typeof window.showToast === 'function') {
                window.showToast('Gambar soal ditempelkan. Klik Kirim untuk mulai membahas!', 'info');
              }
            }
            break;
          }
        }
      });
    }

    const btnCancelPhoto = document.getElementById('btn-cancel-photo');
    if (btnCancelPhoto) {
      btnCancelPhoto.addEventListener('click', () => this.clearStagedPhoto(true));
    }

    // Sesi Baru Buttons
    const btnNewSession = document.getElementById('btn-new-session');
    const btnDrawerNewSession = document.getElementById('btn-drawer-new-session');
    if (btnNewSession) {
      btnNewSession.onclick = (e) => {
        e.preventDefault();
        this.startNewSession();
      };
    }
    if (btnDrawerNewSession) {
      btnDrawerNewSession.onclick = (e) => {
        e.preventDefault();
        this.startNewSession();
      };
    }

    const btnDeleteAllHistory = document.getElementById('btn-delete-all-history');
    if (btnDeleteAllHistory) {
      btnDeleteAllHistory.addEventListener('click', async (e) => {
        e.preventDefault();
        const confirmed = await this.confirmDeleteHistoryDialog(
          'Hapus Semua Riwayat?',
          'Seluruh riwayat percakapan akan dihapus secara permanen dan tidak dapat dikembalikan.'
        );
        if (confirmed) {
          await this.deleteAllSessions();
        }
      });
    }

    // Toggle History Drawer
    const btnToggleHistory = document.getElementById('btn-toggle-history');
    const btnCloseHistory = document.getElementById('btn-close-history');
    if (btnToggleHistory) {
      btnToggleHistory.onclick = (e) => {
        e.preventDefault();
        this.toggleHistoryDrawer();
      };
    }
    if (btnCloseHistory) {
      btnCloseHistory.onclick = (e) => {
        e.preventDefault();
        this.closeHistoryDrawer();
      };
    }

    // Clear Chat
    const btnClearChat = document.getElementById('btn-clear-chat');
    if (btnClearChat) {
      btnClearChat.addEventListener('click', () => {
        if (confirm("Bersihkan tampilan percakapan sesi ini? (Riwayat tetap tersimpan di server)")) {
          document.getElementById('chat-stream-inner').innerHTML = '';
          this.messages = [];
          this.updateSocraticStage(1);
          this.addWelcomeMessage();
        }
      });
    }

    // Socratic Hint Ladder Quick Actions
    const hintLadderActions = [
      {
        id: 'btn-hint-step',
        text: '💡 Guru-Sobat, berikan saya petunjuk langkah awal (clue kecil) untuk memulai, tanpa membocorkan jawabannya ya.',
        scaffold: 'level_2_langkah_awal'
      },
      {
        id: 'btn-hint-concept',
        text: '📐 Konsep, rumus, atau teorema apa yang paling mendasari soal ini?',
        scaffold: 'level_1_konsep'
      },
      {
        id: 'btn-hint-analogy',
        text: '🍎 Bisakah kamu buatkan analogi kehidupan nyata atau contoh dengan angka yang lebih kecil agar saya terbayang polanya?',
        scaffold: 'level_3_analogi'
      },
      {
        id: 'btn-hint-breakdown',
        text: '🧩 Soal ini terasa cukup panjang bagi saya. Tolong pecah menjadi 2 langkah kecil yang bisa saya selesaikan satu per satu.',
        scaffold: 'level_4_pecah_langkah'
      },
      {
        id: 'btn-hint-stuck',
        text: '🤔 Saya bingung dan buntu di langkah ini. Tolong bimbing alur berpikir selanjutnya ya.',
        scaffold: 'adaptive'
      }
    ];

    hintLadderActions.forEach(action => {
      const btn = document.getElementById(action.id);
      if (btn) {
        btn.addEventListener('click', () => {
          this.sendMessage(action.text, action.scaffold);
        });
      }
    });

    const btnOpenWbFromHint = document.getElementById('btn-hint-open-whiteboard');
    if (btnOpenWbFromHint) {
      btnOpenWbFromHint.addEventListener('click', () => {
        this.toggleWhiteboard();
      });
    }

    // Sidebar Toggles
    const sidebar = document.getElementById('student-sidebar');
    const btnToggleSidebar = document.getElementById('btn-toggle-sidebar');
    const btnShowSidebar = document.getElementById('btn-show-sidebar');

    if (btnToggleSidebar && sidebar) {
      btnToggleSidebar.addEventListener('click', () => {
        sidebar.classList.add('-ml-80');
        if (btnShowSidebar) btnShowSidebar.classList.remove('hidden');
      });
    }

    if (btnShowSidebar && sidebar) {
      btnShowSidebar.addEventListener('click', () => {
        sidebar.classList.remove('-ml-80');
        btnShowSidebar.classList.add('hidden');
      });
    }

    // Whiteboard Panel Toggles
    const btnToggleTop = document.getElementById('btn-toggle-whiteboard-top');
    const btnScratchShortcut = document.getElementById('btn-scratchpad-input-shortcut');
    const btnCloseWb = document.getElementById('btn-close-whiteboard');
    const btnUndoWb = document.getElementById('btn-undo-whiteboard');
    const btnExpandWb = document.getElementById('btn-expand-whiteboard');

    if (btnToggleTop) {
      btnToggleTop.onclick = (e) => {
        e.preventDefault();
        this.toggleWhiteboard();
      };
    }
    if (btnScratchShortcut) {
      btnScratchShortcut.onclick = (e) => {
        e.preventDefault();
        this.toggleWhiteboard();
      };
    }
    if (btnCloseWb) {
      btnCloseWb.onclick = (e) => {
        e.preventDefault();
        this.toggleWhiteboard();
      };
    }
    if (btnUndoWb) {
      btnUndoWb.addEventListener('click', () => this.undoWhiteboard());
    }
    if (btnExpandWb) {
      btnExpandWb.addEventListener('click', () => this.toggleWhiteboardExpand());
    }

    // Whiteboard Clear & Pen Colors
    const btnClearWb = document.getElementById('btn-clear-whiteboard');
    if (btnClearWb) btnClearWb.addEventListener('click', () => this.clearWhiteboard());

    const penIndigo = document.getElementById('wb-pen-indigo');
    const penBlack = document.getElementById('wb-pen-black');
    const penEmerald = document.getElementById('wb-pen-emerald');
    const penRose = document.getElementById('wb-pen-rose');
    const penEraser = document.getElementById('wb-pen-eraser');

    const resetPenRings = () => {
      [penIndigo, penBlack, penEmerald, penRose].forEach(p => {
        if (p) p.classList.remove('ring-2', 'ring-blue-300', 'ring-slate-400', 'ring-emerald-300', 'ring-rose-300');
      });
    };

    const setEraserMode = (isEraserActive) => {
      this.isEraser = isEraserActive;
      resetPenRings();
      if (isEraserActive) {
        if (penEraser) {
          penEraser.classList.remove('bg-white', 'border-slate-200', 'text-slate-700');
          penEraser.classList.add('bg-blue-100', 'border-blue-400', 'text-blue-800', 'font-bold', 'ring-2', 'ring-blue-300');
        }
        this.penSize = 24;
        if (this.whiteboardCanvas) this.whiteboardCanvas.style.cursor = 'cell';
      } else {
        if (penEraser) {
          penEraser.classList.remove('bg-blue-100', 'border-blue-400', 'text-blue-800', 'font-bold', 'ring-2', 'ring-blue-300');
          penEraser.classList.add('bg-white', 'border-slate-200', 'text-slate-700');
        }
        this.penSize = 3;
        if (this.whiteboardCanvas) this.whiteboardCanvas.style.cursor = 'crosshair';
      }
    };

    if (penIndigo) penIndigo.addEventListener('click', () => {
      setEraserMode(false);
      penIndigo.classList.add('ring-2', 'ring-blue-300');
      this.penColor = '#1d4ed8';
    });

    if (penBlack) penBlack.addEventListener('click', () => {
      setEraserMode(false);
      penBlack.classList.add('ring-2', 'ring-slate-400');
      this.penColor = '#0f172a';
    });

    if (penEmerald) penEmerald.addEventListener('click', () => {
      setEraserMode(false);
      penEmerald.classList.add('ring-2', 'ring-emerald-300');
      this.penColor = '#16a34a';
    });

    if (penRose) penRose.addEventListener('click', () => {
      setEraserMode(false);
      penRose.classList.add('ring-2', 'ring-rose-300');
      this.penColor = '#dc2626';
    });

    if (penEraser) penEraser.addEventListener('click', () => {
      setEraserMode(true);
    });

    // Whiteboard Paper Backgrounds
    const canvasWrapper = document.getElementById('whiteboard-canvas-wrapper');
    const bgGrid = document.getElementById('wb-bg-grid');
    const bgRuled = document.getElementById('wb-bg-ruled');
    const bgBlank = document.getElementById('wb-bg-blank');

    if (bgGrid && canvasWrapper) {
      bgGrid.addEventListener('click', () => {
        canvasWrapper.className = 'flex-1 relative overflow-hidden math-grid-bg bg-white';
        bgGrid.className = 'px-2 py-1 rounded-lg bg-blue-100 text-blue-800 font-bold text-[10px]';
        bgRuled.className = 'px-2 py-1 rounded-lg bg-white border border-slate-200 text-slate-600 text-[10px]';
        bgBlank.className = 'px-2 py-1 rounded-lg bg-white border border-slate-200 text-slate-600 text-[10px]';
      });
    }

    if (bgRuled && canvasWrapper) {
      bgRuled.addEventListener('click', () => {
        canvasWrapper.className = 'flex-1 relative overflow-hidden math-ruled-bg bg-white';
        bgRuled.className = 'px-2 py-1 rounded-lg bg-blue-100 text-blue-800 font-bold text-[10px]';
        bgGrid.className = 'px-2 py-1 rounded-lg bg-white border border-slate-200 text-slate-600 text-[10px]';
        bgBlank.className = 'px-2 py-1 rounded-lg bg-white border border-slate-200 text-slate-600 text-[10px]';
      });
    }

    if (bgBlank && canvasWrapper) {
      bgBlank.addEventListener('click', () => {
        canvasWrapper.className = 'flex-1 relative overflow-hidden bg-white';
        bgBlank.className = 'px-2 py-1 rounded-lg bg-blue-100 text-blue-800 font-bold text-[10px]';
        bgGrid.className = 'px-2 py-1 rounded-lg bg-white border border-slate-200 text-slate-600 text-[10px]';
        bgRuled.className = 'px-2 py-1 rounded-lg bg-white border border-slate-200 text-slate-600 text-[10px]';
      });
    }

    // Direct Ask Scratchpad to Tutor with Vision AI
    const btnSubmitScratchpad = document.getElementById('btn-submit-scratchpad-chat');
    if (btnSubmitScratchpad && this.whiteboardCanvas) {
      btnSubmitScratchpad.addEventListener('click', async () => {
        if (this.isCanvasBlank()) {
          const hintSpan = document.getElementById('wb-status-hint');
          if (hintSpan) {
            hintSpan.textContent = '⚠️ Coret dulu langkahmu!';
            hintSpan.className = 'text-[10px] text-amber-600 font-bold animate-pulse';
            setTimeout(() => {
              hintSpan.textContent = 'Siap diperiksa';
              hintSpan.className = 'text-[10px] text-slate-400 font-semibold';
            }, 3000);
          }
          if (typeof window.showToast === 'function') {
            window.showToast('Papan coretan masih kosong! Tulis dulu perhitungan atau sketsamu ✏️', 'warning');
          }
          return;
        }

        const blob = await this.exportCanvasToBlob();
        if (!blob) return;

        const previewUrl = URL.createObjectURL(blob);
        const imageFile = new File([blob], 'coretan_papan_tulis.png', { type: 'image/png' });

        // If on small/medium screen, close whiteboard panel so student sees the response
        if (window.innerWidth < 1024) {
          this.toggleWhiteboard();
        }

        await this.handleImageUpload(
          imageFile,
          'Guru-Sobat, tolong periksa langkah coretan matematika saya di papan coretan ini. Apakah alur perhitungan saya sudah benar?',
          previewUrl
        );
      });
    }

    // Multimodal Image Upload (Stages inline preview bar instead of blocking window.prompt)
    const photoInput = document.getElementById('photo-upload-input');
    const btnUploadPhoto = document.getElementById('btn-upload-photo');
    if (btnUploadPhoto && photoInput) {
      btnUploadPhoto.addEventListener('click', () => photoInput.click());
      photoInput.addEventListener('change', (e) => {
        const file = e.target.files[0];
        if (!file) return;
        this.stagePhotoAttachment(file);
        photoInput.value = '';
      });
    }
  },

  async handleImageUpload(file, customPrompt = null, previewUrl = null) {
    const isScratchpad = file.name && file.name.includes('coretan');
    const defaultPrompt = isScratchpad
      ? "Guru-Sobat, tolong periksa langkah coretan matematika saya di papan coretan ini. Apakah alur perhitungan saya sudah benar?"
      : "Bimbing saya memahami soal pada foto ini langkah demi langkah.";

    const promptText = customPrompt || defaultPrompt;
    
    const imgUrl = previewUrl || URL.createObjectURL(file);
    const userCardHtml = `
      <div class="space-y-2">
        <div class="inline-flex items-center gap-1.5 px-2.5 py-0.5 rounded-md bg-white/20 text-blue-100 text-[11px] font-bold">
          <span>${isScratchpad ? '✏️' : '📷'}</span> <span>${isScratchpad ? 'Coretan Papan Tulis' : file.name}</span>
        </div>
        <div class="rounded-xl overflow-hidden border border-white/25 bg-white/10 shadow-xs max-w-xs p-1">
          <img src="${imgUrl}" alt="Coretan Siswa" class="w-full max-h-48 object-contain rounded-lg bg-white" />
        </div>
        <p class="text-xs text-blue-50 font-normal leading-relaxed">"${promptText}"</p>
      </div>
    `;

    this.appendMessage('user', promptText, false, userCardHtml);
    this.messages.push({ role: 'user', content: `[Mengunggah ${isScratchpad ? 'Coretan Papan Tulis' : 'Foto Soal'}]: ${promptText}` });
    this.updateSocraticStage();

    const formData = new FormData();
    formData.append('session_id', this.sessionId);
    formData.append('student_name', this.studentName);
    formData.append('prompt', promptText);
    formData.append('file', file);

    const streamInner = document.getElementById('chat-stream-inner');

    const loadingDiv = document.createElement('div');
    loadingDiv.className = 'chat-msg-row flex gap-3.5 mb-4 justify-start';
    loadingDiv.innerHTML = `
      ${this.renderTutorAvatarHtml('THINKING_CLOUD')}
      <div class="chat-bubble-assistant text-slate-800 p-4 border border-slate-200 bg-white shadow-2xs">
        <div class="flex items-center gap-2 text-xs font-semibold text-blue-700">
          <span class="animate-spin">⏳</span> Guru-Sobat sedang memeriksa goresan rumus & langkah perhitunganmu...
        </div>
      </div>
    `;
    streamInner.appendChild(loadingDiv);
    this.scrollToBottom(true);

    try {
      if (window.isStaticFirebaseHosting?.() && window.FirebaseHybridAI?.autoInitFromHosting) {
        await window.FirebaseHybridAI.autoInitFromHosting();
      }
      const useFirebaseHybrid = (
        window.isStaticFirebaseHosting?.() ||
        window.SettingsManager?.isFirebaseHybridActive?.()
      ) && window.FirebaseHybridAI?.isConfigured?.();

      let data;
      if (useFirebaseHybrid) {
        data = await window.FirebaseHybridAI.analyzeMultimodal({
          faseId: this.currentFase,
          topicName: this.currentTopicName,
          prompt: promptText,
          imageFile: file
        });
      } else {
        const res = await fetch('/api/chat/multimodal', {
          method: 'POST',
          body: formData
        });
        data = await res.json();
      }

      if (loadingDiv.parentNode) streamInner.removeChild(loadingDiv);
      const isCloudVision = data.inferenceSource === 'IN_CLOUD' || data.inferenceSource === 'CLOUD_VISION';
      const parsedVisionA2ui = (isCloudVision && window.GuruSobatA2UI?.extractAndParse)
        ? window.GuruSobatA2UI.extractAndParse(data.reply)
        : null;
      const visionDisplayText = parsedVisionA2ui ? parsedVisionA2ui.cleanText : data.reply;
      const assistantDiv = this.appendMessage('assistant', visionDisplayText, data.guardrail_triggered);
      if (parsedVisionA2ui?.surface && assistantDiv && window.GuruSobatA2UI?.renderSurface) {
        const msgContent = assistantDiv.querySelector('.message-content');
        const surfaceEl = window.GuruSobatA2UI.renderSurface(parsedVisionA2ui.surface, {
          onAction: (event) => {
            if (event?.userMessageText) {
              this.sendMessage(event.userMessageText);
            }
          },
          renderMath: (el) => this.renderMathInElement(el)
        });
        if (msgContent && surfaceEl) {
          msgContent.parentNode.insertBefore(surfaceEl, msgContent.nextSibling);
        }
      }
      if (useFirebaseHybrid && assistantDiv) {
        const bubble = assistantDiv.querySelector('.chat-bubble-assistant');
        if (bubble) {
          const srcBadge = document.createElement('div');
          const isLocal = data.inferenceSource === 'ON_DEVICE';
          srcBadge.className = isLocal
            ? 'mb-2 inline-flex items-center gap-1.5 px-2.5 py-0.5 rounded-full text-[11px] font-semibold bg-emerald-100 text-emerald-800 border border-emerald-200'
            : 'mb-2 inline-flex items-center gap-1.5 px-2.5 py-0.5 rounded-full text-[11px] font-semibold bg-blue-100 text-blue-800 border border-blue-200';
          srcBadge.innerHTML = isLocal
            ? '<span>🟢</span><span>On-Device &bull; Gemini Nano</span>'
            : '<span>☁️</span><span>Cloud Vision &bull; Gemini</span>';
          bubble.insertBefore(srcBadge, bubble.firstChild);
        }
      }
      this.messages.push({ role: 'assistant', content: data.reply });
      if (assistantDiv) {
        this.attachAssistantQuickChips(assistantDiv.querySelector('.chat-bubble-assistant'));
      }
    } catch (e) {
      if (loadingDiv.parentNode) streamInner.removeChild(loadingDiv);
      this.appendMessage('assistant', `⚠️ Gagal membaca gambar: ${e.message}`);
    }
  },

  toggleVoiceRecognition() {
    const SpeechRecognitionCtor = window.SpeechRecognition || window.webkitSpeechRecognition;
    if (!SpeechRecognitionCtor) {
      if (typeof window.showToast === 'function') {
        window.showToast('Browser ini belum mendukung dikte suara (Web Speech API).', 'warning');
      }
      return;
    }

    if (this.isListening && this.speechRecognition) {
      this.speechRecognition.stop();
      return;
    }

    const inputEl = document.getElementById('chat-input');
    this.voiceBaseInput = inputEl ? inputEl.value.trim() : '';

    const recognition = new SpeechRecognitionCtor();
    recognition.lang = 'id-ID';
    recognition.interimResults = true;
    recognition.continuous = false;

    recognition.onstart = () => {
      this.isListening = true;
      this.updateVoiceButtonUI(true);
    };

    recognition.onresult = (event) => {
      let transcript = '';
      for (let i = event.resultIndex; i < event.results.length; i++) {
        transcript += event.results[i][0].transcript;
      }
      if (inputEl && transcript.trim()) {
        inputEl.value = this.voiceBaseInput
          ? `${this.voiceBaseInput} ${transcript.trim()}`
          : transcript.trim();
        inputEl.dispatchEvent(new Event('input'));
      }
    };

    recognition.onerror = (event) => {
      this.isListening = false;
      this.updateVoiceButtonUI(false);
      if (event.error !== 'aborted' && event.error !== 'no-speech' && typeof window.showToast === 'function') {
        window.showToast(`Gagal mengenali suara (${event.error}).`, 'error');
      }
    };

    recognition.onend = () => {
      this.isListening = false;
      this.updateVoiceButtonUI(false);
    };

    this.speechRecognition = recognition;
    recognition.start();
  },

  updateVoiceButtonUI(listening) {
    const btn = document.getElementById('btn-voice-input');
    const label = document.getElementById('voice-input-label');
    if (listening) {
      this.setTutorAvatarState('LISTENING');
    } else if (!this.isStreaming) {
      this.setTutorAvatarState('IDLE');
    }
    if (!btn) return;
    if (listening) {
      btn.classList.add('bg-rose-100', 'text-rose-700', 'border', 'border-rose-300');
      btn.classList.remove('text-slate-500');
      if (label) {
        label.innerHTML = '<span class="inline-flex items-center gap-1.5"><span class="voice-waveform" aria-hidden="true"><span class="voice-wave-bar"></span><span class="voice-wave-bar"></span><span class="voice-wave-bar"></span><span class="voice-wave-bar"></span></span><span>Merekam...</span></span>';
      }
    } else {
      btn.classList.remove('bg-rose-100', 'text-rose-700', 'border', 'border-rose-300');
      btn.classList.add('text-slate-500');
      if (label) label.textContent = 'Suara';
    }
  }
};

window.StudentApp = StudentApp;
