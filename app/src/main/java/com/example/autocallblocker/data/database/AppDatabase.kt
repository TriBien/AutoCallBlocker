package com.example.autocallblocker.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [BlockingRuleEntity::class, BlockedCallEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun blockingRuleDao(): BlockingRuleDao
    abstract fun blockedCallDao(): BlockedCallDao

    companion object {
        const val NAME = "auto_call_blocker.db"

        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    NAME
                ).build().also { INSTANCE = it }
            }
        }
    }
}
