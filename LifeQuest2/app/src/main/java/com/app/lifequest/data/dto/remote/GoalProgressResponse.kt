package com.app.lifequest.data.dto.remote

data class GoalProgressResponse(
    val totalMissions: Long,
    val completedMissions: Long,
    val inProgressMissions: Long,
    val pendingMissions: Long,
    val submittedMissions: Long,
    val skippedMissions: Long,
    val completionPercentage: Int
)
