package com.app.lifequest.data.dto.remote.network



import com.app.lifequest.data.dto.remote.api.GoalApi
import com.app.lifequest.data.dto.remote.api.HealthApi
import com.app.lifequest.data.dto.remote.api.ProfileApi
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {

    private const val BASE_URL = "http://192.168.1.2:8080/"

    private val loggingInterceptor =
        HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }

    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor(loggingInterceptor)
        .build()

    val retrofit: Retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(okHttpClient)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
    fun createHealthApi(): HealthApi {
        return retrofit.create(HealthApi::class.java)
    }
    fun createProfileApi(): ProfileApi {
        return retrofit.create(ProfileApi::class.java)
    }
    fun createGoalApi(): GoalApi {
        return retrofit.create(GoalApi::class.java)
    }
}