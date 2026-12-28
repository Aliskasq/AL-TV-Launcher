package com.altvlauncher.data.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "apps")
data class AppEntity(
    @PrimaryKey val packageName: String,
    val name: String,
    val version: String = "",
    val isHidden: Boolean = false,
    val isTvApp: Boolean = true,
    val lastLaunchedAt: Long = 0,
    val action: String? = null
)