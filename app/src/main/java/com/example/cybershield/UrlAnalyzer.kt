package com.example.cybershield

class UrlAnalyzer {

    fun analyzeUrl(url: String): UrlResult {

        val text = url.lowercase().trim()

        var score = 0
        val reasons = mutableListOf<String>()

        // HTTP instead of HTTPS
        if (text.startsWith("http://")) {
            score += 20
            reasons.add("Website does not use HTTPS")
        }

        // URL shorteners
        val shortenerDomains = listOf(
            "bit.ly",
            "tinyurl.com",
            "t.co",
            "is.gd",
            "cutt.ly"
        )

        if (shortenerDomains.any { text.contains(it) }) {
            score += 25
            reasons.add("URL shortener detected")
        }

        // Common banking/government impersonation words
        val sensitiveWords = listOf(
            "sbi",
            "bank",
            "upi",
            "kyc",
            "income-tax",
            "incometax",
            "aadhaar",
            "gov"
        )

        val containsSensitiveWord =
            sensitiveWords.any { text.contains(it) }

        if (containsSensitiveWord) {
            score += 10
            reasons.add("Banking or government-related keyword detected")
        }

        // Suspicious words commonly used in phishing URLs
        val suspiciousWords = listOf(
            "verify",
            "verification",
            "secure",
            "update",
            "login",
            "account",
            "claim",
            "reward",
            "kyc"
        )

        val suspiciousWordFound =
            suspiciousWords.any { text.contains(it) }

        if (suspiciousWordFound) {
            score += 15
            reasons.add("Suspicious verification or account-related URL")
        }

        // Excessive hyphens can indicate an impersonation-style domain
        if (text.count { it == '-' } >= 2) {
            score += 10
            reasons.add("Unusual domain structure detected")
        }

        // IP address used instead of a normal domain name
        val ipPattern =
            Regex("""https?://\d{1,3}(\.\d{1,3}){3}""")

        if (ipPattern.containsMatchIn(text)) {
            score += 30
            reasons.add("URL uses an IP address instead of a domain name")
        }

        return UrlResult(
            score = score,
            reasons = reasons
        )
    }
}