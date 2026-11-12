// Settings and Provider Management
const SettingsManager = {
  currentConfig: null,

  async init() {
    await this.loadSettings();
    this.bindEvents();
  },

  async loadSettings() {
    try {
      const res = await fetch('/api/settings');
      if (!res.ok) throw new Error("Gagal memuat pengaturan");
      this.currentConfig = await res.json();
      this.render();
      this.updateNavbarBadge();
    } catch (e) {
      console.error("Settings load error:", e);
    }
  },

  render() {
    const cfg = this.currentConfig;
    if (!cfg) return;

    // Set Provider Radio
    const isGemini = cfg.llm_provider === 'gemini';
    const radioGemini = document.getElementById('provider-gemini-radio');
    const radioLocal = document.getElementById('provider-local-radio');
    if (radioGemini) radioGemini.checked = isGemini;
    if (radioLocal) radioLocal.checked = !isGemini;

    // Provider config visibility & highlighting
    const geminiCard = document.getElementById('gemini-config-card');
    const localCard = document.getElementById('local-config-card');
    if (geminiCard) {
      geminiCard.classList.toggle('ring-2', isGemini);
      geminiCard.classList.toggle('ring-blue-500/70', isGemini);
      geminiCard.classList.toggle('border-blue-300', isGemini);
    }
    if (localCard) {
      localCard.classList.toggle('ring-2', !isGemini);
      localCard.classList.toggle('ring-amber-500/70', !isGemini);
      localCard.classList.toggle('border-amber-300', !isGemini);
    }

    // Gemini inputs
    const keyInput = document.getElementById('setting-gemini-key');
    if (keyInput) {
      keyInput.placeholder = cfg.has_gemini_key ? `Tersimpan: ${cfg.gemini_api_key_masked}` : "Masukkan API Key Gemini (AIzaSy...)";
    }
    const geminiModelSelect = document.getElementById('setting-gemini-model');
    if (geminiModelSelect) geminiModelSelect.value = cfg.gemini_model || 'gemini-2.5-flash';

    // Local SLM inputs
    const localUrlInput = document.getElementById('setting-local-url');
    if (localUrlInput) localUrlInput.value = cfg.local_slm_base_url || 'http://127.0.0.1:11434/v1';

    const localModelInput = document.getElementById('setting-local-model');
    if (localModelInput) localModelInput.value = cfg.local_slm_model || 'gemma-2-2b-it';
  },

  updateNavbarBadge() {
    const badge = document.getElementById('active-model-badge');
    if (!badge || !this.currentConfig) return;

    if (this.currentConfig.llm_provider === 'gemini') {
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
        await this.savePartial({ llm_provider: val });
        await this.loadSettings();
      });
    });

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
