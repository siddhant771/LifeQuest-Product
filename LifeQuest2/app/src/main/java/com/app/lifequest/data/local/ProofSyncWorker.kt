package com.app.lifequest.data.local

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.app.lifequest.data.dto.remote.SubmitProofRequest
import com.app.lifequest.data.dto.remote.api.ProofApi
import com.app.lifequest.data.dto.remote.network.RetrofitClient
import com.app.lifequest.data.dto.remote.network.TokenStorage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import retrofit2.HttpException
import java.io.IOException

class ProofSyncWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        LifeQuestDatabase.initialize(applicationContext)
        val dao = LifeQuestDatabase.get().offlineDao()
        val activeUserId = TokenStorage.getUserId() ?: return@withContext Result.success()
        val activeToken = TokenStorage.getAccessToken() ?: return@withContext Result.success()
        val api = RetrofitClient.createProofApi(activeToken)
        try {
            for (proof in dao.pendingProofs(activeUserId)) {
                // Stop this account's sync if the user logs out or switches accounts mid-run.
                if (TokenStorage.getUserId() != activeUserId) return@withContext Result.success()
                try {
                    api.submit(proof.missionId, SubmitProofRequest(proof.evidenceType, proof.evidenceContent))
                    dao.deleteProof(proof.id)
                } catch (http: HttpException) {
                    if (http.code() >= 500 || http.code() == 429) return@withContext Result.retry()
                    // Do not issue a reconciliation request using a different account's session.
                    if (TokenStorage.getUserId() != activeUserId) return@withContext Result.success()
                    // A previous attempt may have reached the server but timed out before local deletion.
                    val alreadyReceived = runCatching { api.list(proof.missionId) }.getOrNull()
                        ?.any { it.evidenceType == proof.evidenceType &&
                            it.evidenceContent == proof.evidenceContent && it.status != "REJECTED" } == true
                    if (alreadyReceived) dao.deleteProof(proof.id) else return@withContext Result.failure()
                }
            }
            Result.success()
        } catch (_: IOException) {
            Result.retry()
        } catch (_: Exception) {
            Result.retry()
        }
    }
}
