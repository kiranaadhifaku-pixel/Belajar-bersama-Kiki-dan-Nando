package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CastConnected
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.ScheduleEntity
import com.example.data.local.SemesterType
import com.example.data.local.StudentDecrypted
import com.example.data.local.StudyLogEntity
import com.example.data.local.StudyStatus
import com.example.data.local.SubjectCatalog
import com.example.data.local.UserRole
import com.example.ui.components.AnimatedEntranceItem
import com.example.ui.components.GradeAndSemesterSelector
import com.example.ui.components.SearchInputBar
import com.example.ui.theme.AppBrandColors
import com.example.utils.FamilyLiveSnapshot
import com.example.utils.FamilySyncManager
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun AttendanceScheduleScreen(
  userRole: UserRole,
  selectedGrade: Int,
  selectedSemester: SemesterType,
  studyLogs: List<StudyLogEntity>,
  studyLogQuery: String,
  schedules: List<ScheduleEntity>,
  scheduleDayFilter: Int,
  scheduleQuery: String,
  allStudents: List<StudentDecrypted>,
  isBroadcasting: Boolean,
  isParentWatching: Boolean,
  localIpAddress: String,
  familyCode: String,
  liveSnapshot: FamilyLiveSnapshot?,
  lastSyncStatus: String,
  onStartChildBroadcast: (String) -> Unit,
  onStopChildBroadcast: () -> Unit,
  onStartParentWatch: (String, String) -> Unit,
  onStopParentWatch: () -> Unit,
  onSendMotivation: (String, String, String) -> Unit,
  onExportSnapshotJson: () -> Unit,
  onImportSnapshotJson: (Uri) -> Unit,
  onGradeSemesterChange: (Int, SemesterType) -> Unit,
  onStudyLogQueryChange: (String) -> Unit,
  onSaveStudyLog: (StudyLogEntity) -> Unit,
  onDeleteStudyLog: (StudyLogEntity) -> Unit,
  onScheduleFilterChange: (Int, String) -> Unit,
  onSaveSchedule: (ScheduleEntity) -> Unit,
  onDeleteSchedule: (ScheduleEntity) -> Unit,
  onOpenSubjectInLearn: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  var activeTab by remember { mutableIntStateOf(0) } // 0 = Pantau Real-Time, 1 = Jadwal & Catatan Les
  var showStudyLogDialog by remember { mutableStateOf(false) }
  var editingStudyLog by remember { mutableStateOf<StudyLogEntity?>(null) }
  var showScheduleDialog by remember { mutableStateOf(false) }
  var editingSchedule by remember { mutableStateOf<ScheduleEntity?>(null) }

  var pinInput by remember(familyCode) { mutableStateOf(familyCode) }
  var targetIpInput by remember { mutableStateOf("192.168.1.") }
  var motivationInput by remember { mutableStateOf("") }

  val jsonPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
    uri?.let(onImportSnapshotJson)
  }

  Scaffold(
    modifier = modifier.fillMaxSize(),
    floatingActionButton = {
      if (activeTab == 1) {
        FloatingActionButton(
          onClick = { showScheduleDialog = true },
          containerColor = MaterialTheme.colorScheme.primary,
          modifier = Modifier.testTag("add_schedule_fab"),
        ) {
          Icon(Icons.Filled.Add, contentDescription = "Tambah Jadwal Les")
        }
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
        Text("Pantau Real-Time & Jadwal Les", style = MaterialTheme.typography.headlineSmall)
        Text(
          "Pantau progres anak secara terpisah antara HP Anak & HP Orang Tua, atau atur jadwal les privat di rumah.",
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
            selected = activeTab == 0,
            onClick = { activeTab = 0 },
            label = { Text("Pantau 2 HP Real-Time") },
            modifier = Modifier.weight(1f).testTag("tab_realtime_monitor"),
          )
          FilterChip(
            selected = activeTab == 1,
            onClick = { activeTab = 1 },
            label = { Text("Jadwal & Log Les") },
            modifier = Modifier.weight(1f).testTag("tab_schedule"),
          )
        }
      }

      if (activeTab == 0) {
        item {
          Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(
              containerColor = MaterialTheme.colorScheme.primaryContainer,
              contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            ),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
              Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Filled.CastConnected, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimaryContainer)
                Text("Status Koneksi Keluarga", style = MaterialTheme.typography.titleMedium)
              }
              Text(lastSyncStatus, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
              Text(
                "Hubungkan kedua HP di Wi-Fi atau Hotspot yang sama untuk pemantauan langsung tiap 4 detik, atau kirim file snapshot JSON jika beda jaringan.",
                style = MaterialTheme.typography.bodyMedium,
              )
            }
          }
        }

        // Child Device Broadcast Section
        if (userRole == UserRole.ANAK) {
          item {
            Card(
              shape = RoundedCornerShape(20.dp),
              colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Mode HP Anak — Bagikan Progres Live", style = MaterialTheme.typography.titleMedium)
                Text(
                  "Alamat IP HP Anak: $localIpAddress (Port ${FamilySyncManager.SYNC_PORT})",
                  style = MaterialTheme.typography.bodyLarge,
                  color = MaterialTheme.colorScheme.primary,
                  fontWeight = FontWeight.Bold,
                )
                OutlinedTextField(
                  value = pinInput,
                  onValueChange = { pinInput = it.filter { c -> c.isDigit() }.take(6) },
                  label = { Text("Kode PIN Keluarga (4–6 digit)") },
                  singleLine = true,
                  modifier = Modifier.fillMaxWidth().testTag("child_family_pin_input"),
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                  Button(
                    onClick = {
                      if (isBroadcasting) onStopChildBroadcast() else onStartChildBroadcast(pinInput)
                    },
                    colors = ButtonDefaults.buttonColors(
                      containerColor = if (isBroadcasting) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                    ),
                    modifier = Modifier.weight(1f).testTag("toggle_child_broadcast_btn"),
                  ) {
                    Text(if (isBroadcasting) "Hentikan Siaran" else "Aktifkan Siaran Live")
                  }
                  OutlinedButton(
                    onClick = onExportSnapshotJson,
                    modifier = Modifier.weight(1f).testTag("export_snapshot_json_btn"),
                  ) {
                    Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.size(4.dp))
                    Text("Kirim JSON")
                  }
                }
              }
            }
          }
        }

        // Parent Device Watch Section
        item {
          Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
              Text(
                if (userRole == UserRole.ORANG_TUA) "Mode HP Orang Tua — Pantau HP Anak" else "Hubungkan HP Orang Tua",
                style = MaterialTheme.typography.titleMedium,
              )
              OutlinedTextField(
                value = targetIpInput,
                onValueChange = { targetIpInput = it },
                label = { Text("Alamat IP HP Anak (mis. 192.168.43.1)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("parent_target_ip_input"),
              )
              OutlinedTextField(
                value = pinInput,
                onValueChange = { pinInput = it.filter { c -> c.isDigit() }.take(6) },
                label = { Text("Kode PIN Keluarga") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("parent_family_pin_input"),
              )
              Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                  onClick = {
                    if (isParentWatching) onStopParentWatch() else onStartParentWatch(targetIpInput, pinInput)
                  },
                  colors = ButtonDefaults.buttonColors(
                    containerColor = if (isParentWatching) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.secondary,
                  ),
                  modifier = Modifier.weight(1f).testTag("toggle_parent_watch_btn"),
                ) {
                  Text(if (isParentWatching) "Putus Pantau" else "Pantau Real-Time")
                }
                OutlinedButton(
                  onClick = { jsonPicker.launch(arrayOf("application/json", "*/*")) },
                  modifier = Modifier.weight(1f).testTag("import_snapshot_json_btn"),
                ) {
                  Icon(Icons.Filled.UploadFile, contentDescription = null, modifier = Modifier.size(18.dp))
                  Spacer(modifier = Modifier.size(4.dp))
                  Text("Muat JSON")
                }
              }
            }
          }
        }

        // Live Snapshot Dashboard Card
        liveSnapshot?.let { snap ->
          item {
            Card(
              shape = RoundedCornerShape(22.dp),
              colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
              ),
              modifier = Modifier.fillMaxWidth().testTag("live_snapshot_card"),
            ) {
              Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Pantauan Langsung: ${snap.childName} (Kelas ${snap.gradeLevel})", style = MaterialTheme.typography.titleLarge)
                Text(
                  "Poin: ${snap.totalPoints} • Streak: ${snap.currentStreak} hari • Rata Nilai: ${snap.averageScore}",
                  style = MaterialTheme.typography.titleSmall,
                  color = MaterialTheme.colorScheme.onTertiaryContainer,
                )
                val ratio = if (snap.totalMaterialsCount == 0) 0f else snap.completedMaterialsCount.toFloat() / snap.totalMaterialsCount
                LinearProgressIndicator(
                  progress = { ratio.coerceIn(0f, 1f) },
                  modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                )
                Text("Materi selesai: ${snap.completedMaterialsCount} dari ${snap.totalMaterialsCount} bab", style = MaterialTheme.typography.bodyMedium)
                if (snap.recentResults.isNotEmpty()) {
                  Text("Skor Terbaru:", style = MaterialTheme.typography.labelLarge)
                  snap.recentResults.take(5).forEach { r ->
                    Text("• ${r.subject} [${r.modeLabel}]: Nilai ${r.score} (${r.correctCount}/${r.totalQuestions})", style = MaterialTheme.typography.bodyMedium)
                  }
                }
              }
            }
          }
        }

        // Send Encouragement / Motivation Note
        item {
          Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
              Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Filled.Favorite, contentDescription = null, tint = AppBrandColors.RosePink)
                Text("Kirim Kalimat Penyemangat ke HP Anak", style = MaterialTheme.typography.titleMedium)
              }
              OutlinedTextField(
                value = motivationInput,
                onValueChange = { motivationInput = it },
                label = { Text("Tulis kalimat penyemangat untuk ananda...") },
                minLines = 2,
                modifier = Modifier.fillMaxWidth().testTag("send_motivation_input"),
              )
              Button(
                onClick = {
                  if (motivationInput.isNotBlank()) {
                    onSendMotivation(if (isParentWatching) targetIpInput else "", pinInput, motivationInput)
                    motivationInput = ""
                  }
                },
                modifier = Modifier.fillMaxWidth().testTag("send_motivation_btn"),
              ) {
                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.size(6.dp))
                Text("Kirim Penyemangat")
              }
            }
          }
        }
      } else {
        // Tab 1: Daily 30-Minute Schedule (2 Subjects/Day) & Study Logs
        item {
          GradeAndSemesterSelector(
            selectedGrade = selectedGrade,
            selectedSemester = selectedSemester,
            onSelect = onGradeSemesterChange,
            isGradeLocked = true,
          )
        }

        item {
          AnimatedEntranceItem(index = 0) {
            val daySubjectCount = if (scheduleDayFilter in 1..7) schedules.size else 2
            Card(
              shape = RoundedCornerShape(18.dp),
              colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
              ),
              modifier = Modifier.fillMaxWidth().testTag("schedule_30min_banner"),
            ) {
              Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                Icon(Icons.Filled.Schedule, contentDescription = null, tint = MaterialTheme.colorScheme.onSecondaryContainer)
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = "Jadwal Rutin 30 Menit/Hari • 2 Mapel (2 × 15 Menit)",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    fontWeight = FontWeight.Bold,
                  )
                  Text(
                    text = if (scheduleDayFilter in 1..7) {
                      "${dayLabel(scheduleDayFilter)}: $daySubjectCount mapel terjadwal. Ketuk ikon pensil atau + untuk mengubah jadwal kapan saja."
                    } else {
                      "Setiap hari Senin–Minggu terjadwal 2 mapel (total 30 menit). Dapat diubah/ditambah/dihapus kapan saja."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.9f),
                  )
                }
              }
            }
          }
        }

        item {
          SearchInputBar(
            query = scheduleQuery,
            onQueryChange = { onScheduleFilterChange(scheduleDayFilter, it) },
            placeholder = "Cari mata pelajaran atau metode les...",
            testTag = "schedule_search_input",
          )
        }

        item {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            FilterChip(
              selected = scheduleDayFilter == 0,
              onClick = { onScheduleFilterChange(0, scheduleQuery) },
              label = { Text("Semua Hari") },
            )
            (1..7).forEach { d ->
              FilterChip(
                selected = scheduleDayFilter == d,
                onClick = { onScheduleFilterChange(d, scheduleQuery) },
                label = { Text(dayLabel(d)) },
                modifier = Modifier.testTag("schedule_day_chip_$d"),
              )
            }
          }
        }

        items(schedules, key = { it.id }) { item ->
          AnimatedEntranceItem {
            Card(
              shape = RoundedCornerShape(18.dp),
              colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
              modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .clickable { onOpenSubjectInLearn(item.subject) }
                .testTag("schedule_card_${item.id}"),
            ) {
              Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                Icon(Icons.Filled.CalendarMonth, contentDescription = null, tint = AppBrandColors.KikiTeal)
                Column(modifier = Modifier.weight(1f)) {
                  Text("${dayLabel(item.dayOfWeek)} • ${item.startTime}–${item.endTime} (15 mnt)", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                  Text(item.subject, style = MaterialTheme.typography.titleMedium)
                  Text("${item.tutorModeLabel} • ${item.targetNote}", style = MaterialTheme.typography.bodyMedium)
                }
                IconButton(onClick = { editingSchedule = item }, modifier = Modifier.testTag("edit_schedule_${item.id}")) {
                  Icon(Icons.Filled.Edit, contentDescription = "Ubah Jadwal")
                }
                IconButton(onClick = { onDeleteSchedule(item) }, modifier = Modifier.testTag("delete_schedule_${item.id}")) {
                  Icon(Icons.Filled.Delete, contentDescription = "Hapus Jadwal", tint = MaterialTheme.colorScheme.error)
                }
                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "Buka Materi", tint = MaterialTheme.colorScheme.primary)
              }
            }
          }
        }

        item {
          Spacer(modifier = Modifier.height(6.dp))
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text("Catatan Sesi Belajar di Rumah", style = MaterialTheme.typography.titleLarge)
            TextButton(onClick = { showStudyLogDialog = true }) {
              Text("+ Catat Sesi")
            }
          }
        }

        item {
          SearchInputBar(
            query = studyLogQuery,
            onQueryChange = onStudyLogQueryChange,
            placeholder = "Cari catatan belajar atau mapel...",
            testTag = "study_log_search_input",
          )
        }

        items(studyLogs, key = { "log_${it.id}" }) { log ->
          Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Row(
              modifier = Modifier.padding(12.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary)
              Column(modifier = Modifier.weight(1f)) {
                Text("${log.subject} (${log.durationMinutes} mnt)", style = MaterialTheme.typography.titleSmall)
                Text("${log.dateIso} • ${log.studentName} • ${log.note}", style = MaterialTheme.typography.bodyMedium)
              }
              IconButton(onClick = { editingStudyLog = log }) {
                Icon(Icons.Filled.Edit, contentDescription = "Ubah Catatan")
              }
              IconButton(onClick = { onDeleteStudyLog(log) }) {
                Icon(Icons.Filled.Delete, contentDescription = "Hapus Catatan", tint = MaterialTheme.colorScheme.error)
              }
            }
          }
        }
      }
    }
  }

  if (showStudyLogDialog || editingStudyLog != null) {
    StudyLogEditorDialog(
      initial = editingStudyLog,
      students = allStudents,
      defaultGrade = selectedGrade,
      defaultSemester = selectedSemester,
      onSave = { rec ->
        onSaveStudyLog(rec)
        showStudyLogDialog = false
        editingStudyLog = null
      },
      onDismiss = {
        showStudyLogDialog = false
        editingStudyLog = null
      },
    )
  }

  if (showScheduleDialog || editingSchedule != null) {
    ScheduleEditorDialog(
      initial = editingSchedule,
      defaultGrade = selectedGrade,
      defaultSemester = selectedSemester,
      onSave = { sched ->
        onSaveSchedule(sched)
        showScheduleDialog = false
        editingSchedule = null
      },
      onDismiss = {
        showScheduleDialog = false
        editingSchedule = null
      },
    )
  }
}

@Composable
private fun StudyLogEditorDialog(
  initial: StudyLogEntity?,
  students: List<StudentDecrypted>,
  defaultGrade: Int,
  defaultSemester: SemesterType,
  onSave: (StudyLogEntity) -> Unit,
  onDismiss: () -> Unit,
) {
  val today = remember { SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date()) }
  val lockedStudent = students.firstOrNull()
  val studentName = initial?.studentName ?: lockedStudent?.fullName ?: ""
  val studentId = initial?.studentId ?: lockedStudent?.id ?: 0L
  val lockedGrade = defaultGrade
  var subject by remember { mutableStateOf(initial?.subject ?: SubjectCatalog.MATEMATIKA) }
  var duration by remember { mutableIntStateOf(initial?.durationMinutes ?: 30) }
  var dateIso by remember { mutableStateOf(initial?.dateIso ?: today) }
  var status by remember {
    mutableStateOf(initial?.status?.let { runCatching { StudyStatus.valueOf(it) }.getOrNull() } ?: StudyStatus.SELESAI)
  }
  var note by remember { mutableStateOf(initial?.note ?: "") }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text(if (initial == null) "Catat Sesi Les di Rumah" else "Ubah Catatan Belajar") },
    text = {
      Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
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
            Text("${studentName.ifBlank { "Ananda" }} • Kelas $lockedGrade SD (Terkunci)", style = MaterialTheme.typography.labelLarge)
          }
        }
        Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          SubjectCatalog.ALL_SUBJECTS.forEach { subj ->
            FilterChip(selected = subject == subj, onClick = { subject = subj }, label = { Text(subj) })
          }
        }
        OutlinedTextField(value = dateIso, onValueChange = { dateIso = it }, label = { Text("Tanggal (YYYY-MM-DD)") }, singleLine = true)
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          listOf(15, 25, 30, 45).forEach { m ->
            FilterChip(selected = duration == m, onClick = { duration = m }, label = { Text("$m mnt") })
          }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          StudyStatus.entries.forEach { st ->
            FilterChip(selected = status == st, onClick = { status = st }, label = { Text(st.label) })
          }
        }
        OutlinedTextField(value = note, onValueChange = { note = it }, label = { Text("Catatan Orang Tua / Anak") }, minLines = 2)
      }
    },
    confirmButton = {
      Button(
        onClick = {
          onSave(
            StudyLogEntity(
              id = initial?.id ?: 0L,
              studentId = studentId,
              studentName = studentName.trim(),
              gradeLevel = lockedGrade,
              semester = defaultSemester.name,
              dateIso = dateIso.trim().ifBlank { today },
              subject = subject,
              durationMinutes = duration,
              status = status.name,
              note = note.trim(),
            )
          )
        },
      ) { Text("Simpan") }
    },
    dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") } },
  )
}

@Composable
private fun ScheduleEditorDialog(
  initial: ScheduleEntity?,
  defaultGrade: Int,
  defaultSemester: SemesterType,
  onSave: (ScheduleEntity) -> Unit,
  onDismiss: () -> Unit,
) {
  var subject by remember { mutableStateOf(initial?.subject ?: SubjectCatalog.MATEMATIKA) }
  var day by remember { mutableIntStateOf(initial?.dayOfWeek ?: 1) }
  var startTime by remember { mutableStateOf(initial?.startTime ?: "16:00") }
  var endTime by remember { mutableStateOf(initial?.endTime ?: "16:15") }
  var tutorMode by remember { mutableStateOf(initial?.tutorModeLabel ?: "Sesi 1 (15 Menit) • Rangkuman & Les") }
  var targetNote by remember { mutableStateOf(initial?.targetNote ?: "15 menit per mapel (30 menit/hari)") }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text(if (initial == null) "Tambah Jadwal Les (15 Menit)" else "Ubah Jadwal Les") },
    text = {
      Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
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
            Text("Kelas $defaultGrade SD (${defaultSemester.shortLabel})", style = MaterialTheme.typography.labelLarge)
          }
        }
        Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          SubjectCatalog.ALL_SUBJECTS.forEach { subj ->
            FilterChip(selected = subject == subj, onClick = { subject = subj }, label = { Text(subj) })
          }
        }
        Text("Hari:", style = MaterialTheme.typography.labelLarge)
        Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
          (1..7).forEach { d ->
            FilterChip(selected = day == d, onClick = { day = d }, label = { Text(dayLabel(d)) })
          }
        }
        Text("Slot Cepat 15 Menit:", style = MaterialTheme.typography.labelLarge)
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          FilterChip(
            selected = startTime == "16:00" && endTime == "16:15",
            onClick = { startTime = "16:00"; endTime = "16:15" },
            label = { Text("16:00–16:15") },
          )
          FilterChip(
            selected = startTime == "16:15" && endTime == "16:30",
            onClick = { startTime = "16:15"; endTime = "16:30" },
            label = { Text("16:15–16:30") },
          )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          OutlinedTextField(value = startTime, onValueChange = { startTime = it }, label = { Text("Mulai") }, singleLine = true, modifier = Modifier.weight(1f))
          OutlinedTextField(value = endTime, onValueChange = { endTime = it }, label = { Text("Selesai") }, singleLine = true, modifier = Modifier.weight(1f))
        }
        OutlinedTextField(value = tutorMode, onValueChange = { tutorMode = it }, label = { Text("Kegiatan Les (Ringkasan/Ujian)") }, singleLine = true)
        OutlinedTextField(value = targetNote, onValueChange = { targetNote = it }, label = { Text("Target Belajar") }, singleLine = true)
      }
    },
    confirmButton = {
      Button(
        onClick = {
          onSave(
            ScheduleEntity(
              id = initial?.id ?: 0L,
              gradeLevel = defaultGrade,
              semester = initial?.semester ?: defaultSemester.name,
              dayOfWeek = day,
              startTime = startTime.trim(),
              endTime = endTime.trim(),
              subject = subject,
              tutorModeLabel = tutorMode.trim(),
              targetNote = targetNote.trim(),
            )
          )
        },
      ) { Text("Simpan") }
    },
    dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") } },
  )
}
