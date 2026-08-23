package com.example.cybershield

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.provider.Telephony
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.util.Log
import java.util.Locale

class SmsReceiver : BroadcastReceiver() {

    companion object {
        private const val TAG = "NammaSafeSMS"
    }

    override fun onReceive(
        context: Context,
        intent: Intent
    ) {

        if (
            intent.action !=
            Telephony.Sms.Intents.SMS_RECEIVED_ACTION
        ) {
            return
        }

        Log.d(TAG, "SMS RECEIVED")

        // -----------------------------------------
        // Get SMS
        // -----------------------------------------

        val messages =
            Telephony.Sms.Intents
                .getMessagesFromIntent(intent)

        if (messages.isEmpty()) {
            return
        }

        // -----------------------------------------
        // Combine multipart SMS
        // -----------------------------------------

        val fullMessage =
            messages.joinToString(
                separator = ""
            ) {
                it.messageBody ?: ""
            }

        if (fullMessage.isBlank()) {
            return
        }

        Log.d(
            TAG,
            "Message: $fullMessage"
        )

        // -----------------------------------------
        // Analyze SMS
        // -----------------------------------------

        val detector =
            ScamDetector()

        val result =
            detector.analyzeMessage(
                fullMessage
            )

        Log.d(
            TAG,
            "Risk: ${result.riskLevel}"
        )

        Log.d(
            TAG,
            "Score: ${result.score}"
        )

        // -----------------------------------------
        // SAFE
        // -----------------------------------------

        if (
            result.riskLevel ==
            RiskLevel.GREEN
        ) {

            Log.d(
                TAG,
                "Message is safe"
            )

            return
        }

        // -----------------------------------------
        // SUSPICIOUS / SCAM
        // -----------------------------------------

        Log.d(
            TAG,
            "THREAT DETECTED"
        )

        // -----------------------------------------
        // 1. NOTIFICATION
        // -----------------------------------------

        try {

            NotificationHelper.showScamNotification(
                context = context,
                message = fullMessage,
                result = result
            )

            Log.d(
                TAG,
                "Notification shown"
            )

        } catch (e: Exception) {

            Log.e(
                TAG,
                "Notification error",
                e
            )
        }

        // -----------------------------------------
        // 2. FLOATING POPUP
        // -----------------------------------------

        try {

            val overlayIntent =
                Intent(
                    context,
                    ScamOverlayService::class.java
                )

            overlayIntent.putExtra(
                "detected_message",
                fullMessage
            )

            overlayIntent.putExtra(
                "risk_score",
                result.score
            )

            overlayIntent.putExtra(
                "risk_level",
                result.riskLevel.name
            )

            overlayIntent.putExtra(
                "risk_reasons",
                result.reasons.toTypedArray()
            )

            context.startService(
                overlayIntent
            )

            Log.d(
                TAG,
                "Popup service started"
            )

        } catch (e: Exception) {

            Log.e(
                TAG,
                "Popup service error",
                e
            )
        }

        // -----------------------------------------
        // 3. VOICE WARNING
        // -----------------------------------------

        val preferences =
            context.getSharedPreferences(
                "CyberShieldPreferences",
                Context.MODE_PRIVATE
            )

        val language =
            preferences.getString(
                "language",
                "English"
            ) ?: "English"

        speakWarning(
            context = context,
            language = language,
            riskLevel = result.riskLevel
        )
    }


    // =================================================
    // VOICE WARNING
    // =================================================

    private fun speakWarning(
        context: Context,
        language: String,
        riskLevel: RiskLevel
    ) {

        val pendingResult =
            goAsync()

        var tts: TextToSpeech? = null

        tts =
            TextToSpeech(
                context
            ) { status ->

                if (
                    status !=
                    TextToSpeech.SUCCESS
                ) {

                    pendingResult.finish()

                    return@TextToSpeech
                }

                // ---------------------------------
                // Language
                // ---------------------------------

                val languageResult =

                    if (
                        language == "Tamil"
                    ) {

                        tts?.setLanguage(
                            Locale(
                                "ta",
                                "IN"
                            )
                        )

                    } else {

                        tts?.setLanguage(
                            Locale.ENGLISH
                        )
                    }

                // ---------------------------------
                // Fallback
                // ---------------------------------

                if (
                    languageResult ==
                    TextToSpeech.LANG_MISSING_DATA ||
                    languageResult ==
                    TextToSpeech.LANG_NOT_SUPPORTED
                ) {

                    tts?.setLanguage(
                        Locale.ENGLISH
                    )
                }

                tts?.setSpeechRate(
                    0.9f
                )

                // ---------------------------------
                // Warning text
                // ---------------------------------

                val warning =
                    LanguageHelper.voiceWarning(
                        riskLevel,
                        language
                    )

                if (
                    warning.isBlank()
                ) {

                    tts?.shutdown()

                    pendingResult.finish()

                    return@TextToSpeech
                }

                // ---------------------------------
                // Listener
                // ---------------------------------

                tts?.setOnUtteranceProgressListener(

                    object :
                        UtteranceProgressListener() {

                        override fun onStart(
                            utteranceId: String?
                        ) {
                        }

                        override fun onDone(
                            utteranceId: String?
                        ) {

                            tts?.stop()
                            tts?.shutdown()

                            pendingResult.finish()
                        }

                        override fun onError(
                            utteranceId: String?
                        ) {

                            tts?.stop()
                            tts?.shutdown()

                            pendingResult.finish()
                        }
                    }
                )

                // ---------------------------------
                // Speak
                // ---------------------------------

                tts?.speak(
                    warning,
                    TextToSpeech.QUEUE_FLUSH,
                    null,
                    "nammasafe_warning"
                )
            }
    }
}