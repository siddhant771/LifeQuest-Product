package com.app.lifequest.data.dto.remote

data class AchievementResponse(
    val key: String,
    val title: String,
    val description: String,
    val icon: String,
    val threshold: Int,
    val currentValue: Int,
    val unlocked: Boolean,
    val unlockedAt: String?
)
