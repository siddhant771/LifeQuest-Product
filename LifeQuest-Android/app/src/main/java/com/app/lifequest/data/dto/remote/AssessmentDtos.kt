package com.app.lifequest.data.dto.remote

data class AssessmentRequest(
    val confidenceLevel: Int,
    val hoursPerWeek: Int,
    val experienceLevel: String,
    val baselineNotes: String?,
    val targetDate: String?
)

data class AssessmentResponse(
    val id: String,
    val goalId: String,
    val confidenceLevel: Int,
    val hoursPerWeek: Int,
    val experienceLevel: String,
    val baselineNotes: String?,
    val targetDate: String?,
    val createdAt: String,
    val recommendedWeeklyLoad: String
)
