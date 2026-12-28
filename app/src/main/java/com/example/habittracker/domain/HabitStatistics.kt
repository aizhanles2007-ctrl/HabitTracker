package com.example.habittracker.domain

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.temporal.TemporalAdjusters

/** Бір кезеңнің қорытындысы: possible = орындауға болатын белгілер саны. */
data class PeriodSummary(
    val start: LocalDate,
    val end: LocalDate,
    val done: Int,
    val possible: Int
) {
    val percent: Int get() = if (possible == 0) 0 else done * 100 / possible
}

object HabitStatistics {

    fun weekOf(date: LocalDate): List<LocalDate> {
        val monday = date.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
        return (0L..6L).map(monday::plusDays)
    }

    fun monthOf(date: LocalDate): List<LocalDate> {
        val month = YearMonth.from(date)
        return (1..month.lengthOfMonth()).map(month::atDay)
    }

    fun yearOf(date: LocalDate): List<LocalDate> =
        (1..date.lengthOfYear()).map { LocalDate.ofYearDay(date.year, it) }

    /** Болашақ күндер мен әдет құрылғанға дейінгі күндер пайызды төмендетпейді. */
    fun summary(
        habits: List<TrackedHabit>,
        days: List<LocalDate>,
        today: LocalDate
    ): PeriodSummary {
        val passed = days.filter { it <= today }
        val possible = passed.sumOf { day -> habits.count { it.isActiveOn(day) } }
        val done = passed.sumOf { day -> habits.count { it.isActiveOn(day) && it.isDoneOn(day) } }
        return PeriodSummary(days.first(), minOf(days.last(), today), done, possible)
    }

    /** Толық күн: сол күні бар барлық әдет орындалған. */
    fun fullDays(habits: List<TrackedHabit>, today: LocalDate): Set<LocalDate> {
        val first = habits.minOfOrNull { it.createdDate } ?: return emptySet()
        return generateSequence(first) { it.plusDays(1) }
            .takeWhile { it <= today }
            .filter { day ->
                habits.all { !it.isActiveOn(day) || it.isDoneOn(day) }
            }
            .toSet()
    }
}
