package com.codelearn.app

import android.content.Context
import android.speech.tts.TextToSpeech
import java.util.Locale

// Sab kuch bolkar padhane ke liye. Hindi voice na ho to English par chalega.
class Speaker(ctx: Context) {
    @Volatile private var ready = false
    private var pending: String? = null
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
                pending?.let { engine.speak(it, TextToSpeech.QUEUE_FLUSH, null, "codelearn") }
                pending = null
            }
        }
    }

    /** Naya content: pehle wala bolna rok kar ye bolega. */
    fun speakNow(text: String) = say(text, TextToSpeech.QUEUE_FLUSH)

    /** Lamba content: pura queue mein jaata hai, beech mein nahi katata. */
    fun speak(text: String) = say(text, TextToSpeech.QUEUE_ADD)

    private fun say(text: String, mode: Int) {
        val engine = tts ?: return
        if (text.isBlank()) return
        if (ready) engine.speak(text, mode, null, "codelearn") else pending = text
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
