package com.example.cybershield

import android.app.Service
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.IBinder
import android.provider.Settings
import android.view.Gravity
import android.view.WindowManager
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class ScamOverlayService : Service() {

    private var windowManager: WindowManager? = null
    private var overlayView: LinearLayout? = null

    override fun onStartCommand(
        intent: Intent?,
        flags: Int,
        startId: Int
    ): Int {

        val message =
            intent?.getStringExtra("detected_message") ?: ""

        val riskScore =
            intent?.getIntExtra(
                "risk_score",
                0
            )?.coerceIn(0, 100) ?: 0

        val riskLevel =
            intent?.getStringExtra(
                "risk_level"
            ) ?: "YELLOW"

        val reasons =
            intent?.getStringArrayExtra(
                "risk_reasons"
            ) ?: emptyArray()

        showOverlay(
            message = message,
            riskScore = riskScore,
            riskLevel = riskLevel,
            reasons = reasons
        )

        return START_NOT_STICKY
    }

    private fun showOverlay(
        message: String,
        riskScore: Int,
        riskLevel: String,
        reasons: Array<String>
    ) {

        if (!Settings.canDrawOverlays(this)) {
            stopSelf()
            return
        }

        // Remove an existing popup first.
        removeOverlay()

        val preferences =
            getSharedPreferences(
                "CyberShieldPreferences",
                MODE_PRIVATE
            )

        val language =
            preferences.getString(
                "language",
                "English"
            ) ?: "English"

        // -----------------------------------------
        // Main popup
        // -----------------------------------------

        val container =
            LinearLayout(this)

        container.orientation =
            LinearLayout.VERTICAL

        container.setPadding(
            45,
            35,
            45,
            35
        )

        val background =
            GradientDrawable()

        background.setColor(
            Color.WHITE
        )

        background.cornerRadius =
            40f

        container.background =
            background

        // -----------------------------------------
        // App name
        // -----------------------------------------

        val appName =
            TextView(this)

        appName.text =
            "🛡️ " +
                    LanguageHelper.appName(
                        language
                    )

        appName.textSize =
            23f

        appName.setTextColor(
            Color.BLACK
        )

        appName.setTypeface(
            null,
            android.graphics.Typeface.BOLD
        )

        appName.gravity =
            Gravity.CENTER

        container.addView(
            appName
        )

        // -----------------------------------------
        // Warning
        // -----------------------------------------

        val warning =
            TextView(this)

        warning.text =
            if (language == "Tamil") {

                if (riskLevel == "RED") {
                    "🔴 மோசடி எச்சரிக்கை"
                } else {
                    "🟡 சந்தேக எச்சரிக்கை"
                }

            } else {

                if (riskLevel == "RED") {
                    "🔴 SCAM WARNING"
                } else {
                    "🟡 SUSPICIOUS MESSAGE"
                }
            }

        warning.textSize =
            22f

        warning.setTextColor(
            Color.BLACK
        )

        warning.setTypeface(
            null,
            android.graphics.Typeface.BOLD
        )

        warning.gravity =
            Gravity.CENTER

        warning.setPadding(
            0,
            25,
            0,
            15
        )

        container.addView(
            warning
        )

        // -----------------------------------------
        // Risk score
        // -----------------------------------------

        val score =
            TextView(this)

        score.text =
            if (language == "Tamil") {

                "ஆபத்து மதிப்பெண்: $riskScore / 100"

            } else {

                "Risk Score: $riskScore / 100"
            }

        score.textSize =
            21f

        score.setTextColor(
            Color.BLACK
        )

        score.setTypeface(
            null,
            android.graphics.Typeface.BOLD
        )

        score.gravity =
            Gravity.CENTER

        container.addView(
            score
        )

        // -----------------------------------------
        // Explanation
        // -----------------------------------------

        val explanation =
            TextView(this)

        val level =
            try {

                RiskLevel.valueOf(
                    riskLevel
                )

            } catch (
                exception: Exception
            ) {

                RiskLevel.YELLOW
            }

        explanation.text =
            LanguageHelper.explanation(
                level,
                language
            )

        explanation.textSize =
            16f

        explanation.setTextColor(
            Color.DKGRAY
        )

        explanation.gravity =
            Gravity.CENTER

        explanation.setPadding(
            0,
            15,
            0,
            15
        )

        container.addView(
            explanation
        )

        // -----------------------------------------
        // Reasons
        // -----------------------------------------

        if (reasons.isNotEmpty()) {

            val reasonsTitle =
                TextView(this)

            reasonsTitle.text =
                if (language == "Tamil") {

                    "காரணங்கள்:"

                } else {

                    "Why?"

                }

            reasonsTitle.textSize =
                18f

            reasonsTitle.setTypeface(
                null,
                android.graphics.Typeface.BOLD
            )

            container.addView(
                reasonsTitle
            )

            reasons
                .take(3)
                .forEach { reason ->

                    val reasonText =
                        TextView(this)

                    reasonText.text =
                        "• " +
                                LanguageHelper.reason(
                                    reason,
                                    language
                                )

                    reasonText.textSize =
                        15f

                    reasonText.setTextColor(
                        Color.DKGRAY
                    )

                    reasonText.setPadding(
                        0,
                        5,
                        0,
                        5
                    )

                    container.addView(
                        reasonText
                    )
                }
        }

        // -----------------------------------------
        // View details
        // -----------------------------------------

        val viewDetails =
            Button(this)

        viewDetails.text =
            if (language == "Tamil") {

                "முழு விவரங்களை பார்க்கவும்"

            } else {

                "VIEW DETAILS"
            }

        viewDetails.setOnClickListener {

            val intent =
                Intent(
                    this,
                    MainActivity::class.java
                )

            intent.flags =
                Intent.FLAG_ACTIVITY_NEW_TASK or
                        Intent.FLAG_ACTIVITY_CLEAR_TOP

            intent.putExtra(
                "detected_message",
                message
            )

            intent.putExtra(
                "risk_score",
                riskScore
            )

            intent.putExtra(
                "risk_level",
                riskLevel
            )

            intent.putExtra(
                "risk_reasons",
                reasons
            )

            startActivity(intent)

            stopSelf()
        }

        container.addView(
            viewDetails
        )

        // -----------------------------------------
        // Dismiss
        // -----------------------------------------

        val dismiss =
            Button(this)

        dismiss.text =
            if (language == "Tamil") {

                "மூடவும்"

            } else {

                "DISMISS"
            }

        dismiss.setOnClickListener {

            stopSelf()
        }

        container.addView(
            dismiss
        )

        // -----------------------------------------
        // Window Manager
        // -----------------------------------------

        windowManager =
            getSystemService(
                WINDOW_SERVICE
            ) as WindowManager

        overlayView =
            container

        val params =
            WindowManager.LayoutParams(

                WindowManager.LayoutParams.MATCH_PARENT,

                WindowManager.LayoutParams.WRAP_CONTENT,

                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,

                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,

                android.graphics.PixelFormat.TRANSLUCENT
            )

        params.gravity =
            Gravity.CENTER

        params.x = 0
        params.y = 0

        windowManager?.addView(
            container,
            params
        )
    }

    private fun removeOverlay() {

        overlayView?.let {

            try {

                windowManager?.removeView(it)

            } catch (_: Exception) {
            }
        }

        overlayView = null
    }

    override fun onDestroy() {

        removeOverlay()

        super.onDestroy()
    }

    override fun onBind(
        intent: Intent?
    ): IBinder? {

        return null
    }
}