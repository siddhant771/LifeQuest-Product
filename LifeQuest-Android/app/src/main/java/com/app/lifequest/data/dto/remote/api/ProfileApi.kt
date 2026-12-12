package com.app.lifequest.data.dto.remote.api



import com.app.lifequest.data.dto.remote.ProfileResponse;
import com.app.lifequest.data.dto.remote.ProfileUpdateRequest;

import retrofit2.http.*

interface ProfileApi {

    @POST("api/v1/users/me/profile")
    suspend fun createProfile(): ProfileResponse

    @GET("api/v1/users/me/profile")
    suspend fun getProfile(): ProfileResponse

    @PUT("api/v1/users/me/profile")
    suspend fun updateProfile(
            @Body request:ProfileUpdateRequest
    ): ProfileResponse
}