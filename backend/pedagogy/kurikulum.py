from typing import Dict, List, Any

KURIKULUM_MERDEKA_FASES: Dict[str, Dict[str, Any]] = {   'fase_a': {   'code': 'Fase A',
                  'grades': 'Kelas 1 - 2 SD',
                  'title': 'Fondasi Aritmatika, Pola & Pengenalan Geometri',
                  'description': 'Pemahaman bilangan cacah sampai 100, penjumlahan & pengurangan sederhana, pola '
                                 'gambar/bilangan, pengukuran tak baku, dan bangun datar dasar.',
                  'topics': [   {   'id': 'fase_a_bilangan',
                                    'name': 'Bilangan Cacah & Nilai Tempat (Satuan & Puluhan)',
                                    'sample_problem': 'Budi mempunyai 14 kelereng. Kakak memberinya 8 kelereng lagi. '
                                                      'Berapa total kelereng Budi?',
                                    'problems': [   {   'level': 'Mudah',
                                                        'title': 'Nilai Tempat Puluhan dan Satuan',
                                                        'question': 'Pada bilangan 28, angka 2 menempati nilai tempat '
                                                                    'apa dan angka 8 menempati nilai tempat apa?',
                                                        'hint': 'Ingat angka di depan menunjukkan puluhan, angka di '
                                                                'belakang menunjukkan satuan.',
                                                        'category': 'reguler'},
                                                    {   'level': 'Sedang',
                                                        'title': 'Menghitung Kelereng (Menyimpan)',
                                                        'question': 'Budi mempunyai 14 kelereng. Kakak memberinya 8 '
                                                                    'kelereng lagi. Berapa total kelereng Budi '
                                                                    'sekarang?',
                                                        'hint': 'Coba hitung maju dari 14 sebanyak 8 langkah, atau '
                                                                'pisahkan 8 menjadi 6 dan 2.',
                                                        'category': 'reguler'},
                                                    {   'level': 'HOTS',
                                                        'title': 'Membandingkan Jumlah Koleksi Benda',
                                                        'question': 'Siti memiliki 3 kantong permen. Setiap kantong '
                                                                    'berisi 10 permen, dan ada 4 permen lepas. Dayu '
                                                                    'memiliki 32 permen. Siapakah yang memiliki permen '
                                                                    'lebih banyak?',
                                                        'hint': 'Hitung dulu total permen Siti: 3 puluhan ditambah 4 '
                                                                'satuan.',
                                                        'category': 'reguler'},
                                                    {   'category': 'nusantara',
                                                        'level': 'Nusantara',
                                                        'title': '🏛️ Biji Kerang Permainan Tradisional Congklak',
                                                        'cultural_context': 'Congklak (Dakon) adalah permainan '
                                                                            'tradisional warisan leluhur Nusantara '
                                                                            'yang melatih kejujuran dan kecerdasan '
                                                                            'berhitung. Menggunakan papan kayu berukir '
                                                                            'dengan 7 pasang lubang kecil dan biji '
                                                                            'kerang sawo.',
                                                        'question': 'Pada permainan congklak, Budi mengisi 5 lubang '
                                                                    'kecil dengan masing-masing 7 butir biji kerang. '
                                                                    'Berapa jumlah seluruh biji kerang yang telah '
                                                                    'dimasukkan Budi ke dalam 5 lubang tersebut?',
                                                        'hint': 'Kamu bisa menghitungnya dengan penjumlahan berulang: '
                                                                '$7 + 7 + 7 + 7 + 7$ atau perkalian $5 \\times 7$.'},
                                                    {   'category': 'akm',
                                                        'level': 'AKM Numerasi',
                                                        'title': '📊 AKM: Menghitung Koin Tabungan Celengan Ayam',
                                                        'akm_stimulus': 'Catatan Celengan Koin Doni di Rumah:\n'
                                                                        '- Uang koin seribuan: 8 keping\n'
                                                                        '- Uang koin lima ratusan: 6 keping\n'
                                                                        'Doni ingin membeli buku gambar seharga '
                                                                        'Rp10.000.',
                                                        'question': 'Berapakah total uang celengan koin Doni sekarang? '
                                                                    'Apakah uang celengan Doni sudah cukup untuk '
                                                                    'membeli buku gambar seharga Rp10.000?',
                                                        'hint': 'Hitung nilai koin seribuan ($8 \\times 1.000$), koin '
                                                                'lima ratusan ($6 \\times 500 = 3.000$), lalu '
                                                                'jumlahkan dan bandingkan dengan Rp10.000.'}]},
                                {   'id': 'fase_a_penjumlahan_pengurangan',
                                    'name': 'Operasi Penjumlahan & Pengurangan (1 - 50)',
                                    'sample_problem': 'Ada 17 burung di atas ranting pohon. Tiba-tiba 5 burung terbang '
                                                      'pergi. Berapa burung yang tersisa?',
                                    'problems': [   {   'level': 'Mudah',
                                                        'title': 'Burung di Ranting',
                                                        'question': 'Ada 17 burung di atas ranting pohon. Tiba-tiba 5 '
                                                                    'burung terbang pergi. Berapa sisa burung di '
                                                                    'pohon?',
                                                        'hint': 'Apakah jumlah burung bertambah atau berkurang?',
                                                        'category': 'reguler'},
                                                    {   'level': 'Sedang',
                                                        'title': 'Kue Ibu di Dapur',
                                                        'question': 'Ibu membuat 25 kue bolu. Ayah memakan 4 kue dan '
                                                                    'adik memakan 3 kue. Berapa sisa kue bolu ibu '
                                                                    'sekarang?',
                                                        'hint': 'Hitung dulu berapa total kue yang sudah dimakan, lalu '
                                                                'kurangkan dari 25.',
                                                        'category': 'reguler'},
                                                    {   'level': 'HOTS',
                                                        'title': 'Mencari Angka Misteri',
                                                        'question': 'Sebuah kotak memiliki beberapa bola di dalamnya. '
                                                                    'Setelah dimasukkan 9 bola lagi, total bola '
                                                                    'menjadi 24. Berapa bola yang ada di dalam kotak '
                                                                    'mula-mula?',
                                                        'hint': 'Jika sebuah angka ditambah 9 hasilnya 24, bagaimana '
                                                                'cara mencari angka semula?',
                                                        'category': 'reguler'},
                                                    {   'category': 'nusantara',
                                                        'level': 'Nusantara',
                                                        'title': '🏛️ Memetik Buah Manggis Kebun Nusantara',
                                                        'cultural_context': "Buah manggis dijuluki 'Ratu Buah Tropis' "
                                                                            'dan banyak dibudidayakan di perkebunan '
                                                                            'rakyat Jawa Barat dan Sumatera. Bentuk '
                                                                            'kelopak bawahnya unik karena jumlah '
                                                                            'kelopak selalu sama dengan jumlah juring '
                                                                            'buah di dalamnya.',
                                                        'question': 'Nenek memetik 15 buah manggis dari pohon di '
                                                                    'pekarangan rumah. Nenek memberikan 6 buah manggis '
                                                                    'kepada tetangga sebagai buah tangan. Berapa buah '
                                                                    'manggis yang tersisa di keranjang nenek sekarang?',
                                                        'hint': 'Apakah buah manggis di keranjang bertambah atau '
                                                                'berkurang? Hitung $15 - 6$.'},
                                                    {   'category': 'akm',
                                                        'level': 'AKM Numerasi',
                                                        'title': '📊 AKM: Catatan Peminjaman Buku Perpustakaan',
                                                        'akm_stimulus': 'Data Peminjaman Buku Cerita di Pojok Baca '
                                                                        'Sekolah:\n'
                                                                        '- Hari Senin: 12 buku\n'
                                                                        '- Hari Selasa: 9 buku\n'
                                                                        '- Hari Rabu: 14 buku\n'
                                                                        'Perpustakaan menyediakan 50 buku cerita anak.',
                                                        'question': 'Berapa total buku yang dipinjam dari hari Senin '
                                                                    'hingga Rabu? Berapa buku yang masih tersisa di '
                                                                    'rak perpustakaan?',
                                                        'hint': 'Jumlahkan buku yang dipinjam ($12 + 9 + 14$), lalu '
                                                                'kurangkan hasilnya dari total 50 buku.'}]},
                                {   'id': 'fase_a_pola',
                                    'name': 'Pola Gambar & Barisan Bilangan Loncat',
                                    'sample_problem': 'Lanjutkan barisan bilangan loncat berikut: 2, 4, 6, 8, ..., ...',
                                    'problems': [   {   'level': 'Mudah',
                                                        'title': 'Bilangan Loncat Dua',
                                                        'question': 'Lanjutkan dua bilangan berikutnya dari pola ini: '
                                                                    '2, 4, 6, 8, ..., ...',
                                                        'hint': 'Perhatikan selisih dari setiap angka ke angka '
                                                                'berikutnya.',
                                                        'category': 'reguler'},
                                                    {   'level': 'Sedang',
                                                        'title': 'Pola Gambar Bentuk',
                                                        'question': 'Amati pola berikut: Segitiga, Lingkaran, '
                                                                    'Segiempat, Segitiga, Lingkaran, Segiempat, '
                                                                    'Segitiga, ... Bentuk apakah yang muncul '
                                                                    'berikutnya?',
                                                        'hint': 'Kelompok bentuk apa saja yang berulang terus-menerus?',
                                                        'category': 'reguler'},
                                                    {   'level': 'HOTS',
                                                        'title': 'Pola Langkah Kelinci',
                                                        'question': 'Kelinci melompat di garis bilangan: dari batu 3 '
                                                                    'ke batu 6, lalu ke batu 9. Jika kelinci melompat '
                                                                    '2 kali lagi, di batu nomor berapakah kelinci akan '
                                                                    'mendarat?',
                                                        'hint': 'Setiap satu lompatan, kelinci bertambah berapa angka?',
                                                        'category': 'reguler'},
                                                    {   'category': 'nusantara',
                                                        'level': 'Nusantara',
                                                        'title': '🏛️ Pola Ukiran Toraja Paqtedong',
                                                        'cultural_context': 'Suku Toraja di Sulawesi Selatan menghias '
                                                                            'lumbung padi (Alang) dengan ukiran kayu '
                                                                            'bermakna filosofis tinggi. Salah satunya '
                                                                            'motif Paqtedong (kepala kerbau) yang '
                                                                            'melambangkan kemakmuran dan kerja keras.',
                                                        'question': 'Pada ukiran dinding lumbung Toraja, terdapat pola '
                                                                    'deretan kepala kerbau: 1 kerbau hitam, 2 kerbau '
                                                                    'belang, 1 kerbau hitam, 2 kerbau belang... Jika '
                                                                    'dipahat 10 motif berurutan, ada berapa total '
                                                                    'kerbau belang?',
                                                        'hint': 'Coba kelompokkan polanya setiap 3 gambar (1 hitam + 2 '
                                                                'belang). Tuliskan urutan gambarnya sampai 10!'},
                                                    {   'category': 'akm',
                                                        'level': 'AKM Numerasi',
                                                        'title': '📊 AKM: Kebiasaan Minum Air Putih di Kelas 1',
                                                        'akm_stimulus': 'Tabel Catatan Gelas Air yang Diminum Siswa '
                                                                        'Setiap Hari di Sekolah:\n'
                                                                        '- Pukul 08.00: 1 gelas\n'
                                                                        '- Pukul 10.00 (Istirahat): 2 gelas\n'
                                                                        '- Pukul 12.00 (Makan Siang): 1 gelas',
                                                        'question': 'Berapa gelas air yang diminum siswa dari jam '
                                                                    '08.00 sampai selesai makan siang? Jika anjuran '
                                                                    'sehat dokter adalah 6 gelas sehari, berapa gelas '
                                                                    'lagi yang perlu diminum di rumah?',
                                                        'hint': 'Jumlahkan dulu air yang diminum di sekolah ($1 + 2 + '
                                                                '1$), lalu cari selisihnya dengan 6 gelas.'}]},
                                {   'id': 'fase_a_bangun_datar',
                                    'name': 'Bentuk Bangun Datar & Sifat Sederhana',
                                    'sample_problem': 'Benda apakah di ruang kelasmu yang memiliki 4 sisi sama '
                                                      'panjang?',
                                    'problems': [   {   'level': 'Mudah',
                                                        'title': 'Mengenal Sisi dan Sudut',
                                                        'question': 'Berapakah jumlah sisi dan jumlah sudut yang '
                                                                    'dimiliki oleh bangun datar segitiga?',
                                                        'hint': 'Cobalah menggambar segitiga dan hitung garis serta '
                                                                'pojoknya.',
                                                        'category': 'reguler'},
                                                    {   'level': 'Sedang',
                                                        'title': 'Membedakan Persegi dan Persegi Panjang',
                                                        'question': 'Ubin lantai berbentuk persegi, sedangkan pintu '
                                                                    'kelas berbentuk persegi panjang. Apa perbedaan '
                                                                    'ukuran sisi di antara keduanya?',
                                                        'hint': 'Apakah semua sisi pada pintu sama panjang seperti '
                                                                'ubin?',
                                                        'category': 'reguler'},
                                                    {   'level': 'HOTS',
                                                        'title': 'Mengelompokkan Benda di Sekitar',
                                                        'question': 'Roda sepeda dan uang koin tidak memiliki sudut '
                                                                    'tajam sama sekali. Mengapa bangun datar tersebut '
                                                                    'dinamakan lingkaran?',
                                                        'hint': 'Apakah tepian lingkaran terbuat dari garis lurus atau '
                                                                'garis lengkung?',
                                                        'category': 'reguler'},
                                                    {   'category': 'nusantara',
                                                        'level': 'Nusantara',
                                                        'title': '🏛️ Anyaman Ketupat & Besek Bambu Tradisional',
                                                        'cultural_context': 'Anyaman besek bambu dan ketupat merupakan '
                                                                            'kerajinan tradisional Nusantara yang '
                                                                            'memanfaatkan bentuk geometri bangun datar '
                                                                            'segiempat dan belah ketupat untuk '
                                                                            'membentuk wadah makanan yang kokoh dan '
                                                                            'ramah lingkungan.',
                                                        'question': 'Siti membantu nenek menganyam bungkus ketupat. '
                                                                    'Permukaan depan ketupat memiliki 4 sisi yang sama '
                                                                    'panjang dan pojok-pojoknya miring menyerupai '
                                                                    'belah ketupat. Sebutkan berapa banyak sisi dan '
                                                                    'titik sudut pada permukaan depan ketupat '
                                                                    'tersebut!',
                                                        'hint': 'Hitung jumlah garis pinggir yang membatasi permukaan '
                                                                'ketupat dan pojok-pojoknya.'},
                                                    {   'category': 'akm',
                                                        'level': 'AKM Numerasi',
                                                        'title': '📊 AKM: Rambu Zona Selamat Sekolah (ZSS)',
                                                        'akm_stimulus': 'Bentuk Rambu Lalu Lintas di Depan Gerbang '
                                                                        'Sekolah:\n'
                                                                        '1. Rambu Batas Kecepatan: Berbentuk '
                                                                        'Lingkaran\n'
                                                                        '2. Rambu Hati-Hati Anak Menyeberang: '
                                                                        'Berbentuk Segitiga\n'
                                                                        '3. Rambu Petunjuk Lokasi Sekolah: Berbentuk '
                                                                        'Persegi Panjang',
                                                        'question': 'Berapakah jumlah sudut yang dimiliki oleh rambu '
                                                                    'penyeberangan anak? Rambu manakah yang tidak '
                                                                    'memiliki titik sudut sama sekali?',
                                                        'hint': 'Perhatikan bentuk rambu segitiga dan lingkaran. '
                                                                'Segitiga memiliki 3 sudut, sedangkan lingkaran '
                                                                'memiliki sisi lengkung tanpa sudut.'}]},
                                {   'id': 'fase_a_pengukuran',
                                    'name': 'Pengukuran Panjang & Berat (Satuan Sederhana)',
                                    'sample_problem': 'Panjang meja belajar diukur dengan jengkal tangan. Jika panjang '
                                                      'meja adalah 6 jengkal dan panjang buku 2 jengkal, berapa '
                                                      'jengkal selisihnya?',
                                    'problems': [   {   'level': 'Mudah',
                                                        'title': 'Membandingkan Berat',
                                                        'question': 'Manakah yang lebih berat: sebuah semangka utuh '
                                                                    'atau sebuah apel? Bagaimana kamu mengetahuinya?',
                                                        'hint': 'Bayangkan jika kamu mengangkat masing-masing buah '
                                                                'dengan tanganmu.',
                                                        'category': 'reguler'},
                                                    {   'level': 'Sedang',
                                                        'title': 'Mengukur dengan Jengkal',
                                                        'question': 'Panjang meja belajar adalah 7 jengkal tanganmu. '
                                                                    'Panjang kotak pensil adalah 2 jengkal tanganmu. '
                                                                    'Berapa jengkal meja belajar lebih panjang dari '
                                                                    'kotak pensil?',
                                                        'hint': 'Lakukan operasi pengurangan antara panjang meja dan '
                                                                'kotak pensil.',
                                                        'category': 'reguler'},
                                                    {   'level': 'HOTS',
                                                        'title': 'Membaca Jam Dinding Sederhana',
                                                        'question': 'Jarum pendek menunjuk angka 3 dan jarum panjang '
                                                                    'menunjuk angka 12. Pukul berapakah saat itu? Jika '
                                                                    '2 jam lagi ibu mengajak ke pasar, pukul berapa '
                                                                    'mereka berangkat?',
                                                        'hint': 'Jarum pendek menunjukkan jam. Tambahkan 2 jam ke '
                                                                'depan.',
                                                        'category': 'reguler'},
                                                    {   'category': 'nusantara',
                                                        'level': 'Nusantara',
                                                        'title': '🏛️ Jengkal Tangan Pengukur Kain Tenun Songket',
                                                        'cultural_context': 'Sebelum meteran modern dikenal luas, para '
                                                                            'penenun kain Songket Palembang '
                                                                            'menggunakan satuan tak baku seperti '
                                                                            'jengkal tangan (rentangan ujung jempol ke '
                                                                            'ujung kelingking) dan depa untuk mengukur '
                                                                            'panjang kain tenun.',
                                                        'question': 'Siti mengukur panjang selembar kain songket '
                                                                    'Palembang menggunakan jengkal tangannya dan '
                                                                    'memperoleh hasil 12 jengkal. Kakak mengukur meja '
                                                                    'belajarnya dan memperoleh 16 jengkal. Manakah '
                                                                    'yang lebih panjang antara kain songket dan meja '
                                                                    'belajar?',
                                                        'hint': 'Bandingkan angka 12 jengkal dan 16 jengkal. Angka '
                                                                'mana yang lebih besar?'},
                                                    {   'category': 'akm',
                                                        'level': 'AKM Numerasi',
                                                        'title': '📊 AKM: Grafik Pertumbuhan Tinggi Badan Siswa',
                                                        'akm_stimulus': 'Catatan Pemeriksaan Kesehatan UKS Sekolah:\n'
                                                                        '- Tinggi badan Budi saat masuk kelas 1: 110 '
                                                                        'cm\n'
                                                                        '- Tinggi badan Budi saat naik ke kelas 2: 118 '
                                                                        'cm\n'
                                                                        '- Rata-rata pertambahan tinggi normal anak '
                                                                        'seusia Budi adalah 6 cm per tahun.',
                                                        'question': 'Berapa sentimeter pertambahan tinggi badan Budi '
                                                                    'selama satu tahun? Apakah pertambahan tinggi Budi '
                                                                    'berada di atas atau di bawah rata-rata normal?',
                                                        'hint': 'Hitung selisih tinggi badan: $118 - 110$. Lalu '
                                                                'bandingkan hasilnya dengan angka 6 cm.'}]}]},
    'fase_b': {   'code': 'Fase B',
                  'grades': 'Kelas 3 - 4 SD',
                  'title': 'Perkalian, Pembagian, Pecahan Sederhana & Keliling Luas',
                  'description': 'Perkalian dan pembagian bilangan cacah sampai 1000, pecahan senilai, pecahan desimal '
                                 'persepuluhan, keliling dan luas persegi dan persegi panjang, serta diagram batang.',
                  'topics': [   {   'id': 'fase_b_perkalian',
                                    'name': 'Perkalian & Pembagian Bersusun (Porogapit)',
                                    'sample_problem': 'Pak Ahmad menata 72 bibit cabai ke dalam 6 baris sama rata. '
                                                      'Berapa bibit pada tiap baris?',
                                    'problems': [   {   'level': 'Mudah',
                                                        'title': 'Perkalian Dasar Bersusun',
                                                        'question': 'Hitunglah hasil dari $14 \\times 6$ dengan cara '
                                                                    'mengalikan satuan lalu puluhannya!',
                                                        'hint': 'Kalikan $4 \\times 6$ terlebih dahulu, simpan '
                                                                'puluhannya, lalu kalikan $1 \\times 6$.',
                                                        'category': 'reguler'},
                                                    {   'level': 'Sedang',
                                                        'title': 'Pembagian Bibit Tanaman (Porogapit)',
                                                        'question': 'Pak Ahmad membagikan 72 bibit cabai ke dalam 6 '
                                                                    'petak kebun sama rata. Berapakah jumlah bibit '
                                                                    'pada setiap petak?',
                                                        'hint': 'Bagi dulu angka puluhannya: $7 \\div 6 = 1$ sisa 1 '
                                                                'puluhan. Lalu gabungkan sisa 10 dengan 2 menjadi 12.',
                                                        'category': 'reguler'},
                                                    {   'level': 'HOTS',
                                                        'title': 'Soal Cerita Pembelian Dus Apel',
                                                        'question': 'Sebuah toko buah menerima 8 dus apel. Setiap dus '
                                                                    'berisi 24 buah apel. Sebanyak 12 apel busuk '
                                                                    'dibuang, lalu sisanya dimasukkan sama rata ke '
                                                                    'dalam 6 kantong plastik. Berapa isi tiap kantong?',
                                                        'hint': 'Hitung total apel mula-mula ($8 \\times 24$), kurangi '
                                                                'yang busuk, lalu bagi rata ke 6 kantong.',
                                                        'category': 'reguler'},
                                                    {   'category': 'nusantara',
                                                        'level': 'Nusantara',
                                                        'title': '🏛️ Produksi Kue Tradisional Bika Ambon Medan',
                                                        'cultural_context': 'Bika Ambon adalah kue tradisional khas '
                                                                            'Medan bertekstur rongga sarang lebah '
                                                                            'dengan aroma daun jeruk dan serai. '
                                                                            "Dinamai 'Ambon' karena pertama kali "
                                                                            'dipopulerkan di Jalan Ambon, Sei Kera, '
                                                                            'Medan.',
                                                        'question': 'Sebuah rumah produksi Bika Ambon memanggang 6 '
                                                                    'loyang kue setiap hari. Setiap loyang dipotong '
                                                                    'menjadi 16 potong sama rata untuk dikemas dalam '
                                                                    'kotak oleh-oleh. Berapa total potongan Bika Ambon '
                                                                    'yang diproduksi dalam 4 hari?',
                                                        'hint': 'Hitung dulu potongan kue dalam 1 hari ($6 \\times '
                                                                '16$), lalu kalikan dengan 4 hari.'},
                                                    {   'category': 'akm',
                                                        'level': 'AKM Numerasi',
                                                        'title': '📊 AKM: Distribusi Buku Paket Sekolah Penggerak',
                                                        'akm_stimulus': 'Data Bantuan Pengiriman Buku Matematika dari '
                                                                        'Kemendikdasmen:\n'
                                                                        '- Diterima 8 kardus besar.\n'
                                                                        '- Setiap kardus berisi 35 eksemplar buku '
                                                                        'pelajaran.\n'
                                                                        '- Sekolah memiliki 4 rombongan belajar kelas '
                                                                        '4 dengan jumlah siswa sama rata.',
                                                        'question': 'Berapa total seluruh buku pelajaran yang diterima '
                                                                    'sekolah? Jika seluruh buku dibagikan sama rata ke '
                                                                    '4 kelas tersebut, berapa buku yang diterima '
                                                                    'masing-masing kelas?',
                                                        'hint': 'Hitung total buku: $8 \\times 35$. Kemudian bagi '
                                                                'total buku tersebut dengan 4 kelas.'}]},
                                {   'id': 'fase_b_pecahan',
                                    'name': 'Pecahan Senilai & Perbandingan Pecahan',
                                    'sample_problem': 'Manakah yang lebih besar antara pecahan 1/2 dan 2/4? Jelaskan '
                                                      'cara membandingkannya!',
                                    'problems': [   {   'level': 'Mudah',
                                                        'title': 'Membandingkan Pecahan Berpenyebut Sama',
                                                        'question': 'Manakah yang lebih besar antara $\\frac{3}{7}$ '
                                                                    'dan $\\frac{5}{7}$? Jelaskan alasanmu!',
                                                        'hint': 'Jika penyebutnya sudah sama, pecahan yang '
                                                                'pembilangnya lebih besar bernilai lebih besar.',
                                                        'category': 'reguler'},
                                                    {   'level': 'Sedang',
                                                        'title': 'Menemukan Pecahan Senilai',
                                                        'question': 'Tentukan pecahan yang senilai dengan '
                                                                    '$\\frac{3}{5}$ jika pembilangnya diubah menjadi '
                                                                    '12!',
                                                        'hint': 'Angka 3 dikalikan berapa agar menjadi 12? Kalikan '
                                                                'penyebut 5 dengan angka yang sama.',
                                                        'category': 'reguler'},
                                                    {   'level': 'HOTS',
                                                        'title': 'Berbagi Martabak Manis',
                                                        'question': 'Doni memotong martabaknya menjadi 8 bagian sama '
                                                                    'besar dan memakan 3 bagian. Eko memotong martabak '
                                                                    'yang sama besar menjadi 4 bagian dan memakan 2 '
                                                                    'bagian. Siapakah yang memakan bagian martabak '
                                                                    'lebih banyak?',
                                                        'hint': 'Bandingkan $\\frac{3}{8}$ dengan $\\frac{2}{4}$. '
                                                                'Samakan penyebut $\\frac{2}{4}$ menjadi per-8.',
                                                        'category': 'reguler'},
                                                    {   'category': 'nusantara',
                                                        'level': 'Nusantara',
                                                        'title': '🏛️ Berbagi Kue Tradisional Pukis Banyumas',
                                                        'cultural_context': 'Kue pukis adalah kudapan tradisional khas '
                                                                            'Banyumas, Jawa Tengah. Dibuat dari adonan '
                                                                            'tepung terigu, telur, dan santan kelapa '
                                                                            'yang dicetak pada cetakan berbentuk '
                                                                            'setengah lingkaran berjejer.',
                                                        'question': 'Ibu memanggang sebaris kue pukis panjang dan '
                                                                    'membaginya menjadi 10 potong sama besar. Kakak '
                                                                    'memakan 3 potong dan adik memakan 2 potong. '
                                                                    'Berapakah sisa bagian kue pukis yang belum '
                                                                    'dimakan jika dituliskan dalam bentuk pecahan '
                                                                    'paling sederhana?',
                                                        'hint': 'Hitung total potong yang dimakan ($3 + 2 = 5$). Sisa '
                                                                'potong adalah $10 - 5 = 5$. Tuliskan sebagai pecahan '
                                                                '$\\frac{5}{10}$ lalu sederhanakan.'},
                                                    {   'category': 'akm',
                                                        'level': 'AKM Numerasi',
                                                        'title': '📊 AKM: Komposisi Nutrisi Isi Piringku Sehat',
                                                        'akm_stimulus': 'Panduan Piring Sehat Kemenkes (Isi '
                                                                        'Piringku):\n'
                                                                        '- Makanan Pokok (Karbohidrat): 2/6 bagian '
                                                                        'piring\n'
                                                                        '- Sayuran: 2/6 bagian piring\n'
                                                                        '- Lauk Pauk (Protein): 1/6 bagian piring\n'
                                                                        '- Buah-buahan: 1/6 bagian piring',
                                                        'question': 'Jika makanan pokok dan sayuran digabungkan, '
                                                                    'berapa bagian piring yang terisi? Sederhanakan '
                                                                    'pecahan tersebut!',
                                                        'hint': 'Jumlahkan pecahan: $\\frac{2}{6} + \\frac{2}{6} = '
                                                                '\\frac{4}{6}$. Sederhanakan dengan membagi pembilang '
                                                                'dan penyebut dengan 2.'}]},
                                {   'id': 'fase_b_keliling_luas',
                                    'name': 'Keliling & Luas Persegi dan Persegi Panjang',
                                    'sample_problem': 'Sebuah pekarangan rumah berbentuk persegi panjang berukuran '
                                                      'panjang 12 meter dan lebar 7 meter. Berapa keliling dan '
                                                      'luasnya?',
                                    'problems': [   {   'level': 'Mudah',
                                                        'title': 'Keliling Lapangan Persegi',
                                                        'question': 'Sebuah kolam ikan berbentuk persegi memiliki '
                                                                    'panjang sisi 9 meter. Berapakah keliling kolam '
                                                                    'ikan tersebut?',
                                                        'hint': 'Keliling persegi adalah jumlah keempat sisinya: $K = '
                                                                '4 \\times s$.',
                                                        'category': 'reguler'},
                                                    {   'level': 'Sedang',
                                                        'title': 'Luas Pekarangan Rumah',
                                                        'question': 'Sebuah pekarangan berbentuk persegi panjang '
                                                                    'dengan panjang 12 meter dan lebar 7 meter. '
                                                                    'Berapakah luas pekarangan tersebut dalam meter '
                                                                    'persegi ($m^2$)?',
                                                        'hint': 'Rumus luas persegi panjang adalah $\\text{panjang} '
                                                                '\\times \\text{lebar}$.',
                                                        'category': 'reguler'},
                                                    {   'level': 'HOTS',
                                                        'title': 'Pemasangan Pagar Keliling',
                                                        'question': 'Pak Budi memiliki kebun persegi panjang berukuran '
                                                                    '$15\\text{ m} \\times 8\\text{ m}$. Di sekeliling '
                                                                    'kebun akan dipasang pagar kawat dengan biaya '
                                                                    'Rp50.000 per meter. Berapa total biaya yang harus '
                                                                    'disiapkan Pak Budi?',
                                                        'hint': 'Cari dulu keliling kebun: $2 \\times (p + l)$, '
                                                                'kemudian kalikan dengan biaya per meter.',
                                                        'category': 'reguler'},
                                                    {   'category': 'nusantara',
                                                        'level': 'Nusantara',
                                                        'title': '🏛️ Terasering Sawah Berundak Subak Bali',
                                                        'cultural_context': 'Subak adalah sistem irigasi persawahan '
                                                                            'tradisional masyarakat Bali yang diakui '
                                                                            'UNESCO sebagai warisan dunia. Petak-petak '
                                                                            'sawah berundak dibuat berundak mengikuti '
                                                                            'kontur lereng bukit agar pembagian air '
                                                                            'merata dan adil.',
                                                        'question': 'Pak Wayan menggarap satu petak sawah Subak '
                                                                    'berbentuk persegi panjang dengan panjang 18 meter '
                                                                    'dan lebar 10 meter. Di sekeliling pematang petak '
                                                                    'sawah tersebut akan ditanami serai penahan erosi '
                                                                    'tanah tiap jarak 2 meter. Berapakah keliling '
                                                                    'petak sawah tersebut dan berapa bibit serai yang '
                                                                    'dibutuhkan?',
                                                        'hint': 'Hitung keliling persegi panjang terlebih dahulu: $K = '
                                                                '2 \\times (p + l)$. Lalu bagi keliling tersebut '
                                                                'dengan jarak 2 meter.'},
                                                    {   'category': 'akm',
                                                        'level': 'AKM Numerasi',
                                                        'title': '📊 AKM: Penataan Kebun Toga & Sayur Sekolah',
                                                        'akm_stimulus': 'SD Nusantara membuat kebun percontohan dengan '
                                                                        'denah petak tanaman:\n'
                                                                        '- Petak Bayam: Persegi panjang berukuran 6 m '
                                                                        'x 4 m\n'
                                                                        '- Petak Kangkung: Persegi berukuran sisi 5 m\n'
                                                                        '- Petak Jahe Merah: Persegi panjang berukuran '
                                                                        '8 m x 3 m\n'
                                                                        'Setiap 1 m² petak memerlukan 2 kantong pupuk '
                                                                        'kompos.',
                                                        'question': 'Petak tanaman manakah yang memiliki luas paling '
                                                                    'besar? Berapa kantong pupuk kompos yang '
                                                                    'dibutuhkan untuk memupuk petak sayur terluas '
                                                                    'tersebut?',
                                                        'hint': 'Hitung luas ketiga petak: Luas = $p \\times l$ atau '
                                                                '$s \\times s$. Bandingkan hasilnya, lalu kalikan luas '
                                                                'terluas dengan 2 kantong pupuk.'}]},
                                {   'id': 'fase_b_sudut_pengukuran',
                                    'name': 'Mengenal Jenis Sudut (Lancip, Siku-Siku, Tumpul)',
                                    'sample_problem': 'Pada pukul 03.00 tepat, jarum jam membentuk sudut jenis apa?',
                                    'problems': [   {   'level': 'Mudah',
                                                        'title': 'Mengenali Sudut Siku-Siku',
                                                        'question': 'Berapakah besar sudut siku-siku dalam satuan '
                                                                    'derajat ($^\\circ$)? Berikan 1 contoh benda di '
                                                                    'kamarmu yang memiliki sudut siku-siku!',
                                                        'hint': 'Pojok buku tulis dan sudut jendela adalah contoh '
                                                                'sudut siku-siku.',
                                                        'category': 'reguler'},
                                                    {   'level': 'Sedang',
                                                        'title': 'Sudut pada Jarum Jam',
                                                        'question': 'Amati jarum jam pada pukul 03.00 tepat dan pada '
                                                                    'pukul 05.00 tepat. Sebutkan jenis sudut yang '
                                                                    'dibentuk oleh kedua jarum pada masing-masing jam '
                                                                    'tersebut!',
                                                        'hint': 'Sudut lancip $< 90^\\circ$, sudut siku-siku $= '
                                                                '90^\\circ$, dan sudut tumpul $> 90^\\circ$.',
                                                        'category': 'reguler'},
                                                    {   'level': 'HOTS',
                                                        'title': 'Sudut pada Rangka Atap Rumah',
                                                        'question': 'Rangka atap rumah berbentuk segitiga sama kaki '
                                                                    'dengan sudut puncak sebesar $110^\\circ$. Apakah '
                                                                    'sudut puncak tersebut termasuk sudut lancip, '
                                                                    'siku-siku, atau tumpul? Mengapa?',
                                                        'hint': 'Bandingkan angka $110^\\circ$ terhadap $90^\\circ$.',
                                                        'category': 'reguler'},
                                                    {   'category': 'nusantara',
                                                        'level': 'Nusantara',
                                                        'title': '🏛️ Sudut Kemiringan Atap Rumah Adat Sasak Sade',
                                                        'cultural_context': 'Desa Sade di Lombok Tengah mempertahankan '
                                                                            'arsitektur asli Suku Sasak berupa Bale '
                                                                            'Tani dengan atap ilalang menjulang curam '
                                                                            'yang membentuk sudut kemiringan tajam '
                                                                            'agar air hujan cepat mengalir dan rumah '
                                                                            'tetap sejuk.',
                                                        'question': 'Rangka atap rumah adat Sasak dipasang membentuk '
                                                                    'sudut $55^\\circ$ terhadap garis horizontal '
                                                                    'lantai. Apakah sudut $55^\\circ$ termasuk jenis '
                                                                    'sudut lancip, siku-siku, atau tumpul? Berapa '
                                                                    'derajat selisih sudut tersebut terhadap sudut '
                                                                    'siku-siku ($90^\\circ$)?',
                                                        'hint': 'Sudut lancip berukuran kurang dari $90^\\circ$. Untuk '
                                                                'mencari selisihnya, hitung $90^\\circ - 55^\\circ$.'},
                                                    {   'category': 'akm',
                                                        'level': 'AKM Numerasi',
                                                        'title': '📊 AKM: Jadwal Pola Tidur & Belajar Anak Sehat',
                                                        'akm_stimulus': 'Jadwal Jarum Jam Dinding di Kamar Belajar:\n'
                                                                        '- Waktu Mulai Belajar Malam: Tepat pukul '
                                                                        '19.00 (jarum pendek di 7, panjang di 12)\n'
                                                                        '- Waktu Mulai Tidur Malam: Tepat pukul 21.00 '
                                                                        '(jarum pendek di 9, panjang di 12)',
                                                        'question': 'Berapakah besar sudut terkecil yang dibentuk '
                                                                    'kedua jarum jam pada pukul 21.00 malam? Sudut '
                                                                    'jenis apakah itu?',
                                                        'hint': 'Setiap selisih 1 angka pada jam mewakili sudut '
                                                                '$30^\\circ$. Dari angka 9 ke angka 12 berjarak 3 '
                                                                'angka: $3 \\times 30^\\circ = 90^\\circ$.'}]},
                                {   'id': 'fase_b_data_diagram',
                                    'name': 'Penyajian Data Sederhana (Tabel & Diagram Batang)',
                                    'sample_problem': 'Dalam suatu kelas, 8 siswa suka apel, 12 siswa suka jeruk, dan '
                                                      '6 siswa suka mangga. Buah apa yang paling banyak disukai?',
                                    'problems': [   {   'level': 'Mudah',
                                                        'title': 'Membaca Data Buah Favorit',
                                                        'question': 'Data buah kesukaan siswa: 8 suka apel, 12 suka '
                                                                    'jeruk, dan 6 suka mangga. Buah apa yang paling '
                                                                    'banyak disukai dan buah apa yang paling sedikit '
                                                                    'disukai?',
                                                        'hint': 'Bandingkan angka terbanyak dan angka paling sedikit '
                                                                'pada data.',
                                                        'category': 'reguler'},
                                                    {   'level': 'Sedang',
                                                        'title': 'Menghitung Selisih dari Diagram Batang',
                                                        'question': 'Tinggi batang nilai ulangan matematika: nilai 70 '
                                                                    'diperoleh 5 siswa, nilai 80 diperoleh 14 siswa, '
                                                                    'dan nilai 90 diperoleh 9 siswa. Berapa selisih '
                                                                    'jumlah siswa yang mendapat nilai 80 dan nilai 70?',
                                                        'hint': 'Kurangkan jumlah siswa peraih nilai 80 dengan peraih '
                                                                'nilai 70.',
                                                        'category': 'reguler'},
                                                    {   'level': 'HOTS',
                                                        'title': 'Menentukan Total Populasi Data',
                                                        'question': 'Diagram batang menunjukkan peminjaman buku '
                                                                    'perpustakaan dalam seminggu: Senin 15 buku, '
                                                                    'Selasa 20 buku, Rabu 18 buku, Kamis 22 buku, dan '
                                                                    'Jumat 25 buku. Berapa rata-rata jumlah buku yang '
                                                                    'dipinjam per hari?',
                                                        'hint': 'Jumlahkan semua buku dari Senin sampai Jumat, lalu '
                                                                'bagi dengan jumlah hari (5 hari).',
                                                        'category': 'reguler'},
                                                    {   'category': 'akm',
                                                        'level': 'AKM Numerasi',
                                                        'title': '📊 AKM: Program Bekal Buah & Sayur Sehat Anak',
                                                        'akm_stimulus': 'Hasil Survei Konsumsi Buah Siswa Kelas 4 '
                                                                        '(Total 40 Siswa):\n'
                                                                        '- Pisang: 14 siswa\n'
                                                                        '- Pepaya: 10 siswa\n'
                                                                        '- Jeruk: 8 siswa\n'
                                                                        '- Apel: 8 siswa',
                                                        'question': 'Berapa persentase siswa yang membawa bekal buah '
                                                                    'pisang? Jika sekolah ingin menyediakan buah '
                                                                    'tambahan untuk buah yang paling sedikit '
                                                                    'dikonsumsi, buah apa saja yang harus ditambah dan '
                                                                    'berapa total siswanya?',
                                                        'hint': 'Tuliskan pecahan siswa pembawa pisang terhadap total '
                                                                'siswa: $\\frac{14}{40}$, lalu ubah ke persentase. '
                                                                'Perhatikan dua buah dengan peminat paling sedikit.'},
                                                    {   'category': 'nusantara',
                                                        'level': 'Nusantara',
                                                        'title': '🏛️ Pasaran Tradisional Jawa (Pancawara)',
                                                        'cultural_context': 'Masyarakat Jawa mengenal siklus 5 hari '
                                                                            'pasaran (Pancawara): Legi, Pahing, Pon, '
                                                                            'Wage, dan Kliwon. Para pedagang pasar '
                                                                            'tradisional berpindah dari satu pasar ke '
                                                                            'pasar lain sesuai hari pasaran.',
                                                        'question': 'Pasar Beringharjo ramai pedagang batik setiap '
                                                                    'hari Pon dan Legi. Jika hari ini adalah hari Pon, '
                                                                    'berapa hari lagi pasar akan kembali ramai pada '
                                                                    'hari Pon berikutnya? Dalam rentang 30 hari '
                                                                    'kalender, ada berapa kali perulangan hari pasaran '
                                                                    'Pon?',
                                                        'hint': 'Siklus pasaran berulang setiap 5 hari. Berapa kali '
                                                                '$30 \\div 5$?'}]}]},
    'fase_c': {   'code': 'Fase C',
                  'grades': 'Kelas 5 - 6 SD',
                  'title': 'Pecahan Kompleks, Perbandingan, Geometri Ruang & Statistika',
                  'description': 'Operasi hitung campuran pecahan dan desimal, skala dan perbandingan senilai, volume '
                                 '& luas permukaan balok/kubus, lingkaran, serta mean, median, modus.',
                  'topics': [   {   'id': 'fase_c_operasi_pecahan',
                                    'name': 'Operasi Hitung Pecahan Beda Penyebut & Campuran',
                                    'sample_problem': 'Hitunglah hasil dari 3/4 + 2/3 dalam bentuk pecahan campuran '
                                                      'paling sederhana!',
                                    'problems': [   {   'level': 'Mudah',
                                                        'title': 'Penjumlahan Pecahan Beda Penyebut',
                                                        'question': 'Hitunglah hasil dari $\\frac{1}{2} + '
                                                                    '\\frac{1}{3}$. Langkah awal apa yang harus kamu '
                                                                    'lakukan pada kedua penyebutnya?',
                                                        'hint': 'Samakan penyebut 2 dan 3 dengan mencari KPK-nya '
                                                                'terlebih dahulu.',
                                                        'category': 'reguler'},
                                                    {   'level': 'Sedang',
                                                        'title': 'Pengurangan Pecahan Campuran',
                                                        'question': 'Hitunglah hasil dari $3\\frac{1}{4} - '
                                                                    '1\\frac{2}{3}$. Ubah terlebih dahulu ke pecahan '
                                                                    'biasa atau kurangkan bilangan bulat dan '
                                                                    'pecahannya!',
                                                        'hint': 'Ubah ke pecahan biasa: $3\\frac{1}{4} = '
                                                                '\\frac{13}{4}$ dan $1\\frac{2}{3} = \\frac{5}{3}$.',
                                                        'category': 'reguler'},
                                                    {   'level': 'HOTS',
                                                        'title': 'Soal Cerita Terigu Kue Ibu',
                                                        'question': 'Ibu membeli $2\\frac{1}{2}\\text{ kg}$ tepung '
                                                                    'terigu. Sebanyak $\\frac{3}{4}\\text{ kg}$ '
                                                                    'digunakan untuk membuat martabak dan '
                                                                    '$1\\frac{1}{5}\\text{ kg}$ digunakan untuk '
                                                                    'membuat donat. Berapa kg sisa tepung terigu ibu?',
                                                        'hint': 'Hitung total terigu yang dipakai: $\\frac{3}{4} + '
                                                                '1\\frac{1}{5}$, lalu kurangkan dari $2\\frac{1}{2}$.',
                                                        'category': 'reguler'},
                                                    {   'category': 'nusantara',
                                                        'level': 'Nusantara',
                                                        'title': '🏛️ Racikan Bumbu Jamu Tradisional Beras Kencur Solo',
                                                        'cultural_context': 'Jamu adalah warisan budaya takbenda '
                                                                            'Indonesia yang diakui UNESCO. Di Keraton '
                                                                            'Surakarta Hadiningrat, jamu beras kencur '
                                                                            'diracik dengan takaran kencur, jahe, '
                                                                            'beras sangrai, dan gula aren yang '
                                                                            'proporsional untuk menjaga stamina.',
                                                        'question': 'Seorang peracik jamu mencampurkan $\\frac{3}{4}$ '
                                                                    'liter air rebusan kencur, $1\\frac{1}{2}$ liter '
                                                                    'air perasan beras sangrai, dan $\\frac{2}{5}$ '
                                                                    'liter larutan gula aren murni. Berapa total liter '
                                                                    'campuran bahan jamu beras kencur tersebut dalam '
                                                                    'bentuk pecahan campuran?',
                                                        'hint': 'Ubah $1\\frac{1}{2}$ menjadi pecahan biasa '
                                                                '$\\frac{3}{2}$. Samakan penyebut KPK dari 4, 2, dan 5 '
                                                                'yaitu 20. Jumlahkan pembilangnya!'},
                                                    {   'category': 'akm',
                                                        'level': 'AKM Numerasi',
                                                        'title': '📊 AKM: Takaran Resep Roti Gandum Kantin Sehat',
                                                        'akm_stimulus': 'Takaran Bahan Roti Gandum UKM Sekolah:\n'
                                                                        '- Tepung gandum: $2\\frac{1}{4}$ kg\n'
                                                                        '- Tepung maizena: $\\frac{1}{2}$ kg\n'
                                                                        '- Susu bubuk: $\\frac{3}{4}$ kg\n'
                                                                        'Kantin ingin membuat 2 kali lipat porsi resep '
                                                                        'di atas.',
                                                        'question': 'Berapa kilogram total tepung (gandum + maizena) '
                                                                    'untuk 1 porsi resep? Berapa kg tepung gandum yang '
                                                                    'harus disiapkan jika ingin membuat 2 porsi resep?',
                                                        'hint': 'Jumlahkan $2\\frac{1}{4} + \\frac{1}{2} = '
                                                                '2\\frac{1}{4} + \\frac{2}{4}$. Untuk 2 porsi, kalikan '
                                                                '$2\\frac{1}{4}$ dengan 2.'}]},
                                {   'id': 'fase_c_skala',
                                    'name': 'Perbandingan Senilai & Skala Peta',
                                    'sample_problem': 'Jarak kota A ke B pada peta berskala 1 : 250.000 adalah 4 cm. '
                                                      'Berapakah jarak sebenarnya dalam kilometer?',
                                    'problems': [   {   'level': 'Mudah',
                                                        'title': 'Menghitung Jarak Sebenarnya',
                                                        'question': 'Skala sebuah peta adalah $1 : 100.000$. Jika '
                                                                    'jarak dua titik pada peta adalah 5 cm, berapa '
                                                                    'jarak sebenarnya dalam satuan kilometer?',
                                                        'hint': 'Kalikan $5 \\times 100.000\\text{ cm} = '
                                                                '500.000\\text{ cm}$. Ingat $1\\text{ km} = '
                                                                '100.000\\text{ cm}$.',
                                                        'category': 'reguler'},
                                                    {   'level': 'Sedang',
                                                        'title': 'Perbandingan Senilai Bensin Motor',
                                                        'question': 'Sebuah sepeda motor membutuhkan 2 liter bensin '
                                                                    'untuk menempuh jarak 70 km. Berapa liter bensin '
                                                                    'yang dibutuhkan untuk menempuh jarak 210 km?',
                                                        'hint': 'Hitung konsumsi per liter ($70 \\div 2$) atau gunakan '
                                                                'perbandingan $\\frac{2}{70} = \\frac{x}{210}$.',
                                                        'category': 'reguler'},
                                                    {   'level': 'HOTS',
                                                        'title': 'Mencari Skala Denah Rumah',
                                                        'question': 'Panjang ruang tamu sebenarnya adalah 6 meter '
                                                                    '($600\\text{ cm}$). Pada gambar denah arsitek, '
                                                                    'panjang ruang tamu digambar 3 cm. Tentukan skala '
                                                                    'denah rumah tersebut!',
                                                        'hint': 'Skala dinyatakan dalam perbandingan $\\text{Jarak '
                                                                'Gambar} : \\text{Jarak Sebenarnya} = 3 : 600$ '
                                                                'disederhanakan.',
                                                        'category': 'reguler'},
                                                    {   'category': 'nusantara',
                                                        'level': 'Nusantara',
                                                        'title': '🏛️ Maket Candi Prambanan & Relief Sejarah',
                                                        'cultural_context': 'Candi Prambanan di Yogyakarta adalah '
                                                                            'candi Hindu terindah di Asia Tenggara. '
                                                                            'Candi utamanya (Candi Siwa) menjulang '
                                                                            'megah setinggi 47 meter. Untuk pameran '
                                                                            'museum cagar budaya, pemahat membuat '
                                                                            'maket berskala presisi.',
                                                        'question': 'Seorang arsitek membuat maket replika Candi Siwa '
                                                                    'Prambanan dengan skala $1 : 200$. Jika tinggi '
                                                                    'asli Candi Siwa adalah 47 meter ($4.700\\text{ '
                                                                    'cm}$), berapakah tinggi maket candi tersebut '
                                                                    'dalam satuan sentimeter?',
                                                        'hint': 'Gunakan rumus: $\\text{Tinggi Maket} = '
                                                                '\\frac{\\text{Tinggi Asli}}{\\text{Skala}}$. Bagi '
                                                                '$4.700$ dengan $200$.'},
                                                    {   'category': 'akm',
                                                        'level': 'AKM Numerasi',
                                                        'title': '📊 AKM: Peta Skala Jalur TransJakarta & Perjalanan',
                                                        'akm_stimulus': 'Informasi Rute Bus TransJakarta Koridor 1:\n'
                                                                        '- Skala Peta: 1 : 50.000\n'
                                                                        '- Jarak pada peta dari Halte Harmoni ke Halte '
                                                                        'Blok M: 24 cm\n'
                                                                        '- Kecepatan rata-rata bus melintasi jalur '
                                                                        'khusus: 30 km/jam',
                                                        'question': 'Berapa jarak sebenarnya (dalam km) antara Halte '
                                                                    'Harmoni dan Blok M? Berapa menit waktu tempuh bus '
                                                                    'jika tidak mengalami hambatan?',
                                                        'hint': 'Kalikan jarak peta dengan skala ($24 \\times '
                                                                '50.000\\text{ cm}$), ubah cm ke km. Lalu gunakan '
                                                                'rumus waktu: $t = '
                                                                '\\frac{\\text{jarak}}{\\text{kecepatan}}$ dan ubah '
                                                                'jam ke menit.'}]},
                                {   'id': 'fase_c_fpb_kpk',
                                    'name': 'FPB dan KPK (Faktor & Kelipatan Persekutuan)',
                                    'sample_problem': 'Lampu merah menyala setiap 6 detik, lampu hijau setiap 8 detik. '
                                                      'Kapan kedua lampu menyala bersamaan?',
                                    'problems': [   {   'level': 'Mudah',
                                                        'title': 'Faktor Persekutuan Terbesar (FPB)',
                                                        'question': 'Tentukan FPB dari bilangan 24 dan 36 menggunakan '
                                                                    'pohon faktor atau faktorisasi prima!',
                                                        'hint': 'Faktorisasi prima: $24 = 2^3 \\times 3$, $36 = 2^2 '
                                                                '\\times 3^2$. Ambil faktor yang sama dengan pangkat '
                                                                'terkecil.',
                                                        'category': 'reguler'},
                                                    {   'level': 'Sedang',
                                                        'title': 'Jadwal Les Bersama (KPK)',
                                                        'question': 'Ali berenang setiap 4 hari sekali, sedangkan Budi '
                                                                    'berenang setiap 6 hari sekali. Jika mereka '
                                                                    'berenang bersama pada hari Minggu, berapa hari '
                                                                    'lagikah mereka akan berenang bersama berikutnya?',
                                                        'hint': 'Cari Kelipatan Persekutuan Terkecil (KPK) dari 4 dan '
                                                                '6.',
                                                        'category': 'reguler'},
                                                    {   'level': 'HOTS',
                                                        'title': 'Membagi Bingkisan Ulang Tahun (FPB)',
                                                        'question': 'Ibu memiliki 48 permen cokelat dan 36 bungkus '
                                                                    'biskuit. Ibu ingin membagikannya ke dalam '
                                                                    'beberapa kantong bingkisan dengan isi '
                                                                    'masing-masing jenis makanan sama banyak tanpa '
                                                                    'sisa. Berapa kantong bingkisan terbanyak yang '
                                                                    'dapat dibuat?',
                                                        'hint': 'Masalah membagi sama rata ke dalam wadah terbanyak '
                                                                'diselesaikan menggunakan FPB.',
                                                        'category': 'reguler'},
                                                    {   'category': 'nusantara',
                                                        'level': 'Nusantara',
                                                        'title': '🏛️ Jadwal Gamelan & Wayang Kulit Keraton Yogyakarta',
                                                        'cultural_context': 'Keraton Yogyakarta secara berkala '
                                                                            'menggelar pertunjukan seni tradisional '
                                                                            'Wayang Kulit dan gladi bersih ansambel '
                                                                            'Karawitan Gamelan di Bangsal Sri Manganti '
                                                                            'untuk melestarikan kebudayaan Jawa '
                                                                            'adiluhung.',
                                                        'question': 'Latihan karawitan gamelan diadakan setiap 8 hari '
                                                                    'sekali, sedangkan pementasan wayang kulit '
                                                                    'diadakan setiap 12 hari sekali. Jika pada hari '
                                                                    'Minggu kedua kegiatan tersebut diadakan '
                                                                    'bersamaan, berapa hari lagi kedua kegiatan itu '
                                                                    'akan diadakan bersamaan untuk kedua kalinya?',
                                                        'hint': 'Cari Kelipatan Persekutuan Terkecil (KPK) dari 8 dan '
                                                                '12 dengan pohon faktor atau tabel faktorisasi prima.'},
                                                    {   'category': 'akm',
                                                        'level': 'AKM Numerasi',
                                                        'title': '📊 AKM: Alarm Peringatan Dini Bencana Banjir',
                                                        'akm_stimulus': 'Sistem Peringatan Dini Badan Penanggulangan '
                                                                        'Bencana Daerah (BPBD):\n'
                                                                        '- Sirine Pos Pantau A berbunyi otomatis '
                                                                        'setiap 15 menit untuk cek telemetri.\n'
                                                                        '- Sirine Pos Pantau B berbunyi otomatis '
                                                                        'setiap 20 menit.\n'
                                                                        'Kedua sirine berbunyi bersamaan pada pukul '
                                                                        '08.00 pagi.',
                                                        'question': 'Setelah pukul 08.00 pagi, pada pukul berapakah '
                                                                    'kedua sirine pos pantau tersebut akan berbunyi '
                                                                    'bersamaan kembali untuk pertama kalinya?',
                                                        'hint': 'Cari KPK dari 15 dan 20. Tambahkan hasil menit '
                                                                'tersebut ke pukul 08.00.'}]},
                                {   'id': 'fase_c_bangun_ruang',
                                    'name': 'Geometri Ruang: Volume & Luas Permukaan Kubus & Balok',
                                    'sample_problem': 'Sebuah bak mandi berbentuk balok dengan panjang 80 cm, lebar 50 '
                                                      'cm, dan tinggi 60 cm. Berapa liter kapasitas airnya?',
                                    'problems': [   {   'level': 'Mudah',
                                                        'title': 'Volume Kotak Kubus',
                                                        'question': 'Sebuah wadah berbentuk kubus memiliki panjang '
                                                                    'rusuk 10 cm. Berapakah volume kubus tersebut '
                                                                    'dalam satuan sentimeter kubik ($cm^3$)?',
                                                        'hint': 'Rumus volume kubus adalah rusuk dikali rusuk dikali '
                                                                'rusuk ($V = s^3$).',
                                                        'category': 'reguler'},
                                                    {   'level': 'Sedang',
                                                        'title': 'Kapasitas Bak Mandi dalam Liter',
                                                        'question': 'Bak mandi berukuran panjang 80 cm, lebar 50 cm, '
                                                                    'dan tinggi 60 cm. Berapa liter air yang '
                                                                    'dibutuhkan untuk mengisi bak mandi sampai penuh? '
                                                                    '(Ingat $1\\text{ liter} = 1.000\\text{ cm}^3$)',
                                                        'hint': 'Hitung volume dalam $\\text{cm}^3$ ($p \\times l '
                                                                '\\times t$), lalu bagi dengan 1.000.',
                                                        'category': 'reguler'},
                                                    {   'level': 'HOTS',
                                                        'title': 'Mengecat Permukaan Balok',
                                                        'question': 'Sebuah kotak kayu balok tertutup berukuran '
                                                                    '$12\\text{ cm} \\times 8\\text{ cm} \\times '
                                                                    '5\\text{ cm}$. Berapakah luas seluruh permukaan '
                                                                    'kotak yang harus dicat?',
                                                        'hint': 'Luas permukaan balok: $L = 2 \\times (p \\cdot l + p '
                                                                '\\cdot t + l \\cdot t)$.',
                                                        'category': 'reguler'},
                                                    {   'category': 'nusantara',
                                                        'level': 'Nusantara',
                                                        'title': '🏛️ Lumbung Padi Tradisional Alang Suku Toraja',
                                                        'cultural_context': 'Alang adalah bangunan lumbung padi '
                                                                            'tradisional Toraja yang berdiri '
                                                                            'berhadapan dengan rumah Tongkonan. '
                                                                            'Lumbung ini ditopang tiang-tiang bulat '
                                                                            'kayu banga yang licin agar tikus tidak '
                                                                            'dapat memanjat ke ruang penyimpanan '
                                                                            'gabah.',
                                                        'question': 'Ruang penyimpanan gabah di dalam lumbung Alang '
                                                                    'berbentuk balok dengan ukuran panjang 4 meter, '
                                                                    'lebar 3 meter, dan tinggi 2,5 meter. Berapakah '
                                                                    'volume ruang penyimpanan gabah tersebut dalam '
                                                                    'satuan meter kubik ($m^3$)?',
                                                        'hint': 'Gunakan rumus volume balok: $V = p \\times l \\times '
                                                                't$. Kalikan $4 \\times 3 \\times 2,5$.'},
                                                    {   'category': 'akm',
                                                        'level': 'AKM Numerasi',
                                                        'title': '📊 AKM: Kapasitas Kardus Pengiriman Logistik',
                                                        'akm_stimulus': 'Spesifikasi Kardus Standar Ekspedisi '
                                                                        'Pengiriman:\n'
                                                                        '- Panjang: 50 cm\n'
                                                                        '- Lebar: 30 cm\n'
                                                                        '- Tinggi: 40 cm\n'
                                                                        'Tarif volume ekspedisi dihitung dengan rumus: '
                                                                        'Biaya per kardus didasarkan pada volume per '
                                                                        'meter kubik.',
                                                        'question': 'Berapakah volume kardus pengiriman tersebut dalam '
                                                                    'satuan sentimeter kubik ($cm^3$)? Jika diubah ke '
                                                                    'liter, berapakah kapasitasnya? (1 liter = '
                                                                    '$1.000\\text{ cm}^3$)',
                                                        'hint': 'Hitung $V = 50 \\times 30 \\times 40\\text{ cm}^3$. '
                                                                'Lalu bagi hasilnya dengan $1.000$ untuk mengubah ke '
                                                                'satuan liter.'}]},
                                {   'id': 'fase_c_lingkaran',
                                    'name': 'Unsur Lingkaran, Keliling & Luas Lingkaran',
                                    'sample_problem': 'Sebuah meja bundar memiliki jari-jari 14 cm. Berapakah keliling '
                                                      'dan luas permukaan meja tersebut?',
                                    'problems': [   {   'level': 'Mudah',
                                                        'title': 'Menghitung Keliling Lingkaran',
                                                        'question': 'Sebuah roda sepeda memiliki jari-jari ($r$) '
                                                                    'sebesar 7 cm. Hitunglah keliling roda tersebut! '
                                                                    '(Gunakan $\\pi = \\frac{22}{7}$)',
                                                        'hint': 'Rumus keliling lingkaran adalah $K = 2 \\times \\pi '
                                                                '\\times r$.',
                                                        'category': 'reguler'},
                                                    {   'level': 'Sedang',
                                                        'title': 'Luas Taman Melingkar',
                                                        'question': 'Taman kota berbentuk lingkaran dengan diameter 28 '
                                                                    'meter. Berapakah luas taman tersebut?',
                                                        'hint': 'Diameter 28 m berarti jari-jarinya $r = 14\\text{ '
                                                                'm}$. Rumus luas adalah $L = \\pi \\times r^2$.',
                                                        'category': 'reguler'},
                                                    {   'level': 'HOTS',
                                                        'title': 'Putaran Roda Sepeda pada Jarak Tempuh',
                                                        'question': 'Roda sepeda berjari-jari 35 cm berputar sebanyak '
                                                                    '200 kali putaran penuh di jalan lurus. Berapa '
                                                                    'meter jarak total yang telah ditempuh sepeda '
                                                                    'tersebut?',
                                                        'hint': 'Jarak = Keliling roda $\\times$ Jumlah putaran. '
                                                                'Jangan lupa ubah cm ke meter.',
                                                        'category': 'reguler'},
                                                    {   'category': 'nusantara',
                                                        'level': 'Nusantara',
                                                        'title': '🏛️ Gong Ageng Gamelan Jawa Karawitan',
                                                        'cultural_context': 'Gong Ageng adalah instrumen gamelan '
                                                                            'terbesar yang menghasilkan nada bas '
                                                                            'paling bergaung dalam ansambel musik '
                                                                            'tradisional Jawa dan Bali. Dibuat dari '
                                                                            'campuran tembaga dan timah (perunggu) '
                                                                            'berkualitas tinggi oleh empu gong.',
                                                        'question': 'Sebuah Gong Ageng pusaka keraton memiliki '
                                                                    'diameter bibir luar sebesar 98 cm. Berapakah '
                                                                    'keliling lingkaran Gong Ageng tersebut, dan '
                                                                    'berapakah luas permukaannya? (Gunakan $\\pi = '
                                                                    '\\frac{22}{7}$)',
                                                        'hint': 'Ingat diameter $d = 98\\text{ cm}$, maka jari-jari $r '
                                                                '= 49\\text{ cm}$. Rumus keliling $K = \\pi \\times d$ '
                                                                'dan luas $L = \\pi \\times r^2$.'},
                                                    {   'category': 'akm',
                                                        'level': 'AKM Numerasi',
                                                        'title': '📊 AKM: Efisiensi Penutup Wadah Air Minum Komunal',
                                                        'akm_stimulus': 'Data Tangki Air Bersih Desa Siaga Bencana:\n'
                                                                        '- Diameter bibir tangki penampung: 140 cm\n'
                                                                        '- Biaya bahan seng aluminium anti-karat: '
                                                                        'Rp60.000 per meter persegi ($m^2$)\n'
                                                                        '- Toleransi kelebihan pinggiran seng: 10% '
                                                                        'dari luas lingkaran wadah.',
                                                        'question': 'Berapa meter persegi luas seng yang diperlukan '
                                                                    'untuk menutup tangki tersebut termasuk toleransi '
                                                                    'kelebihan 10%? (Gunakan $\\pi = \\frac{22}{7}$)',
                                                        'hint': 'Hitung luas lingkaran dengan jari-jari $r = 70\\text{ '
                                                                'cm} = 0,7\\text{ m}$. Tambahkan 10% dari luas '
                                                                'tersebut ($L \\times 1,1$).'}]},
                                {   'id': 'fase_c_statistika',
                                    'name': 'Statistika Dasar: Mean, Median, dan Modus',
                                    'sample_problem': 'Nilai ulangan matematika 6 siswa: 70, 80, 80, 90, 70, 90, 80. '
                                                      'Berapakah mean, median, dan modusnya?',
                                    'problems': [   {   'level': 'Mudah',
                                                        'title': 'Mencari Modus Nilai',
                                                        'question': 'Diberikan data nilai ulangan matematika: 75, 80, '
                                                                    '85, 80, 90, 80, 70. Nilai berapakah yang menjadi '
                                                                    'modus (nilai yang paling sering muncul)?',
                                                        'hint': 'Hitung frekuensi kemunculan masing-masing angka.',
                                                        'category': 'reguler'},
                                                    {   'level': 'Sedang',
                                                        'title': 'Menghitung Mean (Nilai Rata-Rata)',
                                                        'question': 'Nilai ulangan harian Dani berturut-turut adalah '
                                                                    '80, 75, 85, 90, dan 70. Berapakah nilai rata-rata '
                                                                    '(mean) Dani?',
                                                        'hint': 'Jumlahkan kelima nilai tersebut, lalu bagi dengan '
                                                                'banyaknya ulangan (5).',
                                                        'category': 'reguler'},
                                                    {   'level': 'HOTS',
                                                        'title': 'Mencapai Target Nilai Rata-Rata',
                                                        'question': 'Rata-rata nilai 4 kali ulangan matematika Maya '
                                                                    'adalah 82. Berapa nilai yang harus diperoleh Maya '
                                                                    'pada ulangan ke-5 agar rata-rata nilainya menjadi '
                                                                    '85?',
                                                        'hint': 'Total target untuk 5 ulangan adalah $5 \\times 85 = '
                                                                '425$. Total nilai yang sudah ada adalah $4 \\times 82 '
                                                                '= 328$.',
                                                        'category': 'reguler'},
                                                    {   'category': 'akm',
                                                        'level': 'AKM Numerasi',
                                                        'title': '📊 AKM: Analisis Konsumsi Air Bersih Keluarga',
                                                        'akm_stimulus': 'Tabel Pemakaian Air PDAM (dalam m³) 6 Rumah '
                                                                        'Tangga di Kompleks:\n'
                                                                        '- Rumah Pak Joko: 18 m³\n'
                                                                        '- Rumah Bu Siti: 24 m³\n'
                                                                        '- Rumah Pak Wayan: 22 m³\n'
                                                                        '- Rumah Bu Maria: 16 m³\n'
                                                                        '- Rumah Pak Dedi: 28 m³\n'
                                                                        '- Rumah Pak Rizal: 24 m³\n'
                                                                        'Tarif subsidi berlaku untuk konsumsi di bawah '
                                                                        'rata-rata kompleks.',
                                                        'question': 'Hitunglah rata-rata pemakaian air dan nilai modus '
                                                                    'pemakaian air di kompleks tersebut. Rumah '
                                                                    'keluarga mana sajakah yang berhak mendapatkan '
                                                                    'tarif subsidi?',
                                                        'hint': 'Jumlahkan semua pemakaian air lalu bagi 6 untuk '
                                                                'mendapatkan rata-rata. Bandingkan pemakaian tiap '
                                                                'rumah dengan rata-rata tersebut.'},
                                                    {   'category': 'nusantara',
                                                        'level': 'Nusantara',
                                                        'title': '🏛️ Hasil Tangkapan Nelayan Tradisional Teluk Tomini',
                                                        'cultural_context': 'Teluk Tomini di Sulawesi adalah surga '
                                                                            'perikanan laut dalam Indonesia. Nelayan '
                                                                            'tradisional menggunakan perahu cadik '
                                                                            'melaut berhari-hari membawa ikan cakalang '
                                                                            'dan tuna segar untuk pasar pelelangan '
                                                                            'ikan lokal.',
                                                        'question': 'Catatan hasil tangkapan ikan cakalang seorang '
                                                                    'nelayan selama 5 hari melaut (dalam kg) adalah: '
                                                                    '45, 52, 48, 60, dan 55. Berapakah rata-rata '
                                                                    '(mean) hasil tangkapan ikan per hari nelayan '
                                                                    'tersebut?',
                                                        'hint': 'Jumlahkan seluruh hasil tangkapan ($45 + 52 + 48 + 60 '
                                                                '+ 55$), lalu bagi dengan banyak hari (5).'}]}]},
    'fase_d': {   'code': 'Fase D',
                  'grades': 'Kelas 7 - 9 SMP',
                  'title': 'Aljabar, Persamaan Linear, Pythagoras, Geometri & Peluang',
                  'description': 'Bentuk aljabar, Persamaan Linear Satu Variabel (PLSV), Sistem Persamaan (SPLDV), '
                                 'Teorema Pythagoras, relasi fungsi, perbandingan berbalik nilai, dan statistika '
                                 'peluang.',
                  'topics': [   {   'id': 'fase_d_aljabar',
                                    'name': 'Operasi Bentuk Aljabar & Suku Sejenis',
                                    'sample_problem': 'Sederhanakan bentuk aljabar berikut: 3(2x - 4) + 5x - 7',
                                    'problems': [   {   'level': 'Mudah',
                                                        'title': 'Mengelompokkan Suku Sejenis',
                                                        'question': 'Sederhanakan bentuk aljabar: $7x - 4y + 3x + 9y - '
                                                                    '5$!',
                                                        'hint': 'Gabungkan suku bervariabel $x$ dengan $x$, dan suku '
                                                                'bervariabel $y$ dengan $y$.',
                                                        'category': 'reguler'},
                                                    {   'level': 'Sedang',
                                                        'title': 'Perkalian Aljabar Sifat Distributif',
                                                        'question': 'Sederhanakan bentuk aljabar: $3(2x - 4) + 5x - '
                                                                    '7$!',
                                                        'hint': 'Gunakan sifat distributif: kalikan 3 dengan $2x$ dan '
                                                                '3 dengan $-4$, lalu gabungkan suku sejenis.',
                                                        'category': 'reguler'},
                                                    {   'level': 'HOTS',
                                                        'title': 'Perkalian Dua Suku Binomial',
                                                        'question': 'Tentukan hasil kali dari $(2x + 3)(3x - 5)$ dan '
                                                                    'sederhanakan hasilnya!',
                                                        'hint': 'Gunakan metode FOIL: First ($2x \\cdot 3x$), Outer '
                                                                '($2x \\cdot -5$), Inner ($3 \\cdot 3x$), Last ($3 '
                                                                '\\cdot -5$).',
                                                        'category': 'reguler'},
                                                    {   'category': 'nusantara',
                                                        'level': 'Nusantara',
                                                        'title': '🏛️ Penjualan Kerajinan Anyaman Noken Papua',
                                                        'cultural_context': 'Noken adalah tas tradisional anyaman '
                                                                            'serat kayu khas masyarakat pegunungan '
                                                                            'Papua yang diakui UNESCO sebagai warisan '
                                                                            'budaya dunia takbenda. Noken biasa '
                                                                            'dipakai di kepala untuk membawa hasil '
                                                                            'panen atau buku sekolah.',
                                                        'question': 'Seorang mama perajin Noken menjual tas noken '
                                                                    'kecil seharga $x$ rupiah dan noken besar seharga '
                                                                    '$y$ rupiah. Pada minggu pertama ia berhasil '
                                                                    'menjual $5x + 3y$, dan pada minggu kedua menjual '
                                                                    '$4x + 6y$. Tentukan bentuk aljabar paling '
                                                                    'sederhana untuk total hasil penjualan noken '
                                                                    'selama dua minggu tersebut!',
                                                        'hint': 'Kelompokkan suku-suku sejenis: jumlahkan koefisien '
                                                                'dari variabel $x$, lalu jumlahkan koefisien dari '
                                                                'variabel $y$.'},
                                                    {   'category': 'akm',
                                                        'level': 'AKM Numerasi',
                                                        'title': '📊 AKM: Struktur Biaya Layanan Pesan Antar Makanan',
                                                        'akm_stimulus': 'Struktur Biaya Aplikasi Pesan Antar Makanan '
                                                                        'Online:\n'
                                                                        '- Harga Pesanan Makanan: $x$ rupiah\n'
                                                                        '- Biaya Ongkos Kirim: Rp12.000\n'
                                                                        '- Biaya Jasa Aplikasi: 10% dari harga pesanan '
                                                                        'makanan ($0,1x$)\n'
                                                                        '- Biaya Kemasan Ramah Lingkungan: Rp3.000',
                                                        'question': 'Tuliskan bentuk aljabar sederhana untuk total '
                                                                    'biaya yang harus dibayar konsumen! Jika harga '
                                                                    'pesanan makanan ($x$) adalah Rp80.000, berapakah '
                                                                    'total biaya yang harus dibayar?',
                                                        'hint': 'Susun aljabar: $\\text{Total} = x + 0,1x + 12.000 + '
                                                                '3.000 = 1,1x + 15.000$. Masukkan $x = 80.000$.'}]},
                                {   'id': 'fase_d_plsv',
                                    'name': 'Persamaan Linear Satu Variabel (PLSV)',
                                    'sample_problem': 'Tentukan nilai x dari persamaan: 4x - 7 = 2x + 9',
                                    'problems': [   {   'level': 'Mudah',
                                                        'title': 'Menyelesaikan Persamaan Linear Dasar',
                                                        'question': 'Tentukan nilai $x$ dari persamaan linear: $3x + 5 '
                                                                    '= 26$!',
                                                        'hint': 'Pindahkan konstanta 5 ke ruas kanan dengan '
                                                                'mengurangkan kedua ruas dengan 5.',
                                                        'category': 'reguler'},
                                                    {   'level': 'Sedang',
                                                        'title': 'Persamaan Linear dengan Variabel di Kedua Ruas',
                                                        'question': 'Tentukan nilai $x$ dari persamaan: $4x - 7 = 2x + '
                                                                    '9$!',
                                                        'hint': 'Kumpulkan suku bervariabel di ruas kiri dan konstanta '
                                                                'angka di ruas kanan.',
                                                        'category': 'reguler'},
                                                    {   'level': 'HOTS',
                                                        'title': 'Soal Cerita Usia Ayah dan Anak',
                                                        'question': 'Umur ayah saat ini adalah 3 kali umur Budi. Jika '
                                                                    '5 tahun yang akan datang jumlah umur mereka '
                                                                    'berdua adalah 58 tahun, berapakah umur Budi saat '
                                                                    'ini?',
                                                        'hint': 'Misalkan umur Budi saat ini $= x$, maka umur ayah $= '
                                                                '3x$. Lima tahun lagi umur Budi $(x+5)$ dan ayah '
                                                                '$(3x+5)$.',
                                                        'category': 'reguler'},
                                                    {   'category': 'akm',
                                                        'level': 'AKM Numerasi',
                                                        'title': '📊 AKM: Analisis Paket Kuota Internet Pelajar Merdeka',
                                                        'akm_stimulus': 'Daftar Tarif Provider Seluler untuk Siswa:\n'
                                                                        '- Paket Hemat: Biaya langganan Rp20.000 + '
                                                                        'Rp1.500 per GB data terpakai.\n'
                                                                        '- Paket Fleksibel: Biaya langganan Rp35.000 + '
                                                                        'Rp1.000 per GB data terpakai.',
                                                        'question': 'Pada pemakaian berapa Gigabyte (GB) kuota data '
                                                                    'internet total biaya bulanan Paket Hemat akan '
                                                                    'tepat sama dengan total biaya Paket Fleksibel? '
                                                                    'Jika rata-rata siswa membutuhkan 40 GB data per '
                                                                    'bulan, paket mana yang lebih menguntungkan?',
                                                        'hint': 'Buat persamaan linear: $20.000 + 1.500x = 35.000 + '
                                                                '1.000x$. Selesaikan untuk nilai $x$. Lalu uji $x = '
                                                                '40$ pada kedua rumus biaya.'},
                                                    {   'category': 'nusantara',
                                                        'level': 'Nusantara',
                                                        'title': '🏛️ Tarif Sewa Andong Wisata Malioboro Yogyakarta',
                                                        'cultural_context': 'Andong adalah kereta kuda beroda empat '
                                                                            'khas Yogyakarta yang telah beroperasi '
                                                                            'sejak abad ke-19. Keberadaan andong di '
                                                                            'kawasan Malioboro menjadi ikon '
                                                                            'transportasi wisata budaya yang ramah '
                                                                            'lingkungan.',
                                                        'question': 'Tarif sewa sebuah andong wisata diatur dengan '
                                                                    'rumus: biaya dasar Rp30.000 ditambah Rp10.000 '
                                                                    'untuk setiap kilometer ($x$) jarak tempuh: '
                                                                    '$\\text{Biaya} = 30.000 + 10.000x$. Jika seorang '
                                                                    'turis membayar Rp70.000, berapa kilometer jarak '
                                                                    'rute yang telah ditempuh andong tersebut?',
                                                        'hint': 'Bentuk persamaan linear: $30.000 + 10.000x = 70.000$. '
                                                                'Kurangkan kedua ruas dengan 30.000, lalu bagi dengan '
                                                                '10.000.'}]},
                                {   'id': 'fase_d_spldv',
                                    'name': 'Sistem Persamaan Linear Dua Variabel (SPLDV)',
                                    'sample_problem': 'Harga 2 buku dan 3 pensil Rp17.000, harga 3 buku dan 1 pensil '
                                                      'Rp15.000. Tentukan harga 1 buku!',
                                    'problems': [   {   'level': 'Mudah',
                                                        'title': 'SPLDV Metode Substitusi Langsung',
                                                        'question': 'Diberikan sistem persamaan $y = 2x + 1$ dan $3x + '
                                                                    'y = 16$. Tentukan nilai $x$ dan $y$!',
                                                        'hint': 'Gantikan (substitusikan) nilai $y$ pada persamaan '
                                                                'kedua dengan $(2x + 1)$.',
                                                        'category': 'reguler'},
                                                    {   'level': 'Sedang',
                                                        'title': 'SPLDV Metode Eliminasi',
                                                        'question': 'Tentukan himpunan penyelesaian dari sistem '
                                                                    'persamaan:\n'
                                                                    '$$2x + y = 11$$\n'
                                                                    '$$x - y = 1$$',
                                                        'hint': 'Perhatikan koefisien $y$: jika kedua persamaan '
                                                                'dijumlahkan, variabel $y$ akan saling menghilangkan.',
                                                        'category': 'reguler'},
                                                    {   'level': 'HOTS',
                                                        'title': 'Soal Cerita Pembelian Buku & Pensil',
                                                        'question': 'Harga 2 buku dan 3 pensil adalah Rp17.000, '
                                                                    'sedangkan harga 3 buku dan 1 pensil adalah '
                                                                    'Rp15.000. Tentukan berapa yang harus dibayar Rani '
                                                                    'jika ia membeli 4 buku dan 2 pensil!',
                                                        'hint': 'Buat model matematika $2x + 3y = 17.000$ dan $3x + y '
                                                                '= 15.000$, cari harga 1 buku ($x$) dan 1 pensil '
                                                                '($y$).',
                                                        'category': 'reguler'},
                                                    {   'category': 'nusantara',
                                                        'level': 'Nusantara',
                                                        'title': '🏛️ Pembelian Rempah Tradisional di Pasar Beringharjo',
                                                        'cultural_context': 'Pasar Beringharjo merupakan pasar tertua '
                                                                            'di kawasan Malioboro Yogyakarta yang '
                                                                            'menjadi pusat perdagangan rempah-rempah '
                                                                            'Nusantara seperti cengkeh Maluku, '
                                                                            'kapulaga, dan pala sejak zaman Sri Sultan '
                                                                            'Hamengkubuwono I.',
                                                        'question': 'Seorang pengrajin jamu tradisional membeli 3 kg '
                                                                    'cengkeh dan 2 kg pala seharga Rp280.000 di Pasar '
                                                                    'Beringharjo. Di kios yang sama, temannya membeli '
                                                                    '2 kg cengkeh dan 4 kg pala seharga Rp320.000. '
                                                                    'Berapakah harga 1 kg cengkeh dan 1 kg pala '
                                                                    'masing-masing?',
                                                        'hint': 'Misalkan cengkeh $= x$ dan pala $= y$. Susun SPLDV: '
                                                                '$3x + 2y = 280.000$ dan $2x + 4y = 320.000$. Gunakan '
                                                                'metode eliminasi atau substitusi.'},
                                                    {   'category': 'akm',
                                                        'level': 'AKM Numerasi',
                                                        'title': '📊 AKM: Analisis Tiket Kebun Binatang Ragunan',
                                                        'akm_stimulus': 'Data Penjualan Tiket Edukasi Flora & Fauna '
                                                                        'Ragunan:\n'
                                                                        '- Rombongan Keluarga A: 2 dewasa + 3 '
                                                                        'anak-anak membayar total Rp23.000.\n'
                                                                        '- Rombongan Keluarga B: 3 dewasa + 2 '
                                                                        'anak-anak membayar total Rp27.000.',
                                                        'question': 'Berapakah harga tiket masuk untuk 1 orang dewasa '
                                                                    'dan 1 orang anak-anak masing-masing? Jika sebuah '
                                                                    'keluarga terdiri dari 2 dewasa dan 2 anak-anak, '
                                                                    'berapa yang harus mereka bayar?',
                                                        'hint': 'Susun sistem persamaan: $2d + 3a = 23.000$ dan $3d + '
                                                                '2a = 27.000$. Gunakan metode eliminasi untuk mencari '
                                                                'nilai $d$ dan $a$.'}]},
                                {   'id': 'fase_d_pythagoras',
                                    'name': 'Teorema Pythagoras & Segitiga Siku-Siku',
                                    'sample_problem': 'Sebuah segitiga siku-siku memiliki sisi tegak 6 cm dan 8 cm. '
                                                      'Berapakah panjang sisi miringnya?',
                                    'problems': [   {   'level': 'Mudah',
                                                        'title': 'Mencari Sisi Miring (Hipotenusa)',
                                                        'question': 'Sebuah segitiga siku-siku memiliki sisi siku-siku '
                                                                    '6 cm dan 8 cm. Berapakah panjang hipotenusa '
                                                                    'segitiga tersebut?',
                                                        'hint': 'Gunakan Teorema Pythagoras: $c^2 = a^2 + b^2 = 6^2 + '
                                                                '8^2$.',
                                                        'category': 'reguler'},
                                                    {   'level': 'Sedang',
                                                        'title': 'Mencari Sisi Tegak Segitiga',
                                                        'question': 'Panjang sisi miring sebuah segitiga siku-siku '
                                                                    'adalah 13 cm, dan salah satu sisi siku-sikunya '
                                                                    'adalah 5 cm. Hitunglah panjang sisi siku-siku '
                                                                    'yang lain!',
                                                        'hint': 'Jika mencari sisi tegak, kurangkan kuadrat sisi '
                                                                'miring: $a^2 = c^2 - b^2$.',
                                                        'category': 'reguler'},
                                                    {   'level': 'HOTS',
                                                        'title': 'Panjang Tangga yang Bersandar di Tembok',
                                                        'question': 'Sebuah tangga sepanjang 5 meter disandarkan pada '
                                                                    'dinding rumah. Jarak ujung bawah tangga ke '
                                                                    'dinding adalah 3 meter. Jika ujung atas tangga '
                                                                    'bergeser turun 0,8 meter, berapakah pergeseran '
                                                                    'ujung bawah tangga menjauhi dinding?',
                                                        'hint': 'Hitung tinggi dinding awal dengan Pythagoras ($5^2 - '
                                                                '3^2$), kurangkan dengan 0,8 m, lalu cari jarak bawah '
                                                                'baru.',
                                                        'category': 'reguler'},
                                                    {   'category': 'nusantara',
                                                        'level': 'Nusantara',
                                                        'title': '🏛️ Rancang Bangun Layar Tanja Perahu Layar Pinisi',
                                                        'cultural_context': 'Perahu Layar Pinisi adalah mahakarya '
                                                                            'pelaut suku Bugis-Makassar di Bulukumba, '
                                                                            'Sulawesi Selatan, yang ditetapkan sebagai '
                                                                            'Warisan Budaya Takbenda Dunia oleh '
                                                                            'UNESCO. Ketangguhan Pinisi mengarungi '
                                                                            'samudera bertumpu pada tiang layar agung '
                                                                            'dan tali temali layar penyeimbang '
                                                                            'segitiga siku-siku.',
                                                        'question': 'Pada tiang layar utama perahu Pinisi setinggi 12 '
                                                                    'meter dari dek kapal, dipasang tali baja pengikat '
                                                                    'ke ujung buritan kapal yang berjarak 9 meter dari '
                                                                    'pangkal tiang. Berapakah panjang minimum kawat '
                                                                    'baja penahan tiang tersebut yang membentuk sisi '
                                                                    'miring segitiga siku-siku?',
                                                        'hint': 'Gunakan Teorema Pythagoras: $c = \\sqrt{a^2 + b^2}$, '
                                                                'dengan $a = 12\\text{ m}$ dan $b = 9\\text{ m}$.'},
                                                    {   'category': 'akm',
                                                        'level': 'AKM Numerasi',
                                                        'title': '📊 AKM: Tangga Darurat Evakuasi Kebakaran Gedung',
                                                        'akm_stimulus': 'Spesifikasi Standar Keselamatan Damkar:\n'
                                                                        '- Jendela lantai 2 berada pada ketinggian 8 '
                                                                        'meter dari permukaan tanah.\n'
                                                                        '- Tangga darurat harus dipasang dengan jarak '
                                                                        'kaki tangga 6 meter dari dinding gedung agar '
                                                                        'sudut kemiringan tangga stabil dan aman '
                                                                        'didaki.',
                                                        'question': 'Berapakah panjang tangga darurat minimal yang '
                                                                    'harus disiapkan tim pemadam kebakaran? Jika mobil '
                                                                    'damkar memiliki tangga teleskopik 12 meter, '
                                                                    'apakah tangga tersebut mencukupi?',
                                                        'hint': 'Terapkan dalil Pythagoras dengan tinggi 8 m dan jarak '
                                                                'alas 6 m. Hitung sisi miring $c = \\sqrt{8^2 + '
                                                                '6^2}$.'}]},
                                {   'id': 'fase_d_aritmatika_sosial',
                                    'name': 'Aritmatika Sosial (Untung, Rugi, Diskon & Pajak)',
                                    'sample_problem': 'Baju seharga Rp200.000 mendapat diskon 25%. Berapakah uang yang '
                                                      'harus dibayar kasir?',
                                    'problems': [   {   'level': 'Mudah',
                                                        'title': 'Menghitung Potongan Diskon',
                                                        'question': 'Sebuah jaket seharga Rp200.000 mendapatkan diskon '
                                                                    'sebesar 25%. Berapakah uang yang harus dibayar '
                                                                    'pembeli?',
                                                        'hint': 'Hitung potongan harga: $25\\% \\times 200.000$, lalu '
                                                                'kurangkan dari harga awal.',
                                                        'category': 'reguler'},
                                                    {   'level': 'Sedang',
                                                        'title': 'Persentase Keuntungan Pedagang',
                                                        'question': 'Pak Joko membeli sepeda bekas seharga Rp800.000. '
                                                                    'Setelah diperbaiki dengan biaya Rp100.000, sepeda '
                                                                    'tersebut dijual laku Rp1.080.000. Berapa persen '
                                                                    'keuntungan yang diperoleh Pak Joko?',
                                                        'hint': 'Hitung modal total (beli + perbaikan), cari untung '
                                                                '(jual - modal), lalu hitung '
                                                                '$\\frac{\\text{untung}}{\\text{modal}} \\times '
                                                                '100\\%$.',
                                                        'category': 'reguler'},
                                                    {   'level': 'HOTS',
                                                        'title': 'Bunga Tunggal Tabungan Bank',
                                                        'question': 'Dina menabung uang sebesar Rp2.000.000 di bank '
                                                                    'dengan suku bunga tunggal 6% per tahun. Berapa '
                                                                    'total saldo tabungan Dina setelah 9 bulan?',
                                                        'hint': 'Bunga $= \\text{Modal} \\times \\text{Suku Bunga} '
                                                                '\\times \\frac{\\text{Bulan}}{12}$.',
                                                        'category': 'reguler'},
                                                    {   'category': 'nusantara',
                                                        'level': 'Nusantara',
                                                        'title': '🏛️ Transaksi Perahu Jukung di Pasar Terapung Lok '
                                                                 'Baintan',
                                                        'cultural_context': 'Pasar Terapung Lok Baintan di Sungai '
                                                                            'Martapura, Kalimantan Selatan, telah '
                                                                            'berlangsung sejak zaman Kesultanan '
                                                                            'Banjar. Para pedagang wanita (acil-acil) '
                                                                            'menjajakan hasil bumi segar menggunakan '
                                                                            'perahu jukung tradisional.',
                                                        'question': 'Seorang acil pedagang buah membeli 4 peti jeruk '
                                                                    'purut Banjar dengan bruto masing-masing 50 kg dan '
                                                                    'tara 4%. Harga beli seluruhnya Rp1.152.000. Jika '
                                                                    'ia menjual jeruk dengan harga Rp8.000 per kg '
                                                                    'neto, berapa persentase keuntungan yang ia '
                                                                    'peroleh?',
                                                        'hint': 'Cari neto per peti: $50\\text{ kg} - (4\\% \\times '
                                                                '50\\text{ kg})$. Kalikan 4 peti untuk total neto, '
                                                                'lalu cari total penjualan dan selisih untung terhadap '
                                                                'harga beli.'},
                                                    {   'category': 'akm',
                                                        'level': 'AKM Numerasi',
                                                        'title': '📊 AKM: Perbandingan Promo Marketplace Belanja '
                                                                 'Sekolah',
                                                        'akm_stimulus': 'Dua Toko Buku Online menawarkan promo awal '
                                                                        'tahun ajaran baru:\n'
                                                                        '- Toko Cerdas: Diskon 25% langsung untuk '
                                                                        'semua barang.\n'
                                                                        '- Toko Pintar: Beli 2 gratis 1 untuk item '
                                                                        'seharga sama.\n'
                                                                        'Doni ingin membeli 3 buah tas sekolah yang '
                                                                        'harga satuannya Rp160.000.',
                                                        'question': 'Berapa total uang yang harus dibayar Doni di Toko '
                                                                    'Cerdas dan di Toko Pintar? Toko manakah yang '
                                                                    'memberikan penawaran paling hemat, dan berapa '
                                                                    'selisih penghematannya?',
                                                        'hint': 'Hitung harga 3 tas di Toko Cerdas dengan diskon 25% '
                                                                '($3 \\times 160.000 \\times 0,75$). Di Toko Pintar, '
                                                                'jika beli 3, ia hanya membayar 2 tas ($2 \\times '
                                                                '160.000$). Bandingkan keduanya.'}]},
                                {   'id': 'fase_d_peluang',
                                    'name': 'Peluang Teoretik & Empirik (Dadu & Koin)',
                                    'sample_problem': 'Pada pelemparan satu buah dadu bermata 6, berapakah peluang '
                                                      'munculnya mata dadu prima?',
                                    'problems': [   {   'level': 'Mudah',
                                                        'title': 'Peluang Mata Dadu Prima',
                                                        'question': 'Pada pelemparan sebuah dadu bersisi 6, berapakah '
                                                                    'peluang munculnya mata dadu bilangan prima?',
                                                        'hint': 'Mata dadu adalah $\\{1, 2, 3, 4, 5, 6\\}$. Angka '
                                                                'primanya adalah 2, 3, dan 5.',
                                                        'category': 'reguler'},
                                                    {   'level': 'Sedang',
                                                        'title': 'Peluang Pelemparan Dua Keping Koin',
                                                        'question': 'Dua keping uang koin dilempar bersamaan sekali. '
                                                                    'Tentukan peluang munculnya minimal satu sisi '
                                                                    'Angka (A)!',
                                                        'hint': 'Ruang sampelnya adalah $\\{AA, AG, GA, GG\\}$. '
                                                                'Manakah titik sampel yang memiliki minimal satu A?',
                                                        'category': 'reguler'},
                                                    {   'level': 'HOTS',
                                                        'title': 'Mengambil Bola dari Dalam Kantong',
                                                        'question': 'Dalam sebuah kantong terdapat 5 kelereng merah, 4 '
                                                                    'kelereng kuning, dan 3 kelereng biru. Diambil '
                                                                    'satu kelereng secara acak. Berapakah peluang '
                                                                    'terambil kelereng yang BUKAN berwarna kuning?',
                                                        'hint': 'Peluang bukan kuning $= 1 - P(\\text{kuning})$ atau '
                                                                'hitung jumlah kelereng merah ditambah biru dibagi '
                                                                'total.',
                                                        'category': 'reguler'},
                                                    {   'category': 'nusantara',
                                                        'level': 'Nusantara',
                                                        'title': '🏛️ Kantong Lurik Kelereng Permainan Tradisional '
                                                                 'Gundu',
                                                        'cultural_context': 'Gundu (kelereng) adalah permainan rakyat '
                                                                            'anak-anak nusantara. Kelereng biasa '
                                                                            'disimpan dalam kantong kain lurik '
                                                                            'tradisional berbahan tenun katun motif '
                                                                            'garis khas Klaten dan Yogyakarta.',
                                                        'question': 'Di dalam sebuah kantong lurik terdapat 6 kelereng '
                                                                    'putih susu, 4 kelereng belang katak hijau, dan 2 '
                                                                    'kelereng kristal bening. Jika Budi mengambil 1 '
                                                                    'kelereng secara acak tanpa melihat, berapakah '
                                                                    'peluang teoretik terambilnya kelereng belang '
                                                                    'katak hijau?',
                                                        'hint': 'Peluang adalah perbandingan titik sampel terhadap '
                                                                'ruang sampel: $P(A) = \\frac{n(A)}{n(S)}$. Total '
                                                                'kelereng $n(S) = 6 + 4 + 2$.'},
                                                    {   'category': 'akm',
                                                        'level': 'AKM Numerasi',
                                                        'title': '📊 AKM: Peluang Cuaca Hujan BMKG & Panen Padi',
                                                        'akm_stimulus': 'Prakiraan Cuaca Stasiun Klimatologi BMKG Jawa '
                                                                        'Tengah:\n'
                                                                        'Dari catatan 30 hari selama bulan November:\n'
                                                                        '- Hari Hujan: 18 hari\n'
                                                                        '- Hari Berawan: 8 hari\n'
                                                                        '- Hari Cerah Berawan: 4 hari',
                                                        'question': 'Berapakah peluang empirik terjadinya hari hujan '
                                                                    'pada bulan tersebut? Jika kelompok tani '
                                                                    'memerlukan 5 hari cerah berturut-turut untuk '
                                                                    'menjemur gabah, apakah peluang hari hujan lebih '
                                                                    'besar dari peluang hari tidak hujan?',
                                                        'hint': 'Peluang hari hujan adalah $\\frac{18}{30} = '
                                                                '\\frac{3}{5} = 60\\%$. Bandingkan dengan peluang hari '
                                                                'tidak hujan ($12/30 = 40\\%$).'}]}]},
    'fase_e': {   'code': 'Fase E',
                  'grades': 'Kelas 10 SMA',
                  'title': 'Eksponen, Persamaan Kuadrat, Vektor & Trigonometri',
                  'description': 'Eksponen dan bentuk akar, persamaan dan fungsi kuadrat, sistem persamaan linear tiga '
                                 'variabel (SPLTV), vektor di R2, dan trigonometri dasar segitiga siku-siku.',
                  'topics': [   {   'id': 'fase_e_persamaan_kuadrat',
                                    'name': 'Persamaan Kuadrat & Pemfaktoran',
                                    'sample_problem': 'Tentukan akar-akar penyelesaian dari persamaan kuadrat: x^2 - '
                                                      '5x + 6 = 0',
                                    'problems': [   {   'level': 'Mudah',
                                                        'title': 'Pemfaktoran Persamaan Kuadrat Sederhana',
                                                        'question': 'Tentukan akar-akar penyelesaian dari persamaan '
                                                                    'kuadrat $x^2 - 5x + 6 = 0$ menggunakan '
                                                                    'pemfaktoran!',
                                                        'hint': 'Cari dua angka yang jika dikalikan bernilai $+6$ dan '
                                                                'jika dijumlahkan bernilai $-5$.',
                                                        'category': 'reguler'},
                                                    {   'level': 'Sedang',
                                                        'title': 'Rumus Kuadratis (Rumus ABC)',
                                                        'question': 'Gunakan rumus abc $x_{1,2} = \\frac{-b \\pm '
                                                                    '\\sqrt{b^2 - 4ac}}{2a}$ untuk mencari akar dari '
                                                                    'persamaan $2x^2 + 5x - 3 = 0$!',
                                                        'hint': 'Tentukan nilai $a = 2$, $b = 5$, dan $c = -3$, lalu '
                                                                'hitung diskriminan $D = b^2 - 4ac$.',
                                                        'category': 'reguler'},
                                                    {   'level': 'HOTS',
                                                        'title': 'Sifat Akar Diskriminan Persamaan Kuadrat',
                                                        'question': 'Tentukan nilai konstanta $k$ agar persamaan '
                                                                    'kuadrat $x^2 + (k - 1)x + 9 = 0$ memiliki dua '
                                                                    'akar real yang kembar (sama)!',
                                                        'hint': 'Syarat memiliki dua akar real kembar adalah nilai '
                                                                'diskriminan bernilai nol ($D = b^2 - 4ac = 0$).',
                                                        'category': 'reguler'},
                                                    {   'category': 'nusantara',
                                                        'level': 'Nusantara',
                                                        'title': '🏛️ Lintasan Peluru Meriam Benteng Rotterdam Makassar',
                                                        'cultural_context': 'Benteng Fort Rotterdam (Benteng Ujung '
                                                                            'Pandang) adalah benteng peninggalan '
                                                                            'Kerajaan Gowa-Tallo abad ke-16. Meriam '
                                                                            'kuno di benteng ini mengilustrasikan '
                                                                            'lintasan parabola balistik fisika dan '
                                                                            'matematika kuadrat.',
                                                        'question': 'Sebuah uji peluncuran replika meriam bersejarah '
                                                                    'menghasilkan lintasan ketinggian $h(t) = -5t^2 + '
                                                                    '40t$, di mana $h$ adalah tinggi dalam meter dan '
                                                                    '$t$ adalah waktu dalam detik. Berapa detik waktu '
                                                                    'yang dibutuhkan peluru meriam sejak ditembakkan '
                                                                    'hingga mendarat kembali di permukaan tanah ($h = '
                                                                    '0$)?',
                                                        'hint': 'Faktorkan persamaan kuadrat $-5t^2 + 40t = 0 '
                                                                '\\rightarrow -5t(t - 8) = 0$. Temukan nilai $t$ '
                                                                'selain saat $t = 0$.'},
                                                    {   'category': 'akm',
                                                        'level': 'AKM Numerasi',
                                                        'title': '📊 AKM: Lintasan Peluncuran Roket Air Festival STEM',
                                                        'akm_stimulus': 'Kompetisi Roket Air Sains Pelajar Nasional:\n'
                                                                        'Lintasan ketinggian roket air diluncurkan '
                                                                        'dari permukaan tanah mengikuti persamaan '
                                                                        'kuadrat:\n'
                                                                        '$h(t) = -5t^2 + 30t$\n'
                                                                        'di mana $h$ adalah ketinggian dalam meter dan '
                                                                        '$t$ adalah waktu dalam detik.',
                                                        'question': 'Berapakah ketinggian maksimum yang dapat dicapai '
                                                                    'roket air tersebut dan pada detik ke berapakah '
                                                                    'roket mencapai titik puncak?',
                                                        'hint': 'Titik puncak kuadrat terjadi pada $t_p = '
                                                                '-\\frac{b}{2a} = -\\frac{30}{2(-5)} = 3$ detik. '
                                                                'Masukkan $t = 3$ ke rumus fungsi untuk mencari '
                                                                'ketinggian maksimum.'}]},
                                {   'id': 'fase_e_eksponen',
                                    'name': 'Sifat-Sifat Eksponen & Merasionalkan Bentuk Akar',
                                    'sample_problem': 'Sederhanakan bentuk: (a^3 * b^-2)^2 / (a^-1 * b^4)',
                                    'problems': [   {   'level': 'Mudah',
                                                        'title': 'Sifat Perkalian & Pembagian Pangkat',
                                                        'question': 'Sederhanakan bentuk eksponen: $\\frac{x^5 \\cdot '
                                                                    'x^3}{x^4}$ ke dalam bentuk pangkat paling '
                                                                    'sederhana!',
                                                        'hint': 'Ingat rumus: $x^m \\cdot x^n = x^{m+n}$ dan '
                                                                '$\\frac{x^m}{x^n} = x^{m-n}$.',
                                                        'category': 'reguler'},
                                                    {   'level': 'Sedang',
                                                        'title': 'Penyederhanaan Pangkat Campuran',
                                                        'question': 'Sederhanakan bentuk aljabar: $\\frac{(a^3 '
                                                                    'b^{-2})^2}{a^{-1} b^4}$!',
                                                        'hint': 'Buka tanda kurung luar dengan mengalikan eksponennya: '
                                                                '$a^{3 \\cdot 2} b^{-2 \\cdot 2}$, lalu bagi dengan '
                                                                'penyebut.',
                                                        'category': 'reguler'},
                                                    {   'level': 'HOTS',
                                                        'title': 'Merasionalkan Penyebut Bentuk Akar',
                                                        'question': 'Rasionalkan penyebut pecahan bentuk akar berikut: '
                                                                    '$\\frac{6}{\\sqrt{5} - \\sqrt{2}}$!',
                                                        'hint': 'Kalikan pembilang dan penyebut dengan bentuk sekawan: '
                                                                '$\\frac{\\sqrt{5} + \\sqrt{2}}{\\sqrt{5} + '
                                                                '\\sqrt{2}}$.',
                                                        'category': 'reguler'},
                                                    {   'category': 'nusantara',
                                                        'level': 'Nusantara',
                                                        'title': '🏛️ Fermentasi Pewarna Alami Tenun Ikat NTT',
                                                        'cultural_context': 'Kain Tenun Ikat Nusa Tenggara Timur '
                                                                            '(seperti tenun Sumba dan Rote) '
                                                                            'menggunakan pewarna alami daun tarum '
                                                                            '(indigofera) dan akar mengkudu. '
                                                                            'Konsentrasi zat warna berfermentasi '
                                                                            'secara eksponensial mengikuti waktu '
                                                                            'perendaman.',
                                                        'question': 'Intensitas zat warna biru indigofera meluruh '
                                                                    'selama proses oksidasi udara mengikuti rumus: '
                                                                    '$I(t) = I_0 \\cdot 2^{-\\frac{t}{4}}$ dengan $t$ '
                                                                    'dalam hari. Berapakah nilai fraksi intensitas '
                                                                    'warna yang tersisa setelah 8 hari ($t=8$) '
                                                                    'dibandingkan intensitas mula-mula $I_0$?',
                                                        'hint': 'Masukkan nilai $t = 8$ ke dalam eksponen: '
                                                                '$2^{-\\frac{8}{4}} = 2^{-2} = \\frac{1}{2^2}$.'},
                                                    {   'category': 'akm',
                                                        'level': 'AKM Numerasi',
                                                        'title': '📊 AKM: Pertumbuhan Kultur Bakteri Probiotik Yoghurt',
                                                        'akm_stimulus': 'Laboratorium Bioteknologi Pangan Sekolah:\n'
                                                                        'Jumlah populasi bakteri menguntungkan '
                                                                        '*Lactobacillus bulgaricus* dalam fermentasi '
                                                                        'yoghurt membelah diri menjadi 2 kali lipat '
                                                                        'setiap 30 menit (0,5 jam) pada suhu optimal:\n'
                                                                        '$N(t) = N_0 \\cdot 2^{2t}$\n'
                                                                        'di mana $t$ adalah waktu dalam jam dan $N_0$ '
                                                                        'adalah populasi awal.',
                                                        'question': 'Jika pada awal kultur terdapat 1.000 bakteri '
                                                                    '($N_0 = 1.000$), berapa banyak bakteri yang '
                                                                    'terbentuk setelah 2 jam ($t = 2$)?',
                                                        'hint': 'Hitung pangkatnya: $2^{2 \\times 2} = 2^4 = 16$. '
                                                                'Kalikan dengan populasi awal $1.000$.'}]},
                                {   'id': 'fase_e_trigonometri',
                                    'name': 'Trigonometri Dasar Segitiga Siku-Siku (Sin, Cos, Tan)',
                                    'sample_problem': 'Jika sin A = 3/5 pada segitiga siku-siku lancip, berapakah '
                                                      'nilai cos A dan tan A?',
                                    'problems': [   {   'level': 'Mudah',
                                                        'title': 'Definisi Sudut Perbandingan Trigonometri',
                                                        'question': 'Pada segitiga siku-siku, apakah perbandingan sisi '
                                                                    'yang menyatakan nilai $\\sin \\theta$, $\\cos '
                                                                    '\\theta$, dan $\\tan \\theta$?',
                                                        'hint': 'Ingat jembatan keledai: Sin-Demi (Depan/Miring), '
                                                                'Cos-Sami (Samping/Miring), Tan-Desa (Depan/Samping).',
                                                        'category': 'reguler'},
                                                    {   'level': 'Sedang',
                                                        'title': 'Mencari Nilai Cosinus dan Tangen',
                                                        'question': 'Jika $\\sin A = \\frac{3}{5}$ pada sudut lancip '
                                                                    '$A$, tentukan nilai dari $\\cos A$ dan $\\tan A$!',
                                                        'hint': 'Sisi depan = 3, sisi miring = 5. Cari sisi samping '
                                                                'menggunakan Pythagoras ($5^2 - 3^2$).',
                                                        'category': 'reguler'},
                                                    {   'level': 'HOTS',
                                                        'title': 'Mengukur Tinggi Tiang Bendera dari Kejauhan',
                                                        'question': 'Seorang siswa dengan tinggi 1,6 meter berdiri '
                                                                    'sejauh 12 meter dari kaki tiang bendera. Ia '
                                                                    'memandang puncak tiang dengan sudut elevasi '
                                                                    '$45^\\circ$. Berapakah tinggi tiang bendera '
                                                                    'tersebut? (Gunakan $\\tan 45^\\circ = 1$)',
                                                        'hint': 'Tinggi tiang = Tinggi siswa $+$ (Jarak $\\times \\tan '
                                                                '45^\\circ$).',
                                                        'category': 'reguler'},
                                                    {   'category': 'nusantara',
                                                        'level': 'Nusantara',
                                                        'title': '🏛️ Sudut Elevasi Gonjong Rumah Gadang Minangkabau',
                                                        'cultural_context': 'Rumah Gadang khas Minangkabau, Sumatera '
                                                                            'Barat, memiliki atap melengkung '
                                                                            'menyerupai tanduk kerbau berujung runcing '
                                                                            'yang disebut Gonjong. Kelengkungan atap '
                                                                            'ini mencerminkan falsafah alam takambang '
                                                                            'jadi guru serta ketahanan terhadap curah '
                                                                            'hujan tropis yang tinggi.',
                                                        'question': 'Seorang siswa berdiri pada jarak horizontal 12 '
                                                                    'meter dari kaki dinding Rumah Gadang. Dengan '
                                                                    'menggunakan klinometer pada ketinggian mata 1,6 '
                                                                    'meter dari tanah, ia mengamati puncak salah satu '
                                                                    'gonjong dengan sudut elevasi $45^\\circ$. '
                                                                    'Berapakah perkiraan tinggi puncak gonjong Rumah '
                                                                    'Gadang tersebut dari permukaan tanah? (Gunakan '
                                                                    '$\\tan 45^\\circ = 1$)',
                                                        'hint': 'Gunakan perbandingan tangen: $\\tan 45^\\circ = '
                                                                '\\frac{\\text{tinggi relatif}}{12\\text{ m}}$. Tinggi '
                                                                'total adalah tinggi relatif ditambah tinggi mata '
                                                                'siswa ($1,6\\text{ m}$).'},
                                                    {   'category': 'akm',
                                                        'level': 'AKM Numerasi',
                                                        'title': '📊 AKM: Pengukuran Ketinggian Tiang Pemancar Sinyal '
                                                                 '4G',
                                                        'akm_stimulus': 'Pengukuran Sinyal BTS Daerah Terluar:\n'
                                                                        '- Pengamat A berada di barat tiang dengan '
                                                                        'jarak 30 meter melihat puncak tiang dengan '
                                                                        'sudut elevasi $60^\\circ$.\n'
                                                                        '- Pengamat B berada di timur tiang segaris '
                                                                        'dengan pengamat A.\n'
                                                                        '- Data trigonometri: $\\tan 60^\\circ = '
                                                                        '\\sqrt{3} \\approx 1,732$.',
                                                        'question': 'Berapakah tinggi tiang BTS pemancar tersebut? '
                                                                    'Jika pengamat B melihat puncak dengan sudut '
                                                                    'elevasi $30^\\circ$, berapakah jarak pengamat B '
                                                                    'ke kaki tiang pemancar?',
                                                        'hint': 'Hitung tinggi tiang: $h = 30 \\times \\tan 60^\\circ '
                                                                '= 30\\sqrt{3}\\text{ m}$. Lalu gunakan $\\tan '
                                                                '30^\\circ = \\frac{h}{\\text{jarak B}}$ untuk mencari '
                                                                'jarak pengamat B.'}]},
                                {   'id': 'fase_e_fungsi_kuadrat',
                                    'name': 'Karakteristik Fungsi Kuadrat (Parabola & Titik Puncak)',
                                    'sample_problem': 'Tentukan titik puncak dan sumbu simetri dari fungsi kuadrat '
                                                      'f(x) = x^2 - 4x - 5',
                                    'problems': [   {   'level': 'Mudah',
                                                        'title': 'Sumbu Simetri Parabola',
                                                        'question': 'Tentukan persamaan sumbu simetri dari grafik '
                                                                    'fungsi kuadrat $f(x) = x^2 - 6x + 8$!',
                                                        'hint': 'Rumus sumbu simetri adalah $x = -\\frac{b}{2a}$.',
                                                        'category': 'reguler'},
                                                    {   'level': 'Sedang',
                                                        'title': 'Titik Puncak (Titik Ekstrim)',
                                                        'question': 'Tentukan koordinat titik puncak $(x_p, y_p)$ dari '
                                                                    'fungsi kuadrat $f(x) = x^2 - 4x - 5$!',
                                                        'hint': 'Cari nilai $x_p = -\\frac{b}{2a}$, lalu masukkan '
                                                                'nilai $x_p$ tersebut ke dalam fungsi untuk '
                                                                'mendapatkan $y_p$.',
                                                        'category': 'reguler'},
                                                    {   'level': 'HOTS',
                                                        'title': 'Tinggi Maksimum Peluru (Aplikasi Fisika)',
                                                        'question': 'Sebuah roket air ditembakkan ke atas dengan '
                                                                    'persamaan lintasan ketinggian $h(t) = 40t - 5t^2$ '
                                                                    '(dalam meter, $t$ dalam detik). Berapakah tinggi '
                                                                    'maksimum yang dapat dicapai roket tersebut?',
                                                        'hint': 'Tinggi maksimum tercapai saat titik puncak: $t = '
                                                                '-\\frac{b}{2a}$, lalu substitusikan ke $h(t)$.',
                                                        'category': 'reguler'},
                                                    {   'category': 'akm',
                                                        'level': 'AKM Numerasi',
                                                        'title': '📊 AKM: Daya Output Panel Surya (PLTS Atap)',
                                                        'akm_stimulus': 'Model Daya Output Panel Surya Sekolah:\n'
                                                                        'Daya listrik $P$ (dalam Watt) yang dihasilkan '
                                                                        'panel surya sepanjang siang hari (pukul $t$ '
                                                                        'dari jam 06.00 hingga 18.00) dimodelkan '
                                                                        'dengan fungsi kuadrat:\n'
                                                                        '$P(t) = -20(t - 12)^2 + 720$\n'
                                                                        'di mana $t$ adalah waktu dalam jam (06.00 s.d '
                                                                        '18.00).',
                                                        'question': 'Pada pukul berapakah daya listrik yang dihasilkan '
                                                                    'panel surya mencapai titik maksimum, dan berapa '
                                                                    'Watt daya maksimum tersebut? Berapakah daya yang '
                                                                    'dihasilkan pada pukul 09.00 pagi?',
                                                        'hint': 'Bentuk puncak kuadrat $P(t) = a(t - h)^2 + k$ '
                                                                'memiliki titik maksimum di $t = h$ dengan nilai '
                                                                'maksimum $k$. Masukkan $t = 9$ ke rumus untuk jam '
                                                                '09.00.'},
                                                    {   'category': 'nusantara',
                                                        'level': 'Nusantara',
                                                        'title': '🏛️ Bentuk Parabola Gerbang Candi Bentar Bali',
                                                        'cultural_context': 'Candi Bentar adalah gapura belah khas '
                                                                            'arsitektur Bali dan Jawa Timur yang '
                                                                            'membatasi pelataran pura atau keraton. '
                                                                            'Bentuk lekukan gerbang simetris '
                                                                            'mencerminkan harmoni kosmis dan kurva '
                                                                            'fungsi kuadrat simetris sempurna.',
                                                        'question': 'Lengkungan pintu masuk sebuah replika gerbang '
                                                                    'adat dapat dimodelkan dengan fungsi kuadrat $f(x) '
                                                                    '= -x^2 + 6x$, di mana $x$ adalah jarak horizontal '
                                                                    '(dalam meter) dan $f(x)$ adalah tinggi gerbang '
                                                                    '(dalam meter). Tentukan tinggi puncak maksimum '
                                                                    'gerbang tersebut!',
                                                        'hint': 'Titik puncak fungsi kuadrat $f(x) = ax^2 + bx + c$ '
                                                                'berada pada $x_p = -\\frac{b}{2a}$. Hitung $x_p$ lalu '
                                                                'substitusikan ke fungsi $f(x)$.'}]},
                                {   'id': 'fase_e_barisan_deret',
                                    'name': 'Barisan & Deret Aritmatika serta Geometri',
                                    'sample_problem': 'Diketahui suku ke-3 barisan aritmatika adalah 11 dan suku ke-8 '
                                                      'adalah 26. Tentukan suku ke-20!',
                                    'problems': [   {   'level': 'Mudah',
                                                        'title': 'Menentukan Beda Barisan Aritmatika',
                                                        'question': 'Diberikan barisan aritmatika: 4, 7, 10, 13, ... '
                                                                    'Berapakah beda ($b$) barisan tersebut dan '
                                                                    'berapakah suku ke-10 ($U_{10}$)?',
                                                        'hint': 'Beda $b = U_2 - U_1$. Rumus suku ke-$n$ adalah $U_n = '
                                                                'a + (n-1)b$.',
                                                        'category': 'reguler'},
                                                    {   'level': 'Sedang',
                                                        'title': 'Mencari Rumus Suku ke-n dari Dua Suku Diketahui',
                                                        'question': 'Diketahui suku ke-3 suatu barisan aritmatika '
                                                                    'adalah 11 dan suku ke-8 adalah 26. Tentukan nilai '
                                                                    'suku pertama ($a$) dan suku ke-20 ($U_{20}$)!',
                                                        'hint': 'Buat persamaan: $a + 2b = 11$ dan $a + 7b = 26$, lalu '
                                                                'eliminasi untuk menemukan nilai $b$ dan $a$.',
                                                        'category': 'reguler'},
                                                    {   'level': 'HOTS',
                                                        'title': 'Deret Geometri Pembelahan Bakteri',
                                                        'question': 'Setiap bakteri membelah diri menjadi 2 setiap 20 '
                                                                    'menit. Jika mula-mula ada 15 bakteri, berapakah '
                                                                    'jumlah bakteri setelah 2 jam?',
                                                        'hint': 'Dalam 2 jam (120 menit) ada berapa kali pembelahan '
                                                                '($n$)? Gunakan rumus barisan geometri $U_n = a \\cdot '
                                                                'r^{n}$.',
                                                        'category': 'reguler'},
                                                    {   'category': 'nusantara',
                                                        'level': 'Nusantara',
                                                        'title': '🏛️ Barisan Undakan Tingkatan Candi Borobudur',
                                                        'cultural_context': 'Candi Borobudur di Magelang dibangun pada '
                                                                            'abad ke-8 oleh Dinasti Syailendra. '
                                                                            'Struktur bangunannya terdiri atas 3 '
                                                                            'tingkatan filosofi Buddha: Kamadhatu '
                                                                            '(kaki candi), Rupadhatu (tubuh candi '
                                                                            'berupa 5 teras persegi), dan Arupadhatu '
                                                                            '(puncak candi berupa 3 teras melingkar '
                                                                            'bertabur stupa berlubang).',
                                                        'question': 'Pada tiga teras melingkar Arupadhatu, jumlah '
                                                                    'stupa berlubang pada masing-masing teras '
                                                                    'membentuk barisan aritmatika: teras pertama '
                                                                    'berisi 32 stupa, teras kedua berisi 24 stupa, dan '
                                                                    'teras ketiga berisi 16 stupa. Berapakah beda '
                                                                    'barisan tersebut, dan berapa total seluruh stupa '
                                                                    'berlubang pada ketiga teras Arupadhatu tersebut?',
                                                        'hint': 'Hitung beda barisan $b = U_2 - U_1$. Jumlah total '
                                                                'adalah $S_3 = U_1 + U_2 + U_3$.'},
                                                    {   'category': 'akm',
                                                        'level': 'AKM Numerasi',
                                                        'title': '📊 AKM: Perhitungan Investasi Tabungan Pendidikan '
                                                                 'Anak',
                                                        'akm_stimulus': 'Program Tabungan Rencana Pendidikan:\n'
                                                                        '- Setoran awal: Rp500.000 pada bulan ke-1.\n'
                                                                        '- Karena kenaikan pendapatan, orang tua '
                                                                        'menambah nominal setoran sebesar Rp50.000 '
                                                                        'setiap bulan berikutnya ($U_2 = Rp550.000, '
                                                                        'U_3 = Rp600.000,...$).',
                                                        'question': 'Berapakah besar setoran tabungan pada bulan '
                                                                    'ke-12? Berapakah total akumulasi uang tabungan '
                                                                    'yang terkumpul selama 1 tahun (12 bulan) pertama?',
                                                        'hint': 'Gunakan rumus suku ke-$n$ barisan aritmatika: $U_n = '
                                                                'a + (n - 1)b$ dan jumlah deret: $S_n = \\frac{n}{2}(a '
                                                                '+ U_n)$.'}]}]},
    'fase_f': {   'code': 'Fase F',
                  'grades': 'Kelas 11 - 12 SMA',
                  'title': 'Kalkulus, Matriks, Transformasi Geometri & Kombinatorika',
                  'description': 'Limit fungsi aljabar, turunan fungsi dan aplikasinya, integral aljabar, matriks dan '
                                 'determinan, transformasi geometri, permutasi/kombinasi, serta distribusi normal.',
                  'topics': [   {   'id': 'fase_f_limit',
                                    'name': 'Limit Fungsi Aljabar Mendekati Nilai Tertentu & Tak Hingga',
                                    'sample_problem': 'Tentukan nilai dari: lim_{x -> 3} (x^2 - 9) / (x - 3)',
                                    'problems': [   {   'level': 'Mudah',
                                                        'title': 'Limit Bentuk Tak Tentu 0/0 (Faktorisasi)',
                                                        'question': 'Tentukan nilai limit aljabar berikut: $\\lim_{x '
                                                                    '\\to 3} \\frac{x^2 - 9}{x - 3}$!',
                                                        'hint': 'Substitusi langsung menghasilkan $\\frac{0}{0}$. '
                                                                'Faktorkan pembilang selisih kuadrat: $(x - 3)(x + '
                                                                '3)$.',
                                                        'category': 'reguler'},
                                                    {   'level': 'Sedang',
                                                        'title': 'Limit Bentuk Akar Dikalikan Sekawan',
                                                        'question': 'Hitunglah nilai limit berikut: $\\lim_{x \\to 4} '
                                                                    '\\frac{x - 4}{\\sqrt{x} - 2}$!',
                                                        'hint': 'Kalikan pembilang dan penyebut dengan bentuk sekawan '
                                                                '$(\\sqrt{x} + 2)$.',
                                                        'category': 'reguler'},
                                                    {   'level': 'HOTS',
                                                        'title': 'Limit Menuju Tak Hingga',
                                                        'question': 'Tentukan nilai dari $\\lim_{x \\to \\infty} '
                                                                    '\\frac{4x^3 - 2x + 7}{2x^3 + 5x^2 - 1}$!',
                                                        'hint': 'Bagi semua suku dengan pangkat tertinggi ($x^3$), '
                                                                'atau amati perbandingan koefisien pangkat '
                                                                'tertingginya.',
                                                        'category': 'reguler'},
                                                    {   'category': 'akm',
                                                        'level': 'AKM Numerasi',
                                                        'title': '📊 AKM: Efektivitas Konsentrasi Obat dalam Plasma '
                                                                 'Darah',
                                                        'akm_stimulus': 'Farmakokinetik Medis Dosis Obat Pelajar:\n'
                                                                        'Konsentrasi obat $C(t)$ (dalam mg/liter) di '
                                                                        'dalam aliran darah seorang pasien $t$ jam '
                                                                        'setelah disuntikkan dimodelkan oleh rumus:\n'
                                                                        '$C(t) = \\frac{4t}{t^2 + 2}$',
                                                        'question': 'Berapakah konsentrasi obat saat $t = 1$ jam dan '
                                                                    '$t = 2$ jam? Berapakah konsentrasi obat dalam '
                                                                    'jangka waktu yang sangat lama ($t \\to \\infty$)? '
                                                                    'Tentukan nilai $\\lim_{t \\to \\infty} C(t)$!',
                                                        'hint': 'Hitung $C(1)$ dan $C(2)$ secara langsung. Untuk limit '
                                                                'tak hingga, bagi pembilang dan penyebut dengan '
                                                                'pangkat tertinggi $t^2$.'},
                                                    {   'category': 'nusantara',
                                                        'level': 'Nusantara',
                                                        'title': '🏛️ Kesetimbangan Suhu Kuali Gerabah Coto Makassar',
                                                        'cultural_context': 'Kuali tanah liat gerabah tradisional '
                                                                            '(Rampah) digunakan turun temurun untuk '
                                                                            'merebus kaldu Coto Makassar berjam-jam '
                                                                            'agar bumbu meresap sempurna dan suhu '
                                                                            'tetap stabil mendekati batas konstan.',
                                                        'question': 'Suhu kuah dalam kuali gerabah besar saat '
                                                                    'dipanaskan terus-menerus mengikuti fungsi waktu '
                                                                    '$T(t) = \\frac{98t^2 + 50}{t^2 + 2}$ ($t$ dalam '
                                                                    'jam). Berapakah suhu kesetimbangan kuah coto '
                                                                    'tersebut saat waktu perebusan berlangsung sangat '
                                                                    'lama ($t \\to \\infty$)? Hitung $\\lim_{t \\to '
                                                                    '\\infty} T(t)$!',
                                                        'hint': 'Untuk mencari limit menuju tak hingga dari fungsi '
                                                                'rasional berderajat sama, bagi koefisien pangkat '
                                                                'tertinggi $t^2$ pada pembilang dan penyebut.'}]},
                                {   'id': 'fase_f_turunan',
                                    'name': 'Turunan Fungsi Aljabar (Aturan Rantai & Aplikasi Ekstrim)',
                                    'sample_problem': "Tentukan turunan pertama f'(x) dari fungsi f(x) = (3x^2 - 5)^4",
                                    'problems': [   {   'level': 'Mudah',
                                                        'title': 'Aturan Pangkat Turunan Dasar',
                                                        'question': 'Jika $f(x) = 4x^3 - 5x^2 + 7x - 9$, tentukan '
                                                                    "turunan pertamanya $f'(x)$!",
                                                        'hint': 'Gunakan aturan dasar: turunan dari $a x^n$ adalah $a '
                                                                '\\cdot n \\cdot x^{n-1}$.',
                                                        'category': 'reguler'},
                                                    {   'level': 'Sedang',
                                                        'title': 'Aturan Rantai (Chain Rule)',
                                                        'question': 'Tentukan turunan pertama dari $f(x) = (3x^2 - '
                                                                    '5)^4$!',
                                                        'hint': "Misalkan $u = 3x^2 - 5$. Rumus aturan rantai: $f'(x) "
                                                                "= n(u)^{n-1} \\cdot u'$.",
                                                        'category': 'reguler'},
                                                    {   'level': 'HOTS',
                                                        'title': 'Aplikasi Turunan: Keuntungan Maksimum',
                                                        'question': 'Sebuah perusahaan memproduksi $x$ unit barang '
                                                                    'dengan biaya total $C(x) = 2x^2 - 40x + 500$ ribu '
                                                                    'rupiah. Tentukan berapa unit barang yang harus '
                                                                    'diproduksi agar biaya produksinya minimum!',
                                                        'hint': 'Biaya minimum tercapai saat turunan pertamanya '
                                                                "bernilai nol: $C'(x) = 0$.",
                                                        'category': 'reguler'},
                                                    {   'category': 'akm',
                                                        'level': 'AKM Numerasi',
                                                        'title': '📊 AKM: Laju Debit Aliran Air Bendungan Waduk '
                                                                 'Jatiluhur',
                                                        'akm_stimulus': 'Data Pemantauan Debit Air Waduk Jawa Barat:\n'
                                                                        'Volume air waduk $V(t)$ (dalam juta meter '
                                                                        'kubik) pada saat $t$ jam setelah badai hujan '
                                                                        'deras dapat dinyatakan dengan fungsi:\n'
                                                                        '$V(t) = 50 + 12t - 0,6t^2$\n'
                                                                        'untuk rentang waktu $0 \\le t \\le 10$ jam.',
                                                        'question': 'Berapakah laju perubahan volume air waduk (debit '
                                                                    'inflow/outflow) pada saat $t = 4$ jam dan $t = '
                                                                    '10$ jam? Kapan volume waduk mencapai titik '
                                                                    'tertinggi (kapasitas puncak)?',
                                                        'hint': "Laju perubahan adalah turunan pertama: $V'(t) = "
                                                                '\\frac{dV}{dt} = 12 - 1,2t$. Titik tertinggi terjadi '
                                                                "saat turunan pertama sama dengan nol ($V'(t) = 0$)."},
                                                    {   'category': 'nusantara',
                                                        'level': 'Nusantara',
                                                        'title': '🏛️ Optimalisasi Biaya Pengrajin Gerabah Kasongan',
                                                        'cultural_context': 'Desa Wisata Kasongan di Bantul, '
                                                                            'Yogyakarta, terkenal dengan kerajinan '
                                                                            'gerabah tanah liat bernilai seni tinggi '
                                                                            'yang diekspor ke berbagai negara di Eropa '
                                                                            'dan Asia.',
                                                        'question': 'Biaya produksi harian pembuatan $x$ unit guci '
                                                                    'gerabah Kasongan dimodelkan oleh fungsi $C(x) = '
                                                                    '2x^2 - 80x + 1.200$ (dalam ribuan rupiah). Berapa '
                                                                    'unit guci gerabah yang harus dibuat setiap hari '
                                                                    'agar biaya produksi total harian mencapai nilai '
                                                                    'minimum?',
                                                        'hint': 'Biaya minimum terjadi saat turunan pertama bernilai '
                                                                "nol: $C'(x) = 0$. Cari turunan dari $2x^2 - 80x$ lalu "
                                                                'tentukan nilai $x$.'}]},
                                {   'id': 'fase_f_integral',
                                    'name': 'Integral Tak Tentu & Integral Tentu Aljabar',
                                    'sample_problem': 'Hitunglah hasil dari integral tentu: int_{1}^{3} (3x^2 - 2x + '
                                                      '1) dx',
                                    'problems': [   {   'level': 'Mudah',
                                                        'title': 'Integral Tak Tentu Aljabar',
                                                        'question': 'Tentukan hasil dari $\\int (6x^2 - 4x + 5) \\, '
                                                                    'dx$!',
                                                        'hint': 'Rumus integral dasar: $\\int a x^n \\, dx = '
                                                                '\\frac{a}{n+1} x^{n+1} + C$.',
                                                        'category': 'reguler'},
                                                    {   'level': 'Sedang',
                                                        'title': 'Integral Tentu dengan Batas',
                                                        'question': 'Hitunglah nilai dari integral tentu: '
                                                                    '$\\int_{1}^{3} (3x^2 - 2x + 1) \\, dx$!',
                                                        'hint': 'Cari fungsi antiturunannya, lalu hitung $F(3) - '
                                                                'F(1)$.',
                                                        'category': 'reguler'},
                                                    {   'level': 'HOTS',
                                                        'title': 'Luas Daerah di Bawah Kurva',
                                                        'question': 'Tentukan luas daerah yang dibatasi oleh kurva $y '
                                                                    '= 3x^2$, sumbu $X$, dan garis batas $x = 0$ '
                                                                    'sampai $x = 2$!',
                                                        'hint': 'Luas daerah dinyatakan dengan integral tentu: $L = '
                                                                '\\int_{0}^{2} 3x^2 \\, dx$.',
                                                        'category': 'reguler'},
                                                    {   'category': 'akm',
                                                        'level': 'AKM Numerasi',
                                                        'title': '📊 AKM: Akumulasi Serapan Karbon Hutan Mangrove '
                                                                 'Pesisir',
                                                        'akm_stimulus': 'Riset Restorasi Mangrove Badan Restorasi '
                                                                        'Gambut dan Mangrove (BRGM):\n'
                                                                        'Laju serapan karbon dioksida oleh hutan '
                                                                        'mangrove muda $R(t)$ (dalam ton $CO_2$ per '
                                                                        'tahun) mengikuti kurva pertumbuhan:\n'
                                                                        '$R(t) = 3t + 2$\n'
                                                                        'di mana $t$ adalah usia hutan dalam tahun ($0 '
                                                                        '\\le t \\le 8$).',
                                                        'question': 'Berapakah total akumulasi karbon dioksida yang '
                                                                    'berhasil diserap oleh area mangrove tersebut dari '
                                                                    'tahun ke-2 hingga tahun ke-6?',
                                                        'hint': 'Gunakan integral tentu: $\\int_{2}^{6} (3t + 2) \\, '
                                                                'dt$. Tentukan anti-turunannya $\\left[\\frac{3}{2}t^2 '
                                                                '+ 2t\\right]_{2}^{6}$ lalu hitung nilai batas atas '
                                                                'dikurangi batas bawah.'},
                                                    {   'category': 'nusantara',
                                                        'level': 'Nusantara',
                                                        'title': '🏛️ Luas Ladang Adat Hutan Ulayat Suku Baduy',
                                                        'cultural_context': 'Masyarakat adat Kanekes (Suku Baduy) di '
                                                                            'Banten menjaga kelestarian hutan ulayat '
                                                                            'dengan membatasi perladangan berladang '
                                                                            'huma secara alami mengikuti kontur batas '
                                                                            'aliran sungai Ciujung.',
                                                        'question': 'Batas lahan huma adat di tepian aliran sungai '
                                                                    'dimodelkan oleh kurva parabola $y = 6x - x^2$ dan '
                                                                    'sumbu $x$ ($y=0$), dengan satuan dalam puluhan '
                                                                    'meter. Tentukan luas bidang lahan adat tersebut '
                                                                    'menggunakan integral tentu $\\int_{0}^{6} (6x - '
                                                                    'x^2) \\, dx$!',
                                                        'hint': 'Cari antiturunan dari $6x - x^2$: $\\left[3x^2 - '
                                                                '\\frac{1}{3}x^3\\right]_0^6$. Masukkan batas atas 6 '
                                                                'lalu kurangkan dengan batas bawah 0.'}]},
                                {   'id': 'fase_f_matriks',
                                    'name': 'Matriks: Operasi, Determinan & Invers Matriks 2x2',
                                    'sample_problem': 'Tentukan invers dari matriks A = [[4, 2], [3, 2]]',
                                    'problems': [   {   'level': 'Mudah',
                                                        'title': 'Determinan Matriks 2x2',
                                                        'question': 'Diberikan matriks $A = \\begin{pmatrix} 5 & 3 '
                                                                    '\\\\ 2 & 4 \\end{pmatrix}$. Tentukan nilai '
                                                                    'determinan dari matriks $A$!',
                                                        'hint': 'Rumus determinan matriks ordo 2x2 adalah $\\det(A) = '
                                                                'ad - bc$.',
                                                        'category': 'reguler'},
                                                    {   'level': 'Sedang',
                                                        'title': 'Invers Matriks 2x2',
                                                        'question': 'Tentukan invers dari matriks $A = '
                                                                    '\\begin{pmatrix} 4 & 2 \\\\ 3 & 2 '
                                                                    '\\end{pmatrix}$!',
                                                        'hint': 'Rumus invers: $A^{-1} = \\frac{1}{\\det(A)} '
                                                                '\\begin{pmatrix} d & -b \\\\ -c & a \\end{pmatrix}$.',
                                                        'category': 'reguler'},
                                                    {   'level': 'HOTS',
                                                        'title': 'Menyelesaikan Persamaan Matriks AX = B',
                                                        'question': 'Jika diketahui $\\begin{pmatrix} 3 & 1 \\\\ 5 & 2 '
                                                                    '\\end{pmatrix} \\begin{pmatrix} x \\\\ y '
                                                                    '\\end{pmatrix} = \\begin{pmatrix} 7 \\\\ 12 '
                                                                    '\\end{pmatrix}$, tentukan nilai $x$ dan $y$ '
                                                                    'menggunakan metode invers matriks!',
                                                        'hint': 'Bentuk $A X = B \\implies X = A^{-1} B$. Cari invers '
                                                                '$A$ terlebih dahulu, lalu kalikan dengan matriks '
                                                                'kolom $B$.',
                                                        'category': 'reguler'},
                                                    {   'category': 'nusantara',
                                                        'level': 'Nusantara',
                                                        'title': '🏛️ Transformasi Geometri Desain Motif Batik Parang '
                                                                 'Rusak',
                                                        'cultural_context': 'Motif Batik Parang Rusak diciptakan oleh '
                                                                            'Sultan Agung Hanyakrakusuma di Kerajaan '
                                                                            'Mataram Islam saat bersemedi di Pantai '
                                                                            'Selatan. Garis diagonal parang miring '
                                                                            'sebesar $45^\\circ$ berulang secara '
                                                                            'ritmis merefleksikan ombak samudra yang '
                                                                            'tak pernah berhenti menghantam karang, '
                                                                            'melambangkan keteguhan pantang menyerah.',
                                                        'question': 'Dalam pemodelan digital batik, sebuah titik '
                                                                    'ornamen $P(2, 3)$ pada motif parang '
                                                                    'ditransformasikan dengan translasi vektor $T = '
                                                                    '\\begin{pmatrix} 4 \\\\ 4 \\end{pmatrix}$ '
                                                                    'mengikuti pola lereng, kemudian dicerminkan '
                                                                    'terhadap garis $y = x$. Tentukan koordinat akhir '
                                                                    'titik ornamen hasil komposisi transformasi '
                                                                    'tersebut!',
                                                        'hint': "Lakukan translasi terlebih dahulu: $P' = (2+4, 3+4)$. "
                                                                'Lalu terapkan matriks pencerminan terhadap $y=x$, '
                                                                "yaitu menukar absis dan ordinat: $(x', y') "
                                                                "\\rightarrow (y', x')$."},
                                                    {   'category': 'akm',
                                                        'level': 'AKM Numerasi',
                                                        'title': '📊 AKM: Matriks Distribusi Stok Seragam Sekolah',
                                                        'akm_stimulus': 'Data Persediaan Seragam Koperasi Sekolah di '
                                                                        'Dua Cabang:\n'
                                                                        'Cabang A memiliki stok [50 kemeja, 40 '
                                                                        'celana/rok].\n'
                                                                        'Cabang B memiliki stok [30 kemeja, 35 '
                                                                        'celana/rok].\n'
                                                                        'Harga jual seragam: Kemeja = Rp75.000, '
                                                                        'Celana/Rok = Rp85.000.',
                                                        'question': 'Nyatakan stok cabang dalam matriks $S = '
                                                                    '\\begin{pmatrix} 50 & 40 \\\\ 30 & 35 '
                                                                    '\\end{pmatrix}$ dan matriks harga $H = '
                                                                    '\\begin{pmatrix} 75.000 \\\\ 85.000 '
                                                                    '\\end{pmatrix}$. Hitung perkalian matriks $S '
                                                                    '\\times H$ untuk menentukan total penerimaan '
                                                                    'masing-masing cabang!',
                                                        'hint': 'Lakukan perkalian baris kali kolom: untuk Cabang A '
                                                                '$(50 \\times 75.000) + (40 \\times 85.000)$.'}]},
                                {   'id': 'fase_f_kaidah_pencacahan',
                                    'name': 'Kaidah Pencacahan: Permutasi & Kombinasi',
                                    'sample_problem': 'Dari 8 orang calon pengurus OSIS, berapa banyak cara memilih '
                                                      'Ketua, Sekretaris, dan Bendahara?',
                                    'problems': [   {   'level': 'Mudah',
                                                        'title': 'Faktorial & Kaidah Perkalian',
                                                        'question': 'Berapakah nilai dari $\\frac{7!}{5!}$?',
                                                        'hint': 'Uraikan $7! = 7 \\times 6 \\times 5!$, lalu '
                                                                'sederhanakan dengan penyebut.',
                                                        'category': 'reguler'},
                                                    {   'level': 'Sedang',
                                                        'title': 'Permutasi Pemilihan Jabatan',
                                                        'question': 'Dari 8 orang kandidat pengurus OSIS, akan dipilih '
                                                                    '3 orang untuk menjabat sebagai Ketua, Sekretaris, '
                                                                    'dan Bendahara. Berapa banyak susunan pengurus '
                                                                    'yang dapat dibentuk?',
                                                        'hint': 'Karena jabatan memiliki urutan dan posisi yang '
                                                                'berbeda, gunakan Permutasi: $P(8, 3) = '
                                                                '\\frac{8!}{(8-3)!}$.',
                                                        'category': 'reguler'},
                                                    {   'level': 'HOTS',
                                                        'title': 'Kombinasi Pemilihan Tim Cerdas Cermat',
                                                        'question': 'Dari 10 siswa berprestasi (6 putra dan 4 putri), '
                                                                    'akan dipilih delegasi tim cerdas cermat yang '
                                                                    'terdiri dari 3 orang dengan syarat harus terdiri '
                                                                    'dari 2 putra dan 1 putri. Berapa banyak cara '
                                                                    'pemilihan tim tersebut?',
                                                        'hint': 'Gunakan Kombinasi: $C(6, 2) \\times C(4, 1)$.',
                                                        'category': 'reguler'},
                                                    {   'category': 'nusantara',
                                                        'level': 'Nusantara',
                                                        'title': '🏛️ Kombinatorika Pola Tabuhan Nada Gamelan Karawitan',
                                                        'cultural_context': 'Ansambel gamelan Jawa menggunakan laras '
                                                                            'Slendro (5 nada: ji, ro, lu, ma, nem) dan '
                                                                            'laras Pelog (7 nada: ji, ro, lu, pat, ma, '
                                                                            'nem, pi). Setiap gending memiliki susunan '
                                                                            'cengkok dan tabuhan nada penutup (gongan) '
                                                                            'yang memiliki kaidah estetika nada laras '
                                                                            'yang ketat.',
                                                        'question': 'Seorang pengrawit (pemain gamelan saron) hendak '
                                                                    'menyusun variasi melodi 4 ketukan penutup dari 5 '
                                                                    'nada laras Slendro. Jika nada pertama dan nada '
                                                                    'terakhir tidak boleh sama dan nada boleh berulang '
                                                                    'pada ketukan lainnya, ada berapa banyak '
                                                                    'kemungkinan susunan melodi 4 ketukan yang dapat '
                                                                    'dibentuk?',
                                                        'hint': 'Gunakan aturan pengisian tempat: ketukan ke-1 ada 5 '
                                                                'pilihan, ketukan ke-2 ada 5 pilihan, ketukan ke-3 ada '
                                                                '5 pilihan, dan ketukan ke-4 ada 4 pilihan (karena '
                                                                'tidak boleh sama dengan ketukan ke-1).'},
                                                    {   'category': 'akm',
                                                        'level': 'AKM Numerasi',
                                                        'title': '📊 AKM: Kombinasi Kode Akses Akun Belajar.id Siswa',
                                                        'akm_stimulus': 'Standar Keamanan Siber Lab Komputer Sekolah:\n'
                                                                        'Siswa diwajibkan membuat PIN verifikasi 4 '
                                                                        'angka unik:\n'
                                                                        '- Angka pertama tidak boleh angka 0.\n'
                                                                        '- Tidak boleh ada angka yang berulang '
                                                                        '(seluruh 4 digit angka harus berbeda).',
                                                        'question': 'Ada berapa banyak variasi kode PIN 4 digit yang '
                                                                    'dapat dibuat siswa sesuai standar keamanan '
                                                                    'tersebut?',
                                                        'hint': 'Gunakan aturan pengisian tempat: digit ke-1 (angka '
                                                                '1-9) ada 9 pilihan, digit ke-2 ada 9 pilihan (karena '
                                                                '0 boleh dipakai), digit ke-3 ada 8 pilihan, dan digit '
                                                                'ke-4 ada 7 pilihan. Kalikan $9 \\times 9 \\times 8 '
                                                                '\\times 7$.'}]}]}}
