package com.altvlauncher.data.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "categories")
data class CategoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val sort: Int = 0, // 0=ALPHABETICAL, 1=LAST_USED, 2=MANUAL
    val columnsCount: Int = 4,
    val rowHeight: Int = 0,
    val order: Int = 0,
    val type: Int = 0 // 0=GRID, 1=ROW
)