package com.altvlauncher.manager

import android.content.Context
import com.altvlauncher.domain.repository.SettingsRepository

/**
 * Manages wallpapers (day/night, custom images) for the launcher background.
 * Implementation detail: wallpaper is set as a drawable resource or file URI
 * on the root layout of the home screen.
 */
class WallpaperManager(
    private val context: Context,
    private val settings: SettingsRepository
) {
    // Placeholder for MVP; full wallpaper picker in v1.1
    fun applyWallpaper() {
        // No-op for MVP; home screen uses background color from theme
    }
}