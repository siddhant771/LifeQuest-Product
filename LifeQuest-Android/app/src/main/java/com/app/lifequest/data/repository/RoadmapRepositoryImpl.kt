package com.app.lifequest.data.repository
import com.app.lifequest.data.dto.remote.CreateRoadmapRequest
import com.app.lifequest.data.dto.remote.api.RoadmapApi
import com.app.lifequest.domain.repository.RoadmapRepository
import javax.inject.Inject

class RoadmapRepositoryImpl @Inject constructor(private val api: RoadmapApi) : RoadmapRepository {
    override suspend fun getRoadmaps(goalId: String) = api.getRoadmaps(goalId)
    override suspend fun createRoadmap(request: CreateRoadmapRequest) = api.createRoadmap(request)
    override suspend fun generateRoadmap(goalId: String) = api.generateRoadmap(goalId)
}
