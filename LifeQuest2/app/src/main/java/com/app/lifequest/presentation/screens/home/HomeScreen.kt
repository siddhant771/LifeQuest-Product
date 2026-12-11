package com.app.lifequest.presentation.screens.home

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.app.lifequest.data.dto.remote.network.NetworkModule
import com.app.lifequest.presentation.screens.goal.CreateGoalScreen
import com.app.lifequest.presentation.screens.goal.GoalViewModel
import com.app.lifequest.presentation.screens.goal.GoalUiState
import com.app.lifequest.presentation.screens.roadmap.RoadmapScreen
import com.app.lifequest.presentation.screens.milestone.MilestoneScreen
import com.app.lifequest.presentation.screens.weeklytarget.WeeklyTargetScreen
import com.app.lifequest.presentation.screens.mission.MissionScreen
import com.app.lifequest.presentation.screens.assessment.AssessmentScreen
import com.app.lifequest.data.dto.remote.ProgressSummaryResponse
import com.app.lifequest.data.dto.remote.api.ProofApi
import com.app.lifequest.data.dto.remote.network.RetrofitClient

@Composable
fun HomeScreen(onLogout: () -> Unit) {
    var page by remember { mutableStateOf("goals") }
    var goalId by remember { mutableStateOf<String?>(null) }
    var roadmapId by remember { mutableStateOf<String?>(null) }
    var milestoneId by remember { mutableStateOf<String?>(null) }
    var weeklyTargetId by remember { mutableStateOf<String?>(null) }
    var progress by remember { mutableStateOf<ProgressSummaryResponse?>(null) }
    val proofApi = remember { RetrofitClient.retrofit.create(ProofApi::class.java) }
    LaunchedEffect(Unit) {
        try { progress = proofApi.progress() } catch (_: Exception) { /* progress is optional while offline */ }
    }
    val factory = remember {
        object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                GoalViewModel(NetworkModule.goalRepository) as T
        }
    }
    val goalsVm: GoalViewModel = viewModel(factory = factory)
    val goalsState by goalsVm.uiState.collectAsState()
    LaunchedEffect(Unit) { goalsVm.loadGoals() }

    Column(Modifier.fillMaxSize()) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("LifeQuest", style = MaterialTheme.typography.headlineSmall)
            TextButton(onClick = onLogout) { Text("Log out") }
        }
        progress?.let { stats ->
            Card(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp)) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Level ${stats.level} • ${stats.totalXp} XP", style = MaterialTheme.typography.titleMedium)
                    LinearProgressIndicator(progress = { stats.xpIntoLevel / 100f }, modifier = Modifier.fillMaxWidth())
                    Text("${stats.xpToNextLevel} XP to next level • ${stats.verifiedMissions} verified missions • ${stats.currentStreakDays}-day streak")
                }
            }
        }
        when (page) {
            "goals" -> Column(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Your goals", style = MaterialTheme.typography.titleLarge)
                    Button(onClick = { page = "create-goal" }) { Text("Add goal") }
                }
                when (val state = goalsState) {
                    GoalUiState.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
                    is GoalUiState.Error -> Column(Modifier.padding(20.dp)) {
                        Text(state.message, color = MaterialTheme.colorScheme.error)
                        OutlinedButton(onClick = goalsVm::loadGoals) { Text("Retry") }
                    }
                    is GoalUiState.Success -> if (state.goals.isEmpty()) {
                        Text("Start with one meaningful goal. LifeQuest will help you break it into achievable steps.")
                    } else LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(state.goals, key = { it.id }) { goal ->
                            Card(Modifier.fillMaxWidth().clickable { goalId = goal.id; weeklyTargetId = null; page = "roadmaps" }) {
                                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(goal.title, style = MaterialTheme.typography.titleMedium)
                                    Text(goal.category)
                                    Text(goal.status, style = MaterialTheme.typography.bodySmall)
                                    goal.targetOutcome?.let { Text(it) }
                                }
                            }
                        }
                    }
                }
            }
            "create-goal" -> CreateGoalScreen(
                viewModel = goalsVm,
                onGoalCreated = { page = "goals"; goalsVm.loadGoals() }
            )
            "roadmaps" -> {
                val selected = goalId
                if (selected != null) Column(Modifier.fillMaxSize()) {
                    Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = { page = "assessment" }) { Text("Assessment") }
                        Button(onClick = { weeklyTargetId = null; page = "missions" }) { Text("Daily missions") }
                    }
                    RoadmapScreen(selected) { id -> roadmapId = id; page = "milestones" }
                }
            }
            "missions" -> {
                val selected = goalId
                if (selected != null) MissionScreen(selected, weeklyTargetId)
            }
            "assessment" -> {
                val selected = goalId
                if (selected != null) AssessmentScreen(selected)
            }
            "milestones" -> {
                val selected = roadmapId
                if (selected != null) MilestoneScreen(selected) { id -> milestoneId = id; page = "weekly" }
            }
            "weekly" -> {
                val selected = milestoneId
                if (selected != null) WeeklyTargetScreen(selected) { targetId ->
                    weeklyTargetId = targetId
                    page = "missions"
                }
            }
        }
        if (page != "goals" && page != "create-goal") {
            TextButton(onClick = {
                page = when (page) {
                    "weekly" -> "milestones"
                    "milestones" -> "roadmaps"
                    "missions" -> if (weeklyTargetId != null) "weekly" else "roadmaps"
                    "assessment" -> "roadmaps"
                    else -> "goals"
                }
            }, modifier = Modifier.padding(12.dp)) { Text("← Back") }
        }
    }
}
