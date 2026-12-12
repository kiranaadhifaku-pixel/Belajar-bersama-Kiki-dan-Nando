package com.example.data.local

import com.example.data.local.seeder.MaterialsSeeder
import com.example.data.local.seeder.QuestionsGrade1Seeder
import com.example.data.local.seeder.QuestionsGrade2Seeder
import com.example.data.local.seeder.QuestionsGrade3Seeder
import com.example.data.local.seeder.QuestionsGrade4Seeder
import com.example.data.local.seeder.QuestionsGrade5Seeder
import com.example.data.local.seeder.QuestionsGrade6Seeder

object CurriculumSeeder {

  // Tidak ada akun/anak virtual bawaan. Hanya akun & anak yang mendaftar langsung yang tampil.
  fun buildInitialUsers(): List<UserEntity> = emptyList()

  fun buildInitialStudents(): List<StudentEntity> = emptyList()

  fun buildInitialMaterials(): List<LearningMaterialEntity> = MaterialsSeeder.buildAll()

  fun buildInitialQuestions(materials: List<LearningMaterialEntity>): List<QuizQuestionEntity> =
    QuestionsGrade1Seeder.build(materials) +
      QuestionsGrade2Seeder.build(materials) +
      QuestionsGrade3Seeder.build(materials) +
      QuestionsGrade4Seeder.build(materials) +
      QuestionsGrade5Seeder.build(materials) +
      QuestionsGrade6Seeder.build(materials)

  // Jadwal belajar 30 menit setiap hari (2 mapel/hari @ 15 menit), bisa diedit kapan saja
  fun buildInitialSchedules(materials: List<LearningMaterialEntity>): List<ScheduleEntity> {
    val list = mutableListOf<ScheduleEntity>()

    data class SlotSpec(
      val day: Int,
      val start1: String,
      val end1: String,
      val subj1: String,
      val mode1: String,
      val note1: String,
      val start2: String,
      val end2: String,
      val subj2: String,
      val mode2: String,
      val note2: String,
    )

    val dailyTemplate = listOf(
      SlotSpec(
        day = 1,
        start1 = "16:00", end1 = "16:15", subj1 = SubjectCatalog.MATEMATIKA,
        mode1 = "Les 15 Mnt: Ringkasan & Hitung", note1 = "Pahami rumus inti & 5 soal latihan",
        start2 = "16:15", end2 = "16:30", subj2 = SubjectCatalog.BAHASA_INDONESIA,
        mode2 = "Les 15 Mnt: Baca & Ide Pokok", note2 = "Simak rangkuman audio & ringkas isi",
      ),
      SlotSpec(
        day = 2,
        start1 = "16:00", end1 = "16:15", subj1 = SubjectCatalog.IPAS,
        mode1 = "Les 15 Mnt: Eksplorasi Sains", note1 = "Pelajari konsep alam & contoh nyata",
        start2 = "16:15", end2 = "16:30", subj2 = SubjectCatalog.BAHASA_INGGRIS,
        mode2 = "Les 15 Mnt: Kosakata & Kalimat", note2 = "Ucapkan kosakata bersama orang tua",
      ),
      SlotSpec(
        day = 3,
        start1 = "16:00", end1 = "16:15", subj1 = SubjectCatalog.PANCASILA,
        mode1 = "Les 15 Mnt: Sikap & Nilai", note1 = "Diskusi penerapan sila di rumah",
        start2 = "16:15", end2 = "16:30", subj2 = SubjectCatalog.BAHASA_JAWA,
        mode2 = "Les 15 Mnt: Basa & Unggah-Ungguh", note2 = "Latih tuturan krama alus di rumah",
      ),
      SlotSpec(
        day = 4,
        start1 = "16:00", end1 = "16:15", subj1 = SubjectCatalog.AGAMA,
        mode1 = "Les 15 Mnt: Akhlak & Budi Pekerti", note1 = "Refleksi kebaikan & doa harian",
        start2 = "16:15", end2 = "16:30", subj2 = SubjectCatalog.MATEMATIKA,
        mode2 = "Les 15 Mnt: Penguatan Soal", note2 = "Kerjakan kuis cepat 10–25 soal",
      ),
      SlotSpec(
        day = 5,
        start1 = "16:00", end1 = "16:15", subj1 = SubjectCatalog.BAHASA_INDONESIA,
        mode1 = "Les 15 Mnt: Kosakata & Cerita", note1 = "Uji pemahaman lewat latihan soal",
        start2 = "16:15", end2 = "16:30", subj2 = SubjectCatalog.IPAS,
        mode2 = "Les 15 Mnt: Review Kuis IPAS", note2 = "Catat poin penting di rangkuman",
      ),
      SlotSpec(
        day = 6,
        start1 = "08:30", end1 = "08:45", subj1 = SubjectCatalog.PJOK,
        mode1 = "Les 15 Mnt: Pemanasan & Sehat", note1 = "Gerak kebugaran ringan di halaman",
        start2 = "08:45", end2 = "09:00", subj2 = SubjectCatalog.SENI_RUPA,
        mode2 = "Les 15 Mnt: Karya & Warna", note2 = "Sketsa kreatif atau kriya santai",
      ),
      SlotSpec(
        day = 7,
        start1 = "08:30", end1 = "08:45", subj1 = SubjectCatalog.BAHASA_INGGRIS,
        mode1 = "Les 15 Mnt: Review Mingguan", note1 = "Ulang kosakata & kuis akhir pekan",
        start2 = "08:45", end2 = "09:00", subj2 = SubjectCatalog.PANCASILA,
        mode2 = "Les 15 Mnt: Evaluasi Orang Tua", note2 = "Tinjau raport virtual & beri semangat",
      ),
    )

    for (grade in 1..6) {
      for (sem in SemesterType.entries) {
        fun matId(subject: String): Long? =
          materials.firstOrNull {
            it.gradeLevel == grade && it.semester == sem.name && it.subject == subject
          }?.id ?: materials.firstOrNull { it.gradeLevel == grade && it.subject == subject }?.id

        dailyTemplate.forEach { slot ->
          list.add(
            ScheduleEntity(
              gradeLevel = grade,
              semester = sem.name,
              dayOfWeek = slot.day,
              startTime = slot.start1,
              endTime = slot.end1,
              subject = slot.subj1,
              tutorModeLabel = slot.mode1,
              targetNote = slot.note1,
              materialId = matId(slot.subj1),
            )
          )
          list.add(
            ScheduleEntity(
              gradeLevel = grade,
              semester = sem.name,
              dayOfWeek = slot.day,
              startTime = slot.start2,
              endTime = slot.end2,
              subject = slot.subj2,
              tutorModeLabel = slot.mode2,
              targetNote = slot.note2,
              materialId = matId(slot.subj2),
            )
          )
        }
      }
    }
    return list
  }

  fun buildInitialBadges(): List<BadgeEntity> = listOf(
    BadgeEntity(code = "FIRST_STEP", title = "Sahabat Les Kiki & Nando", description = "Memulai belajar tambahan di rumah bersama orang tua", pointsRequired = 0, iconType = "HEART", isUnlocked = false),
    BadgeEntity(code = "STAR_100", title = "Bintang Semangat", description = "Mengumpulkan 100 poin latihan di rumah", pointsRequired = 100, iconType = "STAR", isUnlocked = false),
    BadgeEntity(code = "BOOK_300", title = "Pembaca Tekun", description = "Mengumpulkan 300 poin dan menyimak narasi audio", pointsRequired = 300, iconType = "BOOK", isUnlocked = false),
    BadgeEntity(code = "HONEST_SHIELD", title = "Anak Jujur & Fokus", description = "Menyelesaikan simulasi ujian tanpa pindah tab", pointsRequired = 400, iconType = "SHIELD", isUnlocked = false),
    BadgeEntity(code = "TROPHY_600", title = "Juara Rumah Tangguh", description = "Meraih 600 poin dan raport virtual gemilang", pointsRequired = 600, iconType = "TROPHY", isUnlocked = false),
  )

  fun buildInitialStudyLogs(): List<StudyLogEntity> = emptyList()

  fun buildInitialResults(): List<ExamResultEntity> = emptyList()

  fun buildInitialNotifications(): List<NotificationEntity> = listOf(
    NotificationEntity(
      title = "Selamat Datang di Les Rumah Kiki & Nando!",
      message = "Tersedia 108 rangkuman lengkap Kelas 1–6 (Ganjil & Genap) serta 25 soal tiap mapel sesuai kelasmu.",
      category = "MOTIVASI",
      targetRole = "ALL",
    ),
    NotificationEntity(
      title = "Jadwal Belajar 30 Menit Setiap Hari",
      message = "Setiap hari sudah disiapkan 2 mata pelajaran (15 + 15 menit) dan dapat kamu edit kapan saja sesuai kebutuhan.",
      category = "MOTIVASI",
      targetRole = "ALL",
    ),
  )
}
