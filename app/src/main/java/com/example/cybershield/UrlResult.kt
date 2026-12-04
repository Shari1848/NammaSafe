package com.example.cybershield

data class UrlResult(
    val score: Int,
    val reasons: List<String>,
    val urls: List<String> = emptyList()
)
