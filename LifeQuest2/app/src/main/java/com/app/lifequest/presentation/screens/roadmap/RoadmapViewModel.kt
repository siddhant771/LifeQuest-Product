package com.app.lifequest.presentation.screens.roadmap
import androidx.lifecycle.*
import com.app.lifequest.data.dto.remote.CreateRoadmapRequest
import com.app.lifequest.domain.repository.RoadmapRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class RoadmapViewModel(private val repository: RoadmapRepository, private val goalId: String) : ViewModel() {
    private val _uiState = MutableStateFlow<RoadmapUiState>(RoadmapUiState.Loading)
    val uiState = _uiState.asStateFlow()
    init { loadRoadmaps() }
    fun loadRoadmaps() { viewModelScope.launch {
        _uiState.value = RoadmapUiState.Loading
        try { _uiState.value = RoadmapUiState.Success(repository.getRoadmaps(goalId).sortedByDescending { it.version }) }
        catch (e: Exception) { _uiState.value = RoadmapUiState.Error(e.message ?: "Unable to load roadmaps") }
    } }
    fun generateRoadmap() { viewModelScope.launch {
        _uiState.value = RoadmapUiState.Loading
        try { _uiState.value = RoadmapUiState.Success(repository.generateRoadmap(goalId).sortedByDescending { it.version }) }
        catch (e: Exception) { _uiState.value = RoadmapUiState.Error(e.message ?: "Complete an assessment first, then retry") }
    } }
    fun createRoadmap(title: String, description: String, start: String, target: String?) { viewModelScope.launch {
        try {
            repository.createRoadmap(CreateRoadmapRequest(goalId, title.trim(), description.trim().ifBlank { null }, start, target?.ifBlank { null }))
            loadRoadmaps()
        } catch (e: Exception) { _uiState.value = RoadmapUiState.Error(e.message ?: "Unable to create roadmap") }
    } }
    class Factory(private val repository: RoadmapRepository, private val goalId: String) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            require(modelClass.isAssignableFrom(RoadmapViewModel::class.java))
            return RoadmapViewModel(repository, goalId) as T
        }
    }
}
