package com.app.lifequest.presentation.screens.assessment

import androidx.compose.foundation.layout.*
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

    Column(Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Goal assessment", style = MaterialTheme.typography.headlineMedium)
        Text("How confident are you today? ${confidence.toInt()}/5")
        Slider(value = confidence, onValueChange = { confidence = it }, valueRange = 1f..5f, steps = 3)
        Text("Time available each week: ${hours.toInt()} hours")
        Slider(value = hours, onValueChange = { hours = it }, valueRange = 1f..40f, steps = 38)
        Text("Current experience")
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf("BEGINNER", "INTERMEDIATE", "ADVANCED").forEach { level ->
                FilterChip(selected = experience == level, onClick = { experience = level }, label = { Text(level.lowercase().replaceFirstChar { it.uppercase() }) })
            }
        }
        OutlinedTextField(notes, { notes = it }, label = { Text("Current skills / baseline (optional)") }, modifier = Modifier.fillMaxWidth(), minLines = 3)
        error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        Button(enabled = !loading, onClick = {
            scope.launch {
                loading = true
                error = null
                try {
                    latest = api.submit(goalId, AssessmentRequest(confidence.toInt(), hours.toInt(), experience, notes.trim().ifBlank { null }, null))
                    history = api.history(goalId)
                } catch (e: Exception) { error = e.message ?: "Assessment could not be saved" }
                finally { loading = false }
            }
        }, modifier = Modifier.fillMaxWidth()) {
            if (loading) CircularProgressIndicator() else Text("Save assessment")
        }
        latest?.let {
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(14.dp)) {
                    Text("Assessment saved", style = MaterialTheme.typography.titleMedium)
                    Text(it.recommendedWeeklyLoad)
                }
            }
        }
        Text("Previous assessments: ${history.size}", style = MaterialTheme.typography.titleSmall)
    }
}
