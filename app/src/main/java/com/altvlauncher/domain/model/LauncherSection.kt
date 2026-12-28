package com.altvlauncher.domain.model

/**
 * A section on the home screen — either a category of apps or a spacer.
 */
sealed class LauncherSection {
    data class CategorySection(
        val id: Int,
        val name: String,
        val apps: List<AppInfo>
    ) : LauncherSection()
    data class Spacer(
        val id: Int,
        val heightDp: Int
    ) : LauncherSection()
}