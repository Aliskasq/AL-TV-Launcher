package com.altvlauncher.data.database.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

@Entity(
    tableName = "app_categories",
    primaryKeys = ["categoryId", "appPackageName"],
    foreignKeys = [
        ForeignKey(entity = CategoryEntity::class, parentColumns = ["id"], childColumns = ["categoryId"], onDelete = ForeignKey.CASCADE),
        ForeignKey(entity = AppEntity::class, parentColumns = ["packageName"], childColumns = ["appPackageName"], onDelete = ForeignKey.CASCADE)
    ]
)
data class AppCategoryEntity(
    val categoryId: Int,
    val appPackageName: String,
    val appOrder: Double = 0.0
)