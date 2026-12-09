package com.app.lifequest.domain.repository

import com.app.lifequest.data.dto.remote.ProfileResponse
import com.app.lifequest.data.dto.remote.ProfileUpdateRequest


interface ProfileRepository {
    suspend fun createProfile(): ProfileResponse
    suspend fun getProfile(): ProfileResponse
    suspend fun updateProfile(
        request: ProfileUpdateRequest
    ): ProfileResponse
}