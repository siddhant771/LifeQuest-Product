package com.app.lifequest.data.dto.remote

data class ProfileResponse(
    val userId: String,
    val bio: String?,
    val avatarUrl: String?,
    val timezone: String,
    val onboardingCompleted: Boolean,
    val createdAt: String,
    val updatedAt: String
)