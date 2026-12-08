package com.app.lifequest.data.remote.network



import com.app.lifequest.data.repository.HealthRepository
import com.app.lifequest.data.repository.HealthRepositoryImpl
import com.app.lifequest.data.repository.ProfileRepositoryImpl
import com.app.lifequest.domain.repository.ProfileRepository


object NetworkModule {

    private val healthApi = RetrofitClient.createHealthApi()
    private val profileApi = RetrofitClient.createProfileApi()

    val healthRepository: HealthRepository =
        HealthRepositoryImpl(healthApi)


    val profileRepository: ProfileRepository =
        ProfileRepositoryImpl(profileApi)

}