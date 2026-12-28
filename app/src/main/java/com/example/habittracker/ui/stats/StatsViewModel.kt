package com.example.habittracker.ui.stats

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.habittracker.HabitApp
import com.example.habittracker.data.repository.HabitRepository
import com.example.habittracker.domain.HabitStatistics
import com.example.habittracker.domain.Report
import com.example.habittracker.domain.ReportBuilder
import com.example.habittracker.domain.ReportPeriod
import com.example.habittracker.domain.StreakCalculator
import com.example.habittracker.domain.TrackedHabit
import com.example.habittracker.domain.earnedMilestones
import com.example.habittracker.domain.todayFlow
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update

data class StatsUiState(
    val isLoading: Boolean = true,
    val period: ReportPeriod = ReportPeriod.WEEK,
    val today: LocalDate = LocalDate.now(),
    /** Сүзгіде көрінетін барлық әдет. */
    val habits: List<TrackedHabit> = emptyList(),
    /** null = барлық әдет. */
    val selectedHabitId: Long? = null,
    val report: Report? = null,
    val longestStreak: Int = 0,
    val earnedBadges: Int = 0,
    val canGoBack: Boolean = false,
    val canGoForward: Boolean = false
)

private data class ReportChoice(
    val period: ReportPeriod = ReportPeriod.WEEK,
    val offset: Long = 0,
    val habitId: Long? = null
)

class StatsViewModel(
    repository: HabitRepository,
    today: Flow<LocalDate> = todayFlow()
) : ViewModel() {

    private val choice = MutableStateFlow(ReportChoice())

    val uiState: StateFlow<StatsUiState> = combine(
        repository.observeHabits(),
        today,
        choice
    ) { habits, date, chosen ->
        val selected = habits.find { it.id == chosen.habitId }
        val shown = if (selected == null) habits else listOf(selected)
        val report = ReportBuilder.build(shown, chosen.period, date, chosen.offset)
        val firstDate = shown.minOfOrNull { it.createdDate } ?: date
        StatsUiState(
            isLoading = false,
            period = chosen.period,
            today = date,
            habits = habits,
            selectedHabitId = selected?.id,
            report = report,
            longestStreak = StreakCalculator.longest(HabitStatistics.fullDays(shown, date)),
            earnedBadges = habits.sumOf { earnedMilestones(it).size },
            canGoBack = report.columns.first().days.first() > firstDate,
            canGoForward = chosen.offset < 0
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), StatsUiState())

    fun selectPeriod(period: ReportPeriod) = choice.update { it.copy(period = period, offset = 0) }

    fun selectHabit(habitId: Long?) = choice.update { it.copy(habitId = habitId, offset = 0) }

    fun showPrevious() {
        if (uiState.value.canGoBack) choice.update { it.copy(offset = it.offset - 1) }
    }

    fun showNext() {
        if (uiState.value.canGoForward) choice.update { it.copy(offset = it.offset + 1) }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                StatsViewModel((this[APPLICATION_KEY] as HabitApp).container.habitRepository)
            }
        }
    }
}
