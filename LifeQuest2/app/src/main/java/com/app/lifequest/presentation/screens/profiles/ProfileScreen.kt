package com.app.lifequest.presentation.screens.profiles

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.app.lifequest.data.dto.remote.ProfileUpdateRequest


@Composable
fun ProfileScreen(
    viewModel: ProfileViewModel,
    onContinue: () -> Unit
) {
    var bio by remember { mutableStateOf("") }
    var avatarUrl by remember { mutableStateOf("") }
    var timezone by remember { mutableStateOf("Asia/Kolkata") }

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Complete Your Profile",
            style = MaterialTheme.typography.headlineMedium
        )

        Text(
            text = "Tell us a little about yourself before starting your journey."
        )

        OutlinedTextField(
            value = bio,
            onValueChange = { bio = it },
            label = { Text("About you") },
            placeholder = { Text("Write a short introduction") },
            modifier = Modifier.fillMaxWidth(),
            minLines = 3
        )

        OutlinedTextField(
            value = avatarUrl,
            onValueChange = { avatarUrl = it },
            label = { Text("Avatar URL (optional)") },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = timezone,
            onValueChange = { timezone = it },
            label = { Text("Timezone") },
            modifier = Modifier.fillMaxWidth()
        )

        Button(
            onClick = {
                if (timezone.isNotBlank() &&
                    bio.length <= 500 &&
                    avatarUrl.length <= 500
                ) {
                    viewModel.saveOnboarding(
                        ProfileUpdateRequest(
                            bio = bio.ifBlank { null },
                            avatarUrl = avatarUrl.ifBlank { null },
                            timezone = timezone.trim()
                        )
                    )
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Save & Continue")
        }

        when (val state = uiState) {
            is ProfileUiState.Loading -> {
                CircularProgressIndicator()
            }

            is ProfileUiState.Success -> {
                Text("Profile saved successfully!")
                Button(onClick = onContinue) {
                    Text("Continue")
                }
            }

            is ProfileUiState.Error -> {
                Text(
                    text = state.message,
                    color = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}