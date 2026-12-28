package com.altvlauncher.domain.model

/**
 * A category (section) of applications.
 */
data class AppCategory(
    val id: Int = 0,
    val name: String,
    val sort: Sort = Sort.ALPHABETICAL,
    val columnsCount: Int = 4,
    val rowHeight: Int = 0,
    val order: Int = 0,
    val type: Type = Type.GRID,
    val apps: List<AppInfo> = emptyList()
) {
    enum class Sort { ALPHABETICAL, LAST_USED, MANUAL }
    enum class Type { GRID, ROW }
}