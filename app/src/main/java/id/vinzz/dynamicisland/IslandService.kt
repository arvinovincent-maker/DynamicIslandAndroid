package id.vinzz.dynamicisland

import android.app.Service
import android.content.Intent
import android.graphics.PixelFormat
import android.os.IBinder
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.TextView
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable

class IslandService : Service() {
    private var windowManager: WindowManager? = null
    private var islandView: View? = null
    private var expanded = false

    override fun onCreate() {
        super.onCreate()
        IslandNotification.createChannel(this)
        startForeground(IslandNotification.ID, IslandNotification.build(this))
        showIsland()
    }

    private fun showIsland() {
        if (islandView != null) return
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        val text = TextView(this).apply {
            text = " "
            setTextColor(Color.WHITE)
            textSize = 13f
            gravity = Gravity.CENTER
            setPadding(28, 8, 28, 8)
            background = GradientDrawable().apply {
                setColor(Color.BLACK)
                cornerRadius = 1000f
            }
        }
        val params = WindowManager.LayoutParams(
            dp(if (expanded) 230 else 126),
            dp(if (expanded) 58 else 34),
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL
            y = dp(8)
        }
        var downY = 0f
        var downX = 0f
        text.setOnTouchListener { view, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    downY = event.rawY
                    downX = event.rawX
                    true
                }
                MotionEvent.ACTION_UP -> {
                    val movedY = downY - event.rawY
                    val movedX = kotlin.math.abs(downX - event.rawX)
                    if (movedY > dp(35)) {
                        // Geser ke atas untuk menutup tampilan yang diperluas.
                        expanded = false
                        text.text = " "
                        params.width = dp(126)
                        params.height = dp(34)
                        windowManager?.updateViewLayout(view, params)
                    } else if (kotlin.math.abs(movedY) < dp(15) && movedX < dp(15)) {
                        // Ketukan untuk membuka atau mengecilkan pil.
                        expanded = !expanded
                        text.text = if (expanded) "Dynamic Island • Aktif" else " "
                        params.width = dp(if (expanded) 230 else 126)
                        params.height = dp(if (expanded) 58 else 34)
                        windowManager?.updateViewLayout(view, params)
                    }
                    true
                }
                else -> true
            }
        }
        islandView = text
        windowManager?.addView(text, params)
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

    override fun onDestroy() {
        islandView?.let { view ->
            try { windowManager?.removeView(view) } catch (_: Exception) {}
        }
        islandView = null
        IslandPrefs.setEnabled(this, false)
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
