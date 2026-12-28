package com.altvlauncher.data.database.dao

import androidx.room.*
import com.altvlauncher.data.database.entity.CategoryEntity
import java.util.List
import kotlinx.coroutines.flow.Flow

@Dao
interface CategoryDao {

    @Query("SELECT * FROM categories ORDER BY order ASC")
    fun getAllCategories(): Flow<List<CategoryEntity>>

    @Query("SELECT * FROM categories WHERE id = :id")
    suspend fun getCategory(id: Int): CategoryEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCategory(category: CategoryEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCategories(categories: List<CategoryEntity>)

    @Update
    suspend fun updateCategory(category: CategoryEntity)

    @Delete
    suspend fun deleteCategory(category: CategoryEntity)

    @Query("SELECT ac.appPackageName, ac.appOrder FROM app_categories ac WHERE ac.categoryId = :categoryId ORDER BY ac.appOrder ASC")
    suspend fun getAppsInCategory(categoryId: Int): List<String>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAppCategory(ac: AppCategoryEntity)

    @Query("DELETE FROM app_categories WHERE categoryId = :categoryId AND appPackageName = :appPackageName")
    suspend fun removeAppFromCategory(categoryId: Int, appPackageName: String)
}