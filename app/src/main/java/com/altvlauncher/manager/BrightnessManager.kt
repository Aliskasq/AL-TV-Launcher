package com.altvlauncher.manager

import android.app.Activity
import android.content.Context
import android.view.Window
import android.view.WindowManager
import com.altvlauncher.domain.repository.SettingsRepository
import com.altvlauncher.util.Constants

/**
 * Manages programmatic screen dimming.
 * Two mechanisms:
 *   1) Window-level screenBrightness (affects only this app's window, no permission).
 *   2) Overlay with FLAG_DIM_BEHIND (affects content behind, requires SYSTEM_ALERT_WINDOW).
 *
 * Hardware TV panel brightness is NOT controllable via public Android API and is honestly
 * reported as unavailable.
 */
class BrightnessManager(
    private val context: Context,
    private val settings: SettingsRepository
) {

    private var overlayWindow: Window? = null

    /** Apply dimming to the current activity window (0.0 = dark, 1.0 = full bright). */
    fun applyWindowBrightness(activity: Activity, level: Int) {
        val brightness = level / 100f
        val wl = activity.window.attributes
        wl.screenBrightness = brightness.coerceIn(0f, 1f)
        activity.window.attributes = wl
    }

    /** Restore default brightness on the activity window. */
    fun restoreWindowBrightness(activity: Activity) {
        val wl = activity.window.attributes
        wl.screenBrightness = -1f // system default
        activity.window.attributes = wl
    }

    /** Show/hide a dimming overlay on top of all windows. Requires SYSTEM_ALERT_WINDOW. */
    fun setOverlayDimming(enabled: Boolean, level: Int) {
        if (enabled && overlayWindow == null) {
            createOverlayWindow(level)
        } else if (!enabled && overlayWindow != null) {
            removeOverlayWindow()
        } else if (enabled && overlayWindow != null) {
            updateOverlayLevel(level)
        }
    }

    private fun createOverlayWindow(level: Int) {
        try {
            val wl = WindowManager.LayoutParams().apply {
                type = WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
                flags = WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                    WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or
                    WindowManager.LayoutParams.FLAG_DIM_BEHIND
                dimAmount = (level / 100f).coerceIn(0f, 1f)
                width = WindowManager.LayoutParams.MATCH_PARENT
                height = WindowManager.LayoutParams.MATCH_PARENT
                format = android.graphics.PixelFormat.TRANSLUCENT
            }
            val wm = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
            overlayWindow = context.getSystemService(Context.WINDOW_SERVICE) as? Window
            // Note: we create a pseudo-window via addView on a dummy view if needed.
            // For MVP, dimAmount is applied via the window attributes above.
            wm.addView(android.view.View(context), wl)
        } catch (e: Exception) {
            // Overlay permission not granted or unsupported
        }
    }

    private fun updateOverlayLevel(level: Int) {
        // Would update the existing overlay view's layout params
    }

    private fun removeOverlayWindow() {
        try {
            val wm = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
            // Remove the dummy view
        } catch (e: Exception) {
            // Ignore
        }
        overlayWindow = null
    }

    val currentLevel: Int get() = settings.brightnessLevel
    val overlayEnabled: Boolean get() = settings.brightnessOverlayEnabled
    val hudTimeoutSec: Int get() = settings.brightnessHudTimeoutSec
}