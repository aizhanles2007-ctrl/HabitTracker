package com.example.habittracker

import com.example.habittracker.data.local.HabitEntity
import com.example.habittracker.data.repository.HabitRepository
import com.example.habittracker.data.repository.FocusRepository
import com.example.habittracker.domain.HabitUnit
import com.example.habittracker.domain.Milestone
import java.time.LocalDate
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class HabitRepositoryTest {

    private val today = LocalDate.of(2027, 3, 1)
    private val repository = HabitRepository(FakeHabitDao(), Dispatchers.Unconfined)

    @Test
    fun `first mark completes a simple habit and second removes it`() = runTest {
        repository.save(HabitEntity(name = "Reading", createdDate = "2027-03-01"), today)

        repository.mark(1, today)
        assertEquals(setOf(today), repository.observeHabits().first().single().doneDates)

        repository.mark(1, today)
        assertTrue(repository.observeHabits().first().single().doneDates.isEmpty())
    }

    @Test
    fun `deleted habit disappears from list`() = runTest {
        repository.save(HabitEntity(name = "Reading", createdDate = "2027-03-01"), today)
        repository.delete(1)
        assertTrue(repository.observeHabits().first().isEmpty())
    }

    @Test
    fun `remaining counts only habits not done today`() = runTest {
        repository.save(HabitEntity(name = "Reading", createdDate = "2027-03-01"), today)
        repository.save(HabitEntity(name = "Sport", createdDate = "2027-03-01"), today)
        repository.mark(1, today)
        assertEquals(listOf("Sport"), repository.getRemainingNames(today))
    }

    @Test
    fun `measured habit grows by its own step`() = runTest {
        repository.save(water(), today)
        repeat(3) { repository.mark(1, today) }
        val log = repository.find(1)!!.logOn(today)
        assertEquals(750, log.amount)
        assertEquals(0.375f, log.progress)
        assertFalse(log.isDone)
    }

    @Test
    fun `seventh day in a row returns the milestone once`() = runTest {
        repository.save(HabitEntity(name = "Reading", createdDate = "2027-01-01"), today)
        for (day in 6L downTo 1L) assertNull(repository.mark(1, today.minusDays(day)))
        assertEquals(Milestone.WEEK, repository.mark(1, today))
        assertNull(repository.mark(1, today.plusDays(1)))
    }

    @Test
    fun `focus minutes are added to the chosen habit`() = runTest {
        val focusDao = FakeFocusDao()
        val focus = FocusRepository(focusDao, repository)
        repository.save(
            HabitEntity(name = "Yoga", createdDate = "2027-03-01", goal = 30, unit = HabitUnit.MINUTES),
            today
        )
        focus.save(today, minutes = 25, memo = " stretch ", habitId = 1)
        focus.save(today, minutes = 0, memo = "", habitId = 1)
        assertEquals(25, repository.find(1)!!.logOn(today).amount)
        val session = focusDao.sessions.value.single()
        assertEquals("stretch" to "Yoga", session.memo to session.habitName)
    }

    private fun water() = HabitEntity(
        name = "Water",
        createdDate = "2027-03-01",
        goal = 2000,
        unit = HabitUnit.ML,
        step = 250
    )
}
