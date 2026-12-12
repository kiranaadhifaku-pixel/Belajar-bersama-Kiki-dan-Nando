package com.example.data.repository

import android.content.Context
import com.example.data.local.AppDatabase
import com.example.data.local.BadgeEntity
import com.example.data.local.ExamResultEntity
import com.example.data.local.LearningMaterialEntity
import com.example.data.local.NotificationEntity
import com.example.data.local.QuizQuestionEntity
import com.example.data.local.ScheduleEntity
import com.example.data.local.SemesterType
import com.example.data.local.StudentDecrypted
import com.example.data.local.StudentEntity
import com.example.data.local.StudyLogEntity
import com.example.data.local.StudyStatus
import com.example.data.local.SubjectCatalog
import com.example.data.local.SyncQueueEntity
import com.example.data.local.UserEntity
import com.example.data.local.UserRole
import com.example.security.CryptoManager
import com.example.utils.FamilyLiveSnapshot
import com.example.utils.NotificationHelper
import com.example.utils.RemoteResultSummary
import com.example.utils.RemoteStudySummary
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class AppRepository(private val context: Context, private val db: AppDatabase) {

  suspend fun ensureSeeded() {
    db.seedIfEmpty()
  }

  fun observeRegisteredUsers(): Flow<List<UserEntity>> = db.userDao().observeAllUsers()

  // --- Auth & Password Recovery ---
  suspend fun login(username: String, password: String, role: UserRole): Result<UserEntity> {
    val cleanUser = username.trim().lowercase()
    if (cleanUser.isBlank() || password.isBlank()) {
      return Result.failure(IllegalArgumentException("Nama pengguna dan kata sandi wajib diisi."))
    }
    val user = db.userDao().findByUsernameAndRole(cleanUser, role.name)
      ?: return Result.failure(IllegalArgumentException("Akun '${cleanUser}' untuk peran ${role.label} belum terdaftar."))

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
    existingChildId: Long? = null,
    childNameInput: String = "",
    gender: String = "L",
  ): Result<UserEntity> {
    val cleanUser = username.trim().lowercase()
    if (cleanUser.length < 3) return Result.failure(IllegalArgumentException("Username minimal 3 karakter."))
    if (displayName.trim().length < 2) return Result.failure(IllegalArgumentException("Nama lengkap wajib diisi."))
    if (password.length < 5) return Result.failure(IllegalArgumentException("Kata sandi minimal 5 karakter."))
    if (recoveryAnswer.isBlank()) return Result.failure(IllegalArgumentException("Jawaban pemulihan sandi wajib diisi."))
    if (db.userDao().findByUsername(cleanUser) != null) {
      return Result.failure(IllegalArgumentException("Username '$cleanUser' sudah digunakan."))
    }

    val safeGrade = gradeLevel.coerceIn(1, 6)
    val linkedId: Long
    val lockedGrade: Int

    if (role == UserRole.ANAK) {
      val student = StudentEntity(
        fullName = displayName.trim(),
        gradeLevel = safeGrade,
        gender = gender,
        parentNameEncrypted = CryptoManager.encrypt("Orang Tua"),
        parentContactEncrypted = CryptoManager.encrypt("-"),
        notesEncrypted = CryptoManager.encrypt("Target les rutin 30 menit per hari (2 mapel/hari)."),
        dailyTargetMinutes = 30,
        motivationNote = "Semangat belajar 30 menit setiap hari bersama Kiki & Nando, ${displayName.trim()}!",
        totalPoints = 0,
        currentStreak = 1,
        isSynced = false,
      )
      linkedId = db.studentDao().insert(student)
      lockedGrade = safeGrade
    } else {
      val existingChild = existingChildId?.let { db.studentDao().getById(it) }
      if (existingChild != null) {
        linkedId = existingChild.id
        lockedGrade = existingChild.gradeLevel
        db.studentDao().update(
          existingChild.copy(
            parentNameEncrypted = CryptoManager.encrypt(displayName.trim()),
            updatedAt = System.currentTimeMillis(),
            isSynced = false,
          )
        )
      } else {
        val cleanChildName = childNameInput.trim()
        if (cleanChildName.length < 2) {
          return Result.failure(IllegalArgumentException("Masukkan nama ananda atau pilih anak yang sudah terdaftar."))
        }
        val newChild = StudentEntity(
          fullName = cleanChildName,
          gradeLevel = safeGrade,
          gender = gender,
          parentNameEncrypted = CryptoManager.encrypt(displayName.trim()),
          parentContactEncrypted = CryptoManager.encrypt("-"),
          notesEncrypted = CryptoManager.encrypt("Dipantau oleh ${displayName.trim()} (30 menit/hari)."),
          dailyTargetMinutes = 30,
          motivationNote = "Ayah & Ibu bangga melihat $cleanChildName semangat belajar tiap hari!",
          totalPoints = 0,
          currentStreak = 1,
          isSynced = false,
        )
        linkedId = db.studentDao().insert(newChild)
        lockedGrade = safeGrade
      }
    }

    val passSalt = CryptoManager.generateSalt()
    val recSalt = CryptoManager.generateSalt()
    val entity = UserEntity(
      username = cleanUser,
      displayName = displayName.trim(),
      role = role.name,
      passwordHash = CryptoManager.hashPassword(password, passSalt),
      passwordSalt = passSalt,
      recoveryQuestion = recoveryQuestion.trim().ifBlank { "Apa nama maskot di aplikasi ini?" },
      recoveryAnswerHash = CryptoManager.hashPassword(recoveryAnswer.trim().lowercase(), recSalt),
      recoverySalt = recSalt,
      gradeLevel = lockedGrade,
      linkedStudentId = linkedId,
    )
    val id = db.userDao().insert(entity)

    // Unlock starter badge upon real user registration
    val starterBadge = db.badgeDao().getAllOnce().firstOrNull { it.code == "FIRST_STEP" && !it.isUnlocked }
    if (starterBadge != null) {
      db.badgeDao().update(starterBadge.copy(isUnlocked = true, unlockedAt = System.currentTimeMillis()))
    }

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

  // --- Child Profiles (Strictly Locked to Logged-In User's Child Profile) ---
  fun observeStudents(grade: Int, query: String): Flow<List<StudentDecrypted>> {
    return db.studentDao().observeStudents(grade, query).map { list ->
      list.map { decryptStudent(it) }
    }
  }

  fun observeStudentLocked(studentId: Long): Flow<List<StudentDecrypted>> {
    return db.studentDao().observeStudentById(studentId).map { list ->
      list.map { decryptStudent(it) }
    }
  }

  suspend fun getStudentByIdDecrypted(studentId: Long): StudentDecrypted? =
    db.studentDao().getById(studentId)?.let { decryptStudent(it) }

  suspend fun getAllStudentsDecrypted(): List<StudentDecrypted> =
    db.studentDao().getAllOnce().map { decryptStudent(it) }

  private fun decryptStudent(s: StudentEntity): StudentDecrypted = StudentDecrypted(
    id = s.id,
    fullName = s.fullName,
    gradeLevel = s.gradeLevel,
    gender = s.gender,
    parentName = CryptoManager.decrypt(s.parentNameEncrypted),
    parentContact = CryptoManager.decrypt(s.parentContactEncrypted),
    notes = CryptoManager.decrypt(s.notesEncrypted),
    dailyTargetMinutes = s.dailyTargetMinutes,
    motivationNote = s.motivationNote,
    totalPoints = s.totalPoints,
    currentStreak = s.currentStreak,
    isSynced = s.isSynced,
    updatedAt = s.updatedAt,
  )

  suspend fun saveStudent(
    id: Long = 0,
    fullName: String,
    gradeLevel: Int,
    gender: String,
    parentName: String,
    parentContact: String,
    notes: String,
    dailyTargetMinutes: Int = 30,
    motivationNote: String = "Semangat terus belajar bersama Kiki & Nando!",
    totalPoints: Int = 0,
    currentStreak: Int = 1,
  ) {
    val existing = if (id > 0L) db.studentDao().getById(id) else null
    val lockedGrade = existing?.gradeLevel ?: gradeLevel.coerceIn(1, 6)
    val entity = StudentEntity(
      id = id,
      fullName = fullName.trim(),
      gradeLevel = lockedGrade,
      gender = gender,
      parentNameEncrypted = CryptoManager.encrypt(parentName.trim()),
      parentContactEncrypted = CryptoManager.encrypt(parentContact.trim()),
      notesEncrypted = CryptoManager.encrypt(notes.trim()),
      dailyTargetMinutes = dailyTargetMinutes.coerceIn(10, 180),
      motivationNote = motivationNote.trim(),
      totalPoints = existing?.totalPoints ?: totalPoints,
      currentStreak = existing?.currentStreak ?: currentStreak,
      isSynced = false,
      updatedAt = System.currentTimeMillis(),
    )
    val savedId = db.studentDao().insert(entity)
    enqueueSync("PROFIL_ANAK", savedId, if (id == 0L) "CREATE" else "UPDATE", "Profil Anak: ${entity.fullName}")
  }

  suspend fun updateMotivationNote(studentId: Long, note: String) {
    val clean = note.trim()
    if (clean.isEmpty()) return
    val target = db.studentDao().getById(studentId) ?: return
    db.studentDao().update(target.copy(motivationNote = clean, updatedAt = System.currentTimeMillis()))
    db.notificationDao().insert(
      NotificationEntity(
        title = "Pesan Penyemangat dari Orang Tua",
        message = clean,
        category = "MOTIVASI",
        targetRole = UserRole.ANAK.name,
      )
    )
  }

  suspend fun deleteStudent(student: StudentDecrypted) {
    val raw = db.studentDao().getById(student.id) ?: return
    db.studentDao().delete(raw)
    enqueueSync("PROFIL_ANAK", student.id, "DELETE", "Hapus profil: ${student.fullName}")
  }

  // --- Learning Materials & Custom Home Summaries ---
  fun observeMaterials(grade: Int, semesterFilter: String, subject: String, query: String): Flow<List<LearningMaterialEntity>> =
    db.materialDao().observeMaterials(grade, semesterFilter, subject, query)

  fun observeAllMaterials(): Flow<List<LearningMaterialEntity>> =
    db.materialDao().observeAllMaterials()

  suspend fun saveMaterial(material: LearningMaterialEntity) {
    val id = db.materialDao().insert(material.copy(isSynced = false))
    enqueueSync("MATERI", id, if (material.id == 0L) "CREATE" else "UPDATE", "Ringkasan: ${material.title}")
  }

  suspend fun deleteMaterial(material: LearningMaterialEntity) {
    db.materialDao().delete(material)
    enqueueSync("MATERI", material.id, "DELETE", "Hapus ringkasan: ${material.title}")
  }

  suspend fun completeMaterial(material: LearningMaterialEntity, studentId: Long) {
    if (!material.isCompleted) {
      db.materialDao().update(material.copy(isCompleted = true))
      awardPointsAndCheckBadges(studentId, material.pointsReward, "Menyelesaikan les ${material.title}")
      val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
      val st = db.studentDao().getById(studentId) ?: return
      db.studyLogDao().insert(
        StudyLogEntity(
          studentId = studentId,
          studentName = st.fullName,
          gradeLevel = material.gradeLevel,
          semester = material.semester,
          dateIso = today,
          subject = material.subject,
          durationMinutes = material.estimatedMinutes,
          status = StudyStatus.SELESAI.name,
          note = "Selesai baca & audio: ${material.title}",
        )
      )
    }
  }

  // --- Quiz & 25-Question Grade+Subject Packs ---
  fun observeQuestions(grade: Int, semesterFilter: String, subject: String, query: String): Flow<List<QuizQuestionEntity>> =
    db.quizDao().observeQuestions(grade, semesterFilter, subject, query)

  suspend fun getQuestionsForMaterial(materialId: Long): List<QuizQuestionEntity> =
    db.quizDao().getByMaterial(materialId)

  suspend fun getQuestionsByGradeAndSubject(grade: Int, subject: String): List<QuizQuestionEntity> =
    db.quizDao().getByGradeAndSubject(grade, subject)

  suspend fun getQuestionsForExam(grade: Int, semesterFilter: String, subject: String): List<QuizQuestionEntity> =
    db.quizDao().getExamQuestions(grade, semesterFilter, subject)

  suspend fun saveQuestion(question: QuizQuestionEntity) {
    val id = db.quizDao().insert(question.copy(isSynced = false))
    enqueueSync("SOAL", id, if (question.id == 0L) "CREATE" else "UPDATE", "Soal ${question.subject}")
  }

  suspend fun importQuestions(questions: List<QuizQuestionEntity>): Int {
    if (questions.isEmpty()) return 0
    db.quizDao().insertAll(questions)
    enqueueSync("SOAL_EXCEL", 0L, "CREATE", "Impor ${questions.size} soal latihan dari Excel/CSV")
    return questions.size
  }

  suspend fun deleteQuestion(question: QuizQuestionEntity) {
    db.quizDao().delete(question)
    enqueueSync("SOAL", question.id, "DELETE", "Hapus soal: ${question.questionText.take(30)}")
  }

  // --- Exam Results, Gamification & Auto Notifications (Scoped per Student) ---
  fun observeResultsForStudent(
    studentId: Long,
    grade: Int,
    semesterFilter: String,
    query: String,
  ): Flow<List<ExamResultEntity>> =
    db.examResultDao().observeResultsForStudent(studentId, grade, semesterFilter, query)

  suspend fun getResultsForStudentOnce(studentId: Long): List<ExamResultEntity> =
    db.examResultDao().getForStudentOnce(studentId)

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
    val earnedPoints = (correctCount * 10) + honestyBonus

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
    enqueueSync("HASIL_LATIHAN", id, "CREATE", "$modeLabel $subject: $studentName ($score)")

    awardPointsAndCheckBadges(
      studentId = studentId,
      points = earnedPoints,
      reason = "$modeLabel $subject (Skor $score)",
      honestExam = tabSwitchCount == 0 && modeLabel.contains("Ujian", ignoreCase = true),
    )

    val encouragement = SubjectCatalog.encouragementForScore(score, studentName)
    val notifTitle = "Progres Belajar $subject: Nilai $score"
    val notifMsg = "$studentName menyelesaikan $modeLabel $subject ($correctCount/$totalQuestions benar, +$earnedPoints poin). $encouragement"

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

  // --- Home Study Logs (Scoped per Student) ---
  fun observeStudyLogsForStudent(
    studentId: Long,
    grade: Int,
    semester: SemesterType,
    query: String,
  ): Flow<List<StudyLogEntity>> =
    db.studyLogDao().observeStudyLogsForStudent(studentId, grade, semester.name, query)

  suspend fun getStudyLogsForStudentOnce(studentId: Long): List<StudyLogEntity> =
    db.studyLogDao().getForStudentOnce(studentId)

  suspend fun saveStudyLog(record: StudyLogEntity) {
    val id = db.studyLogDao().insert(record.copy(isSynced = false, updatedAt = System.currentTimeMillis()))
    enqueueSync("CATATAN_BELAJAR", id, if (record.id == 0L) "CREATE" else "UPDATE", "${record.subject}: ${record.status}")
  }

  suspend fun deleteStudyLog(record: StudyLogEntity) {
    db.studyLogDao().delete(record)
    enqueueSync("CATATAN_BELAJAR", record.id, "DELETE", "Hapus catatan ${record.subject}")
  }

  // --- Home Tutoring Schedule ---
  fun observeSchedule(grade: Int, semester: SemesterType, dayOfWeek: Int, query: String): Flow<List<ScheduleEntity>> =
    db.scheduleDao().observeSchedule(grade, semester.name, dayOfWeek, query)

  suspend fun saveSchedule(item: ScheduleEntity) {
    val id = db.scheduleDao().insert(item.copy(isSynced = false))
    enqueueSync("JADWAL_LES", id, if (item.id == 0L) "CREATE" else "UPDATE", "Jadwal ${item.subject}")
  }

  suspend fun deleteSchedule(item: ScheduleEntity) {
    db.scheduleDao().delete(item)
    enqueueSync("JADWAL_LES", item.id, "DELETE", "Hapus jadwal ${item.subject}")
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

  suspend fun buildLiveSnapshot(studentId: Long): FamilyLiveSnapshot {
    val child = getStudentByIdDecrypted(studentId)
    val childGrade = child?.gradeLevel ?: 1
    val materials = db.materialDao().getAllOnce().filter { it.gradeLevel == childGrade }
    val results = db.examResultDao().getForStudentOnce(studentId)
    val logs = db.studyLogDao().getForStudentOnce(studentId)
    val avg = if (results.isEmpty()) 0 else results.map { it.score }.average().toInt()
    return FamilyLiveSnapshot(
      childName = child?.fullName ?: "Belum Terdaftar",
      gradeLevel = childGrade,
      totalPoints = child?.totalPoints ?: 0,
      currentStreak = child?.currentStreak ?: 1,
      completedMaterialsCount = materials.count { it.isCompleted },
      totalMaterialsCount = materials.size,
      averageScore = avg,
      latestMotivationNote = child?.motivationNote ?: SubjectCatalog.MOTIVATION_QUOTES.first(),
      recentResults = results.take(10).map {
        RemoteResultSummary(it.subject, it.score, it.correctCount, it.totalQuestions, it.modeLabel, it.tabSwitchCount)
      },
      recentStudyLogs = logs.take(10).map {
        RemoteStudySummary(it.dateIso, it.subject, it.durationMinutes, it.status)
      },
      updatedAt = System.currentTimeMillis(),
    )
  }

  suspend fun performSyncNow(isOnline: Boolean): Result<Int> {
    if (!isOnline) {
      return Result.failure(IllegalStateException("Perangkat sedang offline. Semua progres tetap tersimpan aman & terenkripsi di SQLite lokal."))
    }
    val now = System.currentTimeMillis()
    db.studentDao().markAllSynced()
    db.studyLogDao().markAllSynced()
    db.examResultDao().markAllSynced()
    db.syncQueueDao().markAllSynced(now)
    return Result.success(1)
  }
}
