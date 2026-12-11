package com.example.data.preferences

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.local.SemesterType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "kiki_nando_session_prefs")

data class SessionPrefs(
  val userId: Long? = null,
  val selectedGrade: Int = 4,
  val selectedSemester: SemesterType = SemesterType.GANJIL,
  val avatarKey: String? = null,
)

class SessionManager(private val context: Context) {
  private val keyUserId = longPreferencesKey("active_user_id")
  private val keyGrade = intPreferencesKey("selected_grade")
  private val keySemester = stringPreferencesKey("selected_semester")

  private fun avatarKeyForUser(userId: Long) = stringPreferencesKey("avatar_user_$userId")

  val sessionFlow: Flow<SessionPrefs> = context.dataStore.data.map { prefs ->
    val uid = prefs[keyUserId]?.takeIf { it > 0L }
    val grade = prefs[keyGrade]?.coerceIn(1, 6) ?: 4
    val semStr = prefs[keySemester] ?: SemesterType.GANJIL.name
    val sem = runCatching { SemesterType.valueOf(semStr) }.getOrDefault(SemesterType.GANJIL)
    val avatar = uid?.let { prefs[avatarKeyForUser(it)] }
    SessionPrefs(userId = uid, selectedGrade = grade, selectedSemester = sem, avatarKey = avatar)
  }

  suspend fun saveActiveUser(userId: Long, defaultGrade: Int) {
    context.dataStore.edit { prefs ->
      prefs[keyUserId] = userId
      prefs[keyGrade] = defaultGrade.coerceIn(1, 6)
    }
  }

  suspend fun saveUserAvatar(userId: Long, avatarKey: String) {
    context.dataStore.edit { prefs ->
      prefs[avatarKeyForUser(userId)] = avatarKey
    }
  }

  suspend fun clearSession() {
    context.dataStore.edit { prefs ->
      prefs.remove(keyUserId)
    }
  }

  suspend fun updateGradeAndSemester(grade: Int, semester: SemesterType) {
    context.dataStore.edit { prefs ->
      prefs[keyGrade] = grade.coerceIn(1, 6)
      prefs[keySemester] = semester.name
    }
  }
}
