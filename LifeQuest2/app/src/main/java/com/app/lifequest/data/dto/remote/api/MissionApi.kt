package com.app.lifequest.data.dto.remote.api

import com.app.lifequest.data.dto.remote.CreateMissionRequest
import com.app.lifequest.data.dto.remote.CreateMissionSeriesRequest
import com.app.lifequest.data.dto.remote.MissionResponse
import com.app.lifequest.data.dto.remote.UpdateMissionRequest
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PATCH
import retrofit2.http.Path
import retrofit2.http.Query
import retrofit2.http.PUT
import retrofit2.http.DELETE

interface MissionApi {
    @POST("api/v1/missions")
    suspend fun createMission(@Body request: CreateMissionRequest): MissionResponse

    @POST("api/v1/missions/series")
    suspend fun createMissionSeries(@Body request: CreateMissionSeriesRequest): List<MissionResponse>

    @GET("api/v1/missions/series/{seriesId}")
    suspend fun getMissionSeries(@Path("seriesId") seriesId: String): List<MissionResponse>

    @DELETE("api/v1/missions/series/{seriesId}/future")
    suspend fun cancelFutureSeriesOccurrences(@Path("seriesId") seriesId: String): Int

    @PUT("api/v1/missions/{missionId}")
    suspend fun updateMission(
        @Path("missionId") missionId: String,
        @Body request: UpdateMissionRequest
    ): MissionResponse

    @GET("api/v1/missions/goal/{goalId}")
    suspend fun getMissionsByGoal(@Path("goalId") goalId: String): List<MissionResponse>

    @GET("api/v1/missions/goal/{goalId}/date/{date}")
    suspend fun getMissionsByDate(
        @Path("goalId") goalId: String,
        @Path("date") date: String
    ): List<MissionResponse>

    @PATCH("api/v1/missions/{missionId}/status")
    suspend fun updateMissionStatus(
        @Path("missionId") missionId: String,
        @Query("status") status: String
    ): MissionResponse
}