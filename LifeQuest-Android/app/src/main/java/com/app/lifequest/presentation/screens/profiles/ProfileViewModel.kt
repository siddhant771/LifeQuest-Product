package com.app.lifequest.presentation.screens.profiles

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.app.lifequest.data.dto.remote.ProfileUpdateRequest

import com.app.lifequest.domain.repository.ProfileRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val repository: ProfileRepository
) : ViewModel() {

    private val _uiState =
        MutableStateFlow<ProfileUiState>(ProfileUiState.Loading)

    val uiState: StateFlow<ProfileUiState> =
        _uiState.asStateFlow()

    fun loadProfile() {
        viewModelScope.launch {
            _uiState.value = ProfileUiState.Loading

            try {
                val profile = repository.getProfile()
                _uiState.value = ProfileUiState.Success(profile)
            } catch (e: Exception) {
                _uiState.value = ProfileUiState.Error(
                    e.message ?: "Unable to load profile"
                )
            }
        }
    }
    fun saveOnboarding(request: ProfileUpdateRequest) {
        viewModelScope.launch {
            _uiState.value = ProfileUiState.Loading

            try {
                // Create the profile first
                repository.createProfile()

                // Then save the user's details
                val profile = repository.updateProfile(request)

                _uiState.value = ProfileUiState.Success(profile)

            } catch (e: Exception) {
                _uiState.value = ProfileUiState.Error(
                    e.message ?: "Unable to save profile"
                )
            }
        }
    }

    fun updateProfile(request: ProfileUpdateRequest) {
        viewModelScope.launch {
            _uiState.value = ProfileUiState.Loading
            try {
                val profile = repository.updateProfile(request)
                _uiState.value = ProfileUiState.Success(profile)
            } catch (e: Exception) {
                _uiState.value = ProfileUiState.Error(
                    e.message ?: "Unable to update profile"
                )
            }
        }
    }
}
