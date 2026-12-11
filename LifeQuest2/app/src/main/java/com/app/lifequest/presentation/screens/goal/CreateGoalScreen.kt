
package com.app.lifequest.presentation.screens.goal

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.app.lifequest.data.dto.remote.CreateGoalRequest

import java.time.LocalDate

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun CreateGoalScreen(
    viewModel: GoalViewModel,
    onGoalCreated: () -> Unit
) {
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("TECHNOLOGY") }
    var currentLevel by remember { mutableStateOf("") }
    var targetOutcome by remember { mutableStateOf("") }
    var startDate by remember {
        mutableStateOf(LocalDate.now().toString())
    }
    var targetDate by remember { mutableStateOf("") }
    var dailyMinutes by remember { mutableStateOf("60") }

    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(uiState) {
        if (uiState is GoalUiState.Success) onGoalCreated()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            "Create Your Goal",
            style = MaterialTheme.typography.headlineMedium
        )

        OutlinedTextField(
            value = title,
            onValueChange = { title = it },
            label = { Text("Goal title") },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = description,
            onValueChange = { description = it },
            label = { Text("Description") },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = category,
            onValueChange = { category = it },
            label = { Text("Category") },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = currentLevel,
            onValueChange = { currentLevel = it },
            label = { Text("Current level") },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = targetOutcome,
            onValueChange = { targetOutcome = it },
            label = { Text("Target outcome") },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = startDate,
            onValueChange = { startDate = it },
            label = { Text("Start date (YYYY-MM-DD)") },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = targetDate,
            onValueChange = { targetDate = it },
            label = { Text("Target date (optional)") },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = dailyMinutes,
            onValueChange = { dailyMinutes = it },
            label = { Text("Daily commitment (minutes)") },
            modifier = Modifier.fillMaxWidth()
        )

        Button(
            onClick = {
                val minutes = dailyMinutes.toIntOrNull()
                val validDates = runCatching {
                    val start = LocalDate.parse(startDate)
                    val target = targetDate
                        .takeIf { it.isNotBlank() }
                        ?.let(LocalDate::parse)

                    target == null || !target.isBefore(start)
                }.getOrDefault(false)

                if (
                    title.isNotBlank() &&
                    category.isNotBlank() &&
                    minutes != null &&
                    minutes in 1..1440 &&
                    validDates
                ) {
                    viewModel.createGoal(
                        CreateGoalRequest(
                            title = title.trim(),
                            description = description.ifBlank { null },
                            category = category.trim(),
                            currentLevel = currentLevel.ifBlank { null },
                            targetOutcome = targetOutcome.ifBlank { null },
                            startDate = startDate,
                            targetDate = targetDate.ifBlank { null },
                            dailyMinutes = minutes
                        )
                    )
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Create Goal")
        }

        when (val state = uiState) {
            is GoalUiState.Loading -> {
                CircularProgressIndicator()
            }

            is GoalUiState.Success -> {
                Text("Goals loaded successfully!")
            }

            is GoalUiState.Error -> {
                Text(
                    text = state.message,
                    color = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}
