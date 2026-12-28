package com.example.habittracker

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.habittracker.data.settings.ThemeMode
import com.example.habittracker.ui.HabitNavHost
import com.example.habittracker.ui.onboarding.OnboardingScreen
import com.example.habittracker.ui.theme.HabitTrackerTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val settings = (application as HabitApp).container.userSettings

        setContent {
            // null = баптау әлі оқылған жоқ: тек фон көрсетеміз, экран жыпылықтамайды.
            val user by settings.preferences.collectAsStateWithLifecycle(initialValue = null)
            val isDark = when (user?.theme) {
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
                ThemeMode.SYSTEM, null -> isSystemInDarkTheme()
            }
            LaunchedEffect(isDark) { applySystemBars(isDark) }

            HabitTrackerTheme(darkTheme = isDark) {
                Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    val scope = rememberCoroutineScope()
                    when (user?.isOnboardingDone) {
                        true -> HabitNavHost()
                        false -> OnboardingScreen(
                            onStart = { name -> scope.launch { settings.finishOnboarding(name) } }
                        )
                        null -> Unit
                    }
                }
            }
        }
    }

    /** Қолданба тақырыбы жүйеден бөлек болса, сағат пен батарея түсі де соған сай болуы керек. */
    private fun applySystemBars(isDark: Boolean) {
        val style = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT) { isDark }
        enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
    }
}
