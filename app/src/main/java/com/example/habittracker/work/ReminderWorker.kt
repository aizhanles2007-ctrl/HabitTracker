package com.example.habittracker.work

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.habittracker.HabitApp
import java.time.LocalDate
import kotlinx.coroutines.flow.first

class ReminderWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val container = (applicationContext as HabitApp).container

        if (inputData.getBoolean(KEY_IS_TEST, false)) {
            container.notificationHelper.showTest()
            return Result.success()
        }

        val config = container.reminderSettings.config.first()
        if (!config.enabled) return Result.success()
        container.workScheduler.scheduleNextReminder(config.time)

        val remaining = container.habitRepository.getRemainingNames(LocalDate.now())
        if (remaining.isNotEmpty()) container.notificationHelper.showDailyReminder(remaining)
        return Result.success()
    }

    companion object {
        const val KEY_IS_TEST = "is_test"
    }
}
