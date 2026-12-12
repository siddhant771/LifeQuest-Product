package com.app.lifequest.data.repository

import com.app.lifequest.data.dto.remote.CreateGoalRequest
import com.app.lifequest.data.dto.remote.api.GoalApi
import com.app.lifequest.domain.repository.GoalRepository
import javax.inject.Inject


class GoalRepositoryImpl @Inject constructor(
    private val goalApi: GoalApi
) : GoalRepository {

    override suspend fun createGoal(request: CreateGoalRequest) =
        goalApi.createGoal(request)

    override suspend fun getAllGoals() =
        goalApi.getAllGoals()

    override suspend fun getGoal(goalId: String) =
        goalApi.getGoal(goalId)

    override suspend fun getGoalsByStatus(status: String) =
        goalApi.getGoalsByStatus(status)

    override suspend fun updateGoalStatus(goalId: String, status: String) =
        goalApi.updateGoalStatus(goalId, status)
}
