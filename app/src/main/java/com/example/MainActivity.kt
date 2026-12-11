package com.example

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.FactCheck
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.local.QuizQuestionEntity
import com.example.data.local.UserRole
import com.example.ui.components.SyncAndSecurityChip
import com.example.ui.screens.AttendanceScheduleScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.LearnScreen
import com.example.ui.screens.LoginScreen
import com.example.ui.screens.NotificationsDialog
import com.example.ui.screens.QuizExamScreen
import com.example.ui.screens.ReportsScreen
import com.example.ui.screens.StudentsScreen
import com.example.ui.screens.SyncAndSecurityDialog
import com.example.ui.theme.KikiNandoTheme
import com.example.ui.viewmodel.MainViewModel
import kotlinx.coroutines.launch

const val ROUTE_DASHBOARD = "dashboard"
const val ROUTE_LEARN = "learn"
const val ROUTE_QUIZ = "quiz"
const val ROUTE_STUDENTS = "students"
const val ROUTE_ATTENDANCE = "attendance"
const val ROUTE_REPORTS = "reports"

private data class NavTab(
  val route: String,
  val label: String,
  val icon: ImageVector,
)

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      KikiNandoTheme {
        KikiNandoApp()
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KikiNandoApp(viewModel: MainViewModel = viewModel()) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  val snackbarHostState = remember { SnackbarHostState() }

  val authState by viewModel.authState.collectAsStateWithLifecycle()
  val snackbarMsg by viewModel.snackbarMessage.collectAsStateWithLifecycle()
  val isOnline by viewModel.isOnline.collectAsStateWithLifecycle()
  val pendingSyncCount by viewModel.pendingSyncCount.collectAsStateWithLifecycle()
  val unreadNotifCount by viewModel.unreadNotifCount.collectAsStateWithLifecycle()

  LaunchedEffect(snackbarMsg) {
    snackbarMsg?.let { msg ->
      snackbarHostState.showSnackbar(msg)
      viewModel.clearSnackbar()
    }
  }

  val notifPermissionLauncher = rememberLauncherForActivityResult(
    ActivityResultContracts.RequestPermission(),
  ) { _ -> }

  LaunchedEffect(authState.currentUser?.id) {
    if (authState.currentUser != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
      val granted = ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.POST_NOTIFICATIONS,
      ) == PackageManager.PERMISSION_GRANTED
      if (!granted) {
        notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
      }
    }
  }

  if (authState.isLoading) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
      CircularProgressIndicator()
    }
    return
  }

  val currentUser = authState.currentUser
  if (currentUser == null) {
    LoginScreen(
      authState = authState,
      onLogin = viewModel::login,
      onRegister = viewModel::register,
      onLoadRecoveryQuestion = viewModel::loadRecoveryQuestion,
      onResetPassword = viewModel::resetPassword,
      onClearMessages = viewModel::clearAuthMessages,
    )
    return
  }

  val userRole = remember(currentUser.role) {
    runCatching { UserRole.valueOf(currentUser.role) }.getOrDefault(UserRole.SISWA)
  }

  val selectedGrade by viewModel.selectedGrade.collectAsStateWithLifecycle()
  val selectedSemester by viewModel.selectedSemester.collectAsStateWithLifecycle()
  val materials by viewModel.materials.collectAsStateWithLifecycle()
  val learnSubjectFilter by viewModel.learnSubjectFilter.collectAsStateWithLifecycle()
  val learnQuery by viewModel.learnQuery.collectAsStateWithLifecycle()
  val isSpeaking by viewModel.ttsPlayer.isSpeaking.collectAsStateWithLifecycle()
  val activeMaterialId by viewModel.ttsPlayer.activeMaterialId.collectAsStateWithLifecycle()
  val speechRate by viewModel.ttsPlayer.speechRate.collectAsStateWithLifecycle()

  val students by viewModel.students.collectAsStateWithLifecycle()
  val allStudents by viewModel.allStudents.collectAsStateWithLifecycle()
  val studentGradeFilter by viewModel.studentGradeFilter.collectAsStateWithLifecycle()
  val studentQuery by viewModel.studentQuery.collectAsStateWithLifecycle()

  val attendanceList by viewModel.attendanceList.collectAsStateWithLifecycle()
  val attendanceQuery by viewModel.attendanceQuery.collectAsStateWithLifecycle()
  val schedules by viewModel.schedules.collectAsStateWithLifecycle()
  val scheduleDayFilter by viewModel.scheduleDayFilter.collectAsStateWithLifecycle()
  val scheduleQuery by viewModel.scheduleQuery.collectAsStateWithLifecycle()

  val quizQuestions by viewModel.quizQuestions.collectAsStateWithLifecycle()
  val quizSubjectFilter by viewModel.quizSubjectFilter.collectAsStateWithLifecycle()
  val quizQuery by viewModel.quizQuery.collectAsStateWithLifecycle()

  val examResults by viewModel.examResults.collectAsStateWithLifecycle()
  val reportSemesterAll by viewModel.reportSemesterAll.collectAsStateWithLifecycle()
  val reportQuery by viewModel.reportQuery.collectAsStateWithLifecycle()
  val badges by viewModel.badges.collectAsStateWithLifecycle()
  val notifications by viewModel.notifications.collectAsStateWithLifecycle()
  val syncQueue by viewModel.syncQueue.collectAsStateWithLifecycle()

  var showNotificationsDialog by remember { mutableStateOf(false) }
  var showSyncDialog by remember { mutableStateOf(false) }
  var launchedQuizQuestions by remember { mutableStateOf<List<QuizQuestionEntity>?>(null) }
  var launchedQuizTitle by remember { mutableStateOf<String?>(null) }

  val navController = rememberNavController()
  val navBackStackEntry by navController.currentBackStackEntryAsState()
  val currentRoute = navBackStackEntry?.destination?.route ?: ROUTE_DASHBOARD

  val tabs = remember {
    listOf(
      NavTab(ROUTE_DASHBOARD, "Beranda", Icons.Filled.Home),
      NavTab(ROUTE_LEARN, "Belajar", Icons.AutoMirrored.Filled.MenuBook),
      NavTab(ROUTE_QUIZ, "Kuis", Icons.Filled.Quiz),
      NavTab(ROUTE_STUDENTS, "Siswa", Icons.Filled.Groups),
      NavTab(ROUTE_ATTENDANCE, "Absensi", Icons.Filled.FactCheck),
      NavTab(ROUTE_REPORTS, "Laporan", Icons.AutoMirrored.Filled.Assignment),
    )
  }

  fun navigateTab(route: String) {
    navController.navigate(route) {
      popUpTo(navController.graph.findStartDestination().id) { saveState = true }
      launchSingleTop = true
      restoreState = true
    }
  }

  BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
    val isTabletOrLandscape = maxWidth >= 760.dp

    Scaffold(
      contentWindowInsets = WindowInsets.safeDrawing,
      snackbarHost = { SnackbarHost(snackbarHostState) },
      topBar = {
        TopAppBar(
          title = {
            Text(
              text = "Kiki & Nando",
              style = MaterialTheme.typography.titleLarge,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          },
          colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.background,
          ),
          actions = {
            SyncAndSecurityChip(
              isOnline = isOnline,
              pendingCount = pendingSyncCount,
              onClick = { showSyncDialog = true },
            )
            IconButton(
              onClick = { showNotificationsDialog = true },
              modifier = Modifier.testTag("open_notifications_btn"),
            ) {
              BadgedBox(
                badge = {
                  if (unreadNotifCount > 0) {
                    Badge { Text("$unreadNotifCount") }
                  }
                }
              ) {
                Icon(Icons.Filled.Notifications, contentDescription = "Notifikasi")
              }
            }
            IconButton(
              onClick = viewModel::logout,
              modifier = Modifier.testTag("logout_button"),
            ) {
              Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = "Keluar")
            }
          },
        )
      },
      bottomBar = {
        if (!isTabletOrLandscape) {
          NavigationBar {
            tabs.forEach { tab ->
              NavigationBarItem(
                selected = currentRoute == tab.route,
                onClick = { navigateTab(tab.route) },
                icon = { Icon(tab.icon, contentDescription = tab.label) },
                label = { Text(tab.label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                modifier = Modifier.testTag("bottom_nav_${tab.route}"),
              )
            }
          }
        }
      },
    ) { innerPadding ->
      Row(
        modifier = Modifier
          .fillMaxSize()
          .padding(innerPadding),
        horizontalArrangement = Arrangement.Center,
      ) {
        if (isTabletOrLandscape) {
          NavigationRail(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
          ) {
            tabs.forEach { tab ->
              NavigationRailItem(
                selected = currentRoute == tab.route,
                onClick = { navigateTab(tab.route) },
                icon = { Icon(tab.icon, contentDescription = tab.label) },
                label = { Text(tab.label) },
                modifier = Modifier.testTag("rail_nav_${tab.route}"),
              )
            }
          }
        }

        Box(
          modifier = Modifier
            .weight(1f)
            .widthIn(max = 1040.dp)
            .fillMaxSize(),
        ) {
          NavHost(
            navController = navController,
            startDestination = ROUTE_DASHBOARD,
            modifier = Modifier.fillMaxSize(),
          ) {
            composable(ROUTE_DASHBOARD) {
              DashboardScreen(
                user = currentUser,
                selectedGrade = selectedGrade,
                selectedSemester = selectedSemester,
                students = allStudents,
                badges = badges,
                results = examResults,
                schedules = schedules,
                notifications = notifications,
                onGradeSemesterChange = viewModel::setGradeAndSemester,
                onNavigateTab = ::navigateTab,
                onOpenNotifications = { showNotificationsDialog = true },
              )
            }

            composable(ROUTE_LEARN) {
              LearnScreen(
                userRole = userRole,
                selectedGrade = selectedGrade,
                selectedSemester = selectedSemester,
                subjectFilter = learnSubjectFilter,
                searchQuery = learnQuery,
                materials = materials,
                isSpeaking = isSpeaking,
                activeMaterialId = activeMaterialId,
                speechRate = speechRate,
                onGradeSemesterChange = viewModel::setGradeAndSemester,
                onFilterChange = viewModel::setLearnFilter,
                onToggleAudio = viewModel::toggleSpeakMaterial,
                onStopAudio = viewModel.ttsPlayer::stop,
                onSpeechRateChange = viewModel.ttsPlayer::setSpeechRate,
                onCompleteMaterial = viewModel::completeMaterial,
                onStartMaterialQuiz = { mat ->
                  scope.launch {
                    val matQs = viewModel.loadQuestionsForMaterial(mat.id)
                    val fallback = if (matQs.isNotEmpty()) matQs else viewModel.loadQuestionsForExam(mat.gradeLevel, selectedSemester, mat.subject)
                    if (fallback.isNotEmpty()) {
                      launchedQuizQuestions = fallback
                      launchedQuizTitle = "Kuis: ${mat.title}"
                      navigateTab(ROUTE_QUIZ)
                    } else {
                      viewModel.showMessage("Belum ada soal untuk materi ini. Gunakan Bank Soal untuk menambah soal.")
                    }
                  }
                },
                onSaveMaterial = viewModel::saveMaterial,
                onDeleteMaterial = viewModel::deleteMaterial,
              )
            }

            composable(ROUTE_QUIZ) {
              QuizExamScreen(
                userRole = userRole,
                selectedGrade = selectedGrade,
                selectedSemester = selectedSemester,
                subjectFilter = quizSubjectFilter,
                searchQuery = quizQuery,
                questions = quizQuestions,
                activeQuizLaunchQuestions = launchedQuizQuestions,
                activeQuizTitle = launchedQuizTitle,
                onConsumeLaunchedQuiz = {
                  launchedQuizQuestions = null
                  launchedQuizTitle = null
                },
                onGradeSemesterChange = viewModel::setGradeAndSemester,
                onFilterChange = viewModel::setQuizFilter,
                onSaveQuestion = viewModel::saveQuestion,
                onDeleteQuestion = viewModel::deleteQuestion,
                onImportExcel = viewModel::importQuestionsFromUri,
                onDownloadTemplate = { viewModel.exportExcelTemplateAndShare(context) },
                onPrintA4 = { subj, includeKey -> viewModel.printExamA4(context, subj, includeKey) },
                onSubmitExam = viewModel::submitExam,
              )
            }

            composable(ROUTE_STUDENTS) {
              StudentsScreen(
                gradeFilter = studentGradeFilter,
                searchQuery = studentQuery,
                students = students,
                onFilterChange = viewModel::setStudentFilter,
                onSaveStudent = viewModel::saveStudent,
                onDeleteStudent = viewModel::deleteStudent,
                onExportPdf = { viewModel.exportStudentsPdf(context) },
                onExportExcel = { viewModel.exportStudentsExcel(context) },
              )
            }

            composable(ROUTE_ATTENDANCE) {
              AttendanceScheduleScreen(
                userRole = userRole,
                selectedGrade = selectedGrade,
                selectedSemester = selectedSemester,
                attendanceList = attendanceList,
                attendanceQuery = attendanceQuery,
                schedules = schedules,
                scheduleDayFilter = scheduleDayFilter,
                scheduleQuery = scheduleQuery,
                allStudents = allStudents,
                onGradeSemesterChange = viewModel::setGradeAndSemester,
                onAttendanceQueryChange = { viewModel.setAttendanceFilter("", it) },
                onSaveAttendance = viewModel::saveAttendance,
                onBatchPresent = viewModel::markBatchPresentToday,
                onDeleteAttendance = viewModel::deleteAttendance,
                onScheduleFilterChange = viewModel::setScheduleFilter,
                onSaveSchedule = viewModel::saveSchedule,
                onDeleteSchedule = viewModel::deleteSchedule,
                onOpenSubjectInLearn = { subj ->
                  viewModel.setLearnFilter(subj, "")
                  navigateTab(ROUTE_LEARN)
                },
              )
            }

            composable(ROUTE_REPORTS) {
              ReportsScreen(
                selectedGrade = selectedGrade,
                selectedSemester = selectedSemester,
                allSemesters = reportSemesterAll,
                searchQuery = reportQuery,
                results = examResults,
                students = allStudents,
                attendanceList = attendanceList,
                onGradeSemesterChange = viewModel::setGradeAndSemester,
                onReportFilterChange = viewModel::setReportFilter,
                onExportPdf = { viewModel.exportReportPdf(context) },
                onExportExcel = { viewModel.exportReportExcel(context) },
              )
            }
          }
        }
      }
    }
  }

  if (showNotificationsDialog) {
    NotificationsDialog(
      notifications = notifications,
      onMarkRead = viewModel::markNotifRead,
      onMarkAllRead = viewModel::markAllNotifRead,
      onDismiss = { showNotificationsDialog = false },
    )
  }

  if (showSyncDialog) {
    SyncAndSecurityDialog(
      isOnline = isOnline,
      pendingCount = pendingSyncCount,
      syncQueue = syncQueue,
      onSyncNow = viewModel::syncNow,
      onDismiss = { showSyncDialog = false },
    )
  }
}
