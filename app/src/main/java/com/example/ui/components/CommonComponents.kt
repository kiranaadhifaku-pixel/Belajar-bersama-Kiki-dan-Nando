package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.DirectionsRun
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.SemesterType
import com.example.ui.theme.AppBrandColors

@Composable
fun GradeAndSemesterSelector(
  selectedGrade: Int,
  selectedSemester: SemesterType,
  onSelect: (Int, SemesterType) -> Unit,
  modifier: Modifier = Modifier,
  isGradeLocked: Boolean = true,
) {
  Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(16.dp))
        .background(MaterialTheme.colorScheme.surfaceVariant)
        .padding(4.dp),
      horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      SemesterType.entries.forEach { sem ->
        val active = sem == selectedSemester
        val bg by animateColorAsState(
          targetValue = if (active) MaterialTheme.colorScheme.primary else Color.Transparent,
          animationSpec = tween(200),
          label = "sem_bg",
        )
        val fg by animateColorAsState(
          targetValue = if (active) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
          animationSpec = tween(200),
          label = "sem_fg",
        )
        Box(
          modifier = Modifier
            .weight(1f)
            .clip(RoundedCornerShape(12.dp))
            .background(bg)
            .clickable { onSelect(selectedGrade, sem) }
            .padding(vertical = 10.dp)
            .testTag("semester_tab_${sem.name.lowercase()}"),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = sem.label,
            style = MaterialTheme.typography.labelLarge,
            color = fg,
            fontWeight = FontWeight.Bold,
          )
        }
      }
    }

    if (isGradeLocked) {
      Surface(
        color = MaterialTheme.colorScheme.secondaryContainer,
        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("locked_grade_pill_$selectedGrade"),
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Icon(
            imageVector = Icons.Filled.Lock,
            contentDescription = "Kelas Terkunci",
            tint = MaterialTheme.colorScheme.onSecondaryContainer,
            modifier = Modifier.size(16.dp),
          )
          Text(
            text = "Kelas $selectedGrade SD • Terkunci sesuai profil terdaftar",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSecondaryContainer,
            fontWeight = FontWeight.Bold,
          )
        }
      }
    } else {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        (1..6).forEach { grade ->
          val selected = grade == selectedGrade
          FilterChip(
            selected = selected,
            onClick = { onSelect(grade, selectedSemester) },
            label = { Text("Kelas $grade", style = MaterialTheme.typography.labelLarge) },
            colors = FilterChipDefaults.filterChipColors(
              selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
              selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer,
            ),
            modifier = Modifier.testTag("grade_chip_$grade"),
          )
        }
      }
    }
  }
}

@Composable
fun AnimatedEntranceItem(
  index: Int = 0,
  modifier: Modifier = Modifier,
  content: @Composable () -> Unit,
) {
  var visible by remember { mutableStateOf(false) }
  LaunchedEffect(Unit) { visible = true }
  val delayMs = (index.coerceIn(0, 6) * 35)
  AnimatedVisibility(
    visible = visible,
    enter = fadeIn(tween(durationMillis = 220, delayMillis = delayMs)) +
      slideInVertically(
        animationSpec = tween(durationMillis = 240, delayMillis = delayMs, easing = FastOutSlowInEasing),
        initialOffsetY = { it / 8 },
      ),
    modifier = modifier,
  ) {
    content()
  }
}

fun Modifier.bouncyPress(interactionSource: MutableInteractionSource): Modifier = composed {
  val isPressed by interactionSource.collectIsPressedAsState()
  val scale by animateFloatAsState(
    targetValue = if (isPressed) 0.97f else 1f,
    animationSpec = spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = Spring.DampingRatioMediumBouncy),
    label = "bouncy_scale",
  )
  this.graphicsLayer {
    scaleX = scale
    scaleY = scale
  }
}

@Composable
fun AnimatedCounterText(
  targetValue: Int,
  suffix: String = "",
  style: TextStyle = MaterialTheme.typography.titleMedium,
  color: Color = MaterialTheme.colorScheme.onSurface,
  fontWeight: FontWeight = FontWeight.Bold,
) {
  val animatedValue by animateIntAsState(
    targetValue = targetValue,
    animationSpec = tween(durationMillis = 360, easing = FastOutSlowInEasing),
    label = "counter_anim",
  )
  Text(
    text = "$animatedValue$suffix",
    style = style,
    color = color,
    fontWeight = fontWeight,
  )
}

@Composable
fun SyncAndSecurityChip(
  isOnline: Boolean,
  pendingCount: Int,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val bg = if (isOnline) MaterialTheme.colorScheme.tertiaryContainer else MaterialTheme.colorScheme.secondaryContainer
  val fg = if (isOnline) MaterialTheme.colorScheme.onTertiaryContainer else MaterialTheme.colorScheme.onSecondaryContainer
  Surface(
    color = bg,
    shape = RoundedCornerShape(50),
    modifier = modifier
      .clip(RoundedCornerShape(50))
      .clickable(onClick = onClick)
      .testTag("sync_status_chip"),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Icon(
        imageVector = if (isOnline) Icons.Filled.CloudDone else Icons.Filled.CloudOff,
        contentDescription = if (isOnline) "Online" else "Offline",
        tint = fg,
        modifier = Modifier.size(16.dp),
      )
      Text(
        text = if (isOnline) {
          if (pendingCount > 0) "Online • $pendingCount antrean" else "Online • Tersinkron"
        } else {
          "Offline • SQLite Aman"
        },
        style = MaterialTheme.typography.labelMedium,
        color = fg,
      )
      Icon(
        imageVector = Icons.Filled.Lock,
        contentDescription = "Terenkripsi AES-256",
        tint = fg,
        modifier = Modifier.size(14.dp),
      )
    }
  }
}

@Composable
fun SearchInputBar(
  query: String,
  onQueryChange: (String) -> Unit,
  placeholder: String,
  testTag: String,
  modifier: Modifier = Modifier,
) {
  OutlinedTextField(
    value = query,
    onValueChange = onQueryChange,
    placeholder = { Text(placeholder, style = MaterialTheme.typography.bodyMedium) },
    leadingIcon = {
      Icon(
        imageVector = Icons.Filled.Search,
        contentDescription = "Cari",
        tint = MaterialTheme.colorScheme.primary,
      )
    },
    singleLine = true,
    shape = RoundedCornerShape(16.dp),
    colors = OutlinedTextFieldDefaults.colors(
      focusedContainerColor = MaterialTheme.colorScheme.surface,
      unfocusedContainerColor = MaterialTheme.colorScheme.surface,
    ),
    modifier = modifier
      .fillMaxWidth()
      .testTag(testTag),
  )
}

@Composable
fun AnimatedAudioBars(isPlaying: Boolean, modifier: Modifier = Modifier) {
  val transition = rememberInfiniteTransition(label = "audio_bars")
  val b1 by transition.animateFloat(
    initialValue = 0.35f,
    targetValue = 1.0f,
    animationSpec = infiniteRepeatable(tween(380, easing = FastOutSlowInEasing), RepeatMode.Reverse),
    label = "bar1",
  )
  val b2 by transition.animateFloat(
    initialValue = 0.9f,
    targetValue = 0.3f,
    animationSpec = infiniteRepeatable(tween(460, easing = FastOutSlowInEasing), RepeatMode.Reverse),
    label = "bar2",
  )
  val b3 by transition.animateFloat(
    initialValue = 0.45f,
    targetValue = 0.95f,
    animationSpec = infiniteRepeatable(tween(320, easing = FastOutSlowInEasing), RepeatMode.Reverse),
    label = "bar3",
  )

  Row(
    modifier = modifier.height(22.dp),
    verticalAlignment = Alignment.Bottom,
    horizontalArrangement = Arrangement.spacedBy(3.dp),
  ) {
    val heights = if (isPlaying) listOf(b1, b2, b3, b2) else listOf(0.3f, 0.3f, 0.3f, 0.3f)
    heights.forEach { frac ->
      Box(
        modifier = Modifier
          .width(4.dp)
          .height((20.dp * frac).coerceAtLeast(5.dp))
          .clip(CircleShape)
          .background(MaterialTheme.colorScheme.primary)
      )
    }
  }
}

fun subjectVisual(subject: String): Pair<ImageVector, Color> {
  return when {
    subject.contains("Matematika", ignoreCase = true) -> Icons.Filled.Calculate to AppBrandColors.KikiTeal
    subject.contains("IPAS", ignoreCase = true) -> Icons.Filled.Science to AppBrandColors.LeafGreen
    subject.contains("Pancasila", ignoreCase = true) -> Icons.Filled.Flag to AppBrandColors.NandoOrange
    subject.contains("Inggris", ignoreCase = true) -> Icons.Filled.Translate to Color(0xFF0284C7)
    subject.contains("Jawa", ignoreCase = true) -> Icons.Filled.Language to AppBrandColors.GrapePurple
    subject.contains("Seni", ignoreCase = true) -> Icons.Filled.Brush to AppBrandColors.RosePink
    subject.contains("PJOK", ignoreCase = true) -> Icons.AutoMirrored.Filled.DirectionsRun to Color(0xFFEA580C)
    subject.contains("Agama", ignoreCase = true) -> Icons.Filled.Mosque to Color(0xFF0D9488)
    else -> Icons.AutoMirrored.Filled.MenuBook to AppBrandColors.GoldStar
  }
}

@Composable
fun PointsBadgePill(points: Int, modifier: Modifier = Modifier) {
  Surface(
    color = MaterialTheme.colorScheme.secondaryContainer,
    shape = RoundedCornerShape(50),
    modifier = modifier,
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      Icon(
        imageVector = Icons.Filled.Star,
        contentDescription = "Poin Bintang",
        tint = AppBrandColors.GoldStar,
        modifier = Modifier.size(16.dp),
      )
      Text(
        text = "$points Poin",
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSecondaryContainer,
      )
    }
  }
}
