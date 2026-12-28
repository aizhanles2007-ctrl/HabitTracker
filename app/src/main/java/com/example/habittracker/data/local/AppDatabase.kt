package com.example.habittracker.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [
        HabitEntity::class,
        CompletionEntity::class,
        QuoteEntity::class,
        FavoriteQuoteEntity::class,
        FocusSessionEntity::class
    ],
    version = 3,
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun habitDao(): HabitDao
    abstract fun quoteDao(): QuoteDao
    abstract fun focusDao(): FocusDao
}
