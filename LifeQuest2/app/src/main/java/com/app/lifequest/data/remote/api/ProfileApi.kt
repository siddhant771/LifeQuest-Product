package com.app.lifequest.data.remote.api;



import com.app.lifequest.data.dto.ProfileResponse;
import com.app.lifequest.data.dto.ProfileUpdateRequest;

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