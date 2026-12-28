package com.altvlauncher.domain.repository

import com.altvlauncher.domain.model.AppInfo
import com.altvlauncher.domain.model.AppCategory
import kotlinx.coroutines.flow.Flow

interface AppRepository {
    fun getApps(): Flow<List<AppInfo>>
    fun getCategories(): Flow<List<AppCategory>>
    fun launchApp(packageName: String): Boolean
    fun hideApp(packageName: String)
    fun showApp(packageName: String)
    fun toggleFavorite(packageName: String)
    fun isFavorite(packageName: String): Boolean
    fun refreshApps()
    fun uninstallApp(packageName: String): Boolean
}