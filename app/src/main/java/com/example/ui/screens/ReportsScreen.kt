package com.example.ui.screens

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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.AttendanceEntity
import com.example.data.local.AttendanceStatus
import com.example.data.local.ExamResultEntity
import com.example.data.local.SemesterType
import com.example.data.local.StudentDecrypted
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
  attendanceList: List<AttendanceEntity>,
  onGradeSemesterChange: (Int, SemesterType) -> Unit,
  onReportFilterChange: (Boolean, String) -> Unit,
  onExportPdf: () -> Unit,
  onExportExcel: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val avgScore = if (results.isEmpty()) 0 else results.map { it.score }.average().toInt()
  val honestCount = results.count { it.tabSwitchCount == 0 }
  val hadirRate = if (attendanceList.isEmpty()) 100 else {
    (attendanceList.count { it.status == AttendanceStatus.HADIR.name } * 100) / attendanceList.size
  }

  // Group scores by subject for Compose Canvas bar chart
  val subjectAverages = results.groupBy { it.subject }
    .mapValues { (_, list) -> list.map { it.score }.average().toFloat() }
    .toList()
    .take(6)

  LazyColumn(
    modifier = modifier.fillMaxSize(),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    item {
      Text("Raport Digital & Analitik", style = MaterialTheme.typography.headlineSmall)
      Text(
        "Laporan kemajuan berkala untuk Orang Tua & rekap analitik hasil ujian Kurikulum Merdeka.",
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

    item {
      GradeAndSemesterSelector(
        selectedGrade = selectedGrade,
        selectedSemester = selectedSemester,
        onSelect = onGradeSemesterChange,
      )
    }

    item {
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        FilterChip(
          selected = !allSemesters,
          onClick = { onReportFilterChange(false, searchQuery) },
          label = { Text(selectedSemester.label) },
        )
        FilterChip(
          selected = allSemesters,
          onClick = { onReportFilterChange(true, searchQuery) },
          label = { Text("Ganjil + Genap") },
        )
      }
    }

    item {
      SearchInputBar(
        query = searchQuery,
        onQueryChange = { onReportFilterChange(allSemesters, it) },
        placeholder = "Cari nama siswa atau mata pelajaran...",
        testTag = "reports_search_input",
      )
    }

    // Parent Periodic Progress Summary Card
    item {
      Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Text("Ringkasan Kemajuan Belajar (Untuk Orang Tua)", style = MaterialTheme.typography.titleMedium)
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ReportKpiBox("Rata-Rata Nilai", "$avgScore", Modifier.weight(1f))
            ReportKpiBox("Kehadiran", "$hadirRate%", Modifier.weight(1f))
            ReportKpiBox("Ujian Jujur", "$honestCount/${results.size}", Modifier.weight(1f))
          }
          val predicate = when {
            avgScore >= 90 -> "Sangat Baik (Mahir) — Siap melanjutkan capaian fase berikutnya!"
            avgScore >= 75 -> "Baik (Cakap) — Terus berlatih bersama Kiki & Nando."
            else -> "Perlu Pendampingan — Ajak mengulang rangkuman audio materi."
          }
          Text(
            text = "Predikat Kurikulum Merdeka: $predicate",
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
          )
        }
      }
    }

    // Compose Canvas Subject Score Chart
    if (subjectAverages.isNotEmpty()) {
      item {
        Card(
          shape = RoundedCornerShape(20.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Grafik Analitik Nilai per Mata Pelajaran", style = MaterialTheme.typography.titleMedium)
            val barColor = MaterialTheme.colorScheme.primary
            val trackColor = MaterialTheme.colorScheme.surfaceVariant
            Canvas(
              modifier = Modifier
                .fillMaxWidth()
                .height(140.dp),
            ) {
              val barCount = subjectAverages.size
              val slotW = size.width / barCount
              val barW = (slotW * 0.5f).coerceAtMost(56.dp.toPx())
              subjectAverages.forEachIndexed { idx, (_, avg) ->
                val x = idx * slotW + (slotW - barW) / 2f
                drawRoundRect(
                  color = trackColor,
                  topLeft = Offset(x, 0f),
                  size = Size(barW, size.height),
                  cornerRadius = CornerRadius(14f, 14f),
                )
                val barH = size.height * (avg / 100f).coerceIn(0.05f, 1f)
                drawRoundRect(
                  color = barColor,
                  topLeft = Offset(x, size.height - barH),
                  size = Size(barW, barH),
                  cornerRadius = CornerRadius(14f, 14f),
                )
              }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
              subjectAverages.forEach { (subj, avg) ->
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                  Text("${avg.toInt()}", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                  Text(subj.take(8), style = MaterialTheme.typography.labelMedium)
                }
              }
            }
          }
        }
      }
    }

    // Raport Digital per Student Preview
    item {
      Text("Raport Digital & Riwayat Ujian", style = MaterialTheme.typography.titleLarge)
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
              Text(res.studentName, style = MaterialTheme.typography.titleMedium)
              Text(
                "${res.subject} • Kelas ${res.gradeLevel} (${res.semester}) • ${res.modeLabel}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            Surface(
              color = if (res.score >= 75) MaterialTheme.colorScheme.tertiaryContainer else MaterialTheme.colorScheme.errorContainer,
              shape = RoundedCornerShape(12.dp),
            ) {
              Text(
                text = "Nilai ${res.score}",
                style = MaterialTheme.typography.titleMedium,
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
        Text("Capaian Poin Siswa", style = MaterialTheme.typography.titleMedium)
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
