# 📐 Guru-Sobat: Socratic Math AI (Nusantara Edu-Edge)

Aplikasi bimbingan matematika berbasis dialog Sokrates (*Socratic Dialogue*) untuk siswa Indonesia terinspirasi dari **KhanMigo AI** dan dirancang selaras dengan **Kurikulum Merdeka (Kemendikdasmen)**.

Aplikasi ini mengimplementasikan paradigma **Hybrid Frontier & Edge-Native**:
- **Frontier Cloud Mode**: Menggunakan model canggih **Google Gemini Flash** (Gemini 2.5/Flash) dengan kecepatan tinggi, penalaran mendalam, dan kapabilitas **Multimodal Vision** (menganalisis foto soal tulisan tangan / buku cetak).
- **Edge-Native / Local SLM Mode**: Dapat dialihkan (*swappable*) 100% tanpa internet ke Small Language Models (**Google Gemma 2**, **Gemma 4**, **Sahabat-AI**, atau model lokal via Ollama / llama.cpp) pada PC Proktor ANBK / Mini-PC sekolah, mematuhi UU Pelindungan Data Pribadi (UU PDP No. 27/2022).

---

## 🌟 Fitur Utama

### 1. 🎓 Ruang Belajar Siswa (Student Socratic Interface)
- **Pedagogi Sokrates (Self-Regulated Learning)**: AI tidak pernah memberikan jawaban akhir atau solusi instan. Sistem memandu siswa memecah soal menjadi langkah-langkah kecil (*scaffolding*).
- **Taksonomi Kurikulum Merdeka (Fase A - Fase F)**:
  - **Fase A (Kelas 1-2 SD)**: Bilangan cacah, penjumlahan dasar, bentuk geometri.
  - **Fase B (Kelas 3-4 SD)**: Perkalian, pembagian bersusun, pecahan sederhana.
  - **Fase C (Kelas 5-6 SD)**: Operasi pecahan campuran & desimal, skala peta, bangun ruang.
  - **Fase D (Kelas 7-9 SMP)**: Aljabar, Persamaan Linear Satu Variabel (PLSV), SPLDV, Teorema Pythagoras.
  - **Fase E (Kelas 10 SMA)**: Persamaan & fungsi kuadrat, eksponen, trigonometri.
  - **Fase F (Kelas 11-12 SMA)**: Limit aljabar, turunan aljabar & aturan rantai, matriks.
- **Render Rumus KaTeX**: Formula matematika ditampilkan dalam format LaTeX yang rapi dan jernih.
- **Multimodal Camera & Photo Upload**: Siswa dapat mengunggah foto soal matematika dari buku latihan atau tulisan tangan di buku tulis.
- **Papan Coretan Interaktif (Whiteboard Scratchpad)**: Kanvas coret-coretan digital untuk siswa menghitung porogapit atau aljabar di samping layar obrolan.
- **Pancingan Sokrates Sekali Klik**: Tombol bantu *"Petunjuk Langkah Pertama"*, *"Konsep Inti"*, *"Contoh Angka Sederhana"*, dan *"Saya Bingung di Sini"*.

### 2. 🛡️ Socratic Anti-Cheat Guardrails (Decide Hooks)
- Mengintersepsi upaya siswa untuk mengambil jalan pintas (misal: *"berikan jawaban akhir"*, *"apa jawabannya langsung"*, *"kerjakan pr ini untukku"*, *"tuliskan kuncinya"*).
- Menahan inferensi model dan mengembalikan respons pembimbing tanpa membocorkan jawaban akhir, sekaligus mencatat peringatan ke Dashboard Guru.

### 3. 👩‍🏫 Portal & Diagnostik Guru (Teacher Dashboard)
- **Peringatan Real-Time Intervensi Guru**: Mendeteksi otomatis siswa yang mengalami kebuntuan berulang (*cognitive loops*) atau berupaya membypass proses berpikir.
- **Peta Miskonsepsi Kelas (Heatmap)**: Visualisasi topik materi yang paling banyak memicu kebingungan siswa.
- **Kurikulum Merdeka Lesson Co-Pilot**: Pembuat otomatis **Modul Ajar Berdiferensiasi** (Remedial, Reguler, Pengayaan), LKS, dan rubrik penilaian formatif berbasis buku resmi SIBI/BSE Kemendikdasmen.

### 4. ⚙️ Arsitektur Model Swapper (Gemini ↔ Local SLM)
- Mengganti penyedia model secara langsung dari antarmuka web tanpa perlu me-restart server:
  - **Google Gemini**: Menggunakan SDK resmi `google-genai` dengan model `gemini-2.5-flash` / `gemini-2.0-flash`.
  - **Local SLM**: Terhubung ke endpoint OpenAI-compatible lokal (`http://127.0.0.1:11434/v1` untuk Ollama, `http://127.0.0.1:8080/v1` untuk llama.cpp) menjalankan Gemma 2, Gemma 4, atau Sahabat-AI.
- Dilengkapi tombol **Uji Koneksi** langsung dengan pelaporan latensi milidetik.

### 5. 📚 RAG Hibrida Lokal (SQLite + FTS5 BM25 + Reciprocal Rank Fusion)
- Menggabungkan pencarian leksikal cepat FTS5 dengan pencarian vektor padat menggunakan formula Reciprocal Rank Fusion ($k = 60$):
  $$RRF\_Score(d) = \frac{1}{k + r_{\text{dense}}(d)} + \frac{1}{k + r_{\text{sparse}}(d)}$$
- Beroperasi dalam satu file basis data `data/socratic_math.db` tanpa memerlukan daemon database eksternal.

---

## 🚀 Panduan Menjalankan Aplikasi

### 1. Prasyarat
- Python 3.10+
- (Opsional untuk mode lokal) [Ollama](https://ollama.com/) atau llama.cpp server

### 2. Instalasi Dependensi
```bash
# Aktifkan virtual environment
python3 -m venv .venv
source .venv/bin/activate

# Pasang dependensi
pip install -r requirements.txt
```

### 3. Konfigurasi Lingkungan (`.env`)
Salin file template `.env.example` ke `.env`:
```bash
cp .env.example .env
```
Isi konfigurasi Anda:
```env
# Pilih 'gemini' atau 'local_slm'
LLM_PROVIDER=gemini

# Jika menggunakan Google Gemini:
GEMINI_API_KEY=AIzaSy...
GEMINI_MODEL=gemini-2.5-flash

# Jika menggunakan Local SLM (Ollama):
LOCAL_SLM_BASE_URL=http://127.0.0.1:11434/v1
LOCAL_SLM_MODEL=llama3:latest # atau gemma2:2b, gemma-4
```
*(Catatan: Anda juga dapat memasukkan API Key atau mengubah endpoint langsung dari menu **Pengaturan AI & Model** di aplikasi web)*.

### 4. Menjalankan Server
```bash
./.venv/bin/python -m uvicorn backend.main:app --host 0.0.0.0 --port 8000 --reload
```

Buka peramban (browser) di:
👉 **[http://localhost:8000](http://localhost:8000)**

---

## 💡 Menggunakan Google Gemma secara Offline (Ollama)

Jika ingin menjalankan aplikasi 100% offline di laptop atau server sekolah tanpa koneksi internet:
1. Pastikan Ollama telah terpasang.
2. Unduh model Google Gemma:
   ```bash
   ollama pull gemma2:2b
   # atau untuk penalaran lebih dalam:
   ollama pull gemma2:9b
   ```
3. Buka tab **Pengaturan AI & Model** di aplikasi Guru-Sobat:
   - Pilih **Local SLM (Edge / Offline)**.
   - Masukkan Base URL: `http://127.0.0.1:11434/v1`
   - Masukkan Model: `gemma2:2b`
   - Klik **Uji Koneksi Local SLM** lalu **Simpan Konfigurasi**.

Selesai! Aplikasi kini berjalan secara *air-gapped* tanpa kuota internet.

---

## 📂 Struktur Repositori

```
socratic-math/
├── backend/
│   ├── config.py             # Konfigurasi aplikasi & runtime settings
│   ├── main.py               # Entrypoint FastAPI & static server
│   ├── providers/
│   │   ├── base.py           # Abstraksi BaseLLMProvider & BaseEmbeddingProvider
│   │   ├── gemini_provider.py# Integrasi Google Gemini 2.5 Flash & Vision
│   │   ├── local_slm_provider.py # Integrasi Ollama/llama.cpp (Gemma, Sahabat-AI)
│   │   └── registry.py       # Factory & live switcher model
│   ├── pedagogy/
│   │   ├── guardrails.py     # Filter anti-bocor jawaban (Decide hook)
│   │   ├── kurikulum.py      # Metadata Fase A - F Kurikulum Merdeka
│   │   └── socratic_engine.py# RCTF prompt builder & scaffolding levels
│   ├── rag/
│   │   ├── database.py       # SQLite + FTS5 database manager
│   │   ├── seed_data.py      # Korpus materi resmi buku SIBI matematika
│   │   └── retriever.py      # Hybrid retriever (FTS5 + Dense via RRF k=60)
│   ├── diagnostics/
│   │   ├── tracker.py        # Pelacak kebuntuan siswa & generator alert
│   │   └── copilot.py        # Generator Modul Ajar Kurikulum Merdeka
│   └── routers/
│       ├── chat.py           # Streaming SSE chat & multimodal photo API
│       ├── curriculum.py     # API penjelajahan kurikulum & soal
│       ├── settings.py       # API penggantian model & uji koneksi
│       └── teacher.py        # API dashboard telemetri guru
├── frontend/
│   ├── index.html            # UI Aplikasi (Siswa, Guru, Pengaturan)
│   ├── css/style.css         # Styling modern, KaTeX, scrollbar
│   └── js/
│       ├── app.js            # Orkestrasi navigasi & KaTeX rendering
│       ├── student.js        # Obrolan sokrates, whiteboard, kamera
│       ├── teacher.js        # Peta miskonsepsi & lesson co-pilot
│       └── settings.js       # Live model swapper & ping tester
├── data/
│   └── socratic_math.db      # Database SQLite (auto-generated)
├── requirements.txt
└── README.md
```

---

## 🇮🇩 Keselarasan dengan Kebijakan Pendidikan Nasional
- **Kurikulum Merdeka**: Terstruktur mengikuti Capaian Pembelajaran (CP) dan Alur Tujuan Pembelajaran (ATP) buku teks SIBI/BSE Kemendikdasmen.
- **UU PDP No. 27/2022**: Model edge-native memastikan identitas dan log percakapan siswa tidak keluar dari wilayah sekolah.
- **Kompatibel ANBK**: Dapat langsung dipasang pada infrastruktur laboratorium komputer sekolah yang sudah ada tanpa biaya lisensi tambahan.
