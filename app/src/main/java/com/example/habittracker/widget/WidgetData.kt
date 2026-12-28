package com.example.habittracker.widget

import android.content.Context
import android.content.res.Configuration
import com.example.habittracker.HabitApp
import com.example.habittracker.data.settings.ThemeMode
import com.example.habittracker.domain.TrackedHabit
import java.time.LocalDate
import kotlinx.coroutines.flow.first

/** Виджет бір рет салынады, сондықтан Flow емес, сол сәттегі дерек керек. */
class WidgetData(val habits: List<TrackedHabit>, val today: LocalDate, val isDark: Boolean) {
    val done: Int get() = habits.count { it.isDoneOn(today) }
}

suspend fun loadWidgetData(context: Context): WidgetData {
    val container = (context.applicationContext as HabitApp).container
    val isSystemDark = context.resources.configuration.uiMode and
        Configuration.UI_MODE_NIGHT_MASK == Configuration.UI_MODE_NIGHT_YES
    return WidgetData(
        habits = container.habitRepository.observeHabits().first(),
        today = LocalDate.now(),
        isDark = when (container.userSettings.preferences.first().theme) {
            ThemeMode.SYSTEM -> isSystemDark
            ThemeMode.LIGHT -> false
            ThemeMode.DARK -> true
        }
    )
}
