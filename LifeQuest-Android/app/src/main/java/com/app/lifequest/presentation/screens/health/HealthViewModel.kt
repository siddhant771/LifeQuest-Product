package com.app.lifequest.presentation.screens.health

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.app.lifequest.data.repository.HealthRepository

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class HealthViewModel(
    private val repository: HealthRepository
) : ViewModel() {

    private val _uiState =
        MutableStateFlow<HealthUiState>(HealthUiState.Loading)

    val uiState: StateFlow<HealthUiState> =
        _uiState.asStateFlow()

    fun checkHealth() {
        viewModelScope.launch {
            _uiState.value = HealthUiState.Loading

            try {
                val response = repository.getHealth()
                _uiState.value = HealthUiState.Success(response)
            } catch (e: Exception) {
                _uiState.value =
                    HealthUiState.Error(e.message ?: "Something went wrong")
            }
        }
    }
}