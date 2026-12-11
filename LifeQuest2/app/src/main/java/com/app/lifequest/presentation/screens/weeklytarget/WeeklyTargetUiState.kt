package com.app.lifequest.presentation.screens.weeklytarget
import com.app.lifequest.data.dto.remote.WeeklyTargetResponse

sealed interface WeeklyTargetUiState {
    data object Loading : WeeklyTargetUiState
    data class Success(val targets: List<WeeklyTargetResponse>) : WeeklyTargetUiState
    data class Error(val message: String) : WeeklyTargetUiState
}
