package com.example.ui.viewmodel

import android.app.Application
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.content.FileProvider
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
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
import com.example.data.local.SyncQueueEntity
import com.example.data.local.UserEntity
import com.example.data.local.UserRole
import com.example.data.preferences.SessionManager
import com.example.data.repository.AppRepository
import com.example.utils.ConnectivityObserver
import com.example.utils.ExcelHelper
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
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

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

  private val _authState = MutableStateFlow(AuthUiState())
  val authState: StateFlow<AuthUiState> = _authState.asStateFlow()

  private val _selectedGrade = MutableStateFlow(4)
  val selectedGrade: StateFlow<Int> = _selectedGrade.asStateFlow()

  private val _selectedSemester = MutableStateFlow(SemesterType.GANJIL)
  val selectedSemester: StateFlow<SemesterType> = _selectedSemester.asStateFlow()

  // Search & Filter states
  private val _learnSubjectFilter = MutableStateFlow("Semua")
  val learnSubjectFilter: StateFlow<String> = _learnSubjectFilter.asStateFlow()
  private val _learnQuery = MutableStateFlow("")
  val learnQuery: StateFlow<String> = _learnQuery.asStateFlow()

  private val _studentGradeFilter = MutableStateFlow(0) // 0 = Semua kelas
  val studentGradeFilter: StateFlow<Int> = _studentGradeFilter.asStateFlow()
  private val _studentQuery = MutableStateFlow("")
  val studentQuery: StateFlow<String> = _studentQuery.asStateFlow()

  private val _attendanceDateFilter = MutableStateFlow("")
  val attendanceDateFilter: StateFlow<String> = _attendanceDateFilter.asStateFlow()
  private val _attendanceQuery = MutableStateFlow("")
  val attendanceQuery: StateFlow<String> = _attendanceQuery.asStateFlow()

  private val _scheduleDayFilter = MutableStateFlow(0) // 0 = Semua hari
  val scheduleDayFilter: StateFlow<Int> = _scheduleDayFilter.asStateFlow()
  private val _scheduleQuery = MutableStateFlow("")
  val scheduleQuery: StateFlow<String> = _scheduleQuery.asStateFlow()

  private val _quizSubjectFilter = MutableStateFlow("Semua")
  val quizSubjectFilter: StateFlow<String> = _quizSubjectFilter.asStateFlow()
  private val _quizQuery = MutableStateFlow("")
  val quizQuery: StateFlow<String> = _quizQuery.asStateFlow()

  private val _reportQuery = MutableStateFlow("")
  val reportQuery: StateFlow<String> = _reportQuery.asStateFlow()
  private val _reportSemesterAll = MutableStateFlow(false)
  val reportSemesterAll: StateFlow<Boolean> = _reportSemesterAll.asStateFlow()

  private val _snackbarMessage = MutableStateFlow<String?>(null)
  val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

  // Reactive Streams from SQLite
  val isOnline: StateFlow<Boolean> = connectivity.isOnline

  val materials: StateFlow<List<LearningMaterialEntity>> = combine(
    _selectedGrade,
    _selectedSemester,
    _learnSubjectFilter,
    _learnQuery,
  ) { grade, sem, subj, q -> Quad(grade, sem, subj, q) }
    .flatMapLatest { (grade, sem, subj, q) -> repository.observeMaterials(grade, sem, subj, q) }
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val allMaterials: StateFlow<List<LearningMaterialEntity>> = repository.observeAllMaterials()
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val students: StateFlow<List<StudentDecrypted>> = combine(_studentGradeFilter, _studentQuery) { g, q -> g to q }
    .flatMapLatest { (g, q) -> repository.observeStudents(g, q) }
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val allStudents: StateFlow<List<StudentDecrypted>> = repository.observeStudents(0, "")
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val attendanceList: StateFlow<List<AttendanceEntity>> = combine(
    _studentGradeFilter,
    _selectedSemester,
    _attendanceDateFilter,
    _attendanceQuery,
  ) { g, sem, d, q -> Quad(g, sem, d, q) }
    .flatMapLatest { (g, sem, d, q) -> repository.observeAttendance(g, sem, d, q) }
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
    _quizSubjectFilter,
    _quizQuery,
  ) { g, sem, subj, q -> Quad(g, sem, subj, q) }
    .flatMapLatest { (g, sem, subj, q) -> repository.observeQuestions(g, sem, subj, q) }
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val examResults: StateFlow<List<ExamResultEntity>> = combine(
    _selectedGrade,
    _selectedSemester,
    _reportSemesterAll,
    _reportQuery,
  ) { g, sem, allSem, q ->
    Triple(0, if (allSem) "ALL" else sem.name, q)
  }.flatMapLatest { (g, semStr, q) -> repository.observeResults(g, semStr, q) }
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val badges: StateFlow<List<BadgeEntity>> = repository.observeBadges()
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val notifications: StateFlow<List<NotificationEntity>> = _authState.flatMapLatest { state ->
    val role = runCatching { UserRole.valueOf(state.currentUser?.role ?: "SISWA") }.getOrDefault(UserRole.SISWA)
    repository.observeNotifications(role)
  }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val unreadNotifCount: StateFlow<Int> = _authState.flatMapLatest { state ->
    val role = runCatching { UserRole.valueOf(state.currentUser?.role ?: "SISWA") }.getOrDefault(UserRole.SISWA)
    repository.observeUnreadNotifications(role)
  }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

  val syncQueue: StateFlow<List<SyncQueueEntity>> = repository.observeSyncQueue()
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val pendingSyncCount: StateFlow<Int> = repository.observePendingSyncCount()
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

  init {
    viewModelScope.launch {
      repository.ensureSeeded()
      sessionManager.sessionFlow.collect { prefs ->
        _selectedGrade.value = prefs.selectedGrade
        _selectedSemester.value = prefs.selectedSemester
        val user = prefs.userId?.let { repository.getUserById(it) }
        _authState.value = _authState.value.copy(isLoading = false, currentUser = user)
      }
    }
  }

  fun clearSnackbar() { _snackbarMessage.value = null }
  fun showMessage(msg: String) { _snackbarMessage.value = msg }

  fun setGradeAndSemester(grade: Int, semester: SemesterType) {
    _selectedGrade.value = grade.coerceIn(1, 6)
    _selectedSemester.value = semester
    viewModelScope.launch { sessionManager.updateGradeAndSemester(grade, semester) }
  }

  fun setLearnFilter(subject: String, query: String) {
    _learnSubjectFilter.value = subject
    _learnQuery.value = query
  }

  fun setStudentFilter(grade: Int, query: String) {
    _studentGradeFilter.value = grade
    _studentQuery.value = query
  }

  fun setAttendanceFilter(dateIso: String, query: String) {
    _attendanceDateFilter.value = dateIso
    _attendanceQuery.value = query
  }

  fun setScheduleFilter(day: Int, query: String) {
    _scheduleDayFilter.value = day
    _scheduleQuery.value = query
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
        .onSuccess { q ->
          _authState.value = _authState.value.copy(recoveryQuestion = q)
        }
        .onFailure { err ->
          _authState.value = _authState.value.copy(recoveryQuestion = null, errorMessage = err.message)
        }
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
        .onFailure { err ->
          _authState.value = _authState.value.copy(errorMessage = err.message)
        }
    }
  }

  fun clearAuthMessages() {
    _authState.value = _authState.value.copy(errorMessage = null, infoMessage = null, recoveryQuestion = null)
  }

  fun logout() {
    ttsPlayer.stop()
    viewModelScope.launch {
      sessionManager.clearSession()
      _authState.value = AuthUiState(isLoading = false, currentUser = null)
    }
  }

  // --- Learning & Audio ---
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
      _snackbarMessage.value = "Materi '${material.title}' disimpan ke SQLite."
    }
  }

  fun deleteMaterial(material: LearningMaterialEntity) {
    viewModelScope.launch {
      repository.deleteMaterial(material)
      _snackbarMessage.value = "Materi dihapus."
    }
  }

  // --- Quiz & Exam ---
  suspend fun loadQuestionsForMaterial(materialId: Long): List<QuizQuestionEntity> =
    repository.getQuestionsForMaterial(materialId)

  suspend fun loadQuestionsForExam(grade: Int, semester: SemesterType, subject: String): List<QuizQuestionEntity> =
    repository.getQuestionsForExam(grade, semester, subject)

  fun saveQuestion(question: QuizQuestionEntity) {
    viewModelScope.launch {
      repository.saveQuestion(question)
      _snackbarMessage.value = "Soal ujian tersimpan."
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
      val list = repository.getQuestionsForExam(_selectedGrade.value, _selectedSemester.value, subject)
      if (list.isEmpty()) {
        _snackbarMessage.value = "Belum ada soal pada filter Kelas/Semester ini untuk dicetak."
      } else {
        PdfPrintHelper.printExamPaperA4(
          context = context,
          title = if (subject == "Semua") "Ujian Terpadu Kurikulum Merdeka" else "Ujian $subject",
          grade = _selectedGrade.value,
          semester = _selectedSemester.value,
          questions = list,
          includeAnswerKey = includeKey,
        )
      }
    }
  }

  // --- Student CRUD ---
  fun saveStudent(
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
    viewModelScope.launch {
      repository.saveStudent(id, nisn, fullName, gradeLevel, className, gender, parentName, parentContact, notes, totalPoints, currentStreak)
      _snackbarMessage.value = "Data siswa '$fullName' disimpan (PII terenkripsi AES-256)."
    }
  }

  fun deleteStudent(student: StudentDecrypted) {
    viewModelScope.launch {
      repository.deleteStudent(student)
      _snackbarMessage.value = "Data siswa '${student.fullName}' dihapus."
    }
  }

  // --- Attendance CRUD ---
  fun saveAttendance(record: AttendanceEntity) {
    viewModelScope.launch {
      repository.saveAttendance(record)
      _snackbarMessage.value = "Absensi ${record.studentName} (${record.status}) disimpan."
    }
  }

  fun markBatchPresentToday(grade: Int) {
    val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
    val recorder = _authState.value.currentUser?.displayName ?: "Guru"
    viewModelScope.launch {
      repository.markGradeAttendanceBatch(grade, _selectedSemester.value, today, recorder)
      _snackbarMessage.value = "Absensi Hadir massal tanggal $today tersimpan."
    }
  }

  fun deleteAttendance(record: AttendanceEntity) {
    viewModelScope.launch {
      repository.deleteAttendance(record)
      _snackbarMessage.value = "Catatan absensi dihapus."
    }
  }

  // --- Schedule CRUD ---
  fun saveSchedule(item: ScheduleEntity) {
    viewModelScope.launch {
      repository.saveSchedule(item)
      _snackbarMessage.value = "Jadwal ${item.subject} tersimpan."
    }
  }

  fun deleteSchedule(item: ScheduleEntity) {
    viewModelScope.launch {
      repository.deleteSchedule(item)
      _snackbarMessage.value = "Jadwal dihapus."
    }
  }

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
        .onSuccess {
          _snackbarMessage.value = "Sinkronisasi selesai! Semua data terenkripsi telah diperbarui."
        }
        .onFailure { err ->
          _snackbarMessage.value = err.message
        }
    }
  }

  // --- Export PDF & Excel (.xlsx) ---
  fun exportExcelTemplateAndShare(context: Context) {
    exportAndShareFile(context, "Template_Soal_Ujian_KikiNando.xlsx", "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet") { file ->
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
      exportAndShareFile(context, "Data_Siswa_KikiNando.xlsx", "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet") { file ->
        FileOutputStream(file).use { out ->
          ExcelHelper.writeXlsx(
            outputStream = out,
            sheetName = "DataSiswa",
            headers = listOf("NISN", "Nama Lengkap", "Kelas", "Ruang", "Gender", "Orang Tua", "Kontak", "Poin", "Catatan"),
            rows = list.map {
              listOf(it.nisn, it.fullName, "Kelas ${it.gradeLevel}", it.className, it.gender, it.parentName, it.parentContact, it.totalPoints.toString(), it.notes)
            },
          )
        }
      }
    }
  }

  fun exportStudentsPdf(context: Context) {
    viewModelScope.launch {
      val list = repository.getAllStudentsDecrypted()
      exportAndShareFile(context, "Data_Siswa_KikiNando.pdf", "application/pdf") { file ->
        FileOutputStream(file).use { out ->
          PdfPrintHelper.exportReportPdf(
            outputStream = out,
            reportTitle = "Daftar Data Siswa SD (Kelas 1–6)",
            subtitle = "Dicetak dari Belajar bersama Kiki dan Nando • Enkripsi Privasi AES-256",
            sections = listOf(
              "Rekap Siswa Terdaftar (${list.size} Siswa)" to list.mapIndexed { idx, s ->
                "${idx + 1}. ${s.fullName} | NISN: ${s.nisn} | Kelas ${s.gradeLevel} (${s.className}) | Wali: ${s.parentName} | Poin: ${s.totalPoints}"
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
      val attendance = repository.getAllAttendanceOnce()
      exportAndShareFile(context, "Raport_Analitik_KikiNando.xlsx", "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet") { file ->
        FileOutputStream(file).use { out ->
          ExcelHelper.writeXlsx(
            outputStream = out,
            sheetName = "RaportDigital",
            headers = listOf("Nama Siswa", "Kelas", "Semester", "Mata Pelajaran", "Mode", "Nilai", "Benar/Total", "Pindah Tab", "Poin"),
            rows = results.map {
              listOf(it.studentName, "Kelas ${it.gradeLevel}", it.semester, it.subject, it.modeLabel, it.score.toString(), "${it.correctCount}/${it.totalQuestions}", it.tabSwitchCount.toString(), it.earnedPoints.toString())
            } + listOf(listOf("---", "REKAP", "ABSENSI", "---", "", "", "", "", "")) + attendance.map {
              listOf(it.studentName, "Kelas ${it.gradeLevel}", it.semester, "Absensi ${it.dateIso}", it.status, "-", "-", "-", it.note)
            },
          )
        }
      }
    }
  }

  fun exportReportPdf(context: Context) {
    viewModelScope.launch {
      val results = repository.getAllResultsOnce()
      val attendance = repository.getAllAttendanceOnce()
      val avg = if (results.isEmpty()) 0 else results.map { it.score }.average().toInt()
      exportAndShareFile(context, "Raport_Digital_KikiNando.pdf", "application/pdf") { file ->
        FileOutputStream(file).use { out ->
          PdfPrintHelper.exportReportPdf(
            outputStream = out,
            reportTitle = "Raport Digital & Analitik Hasil Belajar",
            subtitle = "Kurikulum Merdeka Dinas Pendidikan Jawa Timur • Rata-rata Nilai: $avg",
            sections = listOf(
              "1. Riwayat Nilai Kuis & Ujian (${results.size} Catatan)" to results.map {
                "• ${it.studentName} (Kls ${it.gradeLevel} • ${it.semester}) — ${it.subject} [${it.modeLabel}]: Nilai ${it.score} (${it.correctCount}/${it.totalQuestions}), Pindah Tab: ${it.tabSwitchCount}x"
              },
              "2. Ringkasan Absensi (${attendance.size} Catatan)" to attendance.take(25).map {
                "• ${it.dateIso} | ${it.studentName} (Kls ${it.gradeLevel} • ${it.semester}): ${it.status} — ${it.note}"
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
  }

  private data class Quad<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)
}
