package com.example.habittracker.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.habittracker.HabitApp
import com.example.habittracker.data.local.QuoteEntity
import com.example.habittracker.data.repository.HabitRepository
import com.example.habittracker.data.repository.QuoteRepository
import com.example.habittracker.domain.HabitStatistics
import com.example.habittracker.domain.Milestone
import com.example.habittracker.domain.StreakCalculator
import com.example.habittracker.domain.TrackedHabit
import com.example.habittracker.domain.todayFlow
import com.example.habittracker.ui.components.Celebration
import com.example.habittracker.ui.components.QuoteLoad
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class DayFilter { ALL, LEFT, DONE }

data class HomeUiState(
    val isLoading: Boolean = true,
    val userName: String = "",
    val today: LocalDate = LocalDate.now(),
    val selectedDate: LocalDate = today,
    val filter: DayFilter = DayFilter.ALL,
    val allHabits: List<TrackedHabit> = emptyList(),
    val streaks: Map<Long, Int> = emptyMap(),
    val fullDayStreak: Int = 0,
    val quote: QuoteEntity? = null,
    val quoteLoad: QuoteLoad = QuoteLoad(),
    val celebration: Celebration? = null
) {
    /** Апта жолағы: бүгін және оның алдындағы алты күн. */
    val days: List<LocalDate> get() = (6L downTo 0L).map(today::minusDays)

    /** Таңдалған күні бар болған әдеттер. */
    val dayHabits: List<TrackedHabit> = allHabits.filter { it.isActiveOn(selectedDate) }

    val doneCount: Int = dayHabits.count { it.isDoneOn(selectedDate) }

    val shownHabits: List<TrackedHabit> = when (filter) {
        DayFilter.ALL -> dayHabits
        DayFilter.LEFT -> dayHabits.filterNot { it.isDoneOn(selectedDate) }
        DayFilter.DONE -> dayHabits.filter { it.isDoneOn(selectedDate) }
    }
}

/** null күн = бүгін. Осылай түн ортасында таңдау да жаңа күнге өзі ауысады. */
private data class Choice(
    val date: LocalDate? = null,
    val filter: DayFilter = DayFilter.ALL,
    val celebration: Celebration? = null
)

class HomeViewModel(
    private val habitRepository: HabitRepository,
    private val quoteRepository: QuoteRepository,
    userName: Flow<String>,
    private val today: Flow<LocalDate> = todayFlow()
) : ViewModel() {

    private val quoteLoad = MutableStateFlow(QuoteLoad())
    private val choice = MutableStateFlow(Choice())

    private val habitState = combine(habitRepository.observeHabits(), today) { habits, date ->
        HomeUiState(
            isLoading = false,
            today = date,
            allHabits = habits,
            streaks = habits.associate { it.id to StreakCalculator.current(it.doneDates, date) },
            fullDayStreak = StreakCalculator.current(HabitStatistics.fullDays(habits, date), date)
        )
    }

    val uiState: StateFlow<HomeUiState> = combine(
        habitState,
        choice,
        userName,
        quoteRepository.observeLatest(),
        quoteLoad
    ) { state, chosen, name, quote, load ->
        state.copy(
            // Ескі таңдау апта жолағынан шығып кетсе, бүгінге ораламыз.
            selectedDate = chosen.date?.takeIf { it in state.days } ?: state.today,
            filter = chosen.filter,
            celebration = chosen.celebration,
            userName = name,
            quote = quote,
            quoteLoad = load
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeUiState())

    /** Экран көрінген сайын: бүгінгі цитата сақталған болса, желіге сұрау кетпейді. */
    fun refreshQuote() {
        if (quoteLoad.value.isLoading) return
        quoteLoad.value = QuoteLoad(isLoading = true)
        viewModelScope.launch {
            quoteLoad.value = QuoteLoad(status = quoteRepository.refresh())
        }
    }

    fun selectDate(date: LocalDate) =
        choice.update { it.copy(date = date.takeIf { day -> day != uiState.value.today }) }

    fun selectFilter(filter: DayFilter) = choice.update { it.copy(filter = filter) }

    /** Жай әдетті белгілейді, өлшенетін әдетке бір қадам қосады. */
    fun markHabit(habitId: Long) = change(habitId) { date -> habitRepository.mark(habitId, date) }

    fun saveDay(habitId: Long, amount: Int, note: String) =
        change(habitId) { date -> habitRepository.setDay(habitId, date, amount, note) }

    fun dismissCelebration() = choice.update { it.copy(celebration = null) }

    private fun change(habitId: Long, action: suspend (LocalDate) -> Milestone?) {
        viewModelScope.launch {
            val state = uiState.value
            val date = if (state.isLoading) today.first() else state.selectedDate
            val milestone = action(date) ?: return@launch
            val name = habitRepository.getHabit(habitId)?.name ?: return@launch
            choice.update { it.copy(celebration = Celebration(milestone, name)) }
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val container = (this[APPLICATION_KEY] as HabitApp).container
                HomeViewModel(
                    container.habitRepository,
                    container.quoteRepository,
                    container.userSettings.preferences.map { it.name }
                )
            }
        }
    }
}
