package com.example.data.local.seeder

import com.example.data.local.LearningMaterialEntity
import com.example.data.local.SemesterType
import com.example.data.local.SubjectCatalog

object MaterialsSeederPart3 {
  fun build(startId: Long): List<LearningMaterialEntity> {
    val list = mutableListOf<LearningMaterialEntity>()
    var nextId = startId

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
          estimatedMinutes = 15,
          pointsReward = 50 + grade * 5,
          isCompleted = false,
        )
      )
    }

    // ==================== KELAS 5 — SEMESTER GANJIL (9 MAPEL) ====================
    add(
      5, SemesterType.GANJIL, 1, SubjectCatalog.BAHASA_INDONESIA,
      "Majas Perbandingan, Kalimat Langsung-Tak Langsung, & Unsur Intrinsik",
      "Selamat belajar di kelas 5! Dalam membaca cerita dan menyusun karangan yang memikat, kita sering memakai Majas (gaya bahasa kiasan). Contoh populer yang keluar di ujian: Majas Personifikasi yang membuat benda mati seolah hidup ('Angin berbisik lembut membelai dedaunan'), Majas Hiperbola yang melebih-lebihkan ('Suaranya menggelegar membelah angkasa'), dan Majas Metafora ('Bintang kelas' artinya siswa paling pandai).\n\n" +
        "Kita juga membedakan Kalimat Langsung yang memakai tanda petik dua (\"Ayo kita belajar bersama,\" kata Kiki) dan Kalimat Tidak Langsung tanpa tanda petik (Kiki mengajak kita belajar bersama).\n\n" +
        "Cobalah menulis satu paragraf cerita pengalaman akhir pekan memakai satu majas indah!",
      "Halo kakak kelas 5! Ingat tiga majas utama: Personifikasi mengumpamakan benda mati bisa hidup seperti matahari tersenyum, Hiperbola melebih-lebihkan, dan Metafora memakai ungkapan kiasan!",
      listOf("Majas Personifikasi, Hiperbola, dan Metafora dalam bacaan", "Penulisan Kalimat Langsung memakai tanda petik ganda (\"...\")", "Menganalisis tema, alur, latar, dan amanat cerita"),
      "Bahasa Indonesia Kelas V Kurikulum Merdeka Semester 1",
    )
    add(
      5, SemesterType.GANJIL, 1, SubjectCatalog.BAHASA_INGGRIS,
      "Tastes of Food, Quantifiers, and Asking Prices in English",
      "Hi Grade 5! Today we describe tastes of food and drinks! Rasa makanan: Sweet (manis), Salty (asin), Sour (asam), Bitter (pahit), Spicy (pedas). Contoh: 'Mango is sweet, while lime is sour, and chili sauce is spicy.'\n\n" +
        "Kita juga memakai satuan takaran makanan: a glass of water (segelas air), a plate of fried rice (sepiring nasi goreng), a cup of tea (secangkir teh), dan menanyakan harga memakai 'How much is a bowl of bakso?' lalu dijawab 'It is ten thousand rupiahs.'\n\n" +
        "Latihan di rumah: sebutkan rasa buah atau camilan di meja dalam Bahasa Inggris!",
      "Let us taste together! Sweet is manis, salty is asin, sour is asam, bitter is pahit, and spicy is pedas! How much is a glass of orange juice?",
      listOf("Rasa makanan: Sweet, Salty, Sour, Bitter, Spicy", "Satuan takaran: a glass of, a plate of, a bowl of, a cup of", "Menanyakan harga dengan 'How much is ...?'"),
      "My Next Words Grade 5 Kurikulum Merdeka Semester 1",
    )
    add(
      5, SemesterType.GANJIL, 1, SubjectCatalog.BAHASA_JAWA,
      "Teks Narasi, Pawarta (Berita), lan Tembung Camboran",
      "Sugeng sinau kelas 5! Ing semester ganjil iki kita nyinaoni teks narasi (crita kedadeyan kanthi urut miturut wektu) lan pawarta (berita faktual babagan prastawa nyata kayata lomba kebersihan kampung utawa banjir ing Jawa Timur). Unsur pawarta kudu njawab 5W+1H (Apa, Sapa, Kapan, Ing ngendi, Kena apa, lan Kepriye).\n\n" +
        "Ing kawruh basa, kita kenal Tembung Camboran (kata majemuk: rong tembung digabung dadi siji lan nuwuhake teges anyar), tuladhane 'nagasari' (jeneng jajanan), 'kacamata', lan 'semar mendem'.\n\n" +
        "Ayo coba nulis pawarta cekak babagan kegiatan gotong royong ing kampungmu!",
      "Pawarta iku berita nyata ing basa Jawa sing kudu ngemot 5W plus 1H! Tembung camboran iku gabungan rong tembung dadi teges anyar, kayata kacamata lan nagasari!",
      listOf("Ciri teks narasi runtut waktu dan teks pawarta faktual (5W+1H)", "Memahami Tembung Camboran (kata majemuk) dalam bahasa Jawa", "Mempraktikkan unggah-ungguh krama inggil saat berdiskusi"),
      "Mulok Basa Jawa Kelas V SD Disdik Jawa Timur Semester 1",
    )
    add(
      5, SemesterType.GANJIL, 1, SubjectCatalog.MATEMATIKA,
      "KPK & FPB, Operasi Pecahan Berpenyebut Berbeda, & Keliling",
      "Materi inti Matematika kelas 5 adalah KPK, FPB, dan operasi penjumlahan-pengurangan pecahan berpenyebut berbeda! Jika bertemu soal cerita 'kapan dua jadwal latihan bertemu lagi bersamaan', gunakan KPK (Kelipatan Persekutuan Terkecil). Jika soal meminta 'membagi buah ke beberapa bingkisan sebanyak-banyaknya dengan isi sama rata', gunakan FPB (Faktor Persekutuan Terbesar) memakai pohon faktor.\n\n" +
        "Untuk menjumlah atau mengurang pecahan seperti 1/2 + 1/3, samakan dulu penyebutnya menggunakan KPK (KPK dari 2 dan 3 adalah 6): 3/6 + 2/6 = 5/6!\n\n" +
        "Jangan langsung menjumlahkan penyebutnya ya!",
      "Trik jitu dari Kiki untuk soal cerita kelas 5! Soal jadwal bertemu lagi pakai KPK, soal membagi sama banyak ke plastik pakai FPB! Untuk tambah pecahan beda penyebut, samakan penyebutnya dulu!",
      listOf("Menentukan KPK dan FPB menggunakan faktorisasi prima", "Penerapan KPK (waktu bersamaan) & FPB (membagi rata) dalam soal cerita", "Penjumlahan dan pengurangan pecahan beda penyebut"),
      "Matematika Kelas V Kurikulum Merdeka Semester 1",
    )
    add(
      5, SemesterType.GANJIL, 1, SubjectCatalog.PJOK,
      "Permainan Net, Atletik Lari Estafet, dan Pencegahan Cedera",
      "Di kelas 5 semester 1, kita melatih koordinasi gerak dalam permainan bola ber-net (bulu tangkis dan tenis meja/voli) serta lari estafet atau lompat jauh.\n\n" +
        "Pada bulu tangkis, pegangan raket yang paling umum disebut pegangan forehand (seperti berjabat tangan) dan backhand. Pukulan pembuka permainan disebut servis. Dalam bola basket atau sepak bola, kerja sama mengoper bola ke teman yang bebas jauh lebih efektif daripada menggiring sendirian.\n\n" +
        "Jika mengalami keseleo atau memar ringan saat olahraga, ingat prinsip RICE: Rest (istirahatkan), Ice (kompres dingin), Compression (balut lembut), dan Elevation (tinggikan bagian cedera).",
      "Dalam bulu tangkis, peganglah raket seperti berjabat tangan! Jika teman terkilir ringan saat main bola, ingat pertolongan RICE: istirahatkan dan kompres es!",
      listOf("Teknik pegangan raket forehand, servis, dan kerja sama tim", "Kombinasi jalan, lari, lompat, dan lempar dalam atletik", "Penanganan awal cedera otot ringan (prinsip RICE)"),
      "PJOK Kelas V Kurikulum Merdeka Semester 1",
    )
    add(
      5, SemesterType.GANJIL, 1, SubjectCatalog.SENI_RUPA,
      "Ritme Visual, Pola Berulang, dan Seni Makrame Simpul Tali",
      "Seni Rupa kelas 5 mengenalkan prinsip Ritme (irama visual) pada karya gambar, yaitu pengulangan unsur garis, bentuk, atau warna secara teratur sehingga mata yang memandang terasa nyaman dan dinamis.\n\n" +
        "Selain menggambar, kita berkarya dengan teknik Makrame, yaitu seni merangkai dan menyimpul tali-temali (seperti tali katun atau tali kur) menjadi benda berguna seperti gantungan kunci, gelang persahabatan, atau gantungan pot tanaman.\n\n" +
        "Mengenal simpul kepala, simpul tunggal, dan simpul ganda melatih konsentrasi sekaligus ketekunan!",
      "Tahukah kamu seni Makrame? Makrame adalah kerajinan menyimpul tali menjadi gelang cantik atau gantungan pot! Prinsip pengulangan teratur dalam gambar disebut ritme!",
      listOf("Prinsip ritme dan keseimbangan dalam komposisi seni rupa", "Mengenal simpul dasar Makrame untuk kerajinan tali", "Membuat pola batik atau ragam hias berirama"),
      "Seni Rupa Kelas V Kurikulum Merdeka Semester 1",
    )
    add(
      5, SemesterType.GANJIL, 1, SubjectCatalog.AGAMA,
      "Menjaga Kebersihan Hati, Berempati, dan Meneladani Kisah Teladan",
      "Pendidikan Agama dan Budi Pekerti kelas 5 mengajak kita membersihkan hati dari sifat buruk seperti dengki (iri melihat kesuksesan orang lain), sombong, dan malas beribadah. Sebaliknya, kembangkan sifat Empati: turut merasakan kesusahan saudara atau teman yang sakit dan membantu mereka dengan tulus.\n\n" +
        "Kita juga mempelajari kisah para nabi dan tokoh teladan yang sabar menghadapi cobaan, jujur saat berdagang maupun memimpin, serta selalu menegakkan kebenaran.\n\n" +
        "Anak yang berakhlak baik akan membawa kedamaian di dalam rumah dan disayangi semua orang!",
      "Hindari iri hati saat teman juara, ucapkan selamat dengan tulus! Anak berempati yang sabar dan amanah selalu mendapat ketenangan hati!",
      listOf("Empati adalah kepekaan ikut merasakan dan membantu kesulitan orang lain", "Menjauhi sifat dengki, sombong, dan buruk sangka", "Meneladani kesabaran dan kejujuran tokoh teladan agama"),
      "Pendidikan Agama & Budi Pekerti Kelas V Semester 1",
    )
    add(
      5, SemesterType.GANJIL, 1, SubjectCatalog.PANCASILA,
      "Nilai Luhur Pancasila sebagai Pandangan Hidup & Norma Sosial",
      "Di kelas 5 kita tidak hanya menghafal lambang Pancasila, tetapi memahami bagaimana nilai-nilai Pancasila membimbing norma kehidupan bermasyarakat! Ada empat jenis norma penting: Norma Agama (bersumber dari Tuhan), Norma Kesusilaan (suara hati nurani tentang baik-buruk), Norma Kesopanan (tata krama pergaulan di masyarakat), dan Norma Hukum (aturan tertulis negara beserta sanksinya seperti memakai helm saat berkendara).\n\n" +
        "Mematuhi semua norma tersebut menjaga keteraturan dan keadilan bagi seluruh rakyat Indonesia!",
      "Kenali empat norma kehidupan: Norma Agama dari Tuhan, Kesusilaan dari hati nurani, Kesopanan dari tata krama, dan Norma Hukum adalah aturan resmi negara!",
      listOf("Pancasila sebagai dasar negara dan pandangan hidup bangsa", "Empat macam norma: Agama, Kesusilaan, Kesopanan, dan Hukum", "Menerapkan sikap anti-perundungan (anti-bullying) di sekolah & rumah"),
      "Pendidikan Pancasila Kelas V Kurikulum Merdeka Semester 1",
    )
    add(
      5, SemesterType.GANJIL, 1, SubjectCatalog.IPAS,
      "Cahaya & Bunyi, Ekosistem Sawah, serta Organ Tubuh Manusia",
      "IPAS kelas 5 semester 1 penuh penemuan hebat! Pertama, sifat Cahaya: merambat lurus, menembus benda bening, dapat dipantulkan (cermin), dan dibiaskan (pensil terlihat patah di air). Bunyi dihasilkan benda bergetar dan merambat paling cepat melalui benda padat, cair, lalu gas (tidak bisa merambat di ruang hampa!).\n\n" +
        "Kedua, Rantai Makanan di ekosistem sawah Jawa Timur: Padi (Produsen) -> Tikus (Konsumen I) -> Ular (Konsumen II) -> Elang (Konsumen III) -> Jamur/Bakteri (Pengurai).\n\n" +
        "Ketiga, cara kerja alat pernapasan (hidung -> trakea -> paru-paru alveolus) dan pencernaan manusia (mulut -> kerongkongan -> lambung -> usus halus -> usus besar).",
      "Ingat ya! Cahaya bisa dipantulkan dan dibiaskan, sedangkan bunyi tidak dapat merambat di ruang hampa! Di rantai makanan sawah, padi adalah produsen dan jamur adalah pengurai!",
      listOf("Sifat cahaya dan perambatan bunyi melalui medium zat", "Komponen ekosistem dan aliran energi rantai makanan", "Organ pernapasan (alveolus paru-paru) dan pencernaan manusia"),
      "IPAS Kelas V Kurikulum Merdeka Semester 1",
    )

    // ==================== KELAS 5 — SEMESTER GENAP (9 MAPEL) ====================
    add(
      5, SemesterType.GENAP, 2, SubjectCatalog.BAHASA_INDONESIA,
      "Surat Pribadi vs Resmi, Iklan Persuasif, dan Ringkasan Teks Eksplanasi",
      "Di semester genap kelas 5, kita berlatih menulis Surat Pribadi (bahasa akrab untuk sahabat atau kakek-nenek di desa) dan mengenal struktur Surat Resmi/Undangan (memiliki kop surat, nomor surat, perihal, bahasa baku).\n\n" +
        "Kita juga menganalisis Iklan layanan masyarakat dan komersial: iklan yang baik menggunakan kalimat singkat, jelas, menarik perhatian, dan bersifat persuasif (mengajak).\n\n" +
        "Selain itu, saat membaca teks eksplanasi tentang peristiwa alam seperti proses terjadinya hujan atau pelangi, tulislah ringkasannya berdasarkan pokok pikiran setiap paragraf!",
      "Beda surat pribadi dan resmi mudah dikenali! Surat pribadi bahasanya hangat untuk keluarga atau sahabat, sedangkan surat resmi memakai kop surat dan kata baku!",
      listOf("Perbedaan struktur dan bahasa Surat Pribadi dan Surat Resmi", "Ciri kalimat iklan yang singkat, jelas, dan persuasif", "Meringkas isi teks eksplanasi berdasarkan ide pokok tiap paragraf"),
      "Bahasa Indonesia Kelas V Kurikulum Merdeka Semester 2",
    )
    add(
      5, SemesterType.GENAP, 2, SubjectCatalog.BAHASA_INGGRIS,
      "Parts of the Body, Comparative Adjectives, and Months of the Year",
      "Let us learn comparisons and health vocabulary in Grade 5! Untuk membandingkan dua benda (Comparative), tambahkan akhiran -er + than pada kata sifat pendek: 'The giraffe is taller than the deer' (Jerapah lebih tinggi daripada rusa), 'The elephant is bigger than the cat'.\n\n" +
        "Jika membandingkan yang PALING (Superlative), gunakan the + -est: 'The blue whale is the biggest animal.'\n\n" +
        "Hafalkan juga urutan 12 bulan (January hingga December) dan keluhan kesehatan ringan seperti headache (sakit kepala) atau toothache (sakit gigi)!",
      "Taller than artinya lebih tinggi daripada, bigger than lebih besar, and the biggest artinya paling besar! Remember: brush your teeth to avoid toothache!",
      listOf("Comparative (-er + than) dan Superlative (the + -est)", "Bagian tubuh dan keluhan kesehatan (headache, stomachache)", "Urutan 12 bulan dari January hingga December"),
      "My Next Words Grade 5 Kurikulum Merdeka Semester 2",
    )
    add(
      5, SemesterType.GENAP, 2, SubjectCatalog.BAHASA_JAWA,
      "Aksara Jawa Carakan Lengkap, Pasangan Dasar, & Tembang Macapat",
      "Bocah kelas 5 semester genap kudu prigel maca lan nulis 20 Aksara Jawa Carakan (Ha Na Ca Ra Ka, Da Ta Sa Wa La, Pa Dha Ja Ya Nya, Ma Ga Ba Tha Nga) nganggo sandhangan swara (wulu, suku, taling, pepet, taling tarung) lan sandhangan panyigeg wanda (layar -r, wignyan -h, cecak -ng).\n\n" +
        "Kita uga nepungi Tembang Macapat kaya Pucung lan Gambuh sing nduweni aturan guru gatra (cacahing larik), guru wilangan (cacahing wanda/suku kata), lan guru lagu (tibane swara vokal ing pungkasan gatra).\n\n" +
        "Ayo coba nembangake Pucung kanthi gembira bareng keluarga!",
      "Sugeng sinau Aksara Jawa! Sandhangan layar nambah swara r, wignyan nambah h, lan cecak nambah ng ing pungkasan tembung. Macapat Pucung nduweni patang gatra!",
      listOf("Membaca & menulis Aksara Jawa bersandhangan swara + panyigeg", "Tembang Macapat Pucung dan aturan guru gatra, wilangan, lagu", "Memahami pitutur luhur dalam tembang Jawa Timur"),
      "Mulok Basa Jawa Kelas V SD Disdik Jawa Timur Semester 2",
    )
    add(
      5, SemesterType.GENAP, 2, SubjectCatalog.MATEMATIKA,
      "Sudut, Segitiga-Segi Empat, Volume Kubus & Balok, serta Data",
      "Matematika semester genap kelas 5 membahas sudut, bangun datar lanjut, serta volume kubus dan balok! Jenis sudut: Lancip (< 90 derajat), Siku-siku (= 90 derajat), Tumpul (> 90 dan < 180 derajat), serta Lurus (= 180 derajat). Jumlah ketiga sudut dalam segitiga selalu 180 derajat!\n\n" +
        "Rumus bangun ruang penting:\n" +
        "• Volume Kubus = sisi x sisi x sisi (s3)\n" +
        "• Volume Balok = panjang x lebar x tinggi (p x l x t)\n\n" +
        "Contoh: Akuarium balok berukuran panjang 40 cm, lebar 20 cm, tinggi 30 cm bervolume 40 x 20 x 30 = 24.000 cm3 (24 liter)!",
      "Sudut siku-siku tepat sembilan puluh derajat, sudut lancip kurang dari sembilan puluh, dan tumpul lebih dari sembilan puluh! Volume balok tinggal kalikan panjang, lebar, dan tingginya!",
      listOf("Mengukur besar sudut dengan busur derajat (lancip, siku-siku, tumpul)", "Jumlah sudut segitiga selalu 180 derajat", "Volume Kubus = s x s x s; Volume Balok = p x l x t"),
      "Matematika Kelas V Kurikulum Merdeka Semester 2",
    )
    add(
      5, SemesterType.GENAP, 2, SubjectCatalog.PJOK,
      "Kebugaran Daya Tahan Jantung, Pola Makan Sehat, & Bahaya Rokok",
      "Di kelas 5 semester 2, kita belajar menjaga kesehatan jangka panjang! Daya tahan jantung dan paru-paru (kardiorespirasi) dilatih melalui joging santai 15 menit, bersepeda, atau lompat tali berirama.\n\n" +
        "Pola makan sehat 'Isi Piringku' harus seimbang antara karbohidrat (nasi/jagung), protein (ikan/telur/tempe), sayur, dan buah-buahan, serta membatasi makanan terlalu manis atau terlalu asin.\n\n" +
        "Penting juga memahami bahaya asap rokok dan zat adiktif bagi kesehatan paru-paru anak agar selalu memilih pergaulan dan lingkungan bersih!",
      "Jaga paru-paru tetap bersih dan sehat! Rajinlah bersepeda atau lari pagi, makan makanan bergizi seimbang, serta jauhi asap rokok!",
      listOf("Latihan daya tahan jantung melalui lari santai, renang, bersepeda", "Gizi seimbang Isi Piringku untuk pertumbuhan anak SD", "Menghindari bahaya asap rokok dan minuman tidak sehat"),
      "PJOK Kelas V Kurikulum Merdeka Semester 2",
    )
    add(
      5, SemesterType.GENAP, 2, SubjectCatalog.SENI_RUPA,
      "Seni Karya 2D & 3D, Kolase-Mozaik-Montase, dan Daur Ulang",
      "Ayo kuasai perbedaan tiga teknik seni tempel yang sering keluar di ujian kelas 5!\n\n" +
        "1. Kolase: menempel bermacam-macam bahan berbeda (daun kering, biji-bijian, kapas, kertas) menjadi gambar indah.\n" +
        "2. Mozaik: menempel kepingan bahan SEJENIS berukuran kecil (pecahan keramik, kulit telur, atau potongan kertas sejenis).\n" +
        "3. Montase: menggabungkan potongan gambar JADI dari majalah, koran, atau kalender membentuk satu adegan cerita baru.\n\n" +
        "Ingat pula beda karya 2 Dimensi (panjang & lebar, seperti lukisan) dan 3 Dimensi (bervolume, seperti patung atau guci)!",
      "Ingat bedanya ya! Kolase memakai aneka bahan berbeda, Mozaik memakai kepingan bahan sejenis, sedangkan Montase menggabungkan potongan gambar dari majalah!",
      listOf("Perbedaan Kolase, Mozaik, dan Montase", "Karya 2 Dimensi (lukisan/poster) vs 3 Dimensi (patung/gerabah)", "Mengolah sampah plastik atau kardus menjadi karya seni daur ulang"),
      "Seni Rupa Kelas V Kurikulum Merdeka Semester 2",
    )
    add(
      5, SemesterType.GENAP, 2, SubjectCatalog.AGAMA,
      "Hidup Sederhana, Ikhlas Beramal, dan Persaudaraan Sejati",
      "Anak kelas 5 belajar menyeimbangkan kebutuhan dan keinginan melalui pola hidup sederhana. Hidup sederhana bukan berarti pelit, melainkan tidak boros, tidak pamer barang mahal, dan mensyukuri apa yang dimiliki.\n\n" +
        "Ketika membantu orang tua, menolong teman, atau bersedekah, lakukanlah dengan ikhlas tanpa mengharap pujian ataupun imbalan.\n\n" +
        "Persaudaraan sejati tidak memandang status ekonomi maupun asal daerah, melainkan saling menguatkan dalam kebaikan!",
      "Belajar hidup sederhana membuat kita jauh dari sifat sombong dan boros! Bersedekah dan menolong dengan ikhlas akan membawa kebahagiaan sejati!",
      listOf("Mengamalkan pola hidup sederhana dan hemat", "Ikhlas membantu dan berbagi tanpa mengharap pujian", "Memelihara persaudaraan dan kerukunan di masyarakat"),
      "Pendidikan Agama & Budi Pekerti Kelas V Semester 2",
    )
    add(
      5, SemesterType.GENAP, 2, SubjectCatalog.PANCASILA,
      "Toleransi Keragaman Budaya, Daerahku Bagian NKRI, & Gotong Royong",
      "Wilayah Indonesia membentang dari Sabang sampai Merauke dengan ribuan pulau yang dipersatukan oleh laut dan semangat persatuan. Di kelas 5 semester 2, kita memahami pentingnya menjaga keutuhan wilayah daerah kita sebagai bagian tak terpisahkan dari NKRI.\n\n" +
        "Berbagai upacara adat, alat musik daerah seperti Angklung, Sasando, dan Gamelan Jawa Timur perlu kita lestarikan agar tidak hilang oleh zaman.\n\n" +
        "Gotong royong di lingkungan rumah seperti kerja bakti membersihkan selokan sebelum musim hujan merupakan wujud nyata pengamalan Pancasila!",
      "Dari Sabang sampai Merauke, keberagaman alat musik dan budaya daerah adalah harta berharga bangsa yang wajib kita jaga dan lestarikan bersama!",
      listOf("Menjaga persatuan dan keutuhan wilayah NKRI", "Melestarikan alat musik, tarian, dan tradisi daerah Indonesia", "Aktif bergotong royong menjaga lingkungan sekitar rumah"),
      "Pendidikan Pancasila Kelas V Kurikulum Merdeka Semester 2",
    )
    add(
      5, SemesterType.GENAP, 2, SubjectCatalog.IPAS,
      "Kenampakan Alam Jawa Timur, Warisan Sejarah, & Perubahan Bumi",
      "IPAS kelas 5 semester genap mengajak kita menjelajahi kondisi geografis Indonesia sebagai negara maritim (banyak laut) sekaligus agraris (banyak pertanian subur)!\n\n" +
        "Di Jawa Timur terdapat deretan gunung berapi subur seperti Bromo-Tengger-Semeru dan Kelud, aliran Sungai Brantas yang mengairi sawah, serta Selat Madura yang menghubungkan Pulau Jawa dengan Pulau Madura lewat Jembatan Suramadu.\n\n" +
        "Kita juga memahami mengapa permukaan Bumi terus berubah karena faktor alam (gempa, gunung meletus, erosi) maupun ulah manusia (penebangan hutan yang menyebabkan banjir), sehingga kita wajib melakukan reboisasi dan menjaga alam!",
      "Indonesia adalah negara maritim dan agraris! Di Jawa Timur ada Gunung Bromo, Sungai Brantas, dan Jembatan Suramadu. Mari jaga hutan agar terhindar dari banjir dan longsor!",
      listOf("Indonesia sebagai negara maritim dan agraris yang kaya sumber daya", "Bentang alam dan ekonomi Jawa Timur (Bromo, Brantas, Suramadu)", "Menjaga kelestarian lingkungan untuk mencegah erosi dan banjir"),
      "IPAS Kelas V Kurikulum Merdeka Semester 2 & Profil Jatim",
    )

    // ==================== KELAS 6 — SEMESTER GANJIL (9 MAPEL) ====================
    add(
      6, SemesterType.GANJIL, 1, SubjectCatalog.BAHASA_INDONESIA,
      "Teks Eksplanasi Ilmiah, Fakta Opini Lanjut, dan Ide Pokok Ujian",
      "Selamat menempuh kelas 6, persiapan akhir jenjang SD! Pada semester ganjil kita mendalami Teks Eksplanasi Ilmiah yang menjelaskan proses sebab-akibat fenomena alam atau sosial, dengan struktur 3 bagian: Pernyataan Umum (topik masalah), Deretan Penjelas (proses sebab-akibat berurutan), dan Kesimpulan/Interpretasi.\n\n" +
        "Untuk menghadapi ujian, latih ketelitian menyimpulkan isi paragraf, menemukan makna tersirat, serta mengidentifikasi kata baku (seperti 'analisis', 'kualitas', 'sistem', 'ijazah').\n\n" +
        "Gunakan selalu logika kalimat utama saat merangkum bacaan panjang!",
      "Hai calon lulusan terbaik kelas 6! Struktur teks eksplanasi ada tiga: Pernyataan Umum, Deretan Penjelas sebab-akibat, lalu Kesimpulan! Cek selalu kata baku sesuai KBBI ya!",
      listOf("Struktur Teks Eksplanasi: Pernyataan Umum, Deretan Penjelas, Kesimpulan", "Menyimpulkan gagasan utama dan makna tersirat teks", "Mengoreksi ejaan dan kata baku sesuai EYD/KBBI"),
      "Bahasa Indonesia Kelas VI Kurikulum Merdeka Semester 1",
    )
    add(
      6, SemesterType.GANJIL, 1, SubjectCatalog.BAHASA_INGGRIS,
      "Simple Past Tense (Regular & Irregular Verbs) & Holiday Stories",
      "Welcome to Grade 6! Untuk menceritakan kejadian yang SUDAH lewat di masa lampau (kemarin/minggu lalu), kita menggunakan Simple Past Tense dengan penanda waktu: yesterday (kemarin), last week (minggu lalu), two days ago (dua hari lalu).\n\n" +
        "Kata kerja lampau (Verb 2) terbagi menjadi Regular (+ed: studied, played, visited, cooked) dan Irregular (berubah bentuk: go -> went, eat -> ate, see -> saw, buy -> bought, write -> wrote).\n\n" +
        "Contoh kalimat: 'Yesterday, I went to Bromo mountain and saw a beautiful sunrise!'",
      "Hello Grade 6! For past stories, remember irregular verbs: go becomes went, eat becomes ate, and see becomes saw! Yesterday I went to school by bike!",
      listOf("Penanda waktu lampau: yesterday, last night, last week, ... ago", "Regular verbs (+ed: visited, studied) & Irregular verbs (went, ate, saw)", "Menulis cerita pendek pengalaman liburan di masa lampau"),
      "My Next Words Grade 6 Kurikulum Merdeka Semester 1",
    )
    add(
      6, SemesterType.GANJIL, 1, SubjectCatalog.BAHASA_JAWA,
      "Teks Informasi Globalisasi, Paribasan-Bebasan, lan Aksara Pasangan",
      "Siswa kelas 6 nyinaoni teks informasi babagan perkembangan teknologi lan globalisasi nganggo basa Jawa alus supaya ora kelangan jati diri budaya Jawa Timur sanajan teknologi maju.\n\n" +
        "Ing kawruh basa, kita sinau Paribasan lan Bebasan kaya 'Becik ketitik ala ketara' (perbuatan baik maupun buruk pasti akan tampak pada akhirnya) lan 'Rukun agawe santosa, crah agawe bubrah' (persatuan membuat kuat, pertengkaran membuat hancur).\n\n" +
        "Latih uga maca ukara Aksara Jawa nganggo pasangan dasar supaya siap ujian mulok!",
      "Sugeng sinau kelas 6! Elinga paribasan Jawa: Becik ketitik ala ketara, lan Rukun agawe santosa! Persatuan keluarga nggawe kita tambah kuwat!",
      listOf("Paribasan: Becik ketitik ala ketara; Rukun agawe santosa", "Membaca dan memahami teks informasi teknologi berbahasa Jawa", "Menerapkan pasangan dasar Aksara Jawa"),
      "Mulok Basa Jawa Kelas VI SD Disdik Jawa Timur Semester 1",
    )
    add(
      6, SemesterType.GANJIL, 1, SubjectCatalog.MATEMATIKA,
      "Operasi Pecahan-Desimal, Rasio/Perbandingan, dan Lingkaran",
      "Persiapan ujian Matematika kelas 6 dimulai dari operasi hitung campuran pecahan-desimal, rasio perbandingan, dan bangun datar Lingkaran! Untuk perkalian pecahan, langsung kalikan pembilang x pembilang dan penyebut x penyebut; untuk pembagian pecahan, ubah tanda bagi menjadi kali lalu balik pecahan pembaginya (a/b : c/d = a/b x d/c).\n\n" +
        "Pada lingkaran berjari-jari r (atau diameter d = 2 x r), gunakan pi = 22/7 jika r kelipatan 7, atau pi = 3,14 jika bukan:\n" +
        "• Keliling Lingkaran = 2 x pi x r = pi x d\n" +
        "• Luas Lingkaran = pi x r x r\n\n" +
        "Perbandingan umur atau uang (Rasio A : B) diselesaikan dengan membagi selisih atau jumlah perbandingan secara teliti!",
      "Rumus andalan lingkaran kelas 6: Keliling sama dengan pi kali diameter, dan Luas sama dengan pi kali r kali r! Untuk pembagian pecahan, ubah jadi perkalian dan balik pecahan kedua!",
      listOf("Perkalian & pembagian pecahan serta konversi desimal-persen", "Menghitung Keliling (2 x pi x r) dan Luas (pi x r x r) Lingkaran", "Menyelesaikan soal cerita Rasio dan Perbandingan senilai"),
      "Matematika Kelas VI Kurikulum Merdeka Semester 1",
    )
    add(
      6, SemesterType.GANJIL, 1, SubjectCatalog.PJOK,
      "Strategi Permainan Beregu, Bela Diri, & Kebugaran Menjelang Lulus",
      "Di kelas 6, permainan sepak bola, basket, dan bola voli memadukan teknik dasar dengan taktik kerja sama tim: bertahan (menjaga ruang agar lawan tidak mudah mencetak angka) dan menyerang (mengoper cepat ke rekan yang kosong).\n\n" +
        "Dalam kebugaran jasmani, kita mengukur kekuatan dan daya tahan lewat latihan sirkuit sederhana (push-up ringan, sit-up, lari bolak-balik/shuttle run, dan peregangan).\n\n" +
        "Jaga keseimbangan antara jam belajar tambahan untuk ujian dan olahraga ringan 20–30 menit agar otak tetap tajam dan tidak stres!",
      "Bermain beregu butuh komunikasi dan kerja sama! Jangan lupa sempatkan olahraga ringan di antara waktu belajar persiapan ujian agar tubuh tetap bugar!",
      listOf("Pola penyerangan dan pertahanan sederhana permainan beregu", "Latihan kebugaran sirkuit (kelincahan, kekuatan, kelenturan)", "Manajemen waktu olahraga dan istirahat selama persiapan ujian"),
      "PJOK Kelas VI Kurikulum Merdeka Semester 1",
    )
    add(
      6, SemesterType.GANJIL, 1, SubjectCatalog.SENI_RUPA,
      "Unsur & Prinsip Seni Rupa Lanjut, Poster Kampanye, dan Kritik Karya",
      "Seniman kelas 6 menguasai 8 prinsip seni rupa: Kesatuan, Keseimbangan (simetris maupun asimetris), Irama, Penekanan (point of interest), Proporsi, Keselarasan, Gradasi, dan Kontras!\n\n" +
        "Kita menerapkannya dalam pembuatan Poster Edukasi atau Reklame dengan memadukan huruf tegas (tipografi), gambar menarik, dan warna kontras agar pesan seperti 'Hemat Air Selamatkan Bumi' terbaca jelas dari kejauhan.\n\n" +
        "Kita juga belajar mengapresiasi karya teman secara sopan dengan menyebutkan kelebihan warna dan usulan perbaikannya.",
      "Membuat poster kelas 6 harus memadukan gambar menarik, warna kontras yang jelas terbaca, dan kalimat ajakan yang singkat namun mengena!",
      listOf("Prinsip desain: keseimbangan, proporsi, kontras, dan penekanan", "Merancang poster edukasi dengan tipografi dan warna kontras", "Memberikan apresiasi dan masukan membangun atas karya seni"),
      "Seni Rupa Kelas VI Kurikulum Merdeka Semester 1",
    )
    add(
      6, SemesterType.GANJIL, 1, SubjectCatalog.AGAMA,
      "Kejujuran Menghadapi Ujian, Tanggung Jawab Remaja Awal, & Doa",
      "Menjelang akhir SD, ujian terbaik bukan sekadar angka di kertas, tetapi kejujuran hati! Anak yang jujur berani mengerjakan ujian dengan kemampuannya sendiri tanpa menyontek karena yakin Tuhan Maha Melihat segala perbuatan.\n\n" +
        "Selain itu, kalian mulai memasuki masa remaja awal sehingga harus menjaga pergaulan baik, menghormati tubuh sendiri, bijak menggunakan gawai (HP) untuk belajar, dan berbakti kepada orang tua.\n\n" +
        "Perkuat ikhtiar belajar dengan doa tulus setiap hari!",
      "Nilai tinggi karena usaha jujur jauh lebih mulia daripada nilai tinggi hasil menyontek! Gunakan waktumu dengan bijak dan selalu berdoa memohon keberkahan ilmu!",
      listOf("Integritas dan kejujuran sebagai kunci kemuliaan belajar", "Tanggung jawab menjaga pergaulan dan bijak memakai gawai", "Keseimbangan antara ikhtiar belajar keras dan doa"),
      "Pendidikan Agama & Budi Pekerti Kelas VI Semester 1",
    )
    add(
      6, SemesterType.GANJIL, 1, SubjectCatalog.PANCASILA,
      "Keterkaitan Lima Sila Pancasila dan Semangat Bela Negara di Rumah",
      "Di kelas 6 semester 1, kita memahami bahwa kelima sila Pancasila merupakan satu kesatuan utuh yang saling menjiwai—artinya Sila ke-1 menjiwai sila ke-2 sampai ke-5!\n\n" +
        "Sikap Bela Negara bagi pelajar SD bukanlah memanggul senjata, melainkan belajar sungguh-sungguh, disiplin, mencintai produk dalam negeri Indonesia, menangkal berita bohong (hoaks), serta menjaga persatuan dan toleransi di media sosial maupun lingkungan nyata.\n\n" +
        "Jadilah generasi muda yang cerdas, berakhlak mulia, dan cinta NKRI!",
      "Kelima sila Pancasila adalah satu kesatuan yang saling menjiwai! Bela negara anak SD adalah belajar tekun, jujur, dan cinta tanah air Indonesia!",
      listOf("Pancasila sebagai satu kesatuan bulat dan utuh", "Wujud bela negara pelajar: tekun belajar dan cinta produk Indonesia", "Bijak menyaring informasi agar terhindar dari berita bohong"),
      "Pendidikan Pancasila Kelas VI Kurikulum Merdeka Semester 1",
    )
    add(
      6, SemesterType.GANJIL, 1, SubjectCatalog.IPAS,
      "Rangka & Sendi Manusia, Sistem Tata Surya, dan Rotasi-Revolusi",
      "IPAS kelas 6 semester ganjil membahas tubuh kita hingga ruang angkasa! Rangka manusia berfungsi menegakkan tubuh, melindungi organ vital (tengkorak melindungi otak, tulang rusuk melindungi jantung-paru), serta tempat melekatnya otot. Sendi menghubungkan tulang—seperti sendi engsel pada siku/lutut (gerak satu arah) dan sendi peluru pada bahu (gerak ke segala arah).\n\n" +
        "Di ruang angkasa, 8 planet mengorbit Matahari: Merkurius, Venus, Bumi, Mars, Jupiter, Saturnus, Uranus, Neptunus! Bumi berotasi 24 jam menyebabkan siang-malam dan perbedaan 3 zona waktu Indonesia (WIB, WITA, WIT), sementara revolusi Bumi 365 hari menyebabkan pergantian musim!",
      "Urutan delapan planet dari Matahari: Merkurius, Venus, Bumi, Mars, Jupiter, Saturnus, Uranus, Neptunus! Rotasi Bumi 24 jam menimbulkan siang malam, dan revolusi 1 tahun menimbulkan pergantian musim!",
      listOf("Fungsi rangka, otot, dan macam sendi (engsel, peluru, putar)", "8 planet Tata Surya dari Merkurius hingga Neptunus", "Akibat Rotasi Bumi (siang-malam, WIB/WITA/WIT) dan Revolusi Bumi"),
      "IPAS Kelas VI Kurikulum Merdeka Semester 1",
    )

    // ==================== KELAS 6 — SEMESTER GENAP (9 MAPEL) ====================
    add(
      6, SemesterType.GENAP, 2, SubjectCatalog.BAHASA_INDONESIA,
      "Pidato Persuasif, Teks Laporan Pengamatan, & Formulir Resmi",
      "Menjelang kelulusan SD di semester genap, ada tiga materi kunci Bahasa Indonesia! Pertama, Pidato Persuasif untuk mengajak kebaikan—strukturnya terdiri dari Pembukaan (salam, sapaan hormat, syukur), Isi (gagasan + ajakan 'Marilah kita...'), dan Penutup (kesimpulan, mohon maaf, salam).\n\n" +
        "Kedua, Teks Laporan Hasil Pengamatan disusun secara objektif sesuai fakta yang dilihat atau diukur langsung (contoh: pengamatan pertumbuhan tanaman atau kunjungan museum).\n\n" +
        "Ketiga, mengisi Formulir pendaftaran atau daftar riwayat hidup dengan jujur, rapi, dan menggunakan huruf jelas!",
      "Hai kakak kelas 6! Saat berpidato, awali dengan salam hangat di pembukaan, sampaikan ajakan positif pada bagian isi, dan tutup dengan permohonan maaf serta salam penutup!",
      listOf("Struktur Pidato: Pembukaan, Isi Persuasif, dan Penutup", "Laporan pengamatan harus berdasarkan fakta nyata hasil observasi", "Tata cara mengisi formulir resmi dan daftar riwayat hidup"),
      "Bahasa Indonesia Kelas VI Kurikulum Merdeka Semester 2",
    )
    add(
      6, SemesterType.GENAP, 2, SubjectCatalog.BAHASA_INGGRIS,
      "Future Dreams (Simple Future 'Will / Going To') & Professions",
      "Let us dream big before graduating elementary school! Untuk mengungkapkan rencana atau cita-cita masa depan (Future Tense), gunakan kata 'will' atau 'am going to' diikuti kata kerja dasar! Contoh: 'I will study hard to pass the exam' (Saya akan belajar giat untuk lulus ujian), dan 'I want to be a doctor / engineer / teacher.'\n\n" +
        "Nama profesi penting: Doctor (dokter), Teacher (guru), Pilot (pilot), Farmer (petani), Architect (arsitek), Scientist (ilmuwan), Police officer (polisi).\n\n" +
        "Ungkapkan cita-citamu dalam Bahasa Inggris dengan penuh percaya diri!",
      "What do you want to be in the future? I want to be a scientist! I will study hard and help my parents every day!",
      listOf("Menyatakan rencana masa depan memakai 'will' atau 'going to'", "Kosakata profesi: Doctor, Teacher, Engineer, Scientist, Pilot", "Menulis karangan pendek tentang cita-cita dan rencana SMP"),
      "My Next Words Grade 6 Kurikulum Merdeka Semester 2",
    )
    add(
      6, SemesterType.GENAP, 2, SubjectCatalog.BAHASA_JAWA,
      "Sesorah (Pidato Basa Jawa) lan Tembang Pangkur / Mijil",
      "Ing semester genap kelas 6, siswa sinau Sesorah utawa pidato nganggo basa Jawa krama, tuladhane sesorah perpisahan kelas VI utawa sesorah ngajeni Bapak lan Ibu.\n\n" +
        "Urutane sesorah yaiku: (1) Salam pambuka ('Assalamu'alaikum / Sugeng enjang'), (2) Atur pakurmatan marang para rawuh, (3) Puji syukur, (4) Wose/isi sesorah lan atur panuwun, (5) Nyuwun pangapura lan salam panutup.\n\n" +
        "Kanthi nguwasani sesorah, bocah Jawa Timur bisa nguri-uri budaya Jawa ing saben acara resmi!",
      "Sesorah iku pidato nganggo basa Jawa krama! Urutane yaiku salam pambuka, pakurmatan, puji syukur, isi sesorah, lan salam panutup kanthi alus lan sopan!",
      listOf("Urutan kerangka Sesorah (pidato berbahasa Jawa): Pambuka, Isi, Panutup", "Menggunakan krama inggil secara santun saat berpidato", "Mengenal wewaler dan pesan moral tembang Pangkur/Mijil"),
      "Mulok Basa Jawa Kelas VI SD Disdik Jawa Timur Semester 2",
    )
    add(
      6, SemesterType.GENAP, 2, SubjectCatalog.MATEMATIKA,
      "Bangun Ruang Lanjut (Tabung, Prisma, Limas) & Statistika (Mean-Median-Modus)",
      "Puncak persiapan ujian Matematika kelas 6 adalah Bangun Ruang dan Statistika! Untuk Bangun Ruang:\n" +
        "• Volume Prisma Segitiga = Luas Alas Segitiga x tinggi\n" +
        "• Volume Tabung = pi x r x r x tinggi\n" +
        "• Volume Kerucut = 1/3 x pi x r x r x tinggi\n\n" +
        "Sedangkan Statistika pengolah data punya 3 ukuran wajib:\n" +
        "• Mean (Rata-rata) = Jumlah seluruh nilai : Banyak data\n" +
        "• Median = Nilai tengah SETELAH data diurutkan dari terkecil ke terbesar!\n" +
        "• Modus = Nilai yang PALING SERING muncul (frekuensi terbanyak).\n\n" +
        "Ingat: jangan pernah mencari Median sebelum datanya diurutkan!",
      "Tips sukses ujian akhir Matematika kelas 6! Mean adalah rata-rata, Modus data paling sering muncul, dan Median adalah nilai tengah tapi datanya WAJIB diurutkan dulu dari yang paling kecil!",
      listOf("Volume Tabung = pi x r x r x t; Prisma = Luas alas x t", "Mean = rata-rata (jumlah data : banyak data)", "Median = nilai tengah data terurut; Modus = data terbanyak muncul"),
      "Matematika Kelas VI Kurikulum Merdeka Semester 2",
    )
    add(
      6, SemesterType.GENAP, 2, SubjectCatalog.PJOK,
      "Evaluasi Kebugaran, Kesehatan Masa Pubertas, & Keselamatan Diri",
      "Di kelas 6 semester genap, selain menjaga kebugaran tubuh lewat latihan kelenturan dan permainan beregu, kita juga mempelajari Pendidikan Kesehatan Reproduksi dan Kebersihan Diri saat memasuki awal masa pubertas (peralihan menuju remaja).\n\n" +
        "Perubahan fisik seperti tumbuh lebih cepat dan kelenjar keringat lebih aktif menuntut kita menjaga kebersihan pakaian dalam, mandi teratur, mengganti pakaian lembap setelah olahraga, serta berani menolak sentuhan yang tidak pantas.\n\n" +
        "Tubuh kita adalah amanah berharga yang harus selalu dijaga kesehatannya!",
      "Menjaga kebersihan diri setelah olahraga dan memahami perubahan tumbuh kembang adalah tanda anak kelas 6 yang dewasa dan peduli kesehatan!",
      listOf("Menjaga kebersihan badan dan pakaian saat masa pubertas awal", "Evaluasi kebugaran jasmani mandiri secara aman", "Keselamatan diri dan menjaga batas privasi tubuh"),
      "PJOK Kelas VI Kurikulum Merdeka Semester 2",
    )
    add(
      6, SemesterType.GENAP, 2, SubjectCatalog.SENI_RUPA,
      "Patung Nusantara, Karya Pameran Kelas, dan Desain Kemasan",
      "Sebelum lulus SD, seniman kelas 6 mempelajari ragam karya patung Nusantara (patung religi, patung monumen perjuangan seperti Tugu Pahlawan Surabaya, hingga patung dekoratif) dengan teknik memahat, membutsir (mengurangi/menambah bahan lunak), dan mencetak.\n\n" +
        "Kita juga menyiapkan pameran mini karya terbaik dan merancang kemasan produk sederhana (seperti kotak oleh-oleh khas Jawa Timur) yang rapi, kuat, dan memuat informasi nama produk!\n\n" +
        "Teruslah berkarya dengan imajinasi tanpa batas!",
      "Patung Monumen seperti Tugu Pahlawan Surabaya adalah pengingat sejarah! Teknik membentuk tanah liat atau plastisin dengan menambah dan mengurangi bahan disebut membutsir!",
      listOf("Jenis dan fungsi patung serta teknik memahat dan membutsir", "Merancang kemasan produk kreatif beserta label informasinya", "Menyusun portofolio karya terbaik untuk pameran mini"),
      "Seni Rupa Kelas VI Kurikulum Merdeka Semester 2",
    )
    add(
      6, SemesterType.GENAP, 2, SubjectCatalog.AGAMA,
      "Syukur Kelulusan, Menjaga Silaturahmi, dan Akhlak Menuju SMP",
      "Di semester akhir SD, mari renungkan betapa banyak ilmu dan kasih sayang yang telah diberikan Tuhan melalui Ayah, Ibu, dan para guru sejak kelas 1 hingga kelas 6.\n\n" +
        "Wujudkan rasa syukur dengan menjaga silaturahmi, tetap rendah hati bila diterima di sekolah impian, memaafkan kesalahan teman, serta terus membawa kebiasaan baik beribadah dan jujur hingga ke jenjang SMP nanti.\n\n" +
        "Ilmu yang disertai akhlak mulia akan membawa keberkahan sepanjang hayat!",
      "Selamat bersiap menuju SMP! Tetaplah rendah hati, sayangi kedua orang tua, jaga silaturahmi dengan sahabat, dan amalkan ilmu dengan akhlak mulia!",
      listOf("Bersyukur atas bimbingan orang tua dan guru selama 6 tahun SD", "Menjaga silaturahmi dan persaudaraan saat berpisah menuju SMP", "Mempertahankan ibadah dan kejujuran dalam jenjang berikutnya"),
      "Pendidikan Agama & Budi Pekerti Kelas VI Semester 2",
    )
    add(
      6, SemesterType.GENAP, 2, SubjectCatalog.PANCASILA,
      "Persatuan dalam Globalisasi, Cinta Budaya Lokal, & Hak Asasi Anak",
      "Arus globalisasi membuat budaya luar negeri mudah masuk melalui internet dan televisi. Anak Pancasila kelas 6 harus cerdas menyaring budaya asing: ambil yang bermanfaat seperti kedisiplinan dan ilmu pengetahuan, namun tetap bangga pada jati diri budaya Indonesia!\n\n" +
        "Kita juga memahami pentingnya Musyawarah Mufakat (Sila 4) dan Keadilan Sosial (Sila 5) dalam kehidupan bernegara agar hak setiap warga negara—termasuk hak anak atas pendidikan—terpenuhi dengan adil.\n\n" +
        "Bersama Kiki & Nando, mari melangkah ke SMP sebagai Pelajar Pancasila tangguh!",
      "Di era globalisasi, manfaatkan teknologi untuk belajar ilmu baru sambil tetap mencintai budaya daerah Jawa Timur dan nilai luhur Pancasila!",
      listOf("Menyaring pengaruh globalisasi dengan berpegang pada Pancasila", "Peran aktif anak dalam menjaga lingkungan sekolah dan rumah", "Kesiapan menjadi Pelajar Pancasila di jenjang SMP"),
      "Pendidikan Pancasila Kelas VI Kurikulum Merdeka Semester 2",
    )
    add(
      6, SemesterType.GENAP, 2, SubjectCatalog.IPAS,
      "Proklamasi Kemerdekaan, Krisis Iklim, & Energi Masa Depan",
      "Di bab penutup IPAS kelas 6, kita memadukan perjuangan bangsa dan masa depan Bumi! Proklamasi Kemerdekaan Indonesia pada 17 Agustus 1945 oleh Ir. Soekarno dan Drs. Moh. Hatta merupakan hasil persatuan seluruh rakyat. Peristiwa bersejarah di Jawa Timur seperti Pertempuran 10 November 1945 di Surabaya (Hari Pahlawan) mengajarkan semangat pantang menyerah!\n\n" +
        "Untuk menjaga masa depan Bumi dari pemanasan global dan krisis energi, kita mengembangkan energi terbarukan (panel surya, angin, air, panas bumi), mengurangi sampah plastik (3R: Reduce, Reuse, Recycle), dan menanam pohon.\n\n" +
        "Selamat bersiap menghadapi ujian akhir dengan percaya diri!",
      "Ingat semangat 10 November Hari Pahlawan di Surabaya! Kini tugas kita mengisi kemerdekaan dengan rajin belajar dan menjaga Bumi memakai energi ramah lingkungan serta 3R!",
      listOf("Makna Proklamasi 17 Agustus 1945 dan Hari Pahlawan 10 November Surabaya", "Dampak pemanasan global dan pentingnya energi terbarukan", "Gerakan 3R (Reduce, Reuse, Recycle) melestarikan lingkungan"),
      "IPAS Kelas VI Kurikulum Merdeka Semester 2 & Sejarah Jatim",
    )

    return list
  }
}
