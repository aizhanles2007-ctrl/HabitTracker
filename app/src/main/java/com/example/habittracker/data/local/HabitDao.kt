package com.example.habittracker.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface HabitDao {

    @Query("SELECT * FROM habits ORDER BY id")
    fun observeHabits(): Flow<List<HabitEntity>>
    @Query("SELECT COUNT(*) FROM habits")
    suspend fun getHabitCount(): Int

    @Query("SELECT * FROM habits WHERE id = :habitId")
    suspend fun getHabit(habitId: Long): HabitEntity?

    @Query("SELECT * FROM completions")
    fun observeCompletions(): Flow<List<CompletionEntity>>

    @Query("SELECT * FROM completions WHERE habitId = :habitId AND date = :date")
    suspend fun getCompletion(habitId: Long, date: String): CompletionEntity?

    @Query(
        """
        SELECT name FROM habits
        WHERE id NOT IN (
            SELECT habitId FROM completions WHERE date = :date AND amount >= goal
        )
        ORDER BY id
        """
    )
    suspend fun getRemainingNames(date: String): List<String>

    /**
     * REPLACE емес, Upsert: REPLACE ескі жолды өшіріп, CASCADE арқылы тарихты да жояр еді.
     * Жаңа әдеттің id-ін қайтарады, бұрынғы әдет өзгерсе -1.
     */
    @Upsert
    suspend fun upsert(habit: HabitEntity): Long

    @Query("UPDATE completions SET goal = :goal WHERE habitId = :habitId AND date = :date")
    suspend fun updateGoal(habitId: Long, date: String, goal: Int)

    @Query("DELETE FROM habits WHERE id = :habitId")
    suspend fun delete(habitId: Long)

    @Upsert
    suspend fun saveCompletion(completion: CompletionEntity)

    @Query("DELETE FROM completions WHERE habitId = :habitId AND date = :date")
    suspend fun deleteCompletion(habitId: Long, date: String)

    /** Мақсат өзгерсе, бүгінгі күн жаңа мақсатпен, ал бұрынғы күндер ескісімен қалады. */
    @Transaction
    suspend fun save(habit: HabitEntity, today: String): Long {
        val newId = upsert(habit)
        if (newId != -1L) return newId
        updateGoal(habit.id, today, habit.goal)
        return habit.id
    }

    /** Орындалған болса белгіні алады, әйтпесе мақсатты бірден толтырады. */
    @Transaction
    suspend fun toggle(habitId: Long, date: String) {
        val goal = getHabit(habitId)?.goal ?: return
        val day = getCompletion(habitId, date)
        val isDone = day != null && day.amount >= day.goal
        setDay(habitId, date, if (isDone) 0 else goal, day?.note.orEmpty())
    }

    @Transaction
    suspend fun addAmount(habitId: Long, date: String, delta: Int) {
        val day = getCompletion(habitId, date)
        setDay(habitId, date, (day?.amount ?: 0) + delta, day?.note.orEmpty())
    }

    /**
     * Күннің жазбасын толық ауыстырады. Мөлшер де, жазба да жоқ болса, жол сақталмайды.
     * Әдет осы сәтте өшіріліп қойса, ештеңе жазбайды: әйтпесе сыртқы кілт қатесі шығады.
     */
    @Transaction
    suspend fun setDay(habitId: Long, date: String, amount: Int, note: String) {
        val goal = getHabit(habitId)?.goal ?: return
        if (amount <= 0 && note.isBlank()) {
            deleteCompletion(habitId, date)
        } else {
            saveCompletion(
                CompletionEntity(habitId, date, amount.coerceAtLeast(0), goal, note.trim())
            )
        }
    }
}
