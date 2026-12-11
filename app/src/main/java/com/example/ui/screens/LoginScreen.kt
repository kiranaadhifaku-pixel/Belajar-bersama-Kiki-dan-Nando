package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChildCare
import androidx.compose.material.icons.filled.FamilyRestroom
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.UserRole
import com.example.ui.viewmodel.AuthUiState

@Composable
fun LoginScreen(
  authState: AuthUiState,
  onLogin: (String, String, UserRole) -> Unit,
  onRegister: (String, String, UserRole, String, String, String, Int) -> Unit,
  onLoadRecoveryQuestion: (String, UserRole) -> Unit,
  onResetPassword: (String, UserRole, String, String, () -> Unit) -> Unit,
  onClearMessages: () -> Unit,
) {
  var selectedRole by remember { mutableStateOf(UserRole.SISWA) }
  var isRegisterMode by remember { mutableStateOf(false) }
  var showRecoveryDialog by remember { mutableStateOf(false) }

  var username by remember { mutableStateOf("") }
  var password by remember { mutableStateOf("") }
  var displayName by remember { mutableStateOf("") }
  var recoveryQuestion by remember { mutableStateOf("Apa warna favorit kamu?") }
  var recoveryAnswer by remember { mutableStateOf("") }
  var selectedGrade by remember { mutableIntStateOf(4) }
  var showPassword by remember { mutableStateOf(false) }

  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(
        Brush.verticalGradient(
          listOf(
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
            MaterialTheme.colorScheme.background,
            MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f),
          )
        )
      )
      .safeDrawingPadding(),
  ) {
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
      val isWide = maxWidth >= 760.dp
      if (isWide) {
        Row(
          modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
          horizontalArrangement = Arrangement.spacedBy(24.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          LoginHeroPanel(modifier = Modifier.weight(1f))
          LoginFormCard(
            modifier = Modifier
              .weight(1f)
              .widthIn(max = 520.dp)
              .verticalScroll(rememberScrollState()),
            selectedRole = selectedRole,
            onRoleChange = { selectedRole = it; onClearMessages() },
            isRegisterMode = isRegisterMode,
            onToggleMode = { isRegisterMode = !isRegisterMode; onClearMessages() },
            username = username,
            onUsernameChange = { username = it },
            password = password,
            onPasswordChange = { password = it },
            displayName = displayName,
            onDisplayNameChange = { displayName = it },
            recoveryQuestion = recoveryQuestion,
            onRecoveryQuestionChange = { recoveryQuestion = it },
            recoveryAnswer = recoveryAnswer,
            onRecoveryAnswerChange = { recoveryAnswer = it },
            selectedGrade = selectedGrade,
            onGradeChange = { selectedGrade = it },
            showPassword = showPassword,
            onToggleShowPassword = { showPassword = !showPassword },
            authState = authState,
            onSubmit = {
              if (isRegisterMode) {
                onRegister(username, displayName, selectedRole, password, recoveryQuestion, recoveryAnswer, selectedGrade)
              } else {
                onLogin(username, password, selectedRole)
              }
            },
            onOpenRecovery = { onClearMessages(); showRecoveryDialog = true },
            onFillDemo = { role, u, p ->
              selectedRole = role
              username = u
              password = p
              isRegisterMode = false
              onClearMessages()
            },
          )
        }
      } else {
        Column(
          modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
          LoginHeroPanel(modifier = Modifier.fillMaxWidth())
          LoginFormCard(
            modifier = Modifier
              .fillMaxWidth()
              .widthIn(max = 520.dp),
            selectedRole = selectedRole,
            onRoleChange = { selectedRole = it; onClearMessages() },
            isRegisterMode = isRegisterMode,
            onToggleMode = { isRegisterMode = !isRegisterMode; onClearMessages() },
            username = username,
            onUsernameChange = { username = it },
            password = password,
            onPasswordChange = { password = it },
            displayName = displayName,
            onDisplayNameChange = { displayName = it },
            recoveryQuestion = recoveryQuestion,
            onRecoveryQuestionChange = { recoveryQuestion = it },
            recoveryAnswer = recoveryAnswer,
            onRecoveryAnswerChange = { recoveryAnswer = it },
            selectedGrade = selectedGrade,
            onGradeChange = { selectedGrade = it },
            showPassword = showPassword,
            onToggleShowPassword = { showPassword = !showPassword },
            authState = authState,
            onSubmit = {
              if (isRegisterMode) {
                onRegister(username, displayName, selectedRole, password, recoveryQuestion, recoveryAnswer, selectedGrade)
              } else {
                onLogin(username, password, selectedRole)
              }
            },
            onOpenRecovery = { onClearMessages(); showRecoveryDialog = true },
            onFillDemo = { role, u, p ->
              selectedRole = role
              username = u
              password = p
              isRegisterMode = false
              onClearMessages()
            },
          )
        }
      }
    }
  }

  if (showRecoveryDialog) {
    PasswordRecoveryDialog(
      initialRole = selectedRole,
      initialUsername = username,
      authState = authState,
      onLoadQuestion = onLoadRecoveryQuestion,
      onReset = { u, role, ans, newPass ->
        onResetPassword(u, role, ans, newPass) {
          showRecoveryDialog = false
          username = u
          selectedRole = role
          password = newPass
        }
      },
      onDismiss = { showRecoveryDialog = false; onClearMessages() },
    )
  }
}

@Composable
private fun LoginHeroPanel(modifier: Modifier = Modifier) {
  Column(
    modifier = modifier,
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    Card(
      shape = RoundedCornerShape(26.dp),
      elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
      modifier = Modifier.fillMaxWidth(),
    ) {
      Image(
        painter = painterResource(id = R.drawable.img_kiki_nando_hero_1796987744037),
        contentDescription = "Ilustrasi Kiki dan Nando Belajar Bersama",
        contentScale = ContentScale.Crop,
        modifier = Modifier
          .fillMaxWidth()
          .height(185.dp),
      )
    }

    Row(
      horizontalArrangement = Arrangement.spacedBy(12.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Image(
        painter = painterResource(id = R.drawable.img_avatar_kiki_1796987744916),
        contentDescription = "Avatar Kiki",
        modifier = Modifier
          .size(48.dp)
          .clip(CircleShape)
          .border(2.dp, MaterialTheme.colorScheme.primary, CircleShape),
      )
      Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
          text = "Belajar bersama Kiki dan Nando",
          style = MaterialTheme.typography.headlineSmall,
          color = MaterialTheme.colorScheme.primary,
          textAlign = TextAlign.Center,
        )
        Text(
          text = "SD Kelas 1–6 • Kurikulum Merdeka Jawa Timur",
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          textAlign = TextAlign.Center,
        )
      }
      Image(
        painter = painterResource(id = R.drawable.img_avatar_nando_1796987745182),
        contentDescription = "Avatar Nando",
        modifier = Modifier
          .size(48.dp)
          .clip(CircleShape)
          .border(2.dp, MaterialTheme.colorScheme.secondary, CircleShape),
      )
    }
  }
}

@Composable
private fun LoginFormCard(
  modifier: Modifier = Modifier,
  selectedRole: UserRole,
  onRoleChange: (UserRole) -> Unit,
  isRegisterMode: Boolean,
  onToggleMode: () -> Unit,
  username: String,
  onUsernameChange: (String) -> Unit,
  password: String,
  onPasswordChange: (String) -> Unit,
  displayName: String,
  onDisplayNameChange: (String) -> Unit,
  recoveryQuestion: String,
  onRecoveryQuestionChange: (String) -> Unit,
  recoveryAnswer: String,
  onRecoveryAnswerChange: (String) -> Unit,
  selectedGrade: Int,
  onGradeChange: (Int) -> Unit,
  showPassword: Boolean,
  onToggleShowPassword: () -> Unit,
  authState: AuthUiState,
  onSubmit: () -> Unit,
  onOpenRecovery: () -> Unit,
  onFillDemo: (UserRole, String, String) -> Unit,
) {
  Card(
    shape = RoundedCornerShape(24.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
    modifier = modifier,
  ) {
    Column(
      modifier = Modifier.padding(20.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Text(
        text = if (isRegisterMode) "Buat Akun Baru" else "Masuk ke Ruang Belajar",
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.onSurface,
      )

      Text(
        text = "Pilih Peran Pengguna:",
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        UserRole.entries.forEach { role ->
          val active = role == selectedRole
          val icon = when (role) {
            UserRole.SISWA -> Icons.Filled.ChildCare
            UserRole.GURU -> Icons.Filled.School
            UserRole.ORANG_TUA -> Icons.Filled.FamilyRestroom
          }
          Surface(
            color = if (active) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
              .weight(1f)
              .clip(RoundedCornerShape(14.dp))
              .border(
                width = if (active) 2.dp else 1.dp,
                color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f),
                shape = RoundedCornerShape(14.dp),
              )
              .clickable { onRoleChange(role) }
              .testTag("role_selector_${role.name.lowercase()}"),
          ) {
            Column(
              modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              Icon(
                imageVector = icon,
                contentDescription = role.label,
                tint = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
              )
              Text(
                text = role.label,
                style = MaterialTheme.typography.labelLarge,
                color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }
      }

      AnimatedVisibility(visible = isRegisterMode) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          OutlinedTextField(
            value = displayName,
            onValueChange = onDisplayNameChange,
            label = { Text("Nama Lengkap") },
            leadingIcon = { Icon(Icons.Filled.Person, contentDescription = null) },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
              .fillMaxWidth()
              .testTag("register_fullname_input"),
          )
          if (selectedRole != UserRole.GURU) {
            Row(
              horizontalArrangement = Arrangement.spacedBy(6.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text("Kelas:", style = MaterialTheme.typography.labelLarge)
              (1..6).forEach { g ->
                FilterChip(
                  selected = selectedGrade == g,
                  onClick = { onGradeChange(g) },
                  label = { Text("$g") },
                )
              }
            }
          }
        }
      }

      OutlinedTextField(
        value = username,
        onValueChange = onUsernameChange,
        label = { Text("Nama Pengguna (Username)") },
        leadingIcon = { Icon(Icons.Filled.Person, contentDescription = null) },
        singleLine = true,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("login_username_input"),
      )

      OutlinedTextField(
        value = password,
        onValueChange = onPasswordChange,
        label = { Text("Kata Sandi") },
        leadingIcon = { Icon(Icons.Filled.Lock, contentDescription = null) },
        trailingIcon = {
          IconButton(onClick = onToggleShowPassword) {
            Icon(
              imageVector = if (showPassword) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
              contentDescription = "Tampilkan atau sembunyikan kata sandi",
            )
          }
        },
        visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
        singleLine = true,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("login_password_input"),
      )

      AnimatedVisibility(visible = isRegisterMode) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          OutlinedTextField(
            value = recoveryQuestion,
            onValueChange = onRecoveryQuestionChange,
            label = { Text("Pertanyaan Pemulihan Sandi") },
            leadingIcon = { Icon(Icons.Filled.Key, contentDescription = null) },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth(),
          )
          OutlinedTextField(
            value = recoveryAnswer,
            onValueChange = onRecoveryAnswerChange,
            label = { Text("Jawaban Pemulihan") },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth(),
          )
        }
      }

      authState.errorMessage?.let { err ->
        Surface(color = MaterialTheme.colorScheme.errorContainer, shape = RoundedCornerShape(12.dp)) {
          Text(
            text = err,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.error,
            modifier = Modifier.padding(10.dp),
          )
        }
      }

      authState.infoMessage?.let { info ->
        Surface(color = MaterialTheme.colorScheme.tertiaryContainer, shape = RoundedCornerShape(12.dp)) {
          Text(
            text = info,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onTertiaryContainer,
            modifier = Modifier.padding(10.dp),
          )
        }
      }

      Button(
        onClick = onSubmit,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
          .fillMaxWidth()
          .height(52.dp)
          .testTag("login_submit_button"),
      ) {
        Text(
          text = if (isRegisterMode) "Daftar & Masuk" else "Masuk Sekarang",
          style = MaterialTheme.typography.titleMedium,
        )
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        TextButton(
          onClick = onOpenRecovery,
          modifier = Modifier.testTag("forgot_password_button"),
        ) {
          Text("Lupa Kata Sandi?")
        }
        TextButton(
          onClick = onToggleMode,
          modifier = Modifier.testTag("toggle_register_button"),
        ) {
          Text(if (isRegisterMode) "Sudah Punya Akun" else "Daftar Akun Baru")
        }
      }

      if (!isRegisterMode) {
        Spacer(modifier = Modifier.height(2.dp))
        Text(
          text = "Isi Cepat Akun Contoh (Offline SQLite):",
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          OutlinedButton(
            onClick = { onFillDemo(UserRole.SISWA, "siswa1", "kiki123") },
            modifier = Modifier.weight(1f).testTag("demo_siswa_btn"),
          ) { Text("Siswa", style = MaterialTheme.typography.labelMedium) }
          OutlinedButton(
            onClick = { onFillDemo(UserRole.GURU, "guru1", "guru123") },
            modifier = Modifier.weight(1f).testTag("demo_guru_btn"),
          ) { Text("Guru", style = MaterialTheme.typography.labelMedium) }
          OutlinedButton(
            onClick = { onFillDemo(UserRole.ORANG_TUA, "ortu1", "ortu123") },
            modifier = Modifier.weight(1f).testTag("demo_ortu_btn"),
          ) { Text("Ortu", style = MaterialTheme.typography.labelMedium) }
        }
      }
    }
  }
}

@Composable
private fun PasswordRecoveryDialog(
  initialRole: UserRole,
  initialUsername: String,
  authState: AuthUiState,
  onLoadQuestion: (String, UserRole) -> Unit,
  onReset: (String, UserRole, String, String) -> Unit,
  onDismiss: () -> Unit,
) {
  var username by remember { mutableStateOf(initialUsername) }
  var role by remember { mutableStateOf(initialRole) }
  var answer by remember { mutableStateOf("") }
  var newPassword by remember { mutableStateOf("") }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text("Pemulihan Kata Sandi", style = MaterialTheme.typography.titleLarge) },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
          "Masukkan username dan peran untuk menampilkan pertanyaan keamanan yang tersimpan aman.",
          style = MaterialTheme.typography.bodyMedium,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          UserRole.entries.forEach { r ->
            FilterChip(
              selected = role == r,
              onClick = { role = r },
              label = { Text(r.label) },
            )
          }
        }
        OutlinedTextField(
          value = username,
          onValueChange = { username = it },
          label = { Text("Username") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("recovery_username_input"),
        )
        OutlinedButton(
          onClick = { onLoadQuestion(username, role) },
          modifier = Modifier.fillMaxWidth().testTag("recovery_check_button"),
        ) {
          Text("Cek Pertanyaan Keamanan")
        }

        authState.recoveryQuestion?.let { q ->
          Surface(color = MaterialTheme.colorScheme.primaryContainer, shape = RoundedCornerShape(12.dp)) {
            Text(
              text = "Pertanyaan: $q",
              style = MaterialTheme.typography.titleSmall,
              color = MaterialTheme.colorScheme.onPrimaryContainer,
              modifier = Modifier.padding(10.dp),
            )
          }
          OutlinedTextField(
            value = answer,
            onValueChange = { answer = it },
            label = { Text("Jawaban Pemulihan") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("recovery_answer_input"),
          )
          OutlinedTextField(
            value = newPassword,
            onValueChange = { newPassword = it },
            label = { Text("Kata Sandi Baru (min 5 karakter)") },
            visualTransformation = PasswordVisualTransformation(),
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("recovery_newpass_input"),
          )
        }

        authState.errorMessage?.let { err ->
          Text(err, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
        }
      }
    },
    confirmButton = {
      if (authState.recoveryQuestion != null) {
        Button(
          onClick = { onReset(username, role, answer, newPassword) },
          modifier = Modifier.testTag("recovery_confirm_button"),
        ) {
          Text("Simpan Sandi Baru")
        }
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) { Text("Tutup") }
    },
  )
}
