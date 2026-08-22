package com.example.cybershield

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat

object NotificationHelper {

    private const val CHANNEL_ID =
        "nammasafe_alerts"

    private const val CHANNEL_NAME =
        "NammaSafe Scam Alerts"


    fun createNotificationChannel(
        context: Context
    ) {

        val manager =
            context.getSystemService(
                Context.NOTIFICATION_SERVICE
            ) as NotificationManager


        val channel =
            NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_HIGH
            )


        channel.description =
            "NammaSafe suspicious SMS alerts"

        manager.createNotificationChannel(
            channel
        )
    }


    fun showScamNotification(
        context: Context,
        message: String,
        result: ScanResult
    ) {

        createNotificationChannel(context)


        // -----------------------------------------
        // Get saved language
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
        // Make sure score is always 0-100
        // -----------------------------------------

        val safeScore =
            result.score.coerceIn(
                0,
                100
            )


        // -----------------------------------------
        // Intent for popup
        // -----------------------------------------

        val popupIntent =
            Intent(
                context,
                ScamPopupActivity::class.java
            ).apply {

                flags =
                    Intent.FLAG_ACTIVITY_NEW_TASK or
                            Intent.FLAG_ACTIVITY_CLEAR_TOP or
                            Intent.FLAG_ACTIVITY_SINGLE_TOP


                putExtra(
                    "detected_message",
                    message
                )

                putExtra(
                    "risk_score",
                    safeScore
                )

                putExtra(
                    "risk_level",
                    result.riskLevel.name
                )

                putExtra(
                    "risk_reasons",
                    result.reasons.toTypedArray()
                )
            }


        // -----------------------------------------
        // Full-screen PendingIntent
        // -----------------------------------------

        val fullScreenPendingIntent =
            PendingIntent.getActivity(
                context,
                System.currentTimeMillis().toInt(),
                popupIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or
                        PendingIntent.FLAG_IMMUTABLE
            )


        // -----------------------------------------
        // Intent for normal notification tap
        // -----------------------------------------

        val detailsIntent =
            Intent(
                context,
                MainActivity::class.java
            ).apply {

                flags =
                    Intent.FLAG_ACTIVITY_NEW_TASK or
                            Intent.FLAG_ACTIVITY_CLEAR_TOP or
                            Intent.FLAG_ACTIVITY_SINGLE_TOP


                putExtra(
                    "detected_message",
                    message
                )

                putExtra(
                    "risk_score",
                    safeScore
                )

                putExtra(
                    "risk_level",
                    result.riskLevel.name
                )

                putExtra(
                    "risk_reasons",
                    result.reasons.toTypedArray()
                )
            }


        val detailsPendingIntent =
            PendingIntent.getActivity(
                context,
                (System.currentTimeMillis() + 1).toInt(),
                detailsIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or
                        PendingIntent.FLAG_IMMUTABLE
            )


        // -----------------------------------------
        // Notification title
        // -----------------------------------------

        val title =
            if (
                result.riskLevel ==
                RiskLevel.RED
            ) {

                if (language == "Tamil") {
                    "🔴 நம்மSafe மோசடி எச்சரிக்கை"
                } else {
                    "🔴 NammaSafe Warning"
                }

            } else {

                if (language == "Tamil") {
                    "🟡 நம்மSafe சந்தேக எச்சரிக்கை"
                } else {
                    "🟡 NammaSafe Alert"
                }
            }


        // -----------------------------------------
        // Notification message
        // -----------------------------------------

        val messageText =
            if (
                result.riskLevel ==
                RiskLevel.RED
            ) {

                if (language == "Tamil") {

                    "மோசடி இருக்கலாம் — ஆபத்து $safeScore/100"

                } else {

                    "Possible scam detected — Risk $safeScore/100"
                }

            } else {

                if (language == "Tamil") {

                    "சந்தேகத்திற்குரிய SMS — ஆபத்து $safeScore/100"

                } else {

                    "Suspicious SMS detected — Risk $safeScore/100"
                }
            }


        // -----------------------------------------
        // Notification
        // -----------------------------------------

        val notification =
            NotificationCompat.Builder(
                context,
                CHANNEL_ID
            )

                .setSmallIcon(
                    android.R.drawable.ic_dialog_alert
                )

                .setContentTitle(
                    title
                )

                .setContentText(
                    messageText
                )

                .setStyle(

                    NotificationCompat
                        .BigTextStyle()
                        .bigText(
                            messageText
                        )
                )

                .setPriority(
                    NotificationCompat.PRIORITY_MAX
                )

                .setCategory(
                    NotificationCompat.CATEGORY_ALARM
                )

                .setAutoCancel(
                    true
                )

                // Normal tap → MainActivity
                .setContentIntent(
                    detailsPendingIntent
                )

                // High-priority alert → Popup
                .setFullScreenIntent(
                    fullScreenPendingIntent,
                    true
                )

                .build()


        // -----------------------------------------
        // Show notification
        // -----------------------------------------

        val manager =
            context.getSystemService(
                Context.NOTIFICATION_SERVICE
            ) as NotificationManager


        manager.notify(
            System.currentTimeMillis().toInt(),
            notification
        )
    }
}