package com.app.lifequest.presentation.screens.roadmap
import com.app.lifequest.data.dto.remote.RoadmapResponse

sealed interface RoadmapUiState {
    data object Loading : RoadmapUiState
    data class Success(val roadmaps: List<RoadmapResponse>) : RoadmapUiState
    data class Error(val message: String) : RoadmapUiState
}
