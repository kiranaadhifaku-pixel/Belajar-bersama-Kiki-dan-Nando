package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.R
import com.example.data.local.ExamResultEntity
import com.example.data.local.QuizQuestionEntity
import com.example.data.local.SemesterType
import com.example.data.local.UserRole
import com.example.ui.components.GradeAndSemesterSelector
import com.example.ui.components.SearchInputBar
import com.example.ui.theme.AppBrandColors
import kotlinx.coroutines.delay

@Composable
fun QuizExamScreen(
  userRole: UserRole,
  selectedGrade: Int,
  selectedSemester: SemesterType,
  subjectFilter: String,
  searchQuery: String,
  questions: List<QuizQuestionEntity>,
  activeQuizLaunchQuestions: List<QuizQuestionEntity>?,
  activeQuizTitle: String?,
  onConsumeLaunchedQuiz: () -> Unit,
  onGradeSemesterChange: (Int, SemesterType) -> Unit,
  onFilterChange: (String, String) -> Unit,
  onSaveQuestion: (QuizQuestionEntity) -> Unit,
  onDeleteQuestion: (QuizQuestionEntity) -> Unit,
  onImportExcel: (Uri) -> Unit,
  onDownloadTemplate: () -> Unit,
  onPrintA4: (String, Boolean) -> Unit,
  onSubmitExam: (String, Long?, String, Int, Int, Int, (ExamResultEntity) -> Unit) -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  var isManageTab by remember { mutableStateOf(userRole == UserRole.GURU) }
  var includePrintKey by remember { mutableStateOf(true) }
  var showEditor by remember { mutableStateOf(false) }
  var editingQuestion by remember { mutableStateOf<QuizQuestionEntity?>(null) }

  // Active Quiz/Exam session state
  var sessionQuestions by remember { mutableStateOf<List<QuizQuestionEntity>?>(null) }
  var sessionTitle by remember { mutableStateOf("Ujian Kurikulum Merdeka") }
  var isExamMode by remember { mutableStateOf(false) }
  var completedResult by remember { mutableStateOf<ExamResultEntity?>(null) }
  var completedQuestionReview by remember { mutableStateOf<List<Pair<QuizQuestionEntity, Int?>>>(emptyList()) }

  LaunchedEffect(activeQuizLaunchQuestions) {
    if (!activeQuizLaunchQuestions.isNullOrEmpty()) {
      sessionQuestions = activeQuizLaunchQuestions
      sessionTitle = activeQuizTitle ?: "Kuis Akhir Materi"
      isExamMode = false
      completedResult = null
      onConsumeLaunchedQuiz()
    }
  }

  val excelPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
    uri?.let { onImportExcel(it) }
  }

  val subjects = listOf("Semua", "Bahasa Indonesia", "Matematika", "IPAS", "Pendidikan Pancasila", "Bahasa Jawa", "Seni & Budaya")

  // If currently inside a quiz/exam session or viewing results
  if (sessionQuestions != null) {
    BackHandler { sessionQuestions = null }
    ActiveQuizRunner(
      title = sessionTitle,
      questions = sessionQuestions!!,
      isExamMode = isExamMode,
      onFinish = { correct, total, switches, reviewList ->
        val subj = if (subjectFilter == "Semua") sessionQuestions!!.firstOrNull()?.subject ?: "Terpadu" else subjectFilter
        val matId = sessionQuestions!!.firstOrNull()?.materialId
        val mode = if (isExamMode) "Ujian Terkunci" else "Kuis Materi"
        onSubmitExam(subj, matId, mode, correct, total, switches) { res ->
          sessionQuestions = null
          completedResult = res
          completedQuestionReview = reviewList
        }
      },
      onCancel = { sessionQuestions = null },
    )
    return
  }

  if (completedResult != null) {
    BackHandler { completedResult = null }
    QuizResultSummaryView(
      result = completedResult!!,
      reviewItems = completedQuestionReview,
      onDone = { completedResult = null },
    )
    return
  }

  LazyColumn(
    modifier = modifier.fillMaxSize(),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    item {
      Text("Kuis, Ujian & Bank Soal A4", style = MaterialTheme.typography.headlineSmall)
      Text(
        "Pengunci jawaban, deteksi pindah tab anti-kecurangan, impor Excel & cetak kertas A4.",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }

    item {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .clip(RoundedCornerShape(14.dp))
          .background(MaterialTheme.colorScheme.surfaceVariant)
          .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        FilterChip(
          selected = !isManageTab,
          onClick = { isManageTab = false },
          label = { Text("Kerjakan Kuis / Ujian") },
          modifier = Modifier.weight(1f).testTag("tab_take_quiz"),
        )
        FilterChip(
          selected = isManageTab,
          onClick = { isManageTab = true },
          label = { Text("Kelola Soal, Excel & A4") },
          modifier = Modifier.weight(1f).testTag("tab_manage_questions"),
        )
      }
    }

    item {
      GradeAndSemesterSelector(
        selectedGrade = selectedGrade,
        selectedSemester = selectedSemester,
        onSelect = onGradeSemesterChange,
      )
    }

    item {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        subjects.forEach { subj ->
          FilterChip(
            selected = subjectFilter == subj,
            onClick = { onFilterChange(subj, searchQuery) },
            label = { Text(subj) },
          )
        }
      }
    }

    if (!isManageTab) {
      // Student Quiz & Anti-Cheat Exam Launcher
      item {
        Card(
          shape = RoundedCornerShape(22.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              Icon(Icons.Filled.PlayArrow, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
              Text("Kuis Latihan Interaktif", style = MaterialTheme.typography.titleLarge)
            }
            Text(
              "Tersedia ${questions.size} soal untuk Kelas $selectedGrade (${selectedSemester.label}). Setiap jawaban dilengkapi alasan sesuai buku kurikulum.",
              style = MaterialTheme.typography.bodyMedium,
            )
            Button(
              onClick = {
                if (questions.isNotEmpty()) {
                  sessionQuestions = questions
                  sessionTitle = "Kuis Kelas $selectedGrade (${selectedSemester.shortLabel})"
                  isExamMode = false
                }
              },
              enabled = questions.isNotEmpty(),
              modifier = Modifier.fillMaxWidth().testTag("start_practice_quiz_btn"),
            ) {
              Text("Mulai Kuis Latihan (${questions.size} Soal)")
            }
          }
        }
      }

      item {
        Card(
          shape = RoundedCornerShape(22.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f)),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              Icon(Icons.Filled.Security, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
              Text("Ujian Terkunci Anti-Kecurangan", style = MaterialTheme.typography.titleLarge)
            }
            Text(
              "Dilengkapi pengunci jawaban per nomor, timer otomatis, deteksi pindah tab/aplikasi (auto-kunci pada 3x pelanggaran), dan notifikasi otomatis hasil ke orang tua & guru.",
              style = MaterialTheme.typography.bodyMedium,
            )
            Button(
              onClick = {
                if (questions.isNotEmpty()) {
                  sessionQuestions = questions
                  sessionTitle = "Ujian Terkunci Kelas $selectedGrade (${selectedSemester.shortLabel})"
                  isExamMode = true
                }
              },
              enabled = questions.isNotEmpty(),
              colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
              modifier = Modifier.fillMaxWidth().testTag("start_locked_exam_btn"),
            ) {
              Icon(Icons.Filled.Lock, contentDescription = null)
              Spacer(modifier = Modifier.size(6.dp))
              Text("Mulai Ujian Terkunci")
            }
          }
        }
      }
    } else {
      // Teacher Question Management, Excel Import, A4 Print
      item {
        Card(
          shape = RoundedCornerShape(20.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Impor Excel & Cetak Kertas A4", style = MaterialTheme.typography.titleMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              Button(
                onClick = {
                  excelPicker.launch(
                    arrayOf(
                      "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                      "text/csv",
                      "text/comma-separated-values",
                      "*/*",
                    )
                  )
                },
                modifier = Modifier.weight(1f).testTag("import_excel_btn"),
              ) {
                Icon(Icons.Filled.UploadFile, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.size(4.dp))
                Text("Impor Excel")
              }
              OutlinedButton(
                onClick = onDownloadTemplate,
                modifier = Modifier.weight(1f).testTag("download_excel_template_btn"),
              ) {
                Icon(Icons.Filled.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.size(4.dp))
                Text("Template .xlsx")
              }
            }

            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(checked = includePrintKey, onCheckedChange = { includePrintKey = it })
                Text("Sertakan Kunci & Alasan", style = MaterialTheme.typography.bodyMedium)
              }
              Button(
                onClick = { onPrintA4(subjectFilter, includePrintKey) },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.tertiary),
                modifier = Modifier.testTag("print_exam_a4_btn"),
              ) {
                Icon(Icons.Filled.Print, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.size(4.dp))
                Text("Cetak A4")
              }
            }
          }
        }
      }

      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          SearchInputBar(
            query = searchQuery,
            onQueryChange = { onFilterChange(subjectFilter, it) },
            placeholder = "Cari soal ujian...",
            testTag = "quiz_search_input",
            modifier = Modifier.weight(1f),
          )
          Button(
            onClick = { showEditor = true },
            modifier = Modifier.height(54.dp).testTag("add_question_btn"),
          ) {
            Icon(Icons.Filled.Add, contentDescription = "Tambah Soal")
          }
        }
      }

      items(questions, key = { it.id }) { q ->
        val letters = listOf("A", "B", "C", "D")
        Card(
          shape = RoundedCornerShape(18.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = "Kelas ${q.gradeLevel} • ${q.subject} • Kunci: ${letters.getOrElse(q.correctOptionIndex) { "A" }}",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
              )
              Row {
                IconButton(onClick = { editingQuestion = q }) {
                  Icon(Icons.Filled.Edit, contentDescription = "Ubah Soal")
                }
                IconButton(onClick = { onDeleteQuestion(q) }) {
                  Icon(Icons.Filled.Delete, contentDescription = "Hapus Soal", tint = MaterialTheme.colorScheme.error)
                }
              }
            }
            Text(q.questionText, style = MaterialTheme.typography.titleSmall)
            Text(
              "Pembahasan: ${q.curriculumExplanation}",
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }
    }
  }

  if (showEditor || editingQuestion != null) {
    QuestionEditorDialog(
      initial = editingQuestion,
      defaultGrade = selectedGrade,
      defaultSemester = selectedSemester,
      onSave = { saved ->
        onSaveQuestion(saved)
        showEditor = false
        editingQuestion = null
      },
      onDismiss = {
        showEditor = false
        editingQuestion = null
      },
    )
  }
}

@Composable
private fun ActiveQuizRunner(
  title: String,
  questions: List<QuizQuestionEntity>,
  isExamMode: Boolean,
  onFinish: (Int, Int, Int, List<Pair<QuizQuestionEntity, Int?>>) -> Unit,
  onCancel: () -> Unit,
) {
  var currentIndex by remember { mutableIntStateOf(0) }
  val selectedAnswers = remember { mutableStateMapOf<Int, Int>() }
  val lockedQuestions = remember { mutableStateMapOf<Int, Boolean>() }
  var tabSwitchCount by remember { mutableIntStateOf(0) }
  var showCheatWarning by remember { mutableStateOf(false) }
  var remainingSeconds by remember { mutableIntStateOf(questions.size * 60) }

  val lifecycleOwner = LocalLifecycleOwner.current

  fun submitAll() {
    var correct = 0
    val review = questions.mapIndexed { idx, q ->
      val chosen = selectedAnswers[idx]
      if (chosen == q.correctOptionIndex) correct++
      q to chosen
    }
    onFinish(correct, questions.size, tabSwitchCount, review)
  }

  // Anti-cheating tab/app switch detector via Android Lifecycle ON_PAUSE
  DisposableEffect(lifecycleOwner, isExamMode) {
    val observer = LifecycleEventObserver { _, event ->
      if (isExamMode && event == Lifecycle.Event.ON_PAUSE) {
        tabSwitchCount++
        showCheatWarning = true
        if (tabSwitchCount >= 3) {
          submitAll()
        }
      }
    }
    lifecycleOwner.lifecycle.addObserver(observer)
    onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
  }

  if (isExamMode) {
    LaunchedEffect(Unit) {
      while (remainingSeconds > 0) {
        delay(1000)
        remainingSeconds--
      }
      submitAll()
    }
  }

  val q = questions[currentIndex]
  val chosenIdx = selectedAnswers[currentIndex]
  val isLocked = lockedQuestions[currentIndex] == true
  val options = listOf(q.optionA, q.optionB, q.optionC, q.optionD)
  val letters = listOf("A", "B", "C", "D")

  Column(
    modifier = Modifier
      .fillMaxSize()
      .padding(16.dp)
      .verticalScroll(rememberScrollState()),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Column(modifier = Modifier.weight(1f)) {
        Text(title, style = MaterialTheme.typography.titleLarge)
        Text("Soal ${currentIndex + 1} dari ${questions.size}", style = MaterialTheme.typography.bodyMedium)
      }
      if (isExamMode) {
        Surface(color = MaterialTheme.colorScheme.secondaryContainer, shape = RoundedCornerShape(12.dp)) {
          Text(
            text = "${remainingSeconds / 60}:${(remainingSeconds % 60).toString().padStart(2, '0')}",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
          )
        }
      }
    }

    if (isExamMode) {
      Surface(
        color = if (tabSwitchCount == 0) MaterialTheme.colorScheme.tertiaryContainer else MaterialTheme.colorScheme.errorContainer,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth().testTag("anti_cheat_banner"),
      ) {
        Row(
          modifier = Modifier.padding(10.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Icon(
            imageVector = if (tabSwitchCount == 0) Icons.Filled.Security else Icons.Filled.Warning,
            contentDescription = null,
            tint = if (tabSwitchCount == 0) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.error,
          )
          Text(
            text = if (tabSwitchCount == 0) {
              "Mode Anti-Kecurangan Aktif • Jangan berpindah aplikasi/tab."
            } else {
              "Peringatan Pindah Tab: $tabSwitchCount/3 (Otomatis dikunci pada 3x!)"
            },
            style = MaterialTheme.typography.labelLarge,
          )
        }
      }
    }

    LinearProgressIndicator(
      progress = { (currentIndex + 1).toFloat() / questions.size },
      modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
    )

    Card(
      shape = RoundedCornerShape(22.dp),
      colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
      modifier = Modifier.fillMaxWidth(),
    ) {
      Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(q.subject, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
        Text(q.questionText, style = MaterialTheme.typography.titleLarge)

        options.forEachIndexed { idx, optText ->
          val selected = chosenIdx == idx
          val bg = when {
            selected && isLocked -> MaterialTheme.colorScheme.secondaryContainer
            selected -> MaterialTheme.colorScheme.primaryContainer
            else -> MaterialTheme.colorScheme.surfaceVariant
          }
          Surface(
            color = bg,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(16.dp))
              .border(
                width = if (selected) 2.dp else 0.dp,
                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.2f),
                shape = RoundedCornerShape(16.dp),
              )
              .clickable(enabled = !isLocked) { selectedAnswers[currentIndex] = idx }
              .testTag("quiz_option_$idx"),
          ) {
            Row(
              modifier = Modifier.padding(14.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Text(
                text = "${letters[idx]}.",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
              )
              Text(optText, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
              if (selected && isLocked) {
                Icon(Icons.Filled.Lock, contentDescription = "Terkunci", tint = MaterialTheme.colorScheme.secondary)
              }
            }
          }
        }

        // Answer Lock Button
        OutlinedButton(
          onClick = { if (chosenIdx != null) lockedQuestions[currentIndex] = true },
          enabled = chosenIdx != null && !isLocked,
          modifier = Modifier.fillMaxWidth().testTag("lock_answer_btn"),
        ) {
          Icon(Icons.Filled.Lock, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(modifier = Modifier.size(6.dp))
          Text(if (isLocked) "Jawaban Sudah Dikunci (Aman)" else "Kunci Jawaban Nomor Ini")
        }
      }
    }

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      if (currentIndex > 0) {
        OutlinedButton(
          onClick = { currentIndex-- },
          modifier = Modifier.weight(1f),
        ) { Text("Sebelumnya") }
      } else {
        OutlinedButton(
          onClick = onCancel,
          modifier = Modifier.weight(1f),
        ) { Text("Batal") }
      }

      if (currentIndex < questions.lastIndex) {
        Button(
          onClick = { currentIndex++ },
          modifier = Modifier.weight(1f).testTag("quiz_next_btn"),
        ) { Text("Selanjutnya") }
      } else {
        Button(
          onClick = { submitAll() },
          colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.tertiary),
          modifier = Modifier.weight(1f).testTag("quiz_finish_btn"),
        ) { Text("Kumpulkan Jawaban") }
      }
    }
  }

  if (showCheatWarning) {
    AlertDialog(
      onDismissRequest = { showCheatWarning = false },
      icon = { Icon(Icons.Filled.Warning, contentDescription = null, tint = MaterialTheme.colorScheme.error) },
      title = { Text("Deteksi Pindah Tab / Aplikasi") },
      text = {
        Text("Sistem anti-kecurangan mencatat Anda meninggalkan layar ujian ($tabSwitchCount/3 kali). Tetap fokus di aplikasi agar ujian tidak terkunci otomatis.")
      },
      confirmButton = {
        Button(onClick = { showCheatWarning = false }) { Text("Saya Mengerti") }
      },
    )
  }
}

@Composable
private fun QuizResultSummaryView(
  result: ExamResultEntity,
  reviewItems: List<Pair<QuizQuestionEntity, Int?>>,
  onDone: () -> Unit,
) {
  val letters = listOf("A", "B", "C", "D")
  LazyColumn(
    modifier = Modifier.fillMaxSize(),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    item {
      Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(
          modifier = Modifier.padding(20.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Image(
            painter = painterResource(id = R.drawable.img_trophy_celebration_1796987745605),
            contentDescription = "Piala Prestasi",
            contentScale = ContentScale.Crop,
            modifier = Modifier
              .fillMaxWidth()
              .height(160.dp)
              .clip(RoundedCornerShape(18.dp)),
          )
          Text("Nilai Kamu: ${result.score}", style = MaterialTheme.typography.displaySmall, color = MaterialTheme.colorScheme.primary)
          Text(
            "Benar ${result.correctCount} dari ${result.totalQuestions} soal • +${result.earnedPoints} Poin Bintang!",
            style = MaterialTheme.typography.titleMedium,
          )
          Text(
            text = if (result.tabSwitchCount == 0) {
              "Integritas Jujur: 0 pindah tab • Notifikasi otomatis terkirim ke Orang Tua & Guru."
            } else {
              "Catatan Pengawas: Terdeteksi ${result.tabSwitchCount}x pindah tab • Terekap di Analitik."
            },
            style = MaterialTheme.typography.bodyMedium,
            color = if (result.tabSwitchCount == 0) AppBrandColors.LeafGreen else MaterialTheme.colorScheme.error,
          )
        }
      }
    }

    item {
      Text("Kunci Jawaban & Alasan Buku Kurikulum", style = MaterialTheme.typography.titleLarge)
    }

    items(reviewItems) { (q, chosen) ->
      val isRight = chosen == q.correctOptionIndex
      val options = listOf(q.optionA, q.optionB, q.optionC, q.optionD)
      Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
          containerColor = if (isRight) MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.55f)
          else MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.45f),
        ),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
          Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Icon(
              imageVector = if (isRight) Icons.Filled.CheckCircle else Icons.Filled.Warning,
              contentDescription = null,
              tint = if (isRight) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.error,
            )
            Text(q.questionText, style = MaterialTheme.typography.titleSmall)
          }
          Text(
            "Jawaban Kamu: ${chosen?.let { "${letters[it]}. ${options[it]}" } ?: "Tidak dijawab"}",
            style = MaterialTheme.typography.bodyMedium,
          )
          Text(
            "Jawaban Benar: ${letters[q.correctOptionIndex]}. ${options[q.correctOptionIndex]}",
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.tertiary,
          )
          Surface(color = MaterialTheme.colorScheme.surface, shape = RoundedCornerShape(10.dp)) {
            Text(
              text = "Alasan Kurikulum: ${q.curriculumExplanation}",
              style = MaterialTheme.typography.bodyMedium,
              modifier = Modifier.padding(10.dp),
            )
          }
        }
      }
    }

    item {
      Button(
        onClick = onDone,
        modifier = Modifier.fillMaxWidth().height(50.dp).testTag("quiz_result_done_btn"),
      ) {
        Text("Kembali ke Halaman Kuis")
      }
    }
  }
}

@Composable
private fun QuestionEditorDialog(
  initial: QuizQuestionEntity?,
  defaultGrade: Int,
  defaultSemester: SemesterType,
  onSave: (QuizQuestionEntity) -> Unit,
  onDismiss: () -> Unit,
) {
  var subject by remember { mutableStateOf(initial?.subject ?: "Matematika") }
  var grade by remember { mutableIntStateOf(initial?.gradeLevel ?: defaultGrade) }
  var semester by remember {
    mutableStateOf(
      initial?.semester?.let { runCatching { SemesterType.valueOf(it) }.getOrNull() } ?: defaultSemester
    )
  }
  var qText by remember { mutableStateOf(initial?.questionText ?: "") }
  var optA by remember { mutableStateOf(initial?.optionA ?: "") }
  var optB by remember { mutableStateOf(initial?.optionB ?: "") }
  var optC by remember { mutableStateOf(initial?.optionC ?: "") }
  var optD by remember { mutableStateOf(initial?.optionD ?: "") }
  var correctIdx by remember { mutableIntStateOf(initial?.correctOptionIndex ?: 0) }
  var explanation by remember { mutableStateOf(initial?.curriculumExplanation ?: "") }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text(if (initial == null) "Tambah Soal Ujian" else "Ubah Soal Ujian") },
    text = {
      Column(
        modifier = Modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        OutlinedTextField(value = subject, onValueChange = { subject = it }, label = { Text("Mata Pelajaran") }, singleLine = true)
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          SemesterType.entries.forEach { s ->
            FilterChip(selected = semester == s, onClick = { semester = s }, label = { Text(s.shortLabel) })
          }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
          (1..6).forEach { g ->
            FilterChip(selected = grade == g, onClick = { grade = g }, label = { Text("K$g") })
          }
        }
        OutlinedTextField(value = qText, onValueChange = { qText = it }, label = { Text("Pertanyaan") }, minLines = 2)
        OutlinedTextField(value = optA, onValueChange = { optA = it }, label = { Text("Pilihan A") }, singleLine = true)
        OutlinedTextField(value = optB, onValueChange = { optB = it }, label = { Text("Pilihan B") }, singleLine = true)
        OutlinedTextField(value = optC, onValueChange = { optC = it }, label = { Text("Pilihan C") }, singleLine = true)
        OutlinedTextField(value = optD, onValueChange = { optD = it }, label = { Text("Pilihan D") }, singleLine = true)
        Text("Kunci Jawaban Benar:", style = MaterialTheme.typography.labelLarge)
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          listOf("A", "B", "C", "D").forEachIndexed { idx, l ->
            FilterChip(selected = correctIdx == idx, onClick = { correctIdx = idx }, label = { Text(l) })
          }
        }
        OutlinedTextField(
          value = explanation,
          onValueChange = { explanation = it },
          label = { Text("Alasan Sesuai Buku Kurikulum") },
          minLines = 2,
        )
      }
    },
    confirmButton = {
      Button(
        onClick = {
          if (qText.isNotBlank() && optA.isNotBlank() && optB.isNotBlank()) {
            onSave(
              QuizQuestionEntity(
                id = initial?.id ?: 0L,
                materialId = initial?.materialId,
                subject = subject.trim().ifBlank { "Umum" },
                gradeLevel = grade,
                semester = semester.name,
                questionText = qText.trim(),
                optionA = optA.trim(),
                optionB = optB.trim(),
                optionC = optC.trim().ifBlank { "-" },
                optionD = optD.trim().ifBlank { "-" },
                correctOptionIndex = correctIdx,
                curriculumExplanation = explanation.trim().ifBlank {
                  "Sesuai Buku Kurikulum Merdeka Disdik Jawa Timur Kelas $grade."
                },
                isExamQuestion = true,
              )
            )
          }
        },
      ) { Text("Simpan") }
    },
    dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") } },
  )
}
