
package com.example.cybershield

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

data class AlertHistoryItem(
    val id: String,
    val sender: String,
    val message: String,
    val score: Int,
    val riskLevel: String,
    val reasons: List<String>,
    val timestamp: Long
)

object AlertHistoryManager {

    private const val PREFS_NAME = "NammaSafeAlertHistory"
    private const val KEY_ALERTS = "alerts_json"
    private const val MAX_ALERTS = 500

    @Synchronized
    fun saveAlert(
        context: Context,
        sender: String,
        message: String,
        result: ScanResult
    ): String {
        val prefs = context.getSharedPreferences(
            PREFS_NAME,
            Context.MODE_PRIVATE
        )

        val alerts = readAlerts(prefs.getString(KEY_ALERTS, null))

        val id = UUID.randomUUID().toString()

        val newAlert = AlertHistoryItem(
            id = id,
            sender = sender,
            message = message,
            score = result.score,
            riskLevel = result.riskLevel.name,
            reasons = result.reasons,
            timestamp = System.currentTimeMillis()
        )

        alerts.add(0, newAlert)

        val limitedAlerts = alerts.take(MAX_ALERTS)
        val jsonArray = JSONArray()

        limitedAlerts.forEach { alert ->
            val json = JSONObject().apply {
                put("id", alert.id)
                put("sender", alert.sender)
                put("message", alert.message)
                put("score", alert.score)
                put("riskLevel", alert.riskLevel)
                put("reasons", JSONArray(alert.reasons))
                put("timestamp", alert.timestamp)
            }
            jsonArray.put(json)
        }

        prefs.edit()
            .putString(KEY_ALERTS, jsonArray.toString())
            .apply()

        return id
    }

    @Synchronized
    fun getAlerts(context: Context): List<AlertHistoryItem> {
        val prefs = context.getSharedPreferences(
            PREFS_NAME,
            Context.MODE_PRIVATE
        )

        return readAlerts(prefs.getString(KEY_ALERTS, null))
    }

    @Synchronized
    fun deleteAlert(context: Context, alertId: String) {
        val prefs = context.getSharedPreferences(
            PREFS_NAME,
            Context.MODE_PRIVATE
        )

        val remaining = getAlerts(context)
            .filterNot { it.id == alertId }

        saveList(prefs, remaining)
    }

    @Synchronized
    fun clearAll(context: Context) {
        val prefs = context.getSharedPreferences(
            PREFS_NAME,
            Context.MODE_PRIVATE
        )

        prefs.edit().clear().apply()
    }

    private fun readAlerts(rawJson: String?): MutableList<AlertHistoryItem> {
        val result = mutableListOf<AlertHistoryItem>()

        if (rawJson.isNullOrBlank()) return result

        return try {
            val array = JSONArray(rawJson)

            for (i in 0 until array.length()) {
                val json = array.getJSONObject(i)
                val reasonsJson = json.optJSONArray("reasons")
                val reasons = mutableListOf<String>()

                if (reasonsJson != null) {
                    for (j in 0 until reasonsJson.length()) {
                        reasons.add(reasonsJson.optString(j))
                    }
                }

                result.add(
                    AlertHistoryItem(
                        id = json.optString("id"),
                        sender = json.optString("sender"),
                        message = json.optString("message"),
                        score = json.optInt("score"),
                        riskLevel = json.optString("riskLevel"),
                        reasons = reasons,
                        timestamp = json.optLong("timestamp")
                    )
                )
            }

            result
        } catch (e: Exception) {
            mutableListOf()
        }
    }

    private fun saveList(
        prefs: android.content.SharedPreferences,
        alerts: List<AlertHistoryItem>
    ) {
        val array = JSONArray()

        alerts.take(MAX_ALERTS).forEach { alert ->
            array.put(
                JSONObject().apply {
                    put("id", alert.id)
                    put("sender", alert.sender)
                    put("message", alert.message)
                    put("score", alert.score)
                    put("riskLevel", alert.riskLevel)
                    put("reasons", JSONArray(alert.reasons))
                    put("timestamp", alert.timestamp)
                }
            )
        }

        prefs.edit()
            .putString(KEY_ALERTS, array.toString())
            .apply()
    }
}
