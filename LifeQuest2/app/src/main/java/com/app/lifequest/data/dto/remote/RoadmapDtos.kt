package com.app.lifequest.data.dto.remote

data class CreateRoadmapRequest(
    val goalId: String,
    val title: String,
    val description: String?,
    val startDate: String,
    val targetDate: String?
)

data class RoadmapResponse(
    val id: String,
    val goalId: String,
    val title: String,
    val description: String?,
    val version: Int,
    val status: String,
    val startDate: String,
    val targetDate: String?,
    val createdAt: String,
    val updatedAt: String
)
