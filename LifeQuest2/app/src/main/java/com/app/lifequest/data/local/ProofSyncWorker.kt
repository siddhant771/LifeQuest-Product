package com.app.lifequest.data.local

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.app.lifequest.data.dto.remote.SubmitProofRequest
import com.app.lifequest.data.dto.remote.api.ProofApi
import com.app.lifequest.data.dto.remote.network.RetrofitClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import retrofit2.HttpException
import java.io.IOException

class ProofSyncWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        LifeQuestDatabase.initialize(applicationContext)
        val dao = LifeQuestDatabase.get().offlineDao()
        val api = RetrofitClient.retrofit.create(ProofApi::class.java)
        try {
            dao.pendingProofs().forEach { proof ->
                api.submit(proof.missionId, SubmitProofRequest(proof.evidenceType, proof.evidenceContent))
                dao.deleteProof(proof.id)
            }
            Result.success()
        } catch (e: IOException) {
            Result.retry()
        } catch (e: HttpException) {
            if (e.code() >= 500 || e.code() == 429) Result.retry() else Result.failure()
        } catch (_: Exception) {
            Result.retry()
        }
    }
}
