package com.example.data.local.seeder

import com.example.data.local.LearningMaterialEntity
import com.example.data.local.QuizQuestionEntity
import com.example.data.local.SemesterType
import com.example.data.local.SubjectCatalog

object QuestionsSeederPart2 {
  fun build(materials: List<LearningMaterialEntity>): List<QuizQuestionEntity> {
    val list = mutableListOf<QuizQuestionEntity>()

    fun add(
      subject: String,
      grade: Int,
      sem: SemesterType,
      q: String,
      a: String,
      b: String,
      c: String,
      d: String,
      idx: Int,
      reason: String,
    ) {
      val matId = materials.firstOrNull { it.subject == subject && it.gradeLevel == grade }?.id
        ?: materials.firstOrNull { it.subject == subject }?.id
      list.add(
        QuizQuestionEntity(
          materialId = matId,
          subject = subject,
          gradeLevel = grade,
          semester = sem.name,
          questionText = q,
          optionA = a,
          optionB = b,
          optionC = c,
          optionD = d,
          correctOptionIndex = idx,
          curriculumExplanation = reason,
          pointsValue = 20,
          isExamQuestion = true,
        )
      )
    }

    // 4. MATEMATIKA (25 Soal)
    val mtk = SubjectCatalog.MATEMATIKA
    add(mtk, 1, SemesterType.GANJIL, "Bilangan setelah angka 14 adalah ...", "13", "15", "16", "12", 1, "Buku Matematika Kelas I: urutan bilangan cacah setelah 14 adalah 15.")
    add(mtk, 1, SemesterType.GANJIL, "Hasil dari 8 + 7 adalah ...", "14", "15", "16", "13", 1, "8 ditambah 7 sama dengan 15.")
    add(mtk, 1, SemesterType.GENAP, "Hasil dari 19 - 6 adalah ...", "12", "13", "14", "11", 1, "19 dikurangi 6 sama dengan 13.")
    add(mtk, 2, SemesterType.GANJIL, "Nilai angka 4 pada bilangan 47 menempati nilai tempat ...", "Satuan", "Puluhan", "Ratusan", "Ribuan", 1, "Pada 47, angka 4 bernilai 40 sehingga menempati tempat puluhan.")
    add(mtk, 2, SemesterType.GANJIL, "Hasil dari 25 + 34 adalah ...", "58", "59", "69", "49", 1, "Satuan 5+4=9, puluhan 2+3=5, sehingga hasilnya 59.")
    add(mtk, 2, SemesterType.GENAP, "Bentuk perkalian dari 6 + 6 + 6 + 6 adalah ...", "6 x 3", "4 x 6", "6 x 6", "4 + 6", 1, "Ada 4 kali penjumlahan bilangan 6, ditulis 4 x 6 = 24.")
    add(mtk, 3, SemesterType.GANJIL, "Hasil dari 7 x 8 adalah ...", "54", "56", "48", "64", 1, "Perkalian 7 x 8 = 56.")
    add(mtk, 3, SemesterType.GANJIL, "Sebanyak 36 pensil dibagi rata ke 4 kotak. Tiap kotak berisi ...", "8 pensil", "9 pensil", "7 pensil", "10 pensil", 1, "36 : 4 = 9 karena 9 x 4 = 36.")
    add(mtk, 3, SemesterType.GANJIL, "Nando belajar pukul 07.15 sampai 08.00. Lama belajar Nando adalah ...", "35 menit", "45 menit", "50 menit", "60 menit", 1, "Dari 07.15 menuju 08.00 berselisih 45 menit.")
    add(mtk, 3, SemesterType.GENAP, "Keliling persegi dengan panjang sisi 9 cm adalah ...", "18 cm", "36 cm", "81 cm", "27 cm", 1, "Keliling persegi = 4 x sisi = 4 x 9 = 36 cm.")
    add(mtk, 4, SemesterType.GANJIL, "Pecahan yang senilai dengan 1/2 adalah ...", "1/3", "2/4", "3/5", "2/5", 1, "Mengalikan pembilang dan penyebut 1/2 dengan 2 menghasilkan 2/4.")
    add(mtk, 4, SemesterType.GANJIL, "Bentuk desimal dari pecahan 1/2 adalah ...", "0,2", "0,5", "0,25", "0,75", 1, "1 dibagi 2 sama dengan 0,5.")
    add(mtk, 4, SemesterType.GENAP, "Bentuk persen dari pecahan 3/4 adalah ...", "25%", "50%", "75%", "80%", 2, "3/4 x 100% = 75%.")
    add(mtk, 4, SemesterType.GENAP, "Luas persegi panjang dengan panjang 12 cm dan lebar 5 cm adalah ...", "34 cm²", "60 cm²", "17 cm²", "50 cm²", 1, "Luas persegi panjang = p x l = 12 x 5 = 60 cm².")
    add(mtk, 5, SemesterType.GANJIL, "KPK dari bilangan 4 dan 6 adalah ...", "8", "12", "18", "24", 1, "Kelipatan persekutuan terkecil dari 4 dan 6 adalah 12.")
    add(mtk, 5, SemesterType.GANJIL, "FPB dari bilangan 12 dan 18 adalah ...", "3", "6", "9", "12", 1, "Faktor persekutuan terbesar dari 12 dan 18 adalah 6.")
    add(mtk, 5, SemesterType.GANJIL, "Hasil dari 1/4 + 2/4 adalah ...", "3/8", "3/4", "2/4", "1", 1, "Penyebut sama, jumlahkan pembilangnya: (1+2)/4 = 3/4.")
    add(mtk, 5, SemesterType.GENAP, "Sebuah kubus memiliki panjang rusuk 5 cm. Volume kubus tersebut adalah ...", "25 cm³", "125 cm³", "150 cm³", "75 cm³", 1, "Volume kubus = s x s x s = 5 x 5 x 5 = 125 cm³.")
    add(mtk, 5, SemesterType.GENAP, "Volume balok berukuran panjang 10 cm, lebar 4 cm, dan tinggi 3 cm adalah ...", "17 cm³", "120 cm³", "40 cm³", "80 cm³", 1, "Volume balok = p x l x t = 10 x 4 x 3 = 120 cm³.")
    add(mtk, 6, SemesterType.GANJIL, "Hasil dari -12 + 20 adalah ...", "-32", "8", "-8", "32", 1, "Utang 12 dibayar 20 menyisakan positif 8.")
    add(mtk, 6, SemesterType.GANJIL, "Keliling lingkaran berjari-jari 14 cm (pi = 22/7) adalah ...", "44 cm", "88 cm", "154 cm", "28 cm", 1, "K = 2 x 22/7 x 14 = 88 cm.")
    add(mtk, 6, SemesterType.GANJIL, "Luas lingkaran berjari-jari 7 cm (pi = 22/7) adalah ...", "44 cm²", "154 cm²", "77 cm²", "22 cm²", 1, "L = 22/7 x 7 x 7 = 154 cm².")
    add(mtk, 6, SemesterType.GENAP, "Nilai ulangan Kiki: 80, 90, 85, 90, 80. Rata-rata (Mean) nilainya adalah ...", "82", "85", "88", "90", 1, "Jumlah nilai = 425; rata-rata = 425 / 5 = 85.")
    add(mtk, 6, SemesterType.GENAP, "Dari data nilai 70, 80, 80, 90, 100, modusnya adalah ...", "70", "80", "90", "100", 1, "Modus adalah data paling sering muncul, yaitu 80 (muncul 2 kali).")
    add(mtk, 6, SemesterType.GENAP, "Median dari data terurut 60, 70, 80, 90, 100 adalah ...", "70", "80", "85", "90", 1, "Median adalah nilai tengah setelah data diurutkan, yaitu 80.")

    // 5. PJOK (25 Soal)
    val pjok = SubjectCatalog.PJOK
    add(pjok, 1, SemesterType.GANJIL, "Contoh gerak lokomotor (berpindah tempat) adalah ...", "Menekuk lutut di tempat", "Berlari dan melompat", "Memutar kepala", "Mengayun lengan", 1, "Buku PJOK Kurikulum Merdeka: gerak berpindah tempat disebut lokomotor, seperti berlari.")
    add(pjok, 1, SemesterType.GANJIL, "Sebelum memulai olahraga, kita wajib melakukan ...", "Tidur siang", "Pemanasan", "Makan kenyang", "Langsung lari kencang", 1, "Pemanasan melemaskan otot agar tidak cedera.")
    add(pjok, 1, SemesterType.GENAP, "Untuk menjaga kebersihan gigi, kita menggosok gigi minimal ...", "Seminggu sekali", "2 kali sehari setelah sarapan dan sebelum tidur", "Sebulan sekali", "Saat sakit saja", 1, "Menggosok gigi 2 kali sehari mencegah gigi berlubang.")
    add(pjok, 2, SemesterType.GANJIL, "Gerak non-lokomotor adalah gerak yang dilakukan ...", "Sambil berlari jauh", "Di tempat tanpa berpindah posisi", "Memakai sepeda", "Melompati pagar", 1, "Gerak non-lokomotor tidak berpindah tempat, contohnya membungkuk atau memutar pinggang.")
    add(pjok, 2, SemesterType.GANJIL, "Sikap menjaga keseimbangan dengan satu kaki disebut meniru burung ...", "Elang", "Bangau", "Merpati", "Beo", 1, "Latihan keseimbangan berdiri satu kaki sering disebut sikap bangau.")
    add(pjok, 2, SemesterType.GENAP, "Setelah selesai berolahraga, kita sebaiknya melakukan gerakan ...", "Pemanasan ulang", "Pendinginan", "Lari cepat", "Tiduran di aspal", 1, "Pendinginan menurunkan detak jantung dan melemaskan otot secara bertahap.")
    add(pjok, 3, SemesterType.GANJIL, "Melempar, menangkap, dan menendang bola termasuk gerak dasar ...", "Lokomotor", "Non-lokomotor", "Manipulatif", "Keseimbangan", 2, "Buku PJOK: gerak menggunakan alat/benda disebut gerak manipulatif.")
    add(pjok, 3, SemesterType.GANJIL, "Saat berjalan tegak, pandangan mata sebaiknya mengarah ke ...", "Bawah sepatu", "Depan", "Belakang", "Atas langit", 1, "Berjalan dengan sikap tubuh tegak dan pandangan lurus ke depan menjaga postur tulang.")
    add(pjok, 3, SemesterType.GENAP, "Istirahat yang paling baik untuk memulihkan tenaga anak SD adalah ...", "Bermain game semalaman", "Tidur cukup 8–10 jam", "Minum soda", "Lari malam", 1, "Anak usia sekolah dasar membutuhkan tidur berkualitas 8–10 jam sehari.")
    add(pjok, 3, SemesterType.GENAP, "Cuci tangan yang benar untuk membunuh kuman harus menggunakan ...", "Air kotor", "Air bersih mengalir dan sabun", "Tisu kering saja", "Pasir", 1, "Mencuci tangan pakai sabun dan air mengalir menghilangkan bakteri/virus.")
    add(pjok, 4, SemesterType.GANJIL, "Permainan bola besar yang dimainkan oleh dua tim berjumlah masing-masing 11 orang adalah ...", "Bola basket", "Sepak bola", "Bola voli", "Bulu tangkis", 1, "Satu tim sepak bola berjumlah 11 pemain.")
    add(pjok, 4, SemesterType.GANJIL, "Permainan kasti menggunakan alat pemukul dan bola kecil termasuk permainan bola ...", "Besar", "Kecil", "Air", "Meja", 1, "Kasti dan bulu tangkis merupakan permainan bola kecil.")
    add(pjok, 4, SemesterType.GENAP, "Dalam senam lantai, gerak berguling ke depan disebut juga ...", "Handstand", "Forward roll (guling depan)", "Sikap lilin", "Kayang", 1, "Guling depan (forward roll) dilakukan di atas matras untuk keamanan.")
    add(pjok, 4, SemesterType.GENAP, "Latihan lari bolak-balik (shuttle run) bertujuan melatih ...", "Kelenturan", "Kelincahan", "Kekuatan leher", "Pernapasan saja", 1, "Lari bolak-balik mengubah arah dengan cepat melatih kelincahan.")
    add(pjok, 5, SemesterType.GANJIL, "Latihan push-up bermanfaat untuk melatih kekuatan otot ...", "Kaki", "Lengan dan bahu", "Leher", "Jari kaki", 1, "Push-up melatih otot lengan, bahu, dan dada.")
    add(pjok, 5, SemesterType.GANJIL, "Passing bawah dan passing atas adalah teknik dasar dalam permainan ...", "Sepak bola", "Bola voli", "Renang", "Atletik", 1, "Passing bawah dan atas adalah teknik utama bola voli.")
    add(pjok, 5, SemesterType.GANJIL, "Zat gizi pada nasi, jagung, dan roti yang menjadi sumber energi utama tubuh adalah ...", "Vitamin", "Karbohidrat", "Mineral", "Lemak jenuh", 1, "Karbohidrat memberi tenaga utama bagi aktivitas belajar dan bermain.")
    add(pjok, 5, SemesterType.GENAP, "Sayur dan buah-buahan banyak mengandung ... yang menjaga daya tahan tubuh.", "Gula berlebih", "Vitamin dan serat", "Kolesterol", "Garam tinggi", 1, "Vitamin dan serat melancarkan pencernaan dan memperkuat imun.")
    add(pjok, 5, SemesterType.GENAP, "Langkah pertama P3K bila mengalami luka lecet ringan adalah ...", "Menutup dengan tanah", "Membersihkan luka dengan air bersih mengalir", "Dibiarkan kotor", "Ditekan keras", 1, "Buku PJOK Kelas V: bersihkan luka dengan air mengalir lalu oles antiseptik.")
    add(pjok, 5, SemesterType.GENAP, "Jumlah air putih yang dianjurkan diminum setiap hari minimal ...", "1 gelas", "6–8 gelas", "0 gelas", "20 liter", 1, "Minum 6–8 gelas air putih sehari mencegah dehidrasi.")
    add(pjok, 6, SemesterType.GANJIL, "Nomor lari jarak pendek (sprint) dalam cabang atletik mengutamakan ...", "Keseimbangan diam", "Kecepatan lari", "Kelenturan jari", "Kekuatan lempar", 1, "Sprint menempuh jarak pendek dengan kecepatan maksimal.")
    add(pjok, 6, SemesterType.GANJIL, "Renang gaya dada sering disebut juga gaya ...", "Punggung", "Katak", "Kupu-kupu", "Bebas", 1, "Gerakan tangan dan kaki renang gaya dada menyerupai gerakan katak.")
    add(pjok, 6, SemesterType.GENAP, "Sikap kayang bermanfaat untuk melatih ... otot punggung dan pinggang.", "Kecepatan", "Kelenturan", "Keseimbangan satu kaki", "Daya ledak", 1, "Kayang melatih kelenturan (fleksibilitas) tulang belakang.")
    add(pjok, 6, SemesterType.GENAP, "Dribble dalam permainan bola basket berarti ...", "Melempar bola ke ring", "Memantul-mantulkan bola sambil berjalan/berlari", "Menendang bola", "Menangkap bola dengan kaki", 1, "Dribbling adalah teknik menggiring bola basket dengan memantulkannya ke lantai.")
    add(pjok, 6, SemesterType.GENAP, "Manfaat olahraga teratur bagi anak usia sekolah adalah ...", "Membuat cepat mengantuk di kelas", "Meningkatkan kebugaran, konsentrasi belajar, dan pertumbuhan", "Membuat badan kaku", "Menurunkan nafsu belajar", 1, "Olahraga rutin memperlancar aliran oksigen ke otak sehingga konsentrasi meningkat.")

    // 6. SENI RUPA (25 Soal)
    val sr = SubjectCatalog.SENI_RUPA
    add(sr, 1, SemesterType.GANJIL, "Benda yang digunakan untuk mewarnai gambar di kertas gambar adalah ...", "Palu", "Pensil warna atau krayon", "Gunting besi", "Penggaris kayu", 1, "Pensil warna, krayon, dan cat air digunakan untuk mewarnai.")
    add(sr, 1, SemesterType.GANJIL, "Garis yang berbentuk naik turun tajam seperti gigi gergaji disebut garis ...", "Lengkung", "Zig-zag", "Lurus datar", "Spiral", 1, "Buku Seni Rupa Kelas I: garis patah-patah naik turun disebut garis zig-zag.")
    add(sr, 1, SemesterType.GENAP, "Bentuk dasar roda sepeda dan matahari adalah ...", "Persegi", "Lingkaran", "Segitiga", "Belah ketupat", 1, "Roda dan matahari memiliki bentuk geometris lingkaran.")
    add(sr, 2, SemesterType.GANJIL, "Tiga warna primer (warna pokok) dalam seni rupa adalah ...", "Hijau, Ungu, Oranye", "Merah, Kuning, Biru", "Hitam, Putih, Abu-abu", "Cokelat, Merah muda, Toska", 1, "Buku Seni Rupa Kelas II: warna primer terdiri dari Merah, Kuning, dan Biru.")
    add(sr, 2, SemesterType.GANJIL, "Campuran warna primer Merah dan Kuning akan menghasilkan warna ...", "Ungu", "Oranye / Jingga", "Hijau", "Hitam", 1, "Merah + Kuning = Oranye (Jingga).")
    add(sr, 2, SemesterType.GENAP, "Campuran warna Kuning dan Biru menghasilkan warna ...", "Merah", "Hijau", "Ungu", "Cokelat", 1, "Kuning + Biru = Hijau.")
    add(sr, 2, SemesterType.GENAP, "Campuran warna Merah dan Biru menghasilkan warna ...", "Hijau", "Oranye", "Ungu", "Kuning", 2, "Merah + Biru = Ungu.")
    add(sr, 3, SemesterType.GANJIL, "Sifat permukaan suatu benda seperti halus, kasar, atau licin disebut ...", "Ritme", "Tekstur", "Proporsi", "Perspektif", 1, "Tekstur adalah nilai raba permukaan benda (halus, kasar, licin).")
    add(sr, 3, SemesterType.GANJIL, "Gambar pola berulang dari daun, bunga, atau garis pada kain batik termasuk gambar ...", "Komik", "Dekoratif", "Karikatur", "Denah", 1, "Gambar dekoratif berfungsi menghias permukaan dengan motif teratur.")
    add(sr, 3, SemesterType.GENAP, "Teknik membuat gambar dengan cara mencetak menggunakan pelepah pisang disebut teknik ...", "Membatik", "Cetak / Stempel alami", "Pahat batu", "Cor logam", 1, "Pelepah pisang atau daun dapat dipakai sebagai stempel cetak sederhana.")
    add(sr, 4, SemesterType.GANJIL, "Karya seni rupa yang hanya memiliki panjang dan lebar disebut karya ...", "1 dimensi", "2 dimensi", "3 dimensi", "4 dimensi", 1, "Lukisan, poster, dan foto adalah karya seni 2 dimensi.")
    add(sr, 4, SemesterType.GANJIL, "Contoh karya seni rupa 3 dimensi yang memiliki volume adalah ...", "Lukisan kanvas", "Patung tanah liat dan guci keramik", "Poster dinding", "Gambar peta", 1, "Karya 3 dimensi memiliki panjang, lebar, dan tinggi sehingga bervolume.")
    add(sr, 4, SemesterType.GENAP, "Seni menempel berbagai bahan alam seperti biji kacang hijau dan daun kering pada pola gambar disebut ...", "Melukis", "Kolase", "Mengukir", "Menenun", 1, "Kolase memadukan aneka bahan berbeda di atas bidang gambar.")
    add(sr, 4, SemesterType.GENAP, "Alat tradisional untuk menorehkan malam (lilin) saat membuat batik tulis Jawa Timur adalah ...", "Kuas cat", "Canting", "Spidol", "Pahat kayu", 1, "Canting digunakan untuk menggambar malam panas pada kain mori batik.")
    add(sr, 5, SemesterType.GANJIL, "Susunan gambar yang menempelkan kepingan-kepingan bahan sejenis seperti pecahan keramik atau kertas warna disebut ...", "Sketsa", "Mozaik", "Relief", "Karikatur", 1, "Mozaik menggunakan kepingan kecil bahan sejenis yang disusun rapat.")
    add(sr, 5, SemesterType.GANJIL, "Karya seni tempel yang menggabungkan potongan gambar jadi dari majalah/koran menjadi satu adegan baru disebut ...", "Montase", "Arsir", "Batik cap", "Lukis cat air", 0, "Montase memadukan beberapa gambar jadi menjadi komposisi cerita baru.")
    add(sr, 5, SemesterType.GENAP, "Kerajinan menyimpul tali-temali menjadi gantungan pot atau tas hias disebut ...", "Origami", "Makrame", "Keramik", "Sablon", 1, "Makrame adalah seni kerajinan simpul tali.")
    add(sr, 5, SemesterType.GENAP, "Keseimbangan gambar yang sisi kiri dan kanannya sama persis disebut keseimbangan ...", "Asimetris", "Simetris", "Acak", "Bebas", 1, "Simetris berarti seimbang dan serasi antara sisi kiri dan kanan.")
    add(sr, 5, SemesterType.GENAP, "Menggambar benda nyata dengan meniru bentuk langsung di depan mata disebut menggambar ...", "Abstrak", "Bentuk / Alam benda", "Khayalan", "Komik", 1, "Menggambar alam benda meniru objek nyata seperti teko, buah, atau gelas.")
    add(sr, 6, SemesterType.GANJIL, "Gambar cerita yang memiliki panel-panel berurutan serta balon kata percakapan disebut ...", "Poster", "Komik", "Kaligrafi", "Stempel", 1, "Komik menyajikan cerita lewat rangkaian gambar dan balon dialog.")
    add(sr, 6, SemesterType.GANJIL, "Media promosi bergambar dan bertuliskan kalimat ajakan singkat yang dipasang di tempat umum disebut ...", "Karikatur", "Poster", "Diary", "Sketsa", 1, "Poster bertujuan menyampaikan pesan/ajakan yang mudah dibaca sekilas.")
    add(sr, 6, SemesterType.GENAP, "Teknik mengarsir gambar menggunakan pensil berfungsi untuk memunculkan kesan ...", "Bau harum", "Gelap terang dan volume benda", "Bunyi nyaring", "Warna pelangi", 1, "Arsiran menciptakan bayangan dan efek gelap terang agar tampak nyata.")
    add(sr, 6, SemesterType.GENAP, "Bahan lunak alami yang sering digunakan anak SD untuk membuat patung atau gerabah adalah ...", "Besi baja", "Tanah liat / Plastisin", "Batu granit", "Kaca tebal", 1, "Tanah liat dan plastisin mudah dibentuk dengan tangan untuk patung 3D.")
    add(sr, 6, SemesterType.GENAP, "Seni melipat kertas berasal dari Jepang yang populer di pelajaran prakarya adalah ...", "Ikebana", "Origami", "Makrame", "Mozaik", 1, "Origami adalah seni melipat kertas tanpa lem atau gunting.")
    add(sr, 6, SemesterType.GENAP, "Fungsi utama pameran karya seni rupa di sekolah atau rumah adalah ...", "Membuang karya lama", "Mengapresiasi kreativitas dan melatih percaya diri", "Menyembunyikan gambar", "Merusak hasil karya", 1, "Pameran menumbuhkan rasa bangga dan apresiasi terhadap karya seni.")

    return list
  }
}
