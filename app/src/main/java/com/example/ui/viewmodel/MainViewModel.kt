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
import kotlinx.coroutines.flow.flowOf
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

  private val _selectedGrade = MutableStateFlow(1)
  val selectedGrade: StateFlow<Int> = _selectedGrade.asStateFlow()

  private val _selectedSemester = MutableStateFlow(SemesterType.GANJIL)
  val selectedSemester: StateFlow<SemesterType> = _selectedSemester.asStateFlow()

  private val _activeAvatarKey = MutableStateFlow<String?>(null)
  val activeAvatarKey: StateFlow<String?> = _activeAvatarKey.asStateFlow()

  // Search & Filter states (Grade is ALWAYS locked to the logged-in user's class)
  private val _learnSemesterAll = MutableStateFlow(false)
  val learnSemesterAll: StateFlow<Boolean> = _learnSemesterAll.asStateFlow()
  private val _learnSubjectFilter = MutableStateFlow("Semua")
  val learnSubjectFilter: StateFlow<String> = _learnSubjectFilter.asStateFlow()
  private val _learnQuery = MutableStateFlow("")
  val learnQuery: StateFlow<String> = _learnQuery.asStateFlow()

  private val _studyLogQuery = MutableStateFlow("")
  val studyLogQuery: StateFlow<String> = _studyLogQuery.asStateFlow()

  private val _scheduleDayFilter = MutableStateFlow(0)
  val scheduleDayFilter: StateFlow<Int> = _scheduleDayFilter.asStateFlow()
  private val _scheduleQuery = MutableStateFlow("")
  val scheduleQuery: StateFlow<String> = _scheduleQuery.asStateFlow()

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

  val isOnline: StateFlow<Boolean> = connectivity.isOnline

  // Registered accounts & children (for Login / Register only — zero virtual profiles)
  val registeredUsers: StateFlow<List<UserEntity>> = repository.observeRegisteredUsers()
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val registeredStudentsForSignup: StateFlow<List<StudentDecrypted>> = repository.observeStudents(0, "")
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  // Locked student stream: ONLY shows the active logged-in user's own child profile
  val students: StateFlow<List<StudentDecrypted>> = _authState.flatMapLatest { state ->
    val linkedId = state.currentUser?.linkedStudentId
    if (linkedId == null) flowOf(emptyList())
    else repository.observeStudentLocked(linkedId)
  }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val allStudents: StateFlow<List<StudentDecrypted>> = students

  // Locked to _selectedGrade (cannot browse other classes after login)
  val materials: StateFlow<List<LearningMaterialEntity>> = combine(
    _selectedGrade,
    _selectedSemester,
    _learnSemesterAll,
    _learnSubjectFilter,
    _learnQuery,
  ) { grade, sem, allS, subj, q ->
    MaterialFilter(
      grade = grade,
      semester = if (allS) "ALL" else sem.name,
      subject = subj,
      query = q,
    )
  }.flatMapLatest { f -> repository.observeMaterials(f.grade, f.semester, f.subject, f.query) }
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val allMaterials: StateFlow<List<LearningMaterialEntity>> = _selectedGrade.flatMapLatest { g ->
    repository.observeMaterials(g, "ALL", "Semua", "")
  }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val studyLogs: StateFlow<List<StudyLogEntity>> = combine(
    _authState,
    _selectedGrade,
    _selectedSemester,
    _studyLogQuery,
  ) { auth, grade, sem, q ->
    Triple(auth.currentUser?.linkedStudentId, grade, sem to q)
  }.flatMapLatest { (studentId, grade, semQ) ->
    if (studentId == null) flowOf(emptyList())
    else repository.observeStudyLogsForStudent(studentId, grade, semQ.first, semQ.second)
  }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val schedules: StateFlow<List<ScheduleEntity>> = combine(
    _selectedGrade,
    _selectedSemester,
    _scheduleDayFilter,
    _scheduleQuery,
  ) { g, sem, day, q -> Quad(g, sem, day, q) }
    .flatMapLatest { (g, sem, day, q) -> repository.observeSchedule(g, sem, day, q) }
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  // Quiz Questions strictly locked to _selectedGrade
  val quizQuestions: StateFlow<List<QuizQuestionEntity>> = combine(
    _selectedGrade,
    _selectedSemester,
    _quizSemesterAll,
    _quizSubjectFilter,
    _quizQuery,
  ) { grade, sem, allS, subj, q ->
    MaterialFilter(
      grade = grade,
      semester = if (allS) "ALL" else sem.name,
      subject = subj,
      query = q,
    )
  }.flatMapLatest { f -> repository.observeQuestions(f.grade, f.semester, f.subject, f.query) }
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val examResults: StateFlow<List<ExamResultEntity>> = combine(
    _authState,
    _selectedGrade,
    _selectedSemester,
    _reportSemesterAll,
    _reportQuery,
  ) { auth, grade, sem, allSem, q ->
    ResultFilter(
      studentId = auth.currentUser?.linkedStudentId,
      grade = grade,
      semester = if (allSem) "ALL" else sem.name,
      query = q,
    )
  }.flatMapLatest { rf ->
    val sid = rf.studentId
    if (sid == null) flowOf(emptyList())
    else repository.observeResultsForStudent(sid, rf.grade, rf.semester, rf.query)
  }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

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
        val id = _authState.value.currentUser?.linkedStudentId ?: 0L
        runBlocking { repository.buildLiveSnapshot(id) }
      },
      onMotivation = { note ->
        viewModelScope.launch {
          val id = _authState.value.currentUser?.linkedStudentId ?: return@launch
          repository.updateMotivationNote(id, note)
          _snackbarMessage.value = "Pesan Penyemangat dari Orang Tua: \"$note\""
        }
      },
    )

    viewModelScope.launch {
      repository.ensureSeeded()
      sessionManager.sessionFlow.collect { prefs ->
        _selectedSemester.value = prefs.selectedSemester
        _activeAvatarKey.value = prefs.avatarKey
        val user = prefs.userId?.let { repository.getUserById(it) }
        if (prefs.userId != null && user == null) {
          sessionManager.clearSession()
        }
        val lockedGrade = if (user != null) {
          val child = user.linkedStudentId?.let { repository.getStudentByIdDecrypted(it) }
          (child?.gradeLevel ?: user.gradeLevel).coerceIn(1, 6)
        } else {
          prefs.selectedGrade
        }
        _selectedGrade.value = lockedGrade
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

  // Once logged in, grade is strictly locked; only Semester can be switched
  fun setGradeAndSemester(grade: Int, semester: SemesterType) {
    val user = _authState.value.currentUser
    val effectiveGrade = if (user != null) _selectedGrade.value else grade.coerceIn(1, 6)
    if (user != null && grade != _selectedGrade.value) {
      _snackbarMessage.value = "Kelas terkunci pada Kelas ${_selectedGrade.value} SD sesuai profil."
    }
    _selectedGrade.value = effectiveGrade
    _selectedSemester.value = semester
    viewModelScope.launch { sessionManager.updateGradeAndSemester(effectiveGrade, semester) }
  }

  fun setLearnSemesterAll(allSemesters: Boolean) {
    _learnSemesterAll.value = allSemesters
  }

  fun setLearnFilter(subject: String, query: String) {
    _learnSubjectFilter.value = subject
    _learnQuery.value = query
  }

  fun setStudyLogQuery(query: String) {
    _studyLogQuery.value = query
  }

  fun setScheduleFilter(day: Int, query: String) {
    _scheduleDayFilter.value = day
    _scheduleQuery.value = query
  }

  fun setQuizSemesterAll(allSemesters: Boolean) {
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
          val linked = user.linkedStudentId?.let { repository.getStudentByIdDecrypted(it) }
          val lockedGrade = (linked?.gradeLevel ?: user.gradeLevel).coerceIn(1, 6)
          _selectedGrade.value = lockedGrade
          sessionManager.saveActiveUser(user.id, lockedGrade)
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
    existingChildId: Long? = null,
    childNameInput: String = "",
    gender: String = "L",
  ) {
    viewModelScope.launch {
      _authState.value = _authState.value.copy(errorMessage = null, infoMessage = null)
      repository.registerUser(
        username = username,
        displayName = displayName,
        role = role,
        password = password,
        recoveryQuestion = recoveryQuestion,
        recoveryAnswer = recoveryAnswer,
        gradeLevel = gradeLevel,
        existingChildId = existingChildId,
        childNameInput = childNameInput,
        gender = gender,
      )
        .onSuccess { user ->
          _selectedGrade.value = user.gradeLevel.coerceIn(1, 6)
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

  // --- Learning & Custom Summaries (Locked to Active Grade) ---
  fun toggleSpeakMaterial(material: LearningMaterialEntity) {
    val active = ttsPlayer.activeMaterialId.value
    if (ttsPlayer.isSpeaking.value && active == material.id) {
      ttsPlayer.stop()
    } else {
      ttsPlayer.speak(material.id, "${material.title}. ${material.audioScript}")
    }
  }

  fun completeMaterial(material: LearningMaterialEntity) {
    val studentId = _authState.value.currentUser?.linkedStudentId ?: return
    viewModelScope.launch {
      repository.completeMaterial(material, studentId)
      _snackbarMessage.value = "Hebat! +${material.pointsReward} poin bintang diperoleh!"
    }
  }

  fun saveMaterial(material: LearningMaterialEntity) {
    viewModelScope.launch {
      val lockedGrade = _selectedGrade.value
      repository.saveMaterial(material.copy(gradeLevel = lockedGrade))
      _snackbarMessage.value = "Ringkasan materi '${material.title}' (Kelas $lockedGrade) tersimpan."
    }
  }

  fun deleteMaterial(material: LearningMaterialEntity) {
    viewModelScope.launch {
      repository.deleteMaterial(material)
      _snackbarMessage.value = "Ringkasan materi dihapus."
    }
  }

  // --- Quiz & 25-Question Grade+Subject Packs ---
  suspend fun loadQuestionsForMaterial(materialId: Long): List<QuizQuestionEntity> =
    repository.getQuestionsForMaterial(materialId)

  suspend fun load25QuestionsForSubjectInLockedGrade(subject: String): List<QuizQuestionEntity> =
    repository.getQuestionsByGradeAndSubject(_selectedGrade.value, subject)

  suspend fun loadQuestionsForExam(semesterFilter: String, subject: String): List<QuizQuestionEntity> =
    repository.getQuestionsForExam(_selectedGrade.value, semesterFilter, subject)

  fun saveQuestion(question: QuizQuestionEntity) {
    viewModelScope.launch {
      val lockedGrade = _selectedGrade.value
      repository.saveQuestion(question.copy(gradeLevel = lockedGrade))
      _snackbarMessage.value = "Soal latihan Kelas $lockedGrade tersimpan."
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
        val lockedGrade = _selectedGrade.value
        val count = withContext(Dispatchers.IO) {
          getApplication<Application>().contentResolver.openInputStream(uri)?.use { stream ->
            val parsed = ExcelHelper.parseQuestionsFromStream(stream, lockedGrade, _selectedSemester.value)
              .map { it.copy(gradeLevel = lockedGrade) }
            repository.importQuestions(parsed)
          } ?: 0
        }
        _snackbarMessage.value = if (count > 0) {
          "Berhasil mengimpor $count soal Kelas $lockedGrade dari file Excel/CSV!"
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
      val user = _authState.value.currentUser ?: return@launch
      val studentId = user.linkedStudentId ?: return@launch
      val studentName = students.value.firstOrNull { it.id == studentId }?.fullName
        ?: user.displayName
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
      val grade = _selectedGrade.value
      val list = if (subject == "Semua") {
        repository.getQuestionsForExam(grade, "ALL", "Semua").take(25)
      } else {
        repository.getQuestionsByGradeAndSubject(grade, subject)
      }
      if (list.isEmpty()) {
        _snackbarMessage.value = "Belum ada soal Kelas $grade pada mata pelajaran ini untuk dicetak."
      } else {
        PdfPrintHelper.printExamPaperA4(
          context = context,
          title = if (subject == "Semua") "Latihan Gabungan Kelas $grade SD" else "Latihan 25 Soal $subject Kelas $grade",
          grade = grade,
          semester = _selectedSemester.value,
          questions = list,
          includeAnswerKey = includeKey,
        )
      }
    }
  }

  // --- Locked Child Profile Edit (Only own profile, Grade stays locked) ---
  fun saveLockedStudentProfile(
    fullName: String,
    gender: String,
    parentName: String,
    parentContact: String,
    notes: String,
    dailyTargetMinutes: Int,
    motivationNote: String,
  ) {
    val user = _authState.value.currentUser ?: return
    val linkedId = user.linkedStudentId ?: return
    viewModelScope.launch {
      val existing = repository.getStudentByIdDecrypted(linkedId) ?: return@launch
      repository.saveStudent(
        id = linkedId,
        fullName = fullName,
        gradeLevel = existing.gradeLevel,
        gender = gender,
        parentName = parentName,
        parentContact = parentContact,
        notes = notes,
        dailyTargetMinutes = dailyTargetMinutes,
        motivationNote = motivationNote,
        totalPoints = existing.totalPoints,
        currentStreak = existing.currentStreak,
      )
      _snackbarMessage.value = "Profil '${fullName}' diperbarui aman (AES-256). Kelas tetap terkunci."
    }
  }

  fun updateMotivationLocal(studentId: Long, note: String) {
    val activeId = _authState.value.currentUser?.linkedStudentId ?: return
    if (studentId != activeId) return
    viewModelScope.launch {
      repository.updateMotivationNote(activeId, note)
      _snackbarMessage.value = "Kalimat penyemangat diperbarui!"
    }
  }

  // --- Study Log & Home Schedule CRUD (Scoped to Locked Profile & Class) ---
  fun saveStudyLog(record: StudyLogEntity) {
    val user = _authState.value.currentUser ?: return
    val studentId = user.linkedStudentId ?: return
    val childName = students.value.firstOrNull { it.id == studentId }?.fullName ?: user.displayName
    viewModelScope.launch {
      repository.saveStudyLog(
        record.copy(
          studentId = studentId,
          studentName = childName,
          gradeLevel = _selectedGrade.value,
        )
      )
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
      repository.saveSchedule(item.copy(gradeLevel = _selectedGrade.value))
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
    val studentId = _authState.value.currentUser?.linkedStudentId ?: return
    viewModelScope.launch {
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
    val studentId = _authState.value.currentUser?.linkedStudentId ?: return
    viewModelScope.launch {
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

  // --- Export PDF & Excel (.xlsx) Scoped Strictly to Active User's Profile ---
  fun exportExcelTemplateAndShare(context: Context) {
    val g = _selectedGrade.value
    exportAndShareFile(context, "Template_Soal_KikiNando.xlsx", "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet") { file ->
      FileOutputStream(file).use { out ->
        ExcelHelper.writeXlsx(
          outputStream = out,
          sheetName = "TemplateSoal",
          headers = listOf("Kelas", "Semester", "Mapel", "Pertanyaan", "OpsiA", "OpsiB", "OpsiC", "OpsiD", "Kunci", "AlasanKurikulum"),
          rows = listOf(
            listOf(g.toString(), "GANJIL", "Matematika", "Hasil dari 12 + 8 adalah ...", "18", "20", "22", "24", "B", "Sesuai Buku Matematika SD Kurikulum Merdeka, 12 + 8 = 20."),
            listOf(g.toString(), "GENAP", "IPAS", "Gunung berapi terkenal di Jawa Timur yang menjadi tujuan wisata adalah ...", "Gunung Merapi", "Gunung Bromo", "Gunung Rinjani", "Gunung Kerinci", "B", "Sesuai IPAS Profil Jawa Timur, Gunung Bromo berada di Jawa Timur."),
          ),
        )
      }
    }
  }

  fun exportStudentsExcel(context: Context) {
    val studentId = _authState.value.currentUser?.linkedStudentId ?: return
    viewModelScope.launch {
      val s = repository.getStudentByIdDecrypted(studentId) ?: return@launch
      exportAndShareFile(context, "Profil_Belajar_${s.fullName.replace(" ", "_")}.xlsx", "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet") { file ->
        FileOutputStream(file).use { out ->
          ExcelHelper.writeXlsx(
            outputStream = out,
            sheetName = "ProfilAnak",
            headers = listOf("Nama Anak", "Kelas", "Orang Tua", "Kontak", "Target Menit/Hari", "Poin", "Streak", "Motivasi", "Catatan"),
            rows = listOf(
              listOf(s.fullName, "Kelas ${s.gradeLevel}", s.parentName, s.parentContact, "${s.dailyTargetMinutes} mnt", s.totalPoints.toString(), "${s.currentStreak} hari", s.motivationNote, s.notes)
            ),
          )
        }
      }
    }
  }

  fun exportStudentsPdf(context: Context) {
    val studentId = _authState.value.currentUser?.linkedStudentId ?: return
    viewModelScope.launch {
      val s = repository.getStudentByIdDecrypted(studentId) ?: return@launch
      exportAndShareFile(context, "Profil_Belajar_${s.fullName.replace(" ", "_")}.pdf", "application/pdf") { file ->
        FileOutputStream(file).use { out ->
          PdfPrintHelper.exportReportPdf(
            outputStream = out,
            reportTitle = "Profil Belajar di Rumah — ${s.fullName}",
            subtitle = "Belajar bersama Kiki dan Nando • Kelas ${s.gradeLevel} SD • Enkripsi AES-256",
            sections = listOf(
              "Identitas Profil Terkunci" to listOf(
                "Nama Anak: ${s.fullName}",
                "Kelas: Kelas ${s.gradeLevel} SD",
                "Orang Tua / Pendamping: ${s.parentName} (${s.parentContact})",
                "Target Les Harian: ${s.dailyTargetMinutes} menit/hari",
                "Total Poin Bintang: ${s.totalPoints} • Streak: ${s.currentStreak} hari",
                "Catatan: ${s.notes}",
              )
            ),
          )
        }
      }
    }
  }

  fun exportReportExcel(context: Context) {
    val studentId = _authState.value.currentUser?.linkedStudentId ?: return
    viewModelScope.launch {
      val results = repository.getResultsForStudentOnce(studentId)
      val logs = repository.getStudyLogsForStudentOnce(studentId)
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
    val user = _authState.value.currentUser ?: return
    val studentId = user.linkedStudentId ?: return
    viewModelScope.launch {
      val results = repository.getResultsForStudentOnce(studentId)
      val logs = repository.getStudyLogsForStudentOnce(studentId)
      val avg = if (results.isEmpty()) 0 else results.map { it.score }.average().toInt()
      val child = repository.getStudentByIdDecrypted(studentId)
      val childName = child?.fullName ?: user.displayName
      val motivation = child?.motivationNote ?: SubjectCatalog.MOTIVATION_QUOTES.first()
      exportAndShareFile(context, "Raport_Virtual_KikiNando.pdf", "application/pdf") { file ->
        FileOutputStream(file).use { out ->
          PdfPrintHelper.exportReportPdf(
            outputStream = out,
            reportTitle = "Raport Virtual — $childName (Kelas ${_selectedGrade.value} SD)",
            subtitle = "Kurikulum Merdeka Jawa Timur • Rata-rata Nilai: $avg",
            sections = listOf(
              "Kalimat Motivasi & Penyemangat" to listOf(
                motivation,
                SubjectCatalog.encouragementForScore(avg, childName),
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
  private data class ResultFilter(val studentId: Long?, val grade: Int, val semester: String, val query: String)
}
