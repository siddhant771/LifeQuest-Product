package com.app.lifequest.presentation.screens.goal

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.app.lifequest.data.dto.remote.CreateGoalRequest
import java.time.LocalDate

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun CreateGoalScreen(viewModel: GoalViewModel, onGoalCreated: () -> Unit) {
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("TECHNOLOGY") }
    var currentLevel by remember { mutableStateOf("") }
    var targetOutcome by remember { mutableStateOf("") }
    var startDate by remember { mutableStateOf(LocalDate.now().toString()) }
    var targetDate by remember { mutableStateOf("") }
    var dailyMinutes by remember { mutableStateOf("60") }
    var submitting by remember { mutableStateOf(false) }
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(uiState, submitting) {
        if (submitting && uiState is GoalUiState.Success) {
            submitting = false
            onGoalCreated()
        }
        if (uiState is GoalUiState.Error) submitting = false
    }

    val validDates = runCatching {
        val start = LocalDate.parse(startDate)
        val target = targetDate.takeIf { it.isNotBlank() }?.let(LocalDate::parse)
        target == null || !target.isBefore(start)
    }.getOrDefault(false)
    val validMinutes = dailyMinutes.toIntOrNull()?.let { it in 1..1440 } == true
    val canSubmit = title.isNotBlank() && category.isNotBlank() && validDates && validMinutes && !submitting

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(22.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("Create a goal", style = MaterialTheme.typography.headlineLarge)
        Text("Give your ambition a clear direction. You can refine the plan as you grow.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        OutlinedTextField(title, { title = it }, label = { Text("What do you want to achieve?") }, modifier = Modifier.fillMaxWidth(), singleLine = true, shape = RoundedCornerShape(14.dp))
        OutlinedTextField(description, { description = it }, label = { Text("Why does this matter? (optional)") }, modifier = Modifier.fillMaxWidth(), minLines = 2, shape = RoundedCornerShape(14.dp))
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Choose your focus area", style = MaterialTheme.typography.titleMedium)
            val categories = listOf(
                "TECHNOLOGY" to "Technology",
                "CAREER" to "Career",
                "ACADEMICS" to "Academics",
                "FITNESS" to "Fitness",
                "SPORTS" to "Sports",
                "PERSONAL" to "Personal"
            )
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                categories.take(3).forEach { (value, label) ->
                    FilterChip(selected = category == value, onClick = { category = value }, label = { Text(label) })
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                categories.drop(3).forEach { (value, label) ->
                    FilterChip(selected = category == value, onClick = { category = value }, label = { Text(label) })
                }
            }
        }
        OutlinedTextField(currentLevel, { currentLevel = it }, label = { Text("Where are you starting from?") }, modifier = Modifier.fillMaxWidth(), singleLine = true, shape = RoundedCornerShape(14.dp))
        OutlinedTextField(targetOutcome, { targetOutcome = it }, label = { Text("What does success look like?") }, modifier = Modifier.fillMaxWidth(), minLines = 2, shape = RoundedCornerShape(14.dp))
        OutlinedTextField(startDate, { startDate = it }, label = { Text("Start date (YYYY-MM-DD)") }, modifier = Modifier.fillMaxWidth(), singleLine = true, shape = RoundedCornerShape(14.dp))
        OutlinedTextField(targetDate, { targetDate = it }, label = { Text("Target date (optional)") }, modifier = Modifier.fillMaxWidth(), singleLine = true, shape = RoundedCornerShape(14.dp))
        OutlinedTextField(dailyMinutes, { dailyMinutes = it.filter(Char::isDigit).take(4) }, label = { Text("Daily commitment (minutes)") }, modifier = Modifier.fillMaxWidth(), singleLine = true, shape = RoundedCornerShape(14.dp))

        if (uiState is GoalUiState.Error && !submitting) {
            Text((uiState as GoalUiState.Error).message, color = MaterialTheme.colorScheme.error)
        }
        Button(
            onClick = {
                submitting = true
                viewModel.createGoal(
                    CreateGoalRequest(
                        title = title.trim(),
                        description = description.trim().ifBlank { null },
                        category = category.trim(),
                        currentLevel = currentLevel.trim().ifBlank { null },
                        targetOutcome = targetOutcome.trim().ifBlank { null },
                        startDate = startDate,
                        targetDate = targetDate.ifBlank { null },
                        dailyMinutes = dailyMinutes.toInt()
                    )
                )
            },
            enabled = canSubmit,
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = RoundedCornerShape(14.dp)
        ) {
            if (submitting) CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
            else Text("Create my goal")
        }
        Text("You can update your goal and roadmap later.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
