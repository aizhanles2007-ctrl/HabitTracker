package com.example.habittracker.ui.edit

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.habittracker.HabitApp
import com.example.habittracker.data.local.HabitEntity
import com.example.habittracker.data.repository.HabitRepository
import com.example.habittracker.domain.HabitColor
import com.example.habittracker.domain.HabitIcon
import com.example.habittracker.domain.HabitTemplate
import com.example.habittracker.domain.HabitUnit
import com.example.habittracker.ui.HABIT_ID
import com.example.habittracker.ui.NEW_HABIT_ID
import java.time.LocalDate
import java.time.LocalTime
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class EditResult { SAVED, DELETED }

data class EditUiState(
    val isNew: Boolean,
    val isLoading: Boolean = false,
    val name: String = "",
    val description: String = "",
    val color: HabitColor = HabitColor.ROSE,
    val icon: HabitIcon = HabitIcon.HEART,
    val unit: HabitUnit = HabitUnit.TIMES,
    /** Өрісте уақытша бос тұруы мүмкін, сондықтан мәтін түрінде сақталады. */
    val goal: String = "1",
    val step: String = "1",
    val reminderTime: LocalTime? = null,
    val showNameError: Boolean = false,
    val showGoalError: Boolean = false,
    val isBusy: Boolean = false,
    val result: EditResult? = null
)

class EditHabitViewModel(
    private val habitId: Long,
    private val repository: HabitRepository,
    private val onReminderChange: (Long, LocalTime?) -> Unit = { _, _ -> },
    private val now: () -> LocalDate = { LocalDate.now() }
) : ViewModel() {

    private val isNew = habitId == NEW_HABIT_ID
    private var original: HabitEntity? = null

    private val _uiState = MutableStateFlow(EditUiState(isNew = isNew, isLoading = !isNew))
    val uiState: StateFlow<EditUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch { if (isNew) suggestColor() else loadHabit() }
    }

    /** Жаңа әдетке шеңберде әлі жоқ түсті ұсынамыз. */
    private suspend fun suggestColor() {
        val used = repository.observeHabits().first().map { it.color }
        val free = HabitColor.entries.find { it !in used } ?: return
        _uiState.update { it.copy(color = free) }
    }

    private suspend fun loadHabit() {
        val habit = repository.getHabit(habitId)
        original = habit
        _uiState.update {
            if (habit == null) {
                // Әдет басқа жерде өшірілген: өңдейтін ештеңе қалмады.
                it.copy(isLoading = false, result = EditResult.DELETED)
            } else {
                it.copy(
                    isLoading = false,
                    name = habit.name,
                    description = habit.description,
                    color = habit.color,
                    icon = habit.icon,
                    unit = habit.unit,
                    goal = "${habit.goal}",
                    step = "${habit.step}",
                    reminderTime = habit.reminderTime?.let(LocalTime::parse)
                )
            }
        }
    }

    fun applyTemplate(template: HabitTemplate, name: String) {
        _uiState.update {
            it.copy(
                name = name,
                color = template.color,
                icon = template.icon,
                unit = template.unit,
                goal = "${template.goal}",
                step = "${template.step}",
                showNameError = false,
                showGoalError = false
            )
        }
    }

    /** Өлшем ауысқанда ескі сан мағынасын жоғалтады: 2000 мл 2000 км болып кетпеуі керек. */
    fun onUnitChange(value: HabitUnit) {
        if (value == _uiState.value.unit) return
        _uiState.update {
            it.copy(
                unit = value,
                goal = "${value.defaultGoal}",
                step = "${value.defaultStep}",
                showGoalError = false
            )
        }
    }

    fun onGoalChange(value: String) {
        _uiState.update { it.copy(goal = digits(value), showGoalError = false) }
    }

    fun onStepChange(value: String) {
        _uiState.update { it.copy(step = digits(value), showGoalError = false) }
    }

    fun onReminderChange(value: LocalTime?) {
        _uiState.update { it.copy(reminderTime = value) }
    }

    private fun digits(value: String) = value.filter(Char::isDigit).take(MAX_GOAL_DIGITS)

    fun onNameChange(value: String) {
        _uiState.update { it.copy(name = value.take(MAX_NAME_LENGTH), showNameError = false) }
    }

    fun onDescriptionChange(value: String) {
        _uiState.update { it.copy(description = value.take(MAX_DESCRIPTION_LENGTH)) }
    }

    fun onColorChange(value: HabitColor) {
        _uiState.update { it.copy(color = value) }
    }

    fun onIconChange(value: HabitIcon) {
        _uiState.update { it.copy(icon = value) }
    }

    fun save() {
        val state = _uiState.value
        if (state.isBusy || state.isLoading) return

        val name = state.name.trim()
        val goal = state.goal.toIntOrNull() ?: 0
        // Мақсат 1 болса, қадам өрісі көрінбейді.
        val step = if (goal == 1) 1 else state.step.toIntOrNull() ?: 0
        val isGoalValid = goal >= 1 && step in 1..goal
        if (name.isEmpty() || !isGoalValid) {
            _uiState.update { it.copy(showNameError = name.isEmpty(), showGoalError = !isGoalValid) }
            return
        }

        _uiState.update { it.copy(isBusy = true) }
        viewModelScope.launch {
            // Өңдегенде id мен құрылған күні сақталады, сондықтан тарих жоғалмайды.
            val base = original ?: HabitEntity(name = name, createdDate = now().toString())
            val id = repository.save(
                base.copy(
                    name = name,
                    description = state.description.trim(),
                    color = state.color,
                    icon = state.icon,
                    goal = goal,
                    unit = state.unit,
                    step = step,
                    reminderTime = state.reminderTime?.toString()
                ),
                now()
            )
            onReminderChange(id, state.reminderTime)
            _uiState.update { it.copy(result = EditResult.SAVED) }
        }
    }

    fun delete() {
        if (isNew || _uiState.value.isBusy) return
        _uiState.update { it.copy(isBusy = true) }
        viewModelScope.launch {
            repository.delete(habitId)
            onReminderChange(habitId, null)
            _uiState.update { it.copy(result = EditResult.DELETED) }
        }
    }

    companion object {
        const val MAX_NAME_LENGTH = 60
        const val MAX_DESCRIPTION_LENGTH = 200
        private const val MAX_GOAL_DIGITS = 5

        val Factory = viewModelFactory {
            initializer {
                val container = (this[APPLICATION_KEY] as HabitApp).container
                val habitId = createSavedStateHandle().get<Long>(HABIT_ID) ?: NEW_HABIT_ID
                EditHabitViewModel(
                    habitId = habitId,
                    repository = container.habitRepository,
                    onReminderChange = container.workScheduler::setHabitReminder
                )
            }
        }
    }
}
