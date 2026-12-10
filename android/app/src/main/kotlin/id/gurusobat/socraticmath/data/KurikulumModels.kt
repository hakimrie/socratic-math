package id.gurusobat.socraticmath.data

import android.graphics.Bitmap
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import id.gurusobat.socraticmath.a2ui.A2uiSurface

enum class ProblemCategory(val id: String, val label: String) {
    ALL("all", "Semua"),
    REGULER("reguler", "Reguler"),
    NUSANTARA("nusantara", "Nusantara"),
    AKM("akm", "AKM Numerasi")
}

enum class ScaffoldingLevel(val id: String, val label: String, val instruction: String) {
    ADAPTIVE(
        "adaptive",
        "Adaptif Otomatis",
        "Sesuaikan tingkat bantuan secara dinamis mengikuti respons siswa. Jika siswa buntu, turunkan ke langkah yang lebih konkret."
    ),
    LEVEL_1(
        "level_1_konsep",
        "Level 1 • Petunjuk Konsep",
        "Level 1 (Concept Hint): Fokuskan pada identifikasi variabel apa yang diketahui dan konsep dasar apa yang dicari."
    ),
    LEVEL_2(
        "level_2_langkah_awal",
        "Level 2 • Langkah Pertama",
        "Level 2 (First Step): Bantu siswa menentukan rumus atau operasi pertama tanpa menyelesaikan perhitungannya."
    ),
    LEVEL_3(
        "level_3_analogi",
        "Level 3 • Analogi Nyata",
        "Level 3 (Analogy): Berikan perumpamaan nyata atau contoh dengan angka kecil yang memiliki pola serupa."
    ),
    LEVEL_4(
        "level_4_pecah_langkah",
        "Level 4 • Contoh Serupa",
        "Level 4 (Worked Example): Berikan contoh langkah serupa dengan angka berbeda agar siswa dapat menirunya."
    )
}

enum class HybridModeOption(
    val id: String,
    val title: String,
    val titleEn: String,
    val badge: String,
    val description: String,
    val descriptionEn: String
) {
    PREFER_ON_DEVICE(
        "prefer_on_device",
        "Otomatis — Utamakan Perangkat",
        "Auto — Prefer On-Device",
        "Hemat Kuota • Lokal → Cloud",
        "Gunakan AI di perangkat (Gemini Nano) untuk percakapan cepat & hemat kuota, lalu beralih otomatis ke Cloud bila dibutuhkan.",
        "Use on-device AI (Gemini Nano) first for fast, zero-data Socratic chat, with automatic Cloud fallback when needed."
    ),
    PREFER_IN_CLOUD(
        "prefer_in_cloud",
        "Otomatis — Utamakan Cloud",
        "Auto — Prefer Cloud",
        "Cloud → Cadangan Offline",
        "Utamakan penalaran Cloud untuk akurasi maksimum, dan beralih otomatis ke AI perangkat saat koneksi internet terputus.",
        "Prioritize Cloud reasoning for maximum depth, switching automatically to on-device AI when offline."
    ),
    ONLY_ON_DEVICE(
        "only_on_device",
        "Hanya di Perangkat (Offline)",
        "On-Device Only (Offline)",
        "100% Lokal • 0 KB Kuota",
        "Jalankan seluruh bimbingan belajar 100% di dalam perangkat tanpa menggunakan kuota internet (privasi penuh).",
        "Run all Socratic guidance 100% locally on your device with zero mobile data usage and full local privacy."
    ),
    ONLY_IN_CLOUD(
        "only_in_cloud",
        "Hanya di Cloud",
        "Cloud Only",
        "100% Cloud",
        "Selalu gunakan model Cloud untuk seluruh sesi percakapan dan analisis gambar soal.",
        "Always use Cloud models for every tutoring turn and visual problem analysis."
    );

    fun localizedTitle(lang: AppLanguage): String =
        if (lang == AppLanguage.EN) titleEn else title

    fun localizedDescription(lang: AppLanguage): String =
        if (lang == AppLanguage.EN) descriptionEn else description
}

enum class InferenceSourceType(val label: String, val shortBadge: String) {
    ON_DEVICE("AI di Perangkat • Gemini Nano", "Lokal • Nano"),
    IN_CLOUD("Cloud • Gemini Flash", "Cloud • Gemini"),
    CLOUD_VISION("Visi Cloud • Multimodal", "Cloud • Vision"),
    GUARDRAIL("Panduan Sokratik • Anti-Pintasan", "Sokratik"),
    LOCAL_SIMULATION("Panduan Sokratik Offline", "Offline • Sokratik")
}

data class MathProblem(
    val title: String,
    val level: String,
    val category: ProblemCategory,
    val question: String,
    val hint: String,
    val culturalContext: String? = null,
    val akmStimulus: String? = null
)

data class MathTopic(
    val id: String,
    val name: String,
    val sampleProblem: String,
    val problems: List<MathProblem>
)

data class KurikulumFase(
    val id: String,
    val code: String,
    val grades: String,
    val emoji: String,
    val title: String,
    val description: String,
    val topics: List<MathTopic>
)

data class ChatMessage(
    val id: String,
    val isUser: Boolean,
    val text: String,
    val timestamp: Long = System.currentTimeMillis(),
    val sourceType: InferenceSourceType? = null,
    val attachedBitmap: Bitmap? = null,
    val attachmentLabel: String? = null,
    val isStreaming: Boolean = false,
    val latencyMs: Long? = null,
    val isWelcome: Boolean = false,
    val a2uiSurface: A2uiSurface? = null
)

data class WhiteboardStroke(
    val points: List<Offset>,
    val color: Color,
    val strokeWidth: Float
)

data class TeacherAlert(
    val id: String,
    val studentName: String,
    val faseCode: String,
    val topicName: String,
    val alertType: String, // "answer_extraction" | "cognitive_loop"
    val description: String,
    val timestamp: Long = System.currentTimeMillis(),
    val resolved: Boolean = false
)

data class TopicMisconceptionStat(
    val topicId: String,
    val topicName: String,
    val faseCode: String,
    val struggleCount: Int,
    val totalTurns: Int
)

object KurikulumRepository {
    val fases: List<KurikulumFase> = listOf(
        KurikulumFase(
            id = "fase_a",
            code = "Fase A",
            grades = "Kelas 1 - 2 SD",
            emoji = "🐣",
            title = "Fondasi Aritmatika, Pola & Pengenalan Geometri",
            description = "Pemahaman bilangan cacah sampai 100, penjumlahan & pengurangan sederhana, pola bilangan, dan bangun datar dasar.",
            topics = listOf(
                MathTopic(
                    id = "fase_a_bilangan",
                    name = "Bilangan Cacah & Nilai Tempat",
                    sampleProblem = "Budi mempunyai 14 kelereng. Kakak memberinya 8 kelereng lagi. Berapa total kelereng Budi?",
                    problems = listOf(
                        MathProblem(
                            title = "Nilai Tempat Puluhan dan Satuan",
                            level = "Mudah",
                            category = ProblemCategory.REGULER,
                            question = "Pada bilangan 28, angka 2 menempati nilai tempat apa dan angka 8 menempati nilai tempat apa?",
                            hint = "Ingat angka di depan menunjukkan puluhan, angka di belakang menunjukkan satuan."
                        ),
                        MathProblem(
                            title = "Biji Kerang Permainan Tradisional Congklak",
                            level = "Nusantara",
                            category = ProblemCategory.NUSANTARA,
                            culturalContext = "Congklak (Dakon) adalah permainan tradisional warisan Nusantara dengan 7 pasang lubang kecil dan biji kerang.",
                            question = "Pada permainan congklak, Budi mengisi 5 lubang kecil dengan masing-masing 7 butir biji kerang. Berapa jumlah seluruh biji kerang yang dimasukkan Budi?",
                            hint = "Kamu bisa menghitungnya dengan penjumlahan berulang: 7 + 7 + 7 + 7 + 7."
                        ),
                        MathProblem(
                            title = "AKM: Menghitung Koin Tabungan Celengan Ayam",
                            level = "AKM Numerasi",
                            category = ProblemCategory.AKM,
                            akmStimulus = "Catatan Celengan Koin Doni:\n• Koin Rp1.000: 8 keping\n• Koin Rp500: 6 keping\nHarga buku gambar: Rp10.000.",
                            question = "Berapakah total uang celengan koin Doni sekarang? Apakah cukup untuk membeli buku gambar seharga Rp10.000?",
                            hint = "Hitung nilai koin seribuan (8 × 1.000) dan koin lima ratusan (6 × 500), lalu jumlahkan."
                        )
                    )
                ),
                MathTopic(
                    id = "fase_a_pola",
                    name = "Pola Gambar & Barisan Bilangan Loncat",
                    sampleProblem = "Lanjutkan barisan bilangan loncat berikut: 2, 4, 6, 8, ..., ...",
                    problems = listOf(
                        MathProblem(
                            title = "Bilangan Loncat Dua",
                            level = "Mudah",
                            category = ProblemCategory.REGULER,
                            question = "Lanjutkan dua bilangan berikutnya dari pola ini: 2, 4, 6, 8, ..., ...",
                            hint = "Perhatikan selisih dari setiap angka ke angka berikutnya."
                        ),
                        MathProblem(
                            title = "Pola Langkah Kelinci",
                            level = "HOTS",
                            category = ProblemCategory.REGULER,
                            question = "Kelinci melompat di garis bilangan: dari batu 3 ke batu 6, lalu ke batu 9. Jika melompat 2 kali lagi, di batu nomor berapa ia mendarat?",
                            hint = "Setiap satu lompatan, kelinci bertambah berapa angka?"
                        )
                    )
                )
            )
        ),
        KurikulumFase(
            id = "fase_b",
            code = "Fase B",
            grades = "Kelas 3 - 4 SD",
            emoji = "🎒",
            title = "Perkalian, Pembagian Bersusun & Pecahan Dasar",
            description = "Operasi hitung bilangan cacah sampai 10.000, pecahan senilai, keliling dan luas persegi/persegi panjang.",
            topics = listOf(
                MathTopic(
                    id = "fase_b_pecahan",
                    name = "Pecahan Senilai & Perbandingan Pecahan",
                    sampleProblem = "Ibu memotong kue terang bulan menjadi 8 bagian sama besar. Adi makan 2 potong. Tuliskan pecahannya dan bentuk paling sederhananya!",
                    problems = listOf(
                        MathProblem(
                            title = "Potongan Kue Terang Bulan",
                            level = "Mudah",
                            category = ProblemCategory.REGULER,
                            question = "Ibu memotong kue terang bulan menjadi 8 bagian sama besar. Adi memakan 2 potong. Berapa bagian kue yang dimakan Adi dalam bentuk pecahan paling sederhana?",
                            hint = "Tulis pecahannya dulu sebagai 2/8, lalu bagi pembilang dan penyebut dengan angka yang sama."
                        ),
                        MathProblem(
                            title = "Petak Sawah Terasering Subak Bali",
                            level = "Nusantara",
                            category = ProblemCategory.NUSANTARA,
                            culturalContext = "Subak adalah sistem irigasi sawah tradisional Bali warisan dunia UNESCO yang membagi air secara adil.",
                            question = "Pak Wayan memiliki lahan sawah yang dibagi menjadi 12 petak sama luas. Sebanyak 4 petak ditanami padi beras merah. Tuliskan bagian padi beras merah dalam pecahan paling sederhana!",
                            hint = "Bandingkan jumlah petak beras merah (4) terhadap total petak (12), lalu sederhanakan."
                        )
                    )
                )
            )
        ),
        KurikulumFase(
            id = "fase_c",
            code = "Fase C",
            grades = "Kelas 5 - 6 SD",
            emoji = "📐",
            title = "Pecahan Campuran, Rasio, Skala & Bangun Ruang",
            description = "Operasi pecahan dan desimal, rasio & proporsi, skala peta Nusantara, serta volume kubus dan balok.",
            topics = listOf(
                MathTopic(
                    id = "fase_c_skala",
                    name = "Rasio, Proporsi & Skala Peta Nusantara",
                    sampleProblem = "Jarak dua kota di peta adalah 4 cm. Jika skala peta 1 : 500.000, berapa km jarak sebenarnya?",
                    problems = listOf(
                        MathProblem(
                            title = "Jarak Peta Antar Kota",
                            level = "Sedang",
                            category = ProblemCategory.REGULER,
                            question = "Jarak antara Kota A dan Kota B pada peta adalah 4 cm. Jika skala peta tersebut 1 : 500.000, berapakah jarak sebenarnya dalam satuan kilometer (km)?",
                            hint = "Kalikan jarak peta dengan skala untuk mendapat satuan cm, lalu ubah cm ke km (dibagi 100.000)."
                        ),
                        MathProblem(
                            title = "Miniatur Kapal Layar Pinisi Sulawesi",
                            level = "Nusantara",
                            category = ProblemCategory.NUSANTARA,
                            culturalContext = "Kapal Pinisi dari Sulawesi Selatan terkenal akan ketangguhan arsitektur kayu tradisionalnya.",
                            question = "Seorang pengrajin di Bulukumba membuat miniatur Kapal Pinisi dengan skala 1 : 50. Jika panjang kapal Pinisi asli adalah 35 meter, berapa sentimeter (cm) panjang miniatur kapal tersebut?",
                            hint = "Ubah dulu 35 meter menjadi sentimeter (cm), lalu bagi dengan angka skala 50."
                        )
                    )
                )
            )
        ),
        KurikulumFase(
            id = "fase_d",
            code = "Fase D",
            grades = "Kelas 7 - 9 SMP",
            emoji = "⚡",
            title = "Aljabar, PLSV, Teorema Pythagoras & Statistika",
            description = "Bilangan bulat & rasional, bentuk aljabar, persamaan linear satu/dua variabel, Pythagoras, bangun ruang sisi lengkung, dan peluang.",
            topics = listOf(
                MathTopic(
                    id = "fase_d_plsv",
                    name = "Persamaan Linear Satu Variabel (PLSV)",
                    sampleProblem = "Tentukan nilai x yang memenuhi persamaan 3x - 7 = 14.",
                    problems = listOf(
                        MathProblem(
                            title = "Menyelesaikan Persamaan Linear Dasar",
                            level = "Mudah",
                            category = ProblemCategory.REGULER,
                            question = "Tentukan nilai x yang memenuhi persamaan: 3x - 7 = 14.",
                            hint = "Agar suku 3x sendirian di ruas kiri, bagaimana cara menghilangkan -7?"
                        ),
                        MathProblem(
                            title = "Persamaan dengan Variabel di Kedua Ruas",
                            level = "Sedang",
                            category = ProblemCategory.REGULER,
                            question = "Carilah nilai x dari persamaan: 5x + 3 = 2x + 18.",
                            hint = "Kumpulkan semua suku yang memuat variabel x di ruas kiri dan konstanta di ruas kanan."
                        ),
                        MathProblem(
                            title = "Geometri Simetri Batik Kawung Yogyakarta",
                            level = "Nusantara",
                            category = ProblemCategory.NUSANTARA,
                            culturalContext = "Motif Batik Kawung tersusun atas empat elips simetris yang melambangkan keseimbangan empat penjuru mata angin.",
                            question = "Seorang pembatik merancang kain persegi panjang dengan keliling 96 cm. Panjang kain tersebut adalah (2x + 4) cm dan lebarnya (x + 8) cm. Berapakah nilai x dan ukuran panjang kain sebenarnya?",
                            hint = "Gunakan rumus keliling persegi panjang: K = 2 × (p + l), lalu substitusikan nilai K = 96."
                        ),
                        MathProblem(
                            title = "AKM: Tarif Paket Ekspedisi Antarpulau",
                            level = "AKM Numerasi",
                            category = ProblemCategory.AKM,
                            akmStimulus = "Tarif pengiriman kargo laut Nusantara:\n• Biaya administrasi tetap: Rp15.000 per pengiriman\n• Biaya per kilogram: Rp8.000/kg\nIbu Rina membayar total Rp79.000.",
                            question = "Susunlah persamaan linear untuk situasi di atas, lalu tentukan berapa kilogram (kg) berat paket yang dikirim Ibu Rina!",
                            hint = "Misalkan berat paket = x kg. Maka biaya total adalah 8.000x + 15.000 = 79.000."
                        )
                    )
                ),
                MathTopic(
                    id = "fase_d_pythagoras",
                    name = "Teorema Pythagoras & Segitiga Siku-Siku",
                    sampleProblem = "Sebuah segitiga siku-siku memiliki sisi tegak 6 cm dan 8 cm. Berapakah panjang sisi miringnya?",
                    problems = listOf(
                        MathProblem(
                            title = "Mencari Sisi Miring Segitiga",
                            level = "Mudah",
                            category = ProblemCategory.REGULER,
                            question = "Sebuah segitiga siku-siku memiliki panjang sisi siku-siku 6 cm dan 8 cm. Berapakah panjang sisi miring (hipotenusa) segitiga tersebut?",
                            hint = "Gunakan rumus Pythagoras: c² = a² + b²."
                        ),
                        MathProblem(
                            title = "Kemiringan Atap Bagonjong Rumah Gadang",
                            level = "Nusantara",
                            category = ProblemCategory.NUSANTARA,
                            culturalContext = "Rumah Gadang di Sumatera Barat memiliki atap melengkung runcing (Bagonjong) yang tahan terhadap guncangan gempa.",
                            question = "Seorang tukang kayu mengukur penampang segitiga siku-siku penyangga atap dengan alas 12 meter dan tinggi vertikal 5 meter. Berapakah panjang balok miring penyangga atap tersebut?",
                            hint = "Kuadratkan alas (12²) dan tinggi (5²), jumlahkan, lalu tarik akar kuadratnya."
                        )
                    )
                ),
                MathTopic(
                    id = "fase_d_statistika",
                    name = "Statistika: Mean, Median, Modus & Kuartil",
                    sampleProblem = "Nilai ulangan matematika 5 siswa adalah 70, 85, 80, 90, dan 75. Berapakah rata-rata (mean) dan mediannya?",
                    problems = listOf(
                        MathProblem(
                            title = "Menghitung Rata-Rata & Median Nilai",
                            level = "Mudah",
                            category = ProblemCategory.REGULER,
                            question = "Nilai ulangan matematika 5 siswa adalah: 70, 85, 80, 90, dan 75. Tentukan nilai rata-rata (mean) dan nilai tengah (median) dari data tersebut!",
                            hint = "Untuk median, urutkan dulu kelima nilai dari yang terkecil ke terbesar."
                        )
                    )
                )
            )
        ),
        KurikulumFase(
            id = "fase_e",
            code = "Fase E",
            grades = "Kelas 10 SMA",
            emoji = "🚀",
            title = "Eksponen, Barisan Deret, Fungsi Kuadrat & Trigonometri",
            description = "Sifat bilangan berpangkat (eksponen), barisan aritmatika & geometri, persamaan dan fungsi kuadrat, serta perbandingan trigonometri.",
            topics = listOf(
                MathTopic(
                    id = "fase_e_kuadrat",
                    name = "Persamaan & Fungsi Kuadrat",
                    sampleProblem = "Tentukan akar-akar persamaan kuadrat x² - 5x + 6 = 0.",
                    problems = listOf(
                        MathProblem(
                            title = "Faktorisasi Persamaan Kuadrat",
                            level = "Sedang",
                            category = ProblemCategory.REGULER,
                            question = "Tentukan himpunan penyelesaian (akar-akar) dari persamaan kuadrat: x² - 5x + 6 = 0.",
                            hint = "Cari dua bilangan yang jika dikalikan hasilnya +6 dan jika dijumlahkan hasilnya -5."
                        ),
                        MathProblem(
                            title = "Undakan Stupa Candi Borobudur (Barisan Aritmatika)",
                            level = "Nusantara",
                            category = ProblemCategory.NUSANTARA,
                            culturalContext = "Candi Borobudur memiliki 3 pelataran melingkar (Arupadhatu) tempat stupa berlubang disusun secara konsentris.",
                            question = "Pada tiga teras melingkar Arupadhatu Candi Borobudur, teras teratas memiliki 16 stupa, teras tengah 24 stupa, dan teras terbawah 32 stupa. Tunjukkan bahwa susunan ini membentuk barisan aritmatika dan hitung total seluruh stupa pada ketiga teras tersebut!",
                            hint = "Periksa selisih (beda b) antar teras, lalu jumlahkan ketiga suku atau gunakan rumus S₃."
                        )
                    )
                ),
                MathTopic(
                    id = "fase_e_trigonometri",
                    name = "Perbandingan Trigonometri Segitiga Siku-Siku",
                    sampleProblem = "Seorang pengamat melihat puncak menara dengan sudut elevasi 30° dari jarak 30 meter. Berapa tinggi menara?",
                    problems = listOf(
                        MathProblem(
                            title = "Sudut Elevasi Puncak Menara",
                            level = "Sedang",
                            category = ProblemCategory.REGULER,
                            question = "Seorang siswa mengamati puncak tiang bendera dengan sudut elevasi 45° dari jarak mendatar 12 meter. Jika tinggi mata siswa dari tanah 1,5 meter, berapakah tinggi total tiang bendera?",
                            hint = "Gunakan perbandingan tan(45°) = sisi depan / sisi samping."
                        )
                    )
                )
            )
        ),
        KurikulumFase(
            id = "fase_f",
            code = "Fase F",
            grades = "Kelas 11 - 12 SMA",
            emoji = "🎓",
            title = "Matriks, Limit Fungsi & Kalkulus Diferensial/Integral",
            description = "Operasi dan determinan matriks, limit fungsi aljabar, turunan pertama (aturan rantai & titik stasioner), serta integral dasar.",
            topics = listOf(
                MathTopic(
                    id = "fase_f_turunan",
                    name = "Limit & Turunan Fungsi Aljabar (Diferensial)",
                    sampleProblem = "Tentukan turunan pertama f'(x) dari fungsi f(x) = 3x³ - 6x² + 4x - 9.",
                    problems = listOf(
                        MathProblem(
                            title = "Aturan Pangkat Turunan Pertama",
                            level = "Sedang",
                            category = ProblemCategory.REGULER,
                            question = "Tentukan turunan pertama f'(x) dari fungsi: f(x) = 3x³ - 6x² + 4x - 9, lalu hitung nilai f'(2)!",
                            hint = "Gunakan aturan pangkat d/dx (a·xⁿ) = n·a·xⁿ⁻¹ untuk setiap suku."
                        ),
                        MathProblem(
                            title = "AKM: Optimasi Luas Kolam Bioflok Lele",
                            level = "AKM Numerasi",
                            category = ProblemCategory.AKM,
                            akmStimulus = "Koperasi siswa SMK memiliki pagar kawat sepanjang 40 meter untuk membatasi kolam persegi panjang di tepi tembok lurus (sisi tembok tidak perlu dipagari). Panjang kolam sejajar tembok = x meter, dan dua sisi lebarnya masing-masing y meter.",
                            question = "Nyatakan luas kolam L(x) sebagai fungsi satu variabel x, lalu gunakan turunan L'(x) = 0 untuk menentukan ukuran x dan y agar luas kolam maksimum!",
                            hint = "Dari keliling pagar tiga sisi: x + 2y = 40, nyatakan x = 40 - 2y atau y = 20 - 0,5x, lalu kalikan L = x · y."
                        )
                    )
                )
            )
        )
    )

    fun getFaseById(id: String): KurikulumFase =
        fases.find { it.id == id } ?: fases[3] // Default Fase D
}
