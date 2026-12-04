
package com.example.cybershield

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat

object NotificationHelper {

    private const val CHANNEL_ID = "nammasafe_alerts"
    private const val CHANNEL_NAME = "NammaSafe Scam Alerts"
    private const val EXTRA_ALERT_HISTORY_ID = "alert_history_id"

    fun createNotificationChannel(context: Context) {
        val manager = context.getSystemService(
            Context.NOTIFICATION_SERVICE
        ) as NotificationManager

        val channel = NotificationChannel(
            CHANNEL_ID,
            CHANNEL_NAME,
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "NammaSafe suspicious SMS alerts"
        }

        manager.createNotificationChannel(channel)
    }

    fun showScamNotification(
        context: Context,
        message: String,
        result: ScanResult,
        sender: String = result.sender,
        alertHistoryId: String = ""
    ) {
        createNotificationChannel(context)

        val language = context.getSharedPreferences(
            "CyberShieldPreferences",
            Context.MODE_PRIVATE
        ).getString("language", "English") ?: "English"

        val notificationId =
            (System.currentTimeMillis() and 0x7fffffff).toInt()

        val score = result.score.coerceIn(0, 100)

        val detailsIntent = Intent(
            context,
            MainActivity::class.java
        ).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_CLEAR_TOP

            putExtra("detected_message", message)
            putExtra("detected_sender", sender)
            putExtra("risk_score", score)
            putExtra("risk_level", result.riskLevel.name)
            putExtra("risk_reasons", result.reasons.toTypedArray())
        }

        val detailsPendingIntent = PendingIntent.getActivity(
            context,
            notificationId,
            detailsIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or
                    PendingIntent.FLAG_IMMUTABLE
        )

        fun actionPendingIntent(
            action: String,
            requestOffset: Int
        ): PendingIntent {

            val actionIntent = Intent(
                context,
                AlertActionReceiver::class.java
            ).apply {
                this.action = action

                putExtra(AlertActionReceiver.EXTRA_SENDER, sender)
                putExtra(
                    AlertActionReceiver.EXTRA_NOTIFICATION_ID,
                    notificationId
                )
                putExtra(EXTRA_ALERT_HISTORY_ID, alertHistoryId)
            }

            return PendingIntent.getBroadcast(
                context,
                notificationId + requestOffset,
                actionIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or
                        PendingIntent.FLAG_IMMUTABLE
            )
        }

        val isRed = result.riskLevel == RiskLevel.RED

        val title = when (language) {
            "Tamil" ->
                if (isRed) "🔴 நம்மSafe மோசடி எச்சரிக்கை"
                else "🟡 நம்மSafe சந்தேக எச்சரிக்கை"

            "Hindi" ->
                if (isRed) "🔴 NammaSafe धोखाधड़ी चेतावनी"
                else "🟡 NammaSafe संदिग्ध संदेश"

            else ->
                if (isRed) "🔴 NammaSafe Warning"
                else "🟡 NammaSafe Alert"
        }

        val body = when (language) {
            "Tamil" ->
                if (isRed) "மோசடி இருக்கலாம் — ஆபத்து $score/100"
                else "சந்தேகத்திற்குரிய SMS — ஆபத்து $score/100"

            "Hindi" ->
                if (isRed) "संभावित धोखाधड़ी — जोखिम $score/100"
                else "संदिग्ध SMS — जोखिम $score/100"

            else ->
                if (isRed) "Possible scam detected — Risk $score/100"
                else "Suspicious SMS detected — Risk $score/100"
        }

        val senderLine =
            if (sender.isBlank()) "" else "Sender: $sender"

        val ignoreLabel = when (language) {
            "Hindi" -> "अनदेखा करें"
            "Tamil" -> "புறக்கணிக்கவும்"
            else -> "Ignore"
        }

        val blockLabel = when (language) {
            "Hindi" -> "ब्लॉक करें"
            "Tamil" -> "தடு"
            else -> "Block sender"
        }

        val deleteLabel = when (language) {
            "Hindi" -> "अलर्ट हटाएँ"
            "Tamil" -> "எச்சரிக்கையை நீக்கு"
            else -> "Delete alert"
        }

        val trustLabel = when (language) {
            "Hindi" -> "भेजने वाले पर भरोसा करें"
            "Tamil" -> "அனுப்புநரை நம்பு"
            else -> "Trust sender"
        }

        val notification = NotificationCompat.Builder(
            context,
            CHANNEL_ID
        )
            .setSmallIcon(android.R.drawable.ic_dialog_alert)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(
                NotificationCompat.BigTextStyle()
                    .bigText("$body\n$senderLine\n${result.senderStatus}")
            )
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_MESSAGE)
            .setAutoCancel(true)
            .setContentIntent(detailsPendingIntent)

            .addAction(
                android.R.drawable.ic_menu_close_clear_cancel,
                ignoreLabel,
                actionPendingIntent(
                    AlertActionReceiver.ACTION_IGNORE, 1
                )
            )

            .addAction(
                android.R.drawable.ic_menu_close_clear_cancel,
                blockLabel,
                actionPendingIntent(
                    AlertActionReceiver.ACTION_BLOCK, 2
                )
            )

            .addAction(
                android.R.drawable.ic_menu_delete,
                deleteLabel,
                actionPendingIntent(
                    AlertActionReceiver.ACTION_DELETE, 3
                )
            )

            .addAction(
                android.R.drawable.ic_menu_save,
                trustLabel,
                actionPendingIntent(
                    AlertActionReceiver.ACTION_TRUST, 4
                )
            )

            .build()

        val manager = context.getSystemService(
            Context.NOTIFICATION_SERVICE
        ) as NotificationManager

        manager.notify(notificationId, notification)
    }
}
