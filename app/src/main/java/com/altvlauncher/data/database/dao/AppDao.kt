package com.altvlauncher.data.database.dao

import androidx.room.*
import com.altvlauncher.data.database.entity.AppEntity
import java.util.List
import kotlinx.coroutines.flow.Flow

@Dao
interface AppDao {

    @Query("SELECT * FROM apps WHERE isHidden = 0 ORDER BY name ASC")
    fun getVisibleApps(): Flow<List<AppEntity>>

    @Query("SELECT * FROM apps ORDER BY name ASC")
    fun getAllApps(): Flow<List<AppEntity>>

    @Query("SELECT * FROM apps WHERE packageName = :packageName")
    suspend fun getApp(packageName: String): AppEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertApp(app: AppEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertApps(apps: List<AppEntity>)

    @Update
    suspend fun updateApp(app: AppEntity)

    @Delete
    suspend fun deleteApp(app: AppEntity)

    @Query("UPDATE apps SET isHidden = 1 WHERE packageName = :packageName")
    suspend fun hideApp(packageName: String)

    @Query("UPDATE apps SET isHidden = 0 WHERE packageName = :packageName")
    suspend fun showApp(packageName: String)

    @Query("UPDATE apps SET lastLaunchedAt = :timestamp WHERE packageName = :packageName")
    suspend fun updateLastLaunched(packageName: String, timestamp: Long)
}