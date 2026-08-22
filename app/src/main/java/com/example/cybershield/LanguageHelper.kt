package com.example.cybershield

object LanguageHelper {

    // --------------------------------------------------
    // APP NAME
    // --------------------------------------------------

    fun appName(language: String): String {
        return if (language == "Tamil") {
            "நம்மSafe"
        } else {
            "NammaSafe"
        }
    }


    // --------------------------------------------------
    // RISK TITLE
    // --------------------------------------------------

    fun riskTitle(
        riskLevel: RiskLevel,
        language: String
    ): String {

        return if (language == "Tamil") {

            when (riskLevel) {

                RiskLevel.GREEN ->
                    "🟢 பாதுகாப்பான செய்தி"

                RiskLevel.YELLOW ->
                    "🟡 சந்தேகத்திற்குரிய செய்தி"

                RiskLevel.RED ->
                    "🔴 மோசடி செய்தியாக இருக்கலாம்"
            }

        } else {

            when (riskLevel) {

                RiskLevel.GREEN ->
                    "🟢 SAFE"

                RiskLevel.YELLOW ->
                    "🟡 SUSPICIOUS"

                RiskLevel.RED ->
                    "🔴 LIKELY SCAM"
            }
        }
    }


    // --------------------------------------------------
    // EXPLANATION
    // --------------------------------------------------

    fun explanation(
        riskLevel: RiskLevel,
        language: String
    ): String {

        return if (language == "Tamil") {

            when (riskLevel) {

                RiskLevel.GREEN ->
                    "இந்த செய்தியில் முக்கியமான சந்தேகத்திற்குரிய அறிகுறிகள் எதுவும் கண்டறியப்படவில்லை."

                RiskLevel.YELLOW ->
                    "இந்த செய்தியில் சில சந்தேகத்திற்குரிய அறிகுறிகள் கண்டறியப்பட்டுள்ளன. நடவடிக்கை எடுப்பதற்கு முன் அனுப்பியவரை சரிபார்க்கவும்."

                RiskLevel.RED ->
                    "இந்த செய்தி மோசடி செய்தியாக இருக்கலாம். இணைப்புகளை திறக்கவோ, பணம் செலுத்தவோ அல்லது OTP-ஐ பகிரவோ வேண்டாம்."
            }

        } else {

            when (riskLevel) {

                RiskLevel.GREEN ->
                    "No major suspicious indicators were detected."

                RiskLevel.YELLOW ->
                    "Some suspicious indicators were detected. Verify the sender before taking any action."

                RiskLevel.RED ->
                    "This message may be a scam. Do not click links, make payments, or share your OTP."
            }
        }
    }


    // --------------------------------------------------
    // REASON TRANSLATION
    // --------------------------------------------------

    fun reason(
        reason: String,
        language: String
    ): String {

        if (language != "Tamil") {
            return reason
        }

        return when (reason) {

            "Urgency or pressure detected" ->
                "அவசரப்படுத்தும் அல்லது அழுத்தம் கொடுக்கும் வார்த்தைகள் கண்டறியப்பட்டன"

            "Threat of account blocking or suspension" ->
                "கணக்கு முடக்கப்படும் அல்லது நிறுத்தப்படும் என்ற அச்சுறுத்தல் உள்ளது"

            "Banking-related request detected" ->
                "வங்கி தொடர்பான கோரிக்கை கண்டறியப்பட்டது"

            "KYC or identity verification request" ->
                "KYC அல்லது அடையாள சரிபார்ப்பு கோரிக்கை உள்ளது"

            "OTP or verification code mentioned" ->
                "OTP அல்லது சரிபார்ப்பு குறியீடு குறிப்பிடப்பட்டுள்ளது"

            "Request to share OTP detected" ->
                "OTP-ஐ பகிருமாறு கோரப்பட்டுள்ளது"

            "Payment or money transfer request" ->
                "பணம் செலுத்த அல்லது பணம் மாற்றுமாறு கோரப்பட்டுள்ளது"

            "Link detected in the message" ->
                "செய்தியில் ஒரு இணைப்பு கண்டறியப்பட்டது"

            "Request to click or open a link" ->
                "இணைப்பை திறக்க அல்லது கிளிக் செய்யுமாறு கோரப்பட்டுள்ளது"

            "Possible impersonation of an official" ->
                "அதிகாரப்பூர்வ நபரைப் போல நடிக்கும் முயற்சி இருக்கலாம்"

            "Prize or reward claim detected" ->
                "பரிசு அல்லது வெகுமதி தொடர்பான கோரிக்கை கண்டறியப்பட்டது"

            "Suspicious loan-related offer" ->
                "சந்தேகத்திற்குரிய கடன் சலுகை கண்டறியப்பட்டது"

            "Suspicious verification request" ->
                "சந்தேகத்திற்குரிய சரிபார்ப்பு கோரிக்கை கண்டறியப்பட்டது"

            "No major suspicious indicators detected" ->
                "முக்கியமான சந்தேகத்திற்குரிய அறிகுறிகள் எதுவும் கண்டறியப்படவில்லை"

            else ->
                reason
        }
    }


    // --------------------------------------------------
    // VOICE WARNING
    // --------------------------------------------------

    fun voiceWarning(
        riskLevel: RiskLevel,
        language: String
    ): String {

        return if (language == "Tamil") {

            when (riskLevel) {

                RiskLevel.YELLOW ->
                    "எச்சரிக்கை. இந்த செய்தி சந்தேகத்திற்குரியதாக இருக்கலாம். எந்த நடவடிக்கையும் எடுப்பதற்கு முன் அனுப்பியவரை சரிபார்க்கவும்."

                RiskLevel.RED ->
                    "எச்சரிக்கை. இந்த செய்தி மோசடி செய்தியாக இருக்கலாம். சந்தேகத்திற்குரிய இணைப்புகளை திறக்க வேண்டாம். பணம் செலுத்தவோ அல்லது OTP எண்ணை பகிரவோ வேண்டாம்."

                RiskLevel.GREEN ->
                    ""
            }

        } else {

            when (riskLevel) {

                RiskLevel.YELLOW ->
                    "Caution. This message may be suspicious. Please verify the sender before taking any action."

                RiskLevel.RED ->
                    "Warning. This message may be a scam. Do not click suspicious links, make payments, or share your OTP."

                RiskLevel.GREEN ->
                    ""
            }
        }
    }


    // --------------------------------------------------
    // PROTECTION STATUS
    // --------------------------------------------------

    fun protectionStatus(
        language: String
    ): String {

        return if (language == "Tamil") {

            "🟢 பாதுகாப்பு கண்காணிப்பு செயலில்"

        } else {

            "🟢 PROTECTION ACTIVE"
        }
    }


    // --------------------------------------------------
    // PROTECTION DESCRIPTION
    // --------------------------------------------------

    fun protectionDescription(
        language: String
    ): String {

        return if (language == "Tamil") {

            "சந்தேகத்திற்குரிய SMS-களை நம்மSafe பின்னணியில் கண்காணிக்கும்."

        } else {

            "NammaSafe monitors incoming SMS for suspicious activity in the background."
        }
    }


    // --------------------------------------------------
    // APP TAGLINE
    // --------------------------------------------------

    fun tagline(
        language: String
    ): String {

        return if (language == "Tamil") {

            "உங்கள் டிஜிட்டல் பாதுகாப்பு துணை"

        } else {

            "Your Digital Safety Companion"
        }
    }
}