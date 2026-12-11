package com.app.lifequest.presentation.screens.roadmap

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("Roadmaps", style = MaterialTheme.typography.headlineMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedButton(onClick = vm::generateRoadmap) { Text("Generate") }
                Button(onClick = { showCreate = true }) { Text("Create") }
            }
        }
        Spacer(Modifier.height(12.dp))
        when (val current = state) {
            RoadmapUiState.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
            is RoadmapUiState.Error -> ErrorPanel(current.message, vm::loadRoadmaps)
            is RoadmapUiState.Success -> if (current.roadmaps.isEmpty()) EmptyPanel("No roadmaps yet. Create your first roadmap.") else LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(current.roadmaps, key = { it.id }) { item ->
                    Card(Modifier.fillMaxWidth().clickable { onRoadmapClick(item.id) }) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(item.title, style = MaterialTheme.typography.titleMedium)
                            Text("Version ${item.version} • ${item.status}")
                            Text("${item.startDate} — ${item.targetDate ?: "No target date"}", style = MaterialTheme.typography.bodySmall)
                            item.description?.takeIf { it.isNotBlank() }?.let { Text(it) }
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
    AlertDialog(onDismissRequest = onDismiss, title = { Text("New roadmap") },
        text = { Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(title, { title = it }, label = { Text("Title") }, singleLine = true)
            OutlinedTextField(description, { description = it }, label = { Text("Description") })
            OutlinedTextField(start, { start = it }, label = { Text("Start date (YYYY-MM-DD)") }, singleLine = true)
            OutlinedTextField(target, { target = it }, label = { Text("Target date (optional)") }, singleLine = true)
        } },
        confirmButton = { TextButton(enabled = title.isNotBlank() && datePattern.matches(start) && (target.isBlank() || datePattern.matches(target)), onClick = { onCreate(title, description, start, target.ifBlank { null }) }) { Text("Create") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } })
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
        OutlinedButton(onClick = retry) { Text("Retry") }
    }
}
