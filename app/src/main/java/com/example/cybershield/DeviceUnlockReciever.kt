
package com.example.cybershield

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.provider.Settings
import android.util.Log

class DeviceUnlockReceiver : BroadcastReceiver() {

    companion object {
        private const val TAG = "NammaSafeUnlock"
        private const val PREFS = "NammaSafePendingAlert"
    }

    override fun onReceive(context: Context, intent: Intent) {

        if (intent.action != Intent.ACTION_USER_PRESENT) return

        Log.i(TAG, "Device unlocked")

        val preferences = context.getSharedPreferences(
            PREFS,
            Context.MODE_PRIVATE
        )

        if (!preferences.getBoolean("has_pending_alert", false)) {
            Log.i(TAG, "No pending alert")
            return
        }

        val message = preferences.getString(
            "detected_message", ""
        ) ?: ""

        val sender = preferences.getString(
            "detected_sender", ""
        ) ?: ""

        val score = preferences.getInt(
            "risk_score", 0
        ).coerceIn(0, 100)

        val riskLevel = preferences.getString(
            "risk_level", RiskLevel.YELLOW.name
        ) ?: RiskLevel.YELLOW.name

        val reasonsString = preferences.getString(
            "risk_reasons", ""
        ) ?: ""

        val reasons = if (reasonsString.isBlank()) {
            emptyArray()
        } else {
            reasonsString.split("|||").toTypedArray()
        }

        if (message.isBlank()) {
            Log.e(TAG, "Pending alert has no message")
            preferences.edit().clear().apply()
            return
        }

        if (!Settings.canDrawOverlays(context)) {
            Log.e(TAG, "Overlay permission not granted")
            return
        }

        val level = try {
            RiskLevel.valueOf(riskLevel)
        } catch (e: IllegalArgumentException) {
            RiskLevel.YELLOW
        }

        // Start the ordinary overlay service.
        // Do not use startForegroundService() because
        // ScamOverlayService does not implement a foreground
        // notification lifecycle.
        try {
            val overlayIntent = Intent(
                context,
                ScamOverlayService::class.java
            ).apply {
                putExtra("detected_message", message)
                putExtra("detected_sender", sender)
                putExtra("risk_score", score)
                putExtra("risk_level", level.name)
                putExtra("risk_reasons", reasons)
            }

            context.startService(overlayIntent)

            Log.i(TAG, "Overlay service start requested")

        } catch (e: Exception) {
            Log.e(TAG, "Could not start overlay service", e)
            return
        }

        // Play the voice warning.
        val language = context.getSharedPreferences(
            "CyberShieldPreferences",
            Context.MODE_PRIVATE
        ).getString("language", "English") ?: "English"

        try {
            VoiceWarningHelper.speakWarning(
                context = context,
                language = language,
                riskLevel = level
            )

            Log.i(TAG, "Voice warning requested")

        } catch (e: Exception) {
            Log.e(TAG, "Voice warning failed", e)
        }

        // Clear the pending alert after processing.
        preferences.edit().clear().apply()

        Log.i(TAG, "Pending alert processed")
    }
}
