package com.app.lifequest.presentation.screens.assessment

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.app.lifequest.data.dto.remote.AssessmentRequest
import com.app.lifequest.data.dto.remote.AssessmentResponse
import com.app.lifequest.data.dto.remote.network.RetrofitClient
import kotlinx.coroutines.launch

@Composable
fun AssessmentScreen(goalId: String) {
    val api = remember { RetrofitClient.retrofit.create(com.app.lifequest.data.dto.remote.api.AssessmentApi::class.java) }
    val scope = rememberCoroutineScope()
    var confidence by remember { mutableFloatStateOf(3f) }
    var hours by remember { mutableFloatStateOf(7f) }
    var experience by remember { mutableStateOf("BEGINNER") }
    var notes by remember { mutableStateOf("") }
    var history by remember { mutableStateOf<List<AssessmentResponse>>(emptyList()) }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var latest by remember { mutableStateOf<AssessmentResponse?>(null) }

    LaunchedEffect(goalId) {
        try { history = api.history(goalId) } catch (e: Exception) { error = e.message }
    }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text("KNOW YOUR STARTING POINT", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
            Text("Let's understand your level.", style = MaterialTheme.typography.headlineLarge)
            Text("Your answers help LifeQuest shape a realistic plan around your time and experience.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }

        Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("How confident do you feel?", style = MaterialTheme.typography.titleMedium)
                Text("\${confidence.toInt()} out of 5", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.titleLarge)
                Slider(value = confidence, onValueChange = { confidence = it }, valueRange = 1f..5f, steps = 3)
                Text("1 = just starting  •  5 = very confident", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Time you can commit each week", style = MaterialTheme.typography.titleMedium)
                Text("\${hours.toInt()} hours / week", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.titleLarge)
                Slider(value = hours, onValueChange = { hours = it }, valueRange = 1f..40f, steps = 38)
            }
        }

        Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Your current experience", style = MaterialTheme.typography.titleMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("BEGINNER", "INTERMEDIATE", "ADVANCED").forEach { level ->
                        FilterChip(
                            selected = experience == level,
                            onClick = { experience = level },
                            label = { Text(level.lowercase().replaceFirstChar { it.uppercase() }) }
                        )
                    }
                }
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it.take(1000) },
                    label = { Text("Skills and experience (optional)") },
                    placeholder = { Text("What have you learned or tried so far?") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 3,
                    shape = RoundedCornerShape(14.dp)
                )
            }
        }

        error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        Button(
            enabled = !loading,
            onClick = {
                scope.launch {
                    loading = true
                    error = null
                    try {
                        latest = api.submit(goalId, AssessmentRequest(confidence.toInt(), hours.toInt(), experience, notes.trim().ifBlank { null }, null))
                        history = api.history(goalId)
                    } catch (e: Exception) {
                        error = e.message ?: "Assessment could not be saved"
                    } finally {
                        loading = false
                    }
                }
            },
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = RoundedCornerShape(14.dp)
        ) {
            if (loading) CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
            else Text("Save my assessment")
        }

        latest?.let {
            Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Assessment saved", style = MaterialTheme.typography.titleMedium)
                    Text(it.recommendedWeeklyLoad)
                    Text("You can now generate a roadmap using this baseline.", style = MaterialTheme.typography.bodySmall)
                }
            }
        }
        Text("Previous assessments: \${history.size}", style = MaterialTheme.typography.titleSmall)
    }
}
