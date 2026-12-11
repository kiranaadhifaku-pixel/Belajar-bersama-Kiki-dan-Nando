package com.example.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.local.NotificationEntity
import com.example.data.local.SyncQueueEntity

@Composable
fun NotificationsDialog(
  notifications: List<NotificationEntity>,
  onMarkRead: (Long) -> Unit,
  onMarkAllRead: () -> Unit,
  onDismiss: () -> Unit,
) {
  AlertDialog(
    onDismissRequest = onDismiss,
    icon = { Icon(Icons.Filled.Notifications, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
    title = { Text("Notifikasi Otomatis & Info Belajar") },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (notifications.isEmpty()) {
          Text("Belum ada notifikasi.", style = MaterialTheme.typography.bodyMedium)
        } else {
          LazyColumn(
            modifier = Modifier.heightIn(max = 340.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            items(notifications, key = { it.id }) { n ->
              val cardBg = if (n.isRead) MaterialTheme.colorScheme.surfaceVariant else MaterialTheme.colorScheme.primaryContainer
              val cardFg = if (n.isRead) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onPrimaryContainer
              Surface(
                color = cardBg,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                  .fillMaxWidth()
                  .clickable { onMarkRead(n.id) },
              ) {
                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                  Text(n.title, style = MaterialTheme.typography.titleSmall, color = cardFg)
                  Text(n.message, style = MaterialTheme.typography.bodyMedium, color = cardFg)
                }
              }
            }
          }
        }
      }
    },
    confirmButton = {
      Button(onClick = onMarkAllRead, modifier = Modifier.testTag("notif_mark_all_read")) {
        Text("Tandai Dibaca")
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) { Text("Tutup") }
    },
  )
}

@Composable
fun SyncAndSecurityDialog(
  isOnline: Boolean,
  pendingCount: Int,
  syncQueue: List<SyncQueueEntity>,
  onSyncNow: () -> Unit,
  onDismiss: () -> Unit,
) {
  AlertDialog(
    onDismissRequest = onDismiss,
    icon = {
      Icon(
        imageVector = if (isOnline) Icons.Filled.CloudDone else Icons.Filled.CloudOff,
        contentDescription = null,
        tint = if (isOnline) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.secondary,
      )
    },
    title = { Text("Sinkronisasi SQLite & Enkripsi") },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Surface(
          color = MaterialTheme.colorScheme.tertiaryContainer,
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Icon(Icons.Filled.Lock, contentDescription = null, tint = MaterialTheme.colorScheme.onTertiaryContainer)
            Text(
              "Keamanan Aktif: Data profil anak & orang tua dienkripsi AES-256-GCM via AndroidKeyStore & kata sandi di-hash PBKDF2-HMAC-SHA256.",
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onTertiaryContainer,
            )
          }
        }

        Text(
          text = if (isOnline) {
            "Status Jaringan: ONLINE ($pendingCount antrean menunggu sinkronisasi)"
          } else {
            "Status Jaringan: OFFLINE — Semua data tetap disimpan aman di SQLite lokal dan otomatis siap disinkronkan saat online."
          },
          style = MaterialTheme.typography.bodyMedium,
        )

        if (syncQueue.isNotEmpty()) {
          LazyColumn(
            modifier = Modifier.heightIn(max = 200.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            items(syncQueue.take(15), key = { it.id }) { q ->
              Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = RoundedCornerShape(10.dp)) {
                Row(
                  modifier = Modifier.fillMaxWidth().padding(8.dp),
                  horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                  Text("${q.action} ${q.entityType}: ${q.summary}", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                  Text(
                    text = q.status,
                    style = MaterialTheme.typography.labelMedium,
                    color = if (q.status == "SYNCED") MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.secondary,
                  )
                }
              }
            }
          }
        }
      }
    },
    confirmButton = {
      Button(onClick = onSyncNow, modifier = Modifier.testTag("sync_now_dialog_btn")) {
        Icon(Icons.Filled.Sync, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.size(4.dp))
        Text("Sinkronkan Sekarang")
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) { Text("Tutup") }
    },
  )
}
