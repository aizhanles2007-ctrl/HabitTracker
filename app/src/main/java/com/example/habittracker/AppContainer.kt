package com.example.habittracker

import android.content.Context
import androidx.room.Room
import com.example.habittracker.data.local.AppDatabase
import com.example.habittracker.data.local.MIGRATION_1_2
import com.example.habittracker.data.local.MIGRATION_2_3
import com.example.habittracker.data.remote.createZenQuotesApi
import com.example.habittracker.data.repository.FocusRepository
import com.example.habittracker.data.repository.HabitRepository
import com.example.habittracker.data.repository.QuoteRepository
import com.example.habittracker.data.settings.FocusSettings
import com.example.habittracker.data.settings.ReminderSettings
import com.example.habittracker.data.settings.UserSettings
import com.example.habittracker.focus.FocusController
import com.example.habittracker.work.NotificationHelper
import com.example.habittracker.work.WorkScheduler
import kotlinx.coroutines.CoroutineScope

/** Барлық модульді бір жерде құрып, бір-біріне береді. */
class AppContainer(context: Context, scope: CoroutineScope) {

    private val database =
        Room.databaseBuilder(context, AppDatabase::class.java, "habits.db")
            .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
            .build()

    val habitRepository = HabitRepository(database.habitDao())
    val quoteRepository = QuoteRepository(createZenQuotesApi(), database.quoteDao())
    val focusRepository = FocusRepository(database.focusDao(), habitRepository)
    val reminderSettings = ReminderSettings(context)
    val userSettings = UserSettings(context)
    val focusSettings = FocusSettings(context)
    val focusController = FocusController(context, focusRepository, scope)
    val notificationHelper = NotificationHelper(context)
    val workScheduler = WorkScheduler(context)
}
