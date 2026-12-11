package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Database(
  entities = [
    UserEntity::class,
    StudentEntity::class,
    LearningMaterialEntity::class,
    QuizQuestionEntity::class,
    ExamResultEntity::class,
    AttendanceEntity::class,
    ScheduleEntity::class,
    BadgeEntity::class,
    NotificationEntity::class,
    SyncQueueEntity::class,
  ],
  version = 1,
  exportSchema = false,
)
abstract class AppDatabase : RoomDatabase() {
  abstract fun userDao(): UserDao
  abstract fun studentDao(): StudentDao
  abstract fun materialDao(): MaterialDao
  abstract fun quizDao(): QuizDao
  abstract fun examResultDao(): ExamResultDao
  abstract fun attendanceDao(): AttendanceDao
  abstract fun scheduleDao(): ScheduleDao
  abstract fun badgeDao(): BadgeDao
  abstract fun notificationDao(): NotificationDao
  abstract fun syncQueueDao(): SyncQueueDao

  suspend fun seedIfEmpty() = withContext(Dispatchers.IO) {
    if (userDao().count() == 0) {
      CurriculumSeeder.buildInitialUsers().forEach { userDao().insert(it) }
      CurriculumSeeder.buildInitialNotifications().forEach { notificationDao().insert(it) }
    }
    if (studentDao().count() == 0) {
      studentDao().insertAll(CurriculumSeeder.buildInitialStudents())
    }
    if (materialDao().count() == 0) {
      val materials = CurriculumSeeder.buildInitialMaterials()
      materialDao().insertAll(materials)
      val persistedMaterials = CurriculumSeeder.buildInitialMaterials()
      if (quizDao().count() == 0) {
        quizDao().insertAll(CurriculumSeeder.buildInitialQuestions(persistedMaterials))
      }
      if (scheduleDao().count() == 0) {
        scheduleDao().insertAll(CurriculumSeeder.buildInitialSchedules(persistedMaterials))
      }
    }
    if (badgeDao().count() == 0) {
      badgeDao().insertAll(CurriculumSeeder.buildInitialBadges())
    }
    if (attendanceDao().count() == 0) {
      attendanceDao().insertAll(CurriculumSeeder.buildInitialAttendance())
    }
    if (examResultDao().count() == 0) {
      examResultDao().insertAll(CurriculumSeeder.buildInitialResults())
    }
  }

  companion object {
    @Volatile
    private var INSTANCE: AppDatabase? = null

    fun getInstance(context: Context): AppDatabase {
      return INSTANCE ?: synchronized(this) {
        INSTANCE ?: Room.databaseBuilder(
          context.applicationContext,
          AppDatabase::class.java,
          "kiki_nando_kurikulum_merdeka.db",
        )
          .fallbackToDestructiveMigration(dropAllTables = true)
          .build()
          .also { INSTANCE = it }
      }
    }
  }
}
