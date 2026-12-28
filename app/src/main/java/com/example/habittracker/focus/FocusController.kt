package com.example.habittracker.focus

import android.content.Context
import android.content.Intent
import android.os.SystemClock
import androidx.core.content.ContextCompat
import com.example.habittracker.data.repository.FocusRepository
import com.example.habittracker.data.settings.FocusConfig
import java.time.LocalDate
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Экран мен сервистің ортақ нүктесі. Экран батырмаларды осында жібереді,
 * сервис осы күйге қарап дыбысты ойнатып, хабарламаны жаңартады.
 */
class FocusController(
    private val context: Context,
    private val repository: FocusRepository,
    private val scope: CoroutineScope
) {
    private val timer = FocusTimer(SystemClock::elapsedRealtime)

    private val _state = MutableStateFlow(FocusState())
    val state: StateFlow<FocusState> = _state.asStateFlow()

    /** Ағымдағы сессияның баптауы. */
    var config = FocusConfig()
        private set

    fun start(config: FocusConfig) {
        this.config = config
        timer.start(if (config.isStopwatch) null else config.minutes)
        refresh()
        ContextCompat.startForegroundService(context, Intent(context, FocusService::class.java))
    }

    fun pause() {
        timer.pause()
        refresh()
    }

    fun resume() {
        timer.resume()
        refresh()
    }

    /** Мерзімінен бұрын тоқтатса да, өткен толық минуттар сақталады. */
    fun stop() {
        val wasActive = _state.value.isActive
        val minutes = timer.stop()
        refresh()
        if (wasActive) save(minutes)
    }

    /** Сервис секунд сайын шақырады. Уақыт дәл осы сәтте бітсе, true қайтарады. */
    fun tick(): Boolean {
        val wasActive = _state.value.isActive
        refresh()
        val hasJustFinished = wasActive && _state.value.status == FocusState.Status.FINISHED
        if (hasJustFinished) save(config.minutes)
        return hasJustFinished
    }

    private fun refresh() {
        val current = timer.state()
        _state.update { current }
    }

    private fun save(minutes: Int) {
        val session = config
        scope.launch {
            repository.save(LocalDate.now(), minutes, session.memo, session.habitId)
        }
    }
}
