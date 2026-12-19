package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        UserProfile::class,
        PushupSession::class,
        ProgressPhoto::class,
        RankChangeLog::class
    ],
    version = 2,
    exportSchema = false
)
abstract class OlymposDatabase : RoomDatabase() {
    abstract fun olymposDao(): OlymposDao

    companion object {
        @Volatile
        private var INSTANCE: OlymposDatabase? = null

        fun getInstance(context: Context): OlymposDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    OlymposDatabase::class.java,
                    "olympos_database.db"
                ).fallbackToDestructiveMigration()
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
