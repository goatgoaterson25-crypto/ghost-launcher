package com.ghost.launcher

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.graphics.PorterDuff
import android.graphics.Typeface
import android.view.*
import android.widget.*
import kotlin.math.abs

class MainActivity : Activity() {

    private val hidePin = "7391"

    private lateinit var root: FrameLayout
    private lateinit var scroll: ScrollView
    private lateinit var grid: GridLayout
    private lateinit var blackScreen: View
    private lateinit var pinLayer: LinearLayout
    private lateinit var pinDots: TextView

    private var entered = ""

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.setFlags(
            WindowManager.LayoutParams.FLAG_SECURE,
            WindowManager.LayoutParams.FLAG_SECURE
        )

        buildInterface()
        loadApps()
        immersive()
    }

    private fun immersive() {
        window.decorView.systemUiVisibility =
            View.SYSTEM_UI_FLAG_FULLSCREEN or
            View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or
            View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY or
            View.SYSTEM_UI_FLAG_LAYOUT_STABLE or
            View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN or
            View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) immersive()
    }

    private fun buildInterface() {
        root = FrameLayout(this).apply {
            setBackgroundColor(Color.BLACK)
        }

        grid = GridLayout(this).apply {
            columnCount = 4
            useDefaultMargins = false
            setPadding(dp(8), dp(18), dp(8), dp(24))
            setBackgroundColor(Color.BLACK)
        }

        scroll = ScrollView(this).apply {
            isFillViewport = true
            overScrollMode = View.OVER_SCROLL_NEVER
            setBackgroundColor(Color.BLACK)
            addView(
                grid,
                ScrollView.LayoutParams(-1, -2)
            )
        }

        root.addView(scroll, FrameLayout.LayoutParams(-1, -1))

        blackScreen = View(this).apply {
            setBackgroundColor(Color.BLACK)
            visibility = View.GONE
        }

        root.addView(blackScreen, FrameLayout.LayoutParams(-1, -1))

        buildPinPad()
        root.addView(pinLayer, FrameLayout.LayoutParams(-1, -1))

        val launcherGesture = GestureDetector(
            this,
            object : GestureDetector.SimpleOnGestureListener() {
                override fun onDown(e: MotionEvent) = true

                override fun onFling(
                    e1: MotionEvent?,
                    e2: MotionEvent,
                    velocityX: Float,
                    velocityY: Float
                ): Boolean {
                    if (e1 != null) {
                        val dx = e2.x - e1.x
                        val dy = e2.y - e1.y

                        if (dx < -100 && abs(dx) > abs(dy) * 1.4f) {
                            conceal()
                            return true
                        }
                    }
                    return false
                }
            }
        )

        scroll.setOnTouchListener { _, event ->
            launcherGesture.onTouchEvent(event)
            false
        }

        val hiddenGesture = GestureDetector(
            this,
            object : GestureDetector.SimpleOnGestureListener() {
                override fun onDown(e: MotionEvent) = true

                override fun onFling(
                    e1: MotionEvent?,
                    e2: MotionEvent,
                    velocityX: Float,
                    velocityY: Float
                ): Boolean {
                    if (e1 != null) {
                        val dx = e2.x - e1.x
                        val dy = e2.y - e1.y

                        if (dx > 100 && abs(dx) > abs(dy) * 1.4f) {
                            showPin()
                            return true
                        }
                    }
                    return false
                }
            }
        )

        blackScreen.setOnTouchListener { _, event ->
            hiddenGesture.onTouchEvent(event)
            true
        }

        setContentView(root)
    }

    private fun loadApps() {
        grid.removeAllViews()
        val pm = packageManager

        val apps = pm.getInstalledApplications(0)
            .filter {
                it.packageName != packageName &&
                pm.getLaunchIntentForPackage(it.packageName) != null
            }
            .sortedBy {
                pm.getApplicationLabel(it).toString().lowercase()
            }

        for (app in apps) {
            try {
                val icon = pm.getApplicationIcon(app).mutate()
                icon.setColorFilter(Color.WHITE, PorterDuff.Mode.SRC_IN)

                val image = ImageView(this).apply {
                    setImageDrawable(icon)
                    scaleType = ImageView.ScaleType.FIT_CENTER
                    setPadding(dp(8), dp(8), dp(8), dp(8))
                    contentDescription =
                        pm.getApplicationLabel(app).toString()
                }

                val cell = FrameLayout(this).apply {
                    isClickable = true
                    isFocusable = true
                    setBackgroundColor(Color.TRANSPARENT)
                }

                cell.addView(
                    image,
                    FrameLayout.LayoutParams(
                        dp(56), dp(56), Gravity.CENTER
                    )
                )

                cell.setOnClickListener {
                    pm.getLaunchIntentForPackage(app.packageName)?.let {
                        startActivity(it)
                    }
                }

                val params = GridLayout.LayoutParams(
                    GridLayout.spec(GridLayout.UNDEFINED, 1f),
                    GridLayout.spec(GridLayout.UNDEFINED, 1f)
                ).apply {
                    width = 0
                    height = dp(86)
                }

                grid.addView(cell, params)
            } catch (_: Exception) {}
        }
    }

    private fun conceal() {
        entered = ""
        pinLayer.visibility = View.GONE
        blackScreen.visibility = View.VISIBLE
        blackScreen.bringToFront()
    }

    private fun buildPinPad() {
        pinLayer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setBackgroundColor(Color.BLACK)
            visibility = View.GONE
            setPadding(dp(32), dp(24), dp(32), dp(24))
        }

        pinDots = TextView(this).apply {
            text = "○○○○"
            textSize = 27f
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
            typeface = Typeface.MONOSPACE
        }

        pinLayer.addView(pinDots, LinearLayout.LayoutParams(-1, dp(70)))

        val keypad = GridLayout(this).apply {
            columnCount = 3
            useDefaultMargins = false
        }

        val keys = listOf(
            "1", "2", "3",
            "4", "5", "6",
            "7", "8", "9",
            "", "0", "⌫"
        )

        for (key in keys) {
            val button = Button(this).apply {
                text = key
                textSize = 24f
                setTextColor(Color.WHITE)
                setBackgroundColor(Color.TRANSPARENT)
                isAllCaps = false
                minHeight = 0
                minWidth = 0
                stateListAnimator = null
            }

            if (key.isNotEmpty()) {
                button.setOnClickListener {
                    if (key == "⌫") {
                        if (entered.isNotEmpty()) {
                            entered = entered.dropLast(1)
                            updateDots()
                        }
                    } else {
                        enterDigit(key)
                    }
                }
            }

            val params = GridLayout.LayoutParams(
                GridLayout.spec(GridLayout.UNDEFINED, 1f),
                GridLayout.spec(GridLayout.UNDEFINED, 1f)
            ).apply {
                width = 0
                height = dp(64)
            }

            keypad.addView(button, params)
        }

        pinLayer.addView(
            keypad,
            LinearLayout.LayoutParams(dp(270), dp(256))
        )
    }

    private fun enterDigit(digit: String) {
        if (entered.length >= 4) return

        entered += digit
        updateDots()

        if (entered.length == 4) {
            if (entered == hidePin) {
                entered = ""
                pinLayer.visibility = View.GONE
                blackScreen.visibility = View.GONE
            } else {
                entered = ""
                updateDots()
            }
        }
    }

    private fun updateDots() {
        pinDots.text =
            "●".repeat(entered.length) +
            "○".repeat(4 - entered.length)
    }

    private fun showPin() {
        entered = ""
        updateDots()
        pinLayer.visibility = View.VISIBLE
        pinLayer.bringToFront()
    }

    @Deprecated("Deprecated by Android")
    override fun onBackPressed() {
        if (blackScreen.visibility == View.VISIBLE ||
            pinLayer.visibility == View.VISIBLE) {
            return
        }
        super.onBackPressed()
    }
}
