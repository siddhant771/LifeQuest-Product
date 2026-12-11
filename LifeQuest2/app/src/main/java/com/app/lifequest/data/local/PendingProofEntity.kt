package com.app.lifequest.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "pending_proofs")
data class PendingProofEntity(
    @PrimaryKey val id: String,
    val missionId: String,
    val evidenceType: String,
    val evidenceContent: String,
    val createdAt: Long,
    @ColumnInfo(defaultValue = "''") val ownerUserId: String = ""
)
