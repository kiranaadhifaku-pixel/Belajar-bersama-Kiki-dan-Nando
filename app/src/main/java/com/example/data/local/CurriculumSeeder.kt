package com.example.data.local

import com.example.security.CryptoManager
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object CurriculumSeeder {

  fun buildInitialUsers(): List<UserEntity> {
    fun makeUser(
      username: String,
      displayName: String,
      role: UserRole,
      pass: String,
      question: String,
      answer: String,
      grade: Int,
      linkedStudentId: Long?,
    ): UserEntity {
      val passSalt = CryptoManager.generateSalt()
      val recSalt = CryptoManager.generateSalt()
      return UserEntity(
        username = username,
        displayName = displayName,
        role = role.name,
        passwordHash = CryptoManager.hashPassword(pass, passSalt),
        passwordSalt = passSalt,
        recoveryQuestion = question,
        recoveryAnswerHash = CryptoManager.hashPassword(answer.lowercase().trim(), recSalt),
        recoverySalt = recSalt,
        gradeLevel = grade,
        linkedStudentId = linkedStudentId,
      )
    }

    return listOf(
      makeUser(
        username = "siswa1",
        displayName = "Bima Pratama (Kelas 4)",
        role = UserRole.SISWA,
        pass = "kiki123",
        question = "Apa nama hewan peliharaan kesayanganmu?",
        answer = "kiki",
        grade = 4,
        linkedStudentId = 1L,
      ),
      makeUser(
        username = "guru1",
        displayName = "Ibu Ratna Sari, S.Pd",
        role = UserRole.GURU,
        pass = "guru123",
        question = "Nama kota asal sekolah?",
        answer = "surabaya",
        grade = 4,
        linkedStudentId = null,
      ),
      makeUser(
        username = "ortu1",
        displayName = "Bapak Hendra (Wali Bima)",
        role = UserRole.ORANG_TUA,
        pass = "ortu123",
        question = "Bulan lahir ananda Bima?",
        answer = "agustus",
        grade = 4,
        linkedStudentId = 1L,
      ),
    )
  }

  fun buildInitialStudents(): List<StudentEntity> {
    fun s(
      id: Long,
      nisn: String,
      name: String,
      grade: Int,
      cls: String,
      gender: String,
      parent: String,
      phone: String,
      notes: String,
      points: Int,
      streak: Int,
    ) = StudentEntity(
      id = id,
      nisnEncrypted = CryptoManager.encrypt(nisn),
      fullName = name,
      gradeLevel = grade,
      className = cls,
      gender = gender,
      parentNameEncrypted = CryptoManager.encrypt(parent),
      parentContactEncrypted = CryptoManager.encrypt(phone),
      notesEncrypted = CryptoManager.encrypt(notes),
      totalPoints = points,
      currentStreak = streak,
      isSynced = true,
    )

    return listOf(
      s(1, "0148291001", "Bima Pratama", 4, "4A", "L", "Hendra Wijaya", "08123456001", "Aktif bertanya saat pelajaran IPAS", 340, 5),
      s(2, "0148291002", "Aisyah Putri Lestari", 4, "4A", "P", "Siti Aminah", "08123456002", "Suka membaca cerita rakyat Jawa Timur", 410, 7),
      s(3, "0168291003", "Raka Adriansyah", 1, "1A", "L", "Dedi Kusuma", "08123456003", "Cepat mengenal huruf vokal & angka", 180, 3),
      s(4, "0158291004", "Nadia Kusuma", 2, "2B", "P", "Rina Kartika", "08123456004", "Rajin mengerjakan kuis perkalian", 250, 4),
      s(5, "0158291005", "Bagas Saputra", 3, "3A", "L", "Agus Santoso", "08123456005", "Semangat belajar unggah-ungguh Bahasa Jawa", 290, 4),
      s(6, "0138291006", "Zahra Maharani", 5, "5A", "P", "Dewi Anggraini", "08123456006", "Prestasi baik pada pecahan & ekosistem", 460, 8),
      s(7, "0128291007", "Dimas Prasetyo", 6, "6A", "L", "Bambang Eko", "08123456007", "Persiapan asesmen akhir SD", 520, 9),
    )
  }

  fun buildInitialMaterials(): List<LearningMaterialEntity> {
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
          estimatedMinutes = 8 + (chap % 5) * 2,
          pointsReward = 50 + grade * 5,
          isCompleted = grade == 4 && sem == SemesterType.GANJIL && chap == 1,
        )
      )
    }

    // KELAS 1
    add(
      1, SemesterType.GANJIL, 1, "Bahasa Indonesia",
      "Bunyi dan Huruf Bersama Kiki",
      "Ayo mengenal huruf vokal a, i, u, e, o dan suku kata sederhana seperti ba-bi-bu-be-bo bersama Kiki si burung hantu pintar!",
      "Halo adik-adik kelas 1! Aku Kiki. Hari ini kita belajar huruf vokal a, i, u, e, o. Coba ucapkan pelan-pelan bersama Kiki ya: A untuk Apel, I untuk Ikan, U untuk Ular, E untuk Ember, dan O untuk Obat!",
      listOf("Huruf vokal terdiri dari a, i, u, e, o", "Menggabungkan konsonan dan vokal membentuk suku kata", "Membaca nama benda di sekitar rumah dan kelas"),
      "Buku Siswa Bahasa Indonesia Kelas I Kurikulum Merdeka (Hal. 4–18)",
    )
    add(
      1, SemesterType.GANJIL, 2, "Matematika",
      "Mengenal Bilangan 1 sampai 20",
      "Nando mengajak kita menghitung kelereng, pensil, dan buah mangga Probolinggo dari angka 1 sampai 20 dengan cara yang seru.",
      "Hai teman-teman! Aku Nando. Yuk kita hitung buah mangga di keranjang: satu, dua, tiga, empat, lima! Menghitung benda satu per satu membuat kita jago berhitung.",
      listOf("Membilang benda konkret 1 sampai 20", "Membandingkan lebih banyak dan lebih sedikit", "Mengurutkan bilangan dari terkecil ke terbesar"),
      "Buku Matematika SD Kelas I Kurikulum Merdeka (Hal. 12–29)",
    )
    add(
      1, SemesterType.GENAP, 1, "Pendidikan Pancasila",
      "Aku Cinta Indonesia dan Gotong Royong",
      "Kita tinggal di Indonesia yang indah. Simbol Garuda Pancasila mengajarkan kita saling menolong dan bermain rukun di sekolah.",
      "Halo! Kiki dan Nando senang bermain bersama tanpa memilih-milih teman. Di kelas, kita saling meminjamkan pensil warna dan membersihkan meja bersama. Itulah gotong royong!",
      listOf("Mengenal 5 sila Pancasila dan lambangnya", "Hidup rukun dengan teman dan keluarga", "Membiasakan ucapan terima kasih, maaf, dan tolong"),
      "Buku Pendidikan Pancasila Kelas I Kemendikbudristek (Hal. 45–60)",
    )
    add(
      1, SemesterType.GENAP, 2, "Bahasa Jawa",
      "Tembang Dolanan lan Kesenengan",
      "Belajar lagu dolanan anak Jawa Timur seperti Cublak-Cublak Suweng dan mengenal anggota tubuh dalam bahasa Jawa ngoko.",
      "Sugeng enjang adik-adik! Nando suka menyanyi Cublak-Cublak Suweng bersama teman-teman di halaman sekolah. Ayo kenal bagian tubuh: mripat untuk melihat, kuping untuk mendengar!",
      listOf("Mengenal lagu dolanan anak Jawa Timur", "Menyebutkan anggota tubuh: sirah, mripat, tangan, sikil", "Bersikap sopan kepada orang tua dan guru"),
      "Muatan Lokal Bahasa Jawa SD Kelas I Dinas Pendidikan Jawa Timur",
    )

    // KELAS 2
    add(
      2, SemesterType.GANJIL, 1, "Matematika",
      "Penjumlahan dan Pengurangan Bersusun",
      "Belajar menjumlahkan dan mengurangkan bilangan hingga 100 dengan nilai tempat puluhan dan satuan.",
      "Halo kelas 2! Kiki punya 24 stiker bintang, lalu Nando memberi 15 stiker lagi. Yuk jumlahkan satuannya 4 tambah 5 sama dengan 9, puluhannya 2 tambah 1 sama dengan 3. Jadi semuanya 39 stiker!",
      listOf("Memahami nilai tempat ratusan, puluhan, dan satuan", "Menjumlahkan dua bilangan dengan cara bersusun", "Menyelesaikan soal cerita sehari-hari"),
      "Buku Matematika SD Kelas II Kurikulum Merdeka (Hal. 20–38)",
    )
    add(
      2, SemesterType.GANJIL, 2, "Bahasa Indonesia",
      "Menjaga Kesehatan dan Perasaan",
      "Membaca cerita pendek tentang menjaga kebersihan gigi, mencuci tangan, dan mengekspresikan perasaan dengan kalimat yang santun.",
      "Setelah bermain bola di lapangan, Nando selalu mencuci tangan dengan sabun agar kuman hilang. Badan sehat membuat belajar semakin semangat!",
      listOf("Penggunaan tanda titik dan huruf kapital", "Membedakan kalimat tanya dan kalimat ajakan", "Menjaga kebersihan diri di rumah dan sekolah"),
      "Buku Bahasa Indonesia Kelas II Kurikulum Merdeka (Hal. 8–25)",
    )
    add(
      2, SemesterType.GENAP, 1, "Matematika",
      "Mengenal Perkalian dan Pecahan Setengah",
      "Perkalian adalah penjumlahan berulang, dan pecahan setengah berarti membagi satu benda utuh menjadi dua bagian sama besar.",
      "Nando memotong kue lapis Surabaya menjadi dua bagian yang sama besar. Satu potong untuk Kiki dan satu potong untuk Nando. Setiap potong bernilai setengah atau satu per dua!",
      listOf("Konsep perkalian sebagai penjumlahan berulang", "Mengenal pecahan 1/2 dan 1/4 dari benda nyata", "Mengukur panjang benda dengan penggaris sentimeter"),
      "Buku Matematika SD Kelas II Kurikulum Merdeka Semester 2 (Hal. 74–95)",
    )
    add(
      2, SemesterType.GENAP, 2, "Seni & Budaya",
      "Mengenal Motif Batik Jawa Timur",
      "Mengenal pola garis lengkung, titik, dan warna cerah pada kain batik khas Jawa Timur seperti Batik Sidoarjo dan Madura.",
      "Wah, indahnya batik Jawa Timur! Ada motif daun, bunga, dan burung yang digambar berulang-ulang dengan warna cerah seperti merah, kuning, dan biru.",
      listOf("Mengenal unsur garis, bentuk, dan warna", "Menggambar pola dekoratif sederhana", "Menghargai karya seni daerah Jawa Timur"),
      "Panduan Seni Rupa Kelas II Kurikulum Merdeka (Hal. 34–50)",
    )

    // KELAS 3
    add(
      3, SemesterType.GANJIL, 1, "IPAS",
      "Makhluk Hidup dan Perubahan Wujud Benda",
      "Mengenal ciri-ciri makhluk hidup di sekitar kita serta bagaimana es batu mencair dan air mendidih menguap.",
      "Halo sahabat kelas 3! Tahukah kamu mengapa es teh yang dingin bisa mencair? Karena panas dari udara membuat benda padat berubah menjadi cair. Itulah perubahan wujud mencair!",
      listOf("Ciri makhluk hidup: bernapas, tumbuh, bergerak, berkembang biak", "Benda padat, cair, dan gas di lingkungan sekitar", "Peristiwa mencair, membeku, dan menguap"),
      "Buku IPAS SD Kelas III Kurikulum Merdeka (Hal. 10–34)",
    )
    add(
      3, SemesterType.GANJIL, 2, "Matematika",
      "Operasi Hitung dan Pengukuran Waktu",
      "Membaca jam dinding, menghitung lama waktu belajar, dan menyelesaikan perkalian serta pembagian bilangan cacah.",
      "Kiki mulai membaca pukul 07.30 dan selesai pukul 08.15. Berarti Kiki sudah belajar selama 45 menit! Ayo berlatih membaca jarum pendek dan jarum panjang jam.",
      listOf("Membaca jam dan menghitung durasi menit/jam", "Perkalian dan pembagian bilangan sampai 100", "Menentukan keliling bangun datar persegi dan persegi panjang"),
      "Buku Matematika SD Kelas III Kurikulum Merdeka (Hal. 42–68)",
    )
    add(
      3, SemesterType.GENAP, 1, "Pendidikan Pancasila",
      "Kekayaan Budaya dan Kerja Sama di Daerahku",
      "Mengenal ragam budaya Jawa Timur seperti Reog Ponorogo, Karapan Sapi Madura, dan pentingnya persatuan dalam keberagaman.",
      "Di Jawa Timur kita punya banyak budaya keren, ada Reog dari Ponorogo, tari Remo dari Jombang, dan rumah adat Joglo. Meski berbeda, kita semua bersatu sebagai anak Indonesia!",
      listOf("Mengenal suku, tarian, dan pakaian adat Jawa Timur", "Sikap menghargai perbedaan teman di sekolah", "Hak dan kewajiban siswa di lingkungan sekolah"),
      "Buku Pendidikan Pancasila Kelas III Kurikulum Merdeka (Hal. 62–84)",
    )
    add(
      3, SemesterType.GENAP, 2, "Bahasa Jawa",
      "Unggah-Ungguh Basa Krama Sederhana",
      "Belajar berbicara sopan kepada orang tua dan guru menggunakan basa krama seperti nyuwun pirsa, matur nuwun, dan nyuwun pangapunten.",
      "Saat bertemu Ibu Guru di pagi hari, Nando mengucapkan: Sugeng enjang Bu, kula badhe mlebet kelas. Berbicara halus membuat suasana sekolah terasa hangat dan penuh hormat.",
      listOf("Membedakan penggunaan basa ngoko dan basa krama", "Kosa kata sopan: matur nuwun, nyuwun tulung, nyuwun pangapunten", "Menceritakan kegiatan sehari-hari di rumah"),
      "Buku Basa Jawa Kelas III Dinas Pendidikan Jawa Timur",
    )

    // KELAS 4
    add(
      4, SemesterType.GANJIL, 1, "IPAS",
      "Tumbuhan Sumber Kehidupan dan Fotosintesis",
      "Mengenal bagian tumbuhan dari akar sampai daun serta proses ajaib fotosintesis yang menghasilkan oksigen untuk kita bernapas.",
      "Halo anak hebat kelas 4! Aku Kiki. Daun berwarna hijau karena mengandung klorofil. Dengan bantuan cahaya matahari, air, dan karbon dioksida, tumbuhan memasak makanannya sendiri lewat fotosintesis dan melepas oksigen segar!",
      listOf("Fungsi akar, batang, daun, bunga, dan buah", "Proses fotosintesis membutuhkan cahaya matahari, air, dan CO2", "Hasil fotosintesis adalah karbohidrat dan oksigen"),
      "Buku IPAS SD Kelas IV Kurikulum Merdeka (Bab 1, Hal. 2–24)",
    )
    add(
      4, SemesterType.GANJIL, 2, "Matematika",
      "Pecahan Senilai, Desimal, dan Persen",
      "Membandingkan pecahan, mencari pecahan senilai, serta mengubah pecahan biasa menjadi desimal dan persen.",
      "Nando membagi pizza menjadi 4 bagian dan memakan 2 bagian. Ternyata 2/4 sama besar dengan 1/2! Itulah pecahan senilai. Mudah sekali kalau kita mengalikan atau membagi pembilang dan penyebut dengan angka yang sama.",
      listOf("Pecahan senilai diperoleh dengan mengalikan/membagi pembilang & penyebut", "Mengurutkan pecahan berpenyebut berbeda", "Hubungan pecahan 1/2 = 0,5 = 50%"),
      "Buku Matematika SD Kelas IV Kurikulum Merdeka (Hal. 56–82)",
    )
    add(
      4, SemesterType.GENAP, 1, "IPAS",
      "Keragaman Budaya dan Kekayaan Alam Jawa Timur",
      "Menjelajahi kenampakan alam Gunung Bromo, Sungai Brantas, dan cara melestarikan sumber daya alam serta budaya lokal.",
      "Ayo bertualang bersama Nando ke Gunung Bromo dan Sungai Brantas di Jawa Timur! Alam yang indah ini memberi kita air bersih dan tanah subur, jadi jangan buang sampah sembarangan ya!",
      listOf("Bentang alam dataran tinggi, dataran rendah, dan pantai di Jatim", "Kearifan lokal menjaga kelestarian hutan dan sungai", "Kegiatan ekonomi masyarakat: pertanian, perikanan, pariwisata"),
      "Buku IPAS SD Kelas IV Kurikulum Merdeka & Profil Disdik Jatim (Hal. 120–148)",
    )
    add(
      4, SemesterType.GENAP, 2, "Bahasa Indonesia",
      "Menemukan Ide Pokok dan Menulis Teks Petunjuk",
      "Cara cepat menemukan kalimat utama di setiap paragraf serta menulis teks petunjuk hemat energi di rumah.",
      "Saat membaca cerita panjang, Kiki selalu mencari satu kalimat inti yang menjelaskan isi seluruh paragraf. Kalimat inti itu memuat ide pokok paragraf!",
      listOf("Ide pokok terletak pada kalimat utama di awal atau akhir paragraf", "Membedakan kalimat fakta dan opini sederhana", "Menyusun teks petunjuk hemat listrik dan air"),
      "Buku Bahasa Indonesia Kelas IV Kurikulum Merdeka (Hal. 102–126)",
    )

    // KELAS 5
    add(
      5, SemesterType.GANJIL, 1, "IPAS",
      "Cahaya, Bunyi, dan Rantai Makanan Ekosistem",
      "Memahami sifat cahaya merambat lurus dan memantul, perambatan bunyi, serta keseimbangan rantai makanan di sawah dan hutan.",
      "Di sawah Jawa Timur, padi dimakan tikus, tikus dimakan ular, dan ular dimakan burung elang. Jika satu hewan punah, seluruh ekosistem terganggu. Ayo jaga keseimbangan alam!",
      listOf("Sifat cahaya: merambat lurus, menembus benda bening, dapat dipantulkan", "Produsen, konsumen tingkat I–III, dan pengurai (dekomposer)", "Peran manusia menjaga keseimbangan jaring-jaring makanan"),
      "Buku IPAS SD Kelas V Kurikulum Merdeka (Hal. 1–46)",
    )
    add(
      5, SemesterType.GANJIL, 2, "Matematika",
      "KPK, FPB, dan Operasi Hitung Pecahan",
      "Menguasai Kelipatan Persekutuan Terkecil (KPK) dan Faktor Persekutuan Terbesar (FPB) untuk memecahkan soal cerita serta hitung pecahan.",
      "Kiki berlatih piano setiap 4 hari dan Nando setiap 6 hari. Kapan mereka berlatih di hari yang sama lagi? Kita cari KPK dari 4 dan 6 yaitu 12! Dua belas hari lagi mereka bertemu!",
      listOf("Menentukan KPK dan FPB dengan pohon faktor atau tabel", "Penjumlahan dan pengurangan pecahan campuran", "Perbandingan senilai dan skala peta sederhana"),
      "Buku Matematika SD Kelas V Kurikulum Merdeka (Hal. 34–70)",
    )
    add(
      5, SemesterType.GENAP, 1, "Pendidikan Pancasila",
      "Sejarah Perjuangan dan Nilai Pahlawan Surabaya",
      "Meneladani semangat pantang menyerah para pahlawan kemerdekaan Indonesia termasuk peristiwa heroik 10 November di Surabaya.",
      "Di Kota Pahlawan Surabaya, rakyat bersatu menjaga kemerdekaan dengan semangat membara. Sebagai pelajar Pancasila, kita meneruskannya dengan belajar giat dan jujur!",
      listOf("Makna sila-sila Pancasila dalam kehidupan bermasyarakat", "Keteladanan pahlawan nasional dari Jawa Timur", "Musyawarah mufakat dalam mengambil keputusan kelas"),
      "Buku Pendidikan Pancasila Kelas V Kurikulum Merdeka (Hal. 88–114)",
    )
    add(
      5, SemesterType.GENAP, 2, "Bahasa Jawa",
      "Aksara Jawa Nglegena lan Pasangan Dasar",
      "Mengenal 20 aksara Jawa dasar Ha-Na-Ca-Ra-Ka hingga Nga serta cara membacanya dengan gembira.",
      "Yuk belajar aksara warisan leluhur: Ha, Na, Ca, Ra, Ka, Da, Ta, Sa, Wa, La! Dengan berlatih menulis lima huruf setiap hari, kamu pasti cepat hafal!",
      listOf("Mengenal 20 aksara Jawa Carakan (Ha–Nga)", "Memahami sandhangan swara wulu (i) dan suku (u)", "Membaca kata sederhana beraksara Jawa"),
      "Mulok Bahasa Jawa SD Kelas V Dinas Pendidikan Jawa Timur",
    )

    // KELAS 6
    add(
      6, SemesterType.GANJIL, 1, "Matematika",
      "Bangun Ruang, Lingkaran, dan Bilangan Bulat",
      "Menghitung keliling dan luas lingkaran, volume kubus/balok/tabung, serta operasi hitung bilangan bulat negatif dan positif.",
      "Halo kakak kelas 6! Roda sepeda Nando berbentuk lingkaran dengan jari-jari 14 cm. Dengan nilai pi 22/7, keliling rodanya adalah 2 kali 22/7 kali 14 sama dengan 88 cm!",
      listOf("Operasi penjumlahan, pengurangan, perkalian bilangan bulat positif & negatif", "Rumus keliling lingkaran = 2 x pi x r, luas = pi x r x r", "Menghitung volume prisma, tabung, dan kerucut"),
      "Buku Matematika SD Kelas VI Kurikulum Merdeka (Hal. 18–54)",
    )
    add(
      6, SemesterType.GANJIL, 2, "IPAS",
      "Sistem Tata Surya dan Gerak Bumi",
      "Mengenal delapan planet yang mengelilingi Matahari, akibat rotasi bumi berupa siang-malam, serta revolusi bumi.",
      "Bumi kita berputar pada porosnya selama 24 jam sehingga terjadilah siang dan malam. Sementara itu, Bumi juga mengelilingi Matahari selama 365 hari yang menyebabkan pergantian musim!",
      listOf("Urutan 8 planet dari Matahari: Merkurius hingga Neptunus", "Rotasi bumi menyebabkan siang-malam dan perbedaan waktu WIB/WITA/WIT", "Revolusi bumi dan fase-fase bulan"),
      "Buku IPAS SD Kelas VI Kurikulum Merdeka (Hal. 64–96)",
    )
    add(
      6, SemesterType.GENAP, 1, "Bahasa Indonesia",
      "Teks Pidato Persuasif dan Laporan Pengamatan",
      "Menyusun naskah pidato perpisahan atau ajakan menjaga lingkungan serta menulis laporan hasil pengamatan secara runtut.",
      "Pidato yang baik dibuka dengan salam, sapaan hormat, isi ajakan yang jelas, dan penutup yang sopan. Berlatih di depan cermin membuatmu tampil percaya diri!",
      listOf("Struktur pidato: pembukaan, isi persuasif, penutup", "Membedakan kalimat efektif dan tidak efektif", "Menyajikan laporan pengamatan ilmiah sederhana"),
      "Buku Bahasa Indonesia Kelas VI Kurikulum Merdeka (Hal. 110–140)",
    )
    add(
      6, SemesterType.GENAP, 2, "Matematika",
      "Statistika: Rata-Rata, Median, dan Modus",
      "Mengolah data nilai ujian kelas menjadi mean (rata-rata), median (nilai tengah), dan modus (nilai yang paling sering muncul).",
      "Dari data nilai ulangan 80, 90, 90, 70, 100: nilai yang paling sering muncul adalah 90, itulah Modus! Jika diurutkan, nilai tengahnya juga 90 sebagai Median!",
      listOf("Menghitung Mean = jumlah seluruh data dibagi banyaknya data", "Menentukan Median setelah mengurutkan data dari terkecil", "Membaca diagram batang dan diagram lingkaran"),
      "Buku Matematika SD Kelas VI Kurikulum Merdeka Semester 2 (Hal. 105–132)",
    )

    return list
  }

  fun buildInitialQuestions(materials: List<LearningMaterialEntity>): List<QuizQuestionEntity> {
    val questions = mutableListOf<QuizQuestionEntity>()

    fun findMat(grade: Int, sem: SemesterType, subject: String): Long? =
      materials.firstOrNull { it.gradeLevel == grade && it.semester == sem.name && it.subject == subject }?.id

    fun q(
      grade: Int,
      sem: SemesterType,
      subject: String,
      text: String,
      a: String,
      b: String,
      c: String,
      d: String,
      idx: Int,
      reason: String,
      exam: Boolean = false,
    ) {
      questions.add(
        QuizQuestionEntity(
          materialId = findMat(grade, sem, subject),
          subject = subject,
          gradeLevel = grade,
          semester = sem.name,
          questionText = text,
          optionA = a,
          optionB = b,
          optionC = c,
          optionD = d,
          correctOptionIndex = idx,
          curriculumExplanation = reason,
          pointsValue = 25,
          isExamQuestion = exam,
        )
      )
    }

    // Kelas 1
    q(1, SemesterType.GANJIL, "Bahasa Indonesia", "Manakah yang termasuk huruf vokal?", "b, c, d", "a, i, u, e, o", "k, l, m", "p, r, s", 1, "Sesuai Buku Bahasa Indonesia Kelas I Hal. 6, huruf vokal ada 5 yaitu a, i, u, e, dan o.")
    q(1, SemesterType.GANJIL, "Bahasa Indonesia", "Kata 'apel' diawali dengan huruf ...", "u", "i", "a", "o", 2, "Kata a-pel dimulai dengan bunyi vokal 'a' sesuai pembelajaran pengenalan huruf Bab 1.")
    q(1, SemesterType.GANJIL, "Matematika", "Urutan bilangan yang benar setelah angka 13 adalah ...", "12", "14", "16", "11", 1, "Sesuai Buku Matematika Kelas I Hal. 18, bilangan setelah 13 adalah 14.")
    q(1, SemesterType.GENAP, "Pendidikan Pancasila", "Ketika teman menjatuhkan pensilnya, sikap kita sebaiknya ...", "Menertawakan", "Membantu mengambilkan", "Membiarkan saja", "Berlari pergi", 1, "Buku Pendidikan Pancasila Kelas I mengajarkan nilai gotong royong dan saling menolong sesama teman.")
    q(1, SemesterType.GENAP, "Bahasa Jawa", "Bahasa Jawa ngoko dari kata 'mata' adalah ...", "Kuping", "Mripat", "Tangan", "Sikil", 1, "Menurut Mulok Bahasa Jawa SD Jatim Kelas I, anggota tubuh mata disebut mripat.")

    // Kelas 2
    q(2, SemesterType.GANJIL, "Matematika", "Hasil dari 24 + 15 adalah ...", "39", "38", "40", "29", 0, "Sesuai Buku Matematika Kelas II Hal. 24: satuan 4+5=9, puluhan 2+1=3, hasilnya 39.")
    q(2, SemesterType.GANJIL, "Bahasa Indonesia", "Tanda baca yang digunakan di akhir kalimat tanya adalah ...", "Titik (.)", "Koma (,)", "Tanda tanya (?)", "Tanda seru (!)", 2, "Buku Bahasa Indonesia Kelas II menjelaskan bahwa kalimat tanya selalu diakhiri tanda tanya (?).")
    q(2, SemesterType.GENAP, "Matematika", "Satu kue dipotong menjadi 2 bagian sama besar. Tiap bagian bernilai ...", "1/4", "1/2", "1/3", "2/2", 1, "Sesuai Buku Matematika Kelas II Semester 2, membagi 1 benda utuh menjadi 2 bagian sama besar menghasilkan pecahan setengah (1/2).")
    q(2, SemesterType.GENAP, "Seni & Budaya", "Batik merupakan karya seni khas Indonesia yang berasal dari ...", "Luar negeri", "Warisan budaya daerah termasuk Jawa Timur", "Mesin pabrik plastik", "Planet lain", 1, "Panduan Seni Rupa Kelas II menegaskan batik adalah warisan budaya Nusantara termasuk motif khas Jawa Timur.")

    // Kelas 3
    q(3, SemesterType.GANJIL, "IPAS", "Es batu yang dibiarkan di ruang terbuka berubah menjadi air. Peristiwa ini disebut ...", "Membeku", "Mencair", "Mengembun", "Menyublim", 1, "Sesuai Buku IPAS Kelas III Hal. 22, perubahan wujud benda padat menjadi cair akibat panas disebut mencair.")
    q(3, SemesterType.GANJIL, "Matematika", "Nando belajar dari pukul 07.30 hingga pukul 08.15. Lama Nando belajar adalah ...", "30 menit", "45 menit", "60 menit", "15 menit", 1, "Dari 07.30 ke 08.00 adalah 30 menit, ditambah 15 menit menjadi 45 menit (Matematika Kelas III Hal. 50).")
    q(3, SemesterType.GENAP, "Pendidikan Pancasila", "Kesenian tradisional Reog berasal dari daerah Jawa Timur bagian ...", "Ponorogo", "Bandung", "Denpasar", "Medan", 0, "Buku Pendidikan Pancasila Kelas III mengenalkan Reog Ponorogo sebagai kekayaan budaya Jawa Timur.")
    q(3, SemesterType.GENAP, "Bahasa Jawa", "Ungkapan bahasa Jawa krama untuk mengucapkan terima kasih adalah ...", "Nyuwun sewu", "Matur nuwun", "Monggo", "Sugeng dalu", 1, "Menurut Buku Basa Jawa Kelas III Disdik Jatim, 'matur nuwun' berarti terima kasih secara sopan.")

    // Kelas 4
    q(4, SemesterType.GANJIL, "IPAS", "Zat hijau daun yang membantu tumbuhan melakukan fotosintesis disebut ...", "Klorofil", "Karbon", "Oksigen", "Akar serabut", 0, "Sesuai Buku IPAS Kelas IV Bab 1 Hal. 12, klorofil adalah zat hijau daun yang menangkap energi cahaya matahari.", true)
    q(4, SemesterType.GANJIL, "IPAS", "Gas yang dihasilkan tumbuhan saat fotosintesis dan sangat dibutuhkan manusia untuk bernapas adalah ...", "Karbon dioksida", "Nitrogen", "Oksigen", "Uap bensin", 2, "Buku IPAS Kelas IV Hal. 14 menjelaskan hasil fotosintesis adalah karbohidrat (glukosa) dan oksigen (O2).", true)
    q(4, SemesterType.GANJIL, "Matematika", "Pecahan yang senilai dengan 1/2 adalah ...", "1/4", "2/4", "3/5", "2/3", 1, "Sesuai Buku Matematika Kelas IV Hal. 60, mengalikan pembilang dan penyebut 1/2 dengan 2 menghasilkan 2/4.", true)
    q(4, SemesterType.GANJIL, "Matematika", "Bentuk persen dari pecahan 1/2 adalah ...", "25%", "50%", "75%", "100%", 1, "1/2 = 50/100 sehingga nilainya sama dengan 50% (Matematika Kelas IV Hal. 76).", true)
    q(4, SemesterType.GENAP, "IPAS", "Sungai terpanjang yang mengalir melintasi banyak wilayah di Jawa Timur adalah Sungai ...", "Kapuas", "Musi", "Brantas", "Ciliwung", 2, "Profil Geografi Jawa Timur & IPAS Kelas IV menjelaskan Sungai Brantas adalah sungai utama di Jawa Timur.", true)
    q(4, SemesterType.GENAP, "Bahasa Indonesia", "Gagasan inti yang menjadi dasar pengembangan sebuah paragraf disebut ...", "Ide pokok", "Daftar isi", "Kata hubung", "Tanda baca", 0, "Sesuai Buku Bahasa Indonesia Kelas IV Hal. 106, gagasan inti setiap paragraf disebut ide pokok.", true)

    // Kelas 5
    q(5, SemesterType.GANJIL, "IPAS", "Dalam rantai makanan di sawah: Padi -> Tikus -> Ular -> Elang. Organisme yang berperan sebagai produsen adalah ...", "Tikus", "Ular", "Padi", "Elang", 2, "Sesuai Buku IPAS Kelas V Hal. 28, tumbuhan hijau seperti padi berperan sebagai produsen karena membuat makanan sendiri.")
    q(5, SemesterType.GANJIL, "Matematika", "KPK dari bilangan 4 dan 6 adalah ...", "8", "12", "18", "24", 1, "Kelipatan 4 = 4, 8, 12... Kelipatan 6 = 6, 12... Kelipatan persekutuan terkecil adalah 12 (Matematika Kelas V Hal. 39).")
    q(5, SemesterType.GENAP, "Pendidikan Pancasila", "Hari Pahlawan yang diperingati setiap 10 November berawal dari peristiwa heroik di kota ...", "Surabaya", "Semarang", "Yogyakarta", "Makassar", 0, "Buku Pendidikan Pancasila Kelas V mengenang pertempuran 10 November 1945 di Surabaya, Jawa Timur.")
    q(5, SemesterType.GENAP, "Bahasa Jawa", "Lima aksara Jawa pertama dalam urutan Carakan adalah ...", "Ha, Na, Ca, Ra, Ka", "Da, Ta, Sa, Wa, La", "Pa, Dha, Ja, Ya, Nya", "Ma, Ga, Ba, Tha, Nga", 0, "Sesuai Mulok Bahasa Jawa Kelas V Disdik Jatim, 5 aksara pertama adalah Ha, Na, Ca, Ra, Ka.")

    // Kelas 6
    q(6, SemesterType.GANJIL, "Matematika", "Sebuah lingkaran memiliki jari-jari 14 cm (pi = 22/7). Keliling lingkaran tersebut adalah ...", "44 cm", "88 cm", "154 cm", "28 cm", 1, "Sesuai Buku Matematika Kelas VI Hal. 32: Keliling = 2 x 22/7 x 14 = 88 cm.")
    q(6, SemesterType.GANJIL, "IPAS", "Terjadinya pergantian siang dan malam di Bumi disebabkan oleh ...", "Revolusi Bulan", "Rotasi Bumi pada porosnya", "Gerhana Matahari", "Pasang surut laut", 1, "Buku IPAS Kelas VI Hal. 74 menerangkan rotasi Bumi selama 24 jam menyebabkan terjadinya siang dan malam.")
    q(6, SemesterType.GENAP, "Bahasa Indonesia", "Bagian pidato yang berisi sapaan hormat dan ucapan syukur termasuk dalam bagian ...", "Penutup", "Pembukaan", "Daftar pustaka", "Lampiran", 1, "Buku Bahasa Indonesia Kelas VI Hal. 114 menyusun struktur pidato menjadi Pembukaan, Isi, dan Penutup.")
    q(6, SemesterType.GENAP, "Matematika", "Diketahui nilai ulangan: 80, 90, 90, 70, 100. Modus dari data tersebut adalah ...", "70", "80", "90", "100", 2, "Sesuai Buku Matematika Kelas VI Semester 2 Hal. 112, Modus adalah data paling sering muncul yaitu 90 (muncul 2 kali).")

    return questions
  }

  fun buildInitialSchedules(materials: List<LearningMaterialEntity>): List<ScheduleEntity> {
    val list = mutableListOf<ScheduleEntity>()
    fun matId(grade: Int, sem: SemesterType, subject: String): Long? =
      materials.firstOrNull { it.gradeLevel == grade && it.semester == sem.name && it.subject == subject }?.id

    for (grade in 1..6) {
      for (sem in SemesterType.entries) {
        val gradeSubjects = materials.filter { it.gradeLevel == grade && it.semester == sem.name }.map { it.subject }.distinct()
        val s1 = gradeSubjects.getOrElse(0) { "Bahasa Indonesia" }
        val s2 = gradeSubjects.getOrElse(1) { "Matematika" }
        val s3 = if (grade >= 3) "IPAS" else "Pendidikan Pancasila"
        val s4 = "Bahasa Jawa"

        list.add(ScheduleEntity(gradeLevel = grade, semester = sem.name, dayOfWeek = 1, startTime = "07:30", endTime = "08:40", subject = s1, teacherName = "Ibu Ratna Sari, S.Pd", roomName = "Ruang ${grade}A", materialId = matId(grade, sem, s1)))
        list.add(ScheduleEntity(gradeLevel = grade, semester = sem.name, dayOfWeek = 1, startTime = "09:00", endTime = "10:10", subject = s2, teacherName = "Pak Budi Santoso, S.Pd", roomName = "Ruang ${grade}A", materialId = matId(grade, sem, s2)))
        list.add(ScheduleEntity(gradeLevel = grade, semester = sem.name, dayOfWeek = 2, startTime = "07:30", endTime = "08:40", subject = s2, teacherName = "Pak Budi Santoso, S.Pd", roomName = "Ruang ${grade}A", materialId = matId(grade, sem, s2)))
        list.add(ScheduleEntity(gradeLevel = grade, semester = sem.name, dayOfWeek = 3, startTime = "07:30", endTime = "08:40", subject = s3, teacherName = "Ibu Ratna Sari, S.Pd", roomName = "Lab Mini", materialId = matId(grade, sem, s3)))
        list.add(ScheduleEntity(gradeLevel = grade, semester = sem.name, dayOfWeek = 4, startTime = "08:00", endTime = "09:10", subject = s1, teacherName = "Ibu Ratna Sari, S.Pd", roomName = "Perpustakaan", materialId = matId(grade, sem, s1)))
        list.add(ScheduleEntity(gradeLevel = grade, semester = sem.name, dayOfWeek = 5, startTime = "07:30", endTime = "08:40", subject = s4, teacherName = "Ibu Endang Sulastri", roomName = "Pendopo SD", materialId = matId(grade, sem, s4)))
        list.add(ScheduleEntity(gradeLevel = grade, semester = sem.name, dayOfWeek = 6, startTime = "08:00", endTime = "09:30", subject = "Proyek P5 Jatim", teacherName = "Tim Guru SD", roomName = "Halaman Sekolah", materialId = matId(grade, sem, s1)))
      }
    }
    return list
  }

  fun buildInitialBadges(): List<BadgeEntity> = listOf(
    BadgeEntity(code = "FIRST_STEP", title = "Sahabat Kiki & Nando", description = "Memulai petualangan belajar Kurikulum Merdeka", pointsRequired = 0, iconType = "HEART", isUnlocked = true, unlockedAt = System.currentTimeMillis()),
    BadgeEntity(code = "STAR_100", title = "Bintang Ceria", description = "Mengumpulkan 100 poin belajar", pointsRequired = 100, iconType = "STAR", isUnlocked = true, unlockedAt = System.currentTimeMillis()),
    BadgeEntity(code = "BOOK_300", title = "Kutu Buku Jatim", description = "Mengumpulkan 300 poin dan rajin menyimak audio", pointsRequired = 300, iconType = "BOOK", isUnlocked = true, unlockedAt = System.currentTimeMillis()),
    BadgeEntity(code = "HONEST_SHIELD", title = "Kesatria Jujur", description = "Menyelesaikan ujian terkunci tanpa pindah tab", pointsRequired = 400, iconType = "SHIELD", isUnlocked = false),
    BadgeEntity(code = "TROPHY_600", title = "Juara Nusantara", description = "Meraih 600 poin belajar dan raport gemilang", pointsRequired = 600, iconType = "TROPHY", isUnlocked = false),
  )

  fun buildInitialAttendance(): List<AttendanceEntity> {
    val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
    return listOf(
      AttendanceEntity(studentId = 1, studentName = "Bima Pratama", gradeLevel = 4, semester = SemesterType.GANJIL.name, dateIso = today, status = AttendanceStatus.HADIR.name, note = "Tepat waktu & aktif", isSynced = true),
      AttendanceEntity(studentId = 2, studentName = "Aisyah Putri Lestari", gradeLevel = 4, semester = SemesterType.GANJIL.name, dateIso = today, status = AttendanceStatus.HADIR.name, note = "Membawa buku tugas", isSynced = true),
      AttendanceEntity(studentId = 3, studentName = "Raka Adriansyah", gradeLevel = 1, semester = SemesterType.GANJIL.name, dateIso = today, status = AttendanceStatus.HADIR.name, note = "Semangat pagi", isSynced = true),
      AttendanceEntity(studentId = 4, studentName = "Nadia Kusuma", gradeLevel = 2, semester = SemesterType.GANJIL.name, dateIso = today, status = AttendanceStatus.IZIN.name, note = "Izin acara keluarga", isSynced = true),
      AttendanceEntity(studentId = 5, studentName = "Bagas Saputra", gradeLevel = 3, semester = SemesterType.GANJIL.name, dateIso = today, status = AttendanceStatus.SAKIT.name, note = "Surat keterangan orang tua", isSynced = true),
    )
  }

  fun buildInitialResults(): List<ExamResultEntity> = listOf(
    ExamResultEntity(studentId = 1, studentName = "Bima Pratama", gradeLevel = 4, semester = SemesterType.GANJIL.name, subject = "IPAS", materialId = 13L, modeLabel = "Kuis Materi", score = 95, correctCount = 2, totalQuestions = 2, tabSwitchCount = 0, isAnswerLocked = true, earnedPoints = 50, isSynced = true),
    ExamResultEntity(studentId = 1, studentName = "Bima Pratama", gradeLevel = 4, semester = SemesterType.GANJIL.name, subject = "Matematika", materialId = 14L, modeLabel = "Ujian Terkunci", score = 88, correctCount = 2, totalQuestions = 2, tabSwitchCount = 0, isAnswerLocked = true, earnedPoints = 50, isSynced = true),
    ExamResultEntity(studentId = 2, studentName = "Aisyah Putri Lestari", gradeLevel = 4, semester = SemesterType.GANJIL.name, subject = "IPAS", materialId = 13L, modeLabel = "Ujian Terkunci", score = 100, correctCount = 2, totalQuestions = 2, tabSwitchCount = 0, isAnswerLocked = true, earnedPoints = 60, isSynced = true),
  )

  fun buildInitialNotifications(): List<NotificationEntity> = listOf(
    NotificationEntity(
      title = "Selamat Datang di Belajar bersama Kiki dan Nando!",
      message = "Mode offline SQLite terenkripsi AES-256 aktif. Semua materi Kurikulum Merdeka Jawa Timur siap dipelajari!",
      category = "SINKRON",
      targetRole = "ALL",
    ),
    NotificationEntity(
      title = "Hasil Ujian IPAS Bima Pratama: 95",
      message = "Ananda Bima menyelesaikan kuis IPAS Semester Ganjil tanpa pelanggaran tab-switch.",
      category = "UJIAN",
      targetRole = "ORANG_TUA",
    ),
  )
}
