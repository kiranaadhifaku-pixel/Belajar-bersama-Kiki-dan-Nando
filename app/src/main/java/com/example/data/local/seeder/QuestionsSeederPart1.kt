package com.example.data.local.seeder

import com.example.data.local.LearningMaterialEntity
import com.example.data.local.QuizQuestionEntity
import com.example.data.local.SemesterType
import com.example.data.local.SubjectCatalog

object QuestionsSeederPart1 {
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

    // 1. BAHASA INDONESIA (25 Soal)
    val bi = SubjectCatalog.BAHASA_INDONESIA
    add(bi, 1, SemesterType.GANJIL, "Manakah kelompok huruf vokal yang benar?", "a, b, c, d, e", "a, i, u, e, o", "k, l, m, n, p", "b, i, u, o, z", 1, "Buku Bahasa Indonesia Kelas I: huruf vokal berjumlah 5 yaitu a, i, u, e, dan o.")
    add(bi, 1, SemesterType.GANJIL, "Kata 'buku' terdiri dari dua suku kata, yaitu ...", "b-uku", "bu-ku", "buk-u", "b-u-k-u", 1, "Pemenggalan suku kata yang tepat adalah bu-ku.")
    add(bi, 1, SemesterType.GANJIL, "Huruf awal pada kata 'apel' adalah huruf vokal ...", "i", "u", "a", "o", 2, "Kata apel dimulai dengan huruf vokal a.")
    add(bi, 1, SemesterType.GENAP, "Ketika meminta bantuan kepada ibu di rumah, kita mengucapkan kata ...", "Maaf", "Tolong", "Awas", "Diam", 1, "Buku Bahasa Indonesia Kelas I mengajarkan kata ajaib 'tolong' saat meminta bantuan.")
    add(bi, 2, SemesterType.GANJIL, "Tanda baca yang tepat di akhir kalimat tanya adalah ...", "Titik (.)", "Koma (,)", "Tanda tanya (?)", "Tanda seru (!)", 2, "Kalimat tanya selalu diakhiri tanda tanya (?).")
    add(bi, 2, SemesterType.GANJIL, "Huruf kapital harus digunakan di awal ...", "Setiap kata", "Kalimat dan nama orang", "Akhiran kalimat", "Tengah kata", 1, "Sesuai EYD, huruf kapital dipakai di awal kalimat dan huruf pertama nama orang/kota.")
    add(bi, 2, SemesterType.GENAP, "Kata 'menyapu' berasal dari kata dasar ...", "nyapu", "sapu", "penyu", "pusa", 1, "Imbuhan me- pada kata dasar 'sapu' luluh menjadi 'menyapu'.")
    add(bi, 2, SemesterType.GENAP, "Antonim (lawan kata) dari kata 'rajin' adalah ...", "Tekun", "Malas", "Pintar", "Cepat", 1, "Lawan kata rajin adalah malas.")
    add(bi, 3, SemesterType.GANJIL, "Kalimat berikut yang merupakan kalimat perintah adalah ...", "Kapan kita berangkat?", "Tutuplah pintu itu dengan pelan!", "Kiki membaca buku cerita.", "Rumah Nando sangat bersih.", 1, "Kalimat perintah diakhiri tanda seru (!) dan berisi suruhan/ajakan.")
    add(bi, 3, SemesterType.GANJIL, "Sinonim (persamaan kata) dari 'gembira' adalah ...", "Sedih", "Senang", "Marah", "Takut", 1, "Gembira memiliki arti yang sama dengan senang atau bahagia.")
    add(bi, 3, SemesterType.GENAP, "Tokoh utama dalam cerita adalah tokoh yang ...", "Jarang muncul", "Paling sering diceritakan dan menggerakkan cerita", "Selalu jahat", "Hanya menjadi penonton", 1, "Buku Bahasa Indonesia Kelas III: tokoh utama menjadi pusat jalannya cerita.")
    add(bi, 3, SemesterType.GENAP, "Latar tempat dalam kalimat 'Di halaman sekolah, anak-anak bermain bola' adalah ...", "Pagi hari", "Halaman sekolah", "Anak-anak", "Bermain bola", 1, "Latar tempat menunjukkan lokasi terjadinya peristiwa, yaitu halaman sekolah.")
    add(bi, 4, SemesterType.GANJIL, "Gagasan inti yang menjadi pokok bahasan dalam sebuah paragraf disebut ...", "Kalimat penjelas", "Ide pokok", "Daftar pustaka", "Judul bab", 1, "Buku Bahasa Indonesia Kelas IV: gagasan inti paragraf disebut ide pokok.")
    add(bi, 4, SemesterType.GANJIL, "Paragraf yang kalimat utamanya terletak di awal paragraf disebut paragraf ...", "Induktif", "Deduktif", "Campuran", "Naratif", 1, "Paragraf deduktif memiliki kalimat utama di awal lalu diikuti kalimat penjelas.")
    add(bi, 4, SemesterType.GANJIL, "Kalimat yang menjelaskan atau merinci kalimat utama disebut kalimat ...", "Tanya", "Penjelas", "Sapaan", "Pembuka", 1, "Kalimat penjelas berfungsi memberi contoh dan rincian bagi kalimat utama.")
    add(bi, 4, SemesterType.GENAP, "Kata penghubung 'tetapi' digunakan untuk menyatakan hubungan ...", "Sebab", "Pertentangan", "Tujuan", "Urutan waktu", 1, "Konjungsi 'tetapi' dan 'sedangkan' menyatakan hubungan pertentangan.")
    add(bi, 4, SemesterType.GENAP, "Penulisan kata baku yang benar sesuai KBBI adalah ...", "Apotik", "Apotek", "Praktek", "Nomer", 1, "Bentuk baku dalam KBBI adalah 'apotek', 'praktik', dan 'nomor'.")
    add(bi, 5, SemesterType.GANJIL, "Kata tanya 'Mengapa' digunakan untuk menanyakan ...", "Tempat kejadian", "Sebab atau alasan", "Waktu kejadian", "Jumlah benda", 1, "Kata tanya 'mengapa' menanyakan sebab atau alasan terjadinya peristiwa.")
    add(bi, 5, SemesterType.GANJIL, "Kalimat 'Matahari tersenyum cerah menyambut pagi' menggunakan majas ...", "Hiperbola", "Personifikasi", "Metafora", "Asosiasi", 1, "Majas personifikasi mengumpamakan benda mati (matahari) seolah hidup seperti manusia.")
    add(bi, 5, SemesterType.GENAP, "Surat yang ditujukan kepada teman sebaya atau keluarga termasuk jenis surat ...", "Resmi", "Pribadi", "Dinas", "Niaga", 1, "Surat pribadi ditulis untuk keperluan personal kepada keluarga atau sahabat.")
    add(bi, 5, SemesterType.GENAP, "Informasi penting yang menjawab pertanyaan siapa, apa, di mana, kapan, mengapa, bagaimana disebut ...", "Pantun", "Unsur berita (ADIKSIMBA)", "Puisi bebas", "Sajak", 1, "ADIKSIMBA (Apa, Di mana, Kapan, Siapa, Mengapa, Bagaimana) adalah unsur pokok informasi.")
    add(bi, 6, SemesterType.GANJIL, "Kalimat yang mengungkapkan kenyataan sebenarnya dan dapat dibuktikan disebut kalimat ...", "Opini", "Fakta", "Imajinasi", "Perintah", 1, "Fakta adalah pernyataan nyata yang dapat dibuktikan kebenarannya.")
    add(bi, 6, SemesterType.GENAP, "Bagian pidato yang berisi salam hormat dan ucapan syukur kepada Tuhan disebut ...", "Isi pidato", "Pembukaan", "Penutup", "Lampiran", 1, "Buku Bahasa Indonesia Kelas VI: struktur pidato diawali pembukaan berisi salam dan syukur.")
    add(bi, 6, SemesterType.GENAP, "Kalimat ajakan yang cocok untuk pidato persuasif menjaga kebersihan adalah ...", "Sampah itu bau sekali.", "Marilah kita membuang sampah pada tempatnya!", "Kemarin hujan turun deras.", "Apakah kamu melihat sapu?", 1, "Pidato persuasif memakai kata ajakan seperti 'marilah' atau 'ayo'.")
    add(bi, 6, SemesterType.GENAP, "Laporan hasil pengamatan harus disusun berdasarkan ...", "Khayalan penulis", "Fakta hasil pengamatan langsung", "Desas-desus teman", "Cerita fiksi", 1, "Laporan pengamatan wajib objektif sesuai data yang diamati.")

    // 2. BAHASA INGGRIS (25 Soal)
    val en = SubjectCatalog.BAHASA_INGGRIS
    add(en, 1, SemesterType.GANJIL, "Sapaan dalam Bahasa Inggris untuk 'Selamat pagi' adalah ...", "Good night", "Good morning", "Good bye", "Good evening", 1, "My Next Words: 'Good morning' artinya selamat pagi.")
    add(en, 1, SemesterType.GANJIL, "Warna langit cerah 'biru' dalam Bahasa Inggris adalah ...", "Red", "Yellow", "Blue", "Green", 2, "'Blue' artinya biru, 'Red' merah, 'Yellow' kuning, 'Green' hijau.")
    add(en, 1, SemesterType.GENAP, "Angka tujuh dalam Bahasa Inggris adalah ...", "Six", "Seven", "Eight", "Nine", 1, "Six (6), Seven (7), Eight (8), Nine (9).")
    add(en, 1, SemesterType.GENAP, "Bahasa Inggris dari buah 'pisang' adalah ...", "Apple", "Orange", "Banana", "Mango", 2, "'Banana' artinya buah pisang.")
    add(en, 2, SemesterType.GANJIL, "Arti kata 'Pencil' adalah ...", "Penghapus", "Penggaris", "Pensil", "Tas", 2, "'Pencil' berarti pensil, 'Eraser' penghapus, 'Ruler' penggaris.")
    add(en, 2, SemesterType.GANJIL, "'Good afternoon' diucapkan pada waktu ...", "Pagi hari", "Siang hari", "Malam sebelum tidur", "Tengah malam", 1, "My Next Words Grade 2: 'Good afternoon' dipakai pada siang/awal sore hari.")
    add(en, 2, SemesterType.GENAP, "Kalimat 'I have two books' artinya ...", "Saya punya dua tas", "Saya punya dua buku", "Saya membaca buku", "Buku itu merah", 1, "'I have two books' berarti saya mempunyai dua buku.")
    add(en, 2, SemesterType.GENAP, "Bahasa Inggris dari 'kucing' adalah ...", "Dog", "Bird", "Cat", "Fish", 2, "'Cat' adalah kucing.")
    add(en, 3, SemesterType.GANJIL, "'My favorite food is fried rice.' Kata 'fried rice' berarti ...", "Mie goreng", "Nasi goreng", "Bakso", "Roti bakar", 1, "'Fried rice' adalah nasi goreng.")
    add(en, 3, SemesterType.GANJIL, "Hari setelah hari Senin (Monday) adalah ...", "Sunday", "Tuesday", "Friday", "Wednesday", 1, "Urutan hari: Sunday, Monday, Tuesday, Wednesday, Thursday, Friday, Saturday.")
    add(en, 3, SemesterType.GENAP, "Bahasa Inggris untuk 'ayah' adalah ...", "Mother", "Father", "Brother", "Sister", 1, "'Father' artinya ayah, 'Mother' artinya ibu.")
    add(en, 3, SemesterType.GENAP, "Ruangan tempat kita tidur di rumah disebut ...", "Kitchen", "Bathroom", "Bedroom", "Living room", 2, "'Bedroom' berarti kamar tidur, 'Kitchen' dapur.")
    add(en, 4, SemesterType.GANJIL, "Jam 07.00 dalam Bahasa Inggris dibaca ...", "It is seven past half", "It is seven o'clock", "It is half seven", "It is seven ten", 1, "My Next Words Grade 4: jam tepat menggunakan kata 'o'clock'.")
    add(en, 4, SemesterType.GANJIL, "Jam 07.30 dalam Bahasa Inggris disebut ...", "It is seven o'clock", "It is half past seven", "It is quarter to seven", "It is eight o'clock", 1, "'Half past seven' artinya lewat 30 menit dari jam 7 (07.30).")
    add(en, 4, SemesterType.GENAP, "Kata kerja 'wake up' artinya ...", "Pergi tidur", "Bangun tidur", "Mandi pagi", "Sarapan", 1, "'Wake up' berarti bangun tidur.")
    add(en, 4, SemesterType.GENAP, "Kalimat yang benar untuk subjek 'She' adalah ...", "She study English every day", "She studies English every day", "She studying English", "She are study English", 1, "Simple Present untuk He/She/It menambahkan -s/-es pada kata kerja ('studies').")
    add(en, 4, SemesterType.GENAP, "Arti dari 'I have breakfast at six o'clock' adalah ...", "Saya makan malam jam 6", "Saya sarapan pagi jam 6 tepat", "Saya tidur jam 6", "Saya pulang sekolah jam 6", 1, "'Breakfast' artinya sarapan pagi.")
    add(en, 5, SemesterType.GANJIL, "Kata sifat 'tall' memiliki arti ...", "Pendek", "Tinggi", "Kecil", "Besar", 1, "'Tall' artinya tinggi, lawannya 'Short' (pendek).")
    add(en, 5, SemesterType.GANJIL, "Bagian tubuh 'eyes' berfungsi untuk ...", "Mendengar", "Melihat", "Berjalan", "Menulis", 1, "'Eyes' artinya mata yang berfungsi untuk melihat.")
    add(en, 5, SemesterType.GENAP, "Bulan ketiga dalam kalender Bahasa Inggris adalah ...", "January", "February", "March", "April", 2, "January (1), February (2), March (3), April (4).")
    add(en, 5, SemesterType.GENAP, "Ungkapan untuk menanyakan kabar teman adalah ...", "What is your bag?", "How are you?", "Where is the ruler?", "Who is sleeping?", 1, "'How are you?' berarti apa kabar?")
    add(en, 6, SemesterType.GANJIL, "Bentuk lampau (Past Tense) dari kata 'go' (pergi) adalah ...", "Goes", "Going", "Went", "Gone", 2, "My Next Words Grade 6: verb-2 (lampau) dari 'go' adalah 'went'.")
    add(en, 6, SemesterType.GANJIL, "'Yesterday, I visited my grandmother.' Kata 'yesterday' artinya ...", "Besok", "Hari ini", "Kemarin", "Minggu depan", 2, "'Yesterday' artinya kemarin.")
    add(en, 6, SemesterType.GENAP, "Cita-cita menjadi 'dokter' dalam Bahasa Inggris adalah ...", "Teacher", "Pilot", "Doctor", "Farmer", 2, "'Doctor' artinya dokter.")
    add(en, 6, SemesterType.GENAP, "Kalimat sopan untuk meminta izin meminjam pensil adalah ...", "Give me pencil!", "May I borrow your pencil?", "Take your pencil!", "Where you go?", 1, "'May I borrow your pencil?' adalah ungkapan sopan meminjam pensil.")

    // 3. BAHASA JAWA (25 Soal)
    val bj = SubjectCatalog.BAHASA_JAWA
    add(bj, 1, SemesterType.GANJIL, "Basa Jawa ngoko kanggo tembung 'mata' yaiku ...", "Kuping", "Mripat", "Irung", "Sikil", 1, "Mulok Basa Jawa Jatim Kelas I: anggota awak mata disebut mripat.")
    add(bj, 1, SemesterType.GANJIL, "Tembang dolanan anak Jawa Timur sing terkenal yaiku ...", "Indonesia Raya", "Cublak-Cublak Suweng", "Garuda Pancasila", "Bagimu Negeri", 1, "Cublak-Cublak Suweng merupakan lagu dolanan tradisional anak Jawa Timur.")
    add(bj, 1, SemesterType.GENAP, "Tegese tembung 'sikil' ing basa Indonesia yaiku ...", "Tangan", "Kaki", "Kepala", "Perut", 1, "Sikil artinya kaki.")
    add(bj, 1, SemesterType.GENAP, "Yen ketemu ibu ing wayah esuk ngucapake ...", "Sugeng dalu", "Sugeng enjang", "Sugeng sonten", "Matur nuwun", 1, "'Sugeng enjang' tegese selamat pagi.")
    add(bj, 2, SemesterType.GANJIL, "Kewan sing swarane 'meong-meong' ing basa Jawa yaiku ...", "Wedhus", "Kucing", "Pitik", "Bebek", 1, "Kucing adalah hewan yang berbunyi meong.")
    add(bj, 2, SemesterType.GANJIL, "Tembung 'turu' yen diowahi dadi basa krama alus yaiku ...", "Dhahar", "Sare", "Mlampah", "Mireng", 1, "Krama inggil saka turu yaiku sare (tidur).")
    add(bj, 2, SemesterType.GENAP, "Basa kramane 'mangan' yaiku ...", "Ngunjuk", "Dhahar", "Tindak", "Lenggah", 1, "Krama inggil saka mangan (makan) yaiku dhahar.")
    add(bj, 2, SemesterType.GENAP, "Tembung 'omah' basa kramane yaiku ...", "Griya / Dalem", "Pasar", "Sekolah", "Sawah", 0, "Omah ing basa krama disebut griya utawa dalem.")
    add(bj, 3, SemesterType.GANJIL, "Basa kang digunakake nalika matur marang wong tuwa yaiku ...", "Basa Ngoko lugu", "Basa Krama", "Basa Prokem", "Basa Kasar", 1, "Buku Basa Jawa Jatim: marang Bapak/Ibu kudu nganggo Basa Krama supaya sopan.")
    add(bj, 3, SemesterType.GANJIL, "Ukara kanggo ngucapake terima kasih nganggo basa Jawa yaiku ...", "Nyuwun sewu", "Matur nuwun", "Monggo", "Kula nuwun", 1, "'Matur nuwun' tegese terima kasih.")
    add(bj, 3, SemesterType.GANJIL, "Yen arep njaluk ngapura marang kanca utawa wong tuwa ngucapake ...", "Matur nuwun", "Nyuwun pangapunten", "Sugeng tindak", "Ndherek langkung", 1, "'Nyuwun pangapunten' tegese mohon maaf.")
    add(bj, 3, SemesterType.GENAP, "Sapaan 'Sugeng dalu' digunakake ing wayah ...", "Esuk", "Awan", "Bengi / Malam", "Sore", 2, "'Sugeng dalu' tegese selamat malam.")
    add(bj, 4, SemesterType.GANJIL, "Basa ngoko digunakake kanggo ngomong karo ...", "Wong tuwa", "Kanca akrab sakpantaran", "Kepala sekolah", "Simbah", 1, "Basa ngoko lumrah dianggo marang kanca sebaya sing wis akrab.")
    add(bj, 4, SemesterType.GANJIL, "Anak kewan sapi ing basa Jawa diarani ...", "Belo", "Pedhet", "Gudel", "Piyik", 1, "Pepak Basa Jawa: anak sapi diarani pedhet (anak jaran = belo, anak manuk = piyik).")
    add(bj, 4, SemesterType.GENAP, "Tembang 'Gundhul-Gundhul Pacul' ngelingake supaya dadi pemimpin sing ...", "Sombong", "Ora gumedhe lan tanggung jawab", "Malas", "Lali marang rakyate", 1, "Pitutur luhur tembang dolanan ngajarake sikap andhap asor lan tanggung jawab.")
    add(bj, 4, SemesterType.GENAP, "Tembung 'tangan' krama inggile yaiku ...", "Suku", "Asta", "Mustaka", "Talingan", 1, "Asta tegese tangan; mustaka tegese sirah/kepala.")
    add(bj, 5, SemesterType.GANJIL, "Cacahe Aksara Jawa pokok (Carakan/Nglegena) ana ...", "15 aksara", "20 aksara", "26 aksara", "10 aksara", 1, "Aksara Jawa Nglegena cacahe ana 20 huruf (Ha nganti Nga).")
    add(bj, 5, SemesterType.GANJIL, "Urutan lima aksara Jawa pisanan yaiku ...", "Da, Ta, Sa, Wa, La", "Ha, Na, Ca, Ra, Ka", "Pa, Dha, Ja, Ya, Nya", "Ma, Ga, Ba, Tha, Nga", 1, "Baris pisanan Carakan yaiku Ha, Na, Ca, Ra, Ka.")
    add(bj, 5, SemesterType.GENAP, "Sandhangan swara sing ndadekake aksara muni vokal 'i' diarani ...", "Suku", "Wulu", "Taling", "Pepet", 1, "Mulok Basa Jawa Kelas V: sandhangan wulu ngowahi swara dadi 'i'.")
    add(bj, 5, SemesterType.GENAP, "Sandhangan 'suku' ing ngisor aksara Jawa menehi swara vokal ...", "a", "i", "u", "o", 2, "Sandhangan suku menehi bunyi vokal 'u'.")
    add(bj, 6, SemesterType.GANJIL, "Paribasan 'Becik ketitik ala ketara' tegese ...", "Wong males ora bakal sukses", "Tumindak becik lan ala suwe-suwe bakal katon", "Kudu sregep olahraga", "Banyu mili menyang segara", 1, "Tegese kabeh tumindak apik utawa ala mesthi bakal ketok asile.")
    add(bj, 6, SemesterType.GANJIL, "Seni pertunjukan tradisional khas Jawa Timur saka Ponorogo yaiku ...", "Wayang Golek", "Reog Ponorogo", "Tari Kecak", "Ondel-ondel", 1, "Reog Ponorogo minangka kesenian kondhang saka Jawa Timur.")
    add(bj, 6, SemesterType.GENAP, "Lagu daerah khas Surabaya Jawa Timur sing populer yaiku ...", "Ampar-Ampar Pisang", "Rek Ayo Rek", "Apuse", "Soleram", 1, "Rek Ayo Rek yaiku lagu daerah saka Surabaya, Jawa Timur.")
    add(bj, 6, SemesterType.GENAP, "Tembung 'banyu' yen ditulis nganggo basa krama yaiku ...", "Toya", "Sega", "Sekul", "Geni", 0, "Basa krama saka banyu (air) yaiku toya.")
    add(bj, 6, SemesterType.GENAP, "Gunane pidhato basa Jawa (sesorah) ing acara kulawarga yaiku ...", "Kanggo padu", "Nyampaikan pesen utawa atur panuwun kanthi sopan", "Ngguyu dhewe", "Nulis daftar belanja", 1, "Sesorah iku medharake gagasan kanthi basa kang alus lan runtut.")

    return list
  }
}
