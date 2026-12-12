package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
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
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.StudentDecrypted
import com.example.data.local.UserEntity
import com.example.data.local.UserRole
import com.example.ui.viewmodel.AuthUiState

@Composable
fun LoginScreen(
  authState: AuthUiState,
  registeredUsers: List<UserEntity>,
  registeredStudents: List<StudentDecrypted>,
  onLogin: (String, String, UserRole) -> Unit,
  onRegister: (String, String, UserRole, String, String, String, Int, Long?, String, String) -> Unit,
  onLoadRecoveryQuestion: (String, UserRole) -> Unit,
  onResetPassword: (String, UserRole, String, String, () -> Unit) -> Unit,
  onClearMessages: () -> Unit,
) {
  var selectedRole by remember { mutableStateOf(UserRole.ANAK) }
  var isRegisterMode by remember { mutableStateOf(registeredUsers.isEmpty()) }
  var hasInitializedMode by remember { mutableStateOf(false) }
  var showRecoveryDialog by remember { mutableStateOf(false) }

  LaunchedEffect(registeredUsers.size) {
    if (!hasInitializedMode) {
      isRegisterMode = registeredUsers.isEmpty()
      hasInitializedMode = true
    }
  }

  var username by remember { mutableStateOf("") }
  var password by remember { mutableStateOf("") }
  var displayName by remember { mutableStateOf("") }
  var recoveryQuestion by remember { mutableStateOf("Apa nama maskot di aplikasi ini?") }
  var recoveryAnswer by remember { mutableStateOf("") }
  var selectedGrade by remember { mutableIntStateOf(1) }
  var selectedGender by remember { mutableStateOf("L") }
  var existingChildId by remember { mutableStateOf<Long?>(null) }
  var childNameInput by remember { mutableStateOf("") }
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
            registeredUsers = registeredUsers,
            registeredStudents = registeredStudents,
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
            selectedGender = selectedGender,
            onGenderChange = { selectedGender = it },
            existingChildId = existingChildId,
            onExistingChildSelect = { child ->
              existingChildId = child?.id
              if (child != null) {
                selectedGrade = child.gradeLevel
              }
            },
            childNameInput = childNameInput,
            onChildNameChange = { childNameInput = it },
            showPassword = showPassword,
            onToggleShowPassword = { showPassword = !showPassword },
            authState = authState,
            onSubmit = {
              if (isRegisterMode) {
                onRegister(
                  username,
                  displayName,
                  selectedRole,
                  password,
                  recoveryQuestion,
                  recoveryAnswer,
                  selectedGrade,
                  existingChildId,
                  childNameInput,
                  selectedGender,
                )
              } else {
                onLogin(username, password, selectedRole)
              }
            },
            onOpenRecovery = { onClearMessages(); showRecoveryDialog = true },
            onSelectRegisteredAccount = { acc ->
              val r = runCatching { UserRole.valueOf(acc.role) }.getOrDefault(UserRole.ANAK)
              selectedRole = r
              username = acc.username
              password = ""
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
            registeredUsers = registeredUsers,
            registeredStudents = registeredStudents,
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
            selectedGender = selectedGender,
            onGenderChange = { selectedGender = it },
            existingChildId = existingChildId,
            onExistingChildSelect = { child ->
              existingChildId = child?.id
              if (child != null) {
                selectedGrade = child.gradeLevel
              }
            },
            childNameInput = childNameInput,
            onChildNameChange = { childNameInput = it },
            showPassword = showPassword,
            onToggleShowPassword = { showPassword = !showPassword },
            authState = authState,
            onSubmit = {
              if (isRegisterMode) {
                onRegister(
                  username,
                  displayName,
                  selectedRole,
                  password,
                  recoveryQuestion,
                  recoveryAnswer,
                  selectedGrade,
                  existingChildId,
                  childNameInput,
                  selectedGender,
                )
              } else {
                onLogin(username, password, selectedRole)
              }
            },
            onOpenRecovery = { onClearMessages(); showRecoveryDialog = true },
            onSelectRegisteredAccount = { acc ->
              val r = runCatching { UserRole.valueOf(acc.role) }.getOrDefault(UserRole.ANAK)
              selectedRole = r
              username = acc.username
              password = ""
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
  val floatTransition = rememberInfiniteTransition(label = "hero_float")
  val bobOffset by floatTransition.animateFloat(
    initialValue = -3f,
    targetValue = 3f,
    animationSpec = infiniteRepeatable(
      animation = tween(durationMillis = 1900, easing = FastOutSlowInEasing),
      repeatMode = RepeatMode.Reverse,
    ),
    label = "avatar_bob",
  )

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
        painter = painterResource(id = R.drawable.sdn_sengon_kepatihan_hero_1797039279388),
        contentDescription = "Ilustrasi Kartun Anak SD di SDN Sengon -Kepatihan JOMBANG",
        contentScale = ContentScale.Crop,
        modifier = Modifier
          .fillMaxWidth()
          .height(195.dp),
      )
    }

    Row(
      horizontalArrangement = Arrangement.spacedBy(12.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Image(
        painter = painterResource(id = R.drawable.img_avatar_siswa_putri_1797030530371),
        contentDescription = "Kartun Siswi SD Indonesia",
        contentScale = ContentScale.Crop,
        modifier = Modifier
          .offset(y = bobOffset.dp)
          .size(48.dp)
          .clip(CircleShape)
          .border(2.dp, MaterialTheme.colorScheme.secondary, CircleShape),
      )
      Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
          text = "Belajar bersama Kiki dan Nando",
          style = MaterialTheme.typography.headlineSmall,
          color = MaterialTheme.colorScheme.primary,
          textAlign = TextAlign.Center,
        )
        Text(
          text = "Les Privat di Rumah • Anak & Orang Tua • SD Kelas 1–6",
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          textAlign = TextAlign.Center,
        )
      }
      Image(
        painter = painterResource(id = R.drawable.img_avatar_siswa_putra_1797030532390),
        contentDescription = "Kartun Siswa SD Indonesia",
        contentScale = ContentScale.Crop,
        modifier = Modifier
          .offset(y = (-bobOffset).dp)
          .size(48.dp)
          .clip(CircleShape)
          .border(2.dp, MaterialTheme.colorScheme.primary, CircleShape),
      )
    }
  }
}

@Composable
private fun LoginFormCard(
  modifier: Modifier = Modifier,
  registeredUsers: List<UserEntity>,
  registeredStudents: List<StudentDecrypted>,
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
  selectedGender: String,
  onGenderChange: (String) -> Unit,
  existingChildId: Long?,
  onExistingChildSelect: (StudentDecrypted?) -> Unit,
  childNameInput: String,
  onChildNameChange: (String) -> Unit,
  showPassword: Boolean,
  onToggleShowPassword: () -> Unit,
  authState: AuthUiState,
  onSubmit: () -> Unit,
  onOpenRecovery: () -> Unit,
  onSelectRegisteredAccount: (UserEntity) -> Unit,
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
      AnimatedContent(
        targetState = isRegisterMode,
        transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(140)) },
        label = "auth_title",
      ) { reg ->
        Text(
          text = if (reg) "Daftar Akun Keluarga Baru" else "Masuk ke Les Privat Rumah",
          style = MaterialTheme.typography.titleLarge,
          color = MaterialTheme.colorScheme.onSurface,
        )
      }

      if (!isRegisterMode && registeredUsers.isEmpty()) {
        Surface(
          color = MaterialTheme.colorScheme.secondaryContainer,
          contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Text(
            text = "Belum ada akun terdaftar di perangkat ini. Tekan 'Daftar Akun Baru' untuk membuat profil Anak atau Orang Tua.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSecondaryContainer,
            modifier = Modifier.padding(12.dp),
          )
        }
      }

      Text(
        text = "Pilih Peran di Rumah (Anak atau Orang Tua):",
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        UserRole.entries.forEach { role ->
          val active = role == selectedRole
          val icon = when (role) {
            UserRole.ANAK -> Icons.Filled.ChildCare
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
              modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              Icon(
                imageVector = icon,
                contentDescription = role.label,
                tint = if (active) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
              )
              Text(
                text = role.label,
                style = MaterialTheme.typography.labelLarge,
                color = if (active) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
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
            label = { Text(if (selectedRole == UserRole.ANAK) "Nama Lengkap Anak" else "Nama Lengkap Orang Tua") },
            leadingIcon = { Icon(Icons.Filled.Person, contentDescription = null) },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
              .fillMaxWidth()
              .testTag("register_fullname_input"),
          )

          if (selectedRole == UserRole.ORANG_TUA) {
            if (registeredStudents.isNotEmpty()) {
              Text("Hubungkan ke Profil Anak Terdaftar (atau buat baru):", style = MaterialTheme.typography.labelLarge)
              Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                FilterChip(
                  selected = existingChildId == null,
                  onClick = { onExistingChildSelect(null) },
                  label = { Text("Buat Profil Anak Baru") },
                )
                registeredStudents.forEach { st ->
                  FilterChip(
                    selected = existingChildId == st.id,
                    onClick = { onExistingChildSelect(st) },
                    label = { Text("${st.fullName} (Kls ${st.gradeLevel})") },
                  )
                }
              }
            }
            if (existingChildId == null) {
              OutlinedTextField(
                value = childNameInput,
                onValueChange = onChildNameChange,
                label = { Text("Nama Anak yang Didampingi") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().testTag("register_child_name_input"),
              )
            }
          }

          if (selectedRole == UserRole.ANAK || existingChildId == null) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              FilterChip(selected = selectedGender == "L", onClick = { onGenderChange("L") }, label = { Text("Laki-laki") })
              FilterChip(selected = selectedGender == "P", onClick = { onGenderChange("P") }, label = { Text("Perempuan") })
            }
            Text("Pilih Kelas SD (Terkunci setelah daftar):", style = MaterialTheme.typography.labelLarge)
            Row(
              modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              (1..6).forEach { g ->
                FilterChip(
                  selected = selectedGrade == g,
                  onClick = { onGradeChange(g) },
                  label = { Text("Kelas $g") },
                  modifier = Modifier.testTag("register_grade_chip_$g"),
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
            color = MaterialTheme.colorScheme.onErrorContainer,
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

      if (!isRegisterMode && registeredUsers.isNotEmpty()) {
        Spacer(modifier = Modifier.height(2.dp))
        Text(
          text = "Akun Terdaftar di Perangkat Ini:",
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          registeredUsers.forEach { acc ->
            val r = runCatching { UserRole.valueOf(acc.role) }.getOrDefault(UserRole.ANAK)
            FilterChip(
              selected = username.equals(acc.username, ignoreCase = true) && selectedRole == r,
              onClick = { onSelectRegisteredAccount(acc) },
              label = { Text("${acc.displayName} (${r.label} • Kls ${acc.gradeLevel})") },
              modifier = Modifier.testTag("registered_account_chip_${acc.id}"),
            )
          }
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
