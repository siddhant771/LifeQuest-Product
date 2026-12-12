package com.app.lifequest.data.repository
import com.app.lifequest.data.dto.remote.CreateWeeklyTargetRequest
import com.app.lifequest.data.dto.remote.api.WeeklyTargetApi
import com.app.lifequest.domain.repository.WeeklyTargetRepository

class WeeklyTargetRepositoryImpl(private val api: WeeklyTargetApi) : WeeklyTargetRepository {
    override suspend fun getWeeklyTargets(milestoneId: String) = api.getWeeklyTargets(milestoneId)
    override suspend fun createWeeklyTarget(request: CreateWeeklyTargetRequest) = api.createWeeklyTarget(request)
}
