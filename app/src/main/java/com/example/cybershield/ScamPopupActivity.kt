package com.example.cybershield

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.graphics.Typeface
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

class ScamPopupActivity : Activity() {

    override fun onCreate(
        savedInstanceState: Bundle?
    ) {
        super.onCreate(savedInstanceState)

        // -----------------------------------------
        // Read information sent to this Activity
        // -----------------------------------------

        val message =
            intent.getStringExtra(
                "detected_message"
            ) ?: ""

        val score =
            intent.getIntExtra(
                "risk_score",
                0
            ).coerceIn(0, 100)

        val riskLevel =
            intent.getStringExtra(
                "risk_level"
            ) ?: "YELLOW"

        val reasons =
            intent.getStringArrayExtra(
                "risk_reasons"
            ) ?: emptyArray()


        // -----------------------------------------
        // Main container
        // -----------------------------------------

        val root =
            LinearLayout(this).apply {

                orientation =
                    LinearLayout.VERTICAL

                gravity =
                    Gravity.CENTER

                setPadding(
                    40,
                    40,
                    40,
                    40
                )

                setBackgroundColor(
                    Color.WHITE
                )
            }


        // -----------------------------------------
        // Title
        // -----------------------------------------

        val title =
            TextView(this).apply {

                text =
                    if (
                        riskLevel == "RED"
                    ) {
                        "🔴 NammaSafe Warning"
                    } else {
                        "🟡 NammaSafe Alert"
                    }

                textSize = 24f

                setTypeface(
                    null,
                    Typeface.BOLD
                )

                gravity =
                    Gravity.CENTER

                setTextColor(
                    Color.BLACK
                )
            }

        root.addView(
            title,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        )


        // -----------------------------------------
        // Risk score
        // -----------------------------------------

        val riskText =
            TextView(this).apply {

                text =
                    "Risk Score: $score/100"

                textSize = 19f

                setTypeface(
                    null,
                    Typeface.BOLD
                )

                gravity =
                    Gravity.CENTER

                setTextColor(
                    Color.DKGRAY
                )

                setPadding(
                    0,
                    20,
                    0,
                    20
                )
            }

        root.addView(
            riskText
        )


        // -----------------------------------------
        // Message heading
        // -----------------------------------------

        val messageHeading =
            TextView(this).apply {

                text =
                    "Suspicious Message"

                textSize = 18f

                setTypeface(
                    null,
                    Typeface.BOLD
                )

                setTextColor(
                    Color.BLACK
                )
            }

        root.addView(
            messageHeading
        )


        // -----------------------------------------
        // SMS content
        // -----------------------------------------

        val messageText =
            TextView(this).apply {

                text =
                    if (message.isBlank()) {
                        "No message content available."
                    } else {
                        message
                    }

                textSize = 16f

                setTextColor(
                    Color.DKGRAY
                )

                setPadding(
                    0,
                    12,
                    0,
                    20
                )
            }

        val messageScroll =
            ScrollView(this).apply {

                addView(
                    messageText
                )
            }

        root.addView(
            messageScroll,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        )


        // -----------------------------------------
        // Detection reasons
        // -----------------------------------------

        if (reasons.isNotEmpty()) {

            val reasonHeading =
                TextView(this).apply {

                    text =
                        "Why this message was flagged:"

                    textSize = 17f

                    setTypeface(
                        null,
                        Typeface.BOLD
                    )

                    setTextColor(
                        Color.BLACK
                    )

                    setPadding(
                        0,
                        10,
                        0,
                        8
                    )
                }

            root.addView(
                reasonHeading
            )


            for (reason in reasons) {

                val reasonText =
                    TextView(this).apply {

                        text =
                            "• $reason"

                        textSize = 15f

                        setTextColor(
                            Color.DKGRAY
                        )

                        setPadding(
                            0,
                            4,
                            0,
                            4
                        )
                    }

                root.addView(
                    reasonText
                )
            }
        }


        // -----------------------------------------
        // Close button
        // -----------------------------------------

        val closeButton =
            Button(this).apply {

                text =
                    "Close"

                setOnClickListener {

                    finish()
                }
            }

        root.addView(
            closeButton,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply {

                topMargin = 20
            }
        )


        // -----------------------------------------
        // Display
        // -----------------------------------------

        setContentView(
            root
        )
    }
}