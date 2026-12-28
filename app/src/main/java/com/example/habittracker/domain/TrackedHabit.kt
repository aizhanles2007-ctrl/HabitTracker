package com.example.habittracker.domain

import java.time.LocalDate
import java.time.LocalTime

/** Дерекқорда атауымен сақталады, сондықтан мәндердің атын өзгертуге болмайды. */
enum class HabitColor { ROSE, CORAL, GOLD, GREEN, TEAL, BLUE, INDIGO, PLUM }

/** Дерекқорда атауымен сақталады, сондықтан мәндердің атын өзгертуге болмайды. */
enum class HabitIcon(val emoji: String) {
    WATER("💧"), BOOK("📖"), RUN("🏃"), SLEEP("😴"),
    YOGA("🧘"), WALK("🚶"), FOOD("🥗"), HEALTH("💊"),
    WRITE("✏️"), STUDY("🎓"), MUSIC("🎵"), ART("🎨"),
    NATURE("🌿"), CLEAN("🧹"), MONEY("💰"), HEART("💗")
}

/** Мақсаттың өлшемі. Әдепкі мәндер форманы толтыруды жеңілдетеді. */
enum class HabitUnit(val defaultGoal: Int, val defaultStep: Int) {
    TIMES(1, 1),
    ML(2000, 250),
    GLASSES(8, 1),
    MINUTES(30, 10),
    KM(3, 1),
    STEPS(10_000, 1000),
    PAGES(20, 5)
}

/** Бір күннің жазбасы. Мақсат сол күнгі күйінде сақталады, кейін өзгерсе де тарих бұзылмайды. */
data class DayLog(val amount: Int, val goal: Int = 1, val note: String = "") {
    val isDone: Boolean get() = amount >= goal
    val progress: Float get() = (amount.toFloat() / goal).coerceIn(0f, 1f)
}

/** Әдет және оның барлық жазбасы. Экрандар мен есептеулер осы модельді қолданады. */
data class TrackedHabit(
    val id: Long,
    val name: String,
    val description: String,
    val color: HabitColor,
    val icon: HabitIcon,
    val createdDate: LocalDate,
    val goal: Int = 1,
    val unit: HabitUnit = HabitUnit.TIMES,
    val step: Int = 1,
    val reminderTime: LocalTime? = null,
    val log: Map<LocalDate, DayLog> = emptyMap()
) {
    val doneDates: Set<LocalDate> = log.filterValues { it.isDone }.keys

    /** Бір басумен орындалатын әдет: «+» орнына белгі қойылады. */
    val isSimple: Boolean get() = goal == 1

    /** Әдет құрылғанға дейінгі күндер есепке кірмейді. */
    fun isActiveOn(date: LocalDate): Boolean = date >= createdDate

    fun isDoneOn(date: LocalDate): Boolean = date in doneDates

    fun logOn(date: LocalDate): DayLog = log[date] ?: DayLog(amount = 0, goal = goal)
}
