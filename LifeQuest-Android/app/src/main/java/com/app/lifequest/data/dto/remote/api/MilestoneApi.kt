package com.app.lifequest.data.dto.remote.api
import com.app.lifequest.data.dto.remote.*
import retrofit2.http.*

interface MilestoneApi {
    @POST("api/v1/milestones") suspend fun createMilestone(@Body request: CreateMilestoneRequest): MilestoneResponse
    @GET("api/v1/milestones/roadmap/{roadmapId}") suspend fun getMilestones(@Path("roadmapId") roadmapId: String): List<MilestoneResponse>
}
