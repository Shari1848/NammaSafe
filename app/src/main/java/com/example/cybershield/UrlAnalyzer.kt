
package com.example.cybershield

import java.net.IDN
import java.net.URI

class UrlAnalyzer {

    private val urlRegex =
        Regex("(?i)(https?://[^\\s<>]+|www\\.[^\\s<>]+)")

    private val shortenerDomains = setOf(
        "bit.ly",
        "tinyurl.com",
        "t.co",
        "is.gd",
        "cutt.ly",
        "rb.gy",
        "shorturl.at",
        "ow.ly",
        "buff.ly",
        "rebrand.ly",
        "tiny.cc",
        "short.io",
        "soo.gd",
        "s.id",
        "v.gd",
        "lnkd.in",
        "clck.ru"
    )

    private val suspiciousWords = listOf(
        "verify",
        "verification",
        "secure",
        "update",
        "login",
        "account",
        "claim",
        "reward",
        "kyc",
        "wallet",
        "password",
        "banking",
        "signin",
        "authenticate",
        "confirm",
        "suspend",
        "unlock"
    )

    fun extractUrls(message: String): List<String> =
        urlRegex.findAll(message)
            .map {
                it.value.trimEnd(
                    '.', ',', ')', ']', '}', '!', '?', ';', ':'
                )
            }
            .distinct()
            .take(10)
            .toList()

    fun analyzeMessageUrls(message: String): UrlResult {

        val urls = extractUrls(message)

        if (urls.isEmpty()) {
            return UrlResult(0, emptyList(), emptyList())
        }

        val allReasons = mutableListOf<String>()
        var total = 0

        urls.forEach { url ->
            val result = analyzeUrl(url)
            total += result.score
            allReasons += result.reasons
        }

        if (urls.size > 1) {
            allReasons += "Multiple links detected in one message"
        }

        return UrlResult(
            score = total.coerceAtMost(35),
            reasons = allReasons.distinct(),
            urls = urls
        )
    }

    fun analyzeUrl(rawUrl: String): UrlResult {

        val candidate = rawUrl.trim().let {
            if (it.startsWith("www.", true)) {
                "https://$it"
            } else {
                it
            }
        }

        val reasons = mutableListOf<String>()
        var score = 0

        val uri = try {
            URI(candidate)
        } catch (_: Exception) {
            null
        }

        if (uri == null) {
            return UrlResult(
                12,
                listOf("URL could not be parsed reliably"),
                listOf(rawUrl)
            )
        }

        val scheme = uri.scheme?.lowercase().orEmpty()

        if (scheme != "http" && scheme != "https") {
            return UrlResult(
                12,
                listOf("URL uses an unsupported or unusual protocol"),
                listOf(rawUrl)
            )
        }

        val authority = uri.rawAuthority

        if (authority.isNullOrBlank()) {
            return UrlResult(
                12,
                listOf("URL does not contain a valid domain"),
                listOf(rawUrl)
            )
        }

        // Detect URLs containing user information before the actual host.
        val hasUserInfo = authority.contains("@")

        if (hasUserInfo) {
            score += 15
            reasons += "URL contains user information before the actual domain"
        }

        // Extract the actual hostname from the authority.
        val authorityWithoutUserInfo = authority.substringAfterLast("@")

        val host = when {
            authorityWithoutUserInfo.startsWith("[") -> {
                authorityWithoutUserInfo
                    .substringAfter("[")
                    .substringBefore("]")
            }

            else -> {
                authorityWithoutUserInfo
                    .substringBeforeLastPort()
            }
        }.trimEnd('.').lowercase()

        if (host.isBlank()) {
            return UrlResult(
                12,
                listOf("URL hostname could not be identified"),
                listOf(rawUrl)
            )
        }

        // Convert Unicode domain names into ASCII representation.
        val asciiHost = try {
            IDN.toASCII(host, IDN.USE_STD3_ASCII_RULES).lowercase()
        } catch (_: Exception) {
            score += 15
            reasons += "Domain contains an invalid internationalized hostname"
            host
        }

        // Detect direct IP address usage.
        if (isIpv4Address(host) || host.contains(":")) {
            score += 25
            reasons += "URL uses an IP address instead of a domain name"
        }

        // Detect internationalized domain names.
        if (host.any { it.code > 127 }) {
            score += 12
            reasons += "URL contains non-ASCII domain characters"
        }

        // Detect Punycode labels.
        if (asciiHost.split(".").any { it.startsWith("xn--") }) {
            score += 15
            reasons += "URL contains a Punycode domain label"
        }

        // Detect domains containing letters from multiple scripts.
        if (hasMixedScripts(host)) {
            score += 15
            reasons += "Domain contains characters from multiple writing systems"
        }

        // Detect known URL shorteners.
        if (asciiHost.removePrefix("www.") in shortenerDomains) {
            score += 20
            reasons += "URL shortener detected"
        }

        // Detect unusual domain structures.
        val labels = asciiHost.split(".")

        if (labels.size >= 6) {
            score += 8
            reasons += "URL contains an unusually deep subdomain structure"
        }

        if (host.count { it == '-' } >= 2) {
            score += 8
            reasons += "Unusual domain structure detected"
        }

        if (asciiHost.length > 35) {
            score += 5
            reasons += "Unusually long domain name"
        }

        // Check individual domain labels.
        if (labels.any {
                it.isBlank() ||
                        it.length > 63 ||
                        it.startsWith("-") ||
                        it.endsWith("-")
            }
        ) {
            score += 12
            reasons += "Domain contains an unusual or invalid label structure"
        }

        // Detect suspicious keywords in the hostname or path.
        val hostAndPath = (
                asciiHost + uri.rawPath.orEmpty()
                ).lowercase()

        if (suspiciousWords.any { hostAndPath.contains(it) }) {
            score += 10
            reasons += "Suspicious verification or account-related URL"
        }

        // Detect non-standard ports.
        val port = uri.port

        if (port != -1 && port !in 1..65535) {
            score += 12
            reasons += "URL contains an invalid network port"
        } else if (
            port != -1 &&
            port != 80 &&
            port != 443
        ) {
            score += 5
            reasons += "URL uses a non-standard network port"
        }

        // HTTPS is preferable, but does not guarantee that a site is safe.
        if (scheme == "http") {
            score += 15
            reasons += "Website does not use HTTPS"
        }

        return UrlResult(
            score = score.coerceAtMost(35),
            reasons = reasons.distinct(),
            urls = listOf(rawUrl)
        )
    }

    private fun String.substringBeforeLastPort(): String {

        val colonIndex = lastIndexOf(':')

        if (colonIndex == -1) return this

        val possiblePort = substring(colonIndex + 1)

        return if (possiblePort.all { it.isDigit() }) {
            substring(0, colonIndex)
        } else {
            this
        }
    }

    private fun isIpv4Address(host: String): Boolean {

        val parts = host.split(".")

        if (parts.size != 4) return false

        return parts.all { part ->
            val number = part.toIntOrNull()
            number != null && number in 0..255
        }
    }

    private fun hasMixedScripts(host: String): Boolean {

        val scripts = mutableSetOf<Character.UnicodeScript>()

        host.codePoints().forEach { codePoint ->

            if (Character.isLetter(codePoint)) {

                val script = Character.UnicodeScript.of(codePoint)

                if (
                    script != Character.UnicodeScript.COMMON &&
                    script != Character.UnicodeScript.INHERITED
                ) {
                    scripts.add(script)
                }
            }
        }

        return scripts.size > 1
    }
}
