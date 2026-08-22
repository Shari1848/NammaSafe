package com.example.cybershield

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.provider.Settings
import android.provider.Telephony
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import java.util.Locale

class SmsReceiver : BroadcastReceiver() {

    override fun onReceive(
        context: Context,
        intent: Intent
    ) {

        // -----------------------------------------
        // CHECK SMS INTENT
        // -----------------------------------------

        if (
            intent.action !=
            Telephony.Sms.Intents.SMS_RECEIVED_ACTION
        ) {
            return
        }


        // -----------------------------------------
        // GET SMS
        // -----------------------------------------

        val messages =
            Telephony.Sms.Intents
                .getMessagesFromIntent(intent)


        if (messages.isEmpty()) {
            return
        }


        // -----------------------------------------
        // COMBINE MULTIPART SMS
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


        // -----------------------------------------
        // ANALYZE MESSAGE
        // -----------------------------------------

        val detector =
            ScamDetector()


        val result =
            detector.analyzeMessage(
                fullMessage
            )


        // -----------------------------------------
        // SAFE MESSAGE
        // -----------------------------------------

        if (
            result.riskLevel ==
            RiskLevel.GREEN
        ) {

            // Safe SMS:
            // No notification
            // No voice
            // No popup

            return
        }


        // -----------------------------------------
        // MAKE SURE SCORE IS 0-100
        // -----------------------------------------

        val safeScore =
            result.score.coerceIn(
                0,
                100
            )


        // -----------------------------------------
        // EXISTING NOTIFICATION
        // -----------------------------------------

        NotificationHelper.showScamNotification(
            context = context,
            message = fullMessage,
            result = result
        )


        // -----------------------------------------
        // FLOATING NAMMASAFE POPUP
        // -----------------------------------------

        if (
            Settings.canDrawOverlays(
                context
            )
        ) {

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
                safeScore
            )


            overlayIntent.putExtra(
                "risk_level",
                result.riskLevel.name
            )


            overlayIntent.putExtra(
                "risk_reasons",
                result.reasons.toTypedArray()
            )


            try {

                context.startService(
                    overlayIntent
                )

            } catch (
                exception: Exception
            ) {

                // If the overlay service cannot start,
                // notification and voice warning
                // will continue working.
            }
        }


        // -----------------------------------------
        // GET SAVED LANGUAGE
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


        // -----------------------------------------
        // VOICE WARNING
        // -----------------------------------------

        speakWarning(
            context = context,
            language = language,
            riskLevel = result.riskLevel
        )
    }


    // ==================================================
    // TEXT TO SPEECH
    // ==================================================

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

                // ---------------------------------
                // TTS INITIALIZATION
                // ---------------------------------

                if (
                    status !=
                    TextToSpeech.SUCCESS
                ) {

                    pendingResult.finish()

                    return@TextToSpeech
                }


                // ---------------------------------
                // SET LANGUAGE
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
                // FALLBACK TO ENGLISH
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
                // WARNING TEXT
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
                // TTS CALLBACK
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
                // SPEAK
                // ---------------------------------

                tts?.speak(
                    warning,
                    TextToSpeech.QUEUE_FLUSH,
                    null,
                    "nammasafe_background_warning"
                )
            }
    }
}