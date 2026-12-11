package com.example.data.local

object SubjectCatalog {
  const val BAHASA_INDONESIA = "Bahasa Indonesia"
  const val BAHASA_INGGRIS = "Bahasa Inggris"
  const val BAHASA_JAWA = "Bahasa Jawa"
  const val MATEMATIKA = "Matematika"
  const val PJOK = "PJOK"
  const val SENI_RUPA = "Seni Rupa"
  const val AGAMA = "Pendidikan Agama dan Budi Pekerti"
  const val PANCASILA = "Pendidikan Pancasila"
  const val IPAS = "IPAS"

  val ALL_SUBJECTS = listOf(
    BAHASA_INDONESIA,
    BAHASA_INGGRIS,
    BAHASA_JAWA,
    MATEMATIKA,
    PJOK,
    SENI_RUPA,
    AGAMA,
    PANCASILA,
    IPAS,
  )

  val MOTIVATION_QUOTES = listOf(
    "Setiap halaman yang kamu baca hari ini adalah langkah kecil menuju masa depan yang gemilang!",
    "Jangan takut salah saat latihan! Dari kesalahan itulah Kiki dan Nando tahu cara jadi lebih hebat.",
    "Belajar di rumah 20 menit setiap hari jauh lebih kuat daripada belajar terburu-buru semalam.",
    "Hebat! Usaha kerasmu hari ini pasti membuat Ayah dan Ibu sangat bangga padamu.",
    "Anak yang rajin bertanya dan berlatih akan selalu menemukan jawaban terbaik. Semangat!",
    "Istirahatlah sejenak jika lelah, lalu lanjutkan lagi dengan senyuman ceria!",
  )

  fun encouragementForScore(score: Int, childName: String): String = when {
    score >= 90 -> "Luar biasa, $childName! Nilaimu $score sangat memuaskan. Terus pertahankan semangat juaramu bersama Kiki & Nando!"
    score >= 75 -> "Bagus sekali, $childName! Kamu sudah memahami materi dengan baik. Sedikit latihan lagi pasti mencapai nilai sempurna!"
    score >= 60 -> "Terus semangat, $childName! Kamu sudah berusaha keras. Yuk baca ulang rangkuman les privat lalu coba lagi!"
    else -> "Jangan menyerah, $childName! Belajar itu proses bertahap. Baca rangkuman pelan-pelan dengan narasi audio, Kiki & Nando siap menemani!"
  }
}
