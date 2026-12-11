package com.example.data.local.seeder

import com.example.data.local.LearningMaterialEntity
import com.example.data.local.QuizQuestionEntity
import com.example.data.local.SemesterType
import com.example.data.local.SubjectCatalog

object QuestionsSeederPart3 {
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

    // 7. PENDIDIKAN AGAMA DAN BUDI PEKERTI (25 Soal)
    val ag = SubjectCatalog.AGAMA
    add(ag, 1, SemesterType.GANJIL, "Sebelum memulai belajar di rumah, sebaiknya kita mengawali dengan ...", "Bermain game", "Berdoa kepada Tuhan Yang Maha Esa", "Berteriak keras", "Tidur lagi", 1, "Buku Pendidikan Agama & Budi Pekerti: berdoa memohon ilmu yang bermanfaat.")
    add(ag, 1, SemesterType.GANJIL, "Ketika mendapat hadiah atau makanan dari orang tua, kita mengucapkan ...", "Permisi", "Terima kasih dan bersyukur", "Tidak suka", "Diam saja", 1, "Rasa syukur ditunjukkan dengan ucapan terima kasih kepada Tuhan dan sesama.")
    add(ag, 1, SemesterType.GENAP, "Contoh sikap menyayangi anggota keluarga di rumah adalah ...", "Berebut mainan dengan adik", "Membantu ibu merapikan meja", "Membentak kakak", "Malas merapikan kasur", 1, "Menyayangi keluarga diwujudkan dengan membantu pekerjaan rumah.")
    add(ag, 2, SemesterType.GANJIL, "Berkata dan berbuat sesuai kenyataan yang sebenarnya disebut sikap ...", "Sombong", "Jujur", "Iri hati", "Ceroboh", 1, "Jujur adalah kesesuaian antara ucapan dan perbuatan nyata.")
    add(ag, 2, SemesterType.GANJIL, "Sikap seorang anak yang baik ketika dinasihati Ayah dan Ibu adalah ...", "Menutup telinga", "Mendengarkan dengan sopan dan mematuhinya", "Pergi meninggalkan rumah", "Membantah dengan marah", 1, "Berbakti kepada orang tua adalah akhlak mulia utama.")
    add(ag, 2, SemesterType.GENAP, "Jika tidak sengaja melakukan kesalahan kepada teman, kita harus segera ...", "Menyalahkan orang lain", "Meminta maaf dengan tulus", "Bersembunyi", "Tertawa", 1, "Mengakui salah dan meminta maaf menjaga tali persahabatan.")
    add(ag, 3, SemesterType.GANJIL, "Kebersihan sebagian dari iman. Oleh karena itu kita harus menjaga kebersihan ...", "Hanya baju baru", "Badan, pakaian, dan lingkungan rumah", "Sepatu saja", "Kamar teman saja", 1, "Menjaga kebersihan diri dan lingkungan mencerminkan perilaku hidup suci dan sehat.")
    add(ag, 3, SemesterType.GANJIL, "Sikap percaya diri saat tampil menjawab pertanyaan berarti tidak ...", "Berani", "Malu berlebihan atau ragu-ragu", "Siap belajar", "Tenang", 1, "Percaya diri lahir dari persiapan belajar yang tekun dan doa.")
    add(ag, 3, SemesterType.GENAP, "Tindakan jujur ketika mengerjakan latihan ujian di rumah adalah ...", "Membuka catatan diam-diam saat ujian terkunci", "Mengerjakan dengan kemampuan sendiri", "Meminta orang lain mengisi semua", "Menebak asal tanpa membaca", 1, "Kejujuran dalam ujian melatih tanggung jawab pribadi.")
    add(ag, 4, SemesterType.GANJIL, "Sikap saling menghormati teman yang berbeda agama disebut ...", "Egois", "Toleransi", "Individualis", "Persaingan", 1, "Buku Budi Pekerti Kelas IV: toleransi menciptakan kerukunan antarumat beragama.")
    add(ag, 4, SemesterType.GANJIL, "Ketika teman yang berbeda agama sedang beribadah, sikap kita sebaiknya ...", "Mengajak bercanda keras", "Menjaga ketenangan dan menghormatinya", "Mengejeknya", "Mengganggu tempat ibadahnya", 1, "Menghormati kebebasan beribadah teman menjaga persatuan.")
    add(ag, 4, SemesterType.GENAP, "Sifat dapat dipercaya dalam menjalankan tugas atau menjaga barang titipan disebut ...", "Khianat", "Amanah", "Tamak", "Ragu", 1, "Amanah artinya dapat dipercaya dan bertanggung jawab.")
    add(ag, 4, SemesterType.GENAP, "Contoh perilaku amanah bagi siswa SD adalah ...", "Menghilangkan buku pinjaman", "Menyampaikan pesan orang tua kepada guru atau sebaliknya dengan benar", "Membuang tugas", "Tidak menepati janji", 1, "Menyampaikan pesan apa adanya dan menjaga titipan adalah wujud amanah.")
    add(ag, 5, SemesterType.GANJIL, "Berbagi makanan kepada tetangga atau teman yang membutuhkan menunjukkan sifat ...", "Kikir / pelit", "Dermawan dan peduli", "Sombong", "Pemarah", 1, "Dermawan berarti suka menolong dan berbagi rezeki.")
    add(ag, 5, SemesterType.GANJIL, "Menghindari sifat iri dan dengki membuat hati kita menjadi ...", "Gelisah", "Tenang dan penuh syukur", "Pendendam", "Suka bertengkar", 1, "Bersyukur atas nikmat yang dimiliki menjauhkan diri dari iri hati.")
    add(ag, 5, SemesterType.GENAP, "Sikap tekun dan konsisten dalam menjalankan kebaikan serta belajar rutin disebut ...", "Putus asa", "Istiqamah / tekun", "Bermalas-malasan", "Tergesa-gesa", 1, "Ketekunan menghasilkan kemajuan belajar yang nyata.")
    add(ag, 5, SemesterType.GENAP, "Apabila ada teman yang terkena musibah banjir atau sakit, sikap budi pekerti yang terpuji adalah ...", "Menjauhinya", "Mendoakan dan membantu sesuai kemampuan", "Membiarkannya", "Menertawakan", 1, "Empati berarti turut merasakan kesulitan sesama dan meringankannya.")
    add(ag, 6, SemesterType.GANJIL, "Merawat tanaman dan tidak menyakiti hewan peliharaan adalah wujud kasih sayang terhadap ...", "Benda mati", "Makhluk ciptaan Tuhan", "Mainan plastik", "Gedung sekolah", 1, "Semua makhluk hidup di bumi adalah ciptaan Tuhan yang wajib disayangi.")
    add(ag, 6, SemesterType.GANJIL, "Menghemat air dan listrik di rumah merupakan bentuk tanggung jawab menjaga ...", "Kerusakan", "Kelestarian alam anugerah Tuhan", "Keborosan", "Polusi", 1, "Mensyukuri nikmat alam dilakukan dengan tidak boros sumber daya.")
    add(ag, 6, SemesterType.GENAP, "Menyapa tetangga yang lebih tua dengan senyum dan menundukkan badan menunjukkan sikap ...", "Angkuh", "Santun dan rendah hati", "Takut", "Kaku", 1, "Kesantunan mempererat persaudaraan di lingkungan masyarakat.")
    add(ag, 6, SemesterType.GENAP, "Menepati janji yang sudah diucapkan kepada orang tua termasuk ciri anak yang ...", "Ingkar", "Bertanggung jawab dan jujur", "Pelupa", "Curang", 1, "Janji adalah tanggung jawab yang wajib ditepati.")
    add(ag, 6, SemesterType.GENAP, "Berbicara dengan kata-kata lembut dan tidak menyakiti perasaan teman mencerminkan ...", "Budi pekerti luhur", "Kebiasaan buruk", "Kelemahan", "Rasa malas", 0, "Tutur kata santun adalah cerminan budi pekerti mulia.")
    add(ag, 6, SemesterType.GENAP, "Ketika gagal meraih nilai terbaik, sikap anak beriman adalah ...", "Marah kepada buku", "Bersabar, berdoa, dan berusaha belajar lebih giat lagi", "Berhenti belajar", "Menyalahkan pensil", 1, "Kesabaran dan usaha pantang menyerah membuahkan hasil baik.")
    add(ag, 6, SemesterType.GENAP, "Hidup rukun tanpa membeda-bedakan suku dan warna kulit mempererat ...", "Permusuhan", "Persaudaraan dan kedamaian", "Pertengkaran", "Kecemburuan", 1, "Kerukunan adalah nilai universal semua ajaran agama.")
    add(ag, 6, SemesterType.GENAP, "Tujuan utama pendidikan agama dan budi pekerti adalah membentuk manusia yang ...", "Kaya raya saja", "Beriman, bertakwa, dan berakhlak mulia", "Suka menang sendiri", "Menghindari teman", 1, "Sesuai Profil Pelajar Pancasila: beriman, bertakwa kepada Tuhan YME, dan berakhlak mulia.")

    // 8. PENDIDIKAN PANCASILA (25 Soal)
    val pp = SubjectCatalog.PANCASILA
    add(pp, 1, SemesterType.GANJIL, "Lambang negara Indonesia adalah ...", "Burung Merpati", "Burung Garuda Pancasila", "Harimau Jawa", "Komodo", 1, "Buku Pendidikan Pancasila Kelas I: lambang negara Indonesia adalah Garuda Pancasila.")
    add(pp, 1, SemesterType.GANJIL, "Lambang sila pertama 'Ketuhanan Yang Maha Esa' adalah ...", "Rantai Emas", "Bintang Emas", "Pohon Beringin", "Kepala Banteng", 1, "Sila pertama dilambangkan dengan Bintang Emas berlatar hitam.")
    add(pp, 1, SemesterType.GENAP, "Lambang sila kedua 'Kemanusiaan yang Adil dan Beradab' adalah ...", "Pohon Beringin", "Rantai Emas", "Padi dan Kapas", "Bintang", 1, "Sila kedua dilambangkan dengan Rantai Emas.")
    add(pp, 1, SemesterType.GENAP, "Contoh menaati aturan di rumah adalah ...", "Membiarkan mainan berserakan", "Merapikan mainan setelah selesai bermain", "Tidur larut malam", "Lupa mencuci tangan", 1, "Merapikan mainan melatih disiplin aturan keluarga.")
    add(pp, 2, SemesterType.GANJIL, "Lambang sila ketiga 'Persatuan Indonesia' adalah ...", "Kepala Banteng", "Pohon Beringin", "Rantai Emas", "Bintang", 1, "Pohon Beringin melambangkan persatuan Indonesia tempat berteduh bersama.")
    add(pp, 2, SemesterType.GANJIL, "Lambang sila keempat Pancasila adalah ...", "Padi dan Kapas", "Kepala Banteng", "Bintang Emas", "Pohon Beringin", 1, "Kepala Banteng melambangkan sila keempat tentang musyawarah.")
    add(pp, 2, SemesterType.GENAP, "Lambang sila kelima 'Keadilan Sosial bagi Seluruh Rakyat Indonesia' adalah ...", "Rantai Emas", "Padi dan Kapas", "Bintang", "Kepala Banteng", 1, "Padi dan Kapas melambangkan pangan dan sandang untuk keadilan sosial.")
    add(pp, 2, SemesterType.GENAP, "Membersihkan rumah bersama-sama seluruh anggota keluarga mencerminkan nilai ...", "Persaingan", "Gotong royong", "Kemalasan", "Kesombongan", 1, "Gotong royong membuat pekerjaan berat menjadi ringan dan mempererat keluarga.")
    add(pp, 3, SemesterType.GANJIL, "Semboyan bangsa Indonesia yang tertulis di pita kaki Garuda Pancasila adalah ...", "Tut Wuri Handayani", "Bhinneka Tunggal Ika", "Bersatu Kita Teguh", "Merdeka atau Mati", 1, "Bhinneka Tunggal Ika berarti berbeda-beda tetapi tetap satu jua.")
    add(pp, 3, SemesterType.GANJIL, "Arti dari semboyan Bhinneka Tunggal Ika adalah ...", "Sama semua tanpa beda", "Berbeda-beda tetapi tetap satu jua", "Bersatu hanya jika sama suku", "Berpisah-pisah wilayah", 1, "Buku Pendidikan Pancasila: keberagaman suku dan budaya tetap satu bangsa Indonesia.")
    add(pp, 3, SemesterType.GENAP, "Lagu kebangsaan Negara Kesatuan Republik Indonesia adalah ...", "Garuda Pancasila", "Indonesia Raya", "Halo-Halo Bandung", "Padamu Negeri", 1, "Indonesia Raya diciptakan oleh W.R. Supratman sebagai lagu kebangsaan.")
    add(pp, 3, SemesterType.GENAP, "Warna bendera Negara Indonesia adalah ...", "Putih Merah", "Merah Putih", "Merah Biru", "Kuning Hijau", 1, "Sang Saka Merah Putih: merah berarti berani, putih berarti suci.")
    add(pp, 4, SemesterType.GANJIL, "Sesuatu yang harus kita kerjakan dengan penuh tanggung jawab disebut ...", "Hak", "Kewajiban", "Hadiah", "Keinginan", 1, "Kewajiban adalah tugas yang wajib dijalankan sebelum menuntut hak.")
    add(pp, 4, SemesterType.GANJIL, "Mendapatkan kasih sayang orang tua dan kesempatan belajar adalah contoh ... anak.", "Kewajiban", "Hak", "Hukuman", "Larangan", 1, "Anak berhak memperoleh kasih sayang dan pendidikan yang layak.")
    add(pp, 4, SemesterType.GENAP, "Cara menyelesaikan perbedaan pendapat agar semua pihak menerima hasilnya dengan lapang dada adalah ...", "Pertengkaran", "Musyawarah untuk mufakat", "Memaksakan pendapat sendiri", "Mengundurkan diri", 1, "Musyawarah mufakat merupakan pengamalan sila keempat Pancasila.")
    add(pp, 4, SemesterType.GENAP, "Sikap yang harus ditunjukkan saat pendapat kita tidak terpilih dalam musyawarah keluarga adalah ...", "Marah seharian", "Menerima keputusan bersama dengan ikhlas", "Meninggalkan ruangan", "Menyindir teman", 1, "Keputusan musyawarah dilaksanakan bersama dengan tanggung jawab.")
    add(pp, 5, SemesterType.GANJIL, "Rumah adat tradisional khas Jawa Timur disebut ...", "Rumah Gadang", "Rumah Joglo", "Rumah Honai", "Rumah Tongkonan", 1, "Rumah Joglo merupakan rumah adat masyarakat Jawa termasuk Jawa Timur.")
    add(pp, 5, SemesterType.GANJIL, "Pahlawan yang membacakan teks Proklamasi Kemerdekaan Indonesia pada 17 Agustus 1945 adalah ...", "Jenderal Sudirman", "Ir. Soekarno didampingi Drs. Moh. Hatta", "Ki Hajar Dewantara", "Bung Tomo", 1, "Proklamasi kemerdekaan RI dibacakan oleh Soekarno-Hatta.")
    add(pp, 5, SemesterType.GENAP, "Peristiwa heroik pertempuran 10 November 1945 yang diperingati sebagai Hari Pahlawan terjadi di kota ...", "Bandung", "Surabaya", "Semarang", "Medan", 1, "Pertempuran Surabaya 10 November 1945 menjadi simbol perjuangan rakyat Jawa Timur.")
    add(pp, 5, SemesterType.GENAP, "Norma kesopanan dalam kehidupan masyarakat bersumber dari ...", "Undang-undang polisi", "Kebiasaan baik dan tata krama pergaulan masyarakat", "Peraturan lalu lintas", "Aturan lomba", 1, "Norma kesopanan tumbuh dari tata krama dan adat kebiasaan masyarakat.")
    add(pp, 5, SemesterType.GENAP, "Melanggar peraturan lalu lintas seperti menerobos lampu merah termasuk pelanggaran norma ...", "Kesusilaan", "Hukum", "Adat", "Agama", 1, "Aturan lalu lintas merupakan bagian dari norma hukum negara.")
    add(pp, 6, SemesterType.GANJIL, "Rajin menabung dan tidak bersikap boros merupakan pengamalan Pancasila sila ke- ...", "Pertama", "Kelima", "Kedua", "Ketiga", 1, "Hidup hemat dan suka menabung mencerminkan sila kelima (Keadilan Sosial).")
    add(pp, 6, SemesterType.GANJIL, "Bangga memakai produk buatan pengrajin Indonesia seperti batik lokal merupakan wujud sikap ...", "Individualisme", "Cinta tanah air (nasionalisme)", "Gengsi", "Malas", 1, "Membeli dan bangga pada produk lokal mendukung ekonomi bangsa.")
    add(pp, 6, SemesterType.GENAP, "Menjaga persatuan di tengah perbedaan suku di sekolah merupakan pengamalan sila ke- ...", "Dua", "Tiga", "Empat", "Lima", 1, "Persatuan Indonesia merupakan sila ketiga Pancasila.")
    add(pp, 6, SemesterType.GENAP, "Dimensi Profil Pelajar Pancasila yang mendorong anak berani mencari ide baru dan karya orisinal adalah ...", "Bergotong royong", "Kreatif", "Mandiri saja", "Pasif", 1, "Profil Pelajar Pancasila mencakup Beriman, Berkebinekaan Global, Gotong Royong, Mandiri, Bernalar Kritis, dan Kreatif.")

    // 9. IPAS (25 Soal)
    val ipas = SubjectCatalog.IPAS
    add(ipas, 3, SemesterType.GANJIL, "Ciri makhluk hidup yang membedakannya dengan batu adalah ...", "Berwarna abu-abu", "Bernapas, tumbuh, dan berkembang biak", "Bentuknya keras", "Selalu diam selamanya", 1, "Buku IPAS Kelas III: makhluk hidup bernapas, butuh makan, tumbuh, bergerak, dan berkembang biak.")
    add(ipas, 3, SemesterType.GANJIL, "Benda cair memiliki sifat bentuknya selalu mengikuti ...", "Udara bebas", "Wadah atau tempatnya", "Warna cat", "Cahaya lampu", 1, "Air yang dituang ke gelas atau mangkuk akan berbentuk seperti wadahnya.")
    add(ipas, 3, SemesterType.GENAP, "Perubahan wujud benda padat menjadi cair seperti es batu yang meleleh disebut ...", "Membeku", "Mencair", "Menguap", "Mengembun", 1, "Padat menjadi cair akibat panas disebut mencair.")
    add(ipas, 3, SemesterType.GENAP, "Air yang dipanaskan hingga mendidih dan berubah menjadi uap air mengalami peristiwa ...", "Membeku", "Menguap", "Menyublim", "Mengkristal", 1, "Perubahan wujud benda cair menjadi gas disebut menguap.")
    add(ipas, 4, SemesterType.GANJIL, "Bagian tumbuhan yang berfungsi menyerap air dan zat hara dari dalam tanah adalah ...", "Daun", "Akar", "Bunga", "Buah", 1, "Buku IPAS Kelas IV Bab 1: akar menyerap air dan mineral serta menopang tumbuhan.")
    add(ipas, 4, SemesterType.GANJIL, "Zat hijau daun yang membantu tumbuhan menangkap cahaya matahari untuk fotosintesis disebut ...", "Stomata", "Klorofil", "Xilem", "Floem", 1, "Klorofil adalah zat warna hijau daun tempat berlangsungnya fotosintesis.")
    add(ipas, 4, SemesterType.GANJIL, "Gas yang dihasilkan oleh tumbuhan saat proses fotosintesis dan sangat dibutuhkan manusia untuk bernapas adalah ...", "Karbon dioksida", "Oksigen", "Nitrogen", "Hidrogen", 1, "Fotosintesis menghasilkan glukosa (karbohidrat) dan oksigen (O2).")
    add(ipas, 4, SemesterType.GANJIL, "Gaya tarik bumi yang menyebabkan buah mangga jatuh ke bawah disebut gaya ...", "Gesek", "Gravitasi", "Magnet", "Otot", 1, "Gaya gravitasi bumi menarik seluruh benda menuju pusat bumi.")
    add(ipas, 4, SemesterType.GENAP, "Energi utama paling besar yang menerangi dan menghangatkan Bumi adalah energi ...", "Baterai", "Matahari", "Lilin", "Kipas", 1, "Matahari adalah sumber energi panas dan cahaya utama di Bumi.")
    add(ipas, 4, SemesterType.GENAP, "Perubahan energi yang terjadi pada setrika listrik adalah energi listrik menjadi energi ...", "Gerak", "Panas", "Bunyi", "Kimia", 1, "Setrika mengubah energi listrik menjadi energi panas untuk merapikan pakaian.")
    add(ipas, 4, SemesterType.GENAP, "Sungai terbesar yang mengalir melintasi berbagai kabupaten/kota di Provinsi Jawa Timur adalah Sungai ...", "Kapuas", "Brantas", "Musi", "Mahakam", 1, "Sungai Brantas adalah sungai utama di Jawa Timur yang mengairi pertanian dan pembangkit listrik.")
    add(ipas, 4, SemesterType.GENAP, "Daerah dataran tinggi terkenal di Jawa Timur yang memiliki kaldera pasir luas adalah ...", "Pantai Kuta", "Pegunungan Bromo–Tengger", "Danau Toba", "Selat Sunda", 1, "Gunung Bromo berada di kawasan Taman Nasional Bromo Tengger Semeru, Jawa Timur.")
    add(ipas, 5, SemesterType.GANJIL, "Sifat cahaya yang membuktikan bahwa kita bisa melihat wajah di cermin adalah cahaya dapat ...", "Dibelokkan terus", "Dipantulkan", "Hilang begitu saja", "Dibekukan", 1, "Buku IPAS Kelas V: cermin datar memantulkan cahaya secara teratur.")
    add(ipas, 5, SemesterType.GANJIL, "Pensil yang dimasukkan ke dalam gelas berisi air bening tampak seperti patah akibat sifat cahaya yaitu ...", "Merambat lurus", "Dibiaskan", "Diserap", "Dipadamkan", 1, "Pembiasan cahaya terjadi saat cahaya melewati dua medium berbeda kerapatan (udara ke air).")
    add(ipas, 5, SemesterType.GANJIL, "Dalam rantai makanan: Padi -> Tikus -> Ular -> Elang. Padi berperan sebagai ...", "Konsumen I", "Produsen", "Konsumen II", "Pengurai", 1, "Tumbuhan hijau seperti padi membuat makanannya sendiri sehingga menjadi Produsen.")
    add(ipas, 5, SemesterType.GANJIL, "Organisme seperti jamur dan bakteri yang menguraikan sisa makhluk hidup menjadi zat hara disebut ...", "Produsen", "Pengurai (Dekomposer)", "Konsumen puncak", "Herbivora", 1, "Pengurai mengembalikan nutrisi ke tanah agar subur kembali.")
    add(ipas, 5, SemesterType.GENAP, "Organ tubuh manusia yang berfungsi memompa darah ke seluruh tubuh adalah ...", "Paru-paru", "Jantung", "Lambung", "Ginjal", 1, "Jantung memompa darah membawa oksigen dan nutrisi ke seluruh sel tubuh.")
    add(ipas, 5, SemesterType.GENAP, "Urutan tahapan daur air (siklus hidrologi) yang benar adalah ...", "Hujan -> menguap -> membeku", "Penguapan (evaporasi) -> pengembunan awan (kondensasi) -> hujan (presipitasi)", "Awan -> batu -> tanah", "Tanah -> awan -> angin", 1, "Siklus air berawal dari penguapan air laut/sungai, membentuk awan, lalu turun sebagai hujan.")
    add(ipas, 5, SemesterType.GENAP, "Kegiatan ekonomi penduduk di daerah pesisir pantai Jawa Timur umumnya bekerja sebagai ...", "Penambang batu bara", "Nelayan dan petani garam/tambak", "Pemetik teh pegunungan", "Tukang kayu hutan salju", 1, "Masyarakat pesisir memanfaatkan hasil laut sebagai nelayan dan petambak.")
    add(ipas, 6, SemesterType.GANJIL, "Sistem Tata Surya berpusat pada sebuah bintang besar yaitu ...", "Bulan", "Matahari", "Mars", "Jupiter", 1, "Buku IPAS Kelas VI: Matahari adalah pusat tata surya yang dikelilingi 8 planet.")
    add(ipas, 6, SemesterType.GANJIL, "Planet terdekat dengan Matahari dalam Tata Surya adalah ...", "Bumi", "Merkurius", "Venus", "Saturnus", 1, "Urutan dari Matahari: Merkurius, Venus, Bumi, Mars, Jupiter, Saturnus, Uranus, Neptunus.")
    add(ipas, 6, SemesterType.GANJIL, "Planet terbesar di dalam Sistem Tata Surya adalah ...", "Mars", "Jupiter", "Neptunus", "Bumi", 1, "Jupiter merupakan planet berukuran paling besar di Tata Surya.")
    add(ipas, 6, SemesterType.GANJIL, "Peristiwa terjadinya siang dan malam di Bumi disebabkan oleh ...", "Revolusi Bulan", "Rotasi Bumi pada porosnya selama 24 jam", "Gerhana Matahari", "Bintang jatuh", 1, "Rotasi Bumi menyebabkan bagian yang menghadap Matahari siang dan yang membelakangi malam.")
    add(ipas, 6, SemesterType.GENAP, "Bumi mengelilingi Matahari selama sekitar 365 hari (1 tahun) disebut gerak ...", "Rotasi", "Revolusi Bumi", "Gravitasi", "Getaran", 1, "Revolusi Bumi menyebabkan pergantian musim dan perbedaan lama siang-malam.")
    add(ipas, 6, SemesterType.GENAP, "Upaya sederhana anak SD di rumah untuk mencegah banjir dan menjaga lingkungan adalah ...", "Membuang plastik ke selokan", "Memilah sampah, tidak buang sampah sembarangan, dan menanam pohon", "Menebang tanaman halaman", "Membakar sampah plastik tiap hari", 1, "Menjaga saluran air bersih dan menanam pohon membantu penyerapan air hujan.")

    return list
  }
}
