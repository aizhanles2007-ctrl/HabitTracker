package com.example.habittracker.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import com.example.habittracker.R
import java.time.LocalDate
import java.time.YearMonth

// Ай мен апта күндерінің аты ресурстан алынады: телефон тілі басқа болса да қазақша шығады.

@Composable
fun dayAndMonth(date: LocalDate): String =
    "${date.dayOfMonth} ${stringArrayResource(R.array.months)[date.monthValue - 1]}"

@Composable
fun weekdayName(date: LocalDate): String =
    stringArrayResource(R.array.weekdays)[date.dayOfWeek.value - 1]

@Composable
fun monthTitle(month: YearMonth, today: LocalDate): String {
    val name = stringArrayResource(R.array.months)[month.monthValue - 1]
        .replaceFirstChar { it.uppercase() }
    return if (month.year == today.year) name else "$name ${month.year}"
}

/** «21–27 желтоқсан» немесе «30 қараша – 6 желтоқсан». */
@Composable
fun dateRange(start: LocalDate, end: LocalDate): String = when {
    start == end -> dayAndMonth(start)
    start.month == end.month && start.year == end.year ->
        "${start.dayOfMonth}–${dayAndMonth(end)}"
    else -> stringResource(R.string.date_range, dayAndMonth(start), dayAndMonth(end))
}
