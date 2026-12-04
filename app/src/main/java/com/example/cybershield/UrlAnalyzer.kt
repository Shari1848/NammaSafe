package com.example.cybershield

import java.net.URI

class UrlAnalyzer {
    private val urlRegex = Regex("(?i)(https?://[^\\s<>]+|www\\.[^\\s<>]+)")
    private val shortenerDomains = setOf("bit.ly", "tinyurl.com", "t.co", "is.gd", "cutt.ly", "rb.gy", "shorturl.at")
    private val suspiciousWords = listOf("verify", "verification", "secure", "update", "login", "account", "claim", "reward", "kyc", "wallet", "password")

    fun extractUrls(message: String): List<String> = urlRegex.findAll(message)
        .map { it.value.trimEnd('.', ',', ')', ']', '}', '!', '?', ';', ':') }
        .distinct().take(10).toList()

    fun analyzeMessageUrls(message: String): UrlResult {
        val urls = extractUrls(message)
        if (urls.isEmpty()) return UrlResult(0, emptyList(), emptyList())
        val allReasons = mutableListOf<String>()
        var total = 0
        urls.forEach { url ->
            val result = analyzeUrl(url)
            total += result.score
            allReasons += result.reasons
        }
        if (urls.size > 1) allReasons += "Multiple links detected in one message"
        return UrlResult(total.coerceAtMost(35), allReasons.distinct(), urls)
    }

    fun analyzeUrl(rawUrl: String): UrlResult {
        val candidate = rawUrl.trim().let { if (it.startsWith("www.", true)) "https://$it" else it }
        val reasons = mutableListOf<String>()
        var score = 0
        val uri = try { URI(candidate) } catch (_: Exception) { null }
        val host = uri?.host?.lowercase()?.removePrefix("www.").orEmpty()
        if (uri == null || host.isBlank()) {
            return UrlResult(12, listOf("URL could not be parsed reliably"), listOf(rawUrl))
        }
        if (uri.scheme.equals("http", true)) { score += 15; reasons += "Website does not use HTTPS" }
        if (host in shortenerDomains) { score += 20; reasons += "URL shortener detected" }
        if (host.matches(Regex("\\d{1,3}(\\.\\d{1,3}){3}"))) { score += 25; reasons += "URL uses an IP address instead of a domain name" }
        val hostAndPath = (host + uri.rawPath.orEmpty()).lowercase()
        if (suspiciousWords.any { hostAndPath.contains(it) }) { score += 10; reasons += "Suspicious verification or account-related URL" }
        if (host.count { it == '-' } >= 2) { score += 8; reasons += "Unusual domain structure detected" }
        if (host.length > 35) { score += 5; reasons += "Unusually long domain name" }
        return UrlResult(score.coerceAtMost(35), reasons.distinct(), listOf(rawUrl))
    }
}
