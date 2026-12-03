package com.example.cybershield

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.provider.Settings
import android.util.Log


class DeviceUnlockReceiver : BroadcastReceiver() {

    companion object {
        private const val TAG = "NammaSafeUnlock"
    }

    override fun onReceive(
        context: Context,
        intent: Intent
    ) {

        Log.d(
            TAG,
            "DeviceUnlockReceiver received: ${intent.action}"
        )


        // ============================================
        // CHECK ACTION
        // ============================================

        if (
            intent.action != Intent.ACTION_USER_PRESENT
        ) {

            Log.d(
                TAG,
                "Ignoring action: ${intent.action}"
            )

            return
        }


        Log.d(
            TAG,
            "USER_PRESENT detected - device unlocked"
        )


        // ============================================
        // GET PENDING ALERT
        // ============================================

        val preferences =
            context.getSharedPreferences(
                "NammaSafePendingAlert",
                Context.MODE_PRIVATE
            )


        val hasPendingAlert =
            preferences.getBoolean(
                "has_pending_alert",
                false
            )


        Log.d(
            TAG,
            "has_pending_alert = $hasPendingAlert"
        )


        if (!hasPendingAlert) {

            Log.d(
                TAG,
                "No pending alert. Nothing to show."
            )

            return
        }


        // ============================================
        // READ ALERT
        // ============================================

        val message =
            preferences.getString(
                "detected_message",
                ""
            ) ?: ""


        val score =
            preferences.getInt(
                "risk_score",
                0
            ).coerceIn(0, 100)


        val riskLevel =
            preferences.getString(
                "risk_level",
                RiskLevel.YELLOW.name
            ) ?: RiskLevel.YELLOW.name


        val reasonsString =
            preferences.getString(
                "risk_reasons",
                ""
            ) ?: ""


        val reasons =
            if (reasonsString.isBlank()) {
                emptyArray()
            } else {
                reasonsString
                    .split("|||")
                    .toTypedArray()
            }


        Log.d(
            TAG,
            "Pending scam alert found"
        )

        Log.d(
            TAG,
            "Message length = ${message.length}"
        )

        Log.d(
            TAG,
            "Risk score = $score/100"
        )

        Log.d(
            TAG,
            "Risk level = $riskLevel"
        )

        Log.d(
            TAG,
            "Reasons count = ${reasons.size}"
        )


        // ============================================
        // CHECK OVERLAY PERMISSION
        // ============================================

        val overlayAllowed =
            Settings.canDrawOverlays(context)


        Log.d(
            TAG,
            "Overlay permission = $overlayAllowed"
        )


        if (!overlayAllowed) {

            Log.e(
                TAG,
                "OVERLAY PERMISSION NOT GRANTED"
            )

            return
        }


        // ============================================
        // START OVERLAY SERVICE
        // ============================================

        val overlayIntent =
            Intent(
                context,
                ScamOverlayService::class.java
            )


        overlayIntent.putExtra(
            "detected_message",
            message
        )


        overlayIntent.putExtra(
            "risk_score",
            score
        )


        overlayIntent.putExtra(
            "risk_level",
            riskLevel
        )


        overlayIntent.putExtra(
            "risk_reasons",
            reasons
        )


        Log.d(
            TAG,
            "Attempting to start ScamOverlayService"
        )


        try {

            context.startForegroundService(
                overlayIntent
            )

            Log.d(
                TAG,
                "ScamOverlayService start requested successfully"
            )

        } catch (e: Exception) {

            Log.e(
                TAG,
                "FAILED TO START ScamOverlayService",
                e
            )

            return
        }


        // ============================================
        // GET LANGUAGE
        // ============================================

        val languagePreferences =
            context.getSharedPreferences(
                "CyberShieldPreferences",
                Context.MODE_PRIVATE
            )


        val language =
            languagePreferences.getString(
                "language",
                "English"
            ) ?: "English"


        Log.d(
            TAG,
            "Saved language = $language"
        )


        // ============================================
        // CONVERT RISK LEVEL
        // ============================================

        val level =
            try {

                RiskLevel.valueOf(
                    riskLevel
                )

            } catch (e: Exception) {

                Log.e(
                    TAG,
                    "Invalid risk level: $riskLevel"
                )

                RiskLevel.YELLOW
            }


        // ============================================
        // VOICE WARNING
        // ============================================

        Log.d(
            TAG,
            "Starting voice warning"
        )


        try {

            VoiceWarningHelper.speakWarning(
                context = context,
                language = language,
                riskLevel = level
            )

            Log.d(
                TAG,
                "Voice warning requested"
            )

        } catch (e: Exception) {

            Log.e(
                TAG,
                "Voice warning failed",
                e
            )
        }


        // ============================================
        // CLEAR PENDING ALERT
        // ============================================

        preferences
            .edit()
            .clear()
            .apply()


        Log.d(
            TAG,
            "Pending alert cleared"
        )
    }
}