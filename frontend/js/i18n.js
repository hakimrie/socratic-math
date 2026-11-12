// Lightweight Bilingual i18n/l10n Manager (Bahasa Indonesia & English)
const I18N_STORAGE_KEY = 'guru_sobat_lang';

const DICTIONARY = {
  id: {
    subtitle: 'Tutor Matematika Sokrates • Nusantara Edu-Edge',
    nav_student: 'Ruang Belajar Siswa',
    nav_teacher: 'Portal & Diagnostik Guru',
    nav_settings: 'Arsitektur AI & Model',
    whiteboard_btn: 'Papan Coretan',
    settings_title: 'Arsitektur AI & Model Swapper',
    settings_desc: 'Pilih mesin inferensi: gunakan Firebase Hybrid AI (Gemini Nano di Chrome + Cloud Fallback), Google Gemini Frontier, atau Local SLM (Ollama / llama.cpp) untuk eksekusi offline.'
  },
  en: {
    subtitle: 'Socratic Math Tutor • Nusantara Edu-Edge',
    nav_student: 'Student Workspace',
    nav_teacher: 'Teacher Diagnostics',
    nav_settings: 'AI Architecture & Models',
    whiteboard_btn: 'Scratchpad',
    settings_title: 'AI Architecture & Model Swapper',
    settings_desc: 'Choose your inference engine: Firebase Hybrid AI (On-Device Chrome Gemini Nano + Cloud Fallback), Google Gemini Frontier, or Local SLM (Ollama / llama.cpp) for offline execution.'
  }
};

const I18nManager = {
  getLang() {
    const saved = localStorage.getItem(I18N_STORAGE_KEY);
    return saved === 'en' ? 'en' : 'id';
  },

  setLang(lang) {
    const normalized = lang === 'en' ? 'en' : 'id';
    localStorage.setItem(I18N_STORAGE_KEY, normalized);
    document.documentElement.lang = normalized;
    this.applyTranslations();
    return normalized;
  },

  toggleLang() {
    return this.setLang(this.getLang() === 'id' ? 'en' : 'id');
  },

  t(key) {
    const lang = this.getLang();
    return (DICTIONARY[lang] && DICTIONARY[lang][key]) || DICTIONARY.id[key] || key;
  },

  applyTranslations() {
    const lang = this.getLang();
    document.querySelectorAll('[data-i18n]').forEach((el) => {
      const key = el.getAttribute('data-i18n');
      if (key && DICTIONARY[lang]?.[key]) {
        el.textContent = DICTIONARY[lang][key];
      }
    });

    const toggleBtn = document.getElementById('btn-toggle-lang');
    if (toggleBtn) {
      toggleBtn.textContent = lang === 'id' ? '🇮🇩 ID' : '🌐 EN';
      toggleBtn.title = lang === 'id' ? 'Switch to English' : 'Ganti ke Bahasa Indonesia';
    }
  },

  init() {
    document.documentElement.lang = this.getLang();
    this.applyTranslations();
    const toggleBtn = document.getElementById('btn-toggle-lang');
    if (toggleBtn) {
      toggleBtn.addEventListener('click', () => {
        const next = this.toggleLang();
        if (typeof window.showToast === 'function') {
          window.showToast(
            next === 'en' ? 'Language switched to English (AI tutor will reply in English)' : 'Bahasa diubah ke Bahasa Indonesia',
            'info'
          );
        }
      });
    }
  }
};

window.I18nManager = I18nManager;
document.addEventListener('DOMContentLoaded', () => I18nManager.init());
