package com.app.lifequest.presentation.screens.milestone
import com.app.lifequest.data.dto.remote.MilestoneResponse

sealed interface MilestoneUiState {
    data object Loading : MilestoneUiState
    data class Success(val milestones: List<MilestoneResponse>) : MilestoneUiState
    data class Error(val message: String) : MilestoneUiState
}
