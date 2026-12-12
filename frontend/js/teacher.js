// Teacher Diagnostic Dashboard and Lesson Co-Pilot Logic
const TeacherDashboard = {
  async getAuthHeaders(extra = {}) {
    const headers = { ...extra };
    const token = await window.GuruSobatAuth?.getIdToken?.();
    if (token) {
      headers['Authorization'] = `Bearer ${token}`;
    }
    return headers;
  },

  async init() {
    this.bindEvents();
    if (window.GuruSobatAuth?.isTeacher?.()) {
      await this.refreshAll();
    }
    window.addEventListener('guru-sobat-auth-changed', (e) => {
      if (e.detail?.isTeacher) {
        this.refreshAll();
      }
    });
    // Poll updates every 15 seconds if view is active and user is an authenticated teacher
    setInterval(() => {
      const teacherView = document.getElementById('view-teacher');
      if (teacherView && !teacherView.classList.contains('hidden') && window.GuruSobatAuth?.isTeacher?.()) {
        this.refreshAll();
      }
    }, 15000);
  },

  async refreshAll() {
    if (!window.GuruSobatAuth?.isTeacher?.()) return;
    await Promise.all([
      this.loadOverview(),
      this.loadAlerts(),
      this.loadHeatmap()
    ]);
  },

  async loadOverview() {
    try {
      let data = null;
      if (!window.isStaticFirebaseHosting?.()) {
        try {
          const res = await fetch('/api/teacher/overview', {
            headers: await this.getAuthHeaders()
          });
          const ctype = res.headers.get('content-type') || '';
          if (res.ok && ctype.includes('json')) {
            data = await res.json();
          }
        } catch (_) {}
      }

      if (!data && window.FirebaseHybridAI?.getOverviewStats) {
        data = window.FirebaseHybridAI.getOverviewStats();
      }
      if (!data) return;

      const elSessions = document.getElementById('stat-total-sessions');
      const elTurns = document.getElementById('stat-total-turns');
      const elAlerts = document.getElementById('stat-active-alerts');
      const elStruggles = document.getElementById('stat-total-struggles');

      if (elSessions) elSessions.textContent = data.total_sessions || 0;
      if (elTurns) elTurns.textContent = data.total_student_turns || 0;
      if (elAlerts) elAlerts.textContent = data.active_alerts || 0;
      if (elStruggles) elStruggles.textContent = data.total_struggles || 0;
    } catch (e) {
      console.error("Overview error:", e);
    }
  },

  async loadAlerts() {
    try {
      let alerts = null;
      let isLocalFallback = false;
      if (!window.isStaticFirebaseHosting?.()) {
        try {
          const res = await fetch('/api/teacher/alerts', {
            headers: await this.getAuthHeaders()
          });
          const ctype = res.headers.get('content-type') || '';
          if (res.ok && ctype.includes('json')) {
            alerts = await res.json();
          }
        } catch (_) {}
      }

      if (!alerts && window.GuruSobatAuth?.fetchTeacherClassroomAlerts) {
        const fsAlerts = await window.GuruSobatAuth.fetchTeacherClassroomAlerts();
        if (fsAlerts && fsAlerts.length > 0) {
          alerts = fsAlerts;
        }
      }

      if (!alerts && window.FirebaseHybridAI?.getLocalAlerts) {
        alerts = window.FirebaseHybridAI.getLocalAlerts();
        isLocalFallback = true;
      } else if (alerts && window.SettingsManager?.isFirebaseHybridActive?.() && window.FirebaseHybridAI?.getLocalAlerts) {
        const localOnly = window.FirebaseHybridAI.getLocalAlerts().filter(a => !String(a.id).startsWith('seed_'));
        alerts = [...localOnly, ...alerts];
      }
      if (!alerts) return;
      const container = document.getElementById('teacher-alerts-container');
      if (!container) return;

      if (alerts.length === 0) {
        container.innerHTML = `
          <div class="text-center py-10 text-slate-400">
            <span class="text-3xl block mb-2">🎉</span>
            <span class="text-xs font-medium">Tidak ada peringatan kritis saat ini. Semua siswa belajar mandiri dengan bimbingan Sokrates.</span>
          </div>
        `;
        return;
      }

      container.innerHTML = '';
      alerts.forEach(a => {
        const item = document.createElement('div');
        item.className = `p-4 rounded-2xl border transition flex flex-col md:flex-row md:items-center justify-between gap-3 ${
          a.resolved 
            ? 'bg-slate-50 border-slate-200 opacity-60' 
            : a.alert_type === 'answer_extraction'
              ? 'bg-amber-50/80 border-amber-200'
              : 'bg-rose-50/80 border-rose-200'
        }`;

        const badge = a.alert_type === 'answer_extraction'
          ? '<span class="px-2.5 py-0.5 rounded-full text-[10px] font-bold bg-amber-100 text-amber-800 border border-amber-300">Bypass Jawaban</span>'
          : '<span class="px-2.5 py-0.5 rounded-full text-[10px] font-bold bg-rose-100 text-rose-800 border border-rose-300">Kebuntuan Kognitif</span>';

        item.innerHTML = `
          <div>
            <div class="flex items-center gap-2 mb-1">
              ${badge}
              <span class="font-bold text-slate-800 text-sm">${a.student_name}</span>
              <span class="text-[11px] text-slate-500 font-mono">${a.fase_id ? a.fase_id.toUpperCase() : ''} &bull; ${a.topic_id}</span>
            </div>
            <p class="text-xs text-slate-700 leading-relaxed">${a.description}</p>
            <span class="text-[10px] text-slate-400 mt-1 block">${new Date(a.timestamp).toLocaleTimeString('id-ID')} WIB</span>
          </div>
          <div class="shrink-0">
            ${
              a.resolved 
                ? '<span class="text-xs text-emerald-700 font-semibold bg-emerald-50 px-2.5 py-1 rounded-lg border border-emerald-200">✓ Sudah Ditangani</span>'
                : `<button class="btn-resolve text-xs bg-white hover:bg-slate-50 text-slate-700 border border-slate-300 font-semibold px-3 py-1.5 rounded-xl shadow-2xs hover:border-slate-400 transition" data-id="${a.id}">Tandai Diintervensi</button>`
            }
          </div>
        `;
        container.appendChild(item);
      });

      // Bind resolve buttons
      container.querySelectorAll('.btn-resolve').forEach(btn => {
        btn.addEventListener('click', async (e) => {
          const alertId = e.target.getAttribute('data-id');
          if (String(alertId).startsWith('fs_')) {
            await window.GuruSobatAuth?.resolveTeacherClassroomAlert?.(alertId.replace(/^fs_/, ''));
          } else if (isLocalFallback || String(alertId).startsWith('alert_') || String(alertId).startsWith('seed_')) {
            window.FirebaseHybridAI?.resolveLocalAlert?.(alertId);
          } else {
            try {
              await fetch(`/api/teacher/alerts/${alertId}/resolve`, {
                method: 'POST',
                headers: await this.getAuthHeaders()
              });
            } catch (_) {}
          }
          await this.loadAlerts();
          await this.loadOverview();
        });
      });

    } catch (e) {
      console.error("Alerts error:", e);
    }
  },

  async loadHeatmap() {
    try {
      let data = null;
      if (!window.isStaticFirebaseHosting?.()) {
        try {
          const res = await fetch('/api/teacher/heatmap', {
            headers: await this.getAuthHeaders()
          });
          const ctype = res.headers.get('content-type') || '';
          if (res.ok && ctype.includes('json')) {
            data = await res.json();
          }
        } catch (_) {}
      }

      if (!data && window.FirebaseHybridAI?.getHeatmapStats) {
        data = window.FirebaseHybridAI.getHeatmapStats();
      }
      if (!data) return;
      const container = document.getElementById('misconception-heatmap-container');
      if (!container) return;

      if (data.length === 0) {
        container.innerHTML = `
          <div class="text-center py-8 text-slate-400 text-xs">
            Belum ada data miskonsepsi terkumpul. Data akan otomatis muncul saat siswa mulai berlatih di ruang belajar.
          </div>
        `;
        return;
      }

      container.innerHTML = '';
      const maxVal = Math.max(...data.map(d => d.total_struggles), 1);

      data.forEach(item => {
        const row = document.createElement('div');
        row.className = 'space-y-1.5';

        const pct = Math.min(100, Math.round((item.total_struggles / maxVal) * 100));

        row.innerHTML = `
          <div class="flex justify-between text-xs font-semibold text-slate-700">
            <span><strong>${item.fase_id.toUpperCase()}</strong> &bull; ${item.topic_id}</span>
            <span class="text-slate-500 font-normal">${item.total_struggles} kendala (${item.cheat_attempts || 0} pancingan)</span>
          </div>
          <div class="heatmap-bar-bg">
            <div class="heatmap-bar-fill" style="width: ${pct}%"></div>
          </div>
        `;
        container.appendChild(row);
      });
    } catch (e) {
      console.error("Heatmap error:", e);
    }
  },

  bindEvents() {
    const btnRefresh = document.getElementById('btn-refresh-teacher');
    if (btnRefresh) {
      btnRefresh.addEventListener('click', () => this.refreshAll());
    }

    const btnGenerateCopilot = document.getElementById('btn-generate-copilot');
    if (btnGenerateCopilot) {
      btnGenerateCopilot.addEventListener('click', async () => {
        const fase = document.getElementById('copilot-fase-select').value;
        const topic = document.getElementById('copilot-topic-input').value.trim();
        const docType = document.getElementById('copilot-type-select').value;
        const maxTokensSelect = document.getElementById('copilot-tokens-select');
        const maxTokens = maxTokensSelect ? parseInt(maxTokensSelect.value, 10) : 4096;
        const resultContainer = document.getElementById('copilot-result-container');
        const resultContent = document.getElementById('copilot-result-content');

        if (!topic) {
          if (typeof window.showToast === 'function') {
            window.showToast('Silakan masukkan topik matematika terlebih dahulu.', 'warning');
          }
          return;
        }

        btnGenerateCopilot.disabled = true;
        btnGenerateCopilot.innerHTML = '<span>Menyusun Dokumen... ⏳</span>';
        resultContainer.classList.remove('hidden');
        resultContent.innerHTML = `
          <div class="flex items-center gap-3 text-slate-600 py-6">
            <div class="w-5 h-5 border-2 border-blue-600 border-t-transparent rounded-full animate-spin shrink-0"></div>
            <div class="space-y-1">
              <span class="text-xs font-semibold text-slate-800 block">Guru-Sobat Lesson Co-Pilot sedang menyusun ${docType}...</span>
              <span class="text-[11px] text-slate-500 block">Menghasilkan dokumen tuntas (${maxTokens} token) sesuai Capaian Pembelajaran Kurikulum Merdeka.</span>
            </div>
          </div>
        `;

        try {
          let data = null;
          const useFirebaseHybrid = window.SettingsManager?.isFirebaseHybridActive?.() && window.FirebaseHybridAI?.isConfigured?.();
          if (useFirebaseHybrid && window.FirebaseHybridAI?.generateLessonCoPilot) {
            data = await window.FirebaseHybridAI.generateLessonCoPilot({
              faseId: fase,
              topicName: topic,
              requestType: docType
            });
          } else {
            try {
              const res = await fetch('/api/teacher/copilot', {
                method: 'POST',
                headers: await this.getAuthHeaders({ 'Content-Type': 'application/json' }),
                body: JSON.stringify({
                  fase_id: fase,
                  topic_name: topic,
                  request_type: docType,
                  max_tokens: maxTokens
                })
              });
              const ctype = res.headers.get('content-type') || '';
              if (res.ok && ctype.includes('json')) {
                data = await res.json();
              }
            } catch (_) {}

            if (!data && window.FirebaseHybridAI?.generateLessonCoPilot) {
              data = await window.FirebaseHybridAI.generateLessonCoPilot({
                faseId: fase,
                topicName: topic,
                requestType: docType
              });
            }
          }
          if (!data || !data.content) {
            throw new Error("Layanan Lesson Co-Pilot belum terkonfigurasi.");
          }
          resultContent.innerHTML = typeof formatMathAndMarkdown === 'function' 
            ? formatMathAndMarkdown(data.content) 
            : (typeof marked !== 'undefined' ? marked.parse(data.content) : data.content);
          if (typeof renderMathInKaTeX === 'function') {
            renderMathInKaTeX(resultContent);
          } else if (typeof renderMathInElement === 'function') {
            renderMathInElement(resultContent, {
              delimiters: [
                { left: "$$", right: "$$", display: true },
                { left: "$", right: "$", display: false }
              ],
              throwOnError: false
            });
          }
        } catch (e) {
          resultContent.innerHTML = `<span class="text-rose-600 font-semibold text-xs">Gagal membuat materi: ${e.message}</span>`;
        } finally {
          btnGenerateCopilot.disabled = false;
          btnGenerateCopilot.innerHTML = '<span>✨ Susun Dokumen Pembelajaran</span>';
        }
      });
    }

    const btnCopyCopilot = document.getElementById('btn-copy-copilot');
    if (btnCopyCopilot) {
      btnCopyCopilot.addEventListener('click', () => {
        const text = document.getElementById('copilot-result-content').innerText;
        navigator.clipboard.writeText(text);
        const originalHtml = btnCopyCopilot.innerHTML;
        btnCopyCopilot.innerHTML = '<span>✅ Tersalin!</span>';
        setTimeout(() => {
          btnCopyCopilot.innerHTML = originalHtml;
        }, 2000);
      });
    }
  }
};

window.TeacherDashboard = TeacherDashboard;
