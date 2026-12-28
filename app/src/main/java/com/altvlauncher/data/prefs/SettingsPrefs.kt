package com.altvlauncher.data.prefs

import android.content.Context
import android.content.SharedPreferences
import com.altvlauncher.domain.repository.SettingsRepository
import com.altvlauncher.util.Constants

/**
 * Simple SharedPreferences-backed settings repository.
 * Used instead of DataStore for MVP simplicity and synchronous API.
 */
class SettingsPrefs(private val context: Context) : SettingsRepository {

    private val prefs: SharedPreferences = context.getSharedPreferences(
        "altvlauncher_settings",
        Context.MODE_PRIVATE
    )

    // Keys
    private const val KEY_DARK_THEME = "is_dark_theme"
    private const val KEY_BRIGHTNESS = "brightness_level"
    private const val KEY_BRIGHTNESS_OVERLAY = "brightness_overlay"
    private const val KEY_BRIGHTNESS_HUD_TIMEOUT = "brightness_hud_timeout"
    private const val KEY_DEVICE_PROFILE = "device_profile"
    private const val KEY_ANIMATIONS = "animations_enabled"

    override var isDarkTheme: Boolean
        get() = prefs.getBoolean(KEY_DARK_THEME, true)
        set(value) = prefs.edit().putBoolean(KEY_DARK_THEME, value).apply()

    override var brightnessLevel: Int
        get() = prefs.getInt(KEY_BRIGHTNESS, Constants.BRIGHTNESS_DEFAULT)
        set(value) = prefs.edit().putInt(KEY_BRIGHTNESS, value.coerceIn(Constants.BRIGHTNESS_MIN, Constants.BRIGHTNESS_MAX)).apply()

    override var brightnessOverlayEnabled: Boolean
        get() = prefs.getBoolean(KEY_BRIGHTNESS_OVERLAY, false)
        set(value) = prefs.edit().putBoolean(KEY_BRIGHTNESS_OVERLAY, value).apply()

    override var brightnessHudTimeoutSec: Int
        get() = prefs.getInt(KEY_BRIGHTNESS_HUD_TIMEOUT, 3)
        set(value) = prefs.edit().putInt(KEY_BRIGHTNESS_HUD_TIMEOUT, value.coerceIn(1, 60)).apply()

    override var deviceProfile: String
        get() = prefs.getString(KEY_DEVICE_PROFILE, Constants.Profile.TV)
        set(value) = prefs.edit().putString(KEY_DEVICE_PROFILE, value).apply()

    override var animationsEnabled: Boolean
        get() = prefs.getBoolean(KEY_ANIMATIONS, true)
        set(value) = prefs.edit().putBoolean(KEY_ANIMATIONS, value).apply()

    override fun save() {
        // SharedPreferences.apply() is asynchronous but immediate enough for MVP
    }

    override fun backup(): String {
        return """{"theme_dark":${isDarkTheme},"brightness":${brightnessLevel},"overlay":${brightnessOverlayEnabled},"hud_timeout":${brightnessHudTimeoutSec},"profile":"${deviceProfile}","animations":${animationsEnabled}}"""
    }

    override fun restore(json: String): Boolean {
        return try {
            val obj = org.json.JSONObject(json)
            prefs.edit().run {
                putBoolean(KEY_DARK_THEME, obj.optBoolean("theme_dark", true))
                putInt(KEY_BRIGHTNESS, obj.optInt("brightness", Constants.BRIGHTNESS_DEFAULT))
                putBoolean(KEY_BRIGHTNESS_OVERLAY, obj.optBoolean("overlay", false))
                putInt(KEY_BRIGHTNESS_HUD_TIMEOUT, obj.optInt("hud_timeout", 3))
                putString(KEY_DEVICE_PROFILE, obj.optString("profile", Constants.Profile.TV))
                putBoolean(KEY_ANIMATIONS, obj.optBoolean("animations", true))
                apply()
            }
            true
        } catch (e: Exception) {
            false
        }
    }
}