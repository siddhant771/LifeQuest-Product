package com.app.lifequest.data.repository

import com.app.lifequest.data.dto.remote.AuthResponse
import com.app.lifequest.data.dto.remote.LoginRequest
import com.app.lifequest.data.dto.remote.RegisterRequest
import com.app.lifequest.data.dto.remote.RegisterResponse
import com.app.lifequest.data.dto.remote.api.AuthApi
import com.app.lifequest.data.dto.remote.network.TokenStorage
import javax.inject.Inject

class AuthRepository @Inject constructor(private val authApi: AuthApi) {

    suspend fun register(
        displayName: String,
        email: String,
        password: String
    ): RegisterResponse {
        return authApi.register(
            RegisterRequest(
                displayName = displayName.trim(),
                email = email.trim(),
                password = password
            )
        )
    }

    suspend fun login(email: String, password: String): AuthResponse {
        val response = authApi.login(
            LoginRequest(email = email.trim(), password = password)
        )
        TokenStorage.saveAccessToken(response.accessToken, response.userId)
        return response
    }

    fun logout() {
        TokenStorage.clear()
    }
}
