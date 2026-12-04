
package com.example.cybershield

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log

class AlertActionReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {

        val sender = intent.getStringExtra(EXTRA_SENDER).orEmpty()

        val alertHistoryId = intent.getStringExtra(
            EXTRA_ALERT_HISTORY_ID
        ).orEmpty()

        when (intent.action) {

            ACTION_BLOCK -> {
                SenderBlocklist.block(context, sender)

                Log.i(
                    "NammaSafeAction",
                    "Locally blocked sender: $sender"
                )
            }

            ACTION_IGNORE -> {
                Log.i("NammaSafeAction", "Alert ignored")
            }

            ACTION_TRUST -> {
                SenderAnalyzer.addTrustedSender(context, sender)

                Log.i(
                    "NammaSafeAction",
                    "Sender added to local trusted list: $sender"
                )
            }

            ACTION_DELETE -> {
                if (alertHistoryId.isNotBlank()) {

                    AlertHistoryManager.deleteAlert(
                        context,
                        alertHistoryId
                    )

                    Log.i(
                        "NammaSafeAction",
                        "Deleted alert history item: $alertHistoryId"
                    )

                } else {
                    Log.w(
                        "NammaSafeAction",
                        "No history ID supplied; nothing deleted"
                    )
                }
            }
        }

        // Dismiss the corresponding notification.
        val manager = context.getSystemService(
            Context.NOTIFICATION_SERVICE
        ) as android.app.NotificationManager

        val notificationId = intent.getIntExtra(
            EXTRA_NOTIFICATION_ID,
            -1
        )

        if (notificationId != -1) {
            manager.cancel(notificationId)
        }
    }

    companion object {

        const val ACTION_BLOCK =
            "com.example.cybershield.ACTION_BLOCK_SENDER"

        const val ACTION_IGNORE =
            "com.example.cybershield.ACTION_IGNORE_ALERT"

        const val ACTION_DELETE =
            "com.example.cybershield.ACTION_DELETE_ALERT"

        const val ACTION_TRUST =
            "com.example.cybershield.ACTION_TRUST_SENDER"

        const val EXTRA_SENDER = "action_sender"

        const val EXTRA_NOTIFICATION_ID = "notification_id"

        const val EXTRA_ALERT_HISTORY_ID = "alert_history_id"
    }
}
