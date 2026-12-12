package com.app.lifequest.data.dto.remote.api

import com.app.lifequest.data.dto.remote.AssessmentRequest
import com.app.lifequest.data.dto.remote.AssessmentResponse
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

interface AssessmentApi {
    @POST("api/v1/goals/{goalId}/assessments")
    suspend fun submit(@Path("goalId") goalId: String, @Body request: AssessmentRequest): AssessmentResponse

    @GET("api/v1/goals/{goalId}/assessments")
    suspend fun history(@Path("goalId") goalId: String): List<AssessmentResponse>
}
