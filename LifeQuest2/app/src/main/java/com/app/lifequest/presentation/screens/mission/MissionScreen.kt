package com.app.lifequest.presentation.screens.mission

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.app.lifequest.data.dto.remote.CreateMissionRequest
import com.app.lifequest.data.dto.remote.MissionResponse
import com.app.lifequest.data.dto.remote.network.NetworkModule
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun MissionScreen(goalId: String) {
    val scope = rememberCoroutineScope()
    var missions by remember(goalId) { mutableStateOf<List<MissionResponse>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var minutes by remember { mutableStateOf("30") }
    var showCreate by remember { mutableStateOf(false) }
    val today = remember { SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date()) }

    fun refresh() {
        scope.launch {
            loading = true
            error = null
            try {
                missions = NetworkModule.missionRepository.getMissionsByGoal(goalId)
            } catch (e: Exception) {
                error = e.message ?: "Unable to load missions"
            } finally {
                loading = false
            }
        }
    }

    LaunchedEffect(goalId) { refresh() }

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Daily missions", style = MaterialTheme.typography.headlineMedium)
            Button(onClick = { showCreate = true }) { Text("Add") }
        }
        Spacer(Modifier.height(12.dp))
        error?.let {
            Text(it, color = MaterialTheme.colorScheme.error)
            TextButton(onClick = ::refresh) { Text("Retry") }
        }
        if (loading) {
            CircularProgressIndicator()
        } else if (missions.isEmpty()) {
            Text("No missions yet. Add a small action you can complete today.")
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(missions, key = { it.id }) { item ->
                    Card(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(item.title, style = MaterialTheme.typography.titleMedium)
                            Text("${item.status} • ${item.difficulty} • ${item.estimatedMinutes} min")
                            Text("${item.scheduledDate} • ${item.xpReward} XP")
                            item.description?.let { Text(it) }
                            if (item.status == "PENDING") {
                                OutlinedButton(onClick = {
                                    scope.launch {
                                        try {
                                            NetworkModule.missionRepository.updateMissionStatus(item.id, "IN_PROGRESS")
                                            refresh()
                                        } catch (e: Exception) {
                                            error = e.message ?: "Unable to update mission"
                                        }
                                    }
                                }) { Text("Start mission") }
                            }
                            if (item.status == "IN_PROGRESS") {
                                Text("When finished, submit evidence for review. Direct completion is disabled.")
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCreate) {
        AlertDialog(
            onDismissRequest = { showCreate = false },
            title = { Text("Create a mission") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(title, { title = it }, label = { Text("Mission title") }, singleLine = true)
                    OutlinedTextField(description, { description = it }, label = { Text("What will you do?") })
                    OutlinedTextField(minutes, { minutes = it.filter(Char::isDigit).take(4) }, label = { Text("Estimated minutes") }, singleLine = true)
                }
            },
            confirmButton = {
                TextButton(enabled = title.isNotBlank() && (minutes.toIntOrNull() ?: 0) in 1..1440, onClick = {
                    scope.launch {
                        try {
                            NetworkModule.missionRepository.createMission(
                                CreateMissionRequest(
                                    goalId = goalId,
                                    weeklyTargetId = null,
                                    title = title.trim(),
                                    description = description.trim().ifBlank { null },
                                    missionType = "DAILY",
                                    difficulty = "EASY",
                                    estimatedMinutes = minutes.toInt(),
                                    scheduledDate = today,
                                    dueDate = null,
                                    xpReward = 10
                                )
                            )
                            showCreate = false
                            title = ""
                            description = ""
                            refresh()
                        } catch (e: Exception) {
                            error = e.message ?: "Unable to create mission"
                        }
                    }
                }) { Text("Create") }
            },
            dismissButton = { TextButton(onClick = { showCreate = false }) { Text("Cancel") } }
        )
    }
}
