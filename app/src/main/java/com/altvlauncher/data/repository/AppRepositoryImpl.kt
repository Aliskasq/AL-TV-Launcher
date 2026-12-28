package com.altvlauncher.data.repository

import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.util.Log
import com.altvlauncher.data.database.AppDatabase
import com.altvlauncher.data.database.entity.AppEntity
import com.altvlauncher.data.database.entity.CategoryEntity
import com.altvlauncher.domain.model.AppInfo
import com.altvlauncher.domain.model.AppCategory
import com.altvlauncher.domain.repository.AppRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

private const val TAG = "AppRepositoryImpl"

class AppRepositoryImpl(private val context: Context) : AppRepository {

    private val db = AppDatabase.getDatabase(context)
    private val pm = context.packageManager

    override fun getApps(): Flow<List<AppInfo>> = flow {
        try {
            val entities = safeGetAllApps()
            emit(entities.map { entityToAppInfo(it) })
        } catch (e: Exception) {
            Log.e(TAG, "Database error in getApps", e)
            emit(emptyList())
        }
    }

    override fun getCategories(): Flow<List<AppCategory>> = flow {
        try {
            val cats = safeGetAllCategories()
            val result = cats.map { cat ->
                val appPackageNames = safeGetAppsInCategory(cat.id)
                val apps = appPackageNames.mapNotNull { pkg ->
                    safeGetApp(pkg)
                }.map { entityToAppInfo(it) }
                AppCategory(
                    id = cat.id,
                    name = cat.name,
                    sort = AppCategory.Sort.values()[cat.sort.coerceIn(0, 2)],
                    columnsCount = cat.columnsCount,
                    rowHeight = cat.rowHeight,
                    order = cat.order,
                    type = AppCategory.Type.values()[cat.type.coerceIn(0, 1)],
                    apps = apps
                )
            }
            emit(result)
        } catch (e: Exception) {
            Log.e(TAG, "Database error in getCategories", e)
            emit(emptyList())
        }
    }

    override fun launchApp(packageName: String): Boolean {
        return try {
            val intent = pm.getLeanbackLaunchIntentForPackage(packageName)
                ?: pm.getLaunchIntentForPackage(packageName)
            if (intent != null) {
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(intent)
                CoroutineScope(Dispatchers.IO).launch {
                    safeUpdateLastLaunched(packageName, System.currentTimeMillis())
                }
                true
            } else {
                false
            }
        } catch (e: Exception) {
            Log.w(TAG, "Failed to launch $packageName", e)
            false
        }
    }

    override fun hideApp(packageName: String) {
        CoroutineScope(Dispatchers.IO).launch {
            safeUpdateHidden(packageName, true)
        }
    }

    override fun showApp(packageName: String) {
        CoroutineScope(Dispatchers.IO).launch {
            safeUpdateHidden(packageName, false)
        }
    }

    override fun toggleFavorite(packageName: String) {
        Log.d(TAG, "toggleFavorite not yet implemented for $packageName")
    }

    override fun isFavorite(packageName: String): Boolean {
        return false
    }

    override fun refreshApps() {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                discoverAndSaveApps()
            } catch (e: Exception) {
                Log.e(TAG, "Failed to refresh apps", e)
            }
        }
    }

    override fun uninstallApp(packageName: String): Boolean {
        if (isSystemApp(packageName)) {
            Log.w(TAG, "Refusing to uninstall system app: $packageName")
            return false
        }
        return try {
            val intent = Intent(Intent.ACTION_DELETE).setData(android.net.Uri.parse("package:$packageName"))
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
            true
        } catch (e: Exception) {
            Log.w(TAG, "Failed to uninstall $packageName", e)
            false
        }
    }

    // ============ Safe DB wrappers (suspend, with error handling) ============

    private suspend fun safeGetAllApps(): List<AppEntity> {
        return try {
            db.appDao().getAllApps().first()
        } catch (e: Exception) {
            Log.e(TAG, "Room read failed, returning empty", e)
            emptyList()
        }
    }

    private suspend fun safeGetAllCategories(): List<CategoryEntity> {
        return try {
            db.categoryDao().getAllCategories().first()
        } catch (e: Exception) {
            Log.e(TAG, "Room read categories failed, returning empty", e)
            emptyList()
        }
    }

    private suspend fun safeGetAppsInCategory(categoryId: Int): List<String> {
        return try {
            db.categoryDao().getAppsInCategory(categoryId)
        } catch (e: Exception) {
            Log.e(TAG, "Room read apps in category failed", e)
            emptyList()
        }
    }

    private suspend fun safeGetApp(packageName: String): AppEntity? {
        return try {
            db.appDao().getApp(packageName)
        } catch (e: Exception) {
            Log.e(TAG, "Room read app failed: $packageName", e)
            null
        }
    }

    private suspend fun safeUpdateHidden(packageName: String, hidden: Boolean) {
        try {
            if (hidden) {
                db.appDao().hideApp(packageName)
            } else {
                db.appDao().showApp(packageName)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Room update hidden failed: $packageName", e)
        }
    }

    private suspend fun safeUpdateLastLaunched(packageName: String, timestamp: Long) {
        try {
            db.appDao().updateLastLaunched(packageName, timestamp)
        } catch (e: Exception) {
            Log.e(TAG, "Room update last launched failed: $packageName", e)
        }
    }

    // ============ App discovery with per-app error handling ============

    private fun discoverAndSaveApps() {
        val tvApps = mutableListOf<AppEntity>()
        val nonTvApps = mutableListOf<AppEntity>()

        // Query LEANBACK_LAUNCHER (TV apps)
        val tvIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LEANBACK_LAUNCHER)
        try {
            pm.queryIntentActivities(tvIntent, 0).forEach { resolveInfo ->
                try {
                    val ai = resolveInfo.activityInfo
                    if (ai == null) return@forEach
                    tvApps.add(AppEntity(
                        packageName = ai.packageName,
                        name = safeLoadLabel(ai),
                        version = safeGetVersion(ai.packageName),
                        isTvApp = true,
                        isHidden = false,
                        lastLaunchedAt = 0,
                        action = null
                    ))
                } catch (e: Exception) {
                    Log.w(TAG, "Skipping TV app during discovery", e)
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to query LEANBACK_LAUNCHER apps", e)
        }

        // Query LAUNCHER (non-TV / sideloaded)
        val launcherIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        try {
            pm.queryIntentActivities(launcherIntent, 0).forEach { resolveInfo ->
                try {
                    val ai = resolveInfo.activityInfo
                    if (ai == null) return@forEach
                    val alreadyTv = tvApps.any { it.packageName == ai.packageName }
                    if (!alreadyTv) {
                        nonTvApps.add(AppEntity(
                            packageName = ai.packageName,
                            name = safeLoadLabel(ai),
                            version = safeGetVersion(ai.packageName),
                            isTvApp = false,
                            isHidden = false,
                            lastLaunchedAt = 0,
                            action = null
                        ))
                    }
                } catch (e: Exception) {
                    Log.w(TAG, "Skipping launcher app during discovery", e)
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to query LAUNCHER apps", e)
        }

        try {
            db.appDao().insertApps(tvApps + nonTvApps)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to insert apps into database", e)
        }
    }

    private fun safeLoadLabel(ai: PackageManager.ActivityInfo): String {
        return try {
            ai.loadLabel(pm).toString()
        } catch (e: Exception) {
            ai.packageName
        }
    }

    private fun safeGetVersion(packageName: String): String {
        return try {
            pm.getPackageInfo(packageName, 0).versionName ?: ""
        } catch (e: Exception) {
            ""
        }
    }

    private fun isSystemApp(packageName: String): Boolean {
        return try {
            val info = pm.getApplicationInfo(packageName, 0)
            (info.flags and ApplicationInfo.FLAG_SYSTEM) != 0
        } catch (e: Exception) {
            false
        }
    }

    private fun entityToAppInfo(entity: AppEntity): AppInfo {
        return AppInfo(
            packageName = entity.packageName,
            name = entity.name,
            version = entity.version,
            isHidden = entity.isHidden,
            isTvApp = entity.isTvApp,
            isSideloaded = !entity.isTvApp,
            lastLaunchedAt = entity.lastLaunchedAt,
            action = entity.action
        )
    }
}