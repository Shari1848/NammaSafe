package com.example.cybershield

data class ScanResult(
    val riskLevel: RiskLevel,
    val score: Int,
    val reasons: List<String>,
    val sender: String = "",
    val senderStatus: String = "Sender identity not independently verified"
)
