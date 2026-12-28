package com.example.habittracker.ui.details

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.habittracker.HabitApp
import androidx.lifecycle.createSavedStateHandle
import com.example.habittracker.data.repository.HabitRepository
import com.example.habittracker.domain.HabitStatistics
import com.example.habittracker.domain.Milestone
import com.example.habittracker.domain.PeriodSummary
import com.example.habittracker.domain.StreakCalculator
import com.example.habittracker.domain.TrackedHabit
import com.example.habittracker.domain.earnedMilestones
import com.example.habittracker.domain.todayFlow
import com.example.habittracker.ui.HABIT_ID
import com.example.habittracker.ui.NEW_HABIT_ID
import com.example.habittracker.ui.components.Celebration
import java.time.LocalDate
import java.time.YearMonth
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HabitDetailsUiState(
    val isLoading: Boolean = true,
    /** null = әдет өшірілген, экран жабылуы керек. */
    val habit: TrackedHabit? = null,
    /** Жоғарғы қатарда бір басумен ауысатын барлық әдет. */
    val habits: List<TrackedHabit> = emptyList(),
    val today: LocalDate = LocalDate.now(),
    val month: YearMonth = YearMonth.now(),
    val monthSummary: PeriodSummary? = null,
    val currentStreak: Int = 0,
    val longestStreak: Int = 0,
    val milestones: List<Milestone> = emptyList(),
    val celebration: Celebration? = null
) {
    val canGoBack: Boolean get() = habit != null && month > YearMonth.from(habit.createdDate)
    val canGoForward: Boolean get() = month < YearMonth.from(today)

    /** Жазбасы бар соңғы күндер, жаңасы жоғарыда. */
    val notes: List<Pair<LocalDate, String>>
        get() = habit?.log.orEmpty()
            .filterValues { it.note.isNotEmpty() }
            .map { (date, log) -> date to log.note }
            .sortedByDescending { it.first }
            .take(MAX_NOTES)

    private companion object {
        const val MAX_NOTES = 10
    }
}

class HabitDetailsViewModel(
    initialHabitId: Long,
    private val repository: HabitRepository,
    today: Flow<LocalDate> = todayFlow()
) : ViewModel() {

    /** monthOffset: 0 = осы ай, -1 = алдыңғы ай. */
    private data class Choice(
        val habitId: Long,
        val monthOffset: Long = 0,
        val celebration: Celebration? = null
    )

    private val choice = MutableStateFlow(Choice(initialHabitId))

    val uiState: StateFlow<HabitDetailsUiState> = combine(
        repository.observeHabits(),
        today,
        choice
    ) { habits, date, chosen ->
        val habit = habits.find { it.id == chosen.habitId }
            ?: return@combine HabitDetailsUiState(isLoading = false)
        val month = YearMonth.from(date).plusMonths(chosen.monthOffset)
        HabitDetailsUiState(
            isLoading = false,
            habit = habit,
            habits = habits,
            today = date,
            month = month,
            monthSummary = HabitStatistics
                .summary(listOf(habit), HabitStatistics.monthOf(month.atDay(1)), date),
            currentStreak = StreakCalculator.current(habit.doneDates, date),
            longestStreak = StreakCalculator.longest(habit.doneDates),
            milestones = earnedMilestones(habit),
            celebration = chosen.celebration
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HabitDetailsUiState())

    fun selectHabit(habitId: Long) {
        choice.value = Choice(habitId)
    }

    fun saveDay(date: LocalDate, amount: Int, note: String) {
        val habit = uiState.value.habit ?: return
        viewModelScope.launch {
            val milestone = repository.setDay(habit.id, date, amount, note) ?: return@launch
            choice.update { it.copy(celebration = Celebration(milestone, habit.name)) }
        }
    }

    fun dismissCelebration() = choice.update { it.copy(celebration = null) }

    fun showPreviousMonth() {
        if (uiState.value.canGoBack) choice.update { it.copy(monthOffset = it.monthOffset - 1) }
    }

    fun showNextMonth() {
        if (uiState.value.canGoForward) choice.update { it.copy(monthOffset = it.monthOffset + 1) }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val container = (this[APPLICATION_KEY] as HabitApp).container
                val habitId = createSavedStateHandle().get<Long>(HABIT_ID) ?: NEW_HABIT_ID
                HabitDetailsViewModel(habitId, container.habitRepository)
            }
        }
    }
}
