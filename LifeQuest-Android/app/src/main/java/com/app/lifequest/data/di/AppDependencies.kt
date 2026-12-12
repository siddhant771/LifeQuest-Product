package com.app.lifequest.data.di

import androidx.compose.runtime.staticCompositionLocalOf
import com.app.lifequest.data.dto.remote.api.AssessmentApi
import com.app.lifequest.data.dto.remote.api.GoalApi
import com.app.lifequest.data.dto.remote.api.MissionApi
import com.app.lifequest.data.dto.remote.api.ProofApi
import com.app.lifequest.data.repository.AuthRepository
import com.app.lifequest.data.repository.MissionRepository
import com.app.lifequest.domain.repository.*
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AppDependencies @Inject constructor(
    val authRepository: AuthRepository,
    val profileRepository: ProfileRepository,
    val goalRepository: GoalRepository,
    val roadmapRepository: RoadmapRepository,
    val milestoneRepository: MilestoneRepository,
    val weeklyTargetRepository: WeeklyTargetRepository,
    val missionRepository: MissionRepository,
    val goalApi: GoalApi,
    val proofApi: ProofApi,
    val missionApi: MissionApi,
    val assessmentApi: AssessmentApi
)

val LocalAppDependencies = staticCompositionLocalOf<AppDependencies?> { null }
