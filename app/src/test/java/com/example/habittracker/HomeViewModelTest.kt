package com.example.habittracker

import com.example.habittracker.data.local.CompletionEntity
import com.example.habittracker.data.local.HabitEntity
import com.example.habittracker.data.remote.QuoteDto
import com.example.habittracker.data.repository.HabitRepository
import com.example.habittracker.data.repository.QuoteRepository
import com.example.habittracker.data.repository.RefreshResult
import com.example.habittracker.domain.Milestone
import com.example.habittracker.ui.home.DayFilter
import com.example.habittracker.ui.home.HomeViewModel
import java.io.IOException
import java.time.LocalDate
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.plus
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val today = MutableStateFlow(LocalDate.of(2027, 3, 1))
    private val habitDao = FakeHabitDao().apply {
        habits.value = listOf(HabitEntity(1, "Reading", "", "2027-02-27"))
        completions.value = listOf(CompletionEntity(1, "2027-02-28"))
    }
    private val api = FakeZenQuotesApi { listOf(QuoteDto("Text", "Author")) }

    private fun TestScope.createViewModel(): HomeViewModel {
        val viewModel = HomeViewModel(
            HabitRepository(habitDao, Dispatchers.Unconfined),
            QuoteRepository(api, FakeQuoteDao()) { today.value },
            userName = flowOf("Aigerim"),
            today = today
        )
        // WhileSubscribed тыңдаушы болғанда ғана жұмыс істейді.
        viewModel.uiState.launchIn(backgroundScope + UnconfinedTestDispatcher(testScheduler))
        return viewModel
    }

    @Test
    fun `habits name and streaks are shown`() = runTest {
        val state = createViewModel().uiState.value
        assertFalse(state.isLoading)
        assertEquals("Aigerim", state.userName)
        assertEquals("Reading", state.allHabits.single().name)
        assertEquals(1, state.streaks[1L])
        assertEquals(1, state.fullDayStreak)
        assertEquals(0, state.doneCount)
    }

    @Test
    fun `toggle marks today and grows streak`() = runTest {
        val viewModel = createViewModel()
        viewModel.markHabit(1)
        assertEquals(1, viewModel.uiState.value.doneCount)
        assertEquals(2, viewModel.uiState.value.streaks[1L])
        assertEquals(2, viewModel.uiState.value.fullDayStreak)
    }

    @Test
    fun `after midnight mark goes to the new day`() = runTest {
        val viewModel = createViewModel()
        today.value = LocalDate.of(2027, 3, 2)
        assertEquals(0, viewModel.uiState.value.doneCount)
        viewModel.markHabit(1)
        assertTrue(CompletionEntity(1, "2027-03-02") in habitDao.completions.value)
    }

    @Test
    fun `second habit not done breaks full day but not own streak`() = runTest {
        habitDao.habits.value += HabitEntity(2, "Sport", "", "2027-02-27")
        val state = createViewModel().uiState.value
        assertEquals(1, state.streaks[1L])
        assertEquals(0, state.fullDayStreak)
    }

    @Test
    fun `offline shows error but habits still work`() = runTest {
        api.response = { throw IOException() }
        val viewModel = createViewModel()
        viewModel.refreshQuote()
        assertEquals(RefreshResult.NO_NETWORK, viewModel.uiState.value.quoteLoad.status)
        assertFalse(viewModel.uiState.value.quoteLoad.isLoading)
        assertTrue(viewModel.uiState.value.allHabits.isNotEmpty())
    }

    @Test
    fun `chosen past day is marked instead of today`() = runTest {
        val viewModel = createViewModel()
        viewModel.selectDate(LocalDate.of(2027, 2, 27))
        viewModel.markHabit(1)
        assertEquals(1, viewModel.uiState.value.doneCount)
        assertTrue(CompletionEntity(1, "2027-02-27") in habitDao.completions.value)
        assertEquals(2, viewModel.uiState.value.streaks[1L])
    }

    @Test
    fun `filter splits done and remaining habits`() = runTest {
        habitDao.habits.value += HabitEntity(2, "Sport", "", "2027-02-27")
        val viewModel = createViewModel()
        viewModel.markHabit(1)
        viewModel.selectFilter(DayFilter.LEFT)
        assertEquals(listOf(2L), viewModel.uiState.value.shownHabits.map { it.id })
        viewModel.selectFilter(DayFilter.DONE)
        assertEquals(listOf(1L), viewModel.uiState.value.shownHabits.map { it.id })
        assertEquals(2, viewModel.uiState.value.dayHabits.size)
    }

    @Test
    fun `seven day streak is celebrated until dismissed`() = runTest {
        habitDao.habits.value = listOf(HabitEntity(1, "Reading", "", "2027-01-01"))
        habitDao.completions.value =
            (1L..6L).map { CompletionEntity(1, "${today.value.minusDays(it)}") }
        val viewModel = createViewModel()
        viewModel.markHabit(1)
        assertEquals(Milestone.WEEK, viewModel.uiState.value.celebration?.milestone)
        viewModel.dismissCelebration()
        assertNull(viewModel.uiState.value.celebration)
    }
}
