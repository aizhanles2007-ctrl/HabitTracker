package com.example.habittracker.data.repository

import com.example.habittracker.data.local.FocusDao
import com.example.habittracker.data.local.FocusSessionEntity
import com.example.habittracker.domain.HabitUnit
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow

class FocusRepository(private val dao: FocusDao, private val habits: HabitRepository) {

    fun observeRecent(): Flow<List<FocusSessionEntity>> = dao.observeRecent(RECENT_COUNT)

    fun observeMinutes(date: LocalDate): Flow<Int> = dao.observeMinutes(date.toString())

    /** Сессияны сақтайды және таңдалған әдеттің бүгінгі минутына қосады. */
    suspend fun save(date: LocalDate, minutes: Int, memo: String, habitId: Long?) {
        if (minutes <= 0) return
        val habit = habitId?.let { habits.find(it) }?.takeIf { it.unit == HabitUnit.MINUTES }
        dao.insert(
            FocusSessionEntity(
                date = date.toString(),
                minutes = minutes,
                memo = memo.trim(),
                habitName = habit?.name
            )
        )
        if (habit != null) habits.addAmount(habit.id, date, minutes)
    }

    private companion object {
        const val RECENT_COUNT = 5
    }
}
