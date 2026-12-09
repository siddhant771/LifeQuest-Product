package com.app.lifequest.data.dto.remote

data class CreateGoalRequest(
        val title: String,
        val description: String?,
        val category: String,
        val currentLevel: String?,
        val targetOutcome: String?,
        val startDate: String,
        val targetDate: String?,
        val dailyMinutes: Int
)