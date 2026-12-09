package com.app.lifequest.presentation.screens.health

import com.app.lifequest.data.dto.remote.HealthResponse


sealed interface HealthUiState {

    data object Loading : HealthUiState

    data class Success(
        val response: HealthResponse
    ) : HealthUiState

    data class Error(
        val message: String
    ) : HealthUiState
}