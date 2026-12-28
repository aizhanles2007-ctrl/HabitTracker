package com.example.habittracker.work

import android.Manifest
import android.annotation.SuppressLint
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.annotation.StringRes
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import com.example.habittracker.MainActivity
import com.example.habittracker.R
import com.example.habittracker.domain.Milestone
import com.example.habittracker.domain.TrackedHabit
import com.example.habittracker.focus.FocusService
import com.example.habittracker.focus.FocusState
import com.example.habittracker.ui.components.amountText
import com.example.habittracker.ui.components.withUnit
import java.time.LocalDate

/** Қолданбаның барлық хабарламасы осы жерде жасалады. */
class NotificationHelper(private val context: Context) {

    fun createChannels() {
        val manager = context.getSystemService(NotificationManager::class.java)
        fun channel(id: String, @StringRes name: Int, importance: Int) =
            manager.createNotificationChannel(
                NotificationChannel(id, context.getString(name), importance)
            )
        channel(REMINDER, R.string.channel_name, NotificationManager.IMPORTANCE_HIGH)
        channel(ACHIEVEMENT, R.string.channel_achievement, NotificationManager.IMPORTANCE_DEFAULT)
        channel(FOCUS, R.string.channel_focus, NotificationManager.IMPORTANCE_LOW)
        channel(FOCUS_DONE, R.string.channel_focus_done, NotificationManager.IMPORTANCE_HIGH)
        // 2.0 нұсқасының дыбыссыз арнасы. Арнаның маңызын кодпен көтеру мүмкін емес.
        manager.deleteNotificationChannel("reminder")
    }

    fun canNotify(): Boolean {
        val permissionGranted = Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED
        return permissionGranted && NotificationManagerCompat.from(context).areNotificationsEnabled()
    }

    /** Кешкі қорытынды: қандай әдеттер қалғанын атымен айтады. */
    fun showDailyReminder(remaining: List<String>) {
        val names = remaining.joinToString()
        show(
            DAILY_ID,
            builder(REMINDER, HOME_LINK)
                .setContentTitle(context.getString(R.string.notification_text, remaining.size))
                .setContentText(names)
                .setStyle(NotificationCompat.BigTextStyle().bigText(names))
        )
    }

    fun showTest() = show(
        DAILY_ID,
        builder(REMINDER, HOME_LINK)
            .setContentTitle(context.getString(R.string.notification_title))
            .setContentText(context.getString(R.string.notification_test_text))
    )

    /** Бір әдеттің еске салуы. Қолданбаны ашпай-ақ, хабарламаның өзінен белгілеуге болады. */
    fun showHabitReminder(habit: TrackedHabit, today: LocalDate) {
        val log = habit.logOn(today)
        val action = if (habit.isSimple) {
            context.getString(R.string.mark_today)
        } else {
            "+" + context.withUnit(habit.step, habit.unit)
        }
        show(
            habitNotificationId(habit.id),
            builder(REMINDER, habitLink(habit.id))
                .setContentTitle("${habit.icon.emoji} ${habit.name}")
                .setContentText(
                    if (habit.isSimple) {
                        habit.description.ifEmpty { context.getString(R.string.notification_habit) }
                    } else {
                        context.amountText(log, habit.unit)
                    }
                )
                .apply {
                    if (!habit.isSimple) setProgress(log.goal, log.amount, false)
                }
                .addAction(0, action, MarkReceiver.intent(context, habit.id))
        )
    }

    fun showMilestone(habit: TrackedHabit, milestone: Milestone) = show(
        habitNotificationId(habit.id),
        builder(ACHIEVEMENT, habitLink(habit.id))
            .setContentTitle(
                context.getString(R.string.milestone_title, milestone.emoji, milestone.days)
            )
            .setContentText(context.getString(R.string.milestone_text, habit.name))
    )

    fun cancelHabit(habitId: Long) =
        NotificationManagerCompat.from(context).cancel(habitNotificationId(habitId))

    fun focusProgress(state: FocusState): Notification {
        val isPaused = state.status == FocusState.Status.PAUSED
        val shownMillis = state.shownSeconds * 1000L
        val isCountDown = state.totalSeconds != null
        return builder(FOCUS, FOCUS_LINK)
            .setContentTitle(
                context.getString(if (isPaused) R.string.focus_paused else R.string.focus_running)
            )
            .setOngoing(true)
            .setAutoCancel(false)
            .setSilent(true)
            .apply {
                if (isPaused) {
                    setContentText("%02d:%02d".format(state.shownSeconds / 60, state.shownSeconds % 60))
                } else {
                    setUsesChronometer(true)
                    setChronometerCountDown(isCountDown)
                    val now = System.currentTimeMillis()
                    setWhen(if (isCountDown) now + shownMillis else now - shownMillis)
                }
            }
            .addAction(
                0,
                context.getString(if (isPaused) R.string.focus_resume else R.string.focus_pause),
                focusAction(FocusService.ACTION_TOGGLE)
            )
            .addAction(
                0,
                context.getString(R.string.focus_stop),
                focusAction(FocusService.ACTION_STOP)
            )
            .build()
    }

    fun updateFocus(state: FocusState) = notify(FOCUS_ID, focusProgress(state))

    fun showFocusFinished(minutes: Int) = show(
        FOCUS_DONE_ID,
        builder(FOCUS_DONE, FOCUS_LINK)
            .setContentTitle(context.getString(R.string.focus_finished))
            .setContentText(context.getString(R.string.focus_finished_text, minutes))
    )

    private fun focusAction(action: String): PendingIntent = PendingIntent.getService(
        context,
        0,
        Intent(context, FocusService::class.java).setAction(action),
        PendingIntent.FLAG_IMMUTABLE
    )

    private fun builder(channel: String, link: String) =
        NotificationCompat.Builder(context, channel)
            .setSmallIcon(R.drawable.ic_check)
            .setColor(ContextCompat.getColor(context, R.color.accent))
            .setContentIntent(
                PendingIntent.getActivity(
                    context,
                    0,
                    openAppIntent(context, link),
                    PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
                )
            )
            .setAutoCancel(true)

    private fun show(id: Int, builder: NotificationCompat.Builder) = notify(id, builder.build())

    // Рұқсат canNotify() ішінде тексеріледі.
    @SuppressLint("MissingPermission")
    private fun notify(id: Int, notification: Notification) {
        if (canNotify()) NotificationManagerCompat.from(context).notify(id, notification)
    }

    companion object {
        const val FOCUS_ID = 2
        const val HOME_LINK = "habits://home"
        const val FOCUS_LINK = "habits://focus"

        private const val REMINDER = "habit_reminder"
        private const val ACHIEVEMENT = "achievement"
        private const val FOCUS = "focus"
        private const val FOCUS_DONE = "focus_done"
        private const val DAILY_ID = 1
        private const val FOCUS_DONE_ID = 3
        private const val HABIT_ID_BASE = 1000

        fun habitLink(habitId: Long) = "habits://habit/$habitId"

        private fun habitNotificationId(habitId: Long) = HABIT_ID_BASE + habitId.toInt()

        /** Сілтемеге сай экранды навигация өзі ашады. */
        fun openAppIntent(context: Context, link: String): Intent =
            Intent(Intent.ACTION_VIEW, link.toUri(), context, MainActivity::class.java)
                .setFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
    }
}
