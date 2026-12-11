package com.app.lifequest.data.dto.remote.network

import com.app.lifequest.data.repository.*
import com.app.lifequest.domain.repository.*

object NetworkModule {
    private val authApi = RetrofitClient.createAuthApi()
    private val healthApi = RetrofitClient.createHealthApi()
    private val profileApi = RetrofitClient.createProfileApi()
    private val goalApi = RetrofitClient.createGoalApi()
    private val roadmapApi = RetrofitClient.createRoadmapApi()
    private val milestoneApi = RetrofitClient.createMilestoneApi()
    private val weeklyTargetApi = RetrofitClient.createWeeklyTargetApi()
    private val missionApi = RetrofitClient.createMissionApi()

    val authRepository = AuthRepository(authApi)
    val healthRepository: HealthRepository = HealthRepositoryImpl(healthApi)
    val profileRepository: ProfileRepository = ProfileRepositoryImpl(profileApi)
    val goalRepository: GoalRepository = GoalRepositoryImpl(goalApi)
    val roadmapRepository: RoadmapRepository = RoadmapRepositoryImpl(roadmapApi)
    val milestoneRepository: MilestoneRepository = MilestoneRepositoryImpl(milestoneApi)
    val weeklyTargetRepository: WeeklyTargetRepository = WeeklyTargetRepositoryImpl(weeklyTargetApi)
    val missionRepository = MissionRepository(missionApi)
}