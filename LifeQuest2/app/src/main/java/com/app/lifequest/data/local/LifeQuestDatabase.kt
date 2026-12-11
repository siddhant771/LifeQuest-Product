package com.app.lifequest.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [PendingProofEntity::class, MissionCacheEntity::class], version = 1, exportSchema = false)
abstract class LifeQuestDatabase : RoomDatabase() {
    abstract fun offlineDao(): OfflineDao

    companion object {
        @Volatile private var INSTANCE: LifeQuestDatabase? = null

        fun initialize(context: Context) {
            if (INSTANCE == null) synchronized(this) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(
                        context.applicationContext,
                        LifeQuestDatabase::class.java,
                        "lifequest-local.db"
                    ).build()
                }
            }
        }

        fun get(): LifeQuestDatabase = checkNotNull(INSTANCE) {
            "LifeQuestDatabase.initialize(context) must be called first"
        }
    }
}
