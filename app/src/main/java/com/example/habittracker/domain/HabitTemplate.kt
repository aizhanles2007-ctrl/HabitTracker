package com.example.habittracker.domain

/** Жаңа әдет формасын бір басумен толтыратын үлгілер. Атауы ресурстан алынады. */
enum class HabitTemplate(
    val icon: HabitIcon,
    val color: HabitColor,
    val unit: HabitUnit,
    val goal: Int,
    val step: Int
) {
    WATER(HabitIcon.WATER, HabitColor.BLUE, HabitUnit.ML, 2000, 250),
    READING(HabitIcon.BOOK, HabitColor.PLUM, HabitUnit.PAGES, 20, 5),
    YOGA(HabitIcon.YOGA, HabitColor.ROSE, HabitUnit.MINUTES, 30, 10),
    WALK(HabitIcon.WALK, HabitColor.GREEN, HabitUnit.STEPS, 10_000, 1000),
    RUN(HabitIcon.RUN, HabitColor.CORAL, HabitUnit.KM, 3, 1),
    SLEEP(HabitIcon.SLEEP, HabitColor.INDIGO, HabitUnit.TIMES, 1, 1)
}
