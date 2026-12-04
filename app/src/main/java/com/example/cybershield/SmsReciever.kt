
package com.example.cybershield

import android.app.KeyguardManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.provider.Telephony
import android.util.Log

class SmsReceiver : BroadcastReceiver() {

    companion object {
        private const val TAG = "NammaSafeSMS"
        private const val PENDING_PREFS = "NammaSafePendingAlert"
    }

    override fun onReceive(context: Context, intent: Intent) {

        if (intent.action != Telephony.Sms.Intents.SMS_RECEIVED_ACTION) {
            return
        }

        val messages = Telephony.Sms.Intents.getMessagesFromIntent(intent)

        if (messages.isEmpty()) return

        val fullMessage = messages.joinToString(separator = "") {
            it.messageBody.orEmpty()
        }

        val sender = messages.firstOrNull()?.originatingAddress.orEmpty()

        if (fullMessage.isBlank()) return

        Log.i(TAG, "SMS received from: $sender")

        // Check locally blocked senders.
        if (SenderBlocklist.isBlocked(context, sender)) {
            Log.i(TAG, "Alert suppressed for locally blocked sender")
            return
        }

        // Analyse the message.
        val result = ScamDetector(context).analyzeMessage(fullMessage, sender)

        Log.i(TAG, "Risk=${result.riskLevel}, score=${result.score}")

        // Do not alert for GREEN messages.
        if (result.riskLevel == RiskLevel.GREEN) return

        // Save suspicious alert and obtain its unique history ID.
        var alertHistoryId = ""

        try {
            alertHistoryId = AlertHistoryManager.saveAlert(
                context = context,
                sender = sender,
                message = fullMessage,
                result = result
            )

            Log.i(TAG, "Alert saved to history: $alertHistoryId")

        } catch (e: Exception) {
            Log.e(TAG, "Could not save alert history", e)
        }

        // Check whether the phone is currently locked.
        val keyguardManager =
            context.getSystemService(Context.KEYGUARD_SERVICE) as KeyguardManager

        val isLocked = keyguardManager.isKeyguardLocked

        Log.i(TAG, "Device locked: $isLocked")

        // If locked, save the alert for the next unlock.
        if (isLocked) {
            savePendingAlert(
                context = context,
                message = fullMessage,
                sender = sender,
                result = result
            )

            Log.i(TAG, "Alert saved. Waiting for device unlock.")
        }

        // Show notification in both cases.
        try {
            NotificationHelper.showScamNotification(
                context = context,
                message = fullMessage,
                result = result,
                sender = sender,
                alertHistoryId = alertHistoryId
            )

        } catch (e: Exception) {
            Log.e(TAG, "Notification error", e)
        }

        // If phone is already unlocked, show popup and voice warning.
        if (!isLocked) {
            showPopupAndVoice(
                context = context,
                message = fullMessage,
                sender = sender,
                result = result
            )
        }
    }

    private fun savePendingAlert(
        context: Context,
        message: String,
        sender: String,
        result: ScanResult
    ) {
        context.getSharedPreferences(
            PENDING_PREFS,
            Context.MODE_PRIVATE
        ).edit()
            .putBoolean("has_pending_alert", true)
            .putString("detected_message", message)
            .putString("detected_sender", sender)
            .putInt("risk_score", result.score)
            .putString("risk_level", result.riskLevel.name)
            .putString("risk_reasons", result.reasons.joinToString("|||"))
            .putLong("timestamp", System.currentTimeMillis())
            .apply()
    }

    private fun showPopupAndVoice(
        context: Context,
        message: String,
        sender: String,
        result: ScanResult
    ) {
        // Start floating popup.
        try {
            val overlayIntent = Intent(
                context,
                ScamOverlayService::class.java
            ).apply {
                putExtra("detected_message", message)
                putExtra("detected_sender", sender)
                putExtra("risk_score", result.score)
                putExtra("risk_level", result.riskLevel.name)
                putExtra("risk_reasons", result.reasons.toTypedArray())
            }

            context.startService(overlayIntent)

            Log.i(TAG, "Floating popup start requested")

        } catch (e: Exception) {
            Log.e(TAG, "Could not start floating popup", e)
        }

        // Play voice warning in saved language.
        try {
            val language = context.getSharedPreferences(
                "CyberShieldPreferences",
                Context.MODE_PRIVATE
            ).getString("language", "English") ?: "English"

            VoiceWarningHelper.speakWarning(
                context = context,
                language = language,
                riskLevel = result.riskLevel
            )

            Log.i(TAG, "Voice warning requested")

        } catch (e: Exception) {
            Log.e(TAG, "Voice warning error", e)
        }
    }
}
