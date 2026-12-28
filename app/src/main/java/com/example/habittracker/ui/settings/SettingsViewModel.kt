package com.example.habittracker.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.habittracker.HabitApp
import com.example.habittracker.data.settings.ReminderConfig
import com.example.habittracker.data.settings.ReminderSettings
import com.example.habittracker.data.settings.ThemeMode
import com.example.habittracker.data.settings.UserPreferences
import com.example.habittracker.data.settings.UserSettings
import com.example.habittracker.work.WorkScheduler
import java.time.LocalTime
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(
    private val settings: ReminderSettings,
    private val userSettings: UserSettings,
    private val scheduler: WorkScheduler
) : ViewModel() {

    /** null = баптау әлі оқылған жоқ. */
    val config: StateFlow<ReminderConfig?> =
        settings.config.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val user: StateFlow<UserPreferences?> =
        userSettings.preferences.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    fun setName(name: String) {
        viewModelScope.launch { userSettings.setName(name) }
    }

    fun setTheme(theme: ThemeMode) {
        viewModelScope.launch { userSettings.setTheme(theme) }
    }

    fun setEnabled(enabled: Boolean) = update { it.copy(enabled = enabled) }

    fun setTime(time: LocalTime) = update { it.copy(time = time) }

    fun sendTestReminder() = scheduler.sendTestReminder()

    private fun update(change: (ReminderConfig) -> ReminderConfig) {
        val updated = change(config.value ?: return)
        viewModelScope.launch {
            settings.save(updated)
            if (updated.enabled) {
                scheduler.scheduleReminder(updated.time)
            } else {
                scheduler.cancelReminder()
            }
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val container = (this[APPLICATION_KEY] as HabitApp).container
                SettingsViewModel(
                    container.reminderSettings,
                    container.userSettings,
                    container.workScheduler
                )
            }
        }
    }
}
