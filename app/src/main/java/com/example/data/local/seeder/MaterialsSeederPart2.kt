package com.example.data.local.seeder

import com.example.data.local.LearningMaterialEntity
import com.example.data.local.SemesterType
import com.example.data.local.SubjectCatalog

object MaterialsSeederPart2 {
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

    // ==================== KELAS 3 — SEMESTER GANJIL (9 MAPEL) ====================
    add(
      3, SemesterType.GANJIL, 1, SubjectCatalog.BAHASA_INDONESIA,
      "Kalimat Tunggal, Kalimat Majemuk Sederhana, dan Unsur Cerita",
      "Selamat datang di kelas 3! Bacaan kita semakin seru karena kita mulai membedah kalimat berpola SPOK (Subjek, Predikat, Objek, Keterangan), misalnya 'Kiki (S) membaca (P) buku dongeng (O) di ruang tamu (K)'.\n\n" +
        "Kita juga mengenal unsur intrinsik dongeng: Tokoh (pelaku dalam cerita), Watak (sifat tokoh seperti jujur atau pemarah), Latar (tempat, waktu, dan suasana kejadian), serta Amanat (pesan moral baik yang bisa ditiru pembaca).\n\n" +
        "Saat membaca cerita bersama orang tua, cobalah tebak tokoh utama dan amanat apa yang ingin disampaikan penulis!",
      "Halo sahabat kelas 3! Ingat rumus kalimat lengkap: Subjek adalah pelaku, Predikat kata kerjanya, Objek sasarannya, dan Keterangan menunjuk waktu atau tempat!",
      listOf("Pola kalimat SPOK: Subjek, Predikat, Objek, Keterangan", "Unsur cerita: Tokoh, Watak, Latar, dan Amanat", "Membedakan kalimat perintah, tanya, dan berita"),
      "Bahasa Indonesia Kelas III Kurikulum Merdeka Semester 1",
    )
    add(
      3, SemesterType.GANJIL, 1, SubjectCatalog.BAHASA_INGGRIS,
      "Hobbies, Days of the Week, and Telling Preferences",
      "Hi Grade 3 learners! Let us talk about hobbies and days of the week! Hobi atau kegemaran dalam Bahasa Inggris: Reading (membaca), Swimming (berenang), Singing (menyanyi), Drawing (menggambar), Cycling (bersepeda), Playing football (bermain sepak bola).\n\n" +
        "Nama 7 hari dalam seminggu wajib hafal urutannya: Sunday (Minggu), Monday (Senin), Tuesday (Selasa), Wednesday (Rabu), Thursday (Kamis), Friday (Jumat), Saturday (Sabtu).\n\n" +
        "Contoh kalimat: 'My hobby is drawing. I draw every Saturday!'",
      "Let us sing the days of the week: Sunday, Monday, Tuesday, Wednesday, Thursday, Friday, Saturday! What is your hobby? My hobby is reading!",
      listOf("Nama hobi: Reading, Swimming, Drawing, Cycling, Singing", "Urutan 7 hari dari Sunday hingga Saturday", "Kalimat: 'My hobby is ...' untuk menceritakan kegemaran"),
      "My Next Words Grade 3 Kurikulum Merdeka Semester 1",
    )
    add(
      3, SemesterType.GANJIL, 1, SubjectCatalog.BAHASA_JAWA,
      "Basa Ngoko Alus, Basa Krama, lan Unggah-Ungguh Matur",
      "Sugeng rawuh ing kelas 3! Ing Jawa Timur, bocah sing pinter uga kudu trampil unggah-ungguh basa Jawa. Basa Ngoko digunakake kanggo kanca akrab sakpantaran, dene Basa Krama digunakake nalika matur marang Bapak, Ibu, Simbah, utawa wong sing luwih tuwa.\n\n" +
        "Tembung krama sing kerep digunakake: 'Matur nuwun' (terima kasih), 'Nyuwun pangapunten' (mohon maaf), 'Nyuwun tulung' (minta tolong), 'Panjenengan badhe tindak pundi?' (Anda mau pergi ke mana?).\n\n" +
        "Ayo praktikake basa krama alus ing omah saben dina supaya saya fasih!",
      "Sugeng sinau bocah kelas 3! Gunakake basa krama alus nalika matur marang Bapak lan Ibu, contone nyuwun pangapunten lan matur nuwun!",
      listOf("Ngoko untuk teman sebaya; Krama untuk orang yang lebih tua", "Ungkapan santun: Matur nuwun, Nyuwun pangapunten, Nyuwun tulung", "Menjawab pertanyaan guru dan orang tua dengan sopan"),
      "Mulok Basa Jawa Kelas III SD Disdik Jawa Timur Semester 1",
    )
    add(
      3, SemesterType.GANJIL, 1, SubjectCatalog.MATEMATIKA,
      "Bilangan Ribuan, Perkalian, dan Pembagian Bersusun",
      "Matematika kelas 3 membawa kita mengenal bilangan ribuan sampai 10.000! Pada angka 4.275, angka 4 bernilai ribuan (4.000), angka 2 bernilai ratusan (200), angka 7 bernilai puluhan (70), dan angka 5 bernilai satuan.\n\n" +
        "Perkalian cepat: gunakan sifat pertukaran (komutatif), misalnya 6 x 8 = 8 x 6 = 48! Sedangkan pembagian bersusun (porogapit) dilakukan dari angka paling kiri terlebih dahulu. Contohnya 84 : 4 -> 8 : 4 = 2, lalu 4 : 4 = 1, sehingga hasilnya 21!\n\n" +
        "Rutinlah mengulang perkalian 1 sampai 10 agar semua soal pembagian terasa mudah!",
      "Hai jagoan hitung kelas 3! Perkalian punya sifat pertukaran: 6 kali 8 sama dengan 8 kali 6 yaitu 48! Kalau pembagian bersusun, kerjakan mulai angka depan ya!",
      listOf("Nilai tempat bilangan 4 angka: ribuan, ratusan, puluhan, satuan", "Sifat pertukaran (komutatif) perkalian dan penjumlahan", "Pembagian bersusun sederhana tanpa sisa dan bersisa"),
      "Matematika Kelas III Kurikulum Merdeka Semester 1",
    )
    add(
      3, SemesterType.GANJIL, 1, SubjectCatalog.PJOK,
      "Kombinasi Gerak Dasar Lokomotor, Non-Lokomotor, & Manipulatif",
      "Dalam pelajaran PJOK kelas 3, kita menggabungkan tiga gerak dasar sekaligus dalam olahraga! Lokomotor adalah gerak berpindah tempat (berlari, melompat), Non-lokomotor adalah gerak di tempat (memutar badan, menekuk lutut), dan Manipulatif adalah gerak menggunakan alat (melempar, menangkap, menendang bola).\n\n" +
        "Contoh kombinasi gerak dalam permainan bola basket atau kasti mini: berlari (lokomotor) sambil memantulkan atau melempar bola (manipulatif), lalu menekuk lutut saat bersiap menangkap bola (non-lokomotor).\n\n" +
        "Selalu awali olahraga dengan pemanasan 5–10 menit agar otot siap bergerak!",
      "Ingat tiga serangkai gerak PJOK kelas 3: Lokomotor berpindah tempat, Non-lokomotor diam di tempat, dan Manipulatif menggunakan bola atau alat!",
      listOf("Lokomotor (lari, lompat), Non-lokomotor (tekuk, putar), Manipulatif (lempar bola)", "Kombinasi gerak dalam permainan bola kecil dan besar", "Manfaat pemanasan dan pendinginan bagi otot"),
      "PJOK Kelas III Kurikulum Merdeka Semester 1",
    )
    add(
      3, SemesterType.GANJIL, 1, SubjectCatalog.SENI_RUPA,
      "Garis Ekspresif, Pola Dekoratif Nusantara, dan Teknik Arsir",
      "Selamat bereksplorasi! Di kelas 3 kita mengenal ragam hias atau gambar dekoratif, yaitu karya hias yang memadukan motif tumbuhan (sulur daun, bunga), hewan bergaya hias (burung, ikan), dan pola geometris berulang.\n\n" +
        "Agar gambar terlihat memiliki kesan gelap-terang dan tidak datar, kita memakai teknik arsir dengan pensil: arsir rapat dan ditekan untuk bagian gelap (bayangan), dan arsir renggang tipis untuk bagian terang.\n\n" +
        "Ayo coba buat bingkai foto dari kertas karton lalu hiasi tepinya dengan pola dekoratif daun dan bunga!",
      "Hai seniman muda! Teknik arsir membuat gambarmu terlihat hidup karena ada bagian terang dan bayangan gelap. Coba hias buku catatanmu dengan motif dekoratif!",
      listOf("Gambar dekoratif memadukan pola tumbuhan, hewan, dan geometris", "Teknik arsir menciptakan kesan gelap-terang pada gambar", "Mengenal motif hias khas Nusantara"),
      "Seni Rupa Kelas III Kurikulum Merdeka Semester 1",
    )
    add(
      3, SemesterType.GANJIL, 1, SubjectCatalog.AGAMA,
      "Mandiri, Tanggung Jawab, dan Tekun Menuntut Ilmu",
      "Semakin besar di kelas 3, sikap mandiri dan bertanggung jawab harus makin tampak! Mandiri artinya mengerjakan tugas rumah seperti menyiapkan tas sekolah dan merapikan buku belajar tanpa harus terus diingatkan orang tua.\n\n" +
        "Tanggung jawab berarti menuntaskan kewajiban dengan sungguh-sungguh hingga selesai. Menuntut ilmu adalah perintah mulia dalam agama; anak yang tekun belajar akan mendapat kebaikan di dunia dan masa depan.\n\n" +
        "Jika menghadapi pelajaran sulit, berdoalah lalu berusaha lebih tekun lagi bersama Ayah dan Ibu!",
      "Anak mandiri selalu menyiapkan buku belajarnya sendiri dengan rapi dan menuntaskan latihan dengan penuh tanggung jawab!",
      listOf("Mandiri menyiapkan keperluan belajar dan merapikan kamar", "Bertanggung jawab menuntaskan tugas di rumah dan sekolah", "Semangat menuntut ilmu dengan doa dan ketekunan"),
      "Pendidikan Agama & Budi Pekerti Kelas III Semester 1",
    )
    add(
      3, SemesterType.GANJIL, 1, SubjectCatalog.PANCASILA,
      "Identitas Diri, Kerja Sama di Sekolah & Rumah, serta Hak Anak",
      "Di kelas 3 kita memahami bahwa setiap orang unik dan memiliki identitas suku, budaya, serta bahasa masing-masing. Meskipun berbeda, semangat Bhinneka Tunggal Ika menyatukan kita dalam kerja sama.\n\n" +
        "Kita juga mengenal hak dan kewajiban awal anak di rumah: kewajiban menghormati orang tua, belajar rutin, dan menjaga ketenangan rumah; serta hak memperoleh kasih sayang, makanan bergizi, tempat tinggal nyaman, dan waktu bermain.\n\n" +
        "Kewajiban harus dikerjakan dengan ikhlas sebelum menuntut hak!",
      "Ingat ya sahabat! Dahulukan kewajiban membantu orang tua dan belajar sebelum menuntut hak bermain. Itulah anak Pancasila sejati!",
      listOf("Menghargai keunikan identitas diri dan teman", "Keseimbangan kewajiban dan hak anak di rumah", "Kerja sama dan tolong-menolong dalam keragaman"),
      "Pendidikan Pancasila Kelas III Kurikulum Merdeka Semester 1",
    )
    add(
      3, SemesterType.GANJIL, 1, SubjectCatalog.IPAS,
      "Mengenal Hewan, Metamorfosis, dan Hubungan Makhluk Hidup",
      "Ayo amati keajaiban alam di IPAS kelas 3! Hewan di sekitar kita dikelompokkan berdasarkan makanannya: Herbivora pemakan tumbuhan (sapi, kelinci), Karnivora pemakan daging (harimau, elang), dan Omnivora pemakan tumbuhan serta daging (ayam, tikus).\n\n" +
        "Sebagian hewan mengalami perubahan bentuk tubuh yang disebut Metamorfosis. Kupu-kupu mengalami metamorfosis sempurna: Telur -> Ulat (larva) -> Kepompong (pupa) -> Kupu-kupu indah! Sedangkan belalang dan kecoa mengalami metamorfosis tidak sempurna karena tidak melewati tahap kepompong.\n\n" +
        "Ayo amati kupu-kupu di taman sekitar rumahmu!",
      "Tahukah kamu daur hidup kupu-kupu? Dimulai dari telur, menjadi ulat, berubah menjadi kepompong, lalu keluarlah kupu-kupu cantik!",
      listOf("Herbivora (tumbuhan), Karnivora (daging), Omnivora (keduanya)", "Metamorfosis sempurna pada kupu-kupu (telur-ulat-kepompong-dewasa)", "Metamorfosis tidak sempurna pada belalang (tanpa kepompong)"),
      "IPAS Kelas III Kurikulum Merdeka Semester 1",
    )

    // ==================== KELAS 3 — SEMESTER GENAP (9 MAPEL) ====================
    add(
      3, SemesterType.GENAP, 2, SubjectCatalog.BAHASA_INDONESIA,
      "Membaca Puisi, Teks Petunjuk, dan Ide Pokok Sederhana",
      "Di semester genap kelas 3, kita belajar membaca puisi dengan lafal jelas, intonasi (naik-turun suara) yang indah, serta ekspresi wajah sesuai isi puisi. Jika puisi bertema kegembiraan, bacalah dengan senyum ceria!\n\n" +
        "Kita juga mempelajari teks petunjuk atau cara melakukan sesuatu secara urut (seperti petunjuk menyalakan kipas angin atau cara mencuci tangan yang benar) dan mencari kalimat utama di awal paragraf.\n\n" +
        "Berlatihlah membacakan satu bait puisi di depan Ayah dan Ibu malam ini!",
      "Saat membaca puisi, perhatikan lafal, intonasi suara, dan ekspresi wajahmu agar pendengar ikut merasakan keindahan puisinya!",
      listOf("Membaca puisi dengan lafal, intonasi, dan ekspresi tepat", "Memahami urutan langkah pada teks petunjuk penggunaan benda", "Menentukan kalimat utama dalam paragraf pendek"),
      "Bahasa Indonesia Kelas III Kurikulum Merdeka Semester 2",
    )
    add(
      3, SemesterType.GENAP, 2, SubjectCatalog.BAHASA_INGGRIS,
      "Rooms in the House, Family Activities, and Present Continuous",
      "Let us walk around our house in English! Nama ruangan di rumah: Living room (ruang tamu), Bedroom (kamar tidur), Kitchen (dapur), Bathroom (kamar mandi), Dining room (ruang makan), Garden (taman).\n\n" +
        "Untuk menceritakan kegiatan yang SEDANG berlangsung saat ini, gunakan pola is/am/are + verb-ing! Contohnya: 'Mother is cooking in the kitchen' (Ibu sedang memasak di dapur), 'I am studying in my bedroom' (Saya sedang belajar di kamar tidur).\n\n" +
        "Mudah sekali dipakai untuk mendeskripsikan suasana rumah!",
      "Hello! Kitchen is dapur, bedroom is kamar tidur, and living room is ruang tamu. Mother is cooking in the kitchen right now!",
      listOf("Ruangan: Living room, Bedroom, Kitchen, Bathroom, Garden", "Kegiatan sedang berlangsung memakai akhiran -ing (cooking, reading)", "Menyebutkan posisi dan aktivitas anggota keluarga di rumah"),
      "My Next Words Grade 3 Kurikulum Merdeka Semester 2",
    )
    add(
      3, SemesterType.GENAP, 2, SubjectCatalog.BAHASA_JAWA,
      "Mangsa (Musim), Pagawean, lan Tembang Dolanan Jawa Timur",
      "Ing Jawa Timur ana rong mangsa utama, yaiku Mangsa Rendheng (musim hujan) lan Mangsa Ketiga (musim kemarau). Nalika mangsa rendheng akeh udan, para tani seneng nandur pari ing sawah. Nalika mangsa ketiga panase srengenge cocok kanggo mepe gabah lan krupuk.\n\n" +
        "Kita uga sinau jenenge pagawean: Pak Tani (petani), Pak Guru/Bu Guru, Dhokter (dokter), Bakul (pedagang), lan Tukang Kayu.\n\n" +
        "Tembang dolanan kaya 'Gundhul-Gundhul Pacul' ngelingake kita supaya dadi bocah sing ora sombong lan tansah tanggung jawab!",
      "Ing Jawa Timur ana mangsa rendheng yaiku musim udan lan mangsa ketiga yaiku musim panas. Pak Tani nandur pari ing sawah nalika mangsa rendheng!",
      listOf("Mangsa rendheng = musim hujan, Mangsa ketiga = musim kemarau", "Jeneng pagawean: tani, guru, dhokter, bakul", "Pitutur luhur tembang Gundhul-Gundhul Pacul"),
      "Mulok Basa Jawa Kelas III SD Disdik Jawa Timur Semester 2",
    )
    add(
      3, SemesterType.GENAP, 2, SubjectCatalog.MATEMATIKA,
      "Pecahan Sederhana, Satuan Ukuran Baku, & Keliling Bangun",
      "Semester genap kelas 3 mengenalkan pecahan sederhana, satuan panjang/berat baku, serta keliling bangun datar! Jika sebuah kue dipotong menjadi 4 bagian sama besar dan kamu makan 1 potong, bagian yang kamu makan bernilai 1/4 (dibaca seperempat). Angka 1 disebut pembilang dan 4 disebut penyebut.\n\n" +
        "Ingat konversi satuan baku: 1 meter (m) = 100 sentimeter (cm), dan 1 kilogram (kg) = 1.000 gram (g). Untuk menghitung keliling bangun datar seperti persegi atau persegi panjang, cukup jumlahkan panjang seluruh sisi tepinya!\n\n" +
        "Contoh: Persegi bersisi 5 cm memiliki keliling 5 + 5 + 5 + 5 = 20 cm!",
      "Ingat ya! Pada pecahan 1 per 4, angka atas disebut pembilang dan angka bawah disebut penyebut. Satu meter sama dengan seratus sentimeter!",
      listOf("Mengenal pembilang dan penyebut pecahan (1/2, 1/3, 1/4)", "1 m = 100 cm; 1 kg = 1.000 gram", "Keliling bangun datar adalah jumlah seluruh panjang sisinya"),
      "Matematika Kelas III Kurikulum Merdeka Semester 2",
    )
    add(
      3, SemesterType.GENAP, 2, SubjectCatalog.PJOK,
      "Kebugaran Jasmani, Pemanfaatan Waktu Istirahat, dan Renang Dasar",
      "Tubuh anak kelas 3 perlu kebugaran jasmani agar tidak mudah mengantuk saat les di rumah. Latihan kekuatan otot tangan dan kaki bisa dilakukan melalui permainan gerobak dorong, lompat tali, dan lari bolak-balik ringan.\n\n" +
        "Saat berlatih di kolam renang, hal terpenting sebelum masuk air adalah melakukan pemanasan, membilas badan, dan berlatih pengenalan air (mengambil napas melalui mulut di atas permukaan lalu mengembuskannya di dalam air).\n\n" +
        "Selain olahraga, tidur malam teratur 8–9 jam dan istirahat siang sangat membantu proses pertumbuhan tubuh!",
      "Salam bugar! Selain rajin olahraga, tubuhmu butuh tidur cukup sekitar 8 hingga 9 jam setiap malam agar otak segar dan badan tumbuh tinggi!",
      listOf("Latihan kelincahan dan kekuatan otot ringan untuk anak SD", "Keselamatan renang dasar dan teknik pernapasan di air", "Pentingnya istirahat cukup dan makanan bergizi"),
      "PJOK Kelas III Kurikulum Merdeka Semester 2",
    )
    add(
      3, SemesterType.GENAP, 2, SubjectCatalog.SENI_RUPA,
      "Teknik Cetak Stempel Alam, Menganyam, dan Kolase Kreatif",
      "Seni rupa semester 2 makin seru karena kita mencoba teknik cetak sederhana! Potongan pelepah pisang, belimbing yang diiris melintang berbentuk bintang, atau kentang yang diukir bisa dicelupkan ke cat air lalu dicap di atas kertas menjadi gambar bunga dan bintang yang indah!\n\n" +
        "Kita juga belajar teknik anyaman dasar (pola atas-bawah-atas-bawah) menggunakan dua warna pita kertas untuk membuat hiasan tatakan gelas.\n\n" +
        "Kreativitas membuat barang sederhana di rumah berubah menjadi karya seni berguna!",
      "Tahukah kamu irisan buah belimbing berbentuk bintang? Jika dicelupkan ke cat air dan dicap di kertas, jadilah karya cetak stempel alami yang cantik!",
      listOf("Teknik cetak sederhana memakai bahan alam (pelepah pisang, belimbing)", "Anyaman dasar dua arah dengan pola silang rapi", "Memanfaatkan barang daur ulang menjadi hiasan kreatif"),
      "Seni Rupa Kelas III Kurikulum Merdeka Semester 2",
    )
    add(
      3, SemesterType.GENAP, 2, SubjectCatalog.AGAMA,
      "Kepedulian Sosial, Rendah Hati, dan Toleransi Bertetangga",
      "Anak berakhlak mulia tidak pernah sombong atas kepintaran atau harta yang dimiliki. Sikap rendah hati membuat kita selalu mau belajar dari siapa saja dan menghargai kelebihan orang lain.\n\n" +
        "Wujud kepedulian sosial di sekitar rumah adalah menyisihkan sebagian uang saku untuk membantu korban bencana, memberi makanan kepada tetangga yang sedang kesulitan, serta menjaga ketenangan agar tidak mengganggu tetangga yang sedang sakit atau beribadah.\n\n" +
        "Mari sebarkan kebaikan kecil setiap hari dari rumah kita sendiri!",
      "Kepandaian bukan untuk disombongkan! Sikap rendah hati dan suka membantu sesama membuat hidup menjadi penuh berkah dan damai!",
      listOf("Menghindari sikap sombong dan membiasakan rendah hati", "Kepedulian berbagi kepada sesama yang kesusahan", "Toleransi dan sopan santun dalam bertetangga"),
      "Pendidikan Agama & Budi Pekerti Kelas III Semester 2",
    )
    add(
      3, SemesterType.GENAP, 2, SubjectCatalog.PANCASILA,
      "Makna Semboyan Bhinneka Tunggal Ika & Musyawarah Keluarga",
      "Di kelas 3 semester 2, kita mendalami arti Bhinneka Tunggal Ika yang tertulis di pita cengkeraman Garuda Pancasila: 'Berbeda-beda tetapi tetap satu jua'. Perbedaan pakaian adat, rumah adat, dan makanan khas dari Aceh sampai Papua adalah kekayaan bangsa Indonesia yang patut kita banggakan.\n\n" +
        "Saat menghadapi perbedaan pendapat di rumah atau kelompok belajar, praktikkan Sila ke-4 dengan bermusyawarah mencari mufakat (keputusan terbaik untuk semua) secara tertib dan saling mendengarkan.\n\n" +
        "Dengan musyawarah, semua anggota keluarga merasa dihargai!",
      "Bhinneka Tunggal Ika artinya berbeda-beda tetapi tetap satu jua! Jika ada perbedaan pendapat di rumah, selesaikan dengan musyawarah penuh kasih sayang!",
      listOf("Makna Bhinneka Tunggal Ika pada pita Garuda Pancasila", "Mengenal kekayaan budaya daerah dari berbagai provinsi", "Cara bermusyawarah mufakat yang adil dan tertib"),
      "Pendidikan Pancasila Kelas III Kurikulum Merdeka Semester 2",
    )
    add(
      3, SemesterType.GENAP, 2, SubjectCatalog.IPAS,
      "Bentang Alam Sekitar, Denah Arah Mata Angin, & Energi",
      "Di Jawa Timur kita melihat berbagai kenampakan alam: Gunung yang menjulang tinggi seperti Gunung Bromo dan Semeru, Sungai besar seperti Sungai Brantas, dataran rendah tempat rumah dan sawah berada, serta pantai di tepi laut.\n\n" +
        "Untuk membaca peta dan denah, kenali 4 arah mata angin utama: Utara (atas pada peta), Selatan (bawah), Timur (kanan, tempat matahari terbit), dan Barat (kiri, tempat matahari terbenam).\n\n" +
        "Kita juga mengenal sumber energi utama di Bumi yaitu Matahari yang menghasilkan energi panas dan cahaya!",
      "Ingat arah mata angin! Matahari terbit di sebelah Timur dan terbenam di sebelah Barat. Di peta, bagian atas selalu menunjuk arah Utara!",
      listOf("Kenampakan alam: gunung, dataran rendah, sungai, pantai", "4 arah mata angin: Utara, Selatan, Timur, Barat", "Matahari sebagai sumber energi panas dan cahaya terbesar"),
      "IPAS Kelas III Kurikulum Merdeka Semester 2",
    )

    // ==================== KELAS 4 — SEMESTER GANJIL (9 MAPEL) ====================
    add(
      4, SemesterType.GANJIL, 1, SubjectCatalog.BAHASA_INDONESIA,
      "Ide Pokok, Kalimat Transitif-Intransitif, & Kamus KBBI",
      "Halo sahabat kelas 4! Saat membaca paragraf panjang, hal paling utama yang dicari dalam ujian adalah Ide Pokok (gagasan utama). Ide pokok tersimpan dalam kalimat utama—bisa di awal paragraf (deduktif) atau di akhir paragraf (induktif). Kalimat lainnya disebut kalimat penjelas yang bertugas memberi rincian.\n\n" +
        "Dalam tata bahasa, kita mengenal Kalimat Transitif yang membutuhkan objek (contoh: 'Nando menendang bola') dan Kalimat Intransitif yang tidak memerlukan objek (contoh: 'Kiki tersenyum manis').\n\n" +
        "Jika menemukan kata sulit di buku bacaan, biasakan mengecek artinya serta penulisan bakunya (seperti 'apotek', 'praktik', 'izin') di Kamus Besar Bahasa Indonesia (KBBI)!",
      "Halo kelas 4! Untuk menemukan ide pokok, carilah kalimat utama di awal atau akhir paragraf. Ingat, kalimat transitif selalu butuh objek seperti membaca buku!",
      listOf("Ide pokok ada di kalimat utama (deduktif awal / induktif akhir)", "Kalimat transitif butuh objek; kalimat intransitif tidak butuh objek", "Menggunakan kata baku sesuai KBBI dan kalimat efektif"),
      "Bahasa Indonesia Kelas IV Kurikulum Merdeka (Bab 1–4)",
    )
    add(
      4, SemesterType.GANJIL, 1, SubjectCatalog.BAHASA_INGGRIS,
      "Present Activities, Numbers 1–100, and Parts of the House",
      "Welcome to Grade 4! Di semester ganjil ini kita memperkaya kalimat tentang apa yang sedang dilakukan keluarga di rumah menggunakan Present Continuous serta berhitung puluhan hingga seratus (twenty 20, thirty 30, forty 40, fifty 50, sixty 60, seventy 70, eighty 80, ninety 90, one hundred 100).\n\n" +
        "Kita juga mendeskripsikan kondisi ruangan: 'The living room is clean and neat' (Ruang tamu bersih dan rapi) atau 'The kitchen is beside the dining room' (Dapur berada di sebelah ruang makan).\n\n" +
        "Latihan cepat: sebutkan angka 45 (forty-five) dan 78 (seventy-eight) dalam Bahasa Inggris!",
      "Hello fourth graders! Twenty is 20, fifty is 50, and one hundred is 100! Practice describing rooms: My bedroom is clean and comfortable!",
      listOf("Angka puluhan 20–100 dalam Bahasa Inggris", "Kata sifat kondisi ruangan: clean, dirty, neat, messy, big, small", "Mendeskripsikan letak dan aktivitas di dalam rumah"),
      "My Next Words Grade 4 Kurikulum Merdeka Semester 1",
    )
    add(
      4, SemesterType.GANJIL, 1, SubjectCatalog.BAHASA_JAWA,
      "Geguritan (Puisi Jawa), Teks Crita Rakyat, lan Basa Krama",
      "Bocah Jawa Timur kelas 4 sinau Geguritan, yaiku puisi basa Jawa gagrag anyar sing ora kaiket guru lagu lan guru wilangan, nanging nggatekake endahing tembung lan rasa. Nalika maca geguritan, kudu nggatekake wirama (irama), wirasa (penghayatan), lan wiraga (gerak awak).\n\n" +
        "Kita uga maca crita rakyat Jawa Timur kayata Asal-Usul Kota Surabaya (Sura lan Baya) utawa Rawa Pening sing kebak piwulang becik supaya ora serakah lan tansah njaga janji.\n\n" +
        "Terus latih unggah-ungguh basa krama ing omah saben dina!",
      "Geguritan iku puisi basa Jawa modern! Nalika maca geguritan, aturna wirama lan wirasa supaya katon endah lan nabet ing ati!",
      listOf("Geguritan adalah puisi berbahasa Jawa modern", "Teknik baca geguritan: wirama, wirasa, dan wiraga", "Mengambil pesan moral cerita rakyat Jawa Timur (Sura & Baya)"),
      "Mulok Basa Jawa Kelas IV SD Disdik Jawa Timur Semester 1",
    )
    add(
      4, SemesterType.GANJIL, 1, SubjectCatalog.MATEMATIKA,
      "Bilangan Cacah 10.000, Faktor, Kelipatan, serta Pecahan",
      "Matematika kelas 4 semester 1 mengasah pemahaman bilangan hingga 10.000, Faktor dan Kelipatan, serta Pecahan dasar! Faktor suatu bilangan adalah bilangan-bilangan yang dapat membagi habis bilangan tersebut; misalnya faktor dari 12 adalah 1, 2, 3, 4, 6, dan 12.\n\n" +
        "Kelipatan adalah hasil perkalian bilangan dengan 1, 2, 3, dst. Kelipatan 4 yaitu 4, 8, 12, 16, 20...\n\n" +
        "Untuk membandingkan dua pecahan berpenyebut sama seperti 3/5 dan 2/5, langsung lihat pembilangnya: karena 3 > 2, maka 3/5 lebih besar dari 2/5. Untuk mencari pecahan senilai, kalikan pembilang dan penyebut dengan angka yang sama, misalnya 1/2 = 2/4 = 3/6!",
      "Ingat rumus pecahan senilai! Kalikan pembilang dan penyebut dengan angka yang sama, contohnya 1 per 2 sama nilainya dengan 2 per 4 atau 3 per 6!",
      listOf("Menentukan faktor dan kelipatan bilangan cacah", "Membandingkan dan mengurutkan pecahan", "Mencari pecahan senilai dengan mengali atau membagi angka sama"),
      "Matematika Kelas IV Kurikulum Merdeka Semester 1",
    )
    add(
      4, SemesterType.GANJIL, 1, SubjectCatalog.PJOK,
      "Permainan Bola Besar, Bola Kecil, dan Atletik Dasar",
      "Di kelas 4 semester ganjil, keterampilan gerak kita meningkat ke cabang permainan bola besar (sepak bola mini, bola voli mini, bola basket mini) dan bola kecil (kasti atau rounders).\n\n" +
        "Dalam bola voli mini, teknik dasar yang dipelajari adalah passing bawah (kedua lengan dirapatkan lurus) dan passing atas. Dalam kasti, kita melatih melempar bola melambung, mendatar, serta memukul bola dengan ayunan tepat.\n\n" +
        "Untuk nomor atletik, kita berlatih lari jarak pendek (sprint), lompat jauh awalan pendek, dan lempar roket/bola berekor dengan teknik aman!",
      "Salam olahraga! Di kelas 4 kita berlatih passing bawah voli dengan kedua tangan lurus rapat, serta teknik lempar tangkap melambung dan mendatar di permainan kasti!",
      listOf("Teknik dasar passing bawah & passing atas pada bola voli mini", "Lempar melambung, mendatar, dan menyusur tanah pada kasti", "Atletik dasar: lari cepat, lompat jauh, dan lempar sasaran"),
      "PJOK Kelas IV Kurikulum Merdeka Semester 1",
    )
    add(
      4, SemesterType.GANJIL, 1, SubjectCatalog.SENI_RUPA,
      "Menggambar Sketsa Perspektif Sederhana & Komposisi Warna",
      "Seniman kelas 4 mulai belajar membuat gambar rumah atau jalan raya tampak lebih nyata dengan mengenal garis cakrawala (horizon) dan perspektif sederhana: benda yang dekat digambar lebih besar, sedangkan benda yang jauh di ujung jalan tampak semakin kecil!\n\n" +
        "Kita juga mengenal kelompok Warna Panas (merah, oranye, kuning) yang memberi kesan semangat dan hangat, serta Warna Dingin (biru, hijau, ungu) yang memberi kesan sejuk dan tenang.\n\n" +
        "Cobalah menggambar pemandangan sawah di Jawa Timur dengan perpaduan warna dingin untuk gunung dan warna hangat untuk matahari pagi!",
      "Trik menggambar nyata untuk kelas 4: benda yang dekat digambar besar, benda yang jauh tampak kecil! Gunakan warna panas untuk kesan cerah dan warna dingin untuk suasana sejuk!",
      listOf("Prinsip perspektif sederhana: jauh tampak kecil, dekat tampak besar", "Warna panas (merah, oranye, kuning) vs warna dingin (biru, hijau, ungu)", "Membuat sketsa objek 3 dimensi di atas bidang gambar"),
      "Seni Rupa Kelas IV Kurikulum Merdeka Semester 1",
    )
    add(
      4, SemesterType.GANJIL, 1, SubjectCatalog.AGAMA,
      "Keragaman Ciptaan Tuhan, Menjaga Amanah, dan Bakti kepada Orang Tua",
      "Di kelas 4, Pendidikan Agama dan Budi Pekerti mengajak kita memahami indahnya keragaman sebagai anugerah Tuhan serta pentingnya sifat Amanah (dapat dipercaya). Jika orang tua menitipkan pesan atau memberi tanggung jawab menyelesaikan tugas les sebelum bermain, anak yang amanah akan mengerjakannya tanpa curang.\n\n" +
        "Berbakti kepada orang tua bukan hanya ketika disuruh, tetapi juga berinisiatif mendoakan Ayah dan Ibu setiap hari, berbicara sopan, dan menjaga nama baik keluarga.\n\n" +
        "Jauhilah sifat iri hati dan biasakan mengucapkan selamat ketika teman meraih prestasi!",
      "Anak hebat dipercaya oleh Ayah dan Ibu karena selalu menjaga amanah dan jujur saat belajar maupun mengerjakan ujian di rumah!",
      listOf("Menjaga amanah saat diberi tanggung jawab atau titipan", "Berbakti dan mendoakan kedua orang tua dengan tulus", "Menghargai keragaman teman sebagai ketetapan Tuhan"),
      "Pendidikan Agama & Budi Pekerti Kelas IV Semester 1",
    )
    add(
      4, SemesterType.GANJIL, 1, SubjectCatalog.PANCASILA,
      "Sejarah Singkat Perumusan Pancasila dan Nilai Gotong Royong",
      "Tahukah kamu sejarah lahirnya Pancasila? Para tokoh pendiri bangsa seperti Ir. Soekarno, Drs. Moh. Hatta, dan tokoh-tokoh BPUPKI bermusyawarah dengan semangat persatuan untuk merumuskan dasar negara Indonesia. Hari Lahir Pancasila diperingati setiap tanggal 1 Juni!\n\n" +
        "Para perumus Pancasila mencontohkan sikap rela berkorban dan mengutamakan persatuan bangsa di atas kepentingan golongan. Di lingkungan sekolah dan rumah, kita meneladani semangat itu lewat gotong royong dan musyawarah yang adil.\n\n" +
        "Bangga menjadi anak Indonesia yang berkarakter Pelajar Pancasila!",
      "Setiap tanggal 1 Juni kita memperingati Hari Lahir Pancasila! Para pendiri bangsa memberi teladan persatuan, musyawarah, dan rela berkorban untuk Indonesia!",
      listOf("Hari Lahir Pancasila diperingati setiap tanggal 1 Juni", "Meneladani sikap musyawarah dan persatuan tokoh perumus bangsa", "Menerapkan profil Pelajar Pancasila dalam kehidupan sehari-hari"),
      "Pendidikan Pancasila Kelas IV Kurikulum Merdeka Semester 1",
    )
    add(
      4, SemesterType.GANJIL, 1, SubjectCatalog.IPAS,
      "Bagian Tumbuhan, Fotosintesis, Wujud Zat, & Gaya di Sekitar",
      "Bab favorit kelas 4 di IPAS! Pertama, struktur tumbuhan: Akar menyerap air dan zat hara dari tanah; Batang menyalurkan ke seluruh tubuh tumbuhan; Daun melakukan Fotosintesis memasak makanan dibantu klorofil dan cahaya matahari; Bunga menjadi alat perkembangbiakan menghasilkan buah dan biji.\n\n" +
        "Kedua, perubahan wujud zat akibat kalor: Mencair (padat->cair), Membeku (cair->padat), Menguap (cair->gas), Mengembun (gas->cair), Menyublim (padat->gas, seperti kapur barus), dan Mengkristal (gas->padat).\n\n" +
        "Ketiga, Gaya (tarikan atau dorongan) dapat mengubah gerak dan bentuk benda, misalnya gaya otot, gaya gesek rem sepeda, dan gaya magnet!",
      "Daun memasak makanannya lewat fotosintesis dengan cahaya matahari dan klorofil, lalu melepaskan oksigen segar! Ingat juga gaya dapat mengubah gerak dan bentuk benda!",
      listOf("Fungsi akar, batang, daun (fotosintesis), dan bunga tumbuhan", "6 perubahan wujud zat: mencair, membeku, menguap, mengembun, menyublim, mengkristal", "Macam gaya: gaya otot, gesek, magnet, pegas, dan gravitasi"),
      "IPAS Kelas IV Kurikulum Merdeka (Bab 1–3)",
    )

    // ==================== KELAS 4 — SEMESTER GENAP (9 MAPEL) ====================
    add(
      4, SemesterType.GENAP, 2, SubjectCatalog.BAHASA_INDONESIA,
      "Teks Wawancara, Fakta vs Opini, dan Kalimat Efektif",
      "Di semester genap kelas 4, kita belajar menyusun daftar pertanyaan wawancara memakai prinsip ADIKSIMBA (Apa, Di mana, Kapan, Siapa, Mengapa, Bagaimana). Misalnya mewawancarai Ayah tentang pekerjaannya atau Ibu tentang resep masakan sehat.\n\n" +
        "Kita juga membedakan Fakta dan Opini: Fakta adalah peristiwa nyata yang terbukti kebenarannya ('Ibu kota Jawa Timur adalah Surabaya'), sedangkan Opini adalah pendapat pribadi yang bisa berbeda tiap orang ('Bakso Malang sangat lezat menurutku').\n\n" +
        "Gunakan pula kalimat efektif yang hemat kata dan mudah dipahami pembaca!",
      "Halo reporter cilik! Gunakan ADIKSIMBA saat membuat pertanyaan wawancara, dan ingat beda fakta dan opini: fakta itu kenyataan, sedangkan opini adalah pendapat pribadi!",
      listOf("Kata tanya ADIKSIMBA untuk menyusun teks wawancara", "Fakta adalah kebenaran nyata; Opini adalah pendapat/perasaan pribadi", "Menulis laporan hasil wawancara dengan kalimat efektif"),
      "Bahasa Indonesia Kelas IV Kurikulum Merdeka Semester 2",
    )
    add(
      4, SemesterType.GENAP, 2, SubjectCatalog.BAHASA_INGGRIS,
      "Telling Time, Daily Activities, and Transportation",
      "Let us tell the time in English! Jam tepat menggunakan 'o'clock': jam 06.00 = 'six o'clock'. Jam lewat 30 menit menggunakan 'half past': jam 06.30 = 'half past six'.\n\n" +
        "Kegiatan harian (daily activities): wake up (bangun tidur), take a bath (mandi), have breakfast (sarapan), go to school (pergi sekolah), study (belajar), sleep (tidur). Contoh: 'I wake up at five o'clock and go to school by bicycle (sepeda).'\n\n" +
        "Ingat aturan Simple Present: untuk He/She/It, kata kerja ditambah -s/-es seperti 'She studies at home!'",
      "Hi kids! Six o'clock is jam enam tepat, and half past six is jam setengah tujuh! Remember: use studies or goes when talking about He or She!",
      listOf("Jam tepat pakai 'o'clock' dan lewat 30 menit pakai 'half past'", "Kata kerja harian: wake up, have breakfast, study, sleep", "Subjek He/She/It menambahkan -s/-es pada Simple Present"),
      "My Next Words Grade 4 Kurikulum Merdeka Semester 2",
    )
    add(
      4, SemesterType.GENAP, 2, SubjectCatalog.BAHASA_JAWA,
      "Sandhangan Swara Aksara Jawa lan Paribasan Ringkes",
      "Ing semester genap kelas 4 iki, kita wiwit kenal Aksara Jawa Carakan rong puluh (Ha Na Ca Ra Ka, Da Ta Sa Wa La, Pa Dha Ja Ya Nya, Ma Ga Ba Tha Nga) sing kabeh asline muni vokal 'a'.\n\n" +
        "Kanggo ngowahi swara vokal, kita nganggo Sandhangan Swara: Wulu (titik bunder ing ndhuwur aksara) kanggo swara 'i', Suku (ing ngisor) kanggo swara 'u', Taling kanggo 'e', Pepet kanggo 'ê', lan Taling Tarung kanggo 'o'.\n\n" +
        "Contone, aksara 'ba' diwenehi wulu diwaca 'bi', lan diwenehi suku diwaca 'bu'. Apik banget ta!",
      "Ayo kenali sandhangan swara Aksara Jawa bareng Kiki! Wulu ing ndhuwur aksara ngowahi dadi swara i, dene suku ing ngisor dadi swara u!",
      listOf("20 Aksara Jawa Nglegena tersusun dalam 4 baris Carakan", "Sandhangan swara: wulu (i), suku (u), taling (e), pepet (ê), taling tarung (o)", "Mengenal arti paribasan atau pepatah Jawa sederhana"),
      "Mulok Basa Jawa Kelas IV SD Disdik Jawa Timur Semester 2",
    )
    add(
      4, SemesterType.GENAP, 2, SubjectCatalog.MATEMATIKA,
      "Pecahan Desimal, Persen, Luas Persegi Panjang, & Piktogram",
      "Semester genap kelas 4 membahas hubungan pecahan biasa, desimal, dan persen yang sering muncul di soal ulangan! Hafalkan pasangan emas ini: 1/2 = 0,5 = 50%; 1/4 = 0,25 = 25%; dan 3/4 = 0,75 = 75%.\n\n" +
        "Untuk pengukuran luas bangun datar: Luas Persegi = sisi x sisi, dan Luas Persegi Panjang = panjang x lebar (satuan cm2). Contoh: meja berukuran panjang 80 cm dan lebar 50 cm memiliki luas 80 x 50 = 4.000 cm2.\n\n" +
        "Kita juga membaca diagram gambar (piktogram) dan diagram batang sederhana untuk menyajikan data!",
      "Hafalkan pasangan pecahan hebat ini: satu per dua sama dengan nol koma lima atau lima puluh persen! Luas persegi panjang tinggal kalikan panjang dan lebarnya!",
      listOf("Mengubah pecahan ke desimal dan persen (1/2 = 0,5 = 50%)", "Menghitung luas persegi (s x s) dan persegi panjang (p x l)", "Membaca dan menafsirkan piktogram serta diagram batang"),
      "Matematika Kelas IV Kurikulum Merdeka Semester 2",
    )
    add(
      4, SemesterType.GENAP, 2, SubjectCatalog.PJOK,
      "Senam Lantai Dasar, Pencak Silat Pemula, & P3K Luka Ringan",
      "PJOK kelas 4 semester 2 melatih kelenturan melalui senam lantai aman beralas matras seperti sikap lilin, guling depan (forward roll) dengan dagu menempel dada, dan peregangan otot.\n\n" +
        "Kita juga mengenal kuda-kuda dasar dan sikap hormat dalam seni bela diri asli Indonesia, Pencak Silat, yang mengajarkan pengendalian diri dan kesopanan.\n\n" +
        "Penting pula memahami P3K luka lecet ringan: cuci luka memakai air bersih mengalir, bersihkan lembut dengan antiseptik, lalu tutup dengan plester agar tidak infeksi!",
      "Dalam senam lantai guling depan, tekuk dagu menempel ke dada dan gunakan punggung, bukan kepala! Jika lecet saat bermain, cuci bersih dengan air mengalir lalu oles antiseptik!",
      listOf("Sikap awal guling depan dan sikap lilin pada senam lantai aman", "Gerak dasar kuda-kuda Pencak Silat untuk keseimbangan & bela diri", "Langkah tepat P3K membersihkan dan menutup luka ringan"),
      "PJOK Kelas IV Kurikulum Merdeka Semester 2",
    )
    add(
      4, SemesterType.GENAP, 2, SubjectCatalog.SENI_RUPA,
      "Membuat Komik Mini, Layang-Layang Hias, dan Desain Produk",
      "Kreativitas anak kelas 4 diasah melalui pembuatan komik strip sederhana 4 kotak yang berisi dialog Kiki dan Nando bertema hemat energi atau sopan santun di rumah!\n\n" +
        "Kita juga mengenal karya seni terapan (karya seni yang tidak hanya indah dipandang tetapi juga bisa dipakai sehari-hari), seperti membuat celengan hias dari botol bekas, kotak pensil anyaman kardus, atau menghias layang-layang.\n\n" +
        "Dengan sentuhan seni, barang sederhana berubah bernilai guna dan indah!",
      "Seni rupa terapan itu seru! Tidak hanya indah dipandang, tapi juga berguna seperti celengan hias dari botol bekas atau kotak pensil buatanmu sendiri!",
      listOf("Membuat komik pendek dengan balon kata yang komunikatif", "Karya seni terapan: indah sekaligus bermanfaat sehari-hari", "Merancang produk kreatif dari bahan bekas di sekitar rumah"),
      "Seni Rupa Kelas IV Kurikulum Merdeka Semester 2",
    )
    add(
      4, SemesterType.GENAP, 2, SubjectCatalog.AGAMA,
      "Toleransi, Suka Memaafkan, dan Menghormati Hari Besar Agama",
      "Indonesia indah karena masyarakatnya hidup rukun berdampingan walau berbeda keyakinan. Pendidikan Agama dan Budi Pekerti kelas 4 semester 2 menekankan sikap toleransi: tidak mengganggu teman yang sedang beribadah, tetap berteman baik tanpa membeda-bedakan, dan menjaga sopan santun di lingkungan.\n\n" +
        "Selain itu, bila terjadi perselisihan kecil dengan saudara di rumah, jadilah anak pemberani yang mau lebih dulu memaafkan dan meminta maaf.\n\n" +
        "Hati yang penuh maaf menciptakan rumah yang tenteram dan bahagia!",
      "Indahnya hidup rukun dalam toleransi! Jangan pernah mengejek keyakinan teman, dan jadilah anak berjiwa besar yang mudah memaafkan!",
      listOf("Sikap toleransi menjaga keharmonisan teman dan tetangga", "Menghormati pelaksanaan ibadah pemeluk agama lain", "Berjiwa besar memberi maaf serta mengakui kesalahan"),
      "Pendidikan Agama & Budi Pekerti Kelas IV Semester 2",
    )
    add(
      4, SemesterType.GENAP, 2, SubjectCatalog.PANCASILA,
      "Mengenal Daerahku, Budaya Jawa Timur, dan Sikap Cinta Tanah Air",
      "Di semester genap kelas 4, kita mempelajari tata pemerintahan daerah sekitar (RT, RW, Desa/Kelurahan, Kecamatan, hingga Kabupaten/Kota dan Provinsi) serta keragaman budaya daerah!\n\n" +
        "Provinsi Jawa Timur sangat kaya budaya Nusantara: ada Tari Remo, kesenian Reog Ponorogo, Wayang Kulit, Batik Madura, dan makanan khas seperti Rawon, Rujak Cingur, serta Pecel Madiun. Semua keragaman budaya daerah itu mempererat persatuan dalam bingkai NKRI (Negara Kesatuan Republik Indonesia).\n\n" +
        "Cinta tanah air dimulai dari bangga memakai produk lokal dan menjaga kebersihan lingkungan tempat tinggal kita!",
      "Bangga jadi anak Indonesia! Jawa Timur kaya akan budaya seperti Tari Remo, Reog Ponorogo, dan Batik yang memperkaya persatuan Negara Kesatuan Republik Indonesia!",
      listOf("Susunan wilayah lingkungan: RT, RW, Desa/Kelurahan, Kecamatan, Kota/Kabupaten", "Mengenal kekayaan budaya Jawa Timur dan Nusantara", "Menjaga persatuan dan keutuhan NKRI sejak dari rumah"),
      "Pendidikan Pancasila Kelas IV Kurikulum Merdeka Semester 2",
    )
    add(
      4, SemesterType.GENAP, 2, SubjectCatalog.IPAS,
      "Energi Alternatif, Sejarah Kerajaan Nusantara, & Kegiatan Ekonomi",
      "IPAS semester genap kelas 4 memadukan sains dan sosial! Kita belajar mengubah bentuk energi, misalnya setrika mengubah energi listrik menjadi panas, dan kipas angin mengubah listrik menjadi gerak. Kita juga mengembangkan energi alternatif ramah lingkungan dari matahari (panel surya), angin, dan air.\n\n" +
        "Dalam sejarah Nusantara di Jawa Timur, pernah berdiri kerajaan besar seperti Kerajaan Singhasari dan Kerajaan Majapahit yang terkenal dengan Sumpah Palapa oleh Patih Gajah Mada.\n\n" +
        "Kita juga mengenal kegiatan ekonomi masyarakat: Produksi (membuat barang), Distribusi (menyalurkan barang), dan Konsumsi (menggunakan barang)!",
      "Ingat tiga kegiatan ekonomi ya! Produksi itu membuat barang, Distribusi itu mengantar barang ke toko, dan Konsumsi itu kita yang memakai atau membeli barangnya!",
      listOf("Transformasi energi listrik dan energi alternatif (surya, air, angin)", "Sejarah kerajaan Nusantara di Jawa Timur: Singhasari & Majapahit", "Kegiatan ekonomi: Produksi, Distribusi, dan Konsumsi"),
      "IPAS Kelas IV Kurikulum Merdeka Semester 2 & Profil Jatim",
    )

    return list
  }
}
