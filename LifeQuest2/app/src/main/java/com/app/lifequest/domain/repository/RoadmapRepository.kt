package com.app.lifequest.domain.repository
import com.app.lifequest.data.dto.remote.*

interface RoadmapRepository {
    suspend fun getRoadmaps(goalId: String): List<RoadmapResponse>
    suspend fun createRoadmap(request: CreateRoadmapRequest): RoadmapResponse
    suspend fun generateRoadmap(goalId: String): List<RoadmapResponse>
}
