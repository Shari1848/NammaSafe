package com.example.cybershield

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class UrlAnalyzerTest {

    private val analyzer = UrlAnalyzer()

    @Test
    fun testUrlShortener() {
        val result = analyzer.analyzeUrl("https://bit.ly/test123")

        println("SHORTENER: $result")

        assertTrue(result.reasons.any {
            it.contains("shortener", ignoreCase = true)
        })
    }

    @Test
    fun testIpAddressUrl() {
        val result = analyzer.analyzeUrl("http://192.168.1.10/login")

        println("IP ADDRESS: $result")

        assertTrue(result.reasons.any {
            it.contains("IP address", ignoreCase = true)
        })
    }

    @Test
    fun testUserInformationTrick() {
        val result = analyzer.analyzeUrl(
            "https://trusted-site.com@evil.com/login"
        )

        println("USER INFORMATION: $result")

        assertTrue(result.reasons.any {
            it.contains("user information", ignoreCase = true)
        })
    }

    @Test
    fun testPunycodeDomain() {
        val result = analyzer.analyzeUrl(
            "https://xn--e1afmkfd.xn--p1ai"
        )

        println("PUNYCODE: $result")

        assertTrue(result.reasons.any {
            it.contains("Punycode", ignoreCase = true)
        })
    }

    @Test
    fun testNormalHttpsUrl() {
        val result = analyzer.analyzeUrl(
            "https://www.wikipedia.org"
        )

        println("NORMAL HTTPS: $result")

        assertEquals(0, result.score)
        assertTrue(result.reasons.isEmpty())
    }
}