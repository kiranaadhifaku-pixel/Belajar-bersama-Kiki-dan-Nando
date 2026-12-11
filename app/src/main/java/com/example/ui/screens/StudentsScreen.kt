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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.StudentDecrypted
import com.example.ui.components.PointsBadgePill
import com.example.ui.components.SearchInputBar

@Composable
fun StudentsScreen(
  gradeFilter: Int,
  searchQuery: String,
  students: List<StudentDecrypted>,
  onFilterChange: (Int, String) -> Unit,
  onSaveStudent: (Long, String, String, Int, String, String, String, String, String, Int, Int) -> Unit,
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
        Icon(Icons.Filled.Add, contentDescription = "Tambah Siswa")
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
        Text("Manajemen Data Siswa", style = MaterialTheme.typography.headlineSmall)
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          Icon(Icons.Filled.Lock, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary, modifier = Modifier.size(16.dp))
          Text(
            "Data NISN & wali terenkripsi AES-256-GCM di SQLite lokal.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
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
          placeholder = "Cari nama siswa atau kelas (mis. 4A)...",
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
              "Tidak ada data siswa yang cocok dengan pencarian.",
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
                  Icon(Icons.Filled.Person, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                }
              }
              Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(s.fullName, style = MaterialTheme.typography.titleMedium)
                Text(
                  "Kelas ${s.gradeLevel} (${s.className}) • NISN: ${s.nisn}",
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                  "Wali: ${s.parentName}",
                  style = MaterialTheme.typography.labelMedium,
                  color = MaterialTheme.colorScheme.primary,
                )
              }
              Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                PointsBadgePill(points = s.totalPoints)
                Row {
                  IconButton(onClick = { viewingStudent = s }, modifier = Modifier.testTag("view_student_${s.id}")) {
                    Icon(Icons.Filled.Visibility, contentDescription = "Lihat Siswa")
                  }
                  IconButton(onClick = { editingStudent = s }, modifier = Modifier.testTag("edit_student_${s.id}")) {
                    Icon(Icons.Filled.Edit, contentDescription = "Ubah Siswa")
                  }
                  IconButton(onClick = { onDeleteStudent(s) }, modifier = Modifier.testTag("delete_student_${s.id}")) {
                    Icon(Icons.Filled.Delete, contentDescription = "Hapus Siswa", tint = MaterialTheme.colorScheme.error)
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
          Text("NISN: ${s.nisn}", fontWeight = FontWeight.Bold)
          Text("Kelas / Ruang: Kelas ${s.gradeLevel} (${s.className})")
          Text("Jenis Kelamin: ${if (s.gender == "L") "Laki-laki" else "Perempuan"}")
          Text("Orang Tua / Wali: ${s.parentName}")
          Text("Kontak Wali: ${s.parentContact}")
          Text("Poin Bintang: ${s.totalPoints} • Streak: ${s.currentStreak} hari")
          Text("Catatan Guru: ${s.notes.ifBlank { "-" }}")
          Surface(color = MaterialTheme.colorScheme.tertiaryContainer, shape = RoundedCornerShape(10.dp)) {
            Text(
              "Status Privasi: Terenkripsi AES-256-GCM di SQLite",
              style = MaterialTheme.typography.labelMedium,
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
      onSave = { id, nisn, name, grade, cls, gender, parent, contact, notes ->
        onSaveStudent(
          id,
          nisn,
          name,
          grade,
          cls,
          gender,
          parent,
          contact,
          notes,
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
  onSave: (Long, String, String, Int, String, String, String, String, String) -> Unit,
  onDismiss: () -> Unit,
) {
  var nisn by remember { mutableStateOf(initial?.nisn ?: "") }
  var fullName by remember { mutableStateOf(initial?.fullName ?: "") }
  var grade by remember { mutableIntStateOf(initial?.gradeLevel ?: 4) }
  var className by remember { mutableStateOf(initial?.className ?: "4A") }
  var gender by remember { mutableStateOf(initial?.gender ?: "L") }
  var parentName by remember { mutableStateOf(initial?.parentName ?: "") }
  var parentContact by remember { mutableStateOf(initial?.parentContact ?: "") }
  var notes by remember { mutableStateOf(initial?.notes ?: "") }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text(if (initial == null) "Tambah Siswa Baru" else "Ubah Data Siswa") },
    text = {
      Column(
        modifier = Modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        OutlinedTextField(
          value = fullName,
          onValueChange = { fullName = it },
          label = { Text("Nama Lengkap Siswa") },
          singleLine = true,
          modifier = Modifier.testTag("student_name_input"),
        )
        OutlinedTextField(
          value = nisn,
          onValueChange = { nisn = it },
          label = { Text("NISN (Terenkripsi)") },
          singleLine = true,
          modifier = Modifier.testTag("student_nisn_input"),
        )
        Text("Kelas (1–6):", style = MaterialTheme.typography.labelLarge)
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
          (1..6).forEach { g ->
            FilterChip(
              selected = grade == g,
              onClick = { grade = g; className = "${g}A" },
              label = { Text("$g") },
            )
          }
        }
        OutlinedTextField(value = className, onValueChange = { className = it }, label = { Text("Ruang Kelas (mis. 4A)") }, singleLine = true)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          FilterChip(selected = gender == "L", onClick = { gender = "L" }, label = { Text("Laki-laki") })
          FilterChip(selected = gender == "P", onClick = { gender = "P" }, label = { Text("Perempuan") })
        }
        OutlinedTextField(value = parentName, onValueChange = { parentName = it }, label = { Text("Nama Orang Tua / Wali") }, singleLine = true)
        OutlinedTextField(value = parentContact, onValueChange = { parentContact = it }, label = { Text("No. HP Orang Tua") }, singleLine = true)
        OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text("Catatan Perkembangan") }, minLines = 2)
      }
    },
    confirmButton = {
      Button(
        onClick = {
          if (fullName.isNotBlank()) {
            onSave(initial?.id ?: 0L, nisn.ifBlank { "014000000" }, fullName, grade, className, gender, parentName.ifBlank { "Wali Murid" }, parentContact, notes)
          }
        },
        modifier = Modifier.testTag("student_save_button"),
      ) { Text("Simpan") }
    },
    dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") } },
  )
}
