package com.app.lifequest.data.dto.remote

data class CreateWeeklyTargetRequest(val milestoneId: String, val title: String, val description: String?, val weekNumber: Int, val startDate: String, val endDate: String)
data class WeeklyTargetResponse(val id: String, val milestoneId: String, val title: String, val description: String?, val weekNumber: Int, val startDate: String, val endDate: String, val status: String, val createdAt: String, val updatedAt: String)
