package com.altvlauncher.domain.model

/**
 * Device profile determines UI density and behavior.
 */
data class DisplayProfile(
    val type: String, // "tv" or "tv_box"
    val cardWidthDp: Int,
    val cardHeightDp: Int,
    val iconSizeDp: Int,
    val animationsEnabled: Boolean,
    val iconCacheMaxSizeMb: Int,
    val columnsCount: Int
)

object DisplayProfiles {
    val TV = DisplayProfile(
        type = Constants.Profile.TV,
        cardWidthDp = 320,
        cardHeightDp = 420,
        iconSizeDp = 120,
        animationsEnabled = true,
        iconCacheMaxSizeMb = 35,
        columnsCount = 4
    )

    val TV_BOX = DisplayProfile(
        type = Constants.Profile.TV_BOX,
        cardWidthDp = 260,
        cardHeightDp = 340,
        iconSizeDp = 88,
        animationsEnabled = false,
        iconCacheMaxSizeMb = 20,
        columnsCount = 5
    )
}