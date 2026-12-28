package com.example.habittracker.ui.focus

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.habittracker.HabitApp
import com.example.habittracker.data.local.FocusSessionEntity
import com.example.habittracker.data.repository.FocusRepository
import com.example.habittracker.data.repository.HabitRepository
import com.example.habittracker.data.settings.FocusConfig
import com.example.habittracker.data.settings.FocusSettings
import com.example.habittracker.domain.HabitUnit
import com.example.habittracker.domain.TrackedHabit
import com.example.habittracker.domain.todayFlow
import com.example.habittracker.focus.FocusController
import com.example.habittracker.focus.FocusState
import java.time.LocalDate
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class FocusUiState(
    val timer: FocusState = FocusState(),
    /** null = баптау әлі оқылған жоқ. */
    val config: FocusConfig? = null,
    /** Минутпен өлшенетін әдеттер: таймер солардың прогресін толтыра алады. */
    val habits: List<TrackedHabit> = emptyList(),
    val todayMinutes: Int = 0,
    val recent: List<FocusSessionEntity> = emptyList()
) {
    val habit: TrackedHabit? get() = habits.find { it.id == config?.habitId }
}

class FocusViewModel(
    private val controller: FocusController,
    private val settings: FocusSettings,
    focusRepository: FocusRepository,
    habitRepository: HabitRepository,
    today: Flow<LocalDate> = todayFlow()
) : ViewModel() {

    @OptIn(ExperimentalCoroutinesApi::class)
    val uiState: StateFlow<FocusUiState> = combine(
        controller.state,
        settings.config,
        habitRepository.observeHabits(),
        today.flatMapLatest(focusRepository::observeMinutes),
        focusRepository.observeRecent()
    ) { timer, config, habits, minutes, recent ->
        FocusUiState(
            timer = timer,
            config = config,
            habits = habits.filter { it.unit == HabitUnit.MINUTES },
            todayMinutes = minutes,
            recent = recent
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), FocusUiState())

    fun change(update: (FocusConfig) -> FocusConfig) {
        viewModelScope.launch { settings.update(update) }
    }

    fun start() {
        uiState.value.config?.let(controller::start)
    }

    fun pause() = controller.pause()

    fun resume() = controller.resume()

    fun stop() = controller.stop()

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val container = (this[APPLICATION_KEY] as HabitApp).container
                FocusViewModel(
                    container.focusController,
                    container.focusSettings,
                    container.focusRepository,
                    container.habitRepository
                )
            }
        }
    }
}
