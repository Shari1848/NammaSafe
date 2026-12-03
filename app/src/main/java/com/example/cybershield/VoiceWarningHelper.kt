package com.example.cybershield

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import java.util.Locale

object VoiceWarningHelper {

    fun speakWarning(
        context: Context,
        language: String,
        riskLevel: RiskLevel
    ) {

        var tts: TextToSpeech? = null

        tts =
            TextToSpeech(
                context.applicationContext
            ) { status ->

                if (
                    status !=
                    TextToSpeech.SUCCESS
                ) {
                    return@TextToSpeech
                }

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

                val warning =
                    LanguageHelper.voiceWarning(
                        riskLevel,
                        language
                    )

                if (
                    warning.isBlank()
                ) {

                    tts?.shutdown()

                    return@TextToSpeech
                }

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
                        }

                        override fun onError(
                            utteranceId: String?
                        ) {

                            tts?.stop()
                            tts?.shutdown()
                        }
                    }
                )

                tts?.speak(
                    warning,
                    TextToSpeech.QUEUE_FLUSH,
                    null,
                    "nammasafe_unlock_warning"
                )
            }
    }
}