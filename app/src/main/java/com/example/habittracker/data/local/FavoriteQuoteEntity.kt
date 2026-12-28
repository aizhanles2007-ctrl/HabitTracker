package com.example.habittracker.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

/** Мәтіннің өзі кілт: бір цитата тізімге екі рет түспейді. */
@Entity(tableName = "favorite_quotes")
data class FavoriteQuoteEntity(
    @PrimaryKey val text: String,
    val author: String,
    val savedAt: Long
)
