package com.app.lifequest.data.dto

data class ProfileUpdateRequest(
    val bio: String?,
    val avatarUrl: String?,
    val timezone: String?
)