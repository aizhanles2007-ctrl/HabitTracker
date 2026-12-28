package com.example.habittracker.domain

import java.time.LocalDate
import java.time.YearMonth

enum class ReportPeriod { WEEK, MONTH, YEAR }

/** Есеп кестесінің бір бағаны: апта мен айда бір күн, жылда бір ай. */
data class ReportColumn(val days: List<LocalDate>, val done: Int, val isBest: Boolean)

/** Кестенің бір жолы: әр бағандағы орындалған үлес, null = есепке кірмейді. */
data class ReportRow(val habit: TrackedHabit, val cells: List<Float?>, val summary: PeriodSummary)

data class Report(
    val summary: PeriodSummary,
    val columns: List<ReportColumn>,
    val rows: List<ReportRow>,
    val fullDays: Int
)

object ReportBuilder {

    /** offset: 0 = ағымдағы кезең, -1 = алдыңғысы. */
    fun daysOf(period: ReportPeriod, today: LocalDate, offset: Long): List<LocalDate> =
        when (period) {
            ReportPeriod.WEEK -> HabitStatistics.weekOf(today.plusWeeks(offset))
            ReportPeriod.MONTH -> HabitStatistics.monthOf(today.plusMonths(offset))
            ReportPeriod.YEAR -> HabitStatistics.yearOf(today.plusYears(offset))
        }

    fun build(
        habits: List<TrackedHabit>,
        period: ReportPeriod,
        today: LocalDate,
        offset: Long
    ): Report {
        val days = daysOf(period, today, offset)
        val groups = if (period == ReportPeriod.YEAR) {
            days.groupBy { YearMonth.from(it) }.values.toList()
        } else {
            days.map { listOf(it) }
        }
        val counts = groups.map { group -> group.sumOf { day -> habits.count { it.isDoneOn(day) } } }
        val best = counts.maxOrNull() ?: 0
        val fullDays = HabitStatistics.fullDays(habits, today)
        return Report(
            summary = HabitStatistics.summary(habits, days, today),
            columns = groups.mapIndexed { index, group ->
                ReportColumn(group, counts[index], isBest = best > 0 && counts[index] == best)
            },
            rows = habits.map { habit ->
                ReportRow(
                    habit = habit,
                    cells = groups.map { cell(habit, it, today) },
                    summary = HabitStatistics.summary(listOf(habit), days, today)
                )
            },
            fullDays = days.count { it in fullDays }
        )
    }

    private fun cell(habit: TrackedHabit, days: List<LocalDate>, today: LocalDate): Float? {
        val summary = HabitStatistics.summary(listOf(habit), days, today)
        if (summary.possible == 0) return null
        // Бір күндік ұяшықта жартылай орындалған мақсат та көрінеді.
        return if (days.size == 1) {
            habit.logOn(days.first()).progress
        } else {
            summary.done / summary.possible.toFloat()
        }
    }
}
