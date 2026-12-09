package com.app.lifequest.domain.repository

import com.app.lifequest.data.dto.remote.CreateGoalRequest
import com.app.lifequest.data.dto.remote.GoalResponse


interface GoalRepository {
    suspend fun createGoal(request: CreateGoalRequest): GoalResponse
    suspend fun getAllGoals(): List<GoalResponse>
    suspend fun getGoal(goalId: String): GoalResponse
    suspend fun getGoalsByStatus(status: String): List<GoalResponse>
    suspend fun updateGoalStatus(goalId: String, status: String): GoalResponse
}