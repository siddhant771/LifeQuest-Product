package com.app.lifequest.presentation.screens.weeklytarget
import androidx.lifecycle.*
import com.app.lifequest.data.dto.remote.CreateWeeklyTargetRequest
import com.app.lifequest.domain.repository.WeeklyTargetRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class WeeklyTargetViewModel(private val repository: WeeklyTargetRepository, private val milestoneId: String) : ViewModel() {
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
    class Factory(private val repository: WeeklyTargetRepository, private val milestoneId: String) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            require(modelClass.isAssignableFrom(WeeklyTargetViewModel::class.java))
            return WeeklyTargetViewModel(repository, milestoneId) as T
        }
    }
}
