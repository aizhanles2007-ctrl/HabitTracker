package com.example.habittracker

import com.example.habittracker.domain.HabitStatistics
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class HabitStatisticsTest {

    // 2027-03-03 сәрсенбі.
    private val today = LocalDate.of(2027, 3, 3)
    private fun march(day: Int) = LocalDate.of(2027, 3, day)

    @Test
    fun `week starts on monday and has seven days`() {
        val week = HabitStatistics.weekOf(today)
        assertEquals(march(1), week.first())
        assertEquals(march(7), week.last())
    }

    @Test
    fun `month covers every day of leap february`() {
        assertEquals(29, HabitStatistics.monthOf(LocalDate.of(2028, 2, 10)).size)
    }

    @Test
    fun `future days do not lower the percent`() {
        val habits = listOf(habit(1, march(1), setOf(march(1), march(2), march(3))))
        val summary = HabitStatistics.summary(habits, HabitStatistics.weekOf(today), today)
        assertEquals(100, summary.percent)
        assertEquals(3, summary.possible)
        assertEquals(today, summary.end)
    }

    @Test
    fun `days before habit was created are not counted`() {
        val habits = listOf(habit(1, march(3), setOf(march(3))), habit(2, march(1)))
        val summary = HabitStatistics.summary(habits, HabitStatistics.weekOf(today), today)
        assertEquals(1, summary.done)
        assertEquals(4, summary.possible)
        assertEquals(25, summary.percent)
    }

    @Test
    fun `no habits gives zero percent`() {
        val summary = HabitStatistics.summary(emptyList(), HabitStatistics.weekOf(today), today)
        assertEquals(0, summary.percent)
    }

    @Test
    fun `full day needs every habit that existed then`() {
        val habits = listOf(
            habit(1, march(1), setOf(march(1), march(2), march(3))),
            habit(2, march(2), setOf(march(3)))
        )
        // 1-інде екінші әдет әлі жоқ, 2-сінде ол орындалмаған.
        assertEquals(setOf(march(1), march(3)), HabitStatistics.fullDays(habits, today))
    }

    @Test
    fun `no habits means no full days`() {
        assertTrue(HabitStatistics.fullDays(emptyList(), today).isEmpty())
    }
}
