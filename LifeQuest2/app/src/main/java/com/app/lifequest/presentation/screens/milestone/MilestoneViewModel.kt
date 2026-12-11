package com.app.lifequest.presentation.screens.milestone
import androidx.lifecycle.*
import com.app.lifequest.data.dto.remote.CreateMilestoneRequest
import com.app.lifequest.domain.repository.MilestoneRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class MilestoneViewModel(private val repository: MilestoneRepository, private val roadmapId: String) : ViewModel() {
    private val _uiState = MutableStateFlow<MilestoneUiState>(MilestoneUiState.Loading)
    val uiState = _uiState.asStateFlow()
    init { loadMilestones() }
    fun loadMilestones() { viewModelScope.launch {
        _uiState.value = MilestoneUiState.Loading
        try { _uiState.value = MilestoneUiState.Success(repository.getMilestones(roadmapId).sortedBy { it.sequenceNumber }) }
        catch (e: Exception) { _uiState.value = MilestoneUiState.Error(e.message ?: "Unable to load milestones") }
    } }
    fun createMilestone(title: String, description: String, sequence: Int, start: String, target: String?) { viewModelScope.launch {
        try {
            repository.createMilestone(CreateMilestoneRequest(roadmapId, title.trim(), description.trim().ifBlank { null }, sequence, start, target?.ifBlank { null }))
            loadMilestones()
        } catch (e: Exception) { _uiState.value = MilestoneUiState.Error(e.message ?: "Unable to create milestone") }
    } }
    class Factory(private val repository: MilestoneRepository, private val roadmapId: String) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            require(modelClass.isAssignableFrom(MilestoneViewModel::class.java))
            return MilestoneViewModel(repository, roadmapId) as T
        }
    }
}
