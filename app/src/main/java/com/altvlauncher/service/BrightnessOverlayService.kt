package com.altvlauncher.service

import android.app.Service
import android.content.Intent
import android.os.IBinder
import android.view.WindowManager
import com.altvlauncher.manager.BrightnessManager

/**
 * Foreground service that keeps the brightness overlay window alive.
 * Required because SYSTEM_ALERT_WINDOW overlays need a stable context.
 */
class BrightnessOverlayService : Service() {

    private lateinit var windowManager: WindowManager
    private var overlayView: android.view.View? = null

    override fun onCreate() {
        super.onCreate()
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        return START_NOT_STICKY
    }

    override fun onBind(intent: Intent): IBinder? = null

    override fun onDestroy() {
        overlayView?.let { windowManager.removeView(it) }
        overlayView = null
        super.onDestroy()
    }

    fun showDimming(level: Int) {
        // Create or update overlay with dimAmount
        hide()
        val params = WindowManager.LayoutParams().apply {
            type = WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            flags = WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or
                WindowManager.LayoutParams.FLAG_DIM_BEHIND
            dimAmount = (level / 100f).coerceIn(0f, 1f)
            width = WindowManager.LayoutParams.MATCH_PARENT
            height = WindowManager.LayoutParams.MATCH_PARENT
            format = android.graphics.PixelFormat.TRANSLUCENT
        }
        overlayView = android.view.View(this@BrightnessOverlayService)
        windowManager.addView(overlayView, params)
    }

    fun hide() {
        overlayView?.let { windowManager.removeView(it) }
        overlayView = null
    }
}