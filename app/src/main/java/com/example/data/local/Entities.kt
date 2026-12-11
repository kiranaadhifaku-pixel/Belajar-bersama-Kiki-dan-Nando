package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class UserRole(val label: String) {
  ANAK("Anak / Murid"),
  ORANG_TUA("Orang Tua"),
}

enum class SemesterType(val label: String, val shortLabel: String) {
  GANJIL("Semester Ganjil", "Ganjil"),
  GENAP("Semester Genap", "Genap"),
}

enum class StudyStatus(val label: String) {
  SELESAI("Selesai Les"),
  BERJALAN("Sedang Belajar"),
  TERJADWAL("Terjadwal"),
}

@Entity(tableName = "users")
data class UserEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val username: String,
  val displayName: String,
  val role: String, // UserRole.name (ANAK or ORANG_TUA)
  val passwordHash: String,
  val passwordSalt: String,
  val recoveryQuestion: String,
  val recoveryAnswerHash: String,
  val recoverySalt: String,
  val gradeLevel: Int = 4,
  val linkedStudentId: Long? = null,
  val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "students")
data class StudentEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val fullName: String,
  val gradeLevel: Int, // 1..6
  val gender: String, // "L" or "P"
  val parentNameEncrypted: String,
  val parentContactEncrypted: String,
  val notesEncrypted: String,
  val dailyTargetMinutes: Int = 30,
  val motivationNote: String = "Terus semangat belajar di rumah bersama Kiki & Nando!",
  val totalPoints: Int = 0,
  val currentStreak: Int = 1,
  val isSynced: Boolean = true,
  val updatedAt: Long = System.currentTimeMillis(),
)

data class StudentDecrypted(
  val id: Long,
  val fullName: String,
  val gradeLevel: Int,
  val gender: String,
  val parentName: String,
  val parentContact: String,
  val notes: String,
  val dailyTargetMinutes: Int,
  val motivationNote: String,
  val totalPoints: Int,
  val currentStreak: Int,
  val isSynced: Boolean,
  val updatedAt: Long,
)

@Entity(tableName = "learning_materials")
data class LearningMaterialEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val title: String,
  val subject: String,
  val gradeLevel: Int, // 1..6
  val semester: String, // SemesterType.name
  val chapterNumber: Int,
  val summaryText: String, // Long, easy-to-understand private-tutor style summary
  val audioScript: String,
  val keyPoints: String, // newline-separated bullet points
  val curriculumRef: String,
  val estimatedMinutes: Int = 15,
  val pointsReward: Int = 50,
  val isCompleted: Boolean = false,
  val isCustomNote: Boolean = false,
  val isSynced: Boolean = true,
)

@Entity(tableName = "quiz_questions")
data class QuizQuestionEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val materialId: Long? = null,
  val subject: String,
  val gradeLevel: Int, // 1..6
  val semester: String, // SemesterType.name
  val questionText: String,
  val optionA: String,
  val optionB: String,
  val optionC: String,
  val optionD: String,
  val correctOptionIndex: Int, // 0..3
  val curriculumExplanation: String,
  val pointsValue: Int = 20,
  val isExamQuestion: Boolean = false,
  val isSynced: Boolean = true,
)

@Entity(tableName = "exam_results")
data class ExamResultEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val studentId: Long,
  val studentName: String,
  val gradeLevel: Int,
  val semester: String, // SemesterType.name
  val subject: String,
  val materialId: Long? = null,
  val modeLabel: String, // "Latihan 25 Soal", "Kuis Materi", or "Simulasi Ujian"
  val score: Int, // 0..100
  val correctCount: Int,
  val totalQuestions: Int,
  val tabSwitchCount: Int = 0,
  val isAnswerLocked: Boolean = true,
  val earnedPoints: Int = 0,
  val completedAt: Long = System.currentTimeMillis(),
  val isSynced: Boolean = false,
)

@Entity(tableName = "study_logs")
data class StudyLogEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val studentId: Long,
  val studentName: String,
  val gradeLevel: Int,
  val semester: String, // SemesterType.name
  val dateIso: String, // yyyy-MM-dd
  val subject: String,
  val durationMinutes: Int = 25,
  val status: String, // StudyStatus.name
  val note: String = "",
  val parentFeedback: String = "",
  val isSynced: Boolean = false,
  val updatedAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "schedule_items")
data class ScheduleEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val gradeLevel: Int,
  val semester: String, // SemesterType.name
  val dayOfWeek: Int, // 1=Senin .. 7=Minggu
  val startTime: String,
  val endTime: String,
  val subject: String,
  val tutorModeLabel: String, // e.g. "Les Privat Ringkasan", "Latihan 25 Soal", "Didampingi Orang Tua"
  val targetNote: String,
  val materialId: Long? = null,
  val isSynced: Boolean = true,
)

@Entity(tableName = "badges")
data class BadgeEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val code: String,
  val title: String,
  val description: String,
  val pointsRequired: Int,
  val iconType: String, // STAR, BOOK, SHIELD, TROPHY, HEART
  val isUnlocked: Boolean = false,
  val unlockedAt: Long? = null,
)

@Entity(tableName = "notifications")
data class NotificationEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val title: String,
  val message: String,
  val category: String, // UJIAN, LENCANA, SINKRON, MOTIVASI
  val targetRole: String, // ALL, ANAK, ORANG_TUA
  val isRead: Boolean = false,
  val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "sync_queue")
data class SyncQueueEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val entityType: String,
  val entityId: Long,
  val action: String,
  val summary: String,
  val status: String = "PENDING", // PENDING, SYNCED
  val createdAt: Long = System.currentTimeMillis(),
  val syncedAt: Long? = null,
)
