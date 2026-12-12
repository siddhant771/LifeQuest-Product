package com.app.lifequest.presentation.screens.milestone
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.app.lifequest.data.dto.remote.CreateMilestoneRequest
import com.app.lifequest.domain.repository.MilestoneRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel

@HiltViewModel(assistedFactory = MilestoneViewModel.Factory::class)
class MilestoneViewModel @AssistedInject constructor(
    private val repository: MilestoneRepository,
    @Assisted private val roadmapId: String
) : ViewModel() {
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
    @AssistedFactory
    interface Factory {
        fun create(roadmapId: String): MilestoneViewModel
    }
}
