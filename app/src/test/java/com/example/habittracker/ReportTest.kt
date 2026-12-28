package com.example.habittracker

import com.example.habittracker.domain.DayLog
import com.example.habittracker.domain.ReportBuilder
import com.example.habittracker.domain.ReportPeriod
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ReportTest {

    // Сәрсенбі
    private val today = LocalDate.of(2027, 3, 3)
    private val monday = LocalDate.of(2027, 3, 1)

    @Test
    fun `week marks best day and leaves future days empty`() {
        val habits = listOf(
            habit(1, monday, setOf(monday, monday.plusDays(1))),
            habit(2, monday, setOf(monday))
        )
        val report = ReportBuilder.build(habits, ReportPeriod.WEEK, today, offset = 0)
        assertEquals(listOf(true, false, false, false, false, false, false), report.columns.map { it.isBest })
        assertEquals(listOf(1f, 1f, 0f, null, null, null, null), report.rows[0].cells)
        assertEquals(3 to 6, report.summary.done to report.summary.possible)
        assertEquals(1, report.fullDays)
    }

    @Test
    fun `half done goal is shown but not counted`() {
        val water = habit(1, monday).copy(goal = 2000, log = mapOf(today to DayLog(1000, 2000)))
        val report = ReportBuilder.build(listOf(water), ReportPeriod.WEEK, today, offset = 0)
        assertEquals(0.5f, report.rows.single().cells[2])
        assertEquals(0, report.summary.done)
    }

    @Test
    fun `month has a column per day and year has twelve`() {
        val habits = listOf(habit(1, monday))
        assertEquals(31, ReportBuilder.build(habits, ReportPeriod.MONTH, today, 0).columns.size)
        assertEquals(28, ReportBuilder.build(habits, ReportPeriod.MONTH, today, -1).columns.size)
        assertEquals(12, ReportBuilder.build(habits, ReportPeriod.YEAR, today, 0).columns.size)
    }

    @Test
    fun `year cell is the share of done days in the month`() {
        val habits = listOf(habit(1, monday, setOf(monday)))
        val cells = ReportBuilder.build(habits, ReportPeriod.YEAR, today, 0).rows.single().cells
        assertNull(cells[1])
        assertEquals(1 / 3f, cells[2])
        assertNull(cells[3])
    }

    @Test
    fun `report without marks has no best day`() {
        val report = ReportBuilder.build(listOf(habit(1, monday)), ReportPeriod.WEEK, today, 0)
        assertEquals(0, report.columns.count { it.isBest })
    }
}
