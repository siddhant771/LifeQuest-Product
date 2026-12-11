package com.app.lifequest.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(entities = [PendingProofEntity::class, MissionCacheEntity::class], version = 2, exportSchema = false)
abstract class LifeQuestDatabase : RoomDatabase() {
    abstract fun offlineDao(): OfflineDao

    companion object {
        @Volatile private var INSTANCE: LifeQuestDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("ALTER TABLE pending_proofs ADD COLUMN ownerUserId TEXT NOT NULL DEFAULT ''")
            }
        }

        fun initialize(context: Context) {
            if (INSTANCE == null) synchronized(this) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(
                        context.applicationContext,
                        LifeQuestDatabase::class.java,
                        "lifequest-local.db"
                    ).addMigrations(MIGRATION_1_2).build()
                }
            }
        }

        fun get(): LifeQuestDatabase = checkNotNull(INSTANCE) {
            "LifeQuestDatabase.initialize(context) must be called first"
        }
    }
}
