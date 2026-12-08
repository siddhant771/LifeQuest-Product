package com.app.lifequest.presentation.screens.profiles

import com.app.lifequest.data.dto.ProfileResponse


sealed interface ProfileUiState {

    data object Loading : ProfileUiState

    data class Success(
        val profile: ProfileResponse
    ) : ProfileUiState

    data class Error(
        val message: String
    ) : ProfileUiState
}