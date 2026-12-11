package com.app.lifequest.data.local

import android.content.Context
import androidx.work.Constraints
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import java.util.UUID
import com.app.lifequest.data.dto.remote.network.TokenStorage

object OfflineProofQueue {
    suspend fun enqueue(context: Context, missionId: String, evidenceType: String, evidenceContent: String) {
        LifeQuestDatabase.initialize(context)
        val ownerUserId = TokenStorage.getUserId() ?: throw IllegalStateException("Sign in before queuing proof")
        val id = UUID.randomUUID().toString()
        LifeQuestDatabase.get().offlineDao().enqueueProof(
            PendingProofEntity(id, missionId, evidenceType, evidenceContent, System.currentTimeMillis(), ownerUserId)
        )
        schedule(context)
    }

    fun schedule(context: Context) {
        val constraints = Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build()
        val request = OneTimeWorkRequestBuilder<ProofSyncWorker>()
            .setConstraints(constraints)
            .build()
        WorkManager.getInstance(context).enqueueUniqueWork(
            "lifequest-proof-sync",
            ExistingWorkPolicy.APPEND_OR_REPLACE,
            request
        )
    }
}
