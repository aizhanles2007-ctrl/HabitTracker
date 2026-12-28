package com.example.habittracker.work

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.habittracker.HabitApp
import java.time.LocalDate

/** Бір әдеттің жеке уақытындағы еске салуы. */
class HabitReminderWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val container = (applicationContext as HabitApp).container
        val habitId = inputData.getLong(KEY_HABIT_ID, 0)
        // Әдет өшірілген немесе еске салуы алынған болса, тізбек осы жерде тоқтайды.
        val habit = container.habitRepository.find(habitId) ?: return Result.success()
        val time = habit.reminderTime ?: return Result.success()
        container.workScheduler.scheduleNextHabitReminder(habitId, time)

        val today = LocalDate.now()
        if (!habit.isDoneOn(today)) container.notificationHelper.showHabitReminder(habit, today)
        return Result.success()
    }

    companion object {
        const val KEY_HABIT_ID = "habit_id"
    }
}
