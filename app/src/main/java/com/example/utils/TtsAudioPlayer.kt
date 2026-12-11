package com.example.utils

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale
import java.util.UUID

class TtsAudioPlayer(context: Context) {
  private var tts: TextToSpeech? = null
  private val _isReady = MutableStateFlow(false)
  val isReady: StateFlow<Boolean> = _isReady.asStateFlow()

  private val _isSpeaking = MutableStateFlow(false)
  val isSpeaking: StateFlow<Boolean> = _isSpeaking.asStateFlow()

  private val _activeMaterialId = MutableStateFlow<Long?>(null)
  val activeMaterialId: StateFlow<Long?> = _activeMaterialId.asStateFlow()

  private val _speechRate = MutableStateFlow(0.95f)
  val speechRate: StateFlow<Float> = _speechRate.asStateFlow()

  private val _statusMessage = MutableStateFlow<String?>(null)
  val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

  init {
    tts = TextToSpeech(context.applicationContext) { status ->
      if (status == TextToSpeech.SUCCESS) {
        val idLocale = Locale.Builder().setLanguage("id").setRegion("ID").build()
        val res = tts?.setLanguage(idLocale)
        if (res == TextToSpeech.LANG_MISSING_DATA || res == TextToSpeech.LANG_NOT_SUPPORTED) {
          tts?.language = Locale.getDefault()
        }
        tts?.setSpeechRate(_speechRate.value)
        tts?.setPitch(1.06f)
        tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
          override fun onStart(utteranceId: String?) {
            _isSpeaking.value = true
          }

          override fun onDone(utteranceId: String?) {
            _isSpeaking.value = false
            _activeMaterialId.value = null
          }

          @Deprecated("Deprecated in Java")
          override fun onError(utteranceId: String?) {
            _isSpeaking.value = false
            _activeMaterialId.value = null
          }
        })
        _isReady.value = true
      } else {
        _statusMessage.value = "Suara perangkat belum tersedia, teks rangkuman tetap dapat dibaca."
      }
    }
  }

  fun setSpeechRate(rate: Float) {
    _speechRate.value = rate
    tts?.setSpeechRate(rate)
  }

  fun speak(materialId: Long, text: String) {
    if (!_isReady.value) {
      _statusMessage.value = "Mesin audio sedang disiapkan..."
      return
    }
    _activeMaterialId.value = materialId
    _isSpeaking.value = true
    tts?.setSpeechRate(_speechRate.value)
    tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, UUID.randomUUID().toString())
  }

  fun stop() {
    tts?.stop()
    _isSpeaking.value = false
    _activeMaterialId.value = null
  }

  fun shutdown() {
    tts?.stop()
    tts?.shutdown()
    tts = null
  }
}
