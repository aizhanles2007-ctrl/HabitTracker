package com.example.habittracker.domain

import java.time.LocalDate

/** Серия жетістіктері. */
enum class Milestone(val days: Int, val emoji: String) {
    WEEK(7, "🌸"),
    MONTH(30, "🏅"),
    HUNDRED(100, "👑")
}

/** Бір рет жеткен белес қайтып алынбайды, сондықтан ең ұзақ серияға қараймыз. */
fun earnedMilestones(habit: TrackedHabit): List<Milestone> {
    val longest = StreakCalculator.longest(habit.doneDates)
    return Milestone.entries.filter { longest >= it.days }
}

/** Соңғы белгімен ғана ашылған белес, ашылмаса null. */
fun newMilestone(before: TrackedHabit, after: TrackedHabit): Milestone? =
    (earnedMilestones(after) - earnedMilestones(before).toSet()).lastOrNull()

/** Келесі белеске дейін қалған күн. Бәрі ашылса, null. */
fun nextMilestone(habit: TrackedHabit, today: LocalDate): Pair<Milestone, Int>? {
    val next = Milestone.entries.find { it !in earnedMilestones(habit) } ?: return null
    return next to next.days - StreakCalculator.current(habit.doneDates, today)
}
