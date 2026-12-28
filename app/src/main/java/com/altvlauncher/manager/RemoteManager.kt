package com.altvlauncher.manager

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.view.KeyEvent
import android.view.View
import com.altvlauncher.domain.repository.AppRepository

/**
 * Handles remote control input: D-pad navigation, OK long-press context menu,
 * button remapping, and brightness quick keys.
 */
class RemoteManager(
    private val context: Context,
    private val appRepository: AppRepository
) {

    // Long-press threshold in milliseconds
    private const val LONG_PRESS_THRESHOLD_MS = 500L

    private var okPressStartTime: Long = 0
    private var okLongPressHandled = false

    interface Listener {
        fun onOkLongPressed()
        fun onVolumeUpPressed()
        fun onVolumeDownPressed()
        fun onButtonRemapped(keyCode: Int, action: String)
    }

    private var listener: Listener? = null

    fun setListener(l: Listener) {
        listener = l
    }

    fun onKeyDown(keyCode: Int, event: KeyEvent): Boolean {
        when (keyCode) {
            KeyEvent.KEYCODE_DPAD_CENTER, KeyEvent.KEYCODE_ENTER -> {
                okPressStartTime = System.currentTimeMillis()
                okLongPressHandled = false
                // Schedule long-press check
                Handler(Looper.getMainLooper()).postDelayed({
                    if (!okLongPressHandled && System.currentTimeMillis() - okPressStartTime >= LONG_PRESS_THRESHOLD_MS) {
                        okLongPressHandled = true
                        listener?.onOkLongPressed()
                    }
                }, LONG_PRESS_THRESHOLD_MS)
                return true
            }
            KeyEvent.KEYCODE_VOLUME_UP -> {
                listener?.onVolumeUpPressed()
                return true
            }
            KeyEvent.KEYCODE_VOLUME_DOWN -> {
                listener?.onVolumeDownPressed()
                return true
            }
            else -> return false
        }
    }

    fun onKeyUp(keyCode: Int, event: KeyEvent): Boolean {
        if (keyCode == KeyEvent.KEYCODE_DPAD_CENTER || keyCode == KeyEvent.KEYCODE_ENTER) {
            okLongPressHandled = true // cancel pending long-press
        }
        return false
    }

    fun onKeyLongPress(keyCode: Int, event: KeyEvent): Boolean {
        if (keyCode == KeyEvent.KEYCODE_DPAD_CENTER || keyCode == KeyEvent.KEYCODE_ENTER) {
            okLongPressHandled = true
            listener?.onOkLongPressed()
            return true
        }
        return false
    }
}

/** Extension to access a main-thread Handler from any Context. */
val Context.mainHandler: Handler
    get() = Handler(Looper.getMainLooper())