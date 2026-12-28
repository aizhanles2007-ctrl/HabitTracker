package com.example.habittracker.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey

/**
 * Бір жол = бір әдеттің бір күнгі жазбасы. Құрама кілт қайталануға жол бермейді.
 * amount >= goal болса, күн орындалған болып саналады.
 */
@Entity(
    tableName = "completions",
    primaryKeys = ["habitId", "date"],
    foreignKeys = [
        ForeignKey(
            entity = HabitEntity::class,
            parentColumns = ["id"],
            childColumns = ["habitId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class CompletionEntity(
    val habitId: Long,
    val date: String,
    @ColumnInfo(defaultValue = "1") val amount: Int = 1,
    /** Сол күнгі мақсаттың көшірмесі. */
    @ColumnInfo(defaultValue = "1") val goal: Int = 1,
    @ColumnInfo(defaultValue = "") val note: String = ""
)
