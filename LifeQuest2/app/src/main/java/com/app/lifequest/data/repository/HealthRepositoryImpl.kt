package com.app.lifequest.data.repository

import com.app.lifequest.data.dto.HealthResponse
import com.app.lifequest.data.remote.api.HealthApi


class HealthRepositoryImpl(
    private val healthApi: HealthApi
) : HealthRepository {

    override suspend fun getHealth(): HealthResponse {
        return healthApi.getHealth()
    }
}