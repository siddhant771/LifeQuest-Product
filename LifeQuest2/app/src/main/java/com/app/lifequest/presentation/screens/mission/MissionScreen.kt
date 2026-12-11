package com.app.lifequest.presentation.screens.mission

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalContext
import com.app.lifequest.data.dto.remote.CreateMissionRequest
import com.app.lifequest.data.dto.remote.MissionResponse
import com.app.lifequest.data.dto.remote.SubmitProofRequest
import com.app.lifequest.data.dto.remote.api.ProofApi
import com.app.lifequest.data.dto.remote.network.NetworkModule
import com.app.lifequest.data.dto.remote.network.RetrofitClient
import com.app.lifequest.data.local.OfflineProofQueue
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.io.IOException

@Composable
fun MissionScreen(goalId: String, weeklyTargetId: String? = null) {
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val proofApi = remember { RetrofitClient.retrofit.create(ProofApi::class.java) }
    var missions by remember(goalId) { mutableStateOf<List<MissionResponse>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var minutes by remember { mutableStateOf("30") }
    var showCreate by remember { mutableStateOf(false) }
    var proofMission by remember { mutableStateOf<MissionResponse?>(null) }
    var proofText by remember { mutableStateOf("") }
    var submittingProof by remember { mutableStateOf(false) }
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
                                Button(onClick = { proofMission = item; proofText = "" }) {
                                    Text("Submit proof")
                                }
                            }
                            if (item.status == "SUBMITTED") {
                                Text("Proof submitted • Awaiting review")
                            }
                            if (item.status == "COMPLETED") {
                                Text("Verified • ${item.xpReward} XP earned")
                            }
                        }
                    }
                }
            }
        }
    }

    if (proofMission != null) {
        AlertDialog(
            onDismissRequest = { if (!submittingProof) proofMission = null },
            title = { Text("Submit proof of work") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Describe what you completed, or paste a link to your work. The submission will be reviewed before XP is awarded.")
                    OutlinedTextField(
                        value = proofText,
                        onValueChange = { proofText = it.take(5000) },
                        label = { Text("Evidence / reflection / URL") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 4
                    )
                }
            },
            confirmButton = {
                TextButton(enabled = proofText.trim().length >= 10 && !submittingProof, onClick = {
                    val selected = proofMission ?: return@TextButton
                    scope.launch {
                        submittingProof = true
                        error = null
                        try {
                            val value = proofText.trim()
                            val isUrl = value.startsWith("https://") || value.startsWith("http://")
                            proofApi.submit(selected.id, SubmitProofRequest(if (isUrl) "URL" else "TEXT", value))
                            proofMission = null
                            refresh()
                        } catch (e: IOException) {
                            try {
                                val value = proofText.trim()
                                val type = if (value.startsWith("http://") || value.startsWith("https://")) "URL" else "TEXT"
                                OfflineProofQueue.enqueue(context, selected.id, type, value)
                                proofMission = null
                                error = "No connection. Your proof is saved securely and will sync when you're online."
                            } catch (queueError: Exception) {
                                error = queueError.message ?: "Could not save proof offline"
                            }
                        } catch (e: Exception) {
                            error = e.message ?: "Proof submission failed"
                        } finally {
                            submittingProof = false
                        }
                    }
                }) { Text(if (submittingProof) "Submitting…" else "Submit") }
            },
            dismissButton = {
                TextButton(enabled = !submittingProof, onClick = { proofMission = null }) { Text("Cancel") }
            }
        )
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
                                    weeklyTargetId = weeklyTargetId,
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
