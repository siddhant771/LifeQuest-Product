package com.app.lifequest.data.dto.remote

data class ProfileUpdateRequest(
    val bio: String?,
    val avatarUrl: String?,
    val timezone: String?
)