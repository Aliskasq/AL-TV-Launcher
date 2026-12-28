package com.altvlauncher.domain.repository

interface SettingsRepository {
    // Theme
    val isDarkTheme: Boolean
    fun setDarkTheme(value: Boolean)

    // Brightness
    val brightnessLevel: Int
    fun setBrightnessLevel(level: Int)
    val brightnessOverlayEnabled: Boolean
    fun setBrightnessOverlayEnabled(enabled: Boolean)
    val brightnessHudTimeoutSec: Int
    fun setBrightnessHudTimeoutSec(seconds: Int)

    // Profile
    val deviceProfile: String
    fun setDeviceProfile(profile: String)

    // Animations
    val animationsEnabled: Boolean
    fun setAnimationsEnabled(enabled: Boolean)

    // General
    fun save()
    fun backup(): String // JSON string
    fun restore(json: String): Boolean
}