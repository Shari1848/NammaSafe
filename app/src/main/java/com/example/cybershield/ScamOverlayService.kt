package com.example.cybershield

import android.app.Service
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.PixelFormat
import android.os.IBinder
import android.provider.Settings
import android.view.Gravity
import android.view.WindowManager
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

class ScamOverlayService : Service() {

    private var windowManager: WindowManager? = null
    private var overlayView: LinearLayout? = null


    override fun onStartCommand(
        intent: Intent?,
        flags: Int,
        startId: Int
    ): Int {

        // -----------------------------------------
        // Make sure overlay permission exists
        // -----------------------------------------

        if (
            !Settings.canDrawOverlays(this)
        ) {

            stopSelf()

            return START_NOT_STICKY
        }


        // -----------------------------------------
        // Remove previous popup
        // -----------------------------------------

        removeOverlay()


        // -----------------------------------------
        // Read information
        // -----------------------------------------

        val message =
            intent?.getStringExtra(
                "detected_message"
            ) ?: ""

        val score =
            intent?.getIntExtra(
                "risk_score",
                0
            ) ?: 0

        val riskLevel =
            intent?.getStringExtra(
                "risk_level"
            ) ?: "YELLOW"

        val reasons =
            intent?.getStringArrayExtra(
                "risk_reasons"
            ) ?: emptyArray()


        // -----------------------------------------
        // Create popup
        // -----------------------------------------

        val root =
            LinearLayout(this).apply {

                orientation =
                    LinearLayout.VERTICAL

                setPadding(
                    35,
                    30,
                    35,
                    30
                )

                setBackgroundColor(
                    Color.WHITE
                )

                elevation = 20f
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

                textSize = 22f

                setTypeface(
                    null,
                    Typeface.BOLD
                )

                setTextColor(
                    Color.BLACK
                )

                gravity =
                    Gravity.CENTER

                setPadding(
                    0,
                    0,
                    0,
                    15
                )
            }

        root.addView(title)


        // -----------------------------------------
        // Risk
        // -----------------------------------------

        val risk =
            TextView(this).apply {

                text =
                    "Risk Score: $score/100"

                textSize = 18f

                setTypeface(
                    null,
                    Typeface.BOLD
                )

                setTextColor(
                    if (
                        riskLevel == "RED"
                    ) {
                        Color.RED
                    } else {
                        Color.rgb(
                            200,
                            130,
                            0
                        )
                    }
                )

                gravity =
                    Gravity.CENTER

                setPadding(
                    0,
                    0,
                    0,
                    15
                )
            }

        root.addView(risk)


        // -----------------------------------------
        // Warning
        // -----------------------------------------

        val warning =
            TextView(this).apply {

                text =
                    if (
                        riskLevel == "RED"
                    ) {

                        "Possible scam message detected!"

                    } else {

                        "Suspicious message detected!"
                    }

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
                    0,
                    0,
                    12
                )
            }

        root.addView(warning)


        // -----------------------------------------
        // Message
        // -----------------------------------------

        val messageText =
            TextView(this).apply {

                text =
                    message

                textSize = 15f

                setTextColor(
                    Color.DKGRAY
                )

                setPadding(
                    0,
                    0,
                    0,
                    15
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
                LinearLayout.LayoutParams.MATCH_PARENT,
                250
            )
        )


        // -----------------------------------------
        // Reasons
        // -----------------------------------------

        if (reasons.isNotEmpty()) {

            val reasonTitle =
                TextView(this).apply {

                    text =
                        "Why it was flagged:"

                    textSize = 16f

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
                        5
                    )
                }

            root.addView(
                reasonTitle
            )


            for (reason in reasons) {

                val reasonText =
                    TextView(this).apply {

                        text =
                            "• $reason"

                        textSize = 14f

                        setTextColor(
                            Color.DKGRAY
                        )

                        setPadding(
                            0,
                            3,
                            0,
                            3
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

                    removeOverlay()

                    stopSelf()
                }
            }


        root.addView(
            closeButton,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {

                topMargin = 15
            }
        )


        // -----------------------------------------
        // Window manager
        // -----------------------------------------

        windowManager =
            getSystemService(
                WINDOW_SERVICE
            ) as WindowManager


        val layoutParams =
            WindowManager.LayoutParams(
                WindowManager.LayoutParams.MATCH_PARENT,
                WindowManager.LayoutParams.WRAP_CONTENT,

                if (
                    android.os.Build.VERSION.SDK_INT >=
                    android.os.Build.VERSION_CODES.O
                ) {
                    WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
                } else {
                    WindowManager.LayoutParams.TYPE_PHONE
                },

                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                        WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON,

                PixelFormat.TRANSLUCENT
            )


        layoutParams.gravity =
            Gravity.CENTER

        layoutParams.x = 0
        layoutParams.y = 0


        overlayView = root


        // -----------------------------------------
        // Show popup
        // -----------------------------------------

        try {

            windowManager?.addView(
                root,
                layoutParams
            )

        } catch (
            _: Exception
        ) {

            stopSelf()
        }


        return START_NOT_STICKY
    }


    // =================================================
    // REMOVE POPUP
    // =================================================

    private fun removeOverlay() {

        try {

            overlayView?.let {

                windowManager?.removeView(
                    it
                )
            }

        } catch (
            _: Exception
        ) {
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