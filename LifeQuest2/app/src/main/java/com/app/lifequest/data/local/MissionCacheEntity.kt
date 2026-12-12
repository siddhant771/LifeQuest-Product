package com.app.lifequest.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "mission_cache",
    indices = [Index(value = ["goalId", "ownerUserId", "cachedAt"])]
)
data class MissionCacheEntity(
    @PrimaryKey val missionId: String,
    val goalId: String,
    val jsonPayload: String,
    val cachedAt: Long,
    @ColumnInfo(defaultValue = "''") val ownerUserId: String = ""
)
