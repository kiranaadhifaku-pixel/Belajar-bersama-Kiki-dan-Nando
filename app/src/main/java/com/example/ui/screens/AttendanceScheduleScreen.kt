package com.example.ui.screens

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FactCheck
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.unit.dp
import com.example.data.local.AttendanceEntity
import com.example.data.local.AttendanceStatus
import com.example.data.local.ScheduleEntity
import com.example.data.local.SemesterType
import com.example.data.local.StudentDecrypted
import com.example.data.local.UserRole
import com.example.ui.components.GradeAndSemesterSelector
import com.example.ui.components.SearchInputBar
import com.example.ui.theme.AppBrandColors
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun AttendanceScheduleScreen(
  userRole: UserRole,
  selectedGrade: Int,
  selectedSemester: SemesterType,
  attendanceList: List<AttendanceEntity>,
  attendanceQuery: String,
  schedules: List<ScheduleEntity>,
  scheduleDayFilter: Int,
  scheduleQuery: String,
  allStudents: List<StudentDecrypted>,
  onGradeSemesterChange: (Int, SemesterType) -> Unit,
  onAttendanceQueryChange: (String) -> Unit,
  onSaveAttendance: (AttendanceEntity) -> Unit,
  onBatchPresent: (Int) -> Unit,
  onDeleteAttendance: (AttendanceEntity) -> Unit,
  onScheduleFilterChange: (Int, String) -> Unit,
  onSaveSchedule: (ScheduleEntity) -> Unit,
  onDeleteSchedule: (ScheduleEntity) -> Unit,
  onOpenSubjectInLearn: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  var isScheduleTab by remember { mutableStateOf(false) }
  var showAttendanceDialog by remember { mutableStateOf(false) }
  var editingAttendance by remember { mutableStateOf<AttendanceEntity?>(null) }
  var showScheduleDialog by remember { mutableStateOf(false) }
  var editingSchedule by remember { mutableStateOf<ScheduleEntity?>(null) }

  Scaffold(
    modifier = modifier.fillMaxSize(),
    floatingActionButton = {
      FloatingActionButton(
        onClick = {
          if (isScheduleTab) showScheduleDialog = true else showAttendanceDialog = true
        },
        containerColor = MaterialTheme.colorScheme.primary,
        modifier = Modifier.testTag("add_att_or_sched_fab"),
      ) {
        Icon(Icons.Filled.Add, contentDescription = if (isScheduleTab) "Tambah Jadwal" else "Tambah Absensi")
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
        Text("Absensi & Jadwal Interaktif", style = MaterialTheme.typography.headlineSmall)
        Text(
          "Rekap kehadiran online/offline dan jadwal pelajaran per Kelas & Semester.",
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
            selected = !isScheduleTab,
            onClick = { isScheduleTab = false },
            label = { Text("Absensi Siswa") },
            modifier = Modifier.weight(1f).testTag("tab_attendance"),
          )
          FilterChip(
            selected = isScheduleTab,
            onClick = { isScheduleTab = true },
            label = { Text("Jadwal Pelajaran") },
            modifier = Modifier.weight(1f).testTag("tab_schedule"),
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

      if (!isScheduleTab) {
        item {
          val hadirCount = attendanceList.count { it.status == AttendanceStatus.HADIR.name }
          val izinCount = attendanceList.count { it.status == AttendanceStatus.IZIN.name }
          val sakitCount = attendanceList.count { it.status == AttendanceStatus.SAKIT.name }
          val alpaCount = attendanceList.count { it.status == AttendanceStatus.ALPA.name }

          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            AttendanceSummaryPill("Hadir", hadirCount, MaterialTheme.colorScheme.tertiaryContainer, Modifier.weight(1f))
            AttendanceSummaryPill("Izin", izinCount, MaterialTheme.colorScheme.primaryContainer, Modifier.weight(1f))
            AttendanceSummaryPill("Sakit", sakitCount, MaterialTheme.colorScheme.secondaryContainer, Modifier.weight(1f))
            AttendanceSummaryPill("Alpa", alpaCount, MaterialTheme.colorScheme.errorContainer, Modifier.weight(1f))
          }
        }

        item {
          SearchInputBar(
            query = attendanceQuery,
            onQueryChange = onAttendanceQueryChange,
            placeholder = "Cari nama siswa, status, atau catatan...",
            testTag = "attendance_search_input",
          )
        }

        item {
          Button(
            onClick = { onBatchPresent(0) },
            modifier = Modifier.fillMaxWidth().testTag("batch_attendance_btn"),
          ) {
            Icon(Icons.Filled.CheckCircle, contentDescription = null)
            Spacer(modifier = Modifier.size(6.dp))
            Text("Catat Hadir Semua Siswa Hari Ini")
          }
        }

        items(attendanceList, key = { it.id }) { rec ->
          val statusColor = when (rec.status) {
            AttendanceStatus.HADIR.name -> MaterialTheme.colorScheme.tertiaryContainer
            AttendanceStatus.IZIN.name -> MaterialTheme.colorScheme.primaryContainer
            AttendanceStatus.SAKIT.name -> MaterialTheme.colorScheme.secondaryContainer
            else -> MaterialTheme.colorScheme.errorContainer
          }
          Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Row(
              modifier = Modifier.padding(14.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Icon(Icons.Filled.FactCheck, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
              Column(modifier = Modifier.weight(1f)) {
                Text(rec.studentName, style = MaterialTheme.typography.titleMedium)
                Text("${rec.dateIso} • Kelas ${rec.gradeLevel} • ${rec.note.ifBlank { "-" }}", style = MaterialTheme.typography.bodyMedium)
              }
              Surface(color = statusColor, shape = RoundedCornerShape(10.dp)) {
                Text(
                  text = rec.status,
                  style = MaterialTheme.typography.labelLarge,
                  modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                )
              }
              IconButton(onClick = { editingAttendance = rec }) {
                Icon(Icons.Filled.Edit, contentDescription = "Ubah Absensi")
              }
              IconButton(onClick = { onDeleteAttendance(rec) }) {
                Icon(Icons.Filled.Delete, contentDescription = "Hapus Absensi", tint = MaterialTheme.colorScheme.error)
              }
            }
          }
        }
      } else {
        item {
          SearchInputBar(
            query = scheduleQuery,
            onQueryChange = { onScheduleFilterChange(scheduleDayFilter, it) },
            placeholder = "Cari mata pelajaran atau nama guru...",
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
            (1..6).forEach { d ->
              FilterChip(
                selected = scheduleDayFilter == d,
                onClick = { onScheduleFilterChange(d, scheduleQuery) },
                label = { Text(dayLabel(d)) },
              )
            }
          }
        }

        items(schedules, key = { it.id }) { item ->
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
                Text("${dayLabel(item.dayOfWeek)} • ${item.startTime}–${item.endTime}", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                Text(item.subject, style = MaterialTheme.typography.titleMedium)
                Text("${item.teacherName} • ${item.roomName}", style = MaterialTheme.typography.bodyMedium)
              }
              if (userRole == UserRole.GURU) {
                IconButton(onClick = { editingSchedule = item }) {
                  Icon(Icons.Filled.Edit, contentDescription = "Ubah Jadwal")
                }
                IconButton(onClick = { onDeleteSchedule(item) }) {
                  Icon(Icons.Filled.Delete, contentDescription = "Hapus Jadwal", tint = MaterialTheme.colorScheme.error)
                }
              }
              Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "Buka Materi", tint = MaterialTheme.colorScheme.primary)
            }
          }
        }
      }
    }
  }

  if (showAttendanceDialog || editingAttendance != null) {
    AttendanceEditorDialog(
      initial = editingAttendance,
      students = allStudents,
      defaultGrade = selectedGrade,
      defaultSemester = selectedSemester,
      onSave = { rec ->
        onSaveAttendance(rec)
        showAttendanceDialog = false
        editingAttendance = null
      },
      onDismiss = {
        showAttendanceDialog = false
        editingAttendance = null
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
private fun AttendanceSummaryPill(
  label: String,
  count: Int,
  bg: androidx.compose.ui.graphics.Color,
  modifier: Modifier = Modifier,
) {
  Surface(color = bg, shape = RoundedCornerShape(14.dp), modifier = modifier) {
    Column(
      modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Text("$count", style = MaterialTheme.typography.titleMedium)
      Text(label, style = MaterialTheme.typography.labelMedium)
    }
  }
}

@Composable
private fun AttendanceEditorDialog(
  initial: AttendanceEntity?,
  students: List<StudentDecrypted>,
  defaultGrade: Int,
  defaultSemester: SemesterType,
  onSave: (AttendanceEntity) -> Unit,
  onDismiss: () -> Unit,
) {
  val today = remember { SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date()) }
  var studentName by remember { mutableStateOf(initial?.studentName ?: students.firstOrNull()?.fullName ?: "Bima Pratama") }
  var studentId by remember { mutableStateOf(initial?.studentId ?: students.firstOrNull()?.id ?: 1L) }
  var grade by remember { mutableIntStateOf(initial?.gradeLevel ?: defaultGrade) }
  var dateIso by remember { mutableStateOf(initial?.dateIso ?: today) }
  var status by remember {
    mutableStateOf(initial?.status?.let { runCatching { AttendanceStatus.valueOf(it) }.getOrNull() } ?: AttendanceStatus.HADIR)
  }
  var note by remember { mutableStateOf(initial?.note ?: "") }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text(if (initial == null) "Catat Absensi Baru" else "Ubah Absensi") },
    text = {
      Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (students.isNotEmpty()) {
          Text("Pilih Cepat Siswa:", style = MaterialTheme.typography.labelLarge)
          Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            students.forEach { st ->
              FilterChip(
                selected = studentId == st.id,
                onClick = { studentId = st.id; studentName = st.fullName; grade = st.gradeLevel },
                label = { Text(st.fullName) },
              )
            }
          }
        }
        OutlinedTextField(value = studentName, onValueChange = { studentName = it }, label = { Text("Nama Siswa") }, singleLine = true)
        OutlinedTextField(value = dateIso, onValueChange = { dateIso = it }, label = { Text("Tanggal (YYYY-MM-DD)") }, singleLine = true)
        Text("Status Kehadiran:", style = MaterialTheme.typography.labelLarge)
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          AttendanceStatus.entries.forEach { st ->
            FilterChip(selected = status == st, onClick = { status = st }, label = { Text(st.label) })
          }
        }
        OutlinedTextField(value = note, onValueChange = { note = it }, label = { Text("Keterangan") }, singleLine = true)
      }
    },
    confirmButton = {
      Button(
        onClick = {
          onSave(
            AttendanceEntity(
              id = initial?.id ?: 0L,
              studentId = studentId,
              studentName = studentName.trim(),
              gradeLevel = grade,
              semester = defaultSemester.name,
              dateIso = dateIso.trim().ifBlank { today },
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
  var subject by remember { mutableStateOf(initial?.subject ?: "Matematika") }
  var day by remember { mutableIntStateOf(initial?.dayOfWeek ?: 1) }
  var startTime by remember { mutableStateOf(initial?.startTime ?: "07:30") }
  var endTime by remember { mutableStateOf(initial?.endTime ?: "08:40") }
  var teacher by remember { mutableStateOf(initial?.teacherName ?: "Ibu Ratna Sari, S.Pd") }
  var room by remember { mutableStateOf(initial?.roomName ?: "Ruang ${defaultGrade}A") }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text(if (initial == null) "Tambah Jadwal Pelajaran" else "Ubah Jadwal") },
    text = {
      Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(value = subject, onValueChange = { subject = it }, label = { Text("Mata Pelajaran") }, singleLine = true)
        Text("Hari:", style = MaterialTheme.typography.labelLarge)
        Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
          (1..6).forEach { d ->
            FilterChip(selected = day == d, onClick = { day = d }, label = { Text(dayLabel(d)) })
          }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          OutlinedTextField(value = startTime, onValueChange = { startTime = it }, label = { Text("Mulai") }, singleLine = true, modifier = Modifier.weight(1f))
          OutlinedTextField(value = endTime, onValueChange = { endTime = it }, label = { Text("Selesai") }, singleLine = true, modifier = Modifier.weight(1f))
        }
        OutlinedTextField(value = teacher, onValueChange = { teacher = it }, label = { Text("Nama Guru") }, singleLine = true)
        OutlinedTextField(value = room, onValueChange = { room = it }, label = { Text("Ruang Kelas") }, singleLine = true)
      }
    },
    confirmButton = {
      Button(
        onClick = {
          if (subject.isNotBlank()) {
            onSave(
              ScheduleEntity(
                id = initial?.id ?: 0L,
                gradeLevel = initial?.gradeLevel ?: defaultGrade,
                semester = initial?.semester ?: defaultSemester.name,
                dayOfWeek = day,
                startTime = startTime.trim(),
                endTime = endTime.trim(),
                subject = subject.trim(),
                teacherName = teacher.trim(),
                roomName = room.trim(),
              )
            )
          }
        },
      ) { Text("Simpan") }
    },
    dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") } },
  )
}
