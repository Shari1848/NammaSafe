
package com.example.cybershield

import android.app.Service
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.IBinder
import android.provider.Settings
import android.text.TextUtils
import android.util.Log
import android.view.Gravity
import android.view.WindowManager
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class ScamOverlayService : Service() {

    companion object {
        private const val TAG = "NammaSafeOverlay"
    }

    private var windowManager: WindowManager? = null
    private var overlayView: LinearLayout? = null

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()

    override fun onStartCommand(
        intent: Intent?,
        flags: Int,
        startId: Int
    ): Int {

        if (!Settings.canDrawOverlays(this)) {
            Log.e(TAG, "Overlay permission not granted")
            stopSelf(startId)
            return START_NOT_STICKY
        }

        removeOverlay()

        val message = intent?.getStringExtra("detected_message").orEmpty()
        val sender = intent?.getStringExtra("detected_sender").orEmpty()
        val score = intent?.getIntExtra("risk_score", 0)?.coerceIn(0, 100) ?: 0
        val riskLevel = intent?.getStringExtra("risk_level") ?: "YELLOW"
        val reasons = intent?.getStringArrayExtra("risk_reasons") ?: emptyArray()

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
            gravity = Gravity.CENTER
            setPadding(dp(24), dp(12), dp(24), dp(12))
            setBackgroundColor(Color.TRANSPARENT)
        }

        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(18), dp(18), dp(16))
            background = GradientDrawable().apply {
                setColor(Color.WHITE)
                cornerRadius = dp(16).toFloat()
                setStroke(dp(1), Color.LTGRAY)
            }
            elevation = dp(12).toFloat()
        }

        fun addText(
            value: String,
            size: Float,
            bold: Boolean = false,
            color: Int = Color.DKGRAY,
            top: Int = 0,
            bottom: Int = 5
        ): TextView {
            val view = TextView(this).apply {
                text = value
                textSize = size
                setTextColor(color)
                if (bold) setTypeface(null, Typeface.BOLD)
                setPadding(0, dp(top), 0, dp(bottom))
            }

            card.addView(
                view,
                LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
            )

            return view
        }

        // App heading.
        addText(
            "🛡 NammaSafe",
            19f,
            true,
            Color.rgb(35, 65, 85),
            bottom = 12
        )

        // Alert heading.
        addText(
            if (isRed) {
                when (language) {
                    "Tamil" -> "🔴 மோசடி எச்சரிக்கை"
                    "Hindi" -> "🔴 धोखाधड़ी की चेतावनी"
                    else -> "🔴 SCAM WARNING"
                }
            } else {
                when (language) {
                    "Tamil" -> "🟡 சந்தேகமான செய்தி"
                    "Hindi" -> "🟡 संदिग्ध संदेश"
                    else -> "🟡 SUSPICIOUS MESSAGE"
                }
            },
            17f,
            true,
            if (isRed) Color.rgb(190, 35, 35) else Color.rgb(180, 135, 0),
            bottom = 8
        )

        // Risk score.
        addText(
            when (language) {
                "Tamil" -> "ஆபத்து மதிப்பெண்: $score / 100"
                "Hindi" -> "जोखिम स्कोर: $score / 100"
                else -> "Risk Score: $score / 100"
            },
            18f,
            true,
            Color.BLACK,
            bottom = 12
        ).gravity = Gravity.CENTER

        // Message heading.
        addText(
            when (language) {
                "Tamil" -> "செய்தி:"
                "Hindi" -> "संदेश:"
                else -> "Message:"
            },
            14f,
            true,
            Color.DKGRAY
        )

        // Original SMS preview.
        val messageView = addText(
            message.ifBlank { "No message content available." },
            13f,
            false,
            Color.DKGRAY,
            bottom = 10
        )

        messageView.maxLines = 3
        messageView.ellipsize = TextUtils.TruncateAt.END

        // Sender.
        if (sender.isNotBlank()) {
            addText(
                when (language) {
                    "Tamil" -> "அனுப்புநர்: $sender"
                    "Hindi" -> "भेजने वाला: $sender"
                    else -> "Sender: $sender"
                },
                12f,
                false,
                Color.GRAY,
                bottom = 10
            )
        }

        // Reasons heading.
        addText(
            when (language) {
                "Tamil" -> "ஏன்?"
                "Hindi" -> "क्यों?"
                else -> "Why?"
            },
            14f,
            true,
            Color.DKGRAY
        )

        // Show up to three detection reasons.
        reasons.take(3).forEach { reason ->
            addText(
                "• ${LanguageHelper.reason(reason, language)}",
                12f,
                false,
                Color.DKGRAY,
                bottom = 3
            )
        }

        // View details button.
        val detailsButton = Button(this).apply {
            text = when (language) {
                "Tamil" -> "விவரங்களைப் பார்க்க"
                "Hindi" -> "विवरण देखें"
                else -> "VIEW DETAILS"
            }
            isAllCaps = true
            setTextColor(Color.BLACK)
            setBackgroundColor(Color.rgb(215, 218, 220))

            setOnClickListener {
                try {
                    val detailsIntent = Intent(
                        this@ScamOverlayService,
                        ScamPopupActivity::class.java
                    ).apply {
                        addFlags(
                            Intent.FLAG_ACTIVITY_NEW_TASK or
                                    Intent.FLAG_ACTIVITY_CLEAR_TOP
                        )

                        putExtra("detected_message", message)
                        putExtra("detected_sender", sender)
                        putExtra("risk_score", score)
                        putExtra("risk_level", level.name)
                        putExtra("risk_reasons", reasons)
                    }

                    removeOverlay()
                    stopSelf()
                    startActivity(detailsIntent)

                } catch (e: Exception) {
                    Log.e(TAG, "Could not open details", e)
                }
            }
        }

        card.addView(
            detailsButton,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(44)
            ).apply {
                topMargin = dp(10)
            }
        )

        // Dismiss button.
        val dismissButton = Button(this).apply {
            text = when (language) {
                "Tamil" -> "நிராகரி"
                "Hindi" -> "खारिज करें"
                else -> "DISMISS"
            }
            isAllCaps = true
            setTextColor(Color.BLACK)
            setBackgroundColor(Color.rgb(215, 218, 220))

            setOnClickListener {
                removeOverlay()
                stopSelf()
            }
        }

        card.addView(
            dismissButton,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(44)
            ).apply {
                topMargin = dp(5)
            }
        )

        root.addView(
            card,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        )

        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        overlayView = root

        val layoutParams = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            } else {
                WindowManager.LayoutParams.TYPE_PHONE
            },
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                    WindowManager.LayoutParams.FLAG_DIM_BEHIND,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.CENTER
            dimAmount = 0.35f
        }

        try {
            windowManager?.addView(root, layoutParams)
            Log.i(TAG, "NammaSafe warning popup displayed")
        } catch (e: Exception) {
            Log.e(TAG, "Could not display overlay", e)
            removeOverlay()
            stopSelf(startId)
            return START_NOT_STICKY
        }

        return START_NOT_STICKY
    }

    private fun removeOverlay() {
        try {
            overlayView?.let {
                if (it.isAttachedToWindow) {
                    windowManager?.removeView(it)
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error removing overlay", e)
        }

        overlayView = null
    }

    override fun onDestroy() {
        removeOverlay()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
