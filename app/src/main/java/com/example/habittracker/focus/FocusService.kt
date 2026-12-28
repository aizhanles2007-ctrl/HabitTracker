package com.example.habittracker.focus

import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import android.os.PowerManager
import androidx.core.app.ServiceCompat
import com.example.habittracker.HabitApp
import com.example.habittracker.work.NotificationHelper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** Экран өшсе де таймер мен дыбысты ұстап тұратын алдыңғы жоспар сервисі. */
class FocusService : Service() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private val container get() = (application as HabitApp).container
    private val controller get() = container.focusController
    private val notifications get() = container.notificationHelper

    private lateinit var player: SoundPlayer
    private lateinit var wakeLock: PowerManager.WakeLock
    private var session: Job? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        player = SoundPlayer(this)
        wakeLock = (getSystemService(Context.POWER_SERVICE) as PowerManager)
            .newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "HabitTracker:focus")
            .apply { setReferenceCounted(false) }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        // Жүйе бұл шақыруды сервис басталған соң бірнеше секунд ішінде күтеді.
        ServiceCompat.startForeground(
            this,
            NotificationHelper.FOCUS_ID,
            notifications.focusProgress(controller.state.value),
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK
            } else {
                0
            }
        )
        when (intent?.action) {
            ACTION_TOGGLE ->
                if (controller.state.value.status == FocusState.Status.RUNNING) {
                    controller.pause()
                } else {
                    controller.resume()
                }
            ACTION_STOP -> controller.stop()
            else -> startSession()
        }
        if (session == null) stopSelf()
        return START_NOT_STICKY
    }

    private fun startSession() {
        session?.cancel()
        lastStatus = null
        session = scope.launch {
            launch {
                player.play(controller.config.sound, controller.config.customSoundUri)
                // Дыбыс дайындалып жатқанда кідірту басылуы мүмкін.
                if (controller.state.value.status == FocusState.Status.PAUSED) player.pause()
            }
            launch { controller.state.collect(::onStateChanged) }
            while (true) {
                if (controller.tick()) notifications.showFocusFinished(controller.config.minutes)
                delay(TICK_MILLIS)
            }
        }
    }

    private var lastStatus: FocusState.Status? = null

    private fun onStateChanged(state: FocusState) {
        if (!state.isActive) {
            stopSelf()
            return
        }
        if (state.status != lastStatus) {
            if (state.status == FocusState.Status.PAUSED) {
                player.pause()
                if (wakeLock.isHeld) wakeLock.release()
            } else {
                if (lastStatus == FocusState.Status.PAUSED) player.resume()
                wakeLock.acquire(MAX_SESSION_MILLIS)
            }
            lastStatus = state.status
            // Секундтарды хабарламаның өз хронометрі санайды, сондықтан жиі жаңартпаймыз.
            notifications.updateFocus(state)
        }
    }

    override fun onDestroy() {
        scope.cancel()
        player.release()
        if (wakeLock.isHeld) wakeLock.release()
        super.onDestroy()
    }

    companion object {
        const val ACTION_TOGGLE = "toggle"
        const val ACTION_STOP = "stop"
        private const val TICK_MILLIS = 500L
        private const val MAX_SESSION_MILLIS = 4 * 60 * 60 * 1000L
    }
}
