package com.example.habittracker.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "daily_quotes")
data class QuoteEntity(
    @PrimaryKey val date: String,
    val text: String,
    val author: String
)
