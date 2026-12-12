package com.app.lifequest.data.dto.remote

data class CreateMilestoneRequest(val roadmapId: String, val title: String, val description: String?, val sequenceNumber: Int, val startDate: String, val targetDate: String?)
data class MilestoneResponse(val id: String, val roadmapId: String, val title: String, val description: String?, val sequenceNumber: Int, val startDate: String, val targetDate: String?, val status: String, val createdAt: String, val updatedAt: String)
