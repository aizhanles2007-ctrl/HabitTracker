package com.example.habittracker.data.settings

import android.content.Context
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.habittracker.focus.FocusSound
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.focusDataStore by preferencesDataStore(name = "focus")

/** Фокус экранындағы соңғы таңдау. Келесі ашқанда сол күйі тұрады. */
data class FocusConfig(
    val minutes: Int = 25,
    val isStopwatch: Boolean = false,
    val sound: FocusSound = FocusSound.RAIN,
    val customSoundUri: String? = null,
    val habitId: Long? = null,
    val memo: String = ""
)

class FocusSettings(private val context: Context) {

    val config: Flow<FocusConfig> = context.focusDataStore.data.map(::read)

    /** Оқу мен жазу бір транзакцияда: қатар келген екі өзгеріс бірін-бірі өшірмейді. */
    suspend fun update(change: (FocusConfig) -> FocusConfig) {
        context.focusDataStore.edit { stored -> write(stored, change(read(stored))) }
    }

    private fun read(stored: Preferences): FocusConfig {
        val default = FocusConfig()
        return FocusConfig(
            minutes = stored[MINUTES] ?: default.minutes,
            isStopwatch = stored[STOPWATCH] ?: default.isStopwatch,
            sound = FocusSound.entries.find { it.name == stored[SOUND] } ?: default.sound,
            customSoundUri = stored[CUSTOM_URI],
            habitId = stored[HABIT],
            memo = stored[MEMO].orEmpty()
        )
    }

    private fun write(stored: MutablePreferences, config: FocusConfig) {
        stored[MINUTES] = config.minutes
        stored[STOPWATCH] = config.isStopwatch
        stored[SOUND] = config.sound.name
        stored[MEMO] = config.memo
        stored.setOrRemove(CUSTOM_URI, config.customSoundUri)
        stored.setOrRemove(HABIT, config.habitId)
    }

    private fun <T> MutablePreferences.setOrRemove(key: Preferences.Key<T>, value: T?) {
        if (value == null) remove(key) else set(key, value)
    }

    private companion object {
        val MINUTES = intPreferencesKey("minutes")
        val STOPWATCH = booleanPreferencesKey("stopwatch")
        val SOUND = stringPreferencesKey("sound")
        val CUSTOM_URI = stringPreferencesKey("custom_uri")
        val HABIT = longPreferencesKey("habit")
        val MEMO = stringPreferencesKey("memo")
    }
}
