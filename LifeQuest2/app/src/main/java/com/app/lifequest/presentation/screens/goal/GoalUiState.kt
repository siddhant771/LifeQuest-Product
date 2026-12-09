package com.app.lifequest.presentation.screens.goal

import com.app.lifequest.data.dto.remote.GoalResponse


sealed interface GoalUiState {
    data object Loading : GoalUiState

    data class Success(
        val goals: List<GoalResponse>
    ) : GoalUiState

    data class Error(
        val message: String
    ) : GoalUiState
}