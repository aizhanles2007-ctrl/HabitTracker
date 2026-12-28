package com.example.habittracker

import android.app.Application
import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.habittracker.data.local.AppDatabase
import com.example.habittracker.data.local.CompletionEntity
import com.example.habittracker.data.local.FavoriteQuoteEntity
import com.example.habittracker.data.local.FocusSessionEntity
import com.example.habittracker.data.local.HabitEntity
import com.example.habittracker.data.local.QuoteEntity
import com.example.habittracker.domain.HabitColor
import com.example.habittracker.domain.HabitIcon
import com.example.habittracker.domain.HabitUnit
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** DAO нағыз Room-да, жадтағы базада тексеріледі. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = Application::class)
class HabitDaoTest {

    private lateinit var database: AppDatabase
    private val dao get() = database.habitDao()
    private val today = "2027-03-01"

    @Before
    fun openDatabase() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).build()
    }

    @After
    fun closeDatabase() = database.close()

    private suspend fun saveHabit(name: String): Long {
        return dao.save(HabitEntity(name = name, createdDate = today), today)
    }

    @Test
    fun `habit is saved with color and icon`() = runBlocking {
        dao.save(
            HabitEntity(
                name = "Су ішу",
                createdDate = today,
                color = HabitColor.TEAL,
                icon = HabitIcon.WATER
            ),
            today
        )
        val saved = dao.observeHabits().first().single()
        assertEquals("Су ішу", saved.name)
        assertEquals(HabitColor.TEAL to HabitIcon.WATER, saved.color to saved.icon)
    }

    @Test
    fun `editing a habit keeps its history`() = runBlocking {
        val id = saveHabit("Reading")
        dao.toggle(id, today)
        dao.save(dao.getHabit(id)!!.copy(name = "Books"), today)
        assertEquals("Books", dao.observeHabits().first().single().name)
        assertEquals(listOf(CompletionEntity(id, today)), dao.observeCompletions().first())
    }

    @Test
    fun `toggle adds and removes one mark`() = runBlocking {
        val id = saveHabit("Reading")
        dao.toggle(id, today)
        assertEquals(1, dao.observeCompletions().first().size)
        dao.toggle(id, today)
        assertTrue(dao.observeCompletions().first().isEmpty())
    }

    @Test
    fun `steps are summed in one row until the goal is reached`() = runBlocking {
        val id = dao.save(
            HabitEntity(name = "Water", createdDate = today, goal = 500, unit = HabitUnit.ML),
            today
        )
        dao.addAmount(id, today, 250)
        assertEquals(listOf("Water"), dao.getRemainingNames(today))
        dao.addAmount(id, today, 250)
        assertEquals(CompletionEntity(id, today, 500, 500), dao.observeCompletions().first().single())
        assertTrue(dao.getRemainingNames(today).isEmpty())
    }

    @Test
    fun `new goal changes today but not the past`() = runBlocking {
        val id = saveHabit("Reading")
        dao.toggle(id, "2027-02-28")
        dao.toggle(id, today)
        dao.save(dao.getHabit(id)!!.copy(goal = 20), today)
        assertEquals(1, dao.getCompletion(id, "2027-02-28")?.goal)
        assertEquals(20, dao.getCompletion(id, today)?.goal)
    }

    @Test
    fun `note survives when the mark is removed`() = runBlocking {
        val id = saveHabit("Sport")
        dao.setDay(id, today, 1, " 5 km ")
        dao.toggle(id, today)
        assertEquals(CompletionEntity(id, today, 0, 1, "5 km"), dao.getCompletion(id, today))
        dao.setDay(id, today, 0, "")
        assertNull(dao.getCompletion(id, today))
    }

    @Test
    fun `toggle of a deleted habit writes nothing`() = runBlocking {
        val id = saveHabit("Reading")
        dao.delete(id)
        dao.toggle(id, today)
        assertTrue(dao.observeCompletions().first().isEmpty())
    }

    @Test
    fun `deleting a habit removes only its own history`() = runBlocking {
        val first = saveHabit("Reading")
        val second = saveHabit("Sport")
        dao.toggle(first, today)
        dao.toggle(second, today)
        dao.delete(first)
        assertEquals(listOf(CompletionEntity(second, today)), dao.observeCompletions().first())
    }

    @Test
    fun `remaining ignores done habits and other days`() = runBlocking {
        val first = saveHabit("Reading")
        val second = saveHabit("Sport")
        dao.toggle(first, today)
        dao.toggle(second, "2027-02-28")
        assertEquals(listOf("Sport"), dao.getRemainingNames(today))
    }

    @Test
    fun `latest quote wins and one day keeps one quote`() = runBlocking {
        val quotes = database.quoteDao()
        assertNull(quotes.observeLatest().first())
        quotes.save(QuoteEntity("2027-03-01", "New", "A"))
        quotes.save(QuoteEntity("2027-02-28", "Old", "B"))
        quotes.save(QuoteEntity("2027-03-01", "Newer", "C"))
        assertEquals("Newer", quotes.observeLatest().first()?.text)
        assertEquals("Old", quotes.getByDate("2027-02-28")?.text)
    }

    @Test
    fun `favorite quotes are kept newest first without duplicates`() = runBlocking {
        val quotes = database.quoteDao()
        quotes.saveFavorite(FavoriteQuoteEntity("One", "A", savedAt = 1))
        quotes.saveFavorite(FavoriteQuoteEntity("Two", "B", savedAt = 2))
        quotes.saveFavorite(FavoriteQuoteEntity("One", "A", savedAt = 3))
        assertEquals(listOf("One", "Two"), quotes.observeFavorites().first().map { it.text })
        assertEquals(1, quotes.deleteFavorite("One"))
        assertEquals(0, quotes.deleteFavorite("One"))
    }

    @Test
    fun `focus minutes are summed per day`() = runBlocking {
        val focus = database.focusDao()
        assertEquals(0, focus.observeMinutes(today).first())
        focus.insert(FocusSessionEntity(date = today, minutes = 25, memo = "", habitName = null))
        focus.insert(FocusSessionEntity(date = today, minutes = 10, memo = "", habitName = null))
        focus.insert(FocusSessionEntity(date = "2027-02-28", minutes = 5, memo = "", habitName = null))
        assertEquals(35, focus.observeMinutes(today).first())
    }
    @Test
    fun `habit count returns correct number`() = runBlocking {
        assertEquals(0, dao.getHabitCount())

        saveHabit("Reading")
        saveHabit("Sport")

        assertEquals(2, dao.getHabitCount())
    }
}
