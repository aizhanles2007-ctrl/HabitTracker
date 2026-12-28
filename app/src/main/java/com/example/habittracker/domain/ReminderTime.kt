package com.example.habittracker.domain

import java.time.Duration
import java.time.LocalTime
import java.time.ZonedDateTime

/** Қазірден бастап берілген уақыттың келесі келуіне дейінгі аралық. */
fun delayUntil(now: ZonedDateTime, time: LocalTime): Duration {
    var next = now.with(time)
    if (!next.isAfter(now)) next = next.plusDays(1)
    return Duration.between(now, next)
}
