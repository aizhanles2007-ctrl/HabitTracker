package com.example.habittracker

import com.example.habittracker.domain.delayUntil
import java.time.Duration
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime
import org.junit.Assert.assertEquals
import org.junit.Test

class ReminderTimeTest {

    private val now = ZonedDateTime.of(2027, 3, 1, 19, 0, 0, 0, ZoneId.of("Asia/Almaty"))

    @Test
    fun `later today`() {
        assertEquals(Duration.ofHours(1), delayUntil(now, LocalTime.of(20, 0)))
    }

    @Test
    fun `earlier time moves to tomorrow`() {
        assertEquals(Duration.ofHours(13), delayUntil(now, LocalTime.of(8, 0)))
    }

    @Test
    fun `same time moves to tomorrow`() {
        assertEquals(Duration.ofHours(24), delayUntil(now, LocalTime.of(19, 0)))
    }
}
