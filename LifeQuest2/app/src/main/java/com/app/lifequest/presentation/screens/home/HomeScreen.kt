package com.app.lifequest.presentation.screens.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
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
import com.app.lifequest.presentation.screens.profiles.ProfileScreen
import com.app.lifequest.presentation.screens.profiles.ProfileViewModel
import com.app.lifequest.data.dto.remote.ProgressSummaryResponse
import com.app.lifequest.data.dto.remote.AchievementResponse
import com.app.lifequest.data.dto.remote.GoalProgressResponse
import com.app.lifequest.data.dto.remote.api.GoalApi
import com.app.lifequest.data.dto.remote.api.ProofApi
import com.app.lifequest.data.dto.remote.network.RetrofitClient

@Composable
fun HomeScreen(profileViewModel: ProfileViewModel, onLogout: () -> Unit) {
    var page by remember { mutableStateOf("goals") }
    var goalId by remember { mutableStateOf<String?>(null) }
    var roadmapId by remember { mutableStateOf<String?>(null) }
    var milestoneId by remember { mutableStateOf<String?>(null) }
    var weeklyTargetId by remember { mutableStateOf<String?>(null) }
    var progress by remember { mutableStateOf<ProgressSummaryResponse?>(null) }
    var achievements by remember { mutableStateOf<List<AchievementResponse>>(emptyList()) }
    val proofApi = remember { RetrofitClient.retrofit.create(ProofApi::class.java) }
    val goalApi = remember { RetrofitClient.retrofit.create(GoalApi::class.java) }

    val factory = remember {
        object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                GoalViewModel(NetworkModule.goalRepository) as T
        }
    }
    val goalsVm: GoalViewModel = viewModel(factory = factory)
    val goalsState by goalsVm.uiState.collectAsState()
    LaunchedEffect(page) {
        if (page == "goals") goalsVm.loadGoals()
        if (page == "goals" || page == "progress") {
            try { progress = proofApi.progress() } catch (_: Exception) { }
            try { achievements = proofApi.achievements() } catch (_: Exception) { }
        }
    }

    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.size(42.dp).clip(RoundedCornerShape(14.dp))
                    .background(MaterialTheme.colorScheme.primary),
                contentAlignment = Alignment.Center
            ) {
                Text("LQ", color = MaterialTheme.colorScheme.onPrimary, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text("LifeQuest", style = MaterialTheme.typography.titleLarge)
                Text("Your growth, one step at a time", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            TextButton(onClick = { page = "profile" }) { Text("Profile") }
            TextButton(onClick = onLogout) { Text("Log out") }
        }

        if (page == "goals" || page == "create-goal" || page == "progress") {
            if (page == "goals") {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("YOUR PERSONAL GROWTH SPACE", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                            Text("Make today count.", style = MaterialTheme.typography.headlineLarge)
                            Text("Choose what matters. We'll help you turn it into consistent progress.", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    progress?.let { stats ->
                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(24.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary)
                            ) {
                                Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Column(Modifier.weight(1f)) {
                                            Text("YOUR MOMENTUM", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.78f))
                                            Text("Level ${stats.level}", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.onPrimary)
                                        }
                                        Text("${stats.totalXp} XP", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onPrimary)
                                    }
                                    val xpProgress = (stats.xpIntoLevel / 100f).coerceIn(0f, 1f)
                                    LinearProgressIndicator(
                                        progress = { xpProgress },
                                        modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape),
                                        color = MaterialTheme.colorScheme.secondary,
                                        trackColor = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.22f)
                                    )
                                    Text("${stats.xpToNextLevel} XP to your next level", color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f), style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                        item {
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                StatTile("VERIFIED", stats.verifiedMissions.toString(), "missions", Modifier.weight(1f))
                                StatTile("STREAK", stats.currentStreakDays.toString(), "days", Modifier.weight(1f))
                            }
                        }
                    }
                    item {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text("Your goals", style = MaterialTheme.typography.headlineMedium)
                                Text("Every big change starts with one goal.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Button(onClick = { page = "create-goal" }, shape = RoundedCornerShape(14.dp)) { Text("+ Add goal") }
                        }
                    }
                    when (val state = goalsState) {
                        GoalUiState.Loading -> item {
                            Box(Modifier.fillMaxWidth().padding(28.dp), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
                        }
                        is GoalUiState.Error -> item {
                            Card(shape = RoundedCornerShape(18.dp)) {
                                Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text("We couldn't load your goals", style = MaterialTheme.typography.titleMedium)
                                    Text(state.message, color = MaterialTheme.colorScheme.error)
                                    OutlinedButton(onClick = goalsVm::loadGoals) { Text("Try again") }
                                }
                            }
                        }
                        is GoalUiState.Success -> {
                            if (state.goals.isEmpty()) {
                                item {
                                    Card(
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(22.dp),
                                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                                    ) {
                                        Column(
                                            modifier = Modifier.fillMaxWidth().padding(22.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            Text("✦", style = MaterialTheme.typography.displaySmall, color = MaterialTheme.colorScheme.primary)
                                            Text("Your next chapter starts here", style = MaterialTheme.typography.titleLarge)
                                            Text("Add a goal for your career, learning, fitness or personal growth. LifeQuest will help you create a practical plan.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            Button(onClick = { page = "create-goal" }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp)) { Text("Create your first goal") }
                                        }
                                    }
                                }
                            } else {
                                items(state.goals, key = { it.id }) { goal ->
                                    val goalProgress by produceState<GoalProgressResponse?>(
                                        initialValue = null,
                                        key1 = goal.id
                                    ) {
                                        value = runCatching { goalApi.getProgress(goal.id) }.getOrNull()
                                    }
                                    Card(
                                        modifier = Modifier.fillMaxWidth().clickable {
                                            goalId = goal.id
                                            weeklyTargetId = null
                                            page = "roadmaps"
                                        },
                                        shape = RoundedCornerShape(20.dp),
                                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                                    ) {
                                        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Text(goal.category.replace('_', ' '), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary, modifier = Modifier.weight(1f))
                                                Surface(color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.12f), shape = RoundedCornerShape(50)) {
                                                    Text(goal.status.replace('_', ' '), modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                                                }
                                            }
                                            Text(goal.title, style = MaterialTheme.typography.titleLarge)
                                            goal.targetOutcome?.takeIf { it.isNotBlank() }?.let {
                                                Text(it, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            }
                                            goalProgress?.let { stats ->
                                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                                        Text("MISSION PROGRESS", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f))
                                                        Text("${stats.completionPercentage}%", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                                                    }
                                                    LinearProgressIndicator(
                                                        progress = { (stats.completionPercentage / 100f).coerceIn(0f, 1f) },
                                                        modifier = Modifier.fillMaxWidth().height(7.dp).clip(CircleShape)
                                                    )
                                                    Text(
                                                        "${stats.completedMissions} of ${stats.totalMissions} missions verified",
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                            }
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Text("View your roadmap", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                                                Spacer(Modifier.width(6.dp))
                                                Text("→", color = MaterialTheme.colorScheme.primary)
                                            }
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                when (goal.status.uppercase()) {
                                                    "ACTIVE" -> {
                                                        TextButton(onClick = { goalsVm.updateGoalStatus(goal.id, "PAUSED") }) { Text("Pause") }
                                                        TextButton(onClick = { goalsVm.updateGoalStatus(goal.id, "COMPLETED") }) { Text("Complete") }
                                                    }
                                                    "PAUSED" -> {
                                                        TextButton(onClick = { goalsVm.updateGoalStatus(goal.id, "ACTIVE") }) { Text("Resume") }
                                                        TextButton(onClick = { goalsVm.updateGoalStatus(goal.id, "ARCHIVED") }) { Text("Archive") }
                                                    }
                                                    "COMPLETED" -> TextButton(onClick = { goalsVm.updateGoalStatus(goal.id, "ARCHIVED") }) { Text("Archive") }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            } else if (page == "progress") {
                Column(Modifier.weight(1f)) {
                    ProgressOverview(progress = progress, achievements = achievements)
                }
            } else {
                CreateGoalScreen(viewModel = goalsVm, onGoalCreated = {
                    page = "goals"
                })
            }
        } else {
            Column(Modifier.weight(1f)) {
                when (page) {
                    "roadmaps" -> {
                        val selected = goalId
                        if (selected != null) {
                            Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(onClick = { page = "assessment" }) { Text("Assessment") }
                                Button(onClick = { weeklyTargetId = null; page = "missions" }) { Text("Daily missions") }
                            }
                            RoadmapScreen(selected) { id -> roadmapId = id; page = "milestones" }
                        }
                    }
                    "missions" -> goalId?.let { MissionScreen(it, weeklyTargetId) }
                    "assessment" -> goalId?.let { AssessmentScreen(it) }
                    "milestones" -> roadmapId?.let { id -> MilestoneScreen(id) { milestoneId = it; page = "weekly" } }
                    "weekly" -> milestoneId?.let { id -> WeeklyTargetScreen(id) { targetId ->
                        weeklyTargetId = targetId
                        page = "missions"
                    } }
                    "profile" -> ProfileScreen(
                        viewModel = profileViewModel,
                        isEditing = true,
                        onContinue = { page = "goals" }
                    )
                }
            }
            Surface(shadowElevation = 4.dp, color = MaterialTheme.colorScheme.surface) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = {
                        page = when (page) {
                            "weekly" -> "milestones"
                            "milestones" -> "roadmaps"
                            "missions" -> if (weeklyTargetId != null) "weekly" else "roadmaps"
                            "assessment" -> "roadmaps"
                            else -> "goals"
                        }
                    }) { Text("← Back") }
                    TextButton(onClick = { page = "goals" }) { Text("All goals") }
                }
            }
        }

        if (page == "goals" || page == "progress" || page == "profile") {
            NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                NavigationBarItem(selected = page == "goals", onClick = { page = "goals" }, icon = { Text("⌂", style = MaterialTheme.typography.titleLarge) }, label = { Text("Goals") })
                NavigationBarItem(selected = page == "progress", onClick = { page = "progress" }, icon = { Text("↗", style = MaterialTheme.typography.titleLarge) }, label = { Text("Progress") })
                NavigationBarItem(selected = page == "profile", onClick = { page = "profile" }, icon = { Text("◎", style = MaterialTheme.typography.titleLarge) }, label = { Text("Profile") })
            }
        }
    }
}

@Composable
private fun ProgressOverview(progress: ProgressSummaryResponse?, achievements: List<AchievementResponse>) {
    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(horizontal = 20.dp, vertical = 18.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        item {
            Text("YOUR JOURNEY", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
            Text("Progress", style = MaterialTheme.typography.headlineLarge)
            Text("Every verified action moves you forward. Keep showing up.", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        if (progress == null) {
            item { Card(shape = RoundedCornerShape(20.dp)) { Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) { CircularProgressIndicator(); Text("Your progress is not available yet.", style = MaterialTheme.typography.titleMedium); Text("Open this tab again when your connection is restored.", color = MaterialTheme.colorScheme.onSurfaceVariant) } } }
        } else {
            item {
                Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary)) {
                    Column(Modifier.padding(22.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("CURRENT LEVEL", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f))
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text("${progress.level}", style = MaterialTheme.typography.displayMedium, color = MaterialTheme.colorScheme.onPrimary, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.width(10.dp))
                            Text("Level", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onPrimary)
                            Spacer(Modifier.weight(1f))
                            Text("${progress.totalXp} XP", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onPrimary)
                        }
                        LinearProgressIndicator(progress = { (progress.xpIntoLevel / 100f).coerceIn(0f, 1f) }, modifier = Modifier.fillMaxWidth().height(9.dp).clip(CircleShape), color = MaterialTheme.colorScheme.secondary, trackColor = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.22f))
                        Text("${progress.xpToNextLevel} XP until your next level", color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f))
                    }
                }
            }
            item { Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) { StatTile("VERIFIED MISSIONS", progress.verifiedMissions.toString(), "completed", Modifier.weight(1f)); StatTile("CURRENT STREAK", progress.currentStreakDays.toString(), "days", Modifier.weight(1f)) } }
            item { Card(shape = RoundedCornerShape(20.dp)) { Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) { Text("Keep your momentum", style = MaterialTheme.typography.titleLarge); Text(if (progress.verifiedMissions == 0L) "Complete a mission and submit proof to earn your first verified XP." else "Your progress is built from verified work. Choose your next mission and keep the streak alive.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant) } } }
            item {
                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text("Achievements", style = MaterialTheme.typography.headlineSmall)
                    Text("Milestones earned through verified effort.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            items(achievements, key = { it.key }) { achievement ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (achievement.unlocked) MaterialTheme.colorScheme.secondaryContainer
                        else MaterialTheme.colorScheme.surface
                    )
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text(achievement.icon, style = MaterialTheme.typography.headlineMedium)
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(achievement.title, style = MaterialTheme.typography.titleMedium)
                            Text(achievement.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            if (!achievement.unlocked) {
                                val progressValue = (achievement.currentValue.toFloat() / achievement.threshold).coerceIn(0f, 1f)
                                LinearProgressIndicator(progress = { progressValue }, modifier = Modifier.fillMaxWidth().padding(top = 5.dp))
                                Text("${achievement.currentValue} / ${achievement.threshold}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            } else {
                                Text("UNLOCKED", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                            }
                        }
                        if (achievement.unlocked) {
                            Text("✓", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatTile(label: String, value: String, detail: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Text(detail, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
