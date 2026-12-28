package com.example.habittracker.ui.calendar

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.habittracker.HabitApp
import com.example.habittracker.data.repository.HabitRepository
import com.example.habittracker.domain.TrackedHabit
import com.example.habittracker.domain.todayFlow
import java.time.LocalDate
import java.time.YearMonth
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class CalendarUiState(
    val isLoading: Boolean = true,
    val today: LocalDate = LocalDate.now(),
    val month: YearMonth = YearMonth.from(today),
    val selectedDate: LocalDate = today,
    val habits: List<TrackedHabit> = emptyList()
) {
    private val firstMonth: YearMonth?
        get() = habits.minOfOrNull { it.createdDate }?.let(YearMonth::from)

    val canGoBack: Boolean get() = firstMonth?.let { month > it } == true
    val canGoForward: Boolean get() = month < YearMonth.from(today)

    /** Таңдалған күні бар болған әдеттер. */
    val selectedHabits: List<TrackedHabit> get() = habits.filter { it.isActiveOn(selectedDate) }
}

/** null күн = бүгін. Осылай түн ортасында таңдау да жаңа күнге өзі ауысады. */
private data class Selection(val month: YearMonth? = null, val date: LocalDate? = null)

class CalendarViewModel(
    repository: HabitRepository,
    today: Flow<LocalDate> = todayFlow()
) : ViewModel() {

    private val selection = MutableStateFlow(Selection())

    val uiState: StateFlow<CalendarUiState> = combine(
        repository.observeHabits(),
        today,
        selection
    ) { habits, date, selected ->
        CalendarUiState(
            isLoading = false,
            today = date,
            month = selected.month ?: YearMonth.from(date),
            selectedDate = selected.date ?: date,
            habits = habits
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), CalendarUiState())

    fun selectDate(date: LocalDate) {
        if (date <= uiState.value.today) selection.value = Selection(YearMonth.from(date), date)
    }

    fun showPreviousMonth() {
        if (uiState.value.canGoBack) showMonth(uiState.value.month.minusMonths(1))
    }

    fun showNextMonth() {
        if (uiState.value.canGoForward) showMonth(uiState.value.month.plusMonths(1))
    }

    private fun showMonth(month: YearMonth) {
        val today = uiState.value.today
        selection.value =
            if (month == YearMonth.from(today)) Selection() else Selection(month, month.atEndOfMonth())
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                CalendarViewModel((this[APPLICATION_KEY] as HabitApp).container.habitRepository)
            }
        }
    }
}
