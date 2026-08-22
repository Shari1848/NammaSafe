package com.example.cybershield

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.WindowManager
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.ComponentActivity
import androidx.core.content.ContextCompat

class ScamPopupActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // --------------------------------------------------
        // GET INFORMATION FROM SMS RECEIVER
        // --------------------------------------------------

        val message =
            intent.getStringExtra("detected_message") ?: ""

        val riskScore =
            intent.getIntExtra("risk_score", 0)
                .coerceIn(0, 100)

        val riskLevel =
            intent.getStringExtra("risk_level")
                ?: "YELLOW"

        val reasons =
            intent.getStringArrayExtra("risk_reasons")
                ?: emptyArray()


        // --------------------------------------------------
        // GET SAVED LANGUAGE
        // --------------------------------------------------

        val preferences =
            getSharedPreferences(
                "CyberShieldPreferences",
                Context.MODE_PRIVATE
            )

        val language =
            preferences.getString(
                "language",
                "English"
            ) ?: "English"


        // --------------------------------------------------
        // IF OVERLAY PERMISSION IS NOT AVAILABLE
        // --------------------------------------------------

        if (
            !Settings.canDrawOverlays(this)
        ) {

            finish()
            return
        }


        // --------------------------------------------------
        // CREATE MAIN POPUP CONTAINER
        // --------------------------------------------------

        val container =
            LinearLayout(this)

        container.orientation =
            LinearLayout.VERTICAL

        container.setPadding(
            35,
            30,
            35,
            30
        )


        // --------------------------------------------------
        // POPUP BACKGROUND
        // --------------------------------------------------

        val background =
            GradientDrawable()

        background.cornerRadius =
            35f

        background.setColor(
            Color.WHITE
        )

        container.background =
            background


        // --------------------------------------------------
        // APP NAME
        // --------------------------------------------------

        val title =
            TextView(this)

        title.text =
            "🛡️ " +
                    LanguageHelper.appName(
                        language
                    )

        title.textSize =
            23f

        title.setTextColor(
            Color.BLACK
        )

        title.setTypeface(
            null,
            android.graphics.Typeface.BOLD
        )

        title.gravity =
            Gravity.CENTER

        container.addView(
            title
        )


        // --------------------------------------------------
        // WARNING TITLE
        // --------------------------------------------------

        val warningTitle =
            TextView(this)

        warningTitle.text =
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

        warningTitle.textSize =
            21f

        warningTitle.setTextColor(
            Color.BLACK
        )

        warningTitle.setTypeface(
            null,
            android.graphics.Typeface.BOLD
        )

        warningTitle.gravity =
            Gravity.CENTER

        warningTitle.setPadding(
            0,
            20,
            0,
            10
        )

        container.addView(
            warningTitle
        )


        // --------------------------------------------------
        // RISK SCORE
        // --------------------------------------------------

        val scoreText =
            TextView(this)

        scoreText.text =
            if (language == "Tamil") {

                "ஆபத்து மதிப்பெண்: $riskScore / 100"

            } else {

                "Risk Score: $riskScore / 100"
            }

        scoreText.textSize =
            20f

        scoreText.setTextColor(
            Color.BLACK
        )

        scoreText.setTypeface(
            null,
            android.graphics.Typeface.BOLD
        )

        scoreText.gravity =
            Gravity.CENTER

        container.addView(
            scoreText
        )


        // --------------------------------------------------
        // SHORT EXPLANATION
        // --------------------------------------------------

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


        // --------------------------------------------------
        // VIEW DETAILS BUTTON
        // --------------------------------------------------

        val viewDetails =
            Button(this)

        viewDetails.text =
            if (language == "Tamil") {

                "முழு விவரங்களை பார்க்கவும்"

            } else {

                "VIEW DETAILS"
            }

        viewDetails.setOnClickListener {

            val mainIntent =
                Intent(
                    this,
                    MainActivity::class.java
                )

            mainIntent.flags =
                Intent.FLAG_ACTIVITY_CLEAR_TOP or
                        Intent.FLAG_ACTIVITY_SINGLE_TOP

            mainIntent.putExtra(
                "detected_message",
                message
            )

            mainIntent.putExtra(
                "risk_score",
                riskScore
            )

            mainIntent.putExtra(
                "risk_level",
                riskLevel
            )

            mainIntent.putExtra(
                "risk_reasons",
                reasons
            )

            startActivity(
                mainIntent
            )

            finish()
        }

        container.addView(
            viewDetails
        )


        // --------------------------------------------------
        // DISMISS BUTTON
        // --------------------------------------------------

        val dismissButton =
            Button(this)

        dismissButton.text =
            if (language == "Tamil") {

                "மூடவும்"

            } else {

                "DISMISS"
            }

        dismissButton.setOnClickListener {

            finish()
        }

        container.addView(
            dismissButton
        )


        // --------------------------------------------------
        // SET ACTIVITY CONTENT
        // --------------------------------------------------

        setContentView(
            container
        )


        // --------------------------------------------------
        // WINDOW SETTINGS
        // --------------------------------------------------

        val window =
            window

        window.setBackgroundDrawableResource(
            android.R.color.transparent
        )

        val params =
            window.attributes

        params.width =
            WindowManager.LayoutParams.MATCH_PARENT

        params.height =
            WindowManager.LayoutParams.WRAP_CONTENT

        params.gravity =
            Gravity.CENTER

        params.dimAmount =
            0.35f

        window.attributes =
            params

        window.addFlags(
            WindowManager.LayoutParams.FLAG_DIM_BEHIND
        )
    }
}