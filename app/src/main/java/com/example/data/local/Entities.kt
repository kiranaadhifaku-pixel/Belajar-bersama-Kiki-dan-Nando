package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class UserRole(val label: String) {
  SISWA("Siswa"),
  GURU("Guru"),
  ORANG_TUA("Orang Tua"),
}

enum class SemesterType(val label: String, val shortLabel: String) {
  GANJIL("Semester Ganjil", "Ganjil"),
  GENAP("Semester Genap", "Genap"),
}

enum class AttendanceStatus(val label: String) {
  HADIR("Hadir"),
  IZIN("Izin"),
  SAKIT("Sakit"),
  ALPA("Alpa"),
}

@Entity(tableName = "users")
data class UserEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val username: String,
  val displayName: String,
  val role: String, // UserRole.name
  val passwordHash: String,
  val passwordSalt: String,
  val recoveryQuestion: String,
  val recoveryAnswerHash: String,
  val recoverySalt: String,
  val gradeLevel: Int = 1,
  val linkedStudentId: Long? = null,
  val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "students")
data class StudentEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val nisnEncrypted: String,
  val fullName: String,
  val gradeLevel: Int, // 1..6
  val className: String, // e.g., "4A"
  val gender: String, // "L" or "P"
  val parentNameEncrypted: String,
  val parentContactEncrypted: String,
  val notesEncrypted: String,
  val totalPoints: Int = 0,
  val currentStreak: Int = 1,
  val isSynced: Boolean = true,
  val updatedAt: Long = System.currentTimeMillis(),
)

data class StudentDecrypted(
  val id: Long,
  val nisn: String,
  val fullName: String,
  val gradeLevel: Int,
  val className: String,
  val gender: String,
  val parentName: String,
  val parentContact: String,
  val notes: String,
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
  val summaryText: String,
  val audioScript: String,
  val keyPoints: String, // newline-separated bullet points
  val curriculumRef: String,
  val estimatedMinutes: Int = 10,
  val pointsReward: Int = 50,
  val isCompleted: Boolean = false,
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
  val modeLabel: String, // "Kuis Materi" or "Ujian Terkunci"
  val score: Int, // 0..100
  val correctCount: Int,
  val totalQuestions: Int,
  val tabSwitchCount: Int = 0,
  val isAnswerLocked: Boolean = true,
  val earnedPoints: Int = 0,
  val completedAt: Long = System.currentTimeMillis(),
  val isSynced: Boolean = false,
)

@Entity(tableName = "attendance_records")
data class AttendanceEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val studentId: Long,
  val studentName: String,
  val gradeLevel: Int,
  val semester: String, // SemesterType.name
  val dateIso: String, // yyyy-MM-dd
  val status: String, // AttendanceStatus.name
  val note: String = "",
  val recordedBy: String = "Guru",
  val isSynced: Boolean = false,
  val updatedAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "schedule_items")
data class ScheduleEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val gradeLevel: Int,
  val semester: String, // SemesterType.name
  val dayOfWeek: Int, // 1=Senin .. 6=Sabtu
  val startTime: String,
  val endTime: String,
  val subject: String,
  val teacherName: String,
  val roomName: String,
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
  val category: String, // UJIAN, LENCANA, SINKRON, ABSENSI
  val targetRole: String, // ALL, SISWA, GURU, ORANG_TUA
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
