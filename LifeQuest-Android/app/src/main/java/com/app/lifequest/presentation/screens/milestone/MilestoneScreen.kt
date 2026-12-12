package com.app.lifequest.presentation.screens.milestone

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.app.lifequest.data.dto.remote.network.NetworkModule
import com.app.lifequest.presentation.screens.roadmap.EmptyPanel
import com.app.lifequest.presentation.screens.roadmap.ErrorPanel

@Composable
fun MilestoneScreen(roadmapId: String, onMilestoneClick: (String) -> Unit = {}) {
    val factory = remember(roadmapId) { MilestoneViewModel.Factory(NetworkModule.milestoneRepository, roadmapId) }
    val vm: MilestoneViewModel = viewModel(key = "milestones-$roadmapId", factory = factory)
    val state by vm.uiState.collectAsState()
    var showCreate by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxSize().padding(horizontal = 18.dp)) {
        Column(Modifier.padding(top = 12.dp, bottom = 14.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text("YOUR ROADMAP", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
            Text("Milestones", style = MaterialTheme.typography.headlineLarge)
            Text("Break the roadmap into meaningful phases you can complete.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("Milestones", style = MaterialTheme.typography.headlineMedium)
            Button(onClick = { showCreate = true }) { Text("Create") }
        }
        Spacer(Modifier.height(12.dp))
        when (val current = state) {
            MilestoneUiState.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
            is MilestoneUiState.Error -> ErrorPanel(current.message, vm::loadMilestones)
            is MilestoneUiState.Success -> if (current.milestones.isEmpty()) EmptyPanel("No milestones yet.") else LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(current.milestones, key = { it.id }) { item ->
                    Card(Modifier.fillMaxWidth().clickable { onMilestoneClick(item.id) }, shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("PHASE ${item.sequenceNumber}", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                            Text(item.title, style = MaterialTheme.typography.titleMedium)
                            Text(item.status)
                            Text("${item.startDate} — ${item.targetDate ?: "No target date"}", style = MaterialTheme.typography.bodySmall)
                            item.description?.takeIf { it.isNotBlank() }?.let { Text(it) }
                        }
                    }
                }
            }
        }
    }
    if (showCreate) CreateMilestoneDialog({ showCreate = false }) { title, description, sequence, start, target ->
        vm.createMilestone(title, description, sequence, start, target)
        showCreate = false
    }
}

@Composable
private fun CreateMilestoneDialog(onDismiss: () -> Unit, onCreate: (String, String, Int, String, String?) -> Unit) {
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var sequence by remember { mutableStateOf("1") }
    var start by remember { mutableStateOf("") }
    var target by remember { mutableStateOf("") }
    val number = sequence.toIntOrNull()
    val datePattern = Regex("\\d{4}-\\d{2}-\\d{2}")
    AlertDialog(onDismissRequest = onDismiss, title = { Text("New milestone") },
        text = { Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(title, { title = it }, label = { Text("Title") }, singleLine = true)
            OutlinedTextField(description, { description = it }, label = { Text("Description") })
            OutlinedTextField(sequence, { sequence = it }, label = { Text("Sequence number") }, singleLine = true)
            OutlinedTextField(start, { start = it }, label = { Text("Start date (YYYY-MM-DD)") }, singleLine = true)
            OutlinedTextField(target, { target = it }, label = { Text("Target date (optional)") }, singleLine = true)
        } },
        confirmButton = { TextButton(enabled = title.isNotBlank() && number != null && number > 0 && datePattern.matches(start) && (target.isBlank() || datePattern.matches(target)), onClick = { onCreate(title, description, number!!, start, target.ifBlank { null }) }) { Text("Create") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } })
}
