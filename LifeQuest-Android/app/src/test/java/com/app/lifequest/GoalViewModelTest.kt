package com.app.lifequest

import com.app.lifequest.data.dto.remote.CreateGoalRequest
import com.app.lifequest.data.dto.remote.GoalResponse
import com.app.lifequest.domain.repository.GoalRepository
import com.app.lifequest.presentation.screens.goal.GoalUiState
import com.app.lifequest.presentation.screens.goal.GoalViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class GoalViewModelTest {
    private val dispatcher = StandardTestDispatcher()

    @Before
    fun setUp() { Dispatchers.setMain(dispatcher) }

    @After
    fun tearDown() { Dispatchers.resetMain() }

    @Test
    fun loadsGoalsIntoSuccessState() = runTest(dispatcher) {
        val expected = listOf(goal())
        val viewModel = GoalViewModel(FakeGoalRepository(goals = expected))

        viewModel.loadGoals()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertTrue(state is GoalUiState.Success)
        assertEquals(expected, (state as GoalUiState.Success).goals)
    }

    @Test
    fun repositoryFailureIsShownAsErrorState() = runTest(dispatcher) {
        val viewModel = GoalViewModel(FakeGoalRepository(failure = IllegalStateException("offline")))

        viewModel.loadGoals()
        advanceUntilIdle()

        assertEquals(GoalUiState.Error("offline"), viewModel.uiState.value)
    }

    private fun goal() = GoalResponse("goal-1", "user-1", "Learn Kotlin", null, "CAREER",
        "BEGINNER", "Build an app", "2026-12-13", "2027-01-13", 30, "ACTIVE", "now", "now")

    private class FakeGoalRepository(
        private val goals: List<GoalResponse> = emptyList(),
        private val failure: Exception? = null
    ) : GoalRepository {
        override suspend fun createGoal(request: CreateGoalRequest): GoalResponse = unavailable()
        override suspend fun getAllGoals(): List<GoalResponse> {
            failure?.let { throw it }
            return goals
        }
        override suspend fun getGoal(goalId: String): GoalResponse = unavailable()
        override suspend fun getGoalsByStatus(status: String): List<GoalResponse> = unavailable()
        override suspend fun updateGoalStatus(goalId: String, status: String): GoalResponse = unavailable()
        private fun <T> unavailable(): T = error("Unexpected repository call")
    }
}

