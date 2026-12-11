package com.example.ui.components

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.UserRole
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

enum class AvatarPreset(
  val key: String,
  val label: String,
  @param:DrawableRes val resId: Int,
) {
  SISWA_PUTRA("preset:siswa_putra", "Siswa SD Putra", R.drawable.img_avatar_siswa_putra_1797030532390),
  SISWA_PUTRI("preset:siswa_putri", "Siswa SD Putri", R.drawable.img_avatar_siswa_putri_1797030530371),
  ORANG_TUA("preset:ortu", "Orang Tua", R.drawable.img_avatar_ortu_1797030531692),
  KIKI("preset:kiki", "Maskot Kiki", R.drawable.img_avatar_kiki_1796987744916),
  NANDO("preset:nando", "Maskot Nando", R.drawable.img_avatar_nando_1796987745182);

  companion object {
    fun defaultForRole(role: UserRole): AvatarPreset =
      if (role == UserRole.ORANG_TUA) ORANG_TUA else SISWA_PUTRA

    fun findByKey(key: String?): AvatarPreset? =
      entries.firstOrNull { it.key == key }
  }
}

fun savePickedAvatarToInternalStorage(context: Context, uri: Uri, userId: Long): String? {
  return runCatching {
    val dir = File(context.filesDir, "avatars").apply { mkdirs() }
    val outFile = File(dir, "avatar_user_${userId}_${System.currentTimeMillis()}.jpg")
    context.contentResolver.openInputStream(uri)?.use { stream ->
      val decoded = BitmapFactory.decodeStream(stream) ?: return null
      val maxDim = 512
      val scale = maxDim.toFloat() / maxOf(decoded.width, decoded.height).coerceAtLeast(1)
      val finalBmp = if (scale < 1f) {
        Bitmap.createScaledBitmap(
          decoded,
          (decoded.width * scale).toInt().coerceAtLeast(1),
          (decoded.height * scale).toInt().coerceAtLeast(1),
          true,
        ).also { if (it !== decoded) decoded.recycle() }
      } else {
        decoded
      }
      FileOutputStream(outFile).use { fos ->
        finalBmp.compress(Bitmap.CompressFormat.JPEG, 90, fos)
      }
      finalBmp.recycle()
    }
    "file:${outFile.absolutePath}"
  }.getOrNull()
}

@Composable
fun ProfileAvatarImage(
  avatarKey: String?,
  role: UserRole,
  size: Dp,
  contentDescription: String,
  modifier: Modifier = Modifier,
  borderColor: Color = MaterialTheme.colorScheme.primary,
  borderWidth: Dp = 2.dp,
  showEditBadge: Boolean = false,
) {
  val customFilePath = avatarKey?.takeIf { it.startsWith("file:") }?.removePrefix("file:")
  val customBitmap by produceState<ImageBitmap?>(initialValue = null, customFilePath) {
    value = if (customFilePath != null) {
      withContext(Dispatchers.IO) {
        runCatching {
          val file = File(customFilePath)
          if (file.exists()) BitmapFactory.decodeFile(file.absolutePath)?.asImageBitmap() else null
        }.getOrNull()
      }
    } else {
      null
    }
  }

  val fallbackPreset = AvatarPreset.findByKey(avatarKey) ?: AvatarPreset.defaultForRole(role)

  Box(modifier = modifier.size(size)) {
    val imgMod = Modifier
      .fillMaxSize()
      .clip(CircleShape)
      .border(borderWidth, borderColor, CircleShape)
      .background(MaterialTheme.colorScheme.surface)

    val bmp = customBitmap
    if (bmp != null) {
      Image(
        bitmap = bmp,
        contentDescription = contentDescription,
        contentScale = ContentScale.Crop,
        modifier = imgMod,
      )
    } else {
      Image(
        painter = painterResource(id = fallbackPreset.resId),
        contentDescription = contentDescription,
        contentScale = ContentScale.Crop,
        modifier = imgMod,
      )
    }

    if (showEditBadge) {
      Surface(
        color = MaterialTheme.colorScheme.secondary,
        shape = CircleShape,
        modifier = Modifier
          .size((size * 0.34f).coerceAtLeast(20.dp))
          .align(Alignment.BottomEnd)
          .border(1.5.dp, Color.White, CircleShape),
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(
            imageVector = Icons.Filled.CameraAlt,
            contentDescription = "Ubah Foto Profil",
            tint = MaterialTheme.colorScheme.onSecondary,
            modifier = Modifier.size((size * 0.19f).coerceAtLeast(12.dp)),
          )
        }
      }
    }
  }
}

@Composable
fun ProfileAvatarPickerDialog(
  currentAvatarKey: String?,
  role: UserRole,
  onSelectPreset: (String) -> Unit,
  onPickGalleryImage: (Uri) -> Unit,
  onDismiss: () -> Unit,
) {
  val photoPickerLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.PickVisualMedia(),
  ) { uri ->
    if (uri != null) {
      onPickGalleryImage(uri)
    }
  }

  val effectiveKey = currentAvatarKey ?: AvatarPreset.defaultForRole(role).key

  AlertDialog(
    onDismissRequest = onDismiss,
    title = {
      Text("Pilih Foto Profil", style = MaterialTheme.typography.titleLarge)
    },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
          "Pilih karakter kartun anak SD Indonesia, orang tua, atau ambil foto dari galeri HP.",
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Column(
          verticalArrangement = Arrangement.spacedBy(10.dp),
          modifier = Modifier.fillMaxWidth(),
        ) {
          AvatarPreset.entries.chunked(3).forEach { rowPresets ->
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              rowPresets.forEach { preset ->
                val selected = effectiveKey == preset.key
                Column(
                  horizontalAlignment = Alignment.CenterHorizontally,
                  verticalArrangement = Arrangement.spacedBy(4.dp),
                  modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(14.dp))
                    .background(
                      if (selected) MaterialTheme.colorScheme.primaryContainer
                      else MaterialTheme.colorScheme.surfaceVariant
                    )
                    .border(
                      width = if (selected) 2.dp else 1.dp,
                      color = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent,
                      shape = RoundedCornerShape(14.dp),
                    )
                    .clickable {
                      onSelectPreset(preset.key)
                      onDismiss()
                    }
                    .padding(8.dp)
                    .testTag("avatar_preset_${preset.name.lowercase()}"),
                ) {
                  Box(modifier = Modifier.size(56.dp)) {
                    Image(
                      painter = painterResource(id = preset.resId),
                      contentDescription = preset.label,
                      contentScale = ContentScale.Crop,
                      modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape),
                    )
                    if (selected) {
                      Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = "Dipilih",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                          .size(20.dp)
                          .align(Alignment.BottomEnd)
                          .background(Color.White, CircleShape),
                      )
                    }
                  }
                  Text(
                    text = preset.label,
                    style = MaterialTheme.typography.labelMedium,
                    color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                  )
                }
              }
              repeat(3 - rowPresets.size) {
                Spacer(modifier = Modifier.weight(1f))
              }
            }
          }
        }

        OutlinedButton(
          onClick = {
            photoPickerLauncher.launch(
              PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
            )
          },
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("pick_gallery_avatar_btn"),
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
          ) {
            Icon(Icons.Filled.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.size(6.dp))
            Text("Pilih Foto dari Galeri HP")
          }
        }
      }
    },
    confirmButton = {
      TextButton(onClick = onDismiss) { Text("Selesai") }
    },
  )
}
