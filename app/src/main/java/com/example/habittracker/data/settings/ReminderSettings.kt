package com.example.habittracker.data.settings

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import java.time.LocalTime
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "reminder")

data class ReminderConfig(
    val enabled: Boolean = false,
    val time: LocalTime = LocalTime.of(20, 0)
)

class ReminderSettings(private val context: Context) {

    val config: Flow<ReminderConfig> = context.dataStore.data.map { preferences ->
        val default = ReminderConfig()
        ReminderConfig(
            enabled = preferences[ENABLED] ?: default.enabled,
            time = LocalTime.of(
                preferences[HOUR] ?: default.time.hour,
                preferences[MINUTE] ?: default.time.minute
            )
        )
    }

    suspend fun save(config: ReminderConfig) {
        context.dataStore.edit { preferences ->
            preferences[ENABLED] = config.enabled
            preferences[HOUR] = config.time.hour
            preferences[MINUTE] = config.time.minute
        }
    }

    private companion object {
        val ENABLED = booleanPreferencesKey("enabled")
        val HOUR = intPreferencesKey("hour")
        val MINUTE = intPreferencesKey("minute")
    }
}
