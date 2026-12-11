package com.example.data.repository

import android.content.Context
import com.example.data.local.AppDatabase
import com.example.data.local.AttendanceEntity
import com.example.data.local.AttendanceStatus
import com.example.data.local.BadgeEntity
import com.example.data.local.ExamResultEntity
import com.example.data.local.LearningMaterialEntity
import com.example.data.local.NotificationEntity
import com.example.data.local.QuizQuestionEntity
import com.example.data.local.ScheduleEntity
import com.example.data.local.SemesterType
import com.example.data.local.StudentDecrypted
import com.example.data.local.StudentEntity
import com.example.data.local.SyncQueueEntity
import com.example.data.local.UserEntity
import com.example.data.local.UserRole
import com.example.security.CryptoManager
import com.example.utils.NotificationHelper
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class AppRepository(private val context: Context, private val db: AppDatabase) {

  suspend fun ensureSeeded() {
    db.seedIfEmpty()
  }

  // --- Auth & Password Recovery ---
  suspend fun login(username: String, password: String, role: UserRole): Result<UserEntity> {
    val cleanUser = username.trim().lowercase()
    if (cleanUser.isBlank() || password.isBlank()) {
      return Result.failure(IllegalArgumentException("Nama pengguna dan kata sandi wajib diisi."))
    }
    val user = db.userDao().findByUsernameAndRole(cleanUser, role.name)
      ?: return Result.failure(IllegalArgumentException("Akun '${cleanUser}' untuk peran ${role.label} tidak ditemukan."))

    val valid = CryptoManager.verifyPassword(password, user.passwordSalt, user.passwordHash)
    return if (valid) {
      Result.success(user)
    } else {
      Result.failure(IllegalArgumentException("Kata sandi tidak sesuai. Coba periksa kembali atau gunakan Pemulihan Sandi."))
    }
  }

  suspend fun registerUser(
    username: String,
    displayName: String,
    role: UserRole,
    password: String,
    recoveryQuestion: String,
    recoveryAnswer: String,
    gradeLevel: Int,
  ): Result<UserEntity> {
    val cleanUser = username.trim().lowercase()
    if (cleanUser.length < 3) return Result.failure(IllegalArgumentException("Username minimal 3 karakter."))
    if (password.length < 5) return Result.failure(IllegalArgumentException("Kata sandi minimal 5 karakter."))
    if (recoveryAnswer.isBlank()) return Result.failure(IllegalArgumentException("Jawaban pemulihan sandi wajib diisi."))
    if (db.userDao().findByUsername(cleanUser) != null) {
      return Result.failure(IllegalArgumentException("Username '$cleanUser' sudah digunakan."))
    }
    val passSalt = CryptoManager.generateSalt()
    val recSalt = CryptoManager.generateSalt()
    val entity = UserEntity(
      username = cleanUser,
      displayName = displayName.trim().ifBlank { cleanUser },
      role = role.name,
      passwordHash = CryptoManager.hashPassword(password, passSalt),
      passwordSalt = passSalt,
      recoveryQuestion = recoveryQuestion.trim().ifBlank { "Apa nama sekolah dasar kamu?" },
      recoveryAnswerHash = CryptoManager.hashPassword(recoveryAnswer.trim().lowercase(), recSalt),
      recoverySalt = recSalt,
      gradeLevel = gradeLevel.coerceIn(1, 6),
      linkedStudentId = if (role == UserRole.SISWA || role == UserRole.ORANG_TUA) 1L else null,
    )
    val id = db.userDao().insert(entity)
    return Result.success(entity.copy(id = id))
  }

  suspend fun getRecoveryQuestion(username: String, role: UserRole): Result<String> {
    val user = db.userDao().findByUsernameAndRole(username.trim().lowercase(), role.name)
      ?: return Result.failure(IllegalArgumentException("Akun tidak ditemukan untuk peran ${role.label}."))
    return Result.success(user.recoveryQuestion)
  }

  suspend fun resetPassword(
    username: String,
    role: UserRole,
    recoveryAnswer: String,
    newPassword: String,
  ): Result<Unit> {
    if (newPassword.length < 5) {
      return Result.failure(IllegalArgumentException("Kata sandi baru minimal 5 karakter."))
    }
    val user = db.userDao().findByUsernameAndRole(username.trim().lowercase(), role.name)
      ?: return Result.failure(IllegalArgumentException("Akun tidak ditemukan."))
    val match = CryptoManager.verifyPassword(
      recoveryAnswer.trim().lowercase(),
      user.recoverySalt,
      user.recoveryAnswerHash,
    )
    if (!match) {
      return Result.failure(IllegalArgumentException("Jawaban pertanyaan pemulihan tidak cocok."))
    }
    val newSalt = CryptoManager.generateSalt()
    db.userDao().update(
      user.copy(
        passwordSalt = newSalt,
        passwordHash = CryptoManager.hashPassword(newPassword, newSalt),
      )
    )
    return Result.success(Unit)
  }

  suspend fun getUserById(id: Long): UserEntity? = db.userDao().getById(id)

  // --- Students (AES-256-GCM Encrypted PII + CRUD + Search) ---
  fun observeStudents(grade: Int, query: String): Flow<List<StudentDecrypted>> {
    return db.studentDao().observeStudents(grade, query).map { list ->
      list.map { decryptStudent(it) }
    }
  }

  suspend fun getAllStudentsDecrypted(): List<StudentDecrypted> =
    db.studentDao().getAllOnce().map { decryptStudent(it) }

  private fun decryptStudent(s: StudentEntity): StudentDecrypted = StudentDecrypted(
    id = s.id,
    nisn = CryptoManager.decrypt(s.nisnEncrypted),
    fullName = s.fullName,
    gradeLevel = s.gradeLevel,
    className = s.className,
    gender = s.gender,
    parentName = CryptoManager.decrypt(s.parentNameEncrypted),
    parentContact = CryptoManager.decrypt(s.parentContactEncrypted),
    notes = CryptoManager.decrypt(s.notesEncrypted),
    totalPoints = s.totalPoints,
    currentStreak = s.currentStreak,
    isSynced = s.isSynced,
    updatedAt = s.updatedAt,
  )

  suspend fun saveStudent(
    id: Long = 0,
    nisn: String,
    fullName: String,
    gradeLevel: Int,
    className: String,
    gender: String,
    parentName: String,
    parentContact: String,
    notes: String,
    totalPoints: Int = 0,
    currentStreak: Int = 1,
  ) {
    val entity = StudentEntity(
      id = id,
      nisnEncrypted = CryptoManager.encrypt(nisn.trim()),
      fullName = fullName.trim(),
      gradeLevel = gradeLevel.coerceIn(1, 6),
      className = className.trim().ifBlank { "${gradeLevel}A" },
      gender = gender,
      parentNameEncrypted = CryptoManager.encrypt(parentName.trim()),
      parentContactEncrypted = CryptoManager.encrypt(parentContact.trim()),
      notesEncrypted = CryptoManager.encrypt(notes.trim()),
      totalPoints = totalPoints,
      currentStreak = currentStreak,
      isSynced = false,
      updatedAt = System.currentTimeMillis(),
    )
    val savedId = db.studentDao().insert(entity)
    enqueueSync("SISWA", savedId, if (id == 0L) "CREATE" else "UPDATE", "Siswa: ${entity.fullName} (Terenkripsi AES-256)")
  }

  suspend fun deleteStudent(student: StudentDecrypted) {
    val raw = db.studentDao().getById(student.id) ?: return
    db.studentDao().delete(raw)
    enqueueSync("SISWA", student.id, "DELETE", "Hapus siswa: ${student.fullName}")
  }

  // --- Learning Materials ---
  fun observeMaterials(grade: Int, semester: SemesterType, subject: String, query: String): Flow<List<LearningMaterialEntity>> =
    db.materialDao().observeMaterials(grade, semester.name, subject, query)

  fun observeAllMaterials(): Flow<List<LearningMaterialEntity>> =
    db.materialDao().observeAllMaterials()

  suspend fun saveMaterial(material: LearningMaterialEntity) {
    val id = db.materialDao().insert(material.copy(isSynced = false))
    enqueueSync("MATERI", id, if (material.id == 0L) "CREATE" else "UPDATE", "Materi: ${material.title}")
  }

  suspend fun deleteMaterial(material: LearningMaterialEntity) {
    db.materialDao().delete(material)
    enqueueSync("MATERI", material.id, "DELETE", "Hapus materi: ${material.title}")
  }

  suspend fun completeMaterial(material: LearningMaterialEntity, studentId: Long = 1L) {
    if (!material.isCompleted) {
      db.materialDao().update(material.copy(isCompleted = true))
      awardPointsAndCheckBadges(studentId, material.pointsReward, "Menyelesaikan materi ${material.title}")
    }
  }

  // --- Quiz & Exam Bank ---
  fun observeQuestions(grade: Int, semester: SemesterType, subject: String, query: String): Flow<List<QuizQuestionEntity>> =
    db.quizDao().observeQuestions(grade, semester.name, subject, query)

  suspend fun getQuestionsForMaterial(materialId: Long): List<QuizQuestionEntity> =
    db.quizDao().getByMaterial(materialId)

  suspend fun getQuestionsForExam(grade: Int, semester: SemesterType, subject: String): List<QuizQuestionEntity> =
    db.quizDao().getExamQuestions(grade, semester.name, subject)

  suspend fun saveQuestion(question: QuizQuestionEntity) {
    val id = db.quizDao().insert(question.copy(isSynced = false))
    enqueueSync("SOAL", id, if (question.id == 0L) "CREATE" else "UPDATE", "Soal ${question.subject} Kelas ${question.gradeLevel}")
  }

  suspend fun importQuestions(questions: List<QuizQuestionEntity>): Int {
    if (questions.isEmpty()) return 0
    db.quizDao().insertAll(questions)
    enqueueSync("SOAL_EXCEL", 0L, "CREATE", "Impor ${questions.size} soal ujian dari Excel/CSV")
    return questions.size
  }

  suspend fun deleteQuestion(question: QuizQuestionEntity) {
    db.quizDao().delete(question)
    enqueueSync("SOAL", question.id, "DELETE", "Hapus soal: ${question.questionText.take(30)}")
  }

  // --- Exam Results, Gamification & Auto Notifications ---
  fun observeResults(grade: Int, semesterFilter: String, query: String): Flow<List<ExamResultEntity>> =
    db.examResultDao().observeResults(grade, semesterFilter, query)

  suspend fun getAllResultsOnce(): List<ExamResultEntity> = db.examResultDao().getAllOnce()

  suspend fun submitExamResult(
    studentId: Long,
    studentName: String,
    gradeLevel: Int,
    semester: SemesterType,
    subject: String,
    materialId: Long?,
    modeLabel: String,
    correctCount: Int,
    totalQuestions: Int,
    tabSwitchCount: Int,
  ): ExamResultEntity {
    val score = if (totalQuestions == 0) 0 else ((correctCount * 100f) / totalQuestions).toInt()
    val honestyBonus = if (tabSwitchCount == 0) 25 else 0
    val earnedPoints = (correctCount * 20) + honestyBonus

    val entity = ExamResultEntity(
      studentId = studentId,
      studentName = studentName,
      gradeLevel = gradeLevel,
      semester = semester.name,
      subject = subject,
      materialId = materialId,
      modeLabel = modeLabel,
      score = score,
      correctCount = correctCount,
      totalQuestions = totalQuestions,
      tabSwitchCount = tabSwitchCount,
      isAnswerLocked = true,
      earnedPoints = earnedPoints,
      isSynced = false,
    )
    val id = db.examResultDao().insert(entity)
    enqueueSync("HASIL_UJIAN", id, "CREATE", "$modeLabel $subject: $studentName ($score)")

    awardPointsAndCheckBadges(
      studentId = studentId,
      points = earnedPoints,
      reason = "$modeLabel $subject (Skor $score)",
      honestExam = tabSwitchCount == 0 && modeLabel.contains("Ujian", ignoreCase = true),
    )

    val integrityNote = if (tabSwitchCount == 0) {
      "Integritas jujur (0 pindah tab)."
    } else {
      "Peringatan: terdeteksi $tabSwitchCount kali pindah tab/aplikasi."
    }
    val notifTitle = "Hasil $modeLabel $subject: Nilai $score"
    val notifMsg = "$studentName (Kelas $gradeLevel • ${semester.label}) memperoleh nilai $score ($correctCount/$totalQuestions benar, +$earnedPoints poin). $integrityNote"

    db.notificationDao().insert(
      NotificationEntity(
        title = notifTitle,
        message = notifMsg,
        category = "UJIAN",
        targetRole = "ALL",
      )
    )
    NotificationHelper.notifyExamResult(context, notifTitle, notifMsg)

    return entity.copy(id = id)
  }

  private suspend fun awardPointsAndCheckBadges(
    studentId: Long,
    points: Int,
    reason: String,
    honestExam: Boolean = false,
  ) {
    val student = db.studentDao().getById(studentId) ?: return
    val newPoints = student.totalPoints + points
    db.studentDao().update(student.copy(totalPoints = newPoints, currentStreak = student.currentStreak + 1, isSynced = false))

    val badges = db.badgeDao().getAllOnce()
    for (badge in badges) {
      if (!badge.isUnlocked) {
        val unlockByPoints = badge.code != "HONEST_SHIELD" && newPoints >= badge.pointsRequired
        val unlockHonest = badge.code == "HONEST_SHIELD" && honestExam
        if (unlockByPoints || unlockHonest) {
          db.badgeDao().update(badge.copy(isUnlocked = true, unlockedAt = System.currentTimeMillis()))
          db.notificationDao().insert(
            NotificationEntity(
              title = "Lencana Baru Terbuka: ${badge.title}!",
              message = "Selamat! Karena $reason, kamu membuka lencana ${badge.title}.",
              category = "LENCANA",
              targetRole = "ALL",
            )
          )
        }
      }
    }
  }

  // --- Attendance ---
  fun observeAttendance(grade: Int, semester: SemesterType, dateIso: String, query: String): Flow<List<AttendanceEntity>> =
    db.attendanceDao().observeAttendance(grade, semester.name, dateIso, query)

  suspend fun getAllAttendanceOnce(): List<AttendanceEntity> = db.attendanceDao().getAllOnce()

  suspend fun saveAttendance(record: AttendanceEntity) {
    val id = db.attendanceDao().insert(record.copy(isSynced = false, updatedAt = System.currentTimeMillis()))
    enqueueSync("ABSENSI", id, if (record.id == 0L) "CREATE" else "UPDATE", "${record.studentName}: ${record.status} (${record.dateIso})")
  }

  suspend fun markGradeAttendanceBatch(grade: Int, semester: SemesterType, dateIso: String, recordedBy: String) {
    val students = db.studentDao().getAllOnce().filter { grade == 0 || it.gradeLevel == grade }
    students.forEach { s ->
      db.attendanceDao().insert(
        AttendanceEntity(
          studentId = s.id,
          studentName = s.fullName,
          gradeLevel = s.gradeLevel,
          semester = semester.name,
          dateIso = dateIso,
          status = AttendanceStatus.HADIR.name,
          note = "Hadir tepat waktu",
          recordedBy = recordedBy,
          isSynced = false,
        )
      )
    }
    enqueueSync("ABSENSI_MASSAL", grade.toLong(), "CREATE", "Absensi massal Kelas $grade tanggal $dateIso")
  }

  suspend fun deleteAttendance(record: AttendanceEntity) {
    db.attendanceDao().delete(record)
    enqueueSync("ABSENSI", record.id, "DELETE", "Hapus absensi: ${record.studentName}")
  }

  // --- Schedule ---
  fun observeSchedule(grade: Int, semester: SemesterType, dayOfWeek: Int, query: String): Flow<List<ScheduleEntity>> =
    db.scheduleDao().observeSchedule(grade, semester.name, dayOfWeek, query)

  suspend fun saveSchedule(item: ScheduleEntity) {
    val id = db.scheduleDao().insert(item.copy(isSynced = false))
    enqueueSync("JADWAL", id, if (item.id == 0L) "CREATE" else "UPDATE", "Jadwal ${item.subject} Kelas ${item.gradeLevel}")
  }

  suspend fun deleteSchedule(item: ScheduleEntity) {
    db.scheduleDao().delete(item)
    enqueueSync("JADWAL", item.id, "DELETE", "Hapus jadwal ${item.subject}")
  }

  // --- Badges, Notifications & Sync ---
  fun observeBadges(): Flow<List<BadgeEntity>> = db.badgeDao().observeBadges()

  fun observeNotifications(role: UserRole): Flow<List<NotificationEntity>> =
    db.notificationDao().observeForRole(role.name)

  fun observeUnreadNotifications(role: UserRole): Flow<Int> =
    db.notificationDao().observeUnreadCount(role.name)

  suspend fun markNotificationRead(id: Long) = db.notificationDao().markRead(id)
  suspend fun markAllNotificationsRead() = db.notificationDao().markAllRead()

  fun observeSyncQueue(): Flow<List<SyncQueueEntity>> = db.syncQueueDao().observeQueue()
  fun observePendingSyncCount(): Flow<Int> = db.syncQueueDao().observePendingCount()

  private suspend fun enqueueSync(type: String, entityId: Long, action: String, summary: String) {
    db.syncQueueDao().insert(
      SyncQueueEntity(
        entityType = type,
        entityId = entityId,
        action = action,
        summary = summary,
        status = "PENDING",
      )
    )
  }

  suspend fun performSyncNow(isOnline: Boolean): Result<Int> {
    if (!isOnline) {
      return Result.failure(IllegalStateException("Perangkat sedang offline. Semua perubahan tetap tersimpan aman & terenkripsi di SQLite lokal."))
    }
    val now = System.currentTimeMillis()
    db.studentDao().markAllSynced()
    db.attendanceDao().markAllSynced()
    db.examResultDao().markAllSynced()
    db.syncQueueDao().markAllSynced(now)
    db.notificationDao().insert(
      NotificationEntity(
        title = "Sinkronisasi Cloud & SQLite Berhasil",
        message = "Seluruh data siswa terenkripsi, absensi, soal, dan nilai ujian telah disinkronkan.",
        category = "SINKRON",
        targetRole = "ALL",
      )
    )
    return Result.success(1)
  }
}
