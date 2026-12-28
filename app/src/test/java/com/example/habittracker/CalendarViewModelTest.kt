package com.example.habittracker

import com.example.habittracker.data.local.HabitEntity
import com.example.habittracker.data.repository.HabitRepository
import com.example.habittracker.ui.calendar.CalendarViewModel
import com.example.habittracker.domain.ReportPeriod
import com.example.habittracker.ui.stats.StatsViewModel
import java.time.LocalDate
import java.time.YearMonth
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.plus
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class CalendarViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val today = MutableStateFlow(LocalDate.of(2027, 3, 3))
    private val dao = FakeHabitDao().apply {
        habits.value = listOf(
            HabitEntity(1, "Reading", "", "2027-02-10"),
            HabitEntity(2, "Sport", "", "2027-03-01")
        )
    }
    private val repository = HabitRepository(dao, Dispatchers.Unconfined)

    private fun TestScope.keepActive(flow: Flow<*>) {
        flow.launchIn(backgroundScope + UnconfinedTestDispatcher(testScheduler))
    }

    @Test
    fun `months are limited by first habit and today`() = runTest {
        val viewModel = CalendarViewModel(repository, today).also { keepActive(it.uiState) }
        assertFalse(viewModel.uiState.value.canGoForward)

        viewModel.showPreviousMonth()
        assertEquals(YearMonth.of(2027, 2), viewModel.uiState.value.month)
        assertFalse(viewModel.uiState.value.canGoBack)

        viewModel.showPreviousMonth()
        assertEquals(YearMonth.of(2027, 2), viewModel.uiState.value.month)

        viewModel.showNextMonth()
        assertEquals(today.value, viewModel.uiState.value.selectedDate)
    }

    @Test
    fun `selected day lists only habits that existed then`() = runTest {
        val viewModel = CalendarViewModel(repository, today).also { keepActive(it.uiState) }
        viewModel.selectDate(LocalDate.of(2027, 2, 20))
        assertEquals(listOf("Reading"), viewModel.uiState.value.selectedHabits.map { it.name })
    }

    @Test
    fun `future day can not be selected`() = runTest {
        val viewModel = CalendarViewModel(repository, today).also { keepActive(it.uiState) }
        viewModel.selectDate(LocalDate.of(2027, 3, 4))
        assertEquals(today.value, viewModel.uiState.value.selectedDate)
    }

    @Test
    fun `statistics switches between week and month`() = runTest {
        repository.mark(1, LocalDate.of(2027, 3, 1))
        repository.mark(2, LocalDate.of(2027, 3, 1))
        val viewModel = StatsViewModel(repository, today).also { keepActive(it.uiState) }
        assertEquals(7, viewModel.uiState.value.report!!.columns.size)
        assertEquals(33, viewModel.uiState.value.report?.summary?.percent)
        assertEquals(1, viewModel.uiState.value.longestStreak)

        viewModel.selectPeriod(ReportPeriod.MONTH)
        assertEquals(31, viewModel.uiState.value.report!!.columns.size)
        assertTrue(viewModel.uiState.value.report!!.rows.all { it.summary.possible == 3 })
    }
}
