package com.example.habittracker

import com.example.habittracker.domain.StreakCalculator
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Test

class StreakCalculatorTest {

    private val today = LocalDate.of(2027, 3, 1)

    private fun daysAgo(vararg days: Long) = days.map { today.minusDays(it) }.toSet()

    @Test
    fun `no marks gives zero`() {
        assertEquals(0, StreakCalculator.current(emptySet(), today))
        assertEquals(0, StreakCalculator.longest(emptySet()))
    }

    @Test
    fun `three days in a row across month border gives three`() {
        assertEquals(3, StreakCalculator.current(daysAgo(0, 1, 2), today))
    }

    @Test
    fun `streak is kept while today is not marked yet`() {
        assertEquals(2, StreakCalculator.current(daysAgo(1, 2), today))
    }

    @Test
    fun `missed yesterday resets streak`() {
        assertEquals(0, StreakCalculator.current(daysAgo(2, 3), today))
        assertEquals(1, StreakCalculator.current(daysAgo(0, 2, 3), today))
    }

    @Test
    fun `longest finds best run in history`() {
        assertEquals(3, StreakCalculator.longest(daysAgo(0, 2, 3, 4, 8)))
    }
}
