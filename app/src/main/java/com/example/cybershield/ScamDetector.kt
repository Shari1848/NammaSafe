package com.example.cybershield

class ScamDetector {

    fun analyzeMessage(message: String): ScanResult {

        val text = message.lowercase()

        var score = 0

        val reasons = mutableListOf<String>()


        // -----------------------------------------
        // URGENCY / PRESSURE
        // -----------------------------------------

        if (
            text.contains("urgent") ||
            text.contains("immediately") ||
            text.contains("immediate") ||
            text.contains("act now") ||
            text.contains("today") ||
            text.contains("right now")
        ) {

            score += 10

            reasons.add(
                "Urgency or pressure detected"
            )
        }


        // -----------------------------------------
        // ACCOUNT THREAT
        // -----------------------------------------

        if (
            text.contains("account will be blocked") ||
            text.contains("account blocked") ||
            text.contains("account suspended") ||
            text.contains("account will be closed") ||
            text.contains("account closure") ||
            text.contains("blocked today")
        ) {

            score += 20

            reasons.add(
                "Threat of account blocking or suspension"
            )
        }


        // -----------------------------------------
        // BANKING
        // -----------------------------------------

        if (
            text.contains("bank") ||
            text.contains("bank account") ||
            text.contains("credit card") ||
            text.contains("debit card") ||
            text.contains("net banking")
        ) {

            score += 10

            reasons.add(
                "Banking-related request detected"
            )
        }


        // -----------------------------------------
        // KYC
        // -----------------------------------------

        if (
            text.contains("kyc") ||
            text.contains("know your customer") ||
            text.contains("verify your account")
        ) {

            score += 15

            reasons.add(
                "KYC or identity verification request"
            )
        }


        // -----------------------------------------
        // OTP
        // -----------------------------------------

        if (
            text.contains("otp") ||
            text.contains("one time password") ||
            text.contains("verification code")
        ) {

            score += 20

            reasons.add(
                "OTP or verification code mentioned"
            )
        }


        // -----------------------------------------
        // REQUEST TO SHARE OTP
        // -----------------------------------------

        if (
            text.contains("share the otp") ||
            text.contains("share otp") ||
            text.contains("send the otp") ||
            text.contains("tell me the otp") ||
            text.contains("provide the otp")
        ) {

            score += 20

            reasons.add(
                "Request to share OTP detected"
            )
        }


        // -----------------------------------------
        // PAYMENT REQUEST
        // -----------------------------------------

        if (
            text.contains("send money") ||
            text.contains("transfer money") ||
            text.contains("make a payment") ||
            text.contains("pay now") ||
            text.contains("payment required")
        ) {

            score += 20

            reasons.add(
                "Payment or money transfer request"
            )
        }


        // -----------------------------------------
        // SUSPICIOUS LINK
        // -----------------------------------------

        if (
            text.contains("http://") ||
            text.contains("https://") ||
            text.contains("www.")
        ) {

            score += 15

            reasons.add(
                "Link detected in the message"
            )
        }


        // -----------------------------------------
        // CLICK LINK REQUEST
        // -----------------------------------------

        if (
            text.contains("click the link") ||
            text.contains("click here") ||
            text.contains("tap the link") ||
            text.contains("open the link")
        ) {

            score += 15

            reasons.add(
                "Request to click or open a link"
            )
        }


        // -----------------------------------------
        // IMPERSONATION
        // -----------------------------------------

        if (
            text.contains("bank executive") ||
            text.contains("bank officer") ||
            text.contains("customer care") ||
            text.contains("support team") ||
            text.contains("official representative")
        ) {

            score += 15

            reasons.add(
                "Possible impersonation of an official"
            )
        }


        // -----------------------------------------
        // PRIZE / REWARD
        // -----------------------------------------

        if (
            text.contains("you have won") ||
            text.contains("congratulations") ||
            text.contains("lottery") ||
            text.contains("cash prize") ||
            text.contains("reward")
        ) {

            score += 20

            reasons.add(
                "Prize or reward claim detected"
            )
        }


        // -----------------------------------------
        // LOAN SCAM
        // -----------------------------------------

        if (
            text.contains("instant loan") ||
            text.contains("loan approved") ||
            text.contains("loan offer") ||
            text.contains("pre-approved loan")
        ) {

            score += 15

            reasons.add(
                "Suspicious loan-related offer"
            )
        }


        // -----------------------------------------
        // GENERIC SUSPICIOUS WORDS
        // -----------------------------------------

        if (
            text.contains("verify immediately") ||
            text.contains("verification required") ||
            text.contains("update immediately") ||
            text.contains("confirm immediately")
        ) {

            score += 10

            reasons.add(
                "Suspicious verification request"
            )
        }


        // -----------------------------------------
        // REMOVE DUPLICATE REASONS
        // -----------------------------------------

        val uniqueReasons =
            reasons.distinct()


        // -----------------------------------------
        // LIMIT SCORE TO 100
        // -----------------------------------------

        score = score.coerceIn(0, 100)


        // -----------------------------------------
        // DETERMINE RISK LEVEL
        // -----------------------------------------

        val riskLevel = when {

            score >= 70 -> {
                RiskLevel.RED
            }

            score >= 40 -> {
                RiskLevel.YELLOW
            }

            else -> {
                RiskLevel.GREEN
            }
        }


        // -----------------------------------------
        // Safe message with no reasons
        // -----------------------------------------

        val finalReasons =

            if (
                uniqueReasons.isEmpty()
            ) {

                listOf(
                    "No major suspicious indicators detected"
                )

            } else {

                uniqueReasons
            }


        return ScanResult(
            riskLevel = riskLevel,
            score = score,
            reasons = finalReasons
        )
    }
}