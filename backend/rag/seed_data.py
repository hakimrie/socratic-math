from typing import List, Dict, Any

SEED_CURRICULUM_DATA: List[Dict[str, Any]] = [
    # ========================================================
    # FASE A (Kelas 1 - 2 SD)
    # ========================================================
    {
        "id": "fase_a_bilangan_01",
        "fase_id": "fase_a",
        "topic_id": "fase_a_bilangan",
        "title": "Bilangan Cacah, Nilai Tempat dan Menghitung Maju",
        "concept_explanation": "Bilangan cacah adalah bilangan yang dimulai dari 0, 1, 2, 3, dan seterusnya. Nilai tempat menentukan arti sebuah angka: puluhan dan satuan. Contoh angka 25 memiliki 2 puluhan (20) dan 5 satuan (5).",
        "worked_examples": "Soal: Budi punya 14 kelereng, lalu diberi 8 kelereng lagi oleh Kakak. Berapa total kelereng Budi?\nLangkah: 14 kelereng = 1 puluhan + 4 satuan. Menambahkan 8: 14 + 6 = 20, lalu 20 + 2 = 22 kelereng.",
        "misconceptions": "Siswa sering tertukar antara nilai puluhan dan satuan (misal 14 dianggap 4 puluhan dan 1 satuan). Siswa sering lupa teknik menyimpan saat menjumlahkan lewat 10.",
        "probing_questions": "Berapa banyak puluhan yang ada pada angka tersebut? Jika kita hitung maju mulai dari angka yang lebih besar, angka berapa yang kamu dapatkan?"
    },
    {
        "id": "fase_a_penjumlahan_01",
        "fase_id": "fase_a",
        "topic_id": "fase_a_penjumlahan_pengurangan",
        "title": "Penjumlahan dan Pengurangan Bilangan Cacah",
        "concept_explanation": "Penjumlahan adalah menggabungkan dua kelompok benda menjadi satu kelompok yang lebih banyak. Pengurangan adalah mengambil sebagian benda dari kelompok semula sehingga jumlahnya berkurang.",
        "worked_examples": "Soal: Ada 17 burung di pohon, lalu 5 burung terbang pergi. Berapa sisa burung?\nLangkah: $17 - 5$. Kurangkan satuannya: $7 - 5 = 2$. Puluhannya tetap 1. Maka tersisa 12 burung.",
        "misconceptions": "Siswa bingung kapan harus menjumlahkan dan kapan harus mengurangkan pada soal cerita.",
        "probing_questions": "Apakah benda pada cerita ini menjadi semakin banyak atau semakin sedikit?"
    },
    {
        "id": "fase_a_pola_01",
        "fase_id": "fase_a",
        "topic_id": "fase_a_pola",
        "title": "Pola Gambar dan Barisan Bilangan Loncat",
        "concept_explanation": "Pola adalah susunan benda atau bilangan yang teratur dan berulang. Pada pola bilangan loncat, selisih dari satu angka ke angka berikutnya selalu sama.",
        "worked_examples": "Soal: Lanjutkan pola: 2, 4, 6, 8, ...\nLangkah: Perhatikan selisihnya: $2+2=4$, $4+2=6$, $6+2=8$. Setiap langkah bertambah 2. Maka angka berikutnya adalah $8+2=10$.",
        "misconceptions": "Siswa hanya menebak angka berikutnya tanpa mencari selisih atau aturan berulangnya terlebih dahulu.",
        "probing_questions": "Berapa angka yang ditambahkan untuk melompat dari angka pertama ke angka kedua?"
    },
    {
        "id": "fase_a_bangun_datar_01",
        "fase_id": "fase_a",
        "topic_id": "fase_a_bangun_datar",
        "title": "Mengenal Bangun Datar Sederhana",
        "concept_explanation": "Bangun datar memiliki sisi dan sudut. Segitiga memiliki 3 sisi dan 3 sudut. Segiempat memiliki 4 sisi dan 4 sudut. Lingkaran memiliki 1 sisi lengkung dan tidak memiliki sudut runcing.",
        "worked_examples": "Soal: Roda sepeda berbentuk apa?\nLangkah: Roda tidak memiliki pojok atau sudut tajam, tepinya melengkung sempurna, maka berbentuk lingkaran.",
        "misconceptions": "Siswa mengira bangun segiempat yang posisinya diputar atau miring berubah nama menjadi bukan segiempat.",
        "probing_questions": "Coba hitung, ada berapa garis lurus atau sudut tajam yang dimiliki benda tersebut?"
    },
    {
        "id": "fase_a_pengukuran_01",
        "fase_id": "fase_a",
        "topic_id": "fase_a_pengukuran",
        "title": "Pengukuran Panjang dan Berat Tak Baku",
        "concept_explanation": "Panjang benda dapat dibandingkan secara langsung (lebih panjang atau lebih pendek) atau diukur menggunakan jengkal, langkah, dan depa. Berat dapat dibandingkan dengan timbangan sederhana (lebih berat atau lebih ringan).",
        "worked_examples": "Soal: Meja belajar panjangnya 7 jengkal, kotak pensil 2 jengkal. Manakah yang lebih panjang?\nLangkah: 7 jengkal lebih banyak dari 2 jengkal, maka meja belajar lebih panjang dari kotak pensil.",
        "misconceptions": "Siswa mengira ukuran jengkal setiap orang selalu menghasilkan angka yang sama (padahal jengkal adalah satuan tak baku).",
        "probing_questions": "Angka jengkal manakah yang lebih besar jika kita bandingkan keduanya?"
    },

    # ========================================================
    # FASE B (Kelas 3 - 4 SD)
    # ========================================================
    {
        "id": "fase_b_perkalian_01",
        "fase_id": "fase_b",
        "topic_id": "fase_b_perkalian",
        "title": "Perkalian dan Pembagian Bersusun (Porogapit)",
        "concept_explanation": "Perkalian adalah penjumlahan berulang ($4 \\times 6 = 24$). Pembagian adalah kebalikan dari perkalian. Pada pembagian bersusun (porogapit), angka puluhan dibagi terlebih dahulu, lalu sisanya digabungkan dengan satuan.",
        "worked_examples": "Soal: $72 \\div 6$.\nLangkah: 7 dibagi 6 dapat 1 sisa 1 ($1 \\times 6 = 6$). Turunkan 2 menjadi 12. 12 dibagi 6 dapat 2 ($2 \\times 6 = 12$). Sisa 0. Hasil akhir = 12.",
        "misconceptions": "Siswa sering lupa menurunkan angka berikutnya atau salah meletakkan posisi angka puluhan saat membagi bersusun.",
        "probing_questions": "Jika puluhannya kita bagi terlebih dahulu dengan angka pembagi, berapa angka yang tersisa?"
    },
    {
        "id": "fase_b_pecahan_01",
        "fase_id": "fase_b",
        "topic_id": "fase_b_pecahan",
        "title": "Pecahan Senilai dan Membandingkan Pecahan",
        "concept_explanation": "Pecahan $\\frac{a}{b}$ terdiri dari pembilang $a$ dan penyebut $b$. Pecahan senilai bernilai sama jika pembilang dan penyebut dikalikan atau dibagi bilangan yang sama. Jika penyebutnya sama, cukup bandingkan pembilangnya.",
        "worked_examples": "Soal: Manakah yang lebih besar antara $\\frac{3}{7}$ dan $\\frac{5}{7}$?\nLangkah: Karena kedua pecahan memiliki penyebut yang sama (7), maka kita bandingkan pembilangnya. Karena 5 lebih besar dari 3, maka $\\frac{5}{7} > \\frac{3}{7}$.",
        "misconceptions": "Siswa mengira pecahan dengan penyebut lebih besar selalu bernilai lebih besar (misal mengira $\\frac{1}{8} > \\frac{1}{2}$).",
        "probing_questions": "Jika sebuah kue dipotong menjadi 8 bagian vs 2 bagian, potongan manakah yang lebih besar?"
    },
    {
        "id": "fase_b_keliling_luas_01",
        "fase_id": "fase_b",
        "topic_id": "fase_b_keliling_luas",
        "title": "Keliling dan Luas Persegi dan Persegi Panjang",
        "concept_explanation": "Keliling adalah jumlah panjang seluruh sisi tepi bangun ($K_{\\text{persegi}} = 4s$, $K_{\\text{persegi panjang}} = 2(p+l)$). Luas adalah besar area bidang yang tertutup ($L_{\\text{persegi}} = s \\times s$, $L_{\\text{persegi panjang}} = p \\times l$).",
        "worked_examples": "Soal: Persegi panjang berukuran $p = 12\\text{ m}$ dan $l = 7\\text{ m}$.\nKeliling: $2 \\times (12 + 7) = 2 \\times 19 = 38\\text{ m}$.\nLuas: $12 \\times 7 = 84\\text{ m}^2$.",
        "misconceptions": "Siswa sering tertukar antara konsep keliling (mengitari tepi) dengan luas (menghitung isi seluruh permukaan).",
        "probing_questions": "Apakah yang sedang ditanyakan itu mengitari tepian pagar (keliling) atau menutup lantai dengan karpet (luas)?"
    },
    {
        "id": "fase_b_sudut_01",
        "fase_id": "fase_b",
        "topic_id": "fase_b_sudut_pengukuran",
        "title": "Jenis-Jenis Sudut (Lancip, Siku-Siku, Tumpul)",
        "concept_explanation": "Sudut terbentuk dari dua garis lurus yang berpotongan pada satu titik. Sudut siku-siku bernilai tepat $90^\\circ$. Sudut lancip lebih kecil dari $90^\\circ$. Sudut tumpul lebih besar dari $90^\\circ$ tetapi lebih kecil dari $180^\\circ$.",
        "worked_examples": "Soal: Jam 03.00 tepat membentuk sudut apa?\nLangkah: Jarum pendek di angka 3 dan jarum panjang di angka 12 membentuk sudut tegak lurus sempurna berukuran $90^\\circ$, sehingga dinamakan sudut siku-siku.",
        "misconceptions": "Siswa mengira ukuran sudut bergantung pada panjang garis pembentuknya (padahal hanya bergantung pada besar bukaan sudut).",
        "probing_questions": "Apakah bukaan sudut tersebut lebih sempit atau lebih lebar dibandingkan dengan pojok buku tulismu?"
    },
    {
        "id": "fase_b_data_01",
        "fase_id": "fase_b",
        "topic_id": "fase_b_data_diagram",
        "title": "Penyajian Data Sederhana dan Diagram Batang",
        "concept_explanation": "Data adalah kumpulan informasi hasil pencatatan. Diagram batang menyajikan data dalam bentuk batang-batang tegak atau mendatar, di mana tinggi batang menunjukkan frekuensi atau jumlah data.",
        "worked_examples": "Soal: Berapa selisih siswa peraih nilai 80 (14 anak) dan nilai 70 (5 anak)?\nLangkah: Selisih dihitung dengan pengurangan: $14 - 5 = 9$ siswa.",
        "misconceptions": "Siswa salah membaca sumbu tegak (frekuensi) dan sumbu mendatar (kategori) pada diagram batang.",
        "probing_questions": "Sumbu manakah pada diagram yang menunjukkan jumlah atau banyaknya siswa?"
    },

    # ========================================================
    # FASE C (Kelas 5 - 6 SD)
    # ========================================================
    {
        "id": "fase_c_pecahan_01",
        "fase_id": "fase_c",
        "topic_id": "fase_c_operasi_pecahan",
        "title": "Operasi Campuran Pecahan dan Desimal",
        "concept_explanation": "Untuk menjumlahkan atau mengurangkan pecahan dengan penyebut berbeda, samakan penyebutnya menggunakan KPK: $\\frac{a}{b} + \\frac{c}{d} = \\frac{ad + bc}{bd}$. Pada perkalian pecahan: $\\frac{a}{b} \\times \\frac{c}{d} = \\frac{a \\cdot c}{b \\cdot d}$. Pada pembagian, balik pecahan pembagi lalu kalikan.",
        "worked_examples": "Soal: $\\frac{3}{4} + \\frac{2}{3}$.\nKPK dari 4 dan 3 adalah 12.\n$\\frac{3 \\times 3}{12} + \\frac{2 \\times 4}{12} = \\frac{9 + 8}{12} = \\frac{17}{12} = 1\\frac{5}{12}$.",
        "misconceptions": "Miskonsepsi menjumlahkan pembilang dengan pembilang dan penyebut dengan penyebut: $\\frac{3+2}{4+3} = \\frac{5}{7}$ (salah fatal).",
        "probing_questions": "Apakah kedua pecahan ini sudah memiliki penyebut yang sama? Bagaimana cara mencari angka kelipatan persekutuannya?"
    },
    {
        "id": "fase_c_skala_01",
        "fase_id": "fase_c",
        "topic_id": "fase_c_skala",
        "title": "Skala Peta dan Perbandingan Senilai",
        "concept_explanation": "Skala adalah perbandingan jarak pada peta (JP) dengan jarak sebenarnya (JS): $\\text{Skala} = \\frac{\\text{JP}}{\\text{JS}}$. Satuan selalu disamakan ke sentimeter (cm). Ingat $1\\text{ km} = 100.000\\text{ cm}$.",
        "worked_examples": "Soal: Skala $1 : 250.000$, JP = 4 cm. JS dalam km?\nLangkah: $\\text{JS} = 4 \\times 250.000 = 1.000.000\\text{ cm} = 10\\text{ km}$.",
        "misconceptions": "Siswa sering lupa membagi dengan 100.000 saat mengonversi sentimeter menjadi kilometer.",
        "probing_questions": "Ada berapa sentimeter dalam 1 kilometer sebelum kita menyederhanakan jawabannya?"
    },
    {
        "id": "fase_c_fpb_kpk_01",
        "fase_id": "fase_c",
        "topic_id": "fase_c_fpb_kpk",
        "title": "Faktor dan Kelipatan Persekutuan (FPB dan KPK)",
        "concept_explanation": "FPB (Faktor Persekutuan Terbesar) digunakan untuk membagi sejumlah benda sama rata ke dalam wadah terbanyak. KPK (Kelipatan Persekutuan Terkecil) digunakan untuk mencari waktu pertemuan atau kejadian berulang bersamaan.",
        "worked_examples": "Soal: Lampu A menyala tiap 4 detik, lampu B tiap 6 detik. Kapan menyala bersama?\nKPK dari 4 dan 6: Kelipatan 4 = 4, 8, 12, ... Kelipatan 6 = 6, 12, ... KPK = 12 detik.",
        "misconceptions": "Siswa sering tertukar kapan menggunakan FPB (membagi barang) dan kapan menggunakan KPK (waktu/jadwal berkala).",
        "probing_questions": "Apakah soal cerita ini membicarakan tentang jadwal waktu berulang atau membagi benda ke wadah sama banyak?"
    },
    {
        "id": "fase_c_bangun_ruang_01",
        "fase_id": "fase_c",
        "topic_id": "fase_c_bangun_ruang",
        "title": "Volume dan Luas Permukaan Kubus dan Balok",
        "concept_explanation": "Volume adalah isi kapasitas ruang di dalam bangun: $V_{\\text{kubus}} = s^3$, $V_{\\text{balok}} = p \\times l \\times t$. Luas permukaan balok adalah jumlah luas ke-6 sisinya: $L = 2(pl + pt + lt)$. Ingat $1\\text{ liter} = 1.000\\text{ cm}^3 = 1\\text{ dm}^3$.",
        "worked_examples": "Soal: Balok berukuran $80\\text{ cm} \\times 50\\text{ cm} \\times 60\\text{ cm}$. Kapasitas liter?\n$V = 80 \\times 50 \\times 60 = 240.000\\text{ cm}^3 = 240\\text{ liter}$.",
        "misconceptions": "Siswa sering lupa mengonversi $\\text{cm}^3$ ke liter dengan membagi 1.000.",
        "probing_questions": "Jika volume dalam sentimeter kubik sudah didapat, dibagi berapa untuk mengubahnya menjadi liter?"
    },
    {
        "id": "fase_c_lingkaran_01",
        "fase_id": "fase_c",
        "topic_id": "fase_c_lingkaran",
        "title": "Keliling dan Luas Lingkaran",
        "concept_explanation": "Jari-jari ($r$) adalah setengah dari diameter ($d$). Keliling lingkaran: $K = 2\\pi r$ atau $K = \\pi d$. Luas lingkaran: $L = \\pi r^2$. Nilai $\\pi \\approx \\frac{22}{7}$ (jika $r$ kelipatan 7) atau $3,14$.",
        "worked_examples": "Soal: Jari-jari $r = 7\\text{ cm}$.\nKeliling: $2 \\times \\frac{22}{7} \\times 7 = 44\\text{ cm}$.\nLuas: $\\frac{22}{7} \\times 7 \\times 7 = 154\\text{ cm}^2$.",
        "misconceptions": "Siswa sering mengalikan jari-jari dengan 2 pada rumus luas ($2\\pi r$ alih-alih $\\pi r^2$).",
        "probing_questions": "Apakah pada rumus luas kita mengalikan jari-jari dengan 2 atau mengalikan jari-jari dengan dirinya sendiri (kuadrat)?"
    },
    {
        "id": "fase_c_statistika_01",
        "fase_id": "fase_c",
        "topic_id": "fase_c_statistika",
        "title": "Mean, Median, dan Modus",
        "concept_explanation": "Mean adalah nilai rata-rata (jumlah seluruh data dibagi banyaknya data). Median adalah nilai tengah setelah seluruh data diurutkan dari terkecil ke terbesar. Modus adalah data yang memiliki frekuensi kemunculan tertinggi.",
        "worked_examples": "Soal: Data: 70, 75, 80, 80, 90. Modus = 80 (muncul 2 kali). Median = 80 (angka ke-3 di tengah). Mean = $(70+75+80+80+90) / 5 = 395 / 5 = 79$.",
        "misconceptions": "Siswa sering mencari median langsung dari data tanpa mengurutkannya terlebih dahulu dari angka terkecil.",
        "probing_questions": "Apakah datanya sudah kamu urutkan dari nilai yang paling kecil sebelum menentukan nilai tengahnya?"
    },

    # ========================================================
    # FASE D (Kelas 7 - 9 SMP)
    # ========================================================
    {
        "id": "fase_d_aljabar_01",
        "fase_id": "fase_d",
        "topic_id": "fase_d_aljabar",
        "title": "Operasi Bentuk Aljabar dan Suku Sejenis",
        "concept_explanation": "Suku sejenis memiliki variabel dan pangkat variabel yang sama persis. Penjumlahan dan pengurangan hanya berlaku pada suku sejenis. Perkalian distributif: $a(b + c) = ab + ac$. Perkalian binomial: $(x+a)(x+b) = x^2 + (a+b)x + ab$.",
        "worked_examples": "Soal: $3(2x - 4) + 5x - 7 = 6x - 12 + 5x - 7 = 11x - 19$.",
        "misconceptions": "Siswa sering menjumlahkan suku beda variabel, misal $3x + 5 = 8x$ (salah!), atau salah tanda minus distributif.",
        "probing_questions": "Manakah suku-suku yang memiliki variabel yang sama pada persamaan tersebut?"
    },
    {
        "id": "fase_d_plsv_01",
        "fase_id": "fase_d",
        "topic_id": "fase_d_plsv",
        "title": "Persamaan Linear Satu Variabel (PLSV)",
        "concept_explanation": "PLSV berbentuk $ax + b = c$ ($a \\neq 0$). Prinsip: kedua ruas diperlakukan seimbang. Jika pindah ruas, tanda positif berubah menjadi negatif dan sebaliknya.",
        "worked_examples": "Soal: $4x - 7 = 2x + 9 \\implies 4x - 2x = 9 + 7 \\implies 2x = 16 \\implies x = 8$.",
        "misconceptions": "Siswa sering lupa membalik tanda operasi saat memindahkan suku ke ruas lain.",
        "probing_questions": "Jika suku $+2x$ kita pindahkan ke ruas kiri, operasi apa yang terjadi pada kedua ruas?"
    },
    {
        "id": "fase_d_spldv_01",
        "fase_id": "fase_d",
        "topic_id": "fase_d_spldv",
        "title": "Sistem Persamaan Linear Dua Variabel (SPLDV)",
        "concept_explanation": "SPLDV memiliki dua persamaan dengan variabel $x$ dan $y$. Metode penyelesaian: eliminasi (menyamakan koefisien lalu mengurangkan/menjumlahkan) dan substitusi (mengganti satu variabel ke persamaan lain).",
        "worked_examples": "Persamaan 1: $2x + y = 11$, Persamaan 2: $x - y = 1$. Jumlahkan kedua persamaan: $3x = 12 \\implies x = 4$. Substitusi ke pers. 2: $4 - y = 1 \\implies y = 3$.",
        "misconceptions": "Siswa salah tanda saat mengurangkan dua persamaan pada metode eliminasi (misal $-y - (-y)$).",
        "probing_questions": "Variabel mana yang koefisiennya paling mudah kita samakan agar dapat dieliminasi terlebih dahulu?"
    },
    {
        "id": "fase_d_pythagoras_01",
        "fase_id": "fase_d",
        "topic_id": "fase_d_pythagoras",
        "title": "Teorema Pythagoras dan Tripel Pythagoras",
        "concept_explanation": "Pada segitiga siku-siku dengan sisi siku-siku $a, b$ dan hipotenusa $c$: $a^2 + b^2 = c^2$. Hipotenusa selalu berada di hadapan sudut $90^\\circ$. Tripel Pythagoras umum: $(3,4,5), (5,12,13), (7,24,25), (8,15,17)$.",
        "worked_examples": "Soal: Sisi siku-siku 6 dan 8. $c^2 = 6^2 + 8^2 = 36 + 64 = 100 \\implies c = \\sqrt{100} = 10$.",
        "misconceptions": "Siswa menjumlahkan sisi secara langsung tanpa dikuadratkan terlebih dahulu: $c = 6 + 8 = 14$ (salah!).",
        "probing_questions": "Apakah sisi yang dicari merupakan sisi miring atau sisi tegak? Jika sisi miring, apakah kedua kuadrat sisi dijumlahkan?"
    },
    {
        "id": "fase_d_aritmatika_01",
        "fase_id": "fase_d",
        "topic_id": "fase_d_aritmatika_sosial",
        "title": "Aritmatika Sosial: Untung, Rugi, Diskon dan Pajak",
        "concept_explanation": "Untung = Harga Jual - Harga Beli. Persentase untung: $\\frac{\\text{Untung}}{\\text{Harga Beli}} \\times 100\\%$. Diskon = Harga Awal $\\times$ Persen Diskon. Bunga tunggal bank: $B = M \\times i \\times \\frac{t}{12}$.",
        "worked_examples": "Soal: Diskon 25% dari Rp200.000.\nPotongan = $0,25 \\times 200.000 = 50.000$. Harga bayar = $200.000 - 50.000 = 150.000$.",
        "misconceptions": "Siswa menghitung persentase untung dari harga jual (seharusnya selalu dari harga beli/modal).",
        "probing_questions": "Untuk menghitung persentase keuntungan, nilai keuntungan harus dibandingkan terhadap modal awal atau harga jual?"
    },
    {
        "id": "fase_d_peluang_01",
        "fase_id": "fase_d",
        "topic_id": "fase_d_peluang",
        "title": "Peluang Teoretik dan Ruang Sampel",
        "concept_explanation": "Peluang suatu kejadian $A$ didefinisikan sebagai $P(A) = \\frac{n(A)}{n(S)}$, di mana $n(A)$ adalah banyaknya kejadian yang diharapkan dan $n(S)$ adalah total seluruh titik sampel. Nilai peluang selalu $0 \\le P(A) \\le 1$.",
        "worked_examples": "Soal: Peluang dadu angka prima. Ruang sampel $S = \\{1,2,3,4,5,6\\}$ ($n(S) = 6$). Prima $A = \\{2,3,5\\}$ ($n(A) = 3$). Maka $P(A) = \\frac{3}{6} = \\frac{1}{2}$.",
        "misconceptions": "Siswa mengira angka 1 adalah bilangan prima (padahal bilangan prima terkecil adalah 2).",
        "probing_questions": "Berapakah total seluruh kemungkinan mata dadu yang bisa muncul saat dadu dilempar?"
    },

    # ========================================================
    # FASE E (Kelas 10 SMA)
    # ========================================================
    {
        "id": "fase_e_persamaan_kuadrat_01",
        "fase_id": "fase_e",
        "topic_id": "fase_e_persamaan_kuadrat",
        "title": "Persamaan Kuadrat dan Pemfaktoran",
        "concept_explanation": "Bentuk umum: $ax^2 + bx + c = 0$. Pemfaktoran: cari $p, q$ sehingga $p \\cdot q = ac$ dan $p + q = b$. Rumus abc: $x_{1,2} = \\frac{-b \\pm \\sqrt{b^2 - 4ac}}{2a}$. Diskriminan: $D = b^2 - 4ac$ ($D > 0$ dua akar real beda, $D = 0$ akar kembar, $D < 0$ akar imajiner).",
        "worked_examples": "Soal: $x^2 - 5x + 6 = 0 \\implies (x - 2)(x - 3) = 0 \\implies x_1 = 2$ atau $x_2 = 3$.",
        "misconceptions": "Siswa berhenti di $(x - 2)(x - 3)$ dan menganggap akarnya $-2$ dan $-3$ (lupa bahwa $x - 2 = 0 \\implies x = 2$).",
        "probing_questions": "Dua angka berapakah yang jika dikali menghasilkan $+6$ dan jika dijumlah menghasilkan $-5$?"
    },
    {
        "id": "fase_e_eksponen_01",
        "fase_id": "fase_e",
        "topic_id": "fase_e_eksponen",
        "title": "Sifat-Sifat Eksponen dan Bentuk Akar",
        "concept_explanation": "Sifat eksponen: $a^m \\cdot a^n = a^{m+n}$, $a^m / a^n = a^{m-n}$, $(a^m)^n = a^{mn}$, $a^{-n} = 1/a^n$. Merasionalkan bentuk sekawan: $\\frac{c}{\\sqrt{a} - \\sqrt{b}} \\times \\frac{\\sqrt{a} + \\sqrt{b}}{\\sqrt{a} + \\sqrt{b}} = \\frac{c(\\sqrt{a} + \\sqrt{b})}{a - b}$.",
        "worked_examples": "Soal: $\\frac{(a^3 b^{-2})^2}{a^{-1} b^4} = \\frac{a^6 b^{-4}}{a^{-1} b^4} = a^{6 - (-1)} b^{-4 - 4} = a^7 b^{-8} = \\frac{a^7}{b^8}$.",
        "misconceptions": "Siswa sering salah menghitung pangkat bertingkat $(a^3)^2$ menjadi $a^{3+2} = a^5$ (padahal dikalikan: $a^6$).",
        "probing_questions": "Ketika bilangan berpangkat dipangkatkan lagi di luar kurung, apakah pangkatnya dijumlahkan atau dikalikan?"
    },
    {
        "id": "fase_e_trigonometri_01",
        "fase_id": "fase_e",
        "topic_id": "fase_e_trigonometri",
        "title": "Perbandingan Trigonometri Segitiga Siku-Siku",
        "concept_explanation": "Pada segitiga siku-siku dengan sudut $\\theta$: $\\sin \\theta = \\frac{\\text{depan}}{\\text{miring}}$, $\\cos \\theta = \\frac{\\text{samping}}{\\text{miring}}$, $\\tan \\theta = \\frac{\\text{depan}}{\\text{samping}}$. Sudut istimewa: $\\sin 30^\\circ = \\frac{1}{2}, \\sin 45^\\circ = \\frac{1}{2}\\sqrt{2}, \\sin 60^\\circ = \\frac{1}{2}\\sqrt{3}$.",
        "worked_examples": "Soal: $\\sin A = \\frac{3}{5}$. Depan = 3, Miring = 5. Samping = $\\sqrt{5^2 - 3^2} = 4$. Maka $\\cos A = \\frac{4}{5}$, $\\tan A = \\frac{3}{4}$.",
        "misconceptions": "Siswa sering tertukar sisi depan dan samping jika sudut yang ditinjau berpindah posisi.",
        "probing_questions": "Sisi manakah yang posisinya tepat berada di depan sudut yang sedang kita amati?"
    },
    {
        "id": "fase_e_fungsi_kuadrat_01",
        "fase_id": "fase_e",
        "topic_id": "fase_e_fungsi_kuadrat",
        "title": "Fungsi Kuadrat, Titik Puncak dan Parabola",
        "concept_explanation": "Bentuk umum fungsi kuadrat: $f(x) = ax^2 + bx + c$. Parabola terbuka ke atas jika $a > 0$, terbuka ke bawah jika $a < 0$. Sumbu simetri: $x_p = -\\frac{b}{2a}$. Nilai optimum: $y_p = -\\frac{D}{4a} = f(x_p)$. Titik puncak: $(x_p, y_p)$.",
        "worked_examples": "Soal: $f(x) = x^2 - 4x - 5$. $a=1, b=-4$. Sumbu simetri $x_p = -\\frac{-4}{2(1)} = 2$. $y_p = 2^2 - 4(2) - 5 = 4 - 8 - 5 = -9$. Puncak di $(2, -9)$.",
        "misconceptions": "Siswa lupa tanda negatif pada rumus sumbu simetri $-\\frac{b}{2a}$, terutama jika $b$ bernilai negatif.",
        "probing_questions": "Jika nilai $b = -4$, berapakah hasil dari $-b$ saat dimasukkan ke rumus sumbu simetri?"
    },
    {
        "id": "fase_e_barisan_deret_01",
        "fase_id": "fase_e",
        "topic_id": "fase_e_barisan_deret",
        "title": "Barisan dan Deret Aritmatika serta Geometri",
        "concept_explanation": "Barisan aritmatika memiliki beda tetap $b$: $U_n = a + (n-1)b$. Jumlah deret: $S_n = \\frac{n}{2}(2a + (n-1)b)$. Barisan geometri memiliki rasio tetap $r$: $U_n = a \\cdot r^{n-1}$. Jumlah deret geometri: $S_n = \\frac{a(r^n - 1)}{r - 1}$.",
        "worked_examples": "Soal: $U_3 = 11, U_8 = 26$. $U_8 - U_3 = 5b = 15 \\implies b = 3$. $a + 2(3) = 11 \\implies a = 5$. $U_{20} = 5 + 19(3) = 62$.",
        "misconceptions": "Siswa menggunakan pangkat $n$ pada barisan geometri alih-alih $(n-1)$ untuk mencari suku ke-$n$.",
        "probing_questions": "Berapa banyak pertambahan beda ($b$) dari suku ke-3 menuju suku ke-8?"
    },

    # ========================================================
    # FASE F (Kelas 11 - 12 SMA)
    # ========================================================
    {
        "id": "fase_f_limit_01",
        "fase_id": "fase_f",
        "topic_id": "fase_f_limit",
        "title": "Limit Fungsi Aljabar dan Bentuk Tak Tentu 0/0",
        "concept_explanation": "Limit menggambarkan nilai pendekatan fungsi saat $x \\to c$. Jika substitusi langsung menghasilkan $\\frac{0}{0}$, lakukan pemfaktoran atau kalikan bentuk sekawan. Untuk $x \\to \\infty$, amati pangkat tertinggi pembilang dan penyebut.",
        "worked_examples": "Soal: $\\lim_{x \\to 3} \\frac{x^2 - 9}{x - 3} = \\lim_{x \\to 3} \\frac{(x - 3)(x + 3)}{x - 3} = \\lim_{x \\to 3} (x + 3) = 3 + 3 = 6$.",
        "misconceptions": "Siswa mengira jika hasil substitusi $\\frac{0}{0}$ maka limitnya bernilai 0 atau tidak ada sama sekali.",
        "probing_questions": "Jika pembilang $x^2 - 9$ difaktorkan sebagai selisih kuadrat, faktor mana yang dapat disederhanakan dengan penyebut?"
    },
    {
        "id": "fase_f_turunan_01",
        "fase_id": "fase_f",
        "topic_id": "fase_f_turunan",
        "title": "Turunan Fungsi Aljabar dan Aturan Rantai",
        "concept_explanation": "Aturan turunan aljabar: $f(x) = ax^n \\implies f'(x) = anx^{n-1}$. Aturan rantai: $y = [u(x)]^n \\implies y' = n[u(x)]^{n-1} \\cdot u'(x)$. Turunan pertama $f'(x) = 0$ menentukan titik stasioner (maksimum/minimum).",
        "worked_examples": "Soal: $f(x) = (3x^2 - 5)^4$. $u = 3x^2 - 5, u' = 6x$. $f'(x) = 4(3x^2 - 5)^3 \\cdot (6x) = 24x(3x^2 - 5)^3$.",
        "misconceptions": "Siswa sering lupa mengalikan dengan turunan fungsi bagian dalam ($u'(x)$) saat menggunakan aturan rantai.",
        "probing_questions": "Setelah menurunkan pangkat luar, jangan lupa: berapakah turunan dari fungsi yang ada di dalam kurung?"
    },
    {
        "id": "fase_f_integral_01",
        "fase_id": "fase_f",
        "topic_id": "fase_f_integral",
        "title": "Integral Tak Tentu dan Integral Tentu Aljabar",
        "concept_explanation": "Integral adalah antiturunan: $\\int ax^n \\, dx = \\frac{a}{n+1} x^{n+1} + C$ ($n \\neq -1$). Integral tentu dengan batas: $\\int_{a}^{b} f(x) \\, dx = F(b) - F(a)$. Digunakan untuk menghitung luas daerah di bawah kurva.",
        "worked_examples": "Soal: $\\int_{1}^{3} (3x^2 - 2x + 1) \\, dx = [x^3 - x^2 + x]_{1}^{3} = (27 - 9 + 3) - (1 - 1 + 1) = 21 - 1 = 20$.",
        "misconceptions": "Siswa sering lupa membagi koefisien dengan $(n+1)$ atau lupa konstanta $+C$ pada integral tak tentu.",
        "probing_questions": "Pada aturan integral, pangkat $x$ bertambah 1 menjadi berapa, dan angka pembaginya berapa?"
    },
    {
        "id": "fase_f_matriks_01",
        "fase_id": "fase_f",
        "topic_id": "fase_f_matriks",
        "title": "Matriks: Determinan dan Invers Matriks 2x2",
        "concept_explanation": "Untuk matriks $A = \\begin{pmatrix} a & b \\\\ c & d \\end{pmatrix}$: Determinan $\\det(A) = ad - bc$. Invers: $A^{-1} = \\frac{1}{ad - bc} \\begin{pmatrix} d & -b \\\\ -c & a \\end{pmatrix}$. Jika $\\det(A) = 0$, matriks disebut singular dan tidak memiliki invers.",
        "worked_examples": "Soal: $A = \\begin{pmatrix} 4 & 2 \\\\ 3 & 2 \\end{pmatrix}$. $\\det(A) = (4)(2) - (2)(3) = 8 - 6 = 2$. $A^{-1} = \\frac{1}{2} \\begin{pmatrix} 2 & -2 \\\\ -3 & 4 \\end{pmatrix} = \\begin{pmatrix} 1 & -1 \\\\ -1.5 & 2 \\end{pmatrix}$.",
        "misconceptions": "Siswa sering lupa menukar posisi diagonal utama ($a$ dan $d$) atau lupa memberi tanda negatif pada diagonal sekunder ($b$ dan $c$).",
        "probing_questions": "Berapa hasil kali diagonal utama dikurangi hasil kali diagonal sekunder untuk menentukan determinannya?"
    },
    {
        "id": "fase_f_kaidah_pencacahan_01",
        "fase_id": "fase_f",
        "topic_id": "fase_f_kaidah_pencacahan",
        "title": "Kaidah Pencacahan: Permutasi dan Kombinasi",
        "concept_explanation": "Permutasi memperhatikan urutan (posisi/jabatan): $P(n, r) = \\frac{n!}{(n-r)!}$. Kombinasi TIDAK memperhatikan urutan (pemilihan tim/kelompok): $C(n, r) = \\frac{n!}{r!(n-r)!}$.",
        "worked_examples": "Soal: Memilih 3 pengurus dari 8 orang: $P(8, 3) = \\frac{8!}{5!} = 8 \\times 7 \\times 6 = 336$ cara.",
        "misconceptions": "Siswa bingung membedakan kapan urutan diperhitungkan (permutasi) dan kapan urutan tidak berpengaruh (kombinasi).",
        "probing_questions": "Apakah posisi dalam pemilihan tersebut memiliki peran/jabatan yang berbeda atau hanya sekadar memilih anggota kelompok biasa?"
    }
]
