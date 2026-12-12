package com.app.lifequest.data.dto.remote.network

import com.app.lifequest.BuildConfig
import com.app.lifequest.data.dto.remote.api.*
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {
    private val BASE_URL = BuildConfig.LIFEQUEST_BASE_URL.let { if (it.endsWith("/")) it else "$it/" }

    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        // Never log request bodies: login/register bodies contain passwords.
        // BASIC also avoids writing bearer-token headers to Logcat.
        level = HttpLoggingInterceptor.Level.BASIC
    }

    private val authInterceptor = okhttp3.Interceptor { chain ->
        val original = chain.request()
        val token = TokenStorage.getAccessToken()
        val request = if (token.isNullOrBlank()) {
            original
        } else {
            original.newBuilder()
                .header("Authorization", "Bearer $token")
                .build()
        }
        chain.proceed(request)
    }

    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor(authInterceptor)
        .addInterceptor(loggingInterceptor)
        .build()

    val retrofit: Retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(okHttpClient)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    fun createAuthApi(): AuthApi = retrofit.create(AuthApi::class.java)
    fun createHealthApi(): HealthApi = retrofit.create(HealthApi::class.java)
    fun createProfileApi(): ProfileApi = retrofit.create(ProfileApi::class.java)
    fun createGoalApi(): GoalApi = retrofit.create(GoalApi::class.java)
    fun createRoadmapApi(): RoadmapApi = retrofit.create(RoadmapApi::class.java)
    fun createMilestoneApi(): MilestoneApi = retrofit.create(MilestoneApi::class.java)
    fun createWeeklyTargetApi(): WeeklyTargetApi = retrofit.create(WeeklyTargetApi::class.java)
    fun createMissionApi(): MissionApi = retrofit.create(MissionApi::class.java)
    fun createProofApi(): ProofApi = retrofit.create(ProofApi::class.java)


    /**
     * Uses a fixed session token for reads that populate account-scoped offline cache.
     * The global interceptor must not substitute another account after a session switch.
     */
    fun createMissionApi(accessToken: String): MissionApi {
        require(accessToken.isNotBlank()) { "An account token is required for mission sync" }
        val pinnedAuthInterceptor = okhttp3.Interceptor { chain ->
            val request = chain.request().newBuilder()
                .header("Authorization", "Bearer $accessToken")
                .build()
            chain.proceed(request)
        }
        val pinnedClient = OkHttpClient.Builder()
            .addInterceptor(pinnedAuthInterceptor)
            .addInterceptor(loggingInterceptor)
            .build()
        val pinnedRetrofit = Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(pinnedClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
        return pinnedRetrofit.create(MissionApi::class.java)
    }

    /**
     * Creates an API client pinned to the token captured for one account's offline queue.
     * This prevents a concurrent account switch from changing the Authorization header
     * halfway through a background proof sync.
     */
    fun createProofApi(accessToken: String): ProofApi {
        require(accessToken.isNotBlank()) { "An account token is required for proof sync" }
        val pinnedAuthInterceptor = okhttp3.Interceptor { chain ->
            val request = chain.request().newBuilder()
                .header("Authorization", "Bearer $accessToken")
                .build()
            chain.proceed(request)
        }
        val pinnedClient = OkHttpClient.Builder()
            .addInterceptor(pinnedAuthInterceptor)
            .addInterceptor(loggingInterceptor)
            .build()
        val pinnedRetrofit = Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(pinnedClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
        return pinnedRetrofit.create(ProofApi::class.java)
    }

}