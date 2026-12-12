package com.app.lifequest.data.repository
import com.app.lifequest.data.dto.remote.CreateMilestoneRequest
import com.app.lifequest.data.dto.remote.api.MilestoneApi
import com.app.lifequest.domain.repository.MilestoneRepository
import javax.inject.Inject

class MilestoneRepositoryImpl @Inject constructor(private val api: MilestoneApi) : MilestoneRepository {
    override suspend fun getMilestones(roadmapId: String) = api.getMilestones(roadmapId)
    override suspend fun createMilestone(request: CreateMilestoneRequest) = api.createMilestone(request)
}
