
package com.example.cybershield

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.cybershield.ui.theme.CyberShieldTheme

class MainActivity : ComponentActivity() {

    private var permissionRefreshTrigger by mutableStateOf(0)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        NotificationHelper.createNotificationChannel(this)

        setContent {
            CyberShieldTheme {
                CyberShieldApp()
            }
        }
    }

    override fun onResume() {
        super.onResume()
        permissionRefreshTrigger++
    }

    private fun openOverlayPermission() {
        PermissionHelper.openOverlaySettings(this)
    }

    @Composable
    private fun CyberShieldApp() {

        val preferences = remember {
            getSharedPreferences(
                "CyberShieldPreferences",
                MODE_PRIVATE
            )
        }

        val notificationPermissionLauncher =
            rememberLauncherForActivityResult(
                contract = ActivityResultContracts.RequestPermission()
            ) {
                if (!PermissionHelper.hasOverlayPermission(this@MainActivity)) {
                    openOverlayPermission()
                }
            }

        val smsPermissionLauncher =
            rememberLauncherForActivityResult(
                contract = ActivityResultContracts.RequestPermission()
            ) {
                if (!PermissionHelper.hasNotificationPermission(this@MainActivity)) {
                    PermissionHelper.requestNotificationPermission(
                        notificationPermissionLauncher
                    )
                } else if (!PermissionHelper.hasOverlayPermission(this@MainActivity)) {
                    openOverlayPermission()
                }
            }

        val startPermissionSetup = {
            when {
                !PermissionHelper.hasSmsPermission(this@MainActivity) -> {
                    PermissionHelper.requestSmsPermission(smsPermissionLauncher)
                }

                !PermissionHelper.hasNotificationPermission(this@MainActivity) -> {
                    PermissionHelper.requestNotificationPermission(
                        notificationPermissionLauncher
                    )
                }

                !PermissionHelper.hasOverlayPermission(this@MainActivity) -> {
                    openOverlayPermission()
                }
            }
        }

        var selectedLanguage by remember {
            mutableStateOf(
                preferences.getString("language", "") ?: ""
            )
        }

        var permissionSetupAttempted by rememberSaveable {
            mutableStateOf(
                preferences.getBoolean("permission_setup_attempted", false)
            )
        }

        LaunchedEffect(selectedLanguage) {
            if (selectedLanguage.isNotBlank() && !permissionSetupAttempted) {
                permissionSetupAttempted = true
                preferences.edit()
                    .putBoolean("permission_setup_attempted", true)
                    .apply()
                startPermissionSetup()
            }
        }

        val detectedMessage =
            intent?.getStringExtra("detected_message")

        val riskScore = (
                intent?.getIntExtra("risk_score", 0) ?: 0
                ).coerceIn(0, 100)

        val riskLevelName =
            intent?.getStringExtra("risk_level")

        val reasons =
            intent?.getStringArrayExtra("risk_reasons") ?: emptyArray()

        if (selectedLanguage.isBlank()) {
            LanguageSelectionScreen(
                onLanguageSelected = {
                    selectedLanguage = it
                    preferences.edit()
                        .putString("language", it)
                        .apply()
                }
            )
            return
        }

        // Separate screen navigation
        var showAlertHistory by rememberSaveable {
            mutableStateOf(false)
        }

        if (showAlertHistory) {
            AlertHistoryScreen(
                language = selectedLanguage,
                onBack = {
                    showAlertHistory = false
                }
            )
            return
        }

        MainScreen(
            language = selectedLanguage,
            detectedMessage = detectedMessage,
            riskScore = riskScore,
            riskLevelName = riskLevelName,
            reasons = reasons,

            onLanguageSelected = {
                selectedLanguage = it
                preferences.edit()
                    .putString("language", it)
                    .apply()
            },

            onSetupPermissions = {
                startPermissionSetup()
            },

            onOpenAlertHistory = {
                showAlertHistory = true
            }
        )
    }

    // ==============================================
    // FIRST-TIME LANGUAGE SELECTION
    // ==============================================

    @Composable
    private fun LanguageSelectionScreen(
        onLanguageSelected: (String) -> Unit
    ) {

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),

            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Text(
                text = "🛡️ NammaSafe",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Choose your language",
                style = MaterialTheme.typography.titleMedium
            )

            Spacer(modifier = Modifier.height(24.dp))

            // ENGLISH

            Card(
                modifier = Modifier.fillMaxWidth(),
                onClick = {
                    onLanguageSelected("English")
                },
                elevation = CardDefaults.cardElevation(
                    defaultElevation = 4.dp
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(
                        selected = false,
                        onClick = {
                            onLanguageSelected("English")
                        }
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    Text(
                        text = "English",
                        style = MaterialTheme.typography.titleMedium
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // TAMIL

            Card(
                modifier = Modifier.fillMaxWidth(),
                onClick = {
                    onLanguageSelected("Tamil")
                },
                elevation = CardDefaults.cardElevation(
                    defaultElevation = 4.dp
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(
                        selected = false,
                        onClick = {
                            onLanguageSelected("Tamil")
                        }
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    Text(
                        text = "தமிழ்",
                        style = MaterialTheme.typography.titleMedium
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // HINDI

            Card(
                modifier = Modifier.fillMaxWidth(),
                onClick = {
                    onLanguageSelected("Hindi")
                },
                elevation = CardDefaults.cardElevation(
                    defaultElevation = 4.dp
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(
                        selected = false,
                        onClick = {
                            onLanguageSelected("Hindi")
                        }
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    Text(
                        text = "हिन्दी",
                        style = MaterialTheme.typography.titleMedium
                    )
                }
            }
        }
    }

    // ==============================================
    // MAIN SCREEN
    // ==============================================

    @Composable
    private fun MainScreen(
        language: String,
        detectedMessage: String?,
        riskScore: Int,
        riskLevelName: String?,
        reasons: Array<String>,
        onLanguageSelected: (String) -> Unit,
        onSetupPermissions: () -> Unit,
        onOpenAlertHistory: () -> Unit
    ) {

        // Reading this state triggers permission refresh on resume.
        val currentPermissionRefresh = permissionRefreshTrigger

        val smsEnabled =
            PermissionHelper.hasSmsPermission(this@MainActivity)

        val notificationsEnabled =
            PermissionHelper.hasNotificationPermission(this@MainActivity)

        val overlayEnabled =
            PermissionHelper.hasOverlayPermission(this@MainActivity)

        val protectionReady =
            smsEnabled && notificationsEnabled && overlayEnabled

        val riskLevel = try {
            riskLevelName?.let {
                RiskLevel.valueOf(it)
            }
        } catch (_: Exception) {
            null
        }

        Scaffold { paddingValues ->

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState())
            ) {

                // HEADER

                Text(
                    text = "🛡️ " + LanguageHelper.appName(language),
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = if (protectionReady) {
                        if (language == "Tamil") {
                            "உங்கள் SMS பாதுகாப்பு இயக்கத்தில் உள்ளது"
                        } else if (language == "Hindi") {
                            "आपकी SMS सुरक्षा सक्रिय है"
                        } else {
                            "Your SMS protection is active"
                        }
                    } else {
                        if (language == "Tamil") {
                            "பாதுகாப்பை இயக்க அனுமதிகள் தேவை"
                        } else if (language == "Hindi") {
                            "सुरक्षा चालू करने के लिए अनुमतियाँ आवश्यक हैं"
                        } else {
                            "Permissions are required to enable protection"
                        }
                    },
                    style = MaterialTheme.typography.bodyLarge
                )

                Spacer(modifier = Modifier.height(24.dp))

                // ==========================================
                // PROTECTION STATUS
                // ==========================================

                Card(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp)
                    ) {
                        Text(
                            text = if (language == "Tamil") {
                                "பாதுகாப்பு நிலை"
                            } else if (language == "Hindi") {
                                "सुरक्षा स्थिति"
                            } else {
                                "Protection Status"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = (if (smsEnabled) "🟢 " else "🔴 ") +
                                    (if (language == "Tamil") "SMS அனுமதி" else if (language == "Hindi") "SMS अनुमति" else "SMS permission") +
                                    if (smsEnabled) {
                                        if (language == "Tamil") " வழங்கப்பட்டது" else if (language == "Hindi") " दी गई" else " granted"
                                    } else {
                                        if (language == "Tamil") " தேவை" else if (language == "Hindi") " आवश्यक" else " required"
                                    }
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = (if (notificationsEnabled) "🟢 " else "🔴 ") +
                                    (if (language == "Tamil") "அறிவிப்பு அனுமதி" else if (language == "Hindi") "सूचना अनुमति" else "Notification permission") +
                                    if (notificationsEnabled) {
                                        if (language == "Tamil") " வழங்கப்பட்டது" else if (language == "Hindi") " दी गई" else " granted"
                                    } else {
                                        if (language == "Tamil") " தேவை" else if (language == "Hindi") " आवश्यक" else " required"
                                    }
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = (if (overlayEnabled) "🟢 " else "🔴 ") +
                                    (if (language == "Tamil") "Popup அனுமதி" else if (language == "Hindi") "पॉपअप अनुमति" else "Popup permission") +
                                    if (overlayEnabled) {
                                        if (language == "Tamil") " வழங்கப்பட்டது" else if (language == "Hindi") " दी गई" else " granted"
                                    } else {
                                        if (language == "Tamil") " தேவை" else if (language == "Hindi") " आवश्यक" else " required"
                                    }
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        if (!protectionReady) {
                            Button(
                                onClick = onSetupPermissions,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = if (language == "Tamil") {
                                        "தேவையான அனுமதிகளை இயக்கவும்"
                                    } else if (language == "Hindi") {
                                        "आवश्यक अनुमतियाँ चालू करें"
                                    } else {
                                        "Complete Permission Setup"
                                    }
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = if (overlayEnabled) {
                                if (language == "Tamil") {
                                    "🟢 Popup பாதுகாப்பு இயக்கத்தில் உள்ளது"
                                } else if (language == "Hindi") {
                                    "🟢 पॉपअप सुरक्षा चालू है"
                                } else {
                                    "🟢 Popup protection is enabled"
                                }
                            } else {
                                if (language == "Tamil") {
                                    "🔴 Popup பாதுகாப்பு இயக்கப்படவில்லை"
                                } else if (language == "Hindi") {
                                    "🔴 पॉपअप सुरक्षा चालू नहीं है"
                                } else {
                                    "🔴 Popup protection is not enabled"
                                }
                            }
                        )

                        Spacer(modifier = Modifier.height(12.dp))
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // ==========================================
                // DETECTED SMS
                // ==========================================

                if (detectedMessage != null && riskLevel != null) {

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors()
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp)
                        ) {
                            Text(
                                text = if (riskLevel == RiskLevel.RED) {
                                    "🔴 " + if (language == "Tamil") {
                                        "மோசடி எச்சரிக்கை"
                                    } else if (language == "Hindi") {
                                        "धोखाधड़ी चेतावनी"
                                    } else {
                                        "SCAM WARNING"
                                    }
                                } else {
                                    "🟡 " + if (language == "Tamil") {
                                        "சந்தேகமான செய்தி"
                                    } else if (language == "Hindi") {
                                        "संदिग्ध संदेश"
                                    } else {
                                        "SUSPICIOUS MESSAGE"
                                    }
                                },
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            // RISK SCORE

                            Text(
                                text = if (language == "Tamil") {
                                    "ஆபத்து மதிப்பெண்: $riskScore / 100"
                                } else if (language == "Hindi") {
                                    "जोखिम स्कोर: $riskScore / 100"
                                } else {
                                    "Risk Score: $riskScore / 100"
                                },
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            Divider()

                            Spacer(modifier = Modifier.height(16.dp))

                            // SMS CONTENT

                            Text(
                                text = if (language == "Tamil") {
                                    "செய்தி:"
                                } else if (language == "Hindi") {
                                    "संदेश:"
                                } else {
                                    "Message:"
                                },
                                fontWeight = FontWeight.Bold
                            )

                            Spacer(modifier = Modifier.height(6.dp))

                            Text(text = detectedMessage)

                            Spacer(modifier = Modifier.height(18.dp))

                            // EXPLANATION

                            Text(
                                text = LanguageHelper.explanation(
                                    riskLevel,
                                    language
                                ),
                                style = MaterialTheme.typography.bodyLarge
                            )

                            // REASONS

                            if (reasons.isNotEmpty()) {

                                Spacer(modifier = Modifier.height(16.dp))

                                Text(
                                    text = if (language == "Tamil") {
                                        "காரணங்கள்:"
                                    } else if (language == "Hindi") {
                                        "पहचान के कारण:"
                                    } else {
                                        "Why this was detected:"
                                    },
                                    fontWeight = FontWeight.Bold
                                )

                                Spacer(modifier = Modifier.height(8.dp))

                                reasons.take(5).forEach { reason ->
                                    Text(
                                        text = "• " + LanguageHelper.reason(
                                            reason,
                                            language
                                        ),
                                        modifier = Modifier.padding(bottom = 6.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // ==========================================
                // SEPARATE ALERT HISTORY MODULE
                // ==========================================

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = onOpenAlertHistory,
                    elevation = CardDefaults.cardElevation(
                        defaultElevation = 3.dp
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = when (language) {
                                    "Tamil" -> "எச்சரிக்கை வரலாறு"
                                    "Hindi" -> "अलर्ट इतिहास"
                                    else -> "Alert History"
                                },
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )

                            Spacer(modifier = Modifier.height(4.dp))

                            Text(
                                text = when (language) {
                                    "Tamil" -> "கண்டறியப்பட்ட சந்தேகமான செய்திகளைக் காண்க"
                                    "Hindi" -> "पहचाने गए संदिग्ध संदेश देखें"
                                    else -> "View detected suspicious messages"
                                },
                                style = MaterialTheme.typography.bodySmall
                            )
                        }

                        Text(
                            text = "›",
                            style = MaterialTheme.typography.headlineMedium
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // ==========================================
                // LANGUAGE SETTINGS
                // ==========================================

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    elevation = CardDefaults.cardElevation(
                        defaultElevation = 3.dp
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp)
                    ) {
                        Text(
                            text = if (language == "Tamil") {
                                "மொழி"
                            } else if (language == "Hindi") {
                                "भाषा"
                            } else {
                                "Language"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = if (language == "Tamil") {
                                "பயன்பாட்டின் மொழியைத் தேர்ந்தெடுக்கவும்"
                            } else if (language == "Hindi") {
                                "अपनी पसंदीदा भाषा चुनें"
                            } else {
                                "Choose your preferred language"
                            },
                            style = MaterialTheme.typography.bodyMedium
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        // ENGLISH

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = language == "English",
                                onClick = {
                                    onLanguageSelected("English")
                                }
                            )

                            Spacer(modifier = Modifier.width(8.dp))

                            Text(
                                text = "English",
                                style = MaterialTheme.typography.bodyLarge
                            )
                        }

                        // TAMIL

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = language == "Tamil",
                                onClick = {
                                    onLanguageSelected("Tamil")
                                }
                            )

                            Spacer(modifier = Modifier.width(8.dp))

                            Text(
                                text = "தமிழ்",
                                style = MaterialTheme.typography.bodyLarge
                            )
                        }

                        // HINDI

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = language == "Hindi",
                                onClick = {
                                    onLanguageSelected("Hindi")
                                }
                            )

                            Spacer(modifier = Modifier.width(8.dp))

                            Text(
                                text = "हिन्दी",
                                style = MaterialTheme.typography.bodyLarge
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // ==========================================
                // APP DESCRIPTION
                // ==========================================

                Text(
                    text = if (language == "Tamil") {
                        "NammaSafe பின்னணியில் SMS-களை கண்காணித்து, சந்தேகமான மற்றும் மோசடி செய்திகளுக்கு எச்சரிக்கை வழங்கும்."
                    } else if (language == "Hindi") {
                        "NammaSafe पृष्ठभूमि में आने वाले SMS की निगरानी करता है और संदिग्ध तथा धोखाधड़ी वाले संदेशों के बारे में चेतावनी देता है।"
                    } else {
                        "NammaSafe continuously monitors incoming SMS messages in the background and warns you about suspicious and scam messages."
                    },
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}
