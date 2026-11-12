// Firebase AI Logic Hybrid Inference Client (Chrome Gemini Nano + Cloud Gemini Fallback)
import { initializeApp, getApps } from "https://www.gstatic.com/firebasejs/12.5.0/firebase-app.js";
import {
  getAI,
  getGenerativeModel,
  GoogleAIBackend,
  InferenceMode
} from "https://www.gstatic.com/firebasejs/12.5.0/firebase-ai.js";
import {
  initializeAppCheck,
  ReCaptchaEnterpriseProvider
} from "https://www.gstatic.com/firebasejs/12.5.0/firebase-app-check.js";

const STORAGE_KEY = "guru_sobat_firebase_hybrid_config";

const DEFAULT_CONFIG = {
  firebaseConfig: null, // { apiKey, authDomain, projectId, appId, ... }
  inferenceMode: "prefer_on_device",
  cloudModel: "gemini-2.5-flash",
  appCheckSiteKey: "",
  enableAppCheckDebug: true
};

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
let _appCheckInitialized = false;

function loadStoredConfig() {
  try {
    const raw = localStorage.getItem(STORAGE_KEY);
    if (!raw) return { ...DEFAULT_CONFIG };
    const parsed = JSON.parse(raw);
    return { ...DEFAULT_CONFIG, ...parsed };
  } catch (e) {
    console.warn("[FirebaseHybridAI] Failed to parse stored config:", e);
    return { ...DEFAULT_CONFIG };
  }
}

function saveStoredConfig(partial) {
  const current = loadStoredConfig();
  const next = { ...current, ...partial };
  localStorage.setItem(STORAGE_KEY, JSON.stringify(next));
  // Reset cached SDK instances so next call picks up new config
  _aiInstance = null;
  return next;
}

function resolveInferenceMode(modeStr) {
  switch (modeStr) {
    case "only_on_device":
      return InferenceMode.ONLY_ON_DEVICE;
    case "prefer_in_cloud":
      return InferenceMode.PREFER_IN_CLOUD;
    case "only_in_cloud":
      return InferenceMode.ONLY_IN_CLOUD;
    case "prefer_on_device":
    default:
      return InferenceMode.PREFER_ON_DEVICE;
  }
}

function ensureAI() {
  const cfg = loadStoredConfig();
  if (!cfg.firebaseConfig || !cfg.firebaseConfig.apiKey || !cfg.firebaseConfig.projectId) {
    throw new Error("Konfigurasi Firebase belum lengkap. Buka tab Arsitektur AI & Model untuk mengisi firebaseConfig.");
  }

  if (!_firebaseApp) {
    const existing = getApps();
    _firebaseApp = existing.length > 0 ? existing[0] : initializeApp(cfg.firebaseConfig);
  }

  if (!_appCheckInitialized && cfg.appCheckSiteKey) {
    if (cfg.enableAppCheckDebug && (location.hostname === "localhost" || location.hostname === "127.0.0.1")) {
      self.FIREBASE_APPCHECK_DEBUG_TOKEN = true;
    }
    try {
      initializeAppCheck(_firebaseApp, {
        provider: new ReCaptchaEnterpriseProvider(cfg.appCheckSiteKey),
        isTokenAutoRefreshEnabled: true
      });
      _appCheckInitialized = true;
    } catch (e) {
      console.warn("[FirebaseHybridAI] App Check init warning:", e);
    }
  }

  if (!_aiInstance) {
    _aiInstance = getAI(_firebaseApp, { backend: new GoogleAIBackend() });
  }
  return { ai: _aiInstance, cfg };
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

async function checkChromeNanoAvailability() {
  try {
    // Modern Chrome Prompt API (Chrome 138+)
    if (typeof window.LanguageModel !== "undefined" && typeof window.LanguageModel.availability === "function") {
      const status = await window.LanguageModel.availability();
      return { supported: true, status }; // "available" | "downloadable" | "downloading" | "unavailable"
    }
    // Legacy Chrome Prompt API
    if (window.ai && window.ai.languageModel && typeof window.ai.languageModel.capabilities === "function") {
      const caps = await window.ai.languageModel.capabilities();
      return { supported: true, status: caps.available || "unknown" }; // "readily" | "after-download" | "no"
    }
    return { supported: false, status: "unsupported" };
  } catch (e) {
    return { supported: false, status: "error", detail: e.message };
  }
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

  isConfigured() {
    const cfg = loadStoredConfig();
    return Boolean(cfg.firebaseConfig && cfg.firebaseConfig.apiKey && cfg.firebaseConfig.projectId);
  },

  checkChromeNanoAvailability,
  evaluateGuardrail,

  async streamSocraticChat({ faseId, topicName, scaffoldingLevel, messages, onChunk, onDone, onError }) {
    try {
      const lastUserMsg = [...messages].reverse().find(m => m.role === "user")?.content || "";
      const guardrail = evaluateGuardrail(lastUserMsg);

      if (guardrail.isBlocked) {
        onChunk(guardrail.overrideMessage);
        onDone({
          inferenceSource: "GUARDRAIL",
          guardrailTriggered: true,
          finishReason: "STOP"
        });
        return;
      }

      const { ai, cfg } = ensureAI();
      const systemInstruction = buildSocraticSystemPrompt(faseId, topicName, scaffoldingLevel);
      const mode = resolveInferenceMode(cfg.inferenceMode);

      const model = getGenerativeModel(ai, {
        model: cfg.cloudModel || "gemini-2.5-flash",
        mode,
        systemInstruction
      });

      // Convert prior messages (excluding the last user message) to Gemini history format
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
      const inferenceSource = finalResponse?.inferenceSource || (mode === InferenceMode.ONLY_IN_CLOUD ? "IN_CLOUD" : "UNKNOWN");

      onDone({
        inferenceSource,
        guardrailTriggered: false,
        finishReason: "STOP"
      });
    } catch (err) {
      console.error("[FirebaseHybridAI] streamSocraticChat error:", err);
      if (onError) onError(err);
    }
  },

  async analyzeMultimodal({ faseId, topicName, prompt, imageFile }) {
    const { ai, cfg } = ensureAI();
    const systemInstruction = buildSocraticSystemPrompt(faseId, topicName, "adaptive");

    // Vision tasks route to Cloud Gemini (with on-device fallback if configured)
    const model = getGenerativeModel(ai, {
      model: cfg.cloudModel || "gemini-2.5-flash",
      mode: InferenceMode.PREFER_IN_CLOUD,
      systemInstruction
    });

    const imagePart = await fileToGenerativePart(imageFile);
    const result = await model.generateContent([prompt, imagePart]);
    const response = await result.response;

    return {
      reply: response.text(),
      inferenceSource: response?.inferenceSource || "IN_CLOUD",
      guardrailTriggered: false
    };
  },

  async testConnection() {
    const start = performance.now();
    try {
      const { ai, cfg } = ensureAI();
      const mode = resolveInferenceMode(cfg.inferenceMode);
      const model = getGenerativeModel(ai, {
        model: cfg.cloudModel || "gemini-2.5-flash",
        mode
      });

      const result = await model.generateContent("Jawab singkat dalam 1 kalimat Bahasa Indonesia: Apa itu metode Sokrates?");
      const response = await result.response;
      const latencyMs = Math.round(performance.now() - start);

      return {
        success: true,
        inferenceSource: response?.inferenceSource || "UNKNOWN",
        model: cfg.cloudModel || "gemini-2.5-flash",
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
export default FirebaseHybridAI;
