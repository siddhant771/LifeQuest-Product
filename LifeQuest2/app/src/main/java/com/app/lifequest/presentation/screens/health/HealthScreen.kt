package com.app.lifequest.presentation.screens.health


import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.app.lifequest.data.dto.remote.network.NetworkModule

@Composable
fun HealthScreen() {

    val factory = remember {
        object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(
                modelClass: Class<T>
            ): T {
                return HealthViewModel(
                    NetworkModule.healthRepository
                ) as T
            }
        }
    }

    val viewModel: HealthViewModel = viewModel(factory = factory)

    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.checkHealth()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        when (val state = uiState) {

            is HealthUiState.Loading -> {
                CircularProgressIndicator()
                Text("Connecting to LifeQuest backend...")
            }

            is HealthUiState.Success -> {
                Text("Backend Connected!")
                Text("Status: ${state.response.status}")
                Text("Application: ${state.response.application}")
                Text("Version: ${state.response.version}")
            }

            is HealthUiState.Error -> {
                Text("Connection Failed")
                Text(state.message)

                Button(onClick = { viewModel.checkHealth() }) {
                    Text("Retry")
                }
            }
        }
    }
}