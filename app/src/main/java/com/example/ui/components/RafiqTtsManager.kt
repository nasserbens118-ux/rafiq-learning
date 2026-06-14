package com.example.ui.components

import android.content.Context
import android.speech.tts.TextToSpeech
import android.util.Log
import java.util.Locale

object RafiqTtsManager {
    private var tts: TextToSpeech? = null
    private var isInitialized = false

    fun init(context: Context) {
        if (tts == null) {
            tts = TextToSpeech(context.applicationContext) { status ->
                if (status == TextToSpeech.SUCCESS) {
                    val result = tts?.setLanguage(Locale("ar"))
                    if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                        Log.e("RafiqTtsManager", "Arabic language is not supported or missing data on this device.")
                    } else {
                        isInitialized = true
                        Log.d("RafiqTtsManager", "Arabic TextToSpeech successfully initialized!")
                    }
                } else {
                    Log.e("RafiqTtsManager", "Initialization of TextToSpeech failed.")
                }
            }
        }
    }

    fun speak(text: String, lang: String = "ar") {
        if (tts != null) {
            val locale = when (lang) {
                "ar" -> Locale("ar")
                "fr" -> Locale.FRENCH
                "en" -> Locale.ENGLISH
                else -> Locale.FRENCH // Fallback pronunciation engine for Tamazight phonetics
            }
            try {
                tts?.setLanguage(locale)
                tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "RafiqTtsUtterance")
            } catch (e: Exception) {
                Log.e("RafiqTtsManager", "Error pronouncing in $lang: ${e.message}")
            }
        } else {
            Log.w("RafiqTtsManager", "TTS is not initialized yet. Text: $text")
        }
    }

    fun shutdown() {
        try {
            tts?.stop()
            tts?.shutdown()
            tts = null
            isInitialized = false
        } catch (e: Exception) {
            Log.e("RafiqTtsManager", "Error shutting down TTS: ${e.message}")
        }
    }
}
