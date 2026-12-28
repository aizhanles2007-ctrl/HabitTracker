package com.example.habittracker

import com.example.habittracker.domain.Milestone
import com.example.habittracker.domain.earnedMilestones
import com.example.habittracker.domain.newMilestone
import com.example.habittracker.domain.nextMilestone
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MilestoneTest {

    private val today = LocalDate.of(2027, 6, 1)

    /** Бүгінгі күнмен аяқталатын серия. */
    private fun streak(days: Int, end: LocalDate = today) = habit(
        id = 1,
        created = today.minusDays(200),
        done = (0L until days).map(end::minusDays).toSet()
    )

    @Test
    fun `badges open exactly on day 7, 30 and 100`() {
        assertEquals(emptyList<Milestone>(), earnedMilestones(streak(6)))
        assertEquals(listOf(Milestone.WEEK), earnedMilestones(streak(7)))
        assertEquals(1, earnedMilestones(streak(29)).size)
        assertEquals(2, earnedMilestones(streak(30)).size)
        assertEquals(Milestone.entries, earnedMilestones(streak(100)))
    }

    @Test
    fun `badge stays after the streak is broken`() {
        val broken = streak(7, end = today.minusDays(20))
        assertEquals(listOf(Milestone.WEEK), earnedMilestones(broken))
        assertEquals(Milestone.MONTH to 30, nextMilestone(broken, today))
    }

    @Test
    fun `only the last mark that opens a badge returns it`() {
        assertEquals(Milestone.WEEK, newMilestone(streak(6), streak(7)))
        assertNull(newMilestone(streak(7), streak(8)))
        assertNull(newMilestone(streak(7), streak(6)))
    }

    @Test
    fun `next badge shows how many days are left`() {
        assertEquals(Milestone.WEEK to 4, nextMilestone(streak(3), today))
        assertNull(nextMilestone(streak(100), today))
    }
}
