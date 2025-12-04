package com.example.calendar.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import com.example.calendar.database.dao.EventDao
import com.example.calendar.database.entity.EventEntity

@Database(entities = [EventEntity::class], version = 2)
abstract class AppDatabase : RoomDatabase() {

    companion object {
        private var appDatabase: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            if (appDatabase != null) {
                return appDatabase!!
            }

            appDatabase = Room
                .databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "calendar-database"
                )
                // .fallbackToDestructiveMigration(true)
                .build()

            return appDatabase!!
        }


        suspend fun clearDatabase() {
            appDatabase?.clearAllTables()
        }
    }

    abstract fun eventDao(): EventDao
}