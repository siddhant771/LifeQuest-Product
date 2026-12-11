package com.app.lifequest.data.dto.remote.api
import com.app.lifequest.data.dto.remote.*
import retrofit2.http.*

interface RoadmapApi {
    @POST("api/v1/roadmaps") suspend fun createRoadmap(@Body request: CreateRoadmapRequest): RoadmapResponse
    @GET("api/v1/roadmaps/goal/{goalId}") suspend fun getRoadmaps(@Path("goalId") goalId: String): List<RoadmapResponse>
}
