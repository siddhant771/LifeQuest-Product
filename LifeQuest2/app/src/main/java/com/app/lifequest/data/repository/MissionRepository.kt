package com.app.lifequest.data.repository

import com.app.lifequest.data.dto.remote.CreateMissionRequest
import com.app.lifequest.data.dto.remote.MissionResponse
import com.app.lifequest.data.dto.remote.api.MissionApi

class MissionRepository(private val missionApi: MissionApi) {
    suspend fun createMission(request: CreateMissionRequest): MissionResponse =
        missionApi.createMission(request)

    suspend fun getMissionsByGoal(goalId: String): List<MissionResponse> =
        missionApi.getMissionsByGoal(goalId)

    suspend fun getMissionsByDate(goalId: String, date: String): List<MissionResponse> =
        missionApi.getMissionsByDate(goalId, date)

    suspend fun updateMissionStatus(missionId: String, status: String): MissionResponse =
        missionApi.updateMissionStatus(missionId, status)
}