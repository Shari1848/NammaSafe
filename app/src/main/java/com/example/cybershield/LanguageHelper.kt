
package com.example.cybershield

object LanguageHelper {

    fun appName(language: String): String = when (language) {
        "Tamil" -> "நம்மSafe"
        "Hindi" -> "नम्माSafe"
        else -> "NammaSafe"
    }

    fun riskTitle(riskLevel: RiskLevel, language: String): String =
        when (language) {
            "Tamil" -> when (riskLevel) {
                RiskLevel.GREEN -> "🟢 பாதுகாப்பான செய்தி"
                RiskLevel.YELLOW -> "🟡 சந்தேகத்திற்குரிய செய்தி"
                RiskLevel.RED -> "🔴 மோசடி செய்தியாக இருக்கலாம்"
            }
            "Hindi" -> when (riskLevel) {
                RiskLevel.GREEN -> "🟢 सुरक्षित संदेश"
                RiskLevel.YELLOW -> "🟡 संदिग्ध संदेश"
                RiskLevel.RED -> "🔴 संभावित धोखाधड़ी"
            }
            else -> when (riskLevel) {
                RiskLevel.GREEN -> "🟢 SAFE MESSAGE"
                RiskLevel.YELLOW -> "🟡 SUSPICIOUS"
                RiskLevel.RED -> "🔴 LIKELY SCAM"
            }
        }

    fun explanation(riskLevel: RiskLevel, language: String): String =
        when (language) {
            "Tamil" -> when (riskLevel) {
                RiskLevel.GREEN ->
                    "இந்த செய்தியில் முக்கியமான சந்தேகத்திற்குரிய அறிகுறிகள் எதுவும் கண்டறியப்படவில்லை."
                RiskLevel.YELLOW ->
                    "இந்த செய்தியில் சில சந்தேகத்திற்குரிய அறிகுறிகள் கண்டறியப்பட்டுள்ளன. நடவடிக்கை எடுப்பதற்கு முன் அனுப்பியவரை சரிபார்க்கவும்."
                RiskLevel.RED ->
                    "இந்த செய்தி மோசடி செய்தியாக இருக்கலாம். இணைப்புகளை திறக்கவோ, பணம் செலுத்தவோ அல்லது OTP-ஐ பகிரவோ வேண்டாம்."
            }

            "Hindi" -> when (riskLevel) {
                RiskLevel.GREEN ->
                    "इस संदेश में कोई प्रमुख संदिग्ध संकेत नहीं मिला।"
                RiskLevel.YELLOW ->
                    "इस संदेश में कुछ संदिग्ध संकेत मिले हैं। कोई कार्रवाई करने से पहले भेजने वाले की पुष्टि करें।"
                RiskLevel.RED ->
                    "यह संदेश धोखाधड़ी हो सकता है। लिंक न खोलें, भुगतान न करें और OTP साझा न करें।"
            }

            else -> when (riskLevel) {
                RiskLevel.GREEN ->
                    "No major suspicious indicators were detected."
                RiskLevel.YELLOW ->
                    "Some suspicious indicators were detected. Verify the sender before taking any action."
                RiskLevel.RED ->
                    "This message may be a scam. Do not click links, make payments, or share your OTP."
            }
        }

    fun reason(reason: String, language: String): String {

        if (language == "Hindi") {
            return when (reason) {

                "Urgency or pressure detected" ->
                    "तत्काल कार्रवाई का दबाव पाया गया"

                "Threat of account blocking or suspension" ->
                    "खाता बंद या निलंबित करने की धमकी"

                "Banking-related request detected" ->
                    "बैंकिंग से जुड़ा अनुरोध मिला"

                "KYC or identity verification request" ->
                    "KYC या पहचान सत्यापन का अनुरोध"

                "OTP or verification code mentioned" ->
                    "OTP या सत्यापन कोड का उल्लेख"

                "Request to share OTP detected" ->
                    "OTP साझा करने का अनुरोध"

                "Payment or money transfer request" ->
                    "भुगतान या धन हस्तांतरण का अनुरोध"

                "Request to click or open a link" ->
                    "लिंक खोलने या क्लिक करने का अनुरोध"

                "Possible impersonation of an official" ->
                    "किसी अधिकारी की नकल करने की आशंका"

                "Prize or reward claim detected" ->
                    "इनाम या पुरस्कार का दावा"

                "Suspicious loan-related offer" ->
                    "संदिग्ध ऋण प्रस्ताव"

                "Remote access or app installation request detected" ->
                    "रिमोट एक्सेस या ऐप इंस्टॉल करने का अनुरोध"

                "Potential UPI credential or payment manipulation" ->
                    "UPI जानकारी या भुगतान में धोखाधड़ी की आशंका"

                "Intimidation or secrecy pressure detected" ->
                    "डराने या बात गुप्त रखने का दबाव"

                "Link detected in the message" ->
                    "संदेश में लिंक मिला"

                "Multiple links detected in one message" ->
                    "एक संदेश में कई लिंक मिले"

                "URL could not be parsed reliably" ->
                    "URL की सही जाँच नहीं हो सकी"

                "Website does not use HTTPS" ->
                    "वेबसाइट HTTPS का उपयोग नहीं करती"

                "URL shortener detected" ->
                    "छोटा किया गया URL मिला"

                "URL uses an IP address instead of a domain name" ->
                    "URL में डोमेन नाम के बजाय IP पता इस्तेमाल हुआ है"

                "Suspicious verification or account-related URL" ->
                    "सत्यापन या खाते से संबंधित संदिग्ध URL मिला"

                "Unusual domain structure detected" ->
                    "डोमेन की संरचना असामान्य है"

                "Unusually long domain name" ->
                    "डोमेन नाम असामान्य रूप से लंबा है"

                "Sender address unavailable" ->
                    "भेजने वाले का पता उपलब्ध नहीं है"

                "Sender could not be identified" ->
                    "भेजने वाले की पहचान नहीं हो सकी"

                "Sender identity not checked" ->
                    "भेजने वाले की पहचान की जाँच नहीं हुई"

                "Sender identity not independently verified" ->
                    "भेजने वाले की पहचान की स्वतंत्र रूप से पुष्टि नहीं हुई"

                "Sender is not in your local trusted-sender list" ->
                    "भेजने वाला आपकी स्थानीय विश्वसनीय सूची में नहीं है"

                "Sender matches your locally saved trusted-sender list" ->
                    "भेजने वाला आपकी स्थानीय विश्वसनीय सूची में है"

                "Sender ID contains a common urgency or verification term" ->
                    "भेजने वाले की ID में सामान्य जल्दबाजी या सत्यापन वाला शब्द है"

                "Brand-like sender ID detected; sender identity is not independently verified" ->
                    "ब्रांड जैसी भेजने वाले की ID मिली है, लेकिन उसकी पहचान की स्वतंत्र पुष्टि नहीं हुई"

                "Alphanumeric sender ID; identity is not independently verified" ->
                    "भेजने वाले की ID में अक्षर और अंक हैं; पहचान की स्वतंत्र पुष्टि नहीं हुई"

                "Numeric sender; identity is not independently verified" ->
                    "भेजने वाला नंबर के रूप में दिख रहा है; पहचान की स्वतंत्र पुष्टि नहीं हुई"

                "Sender added to local trusted list: $reason" ->
                    "भेजने वाले को स्थानीय विश्वसनीय सूची में जोड़ा गया"

                "No major suspicious indicators detected" ->
                    "कोई प्रमुख संदिग्ध संकेत नहीं मिला"

                "CVV mentioned in message" ->
                    "संदेश में CVV का उल्लेख है"

                "Remote-access tool mentioned in message" ->
                    "संदेश में रिमोट एक्सेस टूल का उल्लेख है"

                "UPI PIN mentioned in a message" ->
                    "संदेश में UPI PIN का उल्लेख है"

                "UPI collect request mentioned" ->
                    "संदेश में UPI कलेक्ट अनुरोध का उल्लेख है"

                "Suspicious verification request" ->
                    "संदिग्ध सत्यापन अनुरोध मिला"

                else -> translateOfflinePattern(reason)
                    ?: reason
            }
        }

        if (language != "Tamil") return reason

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

            else -> reason
        }
    }

    private fun translateOfflinePattern(reason: String): String? {
        if (!reason.startsWith("Offline scam pattern: ")) return null

        val pattern = reason.removePrefix("Offline scam pattern: ")

        return when (pattern) {
            "request to share an OTP",
            "request to send an OTP",
            "request to disclose an OTP" ->
                "OTP साझा करने या बताने का अनुरोध"

            "KYC verification request",
            "KYC expiry threat",
            "urgent KYC update" ->
                "KYC सत्यापन या अपडेट से संबंधित संदिग्ध अनुरोध"

            "account blocking threat",
            "account suspension threat",
            "account closure threat" ->
                "खाता बंद या निलंबित करने की धमकी"

            "link-based account reactivation",
            "claim link" ->
                "संदिग्ध लिंक के माध्यम से कार्रवाई करने का अनुरोध"

            "unexpected prize claim",
            "reward claim",
            "lottery claim" ->
                "अप्रत्याशित इनाम या पुरस्कार का दावा"

            "advance processing fee",
            "advance registration fee" ->
                "अग्रिम शुल्क जमा करने का अनुरोध"

            "unsolicited loan approval",
            "instant loan offer",
            "unusual loan promise" ->
                "बिना माँगे दिए गए संदिग्ध ऋण का प्रस्ताव"

            "payment to unlock an account or reward" ->
                "खाता या इनाम खोलने के लिए भुगतान माँगा गया"

            "unexpected refund message",
            "payment refund lure" ->
                "संदिग्ध रिफंड का संदेश"

            "unsolicited cashback offer" ->
                "बिना माँगा गया कैशबैक ऑफर"

            "utility disconnection threat",
            "unpaid utility bill threat" ->
                "बिजली या उपयोगिता सेवा बंद करने की धमकी"

            "SIM blocking threat" ->
                "SIM कार्ड बंद करने की धमकी"

            "PAN update request",
            "Aadhaar suspension threat" ->
                "PAN या आधार से संबंधित संदिग्ध अनुरोध"

            "parcel held by customs",
            "unexpected delivery fee",
            "delivery issue link" ->
                "पार्सल या डिलीवरी से संबंधित संदिग्ध संदेश"

            "law-enforcement intimidation",
            "digital-arrest intimidation" ->
                "पुलिस या डिजिटल गिरफ्तारी के नाम पर डराने का प्रयास"

            "secrecy pressure" ->
                "बात गुप्त रखने का दबाव"

            "request to install an APK",
            "unsolicited app installation" ->
                "अनजान APK या ऐप इंस्टॉल करने का अनुरोध"

            "screen-sharing request" ->
                "स्क्रीन साझा करने का अनुरोध"

            "request to enter UPI PIN",
            "QR code claim to receive money" ->
                "UPI PIN या QR कोड के माध्यम से भुगतान से जुड़ी धोखाधड़ी की आशंका"

            "job registration fee" ->
                "नौकरी के लिए पंजीकरण शुल्क माँगा गया"

            "unrealistic work-from-home income" ->
                "घर से काम करके अवास्तविक कमाई का वादा"

            "guaranteed investment returns",
            "unrealistic money-doubling promise",
            "guaranteed crypto profit" ->
                "निवेश या क्रिप्टो में निश्चित और अवास्तविक मुनाफे का वादा"

            "request for bank details",
            "request for card details" ->
                "बैंक या कार्ड की गोपनीय जानकारी माँगी गई"

            "password expiry lure",
            "password reset link" ->
                "पासवर्ड समाप्त होने या रीसेट करने के नाम पर संदिग्ध अनुरोध"

            else -> "संदिग्ध ऑफलाइन धोखाधड़ी पैटर्न: $pattern"
        }
    }

    fun voiceWarning(riskLevel: RiskLevel, language: String): String =
        when (language) {
            "Tamil" -> when (riskLevel) {
                RiskLevel.YELLOW ->
                    "எச்சரிக்கை. இந்த செய்தி சந்தேகத்திற்குரியதாக இருக்கலாம். எந்த நடவடிக்கையும் எடுப்பதற்கு முன் அனுப்பியவரை சரிபார்க்கவும்."
                RiskLevel.RED ->
                    "எச்சரிக்கை. இந்த செய்தி மோசடி செய்தியாக இருக்கலாம். சந்தேகத்திற்குரிய இணைப்புகளை திறக்க வேண்டாம். பணம் செலுத்தவோ அல்லது OTP எண்ணை பகிரவோ வேண்டாம்."
                RiskLevel.GREEN -> ""
            }

            "Hindi" -> when (riskLevel) {
                RiskLevel.YELLOW ->
                    "सावधान। यह संदेश संदिग्ध हो सकता है। कोई कार्रवाई करने से पहले भेजने वाले की पुष्टि करें।"
                RiskLevel.RED ->
                    "चेतावनी। यह संदेश धोखाधड़ी हो सकता है। संदिग्ध लिंक न खोलें, भुगतान न करें और OTP साझा न करें।"
                RiskLevel.GREEN -> ""
            }

            else -> when (riskLevel) {
                RiskLevel.YELLOW ->
                    "Caution. This message may be suspicious. Please verify the sender before taking any action."
                RiskLevel.RED ->
                    "Warning. This message may be a scam. Do not click suspicious links, make payments, or share your OTP."
                RiskLevel.GREEN -> ""
            }
        }

    fun protectionStatus(language: String): String = when (language) {
        "Tamil" -> "🟢 பாதுகாப்பு கண்காணிப்பு செயலில்"
        "Hindi" -> "🟢 सुरक्षा सक्रिय है"
        else -> "🟢 PROTECTION ACTIVE"
    }

    fun protectionDescription(language: String): String = when (language) {
        "Tamil" ->
            "சந்தேகத்திற்குரிய SMS-களை நம்மSafe பின்னணியில் கண்காணிக்கும்."
        "Hindi" ->
            "NammaSafe पृष्ठभूमि में आने वाले SMS की संदिग्ध गतिविधियों के लिए निगरानी करता है।"
        else ->
            "NammaSafe monitors incoming SMS for suspicious activity in the background."
    }

    fun tagline(language: String): String = when (language) {
        "Tamil" -> "உங்கள் டிஜிட்டல் பாதுகாப்பு துணை"
        "Hindi" -> "आपका डिजिटल सुरक्षा साथी"
        else -> "Your Digital Safety Companion"
    }
}
