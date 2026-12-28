package com.altvlauncher.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.altvlauncher.data.database.entity.AppCategoryEntity
import com.altvlauncher.data.database.entity.AppEntity
import com.altvlauncher.data.database.entity.CategoryEntity
import com.altvlauncher.data.database.dao.AppDao
import com.altvlauncher.data.database.dao.CategoryDao

@Database(
    entities = [AppEntity::class, CategoryEntity::class, AppCategoryEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun appDao(): AppDao
    abstract fun categoryDao(): CategoryDao

    companion object {
        @Volatile private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "al_tv_launcher.db"
                )
                .fallbackToDestructiveMigration()
                .build()
                .also { INSTANCE = it }
            }
        }
    }
}