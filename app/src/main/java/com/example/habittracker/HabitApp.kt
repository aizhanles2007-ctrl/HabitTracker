package com.example.habittracker

import android.app.Application
import com.example.habittracker.widget.updateAllWidgets
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class HabitApp : Application() {

    lateinit var container: AppContainer
        private set

    // Қолданбамен бірге өмір сүреді, сондықтан бөлек тоқтатудың қажеті жоқ.
    val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this, scope)
        container.notificationHelper.createChannels()
        container.workScheduler.scheduleQuoteSync()
        scope.launch { restoreReminders() }
        // Белгі қай жерден қойылса да, виджеттер бірден жаңарады.
        scope.launch {
            container.habitRepository.observeHabits().collect { updateAllWidgets(this@HabitApp) }
        }
    }

    private suspend fun restoreReminders() {
        val reminder = container.reminderSettings.config.first()
        if (reminder.enabled) container.workScheduler.ensureReminder(reminder.time)
        container.habitRepository.observeHabits().first().forEach { habit ->
            habit.reminderTime?.let { container.workScheduler.ensureHabitReminder(habit.id, it) }
        }
    }
}
