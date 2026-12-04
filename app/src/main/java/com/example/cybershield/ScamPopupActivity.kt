
package com.example.cybershield

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

class ScamPopupActivity : Activity() {

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val message = intent.getStringExtra("detected_message").orEmpty()
        val sender = intent.getStringExtra("detected_sender").orEmpty()
        val score = intent.getIntExtra("risk_score", 0).coerceIn(0, 100)
        val riskLevel = intent.getStringExtra("risk_level") ?: "YELLOW"
        val reasons = intent.getStringArrayExtra("risk_reasons") ?: emptyArray()

        val language = getSharedPreferences(
            "CyberShieldPreferences",
            MODE_PRIVATE
        ).getString("language", "English") ?: "English"

        val level = try {
            RiskLevel.valueOf(riskLevel)
        } catch (_: Exception) {
            RiskLevel.YELLOW
        }

        val isRed = level == RiskLevel.RED

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.rgb(245, 246, 248))
        }

        // Header
        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(20), dp(18), dp(20), dp(18))
            setBackgroundColor(Color.WHITE)
        }

        val appTitle = TextView(this).apply {
            text = "🛡 NammaSafe"
            textSize = 22f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.rgb(35, 65, 85))
        }

        header.addView(appTitle)
        root.addView(header)

        // Scrollable details
        val scrollView = ScrollView(this)

        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(16), dp(16), dp(20))
        }

        fun addSectionTitle(value: String) {
            val title = TextView(this).apply {
                text = value
                textSize = 16f
                setTypeface(null, Typeface.BOLD)
                setTextColor(Color.BLACK)
                setPadding(0, dp(14), 0, dp(8))
            }
            content.addView(title)
        }

        fun addBody(value: String, size: Float = 14f) {
            val body = TextView(this).apply {
                text = value
                textSize = size
                setTextColor(Color.DKGRAY)
                setPadding(0, dp(4), 0, dp(5))
            }
            content.addView(body)
        }

        fun addCard(view: LinearLayout) {
            view.background = GradientDrawable().apply {
                setColor(Color.WHITE)
                cornerRadius = dp(12).toFloat()
            }
            view.setPadding(dp(16), dp(14), dp(16), dp(14))

            content.addView(
                view,
                LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply {
                    bottomMargin = dp(12)
                }
            )
        }

        // Protection status
        val statusCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        val statusTitle = when (language) {
            "Tamil" -> "நம்மSafe பாதுகாப்பு நிலை"
            "Hindi" -> "NammaSafe सुरक्षा स्थिति"
            else -> "NammaSafe Protection Status"
        }

        val statusDescription = when (language) {
            "Tamil" -> "உங்கள் SMS பாதுகாப்பு செயல்பாட்டில் உள்ளது"
            "Hindi" -> "आपकी SMS सुरक्षा सक्रिय है"
            else -> "Your SMS protection is active"
        }

        TextView(this).also {
            it.text = statusTitle
            it.textSize = 17f
            it.setTypeface(null, Typeface.BOLD)
            it.setTextColor(Color.BLACK)
            statusCard.addView(it)
        }

        TextView(this).also {
            it.text = "🟢 $statusDescription"
            it.textSize = 13f
            it.setTextColor(Color.rgb(40, 130, 80))
            it.setPadding(0, dp(8), 0, 0)
            statusCard.addView(it)
        }

        addCard(statusCard)

        // Risk summary
        val riskCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        val riskTitle = when (language) {
            "Tamil" -> if (isRed) "🔴 மோசடி எச்சரிக்கை" else "🟡 சந்தேகமான செய்தி"
            "Hindi" -> if (isRed) "🔴 धोखाधड़ी की चेतावनी" else "🟡 संदिग्ध संदेश"
            else -> if (isRed) "🔴 SCAM WARNING" else "🟡 SUSPICIOUS MESSAGE"
        }

        TextView(this).also {
            it.text = riskTitle
            it.textSize = 17f
            it.setTypeface(null, Typeface.BOLD)
            it.setTextColor(
                if (isRed) Color.rgb(190, 35, 35)
                else Color.rgb(180, 135, 0)
            )
            riskCard.addView(it)
        }

        TextView(this).also {
            it.text = when (language) {
                "Tamil" -> "ஆபத்து மதிப்பெண்: $score / 100"
                "Hindi" -> "जोखिम स्कोर: $score / 100"
                else -> "Risk Score: $score / 100"
            }
            it.textSize = 20f
            it.setTypeface(null, Typeface.BOLD)
            it.setTextColor(Color.BLACK)
            it.setPadding(0, dp(12), 0, dp(8))
            riskCard.addView(it)
        }

        addCard(riskCard)

        // Sender information
        if (sender.isNotBlank()) {
            addSectionTitle(
                when (language) {
                    "Tamil" -> "அனுப்புநர்"
                    "Hindi" -> "भेजने वाला"
                    else -> "Sender Information"
                }
            )
            val senderCard = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
            }
            addBody(sender)
            senderCard.addView(
                TextView(this).apply {
                    text = sender
                    textSize = 14f
                    setTextColor(Color.DKGRAY)
                }
            )
            addCard(senderCard)
        }

        // Original message
        addSectionTitle(
            when (language) {
                "Tamil" -> "செய்தி"
                "Hindi" -> "संदेश"
                else -> "Message"
            }
        )

        val messageCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        messageCard.addView(
            TextView(this).apply {
                text = message.ifBlank { "No message content available." }
                textSize = 14f
                setTextColor(Color.DKGRAY)
            }
        )

        addCard(messageCard)

        // Explanation
        addSectionTitle(
            when (language) {
                "Tamil" -> "இந்த செய்தி ஏன் குறிக்கப்பட்டது?"
                "Hindi" -> "इस संदेश को क्यों चिह्नित किया गया?"
                else -> "Why was this message flagged?"
            }
        )

        val reasonCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        if (reasons.isEmpty()) {
            reasonCard.addView(
                TextView(this).apply {
                    text = "No additional detection details available."
                    textSize = 14f
                    setTextColor(Color.DKGRAY)
                }
            )
        } else {
            reasons.forEach { reason ->
                reasonCard.addView(
                    TextView(this).apply {
                        text = "• ${LanguageHelper.reason(reason, language)}"
                        textSize = 14f
                        setTextColor(Color.DKGRAY)
                        setPadding(0, dp(4), 0, dp(4))
                    }
                )
            }
        }

        addCard(reasonCard)

        // Recommended action
        addSectionTitle(
            when (language) {
                "Tamil" -> "பாதுகாப்பு பரிந்துரை"
                "Hindi" -> "सुरक्षा संबंधी सलाह"
                else -> "Recommended Safety Action"
            }
        )

        val recommendation = when {
            isRed -> when (language) {
                "Tamil" -> "இந்த செய்திக்கு பதிலளிக்க வேண்டாம். OTP, PIN, கடவுச்சொல் அல்லது வங்கி விவரங்களைப் பகிர வேண்டாம். எந்த இணைப்பையும் திறக்க வேண்டாம்."
                "Hindi" -> "इस संदेश का जवाब न दें। OTP, PIN, पासवर्ड या बैंक विवरण साझा न करें। किसी भी लिंक को न खोलें।"
                else -> "Do not respond to this message. Never share your OTP, PIN, password or banking details. Avoid opening its links."
            }

            else -> when (language) {
                "Tamil" -> "அனுப்புநரைச் சரிபார்க்கவும். தனிப்பட்ட தகவல்களைப் பகிர்வதற்கு முன் அதிகாரப்பூர்வ வழிகளைப் பயன்படுத்தவும்."
                "Hindi" -> "भेजने वाले की पुष्टि करें। व्यक्तिगत जानकारी साझा करने से पहले आधिकारिक माध्यमों से जांच करें।"
                else -> "Verify the sender independently. Use official channels before sharing personal information or following any payment instructions."
            }
        }

        val recommendationCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        recommendationCard.addView(
            TextView(this).apply {
                text = recommendation
                textSize = 14f
                setTextColor(Color.DKGRAY)
            }
        )

        addCard(recommendationCard)

        // Close button
        val closeButton = Button(this).apply {
            text = when (language) {
                "Tamil" -> "மூடு"
                "Hindi" -> "बंद करें"
                else -> "CLOSE"
            }
            setOnClickListener { finish() }
        }

        content.addView(
            closeButton,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply {
                topMargin = dp(12)
            }
        )

        scrollView.addView(content)
        root.addView(
            scrollView,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        )

        setContentView(root)
    }
}
