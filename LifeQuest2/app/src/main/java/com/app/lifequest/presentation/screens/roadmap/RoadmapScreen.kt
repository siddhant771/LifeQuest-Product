package com.app.lifequest.presentation.screens.roadmap

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.app.lifequest.data.dto.remote.network.NetworkModule

@Composable
fun RoadmapScreen(goalId: String, onRoadmapClick: (String) -> Unit = {}) {
    val factory = remember(goalId) { RoadmapViewModel.Factory(NetworkModule.roadmapRepository, goalId) }
    val vm: RoadmapViewModel = viewModel(key = "roadmaps-$goalId", factory = factory)
    val state by vm.uiState.collectAsState()
    var showCreate by remember { mutableStateOf(false) }

    Column(Modifier.fillMaxSize().padding(horizontal = 18.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(5.dp), modifier = Modifier.padding(top = 12.dp, bottom = 16.dp)) {
            Text("YOUR PLAN", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
            Text("Your roadmaps", style = MaterialTheme.typography.headlineLarge)
            Text("A clear path turns a big ambition into achievable steps.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedButton(onClick = vm::generateRoadmap, modifier = Modifier.weight(1f), shape = RoundedCornerShape(14.dp)) {
                Text("Generate from assessment")
            }
            Button(onClick = { showCreate = true }, shape = RoundedCornerShape(14.dp)) { Text("＋ Create") }
        }
        Spacer(Modifier.height(14.dp))
        when (val current = state) {
            RoadmapUiState.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
            is RoadmapUiState.Error -> ErrorPanel(current.message, vm::loadRoadmaps)
            is RoadmapUiState.Success -> if (current.roadmaps.isEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(Modifier.padding(22.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Build your path", style = MaterialTheme.typography.titleLarge)
                        Text("Complete an assessment and generate a roadmap, or create your own plan.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Button(onClick = vm::generateRoadmap, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp)) {
                            Text("Generate my roadmap")
                        }
                    }
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp), contentPadding = PaddingValues(bottom = 20.dp)) {
                    items(current.roadmaps, key = { it.id }) { item ->
                        Card(
                            modifier = Modifier.fillMaxWidth().clickable { onRoadmapClick(item.id) },
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                        ) {
                            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text("VERSION \${item.version}", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary, modifier = Modifier.weight(1f))
                                    Text(item.status.replace('_', ' '), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.secondary)
                                }
                                Text(item.title, style = MaterialTheme.typography.titleLarge)
                                item.description?.takeIf { it.isNotBlank() }?.let {
                                    Text(it, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                                Text("\${item.startDate} — \${item.targetDate ?: "No target date"}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text("View milestones  →", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }
            }
        }
    }
    if (showCreate) CreateRoadmapDialog({ showCreate = false }) { title, description, start, target ->
        vm.createRoadmap(title, description, start, target)
        showCreate = false
    }
}

@Composable
private fun CreateRoadmapDialog(onDismiss: () -> Unit, onCreate: (String, String, String, String?) -> Unit) {
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var start by remember { mutableStateOf("") }
    var target by remember { mutableStateOf("") }
    val datePattern = Regex("\\d{4}-\\d{2}-\\d{2}")
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("New roadmap") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(title, { title = it }, label = { Text("Title") }, singleLine = true)
                OutlinedTextField(description, { description = it }, label = { Text("Description") })
                OutlinedTextField(start, { start = it }, label = { Text("Start date (YYYY-MM-DD)") }, singleLine = true)
                OutlinedTextField(target, { target = it }, label = { Text("Target date (optional)") }, singleLine = true)
            }
        },
        confirmButton = {
            TextButton(
                enabled = title.isNotBlank() && datePattern.matches(start) && (target.isBlank() || datePattern.matches(target)),
                onClick = { onCreate(title, description, start, target.ifBlank { null }) }
            ) { Text("Create") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
internal fun EmptyPanel(message: String) {
    Box(Modifier.fillMaxWidth().padding(28.dp), contentAlignment = Alignment.Center) { Text(message) }
}

@Composable
internal fun ErrorPanel(message: String, retry: () -> Unit) {
    Column(Modifier.fillMaxWidth().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(message, color = MaterialTheme.colorScheme.error)
        Spacer(Modifier.height(8.dp))
        OutlinedButton(onClick = retry) { Text("Try again") }
    }
}
