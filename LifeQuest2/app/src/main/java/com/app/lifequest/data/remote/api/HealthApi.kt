package com.app.lifequest.data.remote.api

import com.app.lifequest.data.dto.HealthResponse
import retrofit2.http.GET

interface HealthApi {

    @GET("api/v1/health")
    suspend fun getHealth(): HealthResponse
}