package com.example.ui.screens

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material.icons.filled.Visibility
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.unit.dp
import com.example.data.local.StudentDecrypted
import com.example.data.local.UserRole
import com.example.ui.components.PointsBadgePill
import com.example.ui.components.ProfileAvatarImage
import com.example.ui.components.SearchInputBar

@Composable
fun StudentsScreen(
  userRole: UserRole,
  activeAvatarKey: String?,
  gradeFilter: Int,
  searchQuery: String,
  students: List<StudentDecrypted>,
  onFilterChange: (Int, String) -> Unit,
  onOpenAvatarPicker: () -> Unit,
  onSaveStudent: (Long, String, Int, String, String, String, String, Int, String, Int, Int) -> Unit,
  onDeleteStudent: (StudentDecrypted) -> Unit,
  onExportPdf: () -> Unit,
  onExportExcel: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var viewingStudent by remember { mutableStateOf<StudentDecrypted?>(null) }
  var editingStudent by remember { mutableStateOf<StudentDecrypted?>(null) }
  var showAddDialog by remember { mutableStateOf(false) }

  Scaffold(
    modifier = modifier.fillMaxSize(),
    floatingActionButton = {
      FloatingActionButton(
        onClick = { showAddDialog = true },
        containerColor = MaterialTheme.colorScheme.primary,
        modifier = Modifier.testTag("add_student_fab"),
      ) {
        Icon(Icons.Filled.Add, contentDescription = "Tambah Profil Anak")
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
        Text("Profil Anak & Target Belajar", style = MaterialTheme.typography.headlineSmall)
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          Icon(Icons.Filled.Lock, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary, modifier = Modifier.size(16.dp))
          Text(
            "Tanpa nomor siswa • Data nama orang tua & kontak terenkripsi AES-256-GCM.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      item {
        Card(
          shape = RoundedCornerShape(20.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onOpenAvatarPicker)
            .testTag("profile_avatar_banner_card"),
        ) {
          Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            ProfileAvatarImage(
              avatarKey = activeAvatarKey,
              role = userRole,
              size = 56.dp,
              contentDescription = "Foto Profil Aktif",
              showEditBadge = true,
            )
            Column(modifier = Modifier.weight(1f)) {
              Text(
                "Foto Profil Akun (${userRole.label})",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
              )
              Text(
                "Pilih kartun anak SD Indonesia, orang tua, atau foto dari galeri HP.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.88f),
              )
            }
            Button(
              onClick = onOpenAvatarPicker,
              modifier = Modifier.testTag("change_profile_photo_btn"),
            ) {
              Text("Pilih Foto")
            }
          }
        }
      }

      item {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          OutlinedButton(
            onClick = onExportPdf,
            modifier = Modifier.weight(1f).testTag("students_export_pdf_btn"),
          ) {
            Icon(Icons.Filled.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.size(4.dp))
            Text("Ekspor PDF")
          }
          OutlinedButton(
            onClick = onExportExcel,
            modifier = Modifier.weight(1f).testTag("students_export_excel_btn"),
          ) {
            Icon(Icons.Filled.TableChart, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.size(4.dp))
            Text("Ekspor Excel")
          }
        }
      }

      item {
        SearchInputBar(
          query = searchQuery,
          onQueryChange = { onFilterChange(gradeFilter, it) },
          placeholder = "Cari nama anak atau pesan penyemangat...",
          testTag = "students_search_input",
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
            selected = gradeFilter == 0,
            onClick = { onFilterChange(0, searchQuery) },
            label = { Text("Semua") },
          )
          (1..6).forEach { g ->
            FilterChip(
              selected = gradeFilter == g,
              onClick = { onFilterChange(g, searchQuery) },
              label = { Text("Kelas $g") },
            )
          }
        }
      }

      if (students.isEmpty()) {
        item {
          Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Text(
              "Belum ada profil anak yang cocok dengan pencarian.",
              modifier = Modifier.padding(20.dp),
              style = MaterialTheme.typography.bodyMedium,
            )
          }
        }
      } else {
        items(students, key = { it.id }) { s ->
          Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(20.dp))
              .clickable { viewingStudent = s }
              .testTag("student_card_${s.id}"),
          ) {
            Row(
              modifier = Modifier.padding(14.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              Surface(
                color = MaterialTheme.colorScheme.primaryContainer,
                shape = CircleShape,
                modifier = Modifier.size(46.dp),
              ) {
                Box(contentAlignment = Alignment.Center) {
                  Icon(Icons.Filled.Person, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimaryContainer)
                }
              }
              Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(s.fullName, style = MaterialTheme.typography.titleMedium)
                Text(
                  "Kelas ${s.gradeLevel} SD • Target ${s.dailyTargetMinutes} mnt/hari",
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                  "Orang Tua: ${s.parentName}",
                  style = MaterialTheme.typography.labelMedium,
                  color = MaterialTheme.colorScheme.primary,
                )
                Text(
                  "\"${s.motivationNote}\"",
                  style = MaterialTheme.typography.bodyMedium,
                  fontStyle = FontStyle.Italic,
                  color = MaterialTheme.colorScheme.secondary,
                )
              }
              Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                PointsBadgePill(points = s.totalPoints)
                Row {
                  IconButton(onClick = { viewingStudent = s }, modifier = Modifier.testTag("view_student_${s.id}")) {
                    Icon(Icons.Filled.Visibility, contentDescription = "Lihat Profil")
                  }
                  IconButton(onClick = { editingStudent = s }, modifier = Modifier.testTag("edit_student_${s.id}")) {
                    Icon(Icons.Filled.Edit, contentDescription = "Ubah Profil")
                  }
                  IconButton(onClick = { onDeleteStudent(s) }, modifier = Modifier.testTag("delete_student_${s.id}")) {
                    Icon(Icons.Filled.Delete, contentDescription = "Hapus Profil", tint = MaterialTheme.colorScheme.error)
                  }
                }
              }
            }
          }
        }
      }
    }
  }

  viewingStudent?.let { s ->
    AlertDialog(
      onDismissRequest = { viewingStudent = null },
      title = { Text(s.fullName, style = MaterialTheme.typography.titleLarge) },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
          Text("Jenjang: Kelas ${s.gradeLevel} SD")
          Text("Target Les Privat: ${s.dailyTargetMinutes} menit / hari")
          Text("Jenis Kelamin: ${if (s.gender == "L") "Laki-laki" else "Perempuan"}")
          Text("Orang Tua Pendamping: ${s.parentName}")
          Text("Kontak Orang Tua: ${s.parentContact}")
          Text("Poin Bintang: ${s.totalPoints} • Streak: ${s.currentStreak} hari")
          Text("Pesan Penyemangat: \"${s.motivationNote}\"")
          Text("Catatan Belajar: ${s.notes.ifBlank { "-" }}")
          Surface(
            color = MaterialTheme.colorScheme.tertiaryContainer,
            contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
            shape = RoundedCornerShape(10.dp),
          ) {
            Text(
              "Status Privasi: Terenkripsi AES-256-GCM di SQLite",
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.onTertiaryContainer,
              modifier = Modifier.padding(8.dp),
            )
          }
        }
      },
      confirmButton = { Button(onClick = { viewingStudent = null }) { Text("Tutup") } },
    )
  }

  if (showAddDialog || editingStudent != null) {
    StudentEditorDialog(
      initial = editingStudent,
      onSave = { id, name, grade, gender, parent, contact, notes, targetMin, motivation ->
        onSaveStudent(
          id,
          name,
          grade,
          gender,
          parent,
          contact,
          notes,
          targetMin,
          motivation,
          editingStudent?.totalPoints ?: 100,
          editingStudent?.currentStreak ?: 1,
        )
        showAddDialog = false
        editingStudent = null
      },
      onDismiss = {
        showAddDialog = false
        editingStudent = null
      },
    )
  }
}

@Composable
private fun StudentEditorDialog(
  initial: StudentDecrypted?,
  onSave: (Long, String, Int, String, String, String, String, Int, String) -> Unit,
  onDismiss: () -> Unit,
) {
  var fullName by remember { mutableStateOf(initial?.fullName ?: "") }
  var grade by remember { mutableIntStateOf(initial?.gradeLevel ?: 4) }
  var gender by remember { mutableStateOf(initial?.gender ?: "L") }
  var parentName by remember { mutableStateOf(initial?.parentName ?: "") }
  var parentContact by remember { mutableStateOf(initial?.parentContact ?: "") }
  var targetMin by remember { mutableIntStateOf(initial?.dailyTargetMinutes ?: 30) }
  var motivation by remember { mutableStateOf(initial?.motivationNote ?: "Semangat terus belajar di rumah bersama Kiki & Nando!") }
  var notes by remember { mutableStateOf(initial?.notes ?: "") }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text(if (initial == null) "Tambah Profil Anak" else "Ubah Profil Anak") },
    text = {
      Column(
        modifier = Modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        OutlinedTextField(
          value = fullName,
          onValueChange = { fullName = it },
          label = { Text("Nama Panggilan / Lengkap Anak") },
          singleLine = true,
          modifier = Modifier.testTag("student_name_input"),
        )
        Text("Kelas (1–6 SD):", style = MaterialTheme.typography.labelLarge)
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
          (1..6).forEach { g ->
            FilterChip(
              selected = grade == g,
              onClick = { grade = g },
              label = { Text("$g") },
            )
          }
        }
        Text("Target Belajar Harian:", style = MaterialTheme.typography.labelLarge)
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          listOf(20, 30, 45, 60).forEach { mins ->
            FilterChip(
              selected = targetMin == mins,
              onClick = { targetMin = mins },
              label = { Text("$mins mnt") },
            )
          }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          FilterChip(selected = gender == "L", onClick = { gender = "L" }, label = { Text("Laki-laki") })
          FilterChip(selected = gender == "P", onClick = { gender = "P" }, label = { Text("Perempuan") })
        }
        OutlinedTextField(value = parentName, onValueChange = { parentName = it }, label = { Text("Nama Orang Tua Pendamping") }, singleLine = true)
        OutlinedTextField(value = parentContact, onValueChange = { parentContact = it }, label = { Text("No. HP Orang Tua") }, singleLine = true)
        OutlinedTextField(value = motivation, onValueChange = { motivation = it }, label = { Text("Kalimat Penyemangat Orang Tua") }, minLines = 2)
        OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text("Fokus Materi Les di Rumah") }, minLines = 2)
      }
    },
    confirmButton = {
      Button(
        onClick = {
          if (fullName.isNotBlank()) {
            onSave(
              initial?.id ?: 0L,
              fullName,
              grade,
              gender,
              parentName.ifBlank { "Orang Tua" },
              parentContact,
              notes,
              targetMin,
              motivation.ifBlank { "Semangat terus belajar bersama Kiki & Nando!" },
            )
          }
        },
        modifier = Modifier.testTag("student_save_button"),
      ) { Text("Simpan") }
    },
    dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") } },
  )
}
