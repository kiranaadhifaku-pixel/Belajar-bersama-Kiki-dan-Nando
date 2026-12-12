package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.local.LearningMaterialEntity
import com.example.data.local.SemesterType
import com.example.data.local.SubjectCatalog
import com.example.ui.components.AnimatedAudioBars
import com.example.ui.components.AnimatedEntranceItem
import com.example.ui.components.GradeAndSemesterSelector
import com.example.ui.components.PointsBadgePill
import com.example.ui.components.SearchInputBar
import com.example.ui.components.subjectVisual

@Composable
fun LearnScreen(
  selectedGrade: Int,
  selectedSemester: SemesterType,
  allSemestersScope: Boolean,
  subjectFilter: String,
  searchQuery: String,
  materials: List<LearningMaterialEntity>,
  isSpeaking: Boolean,
  activeMaterialId: Long?,
  speechRate: Float,
  onGradeSemesterChange: (Int, SemesterType) -> Unit,
  onSemesterScopeChange: (Boolean) -> Unit,
  onFilterChange: (String, String) -> Unit,
  onToggleAudio: (LearningMaterialEntity) -> Unit,
  onStopAudio: () -> Unit,
  onSpeechRateChange: (Float) -> Unit,
  onCompleteMaterial: (LearningMaterialEntity) -> Unit,
  onStartMaterialQuiz: (LearningMaterialEntity) -> Unit,
  onSaveMaterial: (LearningMaterialEntity) -> Unit,
  onDeleteMaterial: (LearningMaterialEntity) -> Unit,
  modifier: Modifier = Modifier,
) {
  var readingMaterial by remember { mutableStateOf<LearningMaterialEntity?>(null) }
  var editingMaterial by remember { mutableStateOf<LearningMaterialEntity?>(null) }
  var showAddDialog by remember { mutableStateOf(false) }

  val subjects = remember { listOf("Semua") + SubjectCatalog.ALL_SUBJECTS }

  Scaffold(
    modifier = modifier.fillMaxSize(),
    floatingActionButton = {
      FloatingActionButton(
        onClick = { showAddDialog = true },
        containerColor = MaterialTheme.colorScheme.primary,
        modifier = Modifier.testTag("add_material_fab"),
      ) {
        Icon(Icons.Filled.Add, contentDescription = "Susun Ringkasan Materi")
      }
    },
  ) { innerPadding ->
    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding),
      contentPadding = PaddingValues(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      item {
        Text("Les Privat & Ringkasan Materi", style = MaterialTheme.typography.headlineSmall)
        Text(
          "Rangkuman lengkap Kelas $selectedGrade SD (Semester Ganjil & Genap) untuk 9 mata pelajaran, dilengkapi audio narasi.",
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }

      item {
        Row(
          modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          FilterChip(
            selected = allSemestersScope,
            onClick = { onSemesterScopeChange(true) },
            label = { Text("Semua Semester (Kls $selectedGrade)") },
            modifier = Modifier.testTag("learn_scope_all"),
          )
          FilterChip(
            selected = !allSemestersScope,
            onClick = { onSemesterScopeChange(false) },
            label = { Text("Filter Kls $selectedGrade ${selectedSemester.shortLabel}") },
            modifier = Modifier.testTag("learn_scope_filtered"),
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

      item {
        SearchInputBar(
          query = searchQuery,
          onQueryChange = { onFilterChange(subjectFilter, it) },
          placeholder = "Cari judul bab, ringkasan, atau mata pelajaran...",
          testTag = "learn_search_input",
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
              modifier = Modifier.testTag("learn_subject_chip_$subj"),
            )
          }
        }
      }

      if (materials.isEmpty()) {
        item {
          Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(
              modifier = Modifier.padding(24.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Text("Belum ada ringkasan di filter ini", style = MaterialTheme.typography.titleMedium)
              Text(
                "Pilih 'Semua Kelas & Semester' untuk melihat seluruh 9 mata pelajaran, atau tekan + untuk menyusun ringkasan sendiri.",
                style = MaterialTheme.typography.bodyMedium,
              )
            }
          }
        }
      } else {
        items(materials, key = { it.id }) { mat ->
          AnimatedEntranceItem {
          val (icon, tint) = subjectVisual(mat.subject)
          val thisSpeaking = isSpeaking && activeMaterialId == mat.id
          Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(20.dp))
              .clickable { readingMaterial = mat }
              .testTag("material_card_${mat.id}"),
          ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                Surface(
                  color = tint.copy(alpha = 0.15f),
                  shape = CircleShape,
                  modifier = Modifier.size(44.dp),
                ) {
                  Box(contentAlignment = Alignment.Center) {
                    Icon(icon, contentDescription = mat.subject, tint = tint)
                  }
                }
                Column(modifier = Modifier.weight(1f)) {
                  val tag = if (mat.isCustomNote) "Ringkasan Sendiri • " else "Les Bab ${mat.chapterNumber} • "
                  Text(
                    text = "${tag}${mat.subject} • Kls ${mat.gradeLevel} (${mat.semester})",
                    style = MaterialTheme.typography.labelMedium,
                    color = tint,
                    fontWeight = FontWeight.Bold,
                  )
                  Text(mat.title, style = MaterialTheme.typography.titleMedium)
                }
                if (mat.isCompleted) {
                  Icon(
                    imageVector = Icons.Filled.CheckCircle,
                    contentDescription = "Selesai dipelajari",
                    tint = MaterialTheme.colorScheme.tertiary,
                  )
                }
              }

              Text(
                text = mat.summaryText,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 4,
                overflow = TextOverflow.Ellipsis,
              )

              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                  OutlinedButton(
                    onClick = { onToggleAudio(mat) },
                    modifier = Modifier.testTag("material_audio_btn_${mat.id}"),
                  ) {
                    Icon(
                      imageVector = if (thisSpeaking) Icons.Filled.Stop else Icons.AutoMirrored.Filled.VolumeUp,
                      contentDescription = "Putar Audio",
                      modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.size(4.dp))
                    Text(if (thisSpeaking) "Berhenti" else "Dengar")
                  }
                  if (thisSpeaking) {
                    AnimatedAudioBars(isPlaying = true)
                  }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(2.dp), verticalAlignment = Alignment.CenterVertically) {
                  IconButton(onClick = { editingMaterial = mat }) {
                    Icon(Icons.Filled.Edit, contentDescription = "Ubah Ringkasan")
                  }
                  if (mat.isCustomNote) {
                    IconButton(onClick = { onDeleteMaterial(mat) }) {
                      Icon(Icons.Filled.Delete, contentDescription = "Hapus Ringkasan", tint = MaterialTheme.colorScheme.error)
                    }
                  }
                  Button(
                    onClick = { readingMaterial = mat },
                    modifier = Modifier.testTag("material_open_btn_${mat.id}"),
                  ) {
                    Text("Baca Lengkap")
                  }
                }
              }
            }
          }
          }
        }
      }
    }
  }

  readingMaterial?.let { mat ->
    BackHandler {
      onStopAudio()
      readingMaterial = null
    }
    MaterialReaderDialog(
      material = mat,
      isSpeaking = isSpeaking && activeMaterialId == mat.id,
      speechRate = speechRate,
      onToggleAudio = { onToggleAudio(mat) },
      onSpeechRateChange = onSpeechRateChange,
      onMarkComplete = { onCompleteMaterial(mat) },
      onStartQuiz = {
        onStopAudio()
        readingMaterial = null
        onStartMaterialQuiz(mat)
      },
      onDismiss = {
        onStopAudio()
        readingMaterial = null
      },
    )
  }

  if (showAddDialog || editingMaterial != null) {
    MaterialEditorDialog(
      initial = editingMaterial,
      defaultGrade = selectedGrade,
      defaultSemester = selectedSemester,
      onSave = { saved ->
        onSaveMaterial(saved)
        showAddDialog = false
        editingMaterial = null
      },
      onDismiss = {
        showAddDialog = false
        editingMaterial = null
      },
    )
  }
}

@Composable
private fun MaterialReaderDialog(
  material: LearningMaterialEntity,
  isSpeaking: Boolean,
  speechRate: Float,
  onToggleAudio: () -> Unit,
  onSpeechRateChange: (Float) -> Unit,
  onMarkComplete: () -> Unit,
  onStartQuiz: () -> Unit,
  onDismiss: () -> Unit,
) {
  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(usePlatformDefaultWidth = false),
  ) {
    Surface(
      modifier = Modifier
        .fillMaxSize()
        .padding(12.dp),
      shape = RoundedCornerShape(26.dp),
      color = MaterialTheme.colorScheme.background,
    ) {
      Column(modifier = Modifier.fillMaxSize()) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.primaryContainer)
            .padding(horizontal = 16.dp, vertical = 12.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "Kelas ${material.gradeLevel} • ${material.subject} • ${material.semester}",
              style = MaterialTheme.typography.labelLarge,
              color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
            Text(
              text = material.title,
              style = MaterialTheme.typography.titleLarge,
              color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
          }
          IconButton(onClick = onDismiss, modifier = Modifier.testTag("close_reader_button")) {
            Icon(
              Icons.Filled.Close,
              contentDescription = "Tutup Materi",
              tint = MaterialTheme.colorScheme.onPrimaryContainer,
            )
          }
        }

        Column(
          modifier = Modifier
            .weight(1f)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
          verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
          Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(
              containerColor = MaterialTheme.colorScheme.secondaryContainer,
              contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
            ),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth(),
              ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                  Icon(
                    Icons.AutoMirrored.Filled.VolumeUp,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSecondaryContainer,
                  )
                  Text(
                    "Narasi Audio Les Privat",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                  )
                }
                AnimatedAudioBars(isPlaying = isSpeaking)
              }
              Text(
                material.audioScript,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
              )
              Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Button(
                  onClick = onToggleAudio,
                  modifier = Modifier.testTag("reader_play_audio_btn"),
                ) {
                  Icon(
                    imageVector = if (isSpeaking) Icons.Filled.Stop else Icons.Filled.PlayArrow,
                    contentDescription = null,
                  )
                  Spacer(modifier = Modifier.size(6.dp))
                  Text(if (isSpeaking) "Hentikan" else "Bacakan Audio")
                }
                listOf(0.85f to "Pelan", 0.95f to "Normal", 1.15f to "Cepat").forEach { (rate, label) ->
                  FilterChip(
                    selected = kotlin.math.abs(speechRate - rate) < 0.05f,
                    onClick = { onSpeechRateChange(rate) },
                    label = { Text(label) },
                  )
                }
              }
            }
          }

          Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
              Text("Rangkuman Lengkap & Mudah Dimengerti", style = MaterialTheme.typography.titleMedium)
              Text(material.summaryText, style = MaterialTheme.typography.bodyLarge)
              Spacer(modifier = Modifier.height(4.dp))
              Text("Poin Kunci Hafalan:", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
              material.keyPoints.lines().filter { it.isNotBlank() }.forEach { point ->
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                  Text("•", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                  Text(point, style = MaterialTheme.typography.bodyLarge)
                }
              }
              Spacer(modifier = Modifier.height(4.dp))
              Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = RoundedCornerShape(10.dp)) {
                Text(
                  text = "Referensi: ${material.curriculumRef}",
                  style = MaterialTheme.typography.labelMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  modifier = Modifier.padding(10.dp),
                )
              }
            }
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            PointsBadgePill(points = material.pointsReward)
            OutlinedButton(
              onClick = onMarkComplete,
              modifier = Modifier.weight(1f).testTag("reader_complete_btn"),
            ) {
              Text(if (material.isCompleted) "Sudah Selesai" else "Tandai Selesai Les")
            }
          }

          Button(
            onClick = onStartQuiz,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
              .fillMaxWidth()
              .height(52.dp)
              .testTag("reader_start_quiz_btn"),
          ) {
            Icon(Icons.Filled.Quiz, contentDescription = null)
            Spacer(modifier = Modifier.size(8.dp))
            Text("Kerjakan 25 Soal ${material.subject}", style = MaterialTheme.typography.titleMedium)
          }
        }
      }
    }
  }
}

@Composable
private fun MaterialEditorDialog(
  initial: LearningMaterialEntity?,
  defaultGrade: Int,
  defaultSemester: SemesterType,
  onSave: (LearningMaterialEntity) -> Unit,
  onDismiss: () -> Unit,
) {
  var title by remember { mutableStateOf(initial?.title ?: "") }
  var subject by remember { mutableStateOf(initial?.subject ?: SubjectCatalog.MATEMATIKA) }
  val lockedGrade = defaultGrade
  var semester by remember {
    mutableStateOf(
      initial?.semester?.let { runCatching { SemesterType.valueOf(it) }.getOrNull() } ?: defaultSemester
    )
  }
  var summary by remember { mutableStateOf(initial?.summaryText ?: "") }
  var audio by remember { mutableStateOf(initial?.audioScript ?: "") }
  var keyPoints by remember { mutableStateOf(initial?.keyPoints ?: "") }
  var ref by remember { mutableStateOf(initial?.curriculumRef ?: "Ringkasan Belajar di Rumah (Kurikulum Merdeka)") }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text(if (initial == null) "Susun Ringkasan Materi" else "Ubah Ringkasan Materi") },
    text = {
      Column(
        modifier = Modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Judul Ringkasan / Bab") }, singleLine = true)
        Text("Mata Pelajaran:", style = MaterialTheme.typography.labelLarge)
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
            Text("Kelas $lockedGrade SD (Terkunci)", style = MaterialTheme.typography.labelLarge)
          }
        }
        OutlinedTextField(value = summary, onValueChange = { summary = it }, label = { Text("Isi Ringkasan Materi (Mudah Dimengerti)") }, minLines = 3)
        OutlinedTextField(value = audio, onValueChange = { audio = it }, label = { Text("Naskah Bacaan Audio (opsional)") }, minLines = 2)
        OutlinedTextField(value = keyPoints, onValueChange = { keyPoints = it }, label = { Text("Poin Penting (pisahkan per baris)") }, minLines = 2)
        OutlinedTextField(value = ref, onValueChange = { ref = it }, label = { Text("Sumber / Buku Kurikulum") }, singleLine = true)
      }
    },
    confirmButton = {
      Button(
        onClick = {
          if (title.isNotBlank() && summary.isNotBlank()) {
            onSave(
              LearningMaterialEntity(
                id = initial?.id ?: 0L,
                title = title.trim(),
                subject = subject,
                gradeLevel = lockedGrade,
                semester = semester.name,
                chapterNumber = initial?.chapterNumber ?: 1,
                summaryText = summary.trim(),
                audioScript = audio.trim().ifBlank { summary.trim() },
                keyPoints = keyPoints.trim().ifBlank { summary.trim() },
                curriculumRef = ref.trim(),
                isCustomNote = initial?.isCustomNote ?: true,
              )
            )
          }
        },
      ) { Text("Simpan Ringkasan") }
    },
    dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") } },
  )
}
