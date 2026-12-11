package com.app.lifequest.data.dto.remote

data class LoginRequest(
    val email: String,
    val password: String
)

data class RegisterRequest(
    val displayName: String,
    val email: String,
    val password: String
)

data class AuthResponse(
    val accessToken: String,
    val tokenType: String,
    val expiresAt: String,
    val userId: String,
    val displayName: String,
    val email: String
)

data class RegisterResponse(
    val id: String,
    val displayName: String,
    val email: String,
    val message: String
)