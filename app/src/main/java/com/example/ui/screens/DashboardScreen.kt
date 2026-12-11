package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.FactCheck
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.BadgeEntity
import com.example.data.local.ExamResultEntity
import com.example.data.local.NotificationEntity
import com.example.data.local.ScheduleEntity
import com.example.data.local.SemesterType
import com.example.data.local.StudentDecrypted
import com.example.data.local.UserEntity
import com.example.data.local.UserRole
import com.example.ui.components.GradeAndSemesterSelector
import com.example.ui.components.PointsBadgePill
import com.example.ui.theme.AppBrandColors

@Composable
fun DashboardScreen(
  user: UserEntity,
  selectedGrade: Int,
  selectedSemester: SemesterType,
  students: List<StudentDecrypted>,
  badges: List<BadgeEntity>,
  results: List<ExamResultEntity>,
  schedules: List<ScheduleEntity>,
  notifications: List<NotificationEntity>,
  onGradeSemesterChange: (Int, SemesterType) -> Unit,
  onNavigateTab: (String) -> Unit,
  onOpenNotifications: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val activeStudent = students.firstOrNull { it.id == user.linkedStudentId } ?: students.firstOrNull()
  val points = activeStudent?.totalPoints ?: 340
  val streak = activeStudent?.currentStreak ?: 5
  val unlockedBadges = badges.count { it.isUnlocked }
  val avgScore = if (results.isEmpty()) 90 else results.map { it.score }.average().toInt()
  val role = runCatching { UserRole.valueOf(user.role) }.getOrDefault(UserRole.SISWA)

  LazyColumn(
    modifier = modifier.fillMaxSize(),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp),
  ) {
    // Cheerful Hero Greeting Card
    item {
      Card(
        shape = RoundedCornerShape(24.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .background(
              Brush.horizontalGradient(
                listOf(
                  MaterialTheme.colorScheme.primary,
                  AppBrandColors.KikiTeal,
                )
              )
            )
            .padding(18.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
          ) {
            Image(
              painter = painterResource(
                id = if (role == UserRole.GURU) R.drawable.img_avatar_kiki_1796987744916
                else R.drawable.img_avatar_nando_1796987745182
              ),
              contentDescription = "Maskot Kiki dan Nando",
              contentScale = ContentScale.Crop,
              modifier = Modifier
                .size(68.dp)
                .clip(CircleShape)
                .border(3.dp, Color.White, CircleShape),
            )
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
              Surface(
                color = Color.White.copy(alpha = 0.22f),
                shape = RoundedCornerShape(50),
              ) {
                Text(
                  text = "Peran: ${role.label} • Kurikulum Merdeka Jatim",
                  style = MaterialTheme.typography.labelMedium,
                  color = Color.White,
                  modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                )
              }
              Text(
                text = "Halo, ${user.displayName}!",
                style = MaterialTheme.typography.titleLarge,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              Text(
                text = when (role) {
                  UserRole.SISWA -> "Ayo belajar seru bersama Kiki & Nando hari ini!"
                  UserRole.GURU -> "Kelola materi, soal Excel, absensi & raport dengan mudah."
                  UserRole.ORANG_TUA -> "Pantau perkembangan belajar, nilai ujian & kehadiran ananda."
                },
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.92f),
              )
            }
          }
        }
      }
    }

    // Gamification Stats Strip
    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        StatMiniCard(
          title = "Poin Bintang",
          value = "$points",
          icon = Icons.Filled.Star,
          tint = AppBrandColors.GoldStar,
          modifier = Modifier.weight(1f),
        )
        StatMiniCard(
          title = "Streak Aktif",
          value = "${streak} Hari",
          icon = Icons.Filled.LocalFireDepartment,
          tint = AppBrandColors.NandoOrange,
          modifier = Modifier.weight(1f),
        )
        StatMiniCard(
          title = "Lencana",
          value = "$unlockedBadges/${badges.size}",
          icon = Icons.Filled.EmojiEvents,
          tint = AppBrandColors.GrapePurple,
          modifier = Modifier.weight(1f),
        )
        StatMiniCard(
          title = "Rata Nilai",
          value = "$avgScore",
          icon = Icons.Filled.BarChart,
          tint = AppBrandColors.LeafGreen,
          modifier = Modifier.weight(1f),
        )
      }
    }

    // Grade 1-6 & Semester Ganjil / Genap Selector
    item {
      Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text(
            text = "Pilih Jenjang SD & Semester",
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
          )
          GradeAndSemesterSelector(
            selectedGrade = selectedGrade,
            selectedSemester = selectedSemester,
            onSelect = onGradeSemesterChange,
          )
        }
      }
    }

    // Quick Menu Grid
    item {
      Text(
        text = "Menu Utama",
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.onBackground,
      )
      Spacer(modifier = Modifier.height(8.dp))
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
          QuickMenuCard(
            title = "Materi & Audio",
            subtitle = "Rangkuman + Suara",
            icon = Icons.AutoMirrored.Filled.MenuBook,
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            tintColor = MaterialTheme.colorScheme.primary,
            testTag = "dash_menu_learn",
            onClick = { onNavigateTab("learn") },
            modifier = Modifier.weight(1f),
          )
          QuickMenuCard(
            title = "Kuis & Ujian A4",
            subtitle = "Anti-Curang + Excel",
            icon = Icons.Filled.Quiz,
            containerColor = MaterialTheme.colorScheme.secondaryContainer,
            tintColor = MaterialTheme.colorScheme.secondary,
            testTag = "dash_menu_quiz",
            onClick = { onNavigateTab("quiz") },
            modifier = Modifier.weight(1f),
          )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
          QuickMenuCard(
            title = "Siswa & Absensi",
            subtitle = "CRUD Terenkripsi",
            icon = Icons.Filled.Groups,
            containerColor = MaterialTheme.colorScheme.tertiaryContainer,
            tintColor = MaterialTheme.colorScheme.tertiary,
            testTag = "dash_menu_students",
            onClick = { onNavigateTab("students") },
            modifier = Modifier.weight(1f),
          )
          QuickMenuCard(
            title = "Raport & Ekspor",
            subtitle = "PDF, Excel & Analitik",
            icon = Icons.AutoMirrored.Filled.Assignment,
            containerColor = Color(0xFFEDE9FE),
            tintColor = AppBrandColors.GrapePurple,
            testTag = "dash_menu_reports",
            onClick = { onNavigateTab("reports") },
            modifier = Modifier.weight(1f),
          )
        }
      }
    }

    // Gamification Badges Showcase
    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = "Lencana Motivasi Belajar",
          style = MaterialTheme.typography.titleLarge,
        )
        PointsBadgePill(points = points)
      }
      Spacer(modifier = Modifier.height(8.dp))
      LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        items(badges, key = { it.id }) { badge ->
          val icon = when (badge.iconType) {
            "STAR" -> Icons.Filled.Star
            "BOOK" -> Icons.AutoMirrored.Filled.MenuBook
            "SHIELD" -> Icons.Filled.Shield
            "TROPHY" -> Icons.Filled.EmojiEvents
            else -> Icons.Filled.Favorite
          }
          Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(
              containerColor = if (badge.isUnlocked) MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f)
              else MaterialTheme.colorScheme.surfaceVariant,
            ),
            modifier = Modifier.width(164.dp),
          ) {
            Column(
              modifier = Modifier.padding(12.dp),
              verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(
                  imageVector = if (badge.isUnlocked) icon else Icons.Filled.Lock,
                  contentDescription = badge.title,
                  tint = if (badge.isUnlocked) AppBrandColors.GoldStar else MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                  text = if (badge.isUnlocked) "Terbuka" else "${badge.pointsRequired} Poin",
                  style = MaterialTheme.typography.labelMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
              Text(
                text = badge.title,
                style = MaterialTheme.typography.titleSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              Text(
                text = badge.description,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }
      }
    }

    // Recent Exam Notification Banner
    if (notifications.isNotEmpty()) {
      item {
        val latest = notifications.first()
        Card(
          shape = RoundedCornerShape(18.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)),
          modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onOpenNotifications)
            .testTag("dash_latest_notification"),
        ) {
          Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Icon(
              imageVector = Icons.Filled.NotificationsActive,
              contentDescription = "Notifikasi terbaru",
              tint = MaterialTheme.colorScheme.primary,
            )
            Column(modifier = Modifier.weight(1f)) {
              Text(latest.title, style = MaterialTheme.typography.titleSmall)
              Text(
                latest.message,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
        }
      }
    }

    // Upcoming Schedule Preview
    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = "Jadwal Kelas $selectedGrade (${selectedSemester.shortLabel})",
          style = MaterialTheme.typography.titleLarge,
        )
        Text(
          text = "Lihat Semua",
          style = MaterialTheme.typography.labelLarge,
          color = MaterialTheme.colorScheme.primary,
          modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable { onNavigateTab("attendance") }
            .padding(6.dp),
        )
      }
      Spacer(modifier = Modifier.height(6.dp))
      val previewList = schedules.take(3)
      if (previewList.isEmpty()) {
        Text("Belum ada jadwal untuk filter ini.", style = MaterialTheme.typography.bodyMedium)
      } else {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          previewList.forEach { item ->
            Card(
              shape = RoundedCornerShape(16.dp),
              colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
              modifier = Modifier
                .fillMaxWidth()
                .clickable { onNavigateTab("attendance") },
            ) {
              Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                Icon(Icons.Filled.CalendarMonth, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Column(modifier = Modifier.weight(1f)) {
                  Text("${dayLabel(item.dayOfWeek)} • ${item.subject}", style = MaterialTheme.typography.titleSmall)
                  Text("${item.startTime}–${item.endTime} • ${item.teacherName}", style = MaterialTheme.typography.bodyMedium)
                }
                Icon(Icons.Filled.FactCheck, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary)
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun StatMiniCard(
  title: String,
  value: String,
  icon: ImageVector,
  tint: Color,
  modifier: Modifier = Modifier,
) {
  Card(
    shape = RoundedCornerShape(16.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    modifier = modifier,
  ) {
    Column(
      modifier = Modifier.padding(10.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      Icon(imageVector = icon, contentDescription = title, tint = tint, modifier = Modifier.size(22.dp))
      Text(text = value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
      Text(
        text = title,
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
private fun QuickMenuCard(
  title: String,
  subtitle: String,
  icon: ImageVector,
  containerColor: Color,
  tintColor: Color,
  testTag: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Card(
    shape = RoundedCornerShape(20.dp),
    colors = CardDefaults.cardColors(containerColor = containerColor),
    modifier = modifier
      .clip(RoundedCornerShape(20.dp))
      .clickable(onClick = onClick)
      .testTag(testTag),
  ) {
    Column(
      modifier = Modifier.padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Surface(
        color = Color.White.copy(alpha = 0.85f),
        shape = CircleShape,
        modifier = Modifier.size(40.dp),
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(imageVector = icon, contentDescription = title, tint = tintColor)
        }
      }
      Text(title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
      Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
  }
}

fun dayLabel(dayOfWeek: Int): String = when (dayOfWeek) {
  1 -> "Senin"
  2 -> "Selasa"
  3 -> "Rabu"
  4 -> "Kamis"
  5 -> "Jumat"
  6 -> "Sabtu"
  else -> "Hari $dayOfWeek"
}
