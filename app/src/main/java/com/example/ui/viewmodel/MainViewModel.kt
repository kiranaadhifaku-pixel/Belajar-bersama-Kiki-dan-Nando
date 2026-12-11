package com.example.ui.viewmodel

import android.app.Application
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.content.FileProvider
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.local.BadgeEntity
import com.example.data.local.ExamResultEntity
import com.example.data.local.LearningMaterialEntity
import com.example.data.local.NotificationEntity
import com.example.data.local.QuizQuestionEntity
import com.example.data.local.ScheduleEntity
import com.example.data.local.SemesterType
import com.example.data.local.StudentDecrypted
import com.example.data.local.StudyLogEntity
import com.example.data.local.SubjectCatalog
import com.example.data.local.SyncQueueEntity
import com.example.data.local.UserEntity
import com.example.data.local.UserRole
import com.example.data.preferences.SessionManager
import com.example.data.repository.AppRepository
import com.example.ui.components.savePickedAvatarToInternalStorage
import com.example.utils.ConnectivityObserver
import com.example.utils.ExcelHelper
import com.example.utils.FamilyLiveSnapshot
import com.example.utils.FamilySyncManager
import com.example.utils.PdfPrintHelper
import com.example.utils.TtsAudioPlayer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

data class AuthUiState(
  val isLoading: Boolean = true,
  val currentUser: UserEntity? = null,
  val errorMessage: String? = null,
  val recoveryQuestion: String? = null,
  val infoMessage: String? = null,
)

@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModel(application: Application) : AndroidViewModel(application) {
  private val db = AppDatabase.getInstance(application)
  private val repository = AppRepository(application, db)
  private val sessionManager = SessionManager(application)
  val connectivity = ConnectivityObserver(application)
  val ttsPlayer = TtsAudioPlayer(application)
  val familySync = FamilySyncManager(application)

  private val _authState = MutableStateFlow(AuthUiState())
  val authState: StateFlow<AuthUiState> = _authState.asStateFlow()

  private val _selectedGrade = MutableStateFlow(4)
  val selectedGrade: StateFlow<Int> = _selectedGrade.asStateFlow()

  private val _selectedSemester = MutableStateFlow(SemesterType.GANJIL)
  val selectedSemester: StateFlow<SemesterType> = _selectedSemester.asStateFlow()

  private val _activeAvatarKey = MutableStateFlow<String?>(null)
  val activeAvatarKey: StateFlow<String?> = _activeAvatarKey.asStateFlow()

  // Search & Filter states
  private val _learnGradeAll = MutableStateFlow(true)
  val learnGradeAll: StateFlow<Boolean> = _learnGradeAll.asStateFlow()
  private val _learnSemesterAll = MutableStateFlow(true)
  val learnSemesterAll: StateFlow<Boolean> = _learnSemesterAll.asStateFlow()
  private val _learnSubjectFilter = MutableStateFlow("Semua")
  val learnSubjectFilter: StateFlow<String> = _learnSubjectFilter.asStateFlow()
  private val _learnQuery = MutableStateFlow("")
  val learnQuery: StateFlow<String> = _learnQuery.asStateFlow()

  private val _studentGradeFilter = MutableStateFlow(0)
  val studentGradeFilter: StateFlow<Int> = _studentGradeFilter.asStateFlow()
  private val _studentQuery = MutableStateFlow("")
  val studentQuery: StateFlow<String> = _studentQuery.asStateFlow()

  private val _studyLogQuery = MutableStateFlow("")
  val studyLogQuery: StateFlow<String> = _studyLogQuery.asStateFlow()

  private val _scheduleDayFilter = MutableStateFlow(0)
  val scheduleDayFilter: StateFlow<Int> = _scheduleDayFilter.asStateFlow()
  private val _scheduleQuery = MutableStateFlow("")
  val scheduleQuery: StateFlow<String> = _scheduleQuery.asStateFlow()

  private val _quizGradeAll = MutableStateFlow(true)
  val quizGradeAll: StateFlow<Boolean> = _quizGradeAll.asStateFlow()
  private val _quizSemesterAll = MutableStateFlow(true)
  val quizSemesterAll: StateFlow<Boolean> = _quizSemesterAll.asStateFlow()
  private val _quizSubjectFilter = MutableStateFlow(SubjectCatalog.MATEMATIKA)
  val quizSubjectFilter: StateFlow<String> = _quizSubjectFilter.asStateFlow()
  private val _quizQuery = MutableStateFlow("")
  val quizQuery: StateFlow<String> = _quizQuery.asStateFlow()

  private val _reportQuery = MutableStateFlow("")
  val reportQuery: StateFlow<String> = _reportQuery.asStateFlow()
  private val _reportSemesterAll = MutableStateFlow(true)
  val reportSemesterAll: StateFlow<Boolean> = _reportSemesterAll.asStateFlow()

  private val _snackbarMessage = MutableStateFlow<String?>(null)
  val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

  // Reactive Streams from SQLite
  val isOnline: StateFlow<Boolean> = connectivity.isOnline

  val materials: StateFlow<List<LearningMaterialEntity>> = combine(
    _selectedGrade,
    _selectedSemester,
    _learnGradeAll,
    _learnSemesterAll,
    combine(_learnSubjectFilter, _learnQuery) { s, q -> s to q },
  ) { grade, sem, allG, allS, (subj, q) ->
    MaterialFilter(
      grade = if (allG) 0 else grade,
      semester = if (allS) "ALL" else sem.name,
      subject = subj,
      query = q,
    )
  }.flatMapLatest { f -> repository.observeMaterials(f.grade, f.semester, f.subject, f.query) }
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val allMaterials: StateFlow<List<LearningMaterialEntity>> = repository.observeAllMaterials()
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val students: StateFlow<List<StudentDecrypted>> = combine(_studentGradeFilter, _studentQuery) { g, q -> g to q }
    .flatMapLatest { (g, q) -> repository.observeStudents(g, q) }
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val allStudents: StateFlow<List<StudentDecrypted>> = repository.observeStudents(0, "")
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val studyLogs: StateFlow<List<StudyLogEntity>> = combine(
    _studentGradeFilter,
    _selectedSemester,
    _studyLogQuery,
  ) { g, sem, q -> Triple(g, sem, q) }
    .flatMapLatest { (g, sem, q) -> repository.observeStudyLogs(g, sem, q) }
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val schedules: StateFlow<List<ScheduleEntity>> = combine(
    _selectedGrade,
    _selectedSemester,
    _scheduleDayFilter,
    _scheduleQuery,
  ) { g, sem, day, q -> Quad(g, sem, day, q) }
    .flatMapLatest { (g, sem, day, q) -> repository.observeSchedule(g, sem, day, q) }
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val quizQuestions: StateFlow<List<QuizQuestionEntity>> = combine(
    _selectedGrade,
    _selectedSemester,
    _quizGradeAll,
    _quizSemesterAll,
    combine(_quizSubjectFilter, _quizQuery) { s, q -> s to q },
  ) { grade, sem, allG, allS, (subj, q) ->
    MaterialFilter(
      grade = if (allG) 0 else grade,
      semester = if (allS) "ALL" else sem.name,
      subject = subj,
      query = q,
    )
  }.flatMapLatest { f -> repository.observeQuestions(f.grade, f.semester, f.subject, f.query) }
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val examResults: StateFlow<List<ExamResultEntity>> = combine(
    _selectedGrade,
    _selectedSemester,
    _reportSemesterAll,
    _reportQuery,
  ) { _, sem, allSem, q ->
    Triple(0, if (allSem) "ALL" else sem.name, q)
  }.flatMapLatest { (g, semStr, q) -> repository.observeResults(g, semStr, q) }
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val badges: StateFlow<List<BadgeEntity>> = repository.observeBadges()
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val notifications: StateFlow<List<NotificationEntity>> = _authState.flatMapLatest { state ->
    val role = runCatching { UserRole.valueOf(state.currentUser?.role ?: "ANAK") }.getOrDefault(UserRole.ANAK)
    repository.observeNotifications(role)
  }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val unreadNotifCount: StateFlow<Int> = _authState.flatMapLatest { state ->
    val role = runCatching { UserRole.valueOf(state.currentUser?.role ?: "ANAK") }.getOrDefault(UserRole.ANAK)
    repository.observeUnreadNotifications(role)
  }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

  val syncQueue: StateFlow<List<SyncQueueEntity>> = repository.observeSyncQueue()
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val pendingSyncCount: StateFlow<Int> = repository.observePendingSyncCount()
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

  // Real-time Family Sync StateFlows
  val isBroadcasting: StateFlow<Boolean> = familySync.isBroadcasting
  val isParentWatching: StateFlow<Boolean> = familySync.isParentWatching
  val localIpAddress: StateFlow<String> = familySync.localIpAddress
  val familyCode: StateFlow<String> = familySync.familyCode
  val liveSnapshot: StateFlow<FamilyLiveSnapshot?> = familySync.liveSnapshot
  val lastSyncStatus: StateFlow<String> = familySync.lastSyncStatus

  init {
    familySync.configureCallbacks(
      provider = {
        val id = _authState.value.currentUser?.linkedStudentId ?: 1L
        runBlocking { repository.buildLiveSnapshot(id) }
      },
      onMotivation = { note ->
        viewModelScope.launch {
          val id = _authState.value.currentUser?.linkedStudentId ?: 1L
          repository.updateMotivationNote(id, note)
          _snackbarMessage.value = "Pesan Penyemangat dari Orang Tua: \"$note\""
        }
      },
    )

    viewModelScope.launch {
      repository.ensureSeeded()
      sessionManager.sessionFlow.collect { prefs ->
        _selectedGrade.value = prefs.selectedGrade
        _selectedSemester.value = prefs.selectedSemester
        _activeAvatarKey.value = prefs.avatarKey
        val user = prefs.userId?.let { repository.getUserById(it) }
        _authState.value = _authState.value.copy(isLoading = false, currentUser = user)
      }
    }
  }

  fun clearSnackbar() { _snackbarMessage.value = null }
  fun showMessage(msg: String) { _snackbarMessage.value = msg }

  fun selectAvatarPreset(presetKey: String) {
    val userId = _authState.value.currentUser?.id ?: return
    _activeAvatarKey.value = presetKey
    viewModelScope.launch {
      sessionManager.saveUserAvatar(userId, presetKey)
      _snackbarMessage.value = "Foto profil berhasil diperbarui!"
    }
  }

  fun selectAvatarFromGallery(uri: Uri) {
    val userId = _authState.value.currentUser?.id ?: return
    viewModelScope.launch {
      val saved = withContext(Dispatchers.IO) {
        savePickedAvatarToInternalStorage(getApplication(), uri, userId)
      }
      if (saved != null) {
        _activeAvatarKey.value = saved
        sessionManager.saveUserAvatar(userId, saved)
        _snackbarMessage.value = "Foto profil dari galeri berhasil dipasang!"
      } else {
        _snackbarMessage.value = "Gagal membaca gambar yang dipilih."
      }
    }
  }

  fun setGradeAndSemester(grade: Int, semester: SemesterType) {
    _selectedGrade.value = grade.coerceIn(1, 6)
    _selectedSemester.value = semester
    viewModelScope.launch { sessionManager.updateGradeAndSemester(grade, semester) }
  }

  fun setLearnScope(allGrades: Boolean, allSemesters: Boolean) {
    _learnGradeAll.value = allGrades
    _learnSemesterAll.value = allSemesters
  }

  fun setLearnFilter(subject: String, query: String) {
    _learnSubjectFilter.value = subject
    _learnQuery.value = query
  }

  fun setStudentFilter(grade: Int, query: String) {
    _studentGradeFilter.value = grade
    _studentQuery.value = query
  }

  fun setStudyLogQuery(query: String) {
    _studyLogQuery.value = query
  }

  fun setScheduleFilter(day: Int, query: String) {
    _scheduleDayFilter.value = day
    _scheduleQuery.value = query
  }

  fun setQuizScope(allGrades: Boolean, allSemesters: Boolean) {
    _quizGradeAll.value = allGrades
    _quizSemesterAll.value = allSemesters
  }

  fun setQuizFilter(subject: String, query: String) {
    _quizSubjectFilter.value = subject
    _quizQuery.value = query
  }

  fun setReportFilter(allSemesters: Boolean, query: String) {
    _reportSemesterAll.value = allSemesters
    _reportQuery.value = query
  }

  // --- Auth Actions ---
  fun login(username: String, password: String, role: UserRole) {
    viewModelScope.launch {
      _authState.value = _authState.value.copy(errorMessage = null, infoMessage = null)
      repository.login(username, password, role)
        .onSuccess { user ->
          sessionManager.saveActiveUser(user.id, user.gradeLevel)
          _authState.value = AuthUiState(isLoading = false, currentUser = user)
        }
        .onFailure { err ->
          _authState.value = _authState.value.copy(errorMessage = err.message)
        }
    }
  }

  fun register(
    username: String,
    displayName: String,
    role: UserRole,
    password: String,
    recoveryQuestion: String,
    recoveryAnswer: String,
    gradeLevel: Int,
  ) {
    viewModelScope.launch {
      _authState.value = _authState.value.copy(errorMessage = null, infoMessage = null)
      repository.registerUser(username, displayName, role, password, recoveryQuestion, recoveryAnswer, gradeLevel)
        .onSuccess { user ->
          sessionManager.saveActiveUser(user.id, user.gradeLevel)
          _authState.value = AuthUiState(isLoading = false, currentUser = user)
        }
        .onFailure { err ->
          _authState.value = _authState.value.copy(errorMessage = err.message)
        }
    }
  }

  fun loadRecoveryQuestion(username: String, role: UserRole) {
    viewModelScope.launch {
      _authState.value = _authState.value.copy(errorMessage = null, infoMessage = null)
      repository.getRecoveryQuestion(username, role)
        .onSuccess { q -> _authState.value = _authState.value.copy(recoveryQuestion = q) }
        .onFailure { err -> _authState.value = _authState.value.copy(recoveryQuestion = null, errorMessage = err.message) }
    }
  }

  fun resetPassword(username: String, role: UserRole, answer: String, newPass: String, onSuccess: () -> Unit) {
    viewModelScope.launch {
      _authState.value = _authState.value.copy(errorMessage = null, infoMessage = null)
      repository.resetPassword(username, role, answer, newPass)
        .onSuccess {
          _authState.value = _authState.value.copy(
            recoveryQuestion = null,
            infoMessage = "Kata sandi berhasil diperbarui! Silakan masuk.",
          )
          onSuccess()
        }
        .onFailure { err -> _authState.value = _authState.value.copy(errorMessage = err.message) }
    }
  }

  fun clearAuthMessages() {
    _authState.value = _authState.value.copy(errorMessage = null, infoMessage = null, recoveryQuestion = null)
  }

  fun logout() {
    ttsPlayer.stop()
    familySync.dispose()
    viewModelScope.launch {
      sessionManager.clearSession()
      _authState.value = AuthUiState(isLoading = false, currentUser = null)
    }
  }

  // --- Learning & Custom Summaries ---
  fun toggleSpeakMaterial(material: LearningMaterialEntity) {
    val active = ttsPlayer.activeMaterialId.value
    if (ttsPlayer.isSpeaking.value && active == material.id) {
      ttsPlayer.stop()
    } else {
      ttsPlayer.speak(material.id, "${material.title}. ${material.audioScript}")
    }
  }

  fun completeMaterial(material: LearningMaterialEntity) {
    val studentId = _authState.value.currentUser?.linkedStudentId ?: 1L
    viewModelScope.launch {
      repository.completeMaterial(material, studentId)
      _snackbarMessage.value = "Hebat! +${material.pointsReward} poin bintang diperoleh!"
    }
  }

  fun saveMaterial(material: LearningMaterialEntity) {
    viewModelScope.launch {
      repository.saveMaterial(material)
      _snackbarMessage.value = "Ringkasan materi '${material.title}' tersimpan."
    }
  }

  fun deleteMaterial(material: LearningMaterialEntity) {
    viewModelScope.launch {
      repository.deleteMaterial(material)
      _snackbarMessage.value = "Ringkasan materi dihapus."
    }
  }

  // --- Quiz & 25-Question Subject Packs ---
  suspend fun loadQuestionsForMaterial(materialId: Long): List<QuizQuestionEntity> =
    repository.getQuestionsForMaterial(materialId)

  suspend fun loadAll25QuestionsForSubject(subject: String): List<QuizQuestionEntity> =
    repository.getQuestionsBySubjectAll(subject)

  suspend fun loadQuestionsForExam(grade: Int, semesterFilter: String, subject: String): List<QuizQuestionEntity> =
    repository.getQuestionsForExam(grade, semesterFilter, subject)

  fun saveQuestion(question: QuizQuestionEntity) {
    viewModelScope.launch {
      repository.saveQuestion(question)
      _snackbarMessage.value = "Soal latihan tersimpan."
    }
  }

  fun deleteQuestion(question: QuizQuestionEntity) {
    viewModelScope.launch {
      repository.deleteQuestion(question)
      _snackbarMessage.value = "Soal dihapus."
    }
  }

  fun importQuestionsFromUri(uri: Uri) {
    viewModelScope.launch {
      try {
        val count = withContext(Dispatchers.IO) {
          getApplication<Application>().contentResolver.openInputStream(uri)?.use { stream ->
            val parsed = ExcelHelper.parseQuestionsFromStream(stream, _selectedGrade.value, _selectedSemester.value)
            repository.importQuestions(parsed)
          } ?: 0
        }
        _snackbarMessage.value = if (count > 0) {
          "Berhasil mengimpor $count soal dari file Excel/CSV!"
        } else {
          "Tidak ada baris soal valid ditemukan. Gunakan Template Excel yang tersedia."
        }
      } catch (e: Exception) {
        _snackbarMessage.value = "Gagal membaca file Excel: ${e.message}"
      }
    }
  }

  fun submitExam(
    subject: String,
    materialId: Long?,
    modeLabel: String,
    correctCount: Int,
    totalQuestions: Int,
    tabSwitchCount: Int,
    onDone: (ExamResultEntity) -> Unit,
  ) {
    viewModelScope.launch {
      val user = _authState.value.currentUser
      val studentId = user?.linkedStudentId ?: 1L
      val studentName = allStudents.value.firstOrNull { it.id == studentId }?.fullName
        ?: user?.displayName ?: "Bima Pratama"
      val res = repository.submitExamResult(
        studentId = studentId,
        studentName = studentName,
        gradeLevel = _selectedGrade.value,
        semester = _selectedSemester.value,
        subject = subject,
        materialId = materialId,
        modeLabel = modeLabel,
        correctCount = correctCount,
        totalQuestions = totalQuestions,
        tabSwitchCount = tabSwitchCount,
      )
      onDone(res)
    }
  }

  fun printExamA4(context: Context, subject: String, includeKey: Boolean) {
    viewModelScope.launch {
      val list = if (subject == "Semua") {
        repository.getQuestionsForExam(0, "ALL", "Semua").take(25)
      } else {
        repository.getQuestionsBySubjectAll(subject)
      }
      if (list.isEmpty()) {
        _snackbarMessage.value = "Belum ada soal pada pilihan mata pelajaran ini untuk dicetak."
      } else {
        PdfPrintHelper.printExamPaperA4(
          context = context,
          title = if (subject == "Semua") "Latihan Gabungan 9 Mata Pelajaran" else "Latihan 25 Soal $subject",
          grade = _selectedGrade.value,
          semester = _selectedSemester.value,
          questions = list,
          includeAnswerKey = includeKey,
        )
      }
    }
  }

  // --- Child Profile CRUD (No student ID / NISN) ---
  fun saveStudent(
    id: Long = 0,
    fullName: String,
    gradeLevel: Int,
    gender: String,
    parentName: String,
    parentContact: String,
    notes: String,
    dailyTargetMinutes: Int,
    motivationNote: String,
    totalPoints: Int = 0,
    currentStreak: Int = 1,
  ) {
    viewModelScope.launch {
      repository.saveStudent(
        id = id,
        fullName = fullName,
        gradeLevel = gradeLevel,
        gender = gender,
        parentName = parentName,
        parentContact = parentContact,
        notes = notes,
        dailyTargetMinutes = dailyTargetMinutes,
        motivationNote = motivationNote,
        totalPoints = totalPoints,
        currentStreak = currentStreak,
      )
      _snackbarMessage.value = "Profil belajar '$fullName' disimpan aman (AES-256)."
    }
  }

  fun deleteStudent(student: StudentDecrypted) {
    viewModelScope.launch {
      repository.deleteStudent(student)
      _snackbarMessage.value = "Profil '${student.fullName}' dihapus."
    }
  }

  fun updateMotivationLocal(studentId: Long, note: String) {
    viewModelScope.launch {
      repository.updateMotivationNote(studentId, note)
      _snackbarMessage.value = "Kalimat penyemangat diperbarui!"
    }
  }

  // --- Study Log & Home Schedule CRUD ---
  fun saveStudyLog(record: StudyLogEntity) {
    viewModelScope.launch {
      repository.saveStudyLog(record)
      _snackbarMessage.value = "Catatan belajar ${record.subject} disimpan."
    }
  }

  fun deleteStudyLog(record: StudyLogEntity) {
    viewModelScope.launch {
      repository.deleteStudyLog(record)
      _snackbarMessage.value = "Catatan belajar dihapus."
    }
  }

  fun saveSchedule(item: ScheduleEntity) {
    viewModelScope.launch {
      repository.saveSchedule(item)
      _snackbarMessage.value = "Jadwal les ${item.subject} tersimpan."
    }
  }

  fun deleteSchedule(item: ScheduleEntity) {
    viewModelScope.launch {
      repository.deleteSchedule(item)
      _snackbarMessage.value = "Jadwal les dihapus."
    }
  }

  // --- Real-Time Separate Phone Monitoring (HP Anak <-> HP Orang Tua) ---
  fun startChildBroadcast(code: String) {
    familySync.startChildBroadcast(code)
  }

  fun stopChildBroadcast() {
    familySync.stopChildBroadcast()
  }

  fun startParentWatch(targetIp: String, code: String) {
    _importedSnapshot.value = null
    familySync.startParentLiveMonitor(targetIp, code)
  }

  fun stopParentWatch() {
    familySync.stopParentLiveMonitor()
  }

  fun sendMotivationToChildDevice(targetIp: String, code: String, note: String) {
    if (note.isBlank()) return
    viewModelScope.launch {
      val studentId = _authState.value.currentUser?.linkedStudentId ?: 1L
      repository.updateMotivationNote(studentId, note)
      if (targetIp.isNotBlank()) {
        val result = withContext(Dispatchers.IO) {
          familySync.sendMotivationToChild(targetIp, code, note)
        }
        result.onSuccess {
          _snackbarMessage.value = "Kalimat semangat terkirim langsung ke HP Anak!"
        }.onFailure {
          _snackbarMessage.value = "Tersimpan lokal. HP Anak belum terhubung langsung (${it.message})."
        }
      } else {
        _snackbarMessage.value = "Kalimat semangat tersimpan di profil anak!"
      }
    }
  }

  fun exportFamilySnapshotJson(context: Context) {
    viewModelScope.launch {
      val studentId = _authState.value.currentUser?.linkedStudentId ?: 1L
      val snap = repository.buildLiveSnapshot(studentId)
      val jsonText = familySync.snapshotToJsonString(snap)
      exportAndShareFile(context, "Pantau_Belajar_KikiNando.json", "application/json") { file ->
        file.writeText(jsonText, Charsets.UTF_8)
      }
    }
  }

  fun importFamilySnapshotFromUri(uri: Uri) {
    viewModelScope.launch {
      try {
        val raw = withContext(Dispatchers.IO) {
          getApplication<Application>().contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() } ?: ""
        }
        familySync.parseSnapshotJsonString(raw)
          .onSuccess { snap ->
            familySync.stopParentLiveMonitor()
            // Reflect imported snapshot directly into FamilySyncManager via JSON
            _importedSnapshot.value = snap
            _snackbarMessage.value = "Laporan real-time milik ${snap.childName} berhasil dimuat di HP Orang Tua!"
          }
          .onFailure {
            _snackbarMessage.value = "File JSON tidak valid untuk pemantauan belajar."
          }
      } catch (e: Exception) {
        _snackbarMessage.value = "Gagal membaca file snapshot: ${e.message}"
      }
    }
  }

  private val _importedSnapshot = MutableStateFlow<FamilyLiveSnapshot?>(null)
  val importedSnapshot: StateFlow<FamilyLiveSnapshot?> = _importedSnapshot.asStateFlow()

  // --- Notifications & Sync ---
  fun markNotifRead(id: Long) {
    viewModelScope.launch { repository.markNotificationRead(id) }
  }

  fun markAllNotifRead() {
    viewModelScope.launch { repository.markAllNotificationsRead() }
  }

  fun syncNow() {
    viewModelScope.launch {
      repository.performSyncNow(isOnline.value)
        .onSuccess { _snackbarMessage.value = "Sinkronisasi selesai! Semua data terenkripsi telah diperbarui." }
        .onFailure { err -> _snackbarMessage.value = err.message }
    }
  }

  // --- Export PDF & Excel (.xlsx) ---
  fun exportExcelTemplateAndShare(context: Context) {
    exportAndShareFile(context, "Template_Soal_KikiNando.xlsx", "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet") { file ->
      FileOutputStream(file).use { out ->
        ExcelHelper.writeXlsx(
          outputStream = out,
          sheetName = "TemplateSoal",
          headers = listOf("Kelas", "Semester", "Mapel", "Pertanyaan", "OpsiA", "OpsiB", "OpsiC", "OpsiD", "Kunci", "AlasanKurikulum"),
          rows = listOf(
            listOf("4", "GANJIL", "Matematika", "Hasil dari 125 + 75 adalah ...", "190", "200", "210", "180", "B", "Sesuai Buku Matematika Kelas IV Kurikulum Merdeka, 125 + 75 = 200."),
            listOf("4", "GENAP", "IPAS", "Gunung berapi terkenal di Jawa Timur yang menjadi tujuan wisata adalah ...", "Gunung Merapi", "Gunung Bromo", "Gunung Rinjani", "Gunung Kerinci", "B", "Sesuai IPAS Kelas IV Profil Jatim, Gunung Bromo berada di Jawa Timur."),
          ),
        )
      }
    }
  }

  fun exportStudentsExcel(context: Context) {
    viewModelScope.launch {
      val list = repository.getAllStudentsDecrypted()
      exportAndShareFile(context, "Profil_Belajar_Anak_KikiNando.xlsx", "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet") { file ->
        FileOutputStream(file).use { out ->
          ExcelHelper.writeXlsx(
            outputStream = out,
            sheetName = "ProfilAnak",
            headers = listOf("Nama Anak", "Kelas", "Orang Tua", "Kontak", "Target Menit/Hari", "Poin", "Streak", "Motivasi", "Catatan"),
            rows = list.map {
              listOf(it.fullName, "Kelas ${it.gradeLevel}", it.parentName, it.parentContact, "${it.dailyTargetMinutes} mnt", it.totalPoints.toString(), "${it.currentStreak} hari", it.motivationNote, it.notes)
            },
          )
        }
      }
    }
  }

  fun exportStudentsPdf(context: Context) {
    viewModelScope.launch {
      val list = repository.getAllStudentsDecrypted()
      exportAndShareFile(context, "Profil_Belajar_Anak_KikiNando.pdf", "application/pdf") { file ->
        FileOutputStream(file).use { out ->
          PdfPrintHelper.exportReportPdf(
            outputStream = out,
            reportTitle = "Profil Belajar di Rumah (Anak & Orang Tua)",
            subtitle = "Dicetak dari Belajar bersama Kiki dan Nando • Enkripsi Privasi AES-256",
            sections = listOf(
              "Daftar Anak Belajar (${list.size} Profil)" to list.mapIndexed { idx, s ->
                "${idx + 1}. ${s.fullName} | Kelas ${s.gradeLevel} SD | Orang Tua: ${s.parentName} | Target: ${s.dailyTargetMinutes} mnt/hari | Poin: ${s.totalPoints}"
              }
            ),
          )
        }
      }
    }
  }

  fun exportReportExcel(context: Context) {
    viewModelScope.launch {
      val results = repository.getAllResultsOnce()
      val logs = repository.getAllStudyLogsOnce()
      exportAndShareFile(context, "Raport_Virtual_KikiNando.xlsx", "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet") { file ->
        FileOutputStream(file).use { out ->
          ExcelHelper.writeXlsx(
            outputStream = out,
            sheetName = "RaportVirtual",
            headers = listOf("Nama Anak", "Kelas", "Semester", "Mata Pelajaran", "Mode", "Nilai", "Benar/Total", "Pindah Tab", "Poin"),
            rows = results.map {
              listOf(it.studentName, "Kelas ${it.gradeLevel}", it.semester, it.subject, it.modeLabel, it.score.toString(), "${it.correctCount}/${it.totalQuestions}", it.tabSwitchCount.toString(), it.earnedPoints.toString())
            } + listOf(listOf("---", "CATATAN", "LES RUMAH", "---", "", "", "", "", "")) + logs.map {
              listOf(it.studentName, "Kelas ${it.gradeLevel}", it.semester, it.subject, it.status, "${it.durationMinutes} mnt", it.dateIso, "-", it.note)
            },
          )
        }
      }
    }
  }

  fun exportReportPdf(context: Context) {
    viewModelScope.launch {
      val results = repository.getAllResultsOnce()
      val logs = repository.getAllStudyLogsOnce()
      val avg = if (results.isEmpty()) 0 else results.map { it.score }.average().toInt()
      val child = repository.getAllStudentsDecrypted().firstOrNull()
      val motivation = child?.motivationNote ?: SubjectCatalog.MOTIVATION_QUOTES.first()
      exportAndShareFile(context, "Raport_Virtual_KikiNando.pdf", "application/pdf") { file ->
        FileOutputStream(file).use { out ->
          PdfPrintHelper.exportReportPdf(
            outputStream = out,
            reportTitle = "Raport Virtual & Progres Belajar di Rumah",
            subtitle = "Kurikulum Merdeka Jawa Timur • Rata-rata Nilai: $avg",
            sections = listOf(
              "Kalimat Motivasi & Penyemangat" to listOf(
                motivation,
                SubjectCatalog.encouragementForScore(avg, child?.fullName ?: "Ananda"),
              ),
              "1. Nilai 9 Mata Pelajaran" to SubjectCatalog.ALL_SUBJECTS.map { subj ->
                val list = results.filter { it.subject == subj }
                if (list.isEmpty()) "• $subj: Belum ada skor latihan"
                else "• $subj: Rata-rata ${list.map { it.score }.average().toInt()} (${list.size}x latihan)"
              },
              "2. Riwayat Kuis & Latihan 25 Soal (${results.size} Catatan)" to results.take(30).map {
                "• ${it.studentName} (Kls ${it.gradeLevel} • ${it.semester}) — ${it.subject} [${it.modeLabel}]: Nilai ${it.score} (${it.correctCount}/${it.totalQuestions})"
              },
              "3. Log Les Privat di Rumah (${logs.size} Catatan)" to logs.take(20).map {
                "• ${it.dateIso} | ${it.subject} (${it.durationMinutes} mnt): ${it.status} — ${it.note}"
              },
            ),
          )
        }
      }
    }
  }

  private fun exportAndShareFile(
    context: Context,
    fileName: String,
    mimeType: String,
    writer: (File) -> Unit,
  ) {
    viewModelScope.launch {
      try {
        val file = withContext(Dispatchers.IO) {
          val dir = File(context.cacheDir, "exports").apply { mkdirs() }
          val target = File(dir, fileName)
          writer(target)
          target
        }
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
          type = mimeType
          putExtra(Intent.EXTRA_STREAM, uri)
          putExtra(Intent.EXTRA_SUBJECT, fileName)
          addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        val chooser = Intent.createChooser(shareIntent, "Bagikan / Simpan $fileName").apply {
          addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(chooser)
        _snackbarMessage.value = "File $fileName siap dibagikan/disimpan!"
      } catch (e: Exception) {
        _snackbarMessage.value = "Ekspor gagal: ${e.message}"
      }
    }
  }

  override fun onCleared() {
    super.onCleared()
    ttsPlayer.shutdown()
    connectivity.dispose()
    familySync.dispose()
  }

  private data class Quad<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)
  private data class MaterialFilter(val grade: Int, val semester: String, val subject: String, val query: String)
}
