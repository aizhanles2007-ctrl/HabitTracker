package com.example.habittracker.work

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.habittracker.HabitApp
import com.example.habittracker.data.repository.RefreshResult

class QuoteSyncWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val repository = (applicationContext as HabitApp).container.quoteRepository
        return when (repository.refresh()) {
            RefreshResult.UPDATED,
            RefreshResult.ALREADY_FRESH,
            RefreshResult.EMPTY -> Result.success()

            RefreshResult.TIMEOUT,
            RefreshResult.NO_NETWORK,
            RefreshResult.TOO_MANY_REQUESTS,
            RefreshResult.SERVER_ERROR ->
                if (runAttemptCount < MAX_RETRIES) Result.retry() else Result.success()
        }
    }

    private companion object {
        const val MAX_RETRIES = 3
    }
}
