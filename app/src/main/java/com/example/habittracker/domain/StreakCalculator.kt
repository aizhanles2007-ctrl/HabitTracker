package com.example.habittracker.domain

import java.time.LocalDate

object StreakCalculator {

    /** Бүгін әлі белгіленбесе, серия үзілген жоқ: санауды кешеден бастаймыз. */
    fun current(dates: Set<LocalDate>, today: LocalDate): Int {
        var day = if (today in dates) today else today.minusDays(1)
        var count = 0
        while (day in dates) {
            count++
            day = day.minusDays(1)
        }
        return count
    }

    fun longest(dates: Set<LocalDate>): Int {
        var best = 0
        var run = 0
        var previous: LocalDate? = null
        for (day in dates.sorted()) {
            run = if (previous?.plusDays(1) == day) run + 1 else 1
            best = maxOf(best, run)
            previous = day
        }
        return best
    }
}
