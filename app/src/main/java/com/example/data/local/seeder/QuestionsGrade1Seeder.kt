package com.example.data.local.seeder

import com.example.data.local.LearningMaterialEntity
import com.example.data.local.QuizQuestionEntity
import com.example.data.local.SemesterType
import com.example.data.local.SubjectCatalog

internal fun MutableList<QuizQuestionEntity>.addGradeQuestion(
  materials: List<LearningMaterialEntity>,
  grade: Int,
  subject: String,
  sem: SemesterType,
  q: String,
  a: String,
  b: String,
  c: String,
  d: String,
  idx: Int,
  reason: String,
) {
  val matId = materials.firstOrNull {
    it.gradeLevel == grade && it.subject == subject && it.semester == sem.name
  }?.id ?: materials.firstOrNull { it.gradeLevel == grade && it.subject == subject }?.id
  add(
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

object QuestionsGrade1Seeder {
  fun build(materials: List<LearningMaterialEntity>): List<QuizQuestionEntity> {
    val list = mutableListOf<QuizQuestionEntity>()
    fun q(s: String, sem: SemesterType, text: String, a: String, b: String, c: String, d: String, i: Int, r: String) =
      list.addGradeQuestion(materials, 1, s, sem, text, a, b, c, d, i, r)

    // 1. BAHASA INDONESIA KELAS 1 (13 Ganjil + 12 Genap = 25)
    val bi = SubjectCatalog.BAHASA_INDONESIA
    q(bi, SemesterType.GANJIL, "Manakah kelompok huruf vokal yang benar?", "a, b, c, d, e", "a, i, u, e, o", "k, l, m, n, p", "b, d, f, g, h", 1, "Bahasa Indonesia Kelas I: huruf vokal ada 5 yaitu a, i, u, e, o.")
    q(bi, SemesterType.GANJIL, "Huruf awal pada kata 'apel' adalah ...", "i", "u", "a", "o", 2, "Kata 'apel' diawali huruf vokal a.")
    q(bi, SemesterType.GANJIL, "Pemenggalan suku kata yang tepat untuk kata 'baju' adalah ...", "b-aju", "ba-ju", "baj-u", "b-a-j-u", 1, "Suku kata baju dipenggal menjadi ba-ju.")
    q(bi, SemesterType.GANJIL, "Gabungan suku kata 'bu' dan 'ku' membentuk kata ...", "baku", "buku", "kubu", "kuku", 1, "bu + ku dibaca buku.")
    q(bi, SemesterType.GANJIL, "Huruf konsonan pada kata 'ibu' adalah ...", "i", "u", "b", "i dan u", 2, "Huruf i dan u adalah vokal, sedangkan b adalah konsonan.")
    q(bi, SemesterType.GANJIL, "Kata yang diawali suku kata 'ma' adalah ...", "meja", "mata", "muka", "muda", 1, "Kata 'mata' diawali suku kata ma-.")
    q(bi, SemesterType.GANJIL, "Benda yang berawalan huruf 'k' di ruang kelas adalah ...", "meja", "kursi", "papan", "buku", 1, "'Kursi' diawali huruf k.")
    q(bi, SemesterType.GANJIL, "Huruf vokal pada kata 'topi' adalah ...", "t dan p", "o dan i", "t dan o", "p dan i", 1, "Huruf vokal dalam 'topi' adalah o dan i.")
    q(bi, SemesterType.GANJIL, "Bunyi hewan ayam jago di pagi hari adalah ...", "Meong", "Kukuruyuk", "Gukguk", "Mbek", 1, "Ayam jago berkokok berbunyi kukuruyuk.")
    q(bi, SemesterType.GANJIL, "Suku kata terakhir dari kata 'bola' adalah ...", "bo", "la", "ol", "ba", 1, "bo-la memiliki suku kata akhir 'la'.")
    q(bi, SemesterType.GANJIL, "Jika ingin bertanya kepada teman, kita memakai tanda ...", "Titik (.)", "Koma (,)", "Tanda tanya (?)", "Tanda seru (!)", 2, "Kalimat tanya diakhiri tanda tanya (?).")
    q(bi, SemesterType.GANJIL, "Posisi duduk yang baik saat membaca buku adalah ...", "Tiduran", "Tegak dan terang", "Membungkuk", "Gelap", 1, "Duduk tegak di tempat terang menjaga kesehatan mata dan punggung.")
    q(bi, SemesterType.GANJIL, "Huruf 'r-o-d-a' dibaca menjadi kata ...", "dora", "roda", "rado", "odar", 1, "Susunan huruf r-o-d-a membentuk kata roda.")
    q(bi, SemesterType.GENAP, "Ketika meminta bantuan Ibu di rumah, kita mengucapkan kata ...", "Awas", "Tolong", "Diam", "Cepat", 1, "Kata ajaib saat meminta bantuan adalah 'tolong'.")
    q(bi, SemesterType.GENAP, "Setelah menerima hadiah dari Ayah, kita mengucapkan ...", "Maaf", "Terima kasih", "Permisi", "Tolong", 1, "Kita mengucapkan terima kasih setelah menerima bantuan atau hadiah.")
    q(bi, SemesterType.GENAP, "Jika tidak sengaja menjatuhkan gelas teman, kita mengucapkan ...", "Terima kasih", "Maaf", "Halo", "Bagus", 1, "Mengucapkan maaf adalah sikap santun saat berbuat salah.")
    q(bi, SemesterType.GENAP, "Awal kalimat berita harus ditulis dengan huruf ...", "Kecil semua", "Kapital", "Miring", "Angka", 1, "Awal kalimat selalu memakai huruf kapital.")
    q(bi, SemesterType.GENAP, "Susunan kata yang tepat adalah: 'buku - membaca - Kiki' menjadi ...", "Buku membaca Kiki", "Kiki membaca buku", "Membaca Kiki buku", "Kiki buku membaca", 1, "Kalimat berpola benar: Kiki membaca buku.")
    q(bi, SemesterType.GENAP, "Tanda baca yang tepat di akhir kalimat 'Ibu memasak nasi.' adalah ...", "Titik (.)", "Tanda tanya (?)", "Tanda seru (!)", "Koma (,)", 0, "Kalimat berita diakhiri tanda titik.")
    q(bi, SemesterType.GENAP, "Lawan kata dari 'besar' adalah ...", "Tinggi", "Kecil", "Panjang", "Berat", 1, "Lawan kata besar adalah kecil.")
    q(bi, SemesterType.GENAP, "Kata tanya 'Siapa' digunakan untuk menanyakan ...", "Tempat", "Orang", "Jumlah", "Waktu", 1, "Kata tanya siapa menanyakan nama atau pelaku orang.")
    q(bi, SemesterType.GENAP, "Cerita 'Kancil dan Buaya' termasuk jenis cerita ...", "Berita", "Dongeng fabel", "Resep", "Jadwal", 1, "Cerita tentang tokoh hewan disebut fabel.")
    q(bi, SemesterType.GENAP, "Sinonim kata 'senang' adalah ...", "Sedih", "Gembira", "Marah", "Takut", 1, "Senang sama artinya dengan gembira.")
    q(bi, SemesterType.GENAP, "Tempat siswa meminjam banyak buku bacaan di sekolah adalah ...", "Kantin", "Perpustakaan", "Lapangan", "UKS", 1, "Perpustakaan adalah ruang koleksi buku bacaan.")
    q(bi, SemesterType.GENAP, "Jika melewati orang yang lebih tua duduk di teras, kita mengucapkan ...", "Permisi", "Minggir", "Cepat", "Diam", 0, "'Permisi' adalah kata sopan saat melintas di depan orang lain.")

    // 2. BAHASA INGGRIS KELAS 1 (13 Ganjil + 12 Genap = 25)
    val en = SubjectCatalog.BAHASA_INGGRIS
    q(en, SemesterType.GANJIL, "Sapaan 'Selamat pagi' dalam Bahasa Inggris adalah ...", "Good night", "Good morning", "Good bye", "Good evening", 1, "My Next Words Grade 1: Good morning = Selamat pagi.")
    q(en, SemesterType.GANJIL, "Arti dari ungkapan 'Good bye' adalah ...", "Selamat pagi", "Selamat tinggal", "Apa kabar", "Terima kasih", 1, "Good bye berarti selamat tinggal / sampai jumpa.")
    q(en, SemesterType.GANJIL, "Bahasa Inggris dari angka 3 adalah ...", "Two", "Three", "Four", "Five", 1, "One (1), Two (2), Three (3), Four (4).")
    q(en, SemesterType.GANJIL, "Angka setelah 'Six' (6) adalah ...", "Five", "Seven", "Eight", "Nine", 1, "Setelah angka enam (six) adalah tujuh (seven).")
    q(en, SemesterType.GANJIL, "Bahasa Inggris dari angka 10 adalah ...", "Eight", "Nine", "Ten", "One", 2, "Ten berarti sepuluh.")
    q(en, SemesterType.GANJIL, "Untuk menjawab pertanyaan 'What is your name?', kita ucapkan ...", "I am fine", "My name is Kiki", "Good afternoon", "Thank you", 1, "Menjawab nama dengan 'My name is ...'.")
    q(en, SemesterType.GANJIL, "Arti kalimat 'How are you?' adalah ...", "Siapa namamu?", "Apa kabarmu?", "Berapa umurmu?", "Dari mana asalmu?", 1, "How are you menanyakan kabar.")
    q(en, SemesterType.GANJIL, "Benda untuk menulis disebut 'Pencil', artinya ...", "Buku", "Pensil", "Penghapus", "Tas", 1, "Pencil artinya pensil.")
    q(en, SemesterType.GANJIL, "Bahasa Inggris dari 'buku' adalah ...", "Bag", "Book", "Ruler", "Pen", 1, "Book artinya buku.")
    q(en, SemesterType.GANJIL, "Arti kata 'Thank you' adalah ...", "Sama-sama", "Terima kasih", "Permisi", "Maaf", 1, "Thank you artinya terima kasih.")
    q(en, SemesterType.GANJIL, "Jika ada 5 apel, kita sebut ...", "Four apples", "Five apples", "Six apples", "Ten apples", 1, "Lima dalam Bahasa Inggris adalah five.")
    q(en, SemesterType.GANJIL, "Sapaan di siang hari setelah pukul 12.00 adalah ...", "Good morning", "Good afternoon", "Good night", "Hello", 1, "Good afternoon dipakai pada siang hingga sore hari.")
    q(en, SemesterType.GANJIL, "Bahasa Inggris dari angka 1 adalah ...", "One", "Two", "Zero", "Three", 0, "One artinya satu.")
    q(en, SemesterType.GENAP, "Warna 'Red' dalam Bahasa Indonesia berarti ...", "Biru", "Merah", "Kuning", "Hijau", 1, "Red = merah, Blue = biru, Yellow = kuning.")
    q(en, SemesterType.GENAP, "Warna daun segar di pohon adalah 'Green', yaitu ...", "Putih", "Hitam", "Hijau", "Ungu", 2, "Green berarti hijau.")
    q(en, SemesterType.GENAP, "Bahasa Inggris dari buah 'pisang' adalah ...", "Apple", "Banana", "Mango", "Orange", 1, "Banana artinya pisang.")
    q(en, SemesterType.GENAP, "Arti kata 'Father' dalam keluarga adalah ...", "Ibu", "Ayah", "Kakak", "Adik", 1, "Father = ayah, Mother = ibu.")
    q(en, SemesterType.GENAP, "Bahasa Inggris untuk 'Ibu' adalah ...", "Sister", "Brother", "Mother", "Grandma", 2, "Mother artinya ibu.")
    q(en, SemesterType.GENAP, "Warna bendera Indonesia adalah ...", "Red and Blue", "Red and White", "Green and Yellow", "Black and White", 1, "Merah Putih = Red and White.")
    q(en, SemesterType.GENAP, "Buah 'Watermelon' artinya ...", "Jeruk", "Semangka", "Anggur", "Mangga", 1, "Watermelon artinya semangka.")
    q(en, SemesterType.GENAP, "'Blue' adalah warna ...", "Kuning", "Biru", "Cokelat", "Merah muda", 1, "Blue artinya biru.")
    q(en, SemesterType.GENAP, "Saudara laki-laki disebut ...", "Sister", "Mother", "Brother", "Aunt", 2, "Brother artinya saudara laki-laki.")
    q(en, SemesterType.GENAP, "Saudara perempuan disebut ...", "Brother", "Father", "Sister", "Uncle", 2, "Sister artinya saudara perempuan.")
    q(en, SemesterType.GENAP, "Kalimat 'I like mango' artinya ...", "Saya benci mangga", "Saya suka mangga", "Saya makan apel", "Ini jeruk", 1, "'I like ...' berarti saya suka.")
    q(en, SemesterType.GENAP, "Warna langit malam yang gelap adalah ...", "White", "Black", "Yellow", "Pink", 1, "Black artinya hitam.")

    // 3. BAHASA JAWA KELAS 1 (13 Ganjil + 12 Genap = 25)
    val bj = SubjectCatalog.BAHASA_JAWA
    q(bj, SemesterType.GANJIL, "Basa Jawa ngoko kanggo tembung 'mata' yaiku ...", "Kuping", "Mripat", "Irung", "Sikil", 1, "Mulok Basa Jawa Jatim: mata diarani mripat.")
    q(bj, SemesterType.GANJIL, "Perangan awak kanggo ngrungokake swara yaiku ...", "Irung", "Kuping", "Tangan", "Untu", 1, "Kuping (telinga) fungsine kanggo ngrungokake.")
    q(bj, SemesterType.GANJIL, "Tegese tembung 'irung' yaiku ...", "Mulut", "Hidung", "Kepala", "Kaki", 1, "Irung tegese hidung.")
    q(bj, SemesterType.GANJIL, "Tembung 'sirah' ing basa Indonesia tegese ...", "Tangan", "Kepala", "Perut", "Lutut", 1, "Sirah artinya kepala.")
    q(bj, SemesterType.GANJIL, "Kanggo mlaku lan mlayu kita nganggo ...", "Tangan", "Sikil", "Kuping", "Mripat", 1, "Sikil artinya kaki.")
    q(bj, SemesterType.GANJIL, "Sapaan 'Selamat pagi' ing basa Jawa alus yaiku ...", "Sugeng dalu", "Sugeng enjang", "Sugeng siyang", "Sugeng sonten", 1, "Sugeng enjang artinya selamat pagi.")
    q(bj, SemesterType.GANJIL, "Yen diwenehi jajan dening Ibu kita ngucapake ...", "Nyuwun sewu", "Matur nuwun", "Monggo", "Dadah", 1, "Matur nuwun artinya terima kasih.")
    q(bj, SemesterType.GANJIL, "Tembang dolanan anak Jawa Timur sing terkenal yaiku ...", "Cublak-Cublak Suweng", "Indonesia Raya", "Garuda Pancasila", "Hari Merdeka", 0, "Cublak-Cublak Suweng yaiku tembang dolanan tradisional Jawa.")
    q(bj, SemesterType.GANJIL, "Perangan awak kanggo nyekel potelot (pensil) yaiku ...", "Sikil", "Tangan", "Irung", "Rambut", 1, "Tangan kanggo nyekel benda.")
    q(bj, SemesterType.GANJIL, "Gigi ing basa Jawa ngoko diarani ...", "Lambe", "Untu", "Ilat", "Pipi", 1, "Untu artinya gigi.")
    q(bj, SemesterType.GANJIL, "Angka siji (1), loro (2), telu (3), banjur angka ...", "Lima", "Papat", "Enem", "Wolu", 1, "Urutan angka Jawa: siji, loro, telu, papat (4).")
    q(bj, SemesterType.GANJIL, "Angka lima ing basa Jawa yaiku ...", "Pitu", "Lima", "Sanga", "Sepuluh", 1, "5 dalam basa Jawa adalah lima / gangsal.")
    q(bj, SemesterType.GANJIL, "Bapak lan Ibu iku kudu kita ...", "Jauhi", "Bekti lan kurmati", "Seneni", "Laliake", 1, "Anak kudu bekti lan ngajeni wong tuwa.")
    q(bj, SemesterType.GENAP, "Basa Jawane hewan 'ayam' yaiku ...", "Bebek", "Pitik", "Wedhus", "Sapi", 1, "Pitik artinya ayam.")
    q(bj, SemesterType.GENAP, "Kewan kang diarani 'iwak' uripe ana ing ...", "Wit", "Banyu", "Langit", "Lemah", 1, "Iwak (ikan) urip ing banyu (air).")
    q(bj, SemesterType.GENAP, "Swarane kewan wedhus (kambing) yaiku ...", "Meong", "Mbek-mbek", "Guk-guk", "Kwek-kwek", 1, "Wedhus muni mbek-mbek.")
    q(bj, SemesterType.GENAP, "Yen lewat ing ngarepe wong tuwa kita ngucapake ...", "Kula nuwun / Nyuwun sewu", "Ayo lunga", "Minggir", "Sugeng dalu", 0, "Nyuwun sewu minangka tandha tata krama.")
    q(bj, SemesterType.GENAP, "Tegese tembung 'kucing' ing basa Jawa yaiku ...", "Anjing", "Kucing", "Tikus", "Manuk", 1, "Kucing tetap disebut kucing.")
    q(bj, SemesterType.GENAP, "'Manuk' iku kewan sing bisa mabur nganggo ...", "Sikil", "Swiwi (sayap)", "Buntut", "Kuping", 1, "Manuk (burung) mabur nganggo swiwi.")
    q(bj, SemesterType.GENAP, "Sapaan wektu sore ing basa Jawa yaiku ...", "Sugeng enjang", "Sugeng sonten", "Sugeng dalu", "Sugeng siyang", 1, "Sonten artinya sore.")
    q(bj, SemesterType.GENAP, "Tembung 'banyu' tegese ing basa Indonesia yaiku ...", "Api", "Air", "Angin", "Tanah", 1, "Banyu tegese air.")
    q(bj, SemesterType.GENAP, "Panggonan kanggo sinau lan maca buku bebarengan karo kanca yaiku ...", "Pasar", "Sekolah", "Sawah", "Kali", 1, "Sekolah yaiku panggonan sinau.")
    q(bj, SemesterType.GENAP, "Yen nindakake salah marang adhik, kita kudu njaluk ...", "Hadiah", "Ngapura", "Duit", "Dolanan", 1, "Yen salah kudu njaluk ngapura (minta maaf).")
    q(bj, SemesterType.GENAP, "Srengenge metu ing wayah ...", "Bengi", "Esuk", "Tengah wengi", "Mendhung", 1, "Srengenge (matahari) metu ing wayah esuk.")
    q(bj, SemesterType.GENAP, "Kewan sing dawa tlalene lan awake gedhe banget yaiku ...", "Semut", "Gajah", "Cicak", "Tawon", 1, "Gajah duwe tlale (belalai) dawa.")

    // 4. MATEMATIKA KELAS 1 (13 Ganjil + 12 Genap = 25)
    val mtk = SubjectCatalog.MATEMATIKA
    q(mtk, SemesterType.GANJIL, "Lambang bilangan dari 'lima belas' adalah ...", "12", "15", "51", "10", 1, "Lima belas ditulis 15.")
    q(mtk, SemesterType.GANJIL, "Hasil dari 4 + 5 adalah ...", "8", "9", "10", "7", 1, "4 ditambah 5 sama dengan 9.")
    q(mtk, SemesterType.GANJIL, "Hasil dari 7 + 6 adalah ...", "12", "13", "14", "11", 1, "7 + 6 = 13.")
    q(mtk, SemesterType.GANJIL, "Ibu membeli 10 jeruk, dimakan 3 jeruk. Sisa jeruk ada ...", "6", "7", "8", "13", 1, "10 dikurangi 3 sama dengan 7.")
    q(mtk, SemesterType.GANJIL, "Bilangan yang terletak tepat di antara 11 dan 13 adalah ...", "10", "12", "14", "15", 1, "Urutan bilangan: 11, 12, 13.")
    q(mtk, SemesterType.GANJIL, "Perbandingan yang tepat antara 9 dan 6 adalah ...", "9 lebih sedikit dari 6", "9 lebih banyak dari 6", "9 sama dengan 6", "6 lebih banyak dari 9", 1, "9 lebih besar/banyak dibanding 6.")
    q(mtk, SemesterType.GANJIL, "Hasil dari 14 - 5 adalah ...", "8", "9", "10", "7", 1, "14 dikurang 5 = 9.")
    q(mtk, SemesterType.GANJIL, "Pada bilangan 18, angka yang menempati nilai tempat puluhan adalah ...", "8", "1", "0", "9", 1, "Pada 18: 1 adalah puluhan (10) dan 8 adalah satuan.")
    q(mtk, SemesterType.GANJIL, "Urutan bilangan dari yang paling kecil: 8, 3, 10, 5 adalah ...", "10, 8, 5, 3", "3, 5, 8, 10", "3, 8, 5, 10", "5, 3, 8, 10", 1, "Urutan naik dari terkecil: 3, 5, 8, 10.")
    q(mtk, SemesterType.GANJIL, "8 + ... = 12. Angka yang tepat mengisi titik-titik adalah ...", "3", "4", "5", "6", 1, "8 + 4 = 12.")
    q(mtk, SemesterType.GANJIL, "Kakak punya 9 kelereng dan adik punya 7 kelereng. Jumlah semuanya ...", "15", "16", "17", "14", 1, "9 + 7 = 16.")
    q(mtk, SemesterType.GANJIL, "Hasil dari 20 - 10 adalah ...", "5", "10", "15", "0", 1, "20 dikurangi 10 = 10.")
    q(mtk, SemesterType.GANJIL, "Ada 12 burung di pohon, lalu 4 burung terbang pergi. Sisa burung ...", "6", "8", "9", "16", 1, "12 - 4 = 8.")
    q(mtk, SemesterType.GENAP, "Bangun datar yang memiliki 3 sisi dan 3 sudut adalah ...", "Lingkaran", "Segitiga", "Persegi", "Persegi panjang", 1, "Segitiga mempunyai tepat 3 sisi.")
    q(mtk, SemesterType.GENAP, "Bentuk permukaan jam dinding bundar menyerupai bangun ...", "Segitiga", "Lingkaran", "Kubus", "Segi empat", 1, "Jam dinding bundar berbentuk lingkaran.")
    q(mtk, SemesterType.GENAP, "Bangun segi empat memiliki sisi sebanyak ...", "2", "3", "4", "5", 2, "Segi empat memiliki 4 sisi.")
    q(mtk, SemesterType.GENAP, "Alat ukur tidak baku menggunakan rentangan jari tangan disebut ...", "Meteran", "Jengkal", "Penggaris", "Timbangan", 1, "Rentangan ujung ibu jari ke kelingking disebut jengkal.")
    q(mtk, SemesterType.GENAP, "Manakah benda yang paling berat?", "Kapas", "Penghapus", "Meja kayu", "Selembar tisu", 2, "Meja kayu jauh lebih berat dibanding kapas, tisu, atau penghapus.")
    q(mtk, SemesterType.GENAP, "Kegiatan sarapan pagi biasa dilakukan pada waktu ...", "Malam hari", "Pagi hari", "Tengah malam", "Sore hari", 1, "Sarapan dilakukan pada pagi hari.")
    q(mtk, SemesterType.GENAP, "Lanjutkan pola gambar berikut: Bulat, Kotak, Bulat, Kotak, ...", "Segitiga", "Bulat", "Kotak", "Bintang", 1, "Polanya selang-seling Bulat-Kotak, jadi berikutnya Bulat.")
    q(mtk, SemesterType.GENAP, "Pintu kelas umumnya berbentuk bangun datar ...", "Lingkaran", "Segitiga", "Segi empat", "Trapesium", 2, "Pintu berbentuk persegi panjang (segi empat).")
    q(mtk, SemesterType.GENAP, "Lanjutkan pola bilangan loncat 2: 2, 4, 6, ..., 10.", "7", "8", "9", "11", 1, "Loncat 2 setelah 6 adalah 6 + 2 = 8.")
    q(mtk, SemesterType.GENAP, "Jika panjang buku 2 jengkal dan meja 6 jengkal, benda yang lebih pendek adalah ...", "Meja", "Buku", "Sama panjang", "Tidak dapat diukur", 1, "2 jengkal lebih pendek daripada 6 jengkal.")
    q(mtk, SemesterType.GENAP, "Benda berbentuk bangun ruang bola adalah ...", "Kotak susu", "Bola sepak", "Pensil", "Penghapus papan", 1, "Bola sepak berbentuk bangun ruang bola.")
    q(mtk, SemesterType.GENAP, "Satu minggu terdiri dari ... hari.", "5", "6", "7", "10", 2, "Senin sampai Minggu berjumlah 7 hari.")

    // 5. PJOK KELAS 1 (13 Ganjil + 12 Genap = 25)
    val pjok = SubjectCatalog.PJOK
    q(pjok, SemesterType.GANJIL, "Gerak berpindah tempat seperti berjalan dan berlari disebut gerak ...", "Non-lokomotor", "Lokomotor", "Diam", "Tidur", 1, "PJOK Kelas I: gerak berpindah tempat disebut lokomotor.")
    q(pjok, SemesterType.GANJIL, "Sikap punggung yang benar saat duduk belajar adalah ...", "Membungkuk", "Tegak", "Miring kiri", "Merunduk", 1, "Duduk tegak menjaga kesehatan tulang belakang.")
    q(pjok, SemesterType.GANJIL, "Saat berjalan ke depan, pandangan mata mengarah ke ...", "Bawah sepatu", "Depan", "Belakang", "Atas langit", 1, "Pandangan ke depan mencegah tersandung.")
    q(pjok, SemesterType.GANJIL, "Sebelum berolahraga sebaiknya kita melakukan ...", "Tidur siang", "Pemanasan", "Makan berat", "Minum es", 1, "Pemanasan melemaskan otot agar tidak cedera.")
    q(pjok, SemesterType.GANJIL, "Contoh hewan yang bergerak dengan cara melompat adalah ...", "Ular", "Katak", "Ikan", "Siput", 1, "Katak bergerak melompat.")
    q(pjok, SemesterType.GANJIL, "Saat berlari, gerakan ayunan tangan harus berlawanan dengan langkah ...", "Kepala", "Kaki", "Bahu", "Perut", 1, "Kaki kiri maju bersama ayunan tangan kanan agar seimbang.")
    q(pjok, SemesterType.GANJIL, "Berjalan di atas garis lurus melatih ...", "Mengantuk", "Keseimbangan", "Kemarahan", "Suara", 1, "Berjalan lurus mengikuti garis melatih keseimbangan tubuh.")
    q(pjok, SemesterType.GANJIL, "Pakaian yang cocok dipakai saat berolahraga di halaman adalah ...", "Jas hujan", "Kaos dan celana olahraga", "Baju tidur", "Jaket tebal", 1, "Pakaian olahraga menyerap keringat dan memudahkan gerak.")
    q(pjok, SemesterType.GANJIL, "Bagian tubuh yang menumpu saat kita berdiri adalah ...", "Tangan", "Telapak kaki", "Lutut", "Siku", 1, "Kita berdiri bertumpu pada telapak kaki.")
    q(pjok, SemesterType.GANJIL, "Gerak melompat menggunakan tolakan kaki ...", "Satu atau dua kaki", "Tangan", "Kepala", "Punggung", 0, "Lompat dan loncat menggunakan tolakan kaki.")
    q(pjok, SemesterType.GANJIL, "Setelah selesai berolahraga dan berkeringat banyak, kita dianjurkan minum ...", "Soda dingin", "Air putih bersih", "Sirup kental", "Kopi", 1, "Air putih mengganti cairan tubuh yang hilang.")
    q(pjok, SemesterType.GANJIL, "Olahraga secara rutin membuat tubuh menjadi ...", "Lemas", "Sehat dan bugar", "Mengantuk", "Sakit", 1, "Olahraga meningkatkan kebugaran jasmani.")
    q(pjok, SemesterType.GANJIL, "Saat berdiri sikap sempurna, kedua tangan berada lurus di ...", "Atas kepala", "Samping badan", "Belakang punggung", "Depan muka", 1, "Sikap tegap menempatkan tangan di samping paha.")
    q(pjok, SemesterType.GENAP, "Gerakan membungkuk dan memutar pinggang di tempat disebut gerak ...", "Lokomotor", "Non-lokomotor", "Terbang", "Berenang", 1, "Gerak tidak berpindah tempat disebut non-lokomotor.")
    q(pjok, SemesterType.GENAP, "Berdiri dengan satu kaki menirukan burung bangau melatih ...", "Kekuatan jari", "Keseimbangan", "Kecepatan lari", "Pendengaran", 1, "Sikap bangau satu kaki melatih keseimbangan.")
    q(pjok, SemesterType.GENAP, "Melempar dan menangkap bola memakai tangan termasuk gerak ...", "Diam", "Manipulatif", "Tidur", "Melamun", 1, "Gerak memakai alat seperti bola disebut manipulatif.")
    q(pjok, SemesterType.GENAP, "Menangkap bola kecil paling aman dilakukan dengan ...", "Satu jari", "Kedua telapak tangan", "Kaki", "Kepala", 1, "Dua tangan menangkap bola lebih stabil dan aman.")
    q(pjok, SemesterType.GENAP, "Membersihkan kuku tangan dan kaki secara rutin berguna untuk mencegah ...", "Pintar", "Kuman penyakit", "Tinggi badan", "Lapar", 1, "Kuku kotor dapat menjadi sarang kuman.")
    q(pjok, SemesterType.GENAP, "Menggosok gigi minimal dilakukan dua kali sehari, terutama setelah sarapan dan ...", "Sebelum tidur malam", "Saat bermain", "Saat berlari", "Di kelas", 0, "Menggosok gigi sebelum tidur menjaga gigi tidak berlubang.")
    q(pjok, SemesterType.GENAP, "Bermain bersama teman di halaman harus bersikap ...", "Curang", "Jujur dan sportif", "Kasar", "Egois", 1, "Sportivitas dan kejujuran membuat permainan menyenangkan.")
    q(pjok, SemesterType.GENAP, "Berjalan mengikuti irama ketukan tepuk tangan melatih ...", "Senam irama", "Tidur siang", "Menulis", "Melukis", 0, "Gerak sesuai irama musik/tepuk tangan termasuk aktivitas berirama.")
    q(pjok, SemesterType.GENAP, "Saat mencuci tangan yang bersih, kita menggunakan air mengalir dan ...", "Pasir", "Sabun", "Minyak", "Kapur", 1, "Sabun membersihkan kuman dan kotoran dari tangan.")
    q(pjok, SemesterType.GENAP, "Peralatan permainan bulu tangkis yang dipukul adalah ...", "Bola basket", "Kok (shuttlecock)", "Batu", "Kelereng", 1, "Bulu tangkis memukul kok menggunakan raket.")
    q(pjok, SemesterType.GENAP, "Agar tidak haus dan lemas, kita minum air putih bersih sebanyak ... gelas sehari.", "1 gelas", "6 sampai 8 gelas", "Setengah gelas", "Tidak perlu", 1, "Anak SD dianjurkan minum 6–8 gelas air putih per hari.")
    q(pjok, SemesterType.GENAP, "Kegiatan pendinginan setelah berlari dilakukan dengan berjalan santai dan ...", "Berteriak", "Menarik napas pelan", "Melompat tinggi", "Langsung tidur", 1, "Pendinginan menormalkan detak jantung dan pernapasan.")

    // 6. SENI RUPA KELAS 1 (13 Ganjil + 12 Genap = 25)
    val sr = SubjectCatalog.SENI_RUPA
    q(sr, SemesterType.GANJIL, "Unsur paling dasar untuk memulai menggambar adalah ...", "Suara", "Titik dan garis", "Lagu", "Tarian", 1, "Seni Rupa Kelas I: semua gambar dimulai dari titik dan garis.")
    q(sr, SemesterType.GANJIL, "Garis yang berbentuk naik-turun runcing seperti puncak gunung disebut garis ...", "Lurus", "Zig-zag", "Lengkung", "Putus-putus", 1, "Garis zig-zag berbentuk patah-patah runcing.")
    q(sr, SemesterType.GANJIL, "Bentuk dasar yang cocok untuk menggambar roda sepeda adalah ...", "Segitiga", "Lingkaran", "Persegi", "Trapesium", 1, "Roda berbentuk lingkaran.")
    q(sr, SemesterType.GANJIL, "Untuk menggambar atap rumah tradisional sederhana, kita sering memakai bentuk ...", "Lingkaran", "Segitiga", "Oval", "Bintang", 1, "Atap rumah tampak depan berbentuk segitiga.")
    q(sr, SemesterType.GANJIL, "Garis melengkung warna-warni di langit setelah hujan menyerupai gambar ...", "Meja", "Pelangi", "Tangga", "Buku", 1, "Pelangi terbentuk dari garis lengkung.")
    q(sr, SemesterType.GANJIL, "Alat mewarnai kering yang terbuat dari lilin warna disebut ...", "Cat air", "Krayon", "Kuas", "Palet", 1, "Krayon terbuat dari lilin berwarna.")
    q(sr, SemesterType.GANJIL, "Bentuk ubin lantai dan jendela kamar biasanya berupa bangun ...", "Segitiga", "Segi empat", "Lingkaran", "Kerucut", 1, "Ubin dan jendela umumnya berbentuk segi empat.")
    q(sr, SemesterType.GANJIL, "Garis yang memanjang dari kiri ke kanan secara datar disebut garis ...", "Vertikal (tegak)", "Horizontal (mendatar)", "Spiral", "Acak", 1, "Garis mendatar kiri-kanan disebut horizontal.")
    q(sr, SemesterType.GANJIL, "Benda alam yang cocok digambar dengan bentuk lingkaran adalah ...", "Penggaris", "Matahari", "Pintu", "Pensil", 1, "Matahari digambar berbentuk lingkaran.")
    q(sr, SemesterType.GANJIL, "Membuat gambar harus dilakukan dengan teliti di atas media ...", "Dinding kelas", "Buku gambar / kertas", "Meja makan", "Lantai", 1, "Buku gambar adalah media resmi menggambar.")
    q(sr, SemesterType.GANJIL, "Alat untuk menajamkan pensil warna kayu yang tumpul adalah ...", "Gunting", "Rautan", "Lem", "Penghapus", 1, "Rautan digunakan untuk meruncingkan pensil.")
    q(sr, SemesterType.GANJIL, "Garis tegak lurus dari atas ke bawah disebut garis ...", "Horizontal", "Vertikal", "Lengkung", "Bergelombang", 1, "Garis tegak dari atas ke bawah disebut vertikal.")
    q(sr, SemesterType.GANJIL, "Karya gambar termasuk karya seni yang dinikmati dengan indra ...", "Telinga", "Mata", "Hidung", "Lidah", 1, "Seni rupa adalah karya visual yang dinikmati oleh mata.")
    q(sr, SemesterType.GENAP, "Tiga warna pokok (Warna Primer) adalah ...", "Hijau, Ungu, Cokelat", "Merah, Kuning, Biru", "Hitam, Putih, Abu-abu", "Pink, Emas, Perak", 1, "Warna Primer ada 3: Merah, Kuning, dan Biru.")
    q(sr, SemesterType.GENAP, "Warna daun segar pada pohon yang sehat umumnya adalah ...", "Ungu", "Hijau", "Hitam", "Abu-abu", 1, "Daun sehat berwarna hijau.")
    q(sr, SemesterType.GENAP, "Karya seni yang dibuat dengan menempel sobekan kertas warna atau daun kering disebut ...", "Lukisan", "Kolase", "Patung", "Anyaman", 1, "Kolase adalah teknik menempel bahan pada pola gambar.")
    q(sr, SemesterType.GENAP, "Bahan untuk merekatkan kertas saat membuat kolase adalah ...", "Air putih", "Lem kertas", "Pasir", "Gunting", 1, "Lem digunakan untuk menempelkan potongan kolase.")
    q(sr, SemesterType.GENAP, "Permukaan cermin kaca saat diraba terasa ...", "Kasar", "Halus dan licin", "Tajam", "Berbulu", 1, "Cermin bertekstur halus dan licin.")
    q(sr, SemesterType.GENAP, "Permukaan kulit batang pohon atau batu bata terasa ...", "Halus", "Kasar", "Licin", "Empuk", 1, "Batang pohon memiliki tekstur kasar.")
    q(sr, SemesterType.GENAP, "Alat untuk menggunting pola kertas lipat dengan hati-hati adalah ...", "Penggaris", "Gunting kertas", "Kuas", "Palet", 1, "Gunting memotong kertas mengikuti garis pola.")
    q(sr, SemesterType.GENAP, "Warna cerah yang melambangkan buah pisang matang adalah ...", "Biru", "Kuning", "Hitam", "Ungu", 1, "Pisang matang berwarna kuning.")
    q(sr, SemesterType.GENAP, "Karya melipat kertas menjadi bentuk perahu atau burung disebut ...", "Membatik", "Origami", "Memahat", "Mengukir", 1, "Seni melipat kertas disebut origami.")
    q(sr, SemesterType.GENAP, "Alat untuk merapikan warna cair dari cat air di atas kertas adalah ...", "Rautan", "Kuas", "Penghapus", "Palu", 1, "Kuas dipakai untuk menyapukan cat air.")
    q(sr, SemesterType.GENAP, "Wadah tempat mencampur warna cat air disebut ...", "Gelas", "Palet", "Kotak pensil", "Tas", 1, "Palet digunakan pelukis untuk menaruh dan mencampur cat.")
    q(sr, SemesterType.GENAP, "Setelah selesai berkarya gunting dan lem di rumah, kita wajib ...", "Membiarkan berantakan", "Merapikan dan cuci tangan", "Membuang buku", "Tidur langsung", 1, "Merapikan alat dan mencuci tangan adalah kebiasaan tertib.")

    // 7. PENDIDIKAN AGAMA & BUDI PEKERTI KELAS 1 (13 Ganjil + 12 Genap = 25)
    val ag = SubjectCatalog.AGAMA
    q(ag, SemesterType.GANJIL, "Sebelum memulai belajar di rumah, anak saleh hendaknya membaca ...", "Komik", "Doa belajar", "Pengumuman", "Iklan", 1, "Berdoa memohon ilmu yang bermanfaat kepada Tuhan.")
    q(ag, SemesterType.GANJIL, "Yang menciptakan langit, bumi, tumbuhan, dan diri kita adalah ...", "Manusia", "Tuhan Yang Maha Esa", "Mesin", "Robot", 1, "Tuhan adalah Pencipta seluruh alam semesta.")
    q(ag, SemesterType.GANJIL, "Mata untuk melihat dan telinga untuk mendengar adalah nikmat yang harus kita ...", "Keluhkan", "Syukuri", "Lupakan", "Sembunyikan", 1, "Bersyukur adalah wujud terima kasih kepada Tuhan.")
    q(ag, SemesterType.GANJIL, "Saat berbicara dengan Ayah dan Ibu di rumah, kita menggunakan suara yang ...", "Kasar dan keras", "Lembut dan sopan", "Membentak", "Mengejek", 1, "Tutur kata lembut tanda berbakti kepada orang tua.")
    q(ag, SemesterType.GANJIL, "Ketika hendak keluar rumah untuk bermain atau ke sekolah, kita harus ...", "Pergi diam-diam", "Pamit dan mengucap salam", "Lari cepat", "Marah", 1, "Pamit dan mengucap salam membuat orang tua tenang.")
    q(ag, SemesterType.GANJIL, "Setelah selesai makan bersama keluarga, kita mengucapkan ...", "Doa syukur sesudah makan", "Mengeluh", "Membuang sisa nasi", "Tidur", 0, "Berdoa sesudah makan sebagai rasa syukur atas rezeki.")
    q(ag, SemesterType.GANJIL, "Jika melihat Ibu kelelahan merapikan rumah, sikap anak yang baik adalah ...", "Menonton TV saja", "Ikut membantu dengan senang hati", "Pergi keluar", "Mengotori lantai", 1, "Membantu orang tua adalah akhlak terpuji.")
    q(ag, SemesterType.GANJIL, "Anak yang selalu berterima kasih atas kebaikan orang lain menunjukkan sikap ...", "Sombong", "Tahu berterima kasih dan santun", "Iri", "Pemalas", 1, "Mengucapkan terima kasih adalah akhlak mulia.")
    q(ag, SemesterType.GANJIL, "Kebersihan badan dan pakaian adalah tanda anak yang mencintai ...", "Kotoran", "Kesucian dan kerapian", "Kemalasan", "Kekacauan", 1, "Agama mengajarkan menjaga kebersihan diri dan lingkungan.")
    q(ag, SemesterType.GANJIL, "Sebelum makan, mencuci tangan dan berdoa membuat makanan menjadi ...", "Kotor", "Berkah dan sehat", "Hambar", "Pahit", 1, "Mencuci tangan mencegah kuman, berdoa memohon berkah.")
    q(ag, SemesterType.GANJIL, "Menyayangi adik yang masih kecil dapat ditunjukkan dengan cara ...", "Merebut mainannya", "Mengalah dan bermain bersama", "Mengejeknya", "Memukulnya", 1, "Kakak yang baik menyayangi dan melindungi adiknya.")
    q(ag, SemesterType.GANJIL, "Membaca kitab suci dan rajin beribadah merupakan pengamalan sikap ...", "Pemarah", "Taat kepada Tuhan", "Pelupa", "Curang", 1, "Beribadah adalah bukti ketaatan kepada Tuhan.")
    q(ag, SemesterType.GANJIL, "Bila melihat teman terjatuh di halaman, sikap kita adalah ...", "Menertawakan", "Segera menolongnya", "Membiarkan", "Meninggalkan", 1, "Menolong sesama dalam kesulitan adalah perbuatan mulia.")
    q(ag, SemesterType.GENAP, "Berkata dan bertindak sesuai kenyataan yang sebenarnya disebut sikap ...", "Curang", "Jujur", "Bohong", "Iri", 1, "Jujur berarti berkata benar sesuai fakta.")
    q(ag, SemesterType.GENAP, "Merawat tanaman di halaman dengan menyiramnya setiap sore berarti menyayangi ...", "Batu", "Ciptaan Tuhan", "Plastik", "Sampah", 1, "Tumbuhan adalah makhluk ciptaan Tuhan yang perlu dirawat.")
    q(ag, SemesterType.GENAP, "Jika memelihara kucing atau burung di rumah, kita wajib memberi ...", "Makan dan minum teratur", "Membiarkannya lapar", "Menyakitinya", "Mengurung tanpa udara", 0, "Hewan peliharaan berhak dirawat dan diberi makan.")
    q(ag, SemesterType.GENAP, "Ketika teman berbuat salah lalu meminta maaf, sikap kita sebaiknya ...", "Membenci selamanya", "Memaafkan dengan tulus", "Membalas mengejek", "Marah terus", 1, "Sikap pemaaf menjaga persahabatan tetap rukun.")
    q(ag, SemesterType.GENAP, "Membuang sampah bungkus makanan ke tempat sampah termasuk menjaga ...", "Kebersihan lingkungan", "Kebisingan", "Kemalasan", "Keborosan", 0, "Menjaga kebersihan lingkungan adalah wujud syukur.")
    q(ag, SemesterType.GENAP, "Jika berjanji kepada Ayah akan belajar jam 4 sore, kita harus ...", "Melupakannya", "Menepati janji tepat waktu", "Main game terus", "Beralasan tidur", 1, "Menepati janji adalah tanda anak yang dapat dipercaya.")
    q(ag, SemesterType.GENAP, "Membagi kue bekal kepada teman yang lupa membawa bekal adalah contoh sikap ...", "Pelit", "Dermawan / suka berbagi", "Sombong", "Kasar", 1, "Berbagi kepada teman mendatangkan kasih sayang.")
    q(ag, SemesterType.GENAP, "Ketika orang tua sedang memberi nasihat, kita harus ...", "Menutup telinga", "Mendengarkan dengan hormat", "Berlari pergi", "Memotong pembicaraan", 1, "Mendengarkan nasihat orang tua tanda anak berbakti.")
    q(ag, SemesterType.GENAP, "Menghormati guru di sekolah seperti menghormati orang tua kita sendiri adalah sikap ...", "Tercela", "Terpuji", "Rugi", "Sia-sia", 1, "Guru membimbing kita dengan sabar sehingga wajib dihormati.")
    q(ag, SemesterType.GENAP, "Tidak mengambil barang milik teman tanpa izin adalah ciri anak yang ...", "Serakah", "Jujur dan amanah", "Ceroboh", "Nakal", 1, "Mengambil tanpa izin dilarang agama.")
    q(ag, SemesterType.GENAP, "Bersikap ramah dan tersenyum saat bertemu tetangga mempererat ...", "Permusuhan", "Persaudaraan", "Kesedihan", "Pertengkaran", 1, "Senyum dan ramah menciptakan kerukunan.")
    q(ag, SemesterType.GENAP, "Setelah bermain di kamar, kita merapikan mainan sendiri sebagai latihan hidup ...", "Malas", "Mandiri", "Manja", "Kotor", 1, "Mandiri berarti mengerjakan sendiri hal yang sudah mampu dilakukan.")

    // 8. PENDIDIKAN PANCASILA KELAS 1 (13 Ganjil + 12 Genap = 25)
    val pp = SubjectCatalog.PANCASILA
    q(pp, SemesterType.GANJIL, "Warna bendera negara Republik Indonesia adalah ...", "Biru Putih", "Merah Putih", "Hijau Kuning", "Merah Kuning", 1, "Pendidikan Pancasila Kelas I: bendera kita Sang Saka Merah Putih.")
    q(pp, SemesterType.GANJIL, "Lambang negara Indonesia adalah ...", "Elang Jawa", "Burung Garuda Pancasila", "Singa", "Merpati", 1, "Lambang negara Indonesia adalah Garuda Pancasila.")
    q(pp, SemesterType.GANJIL, "Lagu kebangsaan negara Indonesia berjudul ...", "Halo-Halo Bandung", "Indonesia Raya", "Garuda Pancasila", "Bagimu Negeri", 1, "Lagu kebangsaan kita adalah Indonesia Raya ciptaan W.R. Supratman.")
    q(pp, SemesterType.GANJIL, "Bunyi sila pertama Pancasila adalah ...", "Persatuan Indonesia", "Ketuhanan Yang Maha Esa", "Keadilan Sosial", "Kemanusiaan", 1, "Sila 1: Ketuhanan Yang Maha Esa.")
    q(pp, SemesterType.GANJIL, "Lambang sila pertama Pancasila adalah ...", "Rantai", "Bintang Emas", "Pohon Beringin", "Padi dan Kapas", 1, "Sila 1 dilambangkan dengan Bintang Emas.")
    q(pp, SemesterType.GANJIL, "Lambang sila kedua Pancasila adalah ...", "Bintang", "Rantai Emas", "Kepala Banteng", "Pohon Beringin", 1, "Sila 2 (Kemanusiaan yang Adil dan Beradab) dilambangkan Rantai.")
    q(pp, SemesterType.GANJIL, "Pohon Beringin adalah lambang Pancasila sila ke-...", "1", "2", "3", "4", 2, "Sila ke-3 (Persatuan Indonesia) dilambangkan Pohon Beringin.")
    q(pp, SemesterType.GANJIL, "Kepala Banteng merupakan lambang Pancasila sila ke-...", "2", "3", "4", "5", 2, "Sila ke-4 dilambangkan Kepala Banteng.")
    q(pp, SemesterType.GANJIL, "Lambang sila kelima Pancasila adalah ...", "Bintang", "Padi dan Kapas", "Rantai", "Beringin", 1, "Sila ke-5 dilambangkan Padi dan Kapas.")
    q(pp, SemesterType.GANJIL, "Jumlah sila dalam Pancasila ada ...", "3", "4", "5", "6", 2, "Panca artinya lima; Pancasila berisi 5 sila.")
    q(pp, SemesterType.GANJIL, "Menaati aturan jam tidur malam di rumah membuat pagi hari terasa ...", "Mengantuk berat", "Segar dan semangat", "Terlambat", "Lemas", 1, "Tidur teratur menjaga badan segar saat bangun.")
    q(pp, SemesterType.GANJIL, "Saat hendak pergi bermain ke rumah teman, kita wajib ...", "Pergi diam-diam", "Meminta izin orang tua", "Melompat pagar", "Menangis", 1, "Meminta izin adalah aturan penting di rumah.")
    q(pp, SemesterType.GANJIL, "Sepatu setelah dipakai pulang sekolah sebaiknya diletakkan di ...", "Atas meja", "Rak sepatu", "Tempat tidur", "Dapur", 1, "Menaruh sepatu di rak menjaga rumah tetap rapi.")
    q(pp, SemesterType.GENAP, "Walaupun adik suka menggambar dan kakak suka bermain bola, mereka harus hidup ...", "Bertengkar", "Rukun dan saling menghargai", "Bermusuhan", "Mengejek", 1, "Perbedaan kegemaran tidak menghalangi kerukunan keluarga.")
    q(pp, SemesterType.GENAP, "Membersihkan ruang tamu bersama keluarga di hari Minggu adalah contoh ...", "Kemalasan", "Gotong royong", "Persaingan", "Pertengkaran", 1, "Bekerja bersama-sama disebut gotong royong.")
    q(pp, SemesterType.GENAP, "Pekerjaan rumah yang dikerjakan bersama-sama akan terasa ...", "Lebih berat", "Lebih ringan dan cepat selesai", "Lama sekali", "Membosankan", 1, "Gotong royong meringankan pekerjaan berat.")
    q(pp, SemesterType.GENAP, "Semboyan persatuan bangsa Indonesia adalah ...", "Bersatu kita runtuh", "Bhinneka Tunggal Ika", "Maju tak gentar", "Tut Wuri Handayani", 1, "Bhinneka Tunggal Ika berarti berbeda-beda tetapi tetap satu.")
    q(pp, SemesterType.GENAP, "Jika ada teman yang berbeda suku atau warna kulit, sikap kita adalah ...", "Menjauhinya", "Berteman baik dengan semua", "Mengejeknya", "Memusuhinya", 1, "Pancasila mengajarkan persatuan tanpa membeda-bedakan.")
    q(pp, SemesterType.GENAP, "Contoh kegiatan menjaga kebersihan kelas adalah ...", "Membuang kertas sembarangan", "Melaksanakan piket kelas", "Mencoret tembok", "Menginjak meja", 1, "Piket kelas melatih tanggung jawab dan kebersamaan.")
    q(pp, SemesterType.GENAP, "Saat berdiskusi memilih tempat piknik keluarga, sikap yang sesuai Sila 4 adalah ...", "Memaksa kehendak", "Bermusyawarah dengan tenang", "Marah jika ditolak", "Diam saja lalu pergi", 1, "Musyawarah mencari kesepakatan bersama.")
    q(pp, SemesterType.GENAP, "Kewajiban seorang pelajar SD adalah ...", "Bermain sepanjang hari", "Belajar dengan rajin", "Tidur terus", "Membuat gaduh", 1, "Belajar giat merupakan kewajiban utama pelajar.")
    q(pp, SemesterType.GENAP, "Menyiram tanaman di taman rumah bersama Ibu mencerminkan cinta ...", "Kebersihan dan lingkungan", "Kotoran", "Kerusakan", "Kemalasan", 0, "Menjaga lingkungan sekitar membuat rumah asri.")
    q(pp, SemesterType.GENAP, "Saat lagu Indonesia Raya dinyanyikan dalam upacara, sikap kita adalah ...", "Berjalan-jalan", "Berdiri tegak dan khidmat", "Ngobrol", "Duduk santai", 1, "Sikap hormat pada lagu kebangsaan menunjukkan cinta tanah air.")
    q(pp, SemesterType.GENAP, "Membantu teman yang kesulitan membawa buku merupakan pengamalan sila ke-...", "1", "2", "4", "5", 1, "Tolong-menolong sesama manusia sesuai sila ke-2.")
    q(pp, SemesterType.GENAP, "Menghormati keberagaman agama teman saat mereka beribadah sesuai sila ke-...", "1", "3", "4", "5", 0, "Toleransi beragama sesuai dengan Ketuhanan Yang Maha Esa (Sila 1).")

    // 9. IPAS KELAS 1 (13 Ganjil + 12 Genap = 25)
    val ipas = SubjectCatalog.IPAS
    q(ipas, SemesterType.GANJIL, "Alat indra yang digunakan untuk melihat pemandangan adalah ...", "Telinga", "Mata", "Hidung", "Lidah", 1, "IPAS Kelas I: mata adalah indra penglihatan.")
    q(ipas, SemesterType.GANJIL, "Indra pendengaran pada tubuh manusia adalah ...", "Mata", "Telinga", "Kulit", "Hidung", 1, "Telinga berfungsi mendengar suara.")
    q(ipas, SemesterType.GANJIL, "Untuk mencium harum bunga melati, kita menggunakan ...", "Lidah", "Hidung", "Kulit", "Mata", 1, "Hidung adalah indra penciuman / pembau.")
    q(ipas, SemesterType.GANJIL, "Indra pengecap untuk merasakan manis gula dan asin garam adalah ...", "Kulit", "Lidah", "Hidung", "Telinga", 1, "Lidah mengecap rasa manis, asin, asam, dan pahit.")
    q(ipas, SemesterType.GANJIL, "Kulit kita berfungsi sebagai indra ...", "Penglihatan", "Peraba", "Pendengaran", "Penciuman", 1, "Kulit meraba benda halus, kasar, panas, atau dingin.")
    q(ipas, SemesterType.GANJIL, "Jumlah pancaindra yang dimiliki manusia ada ...", "3", "4", "5", "6", 2, "Panca artinya lima; ada 5 alat indra.")
    q(ipas, SemesterType.GANJIL, "Mandi yang bersih dilakukan minimal ... kali sehari memakai sabun.", "1", "2", "Seminggu sekali", "Sebulan sekali", 1, "Mandi 2 kali sehari (pagi & sore) menjaga tubuh bersih.")
    q(ipas, SemesterType.GANJIL, "Kebersihan rambut di kepala dijaga dengan keramas menggunakan ...", "Pasta gigi", "Sampo", "Sabun cuci piring", "Minyak goreng", 1, "Sampo membersihkan rambut dan kulit kepala.")
    q(ipas, SemesterType.GANJIL, "Agar mata tidak cepat lelah dan rusak, jarak menonton TV atau HP harus ...", "Sangat dekat", "Cukup jauh dan tidak terlalu lama", "Menempel layar", "Gelap gulita", 1, "Menjaga jarak pandang dan membatasi waktu layar melindungi mata.")
    q(ipas, SemesterType.GANJIL, "Makanan sehat memberi tubuh kita ...", "Penyakit", "Tenaga untuk belajar dan bermain", "Rasa kantuk", "Kelelahan", 1, "Makanan bergizi adalah sumber energi tubuh.")
    q(ipas, SemesterType.GANJIL, "Sebelum memegang makanan, kita harus mencuci ...", "Sepatu", "Tangan dengan sabun", "Topi", "Buku", 1, "Cuci tangan pakai sabun menghilangkan kuman.")
    q(ipas, SemesterType.GANJIL, "Suara musik yang terlalu keras dapat merusak kesehatan indra ...", "Mata", "Telinga", "Kulit", "Lidah", 1, "Suara bising berlebihan dapat mengganggu gendang telinga.")
    q(ipas, SemesterType.GANJIL, "Bagian tanaman yang menyerap air dari dalam tanah adalah ...", "Daun", "Akar", "Bunga", "Buah", 1, "Akar berada di tanah untuk menyerap air.")
    q(ipas, SemesterType.GENAP, "Benda langit yang bersinar terang memberi cahaya dan panas pada siang hari adalah ...", "Bulan", "Matahari", "Bintang kecil", "Pelangi", 1, "Matahari menerangi dan menghangatkan Bumi di siang hari.")
    q(ipas, SemesterType.GENAP, "Bulan dan bintang biasanya terlihat jelas di langit pada waktu ...", "Siang hari", "Malam hari", "Pukul 12 siang", "Sore terik", 1, "Pada malam hari langit gelap sehingga bulan & bintang tampak.")
    q(ipas, SemesterType.GENAP, "Ketika langit dipenuhi awan kelabu gelap dan turun rintik air, cuacanya adalah ...", "Cerah", "Hujan", "Panas terik", "Berangin kering", 1, "Awan gelap membawa titik hujan.")
    q(ipas, SemesterType.GENAP, "Perlengkapan yang kita pakai agar tidak basah saat berjalan di tengah hujan adalah ...", "Kacamata hitam", "Payung atau jas hujan", "Topi jerami", "Kipas", 1, "Payung dan jas hujan melindungi tubuh dari air hujan.")
    q(ipas, SemesterType.GENAP, "Semua makhluk hidup (manusia, hewan, tumbuhan) membutuhkan air untuk ...", "Bermain saja", "Bertahan hidup dan tumbuh", "Tidur", "Terbang", 1, "Air adalah kebutuhan pokok semua makhluk hidup.")
    q(ipas, SemesterType.GENAP, "Kita bernapas menghirup gas ... dari udara bersih.", "Asap", "Oksigen", "Debu", "Plastik", 1, "Manusia dan hewan membutuhkan oksigen untuk bernapas.")
    q(ipas, SemesterType.GENAP, "Agar tanaman pot di rumah tidak layu dan mati, kita harus rutin ...", "Menutupnya kardus", "Menyiram dan memberi cahaya matahari", "Mencabut akarnya", "Membuangnya", 1, "Tumbuhan butuh air dan cahaya matahari.")
    q(ipas, SemesterType.GENAP, "Pakaian basah yang dijemur di bawah terik matahari akan cepat kering karena pengaruh ...", "Bulan", "Energi panas matahari", "Kulkas", "Hujan", 1, "Panas matahari menguapkan air pada pakaian basah.")
    q(ipas, SemesterType.GENAP, "Contoh benda mati (bukan makhluk hidup) di ruang tamu adalah ...", "Kucing", "Tanaman pot", "Kursi kayu", "Burung kenari", 2, "Kursi kayu tidak bernapas, makan, atau tumbuh sehingga benda mati.")
    q(ipas, SemesterType.GENAP, "Saat cuaca sangat panas terik, pakaian yang nyaman digunakan berbahan ...", "Kaos tipis menyerap keringat", "Jaket bulu tebal", "Mantel hujan", "Selimut", 0, "Pakaian katun tipis membuat tubuh sejuk.")
    q(ipas, SemesterType.GENAP, "Udara sejuk dan segar banyak dijumpai di lingkungan yang banyak ...", "Asap pabrik", "Pohon hijau", "Tumpukan sampah", "Debu jalan", 1, "Pohon hijau menghasilkan oksigen yang menyegarkan udara.")
    q(ipas, SemesterType.GENAP, "Hewan yang biasa dipelihara manusia untuk diambil telurnya adalah ...", "Kucing", "Ayam dan bebek", "Singa", "Buaya", 1, "Ayam dan bebek merupakan ternak penghasil telur dan daging.")

    return list
  }
}
