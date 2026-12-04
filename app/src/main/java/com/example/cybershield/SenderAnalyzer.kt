package com.example.cybershield

import android.content.Context
import java.util.Locale

data class SenderResult(
    val score: Int,
    val reasons: List<String>,
    val status: String
)

/** Local heuristic only. It cannot cryptographically authenticate an SMS sender. */
object SenderAnalyzer {
    private val brandTokens = listOf("SBI", "HDFC", "ICICI", "AXIS", "KOTAK", "PAYTM", "PHONEPE", "UIDAI", "AIRTEL", "JIO")
    private val suspiciousTokens = listOf("VERIFY", "UPDATE", "WINNER", "REWARD", "CLAIM", "KYC", "SUPPORT", "SECURE", "ALERT")

    fun normalize(sender: String): String = sender.trim().uppercase(Locale.ROOT).replace(" ", "")

    fun analyze(context: Context, sender: String): SenderResult {
        val normalized = normalize(sender)
        if (normalized.isBlank()) return SenderResult(0, listOf("Sender address unavailable"), "Sender could not be identified")

        val trusted = context.getSharedPreferences("NammaSafeTrustedSenders", Context.MODE_PRIVATE)
            .getStringSet("trusted", emptySet()) ?: emptySet()
        if (trusted.any { normalize(it) == normalized }) {
            return SenderResult(0, listOf("Sender matches your locally saved trusted-sender list"), "Locally trusted by you; not carrier-authenticated")
        }

        val reasons = mutableListOf<String>()
        var score = 0
        if (suspiciousTokens.any { normalized.contains(it) }) {
            score += 10
            reasons += "Sender ID contains a common urgency or verification term"
        }
        if (brandTokens.any { normalized.contains(it) }) {
            score += 8
            reasons += "Brand-like sender ID detected; sender identity is not independently verified"
        }
        if (normalized.matches(Regex("[A-Z]{2,8}-?[0-9]{2,4}"))) {
            reasons += "Alphanumeric sender ID; identity is not independently verified"
        } else if (normalized.matches(Regex("\\+?[0-9]{8,15}"))) {
            reasons += "Numeric sender; identity is not independently verified"
        }
        if (reasons.isEmpty()) reasons += "Sender is not in your local trusted-sender list"
        return SenderResult(score.coerceAtMost(18), reasons.distinct(), "Not in your local trusted-sender list; not independently verified")
    }

    fun addTrustedSender(context: Context, sender: String) {
        val normalized = normalize(sender)
        if (normalized.isBlank()) return
        val prefs = context.getSharedPreferences("NammaSafeTrustedSenders", Context.MODE_PRIVATE)
        val values = (prefs.getStringSet("trusted", emptySet()) ?: emptySet()).toMutableSet()
        values.add(normalized)
        prefs.edit().putStringSet("trusted", values).apply()
    }
}
