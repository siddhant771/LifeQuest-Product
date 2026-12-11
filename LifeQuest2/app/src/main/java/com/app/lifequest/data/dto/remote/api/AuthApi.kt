package com.app.lifequest.data.dto.remote.api

import com.app.lifequest.data.dto.remote.AuthResponse
import com.app.lifequest.data.dto.remote.LoginRequest
import com.app.lifequest.data.dto.remote.RegisterRequest
import com.app.lifequest.data.dto.remote.RegisterResponse
import retrofit2.http.Body
import retrofit2.http.POST

interface AuthApi {
    @POST("api/v1/auth/register")
    suspend fun register(@Body request: RegisterRequest): RegisterResponse

    @POST("api/v1/auth/login")
    suspend fun login(@Body request: LoginRequest): AuthResponse
}