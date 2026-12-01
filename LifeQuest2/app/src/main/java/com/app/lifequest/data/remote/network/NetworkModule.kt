package com.app.lifequest.data.remote.network



import com.app.lifequest.data.repository.HealthRepository
import com.app.lifequest.data.repository.HealthRepositoryImpl


object NetworkModule {

    private val healthApi = RetrofitClient.createHealthApi()

    val healthRepository: HealthRepository =
        HealthRepositoryImpl(healthApi)
}