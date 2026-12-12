package com.app.lifequest.presentation.screens.mission

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import android.os.Build
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.app.lifequest.data.dto.remote.CreateMissionRequest
import com.app.lifequest.data.dto.remote.CreateMissionSeriesRequest
import com.app.lifequest.data.dto.remote.MissionResponse
import com.app.lifequest.data.dto.remote.GoalRecommendationResponse
import com.app.lifequest.data.dto.remote.ProofResponse
import com.app.lifequest.data.dto.remote.SubmitProofRequest
import com.app.lifequest.data.dto.remote.UpdateMissionRequest
import com.app.lifequest.data.dto.remote.api.MissionApi
import com.app.lifequest.data.dto.remote.api.GoalApi
import com.app.lifequest.data.dto.remote.api.ProofApi
import com.app.lifequest.data.dto.remote.network.NetworkModule
import com.app.lifequest.data.dto.remote.network.RetrofitClient
import com.app.lifequest.data.local.OfflineProofQueue
import com.app.lifequest.data.local.MissionReminderScheduler
import kotlinx.coroutines.launch
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun MissionScreen(goalId: String, weeklyTargetId: String? = null) {
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val today = remember { SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date()) }
    val proofApi = remember { RetrofitClient.retrofit.create(ProofApi::class.java) }
    val missionApi = remember { RetrofitClient.retrofit.create(MissionApi::class.java) }
    val goalApi = remember { RetrofitClient.retrofit.create(GoalApi::class.java) }
    var missions by remember(goalId) { mutableStateOf<List<MissionResponse>>(emptyList()) }
    var recommendations by remember(goalId) { mutableStateOf<List<GoalRecommendationResponse>>(emptyList()) }
    var selectedFilter by remember { mutableStateOf("ALL") }
    var selectedCalendarDate by remember { mutableStateOf(today) }
    var weekOffset by remember { mutableIntStateOf(0) }
    val activeStatuses = setOf("PENDING", "IN_PROGRESS")
    fun missionBucket(mission: MissionResponse): String {
        if (mission.status !in activeStatuses) return "DONE"
        val scheduled = runCatching { java.time.LocalDate.parse(mission.scheduledDate) }.getOrNull() ?: return "UPCOMING"
        val due = mission.dueDate?.let { runCatching { java.time.LocalDate.parse(it) }.getOrNull() } ?: scheduled
        val current = java.time.LocalDate.parse(today)
        return when { due.isBefore(current) -> "OVERDUE"; scheduled.isAfter(current) -> "UPCOMING"; else -> "TODAY" }
    }
    val filteredMissions = remember(missions, selectedFilter, today) {
        when (selectedFilter) {
            "ALL" -> missions
            "DATE" -> missions.filter { it.scheduledDate == selectedCalendarDate }
            else -> missions.filter { missionBucket(it) == selectedFilter }.sortedBy { it.scheduledDate }
        }
    }
    val calendarDays = remember(today, weekOffset) {
        val center = java.time.LocalDate.parse(today).plusWeeks(weekOffset.toLong())
        (-3L..3L).map { center.plusDays(it) }
    }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var reminderMission by remember { mutableStateOf<MissionResponse?>(null) }
    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        val selected = reminderMission
        if (granted && selected != null) {
            MissionReminderScheduler.schedule(context, selected.id, selected.title, selected.scheduledDate)
        } else if (!granted) {
            error = "Notification permission is needed to send mission reminders."
        }
        reminderMission = null
    }
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var minutes by remember { mutableStateOf("30") }
    var scheduledDate by remember { mutableStateOf(today) }
    var repeatPattern by remember { mutableStateOf("NONE") }
    var repeatOccurrences by remember { mutableStateOf("7") }
    var savingMission by remember { mutableStateOf(false) }
    var showCreate by remember { mutableStateOf(false) }
    var editingMission by remember { mutableStateOf<MissionResponse?>(null) }
    var cancelSeriesId by remember { mutableStateOf<String?>(null) }
    var cancellingSeries by remember { mutableStateOf(false) }
    var proofMission by remember { mutableStateOf<MissionResponse?>(null) }
    var proofText by remember { mutableStateOf("") }
    var submittingProof by remember { mutableStateOf(false) }
    var updatingMissionId by remember { mutableStateOf<String?>(null) }
    var proofHistory by remember { mutableStateOf<Map<String, List<ProofResponse>>>(emptyMap()) }
    var historyLoadingId by remember { mutableStateOf<String?>(null) }
    var historyError by remember { mutableStateOf<String?>(null) }
    var expandedHistoryId by remember { mutableStateOf<String?>(null) }


    fun refresh() {
        scope.launch {
            loading = true
            error = null
            recommendations = emptyList()
            try {
                missions = NetworkModule.missionRepository.getMissionsByGoal(goalId)
            } catch (e: Exception) {
                error = e.message ?: "Unable to load missions"
            }
            try {
                recommendations = goalApi.getRecommendations(goalId)
            } catch (_: Exception) {
                // Keep the mission planner usable if the advice endpoint is temporarily unavailable.
            } finally {
                loading = false
            }
        }
    }

    LaunchedEffect(goalId) { refresh() }

    Column(Modifier.fillMaxSize().padding(horizontal = 18.dp)) {
        Column(Modifier.padding(top = 12.dp, bottom = 14.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text("TAKE ACTION", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
            Text("Daily missions", style = MaterialTheme.typography.headlineLarge)
            Text("Small actions add up. Complete a mission, share proof and earn XP after verification.",
                style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("${missions.size} missions", style = MaterialTheme.typography.titleMedium)
            Button(onClick = { title = ""; description = ""; minutes = "30"; scheduledDate = today; showCreate = true }, shape = RoundedCornerShape(14.dp)) { Text("＋ Add mission") }
        }
        Spacer(Modifier.height(12.dp))
        error?.let {
            Card(shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)) {
                Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(it, modifier = Modifier.weight(1f), color = MaterialTheme.colorScheme.onErrorContainer)
                    TextButton(onClick = ::refresh) { Text("Retry") }
                }
            }
        }

        recommendations.firstOrNull()?.let { recommendation ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
            ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("A NEXT STEP FOR YOU", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                    Text(recommendation.title, style = MaterialTheme.typography.titleMedium)
                    Text(recommendation.explanation, style = MaterialTheme.typography.bodyMedium)
                    val suggestedMission = recommendation.missionId?.let { id -> missions.firstOrNull { it.id == id } }
                    if (suggestedMission != null && recommendation.action == "RESCHEDULE") {
                        TextButton(onClick = {
                            title = suggestedMission.title
                            description = suggestedMission.description.orEmpty()
                            minutes = suggestedMission.estimatedMinutes.toString()
                            scheduledDate = recommendation.suggestedDate ?: suggestedMission.scheduledDate
                            editingMission = suggestedMission
                        }) { Text("Review suggested date") }
                    }
                }
            }
        }

        if (!loading && missions.isNotEmpty()) {
            Row(Modifier.fillMaxWidth().padding(bottom = 8.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Text("WEEKLY PLAN", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    TextButton(onClick = { weekOffset-- }) { Text("‹") }
                    TextButton(onClick = { weekOffset = 0; selectedCalendarDate = today; selectedFilter = "DATE" }) { Text("Today") }
                    TextButton(onClick = { weekOffset++ }) { Text("›") }
                }
            }
            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(bottom = 12.dp), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                calendarDays.forEach { day ->
                    val date = day.toString()
                    val isSelected = selectedFilter == "DATE" && selectedCalendarDate == date
                    val dayName = day.dayOfWeek.getDisplayName(java.time.format.TextStyle.SHORT, Locale.getDefault())
                    Surface(onClick = { selectedCalendarDate = date; selectedFilter = "DATE" }, shape = RoundedCornerShape(14.dp), color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)) {
                        Column(Modifier.width(43.dp).padding(vertical = 9.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(dayName, style = MaterialTheme.typography.labelSmall)
                            Text(day.dayOfMonth.toString(), style = MaterialTheme.typography.titleMedium)
                            val count = missions.count { it.scheduledDate == date && it.status in activeStatuses }
                            Text(count.toString(), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(bottom = 10.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("ALL" to "All", "TODAY" to "Today", "UPCOMING" to "Upcoming", "OVERDUE" to "Overdue").forEach { (key, label) ->
                    val count = if (key == "ALL") missions.size else missions.count { missionBucket(it) == key }
                    FilterChip(selected = selectedFilter == key, onClick = { selectedFilter = key }, label = { Text("$label ($count)") })
                }
            }
        }

        when {
            loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
            missions.isEmpty() -> Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(Modifier.padding(22.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Your first win is waiting.", style = MaterialTheme.typography.titleLarge)
                    Text("Create a small, specific action you can finish today. You can attach proof when it's done.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Button(onClick = { showCreate = true }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp)) {
                        Text("Create a mission")
                    }
                }
            }
            filteredMissions.isEmpty() -> Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp)) {
                Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Nothing in this view yet", style = MaterialTheme.typography.titleMedium)
                    Text("Choose another filter or schedule a mission for this date range.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            else -> LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(bottom = 20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(filteredMissions, key = { it.id }) { item ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Column(Modifier.padding(17.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(item.difficulty, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary, modifier = Modifier.weight(1f))
                                Surface(
                                    color = when (item.status) {
                                        "COMPLETED" -> MaterialTheme.colorScheme.secondaryContainer
                                        "SUBMITTED" -> MaterialTheme.colorScheme.tertiaryContainer
                                        else -> MaterialTheme.colorScheme.surfaceVariant
                                    },
                                    shape = RoundedCornerShape(50)
                                ) {
                                    Text(item.status.replace('_', ' '), modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                        style = MaterialTheme.typography.labelSmall)
                                }
                            }
                            Text(item.title, style = MaterialTheme.typography.titleLarge)
                            item.description?.takeIf { it.isNotBlank() }?.let {
                                Text(it, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                            if (item.status == "PENDING") {
                                TextButton(onClick = {
                                    title = item.title
                                    description = item.description.orEmpty()
                                    minutes = item.estimatedMinutes.toString()
                                    scheduledDate = item.scheduledDate
                                    editingMission = item
                                }) { Text("Edit / reschedule") }
                            }
                            if (item.recurrenceSeriesId != null && item.status == "PENDING") {
                                TextButton(onClick = { cancelSeriesId = item.recurrenceSeriesId }) {
                                    Text("Stop future repeats")
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                                Text("${item.estimatedMinutes} min", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(item.scheduledDate, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text("＋${item.xpReward} XP", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                            }
                            if (item.status == "PENDING" || item.status == "IN_PROGRESS") {
                                TextButton(onClick = {
                                    if (Build.VERSION.SDK_INT >= 33) {
                                        reminderMission = item
                                        notificationPermissionLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
                                    } else {
                                        MissionReminderScheduler.schedule(context, item.id, item.title, item.scheduledDate)
                                    }
                                }) { Text("Remind me · 9:00 AM") }
                            }
                            TextButton(
                                enabled = historyLoadingId == null,
                                onClick = {
                                    if (expandedHistoryId == item.id) {
                                        expandedHistoryId = null
                                    } else {
                                        expandedHistoryId = item.id
                                        historyError = null
                                        if (!proofHistory.containsKey(item.id)) {
                                            scope.launch {
                                                historyLoadingId = item.id
                                                historyError = null
                                                try {
                                                    proofHistory = proofHistory + (item.id to proofApi.list(item.id))
                                                } catch (e: Exception) {
                                                    historyError = e.message ?: "Unable to load proof history"
                                                } finally {
                                                    historyLoadingId = null
                                                }
                                            }
                                        }
                                    }
                                }
                            ) {
                                Text(if (expandedHistoryId == item.id) "Hide proof history" else "View proof history")
                            }
                            if (expandedHistoryId == item.id) {
                                when {
                                    historyLoadingId == item.id -> LinearProgressIndicator(Modifier.fillMaxWidth())
                                    historyError != null -> TextButton(onClick = {
                                        scope.launch {
                                            historyLoadingId = item.id
                                            historyError = null
                                            try {
                                                proofHistory = proofHistory + (item.id to proofApi.list(item.id))
                                            } catch (e: Exception) {
                                                historyError = e.message ?: "Unable to load proof history"
                                            } finally {
                                                historyLoadingId = null
                                            }
                                        }
                                    }) { Text("Couldn't load history · Retry") }
                                    proofHistory[item.id].isNullOrEmpty() -> Text(
                                        "No proof submitted yet.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    else -> Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        proofHistory[item.id].orEmpty().forEach { proof ->
                                            Surface(
                                                modifier = Modifier.fillMaxWidth(),
                                                shape = RoundedCornerShape(14.dp),
                                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                                            ) {
                                                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                                        Text(
                                                            proof.status.replace('_', ' '),
                                                            style = MaterialTheme.typography.labelLarge,
                                                            color = when (proof.status) {
                                                                "APPROVED" -> MaterialTheme.colorScheme.primary
                                                                "REJECTED" -> MaterialTheme.colorScheme.error
                                                                else -> MaterialTheme.colorScheme.tertiary
                                                            },
                                                            modifier = Modifier.weight(1f)
                                                        )
                                                        Text(proof.submittedAt.take(10), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                    }
                                                    Text(proof.evidenceContent, style = MaterialTheme.typography.bodySmall, maxLines = 3)
                                                    proof.reviewNote?.takeIf { it.isNotBlank() }?.let { note ->
                                                        Text("Reviewer feedback: $note", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                            when (item.status) {
                                "PENDING" -> OutlinedButton(
                                    enabled = updatingMissionId == null,
                                    onClick = {
                                        scope.launch {
                                            updatingMissionId = item.id
                                            try {
                                                NetworkModule.missionRepository.updateMissionStatus(item.id, "IN_PROGRESS")
                                                MissionReminderScheduler.cancel(context, item.id)
                                                refresh()
                                            } catch (e: Exception) {
                                                error = e.message ?: "Unable to start mission"
                                            } finally {
                                                updatingMissionId = null
                                            }
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(13.dp)
                                ) {
                                    if (updatingMissionId == item.id) CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                                    else Text("Start mission")
                                }
                                "IN_PROGRESS" -> Button(
                                    onClick = { proofMission = item; proofText = "" },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(13.dp)
                                ) { Text("Submit proof of work") }
                                "SUBMITTED" -> Text("Proof submitted · Waiting for review", color = MaterialTheme.colorScheme.tertiary, style = MaterialTheme.typography.bodyMedium)
                                "COMPLETED" -> Text("✓ Verified · ${item.xpReward} XP earned", color = MaterialTheme.colorScheme.secondary, style = MaterialTheme.typography.labelLarge)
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
                    Text("Describe what you completed, or paste a link to your work. XP is awarded after verification.")
                    OutlinedTextField(
                        value = proofText,
                        onValueChange = { proofText = it.take(5000) },
                        label = { Text("Evidence or URL") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 4,
                        shape = RoundedCornerShape(14.dp)
                    )
                    Text("${proofText.length}/5000", style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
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
                            MissionReminderScheduler.cancel(context, selected.id)
                            proofMission = null
                            refresh()
                        } catch (e: IOException) {
                            try {
                                val value = proofText.trim()
                                val type = if (value.startsWith("http://") || value.startsWith("https://")) "URL" else "TEXT"
                                OfflineProofQueue.enqueue(context, selected.id, type, value)
                                MissionReminderScheduler.cancel(context, selected.id)
                                proofMission = null
                                error = "No connection. Your proof is saved and will sync when you're online."
                            } catch (queueError: Exception) {
                                error = queueError.message ?: "Could not save proof offline"
                            }
                        } catch (e: Exception) {
                            error = e.message ?: "Proof submission failed"
                        } finally {
                            submittingProof = false
                        }
                    }
                }) { Text(if (submittingProof) "Submitting…" else "Submit proof") }
            },
            dismissButton = {
                TextButton(enabled = !submittingProof, onClick = { proofMission = null }) { Text("Cancel") }
            }
        )
    }

    if (editingMission != null) {
        val selected = editingMission!!
        AlertDialog(
            onDismissRequest = { if (!savingMission) editingMission = null },
            title = { Text("Edit mission") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Pending missions can be edited and moved to another date.")
                    OutlinedTextField(title, { title = it.take(150) }, label = { Text("Mission title") }, singleLine = true, shape = RoundedCornerShape(12.dp))
                    OutlinedTextField(description, { description = it.take(2000) }, label = { Text("What will you do?") }, shape = RoundedCornerShape(12.dp))
                    OutlinedTextField(minutes, { minutes = it.filter(Char::isDigit).take(4) }, label = { Text("Estimated minutes") }, singleLine = true, shape = RoundedCornerShape(12.dp))
                    OutlinedTextField(scheduledDate, { scheduledDate = it.take(10) }, label = { Text("Scheduled date (YYYY-MM-DD)") }, singleLine = true, shape = RoundedCornerShape(12.dp))
                }
            },
            confirmButton = {
                TextButton(
                    enabled = title.isNotBlank() && (minutes.toIntOrNull() ?: 0) in 1..1440 &&
                        runCatching { java.time.LocalDate.parse(scheduledDate) }.isSuccess && !savingMission,
                    onClick = {
                        scope.launch {
                            savingMission = true
                            error = null
                            try {
                                missionApi.updateMission(
                                    selected.id,
                                    UpdateMissionRequest(
                                        weeklyTargetId = selected.weeklyTargetId,
                                        title = title.trim(),
                                        description = description.trim().ifBlank { null },
                                        missionType = selected.missionType,
                                        difficulty = selected.difficulty,
                                        estimatedMinutes = minutes.toInt(),
                                        scheduledDate = scheduledDate,
                                        dueDate = selected.dueDate,
                                        xpReward = selected.xpReward
                                    )
                                )
                                MissionReminderScheduler.cancel(context, selected.id)
                                editingMission = null
                                refresh()
                            } catch (e: Exception) {
                                error = e.message ?: "Unable to update mission"
                            } finally {
                                savingMission = false
                            }
                        }
                    }
                ) { Text(if (savingMission) "Saving…" else "Save changes") }
            },
            dismissButton = {
                TextButton(enabled = !savingMission, onClick = { editingMission = null }) { Text("Cancel") }
            }
        )
    }

    cancelSeriesId?.let { seriesId ->
        AlertDialog(
            onDismissRequest = { if (!cancellingSeries) cancelSeriesId = null },
            title = { Text("Stop this recurring mission?") },
            text = { Text("Future pending occurrences will be marked as skipped. Completed and in-progress missions will remain unchanged.") },
            confirmButton = {
                TextButton(enabled = !cancellingSeries, onClick = {
                    scope.launch {
                        cancellingSeries = true
                        try {
                            val count = missionApi.cancelFutureSeriesOccurrences(seriesId)
                            cancelSeriesId = null
                            refresh()
                            error = "Stopped $count future occurrence(s)."
                        } catch (e: Exception) {
                            error = e.message ?: "Unable to stop recurring missions"
                        } finally {
                            cancellingSeries = false
                        }
                    }
                }) { Text(if (cancellingSeries) "Stopping…" else "Stop future") }
            },
            dismissButton = { TextButton(enabled = !cancellingSeries, onClick = { cancelSeriesId = null }) { Text("Keep schedule") } }
        )
    }

    if (showCreate) {
        AlertDialog(
            onDismissRequest = { showCreate = false },
            title = { Text("Create a mission") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Repeat schedule", style = MaterialTheme.typography.labelLarge)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("NONE" to "Once", "DAILY" to "Daily", "WEEKDAYS" to "Weekdays", "WEEKLY" to "Weekly").forEach { (key, label) ->
                            FilterChip(selected = repeatPattern == key, onClick = { repeatPattern = key }, label = { Text(label) })
                        }
                    }
                    if (repeatPattern != "NONE") {
                        OutlinedTextField(repeatOccurrences, { repeatOccurrences = it.filter(Char::isDigit).take(2) }, label = { Text("Number of missions (2–30)") }, singleLine = true, shape = RoundedCornerShape(12.dp))
                    }
                    OutlinedTextField(title, { title = it }, label = { Text("Mission title") }, singleLine = true, shape = RoundedCornerShape(12.dp))
                    OutlinedTextField(description, { description = it }, label = { Text("What will you do?") }, shape = RoundedCornerShape(12.dp))
                    OutlinedTextField(minutes, { minutes = it.filter(Char::isDigit).take(4) }, label = { Text("Estimated minutes") }, singleLine = true, shape = RoundedCornerShape(12.dp))
                    OutlinedTextField(scheduledDate, { scheduledDate = it.take(10) }, label = { Text("Scheduled date (YYYY-MM-DD)") }, singleLine = true, shape = RoundedCornerShape(12.dp))
                }
            },
            confirmButton = {
                TextButton(enabled = title.isNotBlank() && (minutes.toIntOrNull() ?: 0) in 1..1440 && runCatching { java.time.LocalDate.parse(scheduledDate) }.isSuccess && (repeatPattern == "NONE" || (repeatOccurrences.toIntOrNull() ?: 0) in 2..30), onClick = {
                    scope.launch {
                        try {
                            if (repeatPattern == "NONE") NetworkModule.missionRepository.createMission(
                                CreateMissionRequest(
                                    goalId = goalId,
                                    weeklyTargetId = weeklyTargetId,
                                    title = title.trim(),
                                    description = description.trim().ifBlank { null },
                                    missionType = "DAILY",
                                    difficulty = "EASY",
                                    estimatedMinutes = minutes.toInt(),
                                    scheduledDate = scheduledDate,
                                    dueDate = null,
                                    xpReward = 10
                                )
                            ) else missionApi.createMissionSeries(
                                CreateMissionSeriesRequest(
                                    goalId = goalId,
                                    weeklyTargetId = weeklyTargetId,
                                    title = title.trim(),
                                    description = description.trim().ifBlank { null },
                                    missionType = "DAILY",
                                    difficulty = "EASY",
                                    estimatedMinutes = minutes.toInt(),
                                    scheduledDate = scheduledDate,
                                    dueDate = null,
                                    xpReward = 10,
                                    repeatPattern = repeatPattern,
                                    occurrences = repeatOccurrences.toInt()
                                )
                            )
                            showCreate = false
                            title = ""
                            description = ""
                            repeatPattern = "NONE"
                            repeatOccurrences = "7"
                            refresh()
                        } catch (e: Exception) {
                            error = e.message ?: "Unable to create mission"
                        }
                    }
                }) { Text("Create mission") }
            },
            dismissButton = { TextButton(onClick = { showCreate = false }) { Text("Cancel") } }
        )
    }
}

