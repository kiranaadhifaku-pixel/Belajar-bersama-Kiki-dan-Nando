package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
  @Query("SELECT * FROM users WHERE username = :username AND role = :role LIMIT 1")
  suspend fun findByUsernameAndRole(username: String, role: String): UserEntity?

  @Query("SELECT * FROM users WHERE username = :username LIMIT 1")
  suspend fun findByUsername(username: String): UserEntity?

  @Query("SELECT * FROM users WHERE id = :id LIMIT 1")
  suspend fun getById(id: Long): UserEntity?

  @Query("SELECT * FROM users ORDER BY createdAt ASC")
  fun observeAllUsers(): Flow<List<UserEntity>>

  @Query("SELECT COUNT(*) FROM users")
  suspend fun count(): Int

  @Insert(onConflict = OnConflictStrategy.ABORT)
  suspend fun insert(user: UserEntity): Long

  @Update
  suspend fun update(user: UserEntity)
}

@Dao
interface StudentDao {
  @Query(
    "SELECT * FROM students " +
      "WHERE (:grade = 0 OR gradeLevel = :grade) " +
      "AND (fullName LIKE '%' || :query || '%' OR motivationNote LIKE '%' || :query || '%') " +
      "ORDER BY gradeLevel ASC, fullName ASC"
  )
  fun observeStudents(grade: Int, query: String): Flow<List<StudentEntity>>

  @Query("SELECT * FROM students WHERE id = :id")
  fun observeStudentById(id: Long): Flow<List<StudentEntity>>

  @Query("SELECT * FROM students ORDER BY gradeLevel ASC, fullName ASC")
  suspend fun getAllOnce(): List<StudentEntity>

  @Query("SELECT * FROM students WHERE id = :id LIMIT 1")
  suspend fun getById(id: Long): StudentEntity?

  @Query("SELECT COUNT(*) FROM students")
  suspend fun count(): Int

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insert(student: StudentEntity): Long

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertAll(students: List<StudentEntity>)

  @Update
  suspend fun update(student: StudentEntity)

  @Delete
  suspend fun delete(student: StudentEntity)

  @Query("UPDATE students SET isSynced = 1 WHERE isSynced = 0")
  suspend fun markAllSynced()
}

@Dao
interface MaterialDao {
  @Query(
    "SELECT * FROM learning_materials " +
      "WHERE (:grade = 0 OR gradeLevel = :grade) " +
      "AND (:semester = 'ALL' OR semester = :semester) " +
      "AND (:subject = 'Semua' OR subject = :subject) " +
      "AND (title LIKE '%' || :query || '%' OR summaryText LIKE '%' || :query || '%' OR subject LIKE '%' || :query || '%') " +
      "ORDER BY isCustomNote DESC, chapterNumber ASC, id ASC"
  )
  fun observeMaterials(
    grade: Int,
    semester: String,
    subject: String,
    query: String,
  ): Flow<List<LearningMaterialEntity>>

  @Query("SELECT * FROM learning_materials ORDER BY gradeLevel ASC, semester ASC, chapterNumber ASC")
  fun observeAllMaterials(): Flow<List<LearningMaterialEntity>>

  @Query("SELECT * FROM learning_materials ORDER BY id ASC")
  suspend fun getAllOnce(): List<LearningMaterialEntity>

  @Query("SELECT * FROM learning_materials WHERE id = :id LIMIT 1")
  suspend fun getById(id: Long): LearningMaterialEntity?

  @Query("SELECT COUNT(*) FROM learning_materials")
  suspend fun count(): Int

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insert(material: LearningMaterialEntity): Long

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertAll(materials: List<LearningMaterialEntity>)

  @Update
  suspend fun update(material: LearningMaterialEntity)

  @Delete
  suspend fun delete(material: LearningMaterialEntity)
}

@Dao
interface QuizDao {
  @Query(
    "SELECT * FROM quiz_questions " +
      "WHERE (:grade = 0 OR gradeLevel = :grade) " +
      "AND (:semester = 'ALL' OR semester = :semester) " +
      "AND (:subject = 'Semua' OR subject = :subject) " +
      "AND (questionText LIKE '%' || :query || '%' OR subject LIKE '%' || :query || '%') " +
      "ORDER BY id ASC"
  )
  fun observeQuestions(
    grade: Int,
    semester: String,
    subject: String,
    query: String,
  ): Flow<List<QuizQuestionEntity>>

  @Query("SELECT * FROM quiz_questions WHERE materialId = :materialId ORDER BY id ASC")
  suspend fun getByMaterial(materialId: Long): List<QuizQuestionEntity>

  @Query("SELECT * FROM quiz_questions WHERE gradeLevel = :grade AND subject = :subject ORDER BY id ASC")
  suspend fun getByGradeAndSubject(grade: Int, subject: String): List<QuizQuestionEntity>

  @Query("SELECT * FROM quiz_questions WHERE subject = :subject ORDER BY id ASC")
  suspend fun getBySubjectAll(subject: String): List<QuizQuestionEntity>

  @Query(
    "SELECT * FROM quiz_questions " +
      "WHERE (:grade = 0 OR gradeLevel = :grade) " +
      "AND (:semester = 'ALL' OR semester = :semester) " +
      "AND (:subject = 'Semua' OR subject = :subject) " +
      "ORDER BY id ASC"
  )
  suspend fun getExamQuestions(grade: Int, semester: String, subject: String): List<QuizQuestionEntity>

  @Query("SELECT COUNT(*) FROM quiz_questions")
  suspend fun count(): Int

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insert(question: QuizQuestionEntity): Long

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertAll(questions: List<QuizQuestionEntity>)

  @Update
  suspend fun update(question: QuizQuestionEntity)

  @Delete
  suspend fun delete(question: QuizQuestionEntity)
}

@Dao
interface ExamResultDao {
  @Query(
    "SELECT * FROM exam_results " +
      "WHERE studentId = :studentId " +
      "AND (:grade = 0 OR gradeLevel = :grade) " +
      "AND (:semester = 'ALL' OR semester = :semester) " +
      "AND (studentName LIKE '%' || :query || '%' OR subject LIKE '%' || :query || '%') " +
      "ORDER BY completedAt DESC"
  )
  fun observeResultsForStudent(studentId: Long, grade: Int, semester: String, query: String): Flow<List<ExamResultEntity>>

  @Query("SELECT * FROM exam_results WHERE studentId = :studentId ORDER BY completedAt DESC")
  suspend fun getForStudentOnce(studentId: Long): List<ExamResultEntity>

  @Query("SELECT * FROM exam_results ORDER BY completedAt DESC")
  suspend fun getAllOnce(): List<ExamResultEntity>

  @Query("SELECT COUNT(*) FROM exam_results")
  suspend fun count(): Int

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insert(result: ExamResultEntity): Long

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertAll(results: List<ExamResultEntity>)

  @Query("UPDATE exam_results SET isSynced = 1 WHERE isSynced = 0")
  suspend fun markAllSynced()
}

@Dao
interface StudyLogDao {
  @Query(
    "SELECT * FROM study_logs " +
      "WHERE studentId = :studentId " +
      "AND (:grade = 0 OR gradeLevel = :grade) " +
      "AND semester = :semester " +
      "AND (studentName LIKE '%' || :query || '%' OR subject LIKE '%' || :query || '%' OR status LIKE '%' || :query || '%' OR note LIKE '%' || :query || '%') " +
      "ORDER BY dateIso DESC, updatedAt DESC"
  )
  fun observeStudyLogsForStudent(
    studentId: Long,
    grade: Int,
    semester: String,
    query: String,
  ): Flow<List<StudyLogEntity>>

  @Query("SELECT * FROM study_logs WHERE studentId = :studentId ORDER BY dateIso DESC")
  suspend fun getForStudentOnce(studentId: Long): List<StudyLogEntity>

  @Query("SELECT * FROM study_logs ORDER BY dateIso DESC")
  suspend fun getAllOnce(): List<StudyLogEntity>

  @Query("SELECT COUNT(*) FROM study_logs")
  suspend fun count(): Int

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insert(record: StudyLogEntity): Long

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertAll(records: List<StudyLogEntity>)

  @Update
  suspend fun update(record: StudyLogEntity)

  @Delete
  suspend fun delete(record: StudyLogEntity)

  @Query("UPDATE study_logs SET isSynced = 1 WHERE isSynced = 0")
  suspend fun markAllSynced()
}

@Dao
interface ScheduleDao {
  @Query(
    "SELECT * FROM schedule_items " +
      "WHERE gradeLevel = :grade AND semester = :semester " +
      "AND (:dayOfWeek = 0 OR dayOfWeek = :dayOfWeek) " +
      "AND (subject LIKE '%' || :query || '%' OR tutorModeLabel LIKE '%' || :query || '%') " +
      "ORDER BY dayOfWeek ASC, startTime ASC"
  )
  fun observeSchedule(
    grade: Int,
    semester: String,
    dayOfWeek: Int,
    query: String,
  ): Flow<List<ScheduleEntity>>

  @Query("SELECT COUNT(*) FROM schedule_items")
  suspend fun count(): Int

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insert(item: ScheduleEntity): Long

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertAll(items: List<ScheduleEntity>)

  @Update
  suspend fun update(item: ScheduleEntity)

  @Delete
  suspend fun delete(item: ScheduleEntity)
}

@Dao
interface BadgeDao {
  @Query("SELECT * FROM badges ORDER BY pointsRequired ASC")
  fun observeBadges(): Flow<List<BadgeEntity>>

  @Query("SELECT * FROM badges")
  suspend fun getAllOnce(): List<BadgeEntity>

  @Query("SELECT COUNT(*) FROM badges")
  suspend fun count(): Int

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertAll(badges: List<BadgeEntity>)

  @Update
  suspend fun update(badge: BadgeEntity)
}

@Dao
interface NotificationDao {
  @Query(
    "SELECT * FROM notifications " +
      "WHERE targetRole = 'ALL' OR targetRole = :role " +
      "ORDER BY createdAt DESC"
  )
  fun observeForRole(role: String): Flow<List<NotificationEntity>>

  @Query("SELECT COUNT(*) FROM notifications WHERE (targetRole = 'ALL' OR targetRole = :role) AND isRead = 0")
  fun observeUnreadCount(role: String): Flow<Int>

  @Query("SELECT COUNT(*) FROM notifications")
  suspend fun count(): Int

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insert(notification: NotificationEntity): Long

  @Query("UPDATE notifications SET isRead = 1 WHERE id = :id")
  suspend fun markRead(id: Long)

  @Query("UPDATE notifications SET isRead = 1")
  suspend fun markAllRead()
}

@Dao
interface SyncQueueDao {
  @Query("SELECT * FROM sync_queue ORDER BY createdAt DESC")
  fun observeQueue(): Flow<List<SyncQueueEntity>>

  @Query("SELECT COUNT(*) FROM sync_queue WHERE status = 'PENDING'")
  fun observePendingCount(): Flow<Int>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insert(item: SyncQueueEntity): Long

  @Query("UPDATE sync_queue SET status = 'SYNCED', syncedAt = :timestamp WHERE status = 'PENDING'")
  suspend fun markAllSynced(timestamp: Long)
}
