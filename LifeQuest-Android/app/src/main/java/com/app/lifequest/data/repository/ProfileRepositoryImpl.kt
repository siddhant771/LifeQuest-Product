package com.app.lifequest.data.repository

import com.app.lifequest.data.dto.remote.ProfileResponse
import com.app.lifequest.data.dto.remote.ProfileUpdateRequest
import com.app.lifequest.data.dto.remote.api.ProfileApi
import com.app.lifequest.domain.repository.ProfileRepository


class ProfileRepositoryImpl(
    private val profileApi: ProfileApi
) : ProfileRepository {

    override suspend fun createProfile(): ProfileResponse {
        return profileApi.createProfile()
    }

    override suspend fun getProfile(): ProfileResponse {
        return profileApi.getProfile()
    }

    override suspend fun updateProfile(
        request: ProfileUpdateRequest
    ): ProfileResponse {
        return profileApi.updateProfile(request)
    }
}