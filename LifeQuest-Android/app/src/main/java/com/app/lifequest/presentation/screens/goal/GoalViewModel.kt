package com.app.lifequest.presentation.screens.goal

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.app.lifequest.data.dto.remote.CreateGoalRequest

import com.app.lifequest.domain.repository.GoalRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class GoalViewModel @Inject constructor(
    private val repository: GoalRepository
) : ViewModel() {

    private val _uiState =
        MutableStateFlow<GoalUiState>(GoalUiState.Loading)

    val uiState = _uiState.asStateFlow()

    fun loadGoals() {
        viewModelScope.launch {
            _uiState.value = GoalUiState.Loading

            try {
                val goals = repository.getAllGoals()
                _uiState.value = GoalUiState.Success(goals)
            } catch (e: Exception) {
                _uiState.value = GoalUiState.Error(
                    e.message ?: "Unable to load goals"
                )
            }
        }
    }

    fun updateGoalStatus(goalId: String, status: String) {
        viewModelScope.launch {
            try {
                repository.updateGoalStatus(goalId, status)
                loadGoals()
            } catch (e: Exception) {
                _uiState.value = GoalUiState.Error(e.message ?: "Unable to update goal")
            }
        }
    }

    fun createGoal(request: CreateGoalRequest) {
        viewModelScope.launch {
            _uiState.value = GoalUiState.Loading
            try {
                repository.createGoal(request)
                loadGoals()
            } catch (e: Exception) {
                _uiState.value = GoalUiState.Error(
                    e.message ?: "Unable to create goal"
                )
            }
        }
    }
}
