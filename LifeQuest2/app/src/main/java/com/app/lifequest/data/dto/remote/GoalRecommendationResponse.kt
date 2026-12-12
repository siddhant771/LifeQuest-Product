package com.app.lifequest.data.dto.remote

data class GoalRecommendationResponse(
    val code: String,
    val title: String,
    val explanation: String,
    val action: String,
    val missionId: String?,
    val suggestedDate: String?
)

