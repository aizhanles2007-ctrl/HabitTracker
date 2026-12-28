package com.example.habittracker

import com.example.habittracker.domain.PartOfDay
import com.example.habittracker.domain.partOfDay
import com.example.habittracker.domain.todayFlow
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.take
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.currentTime
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class TodayTest {

    @Test
    fun `date changes at midnight without reopening the screen`() = runTest {
        val start = ZonedDateTime.of(2027, 2, 28, 23, 59, 0, 0, ZoneId.of("Asia/Almaty"))
        val dates = todayFlow { start.plusNanos(currentTime * 1_000_000) }.take(2).toList()
        assertEquals(listOf(LocalDate.of(2027, 2, 28), LocalDate.of(2027, 3, 1)), dates)
        assertEquals(60_001, currentTime)
    }

    @Test
    fun `greeting depends on hour`() {
        assertEquals(PartOfDay.MORNING, partOfDay(5))
        assertEquals(PartOfDay.DAY, partOfDay(12))
        assertEquals(PartOfDay.EVENING, partOfDay(18))
        assertEquals(PartOfDay.EVENING, partOfDay(2))
    }
}
