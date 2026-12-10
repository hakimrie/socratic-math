<div align="center">

<img src="play-store-assets/app-icon-512x512.png" alt="Guru-Sobat Logo" width="104" />

# Guru-Sobat: Socratic Math AI
**Nusantara Edu-Edge • Hybrid On-Device & Cloud Math Tutor for Kurikulum Merdeka**

[![Live Web App](https://img.shields.io/badge/%F0%9F%8C%90_Live_Web_App-socratic--math--38887.web.app-059669?style=for-the-badge)](https://socratic-math-38887.web.app/)
[![Download Android APK](https://img.shields.io/badge/%F0%9F%93%B1_Android_APK-Download_Latest_Release-1d4ed8?style=for-the-badge)](https://github.com/hakimrie/socratic-math/releases/tag/v1.1.0)

[![License](https://img.shields.io/badge/License-Apache_2.0-blue.svg)](LICENSE)
[![Firebase AI Logic](https://img.shields.io/badge/Firebase_AI_Logic-Gemini_Nano_%E2%86%94_Cloud-10b981)](https://firebase.google.com/docs/ai-logic)
[![Platform](https://img.shields.io/badge/Platform-Android_(Jetpack_Compose)_%7C_Chrome_Web-4f46e5)](#)
[![Curriculum](https://img.shields.io/badge/Kurikulum_Merdeka-Fase_A_%E2%80%93_Fase_F_(SD%E2%80%93SMA)-0284c7)](#)

<br />

<img src="play-store-assets/feature-graphic-1024x500.png" alt="Guru-Sobat Feature Banner" width="100%" />

</div>

---

## 📖 Overview

**Guru-Sobat** is an open-source **Socratic-dialogue mathematics tutor** designed for Indonesian students and teachers (**Grades 1–12 / Fase A – Fase F Kurikulum Merdeka**), powered by **Firebase AI Logic Hybrid Inference** across **Native Android** and **Chrome Web**.

Unlike generic chatbots that hand out instant answers, Guru-Sobat acts as a patient Socratic companion: it guides learners step-by-step through four pedagogical stages (**1. Understand → 2. Plan → 3. Calculate → 4. Reflect**), intercepts shortcut/answer-seeking attempts on-device, verifies handwritten math steps on an interactive millimeter-grid scratchpad, and equips teachers with real-time classroom diagnostics—while enabling **0 KB mobile-data offline learning** for students in **3T (Terdepan, Terluar, Tertinggal)** regions.

---

## 📱 Product Showcase

### Native Android App (Kotlin • Jetpack Compose • AICore Gemini Nano • S Pen)

| **1. Socratic Tutor (On-Device Nano)** | **2. Atelier Scratchpad (`Coretan`)** | **3. Teacher Class Diagnostics** | **4. Hybrid AI Routing** |
| :---: | :---: | :---: | :---: |
| <img src="docs/screenshots/android-student-socratic.png?v=1.0.1" alt="Android Socratic Tutor with On-Device Gemini Nano" width="175" /> | <img src="docs/screenshots/android-scratchpad.png?v=1.0.1" alt="Android S Pen Millimeter Scratchpad" width="175" /> | <img src="docs/screenshots/android-teacher-dashboard.png?v=1.0.1" alt="Android Teacher Diagnostics & Alerts" width="175" /> | <img src="docs/screenshots/android-hybrid-ai-settings.png?v=1.0.1" alt="Android Hybrid AI Routing Settings" width="175" /> |
| *Sub-second Socratic guidance on Qualcomm/Tensor NPU with `0 KB` data* | *Zero-slop `240Hz` S Pen & Bézier ink with **Gemini Vision** verification* | *Real-time Firestore intervention alerts & Lesson Co-Pilot* | *Seamless Edge (`Gemini Nano`) ↔ Cloud (`Gemini Flash`) control* |

### Chrome Web App (Firebase Hosting • Chrome Built-in AI • KaTeX)

| **Student Socratic Workspace & SIBI Problem Bank** | **Teacher Diagnostics, Heatmap & Lesson Co-Pilot** |
| :---: | :---: |
| <img src="docs/screenshots/web-student-workspace.png" alt="Web Student Socratic Workspace" width="460" /> | <img src="docs/screenshots/web-teacher-dashboard.png" alt="Web Teacher Diagnostics Dashboard" width="460" /> |
| *160+ Kurikulum Merdeka exercises, Socratic scaffolding ladder, LaTeX math symbol dock, voice dictation, and interactive whiteboard* | *Live student cognitive-loop & bypass alerts, topic misconception heatmap, and 1-click differentiated Modul Ajar generator* |

---

## 🏗️ Hybrid AI Architecture

```mermaid
flowchart LR
    subgraph Client["📱 Android (Jetpack Compose) & 🌐 Chrome Web"]
        Input["Student Input<br/>(Text • Voice • Math Keyboard • Sketch)"]
        Guard["On-Device Socratic Guardrail<br/>(Anti-Shortcut & Safety Check)"]
        Router["Firebase AI Logic<br/>Hybrid Router"]
        Nano["🟢 On-Device Gemini Nano<br/>(Android AICore Nano 4 Fast /<br/>Chrome LanguageModel API)"]
    end

    subgraph Cloud["☁️ Firebase & Google Cloud"]
        AppCheck["Firebase App Check<br/>(Play Integrity & reCAPTCHA Enterprise)"]
        GeminiCloud["🔵 Cloud Gemini Flash<br/>(gemini-3.8-flash / 3.5-flash-lite)"]
        Firestore["🔥 Cloud Firestore & Auth<br/>(RBAC Classroom Alerts & Sync)"]
        RemoteCfg["⚙️ Firebase Remote Config<br/>(Dynamic Model & Mode Policy)"]
    end

    Input --> Guard
    Guard -- "Answer-Seeking Detected" --> Firestore
    Guard -- "Valid Socratic Step" --> Router
    RemoteCfg -. "Policy" .-> Router
    Router -- "Text Chat (0 KB Quota)" --> Nano
    Router -- "Coretan Sketch / Photo / Fallback" --> AppCheck
    AppCheck --> GeminiCloud
    Firestore --> Teacher["👩‍🏫 Teacher Dashboard<br/>(Real-Time Intervention)"]
```

### Why Hybrid Edge + Cloud Matters for Indonesian Education
1. **Zero-Quota Equity (`ON_DEVICE`):** Routine Socratic math turns execute directly on **Android AICore (`Gemini Nano 4 Fast`)** or **Chrome Built-in AI (`LanguageModel`)**, consuming `0 KB` of mobile data and keeping minor students' dialogues private on their own device (**UU PDP No. 27/2022**).
2. **Multimodal Cloud Escalation (`IN_CLOUD`):** When a student sketches geometry or algebra steps on the **Coretan** millimeter-grid canvas or snaps a photo of a printed textbook problem, Firebase AI Logic automatically escalates the turn to **Cloud Gemini Vision** (`gemini-3.8-flash`).
3. **Resilient Offline 3T Mode:** Students without email accounts, Wi-Fi, or cellular coverage can tap **Offline 3T Student Mode** on Android to practice Kurikulum Merdeka math completely offline.

---

## ✨ Key Features

### 1. 🧠 Socratic Pedagogy & Anti-Cheat Guardrails
- **Comprehension-Gated 4-Stage Stepper:** Guides learners through *1. Pahami (Understand) → 2. Rancang (Plan) → 3. Hitung (Calculate) → 4. Refleksi (Reflect)* with earned mastery micro-celebrations upon genuine step completion.
- **Kurikulum Merdeka Problem Bank (Fase A – Fase F):** Built-in SIBI-aligned exercises spanning Grade 1 SD through Grade 12 SMA, enriched with Nusantara cultural contexts and AKM Numerasi problems.
- **On-Device Anti-Shortcut Guardrail:** Detects answer-extraction prompts (e.g., *"langsung kasih jawaban akhirnya"*, *"give me the final answer"*) in `< 5 ms`, responds with a supportive Socratic redirection, and logs a real-time teacher alert.
- **State-Driven 60fps Tutor Avatar & Voice Tools:** Expressive Jetpack Compose vector companion (`IDLE`, `LISTENING`, `THINKING_LOCAL`, `THINKING_CLOUD`, `CELEBRATING`), on-device speech dictation (ASR), and math-aware Indonesian/English Text-to-Speech (TTS).

### 2. ✏️ Precision Millimeter-Grid Scratchpad (`Coretan`)
- **Zero-Slop `240Hz` S Pen & Stylus Engine (Android):** Custom low-latency pointer pipeline (`awaitEachGesture` + historical stylus motion coalescing), Quadratic Bézier midpoint smoothing, Fine/Bold nib presets, palm-to-stylus handoff, S Pen side-button segment eraser with live cursor, and full snapshot Undo/Redo.
- **Gemini Vision Step Verification:** Exports proportional full-canvas bitmaps to **Gemini Flash** so Guru-Sobat can inspect handwritten equations and pinpoint the exact line where a sign or arithmetic slip occurred—without spoiling the final answer.

### 3. 👩‍🏫 Role-Based Access Control (RBAC), `belajar.id` & Teacher Co-Pilot
- **Student vs. Teacher Isolation:** One-tap Google / `belajar.id` Sign-In via **AndroidX Credential Manager** + Email/Password via **Firebase Authentication**. Students access **Learn** and **Scratchpad**; authenticated Teachers unlock **Teacher Diagnostics** and **Hybrid AI Preferences**.
- **Real-Time Classroom Intervention:** Live Firestore `addSnapshotListener` surfaces students stuck in cognitive loops or attempting answer bypasses, alongside a topic misconception heatmap and **Differentiated Modul Ajar Co-Pilot**.
- **Bilingual Interface (`ID | EN`):** Instant Bahasa Indonesia and English switching across both Android and Web.

### 4. 🛡️ Production Security & App Integrity
- **Firebase App Check:** Enforces **Play Integrity** on production-signed Android builds (`BuildConfig.USE_DEBUG_APP_CHECK = false`) and **reCAPTCHA Enterprise** on Firebase Hosting Web.
- **Hardened Cloud Firestore Rules:** [`firestore.rules`](firestore.rules) enforces default-deny access, strict UID ownership, immutable RBAC fields (`uid`, `role`, `teacherId`, `studentId`, `createdAt`), and verified classroom teacher membership.

### 5. 🧩 Agentic Generative UI (A2UI v1.0 Custom Catalog — Cloud Turns)
- **Cross-Platform `guru_sobat_math_v1` Catalog:** Declarative [A2UI](https://a2ui.org/) surfaces emitted by Cloud Gemini turns and rendered natively in **Jetpack Compose** (`A2uiSurfaceView`) on Android and **Zero-Build Vanilla JS + KaTeX** (`GuruSobatA2UI`) on Web.
- **Interactive Pedagogical Micro-Widgets:** Supports `MathKatexCard` (highlighted formula cards), `SocraticStepChoice` (diagnostic step-selection chips), `EquationFillBlank` (inline equation input with two-way `dataModel` binding), and `HintAccordion` (collapsible progressive hints).
- **Cloud-Only Isolation & Safe Fallback:** Strictly isolated to `IN_CLOUD` / `CLOUD_VISION` turns so on-device **Gemini Nano** stays fast and unaffected; strips in-progress ```` ```a2ui ```` blocks during streaming and degrades silently to plain Socratic text on malformed payloads.

---

## 📂 Repository Structure

```text
socratic-math/
├── android/                                  # Native Android app (Kotlin + Jetpack Compose)
│   └── app/src/main/kotlin/id/gurusobat/socraticmath/
│       ├── MainActivity.kt                   # Auth gate, RBAC navigation, animated bottom bar
│       ├── a2ui/
│       │   ├── A2uiCatalog.kt                # A2UI v1.0 protocol parser & guru_sobat_math_v1 spec
│       │   └── A2uiSurfaceRenderer.kt        # Jetpack Compose renderer for A2UI surfaces
│       ├── data/
│       │   ├── AppStrings.kt                 # Bilingual ID / EN string resources
│       │   ├── AuthRepository.kt             # Credential Manager, Firebase Auth, Firestore & 3T profile
│       │   ├── FirebaseHybridRepository.kt   # Hybrid Gemini Nano (AICore) <-> Cloud Gemini router
│       │   ├── KurikulumModels.kt            # Fase A–F metadata & SIBI problem bank
│       │   ├── SocraticGuardrailEngine.kt    # On-device anti-cheat & Socratic scaffolding rules
│       │   └── VoiceSpeechRepository.kt      # On-device ASR & math-aware TTS
│       └── ui/
│           ├── AuthScreen.kt                 # Google/belajar.id Sign-In, Onboarding & 3T Offline Mode
│           ├── GuruSobatTheme.kt             # Nusantara Atelier design system & color tokens
│           ├── GuruSobatViewModel.kt         # State, RBAC, Socratic progression & canvas export
│           ├── MotionComponents.kt           # 60fps tutor avatar state machine, streaming & haptics
│           ├── StudentWorkspaceScreen.kt     # Socratic chat, stepper, math keyboard & 240Hz Scratchpad
│           └── TeacherAndSettingsScreens.kt  # Teacher diagnostics, Co-Pilot & AI mode preferences
├── frontend/                                 # Serverless Web UI (Firebase JS SDK v13.4 + KaTeX)
│   └── js/a2ui-catalog.js                    # Zero-dependency Web A2UI v1.0 renderer & parser
├── backend/                                  # Optional local FastAPI + Hybrid RAG + Ollama server
├── docs/screenshots/                         # Android & Web product screenshots
├── play-store-assets/                        # 512x512 App Icon & 1024x500 Feature Graphic
├── firebase.json                             # Firebase Hosting & Firestore configuration
├── firestore.rules                           # Production Cloud Firestore RBAC security rules
├── firestore.indexes.json                    # Firestore composite index definitions
└── LICENSE                                   # Apache License 2.0
```

---

## 🚀 Getting Started

### Option A: Serverless Web App (Firebase Hosting — Recommended)
Try the live deployment immediately at **[socratic-math-38887.web.app](https://socratic-math-38887.web.app/)**, or deploy to your own Firebase project:

```bash
npm install -g firebase-tools
firebase login
firebase use --add
firebase deploy --only hosting,firestore:rules
```
When hosted on Firebase (`*.web.app`), the web client automatically initializes via `/__/firebase/init.json`, loads the bundled Kurikulum Merdeka problem bank, and routes text chats between **Chrome Built-in AI (`LanguageModel` Gemini Nano)** and **Cloud Gemini** with non-blocking background model download tracking.

---

### Option B: Native Android App (`android/`)

#### Prerequisites
- **JDK 17** (`JavaVersion.VERSION_17`)
- **Android Studio** (or Android SDK CLI tools with `compileSdk = 36`, `minSdk = 26`)
- Physical Android device (Android 14+ with **Google AICore** recommended for on-device Gemini Nano) or emulator

#### 1. Quick Start — Build & Run Offline (`0` Config Required)
The Google Services plugin is applied conditionally, so you can build and run **Offline 3T Student Mode** immediately after cloning:
```bash
cd android
./gradlew assembleDebug
./gradlew installDebug
```

#### 2. Connect Live Firebase (Auth, Google Sign-In, Firestore & Firebase AI Logic)
1. Create a project in the [Firebase Console](https://console.firebase.google.com/) and enable **Authentication** (Google + Email/Password), **Cloud Firestore**, and **Firebase AI Logic** (Gemini Developer API).
2. Register Android package `id.gurusobat.socraticmath`, add your SHA-1/SHA-256 certificate fingerprints (`./gradlew signingReport`), and place `google-services.json` in `android/app/google-services.json` *(gitignored)*.
3. Deploy Firestore rules from the repository root:
   ```bash
   firebase deploy --only firestore:rules
   ```
4. *(Debug / Sideloaded Cloud Testing)* Grab the printed App Check debug UUID from Logcat (`adb logcat -d | grep DebugAppCheckProvider`) and register it under **Firebase Console → App Check → Apps → Manage debug tokens**.
5. *(Google Play Release Bundle)* Create `android/keystore.properties` (`storeFile`, `storePassword`, `keyAlias`, `keyPassword`, gitignored) and run:
   ```bash
   cd android
   ./gradlew testDebugUnitTest bundleRelease
   ```
   Signing with `keystore.properties` automatically disables the debug App Check provider and enforces **Google Play Integrity**.

---

### Option C: Self-Hosted FastAPI Backend + Local Ollama SLM (`backend/` + `frontend/`)
For school lab servers running local open-weight models (`gemma2:2b`, `gemma-4`, `sahabat-ai`) with local SQLite FTS5 + dense Hybrid RAG:
```bash
python3 -m venv .venv
source .venv/bin/activate
pip install -r requirements.txt
cp .env.example .env   # set GEMINI_API_KEY or LOCAL_SLM_BASE_URL=http://127.0.0.1:11434/v1
./.venv/bin/python -m uvicorn backend.main:app --host 0.0.0.0 --port 8000 --reload
```

---

## 📜 Project History & `#BuildHybridAI 2026` Disclosure

Per the official **Firebase Hybrid AI Hackathon (`#BuildHybridAI 2026`)** guidelines regarding pre-existing foundations, here is a transparent breakdown of what existed prior to November 11, 2026 versus what was built new during the hackathon window (**November 12 – November 30, 2026**):

- **Pre-existing foundation (Oct 15, 2026):** Local Python FastAPI web prototype (`backend/` + initial `frontend/`) with the initial *Kurikulum Merdeka* problem bank and server-side LLM endpoints.
- **Built new during `#BuildHybridAI 2026` (Nov 12 – Nov 30, 2026):**
  1. **Native Android App (`android/`) in Kotlin + Jetpack Compose:** Built from scratch with 4-tab Role-Based Access Control (`Learn`, `Scratchpad`, `Teacher`, `Hybrid AI`), 60fps state-driven Tutor Avatar, zero-slop `240Hz` S Pen & Bézier `Coretan` scratchpad, math symbol keyboard, and persistent chat sessions.
  2. **Firebase AI Logic Hybrid Inference (Android + Chrome Web):** End-to-end client-side hybrid routing (`PREFER_ON_DEVICE`, `ONLY_ON_DEVICE`, `PREFER_IN_CLOUD`, `ONLY_IN_CLOUD`) across **Android AICore Gemini Nano** (`firebase-bom:35.2.0` + `firebase-ai-ondevice:16.0.0-beta08` auto-probing `PREVIEW_FAST` Nano 4 Fast) and **Chrome Built-in AI** (`@firebase/ai` v13.4.0), reading real SDK `InferenceSource` (`ON_DEVICE` vs. `IN_CLOUD`) telemetry and escalating multimodal handwriting/photos to Cloud Gemini.
  3. **Firebase Remote Config, App Check, Auth & Cloud Firestore Sync:** Dynamic hybrid model/mode governance via **Firebase Remote Config**, API protection via **Firebase App Check** (Play Integrity + reCAPTCHA Enterprise + Debug Provider), native Google / `belajar.id` Sign-In via **AndroidX Credential Manager**, and **real-time Firestore classroom intervention alerts** secured by hardened RBAC [`firestore.rules`](firestore.rules).
  4. **Serverless Firebase Hosting, Offline 3T Mode & Play Store Assets:** Zero-backend Firebase Hosting web deployment (`/__/firebase/init.json` auto-init + static curriculum bundle + background Nano download heartbeat), Offline 3T zero-quota student mode, on-device ASR & math-aware TTS, bilingual `ID | EN` localization, custom adaptive launcher icons, and Google Play release bundle pipeline.

---

## 🤝 Contributing & License

- **License:** Distributed under the **Apache License 2.0**. See [`LICENSE`](LICENSE) for full terms.
- **Security & Secrets:** Never commit `.env`, `google-services.json`, `.firebaserc`, `keystore.properties`, `*.jks`, or local `*.db` files—all are excluded via [`.gitignore`](.gitignore).
- Contributions aligned with *Kurikulum Merdeka* pedagogy, 3T offline accessibility, and on-device AI optimization are welcome!
