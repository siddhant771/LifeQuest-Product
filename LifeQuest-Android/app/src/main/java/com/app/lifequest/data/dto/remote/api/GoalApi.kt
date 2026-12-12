package com.app.lifequest.data.dto.remote.api

import com.app.lifequest.data.dto.remote.CreateGoalRequest
import com.app.lifequest.data.dto.remote.GoalProgressResponse
import com.app.lifequest.data.dto.remote.GoalResponse
import com.app.lifequest.data.dto.remote.GoalRecommendationResponse
import retrofit2.http.*

interface GoalApi {
    @POST("api/v1/goals")
    suspend fun createGoal(@Body request: CreateGoalRequest): GoalResponse

    @GET("api/v1/goals")
    suspend fun getAllGoals(): List<GoalResponse>

    @GET("api/v1/goals/{goalId}")
    suspend fun getGoal(@Path("goalId") goalId: String): GoalResponse

    @GET("api/v1/goals/status/{status}")
    suspend fun getGoalsByStatus(@Path("status") status: String): List<GoalResponse>

    @PATCH("api/v1/goals/{goalId}/status")
    suspend fun updateGoalStatus(
        @Path("goalId") goalId: String,
        @Query("status") status: String
    ): GoalResponse

    @GET("api/v1/goals/{goalId}/progress")
    suspend fun getProgress(@Path("goalId") goalId: String): GoalProgressResponse

    @GET("api/v1/goals/{goalId}/recommendations")
    suspend fun getRecommendations(@Path("goalId") goalId: String): List<GoalRecommendationResponse>
}

