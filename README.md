# 📐 Guru-Sobat: Socratic Math AI (Nusantara Edu-Edge)

[![License](https://img.shields.io/badge/License-Apache_2.0-blue.svg)](LICENSE)
[![Firebase AI Logic](https://img.shields.io/badge/Firebase_AI_Logic-Hybrid_Gemini_Nano_%E2%86%94_Cloud-emerald)](https://firebase.google.com/docs/ai-logic)
[![Platform](https://img.shields.io/badge/Platform-Android_(Compose)_%7C_Chrome_Web-indigo)](#)

An open-source **Socratic-dialogue mathematics tutor** for Indonesian students and teachers, aligned with **Kurikulum Merdeka (Fase A – Fase F)** and engineered for **Firebase AI Logic Hybrid Inference (Edge + Cloud)** across **Native Android** and **Chrome Web**.

Guru-Sobat never gives away final answers. Instead, it guides students step-by-step through four Socratic stages (*Pahami → Rancang → Hitung → Refleksi*), detects cognitive loops or shortcut attempts, and equips teachers with real-time class diagnostics—while supporting **offline 3T (Terdepan, Terluar, Tertinggal)** learning in low-connectivity regions with `0 KB` mobile data usage.

---

## 🏆 Built for `#BuildHybridAI 2026` (Submission Disclosure)

Per the official hackathon guidelines regarding pre-existing foundations, here is a transparent breakdown of what existed prior to November 11, 2026 vs. what was built specifically during the **#BuildHybridAI 2026** hackathon window (**November 12 – November 30, 2026**):

- **Pre-existing foundation (Oct 15, 2026):** Local Python FastAPI web prototype (`backend/` + initial `frontend/`) with the *Kurikulum Merdeka* problem bank and server-side LLM endpoints.
- **Built new during `#BuildHybridAI 2026` (Nov 12 – Nov 30, 2026):**
  1. **Native Android App (`android/`) in Kotlin + Jetpack Compose:** Built from scratch with 4-tab Role-Based Access Control (`Belajar`, `Coretan`, `Guru`, `Hybrid AI`), 60fps state-driven Tutor Avatar (`IDLE` → `LISTENING` → `THINKING_LOCAL` → `THINKING_CLOUD` → `CELEBRATING`), millimeter-grid `Coretan` scratchpad, math symbol keyboard, and persistent chat history.
  2. **Firebase AI Logic Hybrid Inference (Android + Chrome Web):** Full client-side hybrid routing (`PREFER_ON_DEVICE`, `ONLY_ON_DEVICE`, `PREFER_IN_CLOUD`, `ONLY_IN_CLOUD`) across **Android AICore Gemini Nano** (`com.google.firebase:firebase-ai` + `firebase-ai-ondevice`) and **Chrome Built-in AI** (`firebase/ai` v12.5), reading real `InferenceSource` (`ON_DEVICE` vs. `IN_CLOUD`) telemetry and escalating multimodal handwriting/photos to Cloud Gemini.
  3. **Firebase Remote Config, App Check, Auth & Cloud Firestore Sync:** Dynamic hybrid model/mode governance via **Firebase Remote Config**, API protection via **Firebase App Check** (Play Integrity + reCAPTCHA Enterprise + Debug Provider), native Google / `belajar.id` Sign-In via **AndroidX Credential Manager**, and **real-time Firestore classroom intervention alerts** secured by hardened RBAC [`firestore.rules`](firestore.rules).
  4. **Serverless Firebase Hosting & Offline 3T Mode:** Zero-backend Firebase Hosting web deployment (auto-configuring via `/__/firebase/init.json` + static curriculum fallback), Offline 3T zero-quota student mode, on-device **ML Kit GenAI Speech Recognition & Math-Aware TTS**, and instant **Bilingual (`ID | EN`)** switching.

---

## ✨ Key Features

### 1. 🔐 Role-Based Access Control (Student vs. Teacher), Google (`belajar.id`) & Offline 3T Mode
- **Google Sign-In (`belajar.id`) + Email/Password**: Native one-tap Google Sign-In via **AndroidX Credential Manager** with automatic `belajar.id` account detection and a 1-step **First-Time Profile Completion** flow to set immutable RBAC fields (`role`, `classId`, `faseCode`, `schoolName`).
- **Student (`Siswa`)**: Scoped strictly to **Belajar** (Socratic chat, Kurikulum Merdeka SIBI problem bank, collapsible `∑ fx` math keyboard, on-device voice dictation & TTS, persistent session history) and **Coretan** (interactive scratchpad). Students cannot access teacher diagnostics or AI routing settings.
- **Teacher (`Guru`)**: Authenticated access via **Firebase Authentication** to **Guru** (live class telemetry, student intervention alerts, misconception heatmap, Kurikulum Merdeka Lesson Co-Pilot) and **Hybrid AI** settings, in addition to **Belajar** and **Coretan**.
- **Offline 3T Student Mode**: One-tap **"Belajar Offline (Mode Siswa 3T)"** allows students without email accounts or internet quota to start learning immediately using on-device AI.
- **Bilingual UI (`ID | EN`)**: Instant Indonesian / English language switching in the Android app.

### 2. 🧠 Socratic Pedagogy, Motion Design & Anti-Cheat Guardrails
- **4-Stage Connected Stepper**: Guides learners through *1. Pahami*, *2. Rancang*, *3. Hitung*, and *4. Refleksi* with earned mastery micro-celebrations upon completing Stage 4 without shortcuts.
- **State-Driven Tutor Avatar & Fluid Streaming**: Lightweight 60fps Jetpack Compose vector avatar (`IDLE` → `LISTENING` → `THINKING_LOCAL` → `THINKING_CLOUD` → `CELEBRATING`), chunk-based token streaming reveal, morph-to-waveform voice button, and tactile haptics.
- **Kurikulum Merdeka Taxonomy (Fase A – Fase F)**: Covers Grade 1 SD through Grade 12 SMA, including Nusantara cultural analogies and AKM Numerasi problems.
- **Anti-Cheat Guardrails**: Intercepts answer-seeking prompts (e.g., *"berikan jawaban akhir"*, *"apa jawabannya langsung"*) without leaking solutions and logs an intervention alert for the teacher.

### 3. ✏️ Interactive Scratchpad (`Coretan`)
- Clean millimeter-grid canvas to write, highlight, erase, switch ink colors, undo/redo, and clear steps, paired with **Gemini Vision** step verification.

### 4. ⚡ Hybrid Frontier & Edge-Native AI
- **Android App**: Supports hybrid routing between on-device **Gemini Nano (Android AICore)** and **Cloud Gemini (`gemini-3.8-flash` / `gemini-3.5-flash-lite`)** via Firebase AI Logic (`PREFER_ON_DEVICE`, `PREFER_IN_CLOUD`, `ONLY_ON_DEVICE`, `ONLY_IN_CLOUD`).
- **Web Backend**: FastAPI server supporting **Google Gemini** (`google-genai`, default `gemini-3.8-flash`) and **Local SLMs** via OpenAI-compatible endpoints (Ollama / llama.cpp running Gemma 2, Gemma 4, or Sahabat-AI), backed by local Hybrid RAG (**SQLite + FTS5 BM25 + dense retrieval via Reciprocal Rank Fusion**, $k = 60$).

### 5. 🛡️ Production Cloud Firestore Security Rules
- [`firestore.rules`](firestore.rules) enforces default-deny access, strict user ownership, immutable identity/role fields (`uid`, `role`, `teacherId`, `studentId`, `createdAt`), classroom teacher verification, and UU PDP (No. 27/2022) data protection.

---

## 📂 Repository Structure

```text
socratic-math/
├── android/                                  # Native Android app (Kotlin + Jetpack Compose)
│   └── app/src/main/kotlin/id/gurusobat/socraticmath/
│       ├── MainActivity.kt                   # Auth gate, RBAC navigation, animated bottom bar
│       ├── data/
│       │   ├── AppStrings.kt                 # Bilingual ID / EN string resources
│       │   ├── AuthRepository.kt             # Google Credential Manager, Firebase Auth, Firestore & 3T profile
│       │   ├── FirebaseHybridRepository.kt   # Hybrid Gemini Nano <-> Cloud (gemini-3.8-flash) router
│       │   ├── KurikulumModels.kt            # Fase A-F metadata & SIBI problem bank
│       │   ├── SocraticGuardrailEngine.kt    # Anti-cheat & Socratic scaffolding rules
│       │   └── VoiceSpeechRepository.kt      # On-device ASR & math-aware TTS
│       └── ui/
│           ├── AuthScreen.kt                 # Google Sign-In, Email/Password, Profile Completion & 3T Offline
│           ├── GuruSobatTheme.kt             # Stitch Atelier design tokens
│           ├── GuruSobatViewModel.kt         # App state, RBAC checks, mastery & session management
│           ├── MotionComponents.kt           # Tutor avatar state machine, streaming text, haptics & celebrations
│           ├── StudentWorkspaceScreen.kt     # Socratic chat, stepper, morphing composer & scratchpad
│           └── TeacherAndSettingsScreens.kt  # Teacher diagnostics & Hybrid AI topology UI
├── backend/                                  # FastAPI backend + Hybrid RAG + Local SLM swapper
├── frontend/                                 # Web UI (HTML/CSS/JS + KaTeX)
├── data/                                     # Local SQLite database directory (auto-generated)
├── firebase.json                             # Firebase CLI configuration for Firestore rules & indexes
├── firestore.rules                           # Production Cloud Firestore RBAC security rules
├── firestore.indexes.json                    # Firestore composite index definitions
├── requirements.txt                          # Python backend dependencies
├── .env.example                              # Environment variable template
└── README.md
```

---

## 🚀 Setup & Running the Project

### Option A: Android App (`android/`)

#### Prerequisites
- **JDK 17** (`JavaVersion.VERSION_17`)
- **Android Studio** (or Android SDK CLI tools with `compileSdk = 36`, `minSdk = 26`)
- **Firebase CLI** (`npm install -g firebase-tools`) — only needed for deploying Firestore rules and registering App Check debug tokens
- An Android emulator or physical device with USB debugging enabled

#### 1. Quick Start — Build & Run Offline (Zero Firebase Setup Required)
The Google Services Gradle plugin is applied **conditionally** when `android/app/google-services.json` exists, so you can build and test **Mode Siswa 3T (Offline)** immediately after cloning:
```bash
cd android
./gradlew assembleDebug
./gradlew installDebug
```

#### 2. Connect Live Firebase (Auth, Google Sign-In, Firestore & Firebase AI Logic)
To enable live Cloud Gemini (`gemini-3.8-flash`), Google / `belajar.id` Sign-In, and Teacher classroom sync:

1. **Create a Firebase Project** in the [Firebase Console](https://console.firebase.google.com/).
2. **Register the Android App**:
   - Package name: `id.gurusobat.socraticmath`
   - Generate your local debug **SHA-1** fingerprint (required for Google Sign-In with Credential Manager):
     ```bash
     cd android
     ./gradlew signingReport
     ```
     Copy the `SHA1` under `Variant: debug` and add it in **Firebase Console → Project Settings → Your Apps → Android app → Add fingerprint**.
   - Download `google-services.json` and place it at:
     ```text
     android/app/google-services.json
     ```
     *(This file is gitignored; Gradle will automatically process it and generate `default_web_client_id` for Google Sign-In.)*
3. **Enable Firebase Services** in Firebase Console:
   - **Authentication → Sign-in method**: Enable **Email/Password**, **Google**, and *(optional)* **Anonymous** (for 3T guest sync).
   - **Firestore Database**: Create a Cloud Firestore database.
   - **Firebase AI Logic**: Enable the **Gemini Developer API** backend in **Build → AI Logic**.
4. **Deploy Firestore Security Rules** from the repository root:
   ```bash
   firebase login
   firebase use --add        # select your Firebase project
   firebase deploy --only firestore:rules
   ```
5. **Register Your Device's App Check Debug Token** *(Required for `ONLY_IN_CLOUD` / Cloud Fallback in Debug Builds)*:
   - Build and run the debug app on your device/emulator, then trigger a cloud chat or read Logcat:
     ```bash
     adb logcat -d | grep -i "DebugAppCheckProvider"
     ```
   - Copy the printed UUID debug token and register it via Firebase CLI:
     ```bash
     firebase appcheck:debugtokens:create <DEBUG_TOKEN_UUID> \
       --project <YOUR_FIREBASE_PROJECT_ID> \
       --app <YOUR_FIREBASE_ANDROID_APP_ID>
     ```
     *(Or register it manually in **Firebase Console → App Check → Apps → `⋮` → Manage debug tokens**.)*
   - Remember to delete temporary debug tokens from Firebase Console when finished debugging.

#### 3. Run Android Unit Tests
```bash
cd android
./gradlew :app:testDebugUnitTest
```

---

### Option B: Web App & FastAPI Backend (`backend/` + `frontend/`)

#### Prerequisites
- **Python 3.10+**
- *(Optional for offline/edge mode)* [Ollama](https://ollama.com/) or `llama.cpp` server

#### 1. Install Dependencies
```bash
python3 -m venv .venv
source .venv/bin/activate
pip install -r requirements.txt
```

#### 2. Configure Environment Variables
```bash
cp .env.example .env
```
Edit `.env`:
```env
# Choose 'gemini' or 'local_slm'
LLM_PROVIDER=gemini

# If using Google Gemini:
GEMINI_API_KEY=AIzaSy...
GEMINI_MODEL=gemini-3.8-flash

# If using Local SLM (Ollama / llama.cpp):
LOCAL_SLM_BASE_URL=http://127.0.0.1:11434/v1
LOCAL_SLM_MODEL=gemma2:2b
```

#### 3. Start the Server
```bash
./.venv/bin/python -m uvicorn backend.main:app --host 0.0.0.0 --port 8000 --reload
```
Open **[http://localhost:8000](http://localhost:8000)** in your browser.

#### 4. Running 100% Offline with Ollama (Gemma)
```bash
ollama pull gemma2:2b
```
In the web app's **Pengaturan AI & Model** tab, select **Local SLM (Edge / Offline)**, set Base URL to `http://127.0.0.1:11434/v1`, set Model to `gemma2:2b`, test the connection, and save.

---

## 🛠️ Troubleshooting

| Issue | Cause & Fix |
| :--- | :--- |
| **`Firebase App Check token is invalid`** on `ONLY_IN_CLOUD` | Debug builds use `DebugAppCheckProviderFactory`. Grab the UUID from `adb logcat -d \| grep DebugAppCheckProvider` and register it in **Firebase Console → App Check → Apps → Manage debug tokens** (or via `firebase appcheck:debugtokens:create`). |
| **`Google Sign-In membutuhkan Web Client ID`** | Make sure `android/app/google-services.json` is placed in `android/app/` (with Google Sign-In enabled and your debug SHA-1 added in Firebase Console), then rebuild (`./gradlew assembleDebug`). |
| **`Error: Not in a Firebase app directory`** | Run `firebase deploy --only firestore:rules` from the **repository root** (where `firebase.json` lives), and ensure you've linked a project via `firebase use --add` or `--project <PROJECT_ID>`. |

---

## 🤝 Contributing & License
- **License**: Distributed under the **Apache License 2.0**. See [`LICENSE`](LICENSE) for full terms.
- **Never commit secrets**: `.env`, `google-services.json`, `.firebaserc`, keystores, and local `*.db` files are ignored via `.gitignore`—keep them out of version control.
- **Firebase Hosting (Serverless Web Demo)**: Deploy the static web client + Firestore rules in one command via `firebase deploy --only hosting,firestore:rules`. When hosted on Firebase (`*.web.app`), the web client automatically loads `/__/firebase/init.json` and the bundled curriculum JSON so Firebase AI Logic Hybrid Inference works out-of-the-box without requiring the Python backend.
- **Security Rules**: Any changes to Firestore collections must be reflected in [`firestore.rules`](firestore.rules) to preserve Student/Teacher RBAC isolation.
- Contributions aligned with Kurikulum Merdeka pedagogy, accessibility (3T / low-bandwidth optimization), and on-device inference are very welcome!
