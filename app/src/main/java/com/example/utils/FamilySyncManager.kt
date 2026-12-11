package com.example.utils

import android.content.Context
import android.net.ConnectivityManager
import android.net.LinkProperties
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.Inet4Address
import java.net.ServerSocket
import java.net.URL

data class FamilyLiveSnapshot(
  val childName: String = "",
  val gradeLevel: Int = 4,
  val totalPoints: Int = 0,
  val currentStreak: Int = 1,
  val completedMaterialsCount: Int = 0,
  val totalMaterialsCount: Int = 0,
  val averageScore: Int = 0,
  val latestMotivationNote: String = "",
  val recentResults: List<RemoteResultSummary> = emptyList(),
  val recentStudyLogs: List<RemoteStudySummary> = emptyList(),
  val updatedAt: Long = System.currentTimeMillis(),
)

data class RemoteResultSummary(
  val subject: String,
  val score: Int,
  val correctCount: Int,
  val totalQuestions: Int,
  val modeLabel: String,
  val tabSwitchCount: Int,
)

data class RemoteStudySummary(
  val dateIso: String,
  val subject: String,
  val durationMinutes: Int,
  val status: String,
)

/**
 * Enables real-time monitoring between HP Anak and HP Orang Tua separately
 * over local Wi-Fi / Hotspot using a PIN-protected lightweight HTTP endpoint,
 * plus JSON snapshot serialization for sharing across networks.
 */
class FamilySyncManager(private val context: Context) {
  companion object {
    const val SYNC_PORT = 8765
  }

  private val scope = CoroutineScope(Dispatchers.IO)
  private var serverSocket: ServerSocket? = null
  private var serverJob: Job? = null
  private var pollJob: Job? = null

  private val _isBroadcasting = MutableStateFlow(false)
  val isBroadcasting: StateFlow<Boolean> = _isBroadcasting.asStateFlow()

  private val _isParentWatching = MutableStateFlow(false)
  val isParentWatching: StateFlow<Boolean> = _isParentWatching.asStateFlow()

  private val _localIpAddress = MutableStateFlow(resolveLocalIp())
  val localIpAddress: StateFlow<String> = _localIpAddress.asStateFlow()

  private val _familyCode = MutableStateFlow("482910")
  val familyCode: StateFlow<String> = _familyCode.asStateFlow()

  private val _liveSnapshot = MutableStateFlow<FamilyLiveSnapshot?>(null)
  val liveSnapshot: StateFlow<FamilyLiveSnapshot?> = _liveSnapshot.asStateFlow()

  private val _lastSyncStatus = MutableStateFlow("Siap dipantau")
  val lastSyncStatus: StateFlow<String> = _lastSyncStatus.asStateFlow()

  @Volatile
  private var snapshotProvider: (() -> FamilyLiveSnapshot)? = null

  @Volatile
  private var onMotivationFromParent: ((String) -> Unit)? = null

  fun configureCallbacks(
    provider: () -> FamilyLiveSnapshot,
    onMotivation: (String) -> Unit,
  ) {
    snapshotProvider = provider
    onMotivationFromParent = onMotivation
  }

  fun setFamilyCode(code: String) {
    val clean = code.filter { it.isDigit() }.take(6)
    if (clean.length >= 4) _familyCode.value = clean
  }

  fun refreshLocalIp() {
    _localIpAddress.value = resolveLocalIp()
  }

  fun startChildBroadcast(code: String) {
    setFamilyCode(code)
    refreshLocalIp()
    if (_isBroadcasting.value) return
    serverJob = scope.launch {
      try {
        val server = ServerSocket(SYNC_PORT)
        serverSocket = server
        _isBroadcasting.value = true
        _lastSyncStatus.value = "Siaran Real-Time Aktif di ${_localIpAddress.value}:$SYNC_PORT"
        while (isActive && !server.isClosed) {
          val client = server.accept()
          launch {
            runCatching {
              client.soTimeout = 4000
              val reader = BufferedReader(InputStreamReader(client.getInputStream()))
              val requestLine = reader.readLine() ?: return@runCatching
              val headers = mutableMapOf<String, String>()
              var contentLen = 0
              while (true) {
                val line = reader.readLine() ?: break
                if (line.isBlank()) break
                val colon = line.indexOf(':')
                if (colon > 0) {
                  val k = line.substring(0, colon).trim().lowercase()
                  val v = line.substring(colon + 1).trim()
                  headers[k] = v
                  if (k == "content-length") contentLen = v.toIntOrNull() ?: 0
                }
              }

              val providedCode = headers["x-family-code"] ?: ""
              val out = OutputStreamWriter(client.getOutputStream(), Charsets.UTF_8)

              if (providedCode != _familyCode.value) {
                val body = """{"error":"Kode keluarga salah"}"""
                out.write("HTTP/1.1 403 Forbidden\r\nContent-Type: application/json\r\nContent-Length: ${body.toByteArray().size}\r\n\r\n$body")
                out.flush()
              } else if (requestLine.startsWith("POST /motivation")) {
                val buf = CharArray(contentLen.coerceIn(0, 4096))
                if (contentLen > 0) reader.read(buf, 0, buf.size)
                val reqJson = JSONObject(String(buf))
                val note = reqJson.optString("note", "").trim()
                if (note.isNotEmpty()) {
                  onMotivationFromParent?.invoke(note)
                }
                val body = """{"ok":true}"""
                out.write("HTTP/1.1 200 OK\r\nContent-Type: application/json\r\nContent-Length: ${body.toByteArray().size}\r\n\r\n$body")
                out.flush()
              } else {
                val snap = snapshotProvider?.invoke() ?: FamilyLiveSnapshot()
                val json = snapshotToJson(snap).toString()
                val bytes = json.toByteArray(Charsets.UTF_8)
                out.write("HTTP/1.1 200 OK\r\nContent-Type: application/json; charset=utf-8\r\nContent-Length: ${bytes.size}\r\n\r\n$json")
                out.flush()
              }
            }
            runCatching { client.close() }
          }
        }
      } catch (e: Exception) {
        _lastSyncStatus.value = "Siaran berhenti: ${e.message}"
      } finally {
        _isBroadcasting.value = false
      }
    }
  }

  fun stopChildBroadcast() {
    runCatching { serverSocket?.close() }
    serverSocket = null
    serverJob?.cancel()
    _isBroadcasting.value = false
    _lastSyncStatus.value = "Siaran dihentikan"
  }

  fun startParentLiveMonitor(targetIp: String, code: String) {
    val cleanIp = targetIp.trim()
    if (cleanIp.isBlank()) return
    setFamilyCode(code)
    stopParentLiveMonitor()
    _isParentWatching.value = true
    pollJob = scope.launch {
      while (isActive) {
        val result = fetchSnapshotOnce(cleanIp, _familyCode.value)
        result.onSuccess { snap ->
          _liveSnapshot.value = snap
          _lastSyncStatus.value = "Terhubung Real-Time ke HP Anak ($cleanIp)"
        }.onFailure { err ->
          _lastSyncStatus.value = "Menunggu HP Anak ($cleanIp): ${err.message}"
        }
        delay(4000)
      }
    }
  }

  fun stopParentLiveMonitor() {
    pollJob?.cancel()
    pollJob = null
    _isParentWatching.value = false
  }

  suspend fun sendMotivationToChild(targetIp: String, code: String, note: String): Result<Unit> {
    return runCatching {
      val cleanIp = targetIp.trim()
      val url = URL("http://$cleanIp:$SYNC_PORT/motivation")
      val conn = (url.openConnection() as HttpURLConnection).apply {
        requestMethod = "POST"
        connectTimeout = 3000
        readTimeout = 3000
        doOutput = true
        setRequestProperty("Content-Type", "application/json")
        setRequestProperty("X-Family-Code", code.trim())
      }
      val payload = JSONObject().put("note", note).toString()
      conn.outputStream.use { it.write(payload.toByteArray(Charsets.UTF_8)) }
      val codeResp = conn.responseCode
      conn.disconnect()
      if (codeResp !in 200..299) {
        throw IllegalStateException("Gagal mengirim pesan (HTTP $codeResp)")
      }
    }
  }

  fun fetchSnapshotOnce(targetIp: String, code: String): Result<FamilyLiveSnapshot> {
    return runCatching {
      val url = URL("http://${targetIp.trim()}:$SYNC_PORT/snapshot")
      val conn = (url.openConnection() as HttpURLConnection).apply {
        requestMethod = "GET"
        connectTimeout = 3000
        readTimeout = 3000
        setRequestProperty("X-Family-Code", code.trim())
      }
      val codeResp = conn.responseCode
      if (codeResp !in 200..299) {
        conn.disconnect()
        throw IllegalStateException(if (codeResp == 403) "Kode Keluarga tidak cocok" else "HTTP $codeResp")
      }
      val text = conn.inputStream.bufferedReader().use { it.readText() }
      conn.disconnect()
      jsonToSnapshot(JSONObject(text))
    }
  }

  fun snapshotToJsonString(snap: FamilyLiveSnapshot): String = snapshotToJson(snap).toString(2)

  fun parseSnapshotJsonString(raw: String): Result<FamilyLiveSnapshot> =
    runCatching { jsonToSnapshot(JSONObject(raw)) }

  private fun snapshotToJson(snap: FamilyLiveSnapshot): JSONObject {
    val resArr = JSONArray()
    snap.recentResults.forEach { r ->
      resArr.put(
        JSONObject()
          .put("subject", r.subject)
          .put("score", r.score)
          .put("correctCount", r.correctCount)
          .put("totalQuestions", r.totalQuestions)
          .put("modeLabel", r.modeLabel)
          .put("tabSwitchCount", r.tabSwitchCount)
      )
    }
    val logArr = JSONArray()
    snap.recentStudyLogs.forEach { l ->
      logArr.put(
        JSONObject()
          .put("dateIso", l.dateIso)
          .put("subject", l.subject)
          .put("durationMinutes", l.durationMinutes)
          .put("status", l.status)
      )
    }
    return JSONObject()
      .put("childName", snap.childName)
      .put("gradeLevel", snap.gradeLevel)
      .put("totalPoints", snap.totalPoints)
      .put("currentStreak", snap.currentStreak)
      .put("completedMaterialsCount", snap.completedMaterialsCount)
      .put("totalMaterialsCount", snap.totalMaterialsCount)
      .put("averageScore", snap.averageScore)
      .put("latestMotivationNote", snap.latestMotivationNote)
      .put("recentResults", resArr)
      .put("recentStudyLogs", logArr)
      .put("updatedAt", snap.updatedAt)
  }

  private fun jsonToSnapshot(obj: JSONObject): FamilyLiveSnapshot {
    val resArr = obj.optJSONArray("recentResults") ?: JSONArray()
    val resList = (0 until resArr.length()).map { i ->
      val o = resArr.getJSONObject(i)
      RemoteResultSummary(
        subject = o.optString("subject"),
        score = o.optInt("score"),
        correctCount = o.optInt("correctCount"),
        totalQuestions = o.optInt("totalQuestions"),
        modeLabel = o.optString("modeLabel"),
        tabSwitchCount = o.optInt("tabSwitchCount"),
      )
    }
    val logArr = obj.optJSONArray("recentStudyLogs") ?: JSONArray()
    val logList = (0 until logArr.length()).map { i ->
      val o = logArr.getJSONObject(i)
      RemoteStudySummary(
        dateIso = o.optString("dateIso"),
        subject = o.optString("subject"),
        durationMinutes = o.optInt("durationMinutes"),
        status = o.optString("status"),
      )
    }
    return FamilyLiveSnapshot(
      childName = obj.optString("childName"),
      gradeLevel = obj.optInt("gradeLevel", 4),
      totalPoints = obj.optInt("totalPoints"),
      currentStreak = obj.optInt("currentStreak", 1),
      completedMaterialsCount = obj.optInt("completedMaterialsCount"),
      totalMaterialsCount = obj.optInt("totalMaterialsCount"),
      averageScore = obj.optInt("averageScore"),
      latestMotivationNote = obj.optString("latestMotivationNote"),
      recentResults = resList,
      recentStudyLogs = logList,
      updatedAt = obj.optLong("updatedAt", System.currentTimeMillis()),
    )
  }

  private fun resolveLocalIp(): String {
    return runCatching {
      val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
      val active = cm.activeNetwork
      val linkProps: LinkProperties? = cm.getLinkProperties(active)
      val ipv4 = linkProps?.linkAddresses?.firstOrNull { it.address is Inet4Address && !it.address.isLoopbackAddress }
      ipv4?.address?.hostAddress ?: "192.168.1.x"
    }.getOrDefault("192.168.1.x")
  }

  fun dispose() {
    stopChildBroadcast()
    stopParentLiveMonitor()
  }
}
