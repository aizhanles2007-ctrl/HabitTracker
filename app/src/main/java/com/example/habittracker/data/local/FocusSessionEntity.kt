package com.example.habittracker.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

/** Аяқталған фокус сессиясы. Әдет атауы көшіріледі: әдет өшсе де тарих түсінікті қалады. */
@Entity(tableName = "focus_sessions")
data class FocusSessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val date: String,
    val minutes: Int,
    val memo: String,
    val habitName: String?
)
