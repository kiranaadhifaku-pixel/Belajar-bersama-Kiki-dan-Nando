package com.example.data.local.seeder

import com.example.data.local.LearningMaterialEntity
import com.example.data.local.SemesterType
import com.example.data.local.SubjectCatalog

object MaterialsSeederPart1 {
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

    // ==================== KELAS 1 — SEMESTER GANJIL (9 MAPEL) ====================
    add(
      1, SemesterType.GANJIL, 1, SubjectCatalog.BAHASA_INDONESIA,
      "Mengenal Huruf Vokal, Konsonan, dan Suku Kata",
      "Halo adik kelas 1! Saat mulai belajar membaca di sekolah maupun di rumah, hal pertama yang kita pelajari adalah huruf vokal dan huruf konsonan. Huruf vokal berjumlah lima, yaitu a, i, u, e, o. Coba ucapkan pelan-pelan: a seperti 'apel', i seperti 'ikan', u seperti 'ular', e seperti 'ember', dan o seperti 'obat'.\n\n" +
        "Gabungan huruf konsonan seperti b, c, d, k, m, p dengan huruf vokal membentuk suku kata, misalnya ba, bi, bu, be, bo. Saat dua suku kata digabung seperti ba + ju menjadi kata 'baju', dan bu + ku menjadi 'buku'.\n\n" +
        "Ayo berlatih menunjuk benda di kamar bersama Ayah atau Ibu sambil mengeja suku katanya dengan suara nyaring setiap sore!",
      "Halo adik kelas 1! Yuk ingat lima huruf vokal: a, i, u, e, o. Gabungkan dengan konsonan menjadi ba, bi, bu, be, bo, lalu baca kata ba-ju dan bu-ku bersama Kiki!",
      listOf("Lima huruf vokal: a, i, u, e, o", "Suku kata terbentuk dari konsonan + vokal", "Membaca lancar dengan mengeja benda di rumah"),
      "Bahasa Indonesia Kelas I Kurikulum Merdeka (Bab 1–3)",
    )
    add(
      1, SemesterType.GANJIL, 1, SubjectCatalog.BAHASA_INGGRIS,
      "Greetings, Introduction, and Numbers 1–10",
      "Hello little star! Di kelas 1 semester ganjil kita mulai mengenal sapaan sopan dalam Bahasa Inggris. Saat bertemu di pagi hari kita ucapkan 'Good morning!' (Selamat pagi), siang hari 'Good afternoon!', dan saat berpamitan kita ucapkan 'Good bye!'. Untuk menanyakan nama teman, ucapkan 'What is your name?' lalu jawab 'My name is ...'.\n\n" +
        "Kita juga berhitung angka 1 sampai 10: One (1), Two (2), Three (3), Four (4), Five (5), Six (6), Seven (7), Eight (8), Nine (9), Ten (10).\n\n" +
        "Latihan di rumah bersama Orang Tua: hitung pensil atau mainan di meja memakai Bahasa Inggris mulai dari one sampai ten!",
      "Hi kids! Good morning means selamat pagi. Let us count together with Nando: one, two, three, four, five, six, seven, eight, nine, ten!",
      listOf("Good morning = selamat pagi, Good bye = sampai jumpa", "Memperkenalkan diri dengan 'My name is ...'", "Berhitung angka 1 sampai 10 (One to Ten)"),
      "My Next Words Grade 1 Kurikulum Merdeka Semester 1",
    )
    add(
      1, SemesterType.GANJIL, 1, SubjectCatalog.BAHASA_JAWA,
      "Perangan Awak (Anggota Tubuh) lan Tembang Dolanan",
      "Sugeng sinau bocah pinter! Ing semester ganjil kelas 1 iki kita sinau jenenge perangan awak nganggo Basa Jawa. Kepala diarani sirah, mata diarani mripat, telinga diarani kuping, hidung diarani irung, tangan diarani tangan, lan kaki diarani sikil.\n\n" +
        "Nalika ngomong karo Bapak lan Ibu, kita uga kudu sinau basa alus supaya dadi anak sing bekti. Sapaan esuk yaiku 'Sugeng enjang' lan ucapan matur nuwun tegese terima kasih.\n\n" +
        "Ayo nyanyi tembang dolanan Jawa Timur kaya 'Cublak-Cublak Suweng' utawa 'Sluku-Sluku Bathok' bareng kulawarga ing omah!",
      "Sugeng enjang adik pinter! Yuk sebutake anggota awak nganggo Basa Jawa: mripat iku mata, irung iku hidung, kuping iku telinga, lan sikil iku kaki!",
      listOf("Mripat = mata, irung = hidung, kuping = telinga, sikil = kaki", "Sugeng enjang artinya selamat pagi", "Mengenal tembang dolanan anak Jawa Timur"),
      "Mulok Basa Jawa Kelas I SD Disdik Jawa Timur Semester 1",
    )
    add(
      1, SemesterType.GANJIL, 1, SubjectCatalog.MATEMATIKA,
      "Bilangan 1–20, Menghitung Benda, dan Penjumlahan Dasar",
      "Hai jagoan kecil! Di semester ganjil kelas 1, kita belajar membilang angka 1 sampai 20 serta membandingkan banyak benda. Jika ada 7 kelereng dan 5 kelereng, maka 7 lebih banyak dari 5, sedangkan 5 lebih sedikit dari 7.\n\n" +
        "Setelah mahir membilang, kita belajar penjumlahan dan pengurangan sederhana sampai 20. Contohnya: Ibu membeli 6 buah jeruk, lalu Ayah membawa lagi 4 jeruk. Jumlah jeruk seluruhnya adalah 6 + 4 = 10 buah jeruk! Cara mudahnya: simpan angka 6 di kepala, lalu hitung maju 4 langkah dengan jari: 7, 8, 9, 10.\n\n" +
        "Berlatihlah menghitung sendok, gelas, atau buku di rumah agar hitunganmu makin cepat dan teliti!",
      "Yuk berhitung bersama Kiki! Kalau ada 6 jeruk ditambah 4 jeruk, simpan 6 di ingatan lalu hitung maju empat jari: tujuh, delapan, sembilan, sepuluh!",
      listOf("Membaca dan menulis lambang bilangan 1–20", "Membandingkan bilangan lebih banyak dan lebih sedikit", "Menjumlah dan mengurang bilangan sampai 20"),
      "Matematika Kelas I Kurikulum Merdeka (Bab 1–4)",
    )
    add(
      1, SemesterType.GANJIL, 1, SubjectCatalog.PJOK,
      "Gerak Dasar Berjalan, Berlari, dan Sikap Tubuh Tegak",
      "Salam sehat anak ceria! Pelajaran PJOK kelas 1 mengajak kita menggerakkan badan agar tumbuh kuat dan lincah. Gerak berpindah tempat disebut gerak lokomotor, contohnya berjalan lurus mengikuti garis, berlari pelan (joging), dan melompat seperti katak.\n\n" +
        "Kita juga perlu menjaga sikap tubuh yang benar: saat duduk membaca di meja, punggung harus tegak dan tidak membungkuk agar tulang belakang tumbuh lurus. Saat berjalan, ayunkan lengan secara bergantian dengan langkah kaki.\n\n" +
        "Jangan lupa lakukan pemanasan ringan sebelum bermain di halaman dan minum air putih sesudah berkeringat!",
      "Ayo gerak sehat bersama Nando! Berjalan, berlari, dan melompat termasuk gerak berpindah tempat. Ingat selalu duduk tegak saat belajar ya!",
      listOf("Berjalan, berlari, dan melompat adalah gerak lokomotor", "Menjaga sikap duduk dan berdiri dengan punggung tegak", "Pemanasan sebelum olahraga mencegah cedera"),
      "PJOK Kelas I Kurikulum Merdeka Semester 1",
    )
    add(
      1, SemesterType.GANJIL, 1, SubjectCatalog.SENI_RUPA,
      "Mengenal Titik, Aneka Garis, dan Bentuk Geometris Dasar",
      "Hai seniman cilik! Tahukah kamu bahwa setiap gambar indah dimulai dari titik dan garis? Di kelas 1 semester 1 kita mengenal bermacam-macam garis: garis lurus mendatar, garis tegak, garis miring, garis lengkung seperti pelangi, dan garis zig-zag seperti gunung.\n\n" +
        "Ketika garis-garis bertemu dan tertutup, terbentuklah bentuk bangun seperti lingkaran (seperti roda atau matahari), segitiga (seperti atap rumah), dan persegi empat (seperti jendela atau buku).\n\n" +
        "Coba gambar sebuah rumah sederhana di buku gambar menggunakan gabungan garis lurus, segitiga untuk atap, persegi untuk dinding, dan lingkaran untuk matahari!",
      "Halo seniman hebat! Semua gambar dimulai dari titik dan garis. Gabungkan garis lengkung, zig-zag, segitiga, dan lingkaran menjadi gambar rumah impianmu!",
      listOf("Macam garis: lurus, lengkung, zig-zag, dan bergelombang", "Bentuk dasar gambar: lingkaran, segitiga, persegi", "Menggambar benda sekitar dari bentuk geometris"),
      "Seni Rupa Kelas I Kurikulum Merdeka Semester 1",
    )
    add(
      1, SemesterType.GANJIL, 1, SubjectCatalog.AGAMA,
      "Berdoa, Bersyukur, dan Kasih Sayang kepada Keluarga",
      "Anak hebat yang berakhlak mulia selalu mengawali setiap kegiatan dengan berdoa kepada Tuhan Yang Maha Esa. Sebelum mulai belajar di rumah bersama Ayah dan Ibu, biasakan membaca doa agar hati tenang dan ilmu mudah dipahami.\n\n" +
        "Kita juga belajar bersyukur atas tubuh yang sehat, mata untuk membaca, telinga untuk mendengar, serta kasih sayang orang tua. Wujud bakti kepada Ayah dan Ibu adalah berbicara dengan suara lembut, segera merapikan mainan setelah bermain, dan mengucapkan terima kasih saat diberi bantuan.\n\n" +
        "Biasakan juga mengucapkan salam ketika masuk atau keluar rumah dengan senyuman ramah!",
      "Anak saleh dan berbudi pekerti selalu berdoa sebelum belajar, berkata lembut kepada Ayah dan Ibu, serta rajin bersyukur setiap hari!",
      listOf("Berdoa sebelum dan sesudah belajar serta makan", "Bersyukur atas nikmat kesehatan dan keluarga", "Hormati dan sayangi orang tua dengan tutur kata lembut"),
      "Pendidikan Agama & Budi Pekerti Kelas I Kurikulum Merdeka",
    )
    add(
      1, SemesterType.GANJIL, 1, SubjectCatalog.PANCASILA,
      "Mengenal Bendera Merah Putih, Garuda Pancasila, & Aturan Rumah",
      "Aku cinta Indonesia! Di kelas 1 kita mengenal identitas negara kita: bendera kebangsaan Indonesia berwarna Merah Putih (Merah berarti berani, Putih berarti suci) dan lagu kebangsaan kita adalah Indonesia Raya.\n\n" +
        "Lambang negara Indonesia adalah Burung Garuda Pancasila. Di dadanya terdapat perisai berisi 5 lambang sila Pancasila: Bintang Emas (Sila 1), Rantai Emas (Sila 2), Pohon Beringin (Sila 3), Kepala Banteng (Sila 4), serta Padi dan Kapas (Sila 5).\n\n" +
        "Di rumah juga ada aturan yang membuat keluarga hidup tertib dan rukun, seperti bangun pagi tepat waktu, izin orang tua sebelum bermain, dan merapikan sepatu di rak.",
      "Merah berani, putih suci! Bendera kita Merah Putih, lambang negara Garuda Pancasila, dan menaati aturan rumah membuat keluarga selalu rukun!",
      listOf("Bendera Indonesia Merah Putih; lagu kebangsaan Indonesia Raya", "Lambang negara Garuda Pancasila dengan 5 sila", "Menaati aturan rumah menjaga ketertiban keluarga"),
      "Pendidikan Pancasila Kelas I Kurikulum Merdeka Semester 1",
    )
    add(
      1, SemesterType.GANJIL, 1, SubjectCatalog.IPAS,
      "Mengenal Anggota Tubuh, Pancaindra, dan Kebersihan Diri",
      "Halo penjelajah kecil! Mari mengenal bagian tubuh kita dan kegunaannya dalam pelajaran IPAS dasar. Kita memiliki lima alat indra atau pancaindra yang luar biasa: mata untuk melihat, telinga untuk mendengar, hidung untuk mencium bau, lidah untuk mengecap rasa manis-asin-asam, dan kulit untuk meraba halus atau kasar.\n\n" +
        "Agar tubuh tidak mudah sakit, kita wajib menjaga kebersihan diri: mandi dua kali sehari memakai sabun, menggosok gigi setelah makan dan sebelum tidur, serta mencuci tangan pakai sabun sebelum memegang makanan.\n\n" +
        "Coba tebak bersama Ibu: indra apakah yang kita gunakan untuk mendengar suara burung dan musik?",
      "Hai penjelajah cilik! Pancaindra kita ada lima: mata melihat, telinga mendengar, hidung mencium, lidah mengecap, dan kulit meraba. Rawatlah tubuh dengan bersih setiap hari!",
      listOf("Pancaindra: mata, telinga, hidung, lidah, dan kulit", "Menjaga kebersihan: mandi, gosok gigi, cuci tangan pakai sabun", "Membedakan rasa, suara, bau, dan tekstur benda"),
      "Pengenalan IPAS Kelas I Kurikulum Merdeka Semester 1",
    )

    // ==================== KELAS 1 — SEMESTER GENAP (9 MAPEL) ====================
    add(
      1, SemesterType.GENAP, 2, SubjectCatalog.BAHASA_INDONESIA,
      "Kalimat Sederhana, Kata Ajaib, dan Memahami Cerita Pendek",
      "Selamat naik ke semester genap! Kini kamu sudah bisa membaca kata dan menyusunnya menjadi kalimat pendek, misalnya 'Kiki membaca buku cerita' atau 'Ibu memasak sayur bayam'. Setiap awal kalimat diawali huruf kapital dan diakhiri tanda titik (.).\n\n" +
        "Ingat pula tiga kata ajaib dalam pergaulan sopan sehari-hari: ucapkan 'Tolong' saat meminta bantuan, ucapkan 'Terima kasih' setelah dibantu, dan ucapkan 'Maaf' bila tidak sengaja melakukan kesalahan.\n\n" +
        "Bacalah cerita bergambar pendek setiap malam bersama orang tua, lalu ceritakan kembali siapa tokoh dan apa isi ceritanya!",
      "Halo pembaca cilik! Jangan lupa tiga kata ajaib: Tolong, Terima kasih, dan Maaf. Susunlah kalimat sederhana dengan rapi dan beri tanda titik di akhirnya!",
      listOf("Menyusun kalimat sederhana berpola Subjek-Predikat-Objek", "Menggunakan kata sopan: Tolong, Terima kasih, Maaf", "Menceritakan kembali isi dongeng pendek"),
      "Bahasa Indonesia Kelas I Kurikulum Merdeka Semester 2",
    )
    add(
      1, SemesterType.GENAP, 2, SubjectCatalog.BAHASA_INGGRIS,
      "Colors, Fruits, and Family Members",
      "Welcome to Semester 2! Mari tambah kosakata Bahasa Inggris seru tentang warna, buah-buahan, dan anggota keluarga. Warna dasar: Red (merah), Blue (biru), Yellow (kuning), Green (hijau), White (putih), Black (hitam).\n\n" +
        "Buah yang sering ada di meja makan: Apple (apel), Banana (pisang), Mango (mangga), Orange (jeruk), Watermelon (semangka). Anggota keluarga di rumah: Father (ayah), Mother (ibu), Brother (saudara laki-laki), Sister (saudara perempuan).\n\n" +
        "Contoh kalimat mudah: 'I like red apple' artinya saya suka apel merah!",
      "Hi! Red is merah, yellow is kuning, banana is pisang, and mother is ibu. Let us say together: I love my family!",
      listOf("Nama warna: Red, Blue, Yellow, Green, White, Black", "Nama buah: Apple, Banana, Mango, Orange", "Keluarga: Father, Mother, Brother, Sister"),
      "My Next Words Grade 1 Kurikulum Merdeka Semester 2",
    )
    add(
      1, SemesterType.GENAP, 2, SubjectCatalog.BAHASA_JAWA,
      "Kewan Ing Kiwa Tengen lan Tata Krama Ing Omah",
      "Ing semester genap iki, ayo sinau jenenge kewan ing basa Jawa. Kucing iku kucing, pitik iku ayam, bebek iku bebek, wedhus iku kambing, sapi iku sapi, lan iwak iku ikan. Saben kewan duwe swara sing beda-beda, kayata pitik jago kluruk lan kucing meong.\n\n" +
        "Nalika mlebu omah utawa lewat ing ngarepe wong tuwa, biasakake ngucap 'Kula nuwun' utawa 'Nyuwun sewu' kanthi mbungkuk alus minangka tandha tata krama arek Jawa Timur.\n\n" +
        "Coba tirukna swara kewan lan ucapake jenenge nganggo basa Jawa bareng adhik utawa Ibu!",
      "Halo bocah Jawa Timur! Pitik iku ayam, wedhus iku kambing, lan iwak iku ikan. Aja lali ngucap nyuwun sewu yen lewat ing ngarepe wong tuwa ya!",
      listOf("Jeneng kewan: pitik, bebek, wedhus, sapi, iwak", "Tata krama: ngucapake kula nuwun lan nyuwun sewu", "Nyimak crita kewan (fabel) kanthi seneng"),
      "Mulok Basa Jawa Kelas I SD Disdik Jawa Timur Semester 2",
    )
    add(
      1, SemesterType.GENAP, 2, SubjectCatalog.MATEMATIKA,
      "Mengenal Bangun Datar, Pola Benda, & Mengukur Panjang Sederhana",
      "Matematika semester genap kelas 1 sangat menyenangkan! Kita mengenal bangun datar di sekitar rumah: Segitiga memiliki 3 sisi dan 3 sudut (seperti penggaris segitiga), Segi empat memiliki 4 sisi (seperti pintu dan ubin lantai), dan Lingkaran memiliki 1 sisi lengkung (seperti jam dinding).\n\n" +
        "Kita juga belajar mengukur panjang memakai satuan tidak baku seperti jengkal tangan atau batang pensil, serta mengurutkan waktu kegiatan dari pagi, siang, sore, hingga malam.\n\n" +
        "Coba ukur panjang meja belajarmu memakai jengkal tanganmu sekarang!",
      "Yuk kenali bangun datar di sekitarmu! Jam dinding berbentuk lingkaran, buku berbentuk segi empat, dan potongan kue ada yang berbentuk segitiga!",
      listOf("Segitiga punya 3 sisi, segi empat punya 4 sisi, lingkaran bulat", "Mengukur panjang dengan jengkal atau depa", "Mengurutkan kegiatan pagi, siang, sore, dan malam"),
      "Matematika Kelas I Kurikulum Merdeka Semester 2",
    )
    add(
      1, SemesterType.GENAP, 2, SubjectCatalog.PJOK,
      "Gerak Non-Lokomotor, Keseimbangan, dan Permainan Bola",
      "Di semester 2 kelas 1, kita melatih kelenturan tubuh melalui gerak non-lokomotor (gerak di tempat tanpa berpindah posisi), seperti membungkuk menyentuh ujung kaki, memutar lengan ke depan dan belakang, serta berdiri satu kaki meniru burung bangau untuk melatih keseimbangan.\n\n" +
        "Kita juga berlatih gerak manipulatif sederhana menggunakan bola plastik: melempar bola melambung, menangkap bola dengan dua tangan, dan menggiring bola pelan.\n\n" +
        "Ingat untuk bermain secara sportif, jujur, dan bergantian dengan teman!",
      "Ayo latih keseimbangan dengan berdiri satu kaki seperti burung bangau selama 10 hitungan! Ingat selalu jujur dan sportif saat bermain bola!",
      listOf("Gerak di tempat: membungkuk, mengayun lengan, memutar pinggang", "Melatih keseimbangan dengan berdiri satu kaki", "Melempar dan menangkap bola dengan aman dan sportif"),
      "PJOK Kelas I Kurikulum Merdeka Semester 2",
    )
    add(
      1, SemesterType.GENAP, 2, SubjectCatalog.SENI_RUPA,
      "Warna Primer, Kolase Kertas, dan Tekstur Benda Alam",
      "Mari berkarya warna-warni! Tiga warna pokok yang disebut Warna Primer adalah Merah, Kuning, dan Biru. Warna-warna ini membuat gambar terlihat cerah dan hidup.\n\n" +
        "Selain mewarnai dengan krayon atau pensil warna, kita juga membuat karya kolase sederhana: menyobek kertas warna atau menempel daun kering pada pola gambar buah atau kupu-kupu menggunakan lem kertas.\n\n" +
        "Kita pun bisa meraba tekstur benda: permukaan kaca terasa halus, sedangkan kulit batang pohon atau batu bata terasa kasar!",
      "Warna primer ada tiga: Merah, Kuning, dan Biru! Ayo coba buat kolase kupu-kupu cantik dengan potongan kertas warna di rumah!",
      listOf("Tiga warna primer: Merah, Kuning, dan Biru", "Kolase dibuat dengan menempel sobekan kertas atau daun kering", "Membedakan tekstur permukaan halus dan kasar"),
      "Seni Rupa Kelas I Kurikulum Merdeka Semester 2",
    )
    add(
      1, SemesterType.GENAP, 2, SubjectCatalog.AGAMA,
      "Berkata Jujur, Saling Menolong, dan Menjaga Lingkungan Ciptaan Tuhan",
      "Tuhan menciptakan alam semesta yang indah: tumbuhan hijau, hewan peliharaan, air jernih, dan udara segar untuk kita semua. Sebagai rasa syukur, kita menjaga ciptaan Tuhan dengan menyiram tanaman di halaman dan tidak menyakiti hewan.\n\n" +
        "Di rumah, anak yang berbudi pekerti luhur selalu berkata jujur (tidak berbohong) dan ringan tangan membantu adik, kakak, serta orang tua sesuai kemampuan.\n\n" +
        "Bila berbuat salah, jangan ragu meminta maaf dengan tulus dan berusaha memperbaikinya!",
      "Mari rawat tanaman dan sayangi hewan sebagai wujud syukur kepada Tuhan. Selalu berkata jujur dan saling menolong di rumah ya!",
      listOf("Menyayangi tanaman dan hewan sebagai ciptaan Tuhan", "Berkata jujur dalam ucapan dan perbuatan", "Ringan tangan membantu keluarga dan memaafkan teman"),
      "Pendidikan Agama & Budi Pekerti Kelas I Semester 2",
    )
    add(
      1, SemesterType.GENAP, 2, SubjectCatalog.PANCASILA,
      "Hidup Rukun dalam Keberagaman dan Gotong Royong di Rumah",
      "Setiap anggota keluarga memiliki kegemaran yang berbeda—ada yang suka menggambar, ada yang suka bermain bola atau membaca buku. Walaupun berbeda kesukaan, kita tetap hidup rukun dan saling menghargai.\n\n" +
        "Semangat gotong royong bisa dimulai dari rumah: membersihkan ruang tamu bersama pada hari Minggu, membereskan tempat tidur sendiri, dan bergantian membuang sampah pada tempatnya.\n\n" +
        "Pekerjaan berat akan cepat selesai dan terasa ringan jika dikerjakan bersama dengan hati gembira!",
      "Berbeda kesukaan tidak membuat bertengkar! Dengan gotong royong membersihkan rumah bersama keluarga, pekerjaan cepat selesai dan suasana makin ceria!",
      listOf("Menghargai perbedaan kegemaran di dalam keluarga", "Gotong royong membuat pekerjaan berat menjadi ringan", "Membiasakan menjaga kebersihan lingkungan rumah"),
      "Pendidikan Pancasila Kelas I Kurikulum Merdeka Semester 2",
    )
    add(
      1, SemesterType.GENAP, 2, SubjectCatalog.IPAS,
      "Siang dan Malam, Cuaca, serta Kebutuhan Makhluk Hidup",
      "Ayo amati langit pagi dan malam! Pada siang hari matahari bersinar terang dan terasa hangat, kita memanfaatkannya untuk bersekolah, bermain, dan menjemur pakaian. Pada malam hari langit gelap, tampak bulan dan bintang-bintang yang indah, waktunya beristirahat.\n\n" +
        "Cuaca juga berubah-ubah: ada cuaca cerah, berawan, mendung, dan hujan. Saat hujan turun jangan lupa memakai payung atau jas hujan agar tidak masuk angin.\n\n" +
        "Semua makhluk hidup seperti manusia, hewan, dan tumbuhan membutuhkan air dan makanan untuk tumbuh sehat!",
      "Siang hari ada matahari yang hangat, malam hari ada bulan dan bintang! Ingat selalu bawa payung saat cuaca mendung dan hujan!",
      listOf("Perbedaan kenampakan langit siang dan malam hari", "Jenis cuaca: cerah, berawan, mendung, dan hujan", "Makhluk hidup butuh air, udara, dan makanan"),
      "Pengenalan IPAS Kelas I Kurikulum Merdeka Semester 2",
    )

    // ==================== KELAS 2 — SEMESTER GANJIL (9 MAPEL) ====================
    add(
      2, SemesterType.GANJIL, 1, SubjectCatalog.BAHASA_INDONESIA,
      "Huruf Kapital, Tanda Tanya, Kalimat Perintah, dan Perasaan",
      "Naik ke kelas 2, tulisan kita makin rapi! Ingat aturan penting penggunaan huruf kapital (huruf besar): dipakai pada huruf pertama awal kalimat, nama orang (seperti Kiki, Nando), nama hari (Senin, Minggu), dan nama bulan (Januari, Agustus).\n\n" +
        "Tanda baca di akhir kalimat juga berbeda sesuai jenisnya: kalimat berita diakhiri titik (.), kalimat tanya yang memakai kata apa/siapa/di mana diakhiri tanda tanya (?), dan kalimat perintah/ajakan diakhiri tanda seru (!).\n\n" +
        "Kita juga belajar mengenali perasaan tokoh dalam cerita seperti senang, sedih, terkejut, atau bangga!",
      "Halo murid kelas 2! Gunakan huruf kapital di awal kalimat dan nama orang ya! Akhiri kalimat tanya dengan tanda tanya dan kalimat perintah dengan tanda seru!",
      listOf("Huruf kapital untuk awal kalimat, nama orang, hari, dan bulan", "Kalimat tanya diakhiri (?) dan kalimat perintah diakhiri (!)", "Mengenali ekspresi dan perasaan diri serta tokoh cerita"),
      "Bahasa Indonesia Kelas II Kurikulum Merdeka Semester 1",
    )
    add(
      2, SemesterType.GANJIL, 1, SubjectCatalog.BAHASA_INGGRIS,
      "Classroom Objects, Prepositions, and Plural Nouns",
      "Good job naik ke kelas 2! Sekarang kita belajar benda-benda di meja belajar: Book (buku), Pencil (pensil), Eraser (penghapus), Ruler (penggaris), Bag (tas), Table (meja), Chair (kursi).\n\n" +
        "Untuk menyatakan jumlah lebih dari satu (jamak/plural), tambahkan huruf -s di belakang kata benda, misalnya: one book, two books, three pencils. Kita juga belajar letak benda: 'in' (di dalam), 'on' (di atas), dan 'under' (di bawah). Contoh: 'The pencil is on the table.'\n\n" +
        "Yuk tanya jawab di rumah: 'Where is your book?' 'It is in my bag!'",
      "Hello! Let us check our desk: book, pencil, eraser, ruler! If there are two or more, add s: two books, three pencils!",
      listOf("Kosakata alat tulis: Book, Pencil, Eraser, Ruler, Bag", "Penambahan -s untuk benda berjumlah lebih dari satu", "Kata letak: in (dalam), on (atas), under (bawah)"),
      "My Next Words Grade 2 Kurikulum Merdeka Semester 1",
    )
    add(
      2, SemesterType.GANJIL, 1, SubjectCatalog.BAHASA_JAWA,
      "Basa Ngoko lan Krama Padinan (Mangan, Turu, Omah)",
      "Sugeng sinau kelas 2! Ing basa Jawa ana basa ngoko kanggo kanca sebaya lan basa krama kanggo wong tuwa. Ayo apalke tembung padinan penting iki:\n\n" +
        "• Mangan (ngoko) -> Dhahar (krama), tegese makan.\n" +
        "• Ngombe (ngoko) -> Ngunjuk (krama), tegese minum.\n" +
        "• Turu (ngoko) -> Sare (krama), tegese tidur.\n" +
        "• Omah (ngoko) -> Griya / Dalem (krama), tegese rumah.\n" +
        "• Lunga (ngoko) -> Tindak (krama), tegese pergi.\n\n" +
        "Contoh ukara alus marang Ibu: 'Ibu sampun dhahar?' supaya dadi bocah sing andhap asor!",
      "Ayo latihan basa krama alus bareng Kiki! Mangan dadi dhahar, ngombe dadi ngunjuk, turu dadi sare, lan omah dadi griya!",
      listOf("Dhahar = makan, ngunjuk = minum, sare = tidur", "Griya/dalem = rumah, tindak = pergi", "Menggunakan basa krama kepada orang tua"),
      "Mulok Basa Jawa Kelas II SD Disdik Jawa Timur Semester 1",
    )
    add(
      2, SemesterType.GANJIL, 1, SubjectCatalog.MATEMATIKA,
      "Bilangan Ratusan, Nilai Tempat, dan Penjumlahan Bersusun",
      "Selamat datang di angka ratusan (100–999)! Pada bilangan tiga angka seperti 345, setiap angka memiliki nilai tempat berbeda: angka 3 menempati ratusan (bernilai 300), angka 4 menempati puluhan (40), dan angka 5 menempati satuan (5).\n\n" +
        "Saat mengerjakan penjumlahan dan pengurangan bersusun pendek, luruskan angka satuan dengan satuan, puluhan dengan puluhan, dan ratusan dengan ratusan. Hitung selalu mulai dari kolom paling kanan (satuan)! Jika hasil satuan 10 atau lebih, simpan angka puluhannya ke atas kolom puluhan.\n\n" +
        "Contoh: 125 + 147 = 272 (karena 5 + 7 = 12, tulis 2 simpan 1 di puluhan).",
      "Ingat aturan emas hitung bersusun kelas 2! Selalu mulai menjumlah atau mengurang dari kolom satuan yang paling kanan, lalu puluhan, baru ratusan!",
      listOf("Nilai tempat bilangan 3 angka: ratusan, puluhan, satuan", "Penjumlahan dan pengurangan bersusun dimulai dari satuan", "Teknik menyimpan dan meminjam pada hitung bersusun"),
      "Matematika Kelas II Kurikulum Merdeka Semester 1",
    )
    add(
      2, SemesterType.GANJIL, 1, SubjectCatalog.PJOK,
      "Variasi Gerak Berlari, Melompat, dan Senam Irama Sederhana",
      "Di kelas 2 semester 1, kita menggabungkan gerak lokomotor menjadi permainan seru seperti lari zig-zag melewati rintangan botol air, melompat ke depan dengan tolakan dua kaki, dan melangkah mengikuti irama tepuk tangan.\n\n" +
        "Saat melakukan senam irama, gerakan kaki dan ayunan lengan harus serasi mengikuti ketukan hitungan 1 sampai 8. Olahraga teratur membuat jantung sehat, napas kuat, dan badan tidak mudah lelah saat belajar!\n\n" +
        "Selalu pakai sepatu dan pakaian olahraga yang nyaman serta lakukan pendinginan seusai berolahraga.",
      "Satu dua tiga empat! Gerak berirama mengikuti ketukan tepuk tangan melatih kekompakan dan kelenturan tubuhmu. Ayo bergerak gembira bersama Nando!",
      listOf("Variasi gerak: lari cepat, lari zig-zag, dan lompat jauh", "Senam irama memadukan langkah dan ayunan sesuai ketukan", "Menjaga keselamatan dan pendinginan setelah olahraga"),
      "PJOK Kelas II Kurikulum Merdeka Semester 1",
    )
    add(
      2, SemesterType.GANJIL, 1, SubjectCatalog.SENI_RUPA,
      "Warna Primer, Warna Sekunder, dan Gambar Imajinatif",
      "Yuk bereksperimen mencampur warna seperti pelukis! Sudah tahu kan Warna Primer itu Merah, Kuning, dan Biru? Nah, jika dua warna primer dicampur, terciptalah Warna Sekunder!\n\n" +
        "• Merah + Kuning = Oranye (Jingga)\n" +
        "• Kuning + Biru = Hijau\n" +
        "• Merah + Biru = Ungu\n\n" +
        "Dengan warna-warna cerah ini, kita dapat membuat gambar imajinatif bertema pemandangan desa, taman bunga, atau petualangan luar angkasa memakai cat air atau krayon dengan teknik gradasi (perpaduan tua ke muda).",
      "Ayo tebak warna sekunder! Merah ditambah kuning jadi oranye, kuning ditambah biru jadi hijau, dan merah ditambah biru jadi ungu!",
      listOf("Mencampur warna primer menghasilkan warna sekunder", "Merah+Kuning=Oranye, Kuning+Biru=Hijau, Merah+Biru=Ungu", "Menggambar imajinatif dengan gradasi warna cerah"),
      "Seni Rupa Kelas II Kurikulum Merdeka Semester 1",
    )
    add(
      2, SemesterType.GANJIL, 1, SubjectCatalog.AGAMA,
      "Akhlak Terpuji: Disiplin, Saling Berbagi, dan Hormat kepada Guru",
      "Pendidikan Agama dan Budi Pekerti kelas 2 mengajarkan sifat terpuji yang membuat hati tenang dan disayang sesama: disiplin waktu, gemar berbagi, serta hormat kepada orang tua dan guru.\n\n" +
        "Disiplin berarti menepati waktu tanpa perlu disuruh terus-menerus—bangun pagi tepat waktu, belajar sesuai jadwal 30 menit di rumah, dan tidur tepat waktu. Berbagi artinya rela menyisihkan sebagian makanan atau meminjamkan pensil kepada teman yang lupa membawa.\n\n" +
        "Saat berbicara dengan orang tua maupun guru, tundukkan suara dan dengarkan nasihatnya dengan penuh perhatian.",
      "Anak berakhlak terpuji selalu disiplin belajar setiap hari, senang berbagi dengan teman, dan menghormati orang tua serta guru!",
      listOf("Disiplin menjalankan jadwal ibadah dan belajar di rumah", "Saling berbagi kepada teman dan saudara yang membutuhkan", "Menghormati orang tua dan guru sebagai teladan"),
      "Pendidikan Agama & Budi Pekerti Kelas II Semester 1",
    )
    add(
      2, SemesterType.GANJIL, 1, SubjectCatalog.PANCASILA,
      "Penerapan Sila 1–5 Pancasila dan Simbolnya dalam Keseharian",
      "Mari hubungkan setiap sila Pancasila dengan perbuatan baik di rumah! Sila ke-1 (Bintang) tercermin saat kita rajin beribadah dan berdoa sebelum makan. Sila ke-2 (Rantai) tampak saat kita menolong adik yang terjatuh.\n\n" +
        "Sila ke-3 (Pohon Beringin) terwujud saat kita mencintai produk buatan Indonesia dan hidup rukun dengan tetangga. Sila ke-4 (Kepala Banteng) tampak saat keluarga berdiskusi memilih menu makan atau tempat wisata bersama. Sila ke-5 (Padi dan Kapas) terlihat saat kita rajin menabung dan bersikap adil.\n\n" +
        "Setiap tindakan baikmu di rumah berarti kamu sudah mengamalkan Pancasila!",
      "Sila 1 Bintang rajin berdoa, Sila 2 Rantai saling menolong, Sila 3 Beringin hidup rukun, Sila 4 Banteng bermusyawarah, dan Sila 5 Padi Kapas bersikap adil!",
      listOf("Menghubungkan 5 simbol Pancasila dengan contoh nyata", "Musyawarah memilih keputusan keluarga tanpa memaksakan kehendak", "Rajin menabung dan bersikap adil sesuai Sila ke-5"),
      "Pendidikan Pancasila Kelas II Kurikulum Merdeka Semester 1",
    )
    add(
      2, SemesterType.GANJIL, 1, SubjectCatalog.IPAS,
      "Wujud Benda (Padat, Cair, Gas) dan Ciri Makhluk Hidup",
      "Di sekitar rumah terdapat benda dengan tiga wujud berbeda! Benda Padat memiliki bentuk dan ukuran tetap meski dipindah tempat, seperti pensil, batu, dan meja. Benda Cair bentuknya berubah mengikuti wadahnya namun volumenya tetap, seperti air minum, susu, dan minyak goreng.\n\n" +
        "Benda Gas mengisi seluruh ruang wadahnya dan sering tidak terlihat, seperti udara di dalam balon dan ban sepeda.\n\n" +
        "Kita juga mengenali ciri makhluk hidup: bernapas, membutuhkan makanan, bergerak, tumbuh besar dari kecil, serta berkembang biak untuk melestarikan jenisnya.",
      "Batu itu benda padat bentuknya tetap, air itu benda cair mengikuti bentuk gelas, dan udara di dalam balon adalah benda gas!",
      listOf("Benda padat bentuknya tetap, cair mengikuti wadah, gas mengisi ruang", "Ciri makhluk hidup: bernapas, makan, bergerak, tumbuh, berkembang biak", "Mengamati perubahan posisi benda di rumah"),
      "Pengenalan IPAS Kelas II Kurikulum Merdeka Semester 1",
    )

    // ==================== KELAS 2 — SEMESTER GENAP (9 MAPEL) ====================
    add(
      2, SemesterType.GENAP, 2, SubjectCatalog.BAHASA_INDONESIA,
      "Kata Berimbuhan, Antonim-Sinonim Dasar, dan Membuat Denah",
      "Di semester 2 kelas 2, kita belajar kata dasar yang diberi imbuhan, misalnya awalan me- atau ber-. Kata 'sapu' jika diberi imbuhan me- menjadi 'menyapu', dan 'main' ditambah ber- menjadi 'bermain'.\n\n" +
        "Kita juga mengenal Antonim (lawan kata) seperti rajin >< malas, tinggi >< rendah, besar >< kecil; serta Sinonim (persamaan kata) seperti gembira = senang, pintar = pandai.\n\n" +
        "Serunya lagi, kita belajar membaca denah sederhana untuk menunjukkan arah rumah menggunakan kata petunjuk sebelah kanan, sebelah kiri, dan di depan!",
      "Yuk main tebak lawan kata bersama Kiki! Lawan kata rajin adalah malas, lawan kata gelap adalah terang, sedangkan persamaan kata gembira adalah senang!",
      listOf("Mengubah kata dasar dengan imbuhan sederhana (me-, ber-)", "Antonim adalah lawan kata; Sinonim adalah persamaan kata", "Membaca denah sederhana memakai arah kanan-kiri"),
      "Bahasa Indonesia Kelas II Kurikulum Merdeka Semester 2",
    )
    add(
      2, SemesterType.GENAP, 2, SubjectCatalog.BAHASA_INGGRIS,
      "Animals, Food & Drinks, and Simple Sentences (I Like...)",
      "Let us explore animals and favorite foods! Nama hewan peliharaan & liar dalam Bahasa Inggris: Cat (kucing), Dog (anjing), Bird (burung), Fish (ikan), Rabbit (kelinci), Lion (singa), Elephant (gajah).\n\n" +
        "Makanan dan minuman sehat: Rice (nasi), Bread (roti), Egg (telur), Milk (susu), Water (air), Juice (jus). Gunakan kalimat 'I like milk' (Saya suka susu) dan 'I do not like spicy food' (Saya tidak suka makanan pedas).\n\n" +
        "Coba ucapkan makanan favoritmu hari ini dalam Bahasa Inggris!",
      "Cat is kucing, fish is ikan, milk is susu, and rice is nasi! Say it out loud: I like healthy food and milk!",
      listOf("Nama hewan: Cat, Bird, Fish, Rabbit, Elephant", "Makanan & minuman: Rice, Bread, Egg, Milk, Water", "Mengungkapkan kesukaan dengan 'I like ...'"),
      "My Next Words Grade 2 Kurikulum Merdeka Semester 2",
    )
    add(
      2, SemesterType.GENAP, 2, SubjectCatalog.BAHASA_JAWA,
      "Dongeng Kewan (Fabel) lan Panggonan ing Sakiwa Tengen",
      "Bocah kelas 2 seneng ngrungokake dongeng kewan utawa fabel, kayata crita Kancil lan Baya utawa Semut lan Belalang. Saka dongeng iku kita bisa njupuk pitutur luhur: kudu sregep nyambut gawe, ora oleh sombong, lan kudu setya marang kanca.\n\n" +
        "Ayo uga ngapalke jenenge panggonan ing basa Jawa: pasar (pasar), sekolah (sekolahan), sawah (persawahan), latar (halaman omah), lan pawon (dapur).\n\n" +
        "Yen sore, critakna maneh dongeng Kancil nganggo basamu dhewe marang Bapak utawa Ibu!",
      "Crita Kancil lan Semut ngajarake supaya kita dadi bocah sregep lan pinter mikir! Ing basa Jawa, dapur diarani pawon lan halaman diarani latar!",
      listOf("Pitutur luhur dongeng fabel: jujur, sregep, lan ora sombong", "Kosakata panggonan: latar = halaman, pawon = dapur", "Menceritakan ulang isi dongeng secara runtut"),
      "Mulok Basa Jawa Kelas II SD Disdik Jawa Timur Semester 2",
    )
    add(
      2, SemesterType.GENAP, 2, SubjectCatalog.MATEMATIKA,
      "Perkalian Dasar, Pembagian Adil, Waktu Jam, dan Uang Rupiah",
      "Semester genap kelas 2 punya tiga materi penting yang sangat berguna! Pertama, Perkalian sebagai penjumlahan berulang: 3 x 4 artinya 4 + 4 + 4 = 12, dan Pembagian sebagai membagi sama rata: 12 : 3 = 4.\n\n" +
        "Kedua, membaca Jam analog: jarum pendek menunjuk angka jam dan jarum panjang menunjuk menit (jika di angka 12 artinya tepat, jika di angka 6 artinya lewat 30 menit/setengah).\n\n" +
        "Ketiga, mengenal nilai uang logam dan kertas Rupiah (Rp1.000, Rp2.000, Rp5.000, Rp10.000) serta menghitung uang kembalian saat berbelanja.",
      "Perkalian adalah penjumlahan berulang: 3 kali 4 sama dengan 4 tambah 4 tambah 4 hasilnya 12! Ingat juga jarum pendek jam menunjuk angka jamnya!",
      listOf("Perkalian sebagai penjumlahan berulang dan pembagian sama rata", "Membaca waktu pada jam analog (jarum pendek & panjang)", "Mengenal pecahan uang Rupiah dan kesetaraan nilainya"),
      "Matematika Kelas II Kurikulum Merdeka Semester 2",
    )
    add(
      2, SemesterType.GENAP, 2, SubjectCatalog.PJOK,
      "Gerak Manipulatif Bola, Permainan Tradisional, & Kebersihan Kamar",
      "Permainan tradisional Indonesia sangat seru dan menyehatkan! Bermain lompat tali, engklek, dan gobak sodor melatih kelincahan kaki, ketepatan lompatan, serta kerja sama tim.\n\n" +
        "Dalam gerak manipulatif, kita melatih menendang bola dengan kaki bagian dalam dan memukul bola kasti ke arah sasaran secara terarah.\n\n" +
        "Kebersihan lingkungan rumah seperti menyapu halaman dan membuka jendela kamar di pagi hari agar cahaya matahari masuk juga merupakan bagian penting menjaga kesehatan jasmani!",
      "Bermain engklek dan lompat tali bersama teman sangat seru dan menyehatkan otot kaki! Jangan lupa rapikan mainan dan buka jendela kamar tiap pagi!",
      listOf("Permainan tradisional engklek dan lompat tali melatih kelincahan", "Menendang bola terarah dengan kaki bagian dalam", "Menjaga kebersihan kamar tidur dan sirkulasi udara"),
      "PJOK Kelas II Kurikulum Merdeka Semester 2",
    )
    add(
      2, SemesterType.GENAP, 2, SubjectCatalog.SENI_RUPA,
      "Membentuk Tanah Liat/Plastisin dan Karya Lipat (Origami)",
      "Selain menggambar di kertas datar (2 dimensi), di semester 2 kita membuat karya 3 dimensi yang bisa disentuh dari segala arah! Kita bisa membentuk buah-buahan, burung, atau mangkuk kecil dari plastisin maupun tanah liat dengan teknik memijit dan memilin.\n\n" +
        "Kita juga berlatih seni melipat kertas atau Origami menjadi bentuk perahu, pesawat terbang, dan kepala kucing yang lucu.\n\n" +
        "Latihan melipat dan membentuk plastisin melatih ketelitian jari tangan sekaligus kesabaran!",
      "Yuk berkarya 3 dimensi! Bentuklah buah apel atau kupu-kupu dari plastisin warna-warni, lalu coba lipat kertas origami menjadi perahu layar!",
      listOf("Karya 3 dimensi bisa dilihat dari depan, samping, dan belakang", "Membentuk plastisin dengan teknik memijit dan memilin", "Melipat kertas origami membentuk benda lucu"),
      "Seni Rupa Kelas II Kurikulum Merdeka Semester 2",
    )
    add(
      2, SemesterType.GENAP, 2, SubjectCatalog.AGAMA,
      "Kasih Sayang Sesama, Mengatasi Rasa Marah, dan Gemar Membantu",
      "Dalam bergaul dengan kakak, adik, maupun teman sekolah, kadang ada hal kecil yang membuat kita kesal atau marah. Ajaran budi pekerti membimbing kita untuk menahan amarah dengan menarik napas pelan, berbicara baik-baik, dan tidak membalas kejahatan dengan kejahatan.\n\n" +
        "Anak yang penyayang senang menjenguk teman yang sakit, berbagi bekal, serta menjaga lisan agar tidak mengucapkan kata kasar atau mengejek teman.\n\n" +
        "Hati yang bersih dan pemaaf akan membuat kita memiliki banyak sahabat baik!",
      "Jika kesal, tarik napas dalam dan sampaikan dengan tenang ya! Anak pemaaf yang gemar menolong selalu disayang Tuhan, keluarga, dan teman!",
      listOf("Mengendalikan amarah dengan sabar dan tutur kata baik", "Menjaga lisan dari perkataan kasar atau mengejek", "Saling memaafkan dan menghibur teman yang sedih"),
      "Pendidikan Agama & Budi Pekerti Kelas II Semester 2",
    )
    add(
      2, SemesterType.GENAP, 2, SubjectCatalog.PANCASILA,
      "Mengenal Keberagaman Suku, Agama, dan Aturan di Lingkungan Sekitar",
      "Indonesia terdiri dari berbagai suku bangsa, seperti Suku Jawa dan Madura di Jawa Timur, Suku Sunda di Jawa Barat, Suku Batak, dan Suku Bali, serta memiliki 6 agama resmi yang diakui negara.\n\n" +
        "Kita wajib menghormati teman yang berbeda agama saat mereka beribadah maupun merayakan hari besar keagamaan. Di lingkungan masyarakat sekitar rumah, aturan seperti antre dengan tertib, membuang sampah ke tempat sampah, dan menyapa tetangga dengan ramah harus selalu dipatuhi.\n\n" +
        "Kerukunan menjaga Indonesia tetap damai dan bersatu!",
      "Meski berbeda suku, bahasa daerah, dan agama, kita tetap sahabat dan saudara sebangsa Indonesia! Biasakan antre tertib dan ramah kepada tetangga ya!",
      listOf("Menghormati perbedaan agama dan suku di Indonesia", "Membiasakan budaya antre dan sopan santun di tempat umum", "Menjaga kerukunan dengan tetangga sekitar rumah"),
      "Pendidikan Pancasila Kelas II Kurikulum Merdeka Semester 2",
    )
    add(
      2, SemesterType.GENAP, 2, SubjectCatalog.IPAS,
      "Pertumbuhan Tumbuhan, Hewan Peliharaan, dan Menghemat Energi",
      "Biji kacang hijau yang ditanam di kapas basah akan tumbuh menjadi kecambah, berakar, berbatang, lalu berdaun! Itu membuktikan tumbuhan mengalami pertumbuhan jika mendapat air dan sinar matahari cukup.\n\n" +
        "Kita juga perlu merawat hewan peliharaan dengan memberi makan minum teratur dan membersihkan kandangnya. Selain itu, mari jadi pahlawan hemat energi di rumah: matikan lampu di siang hari, matikan televisi jika tidak ditonton, dan tutup keran air rapat-rapat seusai mencuci tangan!\n\n" +
        "Menghemat air dan listrik membantu menjaga kelestarian Bumi!",
      "Jadilah pahlawan hemat energi di rumah! Matikan lampu saat siang hari, tutup keran air rapat setelah dipakai, dan rawat tanamanmu dengan penuh kasih!",
      listOf("Tumbuhan butuh air dan matahari untuk tumbuh dari biji", "Merawat hewan peliharaan dengan memberi makan dan menjaga kandang", "Menghemat listrik dan air bersih di rumah setiap hari"),
      "Pengenalan IPAS Kelas II Kurikulum Merdeka Semester 2",
    )

    return list
  }
}
