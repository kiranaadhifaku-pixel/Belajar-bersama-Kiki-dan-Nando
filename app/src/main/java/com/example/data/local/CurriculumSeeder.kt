package com.example.data.local

import com.example.data.local.seeder.MaterialsSeeder
import com.example.data.local.seeder.QuestionsSeederPart1
import com.example.data.local.seeder.QuestionsSeederPart2
import com.example.data.local.seeder.QuestionsSeederPart3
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
        username = "anak1",
        displayName = "Bima Pratama",
        role = UserRole.ANAK,
        pass = "kiki123",
        question = "Apa nama maskot burung hantu pintar di aplikasi ini?",
        answer = "kiki",
        grade = 4,
        linkedStudentId = 1L,
      ),
      makeUser(
        username = "ortu1",
        displayName = "Ayah & Ibu Bima",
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
      name: String,
      grade: Int,
      gender: String,
      parent: String,
      phone: String,
      notes: String,
      targetMin: Int,
      motivation: String,
      points: Int,
      streak: Int,
    ) = StudentEntity(
      id = id,
      fullName = name,
      gradeLevel = grade,
      gender = gender,
      parentNameEncrypted = CryptoManager.encrypt(parent),
      parentContactEncrypted = CryptoManager.encrypt(phone),
      notesEncrypted = CryptoManager.encrypt(notes),
      dailyTargetMinutes = targetMin,
      motivationNote = motivation,
      totalPoints = points,
      currentStreak = streak,
      isSynced = true,
    )

    return listOf(
      s(
        1,
        "Bima Pratama",
        4,
        "L",
        "Bapak Hendra & Ibu Sari",
        "08123456001",
        "Fokus les tambahan di rumah: Pecahan Matematika & Fotosintesis IPAS",
        30,
        "Semangat terus ya Bima sayang! Ayah dan Ibu bangga dengan usahamu setiap hari!",
        380,
        6,
      ),
      s(
        2,
        "Aisyah Putri",
        2,
        "P",
        "Bapak Hendra & Ibu Sari",
        "08123456001",
        "Sedang berlatih perkalian dasar dan Bahasa Inggris kosakata harian",
        25,
        "Ayo Aisyah, pelan-pelan membaca bersama Kiki & Nando pasti makin lancar!",
        260,
        4,
      ),
    )
  }

  fun buildInitialMaterials(): List<LearningMaterialEntity> = MaterialsSeeder.buildAll()

  fun buildInitialQuestions(materials: List<LearningMaterialEntity>): List<QuizQuestionEntity> =
    QuestionsSeederPart1.build(materials) +
      QuestionsSeederPart2.build(materials) +
      QuestionsSeederPart3.build(materials)

  fun buildInitialSchedules(materials: List<LearningMaterialEntity>): List<ScheduleEntity> {
    val list = mutableListOf<ScheduleEntity>()
    fun matId(subject: String): Long? = materials.firstOrNull { it.subject == subject }?.id

    for (grade in 1..6) {
      for (sem in SemesterType.entries) {
        list.add(ScheduleEntity(gradeLevel = grade, semester = sem.name, dayOfWeek = 1, startTime = "16:00", endTime = "16:30", subject = SubjectCatalog.MATEMATIKA, tutorModeLabel = "Les Privat Ringkasan & Latihan", targetNote = "Bahas contoh soal langkah demi langkah", materialId = matId(SubjectCatalog.MATEMATIKA)))
        list.add(ScheduleEntity(gradeLevel = grade, semester = sem.name, dayOfWeek = 1, startTime = "16:40", endTime = "17:05", subject = SubjectCatalog.BAHASA_INDONESIA, tutorModeLabel = "Menyusun Ringkasan Materi", targetNote = "Cari ide pokok & baca nyaring", materialId = matId(SubjectCatalog.BAHASA_INDONESIA)))
        list.add(ScheduleEntity(gradeLevel = grade, semester = sem.name, dayOfWeek = 2, startTime = "16:00", endTime = "16:30", subject = SubjectCatalog.IPAS, tutorModeLabel = "Eksplorasi Audio Kiki & Nando", targetNote = "Simak audio narasi & poin penting", materialId = matId(SubjectCatalog.IPAS)))
        list.add(ScheduleEntity(gradeLevel = grade, semester = sem.name, dayOfWeek = 3, startTime = "16:00", endTime = "16:30", subject = SubjectCatalog.BAHASA_INGGRIS, tutorModeLabel = "Latihan Kosakata & Kalimat", targetNote = "Praktik dialog ringan dengan Orang Tua", materialId = matId(SubjectCatalog.BAHASA_INGGRIS)))
        list.add(ScheduleEntity(gradeLevel = grade, semester = sem.name, dayOfWeek = 4, startTime = "16:00", endTime = "16:30", subject = SubjectCatalog.PANCASILA, tutorModeLabel = "Diskusi Nilai & Budi Pekerti", targetNote = "Cerita penerapan di rumah", materialId = matId(SubjectCatalog.PANCASILA)))
        list.add(ScheduleEntity(gradeLevel = grade, semester = sem.name, dayOfWeek = 4, startTime = "16:40", endTime = "17:05", subject = SubjectCatalog.AGAMA, tutorModeLabel = "Pembiasaan Akhlak Mulia", targetNote = "Refleksi kebaikan hari ini", materialId = matId(SubjectCatalog.AGAMA)))
        list.add(ScheduleEntity(gradeLevel = grade, semester = sem.name, dayOfWeek = 5, startTime = "16:00", endTime = "16:30", subject = SubjectCatalog.BAHASA_JAWA, tutorModeLabel = "Latihan Unggah-Ungguh & Aksara", targetNote = "Ucapkan krama halus bersama keluarga", materialId = matId(SubjectCatalog.BAHASA_JAWA)))
        list.add(ScheduleEntity(gradeLevel = grade, semester = sem.name, dayOfWeek = 6, startTime = "09:00", endTime = "09:30", subject = SubjectCatalog.PJOK, tutorModeLabel = "Gerak Sehat & Pemanasan", targetNote = "Olahraga ringan di halaman rumah", materialId = matId(SubjectCatalog.PJOK)))
        list.add(ScheduleEntity(gradeLevel = grade, semester = sem.name, dayOfWeek = 6, startTime = "09:40", endTime = "10:15", subject = SubjectCatalog.SENI_RUPA, tutorModeLabel = "Karya Kreatif Akhir Pekan", targetNote = "Menggambar warna primer/kolase", materialId = matId(SubjectCatalog.SENI_RUPA)))
      }
    }
    return list
  }

  fun buildInitialBadges(): List<BadgeEntity> = listOf(
    BadgeEntity(code = "FIRST_STEP", title = "Sahabat Les Kiki & Nando", description = "Memulai belajar tambahan di rumah bersama orang tua", pointsRequired = 0, iconType = "HEART", isUnlocked = true, unlockedAt = System.currentTimeMillis()),
    BadgeEntity(code = "STAR_100", title = "Bintang Semangat", description = "Mengumpulkan 100 poin latihan di rumah", pointsRequired = 100, iconType = "STAR", isUnlocked = true, unlockedAt = System.currentTimeMillis()),
    BadgeEntity(code = "BOOK_300", title = "Pembaca Tekun", description = "Mengumpulkan 300 poin dan menyimak narasi audio", pointsRequired = 300, iconType = "BOOK", isUnlocked = true, unlockedAt = System.currentTimeMillis()),
    BadgeEntity(code = "HONEST_SHIELD", title = "Anak Jujur & Fokus", description = "Menyelesaikan simulasi ujian tanpa pindah tab", pointsRequired = 400, iconType = "SHIELD", isUnlocked = false),
    BadgeEntity(code = "TROPHY_600", title = "Juara Rumah Tangguh", description = "Meraih 600 poin dan raport virtual gemilang", pointsRequired = 600, iconType = "TROPHY", isUnlocked = false),
  )

  fun buildInitialStudyLogs(): List<StudyLogEntity> {
    val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
    return listOf(
      StudyLogEntity(studentId = 1, studentName = "Bima Pratama", gradeLevel = 4, semester = SemesterType.GANJIL.name, dateIso = today, subject = SubjectCatalog.IPAS, durationMinutes = 25, status = StudyStatus.SELESAI.name, note = "Menyimak rangkuman fotosintesis & kuis", parentFeedback = "Hebat nak! Penjelasanmu tadi sudah jelas.", isSynced = true),
      StudyLogEntity(studentId = 1, studentName = "Bima Pratama", gradeLevel = 4, semester = SemesterType.GANJIL.name, dateIso = today, subject = SubjectCatalog.MATEMATIKA, durationMinutes = 30, status = StudyStatus.SELESAI.name, note = "Latihan pecahan senilai & KPK", parentFeedback = "Teruskan latihan 10 menit tiap sore ya!", isSynced = true),
      StudyLogEntity(studentId = 1, studentName = "Bima Pratama", gradeLevel = 4, semester = SemesterType.GANJIL.name, dateIso = today, subject = SubjectCatalog.BAHASA_INGGRIS, durationMinutes = 20, status = StudyStatus.BERJALAN.name, note = "Menghafal kosakata kegiatan sehari-hari", parentFeedback = "", isSynced = true),
    )
  }

  fun buildInitialResults(): List<ExamResultEntity> = listOf(
    ExamResultEntity(studentId = 1, studentName = "Bima Pratama", gradeLevel = 4, semester = SemesterType.GANJIL.name, subject = SubjectCatalog.IPAS, materialId = null, modeLabel = "Latihan Soal", score = 92, correctCount = 23, totalQuestions = 25, tabSwitchCount = 0, isAnswerLocked = true, earnedPoints = 80, isSynced = true),
    ExamResultEntity(studentId = 1, studentName = "Bima Pratama", gradeLevel = 4, semester = SemesterType.GANJIL.name, subject = SubjectCatalog.MATEMATIKA, materialId = null, modeLabel = "Persiapan Ujian", score = 88, correctCount = 22, totalQuestions = 25, tabSwitchCount = 0, isAnswerLocked = true, earnedPoints = 75, isSynced = true),
    ExamResultEntity(studentId = 1, studentName = "Bima Pratama", gradeLevel = 4, semester = SemesterType.GANJIL.name, subject = SubjectCatalog.BAHASA_INDONESIA, materialId = null, modeLabel = "Latihan Soal", score = 96, correctCount = 24, totalQuestions = 25, tabSwitchCount = 0, isAnswerLocked = true, earnedPoints = 85, isSynced = true),
    ExamResultEntity(studentId = 1, studentName = "Bima Pratama", gradeLevel = 4, semester = SemesterType.GANJIL.name, subject = SubjectCatalog.BAHASA_INGGRIS, materialId = null, modeLabel = "Latihan Soal", score = 84, correctCount = 21, totalQuestions = 25, tabSwitchCount = 0, isAnswerLocked = true, earnedPoints = 65, isSynced = true),
    ExamResultEntity(studentId = 1, studentName = "Bima Pratama", gradeLevel = 4, semester = SemesterType.GANJIL.name, subject = SubjectCatalog.PANCASILA, materialId = null, modeLabel = "Latihan Soal", score = 92, correctCount = 23, totalQuestions = 25, tabSwitchCount = 0, isAnswerLocked = true, earnedPoints = 70, isSynced = true),
  )

  fun buildInitialNotifications(): List<NotificationEntity> = listOf(
    NotificationEntity(
      title = "Selamat Belajar di Rumah bersama Kiki & Nando!",
      message = "Tersedia 9 mata pelajaran lengkap dengan 25 soal tiap pelajaran (225 soal), rangkuman les privat, dan raport virtual!",
      category = "MOTIVASI",
      targetRole = "ALL",
    ),
    NotificationEntity(
      title = "Pesan Penyemangat dari Ayah & Ibu",
      message = "Semangat terus ya Bima sayang! Belajar sedikit demi sedikit setiap hari membuatmu makin pintar!",
      category = "MOTIVASI",
      targetRole = "ANAK",
    ),
    NotificationEntity(
      title = "Update Progres Real-Time Bima: Nilai IPAS 92",
      message = "Ananda Bima menyelesaikan latihan IPAS dengan 23/25 jawaban benar dan 0 pindah tab.",
      category = "UJIAN",
      targetRole = "ORANG_TUA",
    ),
  )
}
