package com.app.lifequest.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "mission_cache")
data class MissionCacheEntity(
    @PrimaryKey val missionId: String,
    val goalId: String,
    val jsonPayload: String,
    val cachedAt: Long,
    @ColumnInfo(defaultValue = "''") val ownerUserId: String = ""
)
