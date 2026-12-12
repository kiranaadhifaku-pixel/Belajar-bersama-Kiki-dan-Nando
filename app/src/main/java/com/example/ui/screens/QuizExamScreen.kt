package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.filled.AutoAwesome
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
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
import com.example.data.local.SubjectCatalog
import com.example.ui.components.AnimatedEntranceItem
import com.example.ui.components.GradeAndSemesterSelector
import com.example.ui.components.SearchInputBar
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun QuizExamScreen(
  selectedGrade: Int,
  selectedSemester: SemesterType,
  allSemestersScope: Boolean,
  subjectFilter: String,
  searchQuery: String,
  questions: List<QuizQuestionEntity>,
  activeQuizLaunchQuestions: List<QuizQuestionEntity>?,
  activeQuizTitle: String?,
  onConsumeLaunchedQuiz: () -> Unit,
  onGradeSemesterChange: (Int, SemesterType) -> Unit,
  onSemesterScopeChange: (Boolean) -> Unit,
  onFilterChange: (String, String) -> Unit,
  onLoad25ForSubject: suspend (String) -> List<QuizQuestionEntity>,
  onSaveQuestion: (QuizQuestionEntity) -> Unit,
  onDeleteQuestion: (QuizQuestionEntity) -> Unit,
  onImportExcel: (Uri) -> Unit,
  onDownloadTemplate: () -> Unit,
  onPrintA4: (String, Boolean) -> Unit,
  onSubmitExam: (String, Long?, String, Int, Int, Int, (ExamResultEntity) -> Unit) -> Unit,
  modifier: Modifier = Modifier,
) {
  val scope = rememberCoroutineScope()
  var isManageTab by remember { mutableStateOf(false) }
  var includePrintKey by remember { mutableStateOf(true) }
  var showEditor by remember { mutableStateOf(false) }
  var editingQuestion by remember { mutableStateOf<QuizQuestionEntity?>(null) }

  var sessionQuestions by remember { mutableStateOf<List<QuizQuestionEntity>?>(null) }
  var sessionTitle by remember { mutableStateOf("Latihan 25 Soal") }
  var isExamMode by remember { mutableStateOf(false) }
  var completedResult by remember { mutableStateOf<ExamResultEntity?>(null) }
  var completedQuestionReview by remember { mutableStateOf<List<Pair<QuizQuestionEntity, Int?>>>(emptyList()) }

  LaunchedEffect(activeQuizLaunchQuestions) {
    if (!activeQuizLaunchQuestions.isNullOrEmpty()) {
      sessionQuestions = activeQuizLaunchQuestions
      sessionTitle = activeQuizTitle ?: "Latihan Materi"
      isExamMode = false
      completedResult = null
      onConsumeLaunchedQuiz()
    }
  }

  val excelPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
    uri?.let { onImportExcel(it) }
  }

  val subjects = remember { SubjectCatalog.ALL_SUBJECTS + "Semua" }
  val activeSubject = if (subjectFilter == "Semua") SubjectCatalog.MATEMATIKA else subjectFilter

  if (sessionQuestions != null) {
    BackHandler { sessionQuestions = null }
    ActiveQuizRunner(
      title = sessionTitle,
      questions = sessionQuestions!!,
      isExamMode = isExamMode,
      onFinish = { correct, total, switches, reviewList ->
        val subj = if (subjectFilter == "Semua") sessionQuestions!!.firstOrNull()?.subject ?: SubjectCatalog.MATEMATIKA else subjectFilter
        val matId = sessionQuestions!!.firstOrNull()?.materialId
        val mode = if (isExamMode) "Simulasi Ujian Terkunci" else "Latihan 25 Soal"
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
      Text("Bank Soal Kelas $selectedGrade SD (Per Mapel)", style = MaterialTheme.typography.headlineSmall)
      Text(
        "Setiap mata pelajaran memiliki 25 soal khusus Kelas $selectedGrade SD (13 Ganjil + 12 Genap), pengunci jawaban, anti-curang & cetak A4.",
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
          label = { Text("Kerjakan 25 Soal / Ujian") },
          modifier = Modifier.weight(1f).testTag("tab_take_quiz"),
        )
        FilterChip(
          selected = isManageTab,
          onClick = { isManageTab = true },
          label = { Text("Kelola, Excel & Cetak A4") },
          modifier = Modifier.weight(1f).testTag("tab_manage_questions"),
        )
      }
    }

    item {
      Text(
        text = "Pilih Mata Pelajaran (Kelas $selectedGrade SD):",
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Spacer(modifier = Modifier.height(6.dp))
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
            modifier = Modifier.testTag("quiz_subject_chip_$subj"),
          )
        }
      }
    }

    item {
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        FilterChip(
          selected = allSemestersScope,
          onClick = { onSemesterScopeChange(true) },
          label = { Text("Lengkap 25 Soal (Ganjil+Genap)") },
        )
        FilterChip(
          selected = !allSemestersScope,
          onClick = { onSemesterScopeChange(false) },
          label = { Text("Hanya ${selectedSemester.shortLabel}") },
        )
      }
    }

    item {
      GradeAndSemesterSelector(
        selectedGrade = selectedGrade,
        selectedSemester = selectedSemester,
        onSelect = onGradeSemesterChange,
        isGradeLocked = true,
      )
    }

    if (!isManageTab) {
      item {
        AnimatedEntranceItem(index = 0) {
          Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(
              containerColor = MaterialTheme.colorScheme.primaryContainer,
              contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            ),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
              Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Filled.PlayArrow, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimaryContainer)
                Text("Latihan 25 Soal: $activeSubject (Kls $selectedGrade)", style = MaterialTheme.typography.titleLarge)
              }
              Text(
                "Bank soal khusus Kelas $selectedGrade SD mata pelajaran $activeSubject (${if (allSemestersScope) "25 soal lengkap Ganjil + Genap" else "${questions.size} soal ${selectedSemester.label}"}). Setiap jawaban disertai alasan buku kurikulum.",
                style = MaterialTheme.typography.bodyMedium,
              )
              Button(
                onClick = {
                  scope.launch {
                    val pack = onLoad25ForSubject(activeSubject)
                    if (pack.isNotEmpty()) {
                      sessionQuestions = pack
                      sessionTitle = "Latihan 25 Soal • Kls $selectedGrade • $activeSubject"
                      isExamMode = false
                    }
                  }
                },
                modifier = Modifier.fillMaxWidth().testTag("start_practice_quiz_btn"),
              ) {
                Text("Mulai Latihan 25 Soal $activeSubject")
              }
            }
          }
        }
      }

      item {
        AnimatedEntranceItem(index = 1) {
          Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(
              containerColor = MaterialTheme.colorScheme.secondaryContainer,
              contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
            ),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
              Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Filled.Security, contentDescription = null, tint = MaterialTheme.colorScheme.onSecondaryContainer)
                Text("Ujian Terkunci Anti-Curang (Kls $selectedGrade)", style = MaterialTheme.typography.titleLarge)
              }
              Text(
                "Simulasi ujian Kelas $selectedGrade SD dengan pengunci jawaban per nomor, timer otomatis, deteksi pindah tab/aplikasi (auto-kunci 3x), dan notifikasi ke HP Orang Tua.",
                style = MaterialTheme.typography.bodyMedium,
              )
              Button(
                onClick = {
                  scope.launch {
                    val pack = if (subjectFilter == "Semua") questions else onLoad25ForSubject(activeSubject)
                    if (pack.isNotEmpty()) {
                      sessionQuestions = pack
                      sessionTitle = "Ujian Terkunci • Kls $selectedGrade • $activeSubject"
                      isExamMode = true
                    }
                  }
                },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                modifier = Modifier.fillMaxWidth().testTag("start_locked_exam_btn"),
              ) {
                Icon(Icons.Filled.Lock, contentDescription = null)
                Spacer(modifier = Modifier.size(6.dp))
                Text("Mulai Ujian Terkunci (${questions.size} Soal Kls $selectedGrade)")
              }
            }
          }
        }
      }
    } else {
      item {
        Card(
          shape = RoundedCornerShape(20.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Impor Soal Excel & Cetak Kertas A4 (Orang Tua)", style = MaterialTheme.typography.titleMedium)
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
            placeholder = "Cari soal di bank soal (${questions.size} tampil)...",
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
                text = "Kls ${q.gradeLevel} • ${q.subject} • Kunci: ${letters.getOrElse(q.correctOptionIndex) { "A" }}",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.weight(1f),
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
      defaultSubject = activeSubject,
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
        Surface(
          color = MaterialTheme.colorScheme.secondaryContainer,
          contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
          shape = RoundedCornerShape(12.dp),
        ) {
          Text(
            text = "${remainingSeconds / 60}:${(remainingSeconds % 60).toString().padStart(2, '0')}",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSecondaryContainer,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
          )
        }
      }
    }

    if (isExamMode) {
      val bannerBg = if (tabSwitchCount == 0) MaterialTheme.colorScheme.tertiaryContainer else MaterialTheme.colorScheme.errorContainer
      val bannerFg = if (tabSwitchCount == 0) MaterialTheme.colorScheme.onTertiaryContainer else MaterialTheme.colorScheme.onErrorContainer
      Surface(
        color = bannerBg,
        contentColor = bannerFg,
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
            tint = bannerFg,
          )
          Text(
            text = if (tabSwitchCount == 0) {
              "Mode Anti-Kecurangan Aktif • Jangan berpindah aplikasi/tab."
            } else {
              "Peringatan Pindah Tab: $tabSwitchCount/3 (Otomatis dikunci pada 3x!)"
            },
            style = MaterialTheme.typography.labelLarge,
            color = bannerFg,
          )
        }
      }
    }

    LinearProgressIndicator(
      progress = { (currentIndex + 1).toFloat() / questions.size },
      modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
    )

    AnimatedContent(
      targetState = currentIndex,
      transitionSpec = {
        val dir = if (targetState >= initialState) 1 else -1
        (fadeIn(tween(200)) + slideInHorizontally(tween(220)) { dir * it / 6 }) togetherWith
          (fadeOut(tween(150)) + slideOutHorizontally(tween(180)) { -dir * it / 6 })
      },
      label = "quiz_question_anim",
    ) { animIdx ->
      val aq = questions[animIdx]
      val aChosen = selectedAnswers[animIdx]
      val aLocked = lockedQuestions[animIdx] == true
      val aOptions = listOf(aq.optionA, aq.optionB, aq.optionC, aq.optionD)

      Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
          Text(
            text = "${aq.subject} • Kelas ${aq.gradeLevel} (${aq.semester})",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
          )
          Text(aq.questionText, style = MaterialTheme.typography.titleLarge)

          aOptions.forEachIndexed { idx, optText ->
            val selected = aChosen == idx
            val bg = when {
              selected && aLocked -> MaterialTheme.colorScheme.secondaryContainer
              selected -> MaterialTheme.colorScheme.primaryContainer
              else -> MaterialTheme.colorScheme.surfaceVariant
            }
            val fg = when {
              selected && aLocked -> MaterialTheme.colorScheme.onSecondaryContainer
              selected -> MaterialTheme.colorScheme.onPrimaryContainer
              else -> MaterialTheme.colorScheme.onSurface
            }
            Surface(
              color = bg,
              contentColor = fg,
              shape = RoundedCornerShape(16.dp),
              modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .border(
                  width = if (selected) 2.dp else 0.dp,
                  color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.2f),
                  shape = RoundedCornerShape(16.dp),
                )
                .clickable(enabled = !aLocked) { selectedAnswers[animIdx] = idx }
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
                  color = fg,
                )
                Text(optText, style = MaterialTheme.typography.bodyLarge, color = fg, modifier = Modifier.weight(1f))
                if (selected && aLocked) {
                  Icon(Icons.Filled.Lock, contentDescription = "Terkunci", tint = fg)
                }
              }
            }
          }

          OutlinedButton(
            onClick = { if (aChosen != null) lockedQuestions[animIdx] = true },
            enabled = aChosen != null && !aLocked,
            modifier = Modifier.fillMaxWidth().testTag("lock_answer_btn"),
          ) {
            Icon(Icons.Filled.Lock, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.size(6.dp))
            Text(if (aLocked) "Jawaban Sudah Dikunci (Aman)" else "Kunci Jawaban Nomor Ini")
          }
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
        Text("Sistem anti-kecurangan mencatat Anda meninggalkan layar ujian ($tabSwitchCount/3 kali). Tetap fokus agar ujian tidak terkunci otomatis.")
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
  val trophyScale = remember { Animatable(0.86f) }
  LaunchedEffect(Unit) {
    trophyScale.animateTo(
      targetValue = 1f,
      animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
    )
  }

  LazyColumn(
    modifier = Modifier.fillMaxSize(),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    item {
      Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier
          .fillMaxWidth()
          .graphicsLayer {
            scaleX = trophyScale.value
            scaleY = trophyScale.value
          },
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
          Surface(
            color = MaterialTheme.colorScheme.secondaryContainer,
            contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Row(
              modifier = Modifier.padding(12.dp),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Icon(
                Icons.Filled.AutoAwesome,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSecondaryContainer,
              )
              Text(
                text = SubjectCatalog.encouragementForScore(result.score, result.studentName),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
              )
            }
          }
          Text(
            text = if (result.tabSwitchCount == 0) {
              "Integritas Jujur: 0 pindah tab • Notifikasi otomatis terkirim ke HP Orang Tua."
            } else {
              "Catatan Belajar: Terdeteksi ${result.tabSwitchCount}x pindah tab • Terekap di Raport Virtual."
            },
            style = MaterialTheme.typography.bodyMedium,
            color = if (result.tabSwitchCount == 0) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.error,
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
      val cardBg = if (isRight) MaterialTheme.colorScheme.tertiaryContainer else MaterialTheme.colorScheme.errorContainer
      val cardFg = if (isRight) MaterialTheme.colorScheme.onTertiaryContainer else MaterialTheme.colorScheme.onErrorContainer
      Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = cardBg, contentColor = cardFg),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
          Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Icon(
              imageVector = if (isRight) Icons.Filled.CheckCircle else Icons.Filled.Warning,
              contentDescription = null,
              tint = cardFg,
            )
            Text(q.questionText, style = MaterialTheme.typography.titleSmall, color = cardFg)
          }
          Text(
            "Jawaban Kamu: ${chosen?.let { "${letters[it]}. ${options[it]}" } ?: "Tidak dijawab"}",
            style = MaterialTheme.typography.bodyMedium,
            color = cardFg,
          )
          Surface(color = MaterialTheme.colorScheme.surface, shape = RoundedCornerShape(10.dp)) {
            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
              Text(
                "Jawaban Benar: ${letters[q.correctOptionIndex]}. ${options[q.correctOptionIndex]}",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.tertiary,
              )
              Text(
                text = "Alasan Kurikulum: ${q.curriculumExplanation}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
              )
            }
          }
        }
      }
    }

    item {
      Button(
        onClick = onDone,
        modifier = Modifier.fillMaxWidth().height(50.dp).testTag("quiz_result_done_btn"),
      ) {
        Text("Kembali ke Halaman Latihan")
      }
    }
  }
}

@Composable
private fun QuestionEditorDialog(
  initial: QuizQuestionEntity?,
  defaultGrade: Int,
  defaultSemester: SemesterType,
  defaultSubject: String,
  onSave: (QuizQuestionEntity) -> Unit,
  onDismiss: () -> Unit,
) {
  var subject by remember { mutableStateOf(initial?.subject ?: defaultSubject) }
  val lockedGrade = defaultGrade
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
    title = { Text(if (initial == null) "Tambah Soal Latihan" else "Ubah Soal Latihan") },
    text = {
      Column(
        modifier = Modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          SubjectCatalog.ALL_SUBJECTS.forEach { subj ->
            FilterChip(selected = subject == subj, onClick = { subject = subj }, label = { Text(subj) })
          }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          SemesterType.entries.forEach { s ->
            FilterChip(selected = semester == s, onClick = { semester = s }, label = { Text(s.shortLabel) })
          }
        }
        Surface(
          color = MaterialTheme.colorScheme.secondaryContainer,
          contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
          shape = RoundedCornerShape(10.dp),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Icon(Icons.Filled.Lock, contentDescription = null, modifier = Modifier.size(16.dp))
            Text("Kelas $lockedGrade SD (Terkunci)", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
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
                subject = subject,
                gradeLevel = lockedGrade,
                semester = semester.name,
                questionText = qText.trim(),
                optionA = optA.trim(),
                optionB = optB.trim(),
                optionC = optC.trim().ifBlank { "-" },
                optionD = optD.trim().ifBlank { "-" },
                correctOptionIndex = correctIdx,
                curriculumExplanation = explanation.trim().ifBlank {
                  "Sesuai Buku Kurikulum Merdeka Disdik Jawa Timur Kelas $lockedGrade."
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
