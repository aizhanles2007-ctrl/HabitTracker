package com.example.habittracker.work

import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.habittracker.AppContainer
import com.example.habittracker.HabitApp
import java.time.LocalDate
import kotlinx.coroutines.launch

/** Хабарламадағы «Орындадым» немесе «+250 мл» батырмасы. */
class MarkReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val app = context.applicationContext as HabitApp
        val habitId = intent.getLongExtra(EXTRA_HABIT_ID, 0)
        // goAsync: дерекқорға жазылып біткенше жүйе процесті тоқтатпайды.
        val pending = goAsync()
        app.scope.launch {
            try {
                markOutsideApp(app.container, habitId)
                val habit = app.container.habitRepository.find(habitId)
                if (habit != null && !habit.isDoneOn(LocalDate.now())) {
                    app.container.notificationHelper.showHabitReminder(habit, LocalDate.now())
                }
            } finally {
                pending.finish()
            }
        }
    }

    companion object {
        private const val EXTRA_HABIT_ID = "habit_id"

        fun intent(context: Context, habitId: Long): PendingIntent = PendingIntent.getBroadcast(
            context,
            habitId.toInt(),
            Intent(context, MarkReceiver::class.java).putExtra(EXTRA_HABIT_ID, habitId),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
    }
}

/**
 * Хабарламадан не виджеттен белгілеу. Орындалып қойған әдеттің белгісін алмайды:
 * ескі хабарлама екі рет басылса да, дерек бұзылмауы керек.
 */
suspend fun markOutsideApp(container: AppContainer, habitId: Long) {
    val today = LocalDate.now()
    val repository = container.habitRepository
    val habit = repository.find(habitId) ?: return
    if (habit.isDoneOn(today)) {
        container.notificationHelper.cancelHabit(habitId)
        return
    }
    val milestone = repository.mark(habitId, today)
    if (repository.find(habitId)?.isDoneOn(today) == true) {
        container.notificationHelper.cancelHabit(habitId)
    }
    if (milestone != null) container.notificationHelper.showMilestone(habit, milestone)
}
