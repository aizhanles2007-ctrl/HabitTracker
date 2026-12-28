package com.example.habittracker.domain

import java.time.Duration
import java.time.LocalDate
import java.time.ZonedDateTime
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flow

/** Бүгінгі күнді береді және экран ашық тұрғанда түн ортасында жаңасына ауыстырады. */
fun todayFlow(now: () -> ZonedDateTime = { ZonedDateTime.now() }): Flow<LocalDate> = flow {
    while (true) {
        val current = now()
        emit(current.toLocalDate())
        val midnight = current.toLocalDate().plusDays(1).atStartOfDay(current.zone)
        delay(Duration.between(current, midnight).toMillis() + 1)
    }
}.distinctUntilChanged()

enum class PartOfDay { MORNING, DAY, EVENING }

fun partOfDay(hour: Int): PartOfDay = when (hour) {
    in 5..11 -> PartOfDay.MORNING
    in 12..17 -> PartOfDay.DAY
    else -> PartOfDay.EVENING
}
