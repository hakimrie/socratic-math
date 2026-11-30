// Settings and Provider Management
const SettingsManager = {
  currentConfig: null,
  PROVIDER_STORAGE_KEY: 'guru_sobat_provider_mode',

  isFirebaseHybridActive() {
    if (window.isStaticFirebaseHosting?.()) {
      return true;
    }
    const saved = localStorage.getItem(this.PROVIDER_STORAGE_KEY);
    if (saved) return saved === 'firebase_hybrid';
    return Boolean(window.FirebaseHybridAI?.isConfigured?.());
  },

  async init() {
    if (window.FirebaseHybridAI?.autoInitFromHosting) {
      await window.FirebaseHybridAI.autoInitFromHosting();
    }
    await this.loadSettings();
    this.bindEvents();
    this.bindNanoProgressListener();
    this.refreshChromeNanoStatus();
  },

  renderNanoDownloadingUI({ pill, dlBtn, progressPanel, percent = null, mode = 'live_stream', checkCount = 1, checkedAt = null }) {
    const hasExactPct = typeof percent === 'number' && percent > 0;
    const isLiveStream = mode === 'live_stream';
    const timeStr = new Date(checkedAt || Date.now()).toLocaleTimeString('id-ID', {
      hour: '2-digit',
      minute: '2-digit',
      second: '2-digit'
    });

    if (pill) {
      pill.onclick = null;
      pill.className = 'inline-flex items-center gap-1.5 text-xs bg-amber-100 text-amber-900 px-3 py-1 rounded-full font-semibold border border-amber-300';
      pill.title = 'Browser sedang mengunduh model AI lokal di latar belakang';
      const pillLabel = isLiveStream && typeof percent === 'number'
        ? `Mengunduh AI Lokal: ${percent}%`
        : hasExactPct
          ? `Mengunduh di Latar Belakang (≥${percent}%)`
          : 'Mengunduh AI Lokal (Aktif)';
      pill.innerHTML = `<span class="w-2 h-2 rounded-full bg-amber-500 animate-ping shrink-0"></span><span>${pillLabel}</span>`;
    }

    // Hide action button cleanly while downloading so we never show an ambiguous disabled button
    if (dlBtn) {
      dlBtn.classList.add('hidden');
      dlBtn.disabled = true;
      dlBtn.onclick = null;
    }

    if (progressPanel) {
      progressPanel.classList.remove('hidden');
      const headline = isLiveStream && typeof percent === 'number'
        ? `Mengunduh Model AI Lokal ke Perangkat — ${percent}%`
        : hasExactPct
          ? `Unduhan AI Lokal Berjalan di Latar Belakang Browser (terakhir tercatat ≥${percent}%)`
          : 'Unduhan Model AI Lokal Sedang Berjalan Aktif di Latar Belakang';
      const barHtml = isLiveStream && typeof percent === 'number'
        ? `<div class="w-full h-2 rounded-full bg-amber-200/80 overflow-hidden">
             <div class="h-full bg-amber-500 rounded-full transition-all duration-300" style="width: ${Math.max(4, percent)}%"></div>
           </div>`
        : `<div class="w-full h-2 rounded-full bg-amber-200/80 overflow-hidden">
             <div class="h-full w-2/3 bg-gradient-to-r from-amber-400 via-emerald-500 to-amber-500 rounded-full animate-pulse"></div>
           </div>`;
      const metaRight = isLiveStream && typeof percent === 'number'
        ? `${percent}% selesai • diperbarui ${timeStr}`
        : `Aktif dipantau otomatis (#${checkCount} • ${timeStr})`;

      progressPanel.innerHTML = `
        <div class="flex flex-wrap items-center justify-between gap-2">
          <div class="flex items-center gap-2 font-semibold text-amber-950">
            <span class="w-2 h-2 rounded-full bg-emerald-500 animate-pulse shrink-0"></span>
            <span>${headline}</span>
          </div>
          <span class="text-[11px] font-mono text-amber-800">${metaRight}</span>
        </div>
        ${barHtml}
        <p class="text-[11px] text-slate-600 leading-relaxed">
          Unduhan (~4 GB, hanya sekali) tetap berjalan otomatis di latar belakang browser meskipun halaman dimuat ulang. Anda sudah dapat langsung belajar sekarang menggunakan Cloud AI — mode lokal akan otomatis aktif begitu unduhan selesai.
        </p>
      `;
    }
  },

  bindNanoProgressListener() {
    if (this._nanoListenerBound) return;
    this._nanoListenerBound = true;
    window.addEventListener('guru-sobat:nano-progress', (ev) => {
      const d = ev.detail || {};
      const pill = document.getElementById('chrome-nano-status-pill');
      const dlBtn = document.getElementById('btn-download-nano');
      const progressPanel = document.getElementById('chrome-nano-progress-panel');
      if (!pill) return;
      if (d.status === 'available') {
        pill.className = 'text-xs bg-emerald-100 text-emerald-800 px-2.5 py-1 rounded-full font-semibold border border-emerald-200';
        pill.textContent = '🟢 AI Perangkat: Aktif';
        if (dlBtn) dlBtn.classList.add('hidden');
        if (progressPanel) progressPanel.classList.add('hidden');
        this.refreshChromeNanoStatus();
      } else if (d.status === 'downloading') {
        this.renderNanoDownloadingUI({
          pill,
          dlBtn,
          progressPanel,
          percent: d.percent,
          mode: d.mode || 'live_stream',
          checkCount: d.checkCount || 1,
          checkedAt: d.checkedAt
        });
      }
    });
  },

  async loadSettings() {
    if (!window.isStaticFirebaseHosting?.()) {
      try {
        const res = await fetch('/api/settings');
        const ctype = res.headers.get('content-type') || '';
        if (res.ok && ctype.includes('json')) {
          this.currentConfig = await res.json();
        }
      } catch (e) {
        console.warn("Backend settings unavailable, using client-side defaults:", e);
      }
    }
    if (!this.currentConfig) {
      this.currentConfig = { llm_provider: 'firebase_hybrid', gemini_model: 'gemini-3.8-flash', local_slm_model: 'gemma-2-2b-it' };
    }
    if (this.isFirebaseHybridActive()) {
      this.currentConfig.llm_provider = 'firebase_hybrid';
    }
    this.render();
    this.updateNavbarBadge();
  },

  async triggerChromeNanoDownloadUI() {
    const pill = document.getElementById('chrome-nano-status-pill');
    const dlBtn = document.getElementById('btn-download-nano');
    const progressPanel = document.getElementById('chrome-nano-progress-panel');
    const diagBox = document.getElementById('chrome-nano-diagnostic');
    if (!window.FirebaseHybridAI) return;

    // Hard guard: NEVER restart or overwrite UI if a download is already in progress!
    if (window.FirebaseHybridAI.isDownloadingNano?.()) {
      if (pill) pill.onclick = null;
      if (dlBtn) {
        dlBtn.classList.add('hidden');
        dlBtn.disabled = true;
        dlBtn.onclick = null;
      }
      return;
    }

    const startPct = window.FirebaseHybridAI.getLastNanoPercent?.() || 0;
    this.renderNanoDownloadingUI({
      pill,
      dlBtn,
      progressPanel,
      percent: startPct,
      mode: 'live_stream',
      checkCount: 1,
      checkedAt: Date.now()
    });

    const mon = await window.FirebaseHybridAI.monitorChromeNanoDownload((prog) => {
      if (prog.status === 'available') {
        if (pill) {
          pill.className = 'text-xs bg-emerald-100 text-emerald-800 px-2.5 py-1 rounded-full font-semibold border border-emerald-200';
          pill.textContent = '🟢 AI Perangkat: Aktif';
          pill.onclick = null;
        }
        if (dlBtn) dlBtn.classList.add('hidden');
        if (progressPanel) progressPanel.classList.add('hidden');
      } else {
        this.renderNanoDownloadingUI({
          pill,
          dlBtn,
          progressPanel,
          percent: prog.percent,
          mode: prog.mode || 'live_stream',
          checkCount: prog.checkCount || 1,
          checkedAt: prog.checkedAt
        });
      }
    });

    if (!mon.success) {
      if (progressPanel) progressPanel.classList.add('hidden');
      if (dlBtn) {
        dlBtn.classList.remove('hidden');
        dlBtn.disabled = false;
        dlBtn.textContent = 'Aktifkan AI Lokal di Browser';
        dlBtn.onclick = () => this.triggerChromeNanoDownloadUI();
      }
      if (diagBox) {
        diagBox.classList.remove('hidden');
        diagBox.innerHTML = `
          <div class="text-amber-900 bg-amber-100 p-3 rounded-xl border border-amber-300 space-y-1">
            <div>⚠️ <strong>Model AI lokal belum dapat diunduh saat ini.</strong></div>
            <div class="text-[11px] text-slate-600">Pastikan ruang penyimpanan perangkat mencukupi (minimal 22 GB kosong). Guru-Sobat tetap berjalan lancar menggunakan mode Cloud.</div>
          </div>
        `;
      }
    }
    this.refreshChromeNanoStatus();
  },

  async refreshChromeNanoStatus() {
    const pill = document.getElementById('chrome-nano-status-pill');
    const dlBtn = document.getElementById('btn-download-nano');
    const progressPanel = document.getElementById('chrome-nano-progress-panel');
    const diagBox = document.getElementById('chrome-nano-diagnostic');
    if (!pill || !window.FirebaseHybridAI) return;

    // If a download is actively tracked in this tab, preserve its live % / heartbeat panel and keep click handlers disabled!
    if (window.FirebaseHybridAI.isDownloadingNano?.()) {
      pill.onclick = null;
      if (dlBtn) {
        dlBtn.classList.add('hidden');
        dlBtn.disabled = true;
        dlBtn.onclick = null;
      }
      return;
    }

    const res = await window.FirebaseHybridAI.checkChromeNanoAvailability();

    if (res.supported && (res.status === 'available' || res.status === 'readily')) {
      pill.className = 'text-xs bg-emerald-100 text-emerald-800 px-2.5 py-1 rounded-full font-semibold border border-emerald-200';
      pill.textContent = '🟢 AI Perangkat: Aktif';
      pill.onclick = null;
      if (dlBtn) dlBtn.classList.add('hidden');
      if (progressPanel) progressPanel.classList.add('hidden');
      if (diagBox) diagBox.classList.add('hidden');
    } else if (res.supported && res.status === 'downloading') {
      const savedPct = window.FirebaseHybridAI.getLastNanoPercent?.() || 0;
      this.renderNanoDownloadingUI({
        pill,
        dlBtn,
        progressPanel,
        percent: savedPct > 0 ? savedPct : null,
        mode: 'background_poll',
        checkCount: 1,
        checkedAt: Date.now()
      });
      if (diagBox) diagBox.classList.add('hidden');
      window.FirebaseHybridAI.startPassiveNanoAvailabilityPoll?.();
    } else if (res.supported && (res.status === 'downloadable' || res.status === 'after-download')) {
      pill.className = 'text-xs bg-amber-100 hover:bg-amber-200 text-amber-800 px-2.5 py-1 rounded-full font-semibold border border-amber-300 cursor-pointer transition';
      pill.title = 'Klik sekali untuk mengunduh model AI lokal agar hemat kuota';
      pill.textContent = '⬇️ AI Lokal Tersedia (Klik Aktifkan)';
      pill.onclick = () => this.triggerChromeNanoDownloadUI();
      if (dlBtn) {
        dlBtn.classList.remove('hidden');
        dlBtn.disabled = false;
        dlBtn.textContent = 'Aktifkan AI Lokal di Browser';
        dlBtn.onclick = () => this.triggerChromeNanoDownloadUI();
      }
      if (progressPanel) progressPanel.classList.add('hidden');
      if (diagBox) diagBox.classList.add('hidden');
    } else {
      pill.className = 'text-xs bg-blue-50 text-blue-800 px-2.5 py-1 rounded-full font-semibold border border-blue-200';
      pill.textContent = '☁️ Mode Cloud Aktif';
      pill.onclick = null;
      if (dlBtn) dlBtn.classList.add('hidden');
      if (progressPanel) progressPanel.classList.add('hidden');
      if (diagBox) diagBox.classList.add('hidden');
    }
  },

  render() {
    const cfg = this.currentConfig;
    if (!cfg) return;

    const activeProvider = this.isFirebaseHybridActive() ? 'firebase_hybrid' : (cfg.llm_provider || 'gemini');
    const isFirebase = activeProvider === 'firebase_hybrid';
    const isGemini = activeProvider === 'gemini';
    const isLocal = activeProvider === 'local_slm';

    const radioFirebase = document.getElementById('provider-firebase-radio');
    const radioGemini = document.getElementById('provider-gemini-radio');
    const radioLocal = document.getElementById('provider-local-radio');
    if (radioFirebase) radioFirebase.checked = isFirebase;
    if (radioGemini) radioGemini.checked = isGemini;
    if (radioLocal) radioLocal.checked = isLocal;

    const isHostedProd = Boolean(window.isStaticFirebaseHosting?.());
    const devProviderCards = document.getElementById('local-dev-provider-cards');
    const customCredDrawer = document.getElementById('firebase-custom-credentials-drawer');
    if (devProviderCards) {
      devProviderCards.classList.toggle('hidden', isHostedProd);
    }
    if (customCredDrawer) {
      const needsLocalSetup = !isHostedProd && !window.FirebaseHybridAI?.isConfigured?.();
      customCredDrawer.classList.toggle('hidden', !needsLocalSetup);
    }

    // Provider config visibility & highlighting
    const firebaseCard = document.getElementById('firebase-config-card');
    const geminiCard = document.getElementById('gemini-config-card');
    const localCard = document.getElementById('local-config-card');
    if (firebaseCard) {
      firebaseCard.classList.toggle('ring-2', !isHostedProd && isFirebase);
      firebaseCard.classList.toggle('ring-emerald-500/70', !isHostedProd && isFirebase);
      firebaseCard.classList.toggle('border-emerald-300', !isHostedProd && isFirebase);
    }
    if (geminiCard) {
      geminiCard.classList.toggle('hidden', isHostedProd || !isGemini);
    }
    if (localCard) {
      localCard.classList.toggle('hidden', isHostedProd || !isLocal);
    }

    // Populate Firebase Hybrid fields
    if (window.FirebaseHybridAI) {
      const fbCfg = window.FirebaseHybridAI.getConfig();
      const jsonEl = document.getElementById('setting-firebase-json');
      const modeEl = document.getElementById('setting-firebase-mode');
      const modelEl = document.getElementById('setting-firebase-model');
      const appCheckEl = document.getElementById('setting-firebase-appcheck');
      const appCheckProvEl = document.getElementById('setting-firebase-appcheck-provider');
      if (jsonEl && fbCfg.firebaseConfig && !jsonEl.value) {
        jsonEl.value = JSON.stringify(fbCfg.firebaseConfig, null, 2);
      }
      if (modeEl) modeEl.value = fbCfg.inferenceMode || 'prefer_on_device';
      if (modelEl) modelEl.value = fbCfg.cloudModel || 'gemini-3.8-flash';
      if (appCheckEl && fbCfg.appCheckSiteKey) appCheckEl.value = fbCfg.appCheckSiteKey;
      if (appCheckProvEl) appCheckProvEl.value = fbCfg.appCheckProvider || 'enterprise';
    }

    // Gemini inputs
    const keyInput = document.getElementById('setting-gemini-key');
    if (keyInput) {
      keyInput.placeholder = cfg.has_gemini_key ? `Tersimpan: ${cfg.gemini_api_key_masked}` : "Masukkan API Key Gemini (AIzaSy...)";
    }
    const geminiModelSelect = document.getElementById('setting-gemini-model');
    if (geminiModelSelect) geminiModelSelect.value = cfg.gemini_model || 'gemini-3.8-flash';

    // Local SLM inputs
    const localUrlInput = document.getElementById('setting-local-url');
    if (localUrlInput) localUrlInput.value = cfg.local_slm_base_url || 'http://127.0.0.1:11434/v1';

    const localModelInput = document.getElementById('setting-local-model');
    if (localModelInput) localModelInput.value = cfg.local_slm_model || 'gemma-2-2b-it';
  },

  updateNavbarBadge() {
    const badge = document.getElementById('active-model-badge');
    if (!badge || !this.currentConfig) return;

    if (this.isFirebaseHybridActive()) {
      const fbCfg = window.FirebaseHybridAI ? window.FirebaseHybridAI.getConfig() : { inferenceMode: 'prefer_on_device', cloudModel: 'gemini-3.8-flash' };
      badge.innerHTML = `
        <span class="w-2 h-2 rounded-full bg-emerald-500 animate-pulse"></span>
        <span class="font-semibold text-slate-800 text-xs">Hybrid AI</span>
        <span class="text-[10px] bg-emerald-100 text-emerald-900 px-1.5 py-0.5 rounded font-mono font-medium">Nano &harr; ${fbCfg.cloudModel || 'gemini-3.8-flash'}</span>
      `;
    } else if (this.currentConfig.llm_provider === 'gemini') {
      badge.innerHTML = `
        <span class="w-2 h-2 rounded-full bg-emerald-500 animate-pulse"></span>
        <span class="font-semibold text-slate-800 text-xs">Gemini Frontier</span>
        <span class="text-[10px] bg-blue-100 text-blue-800 px-1.5 py-0.5 rounded font-mono font-medium">${this.currentConfig.gemini_model}</span>
      `;
    } else {
      badge.innerHTML = `
        <span class="w-2 h-2 rounded-full bg-amber-500"></span>
        <span class="font-semibold text-slate-800 text-xs">Local Edge SLM</span>
        <span class="text-[10px] bg-amber-100 text-amber-900 px-1.5 py-0.5 rounded font-mono font-medium">${this.currentConfig.local_slm_model}</span>
      `;
    }
  },

  bindEvents() {
    // Radio changes
    const radios = document.querySelectorAll('input[name="provider_choice"]');
    radios.forEach(r => {
      r.addEventListener('change', async (e) => {
        const val = e.target.value;
        if (val === 'firebase_hybrid') {
          localStorage.setItem(this.PROVIDER_STORAGE_KEY, 'firebase_hybrid');
        } else {
          localStorage.setItem(this.PROVIDER_STORAGE_KEY, val);
          try {
            await this.savePartial({ llm_provider: val });
          } catch (_) {}
        }
        await this.loadSettings();
      });
    });

    // Save Firebase Hybrid Config
    const btnSaveFirebase = document.getElementById('btn-save-firebase');
    if (btnSaveFirebase) {
      btnSaveFirebase.addEventListener('click', async () => {
        const jsonRaw = document.getElementById('setting-firebase-json').value.trim();
        const mode = document.getElementById('setting-firebase-mode').value;
        const model = document.getElementById('setting-firebase-model').value;
        const appCheckKey = document.getElementById('setting-firebase-appcheck').value.trim();
        const appCheckProvEl = document.getElementById('setting-firebase-appcheck-provider');
        const appCheckProvider = appCheckProvEl ? appCheckProvEl.value : 'enterprise';

        let parsedConfig = null;
        if (jsonRaw) {
          try {
            parsedConfig = JSON.parse(jsonRaw);
          } catch (err) {
            if (typeof window.showToast === 'function') {
              window.showToast('Format JSON firebaseConfig tidak valid!', 'error');
            }
            return;
          }
        }

        if (window.FirebaseHybridAI) {
          window.FirebaseHybridAI.saveConfig({
            ...(parsedConfig ? { firebaseConfig: parsedConfig } : {}),
            inferenceMode: mode,
            cloudModel: model,
            appCheckSiteKey: appCheckKey,
            appCheckProvider,
            userSelectedAppCheckProvider: true
          });
        }
        localStorage.setItem(this.PROVIDER_STORAGE_KEY, 'firebase_hybrid');
        if (typeof window.showToast === 'function') {
          window.showToast('Preferensi pemrosesan AI berhasil disimpan!', 'success');
        }
        await this.loadSettings();
        this.refreshChromeNanoStatus();
      });
    }

    // Test Firebase Hybrid Inference (auto-applies current form selections before testing)
    const btnTestFirebase = document.getElementById('btn-test-firebase');
    if (btnTestFirebase) {
      btnTestFirebase.addEventListener('click', async () => {
        const statusBox = document.getElementById('firebase-test-result');
        statusBox.classList.remove('hidden');
        statusBox.innerHTML = '<span class="text-slate-500">Menguji koneksi layanan AI...</span>';

        if (!window.FirebaseHybridAI) {
          statusBox.innerHTML = '<div class="text-rose-700">Layanan AI belum siap. Silakan muat ulang halaman.</div>';
          return;
        }

        const jsonRaw = document.getElementById('setting-firebase-json')?.value?.trim() || '';
        const mode = document.getElementById('setting-firebase-mode')?.value || 'prefer_on_device';
        const model = document.getElementById('setting-firebase-model')?.value || 'gemini-3.8-flash';
        const appCheckKey = document.getElementById('setting-firebase-appcheck')?.value?.trim() || '';
        const appCheckProvEl = document.getElementById('setting-firebase-appcheck-provider');
        const appCheckProvider = appCheckProvEl ? appCheckProvEl.value : 'enterprise';
        let parsedConfig = null;
        if (jsonRaw) {
          try {
            parsedConfig = JSON.parse(jsonRaw);
          } catch (_) {}
        }
        window.FirebaseHybridAI.saveConfig({
          ...(parsedConfig ? { firebaseConfig: parsedConfig } : {}),
          inferenceMode: mode,
          cloudModel: model,
          appCheckSiteKey: appCheckKey,
          appCheckProvider,
          userSelectedAppCheckProvider: true
        });
        localStorage.setItem(this.PROVIDER_STORAGE_KEY, 'firebase_hybrid');
        await this.loadSettings();

        const res = await window.FirebaseHybridAI.testConnection();
        if (res.success) {
          const srcLabel = res.inferenceSource === 'ON_DEVICE'
            ? '🟢 Di Perangkat (Lokal)'
            : '☁️ Cloud Gemini';
          statusBox.innerHTML = `
            <div class="text-emerald-800 bg-emerald-50 p-3 rounded-xl border border-emerald-200 space-y-1">
              <div>✅ <strong>Koneksi AI Aktif!</strong> Mode: <strong>${srcLabel}</strong> | Respons: <strong>${res.latencyMs} ms</strong></div>
              <div class="text-[11px] text-slate-600 italic">"${res.text}"</div>
            </div>
          `;
        } else {
          statusBox.innerHTML = `
            <div class="text-rose-800 bg-rose-50 p-3 rounded-xl border border-rose-200">
              ❌ <strong>Gagal:</strong> ${res.error}
            </div>
          `;
        }
      });
    }

    // Save Gemini Config
    const btnSaveGemini = document.getElementById('btn-save-gemini');
    if (btnSaveGemini) {
      btnSaveGemini.addEventListener('click', async () => {
        const key = document.getElementById('setting-gemini-key').value.trim();
        const model = document.getElementById('setting-gemini-model').value;
        const payload = { gemini_model: model };
        if (key) payload.gemini_api_key = key;
        
        await this.savePartial(payload);
        if (typeof window.showToast === 'function') {
          window.showToast('Konfigurasi Google Gemini berhasil disimpan!', 'success');
        }
        document.getElementById('setting-gemini-key').value = '';
        await this.loadSettings();
      });
    }

    // Test Gemini
    const btnTestGemini = document.getElementById('btn-test-gemini');
    if (btnTestGemini) {
      btnTestGemini.addEventListener('click', async () => {
        const statusBox = document.getElementById('gemini-test-result');
        statusBox.classList.remove('hidden');
        statusBox.innerHTML = '<span class="text-slate-500">Menguji koneksi ke Google Gemini...</span>';
        
        const key = document.getElementById('setting-gemini-key').value.trim() || undefined;
        const model = document.getElementById('setting-gemini-model').value;

        try {
          const res = await fetch('/api/settings/test-connection', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ provider: 'gemini', api_key: key, model: model })
          });
          const data = await res.json();
          if (data.success) {
            statusBox.innerHTML = `
              <div class="text-emerald-800 bg-emerald-50 p-3 rounded-xl border border-emerald-200">
                ✅ <strong>Koneksi Berhasil!</strong> Model: <code>${data.model}</code> | Latensi: <strong>${data.latency_ms} ms</strong>
              </div>
            `;
          } else {
            statusBox.innerHTML = `
              <div class="text-rose-800 bg-rose-50 p-3 rounded-xl border border-rose-200">
                ❌ <strong>Koneksi Gagal:</strong> ${data.error || 'Periksa API Key Anda'}
              </div>
            `;
          }
        } catch (err) {
          statusBox.innerHTML = `<div class="text-rose-700">Error: ${err.message}</div>`;
        }
      });
    }

    // Save Local SLM Config
    const btnSaveLocal = document.getElementById('btn-save-local');
    if (btnSaveLocal) {
      btnSaveLocal.addEventListener('click', async () => {
        const url = document.getElementById('setting-local-url').value.trim();
        const model = document.getElementById('setting-local-model').value.trim();
        await this.savePartial({
          local_slm_base_url: url,
          local_slm_model: model
        });
        if (typeof window.showToast === 'function') {
          window.showToast('Konfigurasi Local SLM berhasil disimpan!', 'success');
        }
        await this.loadSettings();
      });
    }

    // Test Local SLM
    const btnTestLocal = document.getElementById('btn-test-local');
    if (btnTestLocal) {
      btnTestLocal.addEventListener('click', async () => {
        const statusBox = document.getElementById('local-test-result');
        statusBox.classList.remove('hidden');
        statusBox.innerHTML = '<span class="text-slate-500">Menghubungi endpoint lokal (Ollama / llama.cpp)...</span>';
        
        const url = document.getElementById('setting-local-url').value.trim();
        const model = document.getElementById('setting-local-model').value.trim();

        try {
          const res = await fetch('/api/settings/test-connection', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ provider: 'local_slm', base_url: url, model: model })
          });
          const data = await res.json();
          if (data.success) {
            const availList = (data.available_models || []).slice(0, 5).join(', ');
            statusBox.innerHTML = `
              <div class="text-emerald-800 bg-emerald-50 p-3 rounded-xl border border-emerald-200">
                ✅ <strong>Endpoint Lokal Aktif!</strong> Latensi: <strong>${data.latency_ms} ms</strong><br/>
                <span class="text-xs text-slate-600 mt-1 block">Model terdeteksi: <code>${availList || 'None'}</code></span>
              </div>
            `;
          } else {
            statusBox.innerHTML = `
              <div class="text-rose-800 bg-rose-50 p-3 rounded-xl border border-rose-200">
                ❌ <strong>Gagal Terhubung:</strong> ${data.error || 'Pastikan Ollama atau server lokal menyala pada port tersebut'}
              </div>
            `;
          }
        } catch (err) {
          statusBox.innerHTML = `<div class="text-rose-700">Error: ${err.message}</div>`;
        }
      });
    }
  },

  async savePartial(payload) {
    const res = await fetch('/api/settings', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(payload)
    });
    return res.json();
  }
};

window.SettingsManager = SettingsManager;
