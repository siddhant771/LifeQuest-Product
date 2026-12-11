package com.app.lifequest.data.dto.remote.api

import com.app.lifequest.data.dto.remote.*
import retrofit2.http.*

interface ProofApi {
    @POST("api/v1/missions/{missionId}/proofs")
    suspend fun submit(@Path("missionId") missionId: String, @Body request: SubmitProofRequest): ProofResponse

    @GET("api/v1/missions/{missionId}/proofs")
    suspend fun list(@Path("missionId") missionId: String): List<ProofResponse>

    @GET("api/v1/progress/summary")
    suspend fun progress(): ProgressSummaryResponse

    @GET("api/v1/achievements")
    suspend fun achievements(): List<AchievementResponse>
}
