package com.example.habittracker.ui.habits

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.habittracker.HabitApp
import com.example.habittracker.data.repository.HabitRepository
import com.example.habittracker.domain.HabitStatistics
import com.example.habittracker.domain.TrackedHabit
import com.example.habittracker.domain.todayFlow
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class HabitsUiState(
    val isLoading: Boolean = true,
    val habits: List<TrackedHabit> = emptyList(),
    val week: List<LocalDate> = emptyList(),
    val today: LocalDate = LocalDate.now()
)

class HabitsViewModel(
    repository: HabitRepository,
    today: Flow<LocalDate> = todayFlow()
) : ViewModel() {

    val uiState: StateFlow<HabitsUiState> =
        combine(repository.observeHabits(), today) { habits, date ->
            HabitsUiState(
                isLoading = false,
                habits = habits,
                week = HabitStatistics.weekOf(date),
                today = date
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HabitsUiState())

    companion object {
        val Factory = viewModelFactory {
            initializer {
                HabitsViewModel((this[APPLICATION_KEY] as HabitApp).container.habitRepository)
            }
        }
    }
}
