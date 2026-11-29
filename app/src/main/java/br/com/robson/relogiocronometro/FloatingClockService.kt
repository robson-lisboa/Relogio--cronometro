package br.com.robson.relogiocronometro

import android.app.Service
import android.content.Intent
import android.graphics.PixelFormat
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.SystemClock
import android.view.Gravity
import android.view.WindowManager
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.graphics.Color
import android.graphics.Typeface
import android.view.WindowManager.LayoutParams

class FloatingClockService : Service() {
    companion object {
        const val EXTRA_MODE = "mode"
        const val MODE_CLOCK = "clock"
        const val MODE_STOPWATCH = "stopwatch"
    }

    private val handler = Handler(Looper.getMainLooper())
    private var windowManager: WindowManager? = null
    private var overlay: LinearLayout? = null
    private var display: TextView? = null
    private var mode = MODE_CLOCK
    private var startedAt = 0L
    private var elapsedBefore = 0L
    private var running = false

    private val ticker = object : Runnable {
        override fun run() {
            val value = if (mode == MODE_CLOCK) {
                java.text.SimpleDateFormat("HH:mm:ss", java.util.Locale.getDefault()).format(java.util.Date())
            } else {
                val elapsed = elapsedBefore + if (running) SystemClock.elapsedRealtime() - startedAt else 0L
                String.format(java.util.Locale.getDefault(), "%02d:%02d.%02d",
                    elapsed / 60000, (elapsed / 1000) % 60, (elapsed / 10) % 100)
            }
            display?.text = value
            handler.postDelayed(this, if (mode == MODE_CLOCK) 250L else 30L)
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        mode = intent?.getStringExtra(EXTRA_MODE) ?: MODE_CLOCK
        showOverlay()
        handler.removeCallbacks(ticker)
        handler.post(ticker)
        return START_NOT_STICKY
    }

    private fun showOverlay() {
        if (!android.provider.Settings.canDrawOverlays(this)) {
            stopSelf()
            return
        }
        removeOverlay()
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        val panel = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(22, 12, 12, 12)
            setBackgroundColor(Color.rgb(24, 32, 43))
        }
        display = TextView(this).apply {
            text = if (mode == MODE_CLOCK) "00:00:00" else "00:00.00"
            textSize = 23f
            setTextColor(Color.rgb(139, 238, 84))
            typeface = Typeface.create("sans-serif", Typeface.BOLD)
            setPadding(0, 0, 14, 0)
        }
        val close = Button(this).apply {
            text = "×"
            textSize = 18f
            setOnClickListener { stopSelf() }
        }
        panel.addView(display, LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT))
        panel.addView(close, LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT))
        overlay = panel
        val params = LayoutParams(
            LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT,
            LayoutParams.TYPE_APPLICATION_OVERLAY,
            LayoutParams.FLAG_NOT_FOCUSABLE or LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.END
            x = 18
            y = 180
        }
        try {
            windowManager?.addView(panel, params)
        } catch (_: Exception) {
            stopSelf()
        }
    }

    private fun removeOverlay() {
        overlay?.let { view -> try { windowManager?.removeView(view) } catch (_: Exception) {} }
        overlay = null
        display = null
    }

    override fun onDestroy() {
        handler.removeCallbacks(ticker)
        removeOverlay()
        super.onDestroy()
    }
}
