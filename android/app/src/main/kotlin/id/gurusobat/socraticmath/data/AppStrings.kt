package id.gurusobat.socraticmath.data

import androidx.compose.runtime.staticCompositionLocalOf

enum class AppLanguage(val code: String, val badge: String) {
    ID("id", "ID"),
    EN("en", "EN")
}

data class AppStrings(
    val appName: String,
    val curriculumBadge: String,
    val appSubtitle: String,
    val tabStudent: String,
    val tabTeacher: String,
    val tabHybridAi: String,
    val nanoToCloud: String,

    // Student Workspace
    val bankSoalBtn: String,
    val newSessionDesc: String,
    val stages: List<String>,
    val quickPrompts: List<Pair<String, String>>,
    val inputPlaceholder: String,
    val streamingPlaceholder: String,
    val cameraDesc: String,
    val galleryDesc: String,
    val whiteboardDesc: String,
    val sendDesc: String,
    val speakDesc: String,

    // Problem Bank Sheet
    val bankSoalTitle: String,
    val categories: Map<ProblemCategory, String>,

    // Whiteboard Sheet
    val whiteboardTitle: String,
    val whiteboardSubtitle: String,
    val whiteboardSendBtn: String,

    // Teacher Dashboard
    val teacherHeaderTitle: String,
    val teacherHeaderDesc: String,
    val metricSessions: String,
    val metricTurns: String,
    val metricAlerts: String,
    val alertsSectionTitle: String,
    val alertBypassBadge: String,
    val alertStruggleBadge: String,
    val alertResolvedText: String,
    val alertResolveBtn: String,
    val heatmapTitle: String,
    val struggleSuffix: String,
    val copilotTitle: String,
    val copilotDescPrefix: String,
    val copilotNotesLabel: String,
    val copilotNotesPlaceholder: String,
    val copilotGenerating: String,
    val copilotGenerateBtn: String,
    val inferenceSourcePrefix: String,

    // Hybrid AI Settings
    val settingsTitle: String,
    val settingsDesc: String,
    val settingsModeSection: String,
    val settingsCloudSection: String,
    val settingsCloudNote: String,
    val cloudModelLabel: String,
    val projectIdLabel: String,
    val apiKeyLabel: String,
    val appIdLabel: String,
    val appCheckTitle: String,
    val appCheckDesc: String,
    val saveConfigBtn: String,
    val testHybridBtn: String,
    val testingHybridBtn: String,
    val savedBannerPrefix: String,
    val testSuccessPrefix: String,
    val testFallbackPrefix: String,
    val archBannerTitle: String,
    val archBannerDesc: String
)

val StringsId = AppStrings(
    appName = "Guru-Sobat",
    curriculumBadge = "Kurikulum Merdeka",
    appSubtitle = "Tutor Matematika Sokrates • Nusantara Edu-Edge",
    tabStudent = "Ruang Siswa",
    tabTeacher = "Portal Guru",
    tabHybridAi = "Hybrid AI",
    nanoToCloud = "Nano ↔ Cloud",

    bankSoalBtn = "Bank Soal SIBI",
    newSessionDesc = "Mulai Sesi Baru",
    stages = listOf("1. Pahami Soal", "2. Susun Strategi", "3. Hitung Langkah", "4. Uji & Refleksi"),
    quickPrompts = listOf(
        "💡 Petunjuk Langkah Pertama" to "Berikan saya petunjuk langkah pertama tanpa memberi jawaban akhir.",
        "🧭 Konsep Inti" to "Jelaskan konsep inti dari soal ini secara singkat.",
        "🔢 Contoh Angka Sederhana" to "Berikan contoh dengan angka yang lebih kecil dan sederhana.",
        "🤔 Saya Bingung" to "Saya bingung harus mulai dari mana pada soal ini."
    ),
    inputPlaceholder = "Tulis langkahmu atau ketik soal...",
    streamingPlaceholder = "Sedang menyusun petunjuk Sokratik...",
    cameraDesc = "Foto Soal Matematika",
    galleryDesc = "Pilih Gambar Soal",
    whiteboardDesc = "Papan Coretan Matematika",
    sendDesc = "Kirim",
    speakDesc = "Bacakan Suara",

    bankSoalTitle = "Bank Soal Kurikulum Merdeka (SIBI)",
    categories = mapOf(
        ProblemCategory.ALL to "Semua",
        ProblemCategory.REGULER to "Reguler",
        ProblemCategory.NUSANTARA to "Nusantara",
        ProblemCategory.AKM to "AKM Numerasi"
    ),

    whiteboardTitle = "✏️ Papan Coretan Matematika",
    whiteboardSubtitle = "Tulis langkah aljabar/porogapit, lalu kirim ke Guru-Sobat Vision",
    whiteboardSendBtn = "Periksa Coretan dengan Multimodal Gemini Vision",

    teacherHeaderTitle = "👩‍🏫 Portal & Diagnostik Guru",
    teacherHeaderDesc = "Pemantauan kebuntuan kognitif siswa secara real-time, deteksi percobaan jalan pintas, dan Ko-Pilot Modul Ajar Kurikulum Merdeka.",
    metricSessions = "Total Sesi",
    metricTurns = "Dialog Sokratik",
    metricAlerts = "Perlu Intervensi",
    alertsSectionTitle = "Peringatan Intervensi Siswa",
    alertBypassBadge = "Bypass Jawaban",
    alertStruggleBadge = "Kebuntuan Kognitif",
    alertResolvedText = "✓ Sudah Diintervensi Guru",
    alertResolveBtn = "Tandai Diintervensi",
    heatmapTitle = "📊 Peta Miskonsepsi Kelas (Heatmap Topik)",
    struggleSuffix = "kendala",
    copilotTitle = "✨ Ko-Pilot Modul Ajar Berdiferensiasi",
    copilotDescPrefix = "Susun otomatis skenario Remedial, Reguler, Pengayaan, dan Pertanyaan Pemantik Sokratik berbasis Hybrid AI untuk",
    copilotNotesLabel = "Catatan Kondisi Kelas (Opsional)",
    copilotNotesPlaceholder = "Contoh: Siswa masih sering tertukar tanda negatif saat pindah ruas...",
    copilotGenerating = "Menyusun Modul Ajar...",
    copilotGenerateBtn = "Buat Modul Ajar Berdiferensiasi",
    inferenceSourcePrefix = "Sumber Inferensi:",

    settingsTitle = "Firebase AI Logic • Hybrid Inference",
    settingsDesc = "Menggabungkan eksekusi model lokal Gemini Nano (melalui Android AICore & firebase-ai-ondevice) dengan fallback otomatis ke Cloud Gemini untuk daerah 3T dan kapabilitas multimodal.",
    settingsModeSection = "1. Pilih Mode Inferensi Hibrida (OnDeviceConfig)",
    settingsCloudSection = "2. Konfigurasi Cloud Fallback & Firebase Project",
    settingsCloudNote = "Mendukung konfigurasi otomatis via google-services.json maupun pengisian langsung di bawah ini.",
    cloudModelLabel = "Model Cloud Fallback:",
    projectIdLabel = "Firebase Project ID (Contoh: socratic-math-ai)",
    apiKeyLabel = "Firebase Web/Android API Key (AIzaSy...)",
    appIdLabel = "Firebase Application ID (1:...:android:...)",
    appCheckTitle = "Firebase App Check (Play Integrity / Debug)",
    appCheckDesc = "Melindungi kuota Firebase AI Logic dari akses tanpa otorisasi",
    saveConfigBtn = "Simpan Konfigurasi",
    testHybridBtn = "Uji Hybrid AI",
    testingHybridBtn = "Menguji...",
    savedBannerPrefix = "✓ Konfigurasi Hybrid AI berhasil disimpan",
    testSuccessPrefix = "✅ Hybrid Inference Aktif •",
    testFallbackPrefix = "ℹ️ Mode Simulasi Sokratik Aktif",
    archBannerTitle = "🇮🇩 Arsitektur Nusantara Edu-Edge (#BuildHybridAI)",
    archBannerDesc = "Dirancang untuk pemerataan pendidikan matematika Kurikulum Merdeka di seluruh Indonesia: eksekusi cepat & bebas kuota dengan Gemini Nano (Android AICore), serta eskalasi cerdas ke Cloud Gemini Flash untuk analisis foto buku tulis siswa."
)

val StringsEn = AppStrings(
    appName = "Guru-Sobat",
    curriculumBadge = "Kurikulum Merdeka",
    appSubtitle = "Socratic Math Tutor • Nusantara Edu-Edge",
    tabStudent = "Student Space",
    tabTeacher = "Teacher Portal",
    tabHybridAi = "Hybrid AI",
    nanoToCloud = "Nano ↔ Cloud",

    bankSoalBtn = "Problem Bank",
    newSessionDesc = "Start New Session",
    stages = listOf("1. Understand", "2. Strategize", "3. Calculate", "4. Reflect"),
    quickPrompts = listOf(
        "💡 First Step Hint" to "Give me a first-step hint without revealing the final answer.",
        "🧭 Core Concept" to "Briefly explain the core concept behind this problem.",
        "🔢 Simpler Numbers" to "Show me an analogous example with smaller, simpler numbers.",
        "🤔 I'm Stuck" to "I'm stuck and not sure where to start on this problem."
    ),
    inputPlaceholder = "Write your step or type a math problem...",
    streamingPlaceholder = "Crafting Socratic guidance...",
    cameraDesc = "Take Photo of Math Problem",
    galleryDesc = "Pick Problem Image",
    whiteboardDesc = "Math Scratchpad Whiteboard",
    sendDesc = "Send",
    speakDesc = "Read Aloud",

    bankSoalTitle = "Kurikulum Merdeka Problem Bank (SIBI)",
    categories = mapOf(
        ProblemCategory.ALL to "All",
        ProblemCategory.REGULER to "Regular",
        ProblemCategory.NUSANTARA to "Nusantara",
        ProblemCategory.AKM to "AKM Numeracy"
    ),

    whiteboardTitle = "✏️ Math Scratchpad Whiteboard",
    whiteboardSubtitle = "Sketch your algebra/arithmetic steps, then send to Guru-Sobat Vision",
    whiteboardSendBtn = "Inspect Scratchpad with Multimodal Gemini Vision",

    teacherHeaderTitle = "👩‍🏫 Teacher Diagnostics Portal",
    teacherHeaderDesc = "Real-time student cognitive struggle monitoring, answer-bypass detection, and Kurikulum Merdeka Lesson Co-Pilot.",
    metricSessions = "Total Sessions",
    metricTurns = "Socratic Turns",
    metricAlerts = "Needs Action",
    alertsSectionTitle = "Student Intervention Alerts",
    alertBypassBadge = "Answer Bypass",
    alertStruggleBadge = "Cognitive Loop",
    alertResolvedText = "✓ Resolved by Teacher",
    alertResolveBtn = "Mark Intervened",
    heatmapTitle = "📊 Class Misconception Heatmap",
    struggleSuffix = "struggles",
    copilotTitle = "✨ Differentiated Lesson Co-Pilot",
    copilotDescPrefix = "Automatically generate Remedial, Regular, Enrichment scenarios and Socratic starter questions via Hybrid AI for",
    copilotNotesLabel = "Classroom Context Notes (Optional)",
    copilotNotesPlaceholder = "Example: Students still mix up negative signs when moving terms...",
    copilotGenerating = "Generating Lesson Plan...",
    copilotGenerateBtn = "Generate Differentiated Lesson Plan",
    inferenceSourcePrefix = "Inference Source:",

    settingsTitle = "Firebase AI Logic • Hybrid Inference",
    settingsDesc = "Combines local on-device Gemini Nano execution (via Android AICore & firebase-ai-ondevice) with automatic Cloud Gemini fallback for low-connectivity regions and multimodal vision.",
    settingsModeSection = "1. Select Hybrid Inference Mode (OnDeviceConfig)",
    settingsCloudSection = "2. Cloud Fallback & Firebase Project Config",
    settingsCloudNote = "Supports automatic google-services.json setup or direct manual credentials below.",
    cloudModelLabel = "Cloud Fallback Model:",
    projectIdLabel = "Firebase Project ID (e.g. socratic-math-ai)",
    apiKeyLabel = "Firebase Web/Android API Key (AIzaSy...)",
    appIdLabel = "Firebase Application ID (1:...:android:...)",
    appCheckTitle = "Firebase App Check (Play Integrity / Debug)",
    appCheckDesc = "Protects your Firebase AI Logic quota from unauthorized clients",
    saveConfigBtn = "Save Configuration",
    testHybridBtn = "Test Hybrid AI",
    testingHybridBtn = "Testing...",
    savedBannerPrefix = "✓ Hybrid AI configuration saved",
    testSuccessPrefix = "✅ Hybrid Inference Active •",
    testFallbackPrefix = "ℹ️ Socratic Simulation Mode Active",
    archBannerTitle = "🇮🇩 Nusantara Edu-Edge Architecture (#BuildHybridAI)",
    archBannerDesc = "Built for equitable math education across Indonesia: fast, zero-bandwidth on-device tutoring with Gemini Nano (Android AICore), plus smart escalation to Cloud Gemini Flash for handwritten math photo analysis."
)

fun stringsFor(language: AppLanguage): AppStrings = when (language) {
    AppLanguage.ID -> StringsId
    AppLanguage.EN -> StringsEn
}

val LocalAppStrings = staticCompositionLocalOf { StringsId }
