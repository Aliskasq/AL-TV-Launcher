package com.altvlauncher.domain.model

/**
 * Information about an installed application, suitable for display in the launcher.
 */
data class AppInfo(
    val packageName: String,
    val name: String,
    val version: String = "",
    val isSideloaded: Boolean = false,
    val isHidden: Boolean = false,
    val isTvApp: Boolean = true, // true if has LEANBACK_LAUNCHER category
    val lastLaunchedAt: Long = 0,
    val iconBytes: ByteArray? = null,
    val bannerBytes: ByteArray? = null,
    val action: String? = null // intent action for system settings-style apps
) {
    val displayName: String get() = name.takeIf { it.isNotEmpty() } ?: packageName
}