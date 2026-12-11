package com.app.lifequest.data.dto.remote.api
import com.app.lifequest.data.dto.remote.*
import retrofit2.http.*

interface WeeklyTargetApi {
    @POST("api/v1/weekly-targets") suspend fun createWeeklyTarget(@Body request: CreateWeeklyTargetRequest): WeeklyTargetResponse
    @GET("api/v1/weekly-targets/milestone/{milestoneId}") suspend fun getWeeklyTargets(@Path("milestoneId") milestoneId: String): List<WeeklyTargetResponse>
}
