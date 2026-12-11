package com.app.lifequest.data.repository

import com.app.lifequest.data.dto.remote.CreateMissionRequest
import com.app.lifequest.data.dto.remote.MissionResponse
import com.app.lifequest.data.dto.remote.api.MissionApi
import com.app.lifequest.data.local.LifeQuestDatabase
import com.app.lifequest.data.local.MissionCacheEntity
import com.app.lifequest.data.dto.remote.network.TokenStorage
import com.google.gson.Gson

class MissionRepository(private val missionApi: MissionApi) {
    private val gson = Gson()

    suspend fun createMission(request: CreateMissionRequest): MissionResponse =
        missionApi.createMission(request)

    suspend fun getMissionsByGoal(goalId: String): List<MissionResponse> {
        val ownerUserId = TokenStorage.getUserId() ?: throw IllegalStateException("Sign in to view missions")
        return try {
            val remote = missionApi.getMissionsByGoal(goalId)
            val dao = LifeQuestDatabase.get().offlineDao()
            dao.clearMissionCache(goalId, ownerUserId)
            dao.cacheMissions(remote.map {
                MissionCacheEntity(it.id, goalId, gson.toJson(it), System.currentTimeMillis(), ownerUserId)
            })
            remote
        } catch (networkError: Exception) {
            val cached = LifeQuestDatabase.get().offlineDao().missionsForGoal(goalId, ownerUserId)
                .mapNotNull { runCatching { gson.fromJson(it.jsonPayload, MissionResponse::class.java) }.getOrNull() }
            if (cached.isNotEmpty()) cached else throw networkError
        }
    }

    suspend fun getMissionsByDate(goalId: String, date: String): List<MissionResponse> {
        val ownerUserId = TokenStorage.getUserId() ?: throw IllegalStateException("Sign in to view missions")
        return try {
            missionApi.getMissionsByDate(goalId, date)
        } catch (networkError: Exception) {
            val cached = LifeQuestDatabase.get().offlineDao().missionsForGoal(goalId, ownerUserId)
                .mapNotNull { runCatching { gson.fromJson(it.jsonPayload, MissionResponse::class.java) }.getOrNull() }
                .filter { it.scheduledDate == date }
            if (cached.isNotEmpty()) cached else throw networkError
        }
    }

    suspend fun updateMissionStatus(missionId: String, status: String): MissionResponse =
        missionApi.updateMissionStatus(missionId, status)
}
