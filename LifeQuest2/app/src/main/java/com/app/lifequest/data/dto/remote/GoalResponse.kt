package com.app.lifequest.data.dto.remote

data class GoalResponse(
    val id: String,
    val userId: String,
    val title: String,
    val description: String?,
    val category: String,
    val currentLevel: String?,
    val targetOutcome: String?,
    val startDate: String,
    val targetDate: String?,
    val dailyMinutes: Int,
    val status: String,
    val createdAt: String,
    val updatedAt: String
)