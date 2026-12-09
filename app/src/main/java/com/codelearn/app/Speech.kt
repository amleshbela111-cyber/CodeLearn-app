package com.codelearn.app

import android.content.Context
import android.speech.tts.TextToSpeech
import java.util.Locale

// Sab kuch bolkar padhane ke liye. Hindi voice na ho to English par chalega.
class Speaker(ctx: Context) {
    private var ready = false
    private var tts: TextToSpeech? = null

    init {
        tts = TextToSpeech(ctx.applicationContext) { status ->
            val engine = tts
            if (status == TextToSpeech.SUCCESS && engine != null) {
                val r = engine.setLanguage(Locale("hi", "IN"))
                if (r == TextToSpeech.LANG_MISSING_DATA || r == TextToSpeech.LANG_NOT_SUPPORTED) {
                    engine.setLanguage(Locale.US)
                }
                engine.setSpeechRate(0.95f)
                ready = true
            }
        }
    }

    fun speak(text: String) {
        val engine = tts ?: return
        if (ready && text.isNotBlank()) engine.speak(text, TextToSpeech.QUEUE_FLUSH, null, "codelearn")
    }

    fun shutdown() {
        try {
            tts?.stop()
            tts?.shutdown()
        } catch (_: Exception) {
        }
        tts = null
    }
}
