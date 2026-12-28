package com.example.habittracker.work

import android.content.Context
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequest
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import com.example.habittracker.domain.delayUntil
import java.time.LocalTime
import java.time.ZonedDateTime
import java.util.concurrent.TimeUnit

class WorkScheduler(private val context: Context) {

    private val workManager get() = WorkManager.getInstance(context)

    /** Пайдаланушы уақытты өзгертті: ескі жоспар жаңасымен ауысады. */
    fun scheduleReminder(time: LocalTime) = enqueueDaily(time, ExistingWorkPolicy.REPLACE)

    /** Қолданба ашылғанда: жоспар жоғалып қалса ғана қайта қойылады. */
    fun ensureReminder(time: LocalTime) = enqueueDaily(time, ExistingWorkPolicy.KEEP)

    /** Worker ішінен шақырылады: REPLACE орындалып жатқан жұмыстың өзін тоқтатар еді. */
    fun scheduleNextReminder(time: LocalTime) =
        enqueueDaily(time, ExistingWorkPolicy.APPEND_OR_REPLACE)

    fun cancelReminder() {
        workManager.cancelUniqueWork(REMINDER_WORK)
    }

    /** Әдет сақталғанда немесе өшірілгенде шақырылады. null = еске салу керек емес. */
    fun setHabitReminder(habitId: Long, time: LocalTime?) {
        if (time == null) {
            workManager.cancelUniqueWork(habitWork(habitId))
        } else {
            enqueueHabit(habitId, time, ExistingWorkPolicy.REPLACE)
        }
    }

    fun ensureHabitReminder(habitId: Long, time: LocalTime) =
        enqueueHabit(habitId, time, ExistingWorkPolicy.KEEP)

    fun scheduleNextHabitReminder(habitId: Long, time: LocalTime) =
        enqueueHabit(habitId, time, ExistingWorkPolicy.APPEND_OR_REPLACE)

    private fun enqueueDaily(time: LocalTime, policy: ExistingWorkPolicy) =
        enqueueAt(time, OneTimeWorkRequestBuilder<ReminderWorker>(), REMINDER_WORK, policy)

    private fun enqueueHabit(habitId: Long, time: LocalTime, policy: ExistingWorkPolicy) {
        val request = OneTimeWorkRequestBuilder<HabitReminderWorker>()
            .setInputData(workDataOf(HabitReminderWorker.KEY_HABIT_ID to habitId))
        enqueueAt(time, request, habitWork(habitId), policy)
    }

    /**
     * 24 сағаттық қайталаудың орнына әр еске салу келесісін өзі жоспарлайды.
     * Сондықтан жүйе бір рет кешіктірсе, ол кешігу келесі күндерге жиналмайды.
     */
    private fun enqueueAt(
        time: LocalTime,
        request: OneTimeWorkRequest.Builder,
        name: String,
        policy: ExistingWorkPolicy
    ) {
        val delay = delayUntil(ZonedDateTime.now(), time)
        request.setInitialDelay(delay.toMillis(), TimeUnit.MILLISECONDS)
        workManager.enqueueUniqueWork(name, policy, request.build())
    }

    private fun habitWork(habitId: Long) = "habit_reminder_$habitId"

    fun sendTestReminder() {
        workManager.enqueue(
            OneTimeWorkRequestBuilder<ReminderWorker>()
                .setInputData(workDataOf(ReminderWorker.KEY_IS_TEST to true))
                .build()
        )
    }

    /** Қолданба әр ашылғанда шақырылады, KEEP бұрынғы жоспарды сақтайды. */
    fun scheduleQuoteSync() {
        val request = PeriodicWorkRequestBuilder<QuoteSyncWorker>(24, TimeUnit.HOURS)
            .setConstraints(Constraints(requiredNetworkType = NetworkType.CONNECTED))
            .build()
        workManager.enqueueUniquePeriodicWork(
            QUOTE_WORK,
            ExistingPeriodicWorkPolicy.KEEP,
            request
        )
    }

    private companion object {
        const val REMINDER_WORK = "next_reminder"
        const val QUOTE_WORK = "daily_quote"
    }
}
