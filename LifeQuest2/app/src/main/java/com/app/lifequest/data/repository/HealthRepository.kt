package com.app.lifequest.data.repository

import com.app.lifequest.data.dto.HealthResponse


interface HealthRepository {
    suspend fun getHealth(): HealthResponse
}