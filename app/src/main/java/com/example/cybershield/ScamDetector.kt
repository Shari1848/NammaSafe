package com.example.cybershield

import android.content.Context
import java.text.Normalizer

class ScamDetector(private val context: Context? = null) {
    private val urlAnalyzer = UrlAnalyzer()

    fun analyzeMessage(message: String, sender: String = ""): ScanResult {
        val text = normalizeMessage(message)
        val reasons = mutableListOf<String>()
        var score = 0

        fun add(condition: Boolean, points: Int, reason: String) {
            if (condition) { score += points; reasons += reason }
        }

        add(listOf("urgent", "immediately", "act now", "right now", "तुरंत", "अभी करें").any(text::contains), 10, "Urgency or pressure detected")
        add(listOf("account will be blocked", "account blocked", "account suspended", "खाता बंद कर दिया जाएगा", "खाता ब्लॉक हो जाएगा").any(text::contains), 18, "Threat of account blocking or suspension")
        add(listOf("bank", "bank account", "credit card", "debit card", "net banking", "बैंक खाता").any(text::contains), 8, "Banking-related request detected")
        add(listOf("kyc", "know your customer", "verify your account", "केवाईसी अपडेट करें").any(text::contains), 12, "KYC or identity verification request")
        add(listOf("otp", "one time password", "verification code", "ओटीपी").any(text::contains), 12, "OTP or verification code mentioned")
        add(listOf("share the otp", "share otp", "send the otp", "tell me the otp", "provide the otp", "ओटीपी साझा", "ओटीपी भेजें").any(text::contains), 22, "Request to share OTP detected")
        add(listOf("send money", "transfer money", "make a payment", "pay now", "payment required", "पैसे ट्रांसफर करें").any(text::contains), 16, "Payment or money transfer request")
        add(listOf("click the link", "click here", "tap the link", "open the link", "लिंक पर क्लिक करें").any(text::contains), 10, "Request to click or open a link")
        add(listOf("bank executive", "bank officer", "customer care", "support team", "official representative").any(text::contains), 10, "Possible impersonation of an official")
        add(listOf("you have won", "congratulations", "lottery", "cash prize", "reward", "इनाम जीत गए हैं").any(text::contains), 16, "Prize or reward claim detected")
        add(listOf("instant loan", "loan approved", "loan offer", "pre-approved loan").any(text::contains), 12, "Suspicious loan-related offer")
        add(listOf("install this apk", "download this application", "anydesk", "teamviewer", "screen sharing app").any(text::contains), 18, "Remote access or app installation request detected")
        add(listOf("upi pin", "enter your upi pin", "scan qr to receive", "collect request").any(text::contains), 18, "Potential UPI credential or payment manipulation")
        add(listOf("digital arrest", "police case registered", "do not tell anyone", "keep this confidential").any(text::contains), 18, "Intimidation or secrecy pressure detected")

        val knowledgeMatches = ScamKnowledgeBase.findMatches(text)
        if (knowledgeMatches.isNotEmpty()) {
            score += minOf(knowledgeMatches.size * 5, 20)
            reasons += knowledgeMatches.take(4).map { it.reason }
        }

        val urlResult = urlAnalyzer.analyzeMessageUrls(message)
        if (urlResult.urls.isNotEmpty()) {
            score += 8
            reasons += "Link detected in the message"
            score += urlResult.score
            reasons += urlResult.reasons
        }

        val senderResult = context?.let { SenderAnalyzer.analyze(it, sender) }
        if (senderResult != null) {
            score += senderResult.score
            reasons += senderResult.reasons
        }

        val uniqueReasons = reasons.distinct()
        val finalScore = score.coerceIn(0, 100)
        val level = when {
            finalScore >= 70 -> RiskLevel.RED
            finalScore >= 40 -> RiskLevel.YELLOW
            else -> RiskLevel.GREEN
        }
        return ScanResult(
            riskLevel = level,
            score = finalScore,
            reasons = uniqueReasons.ifEmpty { listOf("No major suspicious indicators detected") },
            sender = sender,
            senderStatus = senderResult?.status ?: "Sender identity not checked"
        )
    }

    private fun normalizeMessage(message: String): String {
        val normalized = Normalizer.normalize(message, Normalizer.Form.NFKC)
        return normalized
            .replace(Regex("[\\u200B-\\u200D\\uFEFF]"), "")
            .replace(Regex("(?i)h\\s*t\\s*t\\s*p\\s*s?"), "http")
            .lowercase()
            .replace(Regex("[\\t\\r\\n]+"), " ")
            .replace(Regex("\\s+"), " ")
            .trim()
    }
}
