package com.example.cybershield

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.cybershield.ui.theme.CyberShieldTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(
        savedInstanceState: Bundle?
    ) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        // -----------------------------------------
        // CREATE NOTIFICATION CHANNEL
        // -----------------------------------------

        NotificationHelper.createNotificationChannel(
            this
        )

        // -----------------------------------------
        // OPEN APP
        // -----------------------------------------

        setContent {

            CyberShieldTheme {

                CyberShieldApp()
            }
        }
    }

    override fun onResume() {
        super.onResume()

        // Overlay permission is checked directly
        // from the UI whenever needed.
    }


    // ==================================================
    // OVERLAY PERMISSION
    // ==================================================

    private fun openOverlayPermission() {

        if (
            Settings.canDrawOverlays(this)
        ) {
            return
        }

        try {

            val intent =
                Intent(
                    Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse(
                        "package:$packageName"
                    )
                )

            startActivity(intent)

        } catch (
            exception: Exception
        ) {

            try {

                val intent =
                    Intent(
                        Settings.ACTION_MANAGE_OVERLAY_PERMISSION
                    )

                startActivity(intent)

            } catch (
                _: Exception
            ) {
            }
        }
    }


    // ==================================================
    // MAIN APP
    // ==================================================

    @Composable
    private fun CyberShieldApp() {

        val preferences =
            remember {

                getSharedPreferences(
                    "CyberShieldPreferences",
                    MODE_PRIVATE
                )
            }

        // -----------------------------------------
        // LOAD SAVED LANGUAGE
        // -----------------------------------------

        var selectedLanguage by remember {

            mutableStateOf(
                preferences.getString(
                    "language",
                    ""
                ) ?: ""
            )
        }


        // -----------------------------------------
        // DETECTED MESSAGE
        // -----------------------------------------

        val detectedMessage =
            intent?.getStringExtra(
                "detected_message"
            )


        val riskScore =
            (
                    intent?.getIntExtra(
                        "risk_score",
                        0
                    ) ?: 0
                    ).coerceIn(
                    0,
                    100
                )


        val riskLevelName =
            intent?.getStringExtra(
                "risk_level"
            )


        val reasons =
            intent?.getStringArrayExtra(
                "risk_reasons"
            ) ?: emptyArray()


        // -----------------------------------------
        // FIRST TIME OPENING
        // -----------------------------------------

        if (
            selectedLanguage.isBlank()
        ) {

            LanguageSelectionScreen(

                onLanguageSelected = {

                    selectedLanguage = it

                    preferences
                        .edit()
                        .putString(
                            "language",
                            it
                        )
                        .apply()
                }
            )

            return
        }


        // -----------------------------------------
        // MAIN SCREEN
        // -----------------------------------------

        MainScreen(

            language =
                selectedLanguage,

            detectedMessage =
                detectedMessage,

            riskScore =
                riskScore,

            riskLevelName =
                riskLevelName,

            reasons =
                reasons,

            // NEW:
            // Change language directly on the
            // same page.
            onLanguageSelected = {

                selectedLanguage = it

                preferences
                    .edit()
                    .putString(
                        "language",
                        it
                    )
                    .apply()
            },

            onEnablePopup = {

                openOverlayPermission()
            }
        )
    }


    // ==================================================
    // FIRST-TIME LANGUAGE SELECTION
    // ==================================================

    @Composable
    private fun LanguageSelectionScreen(
        onLanguageSelected: (String) -> Unit
    ) {

        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(24.dp),

            verticalArrangement =
                Arrangement.Center,

            horizontalAlignment =
                Alignment.CenterHorizontally
        ) {

            Text(
                text = "🛡️ NammaSafe",

                style =
                    MaterialTheme
                        .typography
                        .headlineMedium,

                fontWeight =
                    FontWeight.Bold
            )

            Spacer(
                modifier =
                    Modifier.height(16.dp)
            )

            Text(
                text =
                    "Choose your language",

                style =
                    MaterialTheme
                        .typography
                        .titleMedium
            )

            Spacer(
                modifier =
                    Modifier.height(24.dp)
            )


            // -----------------------------------------
            // ENGLISH
            // -----------------------------------------

            Card(
                modifier =
                    Modifier.fillMaxWidth(),

                onClick = {

                    onLanguageSelected(
                        "English"
                    )
                },

                elevation =
                    CardDefaults.cardElevation(
                        defaultElevation = 4.dp
                    )
            ) {

                Row(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(16.dp),

                    verticalAlignment =
                        Alignment.CenterVertically
                ) {

                    RadioButton(
                        selected = false,

                        onClick = {

                            onLanguageSelected(
                                "English"
                            )
                        }
                    )

                    Spacer(
                        modifier =
                            Modifier.width(8.dp)
                    )

                    Text(
                        text = "English",

                        style =
                            MaterialTheme
                                .typography
                                .titleMedium
                    )
                }
            }


            Spacer(
                modifier =
                    Modifier.height(12.dp)
            )


            // -----------------------------------------
            // TAMIL
            // -----------------------------------------

            Card(
                modifier =
                    Modifier.fillMaxWidth(),

                onClick = {

                    onLanguageSelected(
                        "Tamil"
                    )
                },

                elevation =
                    CardDefaults.cardElevation(
                        defaultElevation = 4.dp
                    )
            ) {

                Row(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(16.dp),

                    verticalAlignment =
                        Alignment.CenterVertically
                ) {

                    RadioButton(
                        selected = false,

                        onClick = {

                            onLanguageSelected(
                                "Tamil"
                            )
                        }
                    )

                    Spacer(
                        modifier =
                            Modifier.width(8.dp)
                    )

                    Text(
                        text = "தமிழ்",

                        style =
                            MaterialTheme
                                .typography
                                .titleMedium
                    )
                }
            }
        }
    }


    // ==================================================
    // MAIN SCREEN
    // ==================================================

    @Composable
    private fun MainScreen(
        language: String,
        detectedMessage: String?,
        riskScore: Int,
        riskLevelName: String?,
        reasons: Array<String>,

        // NEW
        onLanguageSelected: (String) -> Unit,

        onEnablePopup: () -> Unit
    ) {

        val overlayEnabled =
            Settings.canDrawOverlays(
                this@MainActivity
            )


        val riskLevel =
            try {

                riskLevelName?.let {

                    RiskLevel.valueOf(it)
                }

            } catch (
                _: Exception
            ) {

                null
            }


        Scaffold {

                paddingValues ->

            Column(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .padding(
                            paddingValues
                        )
                        .padding(20.dp)
                        .verticalScroll(
                            rememberScrollState()
                        )
            ) {

                // -----------------------------------------
                // HEADER
                // -----------------------------------------

                Text(
                    text =
                        "🛡️ " +
                                LanguageHelper.appName(
                                    language
                                ),

                    style =
                        MaterialTheme
                            .typography
                            .headlineMedium,

                    fontWeight =
                        FontWeight.Bold
                )


                Spacer(
                    modifier =
                        Modifier.height(8.dp)
                )


                Text(
                    text =
                        if (
                            language == "Tamil"
                        ) {

                            "உங்கள் SMS பாதுகாப்பு இயக்கத்தில் உள்ளது"

                        } else {

                            "Your SMS protection is active"
                        },

                    style =
                        MaterialTheme
                            .typography
                            .bodyLarge
                )


                Spacer(
                    modifier =
                        Modifier.height(24.dp)
                )


                // -----------------------------------------
                // PROTECTION STATUS
                // -----------------------------------------

                Card(
                    modifier =
                        Modifier.fillMaxWidth()
                ) {

                    Column(
                        modifier =
                            Modifier.padding(18.dp)
                    ) {

                        Text(
                            text =
                                if (
                                    language == "Tamil"
                                ) {

                                    "பாதுகாப்பு நிலை"

                                } else {

                                    "Protection Status"
                                },

                            style =
                                MaterialTheme
                                    .typography
                                    .titleMedium,

                            fontWeight =
                                FontWeight.Bold
                        )


                        Spacer(
                            modifier =
                                Modifier.height(8.dp)
                        )


                        Text(
                            text =
                                if (
                                    overlayEnabled
                                ) {

                                    if (
                                        language == "Tamil"
                                    ) {

                                        "🟢 Popup பாதுகாப்பு இயக்கத்தில் உள்ளது"

                                    } else {

                                        "🟢 Popup protection is enabled"
                                    }

                                } else {

                                    if (
                                        language == "Tamil"
                                    ) {

                                        "🔴 Popup பாதுகாப்பு இயக்கப்படவில்லை"

                                    } else {

                                        "🔴 Popup protection is not enabled"
                                    }
                                }
                        )


                        Spacer(
                            modifier =
                                Modifier.height(12.dp)
                        )


                        if (
                            !overlayEnabled
                        ) {

                            Button(
                                onClick =
                                    onEnablePopup,

                                modifier =
                                    Modifier.fillMaxWidth()
                            ) {

                                Text(
                                    text =
                                        if (
                                            language ==
                                            "Tamil"
                                        ) {

                                            "Popup பாதுகாப்பை இயக்கவும்"

                                        } else {

                                            "Enable Popup Protection"
                                        }
                                )
                            }
                        }
                    }
                }


                Spacer(
                    modifier =
                        Modifier.height(20.dp)
                )


                // -----------------------------------------
                // DETECTED SMS
                // -----------------------------------------

                if (
                    detectedMessage != null &&
                    riskLevel != null
                ) {

                    Card(
                        modifier =
                            Modifier.fillMaxWidth(),

                        colors =
                            CardDefaults.cardColors()
                    ) {

                        Column(
                            modifier =
                                Modifier.padding(18.dp)
                        ) {

                            Text(
                                text =
                                    if (
                                        riskLevel ==
                                        RiskLevel.RED
                                    ) {

                                        "🔴 " +
                                                if (
                                                    language ==
                                                    "Tamil"
                                                ) {

                                                    "மோசடி எச்சரிக்கை"

                                                } else {

                                                    "SCAM WARNING"
                                                }

                                    } else {

                                        "🟡 " +
                                                if (
                                                    language ==
                                                    "Tamil"
                                                ) {

                                                    "சந்தேகமான செய்தி"

                                                } else {

                                                    "SUSPICIOUS MESSAGE"
                                                }
                                    },

                                style =
                                    MaterialTheme
                                        .typography
                                        .titleLarge,

                                fontWeight =
                                    FontWeight.Bold
                            )


                            Spacer(
                                modifier =
                                    Modifier.height(12.dp)
                            )


                            // ---------------------------------
                            // RISK SCORE
                            // ---------------------------------

                            Text(
                                text =
                                    if (
                                        language ==
                                        "Tamil"
                                    ) {

                                        "ஆபத்து மதிப்பெண்: $riskScore / 100"

                                    } else {

                                        "Risk Score: $riskScore / 100"
                                    },

                                style =
                                    MaterialTheme
                                        .typography
                                        .headlineSmall,

                                fontWeight =
                                    FontWeight.Bold
                            )


                            Spacer(
                                modifier =
                                    Modifier.height(16.dp)
                            )


                            Divider()


                            Spacer(
                                modifier =
                                    Modifier.height(16.dp)
                            )


                            // ---------------------------------
                            // SMS CONTENT
                            // ---------------------------------

                            Text(
                                text =
                                    if (
                                        language ==
                                        "Tamil"
                                    ) {

                                        "செய்தி:"

                                    } else {

                                        "Message:"
                                    },

                                fontWeight =
                                    FontWeight.Bold
                            )


                            Spacer(
                                modifier =
                                    Modifier.height(6.dp)
                            )


                            Text(
                                text =
                                    detectedMessage
                            )


                            Spacer(
                                modifier =
                                    Modifier.height(18.dp)
                            )


                            // ---------------------------------
                            // EXPLANATION
                            // ---------------------------------

                            Text(
                                text =
                                    LanguageHelper.explanation(
                                        riskLevel,
                                        language
                                    ),

                                style =
                                    MaterialTheme
                                        .typography
                                        .bodyLarge
                            )


                            // ---------------------------------
                            // REASONS
                            // -----------------------------------------

                            if (
                                reasons.isNotEmpty()
                            ) {

                                Spacer(
                                    modifier =
                                        Modifier.height(16.dp)
                                )


                                Text(
                                    text =
                                        if (
                                            language ==
                                            "Tamil"
                                        ) {

                                            "காரணங்கள்:"

                                        } else {

                                            "Why this was detected:"
                                        },

                                    fontWeight =
                                        FontWeight.Bold
                                )


                                Spacer(
                                    modifier =
                                        Modifier.height(8.dp)
                                )


                                reasons
                                    .take(5)
                                    .forEach { reason ->

                                        Text(
                                            text =
                                                "• " +
                                                        LanguageHelper
                                                            .reason(
                                                                reason,
                                                                language
                                                            ),

                                            modifier =
                                                Modifier.padding(
                                                    bottom = 6.dp
                                                )
                                        )
                                    }
                            }
                        }
                    }
                }


                Spacer(
                    modifier =
                        Modifier.height(20.dp)
                )


                // -----------------------------------------
                // POPUP PERMISSION
                // -----------------------------------------

                if (
                    !overlayEnabled
                ) {

                    OutlinedButton(
                        onClick =
                            onEnablePopup,

                        modifier =
                            Modifier.fillMaxWidth()
                    ) {

                        Text(
                            text =
                                if (
                                    language ==
                                    "Tamil"
                                ) {

                                    "Popup அனுமதியை இயக்கவும்"

                                } else {

                                    "Enable Popup Permission"
                                }
                        )
                    }


                    Spacer(
                        modifier =
                            Modifier.height(20.dp)
                    )
                }


                // =================================================
                // LANGUAGE SETTINGS — SAME PAGE
                // =================================================

                Card(
                    modifier =
                        Modifier.fillMaxWidth(),

                    elevation =
                        CardDefaults.cardElevation(
                            defaultElevation = 3.dp
                        )
                ) {

                    Column(
                        modifier =
                            Modifier.padding(18.dp)
                    ) {

                        Text(
                            text =
                                if (
                                    language ==
                                    "Tamil"
                                ) {

                                    "மொழி"

                                } else {

                                    "Language"
                                },

                            style =
                                MaterialTheme
                                    .typography
                                    .titleMedium,

                            fontWeight =
                                FontWeight.Bold
                        )


                        Spacer(
                            modifier =
                                Modifier.height(6.dp)
                        )


                        Text(
                            text =
                                if (
                                    language ==
                                    "Tamil"
                                ) {

                                    "பயன்பாட்டின் மொழியைத் தேர்ந்தெடுக்கவும்"

                                } else {

                                    "Choose your preferred language"
                                },

                            style =
                                MaterialTheme
                                    .typography
                                    .bodyMedium
                        )


                        Spacer(
                            modifier =
                                Modifier.height(12.dp)
                        )


                        // -----------------------------------------
                        // ENGLISH OPTION
                        // -----------------------------------------

                        Row(
                            modifier =
                                Modifier
                                    .fillMaxWidth()
                                    .padding(
                                        vertical = 4.dp
                                    ),

                            verticalAlignment =
                                Alignment.CenterVertically
                        ) {

                            RadioButton(
                                selected =
                                    language ==
                                            "English",

                                onClick = {

                                    onLanguageSelected(
                                        "English"
                                    )
                                }
                            )


                            Spacer(
                                modifier =
                                    Modifier.width(8.dp)
                            )


                            Text(
                                text = "English",

                                style =
                                    MaterialTheme
                                        .typography
                                        .bodyLarge
                            )
                        }


                        // -----------------------------------------
                        // TAMIL OPTION
                        // -----------------------------------------

                        Row(
                            modifier =
                                Modifier
                                    .fillMaxWidth()
                                    .padding(
                                        vertical = 4.dp
                                    ),

                            verticalAlignment =
                                Alignment.CenterVertically
                        ) {

                            RadioButton(
                                selected =
                                    language ==
                                            "Tamil",

                                onClick = {

                                    onLanguageSelected(
                                        "Tamil"
                                    )
                                }
                            )


                            Spacer(
                                modifier =
                                    Modifier.width(8.dp)
                            )


                            Text(
                                text = "தமிழ்",

                                style =
                                    MaterialTheme
                                        .typography
                                        .bodyLarge
                            )
                        }
                    }
                }


                Spacer(
                    modifier =
                        Modifier.height(20.dp)
                )


                // -----------------------------------------
                // APP DESCRIPTION
                // -----------------------------------------

                Text(
                    text =
                        if (
                            language ==
                            "Tamil"
                        ) {

                            "NammaSafe பின்னணியில் SMS-களை கண்காணித்து, சந்தேகமான மற்றும் மோசடி செய்திகளுக்கு எச்சரிக்கை வழங்கும்."

                        } else {

                            "NammaSafe continuously monitors incoming SMS messages in the background and warns you about suspicious and scam messages."
                        },

                    style =
                        MaterialTheme
                            .typography
                            .bodyMedium
                )
            }
        }
    }
}