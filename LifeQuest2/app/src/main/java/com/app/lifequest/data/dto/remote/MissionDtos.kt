package com.app.lifequest.data.dto.remote

data class CreateMissionRequest(
    val goalId: String,
    val weeklyTargetId: String?,
    val title: String,
    val description: String?,
    val missionType: String,
    val difficulty: String,
    val estimatedMinutes: Int,
    val scheduledDate: String,
    val dueDate: String?,
    val xpReward: Int
)

data class MissionResponse(
    val id: String,
    val goalId: String,
    val weeklyTargetId: String?,
    val recurrenceSeriesId: String? = null,
    val title: String,
    val description: String?,
    val missionType: String,
    val difficulty: String,
    val estimatedMinutes: Int,
    val scheduledDate: String,
    val dueDate: String?,
    val status: String,
    val xpReward: Int,
    val createdAt: String,
    val updatedAt: String,
    val completedAt: String?
)
data class UpdateMissionRequest(
    val weeklyTargetId: String?,
    val title: String,
    val description: String?,
    val missionType: String,
    val difficulty: String,
    val estimatedMinutes: Int,
    val scheduledDate: String,
    val dueDate: String?,
    val xpReward: Int
)

data class CreateMissionSeriesRequest(
    val goalId: String, val weeklyTargetId: String?, val title: String, val description: String?,
    val missionType: String, val difficulty: String, val estimatedMinutes: Int,
    val scheduledDate: String, val dueDate: String?, val xpReward: Int,
    val repeatPattern: String, val occurrences: Int
)
