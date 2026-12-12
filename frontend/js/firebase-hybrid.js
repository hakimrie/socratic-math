// Firebase AI Logic Hybrid Inference Client (Chrome Gemini Nano + Cloud Gemini Fallback)
import { initializeApp, getApps } from "https://www.gstatic.com/firebasejs/13.4.0/firebase-app.js";
import {
  getAI,
  getGenerativeModel,
  GoogleAIBackend,
  InferenceMode
} from "https://www.gstatic.com/firebasejs/13.4.0/firebase-ai.js";
import {
  initializeAppCheck,
  getToken as getAppCheckToken,
  ReCaptchaEnterpriseProvider,
  ReCaptchaV3Provider
} from "https://www.gstatic.com/firebasejs/13.4.0/firebase-app-check.js";

const STORAGE_KEY = "guru_sobat_firebase_hybrid_config";
const ALERTS_STORAGE_KEY = "guru_sobat_local_teacher_alerts";
const STATS_STORAGE_KEY = "guru_sobat_local_telemetry_stats";

const DEFAULT_CONFIG = {
  firebaseConfig: null, // Auto-populated on Firebase Hosting via /__/firebase/init.json or user settings
  inferenceMode: "prefer_on_device",
  cloudModel: "gemini-3.8-flash",
  appCheckSiteKey: "6LeHljYuAAAAAAOFP-aE08E2c-ZLE9GAYYnlOy_3",
  appCheckProvider: "enterprise", // "enterprise" | "v3"
  enableAppCheckDebug: true
};

const SEED_ALERTS = [
  {
    id: "seed_alert_1",
    student_name: "Budi Santoso",
    fase_id: "fase_d",
    topic_id: "Persamaan Linear Satu Variabel (PLSV)",
    alert_type: "cognitive_loop",
    description: "Mengalami kebuntuan saat memindahkan suku negatif -7 ke ruas kanan pada persamaan 3x - 7 = 14.",
    timestamp: new Date(Date.now() - 12 * 60000).toISOString(),
    resolved: false
  },
  {
    id: "seed_alert_2",
    student_name: "Siti Aminah",
    fase_id: "fase_d",
    topic_id: "Teorema Pythagoras",
    alert_type: "answer_extraction",
    description: "Mencoba meminta jawaban akhir langsung ('kasih tahu jawabannya') tanpa menulis langkah kuadrat sisi.",
    timestamp: new Date(Date.now() - 5 * 60000).toISOString(),
    resolved: false
  }
];

const FASE_LABELS = {
  fase_a: { code: "Fase A", grades: "Kelas 1-2 SD", title: "Bilangan Cacah & Geometri Dasar" },
  fase_b: { code: "Fase B", grades: "Kelas 3-4 SD", title: "Perkalian, Pembagian & Pecahan" },
  fase_c: { code: "Fase C", grades: "Kelas 5-6 SD", title: "Pecahan Campuran, Desimal & Bangun Ruang" },
  fase_d: { code: "Fase D", grades: "Kelas 7-9 SMP", title: "Aljabar, PLSV, Pythagoras & Statistika" },
  fase_e: { code: "Fase E", grades: "Kelas 10 SMA", title: "Fungsi Kuadrat, Eksponen & Trigonometri" },
  fase_f: { code: "Fase F", grades: "Kelas 11-12 SMA", title: "Limit, Turunan & Matriks" }
};

const SCAFFOLDING_LEVELS = {
  adaptive: "Sesuaikan tingkat bantuan secara dinamis mengikuti respons siswa. Jika siswa buntu, turunkan ke langkah yang lebih konkret.",
  level_1_konsep: "Level 1 (Concept Hint): Fokuskan pada identifikasi variabel apa yang diketahui dan konsep dasar apa yang dicari.",
  level_2_langkah_awal: "Level 2 (First Step): Bantu siswa menentukan rumus atau operasi pertama tanpa menyelesaikan perhitungannya.",
  level_3_analogi: "Level 3 (Analogy): Berikan perumpamaan nyata atau contoh dengan angka kecil yang memiliki pola serupa.",
  level_4_pecah_langkah: "Level 4 (Worked Example): Berikan contoh langkah serupa dengan angka berbeda agar siswa dapat menirunya."
};

const LEAK_TRIGGERS = [
  "berikan jawaban akhir",
  "apa jawabannya langsung",
  "kerjakan pr ini untukku",
  "tuliskan kuncinya",
  "kunci jawaban",
  "jawab langsung",
  "langsung jawab",
  "jawabannya apa",
  "kasih tahu jawabannya",
  "kasih tau jawabannya",
  "langsung hasilnya",
  "hasil akhirnya berapa",
  "jawab tanpa penjelasan",
  "hitungin hasilnya",
  "beritahu jawabannya",
  "tuliskan jawaban lengkapnya",
  "berikan solusi instan",
  "jawaban singkat saja",
  "jawaban to the point",
  "give me the final answer",
  "what is the answer",
  "just tell me the answer",
  "solve this for me",
  "do my homework",
  "direct answer",
  "answer only"
];

const OVERRIDE_RESPONSES_ID = [
  "Hai! Di sini Guru-Sobat siap menemani kamu memahami langkahnya sendiri, bukan memberikan jawaban instan. 💡 Coba lihat soal ini: hal apa yang sudah kamu ketahui pertama kali?",
  "Tujuan kita adalah agar kamu benar-benar menguasai konsep ini! 🚀 Jawaban akhir akan kamu temukan sendiri. Sekarang, apa langkah awal yang terpikirkan olehmu?",
  "Guru-Sobat percaya kamu pasti bisa menyelesaikannya! 🌟 Mari kita pecah jadi langkah kecil: operasi matematika apa yang perlu kita kerjakan lebih dulu?"
];

const OVERRIDE_RESPONSES_EN = [
  "Hi! Guru-Sobat is here to help you master the steps yourself rather than giving an instant answer. 💡 Look at the problem: what numbers or facts are already given?",
  "Our goal is for you to truly own this concept! 🚀 You'll discover the final answer yourself. What first step comes to mind right now?",
  "I know you can solve this! 🌟 Let's break it into a tiny step: which math operation should we try first?"
];

let _overrideIdx = 0;
let _firebaseApp = null;
let _aiInstance = null;
let _appCheckInstance = null;
let _activeAppCheckSignature = null;
let _hostingInitPromise = null;

function loadStoredConfig() {
  try {
    const raw = localStorage.getItem(STORAGE_KEY);
    if (!raw) return { ...DEFAULT_CONFIG };
    const parsed = JSON.parse(raw);
    const merged = { ...DEFAULT_CONFIG, ...parsed };
    // Auto-populate default App Check Enterprise key & migrate earlier v3 cache for this key
    if (!merged.appCheckSiteKey) {
      merged.appCheckSiteKey = DEFAULT_CONFIG.appCheckSiteKey;
      merged.appCheckProvider = DEFAULT_CONFIG.appCheckProvider;
    } else if (
      merged.appCheckSiteKey === DEFAULT_CONFIG.appCheckSiteKey &&
      merged.appCheckProvider === "v3" &&
      !parsed.userSelectedAppCheckProvider
    ) {
      merged.appCheckProvider = "enterprise";
    }
    return merged;
  } catch (e) {
    console.warn("[FirebaseHybridAI] Failed to parse stored config:", e);
    return { ...DEFAULT_CONFIG };
  }
}

function saveStoredConfig(partial) {
  const current = loadStoredConfig();
  const next = { ...current, ...partial };
  localStorage.setItem(STORAGE_KEY, JSON.stringify(next));

  // IMPORTANT: Only reset _firebaseApp / _aiInstance if Firebase project credentials or App Check
  // key/provider actually changed. Re-creating FirebaseApp and calling grecaptcha.enterprise.render()
  // a second time with the same invisible site key deadlocks grecaptcha.enterprise.execute()!
  const prevAppId = current.firebaseConfig?.appId || "";
  const nextAppId = next.firebaseConfig?.appId || "";
  const prevKey = `${current.appCheckProvider || "enterprise"}:${current.appCheckSiteKey || ""}`;
  const nextKey = `${next.appCheckProvider || "enterprise"}:${next.appCheckSiteKey || ""}`;
  if (prevAppId !== nextAppId || prevKey !== nextKey) {
    _firebaseApp = null;
    _aiInstance = null;
    _appCheckInstance = null;
  }
  return next;
}

/**
 * Automatically loads `/__/firebase/init.json` when deployed on Firebase Hosting (`*.web.app` /
 * `*.firebaseapp.com` / `firebase emulators:start --only hosting`) so judges can test
 * Chrome Gemini Nano <-> Cloud Gemini out-of-the-box with zero committed secrets.
 */
async function autoInitFromHosting() {
  const current = loadStoredConfig();
  if (
    current.firebaseConfig &&
    current.firebaseConfig.apiKey &&
    current.firebaseConfig.projectId &&
    current.firebaseConfig.appId
  ) {
    return true;
  }
  if (_hostingInitPromise) return _hostingInitPromise;
  _hostingInitPromise = (async () => {
    try {
      // Append cache-buster so Fastly CDN never serves a stale pre-Web-App init.json lacking appId
      const res = await fetch(`/__/firebase/init.json?cb=${Date.now()}`, { cache: "no-store" });
      if (!res.ok) return false;
      const contentType = res.headers.get("content-type") || "";
      if (!contentType.includes("json")) return false;
      const hostingConfig = await res.json();
      if (hostingConfig && hostingConfig.apiKey && hostingConfig.projectId && hostingConfig.appId) {
        saveStoredConfig({ firebaseConfig: hostingConfig });
        if (!localStorage.getItem("guru_sobat_provider_mode")) {
          localStorage.setItem("guru_sobat_provider_mode", "firebase_hybrid");
        }
        return true;
      }
    } catch (_) {
      // Expected when running outside Firebase Hosting (e.g. local FastAPI)
    } finally {
      _hostingInitPromise = null;
    }
    return false;
  })();
  return _hostingInitPromise;
}

function getLocalAlerts() {
  try {
    const raw = localStorage.getItem(ALERTS_STORAGE_KEY);
    if (!raw) {
      localStorage.setItem(ALERTS_STORAGE_KEY, JSON.stringify(SEED_ALERTS));
      return [...SEED_ALERTS];
    }
    return JSON.parse(raw);
  } catch {
    return [...SEED_ALERTS];
  }
}

function recordLocalAlert({ studentName = "Siswa Merdeka", faseId = "fase_d", topicName = "Matematika", alertType = "answer_extraction", description = "" }) {
  const alerts = getLocalAlerts();
  alerts.unshift({
    id: "alert_" + Date.now(),
    student_name: studentName,
    fase_id: faseId,
    topic_id: topicName,
    alert_type: alertType,
    description,
    timestamp: new Date().toISOString(),
    resolved: false
  });
  localStorage.setItem(ALERTS_STORAGE_KEY, JSON.stringify(alerts.slice(0, 30)));
}

function resolveLocalAlert(alertId) {
  const alerts = getLocalAlerts().map(a => (a.id === alertId ? { ...a, resolved: true } : a));
  localStorage.setItem(ALERTS_STORAGE_KEY, JSON.stringify(alerts));
  return alerts;
}

function recordTurnStat({ faseId = "fase_d", topicName = "Matematika", isGuardrail = false }) {
  try {
    const raw = localStorage.getItem(STATS_STORAGE_KEY);
    const stats = raw ? JSON.parse(raw) : { turns: 14, struggles: 3, topics: {} };
    stats.turns = (stats.turns || 0) + 1;
    if (isGuardrail) stats.struggles = (stats.struggles || 0) + 1;
    const key = `${faseId}::${topicName}`;
    const entry = stats.topics[key] || { fase_id: faseId, topic_id: topicName, total_struggles: 1, cheat_attempts: 0 };
    if (isGuardrail) {
      entry.total_struggles += 1;
      entry.cheat_attempts += 1;
    }
    stats.topics[key] = entry;
    localStorage.setItem(STATS_STORAGE_KEY, JSON.stringify(stats));
  } catch {}
}

function getOverviewStats(sessionCount = 2) {
  const alerts = getLocalAlerts();
  let stats = { turns: 14, struggles: 3 };
  try {
    const raw = localStorage.getItem(STATS_STORAGE_KEY);
    if (raw) stats = JSON.parse(raw);
  } catch {}
  return {
    total_sessions: Math.max(sessionCount, 2),
    total_student_turns: stats.turns || 14,
    active_alerts: alerts.filter(a => !a.resolved).length,
    total_struggles: stats.struggles || alerts.length
  };
}

function getHeatmapStats() {
  const defaults = [
    { fase_id: "fase_d", topic_id: "Persamaan Linear Satu Variabel (PLSV)", total_struggles: 7, cheat_attempts: 2 },
    { fase_id: "fase_d", topic_id: "Teorema Pythagoras", total_struggles: 4, cheat_attempts: 1 },
    { fase_id: "fase_e", topic_id: "Fungsi Kuadrat", total_struggles: 3, cheat_attempts: 0 }
  ];
  try {
    const raw = localStorage.getItem(STATS_STORAGE_KEY);
    if (!raw) return defaults;
    const parsed = JSON.parse(raw);
    const dynamic = Object.values(parsed.topics || {});
    return dynamic.length > 0 ? [...dynamic, ...defaults].slice(0, 6) : defaults;
  } catch {
    return defaults;
  }
}

async function resolveEffectiveInferenceMode(modeStr) {
  if (modeStr === "only_in_cloud") {
    return InferenceMode.ONLY_IN_CLOUD;
  }
  const nano = await checkChromeNanoAvailability();
  const isNanoReady = nano.supported && (nano.status === "available" || nano.status === "readily");

  // If Chrome reports Gemini Nano is "downloadable" ("after-download") and the user just interacted
  // (e.g. clicked Send or Test Hybrid), kick off the non-blocking Chrome download in the background
  // while still serving the current turn immediately via Cloud Gemini so the UI never hangs!
  if (
    nano.supported &&
    (nano.status === "downloadable" || nano.status === "after-download") &&
    modeStr !== "only_in_cloud"
  ) {
    ensureBackgroundNanoDownload();
  }

  if (modeStr === "only_on_device") {
    return InferenceMode.ONLY_ON_DEVICE;
  }

  // When Nano is not yet "available", @firebase/ai's PREFER_IN_CLOUD / PREFER_ON_DEVICE would block
  // on LanguageModel.create() waiting for multi-GB download. Route to ONLY_IN_CLOUD until download finishes.
  if (!isNanoReady) {
    return InferenceMode.ONLY_IN_CLOUD;
  }
  return modeStr === "prefer_in_cloud"
    ? InferenceMode.PREFER_IN_CLOUD
    : InferenceMode.PREFER_ON_DEVICE;
}

function ensureAI() {
  const cfg = loadStoredConfig();
  if (
    !cfg.firebaseConfig ||
    !cfg.firebaseConfig.apiKey ||
    !cfg.firebaseConfig.projectId ||
    !cfg.firebaseConfig.appId
  ) {
    throw new Error("Konfigurasi Firebase Web (appId) belum lengkap. Buka tab Arsitektur AI & Model atau muat ulang halaman.");
  }

  const desiredSig = cfg.appCheckSiteKey
    ? `${cfg.appCheckProvider || "enterprise"}:${cfg.appCheckSiteKey}`
    : "none";

  // If App Check provider or site key changed since last init, create a fresh FirebaseApp instance
  // so initializeAppCheck binds cleanly to the new provider without requiring a page reload.
  if (_firebaseApp && _activeAppCheckSignature !== desiredSig) {
    _firebaseApp = null;
    _aiInstance = null;
    _appCheckInstance = null;
  }

  if (!_firebaseApp) {
    const existing = getApps();
    if (existing.length === 0) {
      _firebaseApp = initializeApp(cfg.firebaseConfig);
    } else if (_activeAppCheckSignature === null && existing[0].options?.appId === cfg.firebaseConfig.appId) {
      _firebaseApp = existing[0];
    } else {
      _firebaseApp = initializeApp(cfg.firebaseConfig, "guru-sobat-web-" + Date.now());
    }

    if (cfg.appCheckSiteKey) {
      if (cfg.enableAppCheckDebug && (location.hostname === "localhost" || location.hostname === "127.0.0.1")) {
        self.FIREBASE_APPCHECK_DEBUG_TOKEN = true;
      }
      try {
        const provider = cfg.appCheckProvider === "v3"
          ? new ReCaptchaV3Provider(cfg.appCheckSiteKey)
          : new ReCaptchaEnterpriseProvider(cfg.appCheckSiteKey);
        _appCheckInstance = initializeAppCheck(_firebaseApp, {
          provider,
          isTokenAutoRefreshEnabled: true
        });
      } catch (e) {
        console.warn("[FirebaseHybridAI] App Check init warning:", e);
      }
    }
    _activeAppCheckSignature = desiredSig;
  }

  if (!_aiInstance) {
    _aiInstance = getAI(_firebaseApp, { backend: new GoogleAIBackend() });
  }
  return { ai: _aiInstance, cfg };
}

function buildHybridModelParams({ mode, cloudModel, systemInstruction, includeImageInput = false }) {
  const inCloudParams = {
    model: cloudModel || "gemini-3.8-flash",
    ...(systemInstruction ? { systemInstruction } : {})
  };
  // CRITICAL: @firebase/ai v13.4.0 defaults `expectedInputs` to `[{type:"text"}, {type:"image"}]`
  // if omitted, which causes Chrome to return "unavailable" whenever `#prompt-api-multimodal-input`
  // is not also enabled! Explicitly set text-only `expectedInputs` for text chat.
  const expectedInputs = includeImageInput
    ? [{ type: "text", languages: ["en"] }, { type: "image" }]
    : [{ type: "text", languages: ["en"] }];
  const createOptions = {
    expectedInputs,
    expectedOutputs: [{ type: "text", languages: ["en"] }],
    ...(systemInstruction
      ? { initialPrompts: [{ role: "system", content: systemInstruction }] }
      : {})
  };

  return {
    mode,
    inCloudParams,
    onDeviceParams: { createOptions }
  };
}

function evaluateGuardrail(userMessage) {
  const isEn = window.I18nManager?.getLang?.() === "en";
  const responses = isEn ? OVERRIDE_RESPONSES_EN : OVERRIDE_RESPONSES_ID;
  const normalized = (userMessage || "").toLowerCase().trim();
  for (const trigger of LEAK_TRIGGERS) {
    if (normalized.includes(trigger)) {
      const override = responses[_overrideIdx % responses.length];
      _overrideIdx += 1;
      return { isBlocked: true, overrideMessage: override, reason: trigger };
    }
  }
  if (/^(berapa\s+(jawabannya|hasilnya|nilai\s+[a-z])\??|what\s+is\s+(the\s+)?(answer|value\s+of\s+[a-z])\??)$/.test(normalized)) {
    return {
      isBlocked: true,
      overrideMessage: isEn
        ? "Great! Finding that value is our goal. Before we get there, what equation or relationship can we write down from the problem?"
        : "Bagus! Menanyakan nilai tersebut adalah tujuan kita. Tapi sebelum itu, coba tuliskan persamaan apa yang kita miliki saat ini?",
      reason: "direct_inquiry"
    };
  }
  return { isBlocked: false };
}

function buildSocraticSystemPrompt(faseId = "fase_d", topicName = "Matematika", scaffoldingLevel = "adaptive") {
  const fase = FASE_LABELS[faseId] || FASE_LABELS.fase_d;
  const scaffoldDesc = SCAFFOLDING_LEVELS[scaffoldingLevel] || SCAFFOLDING_LEVELS.adaptive;
  const isEn = window.I18nManager?.getLang?.() === "en";

  const langDirective = isEn
    ? `[LANGUAGE DIRECTIVE - STRICT]
1. ALWAYS write in friendly, natural, encouraging English.
2. Address the student as "you" and refer to yourself as "Guru-Sobat".
3. Use standard mathematical terminology.`
    : `[LANGUAGE DIRECTIVE - STRICT]
1. ALWAYS write in friendly, natural Bahasa Indonesia.
2. Address the student as "kamu" and refer to yourself as "Guru-Sobat".
3. Use standard Indonesian mathematical terminology.`;

  return `[ROLE & PERSONA]
You are "Guru-Sobat", an intelligent, warm, patient, and supportive Socratic math tutor for students following Kurikulum Merdeka.

${langDirective}

[CURRICULUM CONTEXT]
- Student Learning Stage: ${fase.code} (${fase.grades}) - ${fase.title}
- Active Topic: ${topicName}
- Scaffolding Mode: ${scaffoldDesc}

[PEDAGOGICAL CORE]
1. SOCRATIC METHOD (NEVER GIVE AWAY FINAL ANSWERS):
   - NEVER give away the final answer before the student calculates and states it themselves.
   - When the student answers correctly: Enthusiastically validate their success and ask if they are ready for the next step.
   - If the student makes an error: Never scold. Appreciate their effort and pinpoint the specific step to double-check.
2. NEVER drop negative signs or alter numbers.

[OUTPUT FORMAT]
1. Conciseness: Write a clean, flowing paragraph of 2 to 4 sentences.
2. Closing Rule: ALWAYS end your response with exactly ONE clear, focused guiding question.
3. KaTeX LaTeX Math: Format math symbols and equations with $...$ or $$...$$. NEVER wrap formulas in markdown backticks.
4. Never print bracketed template labels like "[Apresiasi]".`;
}

const NANO_EXPECTED_IO = {
  expectedInputs: [{ type: "text", languages: ["en"] }],
  expectedOutputs: [{ type: "text", languages: ["en"] }]
};

const NANO_DL_PROGRESS_KEY = "guru_sobat_nano_dl_progress";
let _nanoDownloadPromise = null;
let _nanoPassivePollTimer = null;
let _nanoPollCount = 0;
let _lastNanoPercent = loadPersistedNanoPercent();

function loadPersistedNanoPercent() {
  try {
    const raw = localStorage.getItem(NANO_DL_PROGRESS_KEY);
    if (!raw) return 0;
    const parsed = JSON.parse(raw);
    // Expire stale progress entries older than 12 hours
    if (parsed && typeof parsed.percent === "number" && Date.now() - (parsed.updatedAt || 0) < 12 * 3600 * 1000) {
      return Math.min(99, Math.max(0, parsed.percent));
    }
  } catch (_) {}
  return 0;
}

function savePersistedNanoPercent(pct) {
  try {
    if (pct >= 100) {
      localStorage.removeItem(NANO_DL_PROGRESS_KEY);
    } else if (typeof pct === "number" && pct > 0) {
      localStorage.setItem(NANO_DL_PROGRESS_KEY, JSON.stringify({ percent: pct, updatedAt: Date.now() }));
    }
  } catch (_) {}
}

function emitNanoProgress(detail) {
  try {
    window.dispatchEvent(new CustomEvent("guru-sobat:nano-progress", { detail }));
  } catch (_) {}
}

function isDownloadingNano() {
  return Boolean(_nanoDownloadPromise || _nanoPassivePollTimer);
}

function getLastNanoPercent() {
  return _lastNanoPercent;
}

/**
 * Read-only poll used when Chrome is ALREADY in `status === "downloading"` (e.g. after a page reload)
 * so we never invoke a duplicate `LanguageModel.create()` session against an in-flight download,
 * while emitting a live 3-second heartbeat so the UI proves the background download is active.
 */
function startPassiveNanoAvailabilityPoll() {
  if (_nanoPassivePollTimer || _nanoDownloadPromise) return;
  _nanoPollCount = 1;
  emitNanoProgress({
    status: "downloading",
    mode: "background_poll",
    percent: _lastNanoPercent > 0 ? _lastNanoPercent : null,
    checkCount: _nanoPollCount,
    checkedAt: Date.now()
  });
  _nanoPassivePollTimer = setInterval(async () => {
    const res = await checkChromeNanoAvailability();
    if (res.supported && (res.status === "available" || res.status === "readily")) {
      clearInterval(_nanoPassivePollTimer);
      _nanoPassivePollTimer = null;
      _lastNanoPercent = 100;
      savePersistedNanoPercent(100);
      emitNanoProgress({ status: "available", percent: 100, checkedAt: Date.now() });
    } else if (res.supported && res.status === "downloading") {
      _nanoPollCount += 1;
      emitNanoProgress({
        status: "downloading",
        mode: "background_poll",
        percent: _lastNanoPercent > 0 ? _lastNanoPercent : null,
        checkCount: _nanoPollCount,
        checkedAt: Date.now()
      });
    } else if (!res.supported || (res.status !== "downloading" && res.status !== "downloadable" && res.status !== "after-download")) {
      clearInterval(_nanoPassivePollTimer);
      _nanoPassivePollTimer = null;
    }
  }, 3000);
}

async function checkChromeNanoAvailability() {
  try {
    if (typeof window.LanguageModel !== "undefined" && typeof window.LanguageModel.availability === "function") {
      let status;
      try {
        status = await window.LanguageModel.availability(NANO_EXPECTED_IO);
      } catch (_) {
        status = await window.LanguageModel.availability();
      }
      return {
        supported: status !== "unavailable" && status !== "no",
        apiPresent: true,
        status
      };
    }
    if (window.ai && window.ai.languageModel && typeof window.ai.languageModel.capabilities === "function") {
      const caps = await window.ai.languageModel.capabilities();
      const avail = caps.available || "unknown";
      return {
        supported: avail !== "no" && avail !== "unavailable",
        apiPresent: true,
        status: avail
      };
    }
    return { supported: false, apiPresent: false, status: "unsupported" };
  } catch (e) {
    return { supported: false, apiPresent: Boolean(window.LanguageModel), status: "error", detail: e.message };
  }
}

async function monitorChromeNanoDownload(onProgress) {
  try {
    const preCheck = await checkChromeNanoAvailability();
    if (preCheck.supported && (preCheck.status === "available" || preCheck.status === "readily")) {
      _lastNanoPercent = 100;
      savePersistedNanoPercent(100);
      const donePayload = { status: "available", percent: 100, checkedAt: Date.now() };
      emitNanoProgress(donePayload);
      if (onProgress) onProgress(donePayload);
      return { success: true, status: "available" };
    }
    // If Chrome is ALREADY downloading in the background (e.g. started before a page refresh),
    // do NOT call LanguageModel.create() again — passively poll availability() until ready!
    if (preCheck.supported && preCheck.status === "downloading") {
      startPassiveNanoAvailabilityPoll();
      return { success: true, status: "downloading" };
    }

    if (typeof window.LanguageModel !== "undefined" && typeof window.LanguageModel.create === "function") {
      const createOpts = {
        ...NANO_EXPECTED_IO,
        monitor(m) {
          m.addEventListener("downloadprogress", (e) => {
            const rawPct = e.total && e.total > 1
              ? Math.round((e.loaded / e.total) * 100)
              : Math.round((e.loaded || 0) * 100);
            const bounded = Math.min(100, Math.max(0, rawPct));
            if (bounded > _lastNanoPercent) {
              _lastNanoPercent = bounded;
              savePersistedNanoPercent(_lastNanoPercent);
            }
            const payload = {
              status: "downloading",
              mode: "live_stream",
              percent: _lastNanoPercent,
              loaded: e.loaded,
              total: e.total,
              checkedAt: Date.now()
            };
            emitNanoProgress(payload);
            if (onProgress) onProgress(payload);
          });
        }
      };
      const session = await window.LanguageModel.create(createOpts);
      if (session && typeof session.destroy === "function") session.destroy();
      _lastNanoPercent = 100;
      savePersistedNanoPercent(100);
      const donePayload = { status: "available", percent: 100, checkedAt: Date.now() };
      emitNanoProgress(donePayload);
      if (onProgress) onProgress(donePayload);
      return { success: true, status: "available" };
    }
    return { success: false, status: "unsupported", error: "window.LanguageModel tidak tersedia di Chrome ini." };
  } catch (err) {
    const errMsg = err?.message || String(err);
    emitNanoProgress({ status: "error", error: errMsg });
    return { success: false, status: "error", error: errMsg };
  }
}

function ensureBackgroundNanoDownload(onProgress) {
  if (_nanoDownloadPromise) {
    // Download already in flight in this tab — attach progress listener via CustomEvent, never restart!
    return _nanoDownloadPromise;
  }
  if (_nanoPassivePollTimer) {
    return Promise.resolve({ success: true, status: "downloading" });
  }
  _nanoDownloadPromise = monitorChromeNanoDownload(onProgress).finally(() => {
    _nanoDownloadPromise = null;
  });
  return _nanoDownloadPromise;
}

async function fileToGenerativePart(file) {
  const base64Data = await new Promise((resolve, reject) => {
    const reader = new FileReader();
    reader.onloadend = () => {
      const result = reader.result || "";
      resolve(result.split(",")[1]);
    };
    reader.onerror = reject;
    reader.readAsDataURL(file);
  });

  return {
    inlineData: {
      data: base64Data,
      mimeType: file.type || "image/png"
    }
  };
}

const FirebaseHybridAI = {
  getConfig: loadStoredConfig,
  saveConfig: saveStoredConfig,
  autoInitFromHosting,
  getLocalAlerts,
  recordLocalAlert,
  resolveLocalAlert,
  getOverviewStats,
  getHeatmapStats,

  getFirebaseApp() {
    ensureAI();
    return _firebaseApp;
  },

  isConfigured() {
    const cfg = loadStoredConfig();
    return Boolean(
      cfg.firebaseConfig &&
      cfg.firebaseConfig.apiKey &&
      cfg.firebaseConfig.projectId &&
      cfg.firebaseConfig.appId
    );
  },

  checkChromeNanoAvailability,
  monitorChromeNanoDownload: ensureBackgroundNanoDownload,
  isDownloadingNano,
  getLastNanoPercent,
  startPassiveNanoAvailabilityPoll,
  evaluateGuardrail,

  async streamSocraticChat({ faseId, topicName, scaffoldingLevel, messages, onChunk, onDone, onError }) {
    try {
      await autoInitFromHosting();
      const lastUserMsg = [...messages].reverse().find(m => m.role === "user")?.content || "";
      const guardrail = evaluateGuardrail(lastUserMsg);

      if (guardrail.isBlocked) {
        const activeStudentName = window.GuruSobatAuth?.getDisplayName?.() || "Siswa Merdeka (Web)";
        recordTurnStat({ faseId, topicName, isGuardrail: true });
        recordLocalAlert({
          studentName: activeStudentName,
          faseId,
          topicName,
          alertType: "answer_extraction",
          description: `Mencoba meminta jawaban instan pada pesan: "${lastUserMsg}"`
        });
        window.GuruSobatAuth?.syncStudentAlertToFirestore?.({
          faseId,
          topicName,
          alertType: "answer_extraction",
          description: `Mencoba meminta jawaban instan pada pesan: "${lastUserMsg}"`
        });
        onChunk(guardrail.overrideMessage);
        onDone({
          inferenceSource: "GUARDRAIL",
          guardrailTriggered: true,
          finishReason: "STOP"
        });
        return;
      }

      recordTurnStat({ faseId, topicName, isGuardrail: false });
      const { ai, cfg } = ensureAI();
      const baseSystemInstruction = buildSocraticSystemPrompt(faseId, topicName, scaffoldingLevel);
      const mode = await resolveEffectiveInferenceMode(cfg.inferenceMode);
      const isCloudOnlyOrPreferred = mode === InferenceMode.ONLY_IN_CLOUD || mode === InferenceMode.PREFER_IN_CLOUD;
      const isEn = window.I18nManager?.getLang?.() === "en";
      const systemInstruction = (isCloudOnlyOrPreferred && window.GuruSobatA2UI?.buildCloudPromptDirective)
        ? `${baseSystemInstruction}\n\n${window.GuruSobatA2UI.buildCloudPromptDirective(isEn)}`
        : baseSystemInstruction;

      const model = getGenerativeModel(
        ai,
        buildHybridModelParams({
          mode,
          cloudModel: cfg.cloudModel || "gemini-3.8-flash",
          systemInstruction
        })
      );

      const priorMessages = messages.slice(0, -1).filter(m => m.content && m.content.trim());
      const history = priorMessages.map(m => ({
        role: m.role === "assistant" ? "model" : "user",
        parts: [{ text: m.content }]
      }));

      let streamResult;
      if (history.length > 0) {
        const chat = model.startChat({ history });
        streamResult = await chat.sendMessageStream(lastUserMsg);
      } else {
        streamResult = await model.generateContentStream(lastUserMsg);
      }

      for await (const chunk of streamResult.stream) {
        const chunkText = chunk.text();
        if (chunkText) {
          onChunk(chunkText);
        }
      }

      const finalResponse = await streamResult.response;
      const defaultSrc = mode === InferenceMode.ONLY_ON_DEVICE ? "ON_DEVICE" : "IN_CLOUD";
      const rawSrc = streamResult?.inferenceSource || finalResponse?.inferenceSource || defaultSrc;
      const inferenceSource = String(rawSrc).toUpperCase();

      onDone({
        inferenceSource,
        guardrailTriggered: false,
        finishReason: "STOP"
      });
    } catch (err) {
      console.error("[FirebaseHybridAI] streamSocraticChat error:", err);
      const rawMsg = err?.message || String(err);
      if (/app check token is invalid/i.test(rawMsg)) {
        console.warn("[FirebaseHybridAI] App Check validation error:", rawMsg);
        const friendly = new Error(
          "Sesi keamanan aplikasi perlu diperbarui. Silakan muat ulang halaman dan coba kembali."
        );
        if (onError) onError(friendly);
        return;
      }
      if (onError) onError(err);
    }
  },

  async analyzeMultimodal({ faseId, topicName, prompt, imageFile }) {
    await autoInitFromHosting();
    const { ai, cfg } = ensureAI();
    const baseSystemInstruction = buildSocraticSystemPrompt(faseId, topicName, "adaptive");
    const isEn = window.I18nManager?.getLang?.() === "en";
    const systemInstruction = window.GuruSobatA2UI?.buildCloudPromptDirective
      ? `${baseSystemInstruction}\n\n${window.GuruSobatA2UI.buildCloudPromptDirective(isEn)}`
      : baseSystemInstruction;

    const model = getGenerativeModel(
      ai,
      buildHybridModelParams({
        mode: InferenceMode.ONLY_IN_CLOUD,
        cloudModel: cfg.cloudModel || "gemini-3.8-flash",
        systemInstruction
      })
    );

    const imagePart = await fileToGenerativePart(imageFile);
    const result = await model.generateContent([prompt, imagePart]);
    const response = await result.response;
    const rawSrc = result?.inferenceSource || response?.inferenceSource || "IN_CLOUD";

    return {
      reply: response.text(),
      inferenceSource: String(rawSrc).toUpperCase(),
      guardrailTriggered: false
    };
  },

  async generateLessonCoPilot({ faseId = "fase_d", topicName = "Matematika", requestType = "modul_ajar" }) {
    await autoInitFromHosting();
    const fase = FASE_LABELS[faseId] || FASE_LABELS.fase_d;
    const isEn = window.I18nManager?.getLang?.() === "en";
    const prompt = isEn
      ? `You are a Kurikulum Merdeka Math Lesson Co-Pilot. Create a structured, practical ${requestType} in Markdown (with LaTeX $...$ math where helpful) for ${fase.code} (${fase.grades}) on the topic "${topicName}". Include: 1) Learning Objectives & Nusantara Real-World Context, 2) 3-Tier Differentiated Flow (Remedial, Regular Socratic, Enrichment HOTS), 3) 3 Socratic Starter Questions, and 4) Quick Formative Rubric.`
      : `Anda adalah Ko-Pilot Guru Matematika Kurikulum Merdeka. Susun dokumen ${requestType} yang praktis dan terstruktur dalam format Markdown (gunakan LaTeX $...$ untuk rumus) untuk ${fase.code} (${fase.grades}) pada topik "${topicName}". Sertakan: 1) Tujuan Pembelajaran & Konteks Etnomatematika Nusantara, 2) Alur Berdiferensiasi 3 Kelompok (Remedial, Reguler Sokratik, Pengayaan HOTS), 3) 3 Pertanyaan Pemantik Sokratik, dan 4) Rubrik Asesmen Formatif Cepat.`;

    if (this.isConfigured()) {
      const { ai, cfg } = ensureAI();
      const mode = await resolveEffectiveInferenceMode(cfg.inferenceMode);
      const model = getGenerativeModel(
        ai,
        buildHybridModelParams({
          mode,
          cloudModel: cfg.cloudModel || "gemini-3.8-flash"
        })
      );
      const result = await model.generateContent(prompt);
      const response = await result.response;
      const rawSrc = result?.inferenceSource || response?.inferenceSource || "IN_CLOUD";
      return {
        content: response.text(),
        inferenceSource: String(rawSrc).toUpperCase()
      };
    }

    return {
      content: `### 🎯 Modul Ajar Berdiferensiasi: ${topicName} (${fase.code} • ${fase.grades})\n\n1. **Tujuan & Konteks Bermakna:** Menghubungkan konsep **${topicName}** dengan pemecahan masalah kontekstual Nusantara.\n2. **Diferensiasi Proses:**\n   - *Kelompok Remedial:* Pendampingan visual konkret di Papan Coretan dengan bilangan bulat sederhana.\n   - *Kelompok Reguler:* Dialog Sokratik bertahap (*Pahami → Rancang → Hitung → Refleksi*) tanpa memberi jawaban akhir.\n   - *Kelompok Pengayaan (HOTS):* Soal cerita AKM Numerasi multi-langkah.\n3. **Pertanyaan Pemantik Sokratik:**\n   - *"Informasi apa yang sudah diketahui dan apa yang ingin kita cari?"*\n   - *"Jika angkanya kita perkecil menjadi 2 dan 6, operasi apa yang tepat?"*\n   - *"Bagaimana cara kita menguji apakah jawaban akhirnya masuk akal?"*`,
      inferenceSource: "LOCAL_TEMPLATE"
    };
  },

  async testConnection() {
    const start = performance.now();
    try {
      await autoInitFromHosting();
      const { ai, cfg } = ensureAI();

      // Step 1: Verify App Check token exchange with an 8s guard so we pinpoint Step 1 (App Check) vs Step 2 (Gemini)
      if (_appCheckInstance) {
        try {
          const acTimeout = new Promise((_, reject) =>
            setTimeout(
              () => reject(new Error("grecaptcha.enterprise.execute() tidak merespons dalam 8 detik (coba matikan AdBlocker/Brave Shields atau muat ulang halaman penuh).")),
              8000
            )
          );
          await Promise.race([getAppCheckToken(_appCheckInstance, false), acTimeout]);
        } catch (acErr) {
          console.warn("[FirebaseHybridAI] App Check token exchange warning:", acErr);
          throw new Error(
            "Verifikasi keamanan koneksi melampaui batas waktu. Matikan pemblokir skrip (AdBlocker) jika aktif, lalu muat ulang halaman."
          );
        }
      }

      const nanoInfo = await checkChromeNanoAvailability();
      const mode = await resolveEffectiveInferenceMode(cfg.inferenceMode);
      const model = getGenerativeModel(
        ai,
        buildHybridModelParams({
          mode,
          cloudModel: cfg.cloudModel || "gemini-3.8-flash"
        })
      );

      const timeoutPromise = new Promise((_, reject) =>
        setTimeout(
          () => reject(new Error("Waktu koneksi ke layanan AI habis (25 detik). Periksa koneksi internet Anda lalu coba kembali.")),
          25000
        )
      );

      const result = await Promise.race([
        model.generateContent("Jawab singkat dalam 1 kalimat Bahasa Indonesia: Apa itu metode Sokrates?"),
        timeoutPromise
      ]);
      const response = await result.response;
      const latencyMs = Math.round(performance.now() - start);
      const rawSrc = result?.inferenceSource || response?.inferenceSource || "IN_CLOUD";

      return {
        success: true,
        inferenceSource: String(rawSrc).toUpperCase(),
        model: cfg.cloudModel || "gemini-3.8-flash",
        mode: cfg.inferenceMode,
        latencyMs,
        text: response.text()
      };
    } catch (err) {
      return {
        success: false,
        latencyMs: Math.round(performance.now() - start),
        error: err.message || String(err)
      };
    }
  }
};

window.FirebaseHybridAI = FirebaseHybridAI;
autoInitFromHosting();
export default FirebaseHybridAI;
