package com.app.lifequest.presentation.screens.weeklytarget
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.app.lifequest.data.dto.remote.CreateWeeklyTargetRequest
import com.app.lifequest.domain.repository.WeeklyTargetRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel

@HiltViewModel(assistedFactory = WeeklyTargetViewModel.Factory::class)
class WeeklyTargetViewModel @AssistedInject constructor(
    private val repository: WeeklyTargetRepository,
    @Assisted private val milestoneId: String
) : ViewModel() {
    private val _uiState = MutableStateFlow<WeeklyTargetUiState>(WeeklyTargetUiState.Loading)
    val uiState = _uiState.asStateFlow()
    init { loadWeeklyTargets() }
    fun loadWeeklyTargets() { viewModelScope.launch {
        _uiState.value = WeeklyTargetUiState.Loading
        try { _uiState.value = WeeklyTargetUiState.Success(repository.getWeeklyTargets(milestoneId).sortedBy { it.weekNumber }) }
        catch (e: Exception) { _uiState.value = WeeklyTargetUiState.Error(e.message ?: "Unable to load weekly targets") }
    } }
    fun createWeeklyTarget(title: String, description: String, week: Int, start: String, end: String) { viewModelScope.launch {
        try {
            repository.createWeeklyTarget(CreateWeeklyTargetRequest(milestoneId, title.trim(), description.trim().ifBlank { null }, week, start, end))
            loadWeeklyTargets()
        } catch (e: Exception) { _uiState.value = WeeklyTargetUiState.Error(e.message ?: "Unable to create weekly target") }
    } }
    @AssistedFactory
    interface Factory {
        fun create(milestoneId: String): WeeklyTargetViewModel
    }
}
