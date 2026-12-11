package com.app.lifequest.domain.repository
import com.app.lifequest.data.dto.remote.*

interface WeeklyTargetRepository {
    suspend fun getWeeklyTargets(milestoneId: String): List<WeeklyTargetResponse>
    suspend fun createWeeklyTarget(request: CreateWeeklyTargetRequest): WeeklyTargetResponse
}
