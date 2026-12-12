package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.ExamResultEntity
import com.example.data.local.LearningMaterialEntity
import com.example.data.local.SemesterType
import com.example.data.local.StudentDecrypted
import com.example.data.local.StudyLogEntity
import com.example.data.local.SubjectCatalog
import com.example.ui.components.AnimatedEntranceItem
import com.example.ui.components.GradeAndSemesterSelector
import com.example.ui.components.SearchInputBar
import com.example.ui.theme.AppBrandColors

@Composable
fun ReportsScreen(
  selectedGrade: Int,
  selectedSemester: SemesterType,
  allSemesters: Boolean,
  searchQuery: String,
  results: List<ExamResultEntity>,
  students: List<StudentDecrypted>,
  allMaterials: List<LearningMaterialEntity>,
  studyLogs: List<StudyLogEntity>,
  onGradeSemesterChange: (Int, SemesterType) -> Unit,
  onReportFilterChange: (Boolean, String) -> Unit,
  onExportPdf: () -> Unit,
  onExportExcel: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val child = students.firstOrNull()
  val childName = child?.fullName ?: "Ananda"
  val avgScore = if (results.isEmpty()) 0 else results.map { it.score }.average().toInt()
  val honestCount = results.count { it.tabSwitchCount == 0 }
  val completedMaterials = allMaterials.count { it.isCompleted }
  val totalMinutes = studyLogs.sumOf { it.durationMinutes }

  // All 9 subjects score & progress map
  val subjectCards = SubjectCatalog.ALL_SUBJECTS.map { subj ->
    val subjResults = results.filter { it.subject == subj }
    val subjAvg = if (subjResults.isEmpty()) null else subjResults.map { it.score }.average().toInt()
    val subjMats = allMaterials.filter { it.subject == subj }
    val doneCount = subjMats.count { it.isCompleted }
    SubjectReportItem(
      subject = subj,
      averageScore = subjAvg,
      attempts = subjResults.size,
      completedBab = doneCount,
      totalBab = subjMats.size.coerceAtLeast(1),
    )
  }

  val chartSubjects = subjectCards.filter { it.averageScore != null }

  LazyColumn(
    modifier = modifier.fillMaxSize(),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    item {
      Text("Raport Virtual & Progres Nilai", style = MaterialTheme.typography.headlineSmall)
      Text(
        "Rekap nilai 9 mata pelajaran, kemajuan belajar di rumah, dan kalimat penyemangat untuk $childName.",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }

    item {
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Button(
          onClick = onExportPdf,
          modifier = Modifier.weight(1f).testTag("report_export_pdf_btn"),
        ) {
          Icon(Icons.Filled.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(modifier = Modifier.size(4.dp))
          Text("Ekspor Raport PDF")
        }
        OutlinedButton(
          onClick = onExportExcel,
          modifier = Modifier.weight(1f).testTag("report_export_excel_btn"),
        ) {
          Icon(Icons.Filled.TableChart, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(modifier = Modifier.size(4.dp))
          Text("Ekspor Excel")
        }
      }
    }

    // Virtual Report Card Header + Motivational Note
    item {
      AnimatedEntranceItem(index = 0) {
        Card(
          shape = RoundedCornerShape(22.dp),
          colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
          ),
          modifier = Modifier.fillMaxWidth().testTag("virtual_report_card"),
        ) {
          Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              Icon(Icons.Filled.School, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimaryContainer)
              Text("Raport Virtual: $childName (Kelas ${child?.gradeLevel ?: selectedGrade} SD)", style = MaterialTheme.typography.titleMedium)
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              ReportKpiBox("Rata Nilai", "$avgScore", Modifier.weight(1f))
              ReportKpiBox("Bab Selesai", "$completedMaterials/${allMaterials.size}", Modifier.weight(1f))
              ReportKpiBox("Waktu Les", "${totalMinutes}m", Modifier.weight(1f))
            }
            val predicate = when {
              avgScore >= 90 -> "Sangat Baik (Mahir) — Siap menghadapi ujian dengan percaya diri!"
              avgScore >= 75 -> "Baik (Cakap) — Pemahaman sudah mantap, terus berlatih 25 soal!"
              else -> "Berkembang — Yuk baca ulang rangkuman les privat bersama Kiki & Nando."
            }
            Text(
              text = "Capaian Kurikulum Merdeka: $predicate",
              style = MaterialTheme.typography.bodyMedium,
              fontWeight = FontWeight.SemiBold,
            )
            Surface(
              color = MaterialTheme.colorScheme.surface,
              shape = RoundedCornerShape(14.dp),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = AppBrandColors.NandoOrange)
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                  Text("Kalimat Motivasi & Penyemangat:", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.secondary)
                  Text(
                    text = SubjectCatalog.encouragementForScore(avgScore, childName),
                    style = MaterialTheme.typography.bodyMedium,
                  )
                  child?.motivationNote?.takeIf { it.isNotBlank() }?.let { note ->
                    Text(
                      text = "Pesan Orang Tua: \"$note\"",
                      style = MaterialTheme.typography.bodyMedium,
                      fontStyle = FontStyle.Italic,
                      color = MaterialTheme.colorScheme.primary,
                    )
                  }
                }
              }
            }
          }
        }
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
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        FilterChip(
          selected = allSemesters,
          onClick = { onReportFilterChange(true, searchQuery) },
          label = { Text("Ganjil + Genap") },
        )
        FilterChip(
          selected = !allSemesters,
          onClick = { onReportFilterChange(false, searchQuery) },
          label = { Text(selectedSemester.label) },
        )
      }
    }

    item {
      SearchInputBar(
        query = searchQuery,
        onQueryChange = { onReportFilterChange(allSemesters, it) },
        placeholder = "Cari mata pelajaran atau riwayat nilai...",
        testTag = "reports_search_input",
      )
    }

    // 9 Subjects Virtual Report Table
    item {
      Text("Rekap Nilai & Progres 9 Mata Pelajaran", style = MaterialTheme.typography.titleLarge)
    }

    items(subjectCards, key = { "subj_${it.subject}" }) { item ->
      val scoreVal = item.averageScore
      val predicateLabel = when {
        scoreVal == null -> "Belum Latihan"
        scoreVal >= 90 -> "Mahir"
        scoreVal >= 75 -> "Cakap"
        else -> "Berkembang"
      }
      Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(item.subject, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
            val badgeBg = if ((scoreVal ?: 0) >= 75) MaterialTheme.colorScheme.tertiaryContainer else MaterialTheme.colorScheme.secondaryContainer
            val badgeFg = if ((scoreVal ?: 0) >= 75) MaterialTheme.colorScheme.onTertiaryContainer else MaterialTheme.colorScheme.onSecondaryContainer
            Surface(
              color = badgeBg,
              shape = RoundedCornerShape(10.dp),
            ) {
              Text(
                text = if (scoreVal != null) "Nilai $scoreVal ($predicateLabel)" else predicateLabel,
                style = MaterialTheme.typography.labelLarge,
                color = badgeFg,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
              )
            }
          }
          val targetProgress = (scoreVal ?: (item.completedBab * 100 / item.totalBab)).coerceIn(0, 100) / 100f
          val animProgress by animateFloatAsState(
            targetValue = targetProgress,
            animationSpec = tween(durationMillis = 380, easing = FastOutSlowInEasing),
            label = "rep_subj_progress",
          )
          LinearProgressIndicator(
            progress = { animProgress },
            modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
          )
          Text(
            text = "Materi selesai: ${item.completedBab}/${item.totalBab} bab • Latihan dikerjakan: ${item.attempts}x",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
    }

    // Compose Canvas Chart
    if (chartSubjects.isNotEmpty()) {
      item {
        Card(
          shape = RoundedCornerShape(20.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Grafik Nilai per Mata Pelajaran", style = MaterialTheme.typography.titleMedium)
            val barColor = MaterialTheme.colorScheme.primary
            val trackColor = MaterialTheme.colorScheme.surfaceVariant
            Canvas(
              modifier = Modifier
                .fillMaxWidth()
                .height(140.dp),
            ) {
              val barCount = chartSubjects.size
              val slotW = size.width / barCount
              val barW = (slotW * 0.5f).coerceAtMost(44.dp.toPx())
              chartSubjects.forEachIndexed { idx, item ->
                val x = idx * slotW + (slotW - barW) / 2f
                drawRoundRect(
                  color = trackColor,
                  topLeft = Offset(x, 0f),
                  size = Size(barW, size.height),
                  cornerRadius = CornerRadius(12f, 12f),
                )
                val avg = (item.averageScore ?: 0).toFloat()
                val barH = size.height * (avg / 100f).coerceIn(0.05f, 1f)
                drawRoundRect(
                  color = barColor,
                  topLeft = Offset(x, size.height - barH),
                  size = Size(barW, barH),
                  cornerRadius = CornerRadius(12f, 12f),
                )
              }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
              chartSubjects.forEach { item ->
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                  Text("${item.averageScore ?: 0}", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                  Text(item.subject.take(6), style = MaterialTheme.typography.labelMedium)
                }
              }
            }
          }
        }
      }
    }

    // Exam & Practice History
    item {
      Text("Riwayat Latihan 25 Soal & Ujian ($honestCount/${results.size} Jujur)", style = MaterialTheme.typography.titleLarge)
    }

    items(results, key = { it.id }) { res ->
      val cleanIntegrity = res.tabSwitchCount == 0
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
            Column(modifier = Modifier.weight(1f)) {
              Text(res.subject, style = MaterialTheme.typography.titleMedium)
              Text(
                "${res.studentName} • Kls ${res.gradeLevel} (${res.semester}) • ${res.modeLabel}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            val scoreBg = if (res.score >= 75) MaterialTheme.colorScheme.tertiaryContainer else MaterialTheme.colorScheme.errorContainer
            val scoreFg = if (res.score >= 75) MaterialTheme.colorScheme.onTertiaryContainer else MaterialTheme.colorScheme.onErrorContainer
            Surface(
              color = scoreBg,
              shape = RoundedCornerShape(12.dp),
            ) {
              Text(
                text = "Nilai ${res.score}",
                style = MaterialTheme.typography.titleMedium,
                color = scoreFg,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
              )
            }
          }

          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Icon(
              imageVector = if (cleanIntegrity) Icons.Filled.Security else Icons.Filled.Warning,
              contentDescription = null,
              tint = if (cleanIntegrity) AppBrandColors.LeafGreen else MaterialTheme.colorScheme.error,
              modifier = Modifier.size(16.dp),
            )
            Text(
              text = if (cleanIntegrity) {
                "Benar ${res.correctCount}/${res.totalQuestions} • Jawaban Terkunci • 0 Pindah Tab"
              } else {
                "Benar ${res.correctCount}/${res.totalQuestions} • Peringatan: ${res.tabSwitchCount}x Pindah Tab"
              },
              style = MaterialTheme.typography.labelMedium,
              color = if (cleanIntegrity) AppBrandColors.LeafGreen else MaterialTheme.colorScheme.error,
            )
          }
        }
      }
    }

    if (students.isNotEmpty()) {
      item {
        Text("Capaian Poin Anak", style = MaterialTheme.typography.titleMedium)
      }
      items(students.take(5), key = { "rep_s_${it.id}" }) { st ->
        Card(
          shape = RoundedCornerShape(16.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(
            modifier = Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
              Text("${st.fullName} (Kelas ${st.gradeLevel})", style = MaterialTheme.typography.titleSmall)
            }
            Text("${st.totalPoints} Poin", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
          }
        }
      }
    }
  }
}

private data class SubjectReportItem(
  val subject: String,
  val averageScore: Int?,
  val attempts: Int,
  val completedBab: Int,
  val totalBab: Int,
)

@Composable
private fun ReportKpiBox(label: String, value: String, modifier: Modifier = Modifier) {
  Surface(
    color = MaterialTheme.colorScheme.surface,
    shape = RoundedCornerShape(14.dp),
    modifier = modifier,
  ) {
    Column(
      modifier = Modifier.padding(10.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Text(value, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
      Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
  }
}
