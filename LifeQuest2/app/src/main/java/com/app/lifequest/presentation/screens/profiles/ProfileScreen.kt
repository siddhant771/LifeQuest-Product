package com.app.lifequest.presentation.screens.profiles

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.app.lifequest.data.dto.remote.ProfileUpdateRequest

@Composable
fun ProfileScreen(viewModel: ProfileViewModel, onContinue: () -> Unit) {
    var bio by remember { mutableStateOf("") }
    var avatarUrl by remember { mutableStateOf("") }
    var timezone by remember { mutableStateOf("Asia/Kolkata") }
    var submitted by remember { mutableStateOf(false) }
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("STEP 1 OF 2", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
        Text("Make LifeQuest yours.", style = MaterialTheme.typography.headlineLarge)
        Text("A little context helps us shape a growth journey that fits your life. You can change these details later.",
            style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                OutlinedTextField(
                    value = bio,
                    onValueChange = { bio = it.take(500) },
                    label = { Text("A little about you") },
                    placeholder = { Text("Your interests, ambitions or what you're working towards") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 3,
                    shape = RoundedCornerShape(14.dp)
                )
                OutlinedTextField(
                    value = timezone,
                    onValueChange = { timezone = it },
                    label = { Text("Timezone") },
                    placeholder = { Text("Asia/Kolkata") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp)
                )
                OutlinedTextField(
                    value = avatarUrl,
                    onValueChange = { avatarUrl = it.take(500) },
                    label = { Text("Profile image URL (optional)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp)
                )
            }
        }

        if (uiState is ProfileUiState.Error) {
            Text((uiState as ProfileUiState.Error).message, color = MaterialTheme.colorScheme.error)
        }
        if (uiState is ProfileUiState.Success && submitted) {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
            ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Profile saved", style = MaterialTheme.typography.titleMedium)
                    Text("Your account is ready. Let's set your first goal.")
                }
            }
            Button(onClick = onContinue, modifier = Modifier.fillMaxWidth().height(52.dp), shape = RoundedCornerShape(14.dp)) {
                Text("Continue to LifeQuest")
            }
        } else {
            Button(
                onClick = {
                    submitted = true
                    viewModel.saveOnboarding(
                        ProfileUpdateRequest(
                            bio = bio.trim().ifBlank { null },
                            avatarUrl = avatarUrl.trim().ifBlank { null },
                            timezone = timezone.trim()
                        )
                    )
                },
                enabled = timezone.isNotBlank() && bio.length <= 500 && avatarUrl.length <= 500 && uiState !is ProfileUiState.Loading,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                if (uiState is ProfileUiState.Loading) CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                else Text("Save and continue")
            }
            Text("You can update your profile any time in settings.", style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
