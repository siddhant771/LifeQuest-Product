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
import java.time.ZoneId

@Composable
fun ProfileScreen(
    viewModel: ProfileViewModel,
    onContinue: () -> Unit,
    isEditing: Boolean = false
) {
    var bio by remember { mutableStateOf("") }
    var avatarUrl by remember { mutableStateOf("") }
    var timezone by remember { mutableStateOf("Asia/Kolkata") }
    var submitted by remember { mutableStateOf(false) }
    val timezoneValid = remember(timezone) { runCatching { ZoneId.of(timezone.trim()) }.isSuccess }
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(isEditing) {
        if (isEditing) viewModel.loadProfile()
    }
    LaunchedEffect(uiState) {
        if (uiState is ProfileUiState.Success) {
            val profile = (uiState as ProfileUiState.Success).profile
            bio = profile.bio.orEmpty()
            avatarUrl = profile.avatarUrl.orEmpty()
            timezone = profile.timezone
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(if (isEditing) "YOUR ACCOUNT" else "STEP 1 OF 2",
            style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
        Text(if (isEditing) "Your profile." else "Make LifeQuest yours.",
            style = MaterialTheme.typography.headlineLarge)
        Text(
            if (isEditing) "Keep your personal details and preferences up to date."
            else "A little context helps us shape a growth journey that fits your life. You can change these details later.",
            style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant
        )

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
                if (!timezoneValid) {
                    Text(
                        "Enter a valid IANA timezone, for example Asia/Kolkata or Europe/London.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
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
                    Text(if (isEditing) "Profile updated" else "Profile saved", style = MaterialTheme.typography.titleMedium)
                    Text(if (isEditing) "Your changes are saved." else "Your account is ready. Let's set your first goal.")
                }
            }
            Button(onClick = onContinue, modifier = Modifier.fillMaxWidth().height(52.dp), shape = RoundedCornerShape(14.dp)) {
                Text(if (isEditing) "Done" else "Continue to LifeQuest")
            }
        } else {
            Button(
                onClick = {
                    submitted = true
                    val request = ProfileUpdateRequest(
                        bio = bio.trim().ifBlank { null },
                        avatarUrl = avatarUrl.trim().ifBlank { null },
                        timezone = timezone.trim()
                    )
                    if (isEditing) viewModel.updateProfile(request) else viewModel.saveOnboarding(request)
                },
                enabled = timezoneValid && bio.length <= 500 && avatarUrl.length <= 500 && uiState !is ProfileUiState.Loading,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                if (uiState is ProfileUiState.Loading) CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                else Text(if (isEditing) "Save changes" else "Save and continue")
            }
            Text(
                if (isEditing) "Your profile is private to your account."
                else "You can update your profile any time in settings.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
