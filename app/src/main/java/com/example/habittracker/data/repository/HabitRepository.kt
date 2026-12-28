package com.example.habittracker.data.repository

import com.example.habittracker.data.local.HabitDao
import com.example.habittracker.data.local.HabitEntity
import com.example.habittracker.domain.DayLog
import com.example.habittracker.domain.Milestone
import com.example.habittracker.domain.TrackedHabit
import com.example.habittracker.domain.newMilestone
import java.time.LocalDate
import java.time.LocalTime
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOn

class HabitRepository(
    private val dao: HabitDao,
    private val dispatcher: CoroutineDispatcher = Dispatchers.Default
) {

    /** Барлық экранға ортақ дереккөз. Тарих үлкейгенде UI тоқтамауы үшін фонда жиналады. */
    fun observeHabits(): Flow<List<TrackedHabit>> =
        combine(dao.observeHabits(), dao.observeCompletions()) { habits, completions ->
            val completionsByHabit = completions.groupBy { it.habitId }
            habits.map { habit ->
                TrackedHabit(
                    id = habit.id,
                    name = habit.name,
                    description = habit.description,
                    color = habit.color,
                    icon = habit.icon,
                    createdDate = LocalDate.parse(habit.createdDate),
                    goal = habit.goal,
                    unit = habit.unit,
                    step = habit.step,
                    reminderTime = habit.reminderTime?.let(LocalTime::parse),
                    log = completionsByHabit[habit.id].orEmpty().associate {
                        LocalDate.parse(it.date) to DayLog(it.amount, it.goal, it.note)
                    }
                )
            }
        }.flowOn(dispatcher)

    suspend fun getHabit(habitId: Long): HabitEntity? = dao.getHabit(habitId)

    suspend fun getRemainingNames(date: LocalDate): List<String> =
        dao.getRemainingNames(date.toString())

    /** Сақталған әдеттің id-ін қайтарады. */
    suspend fun save(habit: HabitEntity, today: LocalDate): Long =
        dao.save(habit, today.toString())

    suspend fun delete(habitId: Long) = dao.delete(habitId)

    /**
     * Белгілеудің негізгі жолы: экран, виджет және хабарлама осыны шақырады.
     * Жай әдетті белгілейді не белгісін алады, өлшенетін әдетке бір қадам қосады.
     * Осы белгімен жаңа жетістік ашылса, соны қайтарады.
     */
    suspend fun mark(habitId: Long, date: LocalDate): Milestone? = withMilestone(habitId) { habit ->
        if (habit.isSimple) {
            dao.toggle(habitId, date.toString())
        } else {
            dao.addAmount(habitId, date.toString(), habit.step)
        }
    }

    suspend fun setDay(habitId: Long, date: LocalDate, amount: Int, note: String): Milestone? =
        withMilestone(habitId) { dao.setDay(habitId, date.toString(), amount, note) }

    /** Фокус таймері минутпен өлшенетін әдетке осылай қосылады. */
    suspend fun addAmount(habitId: Long, date: LocalDate, amount: Int): Milestone? =
        withMilestone(habitId) { dao.addAmount(habitId, date.toString(), amount) }

    private suspend fun withMilestone(
        habitId: Long,
        change: suspend (TrackedHabit) -> Unit
    ): Milestone? {
        val before = find(habitId) ?: return null
        change(before)
        val after = find(habitId) ?: return null
        return newMilestone(before, after)
    }

    suspend fun find(habitId: Long): TrackedHabit? =
        observeHabits().first().find { it.id == habitId }
}
