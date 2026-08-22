package com.example.cybershield

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.speech.tts.TextToSpeech
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale


class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // --------------------------------------------------
        // CREATE NOTIFICATION CHANNEL
        // --------------------------------------------------

        NotificationHelper.createNotificationChannel(this)


        // --------------------------------------------------
        // REQUEST NOTIFICATION PERMISSION
        // --------------------------------------------------

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {

            if (
                ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {

                ActivityCompat.requestPermissions(
                    this,
                    arrayOf(
                        Manifest.permission.POST_NOTIFICATIONS
                    ),
                    200
                )
            }
        }


        // --------------------------------------------------
        // REQUEST SMS PERMISSION
        // --------------------------------------------------

        if (
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.RECEIVE_SMS
            ) != PackageManager.PERMISSION_GRANTED
        ) {

            ActivityCompat.requestPermissions(
                this,
                arrayOf(
                    Manifest.permission.RECEIVE_SMS
                ),
                201
            )
        }


        // --------------------------------------------------
        // CHECK OVERLAY PERMISSION
        // --------------------------------------------------

        if (!Settings.canDrawOverlays(this)) {

            try {

                val overlayIntent =
                    Intent(
                        Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        Uri.parse("package:$packageName")
                    )

                startActivity(overlayIntent)

            } catch (exception: Exception) {

                try {

                    startActivity(
                        Intent(
                            Settings.ACTION_MANAGE_OVERLAY_PERMISSION
                        )
                    )

                } catch (_: Exception) {
                }
            }
        }


        // --------------------------------------------------
        // CHECK FULL-SCREEN INTENT PERMISSION
        // Android 14+
        // --------------------------------------------------

        if (Build.VERSION.SDK_INT >= 34) {

            val notificationManager =
                getSystemService(
                    android.app.NotificationManager::class.java
                )

            if (
                notificationManager != null &&
                !notificationManager.canUseFullScreenIntent()
            ) {

                try {

                    val fullScreenIntent =
                        Intent(
                            Settings.ACTION_MANAGE_APP_USE_FULL_SCREEN_INTENT,
                            Uri.parse(
                                "package:$packageName"
                            )
                        )

                    startActivity(
                        fullScreenIntent
                    )

                } catch (exception: Exception) {

                    // Some devices may not provide
                    // this settings screen.
                }
            }
        }


        // --------------------------------------------------
        // START UI
        // --------------------------------------------------

        setContent {

            Surface(
                modifier = Modifier.fillMaxSize(),
                color = MaterialTheme.colorScheme.background
            ) {

                CyberShieldApp(
                    notificationIntent = intent
                )
            }
        }
    }


    override fun onNewIntent(intent: Intent) {

        super.onNewIntent(intent)

        setIntent(intent)

        setContent {

            Surface(
                modifier = Modifier.fillMaxSize(),
                color = MaterialTheme.colorScheme.background
            ) {

                CyberShieldApp(
                    notificationIntent = intent
                )
            }
        }
    }
}


// ==========================================================
// MAIN APP
// ==========================================================

@Composable
fun CyberShieldApp(
    notificationIntent: Intent?
) {

    val context =
        LocalContext.current


    // --------------------------------------------------
    // SHARED PREFERENCES
    // --------------------------------------------------

    val preferences =
        remember {

            context.getSharedPreferences(
                "CyberShieldPreferences",
                Context.MODE_PRIVATE
            )
        }


    // --------------------------------------------------
    // LOAD SAVED LANGUAGE
    // --------------------------------------------------

    var selectedLanguage by remember {

        mutableStateOf(

            preferences.getString(
                "language",
                "English"
            ) ?: "English"
        )
    }


    // --------------------------------------------------
    // SAVE LANGUAGE
    // --------------------------------------------------

    fun saveLanguage(
        language: String
    ) {

        selectedLanguage = language

        preferences
            .edit()
            .putString(
                "language",
                language
            )
            .apply()
    }


    // --------------------------------------------------
    // TEXT TO SPEECH
    // --------------------------------------------------

    var ttsReady by remember {

        mutableStateOf(false)
    }


    val textToSpeech =
        remember {

            TextToSpeech(
                context
            ) { status ->

                if (
                    status ==
                    TextToSpeech.SUCCESS
                ) {

                    ttsReady = true
                }
            }
        }


    DisposableEffect(textToSpeech) {

        textToSpeech.setSpeechRate(
            0.9f
        )

        onDispose {

            textToSpeech.stop()

            textToSpeech.shutdown()
        }
    }


    // --------------------------------------------------
    // MESSAGE
    // --------------------------------------------------

    var message by remember {

        mutableStateOf("")
    }


    // --------------------------------------------------
    // SCAN RESULT
    // --------------------------------------------------

    var scanResult by remember {

        mutableStateOf<ScanResult?>(null)
    }


    // --------------------------------------------------
    // READ DATA FROM NOTIFICATION
    // --------------------------------------------------

    val detectedMessage =
        notificationIntent
            ?.getStringExtra(
                "detected_message"
            )


    val detectedScore =
        notificationIntent
            ?.getIntExtra(
                "risk_score",
                -1
            )


    val detectedLevel =
        notificationIntent
            ?.getStringExtra(
                "risk_level"
            )


    val detectedReasons =
        notificationIntent
            ?.getStringArrayExtra(
                "risk_reasons"
            )


    // --------------------------------------------------
    // RESTORE DETECTED MESSAGE
    // --------------------------------------------------

    if (
        detectedMessage != null &&
        detectedScore != null &&
        detectedScore >= 0 &&
        detectedLevel != null &&
        detectedReasons != null &&
        scanResult == null
    ) {

        message =
            detectedMessage


        val level =

            try {

                RiskLevel.valueOf(
                    detectedLevel
                )

            } catch (
                exception: Exception
            ) {

                RiskLevel.YELLOW
            }


        scanResult =
            ScanResult(

                riskLevel = level,

                score =
                    detectedScore.coerceIn(
                        0,
                        100
                    ),

                reasons =
                    detectedReasons.toList()
            )
    }


    // --------------------------------------------------
    // DETECTOR
    // --------------------------------------------------

    val detector =
        remember {

            ScamDetector()
        }


    // ==================================================
    // UI
    // ==================================================

    Column(

        modifier =
            Modifier
                .fillMaxSize()
                .verticalScroll(
                    rememberScrollState()
                )
                .padding(20.dp),

        horizontalAlignment =
            Alignment.CenterHorizontally
    ) {


        Spacer(
            modifier =
                Modifier.height(20.dp)
        )


        // --------------------------------------------------
        // ICON
        // --------------------------------------------------

        Text(
            text = "🛡️",
            fontSize = 55.sp
        )


        // --------------------------------------------------
        // APP NAME
        // --------------------------------------------------

        Text(

            text =
                LanguageHelper.appName(
                    selectedLanguage
                ),

            fontSize = 32.sp,

            fontWeight =
                FontWeight.Bold
        )


        Spacer(
            modifier =
                Modifier.height(8.dp)
        )


        // --------------------------------------------------
        // TAGLINE
        // --------------------------------------------------

        Text(

            text =
                LanguageHelper.tagline(
                    selectedLanguage
                ),

            fontSize = 18.sp,

            textAlign =
                TextAlign.Center
        )


        Spacer(
            modifier =
                Modifier.height(20.dp)
        )


        // --------------------------------------------------
        // PROTECTION STATUS
        // --------------------------------------------------

        Card(

            modifier =
                Modifier.fillMaxWidth(),

            shape =
                RoundedCornerShape(20.dp),

            elevation =
                CardDefaults.cardElevation(
                    defaultElevation = 4.dp
                )
        ) {

            Column(

                modifier =
                    Modifier.padding(20.dp),

                horizontalAlignment =
                    Alignment.CenterHorizontally
            ) {

                Text(

                    text =
                        LanguageHelper
                            .protectionStatus(
                                selectedLanguage
                            ),

                    fontSize = 20.sp,

                    fontWeight =
                        FontWeight.Bold
                )


                Spacer(
                    modifier =
                        Modifier.height(8.dp)
                )


                Text(

                    text =
                        LanguageHelper
                            .protectionDescription(
                                selectedLanguage
                            ),

                    fontSize = 16.sp,

                    textAlign =
                        TextAlign.Center
                )
            }
        }


        Spacer(
            modifier =
                Modifier.height(25.dp)
        )


        // --------------------------------------------------
        // LANGUAGE TITLE
        // --------------------------------------------------

        Text(

            text =
                if (
                    selectedLanguage ==
                    "Tamil"
                ) {

                    "🔊 எச்சரிக்கை மொழி"

                } else {

                    "🔊 Warning Language"
                },

            fontSize = 20.sp,

            fontWeight =
                FontWeight.Bold
        )


        Spacer(
            modifier =
                Modifier.height(10.dp)
        )


        // --------------------------------------------------
        // LANGUAGE BUTTONS
        // --------------------------------------------------

        Row(

            modifier =
                Modifier.fillMaxWidth(),

            horizontalArrangement =
                Arrangement.spacedBy(10.dp)
        ) {


            if (
                selectedLanguage ==
                "English"
            ) {

                Button(

                    onClick = {

                        saveLanguage(
                            "English"
                        )
                    },

                    modifier =
                        Modifier.weight(1f)
                ) {

                    Text(
                        text = "English"
                    )
                }

            } else {

                OutlinedButton(

                    onClick = {

                        saveLanguage(
                            "English"
                        )
                    },

                    modifier =
                        Modifier.weight(1f)
                ) {

                    Text(
                        text = "English"
                    )
                }
            }


            if (
                selectedLanguage ==
                "Tamil"
            ) {

                Button(

                    onClick = {

                        saveLanguage(
                            "Tamil"
                        )
                    },

                    modifier =
                        Modifier.weight(1f)
                ) {

                    Text(
                        text = "தமிழ்"
                    )
                }

            } else {

                OutlinedButton(

                    onClick = {

                        saveLanguage(
                            "Tamil"
                        )
                    },

                    modifier =
                        Modifier.weight(1f)
                ) {

                    Text(
                        text = "தமிழ்"
                    )
                }
            }
        }


        Spacer(
            modifier =
                Modifier.height(25.dp)
        )


        // --------------------------------------------------
        // MANUAL SCANNER TITLE
        // --------------------------------------------------

        Text(

            text =
                if (
                    selectedLanguage ==
                    "Tamil"
                ) {

                    "செய்தியை சரிபார்க்கவும்"

                } else {

                    "Check a Message"
                },

            fontSize = 24.sp,

            fontWeight =
                FontWeight.Bold
        )


        Spacer(
            modifier =
                Modifier.height(12.dp)
        )


        // --------------------------------------------------
        // MESSAGE INPUT
        // --------------------------------------------------

        OutlinedTextField(

            value =
                message,

            onValueChange = {

                message = it
            },

            modifier =
                Modifier
                    .fillMaxWidth()
                    .height(180.dp),

            label = {

                Text(

                    text =
                        if (
                            selectedLanguage ==
                            "Tamil"
                        ) {

                            "செய்தியை உள்ளிடவும்"

                        } else {

                            "Enter or paste the message"
                        }
                )
            }
        )


        Spacer(
            modifier =
                Modifier.height(20.dp)
        )


        // --------------------------------------------------
        // ANALYZE BUTTON
        // --------------------------------------------------

        Button(

            onClick = {

                if (
                    message.isNotBlank()
                ) {

                    val result =
                        detector.analyzeMessage(
                            message
                        )


                    scanResult =
                        result


                    // --------------------------------------
                    // VOICE WARNING
                    // --------------------------------------

                    if (
                        ttsReady &&
                        result.riskLevel !=
                        RiskLevel.GREEN
                    ) {

                        val warning =
                            LanguageHelper.voiceWarning(
                                result.riskLevel,
                                selectedLanguage
                            )


                        if (
                            selectedLanguage ==
                            "Tamil"
                        ) {

                            val languageResult =
                                textToSpeech.setLanguage(
                                    Locale(
                                        "ta",
                                        "IN"
                                    )
                                )


                            if (
                                languageResult ==
                                TextToSpeech.LANG_MISSING_DATA ||
                                languageResult ==
                                TextToSpeech.LANG_NOT_SUPPORTED
                            ) {

                                textToSpeech.setLanguage(
                                    Locale.ENGLISH
                                )
                            }

                        } else {

                            textToSpeech.setLanguage(
                                Locale.ENGLISH
                            )
                        }


                        textToSpeech.speak(

                            warning,

                            TextToSpeech.QUEUE_FLUSH,

                            null,

                            "manual_warning"
                        )
                    }
                }
            },

            modifier =
                Modifier
                    .fillMaxWidth()
                    .height(60.dp),

            shape =
                RoundedCornerShape(16.dp)
        ) {

            Text(

                text =
                    if (
                        selectedLanguage ==
                        "Tamil"
                    ) {

                        "செய்தியை பகுப்பாய்வு செய்யவும்"

                    } else {

                        "ANALYZE MESSAGE"
                    },

                fontSize = 18.sp,

                fontWeight =
                    FontWeight.Bold
            )
        }


        Spacer(
            modifier =
                Modifier.height(25.dp)
        )


        // --------------------------------------------------
        // RESULT CARD
        // --------------------------------------------------

        scanResult?.let { result ->

            ResultCard(

                result = result,

                language =
                    selectedLanguage,

                message =
                    message
            )
        }
    }
}


// ==========================================================
// RESULT CARD
// ==========================================================

@Composable
fun ResultCard(
    result: ScanResult,
    language: String,
    message: String
) {

    val safeScore =
        result.score.coerceIn(
            0,
            100
        )


    val title =
        LanguageHelper.riskTitle(
            result.riskLevel,
            language
        )


    val explanation =
        LanguageHelper.explanation(
            result.riskLevel,
            language
        )


    Card(

        modifier =
            Modifier.fillMaxWidth(),

        shape =
            RoundedCornerShape(20.dp),

        elevation =
            CardDefaults.cardElevation(
                defaultElevation = 6.dp
            )
    ) {

        Column(

            modifier =
                Modifier.padding(20.dp),

            verticalArrangement =
                Arrangement.spacedBy(
                    12.dp
                )
        ) {


            // ---------------------------------------------
            // RISK TITLE
            // ---------------------------------------------

            Text(

                text = title,

                fontSize = 28.sp,

                fontWeight =
                    FontWeight.Bold
            )


            // ---------------------------------------------
            // RISK SCORE
            // ---------------------------------------------

            Text(

                text =
                    if (
                        language ==
                        "Tamil"
                    ) {

                        "ஆபத்து மதிப்பெண்: $safeScore / 100"

                    } else {

                        "Risk Score: $safeScore / 100"
                    },

                fontSize = 22.sp,

                fontWeight =
                    FontWeight.Bold
            )


            // ---------------------------------------------
            // EXPLANATION
            // ---------------------------------------------

            Text(

                text =
                    explanation,

                fontSize = 17.sp
            )


            Spacer(
                modifier =
                    Modifier.height(8.dp)
            )


            // ---------------------------------------------
            // DETECTED MESSAGE
            // ---------------------------------------------

            Text(

                text =
                    if (
                        language ==
                        "Tamil"
                    ) {

                        "கண்டறியப்பட்ட செய்தி"

                    } else {

                        "Detected Message"
                    },

                fontSize = 20.sp,

                fontWeight =
                    FontWeight.Bold
            )


            Card(

                modifier =
                    Modifier.fillMaxWidth(),

                shape =
                    RoundedCornerShape(
                        12.dp
                    )
            ) {

                Text(

                    text =
                        message,

                    modifier =
                        Modifier.padding(
                            14.dp
                        ),

                    fontSize = 16.sp
                )
            }


            Spacer(
                modifier =
                    Modifier.height(8.dp)
            )


            // ---------------------------------------------
            // REASONS
            // ---------------------------------------------

            Text(

                text =
                    if (
                        language ==
                        "Tamil"
                    ) {

                        "ஏன் கண்டறியப்பட்டது?"

                    } else {

                        "Why was this detected?"
                    },

                fontSize = 20.sp,

                fontWeight =
                    FontWeight.Bold
            )


            result.reasons.forEach { reason ->

                Text(

                    text =
                        "• " +
                                LanguageHelper.reason(
                                    reason,
                                    language
                                ),

                    fontSize = 17.sp
                )
            }
        }
    }
}