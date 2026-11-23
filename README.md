# 📐 Guru-Sobat: Socratic Math AI (Nusantara Edu-Edge)

An open-source **Socratic-dialogue mathematics tutor** for Indonesian students and teachers, aligned with **Kurikulum Merdeka (Fase A – Fase F)** and designed for **Hybrid Edge + Cloud AI** across **Android** and **Web**.

Guru-Sobat never gives away final answers. Instead, it guides students step-by-step through four Socratic stages (*Pahami → Rancang → Hitung → Refleksi*), detects cognitive loops or shortcut attempts, and equips teachers with real-time class diagnostics—while supporting **offline 3T (Terdepan, Terluar, Tertinggal)** learning in low-connectivity regions.

---

## ✨ Key Features

### 1. 🔐 Role-Based Access Control (Student vs. Teacher) & Offline 3T Mode
- **Student (`Siswa`)**: Scoped strictly to **Belajar** (Socratic chat, Kurikulum Merdeka SIBI problem bank, collapsible `∑ fx` math keyboard, session history) and **Coretan** (interactive scratchpad). Students cannot access teacher diagnostics or AI routing settings.
- **Teacher (`Guru`)**: Authenticated access via **Firebase Authentication** to **Guru** (live class telemetry, student intervention alerts, misconception heatmap, Kurikulum Merdeka Lesson Co-Pilot) and **Hybrid AI** settings, in addition to **Belajar** and **Coretan**.
- **Offline 3T Student Mode**: One-tap **"Belajar Offline (Mode Siswa 3T)"** allows students without email accounts or internet quota to start learning immediately using on-device AI.
- **Bilingual UI (`ID | EN`)**: Instant Indonesian / English language switching in the Android app.

### 2. 🧠 Socratic Pedagogy & Anti-Cheat Guardrails
- **4-Stage Connected Stepper**: Guides learners through *1. Pahami*, *2. Rancang*, *3. Hitung*, and *4. Refleksi*.
- **Kurikulum Merdeka Taxonomy (Fase A – Fase F)**: Covers Grade 1 SD through Grade 12 SMA, including Nusantara cultural analogies and AKM Numerasi problems.
- **Anti-Cheat Guardrails**: Intercepts answer-seeking prompts (e.g., *"berikan jawaban akhir"*, *"apa jawabannya langsung"*) without leaking solutions and logs an intervention alert for the teacher.

### 3. ✏️ Interactive Scratchpad (`Coretan`)
- Clean millimeter-grid canvas to write, erase, switch ink colors, undo, and clear steps, paired with **Gemini Vision** step verification.

### 4. ⚡ Hybrid Frontier & Edge-Native AI
- **Android App**: Supports hybrid routing between on-device **Gemini Nano (Android AICore)** and **Cloud Gemini** via Firebase AI Logic (`PREFER_ON_DEVICE`, `PREFER_IN_CLOUD`, `ONLY_ON_DEVICE`, `ONLY_IN_CLOUD`).
- **Web Backend**: FastAPI server supporting **Google Gemini** (`google-genai`) and **Local SLMs** via OpenAI-compatible endpoints (Ollama / llama.cpp running Gemma 2, Gemma 4, or Sahabat-AI), backed by local Hybrid RAG (**SQLite + FTS5 BM25 + dense retrieval via Reciprocal Rank Fusion**, $k = 60$).

### 5. 🛡️ Production Cloud Firestore Security Rules
- [`firestore.rules`](firestore.rules) enforces default-deny access, strict user ownership, immutable identity/role fields (`uid`, `role`, `teacherId`, `studentId`, `createdAt`), classroom teacher verification, and UU PDP (No. 27/2022) data protection.

---

## 📂 Repository Structure

```text
socratic-math/
├── android/                                  # Native Android app (Kotlin + Jetpack Compose)
│   └── app/src/main/kotlin/id/gurusobat/socraticmath/
│       ├── MainActivity.kt                   # Auth gate, RBAC navigation, compact bottom bar
│       ├── data/
│       │   ├── AppStrings.kt                 # Bilingual ID / EN string resources
│       │   ├── AuthRepository.kt             # Firebase Auth, Firestore sync & 3T offline profile
│       │   ├── FirebaseHybridRepository.kt   # Hybrid Gemini Nano <-> Cloud inference router
│       │   ├── KurikulumModels.kt            # Fase A-F metadata & SIBI problem bank
│       │   └── SocraticGuardrailEngine.kt    # Anti-cheat & Socratic scaffolding rules
│       └── ui/
│           ├── AuthScreen.kt                 # Sign in, Register (Siswa/Guru), 3T Offline & Profile sheet
│           ├── GuruSobatTheme.kt             # Stitch Atelier design tokens
│           ├── GuruSobatViewModel.kt         # App state, RBAC checks & session management
│           ├── StudentWorkspaceScreen.kt     # Socratic chat, stepper, problem card & scratchpad
│           └── TeacherAndSettingsScreens.kt  # Teacher diagnostics & Hybrid AI topology UI
├── backend/                                  # FastAPI backend + Hybrid RAG + Local SLM swapper
├── frontend/                                 # Web UI (HTML/CSS/JS + KaTeX)
├── data/                                     # Local SQLite database directory (auto-generated)
├── firestore.rules                           # Production Cloud Firestore RBAC security rules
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
- An Android emulator or physical device with USB debugging enabled

#### 1. Build & Run Locally (Works Out-of-the-Box in 3T Offline / Demo Mode)
```bash
cd android
./gradlew assembleDebug
./gradlew installDebug
```
You can immediately test **Belajar Offline (Mode Siswa 3T)** without any Firebase setup.

#### 2. (Optional) Connect Live Firebase Auth, Firestore & AI Logic
1. Create a project in the [Firebase Console](https://console.firebase.google.com/).
2. Enable **Authentication → Sign-in method → Email/Password** and **Google** (add your Android debug/release SHA-1 fingerprint and paste the Web Client ID into `google_web_client_id` in `android/app/src/main/res/values/strings.xml` if not using the Google Services Gradle plugin).
3. Create a **Cloud Firestore** database.
4. Register an Android app with package name `id.gurusobat.socraticmath`, download `google-services.json`, and place it at:
   ```text
   android/app/google-services.json
   ```
5. Deploy the Firestore security rules from the repository root:
   ```bash
   firebase deploy --only firestore:rules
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

## 🤝 Contributing & Open-Source Notes
- **Never commit secrets**: Keep `.env`, `google-services.json`, keystores, and local `*.db` files out of version control.
- **Security Rules**: Any changes to Firestore collections must be reflected in [`firestore.rules`](firestore.rules) to preserve Student/Teacher RBAC isolation.
- Contributions aligned with Kurikulum Merdeka pedagogy, accessibility (3T / low-bandwidth optimization), and on-device inference are very welcome!
