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
    this.refreshChromeNanoStatus();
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

  async refreshChromeNanoStatus() {
    const pill = document.getElementById('chrome-nano-status-pill');
    if (!pill || !window.FirebaseHybridAI) return;
    const res = await window.FirebaseHybridAI.checkChromeNanoAvailability();
    if (res.supported && (res.status === 'available' || res.status === 'readily')) {
      pill.className = 'text-xs bg-emerald-100 text-emerald-800 px-2.5 py-1 rounded-full font-mono font-semibold border border-emerald-200';
      pill.textContent = '🟢 Chrome Gemini Nano: Siap (On-Device)';
      pill.onclick = null;
    } else if (res.supported && (res.status === 'downloadable' || res.status === 'downloading' || res.status === 'after-download')) {
      pill.className = 'text-xs bg-amber-100 hover:bg-amber-200 text-amber-800 px-2.5 py-1 rounded-full font-mono font-semibold border border-amber-300 cursor-pointer transition';
      pill.title = 'Klik untuk memantau persentase unduhan Gemini Nano (atau cek chrome://on-device-internals)';
      pill.textContent = `⏳ Chrome Gemini Nano: ${res.status} (Klik Cek % / Cloud Aktif)`;
      pill.onclick = async () => {
        pill.textContent = '⏳ Memantau unduhan Nano (cek juga chrome://on-device-internals)...';
        const mon = await window.FirebaseHybridAI.monitorChromeNanoDownload((prog) => {
          if (prog.status === 'available') {
            pill.className = 'text-xs bg-emerald-100 text-emerald-800 px-2.5 py-1 rounded-full font-mono font-semibold border border-emerald-200';
            pill.textContent = '🟢 Chrome Gemini Nano: Siap (100%)';
          } else {
            pill.textContent = `⏳ Mengunduh Gemini Nano: ${prog.percent}%`;
          }
        });
        if (!mon.success && mon.error) {
          pill.textContent = `⚠️ Nano: ${mon.error.slice(0, 48)}`;
        }
      };
    } else {
      pill.className = 'text-xs bg-blue-50 text-blue-800 px-2.5 py-1 rounded-full font-mono font-semibold border border-blue-200';
      pill.textContent = '☁️ Nano Tidak Terdeteksi (Auto Cloud Fallback)';
      pill.onclick = null;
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

    // Provider config visibility & highlighting
    const firebaseCard = document.getElementById('firebase-config-card');
    const geminiCard = document.getElementById('gemini-config-card');
    const localCard = document.getElementById('local-config-card');
    if (firebaseCard) {
      firebaseCard.classList.toggle('ring-2', isFirebase);
      firebaseCard.classList.toggle('ring-emerald-500/70', isFirebase);
      firebaseCard.classList.toggle('border-emerald-300', isFirebase);
    }
    if (geminiCard) {
      geminiCard.classList.toggle('ring-2', isGemini);
      geminiCard.classList.toggle('ring-blue-500/70', isGemini);
      geminiCard.classList.toggle('border-blue-300', isGemini);
    }
    if (localCard) {
      localCard.classList.toggle('ring-2', isLocal);
      localCard.classList.toggle('ring-amber-500/70', isLocal);
      localCard.classList.toggle('border-amber-300', isLocal);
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
          window.showToast('Firebase Hybrid AI aktif! (Gemini Nano ↔ Cloud Fallback)', 'success');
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
        statusBox.innerHTML = '<span class="text-slate-500">Menguji Firebase AI Logic Hybrid Inference...</span>';

        if (!window.FirebaseHybridAI) {
          statusBox.innerHTML = '<div class="text-rose-700">Module FirebaseHybridAI belum dimuat.</div>';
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
            ? '🟢 ON_DEVICE (Chrome Gemini Nano)'
            : `☁️ ${res.inferenceSource} (Cloud Gemini Fallback)`;
          statusBox.innerHTML = `
            <div class="text-emerald-800 bg-emerald-50 p-3 rounded-xl border border-emerald-200 space-y-1">
              <div>✅ <strong>Hybrid Inference Berhasil!</strong> Sumber: <strong>${srcLabel}</strong> | Latensi: <strong>${res.latencyMs} ms</strong></div>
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
