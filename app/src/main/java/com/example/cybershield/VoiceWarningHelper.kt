
package com.example.cybershield

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.util.Log
import java.util.Locale

object VoiceWarningHelper {

    private const val TAG = "NammaSafeTTS"

    fun speakWarning(
        context: Context,
        language: String,
        riskLevel: RiskLevel
    ) {
        val appContext = context.applicationContext

        if (riskLevel == RiskLevel.GREEN) return

        lateinit var tts: TextToSpeech

        try {
            tts = TextToSpeech(appContext) { status ->

                if (status != TextToSpeech.SUCCESS) {
                    Log.e(TAG, "TTS initialization failed: $status")
                    tts.shutdown()
                    return@TextToSpeech
                }

                try {
                    val requestedLocale = when (language) {
                        "Tamil" -> Locale("ta", "IN")
                        "Hindi" -> Locale("hi", "IN")
                        else -> Locale.ENGLISH
                    }

                    var effectiveLanguage = language

                    val languageResult = tts.setLanguage(requestedLocale)

                    if (
                        languageResult == TextToSpeech.LANG_MISSING_DATA ||
                        languageResult == TextToSpeech.LANG_NOT_SUPPORTED
                    ) {
                        Log.w(
                            TAG,
                            "$language voice unavailable. Falling back to English."
                        )

                        tts.setLanguage(Locale.ENGLISH)
                        effectiveLanguage = "English"
                    }

                    tts.setSpeechRate(0.9f)

                    val warning = LanguageHelper.voiceWarning(
                        riskLevel,
                        effectiveLanguage
                    )

                    if (warning.isBlank()) {
                        tts.shutdown()
                        return@TextToSpeech
                    }

                    tts.setOnUtteranceProgressListener(
                        object : UtteranceProgressListener() {

                            override fun onStart(utteranceId: String?) {
                                Log.d(TAG, "Voice warning started")
                            }

                            override fun onDone(utteranceId: String?) {
                                Log.d(TAG, "Voice warning completed")
                                tts.shutdown()
                            }

                            override fun onError(utteranceId: String?) {
                                Log.e(TAG, "Voice warning playback failed")
                                tts.shutdown()
                            }
                        }
                    )

                    val result = tts.speak(
                        warning,
                        TextToSpeech.QUEUE_FLUSH,
                        null,
                        "nammasafe_warning_${System.currentTimeMillis()}"
                    )

                    if (result == TextToSpeech.ERROR) {
                        Log.e(TAG, "TTS rejected the speech request")
                        tts.shutdown()
                    }

                } catch (e: Exception) {
                    Log.e(TAG, "Error while preparing voice warning", e)
                    tts.shutdown()
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Unable to create TextToSpeech engine", e)
        }
    }
}
