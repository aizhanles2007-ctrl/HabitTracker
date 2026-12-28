package com.example.habittracker.ui.components

import android.content.Context
import androidx.annotation.StringRes
import com.example.habittracker.R
import com.example.habittracker.domain.DayLog
import com.example.habittracker.domain.HabitUnit

// Экран, хабарлама және виджет мөлшерді бірдей жазуы үшін мәтін осы жерде құралады.

@get:StringRes
val HabitUnit.label: Int
    get() = when (this) {
        HabitUnit.TIMES -> R.string.unit_times
        HabitUnit.ML -> R.string.unit_ml
        HabitUnit.GLASSES -> R.string.unit_glasses
        HabitUnit.MINUTES -> R.string.unit_minutes
        HabitUnit.KM -> R.string.unit_km
        HabitUnit.STEPS -> R.string.unit_steps
        HabitUnit.PAGES -> R.string.unit_pages
    }

/** «250 мл» */
fun Context.withUnit(amount: Int, unit: HabitUnit): String = "$amount ${getString(unit.label)}"

/** «1250 / 2000 мл» */
fun Context.amountText(log: DayLog, unit: HabitUnit): String =
    "${log.amount} / ${withUnit(log.goal, unit)}"
