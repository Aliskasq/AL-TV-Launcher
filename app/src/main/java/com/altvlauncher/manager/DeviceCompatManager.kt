package com.altvlauncher.manager

import android.app.ActivityManager
import android.content.Context
import android.content.pm.ApplicationInfo
import android.os.Build
import android.util.DisplayMetrics
import android.view.WindowManager
import com.altvlauncher.domain.model.DisplayProfile
import com.altvlauncher.domain.model.DisplayProfiles
import com.altvlauncher.util.Constants

/**
 * Detects device capabilities (resolution, density, RAM, ABI, Android version)
 * and selects the appropriate UI profile (TV vs TV Box).
 */
class DeviceCompatManager(private val context: Context) {

    private val wm = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
    private val metrics = DisplayMetrics().also { wm.defaultDisplay.getRealMetrics(it) }

    val widthPixels: Int get() = metrics.widthPixels
    val heightPixels: Int get() = metrics.heightPixels
    val density: Float get() = metrics.density
    val densityDpi: Int get() = metrics.densityDpi
    val androidVersion: Int get() = Build.VERSION.SDK_INT
    val androidVersionName: String get() = Build.VERSION.RELEASE
    val cpuAbi: String get() = Build.CPU_ABI
    val is64Bit: Boolean get() = cpuAbi.contains("64")

    /** Total RAM in MB. */
    val totalRamMb: Int
        get() {
            val memInfo = ActivityManager.MemoryInfo()
            context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
            .also { it.getMemoryInfo(memInfo) }
            return (memInfo.totalMem / (1024 * 1024)).toInt()
        }

    /** Select profile based on RAM and user preference. */
    val currentProfile: DisplayProfile
        get() {
            val prefs = context.getSharedPreferences("altvlauncher_prefs", Context.MODE_PRIVATE)
            val saved = prefs.getString("device_profile", null)
            return when (saved) {
                Constants.Profile.TV_BOX -> DisplayProfiles.TV_BOX
                Constants.Profile.TV -> DisplayProfiles.TV
                null -> {
                    // Auto-select: low RAM -> TV Box
                    if (totalRamMb <= 2048) DisplayProfiles.TV_BOX else DisplayProfiles.TV
                }
                else -> DisplayProfiles.TV
            }
        }

    fun refreshProfile() {
        // Called on configuration change; no-op here since currentProfile reads prefs each time
    }

    fun getScreenSizeCategory(): String {
        val smallest = minOf(widthPixels, heightPixels) / density
        return when {
            smallest < 600 -> "small"
            smallest < 720 -> "sw600dp"
            smallest < 1080 -> "sw720dp"
            else -> "sw1080dp"
        }
    }

    fun isLowRamDevice(): Boolean = totalRamMb <= 2048
}