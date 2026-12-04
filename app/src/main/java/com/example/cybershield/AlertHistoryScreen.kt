
package com.example.cybershield

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun AlertHistoryScreen(
    language: String,
    onBack: () -> Unit
) {

    val context = androidx.compose.ui.platform.LocalContext.current

    var alertHistory by remember {
        mutableStateOf(
            AlertHistoryManager.getAlerts(context)
        )
    }

    var showClearConfirmation by remember {
        mutableStateOf(false)
    }

    // =========================================
    // CLEAR ALL CONFIRMATION DIALOG
    // =========================================

    if (showClearConfirmation) {

        AlertDialog(

            onDismissRequest = {
                showClearConfirmation = false
            },

            title = {
                Text(
                    text = when (language) {
                        "Tamil" -> "அனைத்து எச்சரிக்கைகளையும் நீக்கவா?"
                        "Hindi" -> "सभी अलर्ट हटाएँ?"
                        else -> "Clear all alert history?"
                    }
                )
            },

            text = {
                Text(
                    text = when (language) {
                        "Tamil" -> "சேமிக்கப்பட்ட அனைத்து எச்சரிக்கைகளும் நிரந்தரமாக நீக்கப்படும்."
                        "Hindi" -> "सभी सहेजे गए अलर्ट स्थायी रूप से हट जाएँगे।"
                        else -> "All saved alerts will be permanently deleted. This action cannot be undone."
                    }
                )
            },

            confirmButton = {

                TextButton(
                    onClick = {

                        AlertHistoryManager.clearAll(context)

                        alertHistory = emptyList()

                        showClearConfirmation = false
                    }
                ) {
                    Text(
                        text = when (language) {
                            "Tamil" -> "நீக்கு"
                            "Hindi" -> "हटाएँ"
                            else -> "Clear All"
                        }
                    )
                }
            },

            dismissButton = {

                TextButton(
                    onClick = {
                        showClearConfirmation = false
                    }
                ) {
                    Text(
                        text = when (language) {
                            "Tamil" -> "ரத்துசெய்"
                            "Hindi" -> "रद्द करें"
                            else -> "Cancel"
                        }
                    )
                }
            }
        )
    }

    // =========================================
    // ALERT HISTORY SCREEN
    // =========================================

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {

        // HEADER

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {

            TextButton(
                onClick = onBack
            ) {
                Text(
                    text = when (language) {
                        "Tamil" -> "← திரும்பு"
                        "Hindi" -> "← वापस"
                        else -> "← Back"
                    }
                )
            }

            Text(
                text = when (language) {
                    "Tamil" -> "எச்சரிக்கை வரலாறு"
                    "Hindi" -> "अलर्ट इतिहास"
                    else -> "Alert History"
                },

                style = MaterialTheme.typography.titleLarge,

                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // =====================================
        // HISTORY COUNT AND CLEAR ALL
        // =====================================

        Row(
            modifier = Modifier.fillMaxWidth(),

            horizontalArrangement = Arrangement.SpaceBetween,

            verticalAlignment = Alignment.CenterVertically
        ) {

            Text(
                text = "${alertHistory.size}/500 alerts",

                style = MaterialTheme.typography.bodyMedium
            )

            if (alertHistory.isNotEmpty()) {

                TextButton(
                    onClick = {
                        showClearConfirmation = true
                    }
                ) {
                    Text(
                        text = when (language) {
                            "Tamil" -> "அனைத்தையும் நீக்கு"
                            "Hindi" -> "सभी हटाएँ"
                            else -> "Clear All"
                        }
                    )
                }
            }
        }

        // =====================================
        // EMPTY HISTORY
        // =====================================

        if (alertHistory.isEmpty()) {

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = when (language) {
                    "Tamil" -> "சேமிக்கப்பட்ட எச்சரிக்கைகள் இல்லை."
                    "Hindi" -> "कोई सहेजे गए अलर्ट नहीं हैं।"
                    else -> "No saved alerts yet."
                },

                style = MaterialTheme.typography.bodyMedium
            )

        } else {

            // =================================
            // DISPLAY SAVED ALERTS
            // =================================

            alertHistory.forEach { alert ->

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp),

                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {

                    Column(
                        modifier = Modifier.padding(14.dp)
                    ) {

                        // RISK LEVEL

                        val riskLabel = when (alert.riskLevel) {
                            "RED" -> "🔴 RED"
                            "YELLOW" -> "🟡 YELLOW"
                            else -> alert.riskLevel
                        }

                        Text(
                            text = "$riskLabel • ${alert.score}/100",

                            style = MaterialTheme.typography.titleSmall,

                            fontWeight = FontWeight.Bold
                        )

                        Spacer(modifier = Modifier.height(5.dp))

                        // SENDER

                        Text(
                            text = "Sender: ${alert.sender}",

                            fontWeight = FontWeight.SemiBold
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        // TIMESTAMP

                        Text(
                            text = SimpleDateFormat(
                                "dd MMM yyyy, hh:mm a",
                                Locale.getDefault()
                            ).format(Date(alert.timestamp)),

                            style = MaterialTheme.typography.bodySmall
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        // SMS MESSAGE

                        Text(
                            text = alert.message
                        )

                        // =================================
                        // DETECTION REASONS
                        // =================================

                        if (alert.reasons.isNotEmpty()) {

                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                text = when (language) {
                                    "Tamil" -> "கண்டறிந்த காரணங்கள்:"
                                    "Hindi" -> "पहचान के कारण:"
                                    else -> "Detection reasons:"
                                },

                                fontWeight = FontWeight.SemiBold
                            )

                            alert.reasons.take(5).forEach { reason ->

                                Text(
                                    text = "• " + LanguageHelper.reason(
                                        reason,
                                        language
                                    ),

                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // =================================
                        // DELETE INDIVIDUAL ALERT
                        // =================================

                        TextButton(
                            onClick = {

                                AlertHistoryManager.deleteAlert(
                                    context,
                                    alert.id
                                )

                                alertHistory =
                                    AlertHistoryManager.getAlerts(context)
                            }
                        ) {

                            Text(
                                text = when (language) {
                                    "Tamil" -> "இந்த எச்சரிக்கையை நீக்கு"
                                    "Hindi" -> "यह अलर्ट हटाएँ"
                                    else -> "Delete This Alert"
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
