package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CastConnected
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.BadgeEntity
import com.example.data.local.ExamResultEntity
import com.example.data.local.LearningMaterialEntity
import com.example.data.local.NotificationEntity
import com.example.data.local.ScheduleEntity
import com.example.data.local.SemesterType
import com.example.data.local.StudentDecrypted
import com.example.data.local.SubjectCatalog
import com.example.data.local.UserEntity
import com.example.data.local.UserRole
import com.example.ui.components.GradeAndSemesterSelector
import com.example.ui.components.PointsBadgePill
import com.example.ui.components.ProfileAvatarImage
import com.example.ui.theme.AppBrandColors

@Composable
fun DashboardScreen(
  user: UserEntity,
  activeAvatarKey: String?,
  selectedGrade: Int,
  selectedSemester: SemesterType,
  students: List<StudentDecrypted>,
  allMaterials: List<LearningMaterialEntity>,
  badges: List<BadgeEntity>,
  results: List<ExamResultEntity>,
  schedules: List<ScheduleEntity>,
  notifications: List<NotificationEntity>,
  isBroadcasting: Boolean,
  isParentWatching: Boolean,
  onGradeSemesterChange: (Int, SemesterType) -> Unit,
  onNavigateTab: (String) -> Unit,
  onOpenNotifications: () -> Unit,
  onOpenAvatarPicker: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val activeStudent = students.firstOrNull { it.id == user.linkedStudentId } ?: students.firstOrNull()
  val points = activeStudent?.totalPoints ?: 380
  val streak = activeStudent?.currentStreak ?: 6
  val unlockedBadges = badges.count { it.isUnlocked }
  val avgScore = if (results.isEmpty()) 90 else results.map { it.score }.average().toInt()
  val completedLessons = allMaterials.count { it.isCompleted }
  val totalLessons = allMaterials.size.coerceAtLeast(1)
  val role = runCatching { UserRole.valueOf(user.role) }.getOrDefault(UserRole.ANAK)

  var quoteIdx by remember { mutableIntStateOf(0) }
  val quoteText = activeStudent?.motivationNote?.takeIf { it.isNotBlank() }
    ?: SubjectCatalog.MOTIVATION_QUOTES[quoteIdx % SubjectCatalog.MOTIVATION_QUOTES.size]

  LazyColumn(
    modifier = modifier.fillMaxSize(),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp),
  ) {
    // Cheerful Indonesian SD Theme Card + Clickable Profile Photo
    item {
      Card(
        shape = RoundedCornerShape(24.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.fillMaxWidth()) {
          Image(
            painter = painterResource(id = R.drawable.img_sd_indonesia_hero_1797030531168),
            contentDescription = "Ilustrasi Anak Sekolah Dasar Indonesia",
            contentScale = ContentScale.Crop,
            modifier = Modifier
              .fillMaxWidth()
              .height(145.dp),
          )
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
              .padding(16.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
              ProfileAvatarImage(
                avatarKey = activeAvatarKey,
                role = role,
                size = 64.dp,
                contentDescription = "Foto Profil ${user.displayName}",
                borderColor = Color.White,
                borderWidth = 2.5.dp,
                showEditBadge = true,
                modifier = Modifier
                  .clickable(onClick = onOpenAvatarPicker)
                  .testTag("dash_avatar_picker_btn"),
              )
              Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Surface(
                  color = Color.Black.copy(alpha = 0.24f),
                  shape = RoundedCornerShape(50),
                ) {
                  Text(
                    text = "Les Privat Rumah • ${role.label}",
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
                  text = if (role == UserRole.ANAK) {
                    "Ketuk foto profil untuk mengganti avatar, lalu ayo belajar bersama Kiki & Nando!"
                  } else {
                    "Dampingi ananda belajar di rumah & pantau progres secara real-time."
                  },
                  style = MaterialTheme.typography.bodyMedium,
                  color = Color.White.copy(alpha = 0.95f),
                )
              }
            }
          }
        }
      }
    }

    // Motivational & Encouraging Quote Card (High Contrast)
    item {
      Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
        modifier = Modifier
          .fillMaxWidth()
          .clip(RoundedCornerShape(20.dp))
          .clickable { quoteIdx++ }
          .testTag("dash_motivation_card"),
      ) {
        Row(
          modifier = Modifier.padding(14.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Surface(
            color = MaterialTheme.colorScheme.secondary,
            shape = CircleShape,
            modifier = Modifier.size(42.dp),
          ) {
            Box(contentAlignment = Alignment.Center) {
              Icon(
                Icons.Filled.AutoAwesome,
                contentDescription = "Kalimat Motivasi",
                tint = MaterialTheme.colorScheme.onSecondary,
              )
            }
          }
          Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
              text = "Kalimat Motivasi & Penyemangat",
              style = MaterialTheme.typography.labelLarge,
              color = MaterialTheme.colorScheme.onSecondaryContainer,
              fontWeight = FontWeight.Bold,
            )
            Text(
              text = "\"$quoteText\"",
              style = MaterialTheme.typography.bodyLarge,
              color = MaterialTheme.colorScheme.onSecondaryContainer,
              fontStyle = FontStyle.Italic,
            )
            Text(
              text = SubjectCatalog.encouragementForScore(avgScore, activeStudent?.fullName ?: user.displayName),
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.88f),
            )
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
          value = "$streak Hari",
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

    // Overall Home Learning Progress + Live Dual-Phone Monitor Shortcut
    item {
      Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              "Progres Belajar 9 Mata Pelajaran",
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
              text = "$completedLessons/$totalLessons Bab",
              style = MaterialTheme.typography.labelLarge,
              color = MaterialTheme.colorScheme.primary,
            )
          }
          LinearProgressIndicator(
            progress = { completedLessons.toFloat() / totalLessons.toFloat() },
            modifier = Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(6.dp)),
          )
          val activeMonitor = isBroadcasting || isParentWatching
          Surface(
            color = if (activeMonitor) MaterialTheme.colorScheme.tertiaryContainer else MaterialTheme.colorScheme.surfaceVariant,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(14.dp))
              .clickable { onNavigateTab("attendance") }
              .testTag("dash_live_monitor_shortcut"),
          ) {
            Row(
              modifier = Modifier.padding(10.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Icon(
                Icons.Filled.CastConnected,
                contentDescription = null,
                tint = if (activeMonitor) MaterialTheme.colorScheme.onTertiaryContainer else MaterialTheme.colorScheme.primary,
              )
              Text(
                text = when {
                  isBroadcasting -> "HP Anak sedang menyiarkan progres real-time ke HP Orang Tua"
                  isParentWatching -> "HP Orang Tua terhubung real-time ke HP Anak"
                  else -> "Ketuk untuk hubungkan Pantau Real-Time HP Anak ↔ HP Orang Tua"
                },
                style = MaterialTheme.typography.bodyMedium,
                color = if (activeMonitor) MaterialTheme.colorScheme.onTertiaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f),
              )
            }
          }
        }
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
            text = "Pilih Jenjang SD & Semester Belajar",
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

    // Quick Menu Grid (Strictly matched container/content colors)
    item {
      Text(
        text = "Tujuan Belajar di Rumah",
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.onBackground,
      )
      Spacer(modifier = Modifier.height(8.dp))
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
          QuickMenuCard(
            title = "Ringkasan & Les",
            subtitle = "9 Mapel + Susun Catatan",
            icon = Icons.AutoMirrored.Filled.MenuBook,
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            titleColor = MaterialTheme.colorScheme.onPrimaryContainer,
            subtitleColor = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f),
            tintColor = MaterialTheme.colorScheme.primary,
            testTag = "dash_menu_learn",
            onClick = { onNavigateTab("learn") },
            modifier = Modifier.weight(1f),
          )
          QuickMenuCard(
            title = "Latihan 25 Soal",
            subtitle = "Persiapan Ujian + A4",
            icon = Icons.Filled.Quiz,
            containerColor = MaterialTheme.colorScheme.secondaryContainer,
            titleColor = MaterialTheme.colorScheme.onSecondaryContainer,
            subtitleColor = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.85f),
            tintColor = MaterialTheme.colorScheme.secondary,
            testTag = "dash_menu_quiz",
            onClick = { onNavigateTab("quiz") },
            modifier = Modifier.weight(1f),
          )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
          QuickMenuCard(
            title = "Pantau Real-Time",
            subtitle = "HP Anak ↔ Orang Tua",
            icon = Icons.Filled.CastConnected,
            containerColor = MaterialTheme.colorScheme.tertiaryContainer,
            titleColor = MaterialTheme.colorScheme.onTertiaryContainer,
            subtitleColor = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.85f),
            tintColor = MaterialTheme.colorScheme.tertiary,
            testTag = "dash_menu_monitor",
            onClick = { onNavigateTab("attendance") },
            modifier = Modifier.weight(1f),
          )
          QuickMenuCard(
            title = "Raport Virtual",
            subtitle = "Nilai, Progres & PDF",
            icon = Icons.AutoMirrored.Filled.Assignment,
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
            titleColor = MaterialTheme.colorScheme.onSurface,
            subtitleColor = MaterialTheme.colorScheme.onSurfaceVariant,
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
          color = MaterialTheme.colorScheme.onBackground,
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
              containerColor = if (badge.isUnlocked) MaterialTheme.colorScheme.secondaryContainer
              else MaterialTheme.colorScheme.surfaceVariant,
            ),
            modifier = Modifier.width(168.dp),
          ) {
            val cardFg = if (badge.isUnlocked) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurface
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
                  color = cardFg,
                )
              }
              Text(
                text = badge.title,
                style = MaterialTheme.typography.titleSmall,
                color = cardFg,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              Text(
                text = badge.description,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                color = cardFg.copy(alpha = 0.85f),
              )
            }
          }
        }
      }
    }

    // Recent Notification Banner
    if (notifications.isNotEmpty()) {
      item {
        val latest = notifications.first()
        Card(
          shape = RoundedCornerShape(18.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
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
              tint = MaterialTheme.colorScheme.onPrimaryContainer,
            )
            Column(modifier = Modifier.weight(1f)) {
              Text(
                latest.title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
              )
              Text(
                latest.message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.9f),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
        }
      }
    }

    // Upcoming Home Schedule Preview
    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = "Jadwal Les Rumah Kelas $selectedGrade (${selectedSemester.shortLabel})",
          style = MaterialTheme.typography.titleLarge,
          color = MaterialTheme.colorScheme.onBackground,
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
                  Text("${dayLabel(item.dayOfWeek)} • ${item.subject}", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                  Text("${item.startTime}–${item.endTime} • ${item.tutorModeLabel}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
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
      Text(text = value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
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
  titleColor: Color,
  subtitleColor: Color,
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
        color = MaterialTheme.colorScheme.surface,
        shape = CircleShape,
        modifier = Modifier.size(40.dp),
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(imageVector = icon, contentDescription = title, tint = tintColor)
        }
      }
      Text(title, style = MaterialTheme.typography.titleMedium, color = titleColor)
      Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = subtitleColor)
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
