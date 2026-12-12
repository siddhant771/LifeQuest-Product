package com.app.lifequest.presentation.screens.weeklytarget

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.clickable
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
fun WeeklyTargetScreen(milestoneId: String, onWeeklyTargetClick: (String) -> Unit = {}) {
    val factory = remember(milestoneId) { WeeklyTargetViewModel.Factory(NetworkModule.weeklyTargetRepository, milestoneId) }
    val vm: WeeklyTargetViewModel = viewModel(key = "weekly-targets-$milestoneId", factory = factory)
    val state by vm.uiState.collectAsState()
    var showCreate by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxSize().padding(horizontal = 18.dp)) {
        Column(Modifier.padding(top = 12.dp, bottom = 14.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text("YOUR ROADMAP", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
            Text("Milestones", style = MaterialTheme.typography.headlineLarge)
            Text("Break the roadmap into meaningful phases you can complete.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("Weekly targets", style = MaterialTheme.typography.headlineMedium)
            Button(onClick = { showCreate = true }) { Text("Create") }
        }
        Spacer(Modifier.height(12.dp))
        when (val current = state) {
            WeeklyTargetUiState.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
            is WeeklyTargetUiState.Error -> ErrorPanel(current.message, vm::loadWeeklyTargets)
            is WeeklyTargetUiState.Success -> if (current.targets.isEmpty()) EmptyPanel("No weekly targets yet.") else LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(current.targets, key = { it.id }) { item ->
                    Card(Modifier.fillMaxWidth().clickable { onWeeklyTargetClick(item.id) }, shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("WEEK ${item.weekNumber}", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                            Text(item.title, style = MaterialTheme.typography.titleMedium)
                            Text(item.status)
                            Text("${item.startDate} — ${item.endDate}", style = MaterialTheme.typography.bodySmall)
                            item.description?.takeIf { it.isNotBlank() }?.let { Text(it) }
                        }
                    }
                }
            }
        }
    }
    if (showCreate) CreateWeeklyTargetDialog({ showCreate = false }) { title, description, week, start, end ->
        vm.createWeeklyTarget(title, description, week, start, end)
        showCreate = false
    }
}

@Composable
private fun CreateWeeklyTargetDialog(onDismiss: () -> Unit, onCreate: (String, String, Int, String, String) -> Unit) {
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var week by remember { mutableStateOf("1") }
    var start by remember { mutableStateOf("") }
    var end by remember { mutableStateOf("") }
    val number = week.toIntOrNull()
    val datePattern = Regex("\\d{4}-\\d{2}-\\d{2}")
    AlertDialog(onDismissRequest = onDismiss, title = { Text("New weekly target") },
        text = { Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(title, { title = it }, label = { Text("Title") }, singleLine = true)
            OutlinedTextField(description, { description = it }, label = { Text("Description") })
            OutlinedTextField(week, { week = it }, label = { Text("Week number") }, singleLine = true)
            OutlinedTextField(start, { start = it }, label = { Text("Start date (YYYY-MM-DD)") }, singleLine = true)
            OutlinedTextField(end, { end = it }, label = { Text("End date (YYYY-MM-DD)") }, singleLine = true)
        } },
        confirmButton = { TextButton(enabled = title.isNotBlank() && number != null && number > 0 && datePattern.matches(start) && datePattern.matches(end), onClick = { onCreate(title, description, number!!, start, end) }) { Text("Create") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } })
}
