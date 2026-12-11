package com.app.lifequest.domain.repository
import com.app.lifequest.data.dto.remote.*

interface MilestoneRepository {
    suspend fun getMilestones(roadmapId: String): List<MilestoneResponse>
    suspend fun createMilestone(request: CreateMilestoneRequest): MilestoneResponse
}
