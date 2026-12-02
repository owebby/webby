package com.owebby.webby.audio

import android.content.Context
import android.content.Intent
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import java.util.Locale

/**
 * Pembungkus TextToSpeech bawaan Android (offline, suara en-US).
 * Kalimat yang diminta sebelum mesin TTS siap disimpan dan diputar begitu siap.
 */
class Speaker(private val context: Context) : TextToSpeech.OnInitListener {

    enum class Status { LOADING, READY, MISSING_VOICE, NO_ENGINE }

    var status by mutableStateOf(Status.LOADING)
        private set

    /** Diatur dari pengaturan orang tua. */
    var slowByDefault: Boolean = false

    private var pending: Pair<String, Boolean>? = null
    private val tts: TextToSpeech = TextToSpeech(context.applicationContext, this)

    override fun onInit(result: Int) {
        if (result != TextToSpeech.SUCCESS) {
            status = Status.NO_ENGINE
            return
        }
        val r = tts.setLanguage(Locale.US)
        status = if (r == TextToSpeech.LANG_MISSING_DATA || r == TextToSpeech.LANG_NOT_SUPPORTED) {
            // Coba English umum sebelum menyerah
            val r2 = tts.setLanguage(Locale.ENGLISH)
            if (r2 == TextToSpeech.LANG_MISSING_DATA || r2 == TextToSpeech.LANG_NOT_SUPPORTED) Status.MISSING_VOICE
            else Status.READY
        } else Status.READY
        tts.setPitch(1.1f) // sedikit lebih ceria untuk anak
        pending?.let { (text, slow) -> speak(text, slow) }
        pending = null
    }

    /** Ucapkan teks. slow = mode kura-kura 🐢. */
    fun speak(text: String, slow: Boolean = false) {
        if (status != Status.READY) {
            if (status == Status.LOADING) pending = text to slow
            return
        }
        val rate = when {
            slow -> 0.55f
            slowByDefault -> 0.75f
            else -> 0.9f
        }
        tts.setSpeechRate(rate)
        tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "webby")
    }

    /** Antrekan setelah kalimat yang sedang diputar. */
    fun speakNext(text: String) {
        if (status != Status.READY) return
        tts.speak(text, TextToSpeech.QUEUE_ADD, null, "webby-next")
    }

    fun stop() {
        if (status == Status.READY) tts.stop()
    }

    fun shutdown() {
        tts.stop()
        tts.shutdown()
    }

    /** Buka layar pemasangan data suara (kalau suara English belum ada). */
    fun installVoiceIntent(): Intent =
        Intent(TextToSpeech.Engine.ACTION_INSTALL_TTS_DATA).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

    companion object {
        fun recognizerAvailable(context: Context): Boolean {
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
            return context.packageManager.queryIntentActivities(intent, 0).isNotEmpty()
        }
    }
}
