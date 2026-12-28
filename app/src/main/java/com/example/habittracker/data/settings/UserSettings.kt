package com.example.habittracker.data.settings

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.userDataStore by preferencesDataStore(name = "user")

enum class ThemeMode { SYSTEM, LIGHT, DARK }

data class UserPreferences(
    val name: String = "",
    val theme: ThemeMode = ThemeMode.SYSTEM,
    val isOnboardingDone: Boolean = false
)

class UserSettings(private val context: Context) {

    val preferences: Flow<UserPreferences> = context.userDataStore.data.map { stored ->
        UserPreferences(
            name = stored[NAME].orEmpty(),
            theme = ThemeMode.entries.find { it.name == stored[THEME] } ?: ThemeMode.SYSTEM,
            isOnboardingDone = stored[ONBOARDING_DONE] ?: false
        )
    }

    suspend fun setName(name: String) {
        context.userDataStore.edit { it[NAME] = name.trim() }
    }

    suspend fun setTheme(theme: ThemeMode) {
        context.userDataStore.edit { it[THEME] = theme.name }
    }

    suspend fun finishOnboarding(name: String) {
        context.userDataStore.edit {
            it[NAME] = name.trim()
            it[ONBOARDING_DONE] = true
        }
    }

    companion object {
        const val MAX_NAME_LENGTH = 24

        private val NAME = stringPreferencesKey("name")
        private val THEME = stringPreferencesKey("theme")
        private val ONBOARDING_DONE = booleanPreferencesKey("onboarding_done")
    }
}
