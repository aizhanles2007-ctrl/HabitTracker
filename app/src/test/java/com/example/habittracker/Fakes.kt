package com.example.habittracker

import com.example.habittracker.data.local.CompletionEntity
import com.example.habittracker.data.local.FavoriteQuoteEntity
import com.example.habittracker.data.local.FocusDao
import com.example.habittracker.data.local.FocusSessionEntity
import com.example.habittracker.data.local.HabitDao
import com.example.habittracker.data.local.HabitEntity
import com.example.habittracker.data.local.QuoteDao
import com.example.habittracker.data.local.QuoteEntity
import com.example.habittracker.data.remote.QuoteDto
import com.example.habittracker.data.remote.ZenQuotesApi
import com.example.habittracker.domain.DayLog
import com.example.habittracker.domain.HabitColor
import com.example.habittracker.domain.HabitIcon
import com.example.habittracker.domain.TrackedHabit
import java.time.LocalDate
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.rules.TestWatcher
import org.junit.runner.Description

class FakeHabitDao : HabitDao {
    val habits = MutableStateFlow<List<HabitEntity>>(emptyList())
    val completions = MutableStateFlow<List<CompletionEntity>>(emptyList())

    override fun observeHabits(): Flow<List<HabitEntity>> = habits
    override suspend fun getHabitCount(): Int {
        return habits.value.size
    }
    override suspend fun getHabit(habitId: Long): HabitEntity? =
        habits.value.find { it.id == habitId }

    override fun observeCompletions(): Flow<List<CompletionEntity>> = completions

    override suspend fun getCompletion(habitId: Long, date: String): CompletionEntity? =
        completions.value.find { it.habitId == habitId && it.date == date }

    override suspend fun getRemainingNames(date: String): List<String> {
        val done = completions.value.filter { it.date == date && it.amount >= it.goal }
        return habits.value.filter { habit -> done.none { it.habitId == habit.id } }.map { it.name }
    }

    override suspend fun upsert(habit: HabitEntity): Long {
        if (habit.id != 0L) {
            habits.update { list -> list.map { if (it.id == habit.id) habit else it } }
            return -1
        }
        val id = (habits.value.maxOfOrNull { it.id } ?: 0L) + 1
        habits.update { it + habit.copy(id = id) }
        return id
    }

    override suspend fun updateGoal(habitId: Long, date: String, goal: Int) {
        getCompletion(habitId, date)?.let { saveCompletion(it.copy(goal = goal)) }
    }

    override suspend fun delete(habitId: Long) {
        habits.update { list -> list.filterNot { it.id == habitId } }
        completions.update { list -> list.filterNot { it.habitId == habitId } }
    }

    override suspend fun saveCompletion(completion: CompletionEntity) {
        deleteCompletion(completion.habitId, completion.date)
        completions.update { it + completion }
    }

    override suspend fun deleteCompletion(habitId: Long, date: String) {
        completions.update { list -> list.filterNot { it.habitId == habitId && it.date == date } }
    }
}

class FakeQuoteDao : QuoteDao {
    val quotes = MutableStateFlow<List<QuoteEntity>>(emptyList())

    override fun observeLatest(): Flow<QuoteEntity?> =
        quotes.map { list -> list.maxByOrNull { it.date } }

    override suspend fun getByDate(date: String): QuoteEntity? =
        quotes.value.find { it.date == date }

    override suspend fun save(quote: QuoteEntity) {
        quotes.update { list -> list.filterNot { it.date == quote.date } + quote }
    }

    val favorites = MutableStateFlow<List<FavoriteQuoteEntity>>(emptyList())

    override fun observeFavorites(): Flow<List<FavoriteQuoteEntity>> = favorites

    override suspend fun saveFavorite(quote: FavoriteQuoteEntity) {
        favorites.update { it + quote }
    }

    override suspend fun deleteFavorite(text: String): Int {
        val before = favorites.value.size
        favorites.update { list -> list.filterNot { it.text == text } }
        return before - favorites.value.size
    }
}

class FakeFocusDao : FocusDao {
    val sessions = MutableStateFlow<List<FocusSessionEntity>>(emptyList())

    override suspend fun insert(session: FocusSessionEntity) {
        sessions.update { it + session }
    }

    override fun observeRecent(limit: Int): Flow<List<FocusSessionEntity>> = sessions

    override fun observeMinutes(date: String): Flow<Int> =
        sessions.map { list -> list.filter { it.date == date }.sumOf { it.minutes } }
}

class FakeZenQuotesApi(var response: () -> List<QuoteDto>) : ZenQuotesApi {
    var callCount = 0

    override suspend fun today(): List<QuoteDto> {
        callCount++
        return response()
    }

    override suspend fun random(): List<QuoteDto> = today()
}

fun habit(
    id: Long,
    created: LocalDate,
    done: Set<LocalDate> = emptySet()
) = TrackedHabit(
    id = id,
    name = "Habit $id",
    description = "",
    color = HabitColor.BLUE,
    icon = HabitIcon.BOOK,
    createdDate = created,
    log = done.associateWith { DayLog(amount = 1) }
)

/** viewModelScope Main диспетчерін қолданады, JVM тестінде оны ауыстыру керек. */
@OptIn(ExperimentalCoroutinesApi::class)
class MainDispatcherRule(
    private val dispatcher: CoroutineDispatcher = UnconfinedTestDispatcher()
) : TestWatcher() {
    override fun starting(description: Description) = Dispatchers.setMain(dispatcher)
    override fun finished(description: Description) = Dispatchers.resetMain()
}
