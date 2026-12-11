package com.app.lifequest.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface OfflineDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun enqueueProof(proof: PendingProofEntity)

    @Query("SELECT * FROM pending_proofs ORDER BY createdAt ASC")
    suspend fun pendingProofs(): List<PendingProofEntity>

    @Query("DELETE FROM pending_proofs WHERE id = :id")
    suspend fun deleteProof(id: String)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun cacheMissions(items: List<MissionCacheEntity>)

    @Query("SELECT * FROM mission_cache WHERE goalId = :goalId ORDER BY cachedAt DESC")
    suspend fun missionsForGoal(goalId: String): List<MissionCacheEntity>

    @Query("DELETE FROM mission_cache WHERE goalId = :goalId")
    suspend fun clearMissionCache(goalId: String)
}
