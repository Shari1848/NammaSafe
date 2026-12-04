package com.example.cybershield

/** Offline phrase catalogue. Matches are indicators, not proof that a message is fraudulent. */
object ScamKnowledgeBase {
    data class Entry(val phrase: String, val category: String, val reason: String)

    val entries = listOf(
        Entry("share your otp", "OTP theft", "Offline scam pattern: request to share an OTP"),
        Entry("send otp", "OTP theft", "Offline scam pattern: request to send an OTP"),
        Entry("tell me the otp", "OTP theft", "Offline scam pattern: request to disclose an OTP"),
        Entry("verify your kyc", "KYC phishing", "Offline scam pattern: KYC verification request"),
        Entry("kyc will expire", "KYC phishing", "Offline scam pattern: KYC expiry threat"),
        Entry("update kyc immediately", "KYC phishing", "Offline scam pattern: urgent KYC update"),
        Entry("account will be blocked", "Account threat", "Offline scam pattern: account blocking threat"),
        Entry("account suspended", "Account threat", "Offline scam pattern: account suspension threat"),
        Entry("account will be closed", "Account threat", "Offline scam pattern: account closure threat"),
        Entry("click link to reactivate", "Phishing", "Offline scam pattern: link-based account reactivation"),
        Entry("click here to claim", "Prize scam", "Offline scam pattern: claim link"),
        Entry("you have won a prize", "Prize scam", "Offline scam pattern: unexpected prize claim"),
        Entry("claim your reward", "Prize scam", "Offline scam pattern: reward claim"),
        Entry("lottery winner", "Prize scam", "Offline scam pattern: lottery claim"),
        Entry("pay processing fee", "Advance fee", "Offline scam pattern: advance processing fee"),
        Entry("pay registration fee", "Advance fee", "Offline scam pattern: advance registration fee"),
        Entry("loan approved", "Loan scam", "Offline scam pattern: unsolicited loan approval"),
        Entry("instant loan", "Loan scam", "Offline scam pattern: instant loan offer"),
        Entry("no credit check loan", "Loan scam", "Offline scam pattern: unusual loan promise"),
        Entry("send money to unlock", "Payment scam", "Offline scam pattern: payment to unlock an account or reward"),
        Entry("refund is pending", "Refund scam", "Offline scam pattern: unexpected refund message"),
        Entry("receive cashback", "Cashback scam", "Offline scam pattern: unsolicited cashback offer"),
        Entry("electricity connection will be disconnected", "Utility scam", "Offline scam pattern: utility disconnection threat"),
        Entry("electricity bill unpaid", "Utility scam", "Offline scam pattern: unpaid utility bill threat"),
        Entry("sim card will be blocked", "Telecom scam", "Offline scam pattern: SIM blocking threat"),
        Entry("update your pan card", "Identity phishing", "Offline scam pattern: PAN update request"),
        Entry("aadhaar will be suspended", "Identity phishing", "Offline scam pattern: Aadhaar suspension threat"),
        Entry("customs parcel held", "Delivery scam", "Offline scam pattern: parcel held by customs"),
        Entry("pay delivery fee", "Delivery scam", "Offline scam pattern: unexpected delivery fee"),
        Entry("parcel could not be delivered", "Delivery scam", "Offline scam pattern: delivery issue link"),
        Entry("police case registered", "Impersonation", "Offline scam pattern: law-enforcement intimidation"),
        Entry("digital arrest", "Impersonation", "Offline scam pattern: digital-arrest intimidation"),
        Entry("do not tell anyone", "Coercion", "Offline scam pattern: secrecy pressure"),
        Entry("keep this confidential", "Coercion", "Offline scam pattern: secrecy pressure"),
        Entry("install this apk", "Malware", "Offline scam pattern: request to install an APK"),
        Entry("download this application", "Malware", "Offline scam pattern: unsolicited app installation"),
        Entry("screen sharing app", "Remote access", "Offline scam pattern: screen-sharing request"),
        Entry("anydesk", "Remote access", "Remote-access tool mentioned in message"),
        Entry("teamviewer", "Remote access", "Remote-access tool mentioned in message"),
        Entry("upi pin", "UPI fraud", "UPI PIN mentioned in a message"),
        Entry("enter your upi pin", "UPI fraud", "Offline scam pattern: request to enter UPI PIN"),
        Entry("collect request", "UPI fraud", "UPI collect request mentioned"),
        Entry("scan qr to receive", "UPI fraud", "Offline scam pattern: QR code claim to receive money"),
        Entry("refund your payment", "Refund scam", "Offline scam pattern: payment refund lure"),
        Entry("job offer registration fee", "Job scam", "Offline scam pattern: job registration fee"),
        Entry("work from home daily income", "Job scam", "Offline scam pattern: unrealistic work-from-home income"),
        Entry("investment guaranteed returns", "Investment scam", "Offline scam pattern: guaranteed investment returns"),
        Entry("double your money", "Investment scam", "Offline scam pattern: unrealistic money-doubling promise"),
        Entry("crypto profit guaranteed", "Investment scam", "Offline scam pattern: guaranteed crypto profit"),
        Entry("bank details required", "Credential theft", "Offline scam pattern: request for bank details"),
        Entry("card details required", "Credential theft", "Offline scam pattern: request for card details"),
        Entry("cvv number", "Credential theft", "CVV mentioned in message"),
        Entry("password expired", "Credential theft", "Offline scam pattern: password expiry lure"),
        Entry("reset password using this link", "Credential theft", "Offline scam pattern: password reset link"),
        Entry("तुरंत ओटीपी भेजें", "OTP theft", "हिंदी पैटर्न: ओटीपी साझा करने का अनुरोध"),
        Entry("अपना ओटीपी बताएं", "OTP theft", "हिंदी पैटर्न: ओटीपी बताने का अनुरोध"),
        Entry("केवाईसी अपडेट करें", "KYC phishing", "हिंदी पैटर्न: केवाईसी अपडेट अनुरोध"),
        Entry("खाता बंद कर दिया जाएगा", "Account threat", "हिंदी पैटर्न: खाता बंद करने की धमकी"),
        Entry("खाता ब्लॉक हो जाएगा", "Account threat", "हिंदी पैटर्न: खाता ब्लॉक करने की धमकी"),
        Entry("इनाम जीत गए हैं", "Prize scam", "हिंदी पैटर्न: अप्रत्याशित इनाम का दावा"),
        Entry("लिंक पर क्लिक करें", "Phishing", "हिंदी पैटर्न: लिंक पर क्लिक करने का आग्रह"),
        Entry("पैसे ट्रांसफर करें", "Payment scam", "हिंदी पैटर्न: पैसे ट्रांसफर करने का अनुरोध"),
        Entry("बिजली कनेक्शन काट दिया जाएगा", "Utility scam", "हिंदी पैटर्न: बिजली कनेक्शन काटने की धमकी"),
        Entry("आपका सिम बंद हो जाएगा", "Telecom scam", "हिंदी पैटर्न: सिम बंद करने की धमकी"),
        Entry("नौकरी पाने के लिए शुल्क दें", "Job scam", "हिंदी पैटर्न: नौकरी के लिए शुल्क मांगना")
    )

    fun findMatches(normalizedMessage: String): List<Entry> =
        entries.filter { normalizedMessage.contains(normalize(it.phrase)) }

    fun normalize(value: String): String = value.lowercase().replace(Regex("\\s+"), " ").trim()
}
