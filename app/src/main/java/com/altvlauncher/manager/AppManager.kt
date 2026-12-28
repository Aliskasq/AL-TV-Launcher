package com.altvlauncher.manager

import android.content.Context
import com.altvlauncher.domain.repository.AppRepository

/**
 * High-level app management: discovery, launch, hide/show, favorites.
 * Delegates to AppRepository for data access.
 */
class AppManager(
    private val context: Context,
    private val appRepository: AppRepository
) {

    fun getApps(): List<com.altvlauncher.domain.model.AppInfo> =
        appRepository.getApps()

    fun getCategories(): List<com.altvlauncher.domain.model.AppCategory> =
        appRepository.getCategories()

    fun launch(packageName: String): Boolean =
        appRepository.launchApp(packageName)

    fun hide(packageName: String) {
        appRepository.hideApp(packageName)
    }

    fun show(packageName: String) {
        appRepository.showApp(packageName)
    }

    fun toggleFavorite(packageName: String) {
        appRepository.toggleFavorite(packageName)
    }

    fun isFavorite(packageName: String): Boolean =
        appRepository.isFavorite(packageName)

    fun refresh() {
        appRepository.refreshApps()
    }

    fun uninstall(packageName: String): Boolean =
        appRepository.uninstallApp(packageName)
}