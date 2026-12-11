package com.example.data.local.seeder

import com.example.data.local.LearningMaterialEntity
import com.example.data.local.SemesterType
import com.example.data.local.SubjectCatalog

object MaterialsSeeder {
  fun buildAll(): List<LearningMaterialEntity> {
    val list = mutableListOf<LearningMaterialEntity>()
    var nextId = 1L

    fun add(
      grade: Int,
      sem: SemesterType,
      chap: Int,
      subject: String,
      title: String,
      summary: String,
      audio: String,
      points: List<String>,
      ref: String,
    ) {
      list.add(
        LearningMaterialEntity(
          id = nextId++,
          title = title,
          subject = subject,
          gradeLevel = grade,
          semester = sem.name,
          chapterNumber = chap,
          summaryText = summary,
          audioScript = audio,
          keyPoints = points.joinToString("\n"),
          curriculumRef = ref,
          estimatedMinutes = 15 + (chap % 3) * 5,
          pointsReward = 50 + grade * 5,
          isCompleted = grade == 4 && sem == SemesterType.GANJIL && chap == 1,
        )
      )
    }

    // --- 1. BAHASA INDONESIA ---
    add(
      1, SemesterType.GANJIL, 1, SubjectCatalog.BAHASA_INDONESIA,
      "Mengenal Bunyi, Huruf Vokal, dan Suku Kata",
      "Halo adik kelas 1! Saat mulai belajar membaca di sekolah, hal paling pertama yang harus kita kenal adalah huruf vokal dan konsonan. Huruf vokal ada lima, yaitu a, i, u, e, o. Coba ucapkan pelan-pelan sambil membuka mulut: a seperti pada kata 'apel', i seperti 'ikan', u seperti 'ular', e seperti 'ember', dan o seperti 'obat'.\n\n" +
        "Setelah mengenal lima huruf vokal tadi, kita menggabungkannya dengan huruf konsonan seperti b, c, d, k, m, p. Gabungan satu konsonan dan satu vokal disebut suku kata, misalnya ba, bi, bu, be, bo. Jika kamu menggabungkan dua suku kata 'ba' + 'ju', maka terbaca menjadi kata 'baju'!\n\n" +
        "Tips Les Privat Kiki & Nando di rumah: tunjuk benda-benda di kamar atau dapur bersama Ayah dan Ibu, lalu sebutkan suku kata awalnya. Misalnya meja (me-ja), kursi (kur-si), buku (bu-ku). Dengan latihan 10 menit setiap hari, kamu pasti lancar membaca!",
      "Halo adik hebat! Yuk belajar membaca pelan-pelan bersama Kiki. Ingat lima huruf vokal: a, i, u, e, o. Jika digabung dengan huruf b, jadi ba, bi, bu, be, bo. Contohnya ba-ju menjadi baju, bo-la menjadi bola!",
      listOf("Lima huruf vokal: a, i, u, e, o", "Suku kata terbentuk dari konsonan + vokal (ba-bi-bu-be-bo)", "Membaca lancar dengan mengeja suku kata benda di rumah"),
      "Buku Bahasa Indonesia Kelas I Kurikulum Merdeka (Bab 1–2)",
    )
    add(
      4, SemesterType.GANJIL, 1, SubjectCatalog.BAHASA_INDONESIA,
      "Menemukan Ide Pokok, Kalimat Utama, dan Paragraf",
      "Di kelas 4, bacaan di buku pelajaran menjadi lebih panjang dan seru! Supaya kamu tidak bingung saat meringkas bacaan atau menjawab soal ujian, kamu perlu tahu cara menemukan ide pokok. Setiap paragraf yang baik memiliki satu gagasan inti yang disebut ide pokok atau gagasan utama.\n\n" +
        "Di mana letak ide pokok? Biasanya ide pokok berada di dalam kalimat utama, yang paling sering terletak di awal paragraf (paragraf deduktif) atau di akhir paragraf (paragraf induktif). Kalimat-kalimat lainnya disebut kalimat penjelas karena tugasnya menerangkan atau memberi contoh bagi kalimat utama.\n\n" +
        "Contoh mudah: 'Menjaga kebersihan halaman rumah sangat bermanfaat bagi kesehatan keluarga. Halaman yang bersih bebas dari genangan air sehingga nyamuk tidak berkembang biak. Udara di sekitar rumah pun terasa sejuk.' Kalimat pertamanya adalah kalimat utama, dan ide pokoknya adalah manfaat menjaga kebersihan halaman rumah!",
      "Halo sahabat kelas 4! Saat membaca paragraf panjang, Kiki selalu mencari kalimat utama dulu. Kalimat utama menyimpan ide pokok atau inti cerita. Kalimat setelahnya hanyalah penjelas. Mudah sekali kan!",
      listOf("Ide pokok adalah inti pembahasan dalam satu paragraf", "Kalimat utama umumnya berada di awal atau akhir paragraf", "Kalimat penjelas mendukung dan memberi rincian kalimat utama"),
      "Buku Bahasa Indonesia Kelas IV Kurikulum Merdeka (Bab 1–3)",
    )
    add(
      6, SemesterType.GENAP, 1, SubjectCatalog.BAHASA_INDONESIA,
      "Menyusun Teks Pidato Persuasif & Laporan Pengamatan",
      "Menjelang ujian akhir SD, kamu belajar menyusun pidato persuasif dan laporan hasil pengamatan. Pidato persuasif adalah pidato yang bertujuan mengajak pendengarnya melakukan hal baik, misalnya menjaga kebersihan lingkungan atau rajin menabung.\n\n" +
        "Struktur pidato ada tiga bagian penting. Pertama, Pembukaan berisi salam pembuka, sapaan hormat (kepada kepala sekolah, guru, atau orang tua), dan ucapan syukur. Kedua, Isi pidato berisi penjelasan topik dan kalimat ajakan seperti 'Marilah kita...' atau 'Ayo bersama-sama...'. Ketiga, Penutup berisi kesimpulan singkat, permohonan maaf, dan salam penutup.\n\n" +
        "Sedangkan teks laporan pengamatan ditulis berdasarkan fakta yang benar-benar kita lihat atau ukur. Gunakan kalimat efektif agar laporanmu singkat, jelas, dan tidak bertele-tele!",
      "Hai kakak kelas 6! Saat berpidato, awali dengan salam hangat dan sapaan sopan. Di bagian isi, sampaikan ajakan positif dengan kalimat efektif dan percaya diri!",
      listOf("Struktur pidato: Pembukaan, Isi Persuasif, dan Penutup", "Laporan pengamatan harus berdasarkan fakta nyata", "Gunakan kata baku dan kalimat efektif sesuai EYD"),
      "Buku Bahasa Indonesia Kelas VI Kurikulum Merdeka Semester 2",
    )

    // --- 2. BAHASA INGGRIS ---
    add(
      2, SemesterType.GANJIL, 1, SubjectCatalog.BAHASA_INGGRIS,
      "Greetings, Colors, Numbers, and Classroom Objects",
      "Welcome! Hari ini kita belajar Bahasa Inggris dasar yang sering dipakai sehari-hari di rumah dan sekolah. Saat bertemu orang di pagi hari, ucapkan 'Good morning!' (Selamat pagi). Di siang hari ucapkan 'Good afternoon!', sore atau malam ucapkan 'Good evening!', dan sebelum tidur ucapkan 'Good night!'.\n\n" +
        "Kita juga mengenal nama warna (colors) dan angka (numbers). Contohnya: Red (merah), Blue (biru), Yellow (kuning), Green (hijau). Untuk benda di meja belajarmu: Book (buku), Pencil (pensil), Eraser (penghapus), Ruler (penggaris), dan Bag (tas).\n\n" +
        "Latihan seru bersama Orang Tua di rumah: coba tanya dalam Bahasa Inggris, 'What color is this book?' lalu jawab 'It is blue!'. Dengan mempraktikkannya langsung, kosakata Bahasa Inggrismu cepat menempel di ingatan!",
      "Hello friends! Let us practice English with Nando! Good morning artinya selamat pagi. Book adalah buku, pencil adalah pensil, and blue adalah warna biru!",
      listOf("Sapaan waktu: Good morning, Good afternoon, Good evening", "Nama warna: Red, Blue, Yellow, Green, Black, White", "Benda belajar: Book, Pencil, Eraser, Ruler, Table"),
      "My Next Words Grade 2 Kurikulum Merdeka Kemendikbudristek",
    )
    add(
      4, SemesterType.GENAP, 1, SubjectCatalog.BAHASA_INGGRIS,
      "Daily Activities, Telling Time, and Simple Present",
      "Di kelas 4, kita belajar menceritakan kegiatan sehari-hari (daily activities) menggunakan pola kalimat Simple Present Tense dan menyebutkan jam (telling time). Jika waktu menunjukkan tepat pukul 7, kita ucapkan 'It is seven o'clock'. Jika lewat 30 menit seperti 07.30, kita bisa sebut 'It is half past seven'.\n\n" +
        "Beberapa kata kerja kegiatan sehari-hari yang wajib dihafalkan: wake up (bangun tidur), take a bath (mandi), have breakfast (sarapan), go to school (pergi ke sekolah), study (belajar), dan sleep (tidur). Contoh kalimat: 'I wake up at five o'clock in the morning.'\n\n" +
        "Ingat aturan penting Simple Present: untuk subjek I, You, We, They, kata kerjanya tetap (I study). Tetapi untuk He, She, It, kata kerjanya ditambah -s atau -es (She studies, He reads a book)!",
      "Hi kids! Today Nando wakes up at five o'clock and studies English! Remember: untuk He atau She, tambahkan huruf s atau es pada kata kerja ya!",
      listOf("Menyebut jam tepat pakai 'o'clock' dan setengah pakai 'half past'", "Kosakata harian: wake up, have breakfast, study, sleep", "Subjek He/She/It memakai akhiran -s/-es pada Simple Present"),
      "My Next Words Grade 4 Kurikulum Merdeka Semester 2",
    )

    // --- 3. BAHASA JAWA ---
    add(
      3, SemesterType.GANJIL, 1, SubjectCatalog.BAHASA_JAWA,
      "Unggah-Ungguh Basa Jawa: Ngoko lan Krama",
      "Sugeng sinau! Sebagai anak Jawa Timur, kita patut bangga menjaga sopan santun melalui unggah-ungguh basa Jawa. Dalam percakapan sehari-hari, ada dua tingkatan utama yang paling sering kita gunakan: Basa Ngoko dan Basa Krama.\n\n" +
        "Basa Ngoko digunakan saat berbicara dengan teman sebaya atau adik yang sudah akrab. Contohnya: 'Kowe arep nang endi?' (Kamu mau ke mana?), 'Aku mangan sega pecel'. Sedangkan Basa Krama digunakan saat berbicara dengan orang tua (Bapak/Ibu), kakek-nenek, atau orang yang lebih tua sebagai tanda hormat. Contohnya: 'Panjenengan badhe tindak pundi?' atau 'Kula sampun nedha'.\n\n" +
        "Kosa kata krama penting yang wajib dipraktikkan di rumah: Matur nuwun (terima kasih), Nyuwun pangapunten (minta maaf), Nyuwun tulung (minta tolong), dan Sugeng enjang (selamat pagi).",
      "Sugeng enjang adik-adik! Kiki lan Nando sinau basa Jawa alus. Yen matur marang Bapak lan Ibu nganggo basa krama, contone matur nuwun lan nyuwun pangapunten!",
      listOf("Basa Ngoko untuk teman sebaya atau yang lebih muda", "Basa Krama untuk orang tua dan orang yang dihormati", "Ungkapan santun: Matur nuwun, Nyuwun pangapunten, Sugeng enjang"),
      "Buku Mulok Basa Jawa SD Dinas Pendidikan Provinsi Jawa Timur",
    )
    add(
      5, SemesterType.GENAP, 1, SubjectCatalog.BAHASA_JAWA,
      "Aksara Jawa Carakan (Ha–Nga) lan Tembang Dolanan",
      "Aksara Jawa adalah warisan budaya leluhur yang berjumlah 20 huruf pokok atau disebut Carakan / Dentawyanjana. Urutannya dibagi menjadi empat baris agar mudah dihafalkan: (1) Ha Na Ca Ra Ka, (2) Da Ta Sa Wa La, (3) Pa Dha Ja Ya Nya, (4) Ma Ga Ba Tha Nga.\n\n" +
        "Setiap huruf aksara Jawa aslinya berbunyi vokal 'a' (seperti ha, na, ca). Untuk mengubah bunyi vokalnya menjadi i, u, e, atau o, kita menambahkan tanda baca yang disebut sandhangan swara. Misalnya wulu (lingkaran kecil di atas huruf) untuk bunyi 'i', dan suku (kait di bawah huruf) untuk bunyi 'u'.\n\n" +
        "Selain itu, di Jawa Timur kita juga mengenal tembang dolanan seperti Cublak-Cublak Suweng, Gundhul-Gundhul Pacul, dan Lir-Ilir yang mengandung nasihat budi pekerti agar anak menjadi jujur dan rendah hati.",
      "Yuk hafalkan empat baris Aksara Jawa bersama Kiki: Ha Na Ca Ra Ka, Da Ta Sa Wa La, Pa Dha Ja Ya Nya, Ma Ga Ba Tha Nga! Mudah sekali bila dinyanyikan pelan-pelan.",
      listOf("20 Aksara Jawa Nglegena tersusun dalam 4 baris Carakan", "Sandhangan wulu mengubah bunyi menjadi i, suku menjadi u", "Tembang dolanan Jatim mengajarkan kejujuran dan kebersamaan"),
      "Mulok Bahasa Jawa SD Kelas V–VI Dinas Pendidikan Jawa Timur",
    )

    // --- 4. MATEMATIKA ---
    add(
      3, SemesterType.GANJIL, 1, SubjectCatalog.MATEMATIKA,
      "Operasi Hitung Bilangan, Perkalian, dan Pembagian",
      "Matematika itu sangat dekat dengan kehidupan kita sehari-hari! Penjumlahan dan pengurangan bersusun dilakukan mulai dari nilai tempat paling kanan, yaitu satuan, lalu puluhan, ratusan, dan ribuan. Jika jumlah satuan mencapai 10 atau lebih, simpan angka puluhannya di kolom sebelah kiri.\n\n" +
        "Perkalian sebenarnya adalah penjumlahan berulang dengan bilangan yang sama. Misalnya 4 x 6 artinya ada 4 kelompok berisi 6 benda: 6 + 6 + 6 + 6 = 24. Sebaliknya, pembagian adalah pengurangan berulang sampai habis atau membagi benda sama rata. Contoh: 24 permen dibagi rata kepada 4 anak, masing-masing mendapat 24 : 4 = 6 permen.\n\n" +
        "Tips les privat di rumah: hafalkan perkalian 1 sampai 10 dengan kartu angka atau tebak-tebakan bersama Ayah dan Ibu sebelum tidur!",
      "Hai jagoan hitung! Ingat kata Nando, perkalian adalah penjumlahan berulang, sedangkan pembagian adalah kebalikan dari perkalian. Yuk berlatih soal cerita bersama!",
      listOf("Hitung bersusun dimulai dari satuan -> puluhan -> ratusan", "Perkalian merupakan penjumlahan berulang", "Pembagian adalah kebalikan dari perkalian"),
      "Buku Matematika SD Kelas III–IV Kurikulum Merdeka",
    )
    add(
      4, SemesterType.GENAP, 1, SubjectCatalog.MATEMATIKA,
      "Pecahan Senilai, Desimal, Persen, serta KPK dan FPB",
      "Pecahan menunjukkan bagian dari keseluruhan yang sama besar, ditulis sebagai pembilang (atas) per penyebut (bawah), misalnya 1/2 atau 3/4. Dua pecahan disebut senilai jika nilainya sama, contohnya 1/2 = 2/4 = 4/8. Cara mencarinya cukup kalikan atau bagi pembilang dan penyebut dengan bilangan yang sama.\n\n" +
        "Pecahan juga bisa diubah menjadi desimal (persepuluhan/perseratusan) dan persen (perseratus). Contoh penting yang sering keluar di ujian: 1/2 = 0,5 = 50%; 1/4 = 0,25 = 25%; dan 3/4 = 0,75 = 75%.\n\n" +
        "Untuk soal cerita jadwal bertemu atau membagi bingkisan sama banyak, kita memakai KPK dan FPB. KPK (Kelipatan Persekutuan Terkecil) dipakai untuk soal 'kapan bertemu lagi bersamaan'. FPB (Faktor Persekutuan Terbesar) dipakai untuk soal 'membagi barang ke kantong sebanyak-banyaknya dengan isi sama rata'.",
      "Halo sahabat Matematika! Ingat trik Kiki: kalau soal menanyakan kapan dua teman berlatih bersama lagi, gunakan KPK! Kalau membagi buah sama banyak ke beberapa piring, gunakan FPB!",
      listOf("Pecahan senilai dicari dengan mengali/membagi pembilang & penyebut sama", "Hafalkan: 1/2 = 0,5 = 50% dan 1/4 = 0,25 = 25%", "KPK untuk jadwal bersamaan; FPB untuk membagi sama rata"),
      "Buku Matematika SD Kelas IV–V Kurikulum Merdeka",
    )
    add(
      6, SemesterType.GENAP, 1, SubjectCatalog.MATEMATIKA,
      "Bangun Datar, Lingkaran, Bangun Ruang, & Statistika",
      "Di kelas 5 dan 6, kita menghitung keliling, luas bangun datar, volume bangun ruang, serta mengolah data (statistika). Untuk persegi panjang, keliling = 2 x (p + l) dan luas = p x l. Untuk segitiga, luas = 1/2 x alas x tinggi. Untuk lingkaran dengan jari-jari r, gunakan pi = 22/7 (jika r kelipatan 7) atau 3,14: Keliling = 2 x pi x r, dan Luas = pi x r x r.\n\n" +
        "Pada bangun ruang: Volume Kubus = sisi x sisi x sisi, Volume Balok = panjang x lebar x tinggi, sedangkan Volume Tabung = pi x r x r x tinggi.\n\n" +
        "Dalam statistika sederhana, ada tiga ukuran pemusatan data: Mean (rata-rata = jumlah semua nilai dibagi banyak data), Median (nilai tengah setelah data diurutkan dari terkecil ke terbesar), dan Modus (nilai yang paling sering muncul).",
      "Siap sukses ujian Matematika? Ingat tiga M dalam statistika: Mean adalah rata-rata, Median adalah nilai tengah setelah diurutkan, dan Modus adalah data yang paling sering muncul!",
      listOf("Lingkaran: Keliling = 2 x pi x r, Luas = pi x r x r", "Volume Balok = p x l x t; Volume Kubus = s x s x s", "Mean = rata-rata, Median = nilai tengah, Modus = paling sering muncul"),
      "Buku Matematika SD Kelas VI Kurikulum Merdeka",
    )

    // --- 5. PJOK ---
    add(
      3, SemesterType.GANJIL, 1, SubjectCatalog.PJOK,
      "Gerak Lokomotor, Non-Lokomotor, Manipulatif, & Kebugaran",
      "Dalam pelajaran Pendidikan Jasmani, Olahraga, dan Kesehatan (PJOK), gerak dasar manusia dibagi menjadi tiga jenis utama yang selalu keluar di ulangan!\n\n" +
        "Pertama, gerak Lokomotor yaitu gerak berpindah tempat dari satu titik ke titik lain, contohnya berjalan, berlari, melompat, dan meloncat. Kedua, gerak Non-Lokomotor yaitu gerak di tempat tanpa berpindah posisi, contohnya membungkuk, memutar pinggang, mengayun lengan, dan menekuk lutut saat pemanasan. Ketiga, gerak Manipulatif yaitu gerak menggunakan alat atau benda, seperti melempar bola, menangkap bola, menendang bola, dan memukul bola kasti.\n\n" +
        "Sebelum berolahraga di halaman rumah atau sekolah, selalu lakukan pemanasan (warming up) selama 5–10 menit agar otot lentur dan terhindar dari cedera, serta pendinginan setelah selesai.",
      "Ayo bergerak sehat bersama Nando! Ingat perbedaannya: Lokomotor itu berpindah tempat seperti berlari, Non-lokomotor itu diam di tempat seperti memutar lengan, dan Manipulatif itu memakai alat seperti menendang bola!",
      listOf("Lokomotor: gerak berpindah tempat (lari, jalan, lompat)", "Non-lokomotor: gerak di tempat (tekuk, ayun, putar badan)", "Manipulatif: gerak memakai alat (lempar, tangkap, tendang bola)"),
      "Buku PJOK SD Kelas I–VI Kurikulum Merdeka",
    )
    add(
      5, SemesterType.GENAP, 1, SubjectCatalog.PJOK,
      "Gaya Hidup Sehat, Gizi Seimbang, & P3K Sederhana",
      "Tubuh yang kuat membutuhkan olahraga teratur serta asupan gizi seimbang. Isi piringku harus mengandung karbohidrat (nasi, jagung, kentang) sebagai sumber tenaga, protein (telur, ikan, tahu, tempe) untuk pertumbuhan sel otot, serta vitamin dan mineral dari sayur dan buah agar tidak mudah sakit.\n\n" +
        "Kita juga wajib menjaga kebersihan diri, tidur cukup 8–10 jam per hari untuk anak usia SD, dan minum air putih minimal 6–8 gelas sehari. Hindari jajan sembarangan dan biasakan mencuci tangan pakai sabun sebelum makan.\n\n" +
        "Jika terjatuh dan mengalami luka lecet ringan saat bermain, pertolongan pertama (P3K) yang benar adalah membersihkan luka dengan air bersih mengalir, mengoleskan cairan antiseptik, dan menutupnya dengan plester steril.",
      "Salam sehat! Kiki selalu minum air putih yang cukup, makan sayur dan ikan, serta tidur teratur agar tubuh bugar dan fokus saat belajar di rumah!",
      listOf("Karbohidrat memberi tenaga, protein membangun tubuh, vitamin menjaga daya tahan", "Anak SD butuh tidur cukup 8–10 jam dan minum air putih teratur", "P3K luka ringan: cuci dengan air bersih mengalir lalu beri antiseptik"),
      "Buku PJOK SD Kelas IV–VI Kurikulum Merdeka Semester 2",
    )

    // --- 6. SENI RUPA ---
    add(
      2, SemesterType.GANJIL, 1, SubjectCatalog.SENI_RUPA,
      "Unsur Seni Rupa: Garis, Bentuk, Tekstur, dan Warna Primer",
      "Seni Rupa adalah cabang seni yang karyanya dapat kita lihat dan raba, seperti lukisan, gambar dekoratif, kolase, dan patung tanah liat. Untuk membuat gambar yang indah, kita memadukan unsur-unsur rupa berupa titik, garis (lurus, lengkung, zig-zag, bergelombang), bidang/bentuk (lingkaran, segitiga, persegi), tekstur, dan warna.\n\n" +
        "Dalam dunia warna, terdapat tiga Warna Primer (warna pokok yang tidak bisa dibuat dari campuran warna lain), yaitu Merah, Kuning, dan Biru. Jika dua warna primer dicampur, lahirlah Warna Sekunder: Merah + Kuning = Oranye (Jingga), Kuning + Biru = Hijau, dan Merah + Biru = Ungu!\n\n" +
        "Di Jawa Timur, unsur garis dan warna banyak diterapkan pada motif Batik dan seni dekoratif Nusantara yang indah.",
      "Hai seniman cilik! Tahukah kamu ada tiga warna primer ajaib? Merah, Kuning, dan Biru! Jika kuning dan biru dicampur, jadilah warna hijau segar!",
      listOf("Unsur rupa: titik, garis, bentuk, ruang, tekstur, warna", "Warna Primer: Merah, Kuning, dan Biru", "Warna Sekunder: Hijau (Kuning+Biru), Oranye (Merah+Kuning), Ungu (Merah+Biru)"),
      "Buku Seni Rupa SD Kelas I–IV Kurikulum Merdeka",
    )
    add(
      5, SemesterType.GENAP, 1, SubjectCatalog.SENI_RUPA,
      "Karya 2 Dimensi, 3 Dimensi, Kolase, Montase, dan Makrame",
      "Karya seni rupa dibedakan menjadi karya 2 dimensi dan 3 dimensi. Karya 2 dimensi hanya memiliki panjang dan lebar serta dinikmati dari satu arah depan, seperti lukisan, batik tulis, poster, dan gambar ilustrasi. Karya 3 dimensi memiliki panjang, lebar, dan tinggi (bervolume) sehingga bisa dilihat dari segala arah, seperti patung, guci keramik, vas bunga, dan anyaman bakul.\n\n" +
        "Kita juga mengenal teknik tempel yang seru: Kolase (menempel berbagai bahan seperti biji-bijian, daun kering, atau kertas warna membentuk gambar), Mozaik (menempel kepingan bahan sejenis seperti pecahan keramik/kertas potong), dan Montase (menggabungkan potongan gambar jadi dari majalah/koran menjadi cerita baru).\n\n" +
        "Sedangkan seni simpul tali-temali yang menghasilkan hiasan dinding atau gantungan pot disebut Makrame.",
      "Seru sekali berkarya di rumah! Ingat ya: gambar dan lukisan adalah karya 2 dimensi, sedangkan patung dan gerabah adalah karya 3 dimensi yang memiliki ruang dan volume!",
      listOf("2 Dimensi hanya punya panjang & lebar (lukisan, poster, batik)", "3 Dimensi punya panjang, lebar, tinggi/volume (patung, guci, anyaman)", "Kolase pakai aneka bahan, Mozaik pakai kepingan sejenis, Makrame memakai teknik simpul"),
      "Buku Seni Rupa SD Kelas V–VI Kurikulum Merdeka",
    )

    // --- 7. PENDIDIKAN AGAMA DAN BUDI PEKERTI ---
    add(
      2, SemesterType.GANJIL, 1, SubjectCatalog.AGAMA,
      "Akhlak Mulia: Jujur, Santun, Sayang Keluarga, dan Bersyukur",
      "Pendidikan Agama dan Budi Pekerti membimbing kita menjadi anak yang beriman, bertakwa kepada Tuhan Yang Maha Esa, dan berakhlak mulia dalam kehidupan sehari-hari di rumah maupun di sekolah.\n\n" +
        "Sikap jujur berarti berkata dan berbuat sesuai kenyataan yang sebenarnya, misalnya tidak menyontek saat ujian di rumah dan mengakui kesalahan jika tidak sengaja menjatuhkan barang. Anak yang jujur akan dipercaya oleh orang tua dan disayang banyak teman.\n\n" +
        "Selain jujur, kita juga wajib berbakti kepada orang tua dengan mendengarkan nasihat Ayah dan Ibu, berbicara dengan nada lembut, serta selalu bersyukur atas nikmat kesehatan, makanan, dan kesempatan belajar hari ini.",
      "Halo anak saleh dan berbudi pekerti! Kiki dan Nando selalu berdoa sebelum belajar, berkata jujur apa adanya, dan berbicara lembut kepada Ayah dan Ibu di rumah.",
      listOf("Jujur adalah berkata dan bertindak sesuai kebenaran", "Berbakti dan bertutur kata santun kepada orang tua serta guru", "Berdoa sebelum dan sesudah belajar sebagai wujud rasa syukur"),
      "Buku Pendidikan Agama dan Budi Pekerti SD Kurikulum Merdeka",
    )
    add(
      5, SemesterType.GENAP, 1, SubjectCatalog.AGAMA,
      "Toleransi, Amanah, Peduli Sesama, dan Hidup Rukun",
      "Di Indonesia yang kaya akan keberagaman suku dan agama, ajaran budi pekerti menekankan pentingnya sikap toleransi (saling menghormati) dan tidak mengganggu teman yang sedang beribadah sesuai keyakinannya.\n\n" +
        "Sifat mulia lain yang harus dilatih sejak SD adalah Amanah (dapat dipercaya saat dititipi pesan atau tugas), Istiqamah (tekun dan konsisten dalam kebaikan seperti rutin belajar dan beribadah), serta Empati (ikut merasakan kesulitan orang lain dan ringan tangan membantu teman atau tetangga yang terkena musibah).\n\n" +
        "Ketika bermusyawarah atau bermain bersama, utamakan kasih sayang, hindari mengejek teman, dan biasakan saling memaafkan.",
      "Anak hebat bukan hanya pintar berhitung, tetapi juga amanah atau dapat dipercaya, rajin beribadah, dan rukun dengan semua teman tanpa membeda-bedakan.",
      listOf("Toleransi menjaga kerukunan antarumat beragama", "Amanah berarti dapat dipercaya menjaga titipan atau tanggung jawab", "Ringan tangan membantu sesama dan saling memaafkan"),
      "Buku Pendidikan Agama dan Budi Pekerti Kelas IV–VI Kurikulum Merdeka",
    )

    // --- 8. PENDIDIKAN PANCASILA ---
    add(
      1, SemesterType.GANJIL, 1, SubjectCatalog.PANCASILA,
      "Mengenal 5 Sila Pancasila, Lambang Garuda, dan Aturan Rumah",
      "Pancasila adalah dasar negara Republik Indonesia yang dilambangkan dengan perisai di dada Burung Garuda Pancasila. Terdapat lima sila beserta lambangnya masing-masing yang wajib kita hafalkan dan amalkan:\n\n" +
        "1. Ketuhanan Yang Maha Esa — lambangnya Bintang Emas (rajin beribadah dan berdoa).\n" +
        "2. Kemanusiaan yang Adil dan Beradab — lambangnya Rantai Emas (saling menolong dan menyayangi).\n" +
        "3. Persatuan Indonesia — lambangnya Pohon Beringin (hidup rukun dan cinta tanah air).\n" +
        "4. Kerakyatan yang Dipimpin oleh Hikmat Kebijaksanaan dalam Permusyawaratan/Perwakilan — lambangnya Kepala Banteng (suka bermusyawarah).\n" +
        "5. Keadilan Sosial bagi Seluruh Rakyat Indonesia — lambangnya Padi dan Kapas (bersikap adil dan suka menabung).\n\n" +
        "Di rumah, pengamalan Pancasila tampak dari menaati aturan keluarga: merapikan mainan setelah bermain, izin saat keluar rumah, dan berbagi tugas membantu orang tua.",
      "Ayo hafalkan lima lambang Pancasila bersama Kiki: Sila 1 Bintang, Sila 2 Rantai, Sila 3 Pohon Beringin, Sila 4 Kepala Banteng, dan Sila 5 Padi dan Kapas!",
      listOf("5 Lambang Pancasila: Bintang, Rantai, Pohon Beringin, Kepala Banteng, Padi & Kapas", "Semboyan negara: Bhinneka Tunggal Ika (berbeda-beda tetapi tetap satu)", "Menaati aturan rumah dan melaksanakan gotong royong"),
      "Buku Pendidikan Pancasila SD Kelas I–III Kurikulum Merdeka",
    )
    add(
      4, SemesterType.GENAP, 1, SubjectCatalog.PANCASILA,
      "Bhinneka Tunggal Ika, Hak & Kewajiban, serta Musyawarah",
      "Semboyan bangsa Indonesia yang tertulis pada pita di kaki Garuda Pancasila adalah 'Bhinneka Tunggal Ika', yang artinya 'Berbeda-beda tetapi tetap satu jua'. Meski kita memiliki ribuan pulau, beragam bahasa daerah seperti Bahasa Jawa, Madura, Sunda, serta budaya daerah seperti Reog Ponorogo dan Tari Remo, kita tetap satu bangsa Indonesia.\n\n" +
        "Sebagai anak, kita juga memiliki Hak dan Kewajiban yang harus seimbang. Kewajiban adalah sesuatu yang harus dikerjakan dengan penuh tanggung jawab, misalnya belajar giat, menghormati orang tua, dan menjaga kebersihan rumah. Setelah menjalankan kewajiban, kita memperoleh Hak, seperti mendapat kasih sayang, pendidikan, dan waktu bermain.\n\n" +
        "Jika ada perbedaan pendapat di keluarga atau kelompok belajar, selesaikan dengan Musyawarah untuk mencapai mufakat (kesepakatan bersama), bukan dengan memaksakan kehendak!",
      "Ingat ya sahabat! Dahulukan kewajiban sebelum menuntut hak, dan gunakan musyawarah mufakat saat menentukan jadwal liburan atau belajar bersama keluarga!",
      listOf("Bhinneka Tunggal Ika berarti berbeda-beda tetapi tetap satu", "Dahulukan kewajiban sebelum menuntut hak secara seimbang", "Musyawarah mufakat mencerminkan sila ke-4 Pancasila"),
      "Buku Pendidikan Pancasila SD Kelas IV–VI Kurikulum Merdeka",
    )

    // --- 9. IPAS ---
    add(
      4, SemesterType.GANJIL, 1, SubjectCatalog.IPAS,
      "Bagian Tumbuhan, Fotosintesis, dan Perubahan Wujud Benda",
      "Ilmu Pengetahuan Alam dan Sosial (IPAS) mengajak kita memahami rahasia alam dan kehidupan masyarakat sekitar! Pertama, mari kenali bagian tumbuhan: Akar menyerap air dan mineral dari tanah serta menopang tumbuhan; Batang mengantarkan air ke seluruh bagian; Daun memasak makanan lewat fotosintesis; Bunga berfungsi sebagai alat perkembangbiakan menghasilkan biji.\n\n" +
        "Bagaimana fotosintesis bekerja? Zat hijau daun yang disebut klorofil menangkap sinar matahari, lalu mengolah air dari akar dan gas karbon dioksida (CO2) dari udara menjadi glukosa (makanan tumbuhan) dan oksigen (O2) yang kita hirup!\n\n" +
        "Kita juga belajar perubahan wujud benda: Padat menjadi cair = Mencair (es mencair); Cair menjadi padat = Membeku; Cair menjadi gas = Menguap (air mendidih); Gas menjadi cair = Mengembun (titik air di pagi hari); dan Padat menjadi gas = Menyublim (kapur barus mengecil).",
      "Hai penjelajah IPAS! Daun hijau memasak makanannya sendiri lewat fotosintesis dengan bantuan cahaya matahari dan klorofil, lalu melepaskan oksigen segar untuk kita bernapas!",
      listOf("Fotosintesis membutuhkan cahaya matahari, air, CO2, dan klorofil", "Hasil fotosintesis adalah karbohidrat (makanan) dan oksigen", "Perubahan wujud: mencair, membeku, menguap, mengembun, menyublim"),
      "Buku IPAS SD Kelas III–IV Kurikulum Merdeka",
    )
    add(
      5, SemesterType.GENAP, 1, SubjectCatalog.IPAS,
      "Ekosistem, Rantai Makanan, Tata Surya, & Kenampakan Alam Jatim",
      "Di alam, makhluk hidup saling bergantung membentuk ekosistem dan rantai makanan. Contoh di sawah Jawa Timur: Padi berperan sebagai Produsen (membuat makanan sendiri), Tikus sebagai Konsumen Tingkat I, Ular sebagai Konsumen Tingkat II, Elang sebagai Konsumen Tingkat III, dan Jamur/Bakteri sebagai Pengurai (dekomposer) yang menyuburkan tanah.\n\n" +
        "Di ruang angkasa, Bumi kita termasuk dalam Sistem Tata Surya bersama 8 planet yang mengelilingi Matahari: Merkurius, Venus, Bumi, Mars, Jupiter, Saturnus, Uranus, dan Neptunus. Bumi berputar pada porosnya (rotasi 24 jam) yang menyebabkan siang dan malam serta perbedaan waktu WIB, WITA, dan WIT.\n\n" +
        "Di Provinsi Jawa Timur sendiri kita punya bentang alam kaya: dataran tinggi seperti Pegunungan Bromo-Tengger, dataran rendah subur di aliran Sungai Brantas, dan wilayah pesisir pantai selatan maupun utara.",
      "Wah seru sekali petualangan IPAS bersama Kiki & Nando! Mulai dari rantai makanan di sawah, delapan planet tata surya, sampai Sungai Brantas dan Gunung Bromo di Jawa Timur!",
      listOf("Rantai makanan: Produsen -> Konsumen I, II, III -> Pengurai", "Urutan planet: Merkurius, Venus, Bumi, Mars, Jupiter, Saturnus, Uranus, Neptunus", "Rotasi Bumi menyebabkan siang-malam; Revolusi Bumi mengelilingi Matahari"),
      "Buku IPAS SD Kelas V–VI Kurikulum Merdeka & Profil Jawa Timur",
    )

    return list
  }
}
