package com.app.lifequest.data.repository

import com.app.lifequest.data.dto.remote.CreateMissionRequest
import com.app.lifequest.data.dto.remote.MissionResponse
import com.app.lifequest.data.dto.remote.api.MissionApi
import com.app.lifequest.data.local.LifeQuestDatabase
import com.app.lifequest.data.local.MissionCacheEntity
import com.app.lifequest.data.dto.remote.network.TokenStorage
import com.app.lifequest.data.dto.remote.network.RetrofitClient
import com.google.gson.Gson
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MissionRepository @Inject constructor(
    private val missionApi: MissionApi,
    private val database: LifeQuestDatabase
) {
    private val gson = Gson()

    suspend fun createMission(request: CreateMissionRequest): MissionResponse =
        missionApi.createMission(request)

    suspend fun getMissionsByGoal(goalId: String): List<MissionResponse> {
        val session = TokenStorage.getSessionSnapshot()
            ?: throw IllegalStateException("Sign in to view missions")
        val accountApi = RetrofitClient.createMissionApi(session.accessToken)
        return try {
            val remote = accountApi.getMissionsByGoal(goalId)
            requireActiveAccount(session.userId)
            val dao = database.offlineDao()
            dao.clearMissionCache(goalId, session.userId)
            dao.cacheMissions(remote.map {
                MissionCacheEntity(it.id, goalId, gson.toJson(it), System.currentTimeMillis(), session.userId)
            })
            requireActiveAccount(session.userId)
            remote
        } catch (networkError: Exception) {
            requireActiveAccount(session.userId)
            val cached = database.offlineDao().missionsForGoal(goalId, session.userId)
                .mapNotNull { runCatching { gson.fromJson(it.jsonPayload, MissionResponse::class.java) }.getOrNull() }
            requireActiveAccount(session.userId)
            if (cached.isNotEmpty()) cached else throw networkError
        }
    }

    suspend fun getMissionsByDate(goalId: String, date: String): List<MissionResponse> {
        val session = TokenStorage.getSessionSnapshot()
            ?: throw IllegalStateException("Sign in to view missions")
        val accountApi = RetrofitClient.createMissionApi(session.accessToken)
        return try {
            val remote = accountApi.getMissionsByDate(goalId, date)
            requireActiveAccount(session.userId)
            remote
        } catch (networkError: Exception) {
            requireActiveAccount(session.userId)
            val cached = LifeQuestDatabase.get().offlineDao().missionsForGoal(goalId, session.userId)
                .mapNotNull { runCatching { gson.fromJson(it.jsonPayload, MissionResponse::class.java) }.getOrNull() }
                .filter { it.scheduledDate == date }
            requireActiveAccount(session.userId)
            if (cached.isNotEmpty()) cached else throw networkError
        }
    }

    private fun requireActiveAccount(expectedUserId: String) {
        check(TokenStorage.getUserId() == expectedUserId) {
            "Account changed while loading missions. Please refresh."
        }
    }

    suspend fun updateMissionStatus(missionId: String, status: String): MissionResponse =
        missionApi.updateMissionStatus(missionId, status)
}
